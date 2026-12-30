package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.config.ConfigSanitizer;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Config-driven power generation, exclusive solid/fluid/chemical fuel tables, dimension passive multiplier,
 * and dynamic T1–T3 coolant rules for the Astral Convergence Spire multiblock.
 */
public final class AstralSpireFuelHelper {

    public static final long BASE_PASSIVE_AE_PER_TICK = 16_000L;
    public static final long FE_PER_AE = 2L;

    private static final DecimalFormat MULT_FMT =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public record FuelSpec(long baseAePerTick, int burnTicks) {
    }

    public record ExclusiveFuelEntry(Item item, long baseAePerTick, int burnTicks) {
    }

    public record FluidFuelSpec(long baseAePerTick, int burnTicksPerUnit, int unitMb) {
    }

    public record ExclusiveFluidFuelEntry(Fluid fluid, long baseAePerTick, int burnTicksPerUnit, int unitMb) {
    }

    public record ChemicalFuelSpec(long baseAePerTick, int burnTicksPerUnit, long unitMb) {
    }

    public record ExclusiveChemicalFuelEntry(ResourceLocation chemicalId, long baseAePerTick, int burnTicksPerUnit, long unitMb) {
    }

    public record CoolantByproductSpec(
            ConfigSanitizer.CoolantMediaKind kind,
            ResourceLocation id,
            int amountMb
    ) {
        public boolean isChemical() {
            return kind == ConfigSanitizer.CoolantMediaKind.CHEMICAL;
        }
    }

    public record CoolantSpec(
            @Nullable Fluid fluid,
            @Nullable Item item,
            ResourceLocation id,
            ConfigSanitizer.CoolantMediaKind mediaKind,
            int tier,
            int intervalTicks,
            int mbPerInterval,
            double multiplier,
            @Nullable CoolantByproductSpec byproduct,
            int orderIndex
    ) {
        public ResourceLocation fluidId() {
            return id;
        }

        public boolean isChemical() {
            return mediaKind == ConfigSanitizer.CoolantMediaKind.CHEMICAL;
        }

        public boolean isSolid() {
            return mediaKind == ConfigSanitizer.CoolantMediaKind.SOLID;
        }

        public boolean isFluid() {
            return mediaKind == ConfigSanitizer.CoolantMediaKind.FLUID;
        }

        public CoolantTier coolantTier() {
            return CoolantTier.fromRank(tier);
        }

        public String multiplierLabel() {
            return formatMultiplier(multiplier);
        }

        public boolean hasByproduct() {
            return byproduct != null && byproduct.amountMb() > 0;
        }
    }

    public record PassiveBreakdown(long passiveAePerTick, String dimKey, String multiplierText) {
    }

    public enum CoolantTier {
        NONE(0, 1.0, 0, 1, "gui.sakuramemorial.spire.coolant.none", "×1"),
        T1_WATER(1, 1.5, 1, 1, "gui.sakuramemorial.spire.coolant.t1", "×1.5"),
        T2_GLACIAL_AETHER(2, 16.0, 1, 1, "gui.sakuramemorial.spire.coolant.t2", "×16"),
        T3_STELLAR_PERMAFROST(3, 64.0, 125, 20, "gui.sakuramemorial.spire.coolant.t3", "×64");

        private final int rank;
        private final double multiplier;
        private final int mbPerInterval;
        private final int intervalTicks;
        private final String translationKey;
        private final String multiplierLabel;

        CoolantTier(int rank, double multiplier, int mbPerInterval, int intervalTicks, String translationKey, String multiplierLabel) {
            this.rank = rank;
            this.multiplier = multiplier;
            this.mbPerInterval = mbPerInterval;
            this.intervalTicks = intervalTicks;
            this.translationKey = translationKey;
            this.multiplierLabel = multiplierLabel;
        }

        public int rank() {
            return rank;
        }

        public double multiplier() {
            CoolantSpec rep = getRepresentativeCoolantForTier(rank);
            return rep != null ? rep.multiplier() : multiplier;
        }

