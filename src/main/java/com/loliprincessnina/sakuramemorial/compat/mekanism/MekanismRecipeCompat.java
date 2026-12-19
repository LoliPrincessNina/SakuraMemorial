package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Mekanism recipe adapter. MUST ONLY be invoked via {@link MekanismRecipeBridge}
 * when {@code ModList.get().isLoaded("mekanism")} is true. Requires zero compile-time Mekanism dependency.
 *
 * Adapts:
 * - Vaporization / Condensation (mekanism:rotary)
 * - Sublimation (mekanism:oxidizing) & Deposition (mekanism:crystallizing)
 * - Crushing (mekanism:crushing), Combining (mekanism:combining), Sawing (mekanism:sawing)
 * - 18 Mekanism Phasor modules (Infusing, Compressing, Purifying, Injecting, Dissolution, Washing,
 *   Reaction, Centrifuging, Nutritional Liquifier, Pigment Extracting/Painting/Mixing, Activating,
 *   Nucleosynthesizing, Chemical Infusing, Separating, Evaporating, SPS)
 */
public final class MekanismRecipeCompat {

    private static final ResourceLocation ROTARY_TYPE_ID = ResourceLocation.parse("mekanism:rotary");
    private static final ResourceLocation OXIDIZING_TYPE_ID = ResourceLocation.parse("mekanism:oxidizing");
    private static final ResourceLocation CRYSTALLIZING_TYPE_ID = ResourceLocation.parse("mekanism:crystallizing");
    private static final ResourceLocation CRUSHING_TYPE_ID = ResourceLocation.parse("mekanism:crushing");
    private static final ResourceLocation ENRICHING_TYPE_ID = ResourceLocation.parse("mekanism:enriching");
    private static final ResourceLocation SMELTING_TYPE_ID = ResourceLocation.parse("mekanism:smelting");
    private static final ResourceLocation COMBINING_TYPE_ID = ResourceLocation.parse("mekanism:combining");
    private static final ResourceLocation METALLURGIC_INFUSING_ID = ResourceLocation.parse("mekanism:metallurgic_infusing");
    private static final ResourceLocation COMPRESSING_ID = ResourceLocation.parse("mekanism:compressing");
    private static final ResourceLocation PURIFYING_ID = ResourceLocation.parse("mekanism:purifying");
    private static final ResourceLocation INJECTING_ID = ResourceLocation.parse("mekanism:injecting");
    private static final ResourceLocation DISSOLUTION_ID = ResourceLocation.parse("mekanism:dissolution");
    private static final ResourceLocation WASHING_ID = ResourceLocation.parse("mekanism:washing");
    private static final ResourceLocation REACTION_ID = ResourceLocation.parse("mekanism:reaction");
    private static final ResourceLocation CENTRIFUGING_ID = ResourceLocation.parse("mekanism:centrifuging");
    private static final ResourceLocation CHEMICAL_CONVERSION_ID = ResourceLocation.parse("mekanism:chemical_conversion");
    private static final ResourceLocation PIGMENT_EXTRACTING_ID = ResourceLocation.parse("mekanism:pigment_extracting");
    private static final ResourceLocation PAINTING_ID = ResourceLocation.parse("mekanism:painting");
    private static final ResourceLocation ACTIVATING_ID = ResourceLocation.parse("mekanism:activating");
    private static final ResourceLocation NUCLEOSYNTHESIZING_ID = ResourceLocation.parse("mekanism:nucleosynthesizing");
    private static final ResourceLocation CHEMICAL_INFUSING_ID = ResourceLocation.parse("mekanism:chemical_infusing");
    private static final ResourceLocation SEPARATING_ID = ResourceLocation.parse("mekanism:separating");
    private static final ResourceLocation PIGMENT_MIXING_ID = ResourceLocation.parse("mekanism:pigment_mixing");
    private static final ResourceLocation EVAPORATING_ID = ResourceLocation.parse("mekanism:evaporating");
    private static final ResourceLocation SAWING_ID = ResourceLocation.parse("mekanism:sawing");
    private static final ResourceLocation POLONIUM_ID = ResourceLocation.parse("mekanism:polonium");
    private static final ResourceLocation ANTIMATTER_ID = ResourceLocation.parse("mekanism:antimatter");
    private static final ResourceLocation STEAM_ID = ResourceLocation.parse("mekanism:steam");
    private static final ResourceLocation NUTRITIONAL_PASTE_ID = ResourceLocation.parse("mekanism:nutritional_paste");

    private static final double FE_PER_AE = 2.0;
    private static final int DEFAULT_MEK_TICKS = 200;

    private MekanismRecipeCompat() {
    }

    // ==================== Live Mekanism Config Energy Reading (FE -> AE, 1 AE = 2 FE) ====================

    private static long readUsageFePerTick(String fieldName, long defaultFePerTick) {
        try {
            Class<?> cfgCls = Class.forName("mekanism.common.config.MekanismConfig");
            Object usage = cfgCls.getField("usage").get(null);
            Object valObj = usage.getClass().getField(fieldName).get(usage);
            Object raw = valObj.getClass().getMethod("get").invoke(valObj);
            if (raw instanceof Number n && n.longValue() > 0L) {
                return n.longValue();
            }
        } catch (Throwable ignored) {
        }
        return defaultFePerTick;
    }

    private static long readGeneralLong(String fieldName, long defaultVal) {
        try {
            Class<?> cfgCls = Class.forName("mekanism.common.config.MekanismConfig");
            Object general = cfgCls.getField("general").get(null);
            Object valObj = general.getClass().getField(fieldName).get(general);
            Object raw = valObj.getClass().getMethod("get").invoke(valObj);
            if (raw instanceof Number n && n.longValue() > 0L) {
                return n.longValue();
            }
        } catch (Throwable ignored) {
        }
        return defaultVal;
    }

    /** Computes AE for a standard Mekanism machine from UsageConfig FE/t * ticks / 2. */
    public static double computeMachineEnergyAe(String usageField, long defaultFePerTick, int ticks) {
        long fePerTick = readUsageFePerTick(usageField, defaultFePerTick);
        return Math.max(500.0, (fePerTick * (double) Math.max(1, ticks)) / FE_PER_AE);
    }

    /** Computes AE for Mekanism Antiprotonic Nucleosynthesizer from UsageConfig FE/t * recipe.getDuration() / 2. */
    public static double computeNucleosynthesizerEnergyAe(Recipe<?> recipe) {
        long fePerTick = readUsageFePerTick("antiprotonicNucleosynthesizer", 100_000L);
        int duration = 1000;
        try {
            Object durObj = invoke0(recipe, "getDuration");
            if (durObj instanceof Number n && n.intValue() > 0) {
                duration = n.intValue();
            }
        } catch (Throwable ignored) {
        }
        // Fallback minimum 25,000,000 AE for endgame Antimatter nucleosynthesis
        return Math.max(25_000_000.0, (fePerTick * (double) duration) / FE_PER_AE);
    }

    /** Computes AE for Mekanism PRC (pressurizedReactionBase * duration + recipe.getEnergyRequired()) / 2. */
    public static double computeReactionEnergyAe(Recipe<?> recipe) {
        long baseFePerTick = readUsageFePerTick("pressurizedReactionBase", 5L);
        int duration = 100;
        double extraFe = 0.0;
        try {
            Object durObj = invoke0(recipe, "getDuration");
            if (durObj instanceof Number n && n.intValue() > 0) {
                duration = n.intValue();
            }
            Object engObj = invoke0(recipe, "getEnergyRequired");
            if (engObj instanceof Number n && n.doubleValue() > 0.0) {
                extraFe = n.doubleValue();
            }
        } catch (Throwable ignored) {
        }
        double totalFe = baseFePerTick * (double) duration + extraFe;
        return Math.max(2500.0, totalFe / FE_PER_AE);
    }

    /** Computes AE for Mekanism Electrolytic Separator from recipe energyMultiplier * FROM_H2 * inputMb / 2. */
    public static double computeSeparatingEnergyAe(Recipe<?> recipe, int inputMb) {
        long h2FePerMb = readGeneralLong("FROM_H2", 200L);
        double mult = 1.0;
        try {
            Object mObj = invoke0(recipe, "getEnergyMultiplier");
            if (mObj instanceof Number n && n.doubleValue() > 0.0) {
                mult = n.doubleValue();
            }
        } catch (Throwable ignored) {
        }
        double totalFe = h2FePerMb * mult * Math.max(1, inputMb);
        return Math.max(500.0, totalFe / FE_PER_AE);
    }

    /** Reads configured Polonium mB per 1 mB Antimatter in SPS (default 1,000 mB). */
    public static long readSpsInputPerAntimatter() {
        return readGeneralLong("spsInputPerAntimatter", 1_000L);
    }

    /** Computes authentic AE per 1 mB Antimatter in SPS (default 1,000,000 FE * 1,000 mB / 2 = 500,000,000 AE). */
    public static double computeSpsEnergyAe() {
        long fePerInputMb = readGeneralLong("spsEnergyPerInput", 1_000_000L);
        long inputPerAntimatter = readSpsInputPerAntimatter();
        return Math.max(500_000_000.0, ((double) fePerInputMb * (double) inputPerAntimatter) / FE_PER_AE);
    }

    private static double computeItemChemEnergyAe(ResourceLocation typeId, Recipe<?> recipe) {
        if (NUCLEOSYNTHESIZING_ID.equals(typeId)) {
            return computeNucleosynthesizerEnergyAe(recipe);
        }
        if (METALLURGIC_INFUSING_ID.equals(typeId)) {
            return computeMachineEnergyAe("metallurgicInfuser", 50L, DEFAULT_MEK_TICKS);
        }
        if (COMPRESSING_ID.equals(typeId)) {
            return computeMachineEnergyAe("osmiumCompressor", 100L, DEFAULT_MEK_TICKS);
        }
        if (PURIFYING_ID.equals(typeId)) {
            return computeMachineEnergyAe("purificationChamber", 200L, DEFAULT_MEK_TICKS);
        }
        if (INJECTING_ID.equals(typeId)) {
            return computeMachineEnergyAe("chemicalInjectionChamber", 400L, DEFAULT_MEK_TICKS);
        }
        if (PAINTING_ID.equals(typeId)) {
            return computeMachineEnergyAe("paintingMachine", 100L, DEFAULT_MEK_TICKS);
        }
        return computeMachineEnergyAe("enrichmentChamber", 50L, DEFAULT_MEK_TICKS);
    }

