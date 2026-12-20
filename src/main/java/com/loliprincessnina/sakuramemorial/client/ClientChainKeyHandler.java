package com.loliprincessnina.sakuramemorial.client;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.network.SyncChainCtrlKeyPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Tracks client Ctrl modifier state and sends {@link SyncChainCtrlKeyPayload} only on state changes.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ClientChainKeyHandler {

    private static boolean lastSentCtrlDown = false;

    private ClientChainKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        syncNowIfChanged();
    }

    public static void syncNowIfChanged() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            lastSentCtrlDown = false;
            return;
        }
        boolean ctrlDown = mc.screen == null && Screen.hasControlDown();
        if (ctrlDown != lastSentCtrlDown) {
            lastSentCtrlDown = ctrlDown;
            PacketDistributor.sendToServer(new SyncChainCtrlKeyPayload(ctrlDown));
        }
    }
}
