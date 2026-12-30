package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.math.BigInteger;
import java.util.Locale;

/**
 * Performance upgrade tiers (NONE + T1 Sakura ~ T7 Genesis) for the Permafrost Pantheon multiblock.
 * <ul>
 *   <li>T6 Fathomless: 1t, {@code Long.MAX_VALUE} parallel, {@code Integer.MAX_VALUE} threads.</li>
 *   <li>T7 Genesis: 0t instant direct output (×4 normal / ×1 exempt), {@code BigInteger} parallel, {@code Long.MAX_VALUE} threads.</li>
 * </ul>
 */
public enum PermafrostPantheonTier implements StringRepresentable {
    NONE(0, "none", 250, BigInteger.valueOf(64), 1L, SakuraNameStyle.PERMAFROST_UNIT),
    SAKURA(1, "sakura", 200, BigInteger.valueOf(256), 4L, SakuraNameStyle.PERMAFROST_TIER_SAKURA),
    GLACIAL(2, "glacial", 160, BigInteger.valueOf(2_048), 16L, SakuraNameStyle.PERMAFROST_TIER_GLACIAL),
    ASTRAL(3, "astral", 100, BigInteger.valueOf(16_384), 64L, SakuraNameStyle.PERMAFROST_TIER_ASTRAL),
    MEMORIAL(4, "memorial", 50, BigInteger.valueOf(262_144), 256L, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL),
    MIRACLE(5, "miracle", 5, BigInteger.valueOf(1_048_576L), 1_024L, SakuraNameStyle.PERMAFROST_TIER_MIRACLE),
    FATHOMLESS(6, "fathomless", 1, BigInteger.valueOf(Long.MAX_VALUE), Integer.MAX_VALUE, SakuraNameStyle.FATHOMLESS),
    GENESIS(7, "genesis", 0, GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, Long.MAX_VALUE, SakuraNameStyle.PERMAFROST_TIER_GENESIS);

    public static final Codec<PermafrostPantheonTier> CODEC = StringRepresentable.fromEnum(PermafrostPantheonTier::values);

    private final int rank;
    private final String suffix;
    private final int craftTicks;
    private final BigInteger maxParallel;
    private final long maxThreads;
    private final SakuraNameStyle nameStyle;

    PermafrostPantheonTier(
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

    @Override
    public String getSerializedName() {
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

    public String formatSpeedDisplay() {
        return craftTicks <= 0 ? "0t (×4)" : (craftTicks + "t");
    }

    public String formatParallelDisplay() {
        return formatParallel(maxParallel);
    }

    public String formatThreadsDisplay() {
        return formatThreads(maxThreads);
    }

    public static String formatParallel(BigInteger value) {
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

    public static String formatParallel(long value) {
        return value == Long.MAX_VALUE
                ? "∞"
                : String.format(Locale.ROOT, "%,d", value);
    }

    public static String formatThreads(long value) {
        if (value == Long.MAX_VALUE) {
            return "∞+";
        }
        if (value == Integer.MAX_VALUE) {
            return "∞";
        }
        return String.format(Locale.ROOT, "%,d", value);
    }

    public static String formatThreads(int value) {
        return formatThreads((long) value);
    }

    public SakuraNameStyle nameStyle() {
        return nameStyle;
    }

    public String translationKey() {
        return "gui.sakuramemorial.pantheon.tier." + suffix;
    }

    public static PermafrostPantheonTier max(PermafrostPantheonTier a, PermafrostPantheonTier b) {
        return a.rank >= b.rank ? a : b;
    }

    public static PermafrostPantheonTier byRank(int rank) {
        for (PermafrostPantheonTier t : values()) {
            if (t.rank == rank) {
                return t;
            }
        }
        return NONE;
    }

    public static PermafrostPantheonTier bySuffix(String suffix) {
        if (suffix == null || suffix.isEmpty()) {
            return NONE;
        }
        String lower = suffix.toLowerCase(Locale.ROOT);
        for (PermafrostPantheonTier t : values()) {
            if (t.suffix.equals(lower)) {
                return t;
            }
        }
        return NONE;
    }
}
