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
 * Client-to-server payload toggling visual effect rendering on the Astral Convergence Spire Controller.
 * Note: reserved air-space validation remains strictly enforced regardless of this toggle.
 */
public record ToggleAstralSpireVfxPayload(int containerId) implements CustomPacketPayload {

    public static final Type<ToggleAstralSpireVfxPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "toggle_astral_spire_vfx"));

    public static final StreamCodec<FriendlyByteBuf, ToggleAstralSpireVfxPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> buf.writeVarInt(p.containerId),
                    buf -> new ToggleAstralSpireVfxPayload(buf.readVarInt())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleAstralSpireVfxPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof AstralSpireControllerMenu menu
                    && menu.containerId == payload.containerId) {
                menu.getBlockEntity().toggleShowVfx();
                menu.forceSyncToPlayer(serverPlayer);
            }
        });
    }
}
