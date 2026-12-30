package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload cycling the Redstone Control Mode on the Astral Convergence Spire Controller.
 */
public record CycleAstralSpireRedstonePayload(int containerId, boolean reverse) implements CustomPacketPayload {

    public static final Type<CycleAstralSpireRedstonePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "cycle_astral_spire_redstone"));

    public static final StreamCodec<FriendlyByteBuf, CycleAstralSpireRedstonePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeBoolean(p.reverse);
                    },
                    buf -> new CycleAstralSpireRedstonePayload(buf.readVarInt(), buf.readBoolean())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CycleAstralSpireRedstonePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof AstralSpireControllerMenu menu
                    && menu.containerId == payload.containerId) {
                menu.getBlockEntity().cycleRedstoneMode(payload.reverse);
                menu.forceSyncToPlayer(serverPlayer);
            }
        });
    }
}
