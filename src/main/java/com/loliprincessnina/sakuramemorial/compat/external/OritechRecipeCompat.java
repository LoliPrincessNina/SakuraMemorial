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
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Oritech recipe adapter (zero compile-time dependency).
 * Adapts 11 Oritech machine recipe types:
 * - Disintegrator: oritech:pulverizer, oritech:grinder, oritech:centrifuge
 * - Polymerizer: oritech:assembler, oritech:foundry, oritech:atomic_forge, oritech:particle_collision
 * - Refluentor: oritech:laser
 * - Phasor: oritech:cooler, oritech:centrifuge_fluid
 * - Dreamweaver (multi-fluid outputs): oritech:refinery
 */
public final class OritechRecipeCompat {

    public static final String MOD_ID = "oritech";
    private static final double RF_PER_AE = 2.0;

    private OritechRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Live Oritech Config Energy Reading (RF -> AE, 1 AE = 2 RF) ====================

    private static long readProcessingMachineRfPerTick(String machineFieldName, long defaultRfPerTick) {
        try {
            Class<?> cfgCls = Class.forName("rearth.oritech.init.OritechConfig");
            Object pm = cfgCls.getField("processingMachines").get(null);
            Object data = pm.getClass().getField(machineFieldName).get(pm);
            Object eptVal = data.getClass().getField("energyPerTick").get(data);
            Object raw = eptVal.getClass().getMethod("get").invoke(eptVal);
            if (raw instanceof Number n && n.longValue() > 0L) {
                return n.longValue();
            }
        } catch (Throwable ignored) {
        }
        return defaultRfPerTick;
    }

    private static long readLaserArmInt(String fieldName, long defaultVal) {
        try {
            Class<?> cfgCls = Class.forName("rearth.oritech.init.OritechConfig");
            Object laserCfg = cfgCls.getField("laserArmConfig").get(null);
            Object valObj = laserCfg.getClass().getField(fieldName).get(laserCfg);
            Object raw = valObj.getClass().getMethod("get").invoke(valObj);
            if (raw instanceof Number n && n.longValue() > 0L) {
                return n.longValue();
            }
        } catch (Throwable ignored) {
        }
        return defaultVal;
    }

    private static long readTopLevelLong(String fieldName, long defaultVal) {
        try {
            Class<?> cfgCls = Class.forName("rearth.oritech.init.OritechConfig");
            Object valObj = cfgCls.getField(fieldName).get(null);
            Object raw = valObj.getClass().getMethod("get").invoke(valObj);
            if (raw instanceof Number n && n.longValue() > 0L) {
                return n.longValue();
            }
        } catch (Throwable ignored) {
        }
        return defaultVal;
    }

