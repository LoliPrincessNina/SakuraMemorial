package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.AuroraBowItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S payload sent when a player left-clicks empty air while holding the Aurora Bow,
 * triggering the server-side Crystal Arrow primary attack.
 */
public record AuroraBowLeftClickPayload() implements CustomPacketPayload {

    public static final AuroraBowLeftClickPayload INSTANCE = new AuroraBowLeftClickPayload();

    public static final Type<AuroraBowLeftClickPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "aurora_bow_left_click"));

    public static final StreamCodec<ByteBuf, AuroraBowLeftClickPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuroraBowLeftClickPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            ItemStack main = player.getMainHandItem();
            if (main.getItem() instanceof AuroraBowItem bow) {
                bow.tryFireCrystalArrow(serverLevel, player, main);
            }
        });
    }
}
