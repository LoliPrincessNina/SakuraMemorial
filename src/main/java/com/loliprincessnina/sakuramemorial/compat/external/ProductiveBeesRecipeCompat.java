package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Pure-reflection Productive Bees recipe adapter (zero compile-time dependency).
 *
 * Explicitly SKIPS all Advanced Beehives and Centrifuges (handled by Bee Genesis).
 * Adapts remaining Productive Bees machines &amp; mechanics:
 * - Polymerizer:
 *   - productivebees:bee_breeding (Breeding Chamber -> Spawn Egg + Spawn Egg -> Spawn Egg)
 *   - productivebees:incubation (Incubator -> static recipes + Type Gene / Type Honey Treat + Egg -> Spawn Egg)
 *   - productivebees:bee_conversion (Spawn Egg + Item -> Spawn Egg)
 *   - productivebees:item_conversion (Spawn Egg + Item -> Item)
 *   - productivebees:block_conversion (Spawn Egg + Block Item -> Block Item)
 * - Phasor:
 *   - productivebees:bottler (Bottler -> standard fluid+item bottling + dynamic Spawn Egg + Glass Bottle -> Gene Bottle)
 * - Disintegrator:
 *   - productivebees:gene_extraction (Dynamic-only extraction from Filled Bee Cage / Sturdy Bee Cage / Bee Spawn Egg
 *     -> all bee genes at 100% purity, returning empty Sturdy Bee Cage; EXCLUDED from JEI!)
 */
public final class ProductiveBeesRecipeCompat {

    public static final String MOD_ID = "productivebees";
    private static final double DEFAULT_ENERGY = 16_000.0;
    private static final int DEFAULT_DURATION = 200;

    private ProductiveBeesRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Polymerizer: Bee Breeding (Spawn Egg + Spawn Egg -> Spawn Egg) ====================

