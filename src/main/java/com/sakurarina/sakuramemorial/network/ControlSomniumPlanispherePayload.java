package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/**
 * Client -> Server control packet for the <b>Somnium Planisphere Controller</b> GUI:
 * cycle CPU selection mode, suspend/resume a sub-CPU, cancel a single sub-CPU, or cancel all sub-CPUs.
 */
public record ControlSomniumPlanispherePayload(
        int containerId,
        int action,
        UUID targetSubId
) implements CustomPacketPayload {

    public static final int ACTION_CYCLE_SELECTION_MODE = 0;
    public static final int ACTION_CANCEL_SUB = 1;
    public static final int ACTION_TOGGLE_SUSPEND_SUB = 2;
    public static final int ACTION_CANCEL_ALL = 3;
    public static final int ACTION_TOGGLE_VFX = 4;
    public static final int ACTION_SELECT_SUB = 5;
    public static final int ACTION_OPEN_ORDER_CONSOLE = 6;

    public static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static final CustomPacketPayload.Type<ControlSomniumPlanispherePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID, "control_somnium_planisphere"));

    public static final StreamCodec<FriendlyByteBuf, ControlSomniumPlanispherePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeVarInt(p.action);
                        buf.writeUUID(p.targetSubId);
                    },
                    buf -> new ControlSomniumPlanispherePayload(
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ControlSomniumPlanispherePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) {
                return;
            }
            if (sp.containerMenu instanceof SomniumPlanisphereControllerMenu menu
                    && menu.containerId == payload.containerId()) {
                var ctrl = menu.getBlockEntity();
                switch (payload.action()) {
                    case ACTION_CYCLE_SELECTION_MODE -> ctrl.cycleCpuSelectionMode();
                    case ACTION_CANCEL_SUB -> ctrl.cancelSubCpuById(payload.targetSubId());
                    case ACTION_TOGGLE_SUSPEND_SUB -> ctrl.toggleSuspendSubCpuById(payload.targetSubId());
                    case ACTION_CANCEL_ALL -> ctrl.cancelAllSubCpus();
                    case ACTION_TOGGLE_VFX -> ctrl.toggleShowVfx();
                    case ACTION_SELECT_SUB -> menu.setSelectedSubId(payload.targetSubId());
                    case ACTION_OPEN_ORDER_CONSOLE -> {
                        ctrl.openOrderConsole(sp, null, 1L);
                        return;
                    }
                    default -> {
                    }
                }
                menu.forceSyncToPlayer(sp);
            }
        });
    }
}
