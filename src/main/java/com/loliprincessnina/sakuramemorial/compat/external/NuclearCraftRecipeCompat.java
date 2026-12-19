package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection NuclearCraft (nuclearcraft) recipe adapter (zero compile-time dependency).
 * Supports single-block UniversalProcessorRecipe machines as well as multiblock Fission Reactor,
 * Fusion Reactor, Turbine, and Heat Exchanger recipes.
 */
public final class NuclearCraftRecipeCompat {

    public static final String MOD_ID = "nuclearcraft";

    private NuclearCraftRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Universal Processor (Item / Single-Fluid) ====================

    public static Optional<MachineDynamicMatch> matchProcessor(
            Level level,
            String recipeTypeId,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidTank1,
            @Nullable FluidTank fluidTank2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> itemInputs = extractSizedIngredients(invokeNoArg(recipe, "getItemInputs"));
                List<SizedFluidIngredient> fluidInputs = extractSizedFluidIngredients(invokeNoArg(recipe, "getFluidInputs"));
                List<ItemStack> itemOutputs = extractProcessorItemOutputs(recipe);
                List<FluidStack> fluidOutputs = extractProcessorFluidOutputs(recipe);
                if (itemInputs.isEmpty() && fluidInputs.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty()) {
                    continue;
                }
                if (fluidInputs.size() > 1 || fluidOutputs.size() > 1) {
                    continue;
                }
                FluidStack outFluid = fluidOutputs.isEmpty() ? FluidStack.EMPTY : fluidOutputs.get(0);
                if (!matchesWhitelist(itemOutputs, outFluid)) {
                    continue;
                }

                int[] consumed = null;
                int itemMaxBatch = maxParallel;
                if (!itemInputs.isEmpty()) {
                    List<Ingredient> ings = new ArrayList<>(itemInputs.size());
                    List<Integer> cnts = new ArrayList<>(itemInputs.size());
                    for (SizedIngredient si : itemInputs) {
                        ings.add(si.ingredient());
                        cnts.add(Math.max(1, si.count()));
                    }
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                    if (consumed == null) {
                        continue;
                    }
                    itemMaxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                }

                FluidTank matchedTank = null;
                int fluidNeed = 0;
                int fluidMaxBatch = maxParallel;
                if (!fluidInputs.isEmpty()) {
                    SizedFluidIngredient sfi = fluidInputs.get(0);
                    fluidNeed = Math.max(1, sfi.amount());
                    matchedTank = findMatchingTank(sfi, fluidTank1, fluidTank2);
                    if (matchedTank == null) {
                        continue;
                    }
                    fluidMaxBatch = matchedTank.getFluidAmount() / fluidNeed;
                }

                int maxBatch = Math.min(itemMaxBatch, fluidMaxBatch);
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                if (maxBatch <= 0) {
                    continue;
                }

                int processTime = Math.max(10, extractInt(invokeNoArg(recipe, "getProcessTime"), 40));
                int energyPerTick = Math.max(20, extractInt(invokeNoArg(recipe, "getEnergyPerTick"), 50));
                double totalEnergy = Math.max(800.0, (double) energyPerTick * processTime * 0.25);

                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = MachineDynamicMatch.scaleOutputs(itemOutputs, b);
                    Optional<FluidStack> scaledFluid = outFluid.isEmpty()
                            ? Optional.empty()
                            : Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final FluidTank finalTank = matchedTank;
                        final int finalFluidNeed = fluidNeed;
                        final List<ItemStack> outItemsCopy = copyList(itemOutputs);
                        final FluidStack outFluidCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(totalEnergy, Math.min(200, processTime), finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (finalTank != null && finalFluidNeed > 0) {
                                finalTank.drain(finalFluidNeed * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            }
                            sink.deliver(
                                    MachineDynamicMatch.scaleOutputs(outItemsCopy, finalBatch),
                                    outFluidCopy.isEmpty()
                                            ? Optional.empty()
                                            : Optional.of(outFluidCopy.copyWithAmount(outFluidCopy.getAmount() * finalBatch))
                            );
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Fission Reactor (1 fuel item -> 1 depleted fuel item) ====================

    public static Optional<MachineDynamicMatch> matchFissionReactor(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "nuclearcraft:fission_reactor")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = extractIngredient(invokeNoArg(recipe, "input"));
                ItemStack out = extractItemOutput(invokeNoArg(recipe, "output"));
                if (input == null || input.isEmpty() || out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(out), FluidStack.EMPTY)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int time = Math.min(200, Math.max(20, extractInt(invokeNoArg(recipe, "processTime"), 100) / 10));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, time, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Turbine (Steam Turbine: 1 fluid -> 1 fluid) ====================

    private static List<RecipeHolder<?>> collectTurbineHolders(Level level) {
        List<RecipeHolder<?>> out = new ArrayList<>();
        java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
        for (String typeId : List.of("nuclearcraft:steam_turbine", "nuclearcraft:turbine")) {
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId)) {
                if (seen.add(holder.id())) {
                    out.add(holder);
                }
            }
        }
        return out;
    }

    @Nullable
    private static SizedFluidIngredient extractTurbineInputFluid(Recipe<?> recipe) {
        SizedFluidIngredient inFluid = extractSizedFluidIngredient(invokeNoArg(recipe, "inputFluid"));
        if (inFluid != null) {
            return inFluid;
        }
        List<SizedFluidIngredient> flIns = extractSizedFluidIngredients(invokeNoArg(recipe, "getFluidInputs"));
        return flIns.isEmpty() ? null : flIns.getFirst();
    }

    private static FluidStack extractTurbineOutputFluid(Recipe<?> recipe) {
        FluidStack outFluid = extractFluidOutput(invokeNoArg(recipe, "outputFluid"));
        if (!outFluid.isEmpty()) {
            return outFluid;
        }
        List<FluidStack> flOuts = extractProcessorFluidOutputs(recipe);
        return flOuts.isEmpty() ? FluidStack.EMPTY : flOuts.getFirst();
    }

    public static Optional<MachineDynamicMatch> matchTurbine(
            Level level,
            @Nullable FluidTank fluidTank1,
            @Nullable FluidTank fluidTank2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : collectTurbineHolders(level)) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient inFluid = extractTurbineInputFluid(recipe);
                FluidStack outFluid = extractTurbineOutputFluid(recipe);
                if (inFluid == null || outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(), outFluid)) {
                    continue;
                }
                FluidTank tank = findMatchingTank(inFluid, fluidTank1, fluidTank2);
                if (tank == null) {
                    continue;
                }
                int need = Math.max(1, inFluid.amount());
                int maxBatch = Math.min(maxParallel, Math.min(tank.getFluidAmount() / need, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount())));
                int time = Math.min(200, Math.max(10, extractInt(invokeNoArg(recipe, "getProcessTime"), 20)));
                for (int b = maxBatch; b >= 1; b--) {
                    Optional<FluidStack> scaled = Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled)) {
                        final int finalBatch = b;
                        final FluidStack outCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(400.0, time, finalBatch, () -> {
                            tank.drain(need * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(List.of(), Optional.of(outCopy.copyWithAmount(outCopy.getAmount() * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Multi-fluid Processor / Fusion / Heat Exchanger ====================

    public static Optional<MachineDynamicMatch> matchDreamweaverRecipe(
            Level level,
            String recipeTypeId,
            ItemStackHandler inputItems,
            @Nullable DistinctGenericKeyInv keyInputInv,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> itemInputs;
                List<SizedFluidIngredient> fluidInputs;
                List<ItemStack> itemOutputs;
                List<FluidStack> fluidOutputs;

                if ("nuclearcraft:fusion_reactor".equals(recipeTypeId)) {
                    itemInputs = List.of();
                    fluidInputs = new ArrayList<>();
                    SizedFluidIngredient a = extractSizedFluidIngredient(invokeNoArg(recipe, "inputA"));
                    SizedFluidIngredient b = extractSizedFluidIngredient(invokeNoArg(recipe, "inputB"));
                    if (a != null) fluidInputs.add(a);
                    if (b != null) fluidInputs.add(b);
                    itemOutputs = List.of();
                    fluidOutputs = extractFluidOutputList(invokeNoArg(recipe, "outputs"));
                } else if ("nuclearcraft:heat_exchanger".equals(recipeTypeId)) {
                    itemInputs = List.of();
                    fluidInputs = new ArrayList<>();
                    SizedFluidIngredient inF = extractSizedFluidIngredient(invokeNoArg(recipe, "inputFluid"));
                    if (inF != null) fluidInputs.add(inF);
                    itemOutputs = List.of();
                    fluidOutputs = new ArrayList<>();
                    FluidStack outF = extractFluidOutput(invokeNoArg(recipe, "outputFluid"));
                    if (!outF.isEmpty()) fluidOutputs.add(outF);
                } else {
                    itemInputs = extractSizedIngredients(invokeNoArg(recipe, "getItemInputs"));
                    fluidInputs = extractSizedFluidIngredients(invokeNoArg(recipe, "getFluidInputs"));
                    itemOutputs = extractProcessorItemOutputs(recipe);
                    fluidOutputs = extractProcessorFluidOutputs(recipe);
                }

                if (itemInputs.isEmpty() && fluidInputs.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelistMulti(itemOutputs, fluidOutputs)) {
                    continue;
                }

                int[] consumedItems = null;
                int itemMaxBatch = maxParallel;
                if (!itemInputs.isEmpty()) {
                    List<Ingredient> ings = new ArrayList<>(itemInputs.size());
                    List<Integer> cnts = new ArrayList<>(itemInputs.size());
                    for (SizedIngredient si : itemInputs) {
                        ings.add(si.ingredient());
                        cnts.add(Math.max(1, si.count()));
                    }
                    consumedItems = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                    if (consumedItems == null) {
                        continue;
                    }
                    itemMaxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumedItems, maxParallel);
                }

                List<int[]> matchedFluidSlots = new ArrayList<>(); // [slot, amount]
                List<AEFluidKey> matchedFluidKeys = new ArrayList<>();
                int fluidMaxBatch = maxParallel;
                boolean fluidOk = true;
                if (!fluidInputs.isEmpty()) {
                    if (keyInputInv == null) {
                        continue;
                    }
                    long[] reserved = new long[keyInputInv.size()];
                    for (SizedFluidIngredient sfi : fluidInputs) {
                        int need = Math.max(1, sfi.amount());
                        int foundSlot = -1;
                        AEFluidKey foundKey = null;
                        for (int s = 0; s < keyInputInv.size(); s++) {
                            AEKey k = keyInputInv.getKey(s);
                            long avail = keyInputInv.getAmount(s) - reserved[s];
                            if (k instanceof AEFluidKey fk && avail >= need && sfi.test(fk.toStack(need))) {
                                foundSlot = s;
                                foundKey = fk;
                                break;
                            }
                        }
                        if (foundSlot < 0) {
                            fluidOk = false;
                            break;
                        }
                        reserved[foundSlot] += need;
                        matchedFluidSlots.add(new int[]{foundSlot, need});
                        matchedFluidKeys.add(foundKey);
                    }
                    if (!fluidOk) {
                        continue;
                    }
                    for (int s = 0; s < keyInputInv.size(); s++) {
                        if (reserved[s] > 0) {
                            fluidMaxBatch = Math.min(fluidMaxBatch, (int) Math.min(Integer.MAX_VALUE, keyInputInv.getAmount(s) / reserved[s]));
                        }
                    }
                }

                int maxBatch = Math.min(itemMaxBatch, fluidMaxBatch);
                for (FluidStack f : fluidOutputs) {
                    if (!f.isEmpty()) {
                        maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, f.getAmount()));
                    }
                }
                if (maxBatch <= 0) {
                    continue;
                }

                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = MachineDynamicMatch.scaleOutputs(itemOutputs, b);
                    List<FluidStack> scaledFluids = new ArrayList<>(fluidOutputs.size());
                    for (FluidStack f : fluidOutputs) {
                        if (!f.isEmpty()) {
                            scaledFluids.add(f.copyWithAmount(f.getAmount() * b));
                        }
                    }
                    if (sink.canFit(scaledItems, scaledFluids, List.of())) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumedItems;
                        final List<ItemStack> outItemsCopy = copyList(itemOutputs);
                        final List<FluidStack> outFluidsCopy = copyFluidList(fluidOutputs);
                        return Optional.of(new MachineDynamicMatch(3200.0, 40, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (keyInputInv != null) {
                                for (int i = 0; i < matchedFluidSlots.size(); i++) {
                                    int[] pair = matchedFluidSlots.get(i);
                                    keyInputInv.extract(pair[0], matchedFluidKeys.get(i), (long) pair[1] * finalBatch, Actionable.MODULATE);
                                }
                            }
                            List<FluidStack> deliveredFluids = new ArrayList<>(outFluidsCopy.size());
                            for (FluidStack f : outFluidsCopy) {
                                if (!f.isEmpty()) {
                                    deliveredFluids.add(f.copyWithAmount(f.getAmount() * finalBatch));
                                }
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outItemsCopy, finalBatch), deliveredFluids, List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> all = new ArrayList<>();
        // Disintegrator
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:manufactory", ModuleRecipeGroups.NC_MANUFACTORY, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:isotope_separator", ModuleRecipeGroups.NC_ISOTOPE_SEPARATOR, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:decay_hastener", ModuleRecipeGroups.NC_DECAY_HASTENER, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:rock_crusher", ModuleRecipeGroups.NC_ROCK_CRUSHER, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:fuel_reprocessor", ModuleRecipeGroups.NC_FUEL_REPROCESSOR, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:extractor", ModuleRecipeGroups.NC_EXTRACTOR, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING));
        // Polymerizer
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:alloy_smelter", ModuleRecipeGroups.NC_ALLOY_SMELTER, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:assembler", ModuleRecipeGroups.NC_ASSEMBLER, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:pressurizer", ModuleRecipeGroups.NC_PRESSURIZER, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE));
        // Phasor
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:melter", ModuleRecipeGroups.NC_MELTER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:ingot_former", ModuleRecipeGroups.NC_INGOT_FORMER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:fluid_infuser", ModuleRecipeGroups.NC_FLUID_INFUSER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:crystallizer", ModuleRecipeGroups.NC_CRYSTALLIZER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:fluid_enricher", ModuleRecipeGroups.NC_FLUID_ENRICHER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:supercooler", ModuleRecipeGroups.NC_SUPERCOOLER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:irradiator", ModuleRecipeGroups.NC_IRRADIATOR, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:subatomic_liquifier", ModuleRecipeGroups.NC_SUBATOMIC_LIQUIFIER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:gas_scrubber", ModuleRecipeGroups.NC_GAS_SCRUBBER, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:fission_reactor", ModuleRecipeGroups.NC_FISSION_REACTOR, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:steam_turbine", ModuleRecipeGroups.NC_TURBINE, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:turbine", ModuleRecipeGroups.NC_TURBINE, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        // Dreamweaver
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:chemical_reactor", ModuleRecipeGroups.NC_CHEMICAL_REACTOR, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:centrifuge", ModuleRecipeGroups.NC_CENTRIFUGE, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:electrolyzer", ModuleRecipeGroups.NC_ELECTROLYZER, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:leacher", ModuleRecipeGroups.NC_LEACHER, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:fusion_reactor", ModuleRecipeGroups.NC_FUSION_REACTOR, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        all.addAll(collectJeiRecipesForType(level, "nuclearcraft:heat_exchanger", ModuleRecipeGroups.NC_HEAT_EXCHANGER, SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING));
        return all;
    }

    public static List<SakuraJeiRecipe> collectJeiRecipesForType(
            Level level,
            String recipeTypeId,
            ResourceLocation group,
            SakuraMachineType machine,
            SakuraMachineMode mode
    ) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> itemInputs = List.of();
                List<SizedFluidIngredient> fluidInputs = List.of();
                List<ItemStack> itemOutputs = List.of();
                List<FluidStack> fluidOutputs = List.of();

                if ("nuclearcraft:fission_reactor".equals(recipeTypeId)) {
                    Ingredient in = extractIngredient(invokeNoArg(recipe, "input"));
                    ItemStack out = extractItemOutput(invokeNoArg(recipe, "output"));
                    if (in == null || in.isEmpty() || out.isEmpty()) continue;
                    itemInputs = List.of(new SizedIngredient(in, 1));
                    itemOutputs = List.of(out);
                } else if ("nuclearcraft:fusion_reactor".equals(recipeTypeId)) {
                    List<SizedFluidIngredient> fl = new ArrayList<>();
                    SizedFluidIngredient a = extractSizedFluidIngredient(invokeNoArg(recipe, "inputA"));
                    SizedFluidIngredient b = extractSizedFluidIngredient(invokeNoArg(recipe, "inputB"));
                    if (a != null) fl.add(a);
                    if (b != null) fl.add(b);
                    fluidInputs = fl;
                    fluidOutputs = extractFluidOutputList(invokeNoArg(recipe, "outputs"));
                } else if ("nuclearcraft:steam_turbine".equals(recipeTypeId) || "nuclearcraft:turbine".equals(recipeTypeId)) {
                    SizedFluidIngredient inF = extractTurbineInputFluid(recipe);
                    FluidStack outF = extractTurbineOutputFluid(recipe);
                    if (inF == null || outF.isEmpty()) continue;
                    fluidInputs = List.of(inF);
                    fluidOutputs = List.of(outF);
                } else if ("nuclearcraft:heat_exchanger".equals(recipeTypeId)) {
                    SizedFluidIngredient inF = extractSizedFluidIngredient(invokeNoArg(recipe, "inputFluid"));
                    FluidStack outF = extractFluidOutput(invokeNoArg(recipe, "outputFluid"));
                    if (inF == null || outF.isEmpty()) continue;
                    fluidInputs = List.of(inF);
                    fluidOutputs = List.of(outF);
                } else {
                    itemInputs = extractSizedIngredients(invokeNoArg(recipe, "getItemInputs"));
                    fluidInputs = extractSizedFluidIngredients(invokeNoArg(recipe, "getFluidInputs"));
                    itemOutputs = extractProcessorItemOutputs(recipe);
                    fluidOutputs = extractProcessorFluidOutputs(recipe);
                }

                if ((itemInputs.isEmpty() && fluidInputs.isEmpty()) || (itemOutputs.isEmpty() && fluidOutputs.isEmpty())) {
                    continue;
                }
                Optional<SizedFluidIngredient> inFluidOpt = fluidInputs.isEmpty() ? Optional.empty() : Optional.of(fluidInputs.get(0));
                Optional<FluidStack> outFluidOpt = fluidOutputs.isEmpty() ? Optional.empty() : Optional.of(fluidOutputs.get(0));
                SakuraJeiRecipe jei = new SakuraJeiRecipe(
                        machine,
                        mode,
                        fn,
                        Optional.empty(),
                        itemInputs,
                        inFluidOpt,
                        itemOutputs,
                        outFluidOpt,
                        1600.0,
                        40,
                        null,
                        null
                ).withRecipeId(holder.id());
                results.add(jei);
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Reflection Helpers ====================

    private static List<ItemStack> extractProcessorItemOutputs(Recipe<?> recipe) {
        List<ItemStack> list = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getItemOutputs");
        if (raw instanceof List<?> outputs) {
            for (int i = 0; i < outputs.size(); i++) {
                ItemStack stack = extractItemOutput(outputs.get(i));
                if (!stack.isEmpty()) {
                    list.add(stack);
                }
            }
        }
        return list;
    }

    private static List<FluidStack> extractProcessorFluidOutputs(Recipe<?> recipe) {
        List<FluidStack> list = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getFluidOutputs");
        if (raw instanceof List<?> outputs) {
            for (int i = 0; i < outputs.size(); i++) {
                FluidStack fs = extractFluidOutput(outputs.get(i));
                if (!fs.isEmpty()) {
                    list.add(fs);
                }
            }
        }
        return list;
    }

    private static ItemStack extractItemOutput(@Nullable Object obj) {
        if (obj == null) return ItemStack.EMPTY;
        if (obj instanceof ItemStack is) return is.copy();
        for (String m : List.of("getStack", "getItemStack", "stack", "resolve", "getFirst")) {
            Object res = invokeNoArg(obj, m);
            if (res instanceof ItemStack is && !is.isEmpty()) {
                return is.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static FluidStack extractFluidOutput(@Nullable Object obj) {
        if (obj == null) return FluidStack.EMPTY;
        if (obj instanceof FluidStack fs) return fs.copy();
        for (String m : List.of("getStack", "getFluidStack", "stack", "resolve", "getFirst")) {
            Object res = invokeNoArg(obj, m);
            if (res instanceof FluidStack fs && !fs.isEmpty()) {
                return fs.copy();
            }
        }
        return FluidStack.EMPTY;
    }

    private static List<FluidStack> extractFluidOutputList(@Nullable Object raw) {
        List<FluidStack> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                FluidStack fs = extractFluidOutput(o);
                if (!fs.isEmpty()) out.add(fs);
            }
        }
        return out;
    }

    private static List<SizedIngredient> extractSizedIngredients(@Nullable Object raw) {
        List<SizedIngredient> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof SizedIngredient si && !si.ingredient().isEmpty()) {
                    out.add(si);
                } else if (o instanceof Ingredient ing && !ing.isEmpty()) {
                    out.add(new SizedIngredient(ing, 1));
                }
            }
        }
        return out;
    }

    private static List<SizedFluidIngredient> extractSizedFluidIngredients(@Nullable Object raw) {
        List<SizedFluidIngredient> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                SizedFluidIngredient sfi = extractSizedFluidIngredient(o);
                if (sfi != null) out.add(sfi);
            }
        }
        return out;
    }

    @Nullable
    private static SizedFluidIngredient extractSizedFluidIngredient(@Nullable Object o) {
        if (o instanceof SizedFluidIngredient sfi) {
            return sfi;
        }
        if (o instanceof FluidStack fs && !fs.isEmpty()) {
            return SizedFluidIngredient.of(fs);
        }
        return null;
    }

    @Nullable
    private static Ingredient extractIngredient(@Nullable Object o) {
        if (o instanceof Ingredient ing) return ing;
        if (o instanceof SizedIngredient si) return si.ingredient();
        return null;
    }

    @Nullable
    private static FluidTank findMatchingTank(SizedFluidIngredient sfi, @Nullable FluidTank t1, @Nullable FluidTank t2) {
        int need = Math.max(1, sfi.amount());
        if (t1 != null && t1.getFluidAmount() >= need && sfi.test(t1.getFluid())) {
            return t1;
        }
        if (t2 != null && t2.getFluidAmount() >= need && sfi.test(t2.getFluid())) {
            return t2;
        }
        return null;
    }

    private static boolean matchesWhitelist(List<ItemStack> items, FluidStack fluid) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) return true;
        for (ItemStack s : items) {
            if (!s.isEmpty() && GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) return true;
        }
        return false;
    }

    private static boolean matchesWhitelistMulti(List<ItemStack> items, List<FluidStack> fluids) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) return true;
        for (ItemStack s : items) {
            if (!s.isEmpty() && GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) return true;
        }
        return false;
    }

    private static int extractInt(@Nullable Object o, int fallback) {
        return o instanceof Number n ? n.intValue() : fallback;
    }

    private static List<ItemStack> copyList(List<ItemStack> list) {
        List<ItemStack> res = new ArrayList<>(list.size());
        for (ItemStack s : list) res.add(s.copy());
        return res;
    }

    private static List<FluidStack> copyFluidList(List<FluidStack> list) {
        List<FluidStack> res = new ArrayList<>(list.size());
        for (FluidStack f : list) res.add(f.copy());
        return res;
    }

    @Nullable
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
