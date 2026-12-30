package com.sakurarina.sakuramemorial.compat.external;

import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for Powah Energizing Orb recipes (powah:energizing)
 * used by Sakura Refluentor with the Energizing Orb Module.
 */
public final class PowahRecipeCompat {

    private static final ResourceLocation ENERGIZING_TYPE_ID = ResourceLocation.parse("powah:energizing");

    private PowahRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchEnergizing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (RecipeHolder<?> holder : com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ENERGIZING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ingredients = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (!ing.isEmpty()) {
                        ingredients.add(ing);
                        counts.add(1);
                    }
                }
                if (ingredients.isEmpty()) {
                    continue;
                }
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 5000.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                80,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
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

    private static double extractEnergy(Recipe<?> recipe, double fallback) {
        for (String methodName : List.of("getEnergy", "energy")) {
            try {
                Method m = recipe.getClass().getMethod(methodName);
                Object res = m.invoke(recipe);
                if (res instanceof Number n && n.doubleValue() > 0) {
                    return Math.max(500.0, n.doubleValue() / 2.0);
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.POWAH_ENERGIZING);
        for (RecipeHolder<?> holder : com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ENERGIZING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> inputs = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (!ing.isEmpty()) {
                        inputs.add(new SizedIngredient(ing, 1));
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (inputs.isEmpty() || out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR,
                        SakuraMachineMode.POWAH_ENERGIZING,
                        module,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 5000.0),
                        80,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }
}
