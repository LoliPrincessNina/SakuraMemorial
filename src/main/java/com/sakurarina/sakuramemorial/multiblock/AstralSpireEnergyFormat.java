package com.sakurarina.sakuramemorial.multiblock;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Overflow-proof energy formatter using {@link BigInteger} / {@link BigDecimal}
 * supporting K, M, G, T, P, E, Z, Y suffixes without ever truncating through a single {@code long}.
 */
public final class AstralSpireEnergyFormat {

    private static final String[] SUFFIXES = {"", "K", "M", "G", "T", "P", "E", "Z", "Y"};
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000L);

    private AstralSpireEnergyFormat() {
    }

    public static String format(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        if (value.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞";
        }
        BigDecimal num = new BigDecimal(value);
        int idx = 0;
        while (num.compareTo(THOUSAND) >= 0 && idx < SUFFIXES.length - 1) {
            num = num.divide(THOUSAND, 4, RoundingMode.DOWN);
            idx++;
        }
        if (idx == 0) {
            return value.toString();
        }
        String formatted = num.setScale(2, RoundingMode.DOWN).toPlainString();
        while (formatted.contains(".") && (formatted.endsWith("0") || formatted.endsWith("."))) {
            formatted = formatted.substring(0, formatted.length() - 1);
        }
        return formatted + SUFFIXES[idx];
    }

    public static String formatLong(long value) {
        return format(BigInteger.valueOf(Math.max(0L, value)));
    }

    public static double ratio(BigInteger stored, BigInteger capacity) {
        if (stored == null || capacity == null || capacity.signum() <= 0) {
            return 0.0;
        }
        if (stored.signum() <= 0) {
            return 0.0;
        }
        if (stored.compareTo(capacity) >= 0) {
            return 1.0;
        }
        BigDecimal s = new BigDecimal(stored);
        BigDecimal c = new BigDecimal(capacity);
        return Math.max(0.0, Math.min(1.0, s.divide(c, 6, RoundingMode.DOWN).doubleValue()));
    }

    public static String formatPercent(BigInteger stored, BigInteger capacity) {
        double pct = ratio(stored, capacity) * 100.0;
        return String.format(Locale.ROOT, "%.1f%%", pct);
    }

    public static BigInteger parseSafe(String raw) {
        if (raw == null || raw.isEmpty()) {
            return BigInteger.ZERO;
        }
        try {
            return new BigInteger(raw);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }
}
