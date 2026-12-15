package com.loliprincessnina.sakuramemorial.compat.guideme;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import guideme.GuidesCommon;
import guideme.PageAnchor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * Isolated GuideME integration class.
 * MUST ONLY be called via {@link GuideMeBridge} when ModList.get().isLoaded("guideme").
 */
public final class GuideMeCompat {

    private static final ResourceLocation AE2_GUIDE_ID = ResourceLocation.fromNamespaceAndPath("ae2", "guide");

    private GuideMeCompat() {
    }

    public static void openPage(Player player, String relativePagePath) {
        try {
            ResourceLocation pageId = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, relativePagePath);
            GuidesCommon.openGuide(player, AE2_GUIDE_ID, PageAnchor.page(pageId));
        } catch (Throwable ignored) {
        }
    }
}
