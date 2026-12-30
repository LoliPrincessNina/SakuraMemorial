package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AmountFormat;
import net.minecraft.network.chat.Component;

import java.math.BigInteger;

/**
 * Formatter for {@link BigInteger} quantities exceeding {@link Long#MAX_VALUE} inside Sakura
 * Memorial terminal slots and tooltips.
 * <ul>
 *   <li><b>Slot labels</b>: Extends AE2's SI suffix range through {@code Z} (10^21), {@code Y}
 *       (10^24), {@code R} (10^27), and {@code Q} (10^30); switches to compact scientific notation
 *       beyond {@code 999Q} (e.g. {@code 3.7e40}, {@code 3e120}) and compacts huge exponents
 *       (&gt;= 1,000) into {@code k/M/G} (e.g. {@code 1e10k}, {@code 2e1.5M}) so labels always fit
 *       cleanly inside 16×16 slots.</li>
 *   <li><b>Hover tooltips</b>: Shows the short/scientific label followed by the exact grouped
 *       value in parentheses for numbers up to 45 digits, or a head/tail preview with localized
 *       digit count for larger numbers (e.g. {@code 1e10000 (100,000,000...500,664 | 10,001 位數)})
 *       so tooltips never overflow the screen.</li>
 * </ul>
 */
public final class BigAmountFormat {

    private static final String[] SUFFIXES = {"", "K", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};
    private static final int FULL_EXACT_MAX_DIGITS = 45;

    private BigAmountFormat() {
    }

    /**
     * Formats a {@link BigInteger} quantity for a terminal slot label, respecting
     * {@link AEKey#getAmountPerUnit()} and {@link AmountFormat} width limits.
     */
    public static String formatSlot(AEKey key, BigInteger rawAmount, AmountFormat format) {
        if (rawAmount == null || rawAmount.signum() <= 0) {
            return "0";
        }
        BigInteger displayInt = toDisplayUnitInteger(key, rawAmount);
        if (displayInt.signum() <= 0) {
            return "0";
        }

        int maxWidth = (format == AmountFormat.SLOT_LARGE_FONT) ? 3 : 4;
        return formatSlotFromDigits(displayInt.toString(), maxWidth);
    }

    /**
     * Formats a {@link BigInteger} quantity for a hover tooltip:
     * <ul>
     *   <li>&lt;= 45 digits: {@code 100Q (100,000,000,000,000,000,000,000,000,000,000)}</li>
     *   <li>&gt; 45 digits: {@code 1e10000 (100,000,000...500,664 | 10,001 digits)} (localized)</li>
     * </ul>
     */
    public static String formatFull(AEKey key, BigInteger rawAmount) {
        if (rawAmount == null || rawAmount.signum() <= 0) {
            return "0";
        }
        int perUnit = Math.max(1, key.getAmountPerUnit());
        String unitSymbol = key.getUnitSymbol();
        String unitSuffix = (unitSymbol != null && !unitSymbol.isEmpty()) ? " " + unitSymbol : "";

        BigInteger displayInt = perUnit > 1
                ? rawAmount.divide(BigInteger.valueOf(perUnit))
                : rawAmount;
        String digits = displayInt.toString();
        int len = digits.length();

        String shortLabel = formatTooltipHeadline(digits);

        if (len <= FULL_EXACT_MAX_DIGITS) {
            String grouped = formatGroupedDigits(digits);
            return shortLabel + unitSuffix + " (" + grouped + unitSuffix + ")";
        }

        // > 45 digits: head 9 digits + "..." + tail 6 digits + localized total digit count
        String head = formatGroupedDigits(digits.substring(0, 9));
        String tail = formatGroupedDigits(digits.substring(len - 6));
        String digitCountStr = formatGroupedDigits(Integer.toString(len));
        String localizedDigits = Component.translatable(
                "gui.sakuramemorial.big_amount.digits", digitCountStr).getString();

        return shortLabel + unitSuffix + " (" + head + "..." + tail + unitSuffix + " | " + localizedDigits + ")";
    }

    private static BigInteger toDisplayUnitInteger(AEKey key, BigInteger rawAmount) {
        int perUnit = Math.max(1, key.getAmountPerUnit());
        if (perUnit <= 1) {
            return rawAmount;
        }
        return rawAmount.divide(BigInteger.valueOf(perUnit));
    }

