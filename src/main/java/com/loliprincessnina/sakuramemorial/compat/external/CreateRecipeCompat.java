package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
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
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Isolated reflection-based soft-dependency adapter for Create 6.x (NeoForge 1.21.1).
 * Zero compile-time Create imports.
 */
public final class CreateRecipeCompat {

    private CreateRecipeCompat() {
    }

    // ==================== 1. Simple Processing (Pressing / Polishing / Milling / Crushing / Splashing / Haunting) ====================

    public static Optional<MachineDynamicMatch> matchSingleItemProcessing(
            Level level,
            String recipeTypeId,
            ItemStackHandler inputItems,
            int maxParallel,
            double energy,
            int defaultTicks,
            MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, recipeTypeId)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty()) {
                    continue;
                }
                List<Integer> counts = new ArrayList<>();
                for (int i = 0; i < ings.size(); i++) {
                    counts.add(1);
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
                if (consumed == null) {
                    continue;
                }
                List<ChanceOutput> outputs = extractRollableOutputs(recipe, level);
                if (outputs.isEmpty()) {
                    continue;
                }
                List<ItemStack> maxPossible = outputs.stream().map(o -> o.stack().copy()).toList();
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int duration = extractDuration(recipe, defaultTicks);
                for (int b = maxBatch; b >= 1; b--) {
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossible, b), Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                energy, duration, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> rolled = rollChanceOutputs(outputs, finalBatch, level.getRandom());
                                    if (!rolled.isEmpty()) {
                                        sink.deliver(rolled, Optional.empty());
                                    }
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 2. Deploying & Item Application (Polymerizer + Item Application Module) ====================

    public static Optional<MachineDynamicMatch> matchDeployingOrItemApplication(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getDeduplicatedDeployingAndItemApplicationRecipes(level)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.size() < 2) {
                    continue;
                }
                boolean keepHeld = Boolean.TRUE.equals(invokeNoArg(recipe, "shouldKeepHeldItem"));
                List<Ingredient> consumedIngs = keepHeld ? List.of(ings.get(0)) : List.of(ings.get(0), ings.get(1));
                List<Integer> consumedCounts = keepHeld ? List.of(1) : List.of(1, 1);

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, consumedIngs, consumedCounts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                if (keepHeld) {
                    Ingredient heldIng = ings.get(1);
                    while (maxBatch > 0 && !hasRemaining(inputItems, consumed, maxBatch, heldIng)) {
                        maxBatch--;
                    }
                }
                if (maxBatch <= 0) {
                    continue;
                }
                List<ChanceOutput> outputs = extractRollableOutputs(recipe, level);
                if (outputs.isEmpty()) {
                    continue;
                }
                List<ItemStack> maxPossible = outputs.stream().map(o -> o.stack().copy()).toList();
                for (int b = maxBatch; b >= 1; b--) {
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossible, b), Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                1200.0, 20, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> rolled = rollChanceOutputs(outputs, finalBatch, level.getRandom());
                                    if (!rolled.isEmpty()) {
                                        sink.deliver(rolled, Optional.empty());
                                    }
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    /**
     * Merges {@code create:deploying} and {@code create:item_application} recipes and deduplicates
     * entries that share identical input ingredients, {@code keepHeldItem} flag, and outputs.
     */
    private static List<RecipeHolder<?>> getDeduplicatedDeployingAndItemApplicationRecipes(Level level) {
        Map<String, RecipeHolder<?>> deduped = new LinkedHashMap<>();
        String[] typeIds = {"create:deploying", "create:item_application"};
        for (String typeId : typeIds) {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.size() < 2) {
                    continue;
                }
                List<ChanceOutput> outputs = extractRollableOutputs(recipe, level);
                if (outputs.isEmpty()) {
                    continue;
                }
                boolean keepHeld = Boolean.TRUE.equals(invokeNoArg(recipe, "shouldKeepHeldItem"));
                String key = buildDeployDedupeKey(ings, keepHeld, outputs);
                deduped.putIfAbsent(key, holder);
            }
        }
        return new ArrayList<>(deduped.values());
    }

    private static String buildDeployDedupeKey(List<Ingredient> ings, boolean keepHeld, List<ChanceOutput> outputs) {
        StringBuilder sb = new StringBuilder();
        sb.append("KH=").append(keepHeld ? '1' : '0').append("|IN=");
        for (int i = 0; i < Math.min(2, ings.size()); i++) {
            if (i > 0) {
                sb.append('+');
            }
            sb.append(ingredientSignature(ings.get(i)));
        }
        sb.append("|OUT=");
        for (int i = 0; i < outputs.size(); i++) {
            if (i > 0) {
                sb.append('+');
            }
            ChanceOutput co = outputs.get(i);
            ItemStack st = co.stack();
            sb.append(BuiltInRegistries.ITEM.getKey(st.getItem()))
                    .append('x').append(st.getCount());
            if (!st.isComponentsPatchEmpty()) {
                sb.append(st.getComponentsPatch());
            }
            sb.append('@').append(Math.round(co.chance() * 10000.0f));
        }
        return sb.toString();
    }

    private static String ingredientSignature(Ingredient ing) {
        if (ing == null || ing.isEmpty()) {
            return "EMPTY";
        }
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return ing.toString();
        }
        List<String> parts = new ArrayList<>(items.length);
        for (ItemStack st : items) {
            StringBuilder p = new StringBuilder();
            p.append(BuiltInRegistries.ITEM.getKey(st.getItem()));
            if (!st.isComponentsPatchEmpty()) {
                p.append(st.getComponentsPatch());
            }
            parts.add(p.toString());
        }
        parts.sort(String::compareTo);
        StringBuilder sb = new StringBuilder();
        if (ing.getCustomIngredient() != null) {
            sb.append(ing.getCustomIngredient().getClass().getName()).append(':');
        }
        sb.append(String.join(",", parts));
        return sb.toString();
    }

    // ==================== 3. Filling (Bottling Station) & Emptying (Vacuum Station) ====================

    public static Optional<MachineDynamicMatch> matchFilling(
            Level level,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (inputFluidTank == null || inputFluidTank.isEmpty()) {
            return Optional.empty();
        }
        try {
            FluidStack tankFluid = inputFluidTank.getFluid();
            for (RecipeHolder<?> holder : getRecipes(level, "create:filling")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                List<SizedFluidIngredient> flIngs = extractFluidIngredients(recipe);
                if (ings.isEmpty() || flIngs.isEmpty()) {
                    continue;
                }
                SizedFluidIngredient reqFl = flIngs.getFirst();
                if (!reqFl.test(tankFluid) || tankFluid.getAmount() < reqFl.amount()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ings.getFirst()), List.of(1));
                if (consumed == null) {
                    continue;
                }
                List<ChanceOutput> outputs = extractRollableOutputs(recipe, level);
                if (outputs.isEmpty()) {
                    continue;
                }
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        tankFluid.getAmount() / Math.max(1, reqFl.amount())
                );
                List<ItemStack> maxPossible = outputs.stream().map(o -> o.stack().copy()).toList();
                for (int b = maxBatch; b >= 1; b--) {
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossible, b), Optional.empty())) {
                        final int finalBatch = b;
                        final int flAmt = reqFl.amount();
                        return Optional.of(new MachineDynamicMatch(
                                400.0, 20, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    inputFluidTank.drain(flAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                    List<ItemStack> rolled = rollChanceOutputs(outputs, finalBatch, level.getRandom());
                                    if (!rolled.isEmpty()) {
                                        sink.deliver(rolled, Optional.empty());
                                    }
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchEmptying(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:emptying")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (ings.isEmpty() || flOuts.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ings.getFirst()), List.of(1));
                if (consumed == null) {
                    continue;
                }
                List<ChanceOutput> outputs = extractRollableOutputs(recipe, level);
                FluidStack singleFluid = flOuts.getFirst().copy();
                List<ItemStack> maxPossible = outputs.stream().map(o -> o.stack().copy()).toList();
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    FluidStack scaledFl = singleFluid.copyWithAmount(singleFluid.getAmount() * b);
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossible, b), Optional.of(scaledFl))) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                400.0, 20, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> rolled = rollChanceOutputs(outputs, finalBatch, level.getRandom());
                                    sink.deliver(rolled, Optional.of(singleFluid.copyWithAmount(singleFluid.getAmount() * finalBatch)));
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectEmptyingJeiRecipes(Level level) {
        List<SakuraJeiRecipe> list = new ArrayList<>();
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:emptying")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (ings.isEmpty() || flOuts.isEmpty()) {
                    continue;
                }
                List<ItemStack> itemOuts = extractRollableOutputs(recipe, level).stream().map(o -> o.stack().copy()).toList();
                list.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_VACUUM_STATION,
                        SakuraMachineMode.VACUUM,
                        Ingredient.EMPTY,
                        Optional.empty(),
                        List.of(new SizedIngredient(ings.getFirst(), 1)),
                        Optional.empty(),
                        itemOuts,
                        Optional.of(flOuts.getFirst().copy()),
                        400.0, 20, null, null
                ).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    // ==================== 4. Compacting & Mixing (Dreamweaver, strict heat level, no downgrade) ====================

    public static Optional<MachineDynamicMatch> matchBasinRecipe(
            Level level,
            String recipeTypeId,
            String requiredHeatName, // "NONE", "HEATED", "SUPERHEATED"
            boolean deduplicatePacking,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, recipeTypeId)) {
                Recipe<?> recipe = holder.value();
                if (!requiredHeatName.equals(extractHeatName(recipe))) {
                    continue;
                }
                if (deduplicatePacking && isDuplicateVanillaPacking(level, recipe)) {
                    continue;
                }
                List<Ingredient> ings = recipe.getIngredients();
                List<Integer> counts = new ArrayList<>();
                for (int i = 0; i < ings.size(); i++) {
                    counts.add(1);
                }
                List<SizedFluidIngredient> flIngs = extractFluidIngredients(recipe);
                if (flIngs.size() > 2) {
                    continue;
                }
                int[] consumed = ings.isEmpty()
                        ? new int[inputItems.getSlots()]
                        : MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
                if (consumed == null) {
                    continue;
                }
                int[] fluidAssign = new int[flIngs.size()];
                int maxFluidBatch = maxParallel;
                boolean fluidsOk = true;
                for (int i = 0; i < flIngs.size(); i++) {
                    SizedFluidIngredient req = flIngs.get(i);
                    if (fluidIn1 != null && !fluidIn1.isEmpty() && req.test(fluidIn1.getFluid()) && fluidIn1.getFluidAmount() >= req.amount()) {
                        fluidAssign[i] = 1;
                        maxFluidBatch = Math.min(maxFluidBatch, fluidIn1.getFluidAmount() / Math.max(1, req.amount()));
                    } else if (fluidIn2 != null && !fluidIn2.isEmpty() && req.test(fluidIn2.getFluid()) && fluidIn2.getFluidAmount() >= req.amount()) {
                        fluidAssign[i] = 2;
                        maxFluidBatch = Math.min(maxFluidBatch, fluidIn2.getFluidAmount() / Math.max(1, req.amount()));
                    } else {
                        fluidsOk = false;
                        break;
                    }
                }
                if (!fluidsOk) {
                    continue;
                }

                List<ChanceOutput> itemOuts = extractRollableOutputs(recipe, level);
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (itemOuts.isEmpty() && flOuts.isEmpty()) {
                    continue;
                }
                int maxItemBatch = ings.isEmpty() ? maxParallel : MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int maxBatch = Math.min(maxItemBatch, maxFluidBatch);
                List<ItemStack> maxPossibleItems = itemOuts.stream().map(o -> o.stack().copy()).toList();
                double energy = switch (requiredHeatName) {
                    case "SUPERHEATED" -> 8000.0;
                    case "HEATED" -> 4000.0;
                    default -> 2000.0;
                };
                int duration = extractDuration(recipe, 40);

                for (int b = maxBatch; b >= 1; b--) {
                    List<FluidStack> scaledFl = scaleFluids(flOuts, b);
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossibleItems, b), scaledFl, List.of())) {
                        final int finalBatch = b;
                        final List<FluidStack> flOutCopy = flOuts.stream().map(FluidStack::copy).toList();
                        return Optional.of(new MachineDynamicMatch(
                                energy, duration, finalBatch,
                                () -> {
                                    if (!ings.isEmpty()) {
                                        MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    }
                                    for (int i = 0; i < flIngs.size(); i++) {
                                        int amt = flIngs.get(i).amount() * finalBatch;
                                        if (fluidAssign[i] == 1 && fluidIn1 != null) {
                                            fluidIn1.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                        } else if (fluidAssign[i] == 2 && fluidIn2 != null) {
                                            fluidIn2.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                        }
                                    }
                                    List<ItemStack> rolled = rollChanceOutputs(itemOuts, finalBatch, level.getRandom());
                                    sink.deliver(rolled, scaleFluids(flOutCopy, finalBatch), List.of());
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectCompactingJeiRecipes(Level level) {
        List<SakuraJeiRecipe> out = new ArrayList<>();
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:compacting")) {
                Recipe<?> recipe = holder.value();
                if (isDuplicateVanillaPacking(level, recipe)) {
                    continue;
                }
                String heat = extractHeatName(recipe);
                ResourceLocation group = switch (heat) {
                    case "SUPERHEATED" -> ModuleRecipeGroups.CREATE_COMPACTING_SUPERHEATED;
                    case "HEATED" -> ModuleRecipeGroups.CREATE_COMPACTING_HEATED;
                    default -> ModuleRecipeGroups.CREATE_COMPACTING;
                };
                List<SizedIngredient> itemIns = mergeIngredients(recipe.getIngredients());
                List<SizedFluidIngredient> flIns = extractFluidIngredients(recipe);
                List<ChanceOutput> rollables = extractRollableOutputs(recipe, level);
                List<ItemStack> itemOuts = rollables.stream().map(o -> o.stack().copy()).toList();
                List<Float> chances = rollables.stream().map(ChanceOutput::chance).toList();
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (itemOuts.isEmpty() && flOuts.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        ModuleRecipeGroups.ingredientOf(group),
                        Optional.empty(),
                        itemIns,
                        flIns.isEmpty() ? Optional.empty() : Optional.of(flIns.getFirst()),
                        itemOuts,
                        flOuts.isEmpty() ? Optional.empty() : Optional.of(flOuts.getFirst().copy()),
                        "SUPERHEATED".equals(heat) ? 8000.0 : ("HEATED".equals(heat) ? 4000.0 : 2000.0),
                        extractDuration(recipe, 40),
                        null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    // ==================== 5. Mechanical Crafting (Fusion Core, summed identical ingredients) ====================

    public static Optional<MachineDynamicMatch> matchMechanicalCrafting(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:mechanical_crafting")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> nonEmpty = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
                if (nonEmpty.isEmpty()) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> merged = mergeIngredients(nonEmpty);
                List<Ingredient> ings = merged.stream().map(SizedIngredient::ingredient).toList();
                List<Integer> counts = merged.stream().map(SizedIngredient::count).toList();
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                4000.0, 60, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(out), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 6. Sequenced Assembly (Dreamweaver, <=2 fluids, merged loops, weighted output pool) ====================

    public static Optional<MachineDynamicMatch> matchSequencedAssembly(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:sequenced_assembly")) {
                ParsedSequenced parsed = parseSequencedAssembly(holder.value(), level);
                if (parsed == null) {
                    continue;
                }
                List<Ingredient> ings = parsed.consumedItems().stream().map(SizedIngredient::ingredient).toList();
                List<Integer> counts = parsed.consumedItems().stream().map(SizedIngredient::count).toList();
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
                if (consumed == null) {
                    continue;
                }
                int[] fluidAssign = new int[parsed.fluidInputs().size()];
                int maxFluidBatch = maxParallel;
                boolean fluidsOk = true;
                for (int i = 0; i < parsed.fluidInputs().size(); i++) {
                    SizedFluidIngredient req = parsed.fluidInputs().get(i);
                    if (fluidIn1 != null && !fluidIn1.isEmpty() && req.test(fluidIn1.getFluid()) && fluidIn1.getFluidAmount() >= req.amount()) {
                        fluidAssign[i] = 1;
                        maxFluidBatch = Math.min(maxFluidBatch, fluidIn1.getFluidAmount() / Math.max(1, req.amount()));
                    } else if (fluidIn2 != null && !fluidIn2.isEmpty() && req.test(fluidIn2.getFluid()) && fluidIn2.getFluidAmount() >= req.amount()) {
                        fluidAssign[i] = 2;
                        maxFluidBatch = Math.min(maxFluidBatch, fluidIn2.getFluidAmount() / Math.max(1, req.amount()));
                    } else {
                        fluidsOk = false;
                        break;
                    }
                }
                if (!fluidsOk) {
                    continue;
                }
                int maxBatch = Math.min(MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel), maxFluidBatch);
                for (Ingredient unconsumed : parsed.unconsumedItems()) {
                    while (maxBatch > 0 && !hasRemaining(inputItems, consumed, maxBatch, unconsumed)) {
                        maxBatch--;
                    }
                }
                if (maxBatch <= 0) {
                    continue;
                }
                // Check fit against worst-case largest stack in result pool
                ItemStack primarySample = parsed.resultPool().getFirst().stack().copy();
                for (int b = maxBatch; b >= 1; b--) {
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(List.of(primarySample), b), List.of(), List.of())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                4000.0 * Math.max(1, parsed.loops()), 40 * Math.max(1, parsed.loops()), finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    for (int i = 0; i < parsed.fluidInputs().size(); i++) {
                                        int amt = parsed.fluidInputs().get(i).amount() * finalBatch;
                                        if (fluidAssign[i] == 1 && fluidIn1 != null) {
                                            fluidIn1.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                        } else if (fluidAssign[i] == 2 && fluidIn2 != null) {
                                            fluidIn2.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                        }
                                    }
                                    List<ItemStack> rolled = rollWeightedPool(parsed.resultPool(), finalBatch, level.getRandom());
                                    if (!rolled.isEmpty()) {
                                        sink.deliver(rolled, List.of(), List.of());
                                    }
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectSequencedAssemblyJeiRecipes(Level level) {
        List<SakuraJeiRecipe> out = new ArrayList<>();
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:sequenced_assembly")) {
                ParsedSequenced parsed = parseSequencedAssembly(holder.value(), level);
                if (parsed == null) {
                    continue;
                }
                List<SizedIngredient> allIns = new ArrayList<>(parsed.consumedItems());
                for (Ingredient un : parsed.unconsumedItems()) {
                    allIns.add(new SizedIngredient(un, 1));
                }
                List<ItemStack> outs = parsed.resultPool().stream().map(o -> o.stack().copy()).toList();
                float totalWeight = 0.0F;
                for (ChanceOutput co : parsed.resultPool()) {
                    totalWeight += co.chance();
                }
                final float denom = totalWeight > 0.0F ? totalWeight : 1.0F;
                List<Float> chances = parsed.resultPool().size() <= 1
                        ? List.of(1.0F)
                        : parsed.resultPool().stream().map(o -> o.chance() / denom).toList();
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.CREATE_SEQUENCED_ASSEMBLY),
                        Optional.empty(),
                        allIns,
                        parsed.fluidInputs().isEmpty() ? Optional.empty() : Optional.of(parsed.fluidInputs().getFirst()),
                        outs,
                        Optional.empty(),
                        4000.0 * Math.max(1, parsed.loops()),
                        40 * Math.max(1, parsed.loops()),
                        null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /**
     * Collects all remaining Create processing recipes (pressing, polishing, mixing, milling, crushing,
     * splashing, haunting, deploying, item_application, mechanical_crafting, filling, emptying)
     * directly into Sakura Memorial machine JEI categories with per-output probabilities.
     */
    public static List<SakuraJeiRecipe> collectOtherCreateJeiRecipes(Level level) {
        List<SakuraJeiRecipe> out = new ArrayList<>();
        collectCreateSimple(level, "create:pressing", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE, ModuleRecipeGroups.PLATE_MOLD, 1000.0, 40, out);
        collectCreateSimple(level, "create:sandpaper_polishing", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_POLISHING, 1000.0, 40, out);
        collectCreateSimple(level, "create:milling", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_MILLING, 1200.0, 40, out);
        collectCreateSimple(level, "create:crushing", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_CRUSHING, 2000.0, 50, out);
        collectCreateSimple(level, "create:splashing", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_SPLASHING, 1000.0, 40, out);
        collectCreateSimple(level, "create:haunting", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_HAUNTING, 1000.0, 40, out);
        collectDeployingAndItemApplicationJeiRecipes(level, out);
        collectCreateSimple(level, "create:mechanical_crafting", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING, ModuleRecipeGroups.CREATE_MECHANICAL_CRAFTING, 4000.0, 60, out);
        collectCreateSimple(level, "create:filling", SakuraMachineType.SAKURA_BOTTLING_STATION, SakuraMachineMode.BOTTLING, null, 1000.0, 30, out);
        collectCreateSimple(level, "create:emptying", SakuraMachineType.SAKURA_VACUUM_STATION, SakuraMachineMode.VACUUM, null, 1000.0, 30, out);

        // Mixing (routes by heat requirement)
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "create:mixing")) {
                Recipe<?> recipe = holder.value();
                String heat = extractHeatName(recipe);
                ResourceLocation group = switch (heat) {
                    case "SUPERHEATED" -> ModuleRecipeGroups.CREATE_MIXING_SUPERHEATED;
                    case "HEATED" -> ModuleRecipeGroups.CREATE_MIXING_HEATED;
                    default -> ModuleRecipeGroups.CREATE_MIXING;
                };
                List<SizedIngredient> itemIns = mergeIngredients(recipe.getIngredients());
                List<SizedFluidIngredient> flIns = extractFluidIngredients(recipe);
                List<ChanceOutput> rollables = extractRollableOutputs(recipe, level);
                List<ItemStack> itemOuts = rollables.stream().map(o -> o.stack().copy()).toList();
                List<Float> chances = rollables.stream().map(ChanceOutput::chance).toList();
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (itemOuts.isEmpty() && flOuts.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        ModuleRecipeGroups.ingredientOf(group),
                        Optional.empty(),
                        itemIns,
                        flIns.isEmpty() ? Optional.empty() : Optional.of(flIns.getFirst()),
                        itemOuts,
                        flOuts.isEmpty() ? Optional.empty() : Optional.of(flOuts.getFirst().copy()),
                        "SUPERHEATED".equals(heat) ? 8000.0 : ("HEATED".equals(heat) ? 4000.0 : 2000.0),
                        extractDuration(recipe, 40),
                        null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void collectDeployingAndItemApplicationJeiRecipes(Level level, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.CREATE_ITEM_APPLICATION);
        try {
            for (RecipeHolder<?> holder : getDeduplicatedDeployingAndItemApplicationRecipes(level)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.size() < 2) {
                    continue;
                }
                List<SizedIngredient> itemIns = List.of(
                        new SizedIngredient(ings.get(0), 1),
                        new SizedIngredient(ings.get(1), 1)
                );
                List<ChanceOutput> rollables = extractRollableOutputs(recipe, level);
                if (rollables.isEmpty()) {
                    continue;
                }
                List<ItemStack> itemOuts = rollables.stream().map(o -> o.stack().copy()).toList();
                List<Float> chances = rollables.stream().map(ChanceOutput::chance).toList();
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER,
                        SakuraMachineMode.POLYMERIZE,
                        fn,
                        Optional.empty(),
                        itemIns,
                        Optional.empty(),
                        itemOuts,
                        Optional.empty(),
                        1200.0,
                        20,
                        null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectCreateSimple(
            Level level,
            String recipeTypeId,
            SakuraMachineType machine,
            SakuraMachineMode mode,
            @Nullable ResourceLocation moduleGroup,
            double energy,
            int defaultTicks,
            List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = moduleGroup != null ? ModuleRecipeGroups.ingredientOf(moduleGroup) : Ingredient.EMPTY;
        try {
            for (RecipeHolder<?> holder : getRecipes(level, recipeTypeId)) {
                Recipe<?> recipe = holder.value();
                List<SizedIngredient> itemIns = mergeIngredients(recipe.getIngredients());
                List<SizedFluidIngredient> flIns = extractFluidIngredients(recipe);
                List<ChanceOutput> rollables = extractRollableOutputs(recipe, level);
                List<ItemStack> itemOuts = rollables.stream().map(o -> o.stack().copy()).toList();
                List<Float> chances = rollables.stream().map(ChanceOutput::chance).toList();
                List<FluidStack> flOuts = extractFluidResults(recipe);
                if (itemOuts.isEmpty() && flOuts.isEmpty()) {
                    continue;
                }
                if (itemIns.isEmpty() && flIns.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        machine,
                        mode,
                        fn,
                        Optional.empty(),
                        itemIns,
                        flIns.isEmpty() ? Optional.empty() : Optional.of(flIns.getFirst()),
                        itemOuts,
                        flOuts.isEmpty() ? Optional.empty() : Optional.of(flOuts.getFirst().copy()),
                        energy,
                        extractDuration(recipe, defaultTicks),
                        null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private record ParsedSequenced(
            int loops,
            List<SizedIngredient> consumedItems,
            List<Ingredient> unconsumedItems,
            List<SizedFluidIngredient> fluidInputs,
            List<ChanceOutput> resultPool
    ) {}

    @Nullable
    private static ParsedSequenced parseSequencedAssembly(Recipe<?> recipe, Level level) {
        try {
            Object baseIngObj = invokeNoArg(recipe, "getIngredient");
            Object loopsObj = invokeNoArg(recipe, "getLoops");
            Object seqObj = invokeNoArg(recipe, "getSequence");
            if (!(baseIngObj instanceof Ingredient baseIng) || baseIng.isEmpty() || !(seqObj instanceof List<?> seq)) {
                return null;
            }
            int loops = (loopsObj instanceof Number n && n.intValue() > 0) ? n.intValue() : 1;

            List<Ingredient> consumedFlat = new ArrayList<>();
            consumedFlat.add(baseIng);
            List<Ingredient> unconsumed = new ArrayList<>();
            Map<String, SizedFluidIngredient> mergedFluids = new LinkedHashMap<>();

            for (Object stepObj : seq) {
                Object subRecipeObj = invokeNoArg(stepObj, "getRecipe");
                if (!(subRecipeObj instanceof Recipe<?> subRecipe)) {
                    continue;
                }
                boolean keepHeld = Boolean.TRUE.equals(invokeNoArg(subRecipe, "shouldKeepHeldItem"));
                List<Ingredient> stepIngs = subRecipe.getIngredients();
                // Index 0 is the transitional item; index >= 1 are step materials
                for (int i = 1; i < stepIngs.size(); i++) {
                    Ingredient extra = stepIngs.get(i);
                    if (extra.isEmpty()) {
                        continue;
                    }
                    if (keepHeld) {
                        unconsumed.add(extra);
                    } else {
                        for (int l = 0; l < loops; l++) {
                            consumedFlat.add(extra);
                        }
                    }
                }
                for (SizedFluidIngredient fl : extractFluidIngredients(subRecipe)) {
                    FluidStack[] matches = fl.getFluids();
                    String key = matches.length > 0 ? BuiltInRegistries.FLUID.getKey(matches[0].getFluid()).toString() : fl.toString();
                    int totalAmt = fl.amount() * loops;
                    SizedFluidIngredient prev = mergedFluids.get(key);
                    if (prev != null) {
                        mergedFluids.put(key, new SizedFluidIngredient(prev.ingredient(), prev.amount() + totalAmt));
                    } else {
                        mergedFluids.put(key, new SizedFluidIngredient(fl.ingredient(), totalAmt));
                    }
                }
            }

            // Filter out recipes requiring > 2 distinct fluids
            if (mergedFluids.size() > 2) {
                return null;
            }

            // Extract resultPool (weighted ProcessingOutput list)
            List<ChanceOutput> pool = new ArrayList<>();
            Field poolField = recipe.getClass().getField("resultPool");
            Object poolObj = poolField.get(recipe);
            if (poolObj instanceof List<?> list) {
                for (Object elem : list) {
                    Object stackObj = invokeNoArg(elem, "getStack");
                    Object chanceObj = invokeNoArg(elem, "getChance");
                    if (stackObj instanceof ItemStack st && !st.isEmpty()) {
                        float w = (chanceObj instanceof Number n) ? n.floatValue() : 1.0f;
                        pool.add(new ChanceOutput(st.copy(), Math.max(0.0001f, w)));
                    }
                }
            }
            if (pool.isEmpty()) {
                ItemStack fallback = recipe.getResultItem(level.registryAccess());
                if (!fallback.isEmpty()) {
                    pool.add(new ChanceOutput(fallback.copy(), 1.0f));
                }
            }
            if (pool.isEmpty()) {
                return null;
            }
            return new ParsedSequenced(loops, mergeIngredients(consumedFlat), unconsumed,
                    new ArrayList<>(mergedFluids.values()), pool);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ==================== Shared Helpers ====================

    private record ChanceOutput(ItemStack stack, float chance) {}

    private static boolean isDuplicateVanillaPacking(Level level, Recipe<?> compactingRecipe) {
        try {
            List<Ingredient> ings = compactingRecipe.getIngredients();
            if (ings.size() != 4 && ings.size() != 9) {
                return false;
            }
            if (!extractFluidIngredients(compactingRecipe).isEmpty() || !extractFluidResults(compactingRecipe).isEmpty()) {
                return false;
            }
            ItemStack[] first = ings.getFirst().getItems();
            if (first.length == 0) {
                return false;
            }
            ItemStack sample = first[0];
            for (Ingredient ing : ings) {
                if (!ing.test(sample)) {
                    return false;
                }
            }
            int side = (ings.size() == 4) ? 2 : 3;
            List<ItemStack> grid = new ArrayList<>(ings.size());
            for (int i = 0; i < ings.size(); i++) {
                grid.add(sample.copyWithCount(1));
            }
            CraftingInput craftingIn = CraftingInput.of(side, side, grid);
            return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, craftingIn, level).isPresent();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static List<SizedIngredient> mergeIngredients(List<Ingredient> flat) {
        Map<String, Ingredient> ingByKey = new LinkedHashMap<>();
        Map<String, Integer> countByKey = new LinkedHashMap<>();
        for (Ingredient ing : flat) {
            if (ing.isEmpty()) {
                continue;
            }
            ItemStack[] items = ing.getItems();
            String key;
            if (items.length > 0) {
                StringBuilder sb = new StringBuilder();
                if (ing.getCustomIngredient() != null) {
                    sb.append(ing.getCustomIngredient().getClass().getName()).append('|');
                }
                sb.append(items.length);
                for (ItemStack st : items) {
                    sb.append('|').append(BuiltInRegistries.ITEM.getKey(st.getItem()));
                    if (!st.isComponentsPatchEmpty()) {
                        sb.append(st.getComponentsPatch().toString());
                    }
                }
                key = sb.toString();
            } else {
                key = ing.toString();
            }
            ingByKey.putIfAbsent(key, ing);
            countByKey.merge(key, 1, Integer::sum);
        }
        List<SizedIngredient> res = new ArrayList<>();
        for (Map.Entry<String, Ingredient> e : ingByKey.entrySet()) {
            res.add(new SizedIngredient(e.getValue(), countByKey.get(e.getKey())));
        }
        return res;
    }

    private static List<ChanceOutput> extractRollableOutputs(Recipe<?> recipe, Level level) {
        List<ChanceOutput> out = new ArrayList<>();
        Object rollables = invokeNoArg(recipe, "getRollableResults");
        if (rollables instanceof List<?> list && !list.isEmpty()) {
            for (Object elem : list) {
                Object st = invokeNoArg(elem, "getStack");
                Object ch = invokeNoArg(elem, "getChance");
                if (st instanceof ItemStack stack && !stack.isEmpty()) {
                    float chance = (ch instanceof Number n) ? n.floatValue() : 1.0f;
                    out.add(new ChanceOutput(stack.copy(), chance));
                }
            }
        }
        if (out.isEmpty()) {
            ItemStack fallback = recipe.getResultItem(level.registryAccess());
            if (!fallback.isEmpty()) {
                out.add(new ChanceOutput(fallback.copy(), 1.0f));
            }
        }
        return out;
    }

    private static List<ItemStack> rollChanceOutputs(List<ChanceOutput> outputs, int batch, RandomSource random) {
        List<ItemStack> result = new ArrayList<>();
        for (ChanceOutput co : outputs) {
            if (co.chance() >= 1.0f) {
                result.addAll(MachineDynamicMatch.scaleOutputs(List.of(co.stack()), batch));
            } else if (co.chance() > 0.0f) {
                int procs = 0;
                for (int i = 0; i < batch; i++) {
                    if (random.nextFloat() < co.chance()) {
                        procs++;
                    }
                }
                if (procs > 0) {
                    result.addAll(MachineDynamicMatch.scaleOutputs(List.of(co.stack()), procs));
                }
            }
        }
        return result;
    }

    private static List<ItemStack> rollWeightedPool(List<ChanceOutput> pool, int batch, RandomSource random) {
        float totalWeight = 0.0f;
        for (ChanceOutput co : pool) {
            totalWeight += co.chance();
        }
        if (totalWeight <= 0.0f) {
            return List.of();
        }
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        for (int b = 0; b < batch; b++) {
            float r = random.nextFloat() * totalWeight;
            int chosen = pool.size() - 1;
            for (int i = 0; i < pool.size(); i++) {
                r -= pool.get(i).chance();
                if (r <= 0.0f) {
                    chosen = i;
                    break;
                }
            }
            counts.merge(chosen, 1, Integer::sum);
        }
        List<ItemStack> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : counts.entrySet()) {
            out.addAll(MachineDynamicMatch.scaleOutputs(List.of(pool.get(e.getKey()).stack()), e.getValue()));
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static List<SizedFluidIngredient> extractFluidIngredients(Recipe<?> recipe) {
        Object o = invokeNoArg(recipe, "getFluidIngredients");
        return (o instanceof List<?> list) ? (List<SizedFluidIngredient>) list : List.of();
    }

    @SuppressWarnings("unchecked")
    private static List<FluidStack> extractFluidResults(Recipe<?> recipe) {
        Object o = invokeNoArg(recipe, "getFluidResults");
        return (o instanceof List<?> list) ? (List<FluidStack>) list : List.of();
    }

    private static String extractHeatName(Recipe<?> recipe) {
        Object h = invokeNoArg(recipe, "getRequiredHeat");
        if (h instanceof Enum<?> e) {
            return e.name();
        }
        return "NONE";
    }

    private static int extractDuration(Recipe<?> recipe, int fallback) {
        Object d = invokeNoArg(recipe, "getProcessingDuration");
        if (d instanceof Number n && n.intValue() > 0) {
            return n.intValue();
        }
        return fallback;
    }

    private static List<FluidStack> scaleFluids(List<FluidStack> fluids, int batch) {
        if (fluids.isEmpty()) {
            return List.of();
        }
        List<FluidStack> res = new ArrayList<>(fluids.size());
        for (FluidStack f : fluids) {
            res.add(f.copyWithAmount(f.getAmount() * batch));
        }
        return res;
    }

    private static boolean hasRemaining(ItemStackHandler inv, int[] consumed, int batch, Ingredient ing) {
        for (int i = 0; i < inv.getSlots(); i++) {
            int rem = inv.getStackInSlot(i).getCount() - consumed[i] * batch;
            if (rem > 0 && ing.test(inv.getStackInSlot(i))) {
                return true;
            }
        }
        return false;
    }

    private static Collection<? extends RecipeHolder<?>> getRecipes(Level level, String typeId) {
        return com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId);
    }

    private static Object invokeNoArg(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
