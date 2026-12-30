package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.AstralSpireDownloadMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import org.jetbrains.annotations.Nullable;

/**
 * Client-to-server update payload for scalar toggles, targets, intervals, batch sizes,
 * and optional per-tier selected coolant fluid IDs in {@link AstralSpireDownloadMenu}.
 */
public record UpdateAstralSpireDownloadConfigPayload(
        int containerId,
        boolean coolT1En, int coolT1Target, @Nullable ResourceLocation coolT1Fluid,
        boolean coolT2En, int coolT2Target, @Nullable ResourceLocation coolT2Fluid,
        boolean coolT3En, int coolT3Target, @Nullable ResourceLocation coolT3Fluid,
        int coolInterval, int coolBatch,
        boolean solidEn, int solidTarget, int solidInterval, int solidBatch,
        boolean fluidEn, int fluidTarget, int fluidInterval, int fluidBatch,
        boolean chemEn, int chemTarget, int chemInterval, int chemBatch
) implements CustomPacketPayload {

    public static final Type<UpdateAstralSpireDownloadConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "update_astral_spire_download_config"));

    public static final StreamCodec<FriendlyByteBuf, UpdateAstralSpireDownloadConfigPayload> STREAM_CODEC =
            StreamCodec.of(UpdateAstralSpireDownloadConfigPayload::encode, UpdateAstralSpireDownloadConfigPayload::decode);

    private static void encode(FriendlyByteBuf buf, UpdateAstralSpireDownloadConfigPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeBoolean(p.coolT1En); buf.writeVarInt(p.coolT1Target); buf.writeUtf(p.coolT1Fluid != null ? p.coolT1Fluid.toString() : "", 128);
        buf.writeBoolean(p.coolT2En); buf.writeVarInt(p.coolT2Target); buf.writeUtf(p.coolT2Fluid != null ? p.coolT2Fluid.toString() : "", 128);
        buf.writeBoolean(p.coolT3En); buf.writeVarInt(p.coolT3Target); buf.writeUtf(p.coolT3Fluid != null ? p.coolT3Fluid.toString() : "", 128);
        buf.writeVarInt(p.coolInterval); buf.writeVarInt(p.coolBatch);
        buf.writeBoolean(p.solidEn); buf.writeVarInt(p.solidTarget); buf.writeVarInt(p.solidInterval); buf.writeVarInt(p.solidBatch);
        buf.writeBoolean(p.fluidEn); buf.writeVarInt(p.fluidTarget); buf.writeVarInt(p.fluidInterval); buf.writeVarInt(p.fluidBatch);
        buf.writeBoolean(p.chemEn); buf.writeVarInt(p.chemTarget); buf.writeVarInt(p.chemInterval); buf.writeVarInt(p.chemBatch);
    }

    private static @Nullable ResourceLocation readOptRl(FriendlyByteBuf buf) {
        String s = buf.readUtf(128);
        return s.isEmpty() ? null : ResourceLocation.tryParse(s);
    }

    private static UpdateAstralSpireDownloadConfigPayload decode(FriendlyByteBuf buf) {
        return new UpdateAstralSpireDownloadConfigPayload(
                buf.readVarInt(),
                buf.readBoolean(), buf.readVarInt(), readOptRl(buf),
                buf.readBoolean(), buf.readVarInt(), readOptRl(buf),
                buf.readBoolean(), buf.readVarInt(), readOptRl(buf),
                buf.readVarInt(), buf.readVarInt(),
                buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateAstralSpireDownloadConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) {
                return;
            }
            if (!(sp.containerMenu instanceof AstralSpireDownloadMenu menu)
                    || menu.containerId != payload.containerId) {
                return;
            }
            var be = menu.getBlockEntity();
            AstralSpireDownloadConfig cfg = be.getDownloadConfig();
            cfg.setCoolantEnabled(1, payload.coolT1En);
            cfg.setCoolantTargetMb(1, payload.coolT1Target);
            cfg.setSelectedCoolant(1, payload.coolT1Fluid);
            cfg.setCoolantEnabled(2, payload.coolT2En);
            cfg.setCoolantTargetMb(2, payload.coolT2Target);
            cfg.setSelectedCoolant(2, payload.coolT2Fluid);
            cfg.setCoolantEnabled(3, payload.coolT3En);
            cfg.setCoolantTargetMb(3, payload.coolT3Target);
            cfg.setSelectedCoolant(3, payload.coolT3Fluid);
            cfg.setCoolantIntervalTicks(payload.coolInterval);
            cfg.setCoolantBatchMb(payload.coolBatch);

            cfg.setSolidFuelEnabled(payload.solidEn);
            cfg.setSolidFuelTargetCount(payload.solidTarget);
            cfg.setSolidFuelIntervalTicks(payload.solidInterval);
            cfg.setSolidFuelBatchCount(payload.solidBatch);

            cfg.setFluidFuelEnabled(payload.fluidEn);
            cfg.setFluidFuelTargetMb(payload.fluidTarget);
            cfg.setFluidFuelIntervalTicks(payload.fluidInterval);
            cfg.setFluidFuelBatchMb(payload.fluidBatch);

            cfg.setChemicalFuelEnabled(payload.chemEn);
            cfg.setChemicalFuelTargetMb(payload.chemTarget);
            cfg.setChemicalFuelIntervalTicks(payload.chemInterval);
            cfg.setChemicalFuelBatchMb(payload.chemBatch);

            be.markDownloadConfigChanged();
            menu.forceSyncToPlayer(sp);
        });
    }
}
