package com.sakurarina.sakuramemorial.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Shared numeric &amp; expression parser supporting:
 * <ul>
 *   <li>Plain integers, decimals, commas ({@code 1,000,000}), and underscores ({@code 1_000}).</li>
 *   <li>SI / shorthand suffixes (case-insensitive): {@code K} (10^3), {@code M} (10^6), {@code G} (10^9),
 *       {@code B} (10^3 mB in fluid mode, 10^9 in item/energy mode), {@code mB} (1 mB in fluid mode),
 *       {@code T} (10^12), {@code P} (10^15), {@code E} (10^18), {@code Z} (10^21), {@code Y} (10^24).</li>
 *   <li>Scientific notation: {@code 1e19}, {@code 2.5E6}, {@code 1e+12}, {@code 5e-2}
 *       (automatically disambiguated from the {@code E} Exa suffix: e.g. {@code 1E} = 10^18,
 *       {@code 1E+500P} = 10^18 + 500×10^15, {@code 1e19} = 10^19).</li>
 *   <li>Basic arithmetic expressions: {@code +}, {@code -}, {@code *}, {@code /}, {@code ^}, unary {@code +/-}, and {@code ()}.</li>
 * </ul>
 */
public final class SakuraNumberParser {

    private static final BigDecimal BD_LONG_MIN = BigDecimal.valueOf(Long.MIN_VALUE);
    private static final BigDecimal BD_LONG_MAX = BigDecimal.valueOf(Long.MAX_VALUE);
    public static final int MAX_SCI_EXP = 10_000;
    public static final int MIN_SCI_EXP = -3;
    public static final BigDecimal MAX_MAGNITUDE = BigDecimal.ONE.scaleByPowerOfTen(MAX_SCI_EXP);
    public static final BigDecimal MIN_MAGNITUDE = MAX_MAGNITUDE.negate();
    private static final BigDecimal MIN_POSITIVE_SCI = BigDecimal.ONE.scaleByPowerOfTen(MIN_SCI_EXP);

    private SakuraNumberParser() {
    }

