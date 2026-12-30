package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ChronoWeatherStaffItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record WonderlandAe2ActionPayload(boolean offHand, int actionOrdinal) implements CustomPacketPayload {

    public static final Type<WonderlandAe2ActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wonderland_ae2_action"));

    public static final StreamCodec<ByteBuf, WonderlandAe2ActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, WonderlandAe2ActionPayload::offHand,
            ByteBufCodecs.VAR_INT, WonderlandAe2ActionPayload::actionOrdinal,
            WonderlandAe2ActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(WonderlandAe2ActionPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                ChronoWeatherStaffItem.executeActionFromPacket(
                        sp, payload.offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, payload.actionOrdinal);
            }
        });
    }
}
