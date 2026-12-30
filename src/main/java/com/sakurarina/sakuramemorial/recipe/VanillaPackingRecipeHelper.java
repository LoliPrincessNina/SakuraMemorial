package com.sakurarina.sakuramemorial.recipe;

import com.sakurarina.sakuramemorial.compat.external.DataEnergisticsCompat;
import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Dynamic recipe matching and JEI collection for:
 * 1. Sakura Collapsor's 3 strict fixed recipes (Matter Ball, Singularity, Data Energistics Singularity Block)
 * 2. Sakura Synthesizer's Packing2x2, Packing3x3, and Unpacking molds across all single-material
 *    2x2 (4-item) and 3x3 (9-item) vanilla & modded crafting recipes.
 */
public final class VanillaPackingRecipeHelper {

    private static final double DEFAULT_ENERGY = 800.0;
    private static final int DEFAULT_TIME = 40;

    private VanillaPackingRecipeHelper() {
    }

    // ==================== Sakura Collapsor (Matter Ball / Singularity / Singularity Block) ====================

    public static final int COLLAPSOR_ITEM_MATTER_COST = 256;
    public static final int COLLAPSOR_FLUID_MATTER_COST = 256_000;

    private static final ResourceLocation MATTER_BALL_ID = ResourceLocation.parse("ae2:matter_ball");
    private static final ResourceLocation SINGULARITY_ID = ResourceLocation.parse("ae2:singularity");
    private static final ResourceLocation SINGULARITY_BLOCK_ID = ResourceLocation.parse("data_energistics:singularity_block");

    public static boolean isExcludedFromMatterBallCondense(ItemStack stack) {
        if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (MATTER_BALL_ID.equals(key) || SINGULARITY_ID.equals(key) || SINGULARITY_BLOCK_ID.equals(key)) {
            return true;
        }
        return JunkCondenseFilter.isProtectedFromJunkConsumption(stack);
    }

