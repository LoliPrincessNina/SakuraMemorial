package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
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
        if (!(chemicalHandler instanceof PhasorChemicalCompat chem) || !PhasorChemicalCompat.MekReflect.AVAILABLE) {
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
                int maxTotalOps = inFluid.getAmount() / reqAmt;
                int maxScaledBatch = Math.min(maxParallel * unitScale, maxTotalOps);
                if (maxScaledBatch <= 0) {
                    continue;
                }
                long singleOutAmt = PhasorChemicalCompat.getAmount(singleOut);
                long availSpace = chem.getTankCapacity(IPhasorChemicalHandler.OUTPUT_TANK)
                        - chem.getChemicalAmount(IPhasorChemicalHandler.OUTPUT_TANK);
                int fitOps = (int) Math.min(maxScaledBatch, availSpace / Math.max(1L, singleOutAmt));
                if (fitOps <= 0) {
                    continue;
                }
                Object scaledOut = PhasorChemicalCompat.copyWithAmount(singleOut, singleOutAmt * fitOps);
                if (chem.canFitOutputChemical(scaledOut)) {
                    final int drainAmt = reqAmt * fitOps;
                    final long outAmt = singleOutAmt * fitOps;
                    int logicalBatch = Math.max(1, (int) Math.ceil(fitOps / (double) unitScale));
                    return Optional.of(new MachineDynamicMatch(
                            800.0,
                            40,
                            logicalBatch,
                            () -> {
                                inputFluidTank.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                chem.fillOutputChemical(PhasorChemicalCompat.copyWithAmount(singleOut, outAmt));
                            }
                    ));
                }
            } catch (Throwable ignored) {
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
        Object inChem = chem.getInputChemical();
        if (PhasorChemicalCompat.isEmpty(inChem)) {
            return Optional.empty();
        }
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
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
                if (!(outObj instanceof FluidStack singleOut) || singleOut.isEmpty()) {
                    continue;
                }
                long reqAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                int unitScale = (int) Math.max(1L, 1000L / reqAmt);
                int maxTotalOps = (int) Math.min(Integer.MAX_VALUE, PhasorChemicalCompat.getAmount(inChem) / reqAmt);
                int maxScaledBatch = Math.min(maxParallel * unitScale, maxTotalOps);
                if (maxScaledBatch <= 0) {
                    continue;
                }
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
            } catch (Throwable ignored) {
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
        return matchItemToChemical(level, OXIDIZING_TYPE_ID, inputItems, chem, maxParallel, 1200.0, 60);
    }

    // Gas -> Solid (Crystallizing Chemical -> Item)
    private static Optional<MachineDynamicMatch> matchDeposition(
            Level level,
            PhasorChemicalCompat chem,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Object inChem = chem.getInputChemical();
        if (PhasorChemicalCompat.isEmpty(inChem)) {
            return Optional.empty();
        }
        Class<?> chemCls = PhasorChemicalCompat.MekReflect.CHEM_STACK_CLASS;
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
                if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty()) {
                    continue;
                }
                long reqAmt = Math.max(1L, PhasorChemicalCompat.getAmount(reqChem));
                int maxBatch = (int) Math.min(maxParallel, PhasorChemicalCompat.getAmount(inChem) / reqAmt);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final long drainAmt = reqAmt * finalBatch;
                        final ItemStack outCopy = singleOut.copy();
                        return Optional.of(new MachineDynamicMatch(
                                1600.0,
                                80,
                                finalBatch,
                                () -> {
                                    chem.drainInputChemical(drainAmt, true);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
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
            double singleEnergy = 1000.0;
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
                    if (!(outObj instanceof ItemStack out) || out.isEmpty()) {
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
                    if (!assembled.isEmpty()) {
                        reqCount = 1;
                        singleOut = assembled.copy();
                        cookTime = Math.max(1, vanillaRecipe.getCookingTime());
                        singleEnergy = cookTime * 10.0;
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
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, CRUSHING_TYPE_ID)) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, stack))) {
                        continue;
                    }
                    ItemStack reqStack = getMatchingItem(invoke0(recipe, "getInput"), stack);
                    if (reqStack.isEmpty()) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", ItemStack.class, reqStack);
                    if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty()) {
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
                            return Optional.of(new MachineDynamicMatch(
                                    1000.0,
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
                        if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty()) {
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
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: 18 Mekanism Machine Modules ====================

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
        if (!(chemicalHandler instanceof PhasorChemicalCompat chem) || !PhasorChemicalCompat.MekReflect.AVAILABLE) {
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
        if (fnItem == ModItems.HEAVY_WATER_MODULE.get()) {
            return matchHeavyWater(fluidIn1, maxParallel, sink);
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchHeavyWater(
            FluidTank fluidIn1, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (fluidIn1 == null || fluidIn1.isEmpty()) {
            return Optional.empty();
        }
        FluidStack in = fluidIn1.getFluid();
        if (in.getFluid() != net.minecraft.world.level.material.Fluids.WATER || in.getAmount() < 1000) {
            return Optional.empty();
        }
        net.minecraft.world.level.material.Fluid heavyWater =
                net.minecraft.core.registries.BuiltInRegistries.FLUID.get(ResourceLocation.parse("mekanism:heavy_water"));
        if (heavyWater == net.minecraft.world.level.material.Fluids.EMPTY) {
            return Optional.empty();
        }
        int maxBatch = Math.min(maxParallel, in.getAmount() / 1000);
        for (int b = maxBatch; b >= 1; b--) {
            FluidStack out = new FluidStack(heavyWater, 1000 * b);
            if (sink.canFit(List.of(), Optional.of(out))) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        1000.0,
                        20,
                        finalBatch,
                        () -> {
                            fluidIn1.drain(1000 * finalBatch, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(List.of(), Optional.of(new FluidStack(heavyWater, 1000 * finalBatch)));
                        }
                ));
            }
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
                    if (!(outObj instanceof FluidStack singleOut) || singleOut.isEmpty()) {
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
            final long poloniumPerAntimatter = 1000L;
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
                        return Optional.of(new MachineDynamicMatch(40000.0, 100, finalBatch, () -> {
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
                            return Optional.of(new MachineDynamicMatch(1000.0, 60, finalBatch, () -> {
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
                        if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty()) {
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
                                return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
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
                                return Optional.of(new MachineDynamicMatch(1600.0, 60, finalBatch, () -> {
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
                                return Optional.of(new MachineDynamicMatch(1200.0, 40, logicalBatch, () -> {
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
                            double energyReq = invoke0(recipe, "getEnergyRequired") instanceof Number n ? n.doubleValue() : 1200.0;
                            int duration = invoke0(recipe, "getDuration") instanceof Number n ? n.intValue() : 60;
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
                                            Math.max(1200.0, energyReq),
                                            Math.max(20, duration),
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
        List<Recipe<?>> recipes = getRecipesOfType(level, NUTRITIONAL_LIQUIFYING_ID);
        if (recipes.isEmpty()) {
            recipes = getRecipesOfType(level, NUTRITIONAL_LIQUIFIER_ID);
        }
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : recipes) {
                try {
                    if (!Boolean.TRUE.equals(invoke1(recipe, "test", ItemStack.class, st))) {
                        continue;
                    }
                    ItemStack reqItem = getMatchingItem(invoke0(recipe, "getInput"), st);
                    if (reqItem.isEmpty()) {
                        continue;
                    }
                    Object outObj = invoke1(recipe, "getOutput", ItemStack.class, reqItem);
                    if (!(outObj instanceof FluidStack singleOut) || singleOut.isEmpty()) {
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
                } catch (Throwable ignored) {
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
                            return Optional.of(new MachineDynamicMatch(1200.0, 40, logicalBatch, () -> {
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

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }
}
