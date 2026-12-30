package com.sakurarina.sakuramemorial.item.tooltip;

import appeng.api.stacks.AEKey;
import appeng.core.AEConfig;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;
import java.util.Optional;

/**
 * Tooltip image component for displaying Infinite Storage Cells and Mnemosyne Infinite Units'
 * provided resources in a compact row by default, or wrapped into multiple rows when Shift is held.
 */
public record InfiniteResourceTooltipComponent(List<AEKey> keys, int columns, boolean hasMore) implements TooltipComponent {

    public static final int SHIFT_COLUMNS = 8;

    public static Optional<TooltipComponent> create(List<AEKey> keys) {
        if (keys == null || keys.isEmpty() || !AEConfig.instance().isTooltipShowCellContent()) {
            return Optional.empty();
        }
        boolean shift = FMLEnvironment.dist == Dist.CLIENT && ClientShiftCheck.isShiftDown();
        if (shift) {
            List<AEKey> all = List.copyOf(keys);
            int cols = Math.min(all.size(), SHIFT_COLUMNS);
            return Optional.of(new InfiniteResourceTooltipComponent(all, cols, false));
        }
        int maxShown = Math.max(1, AEConfig.instance().getTooltipMaxCellContentShown());
        boolean hasMore = keys.size() > maxShown;
        List<AEKey> shown = hasMore ? List.copyOf(keys.subList(0, maxShown)) : List.copyOf(keys);
        int cols = Math.max(1, shown.size());
        return Optional.of(new InfiniteResourceTooltipComponent(shown, cols, hasMore));
    }

    private static final class ClientShiftCheck {
        private static boolean isShiftDown() {
            return net.minecraft.client.gui.screens.Screen.hasShiftDown();
        }
    }
}
