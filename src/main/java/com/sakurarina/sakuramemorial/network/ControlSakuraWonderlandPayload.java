package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandCoreMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client -> Server control actions for {@link SakuraWonderlandCoreMenu}:
 * toggle Weeping Rime Catalysis, clear all illegal patterns, force re-check,
 * toggle VFX rendering, or set minimum reserved ME network AE energy.
 */
public record ControlSakuraWonderlandPayload(
        int containerId,
        int action,
        String valueStr
) implements CustomPacketPayload {

    public static final int ACTION_TOGGLE_CATALYSIS = 0;
    public static final int ACTION_CLEAR_ILLEGAL_PATTERNS = 1;
    public static final int ACTION_REVALIDATE_PATTERNS = 2;
    public static final int ACTION_TOGGLE_VFX = 3;
    public static final int ACTION_SET_MIN_RESERVED_AE = 4;
    public static final int ACTION_TRANSFER_PATTERNS = 5;

    public ControlSakuraWonderlandPayload(int containerId, int action) {
        this(containerId, action, "");
    }

    public static final Type<ControlSakuraWonderlandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "control_sakura_wonderland"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ControlSakuraWonderlandPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeVarInt(p.action);
                        buf.writeUtf(p.valueStr != null ? p.valueStr : "", 16384);
                    },
                    buf -> new ControlSakuraWonderlandPayload(buf.readVarInt(), buf.readVarInt(), buf.readUtf(16384))
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ControlSakuraWonderlandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof SakuraWonderlandCoreMenu menu)
                    || menu.containerId != payload.containerId) {
                return;
            }
            var core = menu.getBlockEntity();
            switch (payload.action) {
                case ACTION_TOGGLE_CATALYSIS -> core.toggleCatalysis();
                case ACTION_CLEAR_ILLEGAL_PATTERNS -> core.clearIllegalPatterns(player);
                case ACTION_REVALIDATE_PATTERNS -> core.revalidateAllStoredPatterns();
                case ACTION_TOGGLE_VFX -> core.toggleShowVfx();
                case ACTION_SET_MIN_RESERVED_AE -> {
                    try {
                        java.math.BigInteger value = payload.valueStr == null || payload.valueStr.isBlank()
                                ? java.math.BigInteger.ZERO
                                : new java.math.BigInteger(payload.valueStr.trim());
                        core.setMinReservedAeEnergy(value);
                    } catch (NumberFormatException ignored) {
                    }
                }
                case ACTION_TRANSFER_PATTERNS -> core.transferPatternsFromNetwork(player, payload.valueStr);
                default -> {
                }
            }
            menu.forceSyncToPlayer(player);
        });
    }
}