        public int mbPerInterval() {
            CoolantSpec rep = getRepresentativeCoolantForTier(rank);
            return rep != null ? rep.mbPerInterval() : mbPerInterval;
        }

        public int intervalTicks() {
            CoolantSpec rep = getRepresentativeCoolantForTier(rank);
            return rep != null ? rep.intervalTicks() : intervalTicks;
        }

        public String translationKey() {
            return translationKey;
        }

        public String multiplierLabel() {
            if (rank == 0) {
                return "×1";
            }
            CoolantSpec rep = getRepresentativeCoolantForTier(rank);
            return rep != null ? rep.multiplierLabel() : multiplierLabel;
        }

        public static CoolantTier fromRank(int rank) {
            return switch (rank) {
                case 3 -> T3_STELLAR_PERMAFROST;
                case 2 -> T2_GLACIAL_AETHER;
                case 1 -> T1_WATER;
                default -> NONE;
            };
        }
    }

    private record BakedTables(
            int revision,
            Map<Item, FuelSpec> solidFuels,
            List<ExclusiveFuelEntry> solidEntries,
            Map<Fluid, FluidFuelSpec> fluidFuels,
            List<ExclusiveFluidFuelEntry> fluidEntries,
            Map<ResourceLocation, ChemicalFuelSpec> chemicalFuels,
            List<ExclusiveChemicalFuelEntry> chemicalEntries,
            Map<Fluid, CoolantSpec> coolantByFluid,
            Map<ResourceLocation, CoolantSpec> coolantByChemical,
            Map<Item, CoolantSpec> coolantByItem,
            Map<Fluid, CoolantSpec> liquidChemicalCoolantByFluid,
            List<CoolantSpec> allCoolants,
            List<List<CoolantSpec>> coolantsByTier // indices 0..3
    ) {
    }

    private static final AtomicInteger CONFIG_REVISION = new AtomicInteger(1);
    private static volatile BakedTables cachedTables;

    private AstralSpireFuelHelper() {
    }

    /**
     * Invalidates resolved registry tables so the next access rebuilds immutable snapshots from
     * {@link SakuraServerConfig}. Safe to invoke before registries finish populating.
     */
    public static void bakeFromConfig() {
        CONFIG_REVISION.incrementAndGet();
        cachedTables = null;
    }

    private static BakedTables tables() {
        int rev = CONFIG_REVISION.get();
        BakedTables t = cachedTables;
        if (t != null && t.revision() == rev) {
            return t;
        }
        BakedTables built = buildTables(rev);
        cachedTables = built;
        return built;
    }

