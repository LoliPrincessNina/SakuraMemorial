package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;

import java.math.BigInteger;
import java.util.Locale;

/**
 * Seven performance upgrade tiers (plus NONE base tier) for the <b>Somnium Planisphere</b> multiblock.
 * <ul>
 *   <li>Storage Units (T1–T5): stackable up to the single-unit capacity of the next tier; deducted while sub-CPUs run.</li>
 *   <li>Storage Unit (T6 Fathomless): infinite {@code Long.MAX_VALUE} pool that is never deducted, mutually exclusive with all other storage units.</li>
 *   <li>Storage Unit (T7 Genesis): transcendent {@code BigInteger}-level infinite pool, never deducted, mutually exclusive with all other storage units.</li>
 *   <li>Parallel Units (T1–T7): highest tier wins (no stacking); T7 Genesis reaches {@code BigInteger} scale.</li>
 * </ul>
 */
public enum SomniumPlanisphereTier {
    NONE(0, "none", BigInteger.ZERO, BigInteger.ZERO, BigInteger.valueOf(64L), false, SakuraNameStyle.SOMNIUM_UNIT),
    SAKURA(1, "sakura",
            BigInteger.valueOf(256L * 1024L * 1024L),
            BigInteger.valueOf(64L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(1_024L), false, SakuraNameStyle.PERMAFROST_TIER_SAKURA),
    GLACIAL(2, "glacial",
            BigInteger.valueOf(64L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(256L * 1024L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(16_384L), false, SakuraNameStyle.PERMAFROST_TIER_GLACIAL),
    ASTRAL(3, "astral",
            BigInteger.valueOf(256L * 1024L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(64L * 1024L * 1024L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(262_144L), false, SakuraNameStyle.PERMAFROST_TIER_ASTRAL),
    MEMORIAL(4, "memorial",
            BigInteger.valueOf(64L * 1024L * 1024L * 1024L * 1024L * 1024L),
            BigInteger.valueOf(8L).shiftLeft(60),
            BigInteger.valueOf(4_194_304L), false, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL),
    MIRACLE(5, "miracle",
            BigInteger.valueOf(8L).shiftLeft(60),
            BigInteger.valueOf(64L).shiftLeft(60),
            BigInteger.valueOf(67_108_864L), false, SakuraNameStyle.PERMAFROST_TIER_MIRACLE),
    FATHOMLESS(6, "fathomless",
            BigInteger.valueOf(Long.MAX_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE),
            BigInteger.valueOf(Long.MAX_VALUE), true, SakuraNameStyle.FATHOMLESS),
    GENESIS(7, "genesis",
            GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED,
            GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED,
            GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, true, SakuraNameStyle.PERMAFROST_TIER_GENESIS);

    private final int rank;
    private final String suffix;
    private final BigInteger storageBytes;
    private final BigInteger nextTierCapBytes;
    private final BigInteger parallelCount;
    private final boolean infiniteStorage;
    private final SakuraNameStyle nameStyle;

    SomniumPlanisphereTier(
            int rank,
            String suffix,
            BigInteger storageBytes,
            BigInteger nextTierCapBytes,
            BigInteger parallelCount,
            boolean infiniteStorage,
            SakuraNameStyle nameStyle
    ) {
        this.rank = rank;
        this.suffix = suffix;
        this.storageBytes = storageBytes;
        this.nextTierCapBytes = nextTierCapBytes;
        this.parallelCount = parallelCount;
        this.infiniteStorage = infiniteStorage;
        this.nameStyle = nameStyle;
    }

    public int rank() {
        return rank;
    }

    public String suffix() {
        return suffix;
    }

    public BigInteger storageBytesBig() {
        return storageBytes;
    }

    public long storageBytes() {
        return GenesisTierHelper.clampToPositiveLong(storageBytes);
    }

    public BigInteger nextTierCapBytesBig() {
        return nextTierCapBytes;
    }

    public long nextTierCapBytes() {
        return GenesisTierHelper.clampToPositiveLong(nextTierCapBytes);
    }

    public BigInteger parallelCountBig() {
        return parallelCount;
    }

    public long parallelCount() {
        return GenesisTierHelper.clampToPositiveLong(parallelCount);
    }

    public boolean isInfiniteStorage() {
        return infiniteStorage;
    }

    public boolean isGenesis() {
        return this == GENESIS;
    }

    public SakuraNameStyle nameStyle() {
        return nameStyle;
    }

    public String translationKey() {
        return "gui.sakuramemorial.planisphere.tier." + suffix;
    }

    public static SomniumPlanisphereTier max(SomniumPlanisphereTier a, SomniumPlanisphereTier b) {
        return a.rank >= b.rank ? a : b;
    }

    public static SomniumPlanisphereTier byRank(int rank) {
        for (SomniumPlanisphereTier t : values()) {
            if (t.rank == rank) {
                return t;
            }
        }
        return NONE;
    }

    public static String formatParallel(BigInteger parallel) {
        if (parallel == null || parallel.signum() <= 0) {
            return "0";
        }
        if (parallel.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞";
        }
        // Fathomless displays exact long value (9,223,372,036,854,775,807) rather than int-truncated 2.1B or ∞
        return String.format(Locale.ROOT, "%,d", parallel);
    }

    public static String formatParallel(long parallel) {
        return String.format(Locale.ROOT, "%,d", Math.max(0L, parallel));
    }

    public static String formatBytes(long bytes, boolean infinite) {
        if (infinite) {
            return String.format(Locale.ROOT, "%,d B", Long.MAX_VALUE);
        }
        return formatBytes(BigInteger.valueOf(Math.max(0L, bytes)));
    }

    public static String formatBytes(BigInteger bytes, boolean infinite, boolean genesis) {
        if (genesis) {
            return "∞";
        }
        if (infinite) {
            return String.format(Locale.ROOT, "%,d B", Long.MAX_VALUE);
        }
        return formatBytes(bytes);
    }

    public static String formatBytes(BigInteger bytes) {
        if (bytes == null || bytes.signum() <= 0) {
            return "0 B";
        }
        if (bytes.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞";
        }
        if (bytes.equals(BigInteger.valueOf(Long.MAX_VALUE))) {
            return String.format(Locale.ROOT, "%,d B", Long.MAX_VALUE);
        }
        String[] units = {"B", "KB", "MB", "GB", "TB", "PB", "EB", "ZB", "YB"};
        double val = bytes.doubleValue();
        int idx = 0;
        while (val >= 1024.0 && idx < units.length - 1) {
            val /= 1024.0;
            idx++;
        }
        if (idx == 0) {
            return String.format(Locale.ROOT, "%,d B", bytes.longValue());
        }
        if (Math.abs(val - Math.rint(val)) < 1e-4) {
            return String.format(Locale.ROOT, "%,d %s", Math.round(val), units[idx]);
        }
        return String.format(Locale.ROOT, "%.2f %s", val, units[idx]);
    }

    /**
     * Formats a crafting plan's exact {@link BigInteger} byte requirement without collapsing huge
     * finite plans (e.g. {@code 4e32 B}) into {@code ∞}.
     */
    public static String formatPlanBytes(BigInteger bytes) {
        if (bytes == null || bytes.signum() <= 0) {
            return "0 B";
        }
        String[] units = {"B", "KB", "MB", "GB", "TB", "PB", "EB", "ZB", "YB"};
        double val = bytes.doubleValue();
        if (!Double.isFinite(val) || val >= 1e27) {
            return formatScientificBig(bytes) + " B";
        }
        int idx = 0;
        while (val >= 1024.0 && idx < units.length - 1) {
            val /= 1024.0;
            idx++;
        }
        if (idx == 0) {
            return String.format(Locale.ROOT, "%,d B", bytes.longValue());
        }
        if (Math.abs(val - Math.rint(val)) < 1e-4) {
            return String.format(Locale.ROOT, "%,d %s", Math.round(val), units[idx]);
        }
        return String.format(Locale.ROOT, "%.2f %s", val, units[idx]);
    }

    /**
     * Formats an arbitrary {@link BigInteger} item/fluid quantity for compact GUI display
     * (comma-separated up to {@code 10^15}, scientific notation e.g. {@code 1.00e32} above).
     */
    public static String formatBigAmount(BigInteger amount) {
        if (amount == null || amount.signum() <= 0) {
            return "0";
        }
        if (amount.compareTo(BigInteger.valueOf(1_000_000_000_000_000L)) < 0) {
            return String.format(Locale.ROOT, "%,d", amount);
        }
        return formatScientificBig(amount);
    }

    private static String formatScientificBig(BigInteger value) {
        String s = value.toString();
        int exp = s.length() - 1;
        if (exp <= 0) return s;
        String d1 = s.substring(0, 1);
        String d2 = s.length() >= 3 ? s.substring(1, 3) : (s.length() == 2 ? s.substring(1, 2) + "0" : "00");
        return d1 + "." + d2 + "e" + exp;
    }

    public static String formatTierParallel(SomniumPlanisphereTier tier) {
        if (tier == GENESIS) {
            return "∞";
        }
        return formatParallel(tier.parallelCountBig());
    }

    public static String formatTierStorage(SomniumPlanisphereTier tier, BigInteger totalBytes, boolean infinite, boolean genesis) {
        if (genesis || tier == GENESIS) {
            return "∞";
        }
        if (infinite || tier == FATHOMLESS) {
            return String.format(Locale.ROOT, "%,d B", Long.MAX_VALUE);
        }
        return formatBytes(totalBytes);
    }
}
