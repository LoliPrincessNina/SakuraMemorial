package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ChemicalChemicalToChemicalRecipe;
import mekanism.api.recipes.ChemicalCrystallizerRecipe;
import mekanism.api.recipes.ChemicalDissolutionRecipe;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.api.recipes.CombinerRecipe;
import mekanism.api.recipes.ElectrolysisRecipe;
import mekanism.api.recipes.FluidChemicalToChemicalRecipe;
import mekanism.api.recipes.FluidToFluidRecipe;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.api.recipes.ItemStackToChemicalRecipe;
import mekanism.api.recipes.ItemStackToFluidRecipe;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.api.recipes.PressurizedReactionRecipe;
import mekanism.api.recipes.RotaryRecipe;
import mekanism.api.recipes.SawmillRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * Isolated Mekanism recipe adapter. MUST ONLY be invoked via {@link MekanismRecipeBridge}
 * when ModList.get().isLoaded("mekanism") is true.
 *
 * Adapts:
 * - Vaporization (Liquid -> Gas): mekanism:rotary (Fluid -> Chemical)
 * - Condensation (Gas -> Liquid): mekanism:rotary (Chemical -> Fluid)
 * - Sublimation (Solid -> Gas): mekanism:oxidizing (Item -> Chemical)
 * - Deposition (Gas -> Solid): mekanism:crystallizing (Chemical -> Item)
 * - Mekanism Crushing: mekanism:crushing (Item -> Item)
 */
public final class MekanismRecipeCompat {

    private static final ResourceLocation ROTARY_TYPE_ID = ResourceLocation.parse("mekanism:rotary");
    private static final ResourceLocation OXIDIZING_TYPE_ID = ResourceLocation.parse("mekanism:oxidizing");
    private static final ResourceLocation CRYSTALLIZING_TYPE_ID = ResourceLocation.parse("mekanism:crystallizing");
    private static final ResourceLocation CRUSHING_TYPE_ID = ResourceLocation.parse("mekanism:crushing");
    private static final ResourceLocation COMBINING_TYPE_ID = ResourceLocation.parse("mekanism:combining");
    private static final ResourceLocation METALLURGIC_INFUSING_ID = ResourceLocation.parse("mekanism:metallurgic_infusing");
    private static final ResourceLocation COMPRESSING_ID = ResourceLocation.parse("mekanism:compressing");
    private static final ResourceLocation PURIFYING_ID = ResourceLocation.parse("mekanism:purifying");
    private static final ResourceLocation INJECTING_ID = ResourceLocation.parse("mekanism:injecting");
    private static final ResourceLocation DISSOLUTION_ID = ResourceLocation.parse("mekanism:dissolution");
    private static final ResourceLocation WASHING_ID = ResourceLocation.parse("mekanism:washing");
    private static final ResourceLocation REACTION_ID = ResourceLocation.parse("mekanism:reaction");
    private static final ResourceLocation CENTRIFUGING_ID = ResourceLocation.parse("mekanism:centrifuging");
    private static final ResourceLocation NUTRITIONAL_LIQUIFYING_ID = ResourceLocation.parse("mekanism:nutritional_liquifying");
    private static final ResourceLocation NUTRITIONAL_LIQUIFIER_ID = ResourceLocation.parse("mekanism:nutritional_liquifier");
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

