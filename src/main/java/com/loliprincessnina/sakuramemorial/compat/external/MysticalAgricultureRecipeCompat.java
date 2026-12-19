package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import com.loliprincessnina.sakuramemorial.recipe.PlantCultivationRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pure-reflection Mystical Agriculture & Mystical Agradditions recipe + crop adapter (zero compile-time dependency).
 * Adapts:
 * - mysticalagriculture:infusion (Fabricator — covers both MA & MysticalAgradditions)
 * - mysticalagriculture:awakening (Fabricator — covers both MA & MysticalAgradditions)
 * - mysticalagriculture:reprocessor (Disintegrator — covers both MA & MysticalAgradditions)
 * - mysticalagriculture:enchanter (Dreamweaver)
 * - All enabled MA & MysticalAgradditions crops via CropRegistry into Germinator Planting module!
 */
public final class MysticalAgricultureRecipeCompat {

    private static final String MOD_ID = "mysticalagriculture";

    private MysticalAgricultureRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Germinator: CropRegistry -> PlantCultivationRegistry ====================

    public static void registerCropsInto(Map<Item, PlantCultivationRegistry.PlantPlan> targetMap) {
        if (!isLoaded()) {
            return;
        }
        try {
            Class<?> regCls = Class.forName("com.blakebr0.mysticalagriculture.registry.CropRegistry");
            Object reg = regCls.getMethod("getInstance").invoke(null);
            Object cropsObj = regCls.getMethod("getCrops").invoke(reg);
            if (!(cropsObj instanceof List<?> crops)) {
                return;
            }
            for (Object crop : crops) {
                if (crop == null) {
                    continue;
                }
                boolean enabled = Boolean.TRUE.equals(crop.getClass().getMethod("isEnabled").invoke(crop));
                if (!enabled) {
                    continue;
                }
                Object seedObj = crop.getClass().getMethod("getSeedsItem").invoke(crop);
                Object essenceObj = crop.getClass().getMethod("getEssenceItem").invoke(crop);
                if (seedObj instanceof Item seed && seed != Items.AIR
                        && essenceObj instanceof Item essence && essence != Items.AIR) {
                    targetMap.put(seed, new PlantCultivationRegistry.PlantPlan(
                            seed,
                            List.of(new ItemStack(essence, 2)),
                            500,
                            1600.0,
                            100
                    ));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ==================== Fabricator: Infusion Altar ====================

    public static Optional<MachineDynamicMatch> matchInfusion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:infusion")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out.isEmpty() || !matchesWhitelist(out)) {
                    continue;
                }
                List<Ingredient> ingList = new ArrayList<>();
                List<Integer> cntList = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        ingList.add(ing);
                        cntList.add(1);
                    }
                }
                if (ingList.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, 60, finalBatch, () -> {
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

    // ==================== Fabricator: Awakening Altar ====================

    /**
     * Extracts exact Awakening Altar inputs:
     * 1. Center altar item via {@code getAltarIngredient()} (NOT included in {@code getIngredients()})
     * 2. The 4 pedestal items at odd indices (1, 3, 5, 7) of {@code getIngredients()}
     *    (even indices 0, 2, 4, 6 are the 4 essence vessel items at count 1)
     * 3. The 4 essence vessel stacks with their true counts from {@code getEssences()}.
     */
    private static List<SizedIngredient> extractAwakeningInputs(Recipe<?> recipe) throws Throwable {
        List<SizedIngredient> result = new ArrayList<>();

        // 1. Center altar item
        Ingredient altarIng = null;
        try {
            Object altarObj = recipe.getClass().getMethod("getAltarIngredient").invoke(recipe);
            if (altarObj instanceof Ingredient ing && !ing.isEmpty()) {
                altarIng = ing;
                result.add(new SizedIngredient(ing, 1));
            }
        } catch (Throwable ignored) {
        }

        // 2. Pedestals (odd indices 1, 3, 5, 7 when getIngredients() has the 8-slot alternating layout)
        List<Ingredient> rawIngs = recipe.getIngredients();
        if (rawIngs.size() == 8 && altarIng != null) {
            for (int i = 1; i < rawIngs.size(); i += 2) {
                Ingredient ped = rawIngs.get(i);
                if (ped != null && !ped.isEmpty()) {
                    result.add(new SizedIngredient(ped, 1));
                }
            }
        } else {
            for (Ingredient ing : rawIngs) {
                if (ing != null && !ing.isEmpty()) {
                    result.add(new SizedIngredient(ing, 1));
                }
            }
        }

        // 3. Essence vessel requirements (exact counts, e.g. 40x Air/Earth/Water/Fire Essence)
        Object essObj = recipe.getClass().getMethod("getEssences").invoke(recipe);
        if (essObj instanceof List<?> essList) {
            for (Object elem : essList) {
                if (elem instanceof ItemStack ess && !ess.isEmpty()) {
                    result.add(SizedIngredient.of(ess.getItem(), Math.max(1, ess.getCount())));
                }
            }
        }
        return result;
    }

    public static Optional<MachineDynamicMatch> matchAwakening(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:awakening")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out.isEmpty() || !matchesWhitelist(out)) {
                    continue;
                }
                List<SizedIngredient> sizedInputs = extractAwakeningInputs(recipe);
                if (sizedInputs.isEmpty()) {
                    continue;
                }
                List<Ingredient> ingList = new ArrayList<>(sizedInputs.size());
                List<Integer> cntList = new ArrayList<>(sizedInputs.size());
                for (SizedIngredient si : sizedInputs) {
                    ingList.add(si.ingredient());
                    cntList.add(si.count());
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(4000.0, 80, finalBatch, () -> {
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

    // ==================== Disintegrator: Seed Reprocessor ====================

    public static Optional<MachineDynamicMatch> matchReprocessor(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:reprocessor")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out.isEmpty() || !matchesWhitelist(out)) {
                    continue;
                }
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty() || ings.getFirst().isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ings.getFirst()), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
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

    // ==================== Dreamweaver: Enchanter ====================

    @SuppressWarnings("unchecked")
    public static Optional<MachineDynamicMatch> matchEnchanter(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:enchanter")) {
            Recipe<?> recipe = holder.value();
            try {
                Object enchObj = recipe.getClass().getMethod("getEnchantment").invoke(recipe);
                if (!(enchObj instanceof Holder<?> rawHolder)) {
                    continue;
                }
                Holder<Enchantment> enchHolder = (Holder<Enchantment>) rawHolder;
                ItemStack bookOut = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchHolder, 1));
                if (bookOut.isEmpty() || !matchesWhitelist(bookOut)) {
                    continue;
                }
                List<Ingredient> rawIngs = recipe.getIngredients();
                Method getCountM = recipe.getClass().getMethod("getCount", int.class);
                List<Ingredient> ingList = new ArrayList<>();
                List<Integer> cntList = new ArrayList<>();
                for (int i = 0; i < rawIngs.size(); i++) {
                    Ingredient ing = rawIngs.get(i);
                    if (ing != null && !ing.isEmpty()) {
                        int cnt = Math.max(1, ((Number) getCountM.invoke(recipe, i)).intValue());
                        ingList.add(ing);
                        cntList.add(cnt);
                    }
                }
                // Require 1x Book as enchanting target
                ingList.add(Ingredient.of(Items.BOOK));
                cntList.add(1);
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(bookOut), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = bookOut.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, 60, finalBatch, () -> {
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

    @SuppressWarnings("unchecked")
    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();
        // 1. Infusion -> Fabricator
        Ingredient infFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MA_INFUSION);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:infusion")) {
            try {
                Recipe<?> r = holder.value();
                ItemStack res = r.getResultItem(level.registryAccess());
                if (res.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> ins = new ArrayList<>();
                for (Ingredient ing : r.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        ins.add(new SizedIngredient(ing, 1));
                    }
                }
                if (ins.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING,
                        infFn, Optional.empty(), ins, Optional.empty(), List.of(res.copy()), Optional.empty(),
                        2000.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 2. Awakening -> Fabricator
        Ingredient awakeFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MA_AWAKENING);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:awakening")) {
            try {
                Recipe<?> r = holder.value();
                ItemStack res = r.getResultItem(level.registryAccess());
                if (res.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> ins = extractAwakeningInputs(r);
                if (ins.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING,
                        awakeFn, Optional.empty(), ins, Optional.empty(), List.of(res.copy()), Optional.empty(),
                        4000.0, 80, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 3. Seed Reprocessor -> Disintegrator
        Ingredient repFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MA_REPROCESSOR);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:reprocessor")) {
            try {
                Recipe<?> r = holder.value();
                ItemStack res = r.getResultItem(level.registryAccess());
                List<Ingredient> ings = r.getIngredients();
                if (res.isEmpty() || ings.isEmpty() || ings.getFirst().isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING,
                        repFn, Optional.empty(), List.of(new SizedIngredient(ings.getFirst(), 1)),
                        Optional.empty(), List.of(res.copy()), Optional.empty(),
                        1000.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 4. Enchanter -> Dreamweaver
        Ingredient enchFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MA_ENCHANTER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "mysticalagriculture:enchanter")) {
            try {
                Recipe<?> r = holder.value();
                Object enchObj = r.getClass().getMethod("getEnchantment").invoke(r);
                if (!(enchObj instanceof Holder<?> rawHolder)) {
                    continue;
                }
                ItemStack bookOut = EnchantedBookItem.createForEnchantment(
                        new EnchantmentInstance((Holder<Enchantment>) rawHolder, 1));
                if (bookOut.isEmpty()) {
                    continue;
                }
                List<Ingredient> rawIngs = r.getIngredients();
                Method getCountM = r.getClass().getMethod("getCount", int.class);
                List<SizedIngredient> ins = new ArrayList<>();
                for (int i = 0; i < rawIngs.size(); i++) {
                    Ingredient ing = rawIngs.get(i);
                    if (ing != null && !ing.isEmpty()) {
                        int cnt = Math.max(1, ((Number) getCountM.invoke(r, i)).intValue());
                        ins.add(new SizedIngredient(ing, cnt));
                    }
                }
                ins.add(SizedIngredient.of(Items.BOOK, 1));
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        enchFn, Optional.empty(), ins, Optional.empty(), List.of(bookOut), Optional.empty(),
                        2000.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static boolean matchesWhitelist(ItemStack out) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        return GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
    }
}
