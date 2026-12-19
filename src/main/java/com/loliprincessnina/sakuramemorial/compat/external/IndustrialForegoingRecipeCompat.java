package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Industrial Foregoing + Industrial Foregoing Extra recipe adapter (zero compile-time dependency).
 * Adapts:
 * - industrialforegoing:crusher (Disintegrator)
 * - industrialforegoing:fluid_extractor (Phasor)
 * - industrialforegoing:dissolution_chamber (Dreamweaver — covers both IF and IFExtra recipes)
 * - industrialforegoingextra:infuser (Phasor)
 * - industrialforegoingextra:arcane_dragon_egg_forging (Dreamweaver)
 */
public final class IndustrialForegoingRecipeCompat {

    private static final String IF_MOD_ID = "industrialforegoing";
    private static final String IFE_MOD_ID = "industrialforegoingextra";

    private IndustrialForegoingRecipeCompat() {
    }

    // ==================== Disintegrator: Industrial Foregoing Crusher ====================

    public static Optional<MachineDynamicMatch> matchCrusher(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(IF_MOD_ID)) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:crusher")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient in = getField(recipe, "input", Ingredient.class);
                Ingredient outIng = getField(recipe, "output", Ingredient.class);
                if (in == null || in.isEmpty() || outIng == null || outIng.isEmpty()) {
                    continue;
                }
                ItemStack[] outChoices = outIng.getItems();
                if (outChoices.length == 0 || outChoices[0].isEmpty()) {
                    continue;
                }
                ItemStack singleOut = outChoices[0].copy();
                if (!matchesWhitelist(List.of(singleOut), FluidStack.EMPTY)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(in), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = singleOut.copy();
                        return Optional.of(new MachineDynamicMatch(1000.0, 40, finalBatch, () -> {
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

    // ==================== Phasor: Fluid Extractor ====================

    public static Optional<MachineDynamicMatch> matchFluidExtractor(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(IF_MOD_ID)) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:fluid_extractor")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient in = getField(recipe, "input", Ingredient.class);
                FluidStack baseFluid = getField(recipe, "output", FluidStack.class);
                BlockState resultState = getField(recipe, "result", BlockState.class);
                float breakChance = getFloatField(recipe, "breakChance", 0.01F);
                if (in == null || in.isEmpty() || baseFluid == null || baseFluid.isEmpty()) {
                    continue;
                }
                int yieldMult = Math.max(1, Math.min(100, Math.round(1.0F / Math.max(0.01F, breakChance))));
                int fluidAmt = Math.min(4000, baseFluid.getAmount() * yieldMult);
                FluidStack singleFluid = baseFluid.copyWithAmount(fluidAmt);
                ItemStack resultItem = (resultState != null && !resultState.isAir() && resultState.getBlock().asItem() != Items.AIR)
                        ? new ItemStack(resultState.getBlock().asItem(), 1) : ItemStack.EMPTY;
                if (!matchesWhitelist(resultItem.isEmpty() ? List.of() : List.of(resultItem), singleFluid)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(in), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        Integer.MAX_VALUE / Math.max(1, fluidAmt));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = resultItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(resultItem), b);
                    FluidStack scaledFluid = singleFluid.copyWithAmount(fluidAmt * b);
                    if (sink.canFit(scaledItems, Optional.of(scaledFluid))) {
                        final int finalBatch = b;
                        final ItemStack resCopy = resultItem.copy();
                        return Optional.of(new MachineDynamicMatch(800.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> delItems = resCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(resCopy), finalBatch);
                            sink.deliver(delItems, Optional.of(singleFluid.copyWithAmount(fluidAmt * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Dissolution Chamber (IF + IFExtra) ====================

    public static Optional<MachineDynamicMatch> matchDissolutionChamber(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(IF_MOD_ID)) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:dissolution_chamber")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ins = extractIngredientList(getFieldRaw(recipe, "input"));
                SizedFluidIngredient flIn = getField(recipe, "inputFluid", SizedFluidIngredient.class);
                ItemStack outItem = extractOptionalItem(getFieldRaw(recipe, "output"));
                FluidStack outFluid = extractOptionalFluid(getFieldRaw(recipe, "outputFluid"));
                int time = Math.max(20, getIntField(recipe, "processingTime", 60));
                if (outItem.isEmpty() && outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(outItem.isEmpty() ? List.of() : List.of(outItem), outFluid)) {
                    continue;
                }
                FluidTank matchedTank = null;
                int reqFluidAmt = 0;
                if (flIn != null && flIn.amount() > 0) {
                    reqFluidAmt = flIn.amount();
                    for (FluidTank ft : tanks) {
                        if (ft != null && !ft.isEmpty() && flIn.test(ft.getFluid())) {
                            matchedTank = ft;
                            break;
                        }
                    }
                    if (matchedTank == null) {
                        continue;
                    }
                }
                int[] consumed = null;
                int itemBatch = maxParallel;
                if (!ins.isEmpty()) {
                    List<Integer> cnts = new ArrayList<>(ins.size());
                    for (int i = 0; i < ins.size(); i++) {
                        cnts.add(1);
                    }
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, ins, cnts);
                    if (consumed == null) {
                        continue;
                    }
                    itemBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                }
                int maxBatch = itemBatch;
                if (matchedTank != null && reqFluidAmt > 0) {
                    maxBatch = Math.min(maxBatch, matchedTank.getFluidAmount() / reqFluidAmt);
                }
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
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
                        return Optional.of(new MachineDynamicMatch(1600.0, Math.min(100, time), finalBatch, () -> {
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

    // ==================== Phasor: Industrial Foregoing Extra Infuser ====================

    public static Optional<MachineDynamicMatch> matchExtraInfuser(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(IFE_MOD_ID)) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoingextra:infuser")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack reqItem = getField(recipe, "input", ItemStack.class);
                FluidStack reqFluid = getField(recipe, "inputFluid", FluidStack.class);
                ItemStack out = getField(recipe, "output", ItemStack.class);
                int time = Math.max(20, getIntField(recipe, "processingTime", 60));
                if (reqItem == null || reqItem.isEmpty() || reqFluid == null || reqFluid.isEmpty()
                        || out == null || out.isEmpty() || !matchesWhitelist(List.of(out), FluidStack.EMPTY)) {
                    continue;
                }
                FluidTank matchedTank = null;
                for (FluidTank ft : tanks) {
                    if (ft != null && !ft.isEmpty()
                            && FluidStack.isSameFluidSameComponents(ft.getFluid(), reqFluid)
                            && ft.getFluidAmount() >= reqFluid.getAmount()) {
                        matchedTank = ft;
                        break;
                    }
                }
                if (matchedTank == null) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(Ingredient.of(reqItem.getItem())), List.of(Math.max(1, reqItem.getCount())));
                if (consumed == null) {
                    continue;
                }
                int reqFlAmt = Math.max(1, reqFluid.getAmount());
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        matchedTank.getFluidAmount() / reqFlAmt);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final FluidTank ft = matchedTank;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1600.0, Math.min(100, time), finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            ft.drain(reqFlAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Arcane Dragon Egg Forging ====================

    public static Optional<MachineDynamicMatch> matchArcaneDragonEggForging(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(IFE_MOD_ID)) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoingextra:arcane_dragon_egg_forging")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack reqItem = getField(recipe, "input", ItemStack.class);
                FluidStack reqFl1 = getField(recipe, "inputFluid1", FluidStack.class);
                FluidStack reqFl2 = getField(recipe, "inputFluid2", FluidStack.class);
                ItemStack outItem = extractOptionalItem(getFieldRaw(recipe, "output"));
                FluidStack outFluid = extractOptionalFluid(getFieldRaw(recipe, "outputFluid"));
                int time = Math.max(40, getIntField(recipe, "processingTime", 100));
                if (reqItem == null || reqItem.isEmpty() || (outItem.isEmpty() && outFluid.isEmpty())) {
                    continue;
                }
                if (!matchesWhitelist(outItem.isEmpty() ? List.of() : List.of(outItem), outFluid)) {
                    continue;
                }
                FluidTank t1 = null;
                FluidTank t2 = null;
                boolean need1 = reqFl1 != null && !reqFl1.isEmpty();
                boolean need2 = reqFl2 != null && !reqFl2.isEmpty();
                if (need1 && need2) {
                    if (matchesTank(fluidIn1, reqFl1) && matchesTank(fluidIn2, reqFl2)) {
                        t1 = fluidIn1;
                        t2 = fluidIn2;
                    } else if (matchesTank(fluidIn2, reqFl1) && matchesTank(fluidIn1, reqFl2)) {
                        t1 = fluidIn2;
                        t2 = fluidIn1;
                    } else {
                        continue;
                    }
                } else if (need1) {
                    if (matchesTank(fluidIn1, reqFl1)) {
                        t1 = fluidIn1;
                    } else if (matchesTank(fluidIn2, reqFl1)) {
                        t1 = fluidIn2;
                    } else {
                        continue;
                    }
                } else if (need2) {
                    if (matchesTank(fluidIn1, reqFl2)) {
                        t2 = fluidIn1;
                    } else if (matchesTank(fluidIn2, reqFl2)) {
                        t2 = fluidIn2;
                    } else {
                        continue;
                    }
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(Ingredient.of(reqItem.getItem())), List.of(Math.max(1, reqItem.getCount())));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                if (t1 != null && need1) {
                    maxBatch = Math.min(maxBatch, t1.getFluidAmount() / Math.max(1, reqFl1.getAmount()));
                }
                if (t2 != null && need2) {
                    maxBatch = Math.min(maxBatch, t2.getFluidAmount() / Math.max(1, reqFl2.getAmount()));
                }
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                    Optional<FluidStack> scaledFluid = outFluid.isEmpty()
                            ? Optional.empty() : Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final FluidTank ft1 = t1;
                        final FluidTank ft2 = t2;
                        final int amt1 = need1 ? reqFl1.getAmount() : 0;
                        final int amt2 = need2 ? reqFl2.getAmount() : 0;
                        final ItemStack itemCopy = outItem.copy();
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(4000.0, Math.min(120, time), finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            if (ft1 != null && amt1 > 0) {
                                ft1.drain(amt1 * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            }
                            if (ft2 != null && amt2 > 0) {
                                ft2.drain(amt2 * finalBatch, IFluidHandler.FluidAction.EXECUTE);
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

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        List<SakuraJeiRecipe> out = new ArrayList<>();
        if (ModList.get().isLoaded(IF_MOD_ID)) {
            // 1. Crusher -> Disintegrator
            Ingredient crushFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IF_CRUSHER);
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:crusher")) {
                try {
                    Recipe<?> r = holder.value();
                    Ingredient in = getField(r, "input", Ingredient.class);
                    Ingredient outIng = getField(r, "output", Ingredient.class);
                    if (in == null || in.isEmpty() || outIng == null || outIng.isEmpty()) {
                        continue;
                    }
                    ItemStack[] choices = outIng.getItems();
                    if (choices.length == 0 || choices[0].isEmpty()) {
                        continue;
                    }
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING,
                            crushFn, Optional.empty(), List.of(new SizedIngredient(in, 1)),
                            Optional.empty(), List.of(choices[0].copy()), Optional.empty(),
                            1000.0, 40, null, null
                    ).withRecipeId(holder.id()));
                } catch (Throwable ignored) {
                }
            }
            // 2. Fluid Extractor -> Phasor
            Ingredient feFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IF_FLUID_EXTRACTOR);
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:fluid_extractor")) {
                try {
                    Recipe<?> r = holder.value();
                    Ingredient in = getField(r, "input", Ingredient.class);
                    FluidStack baseFluid = getField(r, "output", FluidStack.class);
                    BlockState resState = getField(r, "result", BlockState.class);
                    float breakChance = getFloatField(r, "breakChance", 0.01F);
                    if (in == null || in.isEmpty() || baseFluid == null || baseFluid.isEmpty()) {
                        continue;
                    }
                    int yieldMult = Math.max(1, Math.min(100, Math.round(1.0F / Math.max(0.01F, breakChance))));
                    int fluidAmt = Math.min(4000, baseFluid.getAmount() * yieldMult);
                    ItemStack resItem = (resState != null && !resState.isAir() && resState.getBlock().asItem() != Items.AIR)
                            ? new ItemStack(resState.getBlock().asItem(), 1) : ItemStack.EMPTY;
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                            feFn, Optional.empty(), List.of(new SizedIngredient(in, 1)), Optional.empty(),
                            resItem.isEmpty() ? List.of() : List.of(resItem),
                            Optional.of(baseFluid.copyWithAmount(fluidAmt)),
                            800.0, 40, null, null
                    ).withRecipeId(holder.id()));
                } catch (Throwable ignored) {
                }
            }
            // 3. Dissolution Chamber -> Dreamweaver
            Ingredient dissFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IF_DISSOLUTION_CHAMBER);
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoing:dissolution_chamber")) {
                try {
                    Recipe<?> r = holder.value();
                    List<Ingredient> ins = extractIngredientList(getFieldRaw(r, "input"));
                    SizedFluidIngredient flIn = getField(r, "inputFluid", SizedFluidIngredient.class);
                    ItemStack outItem = extractOptionalItem(getFieldRaw(r, "output"));
                    FluidStack outFluid = extractOptionalFluid(getFieldRaw(r, "outputFluid"));
                    int time = Math.max(20, getIntField(r, "processingTime", 60));
                    if (outItem.isEmpty() && outFluid.isEmpty()) {
                        continue;
                    }
                    List<SizedIngredient> sizedIns = ins.stream().map(i -> new SizedIngredient(i, 1)).toList();
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                            dissFn, Optional.empty(), sizedIns,
                            (flIn != null && flIn.amount() > 0) ? Optional.of(flIn) : Optional.empty(),
                            outItem.isEmpty() ? List.of() : List.of(outItem),
                            outFluid.isEmpty() ? Optional.empty() : Optional.of(outFluid),
                            1600.0, Math.min(100, time), null, null
                    ).withRecipeId(holder.id()));
                } catch (Throwable ignored) {
                }
            }
        }
        if (ModList.get().isLoaded(IFE_MOD_ID)) {
            // 4. Industrial Foregoing Extra Infuser -> Phasor
            Ingredient infFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IFE_INFUSER);
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoingextra:infuser")) {
                try {
                    Recipe<?> r = holder.value();
                    ItemStack reqItem = getField(r, "input", ItemStack.class);
                    FluidStack reqFluid = getField(r, "inputFluid", FluidStack.class);
                    ItemStack res = getField(r, "output", ItemStack.class);
                    int time = Math.max(20, getIntField(r, "processingTime", 60));
                    if (reqItem == null || reqItem.isEmpty() || reqFluid == null || reqFluid.isEmpty() || res == null || res.isEmpty()) {
                        continue;
                    }
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                            infFn, Optional.empty(),
                            List.of(SizedIngredient.of(reqItem.getItem(), Math.max(1, reqItem.getCount()))),
                            Optional.of(SizedFluidIngredient.of(reqFluid)),
                            List.of(res.copy()), Optional.empty(),
                            1600.0, Math.min(100, time), null, null
                    ).withRecipeId(holder.id()));
                } catch (Throwable ignored) {
                }
            }
            // 5. Arcane Dragon Egg Forging -> Dreamweaver
            Ingredient eggFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IFE_ARCANE_DRAGON_EGG_FORGING);
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "industrialforegoingextra:arcane_dragon_egg_forging")) {
                try {
                    Recipe<?> r = holder.value();
                    ItemStack reqItem = getField(r, "input", ItemStack.class);
                    FluidStack reqFl1 = getField(r, "inputFluid1", FluidStack.class);
                    ItemStack outItem = extractOptionalItem(getFieldRaw(r, "output"));
                    FluidStack outFluid = extractOptionalFluid(getFieldRaw(r, "outputFluid"));
                    int time = Math.max(40, getIntField(r, "processingTime", 100));
                    if (reqItem == null || reqItem.isEmpty() || (outItem.isEmpty() && outFluid.isEmpty())) {
                        continue;
                    }
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                            eggFn, Optional.empty(),
                            List.of(SizedIngredient.of(reqItem.getItem(), Math.max(1, reqItem.getCount()))),
                            (reqFl1 != null && !reqFl1.isEmpty()) ? Optional.of(SizedFluidIngredient.of(reqFl1)) : Optional.empty(),
                            outItem.isEmpty() ? List.of() : List.of(outItem),
                            outFluid.isEmpty() ? Optional.empty() : Optional.of(outFluid),
                            4000.0, Math.min(120, time), null, null
                    ).withRecipeId(holder.id()));
                } catch (Throwable ignored) {
                }
            }
        }
        return out;
    }

    // ==================== Reflection Helpers ====================

    @Nullable
    private static Object getFieldRaw(Object obj, String fieldName) {
        try {
            Field f = obj.getClass().getField(fieldName);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static <T> T getField(Object obj, String fieldName, Class<T> cls) {
        Object val = getFieldRaw(obj, fieldName);
        return cls.isInstance(val) ? cls.cast(val) : null;
    }

    private static int getIntField(Object obj, String fieldName, int def) {
        Object val = getFieldRaw(obj, fieldName);
        return val instanceof Number n ? n.intValue() : def;
    }

    private static float getFloatField(Object obj, String fieldName, float def) {
        Object val = getFieldRaw(obj, fieldName);
        return val instanceof Number n ? n.floatValue() : def;
    }

    private static List<Ingredient> extractIngredientList(@Nullable Object raw) {
        List<Ingredient> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object elem : list) {
                if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                    out.add(ing);
                }
            }
        }
        return out;
    }

    private static ItemStack extractOptionalItem(@Nullable Object raw) {
        if (raw instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof ItemStack st && !st.isEmpty()) {
            return st.copy();
        }
        if (raw instanceof ItemStack st && !st.isEmpty()) {
            return st.copy();
        }
        return ItemStack.EMPTY;
    }

    private static FluidStack extractOptionalFluid(@Nullable Object raw) {
        if (raw instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof FluidStack fs && !fs.isEmpty()) {
            return fs.copy();
        }
        if (raw instanceof FluidStack fs && !fs.isEmpty()) {
            return fs.copy();
        }
        return FluidStack.EMPTY;
    }

    private static boolean matchesTank(@Nullable FluidTank tank, FluidStack req) {
        return tank != null && !tank.isEmpty()
                && FluidStack.isSameFluidSameComponents(tank.getFluid(), req)
                && tank.getFluidAmount() >= req.getAmount();
    }

    private static boolean matchesWhitelist(List<ItemStack> items, FluidStack fluid) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : items) {
            if (GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        return !fluid.isEmpty() && GlobalRecipeSortCache.matchesWhitelistFluidTarget(fluid, target);
    }
}
