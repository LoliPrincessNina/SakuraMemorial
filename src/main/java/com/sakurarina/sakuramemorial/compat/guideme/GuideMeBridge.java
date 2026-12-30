package com.sakurarina.sakuramemorial.compat.guideme;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Soft-dependency bridge for GuideME.
 * Strictly guards all GuideME class access behind {@code ModList.get().isLoaded("guideme")}.
 */
public final class GuideMeBridge {

    private static final String GUIDEME_MOD_ID = "guideme";

    private GuideMeBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(GUIDEME_MOD_ID);
    }

    /**
     * Registers the Sakura Memorial GuideME guidebook on the client.
     * Safe to call unconditionally during client setup.
     */
    public static void initClient() {
        if (!isLoaded()) {
            return;
        }
        GuideMeCompat.registerGuide();
    }

    /**
     * Opens the GuideME documentation page for the given machine ID,
     * falling back to the guide index page if no dedicated machine page exists.
     */
    public static void openMachinePage(@Nullable Player player, String machineId) {
        if (player == null || !isLoaded()) {
            return;
        }
        GuideMeCompat.openMachinePage(player, machineId);
    }

    public static void openPage(@Nullable Player player, String pagePath) {
        if (player == null || !isLoaded()) {
            return;
        }
        GuideMeCompat.openPage(player, pagePath);
    }

    /**
     * Opens the GuideME index page.
     */
    public static void openIndex(@Nullable Player player) {
        if (player == null || !isLoaded()) {
            return;
        }
        GuideMeCompat.openIndex(player);
    }

    /**
     * Creates the Sakura Memorial GuideME book ItemStack for creative tabs, or {@link ItemStack#EMPTY}
     * if GuideME is not installed.
     */
    public static ItemStack createGuideItem() {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        return GuideMeCompat.createGuideItem();
    }
}
