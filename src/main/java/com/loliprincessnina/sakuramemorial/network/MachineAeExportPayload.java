package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from SakuraMachineScreen when clicking the manual AE Export button
 * for either the input section (exportInput = true) or output section (exportInput = false).
 */
public record MachineAeExportPayload(int containerId, boolean exportInput) implements CustomPacketPayload {

    public static final Type<MachineAeExportPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_ae_export")
    );

    public static final StreamCodec<ByteBuf, MachineAeExportPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            MachineAeExportPayload::containerId,
            ByteBufCodecs.BOOL,
            MachineAeExportPayload::exportInput,
            MachineAeExportPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MachineAeExportPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof SakuraMachineMenu menu
                    && menu.containerId == payload.containerId()
                    && menu.stillValid(player)) {
                menu.getBlockEntity().manualExportToAe(payload.exportInput());
            }
        });
    }
}
