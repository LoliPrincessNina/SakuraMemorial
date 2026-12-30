package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;

import java.math.BigInteger;
import java.util.Locale;

/**
 * Seven performance upgrade tiers (plus {@link #NONE} Blank Unit baseline) for the endgame
 * <b>Sakura Wonderland</b> (繁櫻幻夢仙境) molecular assembly matrix.
 * <ul>
 *   <li>Speed Cycle: {@code 200t → 100t → 50t → 25t → 10t → 5t → 1t (Fathomless direct) → 0t (Genesis instant ×4, exempt ×1)}</li>
 *   <li>Max Parallel (per cycle): {@code 1 → 64 → 512 → 4,096 → 32,768 → 262,144 → Long.MAX_VALUE → BigInteger}</li>
 *   <li>Max Concurrent Threads: {@code 1 → 4 → 16 → 64 → 256 → 1,024 → Integer.MAX_VALUE → Long.MAX_VALUE}</li>
 * </ul>
 */
public enum SakuraWonderlandTier {
    NONE(0, "none", 200, BigInteger.ONE, 1L, SakuraNameStyle.WONDERLAND_UNIT),
    SAKURA(1, "sakura", 100, BigInteger.valueOf(64L), 4L, SakuraNameStyle.PERMAFROST_TIER_SAKURA),
    GLACIAL(2, "glacial", 50, BigInteger.valueOf(512L), 16L, SakuraNameStyle.PERMAFROST_TIER_GLACIAL),
    ASTRAL(3, "astral", 25, BigInteger.valueOf(4_096L), 64L, SakuraNameStyle.PERMAFROST_TIER_ASTRAL),
    MEMORIAL(4, "memorial", 10, BigInteger.valueOf(32_768L), 256L, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL),
    MIRACLE(5, "miracle", 5, BigInteger.valueOf(262_144L), 1_024L, SakuraNameStyle.PERMAFROST_TIER_MIRACLE),
    FATHOMLESS(6, "fathomless", 1, BigInteger.valueOf(Long.MAX_VALUE), Integer.MAX_VALUE, SakuraNameStyle.FATHOMLESS),
    GENESIS(7, "genesis", 0, GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, Long.MAX_VALUE, SakuraNameStyle.PERMAFROST_TIER_GENESIS);

    private static final SakuraWonderlandTier[] VALUES = values();

    private final int rank;
    private final String suffix;
    private final int craftTicks;
    private final BigInteger maxParallel;
    private final long maxThreads;
    private final SakuraNameStyle nameStyle;

    SakuraWonderlandTier(
            int rank,
            String suffix,
            int craftTicks,
            BigInteger maxParallel,
            long maxThreads,
            SakuraNameStyle nameStyle
    ) {
        this.rank = rank;
        this.suffix = suffix;
        this.craftTicks = craftTicks;
        this.maxParallel = maxParallel;
        this.maxThreads = maxThreads;
        this.nameStyle = nameStyle;
    }

    public int rank() {
        return rank;
    }

    public String suffix() {
        return suffix;
    }

    public int craftTicks() {
        return craftTicks;
    }

    public boolean isInstantGenesis() {
        return this == GENESIS;
    }

    public BigInteger maxParallelBig() {
        return maxParallel;
    }

    public long maxParallel() {
        return GenesisTierHelper.clampToPositiveLong(maxParallel);
    }

    public long maxThreads() {
        return maxThreads;
    }

    public SakuraNameStyle nameStyle() {
        return nameStyle;
    }

    /**
     * Whether this tier benefits from Weeping Rime Catalysis (T0 Blank through T5 Miracle).
     * Neither T6 Fathomless nor T7 Genesis consumes Weeping Rime.
     */
    public boolean canCatalyze() {
        return rank < FATHOMLESS.rank;
    }

    /**
     * Returns the next tier up when Weeping Rime Catalysis is active ({@code NONE → SAKURA → ... → FATHOMLESS}).
     * Fathomless and Genesis remain unchanged.
     */
    public SakuraWonderlandTier catalyzed() {
        if (rank >= FATHOMLESS.rank) {
            return this;
        }
        return byRank(rank + 1);
    }

    public String translationKey() {
        return "gui.sakuramemorial.wonderland.tier." + suffix;
    }

    public String formatSpeedDisplay() {
        return craftTicks <= 0 ? "0t (×4)" : (craftTicks + "t");
    }

    public String formatParallelDisplay() {
        return formatParallelLimit(maxParallel);
    }

    public String formatThreadsDisplay() {
        return formatThreadLimit(maxThreads);
    }

    public static String formatParallelLimit(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        if (value.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞+";
        }
        if (value.equals(GenesisTierHelper.LONG_MAX_BIG)) {
            return "∞";
        }
        return String.format(Locale.ROOT, "%,d", value);
    }

    public static String formatParallelLimit(long value) {
        return value == Long.MAX_VALUE ? "∞" : String.format(Locale.ROOT, "%,d", value);
    }

    public static String formatThreadLimit(long value) {
        if (value == Long.MAX_VALUE) {
            return "∞+";
        }
        if (value == Integer.MAX_VALUE) {
            return "∞";
        }
        return String.format(Locale.ROOT, "%,d", value);
    }

    public static String formatThreadLimit(int value) {
        return formatThreadLimit((long) value);
    }

    public static String formatLimit(int value) {
        return formatThreadLimit(value);
    }

    public static SakuraWonderlandTier byRank(int rank) {
        if (rank < 0 || rank >= VALUES.length) {
            return NONE;
        }
        return VALUES[rank];
    }

    public static SakuraWonderlandTier max(SakuraWonderlandTier a, SakuraWonderlandTier b) {
        return a.rank >= b.rank ? a : b;
    }
}
