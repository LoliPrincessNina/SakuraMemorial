package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SakuraMachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload for configuring a machine's Auto Input, Auto Output, and 6-side IO modes.
 */
public record ConfigureMachineIoPayload(int containerId, int action, int directionId) implements CustomPacketPayload {

    public static final int ACTION_TOGGLE_AUTO_INPUT = 0;
    public static final int ACTION_TOGGLE_AUTO_OUTPUT = 1;
    public static final int ACTION_CYCLE_SIDE_NEXT = 2;
    public static final int ACTION_CYCLE_SIDE_PREV = 3;
    public static final int ACTION_RESET_ALL = 4;
    public static final int ACTION_TOGGLE_AE_EXPORT_PRIORITY = 5;
    public static final int ACTION_CYCLE_REDSTONE_NEXT = 6;
    public static final int ACTION_CYCLE_REDSTONE_PREV = 7;
    public static final int ACTION_TOGGLE_AUTO_BALANCE = 8;
    public static final int ACTION_TOGGLE_WHITELIST_MATCH_COMPONENTS = 9;

    public static final Type<ConfigureMachineIoPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "configure_machine_io")
    );

    public static final StreamCodec<ByteBuf, ConfigureMachineIoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ConfigureMachineIoPayload::containerId,
            ByteBufCodecs.VAR_INT,
            ConfigureMachineIoPayload::action,
            ByteBufCodecs.VAR_INT,
            ConfigureMachineIoPayload::directionId,
            ConfigureMachineIoPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ConfigureMachineIoPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof SakuraMachineMenu menu) || menu.containerId != payload.containerId()) {
                return;
            }
            var be = menu.getBlockEntity();
            switch (payload.action()) {
                case ACTION_TOGGLE_AUTO_INPUT -> be.setAutoInput(!be.isAutoInput());
                case ACTION_TOGGLE_AUTO_OUTPUT -> be.setAutoOutput(!be.isAutoOutput());
                case ACTION_CYCLE_SIDE_NEXT -> {
                    Direction dir = Direction.from3DDataValue(payload.directionId());
                    be.cycleSideMode(dir, true);
                }
                case ACTION_CYCLE_SIDE_PREV -> {
                    Direction dir = Direction.from3DDataValue(payload.directionId());
                    be.cycleSideMode(dir, false);
                }
                case ACTION_RESET_ALL -> be.resetSideIoConfig();
                case ACTION_TOGGLE_AE_EXPORT_PRIORITY -> be.setAeExportFirst(!be.isAeExportFirst());
                case ACTION_CYCLE_REDSTONE_NEXT -> be.cycleRedstoneMode(true);
                case ACTION_CYCLE_REDSTONE_PREV -> be.cycleRedstoneMode(false);
                case ACTION_TOGGLE_AUTO_BALANCE -> be.setAutoBalance(!be.isAutoBalance());
                case ACTION_TOGGLE_WHITELIST_MATCH_COMPONENTS ->
                        be.setWhitelistMatchComponents(!be.isWhitelistMatchComponents());
                default -> {}
            }
        });
    }
}