    /** Permissive EditBox character filter allowing shorthand suffixes, scientific notation, commas, and math expressions. */
    public static boolean isNumericExprFilter(String s) {
        if (s == null || s.isEmpty()) {
            return true;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!isAllowedExprChar(c)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isAllowedExprChar(char c) {
        if ((c >= '0' && c <= '9') || c == '.' || c == ',' || c == '_' || c == ' '
                || c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '(' || c == ')') {
            return true;
        }
        return switch (Character.toUpperCase(c)) {
            case 'K', 'M', 'G', 'B', 'T', 'P', 'E', 'Z', 'Y' -> true;
            default -> false;
        };
    }

    public static Optional<BigDecimal> parseBigDecimal(String raw) {
        return parseBigDecimal(raw, false);
    }

    public static Optional<BigDecimal> parseBigDecimal(String raw, boolean fluidMode) {
        if (raw == null) {
            return Optional.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        if (trimmed.startsWith("=")) {
            trimmed = trimmed.substring(1).trim();
            if (trimmed.isEmpty()) {
                return Optional.empty();
            }
        }
        Parser p = new Parser(trimmed, fluidMode);
        try {
            BigDecimal val = p.parseExpr();
            p.skipSpaces();
            if (val == null || p.pos != p.len) {
                return Optional.empty();
            }
            BigDecimal clean = val.stripTrailingZeros();
            if (clean.compareTo(BigDecimal.ZERO) == 0) {
                clean = BigDecimal.ZERO;
            }
            return Optional.of(clean);
        } catch (ArithmeticException | NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    public static Optional<BigInteger> parseBigInteger(String raw) {
        return parseBigDecimal(raw, false).map(SakuraNumberParser::toIntegerWithPositiveFloor);
    }

    /**
     * Converts a parsed {@link BigDecimal} to a {@link BigInteger} for item/fluid/energy integer fields:
     * explicit {@code 0} stays {@code 0}, while any positive fraction {@code 0 < x < 1} (e.g. {@code 0.5} item
     * or {@code 0.0001B} fluid) falls back to {@code 1} ({@code 1} item / {@code 1 mB = 0.001B}).
     */
    public static BigInteger toIntegerWithPositiveFloor(BigDecimal bd) {
        BigDecimal truncated = bd.setScale(0, RoundingMode.DOWN);
        if (truncated.signum() == 0 && bd.signum() > 0) {
            return BigInteger.ONE;
        }
        return truncated.toBigInteger();
    }

    public static OptionalLong parseLong(String raw, boolean fluidMode) {
        Optional<BigDecimal> opt = parseBigDecimal(raw, fluidMode);
        if (opt.isEmpty()) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(saturateToLong(opt.get()));
    }

    public static long parseLongClamped(String raw, long min, long max, long fallback, boolean fluidMode) {
        Optional<BigDecimal> opt = parseBigDecimal(raw, fluidMode);
        if (opt.isEmpty()) {
            return fallback;
        }
        long sat = saturateToLong(opt.get());
        if (sat < min) return min;
        if (sat > max) return max;
        return sat;
    }

    public static long parseLongClamped(String raw, long min, long max, long fallback) {
        return parseLongClamped(raw, min, max, fallback, false);
    }

    public static int parseIntClamped(String raw, int min, int max, int fallback) {
        long v = parseLongClamped(raw, min, max, fallback, false);
        return (int) v;
    }

    public static float parseFloatClamped(String raw, float min, float max, float fallback) {
        Optional<BigDecimal> opt = parseBigDecimal(raw, false);
        if (opt.isEmpty()) {
            return fallback;
        }
        double d = opt.get().doubleValue();
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            return d > 0 ? max : min;
        }
        return (float) Math.max(min, Math.min(max, d));
    }

    public static long saturateToLong(BigDecimal bd) {
        BigDecimal truncated = bd.setScale(0, RoundingMode.DOWN);
        if (truncated.signum() == 0 && bd.signum() > 0) {
            return 1L;
        }
        if (truncated.compareTo(BD_LONG_MAX) >= 0) {
            return Long.MAX_VALUE;
        }
        if (truncated.compareTo(BD_LONG_MIN) <= 0) {
            return Long.MIN_VALUE;
        }
        return truncated.longValue();
    }

    /**
     * Ensures a BigInteger decimal string never exceeds {@code maxLen} characters for safe network sync:
     * strings within {@code maxLen} are preserved verbatim; longer strings (e.g. &gt;1e16000) are compacted in O(1)
     * into readable scientific notation (e.g. {@code "1.23e30000"}).
     */
    public static String compactBigSyncStr(String raw, int maxLen) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        if (raw.length() <= maxLen) {
            return raw;
        }
        String s = raw.trim();
        boolean neg = s.startsWith("-");
        String digits = neg ? s.substring(1) : s;
        if (digits.length() <= maxLen) {
            return s;
        }
        if (digits.length() >= 3 && Character.isDigit(digits.charAt(0))) {
            return (neg ? "-" : "") + digits.charAt(0) + "." + digits.substring(1, 3) + "e" + (digits.length() - 1);
        }
        return s.substring(0, Math.min(s.length(), maxLen));
    }

    // ==================== Recursive Descent Parser ====================

    private static final class Parser {
        private final String src;
        private final int len;
        private final boolean fluidMode;
        private int pos = 0;

        Parser(String src, boolean fluidMode) {
            this.src = src;
            this.len = src.length();
            this.fluidMode = fluidMode;
        }

        void skipSpaces() {
            while (pos < len && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        private static BigDecimal clampMagnitude(BigDecimal v) {
            if (v == null) return null;
            if (v.compareTo(MAX_MAGNITUDE) > 0) return MAX_MAGNITUDE;
            if (v.compareTo(MIN_MAGNITUDE) < 0) return MIN_MAGNITUDE;
            return v;
        }

        BigDecimal parseExpr() {
            BigDecimal left = parseTerm();
            if (left == null) return null;
            while (true) {
                skipSpaces();
                if (pos >= len) break;
                char op = src.charAt(pos);
                if (op != '+' && op != '-') break;
                pos++;
                BigDecimal right = parseTerm();
                if (right == null) return null;
                left = clampMagnitude((op == '+') ? left.add(right) : left.subtract(right));
            }
            return left;
        }

        BigDecimal parseTerm() {
            BigDecimal left = parseUnary();
            if (left == null) return null;
            while (true) {
                skipSpaces();
                if (pos >= len) break;
                char op = src.charAt(pos);
                if (op != '*' && op != '/') break;
                pos++;
                BigDecimal right = parseUnary();
                if (right == null) return null;
                if (op == '*') {
                    left = clampMagnitude(left.multiply(right, MathContext.DECIMAL128));
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) return null;
                    left = clampMagnitude(left.divideToIntegralValue(right));
                }
            }
            return left;
        }

        BigDecimal parseUnary() {
            skipSpaces();
            if (pos >= len) return null;
            char c = src.charAt(pos);
            if (c == '+') {
                pos++;
                return parseUnary();
            }
            if (c == '-') {
                pos++;
                BigDecimal v = parseUnary();
                return v != null ? v.negate() : null;
            }
            return parsePower();
        }

        BigDecimal parsePower() {
            BigDecimal base = parsePrimary();
            if (base == null) return null;
            skipSpaces();
            if (pos < len && src.charAt(pos) == '^') {
                pos++;
                BigDecimal expBd = parseUnary();
                if (expBd == null) return null;
                BigDecimal stripped = expBd.stripTrailingZeros();
                if (stripped.scale() > 0) return null;
                if (stripped.signum() < 0) return null;
                if (stripped.signum() == 0) return BigDecimal.ONE;
                if (base.signum() == 0) return BigDecimal.ZERO;
                BigDecimal absBase = base.abs();
                if (absBase.compareTo(BigDecimal.ONE) == 0) {
                    boolean odd = stripped.toBigInteger().testBit(0);
                    return (base.signum() < 0 && odd) ? BigDecimal.ONE.negate() : BigDecimal.ONE;
                }
                int exp;
                try {
                    exp = stripped.intValueExact();
                } catch (ArithmeticException e) {
                    // Exponent > Integer.MAX_VALUE: saturate to ±MAX_MAGNITUDE if |base| > 1, else 0
                    if (absBase.compareTo(BigDecimal.ONE) > 0) {
                        boolean odd = stripped.toBigInteger().testBit(0);
                        return (base.signum() < 0 && odd) ? MIN_MAGNITUDE : MAX_MAGNITUDE;
                    }
                    return BigDecimal.ZERO;
                }
                // Estimate log10(|base|^exp) = exp * log10(|base|) to prevent huge allocations before pow()
                double log10Base = approxLog10(absBase);
                double estLog10 = log10Base * exp;
                if (estLog10 > MAX_SCI_EXP) {
                    boolean odd = (exp & 1) == 1;
                    return (base.signum() < 0 && odd) ? MIN_MAGNITUDE : MAX_MAGNITUDE;
                }
                if (estLog10 < MIN_SCI_EXP) {
                    boolean odd = (exp & 1) == 1;
                    return (base.signum() < 0 && odd) ? MIN_POSITIVE_SCI.negate() : MIN_POSITIVE_SCI;
                }
                return clampMagnitude(base.pow(exp, MathContext.DECIMAL128));
            }
            return base;
        }

        private static double approxLog10(BigDecimal positive) {
            // Precision-independent log10 estimate: precision - scale - 1 + log10(leading digits)
            int digits = positive.precision();
            int scale = positive.scale();
            BigDecimal normalized = positive.movePointLeft(digits - 1 - scale);
            return (digits - 1 - scale) + Math.log10(Math.max(1e-300, normalized.doubleValue()));
        }

        BigDecimal parsePrimary() {
            skipSpaces();
            if (pos >= len) return null;
            if (src.charAt(pos) == '(') {
                pos++;
                BigDecimal inner = parseExpr();
                skipSpaces();
                if (inner == null || pos >= len || src.charAt(pos) != ')') {
                    return null;
                }
                pos++;
                return inner;
            }
            return parseNumber();
        }

        BigDecimal parseNumber() {
            skipSpaces();
            int start = pos;
            StringBuilder mantissa = new StringBuilder();
            boolean sawDigit = false;
            boolean sawDot = false;

            while (pos < len) {
                char c = src.charAt(pos);
                if (c >= '0' && c <= '9') {
                    mantissa.append(c);
                    sawDigit = true;
                    pos++;
                } else if (c == '.' && !sawDot) {
                    mantissa.append('.');
                    sawDot = true;
                    pos++;
                } else if ((c == ',' || c == '_') && sawDigit) {
                    // Grouping separator (e.g., 1,000,000)
                    pos++;
                } else {
                    break;
                }
            }
            if (!sawDigit) {
                pos = start;
                return null;
            }

            BigDecimal value = new BigDecimal(mantissa.toString());

            // 1. Check scientific notation: [eE][+-]?[0-9]+ (when NOT followed by another unit suffix like "1E+500P")
            if (pos < len && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
                int sciEnd = tryMatchScientificEnd(pos);
                if (sciEnd > 0) {
                    String expStr = src.substring(pos + 1, sciEnd);
                    pos = sciEnd;
                    int exp;
                    try {
                        exp = Integer.parseInt(expStr);
                    } catch (NumberFormatException e) {
                        // Overflowed int exponent: saturate to MAX_MAGNITUDE or MIN_POSITIVE_SCI
                        if (value.signum() == 0) {
                            return BigDecimal.ZERO;
                        }
                        value = expStr.startsWith("-") ? MIN_POSITIVE_SCI : MAX_MAGNITUDE;
                        return applyOptionalFluidSuffix(value);
                    }
                    if (value.signum() == 0) {
                        return BigDecimal.ZERO;
                    }
                    if (exp > MAX_SCI_EXP) {
                        return MAX_MAGNITUDE;
                    }
                    if (exp < MIN_SCI_EXP) {
                        value = value.scaleByPowerOfTen(MIN_SCI_EXP);
                    } else {
                        value = clampMagnitude(value.scaleByPowerOfTen(exp));
                    }
                    return applyOptionalFluidSuffix(value);
                }
            }

            // 2. Check optional unit suffix (case-insensitive)
            if (pos < len) {
                // Two-character "mB" / "mb" suffix in fluid mode
                if (fluidMode && pos + 1 < len
                        && (src.charAt(pos) == 'm' || src.charAt(pos) == 'M')
                        && (src.charAt(pos + 1) == 'b' || src.charAt(pos + 1) == 'B')) {
                    pos += 2;
                    return value;
                }
                int pow10 = suffixPowerOfTen(src.charAt(pos), fluidMode);
                if (pow10 != Integer.MIN_VALUE) {
                    pos++;
                    value = value.scaleByPowerOfTen(pow10);
                }
            }

            return value;
        }

        private BigDecimal applyOptionalFluidSuffix(BigDecimal value) {
            if (!fluidMode || pos >= len) {
                return value;
            }
            if (pos + 1 < len
                    && (src.charAt(pos) == 'm' || src.charAt(pos) == 'M')
                    && (src.charAt(pos + 1) == 'b' || src.charAt(pos + 1) == 'B')) {
                pos += 2;
                return value;
            }
            if (src.charAt(pos) == 'b' || src.charAt(pos) == 'B') {
                pos++;
                return clampMagnitude(value.scaleByPowerOfTen(3));
            }
            return value;
        }

        /**
         * Returns the end index (exclusive) if {@code src} starting at {@code ePos} is valid scientific notation
         * ({@code e19}, {@code E+6}, {@code e-3}), or {@code -1} if {@code e/E} should instead be treated as
         * the Exa ({@code 10^18}) suffix (e.g. {@code 1E}, {@code 1E + 500P}, {@code 1E+500P}).
         */
        private int tryMatchScientificEnd(int ePos) {
            int p = ePos + 1;
            if (p >= len) return -1;
            boolean hasSign = false;
            char first = src.charAt(p);
            if (first == '+' || first == '-') {
                hasSign = true;
                p++;
            }
            int digitStart = p;
            while (p < len && src.charAt(p) >= '0' && src.charAt(p) <= '9') {
                p++;
            }
            if (p == digitStart) {
                return -1;
            }
            // If immediately followed by a letter suffix (e.g. "1E+500P" or "1E-2K"), then "+500P" is an additive term,
            // EXCEPT fluid unit suffixes ("B" / "mB") in fluid mode (e.g. "1e-3B" = 1 mB).
            if (hasSign && p < len && Character.isLetter(src.charAt(p))) {
                char next = src.charAt(p);
                boolean isFluidUnit = fluidMode && (next == 'b' || next == 'B'
                        || ((next == 'm' || next == 'M') && p + 1 < len && (src.charAt(p + 1) == 'b' || src.charAt(p + 1) == 'B')));
                if (!isFluidUnit) {
                    return -1;
                }
            }
            // If immediately followed by '.' (e.g. "1E+2.5"), then "+2.5" is an additive term!
            if (hasSign && p < len && src.charAt(p) == '.') {
                return -1;
            }
            return p;
        }

        private static int suffixPowerOfTen(char c, boolean fluidMode) {
            return switch (Character.toUpperCase(c)) {
                case 'K' -> 3;
                case 'M' -> 6;
                case 'G' -> 9;
                case 'B' -> fluidMode ? 3 : 9;
                case 'T' -> 12;
                case 'P' -> 15;
                case 'E' -> 18;
                case 'Z' -> 21;
                case 'Y' -> 24;
                default -> Integer.MIN_VALUE;
            };
        }
    }
}
