package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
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
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency helper and recipe adapter for Data Energistics (data_energistics).
 * Supports:
 * - Singularity Block lookup (Sakura Collapsor)
 * - data_energistics:incineration (Sakura Refluentor + Data Energistics Conversion Module)
 * - data_energistics:time_shift (Sakura Refluentor + Data Energistics Conversion Module)
 * - data_energistics:right_click (Sakura Refluentor + Data Energistics Conversion Module)
 */
public final class DataEnergisticsCompat {

    public static final String MOD_ID = "data_energistics";
    private static final ResourceLocation SINGULARITY_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "singularity_block");
    private static final ResourceLocation RADIX_SPHERE_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "radix_containment_sphere");

    private static final ResourceLocation TYPE_INCINERATION =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "incineration");
    private static final ResourceLocation TYPE_TIME_SHIFT =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "time_shift");
    private static final ResourceLocation TYPE_RIGHT_CLICK =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "right_click");

    private DataEnergisticsCompat() {
    }

    public static Optional<Item> getSingularityBlock() {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return Optional.empty();
        }
        Item item = BuiltInRegistries.ITEM.get(SINGULARITY_BLOCK_ID);
        return item == Items.AIR ? Optional.empty() : Optional.of(item);
    }

    /**
     * Matches Data Energistics incineration, time_shift, and right_click recipes in Sakura Refluentor.
     */
    public static Optional<MachineDynamicMatch> matchConversion(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Optional<MachineDynamicMatch> inc = matchIncineration(level, inputItems, maxParallel, sink);
        if (inc.isPresent()) {
            return inc;
        }
        Optional<MachineDynamicMatch> ts = matchTimeShift(level, inputItems, maxParallel, sink);
        if (ts.isPresent()) {
            return ts;
        }
        return matchRightClick(level, inputItems, maxParallel, sink);
    }

    private static Optional<MachineDynamicMatch> matchIncineration(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, TYPE_INCINERATION)) {
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            extractCountedList(invokeRaw(recipe, "getItemInputs"), ings, counts);

            List<ItemStack> outputs = extractItemStackList(invokeRaw(recipe, "getResults"));

            // If the recipe transforms the base block itself, include base block in inputs and transformed block in outputs
            Object transformedOpt = invokeRaw(recipe, "getTransformedBlock");
            if (transformedOpt instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof Block outBlock) {
                Object baseObj = invokeRaw(recipe, "getBaseBlock");
                if (baseObj instanceof Block baseBlock) {
                    Item baseItem = baseBlock.asItem();
                    Item outItem = outBlock.asItem();
                    if (baseItem != Items.AIR && outItem != Items.AIR) {
                        ings.add(Ingredient.of(baseItem));
                        counts.add(1);
                        outputs.add(new ItemStack(outItem, 1));
                    }
                }
            }

            if (ings.isEmpty() || outputs.isEmpty()) {
                continue;
            }
            Optional<MachineDynamicMatch> match = buildMatch(inputItems, ings, counts, outputs, 4000.0, 80, maxParallel, sink);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchTimeShift(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, TYPE_TIME_SHIFT)) {
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            extractCountedList(invokeRaw(recipe, "getItemInputs"), ings, counts);
            List<ItemStack> outputs = extractItemStackList(invokeRaw(recipe, "getResults"));
            if (ings.isEmpty() || outputs.isEmpty()) {
                continue;
            }
            int duration = 120;
            Object rawTicks = invokeRaw(recipe, "getDurationTicks");
            if (rawTicks instanceof Number n && n.intValue() > 0) {
                duration = Math.max(40, Math.min(200, n.intValue() / 20));
            }
            Optional<MachineDynamicMatch> match = buildMatch(inputItems, ings, counts, outputs, 6000.0, duration, maxParallel, sink);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchRightClick(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Item radixSphere = BuiltInRegistries.ITEM.get(RADIX_SPHERE_ID);
        ItemStack sphereStack = radixSphere != Items.AIR ? new ItemStack(radixSphere) : ItemStack.EMPTY;

        for (Recipe<?> recipe : getRecipesOfType(level, TYPE_RIGHT_CLICK)) {
            Object inBlockObj = invokeRaw(recipe, "getInputBlock");
            Object outBlockObj = invokeRaw(recipe, "getResultBlock");
            if (!(inBlockObj instanceof Block inBlock) || !(outBlockObj instanceof Block outBlock)) {
                continue;
            }
            Item inItem = inBlock.asItem();
            Item outItem = outBlock.asItem();
            if (inItem == Items.AIR || outItem == Items.AIR) {
                continue;
            }

            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            ings.add(Ingredient.of(inItem));
            counts.add(1);

            // If the recipe requires a held item other than radix_containment_sphere (which is built into the module),
            // require 1x of that item as well.
            Object itemIngObj = invokeRaw(recipe, "getItemIngredient");
            if (itemIngObj instanceof Ingredient itemIng && !itemIng.isEmpty()) {
                if (sphereStack.isEmpty() || !itemIng.test(sphereStack)) {
                    ings.add(itemIng);
                    counts.add(1);
                }
            }

            double energy = 4000.0;
            Object energyObj = invokeRaw(recipe, "getEnergyCost");
            if (energyObj instanceof Number n && n.doubleValue() > 0.0) {
                energy = Math.max(2000.0, n.doubleValue());
            }

            Optional<MachineDynamicMatch> match = buildMatch(
                    inputItems, ings, counts, List.of(new ItemStack(outItem, 1)),
                    energy, 100, maxParallel, sink
            );
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> buildMatch(
            ItemStackHandler inputItems,
            List<Ingredient> ings,
            List<Integer> counts,
            List<ItemStack> outputs,
            double energy,
            int duration,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
        if (consumed == null) {
            return Optional.empty();
        }
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                final List<ItemStack> outsCopy = outputs.stream().map(ItemStack::copy).toList();
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static void extractCountedList(@Nullable Object raw, List<Ingredient> ings, List<Integer> counts) {
        if (!(raw instanceof Collection<?> coll)) {
            return;
        }
        for (Object elem : coll) {
            Object ingObj = invokeRaw(elem, "ingredient");
            if (ingObj == null) {
                ingObj = invokeRaw(elem, "getIngredient");
            }
            Object countObj = invokeRaw(elem, "count");
            if (countObj == null) {
                countObj = invokeRaw(elem, "getCount");
            }
            if (ingObj instanceof Ingredient ing && !ing.isEmpty()) {
                int c = countObj instanceof Number n ? Math.max(1, n.intValue()) : 1;
                ings.add(ing);
                counts.add(c);
            }
        }
    }

    private static List<ItemStack> extractItemStackList(@Nullable Object raw) {
        List<ItemStack> list = new ArrayList<>();
        if (raw instanceof Collection<?> coll) {
            for (Object elem : coll) {
                if (elem instanceof ItemStack st && !st.isEmpty()) {
                    list.add(st.copy());
                }
            }
        }
        return list;
    }

    /**
     * Collects JEI recipes for all 3 Data Energistics world interaction types
     * (incineration, time_shift, right_click) in Sakura Refluentor.
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient moduleFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.DATA_ENERGISTICS_CONVERSION);

        // 1. Incineration (e.g. Concentrated Silicon-Carbon Meteorite Crystal)
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TYPE_INCINERATION)) {
            Recipe<?> recipe = holder.value();
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            extractCountedList(invokeRaw(recipe, "getItemInputs"), ings, counts);
            List<ItemStack> outputs = extractItemStackList(invokeRaw(recipe, "getResults"));

            Object transformedOpt = invokeRaw(recipe, "getTransformedBlock");
            if (transformedOpt instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof Block outBlock) {
                Object baseObj = invokeRaw(recipe, "getBaseBlock");
                if (baseObj instanceof Block baseBlock) {
                    Item baseItem = baseBlock.asItem();
                    Item outItem = outBlock.asItem();
                    if (baseItem != Items.AIR && outItem != Items.AIR) {
                        ings.add(Ingredient.of(baseItem));
                        counts.add(1);
                        outputs.add(new ItemStack(outItem, 1));
                    }
                }
            }
            if (ings.isEmpty() || outputs.isEmpty()) {
                continue;
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.DATA_CONVERSION,
                    moduleFn,
                    Optional.empty(),
                    toSizedList(ings, counts),
                    Optional.empty(),
                    outputs,
                    Optional.empty(),
                    4000.0,
                    80,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }

        // 2. Time Shift (e.g. Time Core)
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TYPE_TIME_SHIFT)) {
            Recipe<?> recipe = holder.value();
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            extractCountedList(invokeRaw(recipe, "getItemInputs"), ings, counts);
            List<ItemStack> outputs = extractItemStackList(invokeRaw(recipe, "getResults"));
            if (ings.isEmpty() || outputs.isEmpty()) {
                continue;
            }
            int duration = 120;
            Object rawTicks = invokeRaw(recipe, "getDurationTicks");
            if (rawTicks instanceof Number n && n.intValue() > 0) {
                duration = Math.max(40, Math.min(200, n.intValue() / 20));
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.DATA_CONVERSION,
                    moduleFn,
                    Optional.empty(),
                    toSizedList(ings, counts),
                    Optional.empty(),
                    outputs,
                    Optional.empty(),
                    6000.0,
                    duration,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }

        // 3. Radix Containment Sphere Right-Click (e.g. Budding Data Crystal)
        Item radixSphere = BuiltInRegistries.ITEM.get(RADIX_SPHERE_ID);
        ItemStack sphereStack = radixSphere != Items.AIR ? new ItemStack(radixSphere) : ItemStack.EMPTY;
        for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, TYPE_RIGHT_CLICK)) {
            Recipe<?> recipe = holder.value();
            Object inBlockObj = invokeRaw(recipe, "getInputBlock");
            Object outBlockObj = invokeRaw(recipe, "getResultBlock");
            if (!(inBlockObj instanceof Block inBlock) || !(outBlockObj instanceof Block outBlock)) {
                continue;
            }
            Item inItem = inBlock.asItem();
            Item outItem = outBlock.asItem();
            if (inItem == Items.AIR || outItem == Items.AIR) {
                continue;
            }
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            ings.add(Ingredient.of(inItem));
            counts.add(1);
            Object itemIngObj = invokeRaw(recipe, "getItemIngredient");
            if (itemIngObj instanceof Ingredient itemIng && !itemIng.isEmpty()) {
                if (sphereStack.isEmpty() || !itemIng.test(sphereStack)) {
                    ings.add(itemIng);
                    counts.add(1);
                }
            }
            double energy = 4000.0;
            Object energyObj = invokeRaw(recipe, "getEnergyCost");
            if (energyObj instanceof Number n && n.doubleValue() > 0.0) {
                energy = Math.max(2000.0, n.doubleValue());
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.DATA_CONVERSION,
                    moduleFn,
                    Optional.empty(),
                    toSizedList(ings, counts),
                    Optional.empty(),
                    List.of(new ItemStack(outItem, 1)),
                    Optional.empty(),
                    energy,
                    100,
                    null,
                    null
            ).withRecipeId(holder.id()));
        }

        return results;
    }

    private static List<SizedIngredient> toSizedList(List<Ingredient> ings, List<Integer> counts) {
        List<SizedIngredient> list = new ArrayList<>(ings.size());
        for (int i = 0; i < ings.size(); i++) {
            list.add(new SizedIngredient(ings.get(i), Math.max(1, counts.get(i))));
        }
        return list;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<RecipeHolder<?>> getRecipeHoldersOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        return (List<RecipeHolder<?>>) (List<?>) level.getRecipeManager().getAllRecipesFor(type);
    }

    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        List<RecipeHolder<?>> holders = getRecipeHoldersOfType(level, typeId);
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }

    @Nullable
    private static Object invokeRaw(@Nullable Object target, String methodName) {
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
}
