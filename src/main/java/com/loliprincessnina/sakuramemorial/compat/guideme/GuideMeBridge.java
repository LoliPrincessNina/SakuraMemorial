package com.loliprincessnina.sakuramemorial.compat.guideme;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Soft-dependency bridge for GuideME.
 * Strictly guards all GuideME class access behind ModList.get().isLoaded("guideme").
 */
public final class GuideMeBridge {

    private static final String GUIDEME_MOD_ID = "guideme";

    private GuideMeBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(GUIDEME_MOD_ID);
    }

    public static void openMachinePage(@Nullable Player player, String machineId) {
        if (player == null || !isLoaded()) {
            return;
        }
        GuideMeCompat.openPage(player, "sakuramemorial/machines/" + machineId + ".md");
    }
}
