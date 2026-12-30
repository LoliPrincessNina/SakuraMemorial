package com.sakurarina.sakuramemorial.compat.external;

import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Immersive Engineering recipe adapter (zero compile-time dependency).
 * Adapts all 14 Immersive Engineering machine recipe types:
 * Crusher, Sawmill, Metal Press, Alloy Kiln, Blast Furnace, Coke Oven, Squeezer,
 * Fermenter, Bottling Machine, Arc Furnace, Mixer, Refinery, Blueprint, and Garden Cloche.
 */
public final class ImmersiveEngineeringRecipeCompat {

    private static final String MOD_ID = "immersiveengineering";
    private static final ResourceLocation CREOSOTE_FLUID_ID = ResourceLocation.parse("immersiveengineering:creosote");

    private ImmersiveEngineeringRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Disintegrator: Crusher & Sawmill ====================

    public static Optional<MachineDynamicMatch> matchCrusher(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:crusher")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = getField(recipe, "input", Ingredient.class);
                ItemStack primary = extractTagOutput(getFieldRaw(recipe, "output"));
                List<ChanceStack> secondaries = extractChanceStacks(getFieldRaw(recipe, "secondaryOutputs"));
                if (input == null || input.isEmpty() || (primary.isEmpty() && secondaries.isEmpty())) {
                    continue;
                }
                if (!matchesWhitelistAny(primary, secondaries)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> maxPossible = buildMaxChanceOutputs(primary, secondaries, b);
                    if (sink.canFit(maxPossible, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack primCopy = primary.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> delivered = rollChanceOutputs(level, primCopy, secondaries, finalBatch);
                            if (!delivered.isEmpty()) {
                                sink.deliver(delivered, Optional.empty());
                            }
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchSawmill(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:sawmill")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = getField(recipe, "input", Ingredient.class);
                ItemStack primary = extractTagOutput(getFieldRaw(recipe, "output"));
                List<ItemStack> secList = extractTagOutputList(getFieldRaw(recipe, "secondaryOutputs"));
                List<ItemStack> allOuts = new ArrayList<>();
                if (!primary.isEmpty()) {
                    allOuts.add(primary);
                }
                for (ItemStack s : secList) {
                    if (!s.isEmpty()) {
                        allOuts.add(s);
                    }
                }
                if (input == null || input.isEmpty() || allOuts.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelistItems(allOuts)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(allOuts, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(1000.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(allOuts, finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Synthesizer: Metal Press (mold unconsumed in input slots) ====================

    public static Optional<MachineDynamicMatch> matchMetalPress(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:metal_press")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient sizedIn = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                Item moldItem = getField(recipe, "mold", Item.class);
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                if (sizedIn == null || moldItem == null || out.isEmpty() || !matchesWhitelistItems(List.of(out))) {
                    continue;
                }
                // Verify mold is present in input slots (not consumed)
                boolean hasMold = false;
                for (int i = 0; i < inputItems.getSlots(); i++) {
                    ItemStack st = inputItems.getStackInSlot(i);
                    if (!st.isEmpty() && st.is(moldItem)) {
                        hasMold = true;
                        break;
                    }
                }
                if (!hasMold) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(sizedIn.ingredient()), List.of(sizedIn.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1000.0, 30, finalBatch, () -> {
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

    /**
     * Finds non-consumed IE Metal Press molds that would satisfy the given inputs &amp; claimed outputs.
     */
    public static List<ItemStack> findMetalPressMissingMolds(
            Level level, ItemStackHandler inputItems, List<ItemStack> claimedItems
    ) {
        if (!isLoaded() || claimedItems == null || claimedItems.size() != 1) {
            return List.of();
        }
        ItemStack claimed = claimedItems.getFirst();
        if (claimed.isEmpty()) {
            return List.of();
        }
        List<ItemStack> molds = new ArrayList<>();
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:metal_press")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient sizedIn = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                Item moldItem = getField(recipe, "mold", Item.class);
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                if (sizedIn == null || moldItem == null || out.isEmpty() || !matchesWhitelistItems(List.of(out))) {
                    continue;
                }
                if (!ItemStack.isSameItemSameComponents(out, claimed) || claimed.getCount() > out.getCount()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(sizedIn.ingredient()), List.of(sizedIn.count()));
                if (consumed == null) {
                    continue;
                }
                ItemStack moldStack = new ItemStack(moldItem);
                if (!moldStack.isEmpty()) {
                    molds.add(moldStack);
                }
            } catch (Throwable ignored) {
            }
        }
        return molds;
    }

    /**
     * Finds non-consumed IE Refinery catalyst items that would satisfy the given fluid inputs &amp; output fluid.
     */
    public static List<ItemStack> findRefineryMissingCatalysts(
            Level level, FluidTank fluidIn1, FluidTank fluidIn2, @Nullable FluidStack claimedFluid
    ) {
        if (!isLoaded() || claimedFluid == null || claimedFluid.isEmpty()) {
            return List.of();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        List<ItemStack> catalysts = new ArrayList<>();
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:refinery")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient in0 = getField(recipe, "input0", SizedFluidIngredient.class);
                SizedFluidIngredient in1 = getField(recipe, "input1", SizedFluidIngredient.class);
                Ingredient catalyst = getField(recipe, "catalyst", Ingredient.class);
                FluidStack out = getField(recipe, "output", FluidStack.class);
                if (in0 == null || catalyst == null || catalyst.isEmpty()
                        || out == null || out.isEmpty() || !matchesWhitelistItemOrFluid(List.of(), out)) {
                    continue;
                }
                if (!FluidStack.isSameFluidSameComponents(out, claimedFluid)) {
                    continue;
                }
                boolean fluidsMatch;
                if (in1 == null) {
                    fluidsMatch = findMatchingTank(tanks, in0) != null;
                } else {
                    fluidsMatch = fluidIn1 != null && fluidIn2 != null
                            && ((in0.test(fluidIn1.getFluid()) && in1.test(fluidIn2.getFluid()))
                            || (in0.test(fluidIn2.getFluid()) && in1.test(fluidIn1.getFluid())));
                }
                if (!fluidsMatch) {
                    continue;
                }
                for (ItemStack c : catalyst.getItems()) {
                    if (!c.isEmpty()) {
                        catalysts.add(c.copyWithCount(1));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return catalysts;
    }

    /**
     * Finds non-consumed IE Garden Cloche seed catalysts that would satisfy the given fluid &amp; claimed outputs.
     */
    public static List<ItemStack> findClocheMissingSeeds(
            Level level, FluidTank fluidIn, List<ItemStack> claimedItems
    ) {
        if (!isLoaded() || fluidIn == null || fluidIn.isEmpty() || fluidIn.getFluidAmount() < 250
                || claimedItems == null || claimedItems.isEmpty()) {
            return List.of();
        }
        FluidStack availFluid = fluidIn.getFluid();
        List<ItemStack> seeds = new ArrayList<>();
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:cloche")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient seedIng = getField(recipe, "seed", Ingredient.class);
                if (seedIng == null || seedIng.isEmpty()) {
                    continue;
                }
                FluidIngredient reqFluid = getField(recipe, "requiredFluid", FluidIngredient.class);
                if (reqFluid != null && !reqFluid.isEmpty() && !reqFluid.test(availFluid)) {
                    continue;
                }
                List<ChanceStack> outs = extractChanceStacks(getFieldRaw(recipe, "outputs"));
                if (outs.isEmpty() || !matchesWhitelistAny(ItemStack.EMPTY, outs)) {
                    continue;
                }
                boolean allCovered = true;
                for (ItemStack req : claimedItems) {
                    boolean found = false;
                    for (ChanceStack cs : outs) {
                        if (!cs.stack().isEmpty() && ItemStack.isSameItemSameComponents(cs.stack(), req)) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        allCovered = false;
                        break;
                    }
                }
                if (allCovered) {
                    for (ItemStack s : seedIng.getItems()) {
                        if (!s.isEmpty()) {
                            seeds.add(s.copyWithCount(1));
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return seeds;
    }

    // ==================== Polymerizer: Alloy Kiln ====================

    public static Optional<MachineDynamicMatch> matchAlloy(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:alloy")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient in0 = extractIngredientWithSize(getFieldRaw(recipe, "input0"));
                SizedIngredient in1 = extractIngredientWithSize(getFieldRaw(recipe, "input1"));
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                if (in0 == null || in1 == null || out.isEmpty() || !matchesWhitelistItems(List.of(out))) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems,
                        List.of(in0.ingredient(), in1.ingredient()),
                        List.of(in0.count(), in1.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 60, finalBatch, () -> {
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

    // ==================== Calciner: Blast Furnace ====================

    public static Optional<MachineDynamicMatch> matchBlastFurnace(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:blast_furnace")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                ItemStack slag = extractTagOutput(getFieldRaw(recipe, "slag"));
                List<ItemStack> outs = new ArrayList<>();
                if (!out.isEmpty()) {
                    outs.add(out);
                }
                if (!slag.isEmpty()) {
                    outs.add(slag);
                }
                if (in == null || outs.isEmpty() || !matchesWhitelistItems(outs)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(in.ingredient()), List.of(in.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(1600.0, 80, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outs, finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: Coke Oven, Squeezer, Fermenter, Bottling Machine ====================

    public static Optional<MachineDynamicMatch> matchCokeOven(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        Fluid creosote = BuiltInRegistries.FLUID.get(CREOSOTE_FLUID_ID);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:coke_oven")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                int creosoteAmt = getIntField(recipe, "creosoteOutput", 0);
                FluidStack outFluid = (creosote != Fluids.EMPTY && creosoteAmt > 0)
                        ? new FluidStack(creosote, creosoteAmt) : FluidStack.EMPTY;
                if (in == null || (out.isEmpty() && outFluid.isEmpty())) {
                    continue;
                }
                if (!matchesWhitelistItemOrFluid(out.isEmpty() ? List.of() : List.of(out), outFluid)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(in.ingredient()), List.of(in.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = out.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    Optional<FluidStack> scaledFluid = outFluid.isEmpty()
                            ? Optional.empty() : Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 60, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> delItems = outCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch);
                            Optional<FluidStack> delFluid = flCopy.isEmpty()
                                    ? Optional.empty() : Optional.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch));
                            sink.deliver(delItems, delFluid);
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchSqueezerOrFermenter(
            Level level, String recipeTypeId, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                FluidStack outFluid = getField(recipe, "fluidOutput", FluidStack.class);
                ItemStack outItem = extractTagOutput(getFieldRaw(recipe, "itemOutput"));
                if (outFluid == null) {
                    outFluid = FluidStack.EMPTY;
                }
                if (in == null || (outFluid.isEmpty() && outItem.isEmpty())) {
                    continue;
                }
                if (!matchesWhitelistItemOrFluid(outItem.isEmpty() ? List.of() : List.of(outItem), outFluid)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(in.ingredient()), List.of(in.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                if (!outFluid.isEmpty()) {
                    maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                }
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledItems = outItem.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                    Optional<FluidStack> scaledFluid = outFluid.isEmpty()
                            ? Optional.empty() : Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int finalBatch = b;
                        final ItemStack itemCopy = outItem.copy();
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> delItems = itemCopy.isEmpty() ? List.of() : MachineDynamicMatch.scaleOutputs(List.of(itemCopy), finalBatch);
                            Optional<FluidStack> delFluid = flCopy.isEmpty()
                                    ? Optional.empty() : Optional.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch));
                            sink.deliver(delItems, delFluid);
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchBottling(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:bottling_machine")) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(recipe, "inputs"));
                SizedFluidIngredient flIn = getField(recipe, "fluidInput", SizedFluidIngredient.class);
                List<ItemStack> outs = extractTagOutputList(getFieldRaw(recipe, "output"));
                if (ins.isEmpty() || flIn == null || outs.isEmpty() || !matchesWhitelistItems(outs)) {
                    continue;
                }
                FluidTank matchedTank = findMatchingTank(tanks, flIn);
                if (matchedTank == null) {
                    continue;
                }
                List<Ingredient> ingList = ins.stream().map(SizedIngredient::ingredient).toList();
                List<Integer> cntList = ins.stream().map(SizedIngredient::count).toList();
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                if (consumed == null) {
                    continue;
                }
                int reqFluidAmt = Math.max(1, flIn.amount());
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        matchedTank.getFluidAmount() / reqFluidAmt);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final FluidTank ft = matchedTank;
                        return Optional.of(new MachineDynamicMatch(1000.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            ft.drain(reqFluidAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outs, finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Arc Furnace, Mixer, Refinery, Blueprint ====================

    public static Optional<MachineDynamicMatch> matchArcFurnace(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:arc_furnace")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient mainIn = extractIngredientWithSize(getFieldRaw(recipe, "input"));
                List<SizedIngredient> additives = extractIngredientWithSizeList(getFieldRaw(recipe, "additives"));
                List<ItemStack> baseOuts = extractTagOutputList(getFieldRaw(recipe, "output"));
                ItemStack slag = extractTagOutput(getFieldRaw(recipe, "slag"));
                List<ChanceStack> secondaries = extractChanceStacks(getFieldRaw(recipe, "secondaryOutputs"));
                if (mainIn == null || (baseOuts.isEmpty() && slag.isEmpty() && secondaries.isEmpty())) {
                    continue;
                }
                List<ItemStack> guaranteed = new ArrayList<>(baseOuts);
                if (!slag.isEmpty()) {
                    guaranteed.add(slag);
                }
                if (!matchesWhitelistAnyList(guaranteed, secondaries)) {
                    continue;
                }
                List<Ingredient> ingList = new ArrayList<>();
                List<Integer> cntList = new ArrayList<>();
                ingList.add(mainIn.ingredient());
                cntList.add(mainIn.count());
                for (SizedIngredient add : additives) {
                    ingList.add(add.ingredient());
                    cntList.add(add.count());
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> maxPossible = new ArrayList<>(MachineDynamicMatch.scaleOutputs(guaranteed, b));
                    for (ChanceStack cs : secondaries) {
                        maxPossible.addAll(MachineDynamicMatch.scaleOutputs(List.of(cs.stack()), b));
                    }
                    if (sink.canFit(maxPossible, Optional.empty())) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(2400.0, 60, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            List<ItemStack> delivered = new ArrayList<>(MachineDynamicMatch.scaleOutputs(guaranteed, finalBatch));
                            for (ChanceStack cs : secondaries) {
                                int hits = rollHits(level, cs.chance(), finalBatch);
                                if (hits > 0) {
                                    delivered.addAll(MachineDynamicMatch.scaleOutputs(List.of(cs.stack().copy()), hits));
                                }
                            }
                            if (!delivered.isEmpty()) {
                                sink.deliver(delivered, Optional.empty());
                            }
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchMixer(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:mixer")) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(recipe, "itemInputs"));
                SizedFluidIngredient flIn = getField(recipe, "fluidInput", SizedFluidIngredient.class);
                FluidStack flOut = getField(recipe, "fluidOutput", FluidStack.class);
                if (flIn == null || flOut == null || flOut.isEmpty() || !matchesWhitelistItemOrFluid(List.of(), flOut)) {
                    continue;
                }
                FluidTank matchedTank = findMatchingTank(tanks, flIn);
                if (matchedTank == null) {
                    continue;
                }
                int[] consumed = null;
                int itemBatch = maxParallel;
                if (!ins.isEmpty()) {
                    List<Ingredient> ingList = ins.stream().map(SizedIngredient::ingredient).toList();
                    List<Integer> cntList = ins.stream().map(SizedIngredient::count).toList();
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, ingList, cntList);
                    if (consumed == null) {
                        continue;
                    }
                    itemBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                }
                int reqFluidAmt = Math.max(1, flIn.amount());
                int outPerOp = Math.max(1, flOut.getAmount());
                int maxBatch = Math.min(itemBatch, Math.min(matchedTank.getFluidAmount() / reqFluidAmt, Integer.MAX_VALUE / outPerOp));
                for (int b = maxBatch; b >= 1; b--) {
                    FluidStack scaledOut = flOut.copyWithAmount(outPerOp * b);
                    if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final FluidTank ft = matchedTank;
                        final FluidStack outCopy = flOut.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            ft.drain(reqFluidAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(List.of(), Optional.of(outCopy.copyWithAmount(outPerOp * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchRefinery(
            Level level, ItemStackHandler inputItems, FluidTank fluidIn1, FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:refinery")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient in0 = getField(recipe, "input0", SizedFluidIngredient.class);
                SizedFluidIngredient in1 = getField(recipe, "input1", SizedFluidIngredient.class);
                Ingredient catalyst = getField(recipe, "catalyst", Ingredient.class);
                FluidStack out = getField(recipe, "output", FluidStack.class);
                if (in0 == null || out == null || out.isEmpty() || !matchesWhitelistItemOrFluid(List.of(), out)) {
                    continue;
                }
                if (catalyst != null && !catalyst.isEmpty()) {
                    boolean hasCat = false;
                    for (int i = 0; i < inputItems.getSlots(); i++) {
                        ItemStack st = inputItems.getStackInSlot(i);
                        if (!st.isEmpty() && catalyst.test(st)) {
                            hasCat = true;
                            break;
                        }
                    }
                    if (!hasCat) {
                        continue;
                    }
                }
                FluidTank t0 = null;
                FluidTank t1 = null;
                if (in1 == null) {
                    t0 = findMatchingTank(tanks, in0);
                    if (t0 == null) {
                        continue;
                    }
                } else {
                    if (fluidIn1 != null && fluidIn2 != null
                            && in0.test(fluidIn1.getFluid()) && in1.test(fluidIn2.getFluid())) {
                        t0 = fluidIn1;
                        t1 = fluidIn2;
                    } else if (fluidIn1 != null && fluidIn2 != null
                            && in0.test(fluidIn2.getFluid()) && in1.test(fluidIn1.getFluid())) {
                        t0 = fluidIn2;
                        t1 = fluidIn1;
                    } else {
                        continue;
                    }
                }
                int req0 = Math.max(1, in0.amount());
                int req1 = in1 != null ? Math.max(1, in1.amount()) : 0;
                int outPerOp = Math.max(1, out.getAmount());
                int unitScale = Math.max(1, 1000 / Math.max(req0, Math.max(1, req1)));
                long maxOps = Math.min((long) maxParallel * unitScale, t0.getFluidAmount() / req0);
                if (t1 != null && req1 > 0) {
                    maxOps = Math.min(maxOps, t1.getFluidAmount() / req1);
                }
                int fitOps = (int) Math.min(Integer.MAX_VALUE / outPerOp, maxOps);
                while (fitOps > 0) {
                    FluidStack scaledOut = out.copyWithAmount(outPerOp * fitOps);
                    if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                        final int fOps = fitOps;
                        final FluidTank ft0 = t0;
                        final FluidTank ft1 = t1;
                        final FluidStack outCopy = out.copy();
                        int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                        return Optional.of(new MachineDynamicMatch(1600.0, 40, logicalBatch, () -> {
                            ft0.drain(req0 * fOps, IFluidHandler.FluidAction.EXECUTE);
                            if (ft1 != null && req1 > 0) {
                                ft1.drain(req1 * fOps, IFluidHandler.FluidAction.EXECUTE);
                            }
                            sink.deliver(List.of(), Optional.of(outCopy.copyWithAmount(outPerOp * fOps)));
                        }));
                    }
                    fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchBlueprint(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:blueprint")) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(recipe, "inputs"));
                ItemStack out = extractTagOutput(getFieldRaw(recipe, "output"));
                if (ins.isEmpty() || out.isEmpty() || !matchesWhitelistItems(List.of(out))) {
                    continue;
                }
                List<Ingredient> ingList = ins.stream().map(SizedIngredient::ingredient).toList();
                List<Integer> cntList = ins.stream().map(SizedIngredient::count).toList();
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
                        return Optional.of(new MachineDynamicMatch(1000.0, 30, finalBatch, () -> {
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

    // ==================== Germinator: Garden Cloche ====================

    public static Optional<MachineDynamicMatch> matchCloche(
            Level level, ItemStackHandler catalystSlots, FluidTank fluidIn,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded() || fluidIn == null || fluidIn.isEmpty()) {
            return Optional.empty();
        }
        FluidStack availFluid = fluidIn.getFluid();
        final int waterPerOp = 250;
        if (availFluid.getAmount() < waterPerOp) {
            return Optional.empty();
        }
        for (int cSlot = 0; cSlot < catalystSlots.getSlots(); cSlot++) {
            ItemStack seedStack = catalystSlots.getStackInSlot(cSlot);
            if (seedStack.isEmpty()) {
                continue;
            }
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:cloche")) {
                Recipe<?> recipe = holder.value();
                try {
                    Ingredient seedIng = getField(recipe, "seed", Ingredient.class);
                    if (seedIng == null || !seedIng.test(seedStack)) {
                        continue;
                    }
                    FluidIngredient reqFluid = getField(recipe, "requiredFluid", FluidIngredient.class);
                    if (reqFluid != null && !reqFluid.isEmpty() && !reqFluid.test(availFluid)) {
                        continue;
                    }
                    List<ChanceStack> outs = extractChanceStacks(getFieldRaw(recipe, "outputs"));
                    if (outs.isEmpty() || !matchesWhitelistAny(ItemStack.EMPTY, outs)) {
                        continue;
                    }
                    int maxBatch = Math.min(maxParallel, availFluid.getAmount() / waterPerOp);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> maxPossible = buildMaxChanceOutputs(ItemStack.EMPTY, outs, b);
                        if (sink.canFit(maxPossible, Optional.empty())) {
                            final int finalBatch = b;
                            return Optional.of(new MachineDynamicMatch(1200.0, 80, finalBatch, () -> {
                                fluidIn.drain(waterPerOp * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                List<ItemStack> delivered = rollChanceOutputs(level, ItemStack.EMPTY, outs, finalBatch);
                                if (!delivered.isEmpty()) {
                                    sink.deliver(delivered, Optional.empty());
                                }
                            }));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection (All 14 IE Modules) ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();
        // 1. Crusher -> Disintegrator
        Ingredient crushFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_CRUSHER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:crusher")) {
            try {
                Recipe<?> r = holder.value();
                Ingredient in = getField(r, "input", Ingredient.class);
                ItemStack prim = extractTagOutput(getFieldRaw(r, "output"));
                List<ChanceStack> secs = extractChanceStacks(getFieldRaw(r, "secondaryOutputs"));
                if (in == null || in.isEmpty() || (prim.isEmpty() && secs.isEmpty())) {
                    continue;
                }
                List<ItemStack> outs = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                if (!prim.isEmpty()) {
                    outs.add(prim);
                    chances.add(1.0F);
                }
                for (ChanceStack cs : secs) {
                    outs.add(cs.stack());
                    chances.add(cs.chance());
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING,
                        crushFn, Optional.empty(), List.of(new SizedIngredient(in, 1)),
                        Optional.empty(), outs, Optional.empty(), 1200.0, 40, null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 2. Sawmill -> Disintegrator
        Ingredient sawFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_SAWMILL);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:sawmill")) {
            try {
                Recipe<?> r = holder.value();
                Ingredient in = getField(r, "input", Ingredient.class);
                ItemStack prim = extractTagOutput(getFieldRaw(r, "output"));
                List<ItemStack> secs = extractTagOutputList(getFieldRaw(r, "secondaryOutputs"));
                List<ItemStack> outs = new ArrayList<>();
                if (!prim.isEmpty()) {
                    outs.add(prim);
                }
                outs.addAll(secs);
                if (in == null || in.isEmpty() || outs.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING,
                        sawFn, Optional.empty(), List.of(new SizedIngredient(in, 1)),
                        Optional.empty(), outs, Optional.empty(), 1000.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 3. Metal Press -> Synthesizer
        Ingredient pressFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_METAL_PRESS);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:metal_press")) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(r, "input"));
                Item mold = getField(r, "mold", Item.class);
                ItemStack res = extractTagOutput(getFieldRaw(r, "output"));
                if (in == null || mold == null || res.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                        pressFn, Optional.empty(),
                        List.of(in, SizedIngredient.of(mold, 1)),
                        Optional.empty(), List.of(res), Optional.empty(), 1000.0, 30, null, null
                ).withUnconsumedInputs(java.util.Set.of(1)).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 4. Alloy Kiln -> Polymerizer
        Ingredient alloyFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_ALLOY);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:alloy")) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient in0 = extractIngredientWithSize(getFieldRaw(r, "input0"));
                SizedIngredient in1 = extractIngredientWithSize(getFieldRaw(r, "input1"));
                ItemStack res = extractTagOutput(getFieldRaw(r, "output"));
                if (in0 == null || in1 == null || res.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                        alloyFn, Optional.empty(), List.of(in0, in1),
                        Optional.empty(), List.of(res), Optional.empty(), 1200.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 5. Blast Furnace -> Calciner
        Ingredient blastFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_BLAST_FURNACE);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:blast_furnace")) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(r, "input"));
                ItemStack res = extractTagOutput(getFieldRaw(r, "output"));
                ItemStack slag = extractTagOutput(getFieldRaw(r, "slag"));
                List<ItemStack> outs = new ArrayList<>();
                if (!res.isEmpty()) {
                    outs.add(res);
                }
                if (!slag.isEmpty()) {
                    outs.add(slag);
                }
                if (in == null || outs.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING,
                        blastFn, Optional.empty(), List.of(in),
                        Optional.empty(), outs, Optional.empty(), 1600.0, 80, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 6. Coke Oven -> Phasor
        Fluid creosote = BuiltInRegistries.FLUID.get(CREOSOTE_FLUID_ID);
        Ingredient cokeFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_COKE_OVEN);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:coke_oven")) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(r, "input"));
                ItemStack res = extractTagOutput(getFieldRaw(r, "output"));
                int creoAmt = getIntField(r, "creosoteOutput", 0);
                Optional<FluidStack> flOut = (creosote != Fluids.EMPTY && creoAmt > 0)
                        ? Optional.of(new FluidStack(creosote, creoAmt)) : Optional.empty();
                if (in == null || (res.isEmpty() && flOut.isEmpty())) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                        cokeFn, Optional.empty(), List.of(in), Optional.empty(),
                        res.isEmpty() ? List.of() : List.of(res), flOut, 1200.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 7 & 8. Squeezer & Fermenter -> Phasor
        collectSqueezerFermenterJei(level, "immersiveengineering:squeezer", ModuleRecipeGroups.IE_SQUEEZER, out);
        collectSqueezerFermenterJei(level, "immersiveengineering:fermenter", ModuleRecipeGroups.IE_FERMENTER, out);
        // 9. Bottling Machine -> Phasor
        Ingredient botFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_BOTTLING_MACHINE);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:bottling_machine")) {
            try {
                Recipe<?> r = holder.value();
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(r, "inputs"));
                SizedFluidIngredient flIn = getField(r, "fluidInput", SizedFluidIngredient.class);
                List<ItemStack> outs = extractTagOutputList(getFieldRaw(r, "output"));
                if (ins.isEmpty() || flIn == null || outs.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        botFn, Optional.empty(), ins, Optional.of(flIn), outs, Optional.empty(),
                        1000.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 10. Arc Furnace -> Dreamweaver
        Ingredient arcFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_ARC_FURNACE);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:arc_furnace")) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient mainIn = extractIngredientWithSize(getFieldRaw(r, "input"));
                List<SizedIngredient> additives = extractIngredientWithSizeList(getFieldRaw(r, "additives"));
                List<ItemStack> baseOuts = extractTagOutputList(getFieldRaw(r, "output"));
                ItemStack slag = extractTagOutput(getFieldRaw(r, "slag"));
                List<ChanceStack> secs = extractChanceStacks(getFieldRaw(r, "secondaryOutputs"));
                if (mainIn == null) {
                    continue;
                }
                List<SizedIngredient> allIns = new ArrayList<>();
                allIns.add(mainIn);
                allIns.addAll(additives);
                List<ItemStack> allOuts = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                for (ItemStack s : baseOuts) {
                    allOuts.add(s);
                    chances.add(1.0F);
                }
                if (!slag.isEmpty()) {
                    allOuts.add(slag);
                    chances.add(1.0F);
                }
                for (ChanceStack cs : secs) {
                    allOuts.add(cs.stack());
                    chances.add(cs.chance());
                }
                if (allOuts.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        arcFn, Optional.empty(), allIns, Optional.empty(), allOuts, Optional.empty(),
                        2400.0, 60, null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 11. Mixer -> Dreamweaver
        Ingredient mixFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_MIXER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:mixer")) {
            try {
                Recipe<?> r = holder.value();
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(r, "itemInputs"));
                SizedFluidIngredient flIn = getField(r, "fluidInput", SizedFluidIngredient.class);
                FluidStack flOut = getField(r, "fluidOutput", FluidStack.class);
                if (flIn == null || flOut == null || flOut.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        mixFn, Optional.empty(), ins, Optional.of(flIn), List.of(), Optional.of(flOut.copy()),
                        1200.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 12. Refinery -> Dreamweaver
        Ingredient refFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_REFINERY);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:refinery")) {
            try {
                Recipe<?> r = holder.value();
                SizedFluidIngredient in0 = getField(r, "input0", SizedFluidIngredient.class);
                Ingredient cat = getField(r, "catalyst", Ingredient.class);
                FluidStack flOut = getField(r, "output", FluidStack.class);
                if (in0 == null || flOut == null || flOut.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> itemIns = (cat != null && !cat.isEmpty())
                        ? List.of(new SizedIngredient(cat, 1)) : List.of();
                SakuraJeiRecipe refJei = new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        refFn, Optional.empty(), itemIns, Optional.of(in0), List.of(), Optional.of(flOut.copy()),
                        1600.0, 40, null, null
                ).withRecipeId(holder.id());
                if (!itemIns.isEmpty()) {
                    refJei = refJei.withUnconsumedInputs(java.util.Set.of(0));
                }
                out.add(refJei);
            } catch (Throwable ignored) {
            }
        }
        // 13. Blueprint -> Dreamweaver
        Ingredient bpFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_BLUEPRINT);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:blueprint")) {
            try {
                Recipe<?> r = holder.value();
                List<SizedIngredient> ins = extractIngredientWithSizeList(getFieldRaw(r, "inputs"));
                ItemStack res = extractTagOutput(getFieldRaw(r, "output"));
                if (ins.isEmpty() || res.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        bpFn, Optional.empty(), ins, Optional.empty(), List.of(res), Optional.empty(),
                        1000.0, 30, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        // 14. Garden Cloche -> Germinator
        Ingredient clocheFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.IE_CLOCHE);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "immersiveengineering:cloche")) {
            try {
                Recipe<?> r = holder.value();
                Ingredient seed = getField(r, "seed", Ingredient.class);
                FluidIngredient reqFl = getField(r, "requiredFluid", FluidIngredient.class);
                List<ChanceStack> outs = extractChanceStacks(getFieldRaw(r, "outputs"));
                if (seed == null || seed.isEmpty() || outs.isEmpty()) {
                    continue;
                }
                SizedFluidIngredient sfi = (reqFl != null && !reqFl.isEmpty())
                        ? new SizedFluidIngredient(reqFl, 250) : SizedFluidIngredient.of(Fluids.WATER, 250);
                List<ItemStack> stacks = outs.stream().map(ChanceStack::stack).toList();
                List<Float> chances = outs.stream().map(ChanceStack::chance).toList();
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.PLANT_GROWTH,
                        clocheFn, Optional.of(seed), List.of(), Optional.of(sfi), stacks, Optional.empty(),
                        1200.0, 80, null, null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static void collectSqueezerFermenterJei(
            Level level, String recipeTypeId, ResourceLocation group, List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            try {
                Recipe<?> r = holder.value();
                SizedIngredient in = extractIngredientWithSize(getFieldRaw(r, "input"));
                FluidStack flOut = getField(r, "fluidOutput", FluidStack.class);
                ItemStack itemOut = extractTagOutput(getFieldRaw(r, "itemOutput"));
                if (flOut == null) {
                    flOut = FluidStack.EMPTY;
                }
                if (in == null || (flOut.isEmpty() && itemOut.isEmpty())) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                        fn, Optional.empty(), List.of(in), Optional.empty(),
                        itemOut.isEmpty() ? List.of() : List.of(itemOut),
                        flOut.isEmpty() ? Optional.empty() : Optional.of(flOut.copy()),
                        1200.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Reflection & Utility Helpers ====================

    private record ChanceStack(ItemStack stack, float chance) {
    }

    @Nullable
    private static Object getFieldRaw(Object obj, String fieldName) {
        try {
            Field f = obj.getClass().getField(fieldName);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static <T> T getField(Object obj, String fieldName, Class<T> cls) {
        Object val = getFieldRaw(obj, fieldName);
        return cls.isInstance(val) ? cls.cast(val) : null;
    }

    private static int getIntField(Object obj, String fieldName, int def) {
        Object val = getFieldRaw(obj, fieldName);
        return val instanceof Number n ? n.intValue() : def;
    }

    private static ItemStack extractTagOutput(@Nullable Object tagOutput) {
        if (tagOutput == null) {
            return ItemStack.EMPTY;
        }
        if (tagOutput instanceof ItemStack st) {
            return st.copy();
        }
        try {
            Method m = tagOutput.getClass().getMethod("get");
            Object res = m.invoke(tagOutput);
            return res instanceof ItemStack st && !st.isEmpty() ? st.copy() : ItemStack.EMPTY;
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static List<ItemStack> extractTagOutputList(@Nullable Object tagOutputList) {
        List<ItemStack> out = new ArrayList<>();
        if (tagOutputList == null) {
            return out;
        }
        try {
            Method m = tagOutputList.getClass().getMethod("get");
            Object res = m.invoke(tagOutputList);
            if (res instanceof List<?> list) {
                for (Object elem : list) {
                    if (elem instanceof ItemStack st && !st.isEmpty()) {
                        out.add(st.copy());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static List<ChanceStack> extractChanceStacks(@Nullable Object listObj) {
        List<ChanceStack> out = new ArrayList<>();
        if (!(listObj instanceof List<?> list)) {
            return out;
        }
        for (Object elem : list) {
            if (elem == null) {
                continue;
            }
            try {
                Object tagOut = elem.getClass().getMethod("stack").invoke(elem);
                float chance = ((Number) elem.getClass().getMethod("chance").invoke(elem)).floatValue();
                ItemStack st = extractTagOutput(tagOut);
                if (!st.isEmpty() && chance > 0.0F) {
                    out.add(new ChanceStack(st, chance));
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    @Nullable
    private static SizedIngredient extractIngredientWithSize(@Nullable Object iws) {
        if (iws == null) {
            return null;
        }
        try {
            Ingredient base = (Ingredient) iws.getClass().getMethod("getBaseIngredient").invoke(iws);
            int count = ((Number) iws.getClass().getMethod("getCount").invoke(iws)).intValue();
            if (base == null || base.isEmpty() || count <= 0) {
                return null;
            }
            return new SizedIngredient(base, count);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<SizedIngredient> extractIngredientWithSizeList(@Nullable Object listObj) {
        List<SizedIngredient> out = new ArrayList<>();
        if (!(listObj instanceof List<?> list)) {
            return out;
        }
        for (Object elem : list) {
            SizedIngredient si = extractIngredientWithSize(elem);
            if (si != null) {
                out.add(si);
            }
        }
        return out;
    }

    @Nullable
    private static FluidTank findMatchingTank(FluidTank[] tanks, SizedFluidIngredient req) {
        for (FluidTank ft : tanks) {
            if (ft != null && !ft.isEmpty() && req.test(ft.getFluid())) {
                return ft;
            }
        }
        return null;
    }

    private static List<ItemStack> buildMaxChanceOutputs(ItemStack primary, List<ChanceStack> secs, int batch) {
        List<ItemStack> res = new ArrayList<>();
        if (!primary.isEmpty()) {
            res.addAll(MachineDynamicMatch.scaleOutputs(List.of(primary), batch));
        }
        for (ChanceStack cs : secs) {
            res.addAll(MachineDynamicMatch.scaleOutputs(List.of(cs.stack()), batch));
        }
        return res;
    }

    private static List<ItemStack> rollChanceOutputs(Level level, ItemStack primary, List<ChanceStack> secs, int batch) {
        List<ItemStack> res = new ArrayList<>();
        if (!primary.isEmpty()) {
            res.addAll(MachineDynamicMatch.scaleOutputs(List.of(primary.copy()), batch));
        }
        for (ChanceStack cs : secs) {
            int hits = rollHits(level, cs.chance(), batch);
            if (hits > 0) {
                res.addAll(MachineDynamicMatch.scaleOutputs(List.of(cs.stack().copy()), hits));
            }
        }
        return res;
    }

    private static int rollHits(Level level, float chance, int batch) {
        if (chance >= 1.0F) {
            return batch;
        }
        int hits = 0;
        for (int i = 0; i < batch; i++) {
            if (level.random.nextFloat() < chance) {
                hits++;
            }
        }
        return hits;
    }

    private static boolean matchesWhitelistItems(List<ItemStack> outs) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : outs) {
            if (GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesWhitelistAny(ItemStack primary, List<ChanceStack> secs) {
        List<ItemStack> list = new ArrayList<>();
        if (!primary.isEmpty()) {
            list.add(primary);
        }
        for (ChanceStack cs : secs) {
            list.add(cs.stack());
        }
        return matchesWhitelistItems(list);
    }

    private static boolean matchesWhitelistAnyList(List<ItemStack> guaranteed, List<ChanceStack> secs) {
        List<ItemStack> list = new ArrayList<>(guaranteed);
        for (ChanceStack cs : secs) {
            list.add(cs.stack());
        }
        return matchesWhitelistItems(list);
    }

    private static boolean matchesWhitelistItemOrFluid(List<ItemStack> items, FluidStack fluid) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : items) {
            if (GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        return !fluid.isEmpty() && GlobalRecipeSortCache.matchesWhitelistFluidTarget(fluid, target);
    }
}
