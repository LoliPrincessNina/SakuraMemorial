package com.sakurarina.sakuramemorial.compat.ae2;

import appeng.api.ids.AEComponents;
import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Reflection-safe adapter for AE2 Inscriber (ae2:inscriber) and Charger (ae2:charger) recipes.
 * Supports:
 * - Synthesizer (Press in Function Slot): 2-input inscriber recipes using that press (template not consumed)
 * - Disintegrator (AE Crushing Module): 1-input inscriber crushing recipes (middle only, empty top & bottom)
 * - Polymerizer (Processor Module): 3-input inscriber assembly recipes (top + middle + bottom)
 * - Refluentor (Charger Module): AE2 charger recipes (2,000 AE)
 */
public final class Ae2RecipeCompat {

    private static final ResourceLocation INSCRIBER_TYPE_ID = ResourceLocation.parse("ae2:inscriber");
    private static final ResourceLocation CHARGER_TYPE_ID = ResourceLocation.parse("ae2:charger");
    private static final ResourceLocation TRANSFORM_TYPE_ID = ResourceLocation.parse("ae2:transform");
    private static final ResourceLocation ENTANGLED_SINGULARITY_ID = ResourceLocation.parse("ae2:quantum_entangled_singularity");
    private static final AtomicLong NEXT_SINGULARITY_FREQ = new AtomicLong(System.currentTimeMillis() * 1000L);

    private Ae2RecipeCompat() {
    }

