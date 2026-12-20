package com.loliprincessnina.sakuramemorial.client;

import com.loliprincessnina.sakuramemorial.client.screen.CosmiliteOmniToolScreen;
import com.loliprincessnina.sakuramemorial.client.screen.MemorialStaffScreen;
import com.loliprincessnina.sakuramemorial.client.screen.ModuleConfigScreen;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMemoryCardScreen;
import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolData;
import com.loliprincessnina.sakuramemorial.item.MemorialStaffData;
import com.loliprincessnina.sakuramemorial.item.SakuraMemoryCardData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only bridge to open lightweight client screens without loading client classes on dedicated servers.
 */
public final class ClientScreenOpener {

    private ClientScreenOpener() {
    }

    public static void openModuleConfigScreen(InteractionHand hand, @Nullable ResourceLocation currentGroup) {
        Minecraft.getInstance().setScreen(new ModuleConfigScreen(hand, currentGroup));
    }

    public static void openMemoryCardScreen(InteractionHand hand, SakuraMemoryCardData data) {
        Minecraft.getInstance().setScreen(new SakuraMemoryCardScreen(hand, data));
    }

    public static void openMemorialStaffScreen(InteractionHand hand, MemorialStaffData data) {
        Minecraft.getInstance().setScreen(new MemorialStaffScreen(hand, data));
    }

    public static void openCosmiliteOmniToolScreen(InteractionHand hand, CosmiliteOmniToolData data) {
        Minecraft.getInstance().setScreen(new CosmiliteOmniToolScreen(hand, data));
    }

    public static boolean isControlDown() {
        return Screen.hasControlDown();
    }

    public static void syncCtrlKeyIfChanged() {
        ClientChainKeyHandler.syncNowIfChanged();
    }
}
