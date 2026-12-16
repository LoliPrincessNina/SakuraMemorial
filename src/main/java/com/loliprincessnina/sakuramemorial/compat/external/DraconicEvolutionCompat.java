package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for Draconic Evolution Fusion Crafting
 * ({@code draconicevolution:fusion_crafting}) used by Sakura Fusion Core.
 * - Supports 4-tier Fusion Molds with downward compatibility (higher tier molds run lower tier recipes).
 * - Aggregates duplicate ingredients in each Fusion Recipe before matching.
 * - Aggregates items across all 36 (4x9) input slots by item+components for flexible placement.
 */
public final class DraconicEvolutionCompat {

    public static final String MOD_ID = "draconicevolution";
    private static final ResourceLocation FUSION_TYPE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "fusion_crafting");
    private static final int DEFAULT_FUSION_TICKS = 100;

    private DraconicEvolutionCompat() {
    }

    public static int getMoldTier(ItemStack functionStack) {
        if (functionStack.isEmpty()) {
            return -1;
        }
        Item item = functionStack.getItem();
        if (item == ModItems.BASIC_FUSION_MODULE.get()) return 0;
        if (item == ModItems.WYVERN_FUSION_MODULE.get()) return 1;
        if (item == ModItems.DRACONIC_FUSION_MODULE.get()) return 2;
        if (item == ModItems.CHAOTIC_FUSION_MODULE.get()) return 3;
        return -1;
    }

    public static Item getMoldForTier(int tier) {
        return switch (tier) {
            case 0 -> ModItems.BASIC_FUSION_MODULE.get();
            case 1 -> ModItems.WYVERN_FUSION_MODULE.get();
            case 2 -> ModItems.DRACONIC_FUSION_MODULE.get();
            default -> ModItems.CHAOTIC_FUSION_MODULE.get();
        };
    }

    private static final class AggregatedReq {
        final Ingredient ingredient;
        final int rawTestCount;
        int totalCount;
        final boolean consume;

        AggregatedReq(Ingredient ingredient, int rawTestCount, int totalCount, boolean consume) {
            this.ingredient = ingredient;
            this.rawTestCount = rawTestCount;
            this.totalCount = totalCount;
            this.consume = consume;
        }
    }

    public static Optional<MachineDynamicMatch> matchFusion(
            Level level,
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int moldTier = getMoldTier(functionStack);
        if (moldTier < 0 || level == null) {
            return Optional.empty();
        }

        for (Recipe<?> recipe : getFusionRecipes(level)) {
            try {
                int recipeTier = extractRecipeTier(recipe);
                // Higher-tier molds are downward-compatible with lower-tier recipes
                if (recipeTier < 0 || moldTier < recipeTier) {
                    continue;
                }

                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    continue;
                }

                List<AggregatedReq> requirements = extractAggregatedRequirements(recipe);
                if (requirements.isEmpty()) {
                    continue;
                }

                // Quick 1-batch check across all 36 input slots (aggregated by item type)
                if (allocateForBatches(inputItems, requirements, 1) == null) {
                    continue;
                }

                // Binary search exact max satisfiable parallel batch count up to maxParallel
                int low = 1;
                int high = Math.max(1, maxParallel);
                int maxBatch = 1;
                while (low <= high) {
                    int mid = (low + high) >>> 1;
                    if (allocateForBatches(inputItems, requirements, mid) != null) {
                        maxBatch = mid;
                        low = mid + 1;
                    } else {
                        high = mid - 1;
                    }
                }

                double aeEnergy = extractAeEnergy(recipe);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledOut = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaledOut, Optional.empty())) {
                        int[] finalConsume = allocateForBatches(inputItems, requirements, b);
                        if (finalConsume == null) {
                            continue;
                        }
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        return Optional.of(new MachineDynamicMatch(
                                aeEnergy,
                                DEFAULT_FUSION_TICKS,
                                finalBatch,
                                () -> {
                                    for (int s = 0; s < finalConsume.length; s++) {
                                        if (finalConsume[s] > 0) {
                                            inputItems.extractItem(s, finalConsume[s], false);
                                        }
                                    }
                                    sink.deliver(
                                            MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch),
                                            Optional.empty()
                                    );
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Collects all Draconic Evolution Fusion Crafting recipes for the dedicated Sakura Fusion Core JEI category.
     * Displays ONLY the minimum required mold tier for each recipe and aggregated input counts.
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        if (level == null) {
            return results;
        }
        for (Recipe<?> recipe : getFusionRecipes(level)) {
            try {
                int recipeTier = extractRecipeTier(recipe);
                if (recipeTier < 0) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    continue;
                }
                List<AggregatedReq> reqs = extractAggregatedRequirements(recipe);
                if (reqs.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> inputs = new ArrayList<>(reqs.size());
                for (AggregatedReq req : reqs) {
                    inputs.add(new SizedIngredient(req.ingredient, req.totalCount));
                }
                Ingredient minMold = Ingredient.of(getMoldForTier(recipeTier));
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FUSION_CORE,
                        SakuraMachineMode.FUSION_CRAFTING,
                        minMold,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractAeEnergy(recipe),
                        DEFAULT_FUSION_TICKS,
                        null,
                        null
                ));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    /**
     * Allocates exact per-slot consume counts for {@code batches} parallel runs across all 36 input slots.
     * Supports items scattered across any number of slots and non-consumed ingredients.
     * Returns {@code null} if the inventory cannot satisfy the aggregated totals.
     */
    private static int[] allocateForBatches(ItemStackHandler handler, List<AggregatedReq> reqs, int batches) {
        int slots = handler.getSlots();
        int[] remaining = new int[slots];
        for (int i = 0; i < slots; i++) {
            remaining[i] = handler.getStackInSlot(i).getCount();
        }
        int[] consumed = new int[slots];

        // 1. Reserve non-consumed ingredients first (only need req.totalCount once regardless of batch count)
        for (AggregatedReq req : reqs) {
            if (req.consume) {
                continue;
            }
            int needed = req.totalCount;
            for (int s = 0; s < slots && needed > 0; s++) {
                if (remaining[s] <= 0) {
                    continue;
                }
                ItemStack stack = handler.getStackInSlot(s);
                if (!stack.isEmpty() && matchesIngredientIgnoringCount(req.ingredient, stack, req.rawTestCount)) {
                    int take = Math.min(needed, remaining[s]);
                    remaining[s] -= take;
                    needed -= take;
                }
            }
            if (needed > 0) {
                return null;
            }
        }

        // 2. Allocate consumed ingredients (need req.totalCount * batches total across all matching slots)
        for (AggregatedReq req : reqs) {
            if (!req.consume) {
                continue;
            }
            long neededLong = (long) req.totalCount * (long) batches;
            if (neededLong > Integer.MAX_VALUE) {
                return null;
            }
            int needed = (int) neededLong;
            for (int s = 0; s < slots && needed > 0; s++) {
                if (remaining[s] <= 0) {
                    continue;
                }
                ItemStack stack = handler.getStackInSlot(s);
                if (!stack.isEmpty() && matchesIngredientIgnoringCount(req.ingredient, stack, req.rawTestCount)) {
                    int take = Math.min(needed, remaining[s]);
                    remaining[s] -= take;
                    consumed[s] += take;
                    needed -= take;
                }
            }
            if (needed > 0) {
                return null;
            }
        }

        return consumed;
    }

    private static List<AggregatedReq> extractAggregatedRequirements(Recipe<?> recipe) throws Exception {
        Map<String, AggregatedReq> grouped = new LinkedHashMap<>();

        // 1. Catalyst (always consumed)
        Method getCatalyst = recipe.getClass().getMethod("getCatalyst");
        Object catObj = getCatalyst.invoke(recipe);
        if (catObj instanceof Ingredient catalyst && !catalyst.isEmpty()) {
            int count = extractIngredientCount(catalyst);
            addAggregated(grouped, catalyst, count, true);
        }

        // 2. Fusion ingredients (each has get() -> Ingredient and consume() -> boolean)
        Method fusionIngredientsMethod = recipe.getClass().getMethod("fusionIngredients");
        Object listObj = fusionIngredientsMethod.invoke(recipe);
        if (listObj instanceof List<?> list) {
            for (Object entry : list) {
                if (entry == null) {
                    continue;
                }
                Object ingObj = entry.getClass().getMethod("get").invoke(entry);
                Object consumeObj = entry.getClass().getMethod("consume").invoke(entry);
                if (ingObj instanceof Ingredient ing && !ing.isEmpty()) {
                    boolean consume = !(consumeObj instanceof Boolean b) || b;
                    int count = extractIngredientCount(ing);
                    addAggregated(grouped, ing, count, consume);
                }
            }
        }

        return new ArrayList<>(grouped.values());
    }

    private static void addAggregated(Map<String, AggregatedReq> grouped, Ingredient ing, int count, boolean consume) {
        String key = (consume ? "C:" : "K:") + ingredientSignature(ing);
        AggregatedReq existing = grouped.get(key);
        if (existing != null) {
            existing.totalCount += count;
        } else {
            grouped.put(key, new AggregatedReq(ing, count, count, consume));
        }
    }

    private static int extractIngredientCount(Ingredient ing) {
        ICustomIngredient custom = ing.getCustomIngredient();
        if (custom != null) {
            try {
                Method getCount = custom.getClass().getMethod("getCount");
                Object res = getCount.invoke(custom);
                if (res instanceof Number n && n.intValue() > 0) {
                    return n.intValue();
                }
            } catch (Throwable ignored) {
            }
        }
        ItemStack[] items = ing.getItems();
        if (items.length > 0 && items[0].getCount() > 1) {
            return items[0].getCount();
        }
        return 1;
    }

    private static boolean matchesIngredientIgnoringCount(Ingredient ing, ItemStack stack, int rawTestCount) {
        if (stack.isEmpty()) {
            return false;
        }
        if (rawTestCount <= 1 || stack.getCount() >= rawTestCount) {
            return ing.test(stack);
        }
        return ing.test(stack.copyWithCount(rawTestCount));
    }

    private static String ingredientSignature(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return "empty";
        }
        String[] parts = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            ItemStack st = items[i];
            parts[i] = BuiltInRegistries.ITEM.getKey(st.getItem()) + "|" + st.getComponents().toString();
        }
        Arrays.sort(parts);
        return String.join(";", parts);
    }

    private static int extractRecipeTier(Recipe<?> recipe) {
        try {
            Object tierObj = recipe.getClass().getMethod("getRecipeTier").invoke(recipe);
            if (tierObj == null) {
                return -1;
            }
            try {
                Field indexField = tierObj.getClass().getField("index");
                return indexField.getInt(tierObj);
            } catch (Throwable ignored) {
            }
            if (tierObj instanceof Enum<?> e) {
                return e.ordinal();
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private static double extractAeEnergy(Recipe<?> recipe) {
        try {
            Object cost = recipe.getClass().getMethod("getEnergyCost").invoke(recipe);
            if (cost instanceof Number n && n.doubleValue() > 0.0) {
                // Convert FE/OP to AE using mod standard 1 AE = 2 FE
                return Math.max(1000.0, n.doubleValue() / 2.0);
            }
        } catch (Throwable ignored) {
        }
        return 50_000.0;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Recipe<?>> getFusionRecipes(Level level) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(FUSION_TYPE_ID);
        if (type == null) {
            return List.of();
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }
}