    private MekanismRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchPhasorChemical(
            Level level,
            SakuraMachineMode mode,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!(chemicalHandler instanceof PhasorChemicalCompat chem)) {
            return Optional.empty();
        }
        return switch (mode) {
            case VAPORIZATION -> matchVaporization(level, inputFluidTank, chem, maxParallel);
            case CONDENSATION -> matchCondensation(level, chem, maxParallel, sink);
            case SUBLIMATION -> matchSublimation(level, inputItems, chem, maxParallel);
            case DEPOSITION -> matchDeposition(level, chem, maxParallel, sink);
            default -> Optional.empty();
        };
    }

    // Liquid -> Gas (Rotary Fluid -> Chemical)
    private static Optional<MachineDynamicMatch> matchVaporization(
            Level level,
            FluidTank inputFluidTank,
            PhasorChemicalCompat chem,
            int maxParallel
    ) {
        FluidStack inFluid = inputFluidTank.getFluid();
        if (inFluid.isEmpty()) {
            return Optional.empty();
        }
        for (Recipe<?> raw : getRecipesOfType(level, ROTARY_TYPE_ID)) {
            if (!(raw instanceof RotaryRecipe recipe) || !recipe.hasFluidToChemical()) {
                continue;
            }
            if (!recipe.test(inFluid)) {
                continue;
            }
            FluidStack reqFluid = recipe.getFluidInput().getMatchingInstance(inFluid);
            if (reqFluid.isEmpty()) {
                continue;
            }
            ChemicalStack singleOut = recipe.getChemicalOutput(reqFluid);
            if (singleOut.isEmpty()) {
                continue;
            }
            int reqAmt = Math.max(1, reqFluid.getAmount());
            int unitScale = Math.max(1, 1000 / reqAmt);
            int maxTotalOps = inFluid.getAmount() / reqAmt;
            int maxScaledBatch = Math.min(maxParallel * unitScale, maxTotalOps);
            if (maxScaledBatch <= 0) {
                continue;
            }
            long availSpace = chem.getTankCapacity(IPhasorChemicalHandler.OUTPUT_TANK) - chem.getChemicalAmount(IPhasorChemicalHandler.OUTPUT_TANK);
            int fitOps = (int) Math.min(maxScaledBatch, availSpace / Math.max(1L, singleOut.getAmount()));
            if (fitOps <= 0) {
                continue;
            }
            ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
            if (chem.canFitOutputChemical(scaledOut)) {
                final int drainAmt = reqAmt * fitOps;
                final long outAmt = singleOut.getAmount() * fitOps;
                int logicalBatch = Math.max(1, (int) Math.ceil(fitOps / (double) unitScale));
                return Optional.of(new MachineDynamicMatch(
                        800.0,
                        40,
                        logicalBatch,
                        () -> {
                            inputFluidTank.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                            chem.fillOutputChemical(singleOut.copyWithAmount(outAmt));
                        }
                ));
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
        ChemicalStack inChem = chem.getInputChemical();
        if (inChem.isEmpty()) {
            return Optional.empty();
        }
        for (Recipe<?> raw : getRecipesOfType(level, ROTARY_TYPE_ID)) {
            if (!(raw instanceof RotaryRecipe recipe) || !recipe.hasChemicalToFluid()) {
                continue;
            }
            if (!recipe.test(inChem)) {
                continue;
            }
            ChemicalStack reqChem = recipe.getChemicalInput().getMatchingInstance(inChem);
            if (reqChem.isEmpty()) {
                continue;
            }
            FluidStack singleOut = recipe.getFluidOutput(reqChem);
            if (singleOut.isEmpty()) {
                continue;
            }
            long reqAmt = Math.max(1L, reqChem.getAmount());
            int unitScale = (int) Math.max(1L, 1000L / reqAmt);
            int maxTotalOps = (int) Math.min(Integer.MAX_VALUE, inChem.getAmount() / reqAmt);
            int maxScaledBatch = Math.min(maxParallel * unitScale, maxTotalOps);
            if (maxScaledBatch <= 0) {
                continue;
            }
            // Binary/step down if output tank is nearly full
            int fitOps = maxScaledBatch;
            while (fitOps > 0) {
                FluidStack scaledFluid = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
                if (sink.canFit(List.of(), Optional.of(scaledFluid))) {
                    final long drainAmt = reqAmt * fitOps;
                    final int outAmt = singleOut.getAmount() * fitOps;
                    int logicalBatch = Math.max(1, (int) Math.ceil(fitOps / (double) unitScale));
                    return Optional.of(new MachineDynamicMatch(
                            800.0,
                            40,
                            logicalBatch,
                            () -> {
                                chem.drainInputChemical(drainAmt, true);
                                sink.deliver(List.of(), Optional.of(singleOut.copyWithAmount(outAmt)));
                            }
                    ));
                }
                fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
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
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Recipe<?> raw : getRecipesOfType(level, OXIDIZING_TYPE_ID)) {
                if (!(raw instanceof ItemStackToChemicalRecipe recipe) || !recipe.test(stack)) {
                    continue;
                }
                ItemStack reqStack = recipe.getInput().getMatchingInstance(stack);
                if (reqStack.isEmpty()) {
                    continue;
                }
                ChemicalStack singleOut = recipe.getOutput(reqStack);
                if (singleOut.isEmpty()) {
                    continue;
                }
                int reqCount = Math.max(1, reqStack.getCount());
                int maxBatch = Math.min(maxParallel, stack.getCount() / reqCount);
                for (int b = maxBatch; b >= 1; b--) {
                    ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * b);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int targetSlot = slot;
                        final int finalBatch = b;
                        final int consumeCount = reqCount * finalBatch;
                        return Optional.of(new MachineDynamicMatch(
                                1200.0,
                                60,
                                finalBatch,
                                () -> {
                                    inputItems.extractItem(targetSlot, consumeCount, false);
                                    chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * finalBatch));
                                }
                        ));
                    }
                }
            }
        }
        return Optional.empty();
    }

    // Gas -> Solid (Crystallizing Chemical -> Item)
    private static Optional<MachineDynamicMatch> matchDeposition(
            Level level,
            PhasorChemicalCompat chem,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ChemicalStack inChem = chem.getInputChemical();
        if (inChem.isEmpty()) {
            return Optional.empty();
        }
        for (Recipe<?> raw : getRecipesOfType(level, CRYSTALLIZING_TYPE_ID)) {
            if (!(raw instanceof ChemicalCrystallizerRecipe recipe) || !recipe.test(inChem)) {
                continue;
            }
            ChemicalStack reqChem = recipe.getInput().getMatchingInstance(inChem);
            if (reqChem.isEmpty()) {
                continue;
            }
            ItemStack singleOut = recipe.getOutput(reqChem);
            if (singleOut.isEmpty()) {
                continue;
            }
            long reqAmt = Math.max(1L, reqChem.getAmount());
            int maxBatch = (int) Math.min(maxParallel, inChem.getAmount() / reqAmt);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final long drainAmt = reqAmt * finalBatch;
                    return Optional.of(new MachineDynamicMatch(
                            1600.0,
                            80,
                            finalBatch,
                            () -> {
                                chem.drainInputChemical(drainAmt, true);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOut), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    // Mekanism Crushing (Disintegrator + Mekanism Crushing Module)
    public static Optional<MachineDynamicMatch> matchCrushing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Recipe<?> raw : getRecipesOfType(level, CRUSHING_TYPE_ID)) {
                if (!(raw instanceof ItemStackToItemStackRecipe recipe) || !recipe.test(stack)) {
                    continue;
                }
                ItemStack reqStack = recipe.getInput().getMatchingInstance(stack);
                if (reqStack.isEmpty()) {
                    continue;
                }
                ItemStack singleOut = recipe.getOutput(reqStack);
                if (singleOut.isEmpty()) {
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
                        return Optional.of(new MachineDynamicMatch(
                                1000.0,
                                60,
                                finalBatch,
                                () -> {
                                    inputItems.extractItem(targetSlot, consumeCount, false);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOut), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Polymizer: Mekanism Combiner (Alloying Module 2X) ====================

    public static Optional<MachineDynamicMatch> matchCombining(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int slots = inputItems.getSlots();
        for (Recipe<?> raw : getRecipesOfType(level, COMBINING_TYPE_ID)) {
            if (!(raw instanceof CombinerRecipe recipe)) {
                continue;
            }
            for (int s1 = 0; s1 < slots; s1++) {
                ItemStack st1 = inputItems.getStackInSlot(s1);
                if (st1.isEmpty() || !recipe.getMainInput().test(st1)) {
                    continue;
                }
                ItemStack req1 = recipe.getMainInput().getMatchingInstance(st1);
                if (req1.isEmpty()) {
                    continue;
                }
                for (int s2 = 0; s2 < slots; s2++) {
                    ItemStack st2 = inputItems.getStackInSlot(s2);
                    if (st2.isEmpty() || !recipe.getExtraInput().test(st2)) {
                        continue;
                    }
                    ItemStack req2 = recipe.getExtraInput().getMatchingInstance(st2);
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
                    ItemStack singleOut = recipe.getOutput(req1, req2);
                    if (singleOut.isEmpty()) {
                        continue;
                    }
                    int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int finalBatch = b;
                            final ItemStack outCopy = singleOut.copy();
                            return Optional.of(new MachineDynamicMatch(
                                    1200.0, 60, finalBatch,
                                    () -> {
                                        MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                    }
                            ));
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: 16 Mekanism Machine Modules ====================

    public static Optional<MachineDynamicMatch> matchPhasorModule(
            Level level,
            Item fnItem,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!(chemicalHandler instanceof PhasorChemicalCompat chem)) {
            return Optional.empty();
        }
        if (fnItem == ModItems.METALLURGIC_INFUSER_MODULE.get()) {
            return matchItemChemicalToItem(level, METALLURGIC_INFUSING_ID, inputItems, chem, maxParallel, sink, 1000.0, 60);
        }
        if (fnItem == ModItems.OSMIUM_COMPRESSOR_MODULE.get()) {
            return matchItemChemicalToItem(level, COMPRESSING_ID, inputItems, chem, maxParallel, sink, 1200.0, 60);
        }
        if (fnItem == ModItems.PURIFICATION_CHAMBER_MODULE.get()) {
            return matchItemChemicalToItem(level, PURIFYING_ID, inputItems, chem, maxParallel, sink, 1200.0, 60);
        }
        if (fnItem == ModItems.CHEMICAL_INJECTION_CHAMBER_MODULE.get()) {
            return matchItemChemicalToItem(level, INJECTING_ID, inputItems, chem, maxParallel, sink, 1400.0, 60);
        }
        if (fnItem == ModItems.PAINTING_MACHINE_MODULE.get()) {
            return matchItemChemicalToItem(level, PAINTING_ID, inputItems, chem, maxParallel, sink, 800.0, 40);
        }
        if (fnItem == ModItems.ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE.get()) {
            return matchItemChemicalToItem(level, NUCLEOSYNTHESIZING_ID, inputItems, chem, maxParallel, sink, 20000.0, 120);
        }
        if (fnItem == ModItems.CHEMICAL_DISSOLUTION_CHAMBER_MODULE.get()) {
            return matchDissolution(level, inputItems, chem, maxParallel);
        }
        if (fnItem == ModItems.CHEMICAL_WASHER_MODULE.get()) {
            return matchWashing(level, fluidIn1, fluidIn2, chem, maxParallel);
        }
        if (fnItem == ModItems.PRESSURIZED_REACTION_CHAMBER_MODULE.get()) {
            return matchReaction(level, inputItems, fluidIn1, fluidIn2, chem, maxParallel, sink);
        }
        if (fnItem == ModItems.ISOTOPIC_CENTRIFUGE_MODULE.get()) {
            return matchChemicalToChemical(level, CENTRIFUGING_ID, chem, maxParallel, 1600.0, 60);
        }
        if (fnItem == ModItems.SOLAR_NEUTRON_ACTIVATOR_MODULE.get()) {
            return matchChemicalToChemical(level, ACTIVATING_ID, chem, maxParallel, 1600.0, 60);
        }
        if (fnItem == ModItems.NUTRITIONAL_LIQUIFIER_MODULE.get()) {
            return matchItemToFluid(level, inputItems, maxParallel, sink);
        }
        if (fnItem == ModItems.PIGMENT_EXTRACTOR_MODULE.get()) {
            return matchItemToChemical(level, PIGMENT_EXTRACTING_ID, inputItems, chem, maxParallel, 800.0, 40);
        }
        if (fnItem == ModItems.CHEMICAL_INFUSER_MODULE.get()) {
            return matchChemicalChemicalToChemical(level, CHEMICAL_INFUSING_ID, chem, maxParallel, 1000.0, 40);
        }
        if (fnItem == ModItems.PIGMENT_MIXER_MODULE.get()) {
            return matchChemicalChemicalToChemical(level, PIGMENT_MIXING_ID, chem, maxParallel, 800.0, 40);
        }
        if (fnItem == ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()) {
            return matchSeparating(level, fluidIn1, fluidIn2, chem, maxParallel);
        }
        if (fnItem == ModItems.THERMAL_EVAPORATION_MODULE.get()) {
            return matchEvaporating(level, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (fnItem == ModItems.SPS_MODULE.get()) {
            return matchSps(chem, maxParallel);
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchEvaporating(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (Recipe<?> raw : getRecipesOfType(level, EVAPORATING_ID)) {
                if (!(raw instanceof FluidToFluidRecipe recipe) || !recipe.test(inFluid)) {
                    continue;
                }
                FluidStack reqFluid = recipe.getInput().getMatchingInstance(inFluid);
                if (reqFluid.isEmpty()) {
                    continue;
                }
                FluidStack singleOut = recipe.getOutput(reqFluid);
                if (singleOut.isEmpty()) {
                    continue;
                }
                int reqAmt = Math.max(1, reqFluid.getAmount());
                int unitScale = Math.max(1, 1000 / reqAmt);
                int maxOps = Math.min(maxParallel * unitScale, inFluid.getAmount() / reqAmt);
                int fitOps = maxOps;
                while (fitOps > 0) {
                    FluidStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
                    if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                        final int fOps = fitOps;
                        final int drainAmt = reqAmt * fOps;
                        int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(800.0, 40, logicalBatch, () -> {
                            ft.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(List.of(), Optional.of(singleOut.copyWithAmount(singleOut.getAmount() * fOps)));
                        }));
                    }
                    fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchSps(PhasorChemicalCompat chem, int maxParallel) {
        Optional<Holder.Reference<Chemical>> antimatterHolder = MekanismAPI.CHEMICAL_REGISTRY.getHolder(ANTIMATTER_ID);
        if (antimatterHolder.isEmpty()) {
            return Optional.empty();
        }
        ChemicalStack singleOut = new ChemicalStack(antimatterHolder.get(), 1L);
        final long poloniumPerAntimatter = 1000L;
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            ChemicalStack inChem = chem.getInputChemical(cIdx);
            if (inChem.isEmpty() || inChem.getAmount() < poloniumPerAntimatter) {
                continue;
            }
            ResourceLocation chemKey = MekanismAPI.CHEMICAL_REGISTRY.getKey(inChem.getChemical());
            if (!POLONIUM_ID.equals(chemKey)) {
                continue;
            }
            int maxBatch = (int) Math.min(maxParallel, inChem.getAmount() / poloniumPerAntimatter);
            for (int b = maxBatch; b >= 1; b--) {
                ChemicalStack scaledOut = singleOut.copyWithAmount(b);
                if (chem.canFitOutputChemical(scaledOut)) {
                    final int targetChem = cIdx;
                    final int finalBatch = b;
                    final long drainAmt = poloniumPerAntimatter * finalBatch;
                    return Optional.of(new MachineDynamicMatch(40000.0, 100, finalBatch, () -> {
                        chem.drainInputChemical(targetChem, drainAmt, true);
                        chem.fillOutputChemical(singleOut.copyWithAmount(finalBatch));
                    }));
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Disintegrator: Mekanism Precision Sawmill (with secondary chance) ====================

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
            for (Recipe<?> raw : getRecipesOfType(level, SAWING_ID)) {
                if (!(raw instanceof SawmillRecipe recipe) || !recipe.test(st)) {
                    continue;
                }
                ItemStack reqItem = recipe.getInput().getMatchingInstance(st);
                if (reqItem.isEmpty()) {
                    continue;
                }
                SawmillRecipe.ChanceOutput chanceOut = recipe.getOutput(reqItem);
                ItemStack mainOut = chanceOut.getMainOutput();
                ItemStack maxSec = chanceOut.getMaxSecondaryOutput();
                double secChance = recipe.getSecondaryChance();
                if (mainOut.isEmpty() && (maxSec.isEmpty() || secChance <= 0.0)) {
                    continue;
                }
                int reqCount = Math.max(1, reqItem.getCount());
                int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> maxPossible = new java.util.ArrayList<>();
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
                        return Optional.of(new MachineDynamicMatch(1000.0, 60, finalBatch, () -> {
                            inputItems.extractItem(targetSlot, consumeCount, false);
                            List<ItemStack> delivered = new java.util.ArrayList<>();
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
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchItemChemicalToItem(
            Level level, ResourceLocation typeId, ItemStackHandler inputItems, PhasorChemicalCompat chem,
            int maxParallel, MachineDynamicMatch.OutputSink sink, double energy, int time
    ) {
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            ChemicalStack inChem = chem.getInputChemical(cIdx);
            if (inChem.isEmpty()) {
                continue;
            }
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack st = inputItems.getStackInSlot(slot);
                if (st.isEmpty()) {
                    continue;
                }
                for (Recipe<?> raw : getRecipesOfType(level, typeId)) {
                    if (!(raw instanceof ItemStackChemicalToItemStackRecipe recipe) || !recipe.test(st, inChem)) {
                        continue;
                    }
                    ItemStack reqItem = recipe.getItemInput().getMatchingInstance(st);
                    ChemicalStack reqChem = recipe.getChemicalInput().getMatchingInstance(inChem);
                    if (reqItem.isEmpty() || reqChem.isEmpty()) {
                        continue;
                    }
                    ItemStack singleOut = recipe.getOutput(reqItem, reqChem);
                    if (singleOut.isEmpty()) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqItem.getCount());
                    long reqChemAmt = Math.max(1L, reqChem.getAmount());
                    int maxBatch = (int) Math.min(maxParallel, Math.min(st.getCount() / reqCount, inChem.getAmount() / reqChemAmt));
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int targetSlot = slot;
                            final int targetChem = cIdx;
                            final int finalBatch = b;
                            final int itemConsume = reqCount * finalBatch;
                            final long chemConsume = reqChemAmt * finalBatch;
                            final ItemStack outCopy = singleOut.copy();
                            return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
                                inputItems.extractItem(targetSlot, itemConsume, false);
                                chem.drainInputChemical(targetChem, chemConsume, true);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDissolution(
            Level level, ItemStackHandler inputItems, PhasorChemicalCompat chem, int maxParallel
    ) {
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            ChemicalStack inChem = chem.getInputChemical(cIdx);
            if (inChem.isEmpty()) {
                continue;
            }
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack st = inputItems.getStackInSlot(slot);
                if (st.isEmpty()) {
                    continue;
                }
                for (Recipe<?> raw : getRecipesOfType(level, DISSOLUTION_ID)) {
                    if (!(raw instanceof ChemicalDissolutionRecipe recipe) || !recipe.test(st, inChem)) {
                        continue;
                    }
                    ItemStack reqItem = recipe.getItemInput().getMatchingInstance(st);
                    ChemicalStack reqChem = recipe.getChemicalInput().getMatchingInstance(inChem);
                    if (reqItem.isEmpty() || reqChem.isEmpty()) {
                        continue;
                    }
                    ChemicalStack singleOut = recipe.getOutput(reqItem, reqChem);
                    if (singleOut.isEmpty()) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqItem.getCount());
                    long reqChemAmt = Math.max(1L, reqChem.getAmount());
                    int maxBatch = (int) Math.min(maxParallel, Math.min(st.getCount() / reqCount, inChem.getAmount() / reqChemAmt));
                    for (int b = maxBatch; b >= 1; b--) {
                        ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * b);
                        if (chem.canFitOutputChemical(scaledOut)) {
                            final int targetSlot = slot;
                            final int targetChem = cIdx;
                            final int finalBatch = b;
                            final int itemConsume = reqCount * finalBatch;
                            final long chemConsume = reqChemAmt * finalBatch;
                            return Optional.of(new MachineDynamicMatch(1600.0, 60, finalBatch, () -> {
                                inputItems.extractItem(targetSlot, itemConsume, false);
                                chem.drainInputChemical(targetChem, chemConsume, true);
                                chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * finalBatch));
                            }));
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchWashing(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, PhasorChemicalCompat chem, int maxParallel
    ) {
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                ChemicalStack inChem = chem.getInputChemical(cIdx);
                if (inChem.isEmpty()) {
                    continue;
                }
                for (Recipe<?> raw : getRecipesOfType(level, WASHING_ID)) {
                    if (!(raw instanceof FluidChemicalToChemicalRecipe recipe) || !recipe.test(inFluid, inChem)) {
                        continue;
                    }
                    FluidStack reqFluid = recipe.getFluidInput().getMatchingInstance(inFluid);
                    ChemicalStack reqChem = recipe.getChemicalInput().getMatchingInstance(inChem);
                    if (reqFluid.isEmpty() || reqChem.isEmpty()) {
                        continue;
                    }
                    ChemicalStack singleOut = recipe.getOutput(reqFluid, reqChem);
                    if (singleOut.isEmpty()) {
                        continue;
                    }
                    int reqFluidAmt = Math.max(1, reqFluid.getAmount());
                    long reqChemAmt = Math.max(1L, reqChem.getAmount());
                    int unitScale = Math.max(1, 100 / (int) Math.min(100L, reqChemAmt));
                    int maxOps = (int) Math.min(maxParallel * unitScale, Math.min(inFluid.getAmount() / reqFluidAmt, inChem.getAmount() / reqChemAmt));
                    int fitOps = maxOps;
                    while (fitOps > 0) {
                        ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
                        if (chem.canFitOutputChemical(scaledOut)) {
                            final int fOps = fitOps;
                            final int targetChem = cIdx;
                            final int fDrain = reqFluidAmt * fOps;
                            final long cDrain = reqChemAmt * fOps;
                            int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                            return Optional.of(new MachineDynamicMatch(1200.0, 40, logicalBatch, () -> {
                                ft.drain(fDrain, IFluidHandler.FluidAction.EXECUTE);
                                chem.drainInputChemical(targetChem, cDrain, true);
                                chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * fOps));
                            }));
                        }
                        fitOps = fitOps > 50 ? fitOps / 2 : fitOps - 1;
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
        FluidTank[] fluidTanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : fluidTanks) {
            FluidStack inFluid = ft.getFluid();
            if (inFluid.isEmpty()) {
                continue;
            }
            for (int cIdx = 0; cIdx < 2; cIdx++) {
                ChemicalStack inChem = chem.getInputChemical(cIdx);
                if (inChem.isEmpty()) {
                    continue;
                }
                for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                    ItemStack st = inputItems.getStackInSlot(slot);
                    if (st.isEmpty()) {
                        continue;
                    }
                    for (Recipe<?> raw : getRecipesOfType(level, REACTION_ID)) {
                        if (!(raw instanceof PressurizedReactionRecipe recipe) || !recipe.test(st, inFluid, inChem)) {
                            continue;
                        }
                        ItemStack reqItem = recipe.getInputSolid().getMatchingInstance(st);
                        FluidStack reqFluid = recipe.getInputFluid().getMatchingInstance(inFluid);
                        ChemicalStack reqChem = recipe.getInputChemical().getMatchingInstance(inChem);
                        if (reqItem.isEmpty() || reqFluid.isEmpty() || reqChem.isEmpty()) {
                            continue;
                        }
                        PressurizedReactionRecipe.PressurizedReactionRecipeOutput out = recipe.getOutput(reqItem, reqFluid, reqChem);
                        ItemStack outItem = out.item();
                        ChemicalStack outChem = out.chemical();
                        if (outItem.isEmpty() && outChem.isEmpty()) {
                            continue;
                        }
                        int reqItemAmt = Math.max(1, reqItem.getCount());
                        int reqFluidAmt = Math.max(1, reqFluid.getAmount());
                        long reqChemAmt = Math.max(1L, reqChem.getAmount());
                        int maxBatch = (int) Math.min(maxParallel,
                                Math.min(st.getCount() / reqItemAmt,
                                        Math.min(inFluid.getAmount() / reqFluidAmt, inChem.getAmount() / reqChemAmt)));
                        for (int b = maxBatch; b >= 1; b--) {
                            List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                            ChemicalStack scaledChem = outChem.isEmpty() ? ChemicalStack.EMPTY : outChem.copyWithAmount(outChem.getAmount() * b);
                            if ((scaledItems.isEmpty() || sink.canFit(scaledItems, Optional.empty()))
                                    && (scaledChem.isEmpty() || chem.canFitOutputChemical(scaledChem))) {
                                final int targetSlot = slot;
                                final int targetChem = cIdx;
                                final int finalBatch = b;
                                final int itemConsume = reqItemAmt * finalBatch;
                                final int fluidConsume = reqFluidAmt * finalBatch;
                                final long chemConsume = reqChemAmt * finalBatch;
                                final ItemStack itemCopy = outItem.copy();
                                return Optional.of(new MachineDynamicMatch(
                                        Math.max(1200.0, recipe.getEnergyRequired()),
                                        Math.max(20, recipe.getDuration()),
                                        finalBatch,
                                        () -> {
                                            inputItems.extractItem(targetSlot, itemConsume, false);
                                            ft.drain(fluidConsume, IFluidHandler.FluidAction.EXECUTE);
                                            chem.drainInputChemical(targetChem, chemConsume, true);
                                            if (!itemCopy.isEmpty()) {
                                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(itemCopy), finalBatch), Optional.empty());
                                            }
                                            if (!outChem.isEmpty()) {
                                                chem.fillOutputChemical(outChem.copyWithAmount(outChem.getAmount() * finalBatch));
                                            }
                                        }
                                ));
                            }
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
        for (int cIdx = 0; cIdx < 2; cIdx++) {
            ChemicalStack inChem = chem.getInputChemical(cIdx);
            if (inChem.isEmpty()) {
                continue;
            }
            for (Recipe<?> raw : getRecipesOfType(level, typeId)) {
                if (!(raw instanceof ChemicalToChemicalRecipe recipe) || !recipe.test(inChem)) {
                    continue;
                }
                ChemicalStack reqChem = recipe.getInput().getMatchingInstance(inChem);
                if (reqChem.isEmpty()) {
                    continue;
                }
                ChemicalStack singleOut = recipe.getOutput(reqChem);
                if (singleOut.isEmpty()) {
                    continue;
                }
                long reqAmt = Math.max(1L, reqChem.getAmount());
                int unitScale = (int) Math.max(1L, 1000L / reqAmt);
                int maxOps = (int) Math.min((long) maxParallel * unitScale, inChem.getAmount() / reqAmt);
                int fitOps = maxOps;
                while (fitOps > 0) {
                    ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int fOps = fitOps;
                        final int targetChem = cIdx;
                        final long drainAmt = reqAmt * fOps;
                        int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(energy, time, logicalBatch, () -> {
                            chem.drainInputChemical(targetChem, drainAmt, true);
                            chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * fOps));
                        }));
                    }
                    fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchItemToFluid(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        List<Recipe<?>> recipes = getRecipesOfType(level, NUTRITIONAL_LIQUIFYING_ID);
        if (recipes.isEmpty()) {
            recipes = getRecipesOfType(level, NUTRITIONAL_LIQUIFIER_ID);
        }
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            for (Recipe<?> raw : recipes) {
                if (!(raw instanceof ItemStackToFluidRecipe recipe) || !recipe.test(st)) {
                    continue;
                }
                ItemStack reqItem = recipe.getInput().getMatchingInstance(st);
                if (reqItem.isEmpty()) {
                    continue;
                }
                FluidStack singleOut = recipe.getOutput(reqItem);
                if (singleOut.isEmpty()) {
                    continue;
                }
                int reqCount = Math.max(1, reqItem.getCount());
                int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                for (int b = maxBatch; b >= 1; b--) {
                    FluidStack scaledFluid = singleOut.copyWithAmount(singleOut.getAmount() * b);
                    if (sink.canFit(List.of(), Optional.of(scaledFluid))) {
                        final int targetSlot = slot;
                        final int finalBatch = b;
                        final int consumeCount = reqCount * finalBatch;
                        return Optional.of(new MachineDynamicMatch(800.0, 40, finalBatch, () -> {
                            inputItems.extractItem(targetSlot, consumeCount, false);
                            sink.deliver(List.of(), Optional.of(singleOut.copyWithAmount(singleOut.getAmount() * finalBatch)));
                        }));
                    }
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
            for (Recipe<?> raw : getRecipesOfType(level, typeId)) {
                if (!(raw instanceof ItemStackToChemicalRecipe recipe) || !recipe.test(st)) {
                    continue;
                }
                ItemStack reqItem = recipe.getInput().getMatchingInstance(st);
                if (reqItem.isEmpty()) {
                    continue;
                }
                ChemicalStack singleOut = recipe.getOutput(reqItem);
                if (singleOut.isEmpty()) {
                    continue;
                }
                int reqCount = Math.max(1, reqItem.getCount());
                int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                for (int b = maxBatch; b >= 1; b--) {
                    ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * b);
                    if (chem.canFitOutputChemical(scaledOut)) {
                        final int targetSlot = slot;
                        final int finalBatch = b;
                        final int consumeCount = reqCount * finalBatch;
                        return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
                            inputItems.extractItem(targetSlot, consumeCount, false);
                            chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * finalBatch));
                        }));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchChemicalChemicalToChemical(
            Level level, ResourceLocation typeId, PhasorChemicalCompat chem,
            int maxParallel, double energy, int time
    ) {
        ChemicalStack c0 = chem.getInputChemical(0);
        ChemicalStack c1 = chem.getInputChemical(1);
        if (c0.isEmpty() || c1.isEmpty()) {
            return Optional.empty();
        }
        for (Recipe<?> raw : getRecipesOfType(level, typeId)) {
            if (!(raw instanceof ChemicalChemicalToChemicalRecipe recipe)) {
                continue;
            }
            // Try (tank0=left, tank1=right) and (tank1=left, tank0=right)
            int leftIdx = -1;
            int rightIdx = -1;
            if (recipe.test(c0, c1)) {
                leftIdx = 0;
                rightIdx = 1;
            } else if (recipe.test(c1, c0)) {
                leftIdx = 1;
                rightIdx = 0;
            }
            if (leftIdx < 0) {
                continue;
            }
            ChemicalStack leftStack = chem.getInputChemical(leftIdx);
            ChemicalStack rightStack = chem.getInputChemical(rightIdx);
            ChemicalStack reqLeft = recipe.getLeftInput().getMatchingInstance(leftStack);
            ChemicalStack reqRight = recipe.getRightInput().getMatchingInstance(rightStack);
            if (reqLeft.isEmpty() || reqRight.isEmpty()) {
                continue;
            }
            ChemicalStack singleOut = recipe.getOutput(reqLeft, reqRight);
            if (singleOut.isEmpty()) {
                continue;
            }
            long reqL = Math.max(1L, reqLeft.getAmount());
            long reqR = Math.max(1L, reqRight.getAmount());
            int unitScale = (int) Math.max(1L, 1000L / Math.max(reqL, reqR));
            int maxOps = (int) Math.min((long) maxParallel * unitScale,
                    Math.min(leftStack.getAmount() / reqL, rightStack.getAmount() / reqR));
            int fitOps = maxOps;
            while (fitOps > 0) {
                ChemicalStack scaledOut = singleOut.copyWithAmount(singleOut.getAmount() * fitOps);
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
                        chem.fillOutputChemical(singleOut.copyWithAmount(singleOut.getAmount() * fOps));
                    }));
                }
                fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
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
            for (Recipe<?> raw : getRecipesOfType(level, SEPARATING_ID)) {
                if (!(raw instanceof ElectrolysisRecipe recipe) || !recipe.test(inFluid)) {
                    continue;
                }
                FluidStack reqFluid = recipe.getInput().getMatchingInstance(inFluid);
                if (reqFluid.isEmpty()) {
                    continue;
                }
                ElectrolysisRecipe.ElectrolysisRecipeOutput out = recipe.getOutput(reqFluid);
                ChemicalStack leftOut = out.left();
                ChemicalStack rightOut = out.right();
                if (leftOut.isEmpty() && rightOut.isEmpty()) {
                    continue;
                }
                int reqAmt = Math.max(1, reqFluid.getAmount());
                int unitScale = Math.max(1, 1000 / reqAmt);
                int maxOps = Math.min(maxParallel * unitScale, inFluid.getAmount() / reqAmt);
                int fitOps = maxOps;
                while (fitOps > 0) {
                    ChemicalStack scaledL = leftOut.isEmpty() ? ChemicalStack.EMPTY : leftOut.copyWithAmount(leftOut.getAmount() * fitOps);
                    ChemicalStack scaledR = rightOut.isEmpty() ? ChemicalStack.EMPTY : rightOut.copyWithAmount(rightOut.getAmount() * fitOps);
                    if (chem.canFitOutputChemicals(scaledL, scaledR)) {
                        final int fOps = fitOps;
                        final int fDrain = reqAmt * fOps;
                        int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, logicalBatch, () -> {
                            ft.drain(fDrain, IFluidHandler.FluidAction.EXECUTE);
                            ChemicalStack lDeliver = leftOut.isEmpty() ? ChemicalStack.EMPTY : leftOut.copyWithAmount(leftOut.getAmount() * fOps);
                            ChemicalStack rDeliver = rightOut.isEmpty() ? ChemicalStack.EMPTY : rightOut.copyWithAmount(rightOut.getAmount() * fOps);
                            chem.fillOutputChemicals(lDeliver, rDeliver);
                        }));
                    }
                    fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                }
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        List<Recipe<?>> result = new java.util.ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }
}
