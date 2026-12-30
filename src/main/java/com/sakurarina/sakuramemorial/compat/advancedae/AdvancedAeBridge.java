package com.sakurarina.sakuramemorial.compat.advancedae;

import appeng.api.networking.IGrid;
import appeng.api.stacks.AEKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Class-loading-safe bridge for optional {@code advanced_ae} (AdvancedAE Quantum Crafter)
 * discovery and remote management from the Mnemosyne Omniterminal.
 */
public final class AdvancedAeBridge {

    public static final String MOD_ID = "advanced_ae";

    public record ExternalQuantumSlot(
            int index,
            ItemStack pattern,
            boolean enabled,
            boolean invalid,
            long maxCrafted,
            Map<AEKey, Long> inputStocks
    ) {
    }

    public record ExternalQuantumCrafterView(
            BlockPos pos,
            String name,
            List<ExternalQuantumSlot> slots
    ) {
    }

    private AdvancedAeBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static List<ExternalQuantumCrafterView> listExternalQuantumCrafters(@Nullable IGrid grid) {
        if (!isLoaded() || grid == null) {
            return List.of();
        }
        return AdvancedAeCompat.listExternalQuantumCrafters(grid);
    }

    public static boolean toggleExternalPatternEnabled(ServerLevel level, BlockPos pos, int slot) {
        if (!isLoaded()) {
            return false;
        }
        return AdvancedAeCompat.toggleExternalPatternEnabled(level, pos, slot);
    }

    public static boolean setExternalMaxCrafted(ServerLevel level, BlockPos pos, int slot, long maxCrafted) {
        if (!isLoaded()) {
            return false;
        }
        return AdvancedAeCompat.setExternalMaxCrafted(level, pos, slot, maxCrafted);
    }

    public static boolean setExternalInputStock(ServerLevel level, BlockPos pos, int slot, int inputIdx, long stock) {
        if (!isLoaded()) {
            return false;
        }
        return AdvancedAeCompat.setExternalInputStock(level, pos, slot, inputIdx, stock);
    }

    public static ItemStack swapExternalPattern(ServerLevel level, BlockPos pos, int slot, ItemStack newPattern) {
        if (!isLoaded()) {
            return newPattern;
        }
        return AdvancedAeCompat.swapExternalPattern(level, pos, slot, newPattern);
    }
}
