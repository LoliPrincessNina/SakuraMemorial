package com.sakurarina.sakuramemorial.block;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * 7-tier Sakura Memorial Energy Cells, scaling 16× per tier from AE2 Dense Energy Cell (1.6M AE),
 * with Genesis capped at exact 8E AE (stored internally as exact {@code long}):
 * <ul>
 *   <li>T1 Sakura     ({@code energy_cell_sakura}):     25.6 M AE</li>
 *   <li>T2 Glacial    ({@code energy_cell_glacial}):    409.6 M AE</li>
 *   <li>T3 Astral     ({@code energy_cell_astral}):     6.5536 G AE</li>
 *   <li>T4 Memorial   ({@code energy_cell_memorial}):   104.8576 G AE</li>
 *   <li>T5 Miracle    ({@code energy_cell_miracle}):    1.6777216 T AE</li>
 *   <li>T6 Fathomless ({@code energy_cell_fathomless}): 26.8435456 T AE</li>
 *   <li>T7 Genesis    ({@code energy_cell_genesis}):    8 E AE</li>
 * </ul>
 */
public enum SakuraEnergyCellTier {
    SAKURA("energy_cell_sakura", 25_600_000L, 200),
    GLACIAL("energy_cell_glacial", 409_600_000L, 210),
    ASTRAL("energy_cell_astral", 6_553_600_000L, 220),
    MEMORIAL("energy_cell_memorial", 104_857_600_000L, 230),
    MIRACLE("energy_cell_miracle", 1_677_721_600_000L, 240),
    FATHOMLESS("energy_cell_fathomless", 26_843_545_600_000L, 250),
    GENESIS("energy_cell_genesis", 8_000_000_000_000_000_000L, 260);

    private final String id;
    private final long maxPower;
    private final int priority;
    private Supplier<? extends Block> blockSupplier;

    SakuraEnergyCellTier(String id, long maxPower, int priority) {
        this.id = id;
        this.maxPower = maxPower;
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public long getMaxPowerLong() {
        return maxPower;
    }

    public double getMaxPower() {
        return (double) maxPower;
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

    public static String formatEnergyLong(long value) {
        if (value >= 1_000_000_000_000_000_000L) {
            return trimZeros(value / 1_000_000_000_000_000_000.0) + "E";
        }
        if (value >= 1_000_000_000_000_000L) {
            return trimZeros(value / 1_000_000_000_000_000.0) + "P";
        }
        if (value >= 1_000_000_000_000L) {
            return trimZeros(value / 1_000_000_000_000.0) + "T";
        }
        if (value >= 1_000_000_000L) {
            return trimZeros(value / 1_000_000_000.0) + "G";
        }
        if (value >= 1_000_000L) {
            return trimZeros(value / 1_000_000.0) + "M";
        }
        if (value >= 1_000L) {
            return trimZeros(value / 1_000.0) + "K";
        }
        return Long.toString(value);
    }

    public static String formatEnergyDouble(double value) {
        if (value >= 1_000_000_000_000_000_000.0) {
            return trimZeros(value / 1_000_000_000_000_000_000.0) + "E";
        }
        if (value >= 1_000_000_000_000_000.0) {
            return trimZeros(value / 1_000_000_000_000_000.0) + "P";
        }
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
