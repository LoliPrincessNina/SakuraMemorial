package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity;
import com.sakurarina.sakuramemorial.menu.SomniumIgnoreComponentUnitMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * S2C payload syncing the 54-slot item ID whitelist of a Somnium Planisphere Component-Ignore Unit.
 */
public record SyncSomniumIgnoreFilterPayload(
        int containerId,
        List<@Nullable ResourceLocation> slots
) implements CustomPacketPayload {

    public static final Type<SyncSomniumIgnoreFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_somnium_ignore_filter"));

    public static final StreamCodec<FriendlyByteBuf, SyncSomniumIgnoreFilterPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        int n = Math.min(SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS, p.slots.size());
                        buf.writeVarInt(n);
                        for (int i = 0; i < n; i++) {
                            ResourceLocation rl = p.slots.get(i);
                            buf.writeBoolean(rl != null);
                            if (rl != null) {
                                buf.writeResourceLocation(rl);
                            }
                        }
                    },
                    buf -> {
                        int cid = buf.readVarInt();
                        int n = Math.min(SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS, Math.max(0, buf.readVarInt()));
                        List<@Nullable ResourceLocation> list = new ArrayList<>(n);
                        for (int i = 0; i < n; i++) {
                            list.add(buf.readBoolean() ? buf.readResourceLocation() : null);
                        }
                        return new SyncSomniumIgnoreFilterPayload(cid, list);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSomniumIgnoreFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null
                    && mc.player.containerMenu instanceof SomniumIgnoreComponentUnitMenu menu
                    && menu.containerId == payload.containerId) {
                menu.applyClientSync(payload.slots);
            }
        });
    }
}
