package com.sakurarina.sakuramemorial.recipe;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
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

import java.lang.reflect.Field;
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
    private static final ThreadLocal<Boolean> ACTIVE_WHITELIST_MATCH_COMPONENTS =
            ThreadLocal.withInitial(() -> Boolean.TRUE);

    /**
     * Items whose identity/recipe output is inherently distinguished by DataComponents (NBT)
     * despite sharing a single item registry ID. Always require exact component matching in whitelists
     * even when the machine's global whitelist toggle is set to "Ignore Components".
     */
    private static final Set<ResourceLocation> FORCE_COMPONENT_MATCH_ITEMS = Set.of(
            // Sakura Memorial
            ResourceLocation.parse("sakuramemorial:filled_module"),
            // Vanilla Minecraft
            ResourceLocation.parse("minecraft:potion"),
            ResourceLocation.parse("minecraft:splash_potion"),
            ResourceLocation.parse("minecraft:lingering_potion"),
            ResourceLocation.parse("minecraft:tipped_arrow"),
            ResourceLocation.parse("minecraft:enchanted_book"),
            ResourceLocation.parse("minecraft:suspicious_stew"),
            ResourceLocation.parse("minecraft:filled_map"),
            ResourceLocation.parse("minecraft:goat_horn"),
            ResourceLocation.parse("minecraft:spawner"),
            ResourceLocation.parse("minecraft:trial_spawner"),
            ResourceLocation.parse("minecraft:ominous_bottle"),
            ResourceLocation.parse("minecraft:firework_rocket"),
            ResourceLocation.parse("minecraft:firework_star"),
            ResourceLocation.parse("minecraft:painting"),
            ResourceLocation.parse("minecraft:written_book"),
            ResourceLocation.parse("minecraft:player_head"),
            // Productive Bees
            ResourceLocation.parse("productivebees:configurable_honeycomb"),
            ResourceLocation.parse("productivebees:configurable_comb"),
            ResourceLocation.parse("productivebees:spawn_egg_configurable_bee"),
            ResourceLocation.parse("productivebees:gene"),
            ResourceLocation.parse("productivebees:bee_cage"),
            ResourceLocation.parse("productivebees:sturdy_bee_cage"),
            // Extended Crafting & Re-Avaritia
            ResourceLocation.parse("extendedcrafting:singularity"),
            ResourceLocation.parse("avaritia:singularity"),
            // EnderIO / AE2 / Other Mod Compat
            ResourceLocation.parse("enderio:filled_soul_vial"),
            ResourceLocation.parse("enderio:broken_spawner"),
            ResourceLocation.parse("ae2:facade"),
            ResourceLocation.parse("mysticalagriculture:soul_jar"),
            ResourceLocation.parse("pneumaticcraft:spawner_core"),
            ResourceLocation.parse("apotheosis:gem"),
            ResourceLocation.parse("occultism:soul_gem"),
            ResourceLocation.parse("industrialforegoing:mob_imprisonment_tool")
    );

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
        return withWhitelistTarget(target, true, action);
    }

    public static <T> T withWhitelistTarget(
            @Nullable ItemStack target, boolean matchComponents, java.util.function.Supplier<T> action
    ) {
        ItemStack prev = ACTIVE_WHITELIST_TARGET.get();
        Boolean prevMatch = ACTIVE_WHITELIST_MATCH_COMPONENTS.get();
        try {
            ACTIVE_WHITELIST_TARGET.set((target == null || target.isEmpty()) ? null : target);
            ACTIVE_WHITELIST_MATCH_COMPONENTS.set(matchComponents);
            return action.get();
        } finally {
            if (prev == null) {
                ACTIVE_WHITELIST_TARGET.remove();
            } else {
                ACTIVE_WHITELIST_TARGET.set(prev);
            }
            if (prevMatch == null) {
                ACTIVE_WHITELIST_MATCH_COMPONENTS.remove();
            } else {
                ACTIVE_WHITELIST_MATCH_COMPONENTS.set(prevMatch);
            }
        }
    }

    @Nullable
    public static ItemStack getActiveWhitelistTarget() {
        return ACTIVE_WHITELIST_TARGET.get();
    }

    public static boolean isActiveWhitelistMatchComponents() {
        Boolean v = ACTIVE_WHITELIST_MATCH_COMPONENTS.get();
        return v == null || v;
    }

    public static boolean isComponentDrivenItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (ModuleRecipeGroups.isFilled(stack)) {
            return true;
        }
        return FORCE_COMPONENT_MATCH_ITEMS.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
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
            if (rollables instanceof Collection<?> list) {
                for (Object elem : list) {
                    addIndexedOutputElem(elem, result);
                }
            }
        } catch (Throwable ignored) {
        }
        for (String name : List.of(
                "getResultStacks", "itemResults", "getItemResults",
                "results", "getResults", "getItemOutputs",
                "getOutputs", "outputs", "products", "getProducts")) {
            try {
                Object outputs = invokeOrReadQuiet(recipe, name);
                if (outputs instanceof Collection<?> list) {
                    for (Object elem : list) {
                        addIndexedOutputElem(elem, result);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        for (String singleName : List.of("getResultStack", "result", "output", "getOutput")) {
            try {
                Object single = invokeOrReadQuiet(recipe, singleName);
                addIndexedOutputElem(single, result);
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    private static void addIndexedOutputElem(@Nullable Object elem, Set<Item> result) {
        if (elem == null) {
            return;
        }
        if (elem instanceof ItemStack stack && !stack.isEmpty()) {
            result.add(stack.getItem());
            return;
        }
        if (elem instanceof GenericStack gs && gs.amount() > 0L && gs.what() instanceof AEItemKey ik) {
            result.add(ik.getItem());
            return;
        }
        Object st = invokeNoArgQuiet(elem, "getStack");
        if (st == null) st = invokeNoArgQuiet(elem, "getItemStack");
        if (st == null) st = invokeOrReadQuiet(elem, "stack");
        if (st == null) st = invokeOrReadQuiet(elem, "item");
        if (st instanceof ItemStack stack && !stack.isEmpty()) {
            result.add(stack.getItem());
        } else if (st instanceof Item item && item != net.minecraft.world.item.Items.AIR) {
            result.add(item);
        }
    }

    /**
     * Checks whether a recipe's output stack matches a whitelist ghost slot target using the
     * active thread-local component matching mode (defaults to {@code true}).
     */
    public static boolean matchesWhitelistTarget(ItemStack recipeOutput, ItemStack target) {
        return matchesWhitelistTarget(recipeOutput, target, isActiveWhitelistMatchComponents());
    }

    /**
     * Checks whether a recipe's output stack matches a whitelist ghost slot target.
     * Inherently component-driven items (filled modules, potions, singularities, spawners, etc.)
     * always require exact component matching regardless of {@code matchComponents}.
     */
    public static boolean matchesWhitelistTarget(ItemStack recipeOutput, ItemStack target, boolean matchComponents) {
        if (recipeOutput.isEmpty() || target.isEmpty()) {
            return false;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(target);
        if (unwrapped != null) {
            if (!(unwrapped.what() instanceof AEItemKey itemKey)) {
                return false;
            }
            if (matchComponents || isComponentDrivenItem(recipeOutput) || isComponentDrivenItem(itemKey.toStack())) {
                return itemKey.matches(recipeOutput);
            }
            return itemKey.getItem() == recipeOutput.getItem();
        }
        if (!ItemStack.isSameItem(recipeOutput, target)) {
            return false;
        }
        if (isComponentDrivenItem(target) || isComponentDrivenItem(recipeOutput)) {
            return ItemStack.isSameItemSameComponents(recipeOutput, target);
        }
        // If exact component matching is enabled and the target ghost item carries custom components, require exact match
        if (matchComponents && !target.getComponentsPatch().isEmpty()) {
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

    private record RecipeScore(int priority, int distinctTypes, long totalItemQty, long totalFluidQty, String recipeId) {
    }

    private record ScoredHolder<T>(T holder, RecipeScore score) {
    }

    private static final Comparator<ScoredHolder<?>> SCORED_COMPARATOR = (a, b) -> {
        RecipeScore sa = a.score();
        RecipeScore sb = b.score();
        int cmp = Integer.compare(sb.priority(), sa.priority());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(sb.distinctTypes(), sa.distinctTypes());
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
        for (var fi : r.allFluidInputs()) {
            if (fi.amount() > 0) {
                distinctKeys.add("fluid:" + fi.ingredient());
                totalFluid += fi.amount();
            }
        }
        if (r.genericKeyInputs() != null) {
            for (GenericStack gs : r.genericKeyInputs()) {
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    distinctKeys.add("key:" + gs.what().getType().getId() + ":" + gs.what().getId());
                    totalFluid += gs.amount();
                }
            }
        }
        for (ChemicalStackSpec cs : r.allChemicalInputs()) {
            distinctKeys.add("chem:" + cs.chemicalId());
            totalFluid += cs.amount();
        }
        return new RecipeScore(0, distinctKeys.size(), totalItems, totalFluid, holder.id().toString());
    }

    private static RecipeScore scoreExternalRecipe(RecipeHolder<?> holder) {
        Recipe<?> recipe = holder.value();
        Set<String> distinctKeys = new HashSet<>();
        long totalItems = 0L;
        long totalFluid = 0L;
        int priority = 0;

        try {
            Object prioObj = invokeOrReadQuiet(recipe, "priority");
            if (prioObj instanceof Number n) {
                priority = n.intValue();
            }
        } catch (Throwable ignored) {
        }

        // 1. Prefer counted input collections first (e.g. AE2LT inputs / itemInputs, EnderIO getInputs, AE2 addon wrappers)
        //    because Recipe#getIngredients() strips stack counts down to 1!
        for (String name : List.of(
                "itemInputs", "getItemInputs", "inputs", "getInputs",
                "getInputItems", "inputItems", "getSizedIngredients", "sizedIngredients")) {
            try {
                Object inputsObj = invokeOrReadQuiet(recipe, name);
                if (inputsObj instanceof Collection<?> list && !list.isEmpty()) {
                    long addedItems = 0L;
                    long addedFluids = 0L;
                    for (Object elem : list) {
                        if (elem == null) {
                            continue;
                        }
                        if (elem instanceof SizedIngredient si && si.count() > 0 && !si.ingredient().isEmpty()) {
                            distinctKeys.add(canonicalIngredientKey(si.ingredient()));
                            addedItems += si.count();
                        } else if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            distinctKeys.add(canonicalIngredientKey(ing));
                            addedItems += 1L;
                        } else if (elem instanceof ItemStack st && !st.isEmpty()) {
                            distinctKeys.add("item:" + BuiltInRegistries.ITEM.getKey(st.getItem()));
                            addedItems += st.getCount();
                        } else if (elem instanceof GenericStack gs && gs.amount() > 0L) {
                            if (gs.what() instanceof AEItemKey ik) {
                                distinctKeys.add("aeitem:" + ik.getId());
                                addedItems += gs.amount();
                            } else if (gs.what() instanceof AEFluidKey fk) {
                                distinctKeys.add("aefluid:" + fk.getId());
                                addedFluids += gs.amount();
                            }
                        } else {
                            Object innerIng = invokeOrReadQuiet(elem, "ingredient");
                            if (innerIng == null) innerIng = invokeNoArgQuiet(elem, "getIngredient");
                            Object amtObj = invokeOrReadQuiet(elem, "count");
                            if (amtObj == null) amtObj = invokeNoArgQuiet(elem, "getCount");
                            if (amtObj == null) amtObj = invokeOrReadQuiet(elem, "amount");
                            if (amtObj == null) amtObj = invokeNoArgQuiet(elem, "getAmount");
                            long count = (amtObj instanceof Number n && n.longValue() > 0L) ? n.longValue() : 1L;
                            if (innerIng instanceof Ingredient ing && !ing.isEmpty()) {
                                distinctKeys.add(canonicalIngredientKey(ing));
                                addedItems += count;
                            } else {
                                Object innerStack = invokeOrReadQuiet(elem, "stack");
                                if (innerStack == null) innerStack = invokeNoArgQuiet(elem, "getStack");
                                if (innerStack == null) innerStack = invokeOrReadQuiet(elem, "item");
                                if (innerStack instanceof ItemStack st && !st.isEmpty()) {
                                    distinctKeys.add("item:" + BuiltInRegistries.ITEM.getKey(st.getItem()));
                                    addedItems += (amtObj instanceof Number) ? count : Math.max(1, st.getCount());
                                }
                            }
                        }
                    }
                    if (addedItems > 0L || addedFluids > 0L) {
                        totalItems += addedItems;
                        totalFluid += addedFluids;
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // 2. Standard Recipe#getIngredients() fallback when no counted inputs collection matched
        if (totalItems == 0L) {
            try {
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        distinctKeys.add(canonicalIngredientKey(ing));
                        totalItems += 1L;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        try {
            Object totalCnt = invokeNoArgQuiet(recipe, "totalInputCount");
            if (totalCnt instanceof Number n && n.longValue() > totalItems) {
                totalItems = n.longValue();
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

        if (totalFluid == 0L) {
            try {
                Object singleFl = invokeOrReadQuiet(recipe, "fluidInput");
                if (singleFl == null) singleFl = invokeNoArgQuiet(recipe, "getFluidInput");
                if (singleFl == null) singleFl = invokeNoArgQuiet(recipe, "getFluid");
                if (singleFl instanceof net.neoforged.neoforge.fluids.FluidStack fs && !fs.isEmpty()) {
                    distinctKeys.add("fluid:" + BuiltInRegistries.FLUID.getKey(fs.getFluid()));
                    totalFluid += fs.getAmount();
                } else if (singleFl instanceof net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient sfi && sfi.amount() > 0) {
                    distinctKeys.add("fluid:" + sfi.ingredient());
                    totalFluid += sfi.amount();
                } else {
                    Object flAmt = invokeNoArgQuiet(recipe, "inputFluidAmount");
                    if (flAmt instanceof Number n && n.longValue() > 0L) {
                        distinctKeys.add("fluid:amount");
                        totalFluid += n.longValue();
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        return new RecipeScore(priority, distinctKeys.size(), totalItems, totalFluid, holder.id().toString());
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
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static Object invokeOrReadQuiet(Object target, String name) {
        Object res = invokeNoArgQuiet(target, name);
        if (res != null || target == null) {
            return res;
        }
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(name);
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
}
