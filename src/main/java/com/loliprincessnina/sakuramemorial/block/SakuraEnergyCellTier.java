package com.loliprincessnina.sakuramemorial.block;

import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * 4-tier Sakura Memorial Energy Cells, scaling 16x per tier from AE2 Dense Energy Cell (1.6M AE):
 * - Basic:    25.6 M AE     (25,600,000 AE)
 * - Advanced: 409.6 M AE    (409,600,000 AE)
 * - Elite:    6.5536 G AE   (6,553,600,000 AE)
 * - Ultimate: 104.8576 G AE (104,857,600,000 AE)
 */
public enum SakuraEnergyCellTier {
    BASIC("basic_sakura_memorial_energy_cell", 25_600_000.0, 200),
    ADVANCED("advanced_sakura_memorial_energy_cell", 409_600_000.0, 210),
    ELITE("elite_sakura_memorial_energy_cell", 6_553_600_000.0, 220),
    ULTIMATE("ultimate_sakura_memorial_energy_cell", 104_857_600_000.0, 230);

    private final String id;
    private final double maxPower;
    private final int priority;
    private Supplier<? extends Block> blockSupplier;

    SakuraEnergyCellTier(String id, double maxPower, int priority) {
        this.id = id;
        this.maxPower = maxPower;
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public double getMaxPower() {
        return maxPower;
    }

    public int getPriority() {
        return priority;
    }

    public void bindBlock(DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public Block getBlock() {
        return blockSupplier.get();
    }

    public static String formatEnergyDouble(double value) {
        if (value >= 1_000_000_000_000.0) {
            return trimZeros(value / 1_000_000_000_000.0) + "T";
        }
        if (value >= 1_000_000_000.0) {
            return trimZeros(value / 1_000_000_000.0) + "G";
        }
        if (value >= 1_000_000.0) {
            return trimZeros(value / 1_000_000.0) + "M";
        }
        if (value >= 1_000.0) {
            return trimZeros(value / 1_000.0) + "K";
        }
        return Long.toString(Math.round(value));
    }

    private static String trimZeros(double val) {
        String s = String.format(Locale.ROOT, "%.2f", val);
        while (s.contains(".") && (s.endsWith("0") || s.endsWith("."))) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
