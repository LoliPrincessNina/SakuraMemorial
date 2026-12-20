package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.event.CryoSaberEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * S2C payload synchronizing Cryo-Saber skill remaining cooldown ticks to the client
 * for live Tooltip display.
 */
public record SyncCryoSaberCooldownPayload(
        int iaijutsuRemainingTicks,
        int burstRemainingTicks
) implements CustomPacketPayload {

    public static final Type<SyncCryoSaberCooldownPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_cryo_saber_cooldown"));

    public static final StreamCodec<ByteBuf, SyncCryoSaberCooldownPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncCryoSaberCooldownPayload::iaijutsuRemainingTicks,
            ByteBufCodecs.VAR_INT,
            SyncCryoSaberCooldownPayload::burstRemainingTicks,
            SyncCryoSaberCooldownPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncCryoSaberCooldownPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level() != null) {
                CryoSaberEvents.syncClientCooldowns(
                        player.level().getGameTime(),
                        payload.iaijutsuRemainingTicks(),
                        payload.burstRemainingTicks()
                );
            }
        });
    }
}
