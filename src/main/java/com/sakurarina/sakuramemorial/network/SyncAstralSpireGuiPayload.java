package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-to-client full-precision telemetry sync payload for {@link AstralSpireControllerMenu},
 * preserving arbitrarily large {@link java.math.BigInteger} AE/FE totals without 16-bit/64-bit truncation.
 */
public record SyncAstralSpireGuiPayload(
        int containerId,
        boolean formed,
        boolean online,
        boolean appFluxActive,
        int redstoneModeOrdinal,
        int visualStateId,
        int activeCoolantRank,
        int burnRemaining,
        int burnMax,
        int coolantT1Mb,
        int coolantT2Mb,
        int coolantT3Mb,
        String aeStoredStr,
        String aeMaxStr,
        String feStoredStr,
        String feMaxStr,
        String totalGenStr,
        long passiveAe,
        long fuelAe,
        String dimKey,
        String dimMultText,
        String failureMessage,
        boolean showVfx,
        boolean genesisCoolantDisabled,
        boolean aeInfinite,
        boolean feInfinite,
        boolean hasDownloadUnit,
        boolean hasUploadUnit,
        String byproductAeAccumStr,
        long byproductAeThreshold
) implements CustomPacketPayload {

    public static final Type<SyncAstralSpireGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_astral_spire_gui"));

    public static final StreamCodec<FriendlyByteBuf, SyncAstralSpireGuiPayload> STREAM_CODEC =
            StreamCodec.of(SyncAstralSpireGuiPayload::encode, SyncAstralSpireGuiPayload::decode);

    private static void encode(FriendlyByteBuf buf, SyncAstralSpireGuiPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeBoolean(p.formed);
        buf.writeBoolean(p.online);
        buf.writeBoolean(p.appFluxActive);
        buf.writeVarInt(p.redstoneModeOrdinal);
        buf.writeVarInt(p.visualStateId);
        buf.writeVarInt(p.activeCoolantRank);
        buf.writeVarInt(p.burnRemaining);
        buf.writeVarInt(p.burnMax);
        buf.writeVarInt(p.coolantT1Mb);
        buf.writeVarInt(p.coolantT2Mb);
        buf.writeVarInt(p.coolantT3Mb);
        buf.writeUtf(p.aeStoredStr, 128);
        buf.writeUtf(p.aeMaxStr, 128);
        buf.writeUtf(p.feStoredStr, 128);
        buf.writeUtf(p.feMaxStr, 128);
        buf.writeUtf(p.totalGenStr, 128);
        buf.writeVarLong(p.passiveAe);
        buf.writeVarLong(p.fuelAe);
        buf.writeUtf(p.dimKey, 128);
        buf.writeUtf(p.dimMultText, 32);
        buf.writeUtf(p.failureMessage, 256);
        buf.writeBoolean(p.showVfx);
        buf.writeBoolean(p.genesisCoolantDisabled);
        buf.writeBoolean(p.aeInfinite);
        buf.writeBoolean(p.feInfinite);
        buf.writeBoolean(p.hasDownloadUnit);
        buf.writeBoolean(p.hasUploadUnit);
        buf.writeUtf(p.byproductAeAccumStr, 64);
        buf.writeVarLong(p.byproductAeThreshold);
    }

    private static SyncAstralSpireGuiPayload decode(FriendlyByteBuf buf) {
        return new SyncAstralSpireGuiPayload(
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readUtf(128),
                buf.readUtf(128),
                buf.readUtf(128),
                buf.readUtf(128),
                buf.readUtf(128),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readUtf(128),
                buf.readUtf(32),
                buf.readUtf(256),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readUtf(64),
                buf.readVarLong()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncAstralSpireGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof AstralSpireControllerMenu menu
                    && menu.containerId == payload.containerId) {
                menu.applyTelemetry(payload);
            }
        });
    }
}
