package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Occultism (occultism) recipe adapter (zero compile-time dependency).
 * Supports Crushing, Crystallizing, Spirit Fire, Item-Crafting Rituals, and Dimensional Mineshaft Mining.
 */
public final class OccultismRecipeCompat {

    public static final String MOD_ID = "occultism";

    private OccultismRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Single-Input Recipes (Crushing, Crystallize, Spirit Fire, Miner) ====================

    public static Optional<MachineDynamicMatch> matchSingleInput(
            Level level, String recipeTypeId, double energyCost, int baseTime,
            ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                NonNullList<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty() || ings.get(0).isEmpty()) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out == null || out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(out)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ings.get(0)), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(energyCost, baseTime, finalBatch, () -> {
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

    // ==================== Ritual Recipes (Activation Item + Bowl Ingredients -> Result Item) ====================

    public static Optional<MachineDynamicMatch> matchRitual(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "occultism:ritual")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractRitualItemOutput(level, recipe);
                if (out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(out)) {
                    continue;
                }
                List<Ingredient> allIngs = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                Object actObj = invokeNoArg(recipe, "getActivationItem");
                if (actObj instanceof Ingredient act && !act.isEmpty()) {
                    allIngs.add(act);
                    counts.add(1);
                }
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        allIngs.add(ing);
                        counts.add(1);
                    }
                }
                if (allIngs.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, allIngs, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(3200.0, 60, finalBatch, () -> {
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

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectSingleInputJeiRecipes(
            Level level, String recipeTypeId, ResourceLocation group,
            SakuraMachineType machine, SakuraMachineMode mode, double energy, int time
    ) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                NonNullList<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty() || ings.get(0).isEmpty()) continue;
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out == null || out.isEmpty()) continue;
                results.add(new SakuraJeiRecipe(
                        machine, mode, fn, Optional.empty(),
                        List.of(new SizedIngredient(ings.get(0), 1)),
                        Optional.empty(), List.of(out.copy()), Optional.empty(),
                        energy, time, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectRitualJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.OCCULTISM_RITUAL);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "occultism:ritual")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractRitualItemOutput(level, recipe);
                if (out.isEmpty()) continue;
                List<SizedIngredient> inputs = new ArrayList<>();
                Object actObj = invokeNoArg(recipe, "getActivationItem");
                if (actObj instanceof Ingredient act && !act.isEmpty()) {
                    inputs.add(new SizedIngredient(act, 1));
                }
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        inputs.add(new SizedIngredient(ing, 1));
                    }
                }
                if (inputs.isEmpty()) continue;
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING,
                        fn, Optional.empty(), inputs, Optional.empty(),
                        List.of(out.copy()), Optional.empty(),
                        3200.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Helpers ====================

    private static ItemStack extractRitualItemOutput(Level level, Recipe<?> recipe) {
        ItemStack out = recipe.getResultItem(level.registryAccess());
        if (out == null || out.isEmpty()) {
            return ItemStack.EMPTY;
        }
        // Skip entity-summon-only rituals whose result is a ritual_dummy placeholder
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(out.getItem());
        if ("occultism".equals(itemId.getNamespace()) && itemId.getPath().startsWith("ritual_dummy/")) {
            return ItemStack.EMPTY;
        }
        return out.copy();
    }

    private static boolean matchesWhitelist(ItemStack out) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        return target == null || target.isEmpty() || GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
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
