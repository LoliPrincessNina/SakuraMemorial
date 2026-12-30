package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.math.BigInteger;

/**
 * Client -> Server configuration payload for Permafrost Pantheon Controller:
 * <ul>
 *   <li>Action 0: Set minimum reserved AE energy in the ME network (BigInteger string)</li>
 *   <li>Action 1: Toggle visual effect rendering (air-space check remains strictly enforced)</li>
 * </ul>
 */
public record ConfigurePermafrostPantheonPowerPayload(
        int containerId,
        int action,
        String valueStr
) implements CustomPacketPayload {

    public static final int ACTION_SET_MIN_RESERVED_AE = 0;
    public static final int ACTION_TOGGLE_VFX = 1;

    public static final CustomPacketPayload.Type<ConfigurePermafrostPantheonPowerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID, "configure_permafrost_pantheon_power"));

    public static final StreamCodec<FriendlyByteBuf, ConfigurePermafrostPantheonPowerPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeVarInt(p.action);
                        buf.writeUtf(p.valueStr, 16384);
                    },
                    buf -> new ConfigurePermafrostPantheonPowerPayload(
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readUtf(16384)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ConfigurePermafrostPantheonPowerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) {
                return;
            }
            if (sp.containerMenu instanceof PermafrostPantheonControllerMenu menu
                    && menu.containerId == payload.containerId()) {
                var ctrl = menu.getBlockEntity();
                if (payload.action() == ACTION_SET_MIN_RESERVED_AE) {
                    BigInteger reserved = AstralSpireEnergyFormat.parseSafe(payload.valueStr());
                    ctrl.setMinReservedAeEnergy(reserved);
                } else if (payload.action() == ACTION_TOGGLE_VFX) {
                    ctrl.toggleShowVfx();
                }
                menu.forceSyncToPlayer(sp);
            }
        });
    }
}
