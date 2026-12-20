package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.util.ChainMiningHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Lightweight C2S payload syncing the player's Ctrl modifier state when pressed or released,
 * enabling Ctrl force-chain for both left-click mining ({@code CosmiliteOmniToolItem})
 * and right-click harvesting ({@code MemorialStaffItem}).
 */
public record SyncChainCtrlKeyPayload(boolean ctrlDown) implements CustomPacketPayload {

    public static final Type<SyncChainCtrlKeyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_chain_ctrl_key"));

    public static final StreamCodec<ByteBuf, SyncChainCtrlKeyPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            SyncChainCtrlKeyPayload::ctrlDown,
            SyncChainCtrlKeyPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncChainCtrlKeyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ChainMiningHelper.setCtrlDown(player, payload.ctrlDown());
            }
        });
    }
}
