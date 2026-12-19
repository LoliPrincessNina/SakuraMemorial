package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for EnderIO recipes:
 * - enderio:sag_milling (Sakura Disintegrator + EnderIO Crushing Module)
 * - enderio:alloy_smelting (Sakura Polymerizer + Alloying Module 2x / 3x)
 */
public final class EnderIoRecipeCompat {

    private static final ResourceLocation SAG_MILL_TYPE_ID = ResourceLocation.parse("enderio:sag_milling");
    private static final ResourceLocation ALLOY_SMELTER_TYPE_ID = ResourceLocation.parse("enderio:alloy_smelting");

    private EnderIoRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchSagMill(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        // 強化 SAG Mill 副產物與機率處理（先以全部可能輸出檢查空間，執行時逐批擲骰副產物機率）
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SAG_MILL_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "input", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                if (input == null || input.isEmpty()) {
                    continue;
                }
                List<ChanceOutput> chanceOutputs = extractSagChanceOutputs(recipe, level);
                if (chanceOutputs.isEmpty()) {
                    continue;
                }
                List<ItemStack> maxPossibleOutputs = chanceOutputs.stream().map(c -> c.stack().copy()).toList();
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledMax = MachineDynamicMatch.scaleOutputs(maxPossibleOutputs, b);
                    if (sink.canFit(scaledMax, Optional.empty())) {
                        final int finalBatch = b;
                        double energy = extractEnergy(recipe, 1200.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                60,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> rolled = rollChanceOutputs(chanceOutputs, finalBatch, level);
                                    sink.deliver(rolled, Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private record ChanceOutput(ItemStack stack, float chance) {
    }

    private static List<ChanceOutput> extractSagChanceOutputs(Recipe<?> recipe, Level level) {
        List<ChanceOutput> list = new ArrayList<>();
        Object rawOutputs = invokeRaw(recipe, "outputs");
        if (rawOutputs instanceof List<?> entries) {
            for (Object entry : entries) {
                Object present = invokeRaw(entry, "isPresent");
                if (Boolean.FALSE.equals(present)) {
                    continue;
                }
                // EnderIO 8.x SagMillingRecipe$OutputItem#getItemStack() resolves Either<ItemStack, SizedTagOutput>
                Object itemObj = invokeRaw(entry, "getItemStack");
                if (!(itemObj instanceof ItemStack)) {
                    Object rawOut = invokeRaw(entry, "output");
                    if (rawOut instanceof ItemStack st) {
                        itemObj = st;
                    }
                }
                if (itemObj instanceof ItemStack stack && !stack.isEmpty()) {
                    Object chanceObj = invokeRaw(entry, "chance");
                    float chance = chanceObj instanceof Number n ? n.floatValue() : 1.0F;
                    list.add(new ChanceOutput(stack.copy(), Math.max(0.0F, Math.min(1.0F, chance))));
                }
            }
        }
        if (list.isEmpty()) {
            ItemStack fallback = recipe.getResultItem(level.registryAccess()).copy();
            if (!fallback.isEmpty()) {
                list.add(new ChanceOutput(fallback, 1.0F));
            }
        }
        return list;
    }

    private static List<ItemStack> rollChanceOutputs(List<ChanceOutput> chanceOutputs, int batch, Level level) {
        List<ItemStack> rolled = new ArrayList<>();
        for (ChanceOutput co : chanceOutputs) {
            int totalCount = 0;
            if (co.chance() >= 0.999F) {
                totalCount = co.stack().getCount() * batch;
            } else {
                for (int i = 0; i < batch; i++) {
                    if (level.random.nextFloat() < co.chance()) {
                        totalCount += co.stack().getCount();
                    }
                }
            }
            if (totalCount > 0) {
                rolled.add(co.stack().copyWithCount(totalCount));
            }
        }
        return rolled;
    }

    public static Optional<MachineDynamicMatch> matchAlloySmelter(
            Level level,
            int expectedInputCount,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ALLOY_SMELTER_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ingredients = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();

                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list && !list.isEmpty()) {
                    for (Object entry : list) {
                        if (entry instanceof SizedIngredient sized) {
                            ingredients.add(sized.ingredient());
                            counts.add(sized.count());
                        } else if (entry instanceof Ingredient ing) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                } else {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                }

                if (ingredients.size() != expectedInputCount) {
                    continue;
                }

                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        result = st.copy();
                    }
                }
                if (result.isEmpty()) {
                    continue;
                }

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 2000.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                80,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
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
     * Ender IO single-item Alloy Smelter recipes (inputs.size() == 1) for Sakura Calciner:
     * processes all 16 input slots independently and simultaneously in one cycle.
     */
    public static Optional<MachineDynamicMatch> matchSingleItemSmeltingSimultaneous(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        record SingleRecipeEntry(Ingredient ingredient, int reqCount, ItemStack output, double energy) {}
        List<SingleRecipeEntry> singleRecipes = new ArrayList<>();
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ALLOY_SMELTER_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ingredients = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list && !list.isEmpty()) {
                    for (Object entry : list) {
                        if (entry instanceof SizedIngredient sized) {
                            ingredients.add(sized.ingredient());
                            counts.add(sized.count());
                        } else if (entry instanceof Ingredient ing && !ing.isEmpty()) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                } else {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                }
                if (ingredients.size() != 1) {
                    continue;
                }
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        result = st.copy();
                    }
                }
                if (result.isEmpty()) {
                    continue;
                }
                singleRecipes.add(new SingleRecipeEntry(
                        ingredients.getFirst(),
                        Math.max(1, counts.getFirst()),
                        result,
                        extractEnergy(recipe, 2000.0)
                ));
            } catch (Throwable ignored) {
            }
        }
        if (singleRecipes.isEmpty()) {
            return Optional.empty();
        }

