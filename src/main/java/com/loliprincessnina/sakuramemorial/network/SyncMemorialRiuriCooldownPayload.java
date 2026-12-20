package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.event.MemorialRiuriArmorEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * S2C payload synchronizing the Memorial Riuri Armor Set's Phantom of the Past (totem fallback)
 * remaining cooldown ticks to the client for live Tooltip display.
 */
public record SyncMemorialRiuriCooldownPayload(
        int totemRemainingTicks
) implements CustomPacketPayload {

    public static final Type<SyncMemorialRiuriCooldownPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_memorial_riuri_cooldown"));

    public static final StreamCodec<ByteBuf, SyncMemorialRiuriCooldownPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncMemorialRiuriCooldownPayload::totemRemainingTicks,
            SyncMemorialRiuriCooldownPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncMemorialRiuriCooldownPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level() != null) {
                MemorialRiuriArmorEvents.syncClientTotemCooldown(
                        player.level().getGameTime(),
                        payload.totemRemainingTicks()
                );
            }
        });
    }
}