    /**
     * Computes authentic total AE cost for an Oritech recipe from live {@code OritechConfig} values
     * and the recipe's unclamped {@code getTime()} parameter (1 AE = 2 RF).
     * Heavy endgame machines (Particle Accelerator &amp; Atomic Forge) enforce authentic high energy costs.
     */
    public static double computeOritechEnergyAe(String recipeTypeId, Recipe<?> recipe, double fallbackAe) {
        int rawTime = extractTime(recipe, 0);
        switch (recipeTypeId) {
            case "oritech:particle_collision" -> {
                // In Oritech Particle Accelerator, recipe.getTime() is required collision velocity v (500..15,000).
                // Accelerating a particle from 0 to v costs sum_{k=1..v}(k * accelerationRFCost) = v*(v+1)/2 * cost RF.
                long accelRfCost = readTopLevelLong("accelerationRFCost", 10L);
                if (rawTime <= 0) {
                    return 5_000_000.0; // High endgame fallback if collision speed is absent
                }
                double v = rawTime;
                double totalRf = (v * (v + 1.0) * 0.5) * accelRfCost;
                return Math.max(500_000.0, totalRf / RF_PER_AE);
            }
            case "oritech:atomic_forge" -> {
                // Atomic Forge requires massive Enderic Laser bursts (atomicForgeData.energyPerTick default 1,024 RF).
                // Recipe time acts as laser cycle scale (5..240); enforce high endgame energy floor.
                long rfBase = readProcessingMachineRfPerTick("atomicForgeData", 1024L);
                if (rawTime <= 0) {
                    return 500_000.0;
                }
                double totalRf = (double) rfBase * Math.max(20, rawTime) * 20.0;
                return Math.max(50_000.0, totalRf / RF_PER_AE);
            }
            case "oritech:laser" -> {
                long rfPerTick = readLaserArmInt("energyPerTick", 128L);
                long breakBase = readLaserArmInt("blockBreakEnergyBase", 1024L);
                int cycles = Math.max(1, rawTime);
                double totalRf = (breakBase + rfPerTick * 20.0) * cycles;
                return Math.max(4_000.0, totalRf / RF_PER_AE);
            }
            case "oritech:pulverizer" -> {
                long rf = readProcessingMachineRfPerTick("pulverizerData", 32L);
                return Math.max(1_000.0, (rf * (double) Math.max(60, rawTime)) / RF_PER_AE);
            }
            case "oritech:cooler" -> {
                long rf = readProcessingMachineRfPerTick("coolerData", 32L);
                return Math.max(1_000.0, (rf * (double) Math.max(60, rawTime)) / RF_PER_AE);
            }
            case "oritech:centrifuge", "oritech:centrifuge_fluid" -> {
                long rf = readProcessingMachineRfPerTick("centrifugeData", 64L);
                return Math.max(1_600.0, (rf * (double) Math.max(60, rawTime)) / RF_PER_AE);
            }
            case "oritech:refinery" -> {
                long rf = readProcessingMachineRfPerTick("refineryData", 64L);
                return Math.max(2_400.0, (rf * (double) Math.max(80, rawTime)) / RF_PER_AE);
            }
            case "oritech:assembler" -> {
                long rf = readProcessingMachineRfPerTick("assemblerData", 128L);
                return Math.max(3_200.0, (rf * (double) Math.max(80, rawTime)) / RF_PER_AE);
            }
            case "oritech:foundry" -> {
                long rf = readProcessingMachineRfPerTick("foundryData", 128L);
                return Math.max(3_200.0, (rf * (double) Math.max(80, rawTime)) / RF_PER_AE);
            }
            case "oritech:grinder" -> {
                long rf = readProcessingMachineRfPerTick("fragmentForgeData", 256L);
                return Math.max(6_400.0, (rf * (double) Math.max(80, rawTime)) / RF_PER_AE);
            }
            default -> {
                return fallbackAe;
            }
        }
    }

    // ==================== Item-only machines (Disintegrator / Polymerizer / Refluentor) ====================

