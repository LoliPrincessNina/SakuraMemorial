package com.loliprincessnina.sakuramemorial.recipe;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Global pre-sorted recipe cache built on datapack load / reload.
 * <p>
 * Sorting rule (strict, deterministic, never executed during machine tick):
 * <ol>
 *   <li>Distinct input ingredient types DESC (e.g. A + B before A)</li>
 *   <li>Total input quantity DESC (e.g. 9x A before 1x A)</li>
 *   <li>Recipe ID lexicographical ASC (stable tie-breaker)</li>
 * </ol>
 */
public final class GlobalRecipeSortCache {

    private static final AtomicLong GENERATION = new AtomicLong(1L);

    private static volatile long builtSakuraGeneration = -1L;
    private static volatile Map<SakuraMachineType, List<RecipeHolder<SakuraMachineRecipe>>> sortedSakuraByMachine =
            new EnumMap<>(SakuraMachineType.class);

    private static final Map<String, ExternalTypeCache> SORTED_EXTERNAL_BY_TYPE = new ConcurrentHashMap<>();
    private static volatile long externalCacheGeneration = -1L;

    private static final ThreadLocal<ItemStack> ACTIVE_WHITELIST_TARGET = new ThreadLocal<>();

    private record ExternalTypeCache(
            List<RecipeHolder<?>> allSorted,
            Map<Item, List<RecipeHolder<?>>> byOutputItem,
            List<RecipeHolder<?>> unindexed
    ) {
        static final ExternalTypeCache EMPTY = new ExternalTypeCache(List.of(), Map.of(), List.of());
    }

    private GlobalRecipeSortCache() {
    }

    public static long getGeneration() {
        return GENERATION.get();
    }

    /**
     * Executes a supplier with a thread-local whitelist target active so external recipe lookups
     * use the O(1) output-indexed pre-sorted bucket instead of scanning all recipes.
     */
    public static <T> T withWhitelistTarget(@Nullable ItemStack target, java.util.function.Supplier<T> action) {
        ItemStack prev = ACTIVE_WHITELIST_TARGET.get();
        try {
            ACTIVE_WHITELIST_TARGET.set((target == null || target.isEmpty()) ? null : target);
            return action.get();
        } finally {
            if (prev == null) {
                ACTIVE_WHITELIST_TARGET.remove();
            } else {
                ACTIVE_WHITELIST_TARGET.set(prev);
            }
        }
    }

    @Nullable
    public static ItemStack getActiveWhitelistTarget() {
        return ACTIVE_WHITELIST_TARGET.get();
    }

    /**
     * Called on server start, datapack reload, or client recipe sync.
     * Increments the generation counter and eagerly pre-sorts all SakuraMachineRecipes.
     */
    public static void onRecipesReloaded(@Nullable RecipeManager recipeManager) {
        long nextGen = GENERATION.incrementAndGet();
        SORTED_EXTERNAL_BY_TYPE.clear();
        externalCacheGeneration = nextGen;

        if (recipeManager != null) {
            rebuildSakuraCache(recipeManager, nextGen);
        } else {
            builtSakuraGeneration = -1L;
            sortedSakuraByMachine = new EnumMap<>(SakuraMachineType.class);
        }
    }

    /**
     * Returns the pre-sorted list of {@link SakuraMachineRecipe} holders for the given machine type.
     * Never sorts during normal tick execution.
     */
    public static List<RecipeHolder<SakuraMachineRecipe>> getSortedSakuraRecipes(Level level, SakuraMachineType machineType) {
        long gen = GENERATION.get();
        if (builtSakuraGeneration != gen) {
            rebuildSakuraCache(level.getRecipeManager(), gen);
        }
        return sortedSakuraByMachine.getOrDefault(machineType, List.of());
    }

