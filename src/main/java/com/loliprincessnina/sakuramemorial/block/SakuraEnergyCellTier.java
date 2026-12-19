package com.loliprincessnina.sakuramemorial.block;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * 8-tier Sakura Memorial Energy Cells, scaling 8x per tier from AE2 Dense Energy Cell (1.6M AE):
 * - T1 Basic:    12.8 M AE
 * - T2 Advanced: 102.4 M AE
 * - T3 Elite:    819.2 M AE
 * - T4 Ultimate: 6.5536 G AE
 * - T5 Absolute: 52.4288 G AE
 * - T6 Supreme:  419.4304 G AE
 * - T7 Cosmic:   3.3554432 T AE
 * - T8 Infinite: 26.8435456 T AE
 */
public enum SakuraEnergyCellTier {
    BASIC("basic_sakura_memorial_energy_cell", 12_800_000.0, 200),
    ADVANCED("advanced_sakura_memorial_energy_cell", 102_400_000.0, 210),
    ELITE("elite_sakura_memorial_energy_cell", 819_200_000.0, 220),
    ULTIMATE("ultimate_sakura_memorial_energy_cell", 6_553_600_000.0, 230),
    ABSOLUTE("absolute_sakura_memorial_energy_cell", 52_428_800_000.0, 240),
    SUPREME("supreme_sakura_memorial_energy_cell", 419_430_400_000.0, 250),
    COSMIC("cosmic_sakura_memorial_energy_cell", 3_355_443_200_000.0, 260),
    INFINITE("infinite_sakura_memorial_energy_cell", 26_843_545_600_000.0, 270);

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
