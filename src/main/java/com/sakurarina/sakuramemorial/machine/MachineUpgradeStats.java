package com.sakurarina.sakuramemorial.machine;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Set;

/**
 * Computes effective machine stats from the 1 + 4 upgrade slots across the 7 formal tiers:
 * Sakura (0) -> Glacial (1) -> Astral (2) -> Memorial (3) -> Miracle (4) -> Fathomless (5) -> Genesis (6).
 * <ul>
 *   <li>Acceleration cards add NO energy penalty (powerMultiplier is always 1.0).</li>
 *   <li>Genesis Acceleration Card forces 1 tick and enables 4x output (exempting Genesis &amp; Creative items).</li>
 *   <li>Genesis Parallel Card grants effectively unlimited parallelism.</li>
 *   <li>Genesis Energy Card grants exact 8E AE storage and 100% IO.</li>
 *   <li>Capacity Cards scale item/catalyst/fluid limits up to 2,000,000,000.</li>
 *   <li>Draconic Evolution energy overdrive special case removed.</li>
 * </ul>
 */
public record MachineUpgradeStats(
        boolean hasAeOutput,
        int speedMultiplier,
        boolean forceOneTick,
        boolean genesisOutputMultiplier,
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
    public static final long GENESIS_ENERGY_CAPACITY = 8_000_000_000_000_000_000L; // 8E exact
    public static final int BASE_ITEM_INPUT_LIMIT = 64;
    public static final int BASE_CATALYST_LIMIT = 1;
    public static final int BASE_FLUID_CAPACITY = 64_000;

    public static final int MAX_SPEED_MULTIPLIER = 32;
    public static final int MAX_PARALLEL_COUNT = Integer.MAX_VALUE;
    public static final int CAP_TWO_BILLION = 2_000_000_000;
    public static final int MAX_ITEM_INPUT_LIMIT = CAP_TWO_BILLION;
    public static final int MAX_CATALYST_LIMIT = CAP_TWO_BILLION;
    public static final int MAX_FLUID_CAPACITY = CAP_TWO_BILLION;

    /**
     * Energy IO ratios:
     * Sakura &amp; Glacial: 25%, Astral &amp; Memorial: 50%, Miracle &amp; Fathomless: 75%, Genesis: 100%.
     */
    public static long computeMaxIoByTier(long energyCap, int highestEnergyTier) {
        if (energyCap <= 0L) {
            return 1L;
        }
        return switch (highestEnergyTier) {
            case 6 -> Math.max(1L, energyCap); // 100%
            case 4, 5 -> Math.max(1L, (energyCap / 4L) * 3L); // 75% (overflow-safe)
            case 2, 3 -> Math.max(1L, energyCap / 2L); // 50%
            default -> Math.max(1L, energyCap / 4L); // 25%
        };
    }

    public static final MachineUpgradeStats DEFAULT = new MachineUpgradeStats(
            false,
            1,
            false,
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
        return getAccelerationTier(item) >= 0;
    }

    public static boolean isEnergyCard(Item item) {
        return getEnergyTier(item) >= 0;
    }

    public static boolean isCapacityCard(Item item) {
        return getCapacityTier(item) >= 0;
    }

    public static boolean isParallelCard(Item item) {
        return getParallelTier(item) >= 0;
    }

    public static Set<ResourceLocation> getAllUpgradeIds() {
        return Set.of(
                ModItems.SAKURA_ACCELERATION_CARD.getId(),
                ModItems.GLACIAL_ACCELERATION_CARD.getId(),
                ModItems.ASTRAL_ACCELERATION_CARD.getId(),
                ModItems.MEMORIAL_ACCELERATION_CARD.getId(),
                ModItems.MIRACLE_ACCELERATION_CARD.getId(),
                ModItems.FATHOMLESS_ACCELERATION_CARD.getId(),
                ModItems.GENESIS_ACCELERATION_CARD.getId(),
                ModItems.SAKURA_ENERGY_CARD.getId(),
                ModItems.GLACIAL_ENERGY_CARD.getId(),
                ModItems.ASTRAL_ENERGY_CARD.getId(),
                ModItems.MEMORIAL_ENERGY_CARD.getId(),
                ModItems.MIRACLE_ENERGY_CARD.getId(),
                ModItems.FATHOMLESS_ENERGY_CARD.getId(),
                ModItems.GENESIS_ENERGY_CARD.getId(),
                ModItems.SAKURA_CAPACITY_CARD.getId(),
                ModItems.GLACIAL_CAPACITY_CARD.getId(),
                ModItems.ASTRAL_CAPACITY_CARD.getId(),
                ModItems.MEMORIAL_CAPACITY_CARD.getId(),
                ModItems.MIRACLE_CAPACITY_CARD.getId(),
                ModItems.FATHOMLESS_CAPACITY_CARD.getId(),
                ModItems.GENESIS_CAPACITY_CARD.getId(),
                ModItems.SAKURA_PARALLEL_CARD.getId(),
                ModItems.GLACIAL_PARALLEL_CARD.getId(),
                ModItems.ASTRAL_PARALLEL_CARD.getId(),
                ModItems.MEMORIAL_PARALLEL_CARD.getId(),
                ModItems.MIRACLE_PARALLEL_CARD.getId(),
                ModItems.FATHOMLESS_PARALLEL_CARD.getId(),
                ModItems.GENESIS_PARALLEL_CARD.getId(),
                ModItems.AE_OUTPUT_CARD.getId()
        );
    }

    /** Backwards-compatible overload (Draconic Evolution energy overdrive removed). */
    public static MachineUpgradeStats compute(IItemHandler upgradeHandler, int unusedDraconicModuleTier) {
        return compute(upgradeHandler);
    }

    public MachineUpgradeStats withEnergy(long newCapacity, long newMaxIo) {
        return new MachineUpgradeStats(
                hasAeOutput, speedMultiplier, forceOneTick, genesisOutputMultiplier, powerMultiplier, parallelCount,
                Math.max(0L, newCapacity), Math.max(1L, newMaxIo),
                itemInputLimit, catalystLimit, fluidCapacity
        );
    }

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

    public static long saturatedAdd(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0L) {
            return a > 0L ? Long.MAX_VALUE : Long.MIN_VALUE;
        }
        return r;
    }

    // 7 formal tiers (0 = Sakura .. 6 = Genesis)
    private static final int[] SPEED_TIER_VALUES = {2, 4, 8, 16, 32, 32, 32};
    private static final int[] PARALLEL_TIER_VALUES = {16, 64, 256, 1_024, 4_096, 16_384, MAX_PARALLEL_COUNT};
    private static final long[] ENERGY_TIER_VALUES = {
            BASE_ENERGY_CAPACITY * 16L,             // Sakura:     512,000
            BASE_ENERGY_CAPACITY * 256L,            // Glacial:    8,192,000
            BASE_ENERGY_CAPACITY * 4_096L,          // Astral:     131,072,000
            BASE_ENERGY_CAPACITY * 65_536L,         // Memorial:   2,097,152,000
            BASE_ENERGY_CAPACITY * 1_048_576L,      // Miracle:    33,554,432,000
            BASE_ENERGY_CAPACITY * 16_777_216L,     // Fathomless: 536,870,912,000
            GENESIS_ENERGY_CAPACITY                 // Genesis:    8,000,000,000,000,000,000 (8E)
    };
    private static final int[] CAPACITY_MULT_VALUES = {4, 16, 64, 256, 1_024, 262_144, CAP_TWO_BILLION};

    private static int[] buildCapTable(int base) {
        int[] out = new int[CAPACITY_MULT_VALUES.length];
        for (int i = 0; i < CAPACITY_MULT_VALUES.length; i++) {
            long val = (long) base * CAPACITY_MULT_VALUES[i];
            out[i] = (int) Math.min(CAP_TWO_BILLION, val);
        }
        return out;
    }

    private static final int[] ITEM_LIMIT_TIER_VALUES = buildCapTable(BASE_ITEM_INPUT_LIMIT);
    private static final int[] CATALYST_LIMIT_TIER_VALUES = buildCapTable(BASE_CATALYST_LIMIT);
    private static final int[] FLUID_CAP_TIER_VALUES = buildCapTable(BASE_FLUID_CAPACITY);

    private static int getAccelerationTier(Item item) {
        if (item == ModItems.SAKURA_ACCELERATION_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_ACCELERATION_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_ACCELERATION_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_ACCELERATION_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_ACCELERATION_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_ACCELERATION_CARD.get()) return 5;
        if (item == ModItems.GENESIS_ACCELERATION_CARD.get()) return 6;
        return -1;
    }

    private static int getParallelTier(Item item) {
        if (item == ModItems.SAKURA_PARALLEL_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_PARALLEL_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_PARALLEL_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_PARALLEL_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_PARALLEL_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_PARALLEL_CARD.get()) return 5;
        if (item == ModItems.GENESIS_PARALLEL_CARD.get()) return 6;
        return -1;
    }

    private static int getEnergyTier(Item item) {
        if (item == ModItems.SAKURA_ENERGY_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_ENERGY_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_ENERGY_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_ENERGY_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_ENERGY_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_ENERGY_CARD.get()) return 5;
        if (item == ModItems.GENESIS_ENERGY_CARD.get()) return 6;
        return -1;
    }

    private static int getCapacityTier(Item item) {
        if (item == ModItems.SAKURA_CAPACITY_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_CAPACITY_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_CAPACITY_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_CAPACITY_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_CAPACITY_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_CAPACITY_CARD.get()) return 5;
        if (item == ModItems.GENESIS_CAPACITY_CARD.get()) return 6;
        return -1;
    }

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
            total = Math.min(CAP_TWO_BILLION, total + tierSum);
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

    public static MachineUpgradeStats compute(IItemHandler upgradeHandler) {
        boolean aeOutput = upgradeHandler.getSlots() > AE_OUTPUT_SLOT
                && isAeOutputCard(upgradeHandler.getStackInSlot(AE_OUTPUT_SLOT));

        int[] accelCounts = new int[7];
        int[] parallelCounts = new int[7];
        int[] energyCounts = new int[7];
        int[] capacityCounts = new int[7];

        for (int i = GENERAL_UPGRADE_START; i < Math.min(TOTAL_UPGRADE_SLOTS, upgradeHandler.getSlots()); i++) {
            ItemStack stack = upgradeHandler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            int count = Math.max(1, stack.getCount());

            int accelTier = getAccelerationTier(item);
            if (accelTier >= 0) accelCounts[accelTier] += count;
            int parallelTier = getParallelTier(item);
            if (parallelTier >= 0) parallelCounts[parallelTier] += count;
            int energyTier = getEnergyTier(item);
            if (energyTier >= 0) energyCounts[energyTier] += count;
            int capacityTier = getCapacityTier(item);
            if (capacityTier >= 0) capacityCounts[capacityTier] += count;
        }

        boolean forceOneTick = accelCounts[5] > 0 || accelCounts[6] > 0;
        boolean genesisOutputMult = accelCounts[6] > 0;
        int speedSum = sumAdditiveCappedByNextTier(accelCounts, SPEED_TIER_VALUES);
        int speedMult = forceOneTick ? MAX_SPEED_MULTIPLIER : (speedSum > 0 ? Math.min(MAX_SPEED_MULTIPLIER, speedSum) : 1);

        boolean unlimitedParallel = parallelCounts[6] > 0;
        int parallelSum = sumAdditiveCappedByNextTier(parallelCounts, PARALLEL_TIER_VALUES);
        int parallel = unlimitedParallel ? MAX_PARALLEL_COUNT : (parallelSum > 0 ? parallelSum : 1);

        int highestEnergyTier = -1;
        for (int t = 6; t >= 0; t--) {
            if (energyCounts[t] > 0) {
                highestEnergyTier = t;
                break;
            }
        }
        long energyCapSum = sumAdditiveCappedByNextTierLong(energyCounts, ENERGY_TIER_VALUES);
        long energyCap = energyCounts[6] > 0
                ? GENESIS_ENERGY_CAPACITY
                : (energyCapSum > 0L ? energyCapSum : BASE_ENERGY_CAPACITY);
        long maxIo = computeMaxIoByTier(energyCap, highestEnergyTier);

        int itemLimit = capacityCounts[6] > 0 ? CAP_TWO_BILLION
                : Math.max(BASE_ITEM_INPUT_LIMIT, sumAdditiveCappedByNextTier(capacityCounts, ITEM_LIMIT_TIER_VALUES));
        int catLimit = capacityCounts[6] > 0 ? CAP_TWO_BILLION
                : Math.max(BASE_CATALYST_LIMIT, sumAdditiveCappedByNextTier(capacityCounts, CATALYST_LIMIT_TIER_VALUES));
        int fluidCap = capacityCounts[6] > 0 ? CAP_TWO_BILLION
                : Math.max(BASE_FLUID_CAPACITY, sumAdditiveCappedByNextTier(capacityCounts, FLUID_CAP_TIER_VALUES));

        return new MachineUpgradeStats(
                aeOutput,
                speedMult,
                forceOneTick,
                genesisOutputMult,
                1.0, // acceleration cards no longer increase power consumption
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
        return baseEnergy * Math.max(1, batchCount);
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
        double rounded = Math.round(val * 10.0) / 10.0;
        if (rounded == Math.floor(rounded)) {
            return Long.toString((long) rounded);
        }
        return Double.toString(rounded);
    }
}