    /**
     * Returns the pre-sorted list of generic {@link RecipeHolder}s for an external {@link RecipeType} ID
     * (e.g. {@code "farmersdelight:cooking"}, {@code "create:mixing"}, {@code "avaritia_delight:extreme_cooking"}).
     * If a whitelist target is active on the current thread, returns ONLY the pre-indexed, pre-sorted
     * recipes producing that target item (O(1) lookup, zero full scan, zero sorting during tick).
     */
    public static List<RecipeHolder<?>> getSortedExternalRecipes(Level level, String recipeTypeId) {
        long gen = GENERATION.get();
        if (externalCacheGeneration != gen) {
            synchronized (SORTED_EXTERNAL_BY_TYPE) {
                if (externalCacheGeneration != gen) {
                    SORTED_EXTERNAL_BY_TYPE.clear();
                    externalCacheGeneration = gen;
                }
            }
        }
        ExternalTypeCache cache = SORTED_EXTERNAL_BY_TYPE.get(recipeTypeId);
        if (cache == null) {
            cache = buildExternalTypeCache(level, recipeTypeId);
            SORTED_EXTERNAL_BY_TYPE.put(recipeTypeId, cache);
        }
        ItemStack target = ACTIVE_WHITELIST_TARGET.get();
        if (target != null && !target.isEmpty()) {
            if (GenericStack.unwrapItemStack(target) != null) {
                return cache.allSorted();
            }
            List<RecipeHolder<?>> indexed = cache.byOutputItem().get(target.getItem());
            if (cache.unindexed().isEmpty()) {
                return indexed != null ? indexed : List.of();
            }
            if (indexed == null || indexed.isEmpty()) {
                return cache.unindexed();
            }
            List<RecipeHolder<?>> combined = new ArrayList<>(indexed.size() + cache.unindexed().size());
            combined.addAll(indexed);
            combined.addAll(cache.unindexed());
            return combined;
        }
        return cache.allSorted();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ExternalTypeCache buildExternalTypeCache(Level level, String recipeTypeId) {
        ResourceLocation rl = ResourceLocation.tryParse(recipeTypeId);
        if (rl == null) {
            return ExternalTypeCache.EMPTY;
        }
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(rl);
        if (type == null) {
            return ExternalTypeCache.EMPTY;
        }
        Collection<RecipeHolder<?>> raw = level.getRecipeManager().getAllRecipesFor(type);
        if (raw.isEmpty()) {
            return ExternalTypeCache.EMPTY;
        }
        List<ScoredHolder<RecipeHolder<?>>> scored = new ArrayList<>(raw.size());
        for (RecipeHolder<?> holder : raw) {
            RecipeScore score = scoreExternalRecipe(holder);
            scored.add(new ScoredHolder<>(holder, score));
        }
        scored.sort(SCORED_COMPARATOR);
        List<RecipeHolder<?>> sorted = new ArrayList<>(scored.size());
        Map<Item, List<RecipeHolder<?>>> byItem = new java.util.HashMap<>();
        List<RecipeHolder<?>> unindexed = new ArrayList<>();
        RegistryAccess regAccess = level.registryAccess();

        for (ScoredHolder<RecipeHolder<?>> sh : scored) {
            RecipeHolder<?> holder = sh.holder();
            sorted.add(holder);
            Set<Item> outs = extractOutputItemsForIndex(holder.value(), regAccess);
            if (outs.isEmpty()) {
                unindexed.add(holder);
            } else {
                for (Item item : outs) {
                    byItem.computeIfAbsent(item, k -> new ArrayList<>()).add(holder);
                }
            }
        }
        Map<Item, List<RecipeHolder<?>>> immutableByItem = new java.util.HashMap<>(byItem.size());
        for (Map.Entry<Item, List<RecipeHolder<?>>> e : byItem.entrySet()) {
            immutableByItem.put(e.getKey(), List.copyOf(e.getValue()));
        }
        return new ExternalTypeCache(List.copyOf(sorted), immutableByItem, List.copyOf(unindexed));
    }

    private static Set<Item> extractOutputItemsForIndex(Recipe<?> recipe, RegistryAccess regAccess) {
        Set<Item> result = new HashSet<>();
        try {
            ItemStack main = recipe.getResultItem(regAccess);
            if (main != null && !main.isEmpty()) {
                result.add(main.getItem());
            }
        } catch (Throwable ignored) {
        }
        try {
            Object rollables = invokeNoArgQuiet(recipe, "getRollableResults");
            if (rollables instanceof List<?> list) {
                for (Object elem : list) {
                    if (elem == null) {
                        continue;
                    }
                    Object st = invokeNoArgQuiet(elem, "getStack");
                    if (st == null) {
                        st = invokeNoArgQuiet(elem, "stack");
                    }
                    if (st instanceof ItemStack stack && !stack.isEmpty()) {
                        result.add(stack.getItem());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object outputs = invokeNoArgQuiet(recipe, "getOutputs");
            if (outputs == null) {
                outputs = invokeNoArgQuiet(recipe, "outputs");
            }
            if (outputs instanceof List<?> list) {
                for (Object elem : list) {
                    if (elem instanceof ItemStack stack && !stack.isEmpty()) {
                        result.add(stack.getItem());
                    } else if (elem != null) {
                        Object st = invokeNoArgQuiet(elem, "getItemStack");
                        if (st instanceof ItemStack stack && !stack.isEmpty()) {
                            result.add(stack.getItem());
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    /**
     * Checks whether a recipe's output stack matches a whitelist ghost slot target.
     * Matches by item, and when the target has a {@code recipe_group} (e.g. filled module) or
     * custom data components (e.g. potions/enchantments), requires matching components as well.
     */
    public static boolean matchesWhitelistTarget(ItemStack recipeOutput, ItemStack target) {
        if (recipeOutput.isEmpty() || target.isEmpty()) {
            return false;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(target);
        if (unwrapped != null) {
            return unwrapped.what() instanceof AEItemKey itemKey && itemKey.matches(recipeOutput);
        }
        if (!ItemStack.isSameItem(recipeOutput, target)) {
            return false;
        }
        if (ModuleRecipeGroups.isFilled(target) || ModuleRecipeGroups.isFilled(recipeOutput)) {
            return ItemStack.isSameItemSameComponents(recipeOutput, target);
        }
        // If the target ghost item carries custom components (e.g. potion contents), require exact component match
        if (!target.getComponentsPatch().isEmpty()) {
            return ItemStack.isSameItemSameComponents(recipeOutput, target);
        }
        return true;
    }

    public static boolean matchesWhitelistFluidTarget(net.neoforged.neoforge.fluids.FluidStack recipeOutput, ItemStack target) {
        if (recipeOutput == null || recipeOutput.isEmpty() || target == null || target.isEmpty()) {
            return false;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(target);
        return unwrapped != null
                && unwrapped.what() instanceof AEFluidKey fluidKey
                && fluidKey.matches(recipeOutput);
    }

    public static boolean matchesWhitelistGenericKeyTarget(@Nullable AEKey recipeOutput, ItemStack target) {
        if (recipeOutput == null || target == null || target.isEmpty()) {
            return false;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(target);
        return unwrapped != null && unwrapped.what().equals(recipeOutput);
    }

    private static synchronized void rebuildSakuraCache(RecipeManager recipeManager, long targetGen) {
        if (builtSakuraGeneration == targetGen) {
            return;
        }
        Map<SakuraMachineType, List<ScoredHolder<RecipeHolder<SakuraMachineRecipe>>>> grouped =
                new EnumMap<>(SakuraMachineType.class);
        for (SakuraMachineType type : SakuraMachineType.values()) {
            grouped.put(type, new ArrayList<>());
        }
        for (RecipeHolder<SakuraMachineRecipe> holder : recipeManager.getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get())) {
            SakuraMachineRecipe recipe = holder.value();
            RecipeScore score = scoreSakuraRecipe(holder);
            grouped.get(recipe.machine()).add(new ScoredHolder<>(holder, score));
        }
        Map<SakuraMachineType, List<RecipeHolder<SakuraMachineRecipe>>> finalMap =
                new EnumMap<>(SakuraMachineType.class);
        for (Map.Entry<SakuraMachineType, List<ScoredHolder<RecipeHolder<SakuraMachineRecipe>>>> entry : grouped.entrySet()) {
            List<ScoredHolder<RecipeHolder<SakuraMachineRecipe>>> list = entry.getValue();
            list.sort(SCORED_COMPARATOR);
            List<RecipeHolder<SakuraMachineRecipe>> sorted = new ArrayList<>(list.size());
            for (ScoredHolder<RecipeHolder<SakuraMachineRecipe>> sh : list) {
                sorted.add(sh.holder());
            }
            finalMap.put(entry.getKey(), List.copyOf(sorted));
        }
        sortedSakuraByMachine = finalMap;
        builtSakuraGeneration = targetGen;
    }

    private record RecipeScore(int distinctTypes, long totalItemQty, long totalFluidQty, String recipeId) {
    }

    private record ScoredHolder<T>(T holder, RecipeScore score) {
    }

    private static final Comparator<ScoredHolder<?>> SCORED_COMPARATOR = (a, b) -> {
        RecipeScore sa = a.score();
        RecipeScore sb = b.score();
        int cmp = Integer.compare(sb.distinctTypes(), sa.distinctTypes());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Long.compare(sb.totalItemQty(), sa.totalItemQty());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Long.compare(sb.totalFluidQty(), sa.totalFluidQty());
        if (cmp != 0) {
            return cmp;
        }
        return sa.recipeId().compareTo(sb.recipeId());
    };

    private static RecipeScore scoreSakuraRecipe(RecipeHolder<SakuraMachineRecipe> holder) {
        SakuraMachineRecipe r = holder.value();
        Set<String> distinctKeys = new HashSet<>();
        long totalItems = 0L;
        for (SizedIngredient si : r.itemInputs()) {
            if (si.count() > 0 && !si.ingredient().isEmpty()) {
                distinctKeys.add(canonicalIngredientKey(si.ingredient()));
                totalItems += si.count();
            }
        }
        if (r.catalyst().isPresent() && !r.catalyst().get().isEmpty()) {
            distinctKeys.add("cat:" + canonicalIngredientKey(r.catalyst().get()));
        }
        long totalFluid = 0L;
        if (r.fluidInput().isPresent() && r.fluidInput().get().amount() > 0) {
            distinctKeys.add("fluid:" + r.fluidInput().get().ingredient());
            totalFluid = r.fluidInput().get().amount();
        }
        return new RecipeScore(distinctKeys.size(), totalItems, totalFluid, holder.id().toString());
    }

    private static RecipeScore scoreExternalRecipe(RecipeHolder<?> holder) {
        Recipe<?> recipe = holder.value();
        Set<String> distinctKeys = new HashSet<>();
        long totalItems = 0L;
        long totalFluid = 0L;

        try {
            // Standard recipe ingredients
            for (Ingredient ing : recipe.getIngredients()) {
                if (ing != null && !ing.isEmpty()) {
                    distinctKeys.add(canonicalIngredientKey(ing));
                    totalItems += 1L;
                }
            }
        } catch (Throwable ignored) {
        }

        try {
            // Farmer's Delight / Avaritia Delight Cooking Pot container item (e.g. Bowl / Glass Bottle)
            Object containerObj = invokeNoArgQuiet(recipe, "getOutputContainer");
            if (containerObj instanceof ItemStack container && !container.isEmpty()) {
                distinctKeys.add("container:" + BuiltInRegistries.ITEM.getKey(container.getItem()));
                totalItems += container.getCount();
            }
        } catch (Throwable ignored) {
        }

        try {
            // ExtendedCrafting Combination center input
            Object center = invokeNoArgQuiet(recipe, "getInput");
            if (center instanceof Ingredient ing && !ing.isEmpty()) {
                distinctKeys.add("center:" + canonicalIngredientKey(ing));
                totalItems += 1L;
            }
        } catch (Throwable ignored) {
        }

        try {
            // Create / modded fluid ingredients (getFluidIngredients)
            Object flObj = invokeNoArgQuiet(recipe, "getFluidIngredients");
            if (flObj instanceof List<?> flList && !flList.isEmpty()) {
                int idx = 0;
                for (Object elem : flList) {
                    if (elem != null) {
                        distinctKeys.add("fluid#" + idx + ":" + elem);
                        Object amt = invokeNoArgQuiet(elem, "amount");
                        if (amt == null) {
                            amt = invokeNoArgQuiet(elem, "getRequiredAmount");
                        }
                        if (amt instanceof Number n) {
                            totalFluid += n.longValue();
                        } else {
                            totalFluid += 1000L;
                        }
                        idx++;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        try {
            // SizedIngredient-based inputs (e.g. EnderIO Alloy Smelter getInputs)
            if (totalItems == 0L) {
                Object inputsObj = invokeNoArgQuiet(recipe, "getInputs");
                if (inputsObj instanceof List<?> list && !list.isEmpty()) {
                    for (Object elem : list) {
                        if (elem instanceof SizedIngredient si && si.count() > 0 && !si.ingredient().isEmpty()) {
                            distinctKeys.add(canonicalIngredientKey(si.ingredient()));
                            totalItems += si.count();
                        } else if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            distinctKeys.add(canonicalIngredientKey(ing));
                            totalItems += 1L;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return new RecipeScore(distinctKeys.size(), totalItems, totalFluid, holder.id().toString());
    }

    private static String canonicalIngredientKey(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return ing.toString();
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(items.length, 4);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(BuiltInRegistries.ITEM.getKey(items[i].getItem()));
            if (!items[i].isComponentsPatchEmpty()) {
                sb.append(items[i].getComponentsPatch().toString());
            }
        }
        sb.append('#').append(items.length);
        return sb.toString();
    }

    @Nullable
    private static Object invokeNoArgQuiet(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
