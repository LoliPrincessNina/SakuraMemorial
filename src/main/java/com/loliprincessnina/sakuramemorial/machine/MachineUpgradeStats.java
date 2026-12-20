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

    public static final long BASE_ENERGY_CAPACITY = 32_000L;
    public static final int BASE_ITEM_INPUT_LIMIT = 64;
    public static final int BASE_CATALYST_LIMIT = 1;
    public static final int BASE_FLUID_CAPACITY = 64_000;

    // Tier 8 (Infinite) caps
    public static final int MAX_SPEED_MULTIPLIER = 256;
    public static final double MAX_POWER_MULTIPLIER = 32.0;
    public static final int MAX_PARALLEL_COUNT = 65_536;
    public static final long MAX_ENERGY_CAPACITY = Long.MAX_VALUE;
    public static final int MAX_ITEM_INPUT_LIMIT = 65_536;
    public static final int MAX_CATALYST_LIMIT = 65_536;
    public static final int MAX_FLUID_CAPACITY = 16_384_000;

    /**
     * Draconic Evolution energy overdrive (Sakura Fabricator only).
     * Triggered when a Draconic fusion module sits in the function slot AND at least one
     * Ultimate Energy Card is installed in the general upgrade slots.
     * Index = module tier (0 Basic, 1 Wyvern, 2 Draconic, 3 Chaotic), values in AE.
     * Chaotic tier = 2 E AE = 4 E FE (1 AE = 2 FE), still safely below Long.MAX_VALUE (~9.22 E).
     */
    private static final long[] DRACONIC_ENERGY_CAPACITIES = {
            2_000_000_000_000L,             // Basic    : 2 T AE
            200_000_000_000_000L,           // Wyvern   : 200 T AE
            20_000_000_000_000_000L,        // Draconic : 20 P AE
            2_000_000_000_000_000_000L      // Chaotic  : 2 E AE
    };
    /** Default energy IO rate is 25% of capacity (50% with Absolute+ Energy Card, 100% with Infinite Energy Card). */
    public static long computeMaxIo(long energyCap, boolean hasAbsoluteOrHigherEnergy, boolean hasInfiniteEnergy) {
        if (energyCap <= 0L) {
            return 1L;
        }
        if (hasInfiniteEnergy) {
            return Math.max(1L, energyCap);
        }
        if (hasAbsoluteOrHigherEnergy) {
            return Math.max(1L, energyCap / 2L);
        }
        return Math.max(1L, energyCap / 4L);
    }

    public static final MachineUpgradeStats DEFAULT = new MachineUpgradeStats(
            false,
            1,
            false,
            1.0,
            1,
            BASE_ENERGY_CAPACITY,
            BASE_ENERGY_CAPACITY / 4L,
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
        return isAccelerationCard(item)
                || isEnergyCard(item)
                || isCapacityCard(item)
                || isParallelCard(item);
    }

    public static boolean isAccelerationCard(Item item) {
        return item == ModItems.BASIC_ACCELERATION_CARD.get()
                || item == ModItems.ADVANCED_ACCELERATION_CARD.get()
                || item == ModItems.ELITE_ACCELERATION_CARD.get()
                || item == ModItems.ULTIMATE_ACCELERATION_CARD.get()
                || item == ModItems.ABSOLUTE_ACCELERATION_CARD.get()
                || item == ModItems.SUPREME_ACCELERATION_CARD.get()
                || item == ModItems.COSMIC_ACCELERATION_CARD.get()
                || item == ModItems.INFINITE_ACCELERATION_CARD.get();
    }

    public static boolean isEnergyCard(Item item) {
        return item == ModItems.BASIC_ENERGY_CARD.get()
                || item == ModItems.ADVANCED_ENERGY_CARD.get()
                || item == ModItems.ELITE_ENERGY_CARD.get()
                || item == ModItems.ULTIMATE_ENERGY_CARD.get()
                || item == ModItems.ABSOLUTE_ENERGY_CARD.get()
                || item == ModItems.SUPREME_ENERGY_CARD.get()
                || item == ModItems.COSMIC_ENERGY_CARD.get()
                || item == ModItems.INFINITE_ENERGY_CARD.get();
    }

    public static boolean isCapacityCard(Item item) {
        return item == ModItems.BASIC_CAPACITY_CARD.get()
                || item == ModItems.ADVANCED_CAPACITY_CARD.get()
                || item == ModItems.ELITE_CAPACITY_CARD.get()
                || item == ModItems.ULTIMATE_CAPACITY_CARD.get()
                || item == ModItems.ABSOLUTE_CAPACITY_CARD.get()
                || item == ModItems.SUPREME_CAPACITY_CARD.get()
                || item == ModItems.COSMIC_CAPACITY_CARD.get()
                || item == ModItems.INFINITE_CAPACITY_CARD.get();
    }

    public static boolean isParallelCard(Item item) {
        return item == ModItems.BASIC_PARALLEL_CARD.get()
                || item == ModItems.ADVANCED_PARALLEL_CARD.get()
                || item == ModItems.ELITE_PARALLEL_CARD.get()
                || item == ModItems.ULTIMATE_PARALLEL_CARD.get()
                || item == ModItems.ABSOLUTE_PARALLEL_CARD.get()
                || item == ModItems.SUPREME_PARALLEL_CARD.get()
                || item == ModItems.COSMIC_PARALLEL_CARD.get()
                || item == ModItems.INFINITE_PARALLEL_CARD.get();
    }

    public static Set<ResourceLocation> getAllUpgradeIds() {
        return Set.of(
                ModItems.BASIC_ACCELERATION_CARD.getId(),
                ModItems.ADVANCED_ACCELERATION_CARD.getId(),
                ModItems.ELITE_ACCELERATION_CARD.getId(),
                ModItems.ULTIMATE_ACCELERATION_CARD.getId(),
                ModItems.ABSOLUTE_ACCELERATION_CARD.getId(),
                ModItems.SUPREME_ACCELERATION_CARD.getId(),
                ModItems.COSMIC_ACCELERATION_CARD.getId(),
                ModItems.INFINITE_ACCELERATION_CARD.getId(),
                ModItems.BASIC_ENERGY_CARD.getId(),
                ModItems.ADVANCED_ENERGY_CARD.getId(),
                ModItems.ELITE_ENERGY_CARD.getId(),
                ModItems.ULTIMATE_ENERGY_CARD.getId(),
                ModItems.ABSOLUTE_ENERGY_CARD.getId(),
                ModItems.SUPREME_ENERGY_CARD.getId(),
                ModItems.COSMIC_ENERGY_CARD.getId(),
                ModItems.INFINITE_ENERGY_CARD.getId(),
                ModItems.BASIC_CAPACITY_CARD.getId(),
                ModItems.ADVANCED_CAPACITY_CARD.getId(),
                ModItems.ELITE_CAPACITY_CARD.getId(),
                ModItems.ULTIMATE_CAPACITY_CARD.getId(),
                ModItems.ABSOLUTE_CAPACITY_CARD.getId(),
                ModItems.SUPREME_CAPACITY_CARD.getId(),
                ModItems.COSMIC_CAPACITY_CARD.getId(),
                ModItems.INFINITE_CAPACITY_CARD.getId(),
                ModItems.BASIC_PARALLEL_CARD.getId(),
                ModItems.ADVANCED_PARALLEL_CARD.getId(),
                ModItems.ELITE_PARALLEL_CARD.getId(),
                ModItems.ULTIMATE_PARALLEL_CARD.getId(),
                ModItems.ABSOLUTE_PARALLEL_CARD.getId(),
                ModItems.SUPREME_PARALLEL_CARD.getId(),
                ModItems.COSMIC_PARALLEL_CARD.getId(),
                ModItems.INFINITE_PARALLEL_CARD.getId(),
                ModItems.AE_OUTPUT_CARD.getId()
        );
    }

    /**
     * @return the overdrive energy capacity (AE) for a Draconic module tier, or -1 when the tier is invalid.
     */
    public static long draconicEnergyCapacity(int moduleTier) {
        if (moduleTier < 0 || moduleTier >= DRACONIC_ENERGY_CAPACITIES.length) {
            return -1L;
        }
        return DRACONIC_ENERGY_CAPACITIES[moduleTier];
    }

    public static boolean hasInfiniteEnergyCard(IItemHandler upgradeHandler) {
        for (int i = GENERAL_UPGRADE_START; i < Math.min(TOTAL_UPGRADE_SLOTS, upgradeHandler.getSlots()); i++) {
            ItemStack stack = upgradeHandler.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() == ModItems.INFINITE_ENERGY_CARD.get()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes stats and applies the Draconic energy overdrive when {@code draconicModuleTier >= 0}
     * and at least one Paradox Infinite Energy Card is installed.
     */
    public static MachineUpgradeStats compute(IItemHandler upgradeHandler, int draconicModuleTier) {
        MachineUpgradeStats base = compute(upgradeHandler);
        long overdriveCap = draconicEnergyCapacity(draconicModuleTier);
        if (overdriveCap <= 0L || !hasInfiniteEnergyCard(upgradeHandler)) {
            return base;
        }
        long cap = Math.max(base.energyCapacity(), overdriveCap);
        return base.withEnergy(cap, computeMaxIo(cap, true, true));
    }

    public MachineUpgradeStats withEnergy(long newCapacity, long newMaxIo) {
        return new MachineUpgradeStats(
                hasAeOutput, speedMultiplier, forceOneTick, powerMultiplier, parallelCount,
                Math.max(0L, newCapacity), Math.max(1L, newMaxIo),
                itemInputLimit, catalystLimit, fluidCapacity
        );
    }

    /** Overflow-safe multiplication for non-negative energy math; clamps to Long.MAX_VALUE. */
    public static long saturatedMultiply(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        long hi = Math.multiplyHigh(a, b);
        long lo = a * b;
        if (hi != 0L || lo < 0L) {
            return Long.MAX_VALUE;
        }
        return lo;
    }

    /** Overflow-safe addition for non-negative energy math; clamps to Long.MAX_VALUE. */
    public static long saturatedAdd(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0L) {
            return a > 0L ? Long.MAX_VALUE : Long.MIN_VALUE;
        }
        return r;
    }

    // Per-tier upgrade values (index 0 = T1 Basic .. index 7 = T8 Infinite)
    private static final int[] SPEED_TIER_VALUES = {2, 4, 8, 16, 32, 64, 128, MAX_SPEED_MULTIPLIER};
    private static final double[] POWER_TIER_VALUES = {1.5, 2.0, 4.0, 6.0, 10.0, 16.0, 24.0, MAX_POWER_MULTIPLIER};
    private static final int[] PARALLEL_TIER_VALUES = {4, 16, 64, 256, 1_024, 4_096, 16_384, MAX_PARALLEL_COUNT};
    private static final long[] ENERGY_TIER_VALUES = {
            256_000L,
            2_048_000L,
            16_384_000L,
            131_072_000L,
            1_048_576_000L,
            8_388_608_000L,
            67_108_864_000L,
            536_870_912_000L
    };
    private static final int[] ITEM_LIMIT_TIER_VALUES = {128, 256, 1_024, 2_048, 8_192, 16_384, 32_768, MAX_ITEM_INPUT_LIMIT};
    private static final int[] CATALYST_LIMIT_TIER_VALUES = {4, 16, 64, 256, 1_024, 4_096, 16_384, MAX_CATALYST_LIMIT};
    private static final int[] FLUID_CAP_TIER_VALUES = {
            128_000, 256_000, 512_000, 1_024_000, 2_048_000, 4_096_000, 8_192_000, MAX_FLUID_CAPACITY
    };

    private static int getAccelerationTier(Item item) {
        if (item == ModItems.BASIC_ACCELERATION_CARD.get()) return 0;
        if (item == ModItems.ADVANCED_ACCELERATION_CARD.get()) return 1;
        if (item == ModItems.ELITE_ACCELERATION_CARD.get()) return 2;
        if (item == ModItems.ULTIMATE_ACCELERATION_CARD.get()) return 3;
        if (item == ModItems.ABSOLUTE_ACCELERATION_CARD.get()) return 4;
        if (item == ModItems.SUPREME_ACCELERATION_CARD.get()) return 5;
        if (item == ModItems.COSMIC_ACCELERATION_CARD.get()) return 6;
        if (item == ModItems.INFINITE_ACCELERATION_CARD.get()) return 7;
        return -1;
    }

    private static int getParallelTier(Item item) {
        if (item == ModItems.BASIC_PARALLEL_CARD.get()) return 0;
        if (item == ModItems.ADVANCED_PARALLEL_CARD.get()) return 1;
        if (item == ModItems.ELITE_PARALLEL_CARD.get()) return 2;
        if (item == ModItems.ULTIMATE_PARALLEL_CARD.get()) return 3;
        if (item == ModItems.ABSOLUTE_PARALLEL_CARD.get()) return 4;
        if (item == ModItems.SUPREME_PARALLEL_CARD.get()) return 5;
        if (item == ModItems.COSMIC_PARALLEL_CARD.get()) return 6;
        if (item == ModItems.INFINITE_PARALLEL_CARD.get()) return 7;
        return -1;
    }

    private static int getEnergyTier(Item item) {
        if (item == ModItems.BASIC_ENERGY_CARD.get()) return 0;
        if (item == ModItems.ADVANCED_ENERGY_CARD.get()) return 1;
        if (item == ModItems.ELITE_ENERGY_CARD.get()) return 2;
        if (item == ModItems.ULTIMATE_ENERGY_CARD.get()) return 3;
        if (item == ModItems.ABSOLUTE_ENERGY_CARD.get()) return 4;
        if (item == ModItems.SUPREME_ENERGY_CARD.get()) return 5;
        if (item == ModItems.COSMIC_ENERGY_CARD.get()) return 6;
        if (item == ModItems.INFINITE_ENERGY_CARD.get()) return 7;
        return -1;
    }

    private static int getCapacityTier(Item item) {
        if (item == ModItems.BASIC_CAPACITY_CARD.get()) return 0;
        if (item == ModItems.ADVANCED_CAPACITY_CARD.get()) return 1;
        if (item == ModItems.ELITE_CAPACITY_CARD.get()) return 2;
        if (item == ModItems.ULTIMATE_CAPACITY_CARD.get()) return 3;
        if (item == ModItems.ABSOLUTE_CAPACITY_CARD.get()) return 4;
        if (item == ModItems.SUPREME_CAPACITY_CARD.get()) return 5;
        if (item == ModItems.COSMIC_CAPACITY_CARD.get()) return 6;
        if (item == ModItems.INFINITE_CAPACITY_CARD.get()) return 7;
        return -1;
    }

    /**
     * Stacks multiple upgrade cards additively, capping both each tier's combined contribution
     * and the overall total so they never exceed the effect of a single card of the next tier.
     */
    private static int sumAdditiveCappedByNextTier(int[] counts, int[] tierValues) {
        int maxTier = -1;
        long total = 0L;
        int lastIdx = tierValues.length - 1;
        for (int t = 0; t < tierValues.length; t++) {
            if (counts[t] <= 0) {
                continue;
            }
            maxTier = t;
            long tierCap = tierValues[Math.min(t + 1, lastIdx)];
            long tierSum = Math.min((long) counts[t] * tierValues[t], tierCap);
            total += tierSum;
        }
        if (maxTier < 0) {
            return 0;
        }
        long overallCap = tierValues[Math.min(maxTier + 1, lastIdx)];
        return (int) Math.min(total, overallCap);
    }

    private static long sumAdditiveCappedByNextTierLong(int[] counts, long[] tierValues) {
        int maxTier = -1;
        long total = 0L;
        int lastIdx = tierValues.length - 1;
        for (int t = 0; t < tierValues.length; t++) {
            if (counts[t] <= 0) {
                continue;
            }
            maxTier = t;
            long tierCap = tierValues[Math.min(t + 1, lastIdx)];
            long tierSum = Math.min(saturatedMultiply(tierValues[t], counts[t]), tierCap);
            total = saturatedAdd(total, tierSum);
        }
        if (maxTier < 0) {
            return 0L;
        }
        long overallCap = tierValues[Math.min(maxTier + 1, lastIdx)];
        return Math.min(total, overallCap);
    }

    private static double sumAdditiveCappedByNextTierDouble(int[] counts, double[] tierValues) {
        int maxTier = -1;
        double total = 0.0;
        int lastIdx = tierValues.length - 1;
        for (int t = 0; t < tierValues.length; t++) {
            if (counts[t] <= 0) {
                continue;
            }
            maxTier = t;
            double tierCap = tierValues[Math.min(t + 1, lastIdx)];
            double tierSum = Math.min(counts[t] * tierValues[t], tierCap);
            total += tierSum;
        }
        if (maxTier < 0) {
            return 0.0;
        }
        double overallCap = tierValues[Math.min(maxTier + 1, lastIdx)];
        return Math.min(total, overallCap);
    }

    public static MachineUpgradeStats compute(IItemHandler upgradeHandler) {
        boolean aeOutput = upgradeHandler.getSlots() > AE_OUTPUT_SLOT
                && isAeOutputCard(upgradeHandler.getStackInSlot(AE_OUTPUT_SLOT));

        int[] accelCounts = new int[8];
        int[] parallelCounts = new int[8];
        int[] energyCounts = new int[8];
        int[] capacityCounts = new int[8];

        for (int i = GENERAL_UPGRADE_START; i < Math.min(TOTAL_UPGRADE_SLOTS, upgradeHandler.getSlots()); i++) {
            ItemStack stack = upgradeHandler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            int count = Math.max(1, stack.getCount());

            int accelTier = getAccelerationTier(item);
            if (accelTier >= 0) {
                accelCounts[accelTier] += count;
            }
            int parallelTier = getParallelTier(item);
            if (parallelTier >= 0) {
                parallelCounts[parallelTier] += count;
            }
            int energyTier = getEnergyTier(item);
            if (energyTier >= 0) {
                energyCounts[energyTier] += count;
            }
            int capacityTier = getCapacityTier(item);
            if (capacityTier >= 0) {
                capacityCounts[capacityTier] += count;
            }
        }

        // Each Energy Card offsets the energy penalty of 1 Acceleration Card of the exact same tier
        int[] powerAccelCounts = new int[8];
        for (int t = 0; t < 8; t++) {
            powerAccelCounts[t] = Math.max(0, accelCounts[t] - energyCounts[t]);
        }

        boolean hasInfiniteSpeed = accelCounts[7] > 0;
        boolean hasUnmitigatedInfinitePenalty = powerAccelCounts[7] > 0;
        int speedSum = sumAdditiveCappedByNextTier(accelCounts, SPEED_TIER_VALUES);
        double powerSum = sumAdditiveCappedByNextTierDouble(powerAccelCounts, POWER_TIER_VALUES);
        int parallelSum = sumAdditiveCappedByNextTier(parallelCounts, PARALLEL_TIER_VALUES);
        long energyCapSum = sumAdditiveCappedByNextTierLong(energyCounts, ENERGY_TIER_VALUES);
        int itemLimitSum = sumAdditiveCappedByNextTier(capacityCounts, ITEM_LIMIT_TIER_VALUES);
        int catLimitSum = sumAdditiveCappedByNextTier(capacityCounts, CATALYST_LIMIT_TIER_VALUES);
        int fluidCapSum = sumAdditiveCappedByNextTier(capacityCounts, FLUID_CAP_TIER_VALUES);

        int speedMult = hasInfiniteSpeed
                ? MAX_SPEED_MULTIPLIER
                : (speedSum > 0 ? Math.min(MAX_SPEED_MULTIPLIER, speedSum) : 1);
        boolean forceOneTick = hasInfiniteSpeed;
        double powerMult = hasUnmitigatedInfinitePenalty
                ? MAX_POWER_MULTIPLIER
                : (powerSum > 0.0 ? Math.min(MAX_POWER_MULTIPLIER, powerSum) : 1.0);

        int parallel = parallelSum > 0 ? Math.min(MAX_PARALLEL_COUNT, parallelSum) : 1;

        long energyCap = energyCapSum > 0L ? energyCapSum : BASE_ENERGY_CAPACITY;
        boolean hasInfiniteEnergy = energyCounts[7] > 0;
        boolean hasAbsoluteOrHigherEnergy = hasInfiniteEnergy
                || energyCounts[4] > 0 || energyCounts[5] > 0 || energyCounts[6] > 0;
        long maxIo = computeMaxIo(energyCap, hasAbsoluteOrHigherEnergy, hasInfiniteEnergy);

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
        if (value >= 1_000_000_000_000_000_000L) {
            return formatDecimal(value / 1_000_000_000_000_000_000.0) + "E";
        }
        if (value >= 1_000_000_000_000_000L) {
            return formatDecimal(value / 1_000_000_000_000_000.0) + "P";
        }
        if (value >= 1_000_000_000_000L) {
            return formatDecimal(value / 1_000_000_000_000.0) + "T";
        }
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
            return Long.toString((long) Math.floor(val));
        }
        String s = String.format(java.util.Locale.ROOT, "%.1f", val);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }
}
