package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneCoreMenu;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonControllerMenu;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandCoreMenu;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Shared client-to-server payload toggling per-machine custom 3D exterior model rendering
 * (vs original constituent blocks) on any of the 5 endgame multiblock controllers.
 */
public record ToggleMultiblockCustomModelPayload(int containerId) implements CustomPacketPayload {

    public static final Type<ToggleMultiblockCustomModelPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "toggle_multiblock_custom_model"));

    public static final StreamCodec<FriendlyByteBuf, ToggleMultiblockCustomModelPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> buf.writeVarInt(p.containerId),
                    buf -> new ToggleMultiblockCustomModelPayload(buf.readVarInt())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleMultiblockCustomModelPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) {
                return;
            }
            if (sp.containerMenu == null || sp.containerMenu.containerId != payload.containerId) {
                return;
            }
            if (sp.containerMenu instanceof AstralSpireControllerMenu m && m.getBlockEntity() != null) {
                m.getBlockEntity().toggleShowCustomModel();
            } else if (sp.containerMenu instanceof SomniumPlanisphereControllerMenu m && m.getBlockEntity() != null) {
                m.getBlockEntity().toggleShowCustomModel();
            } else if (sp.containerMenu instanceof PermafrostPantheonControllerMenu m && m.getBlockEntity() != null) {
                m.getBlockEntity().toggleShowCustomModel();
            } else if (sp.containerMenu instanceof SakuraWonderlandCoreMenu m && m.getBlockEntity() != null) {
                m.getBlockEntity().toggleShowCustomModel();
            } else if (sp.containerMenu instanceof MnemosyneCoreMenu m && m.getCore() != null) {
                m.getCore().setShowCustomModel(!m.getCore().isShowCustomModel());
            }
        });
    }
}