        record SlotPlan(int slot, int consumeCount, ItemStack singleOut, int batch) {}
        List<SlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (SingleRecipeEntry entry : singleRecipes) {
                if (!entry.ingredient().test(stack) || stack.getCount() < entry.reqCount()) {
                    continue;
                }
                int maxBatch = Math.min(maxParallel, stack.getCount() / entry.reqCount());
                int fitBatch = 0;
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> slotOuts = MachineDynamicMatch.scaleOutputs(List.of(entry.output()), b);
                    List<ItemStack> candidateAll = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                    candidateAll.addAll(accumulatedOutputs);
                    candidateAll.addAll(slotOuts);
                    if (sink.canFit(candidateAll, Optional.empty())) {
                        fitBatch = b;
                        accumulatedOutputs.addAll(slotOuts);
                        break;
                    }
                }
                if (fitBatch > 0) {
                    plans.add(new SlotPlan(slot, entry.reqCount() * fitBatch, entry.output().copy(), fitBatch));
                    totalBaseEnergy += entry.energy() * fitBatch;
                    break;
                }
            }
        }

        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<SlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new MachineDynamicMatch(
                totalBaseEnergy,
                80,
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (SlotPlan plan : finalPlans) {
                        inputItems.extractItem(plan.slot(), plan.consumeCount(), false);
                        allDeliver.addAll(MachineDynamicMatch.scaleOutputs(List.of(plan.singleOut().copy()), plan.batch()));
                    }
                    sink.deliver(allDeliver, Optional.empty());
                }
        ));
    }

    private static final ResourceLocation SLICING_TYPE_ID = ResourceLocation.parse("enderio:slicing");
    private static final ResourceLocation SOUL_BINDING_TYPE_ID = ResourceLocation.parse("enderio:soul_binding");

    /**
     * Ender IO Slice'N'Splice (enderio:slicing): matches core ingredients WITHOUT requiring
     * Axe or Shears tools (and zero tool durability cost).
     */
    public static Optional<MachineDynamicMatch> matchSlicing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SLICING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ingredients = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();

                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                }
                if (ingredients.isEmpty()) {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            ingredients.add(ing);
                            counts.add(1);
                        }
                    }
                }
                if (ingredients.isEmpty()) {
                    continue;
                }

                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        result = st.copy();
                    }
                }
                if (result.isEmpty()) {
                    continue;
                }

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 10000.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy, 80, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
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
     * Ender IO Soul Binder (enderio:soul_binding): matches item input + filled soul vial
     * (returning an empty soul vial) and consumes required experience levels as either
     * {@code #c:experience} liquid experience (20 mB / XP) or {@link SakuraMemorialKey#CHRONO_ECHO} (1 / XP).
     */
    public static Optional<MachineDynamicMatch> matchSoulBinding(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        net.minecraft.world.item.Item filledVial = BuiltInRegistries.ITEM.get(ResourceLocation.parse("enderio:filled_soul_vial"));
        net.minecraft.world.item.Item emptyVial = BuiltInRegistries.ITEM.get(ResourceLocation.parse("enderio:empty_soul_vial"));
        int vialSlot = -1;
        if (filledVial != net.minecraft.world.item.Items.AIR) {
            for (int s = 0; s < inputItems.getSlots(); s++) {
                if (inputItems.getStackInSlot(s).is(filledVial)) {
                    vialSlot = s;
                    break;
                }
            }
        }

        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SOUL_BINDING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "input", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                if (input == null || input.isEmpty()) {
                    continue;
                }
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (result.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        result = st.copy();
                    }
                }
                if (result.isEmpty()) {
                    continue;
                }

                // Require a filled soul vial in input slots (returns empty soul vial alongside output)
                if (vialSlot < 0) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int xpLevels = extractExperienceLevels(recipe);
                long xpPoints = ExperienceCostHelper.totalXpForLevels(xpLevels);
                ExperienceCostHelper.XpConsumptionPlan xpPlan =
                        ExperienceCostHelper.planConsumption(xpPoints, fluidIn1, fluidIn2, keyIn, maxParallel);
                if (xpPlan == null) {
                    continue;
                }
                int maxByVial = inputItems.getStackInSlot(vialSlot).getCount();
                int maxBatch = Math.min(
                        Math.min(maxByVial, xpPlan.maxBatch()),
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel)
                );
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = new ArrayList<>();
                    outs.addAll(MachineDynamicMatch.scaleOutputs(List.of(result), b));
                    if (emptyVial != net.minecraft.world.item.Items.AIR) {
                        outs.addAll(MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(emptyVial, 1)), b));
                    }
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final int targetVialSlot = vialSlot;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 6400.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy, 80, finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    inputItems.extractItem(targetVialSlot, finalBatch, false);
                                    xpPlan.consume().accept(finalBatch);
                                    List<ItemStack> delivered = new ArrayList<>();
                                    delivered.addAll(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch));
                                    if (emptyVial != net.minecraft.world.item.Items.AIR) {
                                        delivered.addAll(MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(emptyVial, 1)), finalBatch));
                                    }
                                    sink.deliver(delivered, Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private static int extractExperienceLevels(Recipe<?> recipe) {
        Object xpObj = invokeRaw(recipe, "experience");
        if (xpObj instanceof Number n) {
            return Math.max(0, n.intValue());
        }
        return 0;
    }

    private static double extractEnergy(Recipe<?> recipe, double fallback) {
        Object val = invokeRaw(recipe, "energy");
        if (val == null) {
            val = invokeRaw(recipe, "getBaseEnergyCost");
        }
        if (val instanceof Number n && n.doubleValue() > 0) {
            return Math.max(200.0, n.doubleValue() / 2.0);
        }
        return fallback;
    }

    private static <T> T invokeMethod(Object target, String name, Class<T> type) {
        Object res = invokeRaw(target, name);
        return type.isInstance(res) ? type.cast(res) : null;
    }

    private static Object invokeRaw(Object target, String name) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void extractSagOutputsForJei(Recipe<?> recipe, Level level, List<ItemStack> outItems, List<Float> outChances) {
        Object rawOutputs = invokeRaw(recipe, "outputs");
        if (rawOutputs instanceof List<?> entries) {
            for (Object entry : entries) {
                Object present = invokeRaw(entry, "isPresent");
                if (Boolean.FALSE.equals(present)) {
                    continue;
                }
                // EnderIO 8.x SagMillingRecipe$OutputItem#getItemStack() resolves Either<ItemStack, SizedTagOutput>;
                // calling output() first returns the raw Either object rather than an ItemStack.
                Object itemObj = invokeRaw(entry, "getItemStack");
                if (!(itemObj instanceof ItemStack)) {
                    Object rawOut = invokeRaw(entry, "output");
                    if (rawOut instanceof ItemStack st) {
                        itemObj = st;
                    }
                }
                if (itemObj instanceof ItemStack stack && !stack.isEmpty()) {
                    Object chanceObj = invokeRaw(entry, "chance");
                    float chance = chanceObj instanceof Number n ? n.floatValue() : 1.0F;
                    if (chance > 0.0F) {
                        outItems.add(stack.copy());
                        outChances.add(chance);
                    }
                }
            }
        }
        if (outItems.isEmpty()) {
            ItemStack fallback = recipe.getResultItem(level.registryAccess()).copy();
            if (!fallback.isEmpty()) {
                outItems.add(fallback);
                outChances.add(1.0F);
            }
        }
    }

    public static List<SakuraJeiRecipe> collectSagMillJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ENDERIO_CRUSHING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SAG_MILL_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "input", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                if (input == null || input.isEmpty()) {
                    continue;
                }
                List<ItemStack> outputs = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                extractSagOutputsForJei(recipe, level, outputs, chances);
                if (outputs.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR,
                        SakuraMachineMode.CRUSHING,
                        module,
                        Optional.empty(),
                        List.of(new SizedIngredient(input, 1)),
                        Optional.empty(),
                        outputs,
                        Optional.empty(),
                        extractEnergy(recipe, 1200.0),
                        60,
                        null,
                        null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectSlicingAndSoulBindingJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient sliceMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ENDERIO_SLICING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SLICING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> inputs = new ArrayList<>();
                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                }
                if (inputs.isEmpty()) {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        out = st.copy();
                    }
                }
                if (inputs.isEmpty() || out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        sliceMod,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 10000.0),
                        80,
                        null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        Ingredient soulMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ENDERIO_SOUL_BINDING);
        net.minecraft.world.item.Item filledVial = BuiltInRegistries.ITEM.get(ResourceLocation.parse("enderio:filled_soul_vial"));
        net.minecraft.world.item.Item emptyVial = BuiltInRegistries.ITEM.get(ResourceLocation.parse("enderio:empty_soul_vial"));
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, SOUL_BINDING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "input", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        out = st.copy();
                    }
                }
                if (input == null || input.isEmpty() || out.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> inputs = new ArrayList<>();
                inputs.add(new SizedIngredient(input, 1));
                if (filledVial != net.minecraft.world.item.Items.AIR) {
                    inputs.add(SizedIngredient.of(filledVial, 1));
                }
                List<ItemStack> outs = new ArrayList<>();
                outs.add(out);
                if (emptyVial != net.minecraft.world.item.Items.AIR) {
                    outs.add(new ItemStack(emptyVial, 1));
                }
                int xpLevels = extractExperienceLevels(recipe);
                long xpPoints = ExperienceCostHelper.totalXpForLevels(xpLevels);
                Optional<SizedFluidIngredient> xpFluid = ExperienceCostHelper.createXpFluidIngredient(xpPoints);
                SakuraJeiRecipe jeiRecipe = new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        soulMod,
                        Optional.empty(),
                        inputs,
                        xpFluid,
                        outs,
                        Optional.empty(),
                        extractEnergy(recipe, 6400.0),
                        80,
                        null, null
                ).withRecipeId(holder.id());
                if (xpFluid.isEmpty() && xpPoints > 0L) {
                    jeiRecipe = jeiRecipe.withGenericKeyInputs(List.of(
                            new GenericStack(SakuraMemorialKey.CHRONO_ECHO, xpPoints)
                    ));
                }
                results.add(jeiRecipe);
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectAlloySmelterJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient mod2x = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ALLOYING_2X);
        Ingredient mod3x = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ALLOYING_3X);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ALLOY_SMELTER_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> inputs = new ArrayList<>();
                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list && !list.isEmpty()) {
                    for (Object entry : list) {
                        if (entry instanceof SizedIngredient sized) {
                            inputs.add(sized);
                        } else if (entry instanceof Ingredient ing && !ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                } else {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                }
                if (inputs.size() != 2 && inputs.size() != 3) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        out = st.copy();
                    }
                }
                if (out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER,
                        SakuraMachineMode.POLYMERIZE,
                        inputs.size() == 2 ? mod2x : mod3x,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 2000.0),
                        80,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectSingleItemSmeltingJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ENDERIO_SMELTING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, ALLOY_SMELTER_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> inputs = new ArrayList<>();
                Object rawInputs = invokeRaw(recipe, "inputs");
                if (rawInputs instanceof List<?> list && !list.isEmpty()) {
                    for (Object entry : list) {
                        if (entry instanceof SizedIngredient sized) {
                            inputs.add(sized);
                        } else if (entry instanceof Ingredient ing && !ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                } else {
                    for (Ingredient ing : recipe.getIngredients()) {
                        if (!ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, 1));
                        }
                    }
                }
                if (inputs.size() != 1) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (out.isEmpty()) {
                    Object rawOut = invokeRaw(recipe, "output");
                    if (rawOut instanceof ItemStack st) {
                        out = st.copy();
                    }
                }
                if (out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_CALCINER,
                        SakuraMachineMode.SMELTING,
                        module,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 2000.0),
                        80,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }
}