    public static Optional<MachineDynamicMatch> matchItemRecipe(
            Level level, String recipeTypeId, double defaultEnergy,
            ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> inputs = extractInputs(recipe);
                List<ItemStack> outputs = extractResults(recipe);
                if (inputs.isEmpty() || outputs.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outputs, List.of())) {
                    continue;
                }
                List<Integer> counts = new ArrayList<>(inputs.size());
                for (int i = 0; i < inputs.size(); i++) {
                    counts.add(1);
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, inputs, counts);
                if (consumed == null) {
                    continue;
                }
                int time = clampTime(extractTime(recipe, 60));
                double energyAe = computeOritechEnergyAe(recipeTypeId, recipe, defaultEnergy);
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final List<ItemStack> outsCopy = copyStacks(outputs);
                        return Optional.of(new MachineDynamicMatch(energyAe, time, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: Cooler & Fluid Centrifuge (<= 1 fluid in, <= 1 fluid out) ====================

    public static Optional<MachineDynamicMatch> matchSingleFluidRecipe(
            Level level, String recipeTypeId, double defaultEnergy,
            ItemStackHandler inputItems, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> inputs = extractInputs(recipe);
                List<ItemStack> itemOuts = extractResults(recipe);
                Object oriFluidIn = invokeNoArg(recipe, "getFluidInput");
                List<FluidStack> fluidOuts = extractFluidOutputs(recipe);
                if (fluidOuts.size() > 1) {
                    continue;
                }
                FluidStack singleFluidOut = fluidOuts.isEmpty() ? FluidStack.EMPTY : fluidOuts.get(0);
                if (itemOuts.isEmpty() && singleFluidOut.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(itemOuts, fluidOuts)) {
                    continue;
                }

                FluidTank matchedTank = null;
                int reqFluidAmt = 0;
                if (oriFluidIn != null && !isOriFluidEmpty(oriFluidIn)) {
                    reqFluidAmt = extractOriFluidAmount(oriFluidIn);
                    for (FluidTank ft : tanks) {
                        if (ft != null && !ft.isEmpty() && ft.getFluidAmount() >= reqFluidAmt
                                && matchesOriFluid(oriFluidIn, ft.getFluid().getFluid())) {
                            matchedTank = ft;
                            break;
                        }
                    }
                    if (matchedTank == null) {
                        continue;
                    }
                }

                int[] consumed = null;
                int maxBatch = maxParallel;
                if (!inputs.isEmpty()) {
                    List<Integer> counts = new ArrayList<>(inputs.size());
                    for (int i = 0; i < inputs.size(); i++) {
                        counts.add(1);
                    }
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, inputs, counts);
                    if (consumed == null) {
                        continue;
                    }
                    maxBatch = Math.min(maxBatch, MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel));
                }
                if (matchedTank != null && reqFluidAmt > 0) {
                    maxBatch = Math.min(maxBatch, matchedTank.getFluidAmount() / reqFluidAmt);
                }
                if (!singleFluidOut.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, singleFluidOut.getAmount()));
                }
                int time = clampTime(extractTime(recipe, 60));
                double energyAe = computeOritechEnergyAe(recipeTypeId, recipe, defaultEnergy);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = itemOuts.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(itemOuts, b);
                    Optional<FluidStack> scaledFluid = singleFluidOut.isEmpty()
                            ? Optional.empty() : Optional.of(singleFluidOut.copyWithAmount(singleFluidOut.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final FluidTank ft = matchedTank;
                        final int drainPerOp = reqFluidAmt;
                        final List<ItemStack> outsCopy = copyStacks(itemOuts);
                        final FluidStack flCopy = singleFluidOut.copy();
                        return Optional.of(new MachineDynamicMatch(energyAe, time, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (ft != null && drainPerOp > 0) {
                                ft.drain(drainPerOp * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            }
                            List<ItemStack> delItems = outsCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch);
                            Optional<FluidStack> delFluid = flCopy.isEmpty()
                                    ? Optional.empty() : Optional.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch));
                            sink.deliver(delItems, delFluid);
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Refinery (up to 3 fluid outputs!) ====================

    public static Optional<MachineDynamicMatch> matchRefinery(
            Level level, ItemStackHandler inputItems,
            @Nullable DistinctGenericKeyInv keyIn, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "oritech:refinery")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> inputs = extractInputs(recipe);
                List<ItemStack> itemOuts = extractResults(recipe);
                Object oriFluidIn = invokeNoArg(recipe, "getFluidInput");
                List<FluidStack> fluidOuts = extractFluidOutputs(recipe);
                if (itemOuts.isEmpty() && fluidOuts.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(itemOuts, fluidOuts)) {
                    continue;
                }

                // Resolve fluid input from Dreamweaver's generic AEKey slots (or fallback tanks)
                int keyFluidSlot = -1;
                AEFluidKey matchedFluidKey = null;
                FluidTank matchedTank = null;
                int reqFluidAmt = 0;
                if (oriFluidIn != null && !isOriFluidEmpty(oriFluidIn)) {
                    reqFluidAmt = extractOriFluidAmount(oriFluidIn);
                    if (keyIn != null) {
                        for (int i = 0; i < keyIn.size(); i++) {
                            AEKey k = keyIn.getKey(i);
                            long amt = keyIn.getAmount(i);
                            if (k instanceof AEFluidKey fk && amt >= reqFluidAmt
                                    && matchesOriFluid(oriFluidIn, fk.getFluid())) {
                                keyFluidSlot = i;
                                matchedFluidKey = fk;
                                break;
                            }
                        }
                    }
                    if (matchedFluidKey == null) {
                        for (FluidTank ft : new FluidTank[]{fluidIn1, fluidIn2}) {
                            if (ft != null && !ft.isEmpty() && ft.getFluidAmount() >= reqFluidAmt
                                    && matchesOriFluid(oriFluidIn, ft.getFluid().getFluid())) {
                                matchedTank = ft;
                                break;
                            }
                        }
                    }
                    if (matchedFluidKey == null && matchedTank == null) {
                        continue;
                    }
                }

                int[] consumed = null;
                int maxBatch = maxParallel;
                if (!inputs.isEmpty()) {
                    List<Integer> counts = new ArrayList<>(inputs.size());
                    for (int i = 0; i < inputs.size(); i++) {
                        counts.add(1);
                    }
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, inputs, counts);
                    if (consumed == null) {
                        continue;
                    }
                    maxBatch = Math.min(maxBatch, MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel));
                }
                if (reqFluidAmt > 0) {
                    if (matchedFluidKey != null && keyIn != null) {
                        long avail = keyIn.getAmount(keyFluidSlot);
                        maxBatch = (int) Math.min(maxBatch, avail / reqFluidAmt);
                    } else if (matchedTank != null) {
                        maxBatch = Math.min(maxBatch, matchedTank.getFluidAmount() / reqFluidAmt);
                    }
                }
                for (FluidStack fo : fluidOuts) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, fo.getAmount()));
                }
                int time = clampTime(extractTime(recipe, 80));
                double energyAe = computeOritechEnergyAe("oritech:refinery", recipe, 2400.0);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = itemOuts.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(itemOuts, b);
                    List<FluidStack> scaledFluids = scaleFluids(fluidOuts, b);
                    if (sink.canFit(scaledItems, scaledFluids, List.of())) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final int finalKeySlot = keyFluidSlot;
                        final AEFluidKey finalFk = matchedFluidKey;
                        final FluidTank finalTank = matchedTank;
                        final int drainPerOp = reqFluidAmt;
                        final List<ItemStack> outsCopy = copyStacks(itemOuts);
                        final List<FluidStack> flOutsCopy = copyFluids(fluidOuts);
                        return Optional.of(new MachineDynamicMatch(energyAe, time, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (drainPerOp > 0) {
                                long totalDrain = (long) drainPerOp * finalBatch;
                                if (finalFk != null && keyIn != null && finalKeySlot >= 0) {
                                    keyIn.extract(finalKeySlot, finalFk, totalDrain, Actionable.MODULATE);
                                } else if (finalTank != null) {
                                    finalTank.drain((int) Math.min(Integer.MAX_VALUE, totalDrain), IFluidHandler.FluidAction.EXECUTE);
                                }
                            }
                            List<ItemStack> delItems = outsCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch);
                            List<FluidStack> delFluids = scaleFluids(flOutsCopy, finalBatch);
                            sink.deliver(delItems, delFluids, List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Recipe Collection ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();
        collectJeiForType(level, "oritech:pulverizer", ModuleRecipeGroups.ORITECH_PULVERIZER,
                SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 1000.0, out);
        collectJeiForType(level, "oritech:grinder", ModuleRecipeGroups.ORITECH_GRINDER,
                SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 1200.0, out);
        collectJeiForType(level, "oritech:centrifuge", ModuleRecipeGroups.ORITECH_CENTRIFUGE,
                SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 1200.0, out);
        collectJeiForType(level, "oritech:assembler", ModuleRecipeGroups.ORITECH_ASSEMBLER,
                SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE, 1600.0, out);
        collectJeiForType(level, "oritech:foundry", ModuleRecipeGroups.ORITECH_FOUNDRY,
                SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE, 1400.0, out);
        collectJeiForType(level, "oritech:atomic_forge", ModuleRecipeGroups.ORITECH_ATOMIC_FORGE,
                SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE, 4000.0, out);
        collectJeiForType(level, "oritech:particle_collision", ModuleRecipeGroups.ORITECH_PARTICLE_COLLISION,
                SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE, 8000.0, out);
        collectJeiForType(level, "oritech:laser", ModuleRecipeGroups.ORITECH_LASER,
                SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING, 2000.0, out);
        collectJeiForType(level, "oritech:cooler", ModuleRecipeGroups.ORITECH_COOLER,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID, 1000.0, out);
        collectJeiForType(level, "oritech:centrifuge_fluid", ModuleRecipeGroups.ORITECH_CENTRIFUGE_FLUID,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID, 1600.0, out);
        collectJeiForType(level, "oritech:refinery", ModuleRecipeGroups.ORITECH_REFINERY,
                SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, 2400.0, out);
        return out;
    }

    private static void collectJeiForType(
            Level level, String recipeTypeId, ResourceLocation group,
            SakuraMachineType machine, SakuraMachineMode mode, double energy, List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> inputs = extractInputs(recipe);
                List<ItemStack> itemOuts = extractResults(recipe);
                Object oriFluidIn = invokeNoArg(recipe, "getFluidInput");
                List<FluidStack> fluidOuts = extractFluidOutputs(recipe);
                if (itemOuts.isEmpty() && fluidOuts.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> sizedIns = new ArrayList<>(inputs.size());
                for (Ingredient in : inputs) {
                    sizedIns.add(new SizedIngredient(in, 1));
                }
                Optional<SizedFluidIngredient> flInOpt = toSizedFluidIngredient(oriFluidIn);
                Optional<FluidStack> primaryFlOut = fluidOuts.isEmpty() ? Optional.empty() : Optional.of(fluidOuts.get(0).copy());
                String extraHint = null;
                if (fluidOuts.size() > 1) {
                    StringBuilder sb = new StringBuilder("+");
                    for (int i = 1; i < fluidOuts.size(); i++) {
                        if (i > 1) {
                            sb.append(", ");
                        }
                        FluidStack fo = fluidOuts.get(i);
                        sb.append(fo.getAmount()).append("mB ").append(fo.getHoverName().getString());
                    }
                    extraHint = sb.toString();
                }
                int time = clampTime(extractTime(recipe, 60));
                double energyAe = computeOritechEnergyAe(recipeTypeId, recipe, energy);
                out.add(new SakuraJeiRecipe(
                        machine, mode, fn, Optional.empty(), sizedIns, flInOpt,
                        copyStacks(itemOuts), primaryFlOut, energyAe, time, null, null, extraHint
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Reflection Helpers ====================

    @Nullable
    private static Object invokeNoArg(Object obj, String methodName) {
        try {
            Method m = obj.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<Ingredient> extractInputs(Recipe<?> recipe) {
        List<Ingredient> out = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getInputs");
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                    out.add(ing);
                }
            }
        }
        return out;
    }

    private static List<ItemStack> extractResults(Recipe<?> recipe) {
        List<ItemStack> out = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getResults");
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof ItemStack st && !st.isEmpty()) {
                    out.add(st.copy());
                }
            }
        }
        return out;
    }

    private static int extractTime(Recipe<?> recipe, int def) {
        Object raw = invokeNoArg(recipe, "getTime");
        return raw instanceof Number n ? n.intValue() : def;
    }

    private static int clampTime(int t) {
        return Math.max(10, Math.min(200, t));
    }

    private static boolean isOriFluidEmpty(Object oriFluidIn) {
        Object res = invokeNoArg(oriFluidIn, "isEmpty");
        if (res instanceof Boolean b && b) {
            return true;
        }
        return extractOriFluidAmount(oriFluidIn) <= 0;
    }

    private static int extractOriFluidAmount(Object oriFluidIn) {
        Object raw = invokeNoArg(oriFluidIn, "amount");
        if (raw instanceof Number n) {
            long amt = n.longValue();
            if (amt <= 0L) {
                return 0;
            }
            return (int) Math.min(Integer.MAX_VALUE, amt);
        }
        return 0;
    }

    private static boolean matchesOriFluid(Object oriFluidIn, Fluid fluid) {
        if (fluid == Fluids.EMPTY) {
            return false;
        }
        try {
            Method m = oriFluidIn.getClass().getMethod("matchesFluid", Fluid.class);
            Object res = m.invoke(oriFluidIn, fluid);
            return res instanceof Boolean b && b;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<SizedFluidIngredient> toSizedFluidIngredient(@Nullable Object oriFluidIn) {
        if (oriFluidIn == null || isOriFluidEmpty(oriFluidIn)) {
            return Optional.empty();
        }
        int amt = Math.max(1, extractOriFluidAmount(oriFluidIn));
        Object hasTag = invokeNoArg(oriFluidIn, "hasTag");
        if (hasTag instanceof Boolean b && b) {
            Object tagObj = invokeNoArg(oriFluidIn, "getTag");
            if (tagObj instanceof TagKey<?> tk) {
                return Optional.of(new SizedFluidIngredient(FluidIngredient.tag((TagKey<Fluid>) tk), amt));
            }
        }
        Object fluidObj = invokeNoArg(oriFluidIn, "getFluid");
        if (fluidObj instanceof Fluid fl && fl != Fluids.EMPTY) {
            return Optional.of(SizedFluidIngredient.of(fl, amt));
        }
        return Optional.empty();
    }

    private static List<FluidStack> extractFluidOutputs(Recipe<?> recipe) {
        List<FluidStack> out = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getFluidOutputs");
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem == null) {
                    continue;
                }
                Object emptyObj = invokeNoArg(elem, "isEmpty");
                if (emptyObj instanceof Boolean b && b) {
                    continue;
                }
                Object fluidObj = invokeNoArg(elem, "getFluid");
                Object amtObj = invokeNoArg(elem, "getAmount");
                if (fluidObj instanceof Fluid fl && fl != Fluids.EMPTY && amtObj instanceof Number n) {
                    int amt = (int) Math.min(Integer.MAX_VALUE, n.longValue());
                    if (amt > 0) {
                        out.add(new FluidStack(fl, amt));
                    }
                }
            }
        }
        return out;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> src) {
        List<ItemStack> out = new ArrayList<>(src.size());
        for (ItemStack st : src) {
            out.add(st.copy());
        }
        return out;
    }

    private static List<FluidStack> copyFluids(List<FluidStack> src) {
        List<FluidStack> out = new ArrayList<>(src.size());
        for (FluidStack fs : src) {
            out.add(fs.copy());
        }
        return out;
    }

    private static List<FluidStack> scaleFluids(List<FluidStack> src, int batch) {
        List<FluidStack> out = new ArrayList<>(src.size());
        for (FluidStack fs : src) {
            out.add(fs.copyWithAmount(fs.getAmount() * batch));
        }
        return out;
    }

    private static boolean matchesWhitelist(List<ItemStack> items, List<FluidStack> fluids) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : items) {
            if (GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        for (FluidStack f : fluids) {
            if (!f.isEmpty() && GlobalRecipeSortCache.matchesWhitelistFluidTarget(f, target)) {
                return true;
            }
        }
        return false;
    }
}