    private static BakedTables buildTables(int rev) {
        // 1. Solid fuels (later entry overrides duplicate item ID)
        Map<Item, FuelSpec> solidMap = new LinkedHashMap<>();
        for (ConfigSanitizer.ParsedSolidFuel parsed : SakuraServerConfig.getSpireSolidFuels()) {
            Item item = BuiltInRegistries.ITEM.get(parsed.itemId());
            if (item == Items.AIR) {
                continue;
            }
            solidMap.put(item, new FuelSpec(parsed.baseAePerTick(), parsed.burnTicks()));
        }
        List<ExclusiveFuelEntry> solidEntries = new ArrayList<>(solidMap.size());
        for (Map.Entry<Item, FuelSpec> e : solidMap.entrySet()) {
            solidEntries.add(new ExclusiveFuelEntry(e.getKey(), e.getValue().baseAePerTick(), e.getValue().burnTicks()));
        }

        // 2. Fluid fuels (source-normalized; later entry overrides duplicate source fluid)
        Map<Fluid, FluidFuelSpec> fluidMap = new LinkedHashMap<>();
        for (ConfigSanitizer.ParsedFluidFuel parsed : SakuraServerConfig.getSpireFluidFuels()) {
            Fluid raw = BuiltInRegistries.FLUID.get(parsed.fluidId());
            if (raw == Fluids.EMPTY) {
                continue;
            }
            Fluid src = normalizeToSource(raw);
            fluidMap.put(src, new FluidFuelSpec(parsed.baseAePerTick(), parsed.burnTicksPerUnit(), parsed.unitMb()));
        }
        List<ExclusiveFluidFuelEntry> fluidEntries = new ArrayList<>(fluidMap.size());
        for (Map.Entry<Fluid, FluidFuelSpec> e : fluidMap.entrySet()) {
            fluidEntries.add(new ExclusiveFluidFuelEntry(
                    e.getKey(), e.getValue().baseAePerTick(), e.getValue().burnTicksPerUnit(), e.getValue().unitMb()));
        }

        // 3. Chemical fuels (later entry overrides duplicate chemical ID)
        Map<ResourceLocation, ChemicalFuelSpec> chemMap = new LinkedHashMap<>();
        for (ConfigSanitizer.ParsedChemicalFuel parsed : SakuraServerConfig.getSpireChemicalFuels()) {
            chemMap.put(parsed.chemicalId(),
                    new ChemicalFuelSpec(parsed.baseAePerTick(), parsed.burnTicksPerUnit(), parsed.unitMb()));
        }
        List<ExclusiveChemicalFuelEntry> chemEntries = new ArrayList<>(chemMap.size());
        for (Map.Entry<ResourceLocation, ChemicalFuelSpec> e : chemMap.entrySet()) {
            chemEntries.add(new ExclusiveChemicalFuelEntry(
                    e.getKey(), e.getValue().baseAePerTick(), e.getValue().burnTicksPerUnit(), e.getValue().unitMb()));
        }

        // 4. Coolants (fluid + optional Mekanism chemical + solid; later entry overrides duplicate ID)
        Map<Fluid, CoolantSpec> coolantMap = new LinkedHashMap<>();
        int idx = 0;
        for (ConfigSanitizer.ParsedCoolant parsed : SakuraServerConfig.getSpireCoolants()) {
            Fluid raw = BuiltInRegistries.FLUID.get(parsed.id());
            if (raw == Fluids.EMPTY) {
                idx++;
                continue;
            }
            Fluid src = normalizeToSource(raw);
            ResourceLocation srcId = BuiltInRegistries.FLUID.getKey(src);
            CoolantByproductSpec byproduct = resolveByproductSpec(parsed);
            coolantMap.put(src, new CoolantSpec(
                    src, null, srcId, ConfigSanitizer.CoolantMediaKind.FLUID,
                    parsed.tier(), parsed.intervalTicks(), parsed.mbPerInterval(),
                    parsed.multiplier(), byproduct, idx++));
        }

        Map<ResourceLocation, CoolantSpec> chemCoolantMap = new LinkedHashMap<>();
        Map<Fluid, CoolantSpec> liquidChemFluidMap = new LinkedHashMap<>();
        if (PhasorChemicalBridge.isMekanismLoaded()) {
            for (ConfigSanitizer.ParsedCoolant parsed : SakuraServerConfig.getSpireChemicalCoolants()) {
                if (!PhasorChemicalBridge.isRegisteredChemical(parsed.id())) {
                    idx++;
                    continue;
                }
                CoolantByproductSpec byproduct = resolveByproductSpec(parsed);
                CoolantSpec spec = new CoolantSpec(
                        null, null, parsed.id(), ConfigSanitizer.CoolantMediaKind.CHEMICAL,
                        parsed.tier(), parsed.intervalTicks(), parsed.mbPerInterval(),
                        parsed.multiplier(), byproduct, idx++);
                chemCoolantMap.put(parsed.id(), spec);

                // Resolve corresponding liquid fluid variant for Weeping Rime harvesting (e.g. mekanism:oxygen -> fluid mekanism:oxygen or liquid_<path>)
                Fluid liq = BuiltInRegistries.FLUID.get(parsed.id());
                if (liq == Fluids.EMPTY) {
                    ResourceLocation altId = ResourceLocation.fromNamespaceAndPath(
                            parsed.id().getNamespace(), "liquid_" + parsed.id().getPath());
                    liq = BuiltInRegistries.FLUID.get(altId);
                }
                if (liq != Fluids.EMPTY) {
                    Fluid srcLiq = normalizeToSource(liq);
                    if (!coolantMap.containsKey(srcLiq)) {
                        liquidChemFluidMap.putIfAbsent(srcLiq, spec);
                    }
                }
            }
        }

        Map<Item, CoolantSpec> solidCoolantMap = new LinkedHashMap<>();
        for (ConfigSanitizer.ParsedCoolant parsed : SakuraServerConfig.getSpireSolidCoolants()) {
            Item item = BuiltInRegistries.ITEM.get(parsed.id());
            if (item == Items.AIR) {
                idx++;
                continue;
            }
            CoolantByproductSpec byproduct = resolveByproductSpec(parsed);
            solidCoolantMap.put(item, new CoolantSpec(
                    null, item, parsed.id(), ConfigSanitizer.CoolantMediaKind.SOLID,
                    parsed.tier(), parsed.intervalTicks(), parsed.mbPerInterval(),
                    parsed.multiplier(), byproduct, idx++));
        }

        Comparator<CoolantSpec> priorityOrder = Comparator
                .comparingInt(CoolantSpec::tier).reversed()
                .thenComparing(Comparator.comparingDouble(CoolantSpec::multiplier).reversed())
                .thenComparingInt(CoolantSpec::orderIndex);

        List<CoolantSpec> allCoolants = new ArrayList<>(coolantMap.size() + chemCoolantMap.size() + solidCoolantMap.size());
        allCoolants.addAll(coolantMap.values());
        allCoolants.addAll(chemCoolantMap.values());
        allCoolants.addAll(solidCoolantMap.values());
        allCoolants.sort(priorityOrder);

        List<List<CoolantSpec>> byTier = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            byTier.add(new ArrayList<>());
        }
        for (CoolantSpec spec : allCoolants) {
            if (spec.tier() >= 1 && spec.tier() <= 3) {
                byTier.get(spec.tier()).add(spec);
            }
        }
        List<List<CoolantSpec>> immutableByTier = List.of(
                List.of(),
                List.copyOf(byTier.get(1)),
                List.copyOf(byTier.get(2)),
                List.copyOf(byTier.get(3))
        );

