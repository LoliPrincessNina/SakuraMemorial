package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import com.sakurarina.sakuramemorial.menu.AstralSpireDownloadMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Switches between the main Astral Convergence Spire Controller GUI and the Download Unit auto-pull configuration GUI.
 */
public record OpenAstralSpireDownloadGuiPayload(int containerId, boolean backToController) implements CustomPacketPayload {

    public static final Type<OpenAstralSpireDownloadGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "open_astral_spire_download_gui"));

    public static final StreamCodec<FriendlyByteBuf, OpenAstralSpireDownloadGuiPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeVarInt(p.containerId);
                        buf.writeBoolean(p.backToController);
                    },
                    buf -> new OpenAstralSpireDownloadGuiPayload(buf.readVarInt(), buf.readBoolean())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenAstralSpireDownloadGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) {
                return;
            }
            if (payload.backToController) {
                if (sp.containerMenu instanceof AstralSpireDownloadMenu dlMenu
                        && dlMenu.containerId == payload.containerId) {
                    AstralSpireControllerBlockEntity be = dlMenu.getBlockEntity();
                    if (!be.isRemoved()) {
                        sp.openMenu(be, be.getBlockPos());
                    }
                }
            } else {
                if (sp.containerMenu instanceof AstralSpireControllerMenu ctrlMenu
                        && ctrlMenu.containerId == payload.containerId) {
                    AstralSpireControllerBlockEntity be = ctrlMenu.getBlockEntity();
                    if (!be.isRemoved() && be.hasDownloadUnitInstalled()) {
                        sp.openMenu(
                                new SimpleMenuProvider(
                                        (id, inv, player) -> new AstralSpireDownloadMenu(id, inv, be),
                                        Component.translatable("gui.sakuramemorial.spire.download.title")
                                ),
                                be.getBlockPos()
                        );
                    }
                }
            }
        });
    }
}
