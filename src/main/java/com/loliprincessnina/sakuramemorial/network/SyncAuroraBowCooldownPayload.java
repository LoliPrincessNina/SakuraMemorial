package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.event.AuroraBowEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * S2C payload synchronizing Aurora Bow's three independent skill cooldowns
 * (Explosive Arrow, Rebound Arrow, Sky Arrow) to the client for live Tooltip display.
 */
public record SyncAuroraBowCooldownPayload(
        int explosiveRemainingTicks,
        int reboundRemainingTicks,
        int skyRemainingTicks
) implements CustomPacketPayload {

    public static final Type<SyncAuroraBowCooldownPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_aurora_bow_cooldown"));

    public static final StreamCodec<ByteBuf, SyncAuroraBowCooldownPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncAuroraBowCooldownPayload::explosiveRemainingTicks,
            ByteBufCodecs.VAR_INT,
            SyncAuroraBowCooldownPayload::reboundRemainingTicks,
            ByteBufCodecs.VAR_INT,
            SyncAuroraBowCooldownPayload::skyRemainingTicks,
            SyncAuroraBowCooldownPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncAuroraBowCooldownPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level() != null) {
                AuroraBowEvents.syncClientCooldowns(
                        player.level().getGameTime(),
                        payload.explosiveRemainingTicks(),
                        payload.reboundRemainingTicks(),
                        payload.skyRemainingTicks()
                );
            }
        });
    }
}