        return new BakedTables(
                rev,
                Map.copyOf(solidMap),
                List.copyOf(solidEntries),
                Map.copyOf(fluidMap),
                List.copyOf(fluidEntries),
                Map.copyOf(chemMap),
                List.copyOf(chemEntries),
                Map.copyOf(coolantMap),
                Map.copyOf(chemCoolantMap),
                Map.copyOf(solidCoolantMap),
                Map.copyOf(liquidChemFluidMap),
                List.copyOf(allCoolants),
                immutableByTier
        );
    }

    @Nullable
    private static CoolantByproductSpec resolveByproductSpec(ConfigSanitizer.ParsedCoolant parsed) {
        if (!parsed.hasByproduct() || parsed.byproductKind() == null || parsed.byproductId() == null) {
            return null;
        }
        if (parsed.byproductKind() == ConfigSanitizer.CoolantMediaKind.FLUID) {
            Fluid raw = BuiltInRegistries.FLUID.get(parsed.byproductId());
            if (raw == Fluids.EMPTY) {
                return null;
            }
            Fluid src = normalizeToSource(raw);
            return new CoolantByproductSpec(
                    ConfigSanitizer.CoolantMediaKind.FLUID,
                    BuiltInRegistries.FLUID.getKey(src),
                    parsed.byproductMb());
        }
        if (PhasorChemicalBridge.isMekanismLoaded()
                && PhasorChemicalBridge.isRegisteredChemical(parsed.byproductId())) {
            return new CoolantByproductSpec(
                    ConfigSanitizer.CoolantMediaKind.CHEMICAL,
                    parsed.byproductId(),
                    parsed.byproductMb());
        }
        return null;
    }

    public static Fluid normalizeToSource(Fluid fluid) {
        if (fluid instanceof FlowingFluid ff) {
            Fluid src = ff.getSource();
            if (src != null && src != Fluids.EMPTY) {
                return src;
            }
        }
        return fluid;
    }

    public static String formatMultiplier(double mult) {
        if (!Double.isFinite(mult) || mult <= 0.0) {
            return "×1";
        }
        return "×" + MULT_FMT.format(mult);
    }

    // ==================== Solid Fuel API ====================

    @Nullable
    public static FuelSpec getExclusiveFuelSpec(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return tables().solidFuels().get(stack.getItem());
    }

    public static List<ExclusiveFuelEntry> getExclusiveFuelEntries() {
        return tables().solidEntries();
    }

    @Nullable
    public static FuelSpec getSolidFuelSpec(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        FuelSpec exclusive = getExclusiveFuelSpec(stack);
        if (exclusive != null) {
            return exclusive;
        }
        if (SakuraServerConfig.isSpireInheritBasicGeneratorFuels()) {
            int inheritedBurn = GeneratorFuelHelper.getSolidBurnTicks(stack);
            if (inheritedBurn > 0) {
                return new FuelSpec(Math.round(GeneratorFuelHelper.AE_PER_BURN_TICK), inheritedBurn);
            }
        }
        return null;
    }

    public static boolean isAllowedSolidFuel(ItemStack stack) {
        return getSolidFuelSpec(stack) != null;
    }

    // ==================== Fluid Fuel API ====================

    @Nullable
    public static FluidFuelSpec getExclusiveFluidFuelSpec(@Nullable FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return getExclusiveFluidFuelSpec(stack.getFluid());
    }

    @Nullable
    public static FluidFuelSpec getExclusiveFluidFuelSpec(@Nullable Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return null;
        }
        return tables().fluidFuels().get(normalizeToSource(fluid));
    }

    public static List<ExclusiveFluidFuelEntry> getExclusiveFluidFuelEntries() {
        return tables().fluidEntries();
    }

    public static boolean isAllowedFluidFuel(@Nullable FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (getExclusiveFluidFuelSpec(stack) != null) {
            return true;
        }
        return SakuraServerConfig.isSpireInheritBasicGeneratorFuels()
                && GeneratorFuelHelper.isAllowedFluidFuel(stack);
    }

    // ==================== Chemical Fuel API ====================

    @Nullable
    public static ChemicalFuelSpec getExclusiveChemicalFuelSpec(@Nullable ResourceLocation chemicalId) {
        if (chemicalId == null) {
            return null;
        }
        return tables().chemicalFuels().get(chemicalId);
    }

    public static boolean isExclusiveChemicalFuel(@Nullable ResourceLocation chemicalId) {
        return getExclusiveChemicalFuelSpec(chemicalId) != null;
    }

    public static List<ExclusiveChemicalFuelEntry> getExclusiveChemicalFuelEntries() {
        return tables().chemicalEntries();
    }

    // ==================== Coolant & Passive API ====================

    @Nullable
    public static CoolantSpec resolveCoolantSpec(@Nullable FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return resolveCoolantSpec(stack.getFluid());
    }

    @Nullable
    public static CoolantSpec resolveCoolantSpec(@Nullable Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return null;
        }
        return tables().coolantByFluid().get(normalizeToSource(fluid));
    }

    public static CoolantTier resolveCoolantTier(@Nullable FluidStack stack) {
        CoolantSpec spec = resolveCoolantSpec(stack);
        return spec != null ? spec.coolantTier() : CoolantTier.NONE;
    }

    public static CoolantTier resolveCoolantTier(@Nullable Fluid fluid) {
        CoolantSpec spec = resolveCoolantSpec(fluid);
        return spec != null ? spec.coolantTier() : CoolantTier.NONE;
    }

    @Nullable
    public static CoolantSpec resolveChemicalCoolantSpec(@Nullable ResourceLocation chemicalId) {
        if (chemicalId == null) {
            return null;
        }
        return tables().coolantByChemical().get(chemicalId);
    }

    public static CoolantTier resolveChemicalCoolantTier(@Nullable ResourceLocation chemicalId) {
        CoolantSpec spec = resolveChemicalCoolantSpec(chemicalId);
        return spec != null ? spec.coolantTier() : CoolantTier.NONE;
    }

    public static boolean isAllowedSpireChemicalCoolant(@Nullable ResourceLocation chemicalId) {
        return resolveChemicalCoolantSpec(chemicalId) != null;
    }

    @Nullable
    public static CoolantSpec resolveSolidCoolantSpec(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return resolveSolidCoolantSpec(stack.getItem());
    }

    @Nullable
    public static CoolantSpec resolveSolidCoolantSpec(@Nullable Item item) {
        if (item == null || item == Items.AIR) {
            return null;
        }
        return tables().coolantByItem().get(item);
    }

    public static CoolantTier resolveSolidCoolantTier(@Nullable ItemStack stack) {
        CoolantSpec spec = resolveSolidCoolantSpec(stack);
        return spec != null ? spec.coolantTier() : CoolantTier.NONE;
    }

    public static boolean isAllowedSpireSolidCoolant(@Nullable ItemStack stack) {
        return resolveSolidCoolantSpec(stack) != null;
    }

    @Nullable
    public static CoolantSpec resolveWeepingRimeFluidCoolantSpec(@Nullable Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return null;
        }
        Fluid src = normalizeToSource(fluid);
        CoolantSpec direct = tables().coolantByFluid().get(src);
        if (direct != null) {
            return direct;
        }
        return tables().liquidChemicalCoolantByFluid().get(src);
    }

    public static Map<Fluid, CoolantSpec> getLiquidChemicalCoolantFluidMap() {
        return tables().liquidChemicalCoolantByFluid();
    }

    public static boolean isAllowedSpireCoolant(@Nullable FluidStack stack) {
        return resolveCoolantSpec(stack) != null;
    }

    public static List<CoolantSpec> getAllCoolantSpecs() {
        return tables().allCoolants();
    }

    public static List<CoolantSpec> getCoolantsForTier(int tierRank) {
        if (tierRank < 1 || tierRank > 3) {
            return List.of();
        }
        return tables().coolantsByTier().get(tierRank);
    }

    @Nullable
    public static CoolantSpec getRepresentativeCoolantForTier(int tierRank) {
        List<CoolantSpec> list = getCoolantsForTier(tierRank);
        return list.isEmpty() ? null : list.getFirst();
    }

    public static PassiveBreakdown computePassive(@Nullable Level level, BlockPos controllerPos, BlockPos apexAbovePos) {
        if (level == null) {
            return new PassiveBreakdown(BASE_PASSIVE_AE_PER_TICK, "gui.sakuramemorial.spire.dim.overworld_day", "×1");
        }
        var dim = level.dimension();
        if (dim == Level.OVERWORLD) {
            if (level.isNight()) {
                return new PassiveBreakdown(32_000L, "gui.sakuramemorial.spire.dim.overworld_night", "×2");
            }
            return new PassiveBreakdown(16_000L, "gui.sakuramemorial.spire.dim.overworld_day", "×1");
        }
        if (dim == Level.NETHER) {
            if (controllerPos.getY() >= 128) {
                return new PassiveBreakdown(64_000L, "gui.sakuramemorial.spire.dim.nether_roof", "×4");
            }
            return new PassiveBreakdown(1_000L, "gui.sakuramemorial.spire.dim.nether_below", "×0.0625");
        }
        if (dim == Level.END) {
            return new PassiveBreakdown(40_000L, "gui.sakuramemorial.spire.dim.end", "×2.5");
        }
        if (level.canSeeSky(apexAbovePos)) {
            return new PassiveBreakdown(32_000L, "gui.sakuramemorial.spire.dim.other_sky", "×2");
        }
        return new PassiveBreakdown(8_000L, "gui.sakuramemorial.spire.dim.other_indoor", "×0.5");
    }
}
