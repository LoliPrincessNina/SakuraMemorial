package com.loliprincessnina.sakuramemorial.machine;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Set;

/**
 * Computes effective machine stats from the 1 + 4 upgrade slots:
 * - Slot 0: Dedicated AE Output Card slot
 * - Slots 1..4: General upgrade slots (Acceleration, Parallel, Energy, Capacity)
 */
public record MachineUpgradeStats(
        boolean hasAeOutput,
        int speedMultiplier,
        boolean forceOneTick,
        double powerMultiplier,
        int parallelCount,
        long energyCapacity,
        long maxEnergyIo,
        int itemInputLimit,
        int catalystLimit,
        int fluidCapacity
) {
    public static final int AE_OUTPUT_SLOT = 0;
    public static final int GENERAL_UPGRADE_START = 1;
    public static final int TOTAL_UPGRADE_SLOTS = 5; // 1 + 4

    public static final long BASE_ENERGY_CAPACITY = 16_000L;
    public static final int BASE_ITEM_INPUT_LIMIT = 64;
    public static final int BASE_CATALYST_LIMIT = 1;
    public static final int BASE_FLUID_CAPACITY = 64_000;

    // Single Ultimate card caps (stacked non-Ultimate cards never exceed these ceilings)
    public static final int MAX_SPEED_MULTIPLIER = 128;
    public static final double MAX_POWER_MULTIPLIER = 32.0;
    public static final int MAX_PARALLEL_COUNT = 256;
    public static final long MAX_ENERGY_CAPACITY = 256_000_000L;
    public static final int MAX_ITEM_INPUT_LIMIT = 8_192;
    public static final int MAX_CATALYST_LIMIT = 256;
    public static final int MAX_FLUID_CAPACITY = 8_192_000;

    public static final MachineUpgradeStats DEFAULT = new MachineUpgradeStats(
            false,
            1,
            false,
            1.0,
            1,
            BASE_ENERGY_CAPACITY,
            500L,
            BASE_ITEM_INPUT_LIMIT,
            BASE_CATALYST_LIMIT,
            BASE_FLUID_CAPACITY
    );

    public static boolean isAeOutputCard(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.AE_OUTPUT_CARD.get());
    }

    public static boolean isGeneralUpgradeCard(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == ModItems.ACCELERATION_CARD.get()
                || item == ModItems.ADVANCED_ACCELERATION_CARD.get()
                || item == ModItems.ELITE_ACCELERATION_CARD.get()
                || item == ModItems.ULTIMATE_ACCELERATION_CARD.get()
                || item == ModItems.ENERGY_CARD.get()
                || item == ModItems.ADVANCED_ENERGY_CARD.get()
                || item == ModItems.ELITE_ENERGY_CARD.get()
                || item == ModItems.ULTIMATE_ENERGY_CARD.get()
                || item == ModItems.CAPACITY_CARD.get()
                || item == ModItems.ADVANCED_CAPACITY_CARD.get()
                || item == ModItems.ELITE_CAPACITY_CARD.get()
                || item == ModItems.ULTIMATE_CAPACITY_CARD.get()
                || item == ModItems.PARALLEL_CARD.get()
                || item == ModItems.ADVANCED_PARALLEL_CARD.get()
                || item == ModItems.ELITE_PARALLEL_CARD.get()
                || item == ModItems.ULTIMATE_PARALLEL_CARD.get();
    }

    public static Set<ResourceLocation> getAllUpgradeIds() {
        return Set.of(
                ModItems.ACCELERATION_CARD.getId(),
                ModItems.ADVANCED_ACCELERATION_CARD.getId(),
                ModItems.ELITE_ACCELERATION_CARD.getId(),
                ModItems.ULTIMATE_ACCELERATION_CARD.getId(),
                ModItems.ENERGY_CARD.getId(),
                ModItems.ADVANCED_ENERGY_CARD.getId(),
                ModItems.ELITE_ENERGY_CARD.getId(),
                ModItems.ULTIMATE_ENERGY_CARD.getId(),
                ModItems.CAPACITY_CARD.getId(),
                ModItems.ADVANCED_CAPACITY_CARD.getId(),
                ModItems.ELITE_CAPACITY_CARD.getId(),
                ModItems.ULTIMATE_CAPACITY_CARD.getId(),
                ModItems.PARALLEL_CARD.getId(),
                ModItems.ADVANCED_PARALLEL_CARD.getId(),
                ModItems.ELITE_PARALLEL_CARD.getId(),
                ModItems.ULTIMATE_PARALLEL_CARD.getId(),
                ModItems.AE_OUTPUT_CARD.getId()
        );
    }

    public static MachineUpgradeStats compute(IItemHandler upgradeHandler) {
        boolean aeOutput = upgradeHandler.getSlots() > AE_OUTPUT_SLOT
                && isAeOutputCard(upgradeHandler.getStackInSlot(AE_OUTPUT_SLOT));

        boolean hasUltimateSpeed = false;
        int speedSum = 0;
        double powerSum = 0.0;
        int parallelSum = 0;
        long energyCapSum = 0L;
        int itemLimitSum = 0;
        int catLimitSum = 0;
        int fluidCapSum = 0;

        for (int i = GENERAL_UPGRADE_START; i < Math.min(TOTAL_UPGRADE_SLOTS, upgradeHandler.getSlots()); i++) {
            ItemStack stack = upgradeHandler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            int count = Math.max(1, stack.getCount());

            // Acceleration (additive across slots, capped at single Ultimate card)
            if (item == ModItems.ULTIMATE_ACCELERATION_CARD.get()) {
                hasUltimateSpeed = true;
                speedSum = MAX_SPEED_MULTIPLIER;
                powerSum = MAX_POWER_MULTIPLIER;
            } else if (item == ModItems.ELITE_ACCELERATION_CARD.get()) {
                speedSum += 32 * count;
                powerSum += 12.0 * count;
            } else if (item == ModItems.ADVANCED_ACCELERATION_CARD.get()) {
                speedSum += 8 * count;
                powerSum += 4.0 * count;
            } else if (item == ModItems.ACCELERATION_CARD.get()) {
                speedSum += 2 * count;
                powerSum += 1.5 * count;
            }

            // Parallel (additive across slots, capped at 256)
            if (item == ModItems.ULTIMATE_PARALLEL_CARD.get()) {
                parallelSum += 256 * count;
            } else if (item == ModItems.ELITE_PARALLEL_CARD.get()) {
                parallelSum += 64 * count;
            } else if (item == ModItems.ADVANCED_PARALLEL_CARD.get()) {
                parallelSum += 16 * count;
            } else if (item == ModItems.PARALLEL_CARD.get()) {
                parallelSum += 4 * count;
            }

            // Energy (additive across slots, capped at 256M AE)
            if (item == ModItems.ULTIMATE_ENERGY_CARD.get()) {
                energyCapSum += 256_000_000L * count;
            } else if (item == ModItems.ELITE_ENERGY_CARD.get()) {
                energyCapSum += 32_000_000L * count;
            } else if (item == ModItems.ADVANCED_ENERGY_CARD.get()) {
                energyCapSum += 4_000_000L * count;
            } else if (item == ModItems.ENERGY_CARD.get()) {
                energyCapSum += 400_000L * count;
            }

            // Capacity (additive across slots, capped at 8,192 / 256 / 8,192,000 mB)
            if (item == ModItems.ULTIMATE_CAPACITY_CARD.get()) {
                itemLimitSum += 8_192 * count;
                catLimitSum += 256 * count;
                fluidCapSum += 8_192_000 * count;
            } else if (item == ModItems.ELITE_CAPACITY_CARD.get()) {
                itemLimitSum += 2_048 * count;
                catLimitSum += 64 * count;
                fluidCapSum += 2_048_000 * count;
            } else if (item == ModItems.ADVANCED_CAPACITY_CARD.get()) {
                itemLimitSum += 512 * count;
                catLimitSum += 16 * count;
                fluidCapSum += 512_000 * count;
            } else if (item == ModItems.CAPACITY_CARD.get()) {
                itemLimitSum += 128 * count;
                catLimitSum += 4 * count;
                fluidCapSum += 128_000 * count;
            }
        }

        int speedMult = hasUltimateSpeed
                ? MAX_SPEED_MULTIPLIER
                : (speedSum > 0 ? Math.min(MAX_SPEED_MULTIPLIER, speedSum) : 1);
        boolean forceOneTick = hasUltimateSpeed;
        double powerMult = hasUltimateSpeed
                ? MAX_POWER_MULTIPLIER
                : (powerSum > 0.0 ? Math.min(MAX_POWER_MULTIPLIER, powerSum) : 1.0);

        int parallel = parallelSum > 0 ? Math.min(MAX_PARALLEL_COUNT, parallelSum) : 1;

        long energyCap = energyCapSum > 0L ? Math.min(MAX_ENERGY_CAPACITY, energyCapSum) : BASE_ENERGY_CAPACITY;
        long maxIo = energyCapSum > 0L ? Math.max(1L, energyCap / 100L) : 500L;

        int itemLimit = itemLimitSum > 0 ? Math.min(MAX_ITEM_INPUT_LIMIT, itemLimitSum) : BASE_ITEM_INPUT_LIMIT;
        int catLimit = catLimitSum > 0 ? Math.min(MAX_CATALYST_LIMIT, catLimitSum) : BASE_CATALYST_LIMIT;
        int fluidCap = fluidCapSum > 0 ? Math.min(MAX_FLUID_CAPACITY, fluidCapSum) : BASE_FLUID_CAPACITY;

        return new MachineUpgradeStats(
                aeOutput,
                speedMult,
                forceOneTick,
                powerMult,
                parallel,
                energyCap,
                maxIo,
                itemLimit,
                catLimit,
                fluidCap
        );
    }

    public int effectiveDuration(int baseDuration) {
        if (forceOneTick) {
            return 1;
        }
        return Math.max(1, (int) Math.ceil(baseDuration / (double) speedMultiplier));
    }

    public double effectiveEnergy(double baseEnergy, int batchCount) {
        return baseEnergy * powerMultiplier * Math.max(1, batchCount);
    }

    public static String formatCompactNumber(long value) {
        if (value >= 1_000_000_000L) {
            return formatDecimal(value / 1_000_000_000.0) + "G";
        }
        if (value >= 1_000_000L) {
            return formatDecimal(value / 1_000_000.0) + "M";
        }
        if (value >= 1_000L) {
            return formatDecimal(value / 1_000.0) + "K";
        }
        return Long.toString(value);
    }

    private static String formatDecimal(double val) {
        if (val >= 100.0) {
            return Integer.toString((int) Math.floor(val));
        }
        String s = String.format(java.util.Locale.ROOT, "%.1f", val);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }
}
