package com.loliprincessnina.sakuramemorial.client;

import com.loliprincessnina.sakuramemorial.client.screen.ModuleConfigScreen;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMemoryCardScreen;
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

    public static boolean isControlDown() {
        return Screen.hasControlDown();
    }
}
