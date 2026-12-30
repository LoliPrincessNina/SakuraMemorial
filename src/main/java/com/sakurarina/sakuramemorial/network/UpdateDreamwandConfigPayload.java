package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.DreamwandAnimationMode;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.item.DreamwandData;
import com.sakurarina.sakuramemorial.item.DreamwandItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client -> Server configuration update for {@link DreamwandItem}
 * (blueprint, Build/Dismantle mode, clear preview, animation mode &amp; duration ticks).
 */
public record UpdateDreamwandConfigPayload(
        boolean mainHand,
        int blueprintOrdinal,
        boolean dismantleMode,
        boolean clearPreview,
        int animationModeOrdinal,
        int animationTicks
) implements CustomPacketPayload {

    public static final Type<UpdateDreamwandConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "update_dreamwand_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateDreamwandConfigPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeBoolean(p.mainHand);
                        buf.writeVarInt(p.blueprintOrdinal);
                        buf.writeBoolean(p.dismantleMode);
                        buf.writeBoolean(p.clearPreview);
                        buf.writeVarInt(p.animationModeOrdinal);
                        buf.writeVarInt(p.animationTicks);
                    },
                    buf -> new UpdateDreamwandConfigPayload(
                            buf.readBoolean(),
                            buf.readVarInt(),
                            buf.readBoolean(),
                            buf.readBoolean(),
                            buf.readVarInt(),
                            buf.readVarInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateDreamwandConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = payload.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack stack = player.getItemInHand(hand);
            if (stack.isEmpty() || !(stack.getItem() instanceof DreamwandItem)) {
                return;
            }
            DreamwandBlueprint nextBp = DreamwandBlueprint.byOrdinal(payload.blueprintOrdinal);
            DreamwandAnimationMode nextAnim = DreamwandAnimationMode.byOrdinal(payload.animationModeOrdinal);
            int ticks = Mth.clamp(payload.animationTicks,
                    DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);

            DreamwandData data = DreamwandItem.getData(stack);
            DreamwandData updated = data.withBlueprint(nextBp)
                    .withDismantleMode(payload.dismantleMode)
                    .withAnimation(nextAnim, ticks);
            if (payload.clearPreview) {
                updated = updated.clearBoundPreview();
            }
            DreamwandItem.setData(stack, updated);
            player.getInventory().setChanged();

            Component toolMode = Component.translatable(payload.dismantleMode
                    ? "tooltip.sakuramemorial.dreamwand.tool_mode.dismantle"
                    : "tooltip.sakuramemorial.dreamwand.tool_mode.build");
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.dreamwand.config_saved",
                                    toolMode, nextBp.displayName(), nextAnim.displayName())
                            .withStyle(payload.dismantleMode ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE),
                    true
            );
        });
    }
}
