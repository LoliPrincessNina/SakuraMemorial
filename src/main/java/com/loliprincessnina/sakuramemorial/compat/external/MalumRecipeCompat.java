package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Malum (malum) recipe adapter (zero compile-time dependency).
 * Supports Spirit Infusion (Spirit Altar), Runeworking (Runic Workbench),
 * Spirit Focusing (Spirit Crucible), Void Favor (Weeping Well / Void Conduit),
 * and Unchained Transmutation.
 */
public final class MalumRecipeCompat {

    public static final String MOD_ID = "malum";

    private MalumRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Spirit Infusion (Spirit Altar) ====================

    public static Optional<MachineDynamicMatch> matchSpiritInfusion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "malum:spirit_infusion")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractItemStackField(recipe, "result");
                if (out.isEmpty() || !matchesWhitelist(out)) continue;

                List<Ingredient> ings = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                addSizedInput(readField(recipe, "input"), ings, cnts);
                Object extras = readField(recipe, "extraInputs");
                if (extras instanceof List<?> list) {
                    for (Object o : list) addSizedInput(o, ings, cnts);
                }
                addSpiritInputs(readField(recipe, "spirits"), ings, cnts);
                if (ings.isEmpty()) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                if (consumed == null) continue;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(2400.0, 60, finalBatch, () -> {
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

    // ==================== Runeworking (Runic Workbench) ====================

    public static Optional<MachineDynamicMatch> matchRuneworking(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "malum:runeworking")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractResult(level, recipe);
                if (out.isEmpty() || !matchesWhitelist(out)) continue;

                List<Ingredient> ings = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                addSizedInput(readField(recipe, "input"), ings, cnts);
                addSizedInput(readField(recipe, "secondaryInput"), ings, cnts);
                if (ings.isEmpty()) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                if (consumed == null) continue;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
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

    // ==================== Spirit Focusing (Spirit Crucible) ====================

    public static Optional<MachineDynamicMatch> matchSpiritFocusing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "malum:spirit_focusing")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractItemStackField(recipe, "output");
                if (out.isEmpty() || !matchesWhitelist(out)) continue;

                List<Ingredient> ings = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                addSizedInput(readField(recipe, "input"), ings, cnts);
                addSpiritInputs(readField(recipe, "spirits"), ings, cnts);
                if (ings.isEmpty()) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                if (consumed == null) continue;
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

    // ==================== Single-Input Recipes (Void Favor & Unchained Transmutation) ====================

    public static Optional<MachineDynamicMatch> matchSingleInput(
            Level level, String recipeTypeId, String inputField, String outputField,
            double energy, int time, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = extractItemStackField(recipe, outputField);
                if (out.isEmpty()) out = extractResult(level, recipe);
                if (out.isEmpty() || !matchesWhitelist(out)) continue;

                List<Ingredient> ings = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                addSizedInput(readField(recipe, inputField), ings, cnts);
                if (ings.isEmpty()) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, cnts);
                if (consumed == null) continue;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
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

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> all = new ArrayList<>();
        all.addAll(collectJeiRecipesForType(level, "malum:spirit_infusion", ModuleRecipeGroups.MALUM_SPIRIT_INFUSION, SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING));
        all.addAll(collectJeiRecipesForType(level, "malum:runeworking", ModuleRecipeGroups.MALUM_RUNEWORKING, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE));
        all.addAll(collectJeiRecipesForType(level, "malum:spirit_focusing", ModuleRecipeGroups.MALUM_SPIRIT_FOCUSING, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING));
        all.addAll(collectJeiRecipesForType(level, "malum:void_favor", ModuleRecipeGroups.MALUM_VOID_FAVOR, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING));
        all.addAll(collectJeiRecipesForType(level, "malum:unchained_transmutation", ModuleRecipeGroups.MALUM_UNCHAINED_TRANSMUTATION, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING));
        return all;
    }

    public static List<SakuraJeiRecipe> collectJeiRecipesForType(
            Level level, String recipeTypeId, ResourceLocation group,
            SakuraMachineType machine, SakuraMachineMode mode
    ) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ings = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                ItemStack out;

                switch (recipeTypeId) {
                    case "malum:spirit_infusion" -> {
                        out = extractItemStackField(recipe, "result");
                        addSizedInput(readField(recipe, "input"), ings, cnts);
                        Object extras = readField(recipe, "extraInputs");
                        if (extras instanceof List<?> list) {
                            for (Object o : list) addSizedInput(o, ings, cnts);
                        }
                        addSpiritInputs(readField(recipe, "spirits"), ings, cnts);
                    }
                    case "malum:runeworking" -> {
                        out = extractResult(level, recipe);
                        addSizedInput(readField(recipe, "input"), ings, cnts);
                        addSizedInput(readField(recipe, "secondaryInput"), ings, cnts);
                    }
                    case "malum:spirit_focusing" -> {
                        out = extractItemStackField(recipe, "output");
                        addSizedInput(readField(recipe, "input"), ings, cnts);
                        addSpiritInputs(readField(recipe, "spirits"), ings, cnts);
                    }
                    case "malum:void_favor" -> {
                        out = extractItemStackField(recipe, "result");
                        addSizedInput(readField(recipe, "input"), ings, cnts);
                    }
                    default -> {
                        out = extractItemStackField(recipe, "output");
                        addSizedInput(readField(recipe, "ingredient"), ings, cnts);
                    }
                }

                if (out.isEmpty() || ings.isEmpty()) continue;
                List<SizedIngredient> sized = new ArrayList<>(ings.size());
                for (int i = 0; i < ings.size(); i++) {
                    sized.add(new SizedIngredient(ings.get(i), cnts.get(i)));
                }
                results.add(new SakuraJeiRecipe(
                        machine, mode, fn, Optional.empty(), sized, Optional.empty(),
                        List.of(out.copy()), Optional.empty(),
                        1600.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Reflection Helpers ====================

    private static void addSizedInput(@Nullable Object obj, List<Ingredient> ings, List<Integer> cnts) {
        if (obj instanceof SizedIngredient si && !si.ingredient().isEmpty()) {
            ings.add(si.ingredient());
            cnts.add(Math.max(1, si.count()));
        } else if (obj instanceof Ingredient ing && !ing.isEmpty()) {
            ings.add(ing);
            cnts.add(1);
        }
    }

    private static void addSpiritInputs(@Nullable Object spiritsObj, List<Ingredient> ings, List<Integer> cnts) {
        if (!(spiritsObj instanceof List<?> list)) return;
        for (Object sp : list) {
            if (sp == null) continue;
            Object stackObj = invokeNoArg(sp, "asItemStack");
            int count = 1;
            Object cntObj = invokeNoArg(sp, "count");
            if (cntObj instanceof Number n) count = Math.max(1, n.intValue());
            if (stackObj instanceof ItemStack is && !is.isEmpty()) {
                ings.add(Ingredient.of(is.copyWithCount(1)));
                cnts.add(count);
            }
        }
    }

    private static ItemStack extractItemStackField(Object target, String fieldName) {
        Object val = readField(target, fieldName);
        return val instanceof ItemStack is && !is.isEmpty() ? is.copy() : ItemStack.EMPTY;
    }

    private static ItemStack extractResult(Level level, Recipe<?> recipe) {
        ItemStack out = recipe.getResultItem(level.registryAccess());
        if (out != null && !out.isEmpty()) return out.copy();
        ItemStack f = extractItemStackField(recipe, "output");
        if (!f.isEmpty()) return f;
        return extractItemStackField(recipe, "result");
    }

    @Nullable
    private static Object readField(@Nullable Object target, String fieldName) {
        if (target == null) return null;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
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

    private static boolean matchesWhitelist(ItemStack out) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        return target == null || target.isEmpty() || GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
    }
}