    /**
     * Sakura Synthesizer: Matches AE2 Inscriber 2-input recipes where either top or bottom matches the Press
     * placed in the Function Slot (the Press is not consumed).
     */
    public static Optional<MachineDynamicMatch> matchInscriberPress(
            Level level,
            ItemStack pressStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (pressStack.isEmpty()) {
            return Optional.empty();
        }
        boolean isUniversalPress = SakuraMachineRecipe.isUniversalPress(pressStack);
        ItemStack whitelistTarget = com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache.getActiveWhitelistTarget();
        boolean hasWhitelist = whitelistTarget != null && !whitelistTarget.isEmpty();

        Optional<MachineDynamicMatch> pressDupFallback = Optional.empty();
        for (RecipeHolder<?> holder : com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache
                .getSortedExternalRecipes(level, INSCRIBER_TYPE_ID.toString())) {
            InscriberParts parts = extractInscriberParts(holder.value(), level);
            if (parts == null || parts.middle().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            if (hasWhitelist && !com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache
                    .matchesWhitelistTarget(parts.result(), whitelistTarget)) {
                continue;
            }
            Ingredient templateIng = null;
            if (!parts.top().isEmpty() && parts.bottom().isEmpty()) {
                templateIng = parts.top();
            } else if (!parts.bottom().isEmpty() && parts.top().isEmpty()) {
                templateIng = parts.bottom();
            }
            if (templateIng == null) {
                continue;
            }
            boolean exactMatch = templateIng.test(pressStack);
            boolean universalMatch = isUniversalPress
                    && (parts.isInscribeMode() || matchesAnyPressIngredient(templateIng));
            if (!exactMatch && !universalMatch) {
                continue;
            }
            Optional<MachineDynamicMatch> match = matchIngredientsAndBuild(
                    inputItems, List.of(parts.middle()), List.of(1), parts.result(),
                    1000.0, 60, maxParallel, sink
            );
            if (match.isPresent()) {
                // When using Universal Press without an explicit whitelist target, prefer non-press outputs
                // (e.g. printed circuits) over press-duplication recipes if an input is shared.
                if (isUniversalPress && !exactMatch && !hasWhitelist && SakuraMachineRecipe.isAnyPress(parts.result())) {
                    if (pressDupFallback.isEmpty()) {
                        pressDupFallback = match;
                    }
                    continue;
                }
                return match;
            }
        }
        return pressDupFallback;
    }

    /**
     * Sakura Disintegrator (AE Crushing Module): Matches AE2 Inscriber 1-input crushing recipes
     * (middle input only, top and bottom both empty).
     */
    public static Optional<MachineDynamicMatch> matchInscriberCrushing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, INSCRIBER_TYPE_ID)) {
            InscriberParts parts = extractInscriberParts(recipe, level);
            if (parts == null || parts.middle().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            if (!parts.top().isEmpty() || !parts.bottom().isEmpty()) {
                continue;
            }
            Optional<MachineDynamicMatch> match = matchIngredientsAndBuild(
                    inputItems, List.of(parts.middle()), List.of(1), parts.result(),
                    1000.0, 60, maxParallel, sink
            );
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    /**
     * Sakura Polymerizer (Processor Module): Matches AE2 Inscriber 3-input assembly recipes
     * (top + middle + bottom all present).
     */
    public static Optional<MachineDynamicMatch> matchInscriberProcessor(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, INSCRIBER_TYPE_ID)) {
            InscriberParts parts = extractInscriberParts(recipe, level);
            if (parts == null || parts.middle().isEmpty() || parts.top().isEmpty() || parts.bottom().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            Optional<MachineDynamicMatch> match = matchIngredientsAndBuild(
                    inputItems,
                    List.of(parts.top(), parts.middle(), parts.bottom()),
                    List.of(1, 1, 1),
                    parts.result(),
                    1600.0,
                    80,
                    maxParallel,
                    sink
            );
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    /**
     * Sakura Refluentor (Charger Module): Matches all AE2 Charger recipes (2,000 AE).
     */
    public static Optional<MachineDynamicMatch> matchCharger(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, CHARGER_TYPE_ID)) {
            try {
                Method getIng = recipe.getClass().getMethod("getIngredient");
                Ingredient ingredient = (Ingredient) getIng.invoke(recipe);
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (ingredient == null || ingredient.isEmpty() || result.isEmpty()) {
                    continue;
                }
                Optional<MachineDynamicMatch> match = matchIngredientsAndBuild(
                        inputItems, List.of(ingredient), List.of(1), result,
                        2000.0, 80, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Sakura Refluentor (Any Fluid Bucket or AE2 Tiny TNT in Function Slot):
     * Matches AE2 In-World Transformation recipes (ae2:transform) without consuming the bucket or Tiny TNT.
     * Resolves methods via the public TransformCircumstance superclass so private subclasses (FluidType)
     * never throw IllegalAccessException, and supports Water, Lava, and any modded fluid tag in modpacks.
     */
    public static Optional<MachineDynamicMatch> matchTransform(
            Level level,
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (functionStack.isEmpty()) {
            return Optional.empty();
        }
        Item fnItem = functionStack.getItem();
        boolean isTinyTnt = SakuraMachineType.isTinyTnt(fnItem);
        Fluid bucketFluid = isTinyTnt ? Fluids.EMPTY : SakuraMachineType.extractBucketFluid(functionStack);
        if (!isTinyTnt && bucketFluid == Fluids.EMPTY) {
            return Optional.empty();
        }

        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TRANSFORM_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            try {
                Object circumstance = invokePublic(recipe, "getCircumstance");
                if (circumstance == null) {
                    continue;
                }
                boolean matchesTrigger;
                if (isTinyTnt) {
                    matchesTrigger = Boolean.TRUE.equals(invokePublic(circumstance, "isExplosion"));
                } else {
                    matchesTrigger = Boolean.TRUE.equals(invokePublic(circumstance, "isFluid"))
                            && Boolean.TRUE.equals(invokePublic(circumstance, "isFluid", new Class<?>[]{Fluid.class}, bucketFluid));
                }
                if (!matchesTrigger) {
                    continue;
                }

                List<Ingredient> ingredients = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (!ing.isEmpty()) {
                        ingredients.add(ing);
                        counts.add(1);
                    }
                }
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (ingredients.isEmpty() || result.isEmpty()) {
                    continue;
                }
                Optional<MachineDynamicMatch> match = (isTinyTnt && isQuantumEntangledSingularity(result))
                        ? matchEntangledSingularityTransform(inputItems, ingredients, counts, result, 1000.0, 60, maxParallel, sink)
                        : matchIngredientsAndBuild(inputItems, ingredients, counts, result, 1000.0, 60, maxParallel, sink);
                if (match.isPresent()) {
                    return match;
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Collects all unique filled fluid buckets referenced by loaded ae2:transform fluid recipes
     * (Water, Lava, and any modpack-added fluid tags) for JEI catalyst registration.
     */
    @SuppressWarnings("unchecked")
    public static List<ItemStack> collectTransformTriggerBuckets(Level level) {
        if (level == null) {
            return List.of();
        }
        Set<Item> seen = new LinkedHashSet<>();
        List<ItemStack> buckets = new ArrayList<>();
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TRANSFORM_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            try {
                Object circumstance = invokePublic(recipe, "getCircumstance");
                if (circumstance == null || !Boolean.TRUE.equals(invokePublic(circumstance, "isFluid"))) {
                    continue;
                }
                List<Fluid> fluids = (List<Fluid>) invokePublic(circumstance, "getFluidsForRendering");
                if (fluids != null) {
                    for (Fluid fluid : fluids) {
                        Item bucket = fluid.getBucket();
                        if (bucket != Items.AIR && seen.add(bucket)) {
                            buckets.add(new ItemStack(bucket));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return buckets;
    }

    /**
     * Collects all AE2 In-World Transformation recipes for display in Sakura Refluentor's JEI category,
     * showing the corresponding Fluid Bucket(s) or AE2 Tiny TNT in the Function Slot.
     */
    @SuppressWarnings("unchecked")
    public static List<SakuraJeiRecipe> collectTransformJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Item tinyTnt = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:tiny_tnt"));
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TRANSFORM_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            try {
                Object circumstance = invokePublic(recipe, "getCircumstance");
                if (circumstance == null) {
                    continue;
                }
                Ingredient trigger = Ingredient.EMPTY;
                if (Boolean.TRUE.equals(invokePublic(circumstance, "isExplosion"))) {
                    if (tinyTnt != Items.AIR) {
                        trigger = Ingredient.of(tinyTnt);
                    }
                } else if (Boolean.TRUE.equals(invokePublic(circumstance, "isFluid"))) {
                    List<Fluid> fluids = (List<Fluid>) invokePublic(circumstance, "getFluidsForRendering");
                    Set<Item> seen = new LinkedHashSet<>();
                    List<ItemStack> buckets = new ArrayList<>();
                    if (fluids != null) {
                        for (Fluid f : fluids) {
                            Item bucket = f.getBucket();
                            if (bucket != Items.AIR && seen.add(bucket)) {
                                buckets.add(new ItemStack(bucket));
                            }
                        }
                    }
                    if (!buckets.isEmpty()) {
                        trigger = Ingredient.of(buckets.stream());
                    }
                }
                if (trigger.isEmpty()) {
                    continue;
                }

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
                        SakuraMachineMode.WORLD_TRANSFORM,
                        trigger,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        1000.0,
                        60,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    private static Object invokePublic(Object target, String methodName) throws Exception {
        return invokePublic(target, methodName, new Class<?>[0]);
    }

    /**
     * Walks up the class hierarchy to find a public superclass/interface declaring the method
     * so invoking methods on private subclasses (such as AE2's TransformCircumstance$FluidType)
     * never fails with IllegalAccessException.
     */
    private static Object invokePublic(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            if (Modifier.isPublic(cls.getModifiers())) {
                try {
                    Method m = cls.getMethod(methodName, paramTypes);
                    return m.invoke(target, args);
                } catch (NoSuchMethodException ignored) {
                }
            }
            for (Class<?> iface : cls.getInterfaces()) {
                if (Modifier.isPublic(iface.getModifiers())) {
                    try {
                        Method m = iface.getMethod(methodName, paramTypes);
                        return m.invoke(target, args);
                    } catch (NoSuchMethodException ignored) {
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        Method fallback = target.getClass().getMethod(methodName, paramTypes);
        fallback.setAccessible(true);
        return fallback.invoke(target, args);
    }

    /**
     * Collects AE2 2-input Inscriber press recipes for Sakura Synthesizer JEI.
     */
    public static List<SakuraJeiRecipe> collectInscriberPressJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, INSCRIBER_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            InscriberParts parts = extractInscriberParts(recipe, level);
            if (parts == null || parts.middle().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            Ingredient press = Ingredient.EMPTY;
            if (!parts.top().isEmpty() && parts.bottom().isEmpty()) {
                press = parts.top();
            } else if (!parts.bottom().isEmpty() && parts.top().isEmpty()) {
                press = parts.bottom();
            }
            if (press.isEmpty()) {
                continue;
            }
            Ingredient displayPress = press;
            if (parts.isInscribeMode() || matchesAnyPressIngredient(press)) {
                ItemStack cosmilite = new ItemStack(ModItems.COSMILITE_PRESS.get());
                if (!press.test(cosmilite)) {
                    ItemStack[] baseItems = press.getItems();
                    ItemStack[] combined = new ItemStack[baseItems.length + 1];
                    System.arraycopy(baseItems, 0, combined, 0, baseItems.length);
                    combined[baseItems.length] = cosmilite;
                    displayPress = Ingredient.of(combined);
                }
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_SYNTHESIZER,
                    SakuraMachineMode.INSCRIBE,
                    displayPress,
                    Optional.empty(),
                    List.of(new SizedIngredient(parts.middle(), 1)),
                    Optional.empty(),
                    List.of(parts.result()),
                    Optional.empty(),
                    1000.0,
                    60,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }
        return results;
    }

    /**
     * Collects AE2 1-input Inscriber crushing recipes for Sakura Disintegrator JEI.
     */
    public static List<SakuraJeiRecipe> collectInscriberCrushingJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.AE_CRUSHING);
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, INSCRIBER_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            InscriberParts parts = extractInscriberParts(recipe, level);
            if (parts == null || parts.middle().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            if (!parts.top().isEmpty() || !parts.bottom().isEmpty()) {
                continue;
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_DISINTEGRATOR,
                    SakuraMachineMode.CRUSHING,
                    module,
                    Optional.empty(),
                    List.of(new SizedIngredient(parts.middle(), 1)),
                    Optional.empty(),
                    List.of(parts.result()),
                    Optional.empty(),
                    1000.0,
                    60,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }
        return results;
    }

    /**
     * Collects AE2 3-input Inscriber processor recipes for Sakura Polymerizer JEI.
     */
    public static List<SakuraJeiRecipe> collectInscriberProcessorJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.AE_PROCESSOR);
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, INSCRIBER_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            InscriberParts parts = extractInscriberParts(recipe, level);
            if (parts == null || parts.middle().isEmpty() || parts.top().isEmpty() || parts.bottom().isEmpty() || parts.result().isEmpty()) {
                continue;
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_POLYMERIZER,
                    SakuraMachineMode.POLYMERIZE,
                    module,
                    Optional.empty(),
                    List.of(
                            new SizedIngredient(parts.top(), 1),
                            new SizedIngredient(parts.middle(), 1),
                            new SizedIngredient(parts.bottom(), 1)
                    ),
                    Optional.empty(),
                    List.of(parts.result()),
                    Optional.empty(),
                    1600.0,
                    80,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }
        return results;
    }

    /**
     * Collects all AE2 Charger recipes for Sakura Refluentor JEI.
     */
    public static List<SakuraJeiRecipe> collectChargerJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.AE_CHARGER);
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, CHARGER_TYPE_ID)) {
            Recipe<?> recipe = holder.value();
            try {
                Method getIng = recipe.getClass().getMethod("getIngredient");
                Ingredient ingredient = (Ingredient) getIng.invoke(recipe);
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (ingredient == null || ingredient.isEmpty() || result.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR,
                        SakuraMachineMode.AE_CHARGER,
                        module,
                        Optional.empty(),
                        List.of(new SizedIngredient(ingredient, 1)),
                        Optional.empty(),
                        List.of(result),
                        Optional.empty(),
                        2000.0,
                        80,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    private static boolean matchesAnyPressIngredient(Ingredient ingredient) {
        for (ItemStack candidate : ingredient.getItems()) {
            if (SakuraMachineRecipe.isAnyPress(candidate)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<RecipeHolder<?>> getRecipeHoldersOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        return level.getRecipeManager().getAllRecipesFor(type);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        List<Recipe<?>> recipes = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            recipes.add(holder.value());
        }
        return recipes;
    }

    private record InscriberParts(Ingredient top, Ingredient middle, Ingredient bottom, ItemStack result, boolean isInscribeMode) {
    }

    private static InscriberParts extractInscriberParts(Recipe<?> recipe, Level level) {
        try {
            Class<?> cls = recipe.getClass();
            Ingredient top = (Ingredient) cls.getMethod("getTopOptional").invoke(recipe);
            Ingredient middle = (Ingredient) cls.getMethod("getMiddleInput").invoke(recipe);
            Ingredient bottom = (Ingredient) cls.getMethod("getBottomOptional").invoke(recipe);
            boolean isInscribeMode = false;
            try {
                Object procType = cls.getMethod("getProcessType").invoke(recipe);
                if (procType != null && "INSCRIBE".equalsIgnoreCase(procType.toString())) {
                    isInscribeMode = true;
                }
            } catch (Throwable ignored) {
            }
            ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
            return new InscriberParts(
                    top == null ? Ingredient.EMPTY : top,
                    middle == null ? Ingredient.EMPTY : middle,
                    bottom == null ? Ingredient.EMPTY : bottom,
                    result,
                    isInscribeMode
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Optional<MachineDynamicMatch> matchIngredientsAndBuild(
            ItemStackHandler inputItems,
            List<Ingredient> ingredients,
            List<Integer> counts,
            ItemStack singleOutput,
            double energy,
            int time,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
        if (consumed == null) {
            return Optional.empty();
        }
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOutput), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        time,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOutput), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static boolean isQuantumEntangledSingularity(ItemStack stack) {
        return !stack.isEmpty() && ENTANGLED_SINGULARITY_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static long nextSingularityFrequency() {
        long nowMin = System.currentTimeMillis() * 1000L;
        long freq = NEXT_SINGULARITY_FREQ.updateAndGet(prev -> Math.max(prev + 1L, nowMin));
        return freq == 0L ? NEXT_SINGULARITY_FREQ.incrementAndGet() : freq;
    }

    private static Optional<MachineDynamicMatch> matchEntangledSingularityTransform(
            ItemStackHandler inputItems,
            List<Ingredient> ingredients,
            List<Integer> counts,
            ItemStack pairTemplate,
            double energy,
            int time,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
        if (consumed == null) {
            return Optional.empty();
        }
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> preview = new ArrayList<>(b);
            for (int i = 0; i < b; i++) {
                ItemStack pair = pairTemplate.copy();
                pair.set(AEComponents.ENTANGLED_SINGULARITY_ID, -(i + 1L));
                preview.add(pair);
            }
            if (sink.canFit(preview, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        time,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> paired = new ArrayList<>(finalBatch);
                            for (int i = 0; i < finalBatch; i++) {
                                ItemStack pair = pairTemplate.copy();
                                pair.set(AEComponents.ENTANGLED_SINGULARITY_ID, nextSingularityFrequency());
                                paired.add(pair);
                            }
                            sink.deliver(paired, Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }
}
