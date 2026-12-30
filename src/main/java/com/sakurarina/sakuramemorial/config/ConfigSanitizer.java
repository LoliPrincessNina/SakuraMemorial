package com.sakurarina.sakuramemorial.config;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared defensive sanitizer &amp; parser for all Server / Client configuration values.
 * <p>
 * Guarantees that manually edited, out-of-range, malformed, {@code null}, {@code NaN}, or
 * {@code Infinity} TOML entries can never crash gameplay, divide by zero, or abort config loading.
 */
public final class ConfigSanitizer {

    private ConfigSanitizer() {
    }

    public static int clampInt(@Nullable Integer v, int min, int max, int fallback, String key) {
        if (v == null) {
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Null int for '{}', falling back to {}", key, fallback);
            return Math.max(min, Math.min(max, fallback));
        }
        if (v < min || v > max) {
            int clamped = Math.max(min, Math.min(max, v));
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Out-of-range int {} for '{}' (allowed {}..{}), clamped to {}",
                    v, key, min, max, clamped);
            return clamped;
        }
        return v;
    }

    public static long clampLong(@Nullable Long v, long min, long max, long fallback, String key) {
        if (v == null) {
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Null long for '{}', falling back to {}", key, fallback);
            return Math.max(min, Math.min(max, fallback));
        }
        if (v < min || v > max) {
            long clamped = Math.max(min, Math.min(max, v));
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Out-of-range long {} for '{}' (allowed {}..{}), clamped to {}",
                    v, key, min, max, clamped);
            return clamped;
        }
        return v;
    }

    public static double clampDouble(@Nullable Double v, double min, double max, double fallback, String key) {
        if (v == null || Double.isNaN(v) || Double.isInfinite(v)) {
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Invalid double {} for '{}', falling back to {}", v, key, fallback);
            return Math.max(min, Math.min(max, fallback));
        }
        if (v < min || v > max) {
            double clamped = Math.max(min, Math.min(max, v));
            SakuraMemorial.LOGGER.warn("[SakuraConfig] Out-of-range double {} for '{}' (allowed {}..{}), clamped to {}",
                    v, key, min, max, clamped);
            return clamped;
        }
        return v;
    }

    public static boolean safeBoolean(@Nullable Boolean v, boolean fallback) {
        return v != null ? v : fallback;
    }

    // ==================== Parsed Whitelist Records ====================

    public record ParsedSolidFuel(ResourceLocation itemId, long baseAePerTick, int burnTicks) {
    }

    public record ParsedFluidFuel(ResourceLocation fluidId, long baseAePerTick, int burnTicksPerUnit, int unitMb) {
    }

    public record ParsedChemicalFuel(ResourceLocation chemicalId, long baseAePerTick, int burnTicksPerUnit, long unitMb) {
    }

    public enum CoolantMediaKind {
        FLUID,
        CHEMICAL,
        SOLID
    }

    public record ParsedCoolant(
            ResourceLocation id,
            CoolantMediaKind mediaKind,
            int tier,
            int intervalTicks,
            int mbPerInterval,
            double multiplier,
            @Nullable CoolantMediaKind byproductKind,
            @Nullable ResourceLocation byproductId,
            int byproductMb
    ) {
        public ResourceLocation fluidId() {
            return id;
        }

        public boolean isChemical() {
            return mediaKind == CoolantMediaKind.CHEMICAL;
        }

        public boolean isSolid() {
            return mediaKind == CoolantMediaKind.SOLID;
        }

        public boolean isFluid() {
            return mediaKind == CoolantMediaKind.FLUID;
        }

        public boolean hasByproduct() {
            return byproductKind != null && byproductId != null && byproductMb > 0;
        }
    }

    public record ParsedBlockWhitelist(Set<ResourceLocation> blockIds, Set<TagKey<Block>> blockTags) {
        public static final ParsedBlockWhitelist EMPTY = new ParsedBlockWhitelist(Set.of(), Set.of());
    }

    public static final long FUEL_AE_MIN = 1L;
    public static final long FUEL_AE_MAX = 1_000_000_000_000L;
    public static final int FUEL_TICKS_MIN = 1;
    public static final int FUEL_TICKS_MAX = 1_000_000;
    public static final int FUEL_UNIT_MB_MIN = 1;
    public static final int FUEL_UNIT_MB_MAX = 256_000;
    public static final int COOLANT_TIER_MIN = 1;
    public static final int COOLANT_TIER_MAX = 3;
    public static final int COOLANT_INTERVAL_MIN = 1;
    public static final int COOLANT_INTERVAL_MAX = 1_200;
    public static final int COOLANT_MB_MIN = 1;
    public static final int COOLANT_MB_MAX = 256_000;
    public static final double COOLANT_MULT_MIN = 0.1;
    public static final double COOLANT_MULT_MAX = 10_000.0;

    public static List<ParsedSolidFuel> parseSolidFuels(@Nullable List<? extends String> rawList) {
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<ParsedSolidFuel> out = new ArrayList<>(rawList.size());
        for (String raw : rawList) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            if (parts.length != 3) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping malformed astral_spire.solidFuels entry (expected 'modid:item|baseAePerTick|burnTicks'): {}", trimmed);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(parts[0].trim());
            if (id == null) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid item ID in astral_spire.solidFuels: {}", trimmed);
                continue;
            }
            try {
                long ae = Long.parseLong(parts[1].trim());
                int ticks = Integer.parseInt(parts[2].trim());
                if (ae <= 0L || ticks <= 0) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping non-positive numbers in astral_spire.solidFuels: {}", trimmed);
                    continue;
                }
                ae = Math.max(FUEL_AE_MIN, Math.min(FUEL_AE_MAX, ae));
                ticks = Math.max(FUEL_TICKS_MIN, Math.min(FUEL_TICKS_MAX, ticks));
                out.add(new ParsedSolidFuel(id, ae, ticks));
            } catch (NumberFormatException ex) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping unparseable numbers in astral_spire.solidFuels: {}", trimmed);
            }
        }
        return List.copyOf(out);
    }

    public static List<ParsedFluidFuel> parseFluidFuels(@Nullable List<? extends String> rawList) {
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<ParsedFluidFuel> out = new ArrayList<>(rawList.size());
        for (String raw : rawList) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            if (parts.length != 4) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping malformed astral_spire.fluidFuels entry (expected 'modid:fluid|baseAePerTick|burnTicksPerUnit|unitMb'): {}", trimmed);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(parts[0].trim());
            if (id == null) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid fluid ID in astral_spire.fluidFuels: {}", trimmed);
                continue;
            }
            try {
                long ae = Long.parseLong(parts[1].trim());
                int ticks = Integer.parseInt(parts[2].trim());
                int unitMb = Integer.parseInt(parts[3].trim());
                if (ae <= 0L || ticks <= 0 || unitMb <= 0) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping non-positive numbers in astral_spire.fluidFuels: {}", trimmed);
                    continue;
                }
                ae = Math.max(FUEL_AE_MIN, Math.min(FUEL_AE_MAX, ae));
                ticks = Math.max(FUEL_TICKS_MIN, Math.min(FUEL_TICKS_MAX, ticks));
                unitMb = Math.max(FUEL_UNIT_MB_MIN, Math.min(FUEL_UNIT_MB_MAX, unitMb));
                out.add(new ParsedFluidFuel(id, ae, ticks, unitMb));
            } catch (NumberFormatException ex) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping unparseable numbers in astral_spire.fluidFuels: {}", trimmed);
            }
        }
        return List.copyOf(out);
    }

    public static List<ParsedChemicalFuel> parseChemicalFuels(@Nullable List<? extends String> rawList) {
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<ParsedChemicalFuel> out = new ArrayList<>(rawList.size());
        for (String raw : rawList) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            if (parts.length != 4) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping malformed astral_spire.chemicalFuels entry (expected 'modid:chemical|baseAePerTick|burnTicksPerUnit|unitMb'): {}", trimmed);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(parts[0].trim());
            if (id == null) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid chemical ID in astral_spire.chemicalFuels: {}", trimmed);
                continue;
            }
            try {
                long ae = Long.parseLong(parts[1].trim());
                int ticks = Integer.parseInt(parts[2].trim());
                long unitMb = Long.parseLong(parts[3].trim());
                if (ae <= 0L || ticks <= 0 || unitMb <= 0L) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping non-positive numbers in astral_spire.chemicalFuels: {}", trimmed);
                    continue;
                }
                ae = Math.max(FUEL_AE_MIN, Math.min(FUEL_AE_MAX, ae));
                ticks = Math.max(FUEL_TICKS_MIN, Math.min(FUEL_TICKS_MAX, ticks));
                unitMb = Math.max(FUEL_UNIT_MB_MIN, Math.min(FUEL_UNIT_MB_MAX, unitMb));
                out.add(new ParsedChemicalFuel(id, ae, ticks, unitMb));
            } catch (NumberFormatException ex) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping unparseable numbers in astral_spire.chemicalFuels: {}", trimmed);
            }
        }
        return List.copyOf(out);
    }

    public static List<ParsedCoolant> parseCoolants(@Nullable List<? extends String> rawList) {
        return parseCoolantsInternal(rawList, CoolantMediaKind.FLUID, "astral_spire.coolants");
    }

    public static List<ParsedCoolant> parseChemicalCoolants(@Nullable List<? extends String> rawList) {
        return parseCoolantsInternal(rawList, CoolantMediaKind.CHEMICAL, "astral_spire.chemicalCoolants");
    }

    public static List<ParsedCoolant> parseSolidCoolants(@Nullable List<? extends String> rawList) {
        return parseCoolantsInternal(rawList, CoolantMediaKind.SOLID, "astral_spire.solidCoolants");
    }

    private static List<ParsedCoolant> parseCoolantsInternal(
            @Nullable List<? extends String> rawList,
            CoolantMediaKind mediaKind,
            String configKey
    ) {
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<ParsedCoolant> out = new ArrayList<>(rawList.size());
        for (String raw : rawList) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            if (parts.length != 5 && parts.length != 7) {
                SakuraMemorial.LOGGER.warn(
                        "[SakuraConfig] Skipping malformed {} entry (expected 5 or 7 pipe-separated fields): {}",
                        configKey, trimmed);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(parts[0].trim());
            if (id == null) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid ID in {}: {}", configKey, trimmed);
                continue;
            }
            try {
                int tier = Integer.parseInt(parts[1].trim());
                int interval = Integer.parseInt(parts[2].trim());
                int mb = Integer.parseInt(parts[3].trim());
                double mult = Double.parseDouble(parts[4].trim());
                if (Double.isNaN(mult) || Double.isInfinite(mult) || mult <= 0.0 || interval <= 0 || mb <= 0) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid numeric values in {}: {}", configKey, trimmed);
                    continue;
                }
                tier = Math.max(COOLANT_TIER_MIN, Math.min(COOLANT_TIER_MAX, tier));
                interval = Math.max(COOLANT_INTERVAL_MIN, Math.min(COOLANT_INTERVAL_MAX, interval));
                mb = Math.max(COOLANT_MB_MIN, Math.min(COOLANT_MB_MAX, mb));
                mult = Math.max(COOLANT_MULT_MIN, Math.min(COOLANT_MULT_MAX, mult));

                CoolantMediaKind byproductKind = null;
                ResourceLocation byproductId = null;
                int byproductMb = 0;
                if (parts.length == 7) {
                    String bpRaw = parts[5].trim();
                    int bpAmt = Integer.parseInt(parts[6].trim());
                    if (!bpRaw.isEmpty() && bpAmt > 0) {
                        if (bpRaw.startsWith("fluid:")) {
                            byproductKind = CoolantMediaKind.FLUID;
                            byproductId = ResourceLocation.tryParse(bpRaw.substring("fluid:".length()).trim());
                        } else if (bpRaw.startsWith("chemical:")) {
                            byproductKind = CoolantMediaKind.CHEMICAL;
                            byproductId = ResourceLocation.tryParse(bpRaw.substring("chemical:".length()).trim());
                        } else {
                            byproductKind = (mediaKind == CoolantMediaKind.CHEMICAL)
                                    ? CoolantMediaKind.CHEMICAL
                                    : CoolantMediaKind.FLUID;
                            byproductId = ResourceLocation.tryParse(bpRaw);
                        }
                        if (byproductId == null) {
                            SakuraMemorial.LOGGER.warn("[SakuraConfig] Ignoring invalid byproduct ID in {}: {}", configKey, trimmed);
                            byproductKind = null;
                        } else {
                            byproductMb = Math.max(COOLANT_MB_MIN, Math.min(COOLANT_MB_MAX, bpAmt));
                        }
                    }
                }

                out.add(new ParsedCoolant(id, mediaKind, tier, interval, mb, mult, byproductKind, byproductId, byproductMb));
            } catch (NumberFormatException ex) {
                SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping unparseable numbers in {}: {}", configKey, trimmed);
            }
        }
        return List.copyOf(out);
    }

    public static ParsedBlockWhitelist parseBlockWhitelist(@Nullable List<? extends String> rawList, String configKey) {
        if (rawList == null || rawList.isEmpty()) {
            return ParsedBlockWhitelist.EMPTY;
        }
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        Set<TagKey<Block>> tags = new LinkedHashSet<>();
        for (String raw : rawList) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("#")) {
                ResourceLocation tagLoc = ResourceLocation.tryParse(trimmed.substring(1).trim());
                if (tagLoc == null) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid block tag '{}' in {}", trimmed, configKey);
                    continue;
                }
                tags.add(TagKey.create(Registries.BLOCK, tagLoc));
            } else {
                ResourceLocation blockLoc = ResourceLocation.tryParse(trimmed);
                if (blockLoc == null) {
                    SakuraMemorial.LOGGER.warn("[SakuraConfig] Skipping invalid block ID '{}' in {}", trimmed, configKey);
                    continue;
                }
                ids.add(blockLoc);
            }
        }
        return new ParsedBlockWhitelist(Set.copyOf(ids), Set.copyOf(tags));
    }
}
