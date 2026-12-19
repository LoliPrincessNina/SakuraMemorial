package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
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
public final class ExtendedCraftingAndDelightRecipeCompat {

    public static final double DEFAULT_FALLBACK_ENERGY = 16_000.0;
    public static final int DEFAULT_FALLBACK_TIME = 200;

    private ExtendedCraftingAndDelightRecipeCompat() {
    }

    // ==================== 1. Extended Crafting (Fusion Core) ====================

    public static Optional<MachineDynamicMatch> matchExtendedCraftingTable(
            Level level, int maxTier, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        return matchTieredTable(level, "extendedcrafting:table", maxTier, inputItems, maxParallel, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, sink);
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
                double energy = DEFAULT_FALLBACK_ENERGY;
                Object pc = invokeNoArg(recipe, "getPowerCost");
                if (pc instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }
                Optional<MachineDynamicMatch> m = matchSummedIngredients(all, out, inputItems, maxParallel, energy, DEFAULT_FALLBACK_TIME, sink);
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
        return matchTieredTable(level, "avaritia:crafting_table_recipe", maxTier, inputItems, maxParallel, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, sink);
    }

    public static Optional<MachineDynamicMatch> matchAvaritiaExtremeSmithing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        return matchExtendedSimpleType(level, "avaritia:extreme_smithing_recipe", inputItems, maxParallel, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, sink);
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
        // Avaritia's Delight Extreme Stove uses recipe type "avaritia_delight:ex_cooking" (EXCookingRecipe)
        try {
            Optional<MachineDynamicMatch> direct = matchExtendedSimpleType(
                    level, "avaritia_delight:ex_cooking", inputItems, maxParallel, 800.0, 20, sink);
            if (direct.isPresent()) {
                return direct;
            }
            for (ResourceLocation id : BuiltInRegistries.RECIPE_TYPE.keySet()) {
                if ("avaritia_delight".equals(id.getNamespace())
                        && (id.getPath().contains("stove") || id.getPath().equals("ex_cooking"))) {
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
        // Avaritia's Delight Extreme Cooking Pot uses recipe type "avaritia_delight:extreme_cooking"
        try {
            Optional<MachineDynamicMatch> direct = matchCookingPot(
                    level, "avaritia_delight:extreme_cooking", inputItems, maxParallel, sink);
            if (direct.isPresent()) {
                return direct;
            }
            for (ResourceLocation id : BuiltInRegistries.RECIPE_TYPE.keySet()) {
                if ("avaritia_delight".equals(id.getNamespace())
                        && id.getPath().contains("cook") && !id.getPath().equals("ex_cooking")) {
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

    // ==================== 4. Singularity Compression (ExtendedCrafting & Re-Avaritia) ====================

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
                double energy = DEFAULT_FALLBACK_ENERGY;
                int duration = DEFAULT_FALLBACK_TIME;

                if (isExtendedCrafting) {
                    List<Ingredient> ings = recipe.getIngredients();
                    Ingredient raw = !ings.isEmpty() ? ings.getFirst() : Ingredient.EMPTY;
                    if (raw.isEmpty()) {
                        Object inObj = invokeNoArg(recipe, "getInput");
                        if (inObj instanceof Ingredient ci) {
                            raw = ci;
                        }
                    }
                    count = extractCompressorInputCount(recipe, raw);
                    in = unwrapCountAgnosticIngredient(raw);

                    Object catObj = invokeNoArg(recipe, "getCatalyst");
                    if (catObj instanceof Ingredient ci && !ci.isEmpty()) {
                        catalyst = ci;
                    }
                    Object pc = invokeNoArg(recipe, "getPowerCost");
                    if (pc instanceof Number n && n.doubleValue() > 0) {
                        energy = n.doubleValue();
                    }
                } else {
                    Object inObj = invokeNoArg(recipe, "getInput");
                    if (inObj instanceof Ingredient ci) {
                        in = ci;
                    } else if (!recipe.getIngredients().isEmpty()) {
                        in = recipe.getIngredients().getFirst();
                    }
                    count = extractCompressorInputCount(recipe, in);
                    in = unwrapCountAgnosticIngredient(in);
                    Object tc = invokeNoArg(recipe, "getTimeCost");
                    if (tc instanceof Number n && n.intValue() > 0) {
                        duration = n.intValue();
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
            String key = ingredientMergeKey(ing);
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

    // ==================== JEI Collectors (Unified into Sakura Machine Categories) ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        List<SakuraJeiRecipe> out = new ArrayList<>();
        if (ModList.get().isLoaded("extendedcrafting")) {
            collectTieredTableJei(level, "extendedcrafting:table", new ResourceLocation[]{
                    ModuleRecipeGroups.EC_BASIC_TABLE,
                    ModuleRecipeGroups.EC_ADVANCED_TABLE,
                    ModuleRecipeGroups.EC_ELITE_TABLE,
                    ModuleRecipeGroups.EC_ULTIMATE_TABLE
            }, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, out);
            collectCombinationJei(level, out);
            collectSimpleJei(level, "extendedcrafting:ender_crafter", SakuraMachineType.SAKURA_FABRICATOR, ModuleRecipeGroups.EC_ENDER_CRAFTING, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, out);
            collectSimpleJei(level, "extendedcrafting:flux_crafter", SakuraMachineType.SAKURA_FABRICATOR, ModuleRecipeGroups.EC_FLUX_CRAFTING, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, out);
            collectCompressorJei(level, "extendedcrafting:compressor", ModuleRecipeGroups.EC_COMPRESSOR, out);
        }
        if (ModList.get().isLoaded("avaritia")) {
            collectTieredTableJei(level, "avaritia:crafting_table_recipe", new ResourceLocation[]{
                    ModuleRecipeGroups.AVARITIA_SCULK_TABLE,
                    ModuleRecipeGroups.AVARITIA_NETHER_TABLE,
                    ModuleRecipeGroups.AVARITIA_END_TABLE,
                    ModuleRecipeGroups.AVARITIA_EXTREME_TABLE
            }, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, out);
            collectSimpleJei(level, "avaritia:extreme_smithing_recipe", SakuraMachineType.SAKURA_FABRICATOR, ModuleRecipeGroups.AVARITIA_SMITHING, DEFAULT_FALLBACK_ENERGY, DEFAULT_FALLBACK_TIME, out);
            collectCompressorJei(level, "avaritia:compressor_recipe", ModuleRecipeGroups.AVARITIA_COMPRESSOR, out);
        }
        if (ModList.get().isLoaded("farmersdelight")) {
            collectCookingPotJei(level, "farmersdelight:cooking", ModuleRecipeGroups.FD_COOKING, out);
            collectFarmersDelightCuttingJei(level, out);
        }
        if (ModList.get().isLoaded("avaritia_delight")) {
            collectCookingPotJei(level, "avaritia_delight:extreme_cooking", ModuleRecipeGroups.AVARITIA_COOKING, out);
            collectSimpleJei(level, "avaritia_delight:ex_cooking", SakuraMachineType.SAKURA_CALCINER, ModuleRecipeGroups.AVARITIA_STOVE, 800.0, 20, out);
        }
        return out;
    }

    private static String ingredientMergeKey(Ingredient ing) {
        if (ing == null || ing.isEmpty()) {
            return "empty";
        }
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return ing.toString();
        }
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
        return sb.toString();
    }

    private static int extractCompressorInputCount(Recipe<?> recipe, Ingredient raw) {
        // 1. Direct getInputCount() (Extended Crafting & Avaritia standard)
        Object c = invokeNoArg(recipe, "getInputCount");
        if (c instanceof Number n && n.intValue() > 0) {
            return n.intValue();
        }
        // 2. getCount(0)
        try {
            Method getCountIdx = recipe.getClass().getMethod("getCount", int.class);
            Object v = getCountIdx.invoke(recipe, 0);
            if (v instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        } catch (Throwable ignored) {
        }
        // 3. getCount()
        Object c0 = invokeNoArg(recipe, "getCount");
        if (c0 instanceof Number n && n.intValue() > 0) {
            return n.intValue();
        }
        // 4. Custom ingredient count (e.g. Cucumber IngredientWithCount)
        if (raw != null && !raw.isEmpty()) {
            Object rawCount = invokeNoArg(raw, "getCount");
            if (rawCount instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
            if (raw.getCustomIngredient() != null) {
                Object customCount = invokeNoArg(raw.getCustomIngredient(), "getCount");
                if (customCount == null) customCount = invokeNoArg(raw.getCustomIngredient(), "count");
                if (customCount instanceof Number n && n.intValue() > 0) {
                    return n.intValue();
                }
                Object fieldCount = readField(raw.getCustomIngredient(), "count");
                if (fieldCount instanceof Number n && n.intValue() > 0) {
                    return n.intValue();
                }
            }
        }
        // 5. Private/protected fields on recipe class hierarchy
        for (String fieldName : new String[]{"inputCount", "count", "amount"}) {
            Object fVal = readField(recipe, fieldName);
            if (fVal instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        }
        // 6. Fallback to stack count if > 1
        if (raw != null && !raw.isEmpty()) {
            ItemStack[] stacks = raw.getItems();
            if (stacks.length > 0 && stacks[0].getCount() > 1) {
                return stacks[0].getCount();
            }
        }
        return 0;
    }

    private static Ingredient unwrapCountAgnosticIngredient(Ingredient raw) {
        if (raw == null || raw.isEmpty()) {
            return Ingredient.EMPTY;
        }
        // If custom ingredient wraps an inner ingredient (e.g. IngredientWithCount), unwrap it directly to preserve NBT/tags
        if (raw.getCustomIngredient() != null) {
            Object inner = invokeNoArg(raw.getCustomIngredient(), "getInner");
            if (inner == null) inner = invokeNoArg(raw.getCustomIngredient(), "ingredient");
            if (inner == null) inner = readField(raw.getCustomIngredient(), "ingredient");
            if (inner instanceof Ingredient innerIng && !innerIng.isEmpty()) {
                return innerIng;
            }
        }
        // Test whether raw rejects count-1 stacks (which happens for count-sensitive custom ingredients)
        ItemStack[] matchingStacks = raw.getItems();
        if (matchingStacks.length > 0) {
            ItemStack probe = matchingStacks[0].copyWithCount(1);
            if (raw.test(probe)) {
                return raw;
            }
            // Build count-agnostic ingredient that preserves DataComponents/NBT if present
            if (matchingStacks.length == 1 && !probe.isComponentsPatchEmpty()) {
                return net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false, probe);
            }
            List<Ingredient> parts = new ArrayList<>(matchingStacks.length);
            for (ItemStack ms : matchingStacks) {
                if (!ms.isEmpty()) {
                    ItemStack one = ms.copyWithCount(1);
                    if (!one.isComponentsPatchEmpty()) {
                        parts.add(net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false, one));
                    } else {
                        parts.add(Ingredient.of(one));
                    }
                }
            }
            if (parts.size() == 1) {
                return parts.getFirst();
            }
            if (!parts.isEmpty()) {
                return net.neoforged.neoforge.common.crafting.CompoundIngredient.of(parts.toArray(new Ingredient[0]));
            }
        }
        return raw;
    }

    private static Object readField(Object target, String fieldName) {
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    private static List<SizedIngredient> sumIngredientsForJei(List<Ingredient> all) {
        Map<String, Ingredient> byKey = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ing : all) {
            if (ing == null || ing.isEmpty()) {
                continue;
            }
            String key = ingredientMergeKey(ing);
            byKey.putIfAbsent(key, ing);
            counts.merge(key, 1, Integer::sum);
        }
        List<SizedIngredient> result = new ArrayList<>(byKey.size());
        for (var e : byKey.entrySet()) {
            result.add(new SizedIngredient(e.getValue(), counts.get(e.getKey())));
        }
        return result;
    }

    private static void collectTieredTableJei(
            Level level, String typeId, ResourceLocation[] tierModules, double energy, int ticks, List<SakuraJeiRecipe> out
    ) {
        try {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                int tier = 1;
                Object tObj = invokeNoArg(recipe, "getTier");
                if (tObj instanceof Number n && n.intValue() > 0) {
                    tier = n.intValue();
                }
                ResourceLocation group = tierModules[Math.max(0, Math.min(tierModules.length - 1, tier - 1))];
                List<SizedIngredient> ins = sumIngredientsForJei(recipe.getIngredients());
                ItemStack res = recipe.getResultItem(level.registryAccess()).copy();
                if (ins.isEmpty() || res.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, null, ModuleRecipeGroups.ingredientOf(group),
                        Optional.empty(), ins, Optional.empty(), List.of(res), Optional.empty(), energy, ticks, null, null
                ).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectCombinationJei(Level level, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.EC_COMBINATION);
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "extendedcrafting:combination")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> all = new ArrayList<>();
                Object center = invokeNoArg(recipe, "getInput");
                if (center instanceof Ingredient ing && !ing.isEmpty()) {
                    all.add(ing);
                }
                all.addAll(recipe.getIngredients());
                List<SizedIngredient> ins = sumIngredientsForJei(all);
                ItemStack res = recipe.getResultItem(level.registryAccess()).copy();
                if (ins.isEmpty() || res.isEmpty()) {
                    continue;
                }
                double energy = DEFAULT_FALLBACK_ENERGY;
                Object pc = invokeNoArg(recipe, "getPowerCost");
                if (pc instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, null, fn,
                        Optional.empty(), ins, Optional.empty(), List.of(res), Optional.empty(), energy, DEFAULT_FALLBACK_TIME, null, null
                ).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectSimpleJei(
            Level level, String typeId, SakuraMachineType machine, ResourceLocation group, double energy, int ticks, List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        try {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                List<SizedIngredient> ins = sumIngredientsForJei(recipe.getIngredients());
                ItemStack res = recipe.getResultItem(level.registryAccess()).copy();
                if (ins.isEmpty() || res.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        machine, null, fn,
                        Optional.empty(), ins, Optional.empty(), List.of(res), Optional.empty(), energy, ticks, null, null
                ).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectCompressorJei(Level level, String typeId, ResourceLocation group, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        boolean isExtendedCrafting = "extendedcrafting:compressor".equals(typeId);
        for (SingularityRecipeInfo info : collectSingularityRecipes(level, isExtendedCrafting)) {
            Optional<Ingredient> catalyst = info.catalyst().isEmpty() ? Optional.empty() : Optional.of(info.catalyst());
            out.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, null, fn,
                    catalyst, List.of(new SizedIngredient(info.input(), info.inputCount())), Optional.empty(),
                    List.of(info.output()), Optional.empty(), info.energy(), info.duration(), null, null
            ));
        }
    }

    private static void collectCookingPotJei(Level level, String typeId, ResourceLocation group, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        try {
            for (RecipeHolder<?> holder : getRecipes(level, typeId)) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> all = new ArrayList<>(recipe.getIngredients());
                Object containerObj = invokeNoArg(recipe, "getOutputContainer");
                if (containerObj instanceof ItemStack container && !container.isEmpty()) {
                    all.add(Ingredient.of(container.getItem()));
                }
                List<SizedIngredient> ins = sumIngredientsForJei(all);
                ItemStack res = recipe.getResultItem(level.registryAccess()).copy();
                if (ins.isEmpty() || res.isEmpty()) {
                    continue;
                }
                int ticks = 60;
                Object cookTime = invokeNoArg(recipe, "getCookTime");
                if (cookTime instanceof Number n && n.intValue() > 0) {
                    ticks = n.intValue();
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, null, fn,
                        Optional.empty(), ins, Optional.empty(), List.of(res), Optional.empty(), 1000.0, ticks, null, null
                ).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectFarmersDelightCuttingJei(Level level, List<SakuraJeiRecipe> out) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.FD_CUTTING);
        try {
            for (RecipeHolder<?> holder : getRecipes(level, "farmersdelight:cutting")) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty() || ings.getFirst().isEmpty()) {
                    continue;
                }
                List<ItemStack> outs = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                Object rollables = invokeNoArg(recipe, "getRollableResults");
                if (rollables instanceof List<?> list) {
                    for (Object elem : list) {
                        Object st = invokeNoArg(elem, "stack");
                        if (st == null) st = invokeNoArg(elem, "getStack");
                        Object ch = invokeNoArg(elem, "chance");
                        if (ch == null) ch = invokeNoArg(elem, "getChance");
                        if (st instanceof ItemStack stack && !stack.isEmpty()) {
                            outs.add(stack.copy());
                            chances.add((ch instanceof Number n) ? n.floatValue() : 1.0F);
                        }
                    }
                }
                if (outs.isEmpty()) {
                    ItemStack fallback = recipe.getResultItem(level.registryAccess()).copy();
                    if (!fallback.isEmpty()) {
                        outs.add(fallback);
                        chances.add(1.0F);
                    }
                }
                if (outs.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR, null, fn,
                        Optional.empty(), List.of(new SizedIngredient(ings.getFirst(), 1)), Optional.empty(),
                        outs, Optional.empty(), 600.0, 20, null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            }
        } catch (Throwable ignored) {
        }
    }
}