    public static Optional<MachineDynamicMatch> matchCollapsor(
            ItemStack functionStack,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(functionStack);
        if (fnGroup == null) {
            return Optional.empty();
        }

        if (ModuleRecipeGroups.MATTER_BALL.equals(fnGroup)) {
            Item matterBall = BuiltInRegistries.ITEM.get(MATTER_BALL_ID);
            if (matterBall == Items.AIR) {
                return Optional.empty();
            }
            Optional<MachineDynamicMatch> itemMatch = matchAnyItemsForMatterBall(inputItems, matterBall, maxParallel, sink);
            if (itemMatch.isPresent()) {
                return itemMatch;
            }
            return matchAnyFluidForMatterBall(inputFluidTank, matterBall, maxParallel, sink);
        }

        if (ModuleRecipeGroups.SINGULARITY.equals(fnGroup)) {
            Item matterBall = BuiltInRegistries.ITEM.get(MATTER_BALL_ID);
            Item singularity = BuiltInRegistries.ITEM.get(SINGULARITY_ID);
            if (matterBall == Items.AIR || singularity == Items.AIR) {
                return Optional.empty();
            }
            return matchFixedCount(inputItems, Ingredient.of(matterBall), 64,
                    new ItemStack(singularity, 1), 8000.0, 100, maxParallel, sink);
        }

        if (ModuleRecipeGroups.SINGULARITY_BLOCK.equals(fnGroup) && ModList.get().isLoaded("data_energistics")) {
            Item singularity = BuiltInRegistries.ITEM.get(SINGULARITY_ID);
            Optional<Item> singularityBlock = DataEnergisticsCompat.getSingularityBlock();
            if (singularity == Items.AIR || singularityBlock.isEmpty()) {
                return Optional.empty();
            }
            return matchFixedCount(inputItems, Ingredient.of(singularity), 32,
                    new ItemStack(singularityBlock.get(), 1), 32000.0, 160, maxParallel, sink);
        }

        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchAnyItemsForMatterBall(
            ItemStackHandler inputItems,
            Item matterBall,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        long totalEligible = 0L;
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (!isExcludedFromMatterBallCondense(stack)) {
                totalEligible += stack.getCount();
            }
        }
        int maxBatch = (int) Math.min(maxParallel, totalEligible / COLLAPSOR_ITEM_MATTER_COST);
        if (maxBatch < 1) {
            return Optional.empty();
        }
        ItemStack singleOutput = new ItemStack(matterBall, 1);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOutput), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        2000.0,
                        60,
                        finalBatch,
                        () -> {
                            int remaining = finalBatch * COLLAPSOR_ITEM_MATTER_COST;
                            for (int slot = 0; slot < inputItems.getSlots() && remaining > 0; slot++) {
                                ItemStack stack = inputItems.getStackInSlot(slot);
                                if (isExcludedFromMatterBallCondense(stack)) {
                                    continue;
                                }
                                int toTake = Math.min(remaining, stack.getCount());
                                ItemStack extracted = inputItems.extractItem(slot, toTake, false);
                                remaining -= extracted.getCount();
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOutput), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchAnyFluidForMatterBall(
            FluidTank inputFluidTank,
            Item matterBall,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (inputFluidTank == null || inputFluidTank.isEmpty()) {
            return Optional.empty();
        }
        int available = inputFluidTank.getFluidAmount();
        int maxBatch = Math.min(maxParallel, available / COLLAPSOR_FLUID_MATTER_COST);
        if (maxBatch < 1) {
            return Optional.empty();
        }
        ItemStack singleOutput = new ItemStack(matterBall, 1);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOutput), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        2000.0,
                        60,
                        finalBatch,
                        () -> {
                            inputFluidTank.drain(finalBatch * COLLAPSOR_FLUID_MATTER_COST, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOutput), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchFixedCount(
            ItemStackHandler inputItems,
            Ingredient ingredient,
            int requiredCount,
            ItemStack singleOutput,
            double energy,
            int time,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ingredient), List.of(requiredCount));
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

    // ==================== Sakura Synthesizer (Packing2x2 / Packing3x3 / Unpacking) ====================

    public record UniformCraftingEntry(
            int gridSide,          // 2 (4 inputs) or 3 (9 inputs)
            Ingredient input,
            int inputCount,        // 4 or 9
            ItemStack output,      // preserves original recipe output count
            ItemStack unpackOutput // representative item with count 4 or 9
    ) {
    }

    public static Optional<MachineDynamicMatch> matchPackingOrUnpacking(
            Level level,
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(functionStack);
        if (fnGroup == null) {
            return Optional.empty();
        }
        if (ModuleRecipeGroups.COIN_MOLD.equals(fnGroup)) {
            return matchOptionalCoinNuggets(inputItems, maxParallel, sink);
        }
        boolean isUnpack = ModuleRecipeGroups.UNPACKING_MOLD.equals(fnGroup);
        boolean isPack2 = ModuleRecipeGroups.PACKING_MOLD_2X2.equals(fnGroup);
        boolean isPack3 = ModuleRecipeGroups.PACKING_MOLD_3X3.equals(fnGroup);
        if (!isUnpack && !isPack2 && !isPack3) {
            return Optional.empty();
        }

        List<UniformCraftingEntry> entries = scanUniformCraftingRecipes(level);

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (isPack2 && stack.getCount() >= 4) {
                for (UniformCraftingEntry entry : entries) {
                    if (entry.gridSide() == 2 && entry.input().test(stack)) {
                        return buildSingleSlotTask(inputItems, slot, 4, entry.output().copy(), maxParallel, sink);
                    }
                }
            } else if (isPack3 && stack.getCount() >= 9) {
                for (UniformCraftingEntry entry : entries) {
                    if (entry.gridSide() == 3 && entry.input().test(stack)) {
                        return buildSingleSlotTask(inputItems, slot, 9, entry.output().copy(), maxParallel, sink);
                    }
                }
            } else if (isUnpack) {
                for (UniformCraftingEntry entry : entries) {
                    if (ItemStack.isSameItem(stack, entry.output())
                            && stack.getCount() >= entry.output().getCount()
                            && !entry.unpackOutput().isEmpty()) {
                        return buildSingleSlotTask(
                                inputItems,
                                slot,
                                entry.output().getCount(),
                                entry.unpackOutput().copy(),
                                maxParallel,
                                sink
                        );
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Collects deduplicated JEI recipes for Packing 2x2, Packing 3x3, and Unpacking molds
     * from all uniform single-material 2x2 and 3x3 crafting recipes.
     */
    public static List<SakuraJeiRecipe> collectPackingAndUnpackingJeiRecipes(
            Level level,
            List<SakuraJeiRecipe> existingSynthesizerRecipes
    ) {
        Set<String> existingKeys = new HashSet<>();
        for (SakuraJeiRecipe existing : existingSynthesizerRecipes) {
            ResourceLocation moldId = firstFunctionId(existing.functionItem());
            Item out = existing.itemOutputs().isEmpty() ? Items.AIR : existing.itemOutputs().getFirst().getItem();
            Item in = existing.itemInputs().isEmpty() ? Items.AIR : firstItem(existing.itemInputs().getFirst().ingredient());
            if (moldId != null && in != Items.AIR && out != Items.AIR) {
                existingKeys.add(recipeKey(moldId, in, out));
            }
        }

        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient pack2Mold = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PACKING_MOLD_2X2);
        Ingredient pack3Mold = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PACKING_MOLD_3X3);
        Ingredient unpackMold = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.UNPACKING_MOLD);

        for (UniformCraftingEntry entry : scanUniformCraftingRecipes(level)) {
            ResourceLocation packMoldId = entry.gridSide() == 3
                    ? ModuleRecipeGroups.PACKING_MOLD_3X3
                    : ModuleRecipeGroups.PACKING_MOLD_2X2;
            Ingredient packMold = entry.gridSide() == 3 ? pack3Mold : pack2Mold;

            Item repIn = entry.unpackOutput().getItem();
            Item outItem = entry.output().getItem();

            // 1. Packing recipe
            String pKey = recipeKey(packMoldId, repIn, outItem);
            if (existingKeys.add(pKey)) {
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_SYNTHESIZER,
                        SakuraMachineMode.INSCRIBE,
                        packMold,
                        Optional.empty(),
                        List.of(new SizedIngredient(entry.input(), entry.inputCount())),
                        Optional.empty(),
                        List.of(entry.output().copy()),
                        Optional.empty(),
                        DEFAULT_ENERGY,
                        DEFAULT_TIME,
                        null,
                        null
                ));
            }

            // 2. Unpacking recipe
            String uKey = recipeKey(ModuleRecipeGroups.UNPACKING_MOLD, outItem, repIn);
            if (!entry.unpackOutput().isEmpty() && existingKeys.add(uKey)) {
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_SYNTHESIZER,
                        SakuraMachineMode.INSCRIBE,
                        unpackMold,
                        Optional.empty(),
                        List.of(SizedIngredient.of(outItem, entry.output().getCount())),
                        Optional.empty(),
                        List.of(entry.unpackOutput().copy()),
                        Optional.empty(),
                        DEFAULT_ENERGY,
                        DEFAULT_TIME,
                        null,
                        null
                ));
            }
        }
        // Optional nugget -> coin recipes (when modded #c:nuggets/copper, diamond, or netherite exist)
        Ingredient coinMold = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.COIN_MOLD);
        for (OptionalCoinNuggetEntry entry : getOptionalCoinNuggetEntries()) {
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_SYNTHESIZER,
                    SakuraMachineMode.INSCRIBE,
                    coinMold,
                    Optional.empty(),
                    List.of(new SizedIngredient(entry.ingredient(), 3)),
                    Optional.empty(),
                    List.of(new ItemStack(entry.coinItem(), 1)),
                    Optional.empty(),
                    800.0,
                    60,
                    null,
                    null
            ));
        }
        return results;
    }

    private record OptionalCoinNuggetEntry(Ingredient ingredient, Item coinItem) {
    }

    private static volatile List<OptionalCoinNuggetEntry> cachedCoinNuggetEntries = null;

    public static void invalidateTagCache() {
        cachedCoinNuggetEntries = null;
        if (BuiltInRegistries.ITEM.getTagNames().findAny().isPresent()) {
            cachedCoinNuggetEntries = List.copyOf(scanOptionalCoinNuggets());
        }
    }

    private static List<OptionalCoinNuggetEntry> getOptionalCoinNuggetEntries() {
        List<OptionalCoinNuggetEntry> cached = cachedCoinNuggetEntries;
        if (cached != null) {
            return cached;
        }
        if (BuiltInRegistries.ITEM.getTagNames().findAny().isEmpty()) {
            return List.of();
        }
        List<OptionalCoinNuggetEntry> scanned = List.copyOf(scanOptionalCoinNuggets());
        cachedCoinNuggetEntries = scanned;
        return scanned;
    }

    private static List<OptionalCoinNuggetEntry> scanOptionalCoinNuggets() {
        List<OptionalCoinNuggetEntry> list = new ArrayList<>();
        for (var pair : optionalCoinNuggetPairs()) {
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, ResourceLocation.parse(pair.getKey()));
            var holderSet = BuiltInRegistries.ITEM.getTag(tagKey);
            if (holderSet.isPresent() && holderSet.get().size() > 0) {
                list.add(new OptionalCoinNuggetEntry(Ingredient.of(tagKey), pair.getValue()));
            }
        }
        return list;
    }

    private static List<java.util.Map.Entry<String, Item>> optionalCoinNuggetPairs() {
        return List.of(
                java.util.Map.entry("c:nuggets/copper", ModItems.COPPER_COIN.get()),
                java.util.Map.entry("c:nuggets/diamond", ModItems.DIAMOND_COIN.get()),
                java.util.Map.entry("c:nuggets/netherite", ModItems.NETHERITE_COIN.get())
        );
    }

    private static Optional<MachineDynamicMatch> matchOptionalCoinNuggets(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (OptionalCoinNuggetEntry entry : getOptionalCoinNuggetEntries()) {
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                if (stack.getCount() >= 3 && entry.ingredient().test(stack)) {
                    return buildSingleSlotTask(inputItems, slot, 3, new ItemStack(entry.coinItem(), 1), maxParallel, sink);
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Scans all loaded {@link RecipeType#CRAFTING} recipes for uniform single-material
     * 2x2 (4 identical inputs) and 3x3 (9 identical inputs) recipes, deduplicated by (gridSide, repInput, output).
     */
    public static List<UniformCraftingEntry> scanUniformCraftingRecipes(Level level) {
        List<RecipeHolder<CraftingRecipe>> allCrafting = level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
        HolderLookup.Provider registries = level.registryAccess();

        List<UniformCraftingEntry> entries = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (RecipeHolder<CraftingRecipe> holder : allCrafting) {
            CraftingRecipe recipe = holder.value();
            ItemStack result = recipe.getResultItem(registries);
            if (result.isEmpty() || result.getCount() <= 0 || result.getCount() > 64) {
                continue;
            }

            NonNullList<Ingredient> ings = recipe.getIngredients();
            List<Ingredient> nonEmpty = new ArrayList<>();
            for (Ingredient ing : ings) {
                if (!ing.isEmpty()) {
                    nonEmpty.add(ing);
                }
            }

            int count = nonEmpty.size();
            if (count != 4 && count != 9) {
                continue;
            }
            int gridSide = (count == 9) ? 3 : 2;

            if (recipe instanceof ShapedRecipe shaped) {
                if (shaped.getWidth() != gridSide || shaped.getHeight() != gridSide) {
                    continue;
                }
            }

            Ingredient first = nonEmpty.getFirst();
            Set<Item> firstItems = ingredientItemSet(first);
            if (firstItems.isEmpty()) {
                continue;
            }

            boolean allIdentical = true;
            for (int i = 1; i < nonEmpty.size(); i++) {
                if (!firstItems.equals(ingredientItemSet(nonEmpty.get(i)))) {
                    allIdentical = false;
                    break;
                }
            }
            if (!allIdentical) {
                continue;
            }

            // Skip self-referential recipes (e.g. item repair or dye loop producing same item)
            if (firstItems.contains(result.getItem())) {
                continue;
            }

            ItemStack repItem = pickRepresentativeItem(first, count);
            if (repItem.isEmpty()) {
                continue;
            }

            String key = gridSide + "|" + BuiltInRegistries.ITEM.getKey(repItem.getItem())
                    + "->" + BuiltInRegistries.ITEM.getKey(result.getItem()) + "x" + result.getCount();
            if (seen.add(key)) {
                entries.add(new UniformCraftingEntry(
                        gridSide,
                        first,
                        count,
                        result.copy(),
                        repItem
                ));
            }
        }
        return entries;
    }

    private static Set<Item> ingredientItemSet(Ingredient ing) {
        ItemStack[] stacks = ing.getItems();
        if (stacks.length == 0) {
            return Set.of();
        }
        Set<Item> set = new LinkedHashSet<>(stacks.length);
        for (ItemStack st : stacks) {
            if (!st.isEmpty()) {
                set.add(st.getItem());
            }
        }
        return set;
    }

    /**
     * Picks a stable representative item for a Tag/multi-item ingredient when unpacking,
     * preferring Vanilla > Sakura Memorial > AE2 > AllTheOres > Mekanism > first item.
     */
    public static ItemStack pickRepresentativeItem(Ingredient ing, int count) {
        ItemStack[] stacks = ing.getItems();
        if (stacks.length == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack best = ItemStack.EMPTY;
        int bestPriority = Integer.MAX_VALUE;
        for (ItemStack st : stacks) {
            if (st.isEmpty()) {
                continue;
            }
            int prio = namespacePriority(BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace());
            if (prio < bestPriority) {
                bestPriority = prio;
                best = st;
                if (prio == 0) {
                    break;
                }
            }
        }
        return best.isEmpty() ? ItemStack.EMPTY : best.copyWithCount(count);
    }

    private static int namespacePriority(String ns) {
        return switch (ns) {
            case "minecraft" -> 0;
            case "sakuramemorial" -> 1;
            case "ae2" -> 2;
            case "alltheores" -> 3;
            case "mekanism" -> 4;
            default -> 10;
        };
    }

    private static Item firstItem(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        return items.length > 0 && !items[0].isEmpty() ? items[0].getItem() : Items.AIR;
    }

    private static ResourceLocation firstFunctionId(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0 || items[0].isEmpty()) {
            return null;
        }
        ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(items[0]);
        return group != null ? group : BuiltInRegistries.ITEM.getKey(items[0].getItem());
    }

    private static String recipeKey(ResourceLocation moldId, Item input, Item output) {
        return moldId + "|"
                + BuiltInRegistries.ITEM.getKey(input) + "->"
                + BuiltInRegistries.ITEM.getKey(output);
    }

    private static Optional<MachineDynamicMatch> buildSingleSlotTask(
            ItemStackHandler inputItems,
            int slot,
            int inputPerCraft,
            ItemStack singleOutput,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int available = inputItems.getStackInSlot(slot).getCount();
        int maxBatch = Math.min(maxParallel, available / inputPerCraft);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOutput), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        DEFAULT_ENERGY,
                        DEFAULT_TIME,
                        finalBatch,
                        () -> {
                            inputItems.extractItem(slot, inputPerCraft * finalBatch, false);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOutput), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }
}
