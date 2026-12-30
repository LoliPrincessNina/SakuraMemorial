package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity;
import com.sakurarina.sakuramemorial.menu.SomniumIgnoreComponentUnitMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * C2S payload for setting, clearing, or wiping the 54-slot item whitelist of a
 * Somnium Planisphere Component-Ignore Unit.
 */
public record SetSomniumIgnoreFilterPayload(
        int containerId,
        int slotIndex,
        boolean clear,
        boolean clearAll,
        @Nullable ResourceLocation directId
) implements CustomPacketPayload {

    public static final Type<SetSomniumIgnoreFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_somnium_ignore_filter"));

    public static final StreamCodec<FriendlyByteBuf, SetSomniumIgnoreFilterPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeVarInt(p.slotIndex);
                        buf.writeBoolean(p.clear);
                        buf.writeBoolean(p.clearAll);
                        buf.writeBoolean(p.directId != null);
                        if (p.directId != null) {
                            buf.writeResourceLocation(p.directId);
                        }
                    },
                    buf -> new SetSomniumIgnoreFilterPayload(
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readBoolean(),
                            buf.readBoolean(),
                            buf.readBoolean() ? buf.readResourceLocation() : null
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetSomniumIgnoreFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            if (!(sp.containerMenu instanceof SomniumIgnoreComponentUnitMenu menu)
                    || menu.containerId != payload.containerId) return;

            SomniumPlanisphereUnitBlockEntity unit = menu.getBlockEntity();
            if (payload.clearAll) {
                unit.clearIgnoreWhitelist();
                menu.forceSyncToPlayer(sp);
                return;
            }
            if (payload.slotIndex < 0 || payload.slotIndex >= SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS) {
                return;
            }
            if (payload.clear) {
                unit.setIgnoreWhitelistSlot(payload.slotIndex, null);
            } else if (payload.directId != null) {
                unit.setIgnoreWhitelistSlot(payload.slotIndex, payload.directId);
            } else {
                ItemStack carried = menu.getCarried();
                if (carried.isEmpty()) {
                    unit.setIgnoreWhitelistSlot(payload.slotIndex, null);
                } else if (SomniumPlanisphereUnitBlockEntity.isAllowedIgnoreWhitelistItem(carried.getItem())) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(carried.getItem());
                    unit.setIgnoreWhitelistSlot(payload.slotIndex, id);
                }
            }
            menu.forceSyncToPlayer(sp);
        });
    }
}
