package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.SakuraMemoryCardItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S payload sent when right-clicking (or Ctrl + right-clicking) a Sakura Machine
 * with a {@link SakuraMemoryCardItem}.
 */
public record ApplyMemoryCardPayload(
        BlockPos pos,
        boolean mainHand,
        boolean forceChain
) implements CustomPacketPayload {

    public static final Type<ApplyMemoryCardPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "apply_memory_card"));

    public static final StreamCodec<ByteBuf, ApplyMemoryCardPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ApplyMemoryCardPayload::pos,
            ByteBufCodecs.BOOL, ApplyMemoryCardPayload::mainHand,
            ByteBufCodecs.BOOL, ApplyMemoryCardPayload::forceChain,
            ApplyMemoryCardPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ApplyMemoryCardPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            // Reach sanity check (max 10 blocks)
            if (player.distanceToSqr(
                    payload.pos().getX() + 0.5,
                    payload.pos().getY() + 0.5,
                    payload.pos().getZ() + 0.5
            ) > 100.0) {
                return;
            }
            InteractionHand hand = payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty() || !(held.getItem() instanceof SakuraMemoryCardItem)) {
                return;
            }
            SakuraMemoryCardItem.applyToMachine(serverLevel, player, payload.pos(), held, payload.forceChain());
        });
    }
}
