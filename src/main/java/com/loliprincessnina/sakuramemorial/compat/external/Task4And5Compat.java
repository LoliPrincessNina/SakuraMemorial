package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Isolated reflection-based soft-dependency compat for:
 * - Extended Crafting (4 tables, Combination Core, Ender Crafter, Flux Crafter, Quantum Compressor)
 * - Re-Avaritia (4 tables, Extreme Smithing, Neutronium Compressor)
 * - Farmer's Delight (Cooking Pot, Cutting Board)
 * - Avaritia Delight (Extreme Cooking Pot, Extreme Stove)
 *
 * All recipe lookups query {@link Level#getRecipeManager()} live so /reload and KubeJS changes take effect immediately.
 */
public final class Task4And5Compat {

    private Task4And5Compat() {
    }

    // ==================== 1. Extended Crafting (Fusion Core) ====================

    public static Optional<MachineDynamicMatch> matchExtendedCraftingTable(
            Level level, int maxTier, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        return matchTieredTable(level, "extendedcrafting:table", maxTier, inputItems, maxParallel, 4000.0, 40, sink);
    }

    public static Optional<MachineDynamicMatch> matchExtendedCombination(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "extendedcrafting:combination")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> all = new ArrayList<>();
                Object center = invokeNoArg(recipe, "getInput");
                if (center instanceof Ingredient ing && !ing.isEmpty()) {
                    all.add(ing);
                }
                for (Ingredient ing : recipe.getIngredients()) {
                    if (!ing.isEmpty()) {
                        all.add(ing);
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (all.isEmpty() || out.isEmpty()) {
                    continue;
                }
                double energy = 8000.0;
                Object pc = invokeNoArg(recipe, "getPowerCost");
                if (pc instanceof Number n && n.doubleValue() > 0) {
                    energy = Math.min(256_000_000.0, n.doubleValue());
                }
                Optional<MachineDynamicMatch> m = matchSummedIngredients(all, out, inputItems, maxParallel, energy, 60, sink);
                if (m.isPresent()) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchExtendedSimpleType(
            Level level, String typeId, ItemStackHandler inputItems, int maxParallel, double energy, int ticks, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> all = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (all.isEmpty() || out.isEmpty()) {
                    continue;
                }
                Optional<MachineDynamicMatch> m = matchSummedIngredients(all, out, inputItems, maxParallel, energy, ticks, sink);
                if (m.isPresent()) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 2. Re-Avaritia (Fusion Core) ====================

    public static Optional<MachineDynamicMatch> matchAvaritiaTable(
            Level level, int maxTier, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        return matchTieredTable(level, "avaritia:crafting_table_recipe", maxTier, inputItems, maxParallel, 8000.0, 60, sink);
    }

    public static Optional<MachineDynamicMatch> matchAvaritiaExtremeSmithing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        return matchExtendedSimpleType(level, "avaritia:extreme_smithing_recipe", inputItems, maxParallel, 16000.0, 60, sink);
    }

    // ==================== 3. Farmer's Delight & Avaritia Delight ====================

    public static Optional<MachineDynamicMatch> matchCookingPot(
            Level level, String recipeTypeId, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, recipeTypeId)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> all = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (!ing.isEmpty()) {
                        all.add(ing);
                    }
                }
                // Include container item (e.g. Bowl / Glass Bottle) if required
                Object containerObj = invokeNoArg(recipe, "getOutputContainer");
                if (containerObj instanceof ItemStack container && !container.isEmpty()) {
                    all.add(Ingredient.of(container.getItem()));
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (all.isEmpty() || out.isEmpty()) {
                    continue;
                }
                int ticks = 60;
                Object cookTime = invokeNoArg(recipe, "getCookTime");
                if (cookTime instanceof Number n && n.intValue() > 0) {
                    ticks = n.intValue();
                }
                Optional<MachineDynamicMatch> m = matchSummedIngredients(all, out, inputItems, maxParallel, 1000.0, ticks, sink);
                if (m.isPresent()) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchFarmersDelightCutting(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "farmersdelight:cutting")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty() || ings.getFirst().isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ings.getFirst()), List.of(1));
                if (consumed == null) {
                    continue;
                }
                List<ItemStack> maxPossible = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                Object rollables = invokeNoArg(recipe, "getRollableResults");
                if (rollables instanceof List<?> list) {
                    for (Object elem : list) {
                        Object st = invokeNoArg(elem, "stack");
                        if (st == null) st = invokeNoArg(elem, "getStack");
                        Object ch = invokeNoArg(elem, "chance");
                        if (ch == null) ch = invokeNoArg(elem, "getChance");
                        if (st instanceof ItemStack stack && !stack.isEmpty()) {
                            maxPossible.add(stack.copy());
                            chances.add((ch instanceof Number n) ? n.floatValue() : 1.0f);
                        }
                    }
                }
                if (maxPossible.isEmpty()) {
                    ItemStack fallback = recipe.getResultItem(level.registryAccess());
                    if (!fallback.isEmpty()) {
                        maxPossible.add(fallback.copy());
                        chances.add(1.0f);
                    }
                }
                if (maxPossible.isEmpty()) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    if (sink.canFit(MachineDynamicMatch.scaleOutputs(maxPossible, b), Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                600.0, 20, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> rolled = rollOutputs(maxPossible, chances, finalBatch, level.getRandom());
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

    public static Optional<MachineDynamicMatch> matchAvaritiaStove(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        // Check avaritia_delight stove recipes (any recipe type containing "stove" under avaritia_delight)
        try {
            for (ResourceLocation id : BuiltInRegistries.RECIPE_TYPE.keySet()) {
                if ("avaritia_delight".equals(id.getNamespace()) && id.getPath().contains("stove")) {
                    Optional<MachineDynamicMatch> m = matchExtendedSimpleType(level, id.toString(), inputItems, maxParallel, 800.0, 20, sink);
                    if (m.isPresent()) {
                        return m;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchAvaritiaCooking(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (ResourceLocation id : BuiltInRegistries.RECIPE_TYPE.keySet()) {
                if ("avaritia_delight".equals(id.getNamespace()) && id.getPath().contains("cook")) {
                    Optional<MachineDynamicMatch> m = matchCookingPot(level, id.toString(), inputItems, maxParallel, sink);
                    if (m.isPresent()) {
                        return m;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 4. Task 5: Singularity Compression (ExtendedCrafting & Re-Avaritia) ====================

    public record SingularityRecipeInfo(
            ResourceLocation recipeId,
            Ingredient input,
            int inputCount,
            Ingredient catalyst, // empty if none; unconsumed!
            ItemStack output,
            double energy,
            int duration
    ) {}

    public static List<SingularityRecipeInfo> collectSingularityRecipes(Level level, boolean isExtendedCrafting) {
        List<SingularityRecipeInfo> results = new ArrayList<>();
        String typeId = isExtendedCrafting ? "extendedcrafting:compressor" : "avaritia:compressor_recipe";
        try {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    continue;
                }
                Ingredient in = Ingredient.EMPTY;
                int count = 0;
                Ingredient catalyst = Ingredient.EMPTY;
                double energy = 16000.0;
                int duration = 60;

                if (isExtendedCrafting) {
                    List<Ingredient> ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        in = ings.getFirst();
                    }
                    try {
                        Method getCount = recipe.getClass().getMethod("getCount", int.class);
                        Object c = getCount.invoke(recipe, 0);
                        if (c instanceof Number n) {
                            count = n.intValue();
                        }
                    } catch (Throwable ignored) {
                        Object c = invokeNoArg(recipe, "getInputCount");
                        if (c instanceof Number n) {
                            count = n.intValue();
                        }
                    }
                    Object catObj = invokeNoArg(recipe, "getCatalyst");
                    if (catObj instanceof Ingredient ci && !ci.isEmpty()) {
                        catalyst = ci;
                    }
                    Object pc = invokeNoArg(recipe, "getPowerCost");
                    if (pc instanceof Number n && n.doubleValue() > 0) {
                        energy = Math.min(256_000_000.0, n.doubleValue());
                    }
                } else {
                    Object inObj = invokeNoArg(recipe, "getInput");
                    if (inObj instanceof Ingredient ci) {
                        in = ci;
                    } else if (!recipe.getIngredients().isEmpty()) {
                        in = recipe.getIngredients().getFirst();
                    }
                    Object c = invokeNoArg(recipe, "getInputCount");
                    if (c instanceof Number n) {
                        count = n.intValue();
                    }
                    Object tc = invokeNoArg(recipe, "getTimeCost");
                    if (tc instanceof Number n && n.intValue() > 0) {
                        duration = Math.min(200, n.intValue());
                    }
                }
                if (!in.isEmpty() && count > 0) {
                    results.add(new SingularityRecipeInfo(holder.id(), in, count, catalyst, out, energy, duration));
                }
            }
        } catch (Throwable ignored) {
        }
        return results;
    }

    // ==================== Shared Helpers ====================

    private static Optional<MachineDynamicMatch> matchTieredTable(
            Level level, String recipeTypeId, int maxTier,
            ItemStackHandler inputItems, int maxParallel,
            double energy, int ticks, MachineDynamicMatch.OutputSink sink
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, recipeTypeId)) {
                Recipe<?> recipe = holder.value();
                Object tierObj = invokeNoArg(recipe, "getTier");
                if (tierObj instanceof Number n && n.intValue() > maxTier) {
                    continue;
                }
                List<Ingredient> all = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (all.isEmpty() || out.isEmpty()) {
                    continue;
                }
                Optional<MachineDynamicMatch> m = matchSummedIngredients(all, out, inputItems, maxParallel, energy, ticks, sink);
                if (m.isPresent()) {
                    return m;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchSummedIngredients(
            List<Ingredient> flat, ItemStack out,
            ItemStackHandler inputItems, int maxParallel,
            double energy, int ticks, MachineDynamicMatch.OutputSink sink
    ) {
        Map<String, Ingredient> ingByKey = new LinkedHashMap<>();
        Map<String, Integer> countByKey = new LinkedHashMap<>();
        for (Ingredient ing : flat) {
            if (ing.isEmpty()) {
                continue;
            }
            ItemStack[] items = ing.getItems();
            String key = items.length > 0
                    ? BuiltInRegistries.ITEM.getKey(items[0].getItem()) + "#" + items.length
                    : ing.toString();
            ingByKey.putIfAbsent(key, ing);
            countByKey.merge(key, 1, Integer::sum);
        }
        List<Ingredient> ings = new ArrayList<>(ingByKey.values());
        List<Integer> counts = new ArrayList<>();
        for (String k : ingByKey.keySet()) {
            counts.add(countByKey.get(k));
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
        if (consumed == null) {
            return Optional.empty();
        }
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        energy, ticks, finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(out), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static List<ItemStack> rollOutputs(List<ItemStack> stacks, List<Float> chances, int batch, RandomSource random) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < stacks.size(); i++) {
            float ch = chances.get(i);
            if (ch >= 1.0f) {
                out.addAll(MachineDynamicMatch.scaleOutputs(List.of(stacks.get(i)), batch));
            } else if (ch > 0.0f) {
                int procs = 0;
                for (int b = 0; b < batch; b++) {
                    if (random.nextFloat() < ch) {
                        procs++;
                    }
                }
                if (procs > 0) {
                    out.addAll(MachineDynamicMatch.scaleOutputs(List.of(stacks.get(i)), procs));
                }
            }
        }
        return out;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Collection<? extends RecipeHolder<?>> getRecipes(Level level, String typeId) {
        RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(ResourceLocation.parse(typeId));
        if (type == null) {
            return List.of();
        }
        return level.getRecipeManager().getAllRecipesFor((RecipeType) type);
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