    public static Optional<MachineDynamicMatch> matchBeeBreeding(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bee_breeding")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack egg1 = resolveSpawnEggFromSupplier(getField(recipe, "parent1"));
                ItemStack egg2 = resolveSpawnEggFromSupplier(getField(recipe, "parent2"));
                ItemStack outEgg = resolveSpawnEggFromSupplier(getField(recipe, "offspring"));
                if (egg1.isEmpty() || egg2.isEmpty() || outEgg.isEmpty()) {
                    continue;
                }
                int duration = readProcessingTime(recipe);
                int[] consumed = matchExactStacks(inputItems, List.of(egg1, egg2));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(outEgg), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = outEgg.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, duration, finalBatch, () -> {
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

    // ==================== Polymerizer: Incubation (Static + Dynamic Egg + Type-Gene Treat -> Spawn Egg) ====================

    public static Optional<MachineDynamicMatch> matchIncubation(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        // 1. Static IncubationRecipe entries
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:incubation")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = getField(recipe, "input");
                Object catObj = getField(recipe, "catalyst");
                Object resObj = getField(recipe, "result");
                if (!(inObj instanceof Ingredient inputIng) || !(resObj instanceof ItemStack result) || result.isEmpty()) {
                    continue;
                }
                List<Ingredient> reqs = new ArrayList<>(2);
                List<Integer> counts = new ArrayList<>(2);
                reqs.add(inputIng);
                counts.add(1);
                if (catObj instanceof Ingredient catIng && !catIng.isEmpty()) {
                    reqs.add(catIng);
                    counts.add(1);
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, reqs, counts);
                if (consumed == null) {
                    continue;
                }
                int duration = readProcessingTime(recipe);
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, duration, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // 2. Dynamic Incubation: Egg + Type Gene (productivebees:gene with TYPE) OR Honey Treat carrying TYPE gene -> Bee Spawn Egg
        int eggSlot = -1;
        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            if (!st.isEmpty() && (st.is(Items.EGG) || st.is(net.neoforged.neoforge.common.Tags.Items.EGGS))) {
                eggSlot = i;
                break;
            }
        }
        if (eggSlot >= 0) {
            for (int i = 0; i < inputItems.getSlots(); i++) {
                if (i == eggSlot) {
                    continue;
                }
                ItemStack st = inputItems.getStackInSlot(i);
                if (st.isEmpty()) {
                    continue;
                }
                String beeTypeStr = null;
                if (isItemId(st, "productivebees:gene")) {
                    beeTypeStr = extractTypeGeneValueFromGeneItem(st);
                } else if (isItemId(st, "productivebees:honey_treat")) {
                    beeTypeStr = extractTypeGeneValueFromTreat(st);
                }
                if (beeTypeStr == null || beeTypeStr.isEmpty()) {
                    continue;
                }
                ResourceLocation beeId = ResourceLocation.tryParse(beeTypeStr);
                ItemStack spawnEgg = beeId != null ? createSpawnEggById(beeId) : ItemStack.EMPTY;
                if (spawnEgg.isEmpty() || !matchesWhitelistAny(List.of(spawnEgg))) {
                    continue;
                }
                int[] consumed = new int[inputItems.getSlots()];
                consumed[eggSlot] = 1;
                consumed[i] = 1;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(spawnEgg), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = spawnEgg.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Polymerizer: Bee Conversion (Spawn Egg + Item -> Spawn Egg) ====================

    public static Optional<MachineDynamicMatch> matchBeeConversion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bee_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack srcEgg = resolveSpawnEggFromSupplier(getField(recipe, "source"));
                ItemStack resEgg = resolveSpawnEggFromSupplier(getField(recipe, "result"));
                Object itemObj = getField(recipe, "item");
                if (srcEgg.isEmpty() || resEgg.isEmpty() || !(itemObj instanceof Ingredient itemIng) || itemIng.isEmpty()) {
                    continue;
                }
                int[] consumed = matchStackAndIngredient(inputItems, srcEgg, itemIng);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(resEgg), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = resEgg.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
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

    // ==================== Polymerizer: Item Conversion (Spawn Egg + Item -> Item) ====================

    public static Optional<MachineDynamicMatch> matchItemConversion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:item_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                List<ItemStack> beeEggs = resolveSpawnEggsFromList(getField(recipe, "bees"));
                Object ingObj = getField(recipe, "ingredient");
                Object outObj = getField(recipe, "output");
                if (beeEggs.isEmpty() || !(ingObj instanceof Ingredient itemIng) || itemIng.isEmpty()
                        || !(outObj instanceof ItemStack outStack) || outStack.isEmpty()) {
                    continue;
                }
                for (ItemStack beeEgg : beeEggs) {
                    int[] consumed = matchStackAndIngredient(inputItems, beeEgg, itemIng);
                    if (consumed == null) {
                        continue;
                    }
                    int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(outStack), b);
                        if (sink.canFit(outs, Optional.empty())) {
                            final int finalBatch = b;
                            final ItemStack outCopy = outStack.copy();
                            return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Polymerizer: Block Conversion (Spawn Egg + Block Item -> Block Item) ====================

    public static Optional<MachineDynamicMatch> matchBlockConversion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:block_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                List<ItemStack> beeEggs = resolveSpawnEggsFromList(getField(recipe, "bees"));
                Ingredient fromIng = extractBlockConversionInput(recipe);
                ItemStack toStack = extractBlockConversionOutput(recipe);
                if (beeEggs.isEmpty() || fromIng.isEmpty() || toStack.isEmpty()) {
                    continue;
                }
                for (ItemStack beeEgg : beeEggs) {
                    int[] consumed = matchStackAndIngredient(inputItems, beeEgg, fromIng);
                    if (consumed == null) {
                        continue;
                    }
                    int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(toStack), b);
                        if (sink.canFit(outs, Optional.empty())) {
                            final int finalBatch = b;
                            final ItemStack outCopy = toStack.copy();
                            return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: Bottler (Fluid + Item -> Item, plus Spawn Egg + Bottle -> Gene Bottle) ====================

    public static Optional<MachineDynamicMatch> matchBottler(
            Level level, ItemStackHandler inputItems, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        // 1. Standard BottlerRecipe (fluid + item -> item)
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bottler")) {
            Recipe<?> recipe = holder.value();
            try {
                Object flObj = getField(recipe, "fluidInput");
                Object itObj = getField(recipe, "itemInput");
                Object resObj = getField(recipe, "result");
                if (!(flObj instanceof SizedFluidIngredient fluidIng)
                        || !(itObj instanceof Ingredient itemIng) || itemIng.isEmpty()
                        || !(resObj instanceof ItemStack result) || result.isEmpty()) {
                    continue;
                }
                FluidTank matchedTank = null;
                for (FluidTank ft : tanks) {
                    if (ft != null && !ft.isEmpty() && fluidIng.test(ft.getFluid())) {
                        matchedTank = ft;
                        break;
                    }
                }
                if (matchedTank == null) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(itemIng), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int reqFlAmt = Math.max(1, fluidIng.amount());
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        matchedTank.getFluidAmount() / reqFlAmt);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final FluidTank ft = matchedTank;
                        final ItemStack outCopy = result.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            ft.drain(reqFlAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // 2. Dynamic Bottler Squashing: Bee Spawn Egg + Glass Bottle -> Gene Bottle (without entity interaction)
        int eggSlot = -1;
        int bottleSlot = -1;
        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            if (st.isEmpty()) {
                continue;
            }
            if (bottleSlot < 0 && st.is(Items.GLASS_BOTTLE)) {
                bottleSlot = i;
            } else if (eggSlot < 0 && isBeeSpawnEgg(st)) {
                eggSlot = i;
            }
        }
        if (eggSlot >= 0 && bottleSlot >= 0) {
            ItemStack geneBottle = createGeneBottleFromSpawnEgg(level, inputItems.getStackInSlot(eggSlot));
            if (!geneBottle.isEmpty()) {
                int[] consumed = new int[inputItems.getSlots()];
                consumed[eggSlot] = 1;
                consumed[bottleSlot] = 1;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(geneBottle), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = geneBottle.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            }
        }

        return Optional.empty();
    }

    // ==================== Disintegrator: Dynamic Gene Extraction (Bee Cage / Sturdy Bee Cage / Spawn Egg -> 100% Purity Genes, NO JEI!) ====================

    /**
     * Dynamically extracts ALL gene attributes at 100% purity directly from:
     * <ul>
     *     <li>Filled {@code productivebees:bee_cage} (consumed)</li>
     *     <li>Filled {@code productivebees:sturdy_bee_cage} (returns 1 empty {@code sturdy_bee_cage})</li>
     *     <li>Any Bee Spawn Egg (consumed)</li>
     * </ul>
     * Intentionally NEVER exported to JEI to avoid polluting JEI with dynamic DataComponent variants;
     * documented in GuideME instead.
     */
    public static Optional<MachineDynamicMatch> matchGeneExtraction(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack stack = inputItems.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            boolean isFilledCage = isFilledBeeCage(stack);
            boolean isEgg = !isFilledCage && isBeeSpawnEgg(stack);
            if (!isFilledCage && !isEgg) {
                continue;
            }
            List<ItemStack> outputs = extractAllFullPurityGenesFromBeeItem(level, stack, isFilledCage);
            if (outputs.isEmpty()) {
                continue;
            }
            // Return an empty Sturdy Bee Cage (Sturdy Bee Cages are reusable and never break)
            if (isFilledCage && isSturdyBeeCage(stack)) {
                outputs.add(new ItemStack(stack.getItem(), 1));
            }
            if (!matchesWhitelistAny(outputs)) {
                continue;
            }
            int[] consumed = new int[inputItems.getSlots()];
            consumed[i] = 1;
            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final List<ItemStack> template = new ArrayList<>(outputs.size());
                    for (ItemStack g : outputs) {
                        template.add(g.copy());
                    }
                    return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                        MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                        sink.deliver(MachineDynamicMatch.scaleOutputs(template, finalBatch), Optional.empty());
                    }));
                }
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection (Gene Extraction intentionally EXCLUDED!) ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();

        // 1. Bee Breeding (Polymerizer)
        Ingredient breedFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_BREEDING);
        int idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bee_breeding")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack egg1 = resolveSpawnEggFromSupplier(getField(recipe, "parent1"));
                ItemStack egg2 = resolveSpawnEggFromSupplier(getField(recipe, "parent2"));
                ItemStack outEgg = resolveSpawnEggFromSupplier(getField(recipe, "offspring"));
                if (egg1.isEmpty() || egg2.isEmpty() || outEgg.isEmpty()) {
                    continue;
                }
                int duration = readProcessingTime(recipe);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                        breedFn, Optional.empty(),
                        List.of(toSizedComponentIngredient(egg1), toSizedComponentIngredient(egg2)),
                        Optional.empty(),
                        List.of(outEgg.copy()),
                        Optional.empty(),
                        DEFAULT_ENERGY, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/breeding_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 2. Incubation static recipes (Polymerizer)
        Ingredient incFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_INCUBATION);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:incubation")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = getField(recipe, "input");
                Object catObj = getField(recipe, "catalyst");
                Object resObj = getField(recipe, "result");
                if (!(inObj instanceof Ingredient inIng) || !(resObj instanceof ItemStack result) || result.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> inputs = new ArrayList<>(2);
                inputs.add(new SizedIngredient(inIng, 1));
                if (catObj instanceof Ingredient catIng && !catIng.isEmpty()) {
                    inputs.add(new SizedIngredient(catIng, 1));
                }
                int duration = readProcessingTime(recipe);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                        incFn, Optional.empty(),
                        inputs, Optional.empty(),
                        List.of(result.copy()), Optional.empty(),
                        DEFAULT_ENERGY, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/incubation_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 2b. Full Productive Bees Incubation catalog: Type Gene + Egg -> Spawn Egg (and Type Honey Treat + Egg -> Spawn Egg)
        collectIncubationTypeGeneJeiRecipes(incFn, out);

        // 3. Bee Conversion (Polymerizer)
        Ingredient convFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_BEE_CONVERSION);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bee_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack srcEgg = resolveSpawnEggFromSupplier(getField(recipe, "source"));
                ItemStack resEgg = resolveSpawnEggFromSupplier(getField(recipe, "result"));
                Object itemObj = getField(recipe, "item");
                if (srcEgg.isEmpty() || resEgg.isEmpty() || !(itemObj instanceof Ingredient itemIng) || itemIng.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                        convFn, Optional.empty(),
                        List.of(toSizedComponentIngredient(srcEgg), new SizedIngredient(itemIng, 1)),
                        Optional.empty(),
                        List.of(resEgg.copy()), Optional.empty(),
                        DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/bee_conversion_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 4. Item Conversion (Polymerizer)
        Ingredient itemConvFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_ITEM_CONVERSION);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:item_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                List<ItemStack> beeEggs = resolveSpawnEggsFromList(getField(recipe, "bees"));
                Object ingObj = getField(recipe, "ingredient");
                Object outObj = getField(recipe, "output");
                if (beeEggs.isEmpty() || !(ingObj instanceof Ingredient itemIng) || itemIng.isEmpty()
                        || !(outObj instanceof ItemStack outStack) || outStack.isEmpty()) {
                    continue;
                }
                for (ItemStack beeEgg : beeEggs) {
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                            itemConvFn, Optional.empty(),
                            List.of(toSizedComponentIngredient(beeEgg), new SizedIngredient(itemIng, 1)),
                            Optional.empty(),
                            List.of(outStack.copy()), Optional.empty(),
                            DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/item_conversion_" + idx++)
                    ));
                }
            } catch (Throwable ignored) {
            }
        }

        // 5. Block Conversion (Polymerizer)
        Ingredient blockConvFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_BLOCK_CONVERSION);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:block_conversion")) {
            Recipe<?> recipe = holder.value();
            try {
                List<ItemStack> beeEggs = resolveSpawnEggsFromList(getField(recipe, "bees"));
                Ingredient fromIng = extractBlockConversionInput(recipe);
                ItemStack toStack = extractBlockConversionOutput(recipe);
                if (beeEggs.isEmpty() || fromIng.isEmpty() || toStack.isEmpty()) {
                    continue;
                }
                for (ItemStack beeEgg : beeEggs) {
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                            blockConvFn, Optional.empty(),
                            List.of(toSizedComponentIngredient(beeEgg), new SizedIngredient(fromIng, 1)),
                            Optional.empty(),
                            List.of(toStack.copy()), Optional.empty(),
                            DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/block_conversion_" + idx++)
                    ));
                }
            } catch (Throwable ignored) {
            }
        }

        // 6. Bottler standard recipes (Phasor)
        Ingredient bottlerFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PB_BOTTLER);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bottler")) {
            Recipe<?> recipe = holder.value();
            try {
                Object flObj = getField(recipe, "fluidInput");
                Object itObj = getField(recipe, "itemInput");
                Object resObj = getField(recipe, "result");
                if (!(flObj instanceof SizedFluidIngredient fluidIng)
                        || !(itObj instanceof Ingredient itemIng) || itemIng.isEmpty()
                        || !(resObj instanceof ItemStack result) || result.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        bottlerFn, Optional.empty(),
                        List.of(new SizedIngredient(itemIng, 1)),
                        Optional.of(fluidIng),
                        List.of(result.copy()), Optional.empty(),
                        DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/bottler_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 6b. Representative JEI recipe for dynamic Bottler Squashing (Bee Spawn Egg + Glass Bottle -> Gene Bottle)
        Item geneBottleItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivebees:gene_bottle"));
        if (geneBottleItem != Items.AIR) {
            out.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                    bottlerFn, Optional.empty(),
                    List.of(SizedIngredient.of(Items.BEE_SPAWN_EGG, 1), SizedIngredient.of(Items.GLASS_BOTTLE, 1)),
                    Optional.empty(),
                    List.of(new ItemStack(geneBottleItem, 1)), Optional.empty(),
                    DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/bottler_dynamic_gene_bottle")
            ));
        }

        // Note: Gene Extraction (productivebees:gene_extraction) is intentionally EXCLUDED from JEI
        // because it dynamically inspects all bee genes on filled Bee Cages / Sturdy Bee Cages / Spawn Eggs.
        return out;
    }

    // ==================== Tideveil: Bee Fishing (productivebees:bee_fishing) ====================

    public record BeeFishingEntry(ResourceLocation recipeId, ItemStack spawnEgg, float chance) {
    }

    public static List<BeeFishingEntry> collectBeeFishingEntries(Level level) {
        if (!isLoaded() || level == null) {
            return List.of();
        }
        List<BeeFishingEntry> entries = new ArrayList<>();
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "productivebees:bee_fishing")) {
            Recipe<?> recipe = holder.value();
            try {
                ItemStack egg = resolveSpawnEggFromSupplier(getField(recipe, "output"));
                if (egg.isEmpty()) {
                    continue;
                }
                Object chanceObj = getField(recipe, "chance");
                float chance = chanceObj instanceof Number n ? n.floatValue() : 0.05F;
                if (chance > 0.0F) {
                    entries.add(new BeeFishingEntry(holder.id(), egg.copy(), Math.min(1.0F, chance)));
                }
            } catch (Throwable ignored) {
            }
        }
        return entries;
    }

    public static List<ItemStack> rollBeeFishingLoot(Level level, int luckLevel, int rolls) {
        List<BeeFishingEntry> entries = collectBeeFishingEntries(level);
        if (entries.isEmpty() || rolls <= 0) {
            return List.of();
        }
        float luckMult = 1.0F + 0.1F * Math.max(0, luckLevel);
        List<ItemStack> drops = new ArrayList<>();
        var rand = level.getRandom();
        for (BeeFishingEntry entry : entries) {
            float effectiveChance = Math.min(0.5F, entry.chance() * luckMult);
            int hits = 0;
            for (int r = 0; r < rolls; r++) {
                if (rand.nextFloat() < effectiveChance) {
                    hits++;
                }
            }
            if (hits > 0) {
                drops.add(entry.spawnEgg().copyWithCount(hits));
            }
        }
        return drops;
    }

    // ==================== Reflection & Gene Helpers ====================

    private static void collectIncubationTypeGeneJeiRecipes(Ingredient incFn, List<SakuraJeiRecipe> out) {
        try {
            Class<?> factoryCls = Class.forName("cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredientFactory");
            Method getOrCreateList = factoryCls.getMethod("getOrCreateList");
            Object mapObj = getOrCreateList.invoke(null);

            java.util.Map<String, Boolean> allBees = new java.util.LinkedHashMap<>();
            if (mapObj instanceof java.util.Map<?, ?> beeMap) {
                for (var entry : beeMap.entrySet()) {
                    if (entry.getKey() instanceof String beeKeyStr && !beeKeyStr.isEmpty()) {
                        boolean isConfigurable = false;
                        Object val = entry.getValue();
                        if (val != null) {
                            try {
                                Object cfg = val.getClass().getMethod("isConfigurable").invoke(val);
                                if (cfg instanceof Boolean b) {
                                    isConfigurable = b;
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                        allBees.put(beeKeyStr, isConfigurable);
                    }
                }
            }
            // Fallback: also include any configurable bees from BeeReloadListener if not yet in BeeIngredientFactory
            try {
                Class<?> reloadCls = Class.forName("cy.jdkdigital.productivebees.setup.BeeReloadListener");
                Object instance = reloadCls.getField("INSTANCE").get(null);
                Object dataMapObj = reloadCls.getMethod("getData").invoke(instance);
                if (dataMapObj instanceof java.util.Map<?, ?> dataMap) {
                    for (Object k : dataMap.keySet()) {
                        if (k instanceof ResourceLocation rl) {
                            allBees.putIfAbsent(rl.toString(), true);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (allBees.isEmpty()) {
                return;
            }

            Class<?> geneCls = Class.forName("cy.jdkdigital.productivebees.common.item.Gene");
            Method geneGetTypeStack = geneCls.getMethod("getStack", String.class, int.class);

            Method treatGetTypeStack = null;
            try {
                Class<?> treatCls = Class.forName("cy.jdkdigital.productivebees.common.item.HoneyTreat");
                treatGetTypeStack = treatCls.getMethod("getTypeStack", String.class, int.class);
            } catch (Throwable ignored) {
            }

            SizedIngredient eggIngredient = new SizedIngredient(
                    Ingredient.of(net.neoforged.neoforge.common.Tags.Items.EGGS), 1);

            int idx = 0;
            for (var entry : allBees.entrySet()) {
                String beeKeyStr = entry.getKey();
                boolean isConfigurable = entry.getValue();
                ResourceLocation beeId = ResourceLocation.tryParse(beeKeyStr);
                if (beeId == null) {
                    continue;
                }
                ItemStack spawnEgg = createSpawnEggById(beeId, isConfigurable);
                if (spawnEgg.isEmpty() || !(spawnEgg.getItem() instanceof SpawnEggItem)) {
                    continue;
                }
                // 1. Type Gene (100% purity) + Egg -> Bee Spawn Egg
                Object geneObj = geneGetTypeStack.invoke(null, beeKeyStr, 100);
                if (geneObj instanceof ItemStack typeGene && !typeGene.isEmpty()) {
                    out.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                            incFn, Optional.empty(),
                            List.of(toSizedComponentIngredient(typeGene), eggIngredient),
                            Optional.empty(),
                            List.of(spawnEgg.copy()), Optional.empty(),
                            DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/incubation_gene_" + idx)
                    ));
                }
                // 2. Honey Treat (TYPE gene 100%) + Egg -> Bee Spawn Egg
                if (treatGetTypeStack != null) {
                    Object treatObj = treatGetTypeStack.invoke(null, beeKeyStr, 100);
                    if (treatObj instanceof ItemStack typeTreat && !typeTreat.isEmpty()) {
                        out.add(new SakuraJeiRecipe(
                                SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                                incFn, Optional.empty(),
                                List.of(toSizedComponentIngredient(typeTreat), eggIngredient),
                                Optional.empty(),
                                List.of(spawnEgg.copy()), Optional.empty(),
                                DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pb/incubation_treat_" + idx)
                        ));
                    }
                }
                idx++;
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<ItemStack> extractAllFullPurityGenesFromBeeItem(Level level, ItemStack input, boolean isFilledCage) {
        List<ItemStack> result = new ArrayList<>();
        try {
            Entity bee = isFilledCage
                    ? instantiateBeeFromCage(level, input)
                    : instantiateBeeFromSpawnEgg(level, input);
            if (bee != null) {
                Class<?> bottleCls = Class.forName("cy.jdkdigital.productivebees.common.item.GeneBottle");
                Method getStack = bottleCls.getMethod("getStack", Entity.class);
                Object bottleObj = getStack.invoke(null, bee);
                if (bottleObj instanceof ItemStack geneBottle && !geneBottle.isEmpty()) {
                    Method getGenes = bottleCls.getMethod("getGenes", ItemStack.class);
                    Object listObj = getGenes.invoke(null, geneBottle);
                    if (listObj instanceof List<?> groups) {
                        for (Object g : groups) {
                            ItemStack full = createFullPurityGeneFromGroup(g);
                            if (!full.isEmpty()) {
                                result.add(full);
                            }
                        }
                    }
                }
            }
            // Fallback: ensure at least the TYPE gene at 100% purity is produced if entity attribute lookup yielded nothing
            if (result.isEmpty()) {
                String beeType = isFilledCage ? resolveBeeTypeFromCage(input) : resolveBeeTypeFromSpawnEgg(input);
                if (beeType != null && !beeType.isEmpty()) {
                    Class<?> geneCls = Class.forName("cy.jdkdigital.productivebees.common.item.Gene");
                    Method getStack = geneCls.getMethod("getStack", String.class, int.class);
                    Object stackObj = getStack.invoke(null, beeType, 100);
                    if (stackObj instanceof ItemStack st && !st.isEmpty()) {
                        result.add(st);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static boolean isFilledBeeCage(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        try {
            Class<?> cageCls = Class.forName("cy.jdkdigital.productivebees.common.item.BeeCage");
            if (!cageCls.isInstance(stack.getItem())) {
                return false;
            }
            Method isFilled = cageCls.getMethod("isFilled", ItemStack.class);
            return Boolean.TRUE.equals(isFilled.invoke(null, stack));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isSturdyBeeCage(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (isItemId(stack, "productivebees:sturdy_bee_cage")) {
            return true;
        }
        try {
            Class<?> sturdyCls = Class.forName("cy.jdkdigital.productivebees.common.item.SturdyBeeCage");
            return sturdyCls.isInstance(stack.getItem());
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Entity instantiateBeeFromCage(Level level, ItemStack cageStack) {
        try {
            Class<?> cageCls = Class.forName("cy.jdkdigital.productivebees.common.item.BeeCage");
            Method getEntity = cageCls.getMethod("getEntityFromStack", ItemStack.class, Level.class, boolean.class);
            Object entityObj = getEntity.invoke(null, cageStack, level, true);
            if (entityObj instanceof Entity entity) {
                return entity;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    private static String resolveBeeTypeFromCage(ItemStack cageStack) {
        try {
            Class<?> cageCls = Class.forName("cy.jdkdigital.productivebees.common.item.BeeCage");
            Method getBeeType = cageCls.getMethod("getBeeType", ItemStack.class);
            Object res = getBeeType.invoke(null, cageStack);
            if (res instanceof String s && !s.isEmpty()) {
                return s;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    private static String extractTypeGeneValueFromGeneItem(ItemStack geneStack) {
        try {
            Class<?> geneCls = Class.forName("cy.jdkdigital.productivebees.common.item.Gene");
            Object attr = geneCls.getMethod("getAttribute", ItemStack.class).invoke(null, geneStack);
            boolean isTypeAttr = attr != null && ("TYPE".equalsIgnoreCase(attr.toString())
                    || (attr instanceof Enum<?> en && "TYPE".equalsIgnoreCase(en.name())));
            if (isTypeAttr) {
                Object val = geneCls.getMethod("getValue", ItemStack.class).invoke(null, geneStack);
                if (val instanceof String s && !s.isEmpty()) {
                    return s;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean matchesWhitelistAny(List<ItemStack> outs) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : outs) {
            if (!s.isEmpty() && GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack createFullPurityGeneFromGroup(@Nullable Object geneGroup) {
        if (geneGroup == null) {
            return ItemStack.EMPTY;
        }
        try {
            Class<?> groupCls = geneGroup.getClass();
            Object attr = groupCls.getMethod("attribute").invoke(geneGroup);
            Object val = groupCls.getMethod("value").invoke(geneGroup);
            if (attr == null || !(val instanceof String valStr) || valStr.isEmpty()) {
                return ItemStack.EMPTY;
            }
            Class<?> attrCls = Class.forName("cy.jdkdigital.productivebees.util.GeneAttribute");
            Class<?> geneCls = Class.forName("cy.jdkdigital.productivebees.common.item.Gene");
            // Gene.getStack(GeneAttribute, String value, int count, int purity)
            Method getStack = geneCls.getMethod("getStack", attrCls, String.class, int.class, int.class);
            Object out = getStack.invoke(null, attr, valStr, 1, 100);
            return out instanceof ItemStack st ? st : ItemStack.EMPTY;
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack createGeneBottleFromSpawnEgg(Level level, ItemStack spawnEgg) {
        try {
            Entity bee = instantiateBeeFromSpawnEgg(level, spawnEgg);
            if (bee != null) {
                Class<?> bottleCls = Class.forName("cy.jdkdigital.productivebees.common.item.GeneBottle");
                Method getStack = bottleCls.getMethod("getStack", Entity.class);
                Object out = getStack.invoke(null, bee);
                if (out instanceof ItemStack st && !st.isEmpty()) {
                    return st;
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private static Entity instantiateBeeFromSpawnEgg(Level level, ItemStack spawnEgg) {
        if (!(spawnEgg.getItem() instanceof SpawnEggItem eggItem)) {
            return null;
        }
        try {
            EntityType<?> entityType = eggItem.getType(spawnEgg);
            Entity entity = entityType.create(level);
            if (entity == null) {
                return null;
            }
            CustomData customData = spawnEgg.get(DataComponents.ENTITY_DATA);
            String beeTypeStr = null;
            if (customData != null && !customData.isEmpty()) {
                CompoundTag tag = customData.copyTag();
                if (tag.contains("type")) {
                    beeTypeStr = tag.getString("type");
                }
                entity.load(tag);
            }
            // ConfigurableBee requires setBeeType() + setDefaultAttributes() so traits & GeneBottle populate properly
            if (beeTypeStr != null && !beeTypeStr.isEmpty()) {
                try {
                    Method setBeeType = entity.getClass().getMethod("setBeeType", String.class);
                    setBeeType.invoke(entity, beeTypeStr);
                    Method setDefaultAttrs = entity.getClass().getMethod("setDefaultAttributes");
                    setDefaultAttrs.invoke(entity);
                } catch (Throwable ignored) {
                }
            }
            return entity;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isBeeSpawnEgg(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof SpawnEggItem)) {
            return false;
        }
        if (stack.is(Items.BEE_SPAWN_EGG)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && MOD_ID.equals(id.getNamespace());
    }

    @Nullable
    private static String resolveBeeTypeFromSpawnEgg(ItemStack stack) {
        CustomData data = stack.get(DataComponents.ENTITY_DATA);
        if (data != null && !data.isEmpty()) {
            CompoundTag tag = data.copyTag();
            if (tag.contains("type")) {
                return tag.getString("type");
            }
        }
        if (stack.getItem() instanceof SpawnEggItem eggItem) {
            EntityType<?> type = eggItem.getType(stack);
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (key != null) {
                return key.toString();
            }
        }
        return null;
    }

    @Nullable
    private static String extractTypeGeneValueFromTreat(ItemStack treat) {
        try {
            Class<?> treatCls = Class.forName("cy.jdkdigital.productivebees.common.item.HoneyTreat");
            Method getGenes = treatCls.getMethod("getGenes", ItemStack.class);
            Object listObj = getGenes.invoke(null, treat);
            if (listObj instanceof List<?> groups) {
                for (Object g : groups) {
                    if (g == null) {
                        continue;
                    }
                    Object attr = g.getClass().getMethod("attribute").invoke(g);
                    boolean isTypeAttr = attr != null && ("TYPE".equalsIgnoreCase(attr.toString())
                            || (attr instanceof Enum<?> en && "TYPE".equalsIgnoreCase(en.name())));
                    if (isTypeAttr) {
                        Object val = g.getClass().getMethod("value").invoke(g);
                        if (val instanceof String s && !s.isEmpty()) {
                            return s;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static ItemStack resolveSpawnEggFromSupplier(@Nullable Object supplierObj) {
        if (supplierObj == null) {
            return ItemStack.EMPTY;
        }
        Object beeIng = supplierObj;
        if (supplierObj instanceof Supplier<?> sup) {
            beeIng = sup.get();
        }
        if (beeIng == null) {
            return ItemStack.EMPTY;
        }
        try {
            boolean isConfigurable = false;
            try {
                Object cfgObj = beeIng.getClass().getMethod("isConfigurable").invoke(beeIng);
                if (cfgObj instanceof Boolean b) {
                    isConfigurable = b;
                }
            } catch (Throwable ignored) {
            }
            Method getBeeType = beeIng.getClass().getMethod("getBeeType");
            Object beeTypeObj = getBeeType.invoke(beeIng);
            if (beeTypeObj instanceof ResourceLocation beeTypeId) {
                ItemStack egg = createSpawnEggById(beeTypeId, isConfigurable);
                if (!egg.isEmpty()) {
                    return egg;
                }
            }
            Method getBeeEntity = beeIng.getClass().getMethod("getBeeEntity");
            Object entityTypeObj = getBeeEntity.invoke(beeIng);
            if (entityTypeObj instanceof EntityType<?> entityType) {
                SpawnEggItem eggItem = SpawnEggItem.byId(entityType);
                if (eggItem != null) {
                    return new ItemStack(eggItem);
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> resolveSpawnEggsFromList(@Nullable Object listObj) {
        if (!(listObj instanceof List<?> list) || list.isEmpty()) {
            return List.of();
        }
        List<ItemStack> eggs = new ArrayList<>(list.size());
        for (Object elem : list) {
            ItemStack egg = resolveSpawnEggFromSupplier(elem);
            if (!egg.isEmpty()) {
                eggs.add(egg);
            }
        }
        return eggs;
    }

    private static ItemStack createSpawnEggById(ResourceLocation beeId) {
        return createSpawnEggById(beeId, false);
    }

    private static ItemStack createSpawnEggById(ResourceLocation beeId, boolean isConfigurable) {
        try {
            Class<?> creatorCls = Class.forName("cy.jdkdigital.productivebees.util.BeeCreator");
            // Prefer the 2-arg overload so configurable bees work even before BeeReloadListener is populated
            try {
                Method getSpawnEgg2 = creatorCls.getMethod("getSpawnEgg", ResourceLocation.class, boolean.class);
                Object res = getSpawnEgg2.invoke(null, beeId, isConfigurable);
                if (res instanceof ItemStack st && !st.isEmpty()) {
                    return st;
                }
            } catch (Throwable ignored) {
            }
            Method getSpawnEgg = creatorCls.getMethod("getSpawnEgg", ResourceLocation.class);
            Object res = getSpawnEgg.invoke(null, beeId);
            if (res instanceof ItemStack st && !st.isEmpty()) {
                return st;
            }
            if (!isConfigurable) {
                // Retry as configurable bee when static entity lookup failed (e.g. client JEI reload)
                try {
                    Method getSpawnEgg2 = creatorCls.getMethod("getSpawnEgg", ResourceLocation.class, boolean.class);
                    Object res2 = getSpawnEgg2.invoke(null, beeId, true);
                    if (res2 instanceof ItemStack st && !st.isEmpty()) {
                        return st;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        // Fallback: check EntityType registry directly
        if (BuiltInRegistries.ENTITY_TYPE.containsKey(beeId)) {
            EntityType<?> et = BuiltInRegistries.ENTITY_TYPE.get(beeId);
            SpawnEggItem eggItem = SpawnEggItem.byId(et);
            if (eggItem != null) {
                return new ItemStack(eggItem);
            }
        }
        return ItemStack.EMPTY;
    }

    private static Ingredient extractBlockConversionInput(Recipe<?> recipe) {
        try {
            Object inputObj = getField(recipe, "input");
            if (inputObj instanceof Ingredient ing && !ing.isEmpty()) {
                return ing;
            }
            Object stateObj = getField(recipe, "stateFrom");
            if (stateObj instanceof BlockState bs) {
                Block b = bs.getBlock();
                Item item = b.asItem();
                if (item != Items.AIR) {
                    return Ingredient.of(item);
                }
            }
        } catch (Throwable ignored) {
        }
        return Ingredient.EMPTY;
    }

    private static ItemStack extractBlockConversionOutput(Recipe<?> recipe) {
        try {
            Object stateObj = getField(recipe, "stateTo");
            if (stateObj instanceof BlockState bs) {
                Item item = bs.getBlock().asItem();
                if (item != Items.AIR) {
                    return new ItemStack(item);
                }
            }
            Object toDisp = getField(recipe, "toDisplay");
            if (toDisp instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof Ingredient ing) {
                ItemStack[] items = ing.getItems();
                if (items.length > 0 && !items[0].isEmpty()) {
                    return items[0].copy();
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static int readProcessingTime(Recipe<?> recipe) {
        try {
            Method m = recipe.getClass().getMethod("getProcessingTime");
            Object res = m.invoke(recipe);
            if (res instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_DURATION;
    }

    @Nullable
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getField(fieldName);
            return f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isItemId(ItemStack stack, String idStr) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && idStr.equals(id.toString());
    }

    private static boolean matchesExactStack(ItemStack input, ItemStack required) {
        if (input.isEmpty() || required.isEmpty()) {
            return false;
        }
        if (isBeeSpawnEgg(input) && isBeeSpawnEgg(required)) {
            String inType = resolveBeeTypeFromSpawnEgg(input);
            String reqType = resolveBeeTypeFromSpawnEgg(required);
            if (inType != null && reqType != null) {
                return inType.equals(reqType);
            }
        }
        if (required.isComponentsPatchEmpty()) {
            return input.is(required.getItem());
        }
        return ItemStack.isSameItemSameComponents(input, required);
    }

    @Nullable
    private static int[] matchExactStacks(ItemStackHandler inputItems, List<ItemStack> requiredStacks) {
        int slots = inputItems.getSlots();
        int[] available = new int[slots];
        for (int i = 0; i < slots; i++) {
            available[i] = inputItems.getStackInSlot(i).getCount();
        }
        int[] consumed = new int[slots];
        for (ItemStack req : requiredStacks) {
            int remaining = Math.max(1, req.getCount());
            for (int i = 0; i < slots && remaining > 0; i++) {
                if (available[i] <= 0) {
                    continue;
                }
                if (matchesExactStack(inputItems.getStackInSlot(i), req)) {
                    int take = Math.min(remaining, available[i]);
                    available[i] -= take;
                    consumed[i] += take;
                    remaining -= take;
                }
            }
            if (remaining > 0) {
                return null;
            }
        }
        return consumed;
    }

    @Nullable
    private static int[] matchStackAndIngredient(ItemStackHandler inputItems, ItemStack reqStack, Ingredient reqIng) {
        int slots = inputItems.getSlots();
        int[] available = new int[slots];
        for (int i = 0; i < slots; i++) {
            available[i] = inputItems.getStackInSlot(i).getCount();
        }
        int[] consumed = new int[slots];
        // 1. Match exact stack (e.g. Spawn Egg with DataComponents)
        int remStack = Math.max(1, reqStack.getCount());
        for (int i = 0; i < slots && remStack > 0; i++) {
            if (available[i] > 0 && matchesExactStack(inputItems.getStackInSlot(i), reqStack)) {
                int take = Math.min(remStack, available[i]);
                available[i] -= take;
                consumed[i] += take;
                remStack -= take;
            }
        }
        if (remStack > 0) {
            return null;
        }
        // 2. Match Ingredient
        int remIng = 1;
        for (int i = 0; i < slots && remIng > 0; i++) {
            if (available[i] > 0 && reqIng.test(inputItems.getStackInSlot(i))) {
                available[i] -= 1;
                consumed[i] += 1;
                remIng -= 1;
            }
        }
        return remIng == 0 ? consumed : null;
    }

    private static SizedIngredient toSizedComponentIngredient(ItemStack stack) {
        Ingredient ing = stack.isComponentsPatchEmpty()
                ? Ingredient.of(stack.getItem())
                : DataComponentIngredient.of(false, stack.copyWithCount(1));
        return new SizedIngredient(ing, Math.max(1, stack.getCount()));
    }
}
