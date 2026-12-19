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
import com.mojang.datafixers.util.Either;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection PneumaticCraft: Repressurized recipe adapter (zero compile-time dependency).
 * Adapts 8 PneumaticCraft machine recipe types:
 * - Fabricator: pneumaticcraft:pressure_chamber
 * - Synthesizer: pneumaticcraft:assembly_drill, pneumaticcraft:assembly_laser
 * - Refluentor: pneumaticcraft:explosion_crafting
 * - Phasor: pneumaticcraft:thermo_plant, pneumaticcraft:heat_frame_cooling
 * - Dreamweaver (multi-fluid inputs/outputs): pneumaticcraft:refinery, pneumaticcraft:fluid_mixer
 */
public final class PneumaticCraftRecipeCompat {

    public static final String MOD_ID = "pneumaticcraft";

    private PneumaticCraftRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Polymerizer: Pressure Chamber ====================

    public static Optional<MachineDynamicMatch> matchPressureChamber(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:pressure_chamber")) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> sizedIns = extractSizedIngredientList(invokeNoArg(recipe, "getInputs"));
                List<ItemStack> outputs = extractItemStackList(invokeNoArg(recipe, "getOutputs"));
                if (sizedIns.isEmpty() || outputs.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outputs, List.of())) {
                    continue;
                }
                List<Ingredient> ings = new ArrayList<>(sizedIns.size());
                List<Integer> cnts = new ArrayList<>(sizedIns.size());
                for (SizedIngredient si : sizedIns) {
                    ings.add(si.ingredient());
                    cnts.add(Math.max(1, si.count()));
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                if (consumed == null) {
                    continue;
                }
                float pressure = Math.abs(invokeFloat(recipe, "getPressure", 1.0F));
                double energy = Math.max(1000.0, Math.round(pressure * 800.0));
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final List<ItemStack> outsCopy = copyStacks(outputs);
                        return Optional.of(new MachineDynamicMatch(energy, 40, finalBatch, () -> {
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

    // ==================== Synthesizer: Assembly Drill & Laser ====================

    public static Optional<MachineDynamicMatch> matchAssembly(
            Level level, String recipeTypeId, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInput");
                Object outObj = invokeNoArg(recipe, "getOutput");
                if (!(inObj instanceof SizedIngredient si) || !(outObj instanceof ItemStack out) || out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(out), List.of())) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(si.ingredient()), List.of(Math.max(1, si.count())));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1600.0, 40, finalBatch, () -> {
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

    // ==================== Refluentor: Explosion Crafting ====================

    public static Optional<MachineDynamicMatch> matchExplosionCrafting(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:explosion_crafting")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInput");
                List<ItemStack> outputs = extractItemStackList(invokeNoArg(recipe, "getOutputs"));
                if (!(inObj instanceof SizedIngredient si) || outputs.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outputs, List.of())) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(si.ingredient()), List.of(Math.max(1, si.count())));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final List<ItemStack> outsCopy = copyStacks(outputs);
                        return Optional.of(new MachineDynamicMatch(1200.0, 30, finalBatch, () -> {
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

    // ==================== Phasor: Thermo Plant ====================

    public static Optional<MachineDynamicMatch> matchThermoPlant(
            Level level, ItemStackHandler inputItems, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:thermo_plant")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient inItem = unwrapOptional(invokeNoArg(recipe, "getInputItem"), Ingredient.class);
                SizedFluidIngredient inFluid = unwrapOptional(invokeNoArg(recipe, "getInputFluid"), SizedFluidIngredient.class);
                ItemStack outItem = invokeNoArg(recipe, "getOutputItem") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                FluidStack outFluid = invokeNoArg(recipe, "getOutputFluid") instanceof FluidStack fs ? fs.copy() : FluidStack.EMPTY;
                if (outItem.isEmpty() && outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outItem.isEmpty() ? List.of() : List.of(outItem),
                        outFluid.isEmpty() ? List.of() : List.of(outFluid))) {
                    continue;
                }

                FluidTank matchedTank = null;
                int reqFluidAmt = 0;
                if (inFluid != null && inFluid.amount() > 0) {
                    reqFluidAmt = inFluid.amount();
                    for (FluidTank ft : tanks) {
                        if (ft != null && !ft.isEmpty() && inFluid.test(ft.getFluid())) {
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
                if (inItem != null && !inItem.isEmpty()) {
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(inItem), List.of(1));
                    if (consumed == null) {
                        continue;
                    }
                    maxBatch = Math.min(maxBatch, MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel));
                }
                if (matchedTank != null && reqFluidAmt > 0) {
                    maxBatch = Math.min(maxBatch, matchedTank.getFluidAmount() / reqFluidAmt);
                }
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                float pressure = Math.abs(invokeFloat(recipe, "getRequiredPressure", 1.0F));
                double energy = Math.max(1200.0, Math.round((1.0 + pressure) * 800.0));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                    Optional<FluidStack> scaledFluid = outFluid.isEmpty()
                            ? Optional.empty() : Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final FluidTank ft = matchedTank;
                        final int drainPerOp = reqFluidAmt;
                        final ItemStack itemCopy = outItem.copy();
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(energy, 40, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (ft != null && drainPerOp > 0) {
                                ft.drain(drainPerOp * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            }
                            List<ItemStack> delItems = itemCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(itemCopy), finalBatch);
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

    // ==================== Phasor: Heat Frame Cooling ====================

    public static Optional<MachineDynamicMatch> matchHeatFrameCooling(
            Level level, ItemStackHandler inputItems, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:heat_frame_cooling")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inRaw = invokeNoArg(recipe, "getInput");
                ItemStack out = invokeNoArg(recipe, "getOutput") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                if (!(inRaw instanceof Either<?, ?> either) || out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(out), List.of())) {
                    continue;
                }
                if (either.left().isPresent() && either.left().get() instanceof Ingredient ing && !ing.isEmpty()) {
                    int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ing), List.of(1));
                    if (consumed == null) {
                        continue;
                    }
                    int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int finalBatch = b;
                            final ItemStack outCopy = out.copy();
                            return Optional.of(new MachineDynamicMatch(800.0, 30, finalBatch, () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                } else if (either.right().isPresent()) {
                    SizedFluidIngredient sfi = extractFluidFromContainerIngredient(either.right().get());
                    if (sfi == null || sfi.amount() <= 0) {
                        continue;
                    }
                    FluidTank matchedTank = null;
                    for (FluidTank ft : tanks) {
                        if (ft != null && !ft.isEmpty() && sfi.test(ft.getFluid())) {
                            matchedTank = ft;
                            break;
                        }
                    }
                    if (matchedTank == null) {
                        continue;
                    }
                    int reqAmt = sfi.amount();
                    int maxBatch = Math.min(maxParallel, matchedTank.getFluidAmount() / reqAmt);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int finalBatch = b;
                            final FluidTank ft = matchedTank;
                            final ItemStack outCopy = out.copy();
                            return Optional.of(new MachineDynamicMatch(800.0, 30, finalBatch, () -> {
                                ft.drain(reqAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Refinery (up to 4 fluid outputs!) ====================

    public static Optional<MachineDynamicMatch> matchRefinery(
            Level level, @Nullable DistinctGenericKeyInv keyIn, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:refinery")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInput");
                List<FluidStack> fluidOuts = extractFluidStackList(invokeNoArg(recipe, "getOutputs"));
                if (!(inObj instanceof SizedFluidIngredient inFluid) || inFluid.amount() <= 0 || fluidOuts.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(), fluidOuts)) {
                    continue;
                }

                FluidSlotMatch match = findFluidInput(inFluid, keyIn, fluidIn1, fluidIn2, -1);
                if (match == null) {
                    continue;
                }
                int reqAmt = inFluid.amount();
                int maxBatch = (int) Math.min(maxParallel, match.available / reqAmt);
                for (FluidStack fo : fluidOuts) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, fo.getAmount()));
                }
                for (int b = maxBatch; b >= 1; b--) {
                    List<FluidStack> scaledFluids = scaleFluids(fluidOuts, b);
                    if (sink.canFit(List.of(), scaledFluids, List.of())) {
                        final int finalBatch = b;
                        final List<FluidStack> flOutsCopy = copyFluids(fluidOuts);
                        return Optional.of(new MachineDynamicMatch(2000.0, 40, finalBatch, () -> {
                            match.drain(keyIn, (long) reqAmt * finalBatch);
                            sink.deliver(List.of(), scaleFluids(flOutsCopy, finalBatch), List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Fluid Mixer (2 fluid inputs!) ====================

    public static Optional<MachineDynamicMatch> matchFluidMixer(
            Level level, @Nullable DistinctGenericKeyInv keyIn, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:fluid_mixer")) {
            Recipe<?> recipe = holder.value();
            try {
                Object in1Obj = invokeNoArg(recipe, "getInput1");
                Object in2Obj = invokeNoArg(recipe, "getInput2");
                if (!(in1Obj instanceof SizedFluidIngredient in1) || !(in2Obj instanceof SizedFluidIngredient in2)
                        || in1.amount() <= 0 || in2.amount() <= 0) {
                    continue;
                }
                FluidStack outFluid = invokeNoArg(recipe, "getOutputFluid") instanceof FluidStack fs ? fs.copy() : FluidStack.EMPTY;
                ItemStack outItem = invokeNoArg(recipe, "getOutputItem") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                if (outFluid.isEmpty() && outItem.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outItem.isEmpty() ? List.of() : List.of(outItem),
                        outFluid.isEmpty() ? List.of() : List.of(outFluid))) {
                    continue;
                }

                FluidSlotMatch m1 = findFluidInput(in1, keyIn, fluidIn1, fluidIn2, -1);
                if (m1 == null) {
                    continue;
                }
                FluidSlotMatch m2 = findFluidInput(in2, keyIn,
                        m1.tank == fluidIn1 ? null : fluidIn1,
                        m1.tank == fluidIn2 ? null : fluidIn2,
                        m1.keySlot);
                if (m2 == null) {
                    continue;
                }
                int maxBatch = (int) Math.min(maxParallel, Math.min(m1.available / in1.amount(), m2.available / in2.amount()));
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                int time = Math.max(20, Math.min(120, invokeInt(recipe, "getProcessingTime", 60)));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                    List<FluidStack> scaledFluids = outFluid.isEmpty() ? List.of() : List.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluids, List.of())) {
                        final int finalBatch = b;
                        final ItemStack itemCopy = outItem.copy();
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, time, finalBatch, () -> {
                            m1.drain(keyIn, (long) in1.amount() * finalBatch);
                            m2.drain(keyIn, (long) in2.amount() * finalBatch);
                            List<ItemStack> delItems = itemCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(itemCopy), finalBatch);
                            List<FluidStack> delFluids = flCopy.isEmpty() ? List.of() : List.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch));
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

        // 1. Pressure Chamber -> Fabricator
        Ingredient pcFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_PRESSURE_CHAMBER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:pressure_chamber")) {
            Recipe<?> r = holder.value();
            try {
                List<SizedIngredient> ins = extractSizedIngredientList(invokeNoArg(r, "getInputs"));
                List<ItemStack> outs = extractItemStackList(invokeNoArg(r, "getOutputs"));
                if (ins.isEmpty() || outs.isEmpty()) {
                    continue;
                }
                float p = invokeFloat(r, "getPressure", 1.0F);
                String hint = String.format("%.1f bar", p);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING,
                        pcFn, Optional.empty(), ins, Optional.empty(), outs, Optional.empty(),
                        Math.max(1000.0, Math.round(Math.abs(p) * 800.0)), 40, null, null, hint
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 2 & 3. Assembly Drill & Laser -> Synthesizer
        collectAssemblyJei(level, "pneumaticcraft:assembly_drill", ModuleRecipeGroups.PNC_ASSEMBLY_DRILL, out);
        collectAssemblyJei(level, "pneumaticcraft:assembly_laser", ModuleRecipeGroups.PNC_ASSEMBLY_LASER, out);

        // 4. Explosion Crafting -> Refluentor
        Ingredient expFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_EXPLOSION_CRAFTING);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:explosion_crafting")) {
            Recipe<?> r = holder.value();
            try {
                Object inObj = invokeNoArg(r, "getInput");
                List<ItemStack> outs = extractItemStackList(invokeNoArg(r, "getOutputs"));
                if (!(inObj instanceof SizedIngredient si) || outs.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING,
                        expFn, Optional.empty(), List.of(si), Optional.empty(), outs, Optional.empty(),
                        1200.0, 30, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 5. Thermo Plant -> Phasor
        Ingredient tpFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_THERMO_PLANT);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:thermo_plant")) {
            Recipe<?> r = holder.value();
            try {
                Ingredient inItem = unwrapOptional(invokeNoArg(r, "getInputItem"), Ingredient.class);
                SizedFluidIngredient inFluid = unwrapOptional(invokeNoArg(r, "getInputFluid"), SizedFluidIngredient.class);
                ItemStack outItem = invokeNoArg(r, "getOutputItem") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                FluidStack outFluid = invokeNoArg(r, "getOutputFluid") instanceof FluidStack fs ? fs.copy() : FluidStack.EMPTY;
                if (outItem.isEmpty() && outFluid.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> itemIns = (inItem != null && !inItem.isEmpty()) ? List.of(new SizedIngredient(inItem, 1)) : List.of();
                String hint = buildTempPressureHint(invokeNoArg(r, "getOperatingTemperature"), invokeFloat(r, "getRequiredPressure", 0.0F));
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        tpFn, Optional.empty(), itemIns, Optional.ofNullable(inFluid),
                        outItem.isEmpty() ? List.of() : List.of(outItem),
                        outFluid.isEmpty() ? Optional.empty() : Optional.of(outFluid),
                        1600.0, 40, null, null, hint
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 6. Heat Frame Cooling -> Phasor
        Ingredient hfcFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_HEAT_FRAME_COOLING);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:heat_frame_cooling")) {
            Recipe<?> r = holder.value();
            try {
                Object inRaw = invokeNoArg(r, "getInput");
                ItemStack outItem = invokeNoArg(r, "getOutput") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                if (!(inRaw instanceof Either<?, ?> either) || outItem.isEmpty()) {
                    continue;
                }
                int temp = invokeInt(r, "getThresholdTemperature", 273);
                String hint = "<= " + temp + " K";
                if (either.left().isPresent() && either.left().get() instanceof Ingredient ing && !ing.isEmpty()) {
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                            hfcFn, Optional.empty(), List.of(new SizedIngredient(ing, 1)), Optional.empty(),
                            List.of(outItem), Optional.empty(), 800.0, 30, null, null, hint
                    ).withRecipeId(holder.id()));
                } else if (either.right().isPresent()) {
                    SizedFluidIngredient sfi = extractFluidFromContainerIngredient(either.right().get());
                    if (sfi != null && sfi.amount() > 0) {
                        out.add(new SakuraJeiRecipe(
                                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                                hfcFn, Optional.empty(), List.of(), Optional.of(sfi),
                                List.of(outItem), Optional.empty(), 800.0, 30, null, null, hint
                        ).withRecipeId(holder.id()));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // 7. Refinery -> Dreamweaver (multi-fluid outputs!)
        Ingredient refFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_REFINERY);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:refinery")) {
            Recipe<?> r = holder.value();
            try {
                Object inObj = invokeNoArg(r, "getInput");
                List<FluidStack> flOuts = extractFluidStackList(invokeNoArg(r, "getOutputs"));
                if (!(inObj instanceof SizedFluidIngredient inFluid) || flOuts.isEmpty()) {
                    continue;
                }
                StringBuilder hint = new StringBuilder();
                if (flOuts.size() > 1) {
                    hint.append("+");
                    for (int i = 1; i < flOuts.size(); i++) {
                        if (i > 1) {
                            hint.append(", ");
                        }
                        FluidStack fo = flOuts.get(i);
                        hint.append(fo.getAmount()).append("mB ").append(fo.getHoverName().getString());
                    }
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        refFn, Optional.empty(), List.of(), Optional.of(inFluid),
                        List.of(), Optional.of(flOuts.get(0).copy()),
                        2000.0, 40, null, null, hint.isEmpty() ? null : hint.toString()
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 8. Fluid Mixer -> Dreamweaver (multi-fluid inputs!)
        Ingredient fmFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PNC_FLUID_MIXER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "pneumaticcraft:fluid_mixer")) {
            Recipe<?> r = holder.value();
            try {
                Object in1Obj = invokeNoArg(r, "getInput1");
                Object in2Obj = invokeNoArg(r, "getInput2");
                if (!(in1Obj instanceof SizedFluidIngredient in1) || !(in2Obj instanceof SizedFluidIngredient in2)) {
                    continue;
                }
                FluidStack outFluid = invokeNoArg(r, "getOutputFluid") instanceof FluidStack fs ? fs.copy() : FluidStack.EMPTY;
                ItemStack outItem = invokeNoArg(r, "getOutputItem") instanceof ItemStack st ? st.copy() : ItemStack.EMPTY;
                if (outFluid.isEmpty() && outItem.isEmpty()) {
                    continue;
                }
                FluidStack[] in2Choices = in2.getFluids();
                String hint = in2Choices.length > 0
                        ? "+ " + in2.amount() + "mB " + in2Choices[0].getHoverName().getString()
                        : null;
                int time = Math.max(20, Math.min(120, invokeInt(r, "getProcessingTime", 60)));
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        fmFn, Optional.empty(), List.of(), Optional.of(in1),
                        outItem.isEmpty() ? List.of() : List.of(outItem),
                        outFluid.isEmpty() ? Optional.empty() : Optional.of(outFluid),
                        2000.0, time, null, null, hint
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        return out;
    }

    private static void collectAssemblyJei(Level level, String recipeTypeId, ResourceLocation group, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> r = holder.value();
            try {
                Object inObj = invokeNoArg(r, "getInput");
                Object outObj = invokeNoArg(r, "getOutput");
                if (!(inObj instanceof SizedIngredient si) || !(outObj instanceof ItemStack outItem) || outItem.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                        fn, Optional.empty(), List.of(si), Optional.empty(), List.of(outItem.copy()), Optional.empty(),
                        1600.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Fluid Slot Helper for Dreamweaver ====================

    private record FluidSlotMatch(int keySlot, @Nullable AEFluidKey fluidKey, @Nullable FluidTank tank, long available) {
        void drain(@Nullable DistinctGenericKeyInv keyIn, long amount) {
            if (amount <= 0L) {
                return;
            }
            if (fluidKey != null && keyIn != null && keySlot >= 0) {
                keyIn.extract(keySlot, fluidKey, amount, Actionable.MODULATE);
            } else if (tank != null) {
                tank.drain((int) Math.min(Integer.MAX_VALUE, amount), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Nullable
    private static FluidSlotMatch findFluidInput(
            SizedFluidIngredient req,
            @Nullable DistinctGenericKeyInv keyIn,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            int excludeKeySlot
    ) {
        if (keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                if (i == excludeKeySlot) {
                    continue;
                }
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k instanceof AEFluidKey fk && amt >= req.amount()) {
                    FluidStack probe = fk.toStack((int) Math.min(Integer.MAX_VALUE, amt));
                    if (req.test(probe)) {
                        return new FluidSlotMatch(i, fk, null, amt);
                    }
                }
            }
        }
        for (FluidTank ft : new FluidTank[]{fluidIn1, fluidIn2}) {
            if (ft != null && !ft.isEmpty() && req.test(ft.getFluid())) {
                return new FluidSlotMatch(-1, null, ft, ft.getFluidAmount());
            }
        }
        return null;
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

    private static float invokeFloat(Object obj, String methodName, float def) {
        Object raw = invokeNoArg(obj, methodName);
        return raw instanceof Number n ? n.floatValue() : def;
    }

    private static int invokeInt(Object obj, String methodName, int def) {
        Object raw = invokeNoArg(obj, methodName);
        return raw instanceof Number n ? n.intValue() : def;
    }

    @Nullable
    private static <T> T unwrapOptional(@Nullable Object raw, Class<T> cls) {
        if (raw instanceof Optional<?> opt && opt.isPresent() && cls.isInstance(opt.get())) {
            return cls.cast(opt.get());
        }
        return cls.isInstance(raw) ? cls.cast(raw) : null;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static SizedFluidIngredient extractFluidFromContainerIngredient(Object containerIng) {
        if (containerIng == null) {
            return null;
        }
        // PneumaticCraft 8.x (1.21.1): FluidContainerIngredient is a Record holding
        // Either<FluidStack, TagWithAmount(TagKey<Fluid> tag, int amount)> exposed via either()
        Object eitherObj = invokeNoArg(containerIng, "either");
        if (eitherObj instanceof Either<?, ?> either) {
            if (either.left().isPresent() && either.left().get() instanceof FluidStack fs && !fs.isEmpty()) {
                return SizedFluidIngredient.of(fs);
            }
            if (either.right().isPresent()) {
                Object twa = either.right().get();
                Object tagObj = invokeNoArg(twa, "tag");
                int amt = invokeInt(twa, "amount", 1000);
                if (tagObj instanceof net.minecraft.tags.TagKey<?> rawTag && amt > 0) {
                    return new SizedFluidIngredient(
                            net.neoforged.neoforge.fluids.crafting.FluidIngredient.tag(
                                    (net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid>) rawTag),
                            amt);
                }
            }
        }
        Object direct = invokeNoArg(containerIng, "getFluid");
        if (direct instanceof SizedFluidIngredient sfi) {
            return sfi;
        }
        if (direct instanceof FluidStack fs && !fs.isEmpty()) {
            return SizedFluidIngredient.of(fs);
        }
        Class<?> c = containerIng.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (SizedFluidIngredient.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(containerIng);
                        if (v instanceof SizedFluidIngredient sfi) {
                            return sfi;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    @Nullable
    private static String buildTempPressureHint(@Nullable Object tempRange, float pressure) {
        List<String> parts = new ArrayList<>();
        if (tempRange != null) {
            boolean hasMin = invokeNoArg(tempRange, "hasMin") instanceof Boolean b && b;
            boolean hasMax = invokeNoArg(tempRange, "hasMax") instanceof Boolean b && b;
            int min = invokeInt(tempRange, "getMin", 0);
            int max = invokeInt(tempRange, "getMax", 0);
            if (hasMin && hasMax) {
                parts.add(min + "-" + max + " K");
            } else if (hasMin) {
                parts.add(">= " + min + " K");
            } else if (hasMax) {
                parts.add("<= " + max + " K");
            }
        }
        if (Math.abs(pressure) > 0.01F) {
            parts.add(String.format("%.1f bar", pressure));
        }
        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    private static List<SizedIngredient> extractSizedIngredientList(@Nullable Object raw) {
        List<SizedIngredient> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof SizedIngredient si && !si.ingredient().isEmpty()) {
                    out.add(si);
                }
            }
        }
        return out;
    }

    private static List<ItemStack> extractItemStackList(@Nullable Object raw) {
        List<ItemStack> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof ItemStack st && !st.isEmpty()) {
                    out.add(st.copy());
                }
            }
        }
        return out;
    }

    private static List<FluidStack> extractFluidStackList(@Nullable Object raw) {
        List<FluidStack> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                    out.add(fs.copy());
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
