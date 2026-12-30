package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.client.render.DreamwandAnimationRenderer;
import com.sakurarina.sakuramemorial.client.screen.CosmiliteOmniToolScreen;
import com.sakurarina.sakuramemorial.client.screen.DreamwandScreen;
import com.sakurarina.sakuramemorial.client.screen.MemorialStaffScreen;
import com.sakurarina.sakuramemorial.client.screen.ModuleConfigScreen;
import com.sakurarina.sakuramemorial.client.screen.SakuraMemoryCardScreen;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.DreamwandData;
import com.sakurarina.sakuramemorial.item.MemorialStaffData;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardData;
import com.sakurarina.sakuramemorial.network.SyncDreamwandAnimationPayload;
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

    public static void openDreamwandScreen(InteractionHand hand, DreamwandData data) {
        Minecraft.getInstance().setScreen(new DreamwandScreen(hand, data));
    }

    public static void openChronoWeatherStaffScreen(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new com.sakurarina.sakuramemorial.client.screen.ChronoWeatherStaffScreen(hand));
    }

    public static boolean isControlDown() {
        return Screen.hasControlDown();
    }

    public static void syncCtrlKeyIfChanged() {
        ClientChainKeyHandler.syncNowIfChanged();
    }

    public static void handleDreamwandAnimation(SyncDreamwandAnimationPayload payload) {
        DreamwandAnimationRenderer.handlePayload(payload);
    }
}