    private static int readRecipeDurationClamped(Recipe<?> recipe, int fallback) {
        try {
            Object durObj = invoke0(recipe, "getDuration");
            if (durObj instanceof Number n && n.intValue() > 0) {
                return Math.max(20, Math.min(200, n.intValue()));
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static boolean matchesWhitelistItem(ItemStack out) {
        ItemStack target = com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        return com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
    }

    private static boolean matchesWhitelistFluid(FluidStack out) {
        ItemStack target = com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        return com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.matchesWhitelistFluidTarget(out, target);
    }

    public static Optional<MachineDynamicMatch> matchPhasorChemical(
            Level level,
            ResourceLocation recipeGroup,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank1,
            FluidTank inputFluidTank2,
            IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!(chemicalHandler instanceof PhasorChemicalCompat chem) || !PhasorChemicalCompat.MekReflect.AVAILABLE) {
            return Optional.empty();
        }
        if (com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.VAPORIZATION.equals(recipeGroup)) {
            return matchVaporization(level, inputFluidTank1, inputFluidTank2, chem, maxParallel);
        }
        if (com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.CONDENSATION.equals(recipeGroup)) {
            return matchCondensation(level, chem, maxParallel, sink);
        }
        if (com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.SUBLIMATION.equals(recipeGroup)) {
            return matchSublimation(level, inputItems, chem, maxParallel);
        }
        if (com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.DEPOSITION.equals(recipeGroup)) {
            return matchDeposition(level, chem, maxParallel, sink);
        }
        return Optional.empty();
    }

    // Liquid -> Gas (Rotary Fluid -> Chemical)
    private static Optional<MachineDynamicMatch> matchVaporization(
            Level level,
            FluidTank inputFluidTank1,
            FluidTank inputFluidTank2,
            PhasorChemicalCompat chem,
            int maxParallel
    ) {
        FluidTank[] tanks = {inputFluidTank1, inputFluidTank2};
        for (FluidTank ft : tanks) {
            if (ft == null) {
                continue;
            }
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, ROTARY_TYPE_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke0(recipe, "hasFluidToChemical"))) {
                        continue;
                    }
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", FluidStack.class, inFluid))) {
                        continue;
                    }
                    FluidStack reqFluid = getMatchingFluid(invoke0(recipe, "getFluidInput"), inFluid);
                    if (reqFluid.isEmpty()) {
                        continue;
                    }
                    Object singleOut = invoke1(recipe, "getChemicalOutput", FluidStack.class, reqFluid);
                    if (PhasorChemicalCompat.isEmpty(singleOut)) {
                        continue;
                    }
                    int reqAmt = Math.max(1, reqFluid.getAmount());
                    int unitScale = Math.max(1, 1000 / reqAmt);
                    long maxTotalOps = inFluid.getAmount() / reqAmt;
                    long maxScaledBatch = Math.min((long) maxParallel * unitScale, maxTotalOps);
                    if (maxScaledBatch <= 0L) {
                        continue;
                    }
                    long singleOutAmt = Math.max(1L, PhasorChemicalCompat.getAmount(singleOut));
                    long availSpace = chem.getTankCapacity(IPhasorChemicalHandler.OUTPUT_TANK)
                            - chem.getChemicalAmount(IPhasorChemicalHandler.OUTPUT_TANK);
                    int fitOps = (int) Math.min(Integer.MAX_VALUE / reqAmt, Math.min(maxScaledBatch, availSpace / singleOutAmt));
                    if (fitOps <= 0) {
                        continue;
                    }
                    Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fitOps);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int drainAmt = reqAmt * fitOps;
                        final long outAmt = singleOutAmt * fitOps;
                        int logicalBatch = Math.max(1, (int) Math.ceil(fitOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(
                                computeMachineEnergyAe("rotaryCondensentrator", 50L, DEFAULT_MEK_TICKS),
                                40,
                                logicalBatch,
                                () -> {
                                    ft.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                    chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, outAmt));
                                }
                        ));
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // Gas -> Liquid (Rotary Chemical -> Fluid)
    private static Optional<MachineDynamicMatch> matchCondensation(
            Level level,
            PhasorChemicalCompat chem,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            Object inChem = chem.getInputChemical(cIdx);
            if (PhasorChemicalCompat.isEmpty(inChem)) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, ROTARY_TYPE_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke0(recipe, "hasChemicalToFluid"))) {
                        continue;
                    }
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", chemCls, inChem))) {
                        continue;
                    }
                    Object reqChem = getMatchingChemical(invoke0(recipe, "getChemicalInput"), inChem);
                    if (PhasorChemicalCompat.isEmpty(reqChem)) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getFluidOutput", chemCls, reqChem);
                    if (!(outObj instanceof FluidStack singleOut) || singleOut.isEmpty() || !matchesWhitelistFluid(singleOut)) {
                        continue;
                    }
                    long reqAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                    int outPerOp = Math.max(1, singleOut.getAmount());
                    int unitScale = (int) Math.max(1L, 1000L / reqAmt);
                    long maxTotalOps = PhasorChemicalCompat.getAmount(inChem) / reqAmt;
                    int fitOps = (int) Math.min(Integer.MAX_VALUE / outPerOp, Math.min((long) maxParallel * unitScale, maxTotalOps));
                    while (fitOps > 0) {
                        FluidStack scaledFluid = singleOut.copyWithAmount(outPerOp * fitOps);
                        if (sink.canFit(List.of(), Optional.of(scaledFluid))) {
                            final int targetChem = cIdx;
                            final long drainAmt = reqAmt * fitOps;
                            final int outAmt = outPerOp * fitOps;
                            int logicalBatch = Math.max(1, (int) Math.ceil(fitOps / (double) unitScale));
                            return Optional.of(new MachineDynamicMatch(
                                    computeMachineEnergyAe("rotaryCondensentrator", 50L, DEFAULT_MEK_TICKS),
                                    40,
                                    logicalBatch,
                                    () -> {
                                        chem.drainInputChemical(targetChem, drainAmt, true);
                                        sink.deliver(List.of(), Optional.of(singleOut.copyWithAmount(outAmt)));
                                    }
                            ));
                        }
                        fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // Solid -> Gas (Oxidizing Item -> Chemical)
    private static Optional<MachineDynamicMatch> matchSublimation(
            Level level,
            ItemStackHandler inputItems,
            PhasorChemicalCompat chem,
            int maxParallel
    ) {
        return matchItemToChemical(level, OXIDIZING_TYPE_ID, inputItems, chem, maxParallel,
                computeMachineEnergyAe("chemicalOxidizer", 200L, DEFAULT_MEK_TICKS), 60);
    }

    // Gas -> Solid (Crystallizing Chemical -> Item)
    private static Optional<MachineDynamicMatch> matchDeposition(
            Level level,
            PhasorChemicalCompat chem,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            Object inChem = chem.getInputChemical(cIdx);
            if (PhasorChemicalCompat.isEmpty(inChem)) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, CRYSTALLIZING_TYPE_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", chemCls, inChem))) {
                        continue;
                    }
                    Object reqChem = getMatchingChemical(invoke0(recipe, "getInput"), inChem);
                    if (PhasorChemicalCompat.isEmpty(reqChem)) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", chemCls, reqChem);
                    if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty() || !matchesWhitelistItem(singleOut)) {
                        continue;
                    }
                    long reqAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                    int maxBatch = (int) Math.min(maxParallel, PhasorChemicalCompat.getAmount(inChem) / reqAmt);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int targetChem = cIdx;
                            final int finalBatch = b;
                            final long drainAmt = reqAmt * finalBatch;
                            final ItemStack outCopy = singleOut.copy();
                            return Optional.of(new MachineDynamicMatch(
                                    computeMachineEnergyAe("chemicalCrystallizer", 400L, DEFAULT_MEK_TICKS),
                                    80,
                                    finalBatch,
                                    () -> {
                                        chem.drainInputChemical(targetChem, drainAmt, true);
                                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                    }
                            ));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // Mekanism Energized Smelter (Calciner + Mekanism Smelting Module, simultaneous across all 16 slots)
    public static Optional<MachineDynamicMatch> matchSmeltingSimultaneous(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        List<Recipe<?>> mekRecipes = getRecipesOfType(level, SMELTING_TYPE_ID);
        record SlotPlan(int slot, int consumeCount, ItemStack singleOut, int batch) {}
        List<SlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;
        int maxCookTime = 0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int reqCount = 0;
            ItemStack singleOut = ItemStack.EMPTY;
            double singleEnergy = computeMachineEnergyAe("energizedSmelter", 50L, DEFAULT_MEK_TICKS);
            int cookTime = 60;

            // 1. Check Mekanism mekanism:smelting recipes first
            for (Recipe<?> recipe : mekRecipes) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, stack))) {
                        continue;
                    }
                    ItemStack reqStack = getMatchingItem(invoke0(recipe, "getInput"), stack);
                    if (reqStack.isEmpty()) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", ItemStack.class, reqStack);
                    if (!(outObj instanceof ItemStack out) || out.isEmpty() || !matchesWhitelistItem(out)) {
                        continue;
                    }
                    reqCount = Math.max(1, reqStack.getCount());
                    singleOut = out.copy();
                    break;
                } catch (Throwable ignored) {
                }
            }

            // 2. Fallback to vanilla RecipeType.SMELTING (authentic Energized Smelter behavior)
            if (singleOut.isEmpty()) {
                net.minecraft.world.item.crafting.SingleRecipeInput singleIn =
                        new net.minecraft.world.item.crafting.SingleRecipeInput(stack);
                var vanillaMatch = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, singleIn, level);
                if (vanillaMatch.isPresent()) {
                    var vanillaRecipe = vanillaMatch.get().value();
                    ItemStack assembled = vanillaRecipe.assemble(singleIn, level.registryAccess());
                    if (!assembled.isEmpty() && matchesWhitelistItem(assembled)) {
                        reqCount = 1;
                        singleOut = assembled.copy();
                        cookTime = Math.max(1, vanillaRecipe.getCookingTime());
                        singleEnergy = computeMachineEnergyAe("energizedSmelter", 50L, cookTime);
                    }
                }
            }

            if (singleOut.isEmpty() || reqCount <= 0) {
                continue;
            }

            int maxBatch = Math.min(maxParallel, stack.getCount() / reqCount);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> slotOuts = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                List<ItemStack> candidateAll = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                candidateAll.addAll(accumulatedOutputs);
                candidateAll.addAll(slotOuts);
                if (sink.canFit(candidateAll, Optional.empty())) {
                    plans.add(new SlotPlan(slot, reqCount * b, singleOut.copy(), b));
                    accumulatedOutputs.addAll(slotOuts);
                    totalBaseEnergy += singleEnergy * b;
                    if (cookTime > maxCookTime) {
                        maxCookTime = cookTime;
                    }
                    break;
                }
            }
        }

        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<SlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new MachineDynamicMatch(
                totalBaseEnergy,
                Math.max(1, maxCookTime),
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (SlotPlan plan : finalPlans) {
                        inputItems.extractItem(plan.slot(), plan.consumeCount(), false);
                        allDeliver.addAll(MachineDynamicMatch.scaleOutputs(List.of(plan.singleOut().copy()), plan.batch()));
                    }
                    sink.deliver(allDeliver, Optional.empty());
                }
        ));
    }

    // Mekanism Crushing (Disintegrator + Mekanism Crushing Module)
    public static Optional<MachineDynamicMatch> matchCrushing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        return matchSingleItemToItem(level, CRUSHING_TYPE_ID, inputItems, maxParallel, sink);
    }

    // Mekanism Enriching (Phasor + Mekanism Enriching Module)
    public static Optional<MachineDynamicMatch> matchEnriching(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        return matchSingleItemToItem(level, ENRICHING_TYPE_ID, inputItems, maxParallel, sink);
    }

    private static Optional<MachineDynamicMatch> matchSingleItemToItem(
            Level level,
            ResourceLocation recipeTypeId,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, recipeTypeId)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, stack))) {
                        continue;
                    }
                    ItemStack reqStack = getMatchingItem(invoke0(recipe, "getInput"), stack);
                    if (reqStack.isEmpty()) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", ItemStack.class, reqStack);
                    if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty() || !matchesWhitelistItem(singleOut)) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqStack.getCount());
                    int maxBatch = Math.min(maxParallel, stack.getCount() / reqCount);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int targetSlot = slot;
                            final int finalBatch = b;
                            final int consumeCount = reqCount * finalBatch;
                            final ItemStack outCopy = singleOut.copy();
                            double energyAe = CRUSHING_TYPE_ID.equals(recipeTypeId)
                                    ? computeMachineEnergyAe("crusher", 50L, DEFAULT_MEK_TICKS)
                                    : computeMachineEnergyAe("enrichmentChamber", 50L, DEFAULT_MEK_TICKS);
                            return Optional.of(new MachineDynamicMatch(
                                    energyAe,
                                    60,
                                    finalBatch,
                                    () -> {
                                        inputItems.extractItem(targetSlot, consumeCount, false);
                                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                    }
                            ));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Polymerizer: Mekanism Combiner (Alloying Module 2X) ====================

    public static Optional<MachineDynamicMatch> matchCombining(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int slots = inputItems.getSlots();
        for (Recipe<?> recipe : getRecipesOfType(level, COMBINING_TYPE_ID)) {
            try {
                Object mainIng = invoke0(recipe, "getMainInput");
                Object extraIng = invoke0(recipe, "getExtraInput");
                if (mainIng == null || extraIng == null) {
                    continue;
                }
                Method getOut = recipe.getClass().getMethod("getOutput", ItemStack.class, ItemStack.class);
                for (int s1 = 0; s1 < slots; s1++) {
                    ItemStack st1 = inputItems.getStackInSlot(s1);
                    if (st1.isEmpty() || !Boolean.TRUE.equals(invoke1(mainIng, "test", ItemStack.class, st1))) {
                        continue;
                    }
                    ItemStack req1 = getMatchingItem(mainIng, st1);
                    if (req1.isEmpty()) {
                        continue;
                    }
                    for (int s2 = 0; s2 < slots; s2++) {
                        ItemStack st2 = inputItems.getStackInSlot(s2);
                        if (st2.isEmpty() || !Boolean.TRUE.equals(invoke1(extraIng, "test", ItemStack.class, st2))) {
                            continue;
                        }
                        ItemStack req2 = getMatchingItem(extraIng, st2);
                        if (req2.isEmpty()) {
                            continue;
                        }
                        int[] consumed = new int[slots];
                        consumed[s1] += Math.max(1, req1.getCount());
                        consumed[s2] += Math.max(1, req2.getCount());
                        if (consumed[s1] > inputItems.getStackInSlot(s1).getCount()
                                || consumed[s2] > inputItems.getStackInSlot(s2).getCount()) {
                            continue;
                        }
                        Object outObj = getOut.invoke(recipe, req1, req2);
                        if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty() || !matchesWhitelistItem(singleOut)) {
                            continue;
                        }
                        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                        for (int b = maxBatch; b >= 1; b--) {
                            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                            if (sink.canFit(scaled, Optional.empty())) {
                                final int finalBatch = b;
                                final ItemStack outCopy = singleOut.copy();
                                return Optional.of(new MachineDynamicMatch(
                                        computeMachineEnergyAe("combiner", 50L, DEFAULT_MEK_TICKS), 60, finalBatch,
                                        () -> {
                                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                        }
                                ));
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: 18 Mekanism Machine Modules ====================

    public static Optional<MachineDynamicMatch> matchPhasorModule(
            Level level,
            ResourceLocation fnGroup,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (fnGroup == null || !(chemicalHandler instanceof PhasorChemicalCompat chem) || !PhasorChemicalCompat.MekReflect.AVAILABLE) {
            return Optional.empty();
        }
        if (ModuleRecipeGroups.MEK_ENRICHING.equals(fnGroup)) {
            return matchEnriching(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_METALLURGIC_INFUSING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, METALLURGIC_INFUSING_ID, inputItems, chem, maxParallel, sink,
                    computeMachineEnergyAe("metallurgicInfuser", 50L, DEFAULT_MEK_TICKS), 60);
        }
        if (ModuleRecipeGroups.MEK_COMPRESSING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, COMPRESSING_ID, inputItems, chem, maxParallel, sink,
                    computeMachineEnergyAe("osmiumCompressor", 100L, DEFAULT_MEK_TICKS), 60);
        }
        if (ModuleRecipeGroups.MEK_PURIFYING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, PURIFYING_ID, inputItems, chem, maxParallel, sink,
                    computeMachineEnergyAe("purificationChamber", 200L, DEFAULT_MEK_TICKS), 60);
        }
        if (ModuleRecipeGroups.MEK_INJECTING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, INJECTING_ID, inputItems, chem, maxParallel, sink,
                    computeMachineEnergyAe("chemicalInjectionChamber", 400L, DEFAULT_MEK_TICKS), 60);
        }
        if (ModuleRecipeGroups.MEK_PAINTING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, PAINTING_ID, inputItems, chem, maxParallel, sink,
                    computeMachineEnergyAe("paintingMachine", 100L, DEFAULT_MEK_TICKS), 40);
        }
        if (ModuleRecipeGroups.MEK_NUCLEOSYNTHESIZING.equals(fnGroup)) {
            return matchItemChemicalToItem(level, NUCLEOSYNTHESIZING_ID, inputItems, chem, maxParallel, sink,
                    50_000_000.0, 120);
        }
        if (ModuleRecipeGroups.MEK_DISSOLUTION.equals(fnGroup)) {
            return matchDissolution(level, inputItems, chem, maxParallel);
        }
        if (ModuleRecipeGroups.MEK_WASHING.equals(fnGroup)) {
            return matchWashing(level, fluidIn1, fluidIn2, chem, maxParallel);
        }
        if (ModuleRecipeGroups.MEK_REACTION.equals(fnGroup)) {
            return matchReaction(level, inputItems, fluidIn1, fluidIn2, chem, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_CENTRIFUGING.equals(fnGroup)) {
            return matchChemicalToChemical(level, CENTRIFUGING_ID, chem, maxParallel,
                    computeMachineEnergyAe("isotopicCentrifuge", 200L, DEFAULT_MEK_TICKS), 60);
        }
        if (ModuleRecipeGroups.MEK_ACTIVATING.equals(fnGroup)) {
            return matchChemicalToChemical(level, ACTIVATING_ID, chem, maxParallel, 10_000.0, 60);
        }
        if (ModuleRecipeGroups.MEK_NUTRITIONAL_LIQUIFIER.equals(fnGroup)) {
            return matchItemToFluid(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_PIGMENT_EXTRACTING.equals(fnGroup)) {
            return matchItemToChemical(level, PIGMENT_EXTRACTING_ID, inputItems, chem, maxParallel,
                    computeMachineEnergyAe("pigmentExtractor", 200L, DEFAULT_MEK_TICKS), 40);
        }
        if (ModuleRecipeGroups.MEK_CHEMICAL_INFUSING.equals(fnGroup)) {
            return matchChemicalChemicalToChemical(level, CHEMICAL_INFUSING_ID, chem, maxParallel,
                    computeMachineEnergyAe("chemicalInfuser", 200L, DEFAULT_MEK_TICKS), 40);
        }
        if (ModuleRecipeGroups.MEK_PIGMENT_MIXING.equals(fnGroup)) {
            return matchChemicalChemicalToChemical(level, PIGMENT_MIXING_ID, chem, maxParallel,
                    computeMachineEnergyAe("pigmentMixer", 200L, DEFAULT_MEK_TICKS), 40);
        }
        if (ModuleRecipeGroups.MEK_SEPARATING.equals(fnGroup)) {
            return matchSeparating(level, fluidIn1, fluidIn2, chem, maxParallel);
        }
        if (ModuleRecipeGroups.MEK_EVAPORATING.equals(fnGroup)) {
            return matchEvaporating(level, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_SPS.equals(fnGroup)) {
            return matchSps(chem, maxParallel);
        }
        if (ModuleRecipeGroups.MEK_HEAVY_WATER.equals(fnGroup)) {
            return matchHeavyWater(fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_CHEMICAL_CONVERSION.equals(fnGroup)) {
            return matchItemToChemical(level, CHEMICAL_CONVERSION_ID, inputItems, chem, maxParallel, 2500.0, 20);
        }
        if (ModuleRecipeGroups.MEK_BOILER.equals(fnGroup)) {
            return matchBoiler(fluidIn1, fluidIn2, chem, maxParallel);
        }
        if (ModuleRecipeGroups.MEK_EXTRAS_ADVANCED_PUMP.equals(fnGroup)) {
            return MekanismExtrasRecipeCompat.matchAdvancedPump(fluidIn1, fluidIn2, maxParallel, sink);
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchBoiler(
            FluidTank fluidIn1, FluidTank fluidIn2, PhasorChemicalCompat chem, int maxParallel
    ) {
        Object steamStack = createChemicalStack(STEAM_ID, 1000L);
        if (PhasorChemicalCompat.isEmpty(steamStack)) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : tanks) {
            if (ft == null) {
                continue;
            }
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty() || !inFluid.getFluid().isSame(net.minecraft.world.level.material.Fluids.WATER)
                    || inFluid.getAmount() < 1000) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, inFluid.getAmount() / 1000);
            for (int b = maxBatch; b >= 1; b--) {
                Object scaledOut = PhasorChemicalCompat.copyWithAmount(steamStack, 1000L * b);
                if (chem.canFitOutputChemical(scaledOut)) {
                    final int finalBatch = b;
                    return Optional.of(new MachineDynamicMatch(
                            5000.0,
                            20,
                            finalBatch,
                            () -> {
                                ft.drain(1000 * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(steamStack, 1000L * finalBatch));
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchHeavyWater(
            FluidTank fluidIn1, FluidTank fluidIn2, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        net.minecraft.world.level.material.Fluid heavyWater =
                net.minecraft.core.registries.BuiltInRegistries.FLUID.get(ResourceLocation.parse("mekanism:heavy_water"));
        if (heavyWater == net.minecraft.world.level.material.Fluids.EMPTY) {
            return Optional.empty();
        }
        FluidStack sampleOut = new FluidStack(heavyWater, 1000);
        if (!matchesWhitelistFluid(sampleOut)) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : tanks) {
            if (ft == null || ft.isEmpty()) {
                continue;
            }
            FluidStack in = ft.getFluid();
            if (in.getFluid() != net.minecraft.world.level.material.Fluids.WATER || in.getAmount() < 1000) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, in.getAmount() / 1000);
            for (int b = maxBatch; b >= 1; b--) {
                FluidStack out = new FluidStack(heavyWater, 1000 * b);
                if (sink.canFit(List.of(), Optional.of(out))) {
                    final int finalBatch = b;
                    return Optional.of(new MachineDynamicMatch(
                            computeMachineEnergyAe("electricPump", 100L, DEFAULT_MEK_TICKS),
                            20,
                            finalBatch,
                            () -> {
                                ft.drain(1000 * finalBatch, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(List.of(), Optional.of(new FluidStack(heavyWater, 1000 * finalBatch)));
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchEvaporating(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, EVAPORATING_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", FluidStack.class, inFluid))) {
                        continue;
                    }
                    FluidStack reqFluid = getMatchingFluid(invoke0(recipe, "getInput"), inFluid);
                    if (reqFluid.isEmpty()) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", FluidStack.class, reqFluid);
                    if (!(outObj instanceof FluidStack singleOut) || singleOut.isEmpty() || !matchesWhitelistFluid(singleOut)) {
                        continue;
                    }
                    int reqAmt = Math.max(1, reqFluid.getAmount());
                    int outPerOp = Math.max(1, singleOut.getAmount());
                    int unitScale = Math.max(1, 1000 / reqAmt);
                    int fitOps = (int) Math.min(Integer.MAX_VALUE / outPerOp,
                            Math.min((long) maxParallel * unitScale, inFluid.getAmount() / reqAmt));
                    while (fitOps > 0) {
                        FluidStack scaledOut = singleOut.copyWithAmount(outPerOp * fitOps);
                        if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                            final int fOps = fitOps;
                            final int drainAmt = reqAmt * fOps;
                            int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                            return Optional.of(new MachineDynamicMatch(5000.0, 40, logicalBatch, () -> {
                                ft.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(List.of(), Optional.of(singleOut.copyWithAmount(outPerOp * fOps)));
                            }));
                        }
                        fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Optional<MachineDynamicMatch> matchSps(PhasorChemicalCompat chem, int maxParallel) {
        try {
            Class<?> apiCls = Class.forName("mekanism.api.MekanismAPI");
            Registry chemRegistry = (Registry) apiCls.getField("CHEMICAL_REGISTRY").get(null);
            Optional<Holder.Reference<?>> antimatterHolder = chemRegistry.getHolder(ANTIMATTER_ID);
            if (antimatterHolder.isEmpty()) {
                return Optional.empty();
            }
            Object singleOut = PhasorChemicalCompat.createStackFromHolder(antimatterHolder.get(), 1L);
            if (PhasorChemicalCompat.isEmpty(singleOut)) {
                return Optional.empty();
            }
            final long poloniumPerAntimatter = readSpsInputPerAntimatter();
            final double spsEnergyAe = computeSpsEnergyAe();
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                Object inChem = chem.getInputChemical(cIdx);
                long inAmt = PhasorChemicalCompat.getAmount(inChem);
                if (PhasorChemicalCompat.isEmpty(inChem) || inAmt < poloniumPerAntimatter) {
                    continue;
                }
                Object chemObj = PhasorChemicalCompat.getChemical(inChem);
                ResourceLocation chemKey = chemObj != null ? chemRegistry.getKey(chemObj) : null;
                if (!POLONIUM_ID.equals(chemKey)) {
                    continue;
                }
                int maxBatch = (int) Math.min(maxParallel, inAmt / poloniumPerAntimatter);
                for (int b = maxBatch; b >= 1; b--) {
                    Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, b);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int targetChem = cIdx;
                        final int finalBatch = b;
                        final long drainAmt = poloniumPerAntimatter * finalBatch;
                        return Optional.of(new MachineDynamicMatch(spsEnergyAe, 100, finalBatch, () -> {
                            chem.drainInputChemical(targetChem, drainAmt, true);
                            chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, finalBatch));
                        }));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== Disintegrator: Mekanism Precision Sawmill ====================

    public static Optional<MachineDynamicMatch> matchSawing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, SAWING_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, st))) {
                        continue;
                    }
                    ItemStack reqItem = getMatchingItem(invoke0(recipe, "getInput"), st);
                    if (reqItem.isEmpty()) {
                        continue;
                    }
                    Object chanceOut = invoke1(recipe, "getOutput", ItemStack.class, reqItem);
                    if (chanceOut == null) {
                        continue;
                    }
                    ItemStack mainOut = invoke0(chanceOut, "getMainOutput") instanceof ItemStack s ? s : ItemStack.EMPTY;
                    ItemStack maxSec = invoke0(chanceOut, "getMaxSecondaryOutput") instanceof ItemStack s ? s : ItemStack.EMPTY;
                    double secChance = invoke0(recipe, "getSecondaryChance") instanceof Number n ? n.doubleValue() : 0.0;
                    if (mainOut.isEmpty() && (maxSec.isEmpty() || secChance <= 0.0)) {
                        continue;
                    }
                    if (!matchesWhitelistItem(mainOut) && (maxSec.isEmpty() || !matchesWhitelistItem(maxSec))) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqItem.getCount());
                    int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> maxPossible = new ArrayList<>();
                        if (!mainOut.isEmpty()) {
                            maxPossible.addAll(MachineDynamicMatch.scaleOutputs(List.of(mainOut), b));
                        }
                        if (!maxSec.isEmpty() && secChance > 0.0) {
                            maxPossible.addAll(MachineDynamicMatch.scaleOutputs(List.of(maxSec), b));
                        }
                        if (sink.canFit(maxPossible, Optional.empty())) {
                            final int targetSlot = slot;
                            final int finalBatch = b;
                            final int consumeCount = reqCount * finalBatch;
                            final ItemStack mainCopy = mainOut.copy();
                            final ItemStack secCopy = maxSec.copy();
                            return Optional.of(new MachineDynamicMatch(
                                    computeMachineEnergyAe("precisionSawmill", 50L, DEFAULT_MEK_TICKS), 60, finalBatch, () -> {
                                inputItems.extractItem(targetSlot, consumeCount, false);
                                List<ItemStack> delivered = new ArrayList<>();
                                if (!mainCopy.isEmpty()) {
                                    delivered.addAll(MachineDynamicMatch.scaleOutputs(List.of(mainCopy), finalBatch));
                                }
                                if (!secCopy.isEmpty() && secChance > 0.0) {
                                    int hits = 0;
                                    if (secChance >= 1.0) {
                                        hits = finalBatch;
                                    } else {
                                        for (int i = 0; i < finalBatch; i++) {
                                            if (level.random.nextDouble() < secChance) {
                                                hits++;
                                            }
                                        }
                                    }
                                    if (hits > 0) {
                                        delivered.addAll(MachineDynamicMatch.scaleOutputs(List.of(secCopy), hits));
                                    }
                                }
                                if (!delivered.isEmpty()) {
                                    sink.deliver(delivered, Optional.empty());
                                }
                            }));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchItemChemicalToItem(
            Level level, ResourceLocation typeId, ItemStackHandler inputItems, PhasorChemicalCompat chem,
            int maxParallel, MachineDynamicMatch.OutputSink sink, double energy, int time
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            Object inChem = chem.getInputChemical(cIdx);
            if (PhasorChemicalCompat.isEmpty(inChem)) {
                continue;
            }
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack st = inputItems.getStackInSlot(slot);
                if (st.isEmpty()) {
                    continue;
                }
                for (Recipe<?> recipe : getRecipesOfType(level, typeId)) {
                    try {
                        if (!Boolean.TRUE.equals(invoke2(recipe, "test", ItemStack.class, chemCls, st, inChem))) {
                            continue;
                        }
                        ItemStack reqItem = getMatchingItem(invoke0(recipe, "getItemInput"), st);
                        Object reqChem = getMatchingChemical(invoke0(recipe, "getChemicalInput"), inChem);
                        if (reqItem.isEmpty() || PhasorChemicalCompat.isEmpty(reqChem)) {
                            continue;
                        }
                        Object outObj = invoke2(recipe, "getOutput", ItemStack.class, chemCls, reqItem, reqChem);
                        if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty() || !matchesWhitelistItem(singleOut)) {
                            continue;
                        }
                        int reqCount = Math.max(1, reqItem.getCount());
                        long reqChemAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                        int maxBatch = (int) Math.min(maxParallel,
                                Math.min(st.getCount() / reqCount, PhasorChemicalCompat.getAmount(inChem) / reqChemAmt));
                        for (int b = maxBatch; b >= 1; b--) {
                            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                            if (sink.canFit(scaled, Optional.empty())) {
                                final int targetSlot = slot;
                                final int targetChem = cIdx;
                                final int finalBatch = b;
                                final int itemConsume = reqCount * finalBatch;
                                final long chemConsume = reqChemAmt * finalBatch;
                                final ItemStack outCopy = singleOut.copy();
                                double actualEnergy = NUCLEOSYNTHESIZING_ID.equals(typeId)
                                        ? computeNucleosynthesizerEnergyAe(recipe)
                                        : energy;
                                int actualTime = NUCLEOSYNTHESIZING_ID.equals(typeId)
                                        ? readRecipeDurationClamped(recipe, time)
                                        : time;
                                return Optional.of(new MachineDynamicMatch(actualEnergy, actualTime, finalBatch, () -> {
                                    inputItems.extractItem(targetSlot, itemConsume, false);
                                    chem.drainInputChemical(targetChem, chemConsume, true);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                }));
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDissolution(
            Level level, ItemStackHandler inputItems, PhasorChemicalCompat chem, int maxParallel
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            Object inChem = chem.getInputChemical(cIdx);
            if (PhasorChemicalCompat.isEmpty(inChem)) {
                continue;
            }
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack st = inputItems.getStackInSlot(slot);
                if (st.isEmpty()) {
                    continue;
                }
                for (Recipe<?> recipe : getRecipesOfType(level, DISSOLUTION_ID)) {
                    try {
                        if (!Boolean.TRUE.equals(invoke2(recipe, "test", ItemStack.class, chemCls, st, inChem))) {
                            continue;
                        }
                        ItemStack reqItem = getMatchingItem(invoke0(recipe, "getItemInput"), st);
                        Object reqChem = getMatchingChemical(invoke0(recipe, "getChemicalInput"), inChem);
                        if (reqItem.isEmpty() || PhasorChemicalCompat.isEmpty(reqChem)) {
                            continue;
                        }
                        Object singleOut = invoke2(recipe, "getOutput", ItemStack.class, chemCls, reqItem, reqChem);
                        if (PhasorChemicalCompat.isEmpty(singleOut)) {
                            continue;
                        }
                        int reqCount = Math.max(1, reqItem.getCount());
                        long reqChemAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                        long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                        int maxBatch = (int) Math.min(maxParallel,
                                Math.min(st.getCount() / reqCount, PhasorChemicalCompat.getAmount(inChem) / reqChemAmt));
                        for (int b = maxBatch; b >= 1; b--) {
                            Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * b);
                            if (chem.canFitOutputChemical(scaledOut)) {
                                final int targetSlot = slot;
                                final int targetChem = cIdx;
                                final int finalBatch = b;
                                final int itemConsume = reqCount * finalBatch;
                                final long chemConsume = reqChemAmt * finalBatch;
                                return Optional.of(new MachineDynamicMatch(
                                        computeMachineEnergyAe("chemicalDissolutionChamber", 400L, DEFAULT_MEK_TICKS),
                                        60, finalBatch, () -> {
                                    inputItems.extractItem(targetSlot, itemConsume, false);
                                    chem.drainInputChemical(targetChem, chemConsume, true);
                                    chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * finalBatch));
                                }));
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchWashing(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, PhasorChemicalCompat chem, int maxParallel
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                Object inChem = chem.getInputChemical(cIdx);
                if (PhasorChemicalCompat.isEmpty(inChem)) {
                    continue;
                }
                for (Recipe<?> recipe : getRecipesOfType(level, WASHING_ID)) {
                    try {
                        if (!Boolean.TRUE.equals(invoke2(recipe, "test", FluidStack.class, chemCls, inFluid, inChem))) {
                            continue;
                        }
                        FluidStack reqFluid = getMatchingFluid(invoke0(recipe, "getFluidInput"), inFluid);
                        Object reqChem = getMatchingChemical(invoke0(recipe, "getChemicalInput"), inChem);
                        if (reqFluid.isEmpty() || PhasorChemicalCompat.isEmpty(reqChem)) {
                            continue;
                        }
                        Object singleOut = invoke2(recipe, "getOutput", FluidStack.class, chemCls, reqFluid, reqChem);
                        if (PhasorChemicalCompat.isEmpty(singleOut)) {
                            continue;
                        }
                        int reqFluidAmt = Math.max(1, reqFluid.getAmount());
                        long reqChemAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                        long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                        int unitScale = Math.max(1, 100 / (int) Math.min(100L, reqChemAmt));
                        int maxOps = (int) Math.min(maxParallel * unitScale,
                                Math.min(inFluid.getAmount() / reqFluidAmt, PhasorChemicalCompat.getAmount(inChem) / reqChemAmt));
                        int fitOps = maxOps;
                        while (fitOps > 0) {
                            Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fitOps);
                            if (chem.canFitOutputChemical(scaledOut)) {
                                final int fOps = fitOps;
                                final int targetChem = cIdx;
                                final int fDrain = reqFluidAmt * fOps;
                                final long cDrain = reqChemAmt * fOps;
                                int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                                return Optional.of(new MachineDynamicMatch(
                                        computeMachineEnergyAe("chemicalWasher", 200L, DEFAULT_MEK_TICKS),
                                        40, logicalBatch, () -> {
                                    ft.drain(fDrain, IFluidHandler.FluidAction.EXECUTE);
                                    chem.drainInputChemical(targetChem, cDrain, true);
                                    chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fOps));
                                }));
                            }
                            fitOps = fitOps > 50 ? fitOps / 2 : fitOps - 1;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchReaction(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            PhasorChemicalCompat chem, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                Object inChem = chem.getInputChemical(cIdx);
                if (PhasorChemicalCompat.isEmpty(inChem)) {
                    continue;
                }
                for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                    ItemStack st = inputItems.getStackInSlot(slot);
                    if (st.isEmpty()) {
                        continue;
                    }
                    for (Recipe<?> recipe : getRecipesOfType(level, REACTION_ID)) {
                        try {
                            Method testM = recipe.getClass().getMethod("test", ItemStack.class, FluidStack.class, chemCls);
                            if (!Boolean.TRUE.equals(testM.invoke(recipe, st, inFluid, inChem))) {
                                continue;
                            }
                            ItemStack reqItem = getMatchingItem(invoke0(recipe, "getInputSolid"), st);
                            FluidStack reqFluid = getMatchingFluid(invoke0(recipe, "getInputFluid"), inFluid);
                            Object reqChem = getMatchingChemical(invoke0(recipe, "getInputChemical"), inChem);
                            if (reqItem.isEmpty() || reqFluid.isEmpty() || PhasorChemicalCompat.isEmpty(reqChem)) {
                                continue;
                            }
                            Method outM = recipe.getClass().getMethod("getOutput", ItemStack.class, FluidStack.class, chemCls);
                            Object out = outM.invoke(recipe, reqItem, reqFluid, reqChem);
                            if (out == null) {
                                continue;
                            }
                            ItemStack outItem = invoke0(out, "item") instanceof ItemStack s ? s : ItemStack.EMPTY;
                            Object outChem = invoke0(out, "chemical");
                            if (outItem.isEmpty() && PhasorChemicalCompat.isEmpty(outChem)) {
                                continue;
                            }
                            int reqItemAmt = Math.max(1, reqItem.getCount());
                            int reqFluidAmt = Math.max(1, reqFluid.getAmount());
                            long reqChemAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                            long outChemAmt = PhasorChemicalCompat.getAmount(outChem);
                            int maxBatch = (int) Math.min(maxParallel,
                                    Math.min(st.getCount() / reqItemAmt,
                                            Math.min(inFluid.getAmount() / reqFluidAmt,
                                                    PhasorChemicalCompat.getAmount(inChem) / reqChemAmt)));
                            double energyAe = computeReactionEnergyAe(recipe);
                            int duration = readRecipeDurationClamped(recipe, 60);
                            for (int b = maxBatch; b >= 1; b--) {
                                List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                                Object scaledChem = PhasorChemicalCompat.isEmpty(outChem)
                                        ? PhasorChemicalCompat.emptyStack()
                                        : PhasorChemicalCompat.copyWithAmount(outChem, outChemAmt * b);
                                if ((scaledItems.isEmpty() || sink.canFit(scaledItems, Optional.empty()))
                                        && (PhasorChemicalCompat.isEmpty(scaledChem) || chem.canFitOutputChemical(scaledChem))) {
                                    final int targetSlot = slot;
                                    final int targetChem = cIdx;
                                    final int finalBatch = b;
                                    final int itemConsume = reqItemAmt * finalBatch;
                                    final int fluidConsume = reqFluidAmt * finalBatch;
                                    final long chemConsume = reqChemAmt * finalBatch;
                                    final ItemStack itemCopy = outItem.copy();
                                    return Optional.of(new MachineDynamicMatch(
                                            energyAe,
                                            duration,
                                            finalBatch,
                                            () -> {
                                                inputItems.extractItem(targetSlot, itemConsume, false);
                                                ft.drain(fluidConsume, IFluidHandler.FluidAction.EXECUTE);
                                                chem.drainInputChemical(targetChem, chemConsume, true);
                                                if (!itemCopy.isEmpty()) {
                                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(itemCopy), finalBatch), Optional.empty());
                                                }
                                                if (!PhasorChemicalCompat.isEmpty(outChem)) {
                                                    chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(outChem, outChemAmt * finalBatch));
                                                }
                                            }
                                    ));
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchChemicalToChemical(
            Level level, ResourceLocation typeId, PhasorChemicalCompat chem,
            int maxParallel, double energy, int time
    ) {
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            Object inChem = chem.getInputChemical(cIdx);
            if (PhasorChemicalCompat.isEmpty(inChem)) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, typeId)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", chemCls, inChem))) {
                        continue;
                    }
                    Object reqChem = getMatchingChemical(invoke0(recipe, "getInput"), inChem);
                    if (PhasorChemicalCompat.isEmpty(reqChem)) {
                        continue;
                    }
                    Object singleOut = invoke1(recipe, "getOutput", chemCls, reqChem);
                    if (PhasorChemicalCompat.isEmpty(singleOut)) {
                        continue;
                    }
                    long reqAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                    long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                    int unitScale = (int) Math.max(1L, 1000L / reqAmt);
                    int maxOps = (int) Math.min((long) maxParallel * unitScale, PhasorChemicalCompat.getAmount(inChem) / reqAmt);
                    int fitOps = maxOps;
                    while (fitOps > 0) {
                        Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fitOps);
                        if (chem.canFitOutputChemical(scaledOut)) {
                            final int fOps = fitOps;
                            final int targetChem = cIdx;
                            final long drainAmt = reqAmt * fOps;
                            int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                            return Optional.of(new MachineDynamicMatch(energy, time, logicalBatch, () -> {
                                chem.drainInputChemical(targetChem, drainAmt, true);
                                chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fOps));
                            }));
                        }
                        fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchItemToFluid(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        net.minecraft.world.level.material.Fluid pasteFluid = BuiltInRegistries.FLUID.get(NUTRITIONAL_PASTE_ID);
        if (pasteFluid == net.minecraft.world.level.material.Fluids.EMPTY) {
            return Optional.empty();
        }
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            net.minecraft.world.food.FoodProperties food = st.getFoodProperties(null);
            if (food == null || food.nutrition() <= 0) {
                continue;
            }
            int pastePerItem = food.nutrition() * 50;
            FluidStack singleFluid = new FluidStack(pasteFluid, pastePerItem);
            if (!matchesWhitelistFluid(singleFluid)) {
                continue;
            }
            ItemStack containerItem = food.usingConvertsTo().map(ItemStack::copy).orElse(ItemStack.EMPTY);
            int maxBatch = Math.min(maxParallel, Math.min(st.getCount(), Integer.MAX_VALUE / Math.max(1, pastePerItem)));
            for (int b = maxBatch; b >= 1; b--) {
                FluidStack scaledFluid = new FluidStack(pasteFluid, pastePerItem * b);
                List<ItemStack> scaledItems = containerItem.isEmpty()
                        ? List.of()
                        : MachineDynamicMatch.scaleOutputs(List.of(containerItem), b);
                if (sink.canFit(scaledItems, Optional.of(scaledFluid))) {
                    final int targetSlot = slot;
                    final int finalBatch = b;
                    final ItemStack containerCopy = containerItem.copy();
                    return Optional.of(new MachineDynamicMatch(
                            computeMachineEnergyAe("nutritionalLiquifier", 200L, DEFAULT_MEK_TICKS),
                            40, finalBatch, () -> {
                        inputItems.extractItem(targetSlot, finalBatch, false);
                        List<ItemStack> outItems = containerCopy.isEmpty()
                                ? List.of()
                                : MachineDynamicMatch.scaleOutputs(List.of(containerCopy), finalBatch);
                        sink.deliver(outItems, Optional.of(new FluidStack(pasteFluid, pastePerItem * finalBatch)));
                    }));
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchItemToChemical(
            Level level, ResourceLocation typeId, ItemStackHandler inputItems,
            PhasorChemicalCompat chem, int maxParallel, double energy, int time
    ) {
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, typeId)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, st))) {
                        continue;
                    }
                    ItemStack reqItem = getMatchingItem(invoke0(recipe, "getInput"), st);
                    if (reqItem.isEmpty()) {
                        continue;
                    }
                    Object singleOut = invoke1(recipe, "getOutput", ItemStack.class, reqItem);
                    if (PhasorChemicalCompat.isEmpty(singleOut)) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqItem.getCount());
                    long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                    int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                    for (int b = maxBatch; b >= 1; b--) {
                        Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * b);
                        if (chem.canFitOutputChemical(scaledOut)) {
                            final int targetSlot = slot;
                            final int finalBatch = b;
                            final int consumeCount = reqCount * finalBatch;
                            return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
                                inputItems.extractItem(targetSlot, consumeCount, false);
                                chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * finalBatch));
                            }));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchChemicalChemicalToChemical(
            Level level, ResourceLocation typeId, PhasorChemicalCompat chem,
            int maxParallel, double energy, int time
    ) {
        Object c0 = chem.getInputChemical(0);
        Object c1 = chem.getInputChemical(1);
        if (PhasorChemicalCompat.isEmpty(c0) || PhasorChemicalCompat.isEmpty(c1)) {
            return Optional.empty();
        }
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        for (Recipe<?> recipe : getRecipesOfType(level, typeId)) {
            try {
                int leftIdx = -1;
                int rightIdx = -1;
                if (Boolean.TRUE.equals(invoke2(recipe, "test", chemCls, chemCls, c0, c1))) {
                    leftIdx = 0;
                    rightIdx = 1;
                } else if (Boolean.TRUE.equals(invoke2(recipe, "test", chemCls, chemCls, c1, c0))) {
                    leftIdx = 1;
                    rightIdx = 0;
                }
                if (leftIdx < 0) {
                    continue;
                }
                Object leftStack = chem.getInputChemical(leftIdx);
                Object rightStack = chem.getInputChemical(rightIdx);
                Object reqLeft = getMatchingChemical(invoke0(recipe, "getLeftInput"), leftStack);
                Object reqRight = getMatchingChemical(invoke0(recipe, "getRightInput"), rightStack);
                if (PhasorChemicalCompat.isEmpty(reqLeft) || PhasorChemicalCompat.isEmpty(reqRight)) {
                    continue;
                }
                Object singleOut = invoke2(recipe, "getOutput", chemCls, chemCls, reqLeft, reqRight);
                if (PhasorChemicalCompat.isEmpty(singleOut)) {
                    continue;
                }
                long reqL = Math.max(1L, PhasorChemicalCompat.getAmount(reqLeft));
                long reqR = Math.max(1L, PhasorChemicalCompat.getAmount(reqRight));
                long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                int unitScale = (int) Math.max(1L, 1000L / Math.max(reqL, reqR));
                int maxOps = (int) Math.min((long) maxParallel * unitScale,
                        Math.min(PhasorChemicalCompat.getAmount(leftStack) / reqL,
                                PhasorChemicalCompat.getAmount(rightStack) / reqR));
                int fitOps = maxOps;
                while (fitOps > 0) {
                    Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fitOps);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int fOps = fitOps;
                        final int lIdx = leftIdx;
                        final int rIdx = rightIdx;
                        final long lDrain = reqL * fOps;
                        final long rDrain = reqR * fOps;
                        int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(energy, time, logicalBatch, () -> {
                            chem.drainInputChemical(lIdx, lDrain, true);
                            chem.drainInputChemical(rIdx, rDrain, true);
                            chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fOps));
                        }));
                    }
                    fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchSeparating(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, PhasorChemicalCompat chem, int maxParallel
    ) {
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, SEPARATING_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", FluidStack.class, inFluid))) {
                        continue;
                    }
                    FluidStack reqFluid = getMatchingFluid(invoke0(recipe, "getInput"), inFluid);
                    if (reqFluid.isEmpty()) {
                        continue;
                    }
                    Object out = invoke1(recipe, "getOutput", FluidStack.class, reqFluid);
                    if (out == null) {
                        continue;
                    }
                    Object leftOut = invoke0(out, "left");
                    Object rightOut = invoke0(out, "right");
                    if (PhasorChemicalCompat.isEmpty(leftOut) && PhasorChemicalCompat.isEmpty(rightOut)) {
                        continue;
                    }
                    int reqAmt = Math.max(1, reqFluid.getAmount());
                    long leftAmt = PhasorChemicalCompat.getAmount(leftOut);
                    long rightAmt = PhasorChemicalCompat.getAmount(rightOut);
                    int unitScale = Math.max(1, 1000 / reqAmt);
                    int maxOps = Math.min(maxParallel * unitScale, inFluid.getAmount() / reqAmt);
                    int fitOps = maxOps;
                    while (fitOps > 0) {
                        Object scaledL = PhasorChemicalCompat.isEmpty(leftOut)
                                ? PhasorChemicalCompat.emptyStack()
                                : PhasorChemicalCompat.copyWithAmount(leftOut, leftAmt * fitOps);
                        Object scaledR = PhasorChemicalCompat.isEmpty(rightOut)
                                ? PhasorChemicalCompat.emptyStack()
                                : PhasorChemicalCompat.copyWithAmount(rightOut, rightAmt * fitOps);
                        if (chem.canFitOutputChemicals(scaledL, scaledR)) {
                            final int fOps = fitOps;
                            final int fDrain = reqAmt * fOps;
                            int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                            double sepEnergyAe = computeSeparatingEnergyAe(recipe, reqAmt * unitScale);
                            return Optional.of(new MachineDynamicMatch(sepEnergyAe, 40, logicalBatch, () -> {
                                ft.drain(fDrain, IFluidHandler.FluidAction.EXECUTE);
                                Object lDeliver = PhasorChemicalCompat.isEmpty(leftOut)
                                        ? PhasorChemicalCompat.emptyStack()
                                        : PhasorChemicalCompat.copyWithAmount(leftOut, leftAmt * fOps);
                                Object rDeliver = PhasorChemicalCompat.isEmpty(rightOut)
                                        ? PhasorChemicalCompat.emptyStack()
                                        : PhasorChemicalCompat.copyWithAmount(rightOut, rightAmt * fOps);
                                chem.fillOutputChemicals(lDeliver, rDeliver);
                            }));
                        }
                        fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Reflection Utilities ====================

    private static Object invoke0(Object target, String name) throws Exception {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Object invoke1(Object target, String name, Class<?> p0, Object a0) throws Exception {
        return target.getClass().getMethod(name, p0).invoke(target, a0);
    }

    private static Object invoke2(Object target, String name, Class<?> p0, Class<?> p1, Object a0, Object a1) throws Exception {
        return target.getClass().getMethod(name, p0, p1).invoke(target, a0, a1);
    }

    private static ItemStack getMatchingItem(Object ing, ItemStack stack) throws Exception {
        if (ing == null) {
            return ItemStack.EMPTY;
        }
        Object res = invoke1(ing, "getMatchingInstance", ItemStack.class, stack);
        return res instanceof ItemStack s ? s : ItemStack.EMPTY;
    }

    private static FluidStack getMatchingFluid(Object ing, FluidStack stack) throws Exception {
        if (ing == null) {
            return FluidStack.EMPTY;
        }
        Object res = invoke1(ing, "getMatchingInstance", FluidStack.class, stack);
        return res instanceof FluidStack f ? f : FluidStack.EMPTY;
    }

    private static Object getMatchingChemical(Object ing, Object stack) throws Exception {
        if (ing == null) {
            return PhasorChemicalCompat.emptyStack();
        }
        Object res = invoke1(ing, "getMatchingInstance", PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, stack);
        return res != null ? res : PhasorChemicalCompat.emptyStack();
    }

    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        List<RecipeHolder<?>> holders = com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache
                .getSortedExternalRecipes(level, typeId.toString());
        if (holders.isEmpty()) {
            return List.of();
        }
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }

    public static List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out = new ArrayList<>();
        // 1. Mekanism Smelting -> Calciner (explicit mekanism:smelting + synthesized vanilla RecipeType.SMELTING)
        collectEnergizedSmelterJei(level, out);
        // 2. Mekanism Crushing -> Disintegrator
        collectItemToItemJei(level, CRUSHING_TYPE_ID, com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DISINTEGRATOR,
                SakuraMachineMode.CRUSHING, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_CRUSHING,
                computeMachineEnergyAe("crusher", 50L, DEFAULT_MEK_TICKS), 60, out);
        // 3. Mekanism Sawing (with secondary chance) -> Disintegrator
        net.minecraft.world.item.crafting.Ingredient sawFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_SAWING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SAWING_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object inIng = invoke0(recipe, "getInput");
                ItemStack repIn = firstItemRep(inIng);
                if (repIn.isEmpty()) {
                    continue;
                }
                Object chanceOut = invoke1(recipe, "getOutput", ItemStack.class, repIn);
                if (chanceOut == null) {
                    continue;
                }
                ItemStack mainOut = invoke0(chanceOut, "getMainOutput") instanceof ItemStack s ? s.copy() : ItemStack.EMPTY;
                ItemStack maxSec = invoke0(chanceOut, "getMaxSecondaryOutput") instanceof ItemStack s ? s.copy() : ItemStack.EMPTY;
                float secChance = invoke0(recipe, "getSecondaryChance") instanceof Number n ? n.floatValue() : 0.0F;
                List<ItemStack> outs = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                if (!mainOut.isEmpty()) {
                    outs.add(mainOut);
                    chances.add(1.0F);
                }
                if (!maxSec.isEmpty() && secChance > 0.0F) {
                    outs.add(maxSec);
                    chances.add(secChance);
                }
                if (outs.isEmpty()) {
                    continue;
                }
                out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                        com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DISINTEGRATOR,
                        SakuraMachineMode.CRUSHING, sawFn, Optional.empty(),
                        List.of(extractSizedIngredient(inIng, repIn)),
                        Optional.empty(), outs, Optional.empty(),
                        computeMachineEnergyAe("precisionSawmill", 50L, DEFAULT_MEK_TICKS), 60, null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 4. Mekanism Combining -> Polymerizer (MEK_COMBINING)
        net.minecraft.world.item.crafting.Ingredient combFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_COMBINING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, COMBINING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object mainIng = invoke0(recipe, "getMainInput");
                Object extraIng = invoke0(recipe, "getExtraInput");
                ItemStack repMain = firstItemRep(mainIng);
                ItemStack repExtra = firstItemRep(extraIng);
                if (repMain.isEmpty() || repExtra.isEmpty()) {
                    continue;
                }
                Object outObj = invoke2(recipe, "getOutput", ItemStack.class, ItemStack.class, repMain, repExtra);
                if (outObj instanceof ItemStack res && !res.isEmpty()) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_POLYMERIZER,
                            SakuraMachineMode.POLYMERIZE, combFn, Optional.empty(),
                            List.of(
                                    extractSizedIngredient(mainIng, repMain),
                                    extractSizedIngredient(extraIng, repExtra)
                            ),
                            Optional.empty(), List.of(res.copy()), Optional.empty(),
                            computeMachineEnergyAe("combiner", 50L, DEFAULT_MEK_TICKS), 60, null, null
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
        // 5. Mekanism Phasor modules
        collectRotaryJei(level, out);
        collectOxidizingJei(level, out);
        collectCrystallizingJei(level, out);
        collectItemToItemJei(level, ENRICHING_TYPE_ID, com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                SakuraMachineMode.FLUID_TO_SOLID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_ENRICHING,
                computeMachineEnergyAe("enrichmentChamber", 50L, DEFAULT_MEK_TICKS), 60, out);
        collectItemChemToItemJei(level, METALLURGIC_INFUSING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_METALLURGIC_INFUSING, out);
        collectItemChemToItemJei(level, COMPRESSING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_COMPRESSING, out);
        collectItemChemToItemJei(level, PURIFYING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_PURIFYING, out);
        collectItemChemToItemJei(level, INJECTING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_INJECTING, out);
        collectItemChemToItemJei(level, PAINTING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_PAINTING, out);
        collectItemChemToItemJei(level, NUCLEOSYNTHESIZING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_NUCLEOSYNTHESIZING, out);
        collectDissolutionJei(level, out);
        collectWashingJei(level, out);
        collectReactionJei(level, out);
        collectChemToChemJei(level, CENTRIFUGING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_CENTRIFUGING, out);
        collectChemToChemJei(level, ACTIVATING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_ACTIVATING, out);
        collectItemToChemJei(level, PIGMENT_EXTRACTING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_PIGMENT_EXTRACTING, out);
        collectItemToChemJei(level, CHEMICAL_CONVERSION_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_CHEMICAL_CONVERSION, out);
        collectBoilerJei(out);
        collectNutritionalLiquifierJei(out);
        // 6. Mekanism Dreamweaver modules
        collectEvaporatingJei(level, out);
        collectChemChemToChemJei(level, CHEMICAL_INFUSING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_CHEMICAL_INFUSING,
                computeMachineEnergyAe("chemicalInfuser", 200L, DEFAULT_MEK_TICKS), 40, out);
        collectChemChemToChemJei(level, PIGMENT_MIXING_ID, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_PIGMENT_MIXING,
                computeMachineEnergyAe("pigmentMixer", 200L, DEFAULT_MEK_TICKS), 40, out);
        collectSeparatingJei(level, out);
        collectSpsJei(out);
        return out;
    }

    private static void collectEnergizedSmelterJei(
            Level level,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        double defaultSmeltAe = computeMachineEnergyAe("energizedSmelter", 50L, DEFAULT_MEK_TICKS);
        int beforeSize = out.size();
        collectItemToItemJei(level, SMELTING_TYPE_ID,
                com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_CALCINER,
                SakuraMachineMode.SMELTING, com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_SMELTING,
                defaultSmeltAe, 60, out);
        java.util.Set<ResourceLocation> seenRecipeIds = new java.util.HashSet<>();
        for (int i = beforeSize; i < out.size(); i++) {
            ResourceLocation id = out.get(i).recipeId();
            if (id != null) {
                seenRecipeIds.add(id);
            }
        }
        // Mekanism dynamically synthesizes Energized Smelter recipes from vanilla RecipeType.SMELTING
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_SMELTING);
        for (RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
            if (seenRecipeIds.contains(holder.id())) {
                continue;
            }
            var recipe = holder.value();
            if (recipe.getIngredients().isEmpty() || recipe.getIngredients().getFirst().isEmpty()) {
                continue;
            }
            ItemStack res = recipe.getResultItem(level.registryAccess());
            if (res.isEmpty()) {
                continue;
            }
            int cookTime = Math.max(1, recipe.getCookingTime());
            double energyAe = computeMachineEnergyAe("energizedSmelter", 50L, cookTime);
            ResourceLocation synthId = ResourceLocation.fromNamespaceAndPath(
                    com.loliprincessnina.sakuramemorial.SakuraMemorial.MOD_ID,
                    "mekanism_smelting/" + holder.id().getNamespace() + "_" + holder.id().getPath().replace('/', '_')
            );
            out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                    com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_CALCINER,
                    SakuraMachineMode.SMELTING, fn, Optional.empty(),
                    List.of(new net.neoforged.neoforge.common.crafting.SizedIngredient(recipe.getIngredients().getFirst(), 1)),
                    Optional.empty(), List.of(res.copy()), Optional.empty(),
                    energyAe, Math.min(200, cookTime), null, null
            ).withRecipeId(synthId));
        }
    }

    private static void collectItemToItemJei(
            Level level, ResourceLocation typeId,
            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType machine,
            SakuraMachineMode mode, ResourceLocation group, double energy, int ticks,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object inIng = invoke0(recipe, "getInput");
                ItemStack repIn = firstItemRep(inIng);
                if (repIn.isEmpty()) {
                    continue;
                }
                Object resObj = invoke1(recipe, "getOutput", ItemStack.class, repIn);
                if (resObj instanceof ItemStack res && !res.isEmpty()) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            machine, mode, fn, Optional.empty(),
                            List.of(extractSizedIngredient(inIng, repIn)),
                            Optional.empty(), List.of(res.copy()), Optional.empty(), energy, ticks, null, null
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectRotaryJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient vapFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.VAPORIZATION);
        net.minecraft.world.item.crafting.Ingredient condFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.CONDENSATION);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ROTARY_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                if (Boolean.TRUE.equals(invoke0(recipe, "hasFluidToChemical"))) {
                    Object flIng = invoke0(recipe, "getFluidInput");
                    FluidStack repFluid = firstFluidRep(flIng);
                    if (!repFluid.isEmpty()) {
                        Object chemOut = invoke1(recipe, "getChemicalOutput", FluidStack.class, repFluid);
                        if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                            out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                                    com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                                    SakuraMachineMode.VAPORIZATION, vapFn, Optional.empty(), List.of(),
                                    Optional.of(extractSizedFluidIngredient(flIng, repFluid)),
                                    List.of(), Optional.empty(),
                                    computeMachineEnergyAe("rotaryCondensentrator", 50L, DEFAULT_MEK_TICKS), 40, null, chemOut
                            ).withRecipeId(holder.id()));
                        }
                    }
                }
                if (Boolean.TRUE.equals(invoke0(recipe, "hasChemicalToFluid"))) {
                    Object repChem = firstChemRep(invoke0(recipe, "getChemicalInput"));
                    if (!PhasorChemicalCompat.isEmpty(repChem)) {
                        Object flOut = invoke1(recipe, "getFluidOutput", PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repChem);
                        if (flOut instanceof FluidStack fs && !fs.isEmpty()) {
                            out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                                    com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                                    SakuraMachineMode.CONDENSATION, condFn, Optional.empty(), List.of(), Optional.empty(),
                                    List.of(), Optional.of(fs.copy()),
                                    computeMachineEnergyAe("rotaryCondensentrator", 50L, DEFAULT_MEK_TICKS), 40, repChem, null
                            ).withRecipeId(holder.id()));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectOxidizingJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.SUBLIMATION);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, OXIDIZING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object inIng = invoke0(recipe, "getInput");
                ItemStack repIn = firstItemRep(inIng);
                if (repIn.isEmpty()) {
                    continue;
                }
                Object chemOut = invoke1(recipe, "getOutput", ItemStack.class, repIn);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            SakuraMachineMode.SUBLIMATION, fn, Optional.empty(),
                            List.of(extractSizedIngredient(inIng, repIn)),
                            Optional.empty(), List.of(), Optional.empty(),
                            computeMachineEnergyAe("chemicalOxidizer", 200L, DEFAULT_MEK_TICKS), 60, null, chemOut
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectCrystallizingJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.DEPOSITION);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, CRYSTALLIZING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object repChem = firstChemRep(invoke0(recipe, "getInput"));
                if (PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Object itemOut = invoke1(recipe, "getOutput", PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repChem);
                if (itemOut instanceof ItemStack res && !res.isEmpty()) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            SakuraMachineMode.DEPOSITION, fn, Optional.empty(), List.of(), Optional.empty(),
                            List.of(res.copy()), Optional.empty(),
                            computeMachineEnergyAe("chemicalCrystallizer", 400L, DEFAULT_MEK_TICKS), 80, repChem, null
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectItemChemToItemJei(
            Level level, ResourceLocation typeId, ResourceLocation group,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object itemIng = invoke0(recipe, "getItemInput");
                ItemStack repItem = firstItemRep(itemIng);
                Object repChem = firstChemRep(invoke0(recipe, "getChemicalInput"));
                if (repItem.isEmpty() || PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Object itemOut = invoke2(recipe, "getOutput", ItemStack.class, PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repItem, repChem);
                if (itemOut instanceof ItemStack res && !res.isEmpty()) {
                    double energyAe = computeItemChemEnergyAe(typeId, recipe);
                    int ticks = NUCLEOSYNTHESIZING_ID.equals(typeId) ? readRecipeDurationClamped(recipe, 120) : 60;
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            null, fn, Optional.empty(),
                            List.of(extractSizedIngredient(itemIng, repItem)),
                            Optional.empty(), List.of(res.copy()), Optional.empty(), energyAe, ticks, repChem, null
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectDissolutionJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_DISSOLUTION);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, DISSOLUTION_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object itemIng = invoke0(recipe, "getItemInput");
                ItemStack repItem = firstItemRep(itemIng);
                Object repChem = firstChemRep(invoke0(recipe, "getChemicalInput"));
                if (repItem.isEmpty() || PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Object chemOut = invoke2(recipe, "getOutput", ItemStack.class, PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repItem, repChem);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            null, fn, Optional.empty(),
                            List.of(extractSizedIngredient(itemIng, repItem)),
                            Optional.empty(), List.of(), Optional.empty(),
                            computeMachineEnergyAe("chemicalDissolutionChamber", 400L, DEFAULT_MEK_TICKS), 60, repChem, chemOut
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectWashingJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_WASHING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, WASHING_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object flIng = invoke0(recipe, "getFluidInput");
                FluidStack repFluid = firstFluidRep(flIng);
                Object repChem = firstChemRep(invoke0(recipe, "getChemicalInput"));
                if (repFluid.isEmpty() || PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Object chemOut = invoke2(recipe, "getOutput", FluidStack.class, PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repFluid, repChem);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            null, fn, Optional.empty(), List.of(),
                            Optional.of(extractSizedFluidIngredient(flIng, repFluid)),
                            List.of(), Optional.empty(),
                            computeMachineEnergyAe("chemicalWasher", 200L, DEFAULT_MEK_TICKS), 40, repChem, chemOut
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectReactionJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_REACTION);
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        if (chemCls == null) {
            return;
        }
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, REACTION_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object itemIng = invoke0(recipe, "getInputSolid");
                Object flIng = invoke0(recipe, "getInputFluid");
                ItemStack repItem = firstItemRep(itemIng);
                FluidStack repFluid = firstFluidRep(flIng);
                Object repChem = firstChemRep(invoke0(recipe, "getInputChemical"));
                if (repItem.isEmpty() || repFluid.isEmpty() || PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Method outM = recipe.getClass().getMethod("getOutput", ItemStack.class, FluidStack.class, chemCls);
                Object outRec = outM.invoke(recipe, repItem, repFluid, repChem);
                if (outRec == null) {
                    continue;
                }
                ItemStack outItem = invoke0(outRec, "item") instanceof ItemStack s ? s.copy() : ItemStack.EMPTY;
                Object outChem = invoke0(outRec, "chemical");
                if (outItem.isEmpty() && PhasorChemicalCompat.isEmpty(outChem)) {
                    continue;
                }
                double energyAe = computeReactionEnergyAe(recipe);
                int duration = readRecipeDurationClamped(recipe, 60);
                out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                        com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                        null, fn, Optional.empty(),
                        List.of(extractSizedIngredient(itemIng, repItem)),
                        Optional.of(extractSizedFluidIngredient(flIng, repFluid)),
                        outItem.isEmpty() ? List.of() : List.of(outItem),
                        Optional.empty(), energyAe, duration,
                        repChem, PhasorChemicalCompat.isEmpty(outChem) ? null : outChem
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectChemToChemJei(
            Level level, ResourceLocation typeId, ResourceLocation group,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object repChem = firstChemRep(invoke0(recipe, "getInput"));
                if (PhasorChemicalCompat.isEmpty(repChem)) {
                    continue;
                }
                Object chemOut = invoke1(recipe, "getOutput", PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS, repChem);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    double energyAe = CENTRIFUGING_ID.equals(typeId)
                            ? computeMachineEnergyAe("isotopicCentrifuge", 200L, DEFAULT_MEK_TICKS)
                            : 10_000.0;
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            null, fn, Optional.empty(), List.of(), Optional.empty(),
                            List.of(), Optional.empty(), energyAe, 60, repChem, chemOut
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectItemToChemJei(
            Level level, ResourceLocation typeId, ResourceLocation group,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object itemIng = invoke0(recipe, "getInput");
                ItemStack repItem = firstItemRep(itemIng);
                if (repItem.isEmpty()) {
                    continue;
                }
                Object chemOut = invoke1(recipe, "getOutput", ItemStack.class, repItem);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    double energyAe = PIGMENT_EXTRACTING_ID.equals(typeId)
                            ? computeMachineEnergyAe("pigmentExtractor", 200L, DEFAULT_MEK_TICKS)
                            : 2500.0;
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                            null, fn, Optional.empty(),
                            List.of(extractSizedIngredient(itemIng, repItem)),
                            Optional.empty(), List.of(), Optional.empty(), energyAe, 40, null, chemOut
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectBoilerJei(List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        Object steamOut = createChemicalStack(STEAM_ID, 1000L);
        if (PhasorChemicalCompat.isEmpty(steamOut)) {
            return;
        }
        out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                SakuraMachineMode.VAPORIZATION,
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                        com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_BOILER),
                Optional.empty(),
                List.of(),
                Optional.of(net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.of(
                        net.minecraft.world.level.material.Fluids.WATER, 1000)),
                List.of(),
                Optional.empty(),
                5000.0,
                20,
                null,
                steamOut
        ).withRecipeId(ResourceLocation.fromNamespaceAndPath(
                com.loliprincessnina.sakuramemorial.SakuraMemorial.MOD_ID, "mekanism/boiler_steam")));
    }

    private static void collectNutritionalLiquifierJei(List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.level.material.Fluid pasteFluid = BuiltInRegistries.FLUID.get(NUTRITIONAL_PASTE_ID);
        if (pasteFluid == net.minecraft.world.level.material.Fluids.EMPTY) {
            return;
        }
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_NUTRITIONAL_LIQUIFIER);
        for (net.minecraft.world.item.Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            net.minecraft.world.food.FoodProperties food = stack.getFoodProperties(null);
            if (food == null || food.nutrition() <= 0) {
                continue;
            }
            FluidStack pasteOut = new FluidStack(pasteFluid, food.nutrition() * 50);
            ItemStack container = food.usingConvertsTo().map(ItemStack::copy).orElse(ItemStack.EMPTY);
            out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                    com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_PHASOR,
                    null, fn, Optional.empty(),
                    List.of(net.neoforged.neoforge.common.crafting.SizedIngredient.of(item, 1)),
                    Optional.empty(),
                    container.isEmpty() ? List.of() : List.of(container),
                    Optional.of(pasteOut),
                    computeMachineEnergyAe("nutritionalLiquifier", 200L, DEFAULT_MEK_TICKS), 40, null, null
            ));
        }
    }

    private static void collectEvaporatingJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_EVAPORATING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, EVAPORATING_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object flIng = invoke0(recipe, "getInput");
                FluidStack repIn = firstFluidRep(flIng);
                if (repIn.isEmpty()) {
                    continue;
                }
                Object flOut = invoke1(recipe, "getOutput", FluidStack.class, repIn);
                if (flOut instanceof FluidStack fs && !fs.isEmpty()) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DREAMWEAVER,
                            null, fn, Optional.empty(), List.of(),
                            Optional.of(extractSizedFluidIngredient(flIng, repIn)),
                            List.of(), Optional.of(fs.copy()), 5000.0, 40, null, null
                    ).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectChemChemToChemJei(
            Level level, ResourceLocation typeId, ResourceLocation group, double energy, int ticks,
            List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out
    ) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(group);
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
        if (chemCls == null) {
            return;
        }
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object repLeft = firstChemRep(invoke0(recipe, "getLeftInput"));
                Object repRight = firstChemRep(invoke0(recipe, "getRightInput"));
                if (PhasorChemicalCompat.isEmpty(repLeft) || PhasorChemicalCompat.isEmpty(repRight)) {
                    continue;
                }
                Object chemOut = invoke2(recipe, "getOutput", chemCls, chemCls, repLeft, repRight);
                if (!PhasorChemicalCompat.isEmpty(chemOut)) {
                    out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DREAMWEAVER,
                            null, fn, Optional.empty(), List.of(), Optional.empty(),
                            List.of(), Optional.empty(), energy, ticks, repLeft, chemOut
                    ).withSecondaryChemicals(repRight, null).withRecipeId(holder.id()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectSeparatingJei(Level level, List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_SEPARATING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SEPARATING_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Object flIng = invoke0(recipe, "getInput");
                FluidStack repIn = firstFluidRep(flIng);
                if (repIn.isEmpty()) {
                    continue;
                }
                Object pair = invoke1(recipe, "getOutput", FluidStack.class, repIn);
                if (pair == null) {
                    continue;
                }
                Object leftOut = invoke0(pair, "left");
                Object rightOut = invoke0(pair, "right");
                if (PhasorChemicalCompat.isEmpty(leftOut) && PhasorChemicalCompat.isEmpty(rightOut)) {
                    continue;
                }
                double sepEnergyAe = computeSeparatingEnergyAe(recipe, Math.max(1, repIn.getAmount()));
                out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                        com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DREAMWEAVER,
                        null, fn, Optional.empty(), List.of(),
                        Optional.of(extractSizedFluidIngredient(flIng, repIn)),
                        List.of(), Optional.empty(), sepEnergyAe, 40,
                        null, PhasorChemicalCompat.isEmpty(leftOut) ? null : leftOut
                ).withSecondaryChemicals(null, PhasorChemicalCompat.isEmpty(rightOut) ? null : rightOut)
                        .withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object createChemicalStack(ResourceLocation chemId, long amount) {
        try {
            Class<?> apiCls = Class.forName("mekanism.api.MekanismAPI");
            Registry chemRegistry = (Registry) apiCls.getField("CHEMICAL_REGISTRY").get(null);
            Optional<Holder.Reference<?>> holder = chemRegistry.getHolder(chemId);
            if (holder.isEmpty()) {
                return PhasorChemicalCompat.emptyStack();
            }
            return PhasorChemicalCompat.createStackFromHolder(holder.get(), amount);
        } catch (Throwable ignored) {
            return PhasorChemicalCompat.emptyStack();
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void collectSpsJei(List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out) {
        try {
            Class<?> apiCls = Class.forName("mekanism.api.MekanismAPI");
            Registry chemRegistry = (Registry) apiCls.getField("CHEMICAL_REGISTRY").get(null);
            Optional<Holder.Reference<?>> polHolder = chemRegistry.getHolder(POLONIUM_ID);
            Optional<Holder.Reference<?>> antiHolder = chemRegistry.getHolder(ANTIMATTER_ID);
            if (polHolder.isEmpty() || antiHolder.isEmpty()) {
                return;
            }
            long poloniumPerAntimatter = readSpsInputPerAntimatter();
            Object polStack = PhasorChemicalCompat.createStackFromHolder(polHolder.get(), poloniumPerAntimatter);
            Object antiStack = PhasorChemicalCompat.createStackFromHolder(antiHolder.get(), 1L);
            if (PhasorChemicalCompat.isEmpty(polStack) || PhasorChemicalCompat.isEmpty(antiStack)) {
                return;
            }
            net.minecraft.world.item.crafting.Ingredient fn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(
                    com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.MEK_SPS);
            out.add(new com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe(
                    com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_DREAMWEAVER,
                    null, fn, Optional.empty(), List.of(), Optional.empty(),
                    List.of(), Optional.empty(), computeSpsEnergyAe(), 100, polStack, antiStack
            ));
        } catch (Throwable ignored) {
        }
    }

    private static net.neoforged.neoforge.common.crafting.SizedIngredient extractSizedIngredient(Object ing, ItemStack fallback) {
        if (ing != null) {
            try {
                Object inner = invoke0(ing, "ingredient");
                if (inner instanceof net.neoforged.neoforge.common.crafting.SizedIngredient si) {
                    return si;
                }
            } catch (Throwable ignored) {
            }
        }
        return net.neoforged.neoforge.common.crafting.SizedIngredient.of(fallback.getItem(), Math.max(1, fallback.getCount()));
    }

    private static net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient extractSizedFluidIngredient(Object ing, FluidStack fallback) {
        if (ing != null) {
            try {
                Object inner = invoke0(ing, "ingredient");
                if (inner instanceof net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient sfi) {
                    return sfi;
                }
            } catch (Throwable ignored) {
            }
        }
        return net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.of(fallback.getFluid(), Math.max(1, fallback.getAmount()));
    }

    private static ItemStack firstItemRep(Object ing) {
        if (ing == null) {
            return ItemStack.EMPTY;
        }
        try {
            Object reps = invoke0(ing, "getRepresentations");
            if (reps instanceof List<?> list && !list.isEmpty() && list.getFirst() instanceof ItemStack st) {
                return st.copy();
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static FluidStack firstFluidRep(Object ing) {
        if (ing == null) {
            return FluidStack.EMPTY;
        }
        try {
            Object reps = invoke0(ing, "getRepresentations");
            if (reps instanceof List<?> list && !list.isEmpty() && list.getFirst() instanceof FluidStack fs) {
                return fs.copy();
            }
        } catch (Throwable ignored) {
        }
        return FluidStack.EMPTY;
    }

    private static Object firstChemRep(Object ing) {
        if (ing == null) {
            return PhasorChemicalCompat.emptyStack();
        }
        try {
            Object reps = invoke0(ing, "getRepresentations");
            if (reps instanceof List<?> list && !list.isEmpty()) {
                return list.getFirst();
            }
        } catch (Throwable ignored) {
        }
        return PhasorChemicalCompat.emptyStack();
    }
}