    /**
     * Compact slot formatter operating directly on decimal digits (O(1) substring work even for 10^10000).
     */
    private static String formatSlotFromDigits(String digits, int maxWidth) {
        int len = digits.length();
        int group = (len - 1) / 3;

        if (group < SUFFIXES.length) {
            if (group == 0) {
                return digits;
            }
            int intDigits = len - group * 3;
            String intPart = digits.substring(0, intDigits);
            int decimals;
            if (intDigits >= 3) {
                decimals = 0;
            } else if (intDigits == 2) {
                decimals = (maxWidth >= 4) ? 1 : 0;
            } else {
                decimals = (maxWidth >= 4) ? 2 : 1;
            }
            String fracPart = decimals > 0
                    ? trimTrailingZeros(digits.substring(intDigits, Math.min(len, intDigits + decimals)))
                    : "";
            return fracPart.isEmpty()
                    ? intPart + SUFFIXES[group]
                    : intPart + "." + fracPart + SUFFIXES[group];
        }

        // Beyond 999Q (>= 10^33): compact scientific notation
        int exp = len - 1;
        if (exp >= 1000) {
            // Huge exponents: compact exponent as k/M/G so slot text stays narrow (e.g. 1e10k, 2e1.5M)
            return digits.charAt(0) + "e" + formatCompactExponent(exp);
        }
        if (exp >= 100 || maxWidth <= 3) {
            // 10^100..10^999 or large font: single-digit mantissa (e.g. 3e120)
            return digits.charAt(0) + "e" + exp;
        }
        // 10^33..10^99 in normal slot font: up to 1 decimal place (e.g. 3.7e40, 1e40)
        char d1 = digits.charAt(1);
        if (d1 == '0') {
            return digits.charAt(0) + "e" + exp;
        }
        return digits.charAt(0) + "." + d1 + "e" + exp;
    }

    /**
     * Tooltip headline label: SI up to 999Q (e.g. {@code 100Q}, {@code 12.3Z}), and full-exponent
     * scientific notation above 999Q (e.g. {@code 3.70e40}, {@code 1e10000}).
     */
    private static String formatTooltipHeadline(String digits) {
        int len = digits.length();
        int group = (len - 1) / 3;
        if (group < SUFFIXES.length) {
            if (group == 0) {
                return digits;
            }
            int intDigits = len - group * 3;
            String intPart = digits.substring(0, intDigits);
            String fracPart = trimTrailingZeros(digits.substring(intDigits, Math.min(len, intDigits + 2)));
            return fracPart.isEmpty()
                    ? intPart + SUFFIXES[group]
                    : intPart + "." + fracPart + SUFFIXES[group];
        }
        int exp = len - 1;
        String frac = trimTrailingZeros(digits.substring(1, Math.min(len, 3)));
        return frac.isEmpty()
                ? digits.charAt(0) + "e" + exp
                : digits.charAt(0) + "." + frac + "e" + exp;
    }

    private static String formatCompactExponent(int exp) {
        if (exp >= 1_000_000_000) {
            return formatScaledInt(exp, 1_000_000_000, "G");
        }
        if (exp >= 1_000_000) {
            return formatScaledInt(exp, 1_000_000, "M");
        }
        if (exp >= 1_000) {
            return formatScaledInt(exp, 1_000, "k");
        }
        return Integer.toString(exp);
    }

    private static String formatScaledInt(int value, int divisor, String suffix) {
        int whole = value / divisor;
        if (whole >= 10) {
            return whole + suffix;
        }
        int tenth = (value % divisor) / (divisor / 10);
        if (tenth == 0) {
            return whole + suffix;
        }
        return whole + "." + tenth + suffix;
    }

    private static String trimTrailingZeros(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '0') {
            end--;
        }
        return s.substring(0, end);
    }

    private static String formatGroupedDigits(String digits) {
        int len = digits.length();
        if (len <= 3) {
            return digits;
        }
        StringBuilder sb = new StringBuilder(len + (len - 1) / 3);
        int firstGroup = len % 3;
        if (firstGroup == 0) {
            firstGroup = 3;
        }
        sb.append(digits, 0, firstGroup);
        for (int i = firstGroup; i < len; i += 3) {
            sb.append(',').append(digits, i, i + 3);
        }
        return sb.toString();
    }
}
