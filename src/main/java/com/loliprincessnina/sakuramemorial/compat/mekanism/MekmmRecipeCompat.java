package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/**
 * Reflection-isolated Mekanism: MoreMachine ({@code mekmm}) recipe adapter.
 * Adapts {@code mekanism:pressing} (3-input Pressor recipes) for Sakura Polymerizer's Alloying Module 3X,
 * and {@code mekanism:recycling} (Recycler recipes) for Sakura Disintegrator's Recycler Module.
 * Requires zero compile-time dependency on {@code mekmm} or {@code mekanism}.
 */
public final class MekmmRecipeCompat {

    private static final ResourceLocation PRESSING_TYPE_ID = ResourceLocation.parse("mekanism:pressing");
    private static final ResourceLocation RECYCLING_TYPE_ID = ResourceLocation.parse("mekanism:recycling");

    private MekmmRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchPressing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        RecipeType<?> rt = BuiltInRegistries.RECIPE_TYPE.get(PRESSING_TYPE_ID);
        if (rt == null) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            Recipe<?> raw = holder.value();
            if (raw.getType() != rt) {
                continue;
            }
            try {
                Optional<MachineDynamicMatch> matched = matchTriple(raw, inputItems, maxParallel, sink);
                if (matched.isPresent()) {
                    return matched;
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchTriple(
            Recipe<?> recipe,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) throws Exception {
        Object ing1 = recipe.getClass().getMethod("getFirstInput").invoke(recipe);
        Object ing2 = recipe.getClass().getMethod("getSecondInput").invoke(recipe);
        Object ing3 = recipe.getClass().getMethod("getThirdInput").invoke(recipe);
        if (ing1 == null || ing2 == null || ing3 == null) {
            return Optional.empty();
        }
        Method getOutputMethod = recipe.getClass().getMethod("getOutput", ItemStack.class, ItemStack.class, ItemStack.class);
        int slots = inputItems.getSlots();

        for (int s1 = 0; s1 < slots; s1++) {
            ItemStack st1 = inputItems.getStackInSlot(s1);
            if (st1.isEmpty() || !testItemIngredient(ing1, st1)) {
                continue;
            }
            ItemStack req1 = getMatchingItemInstance(ing1, st1);
            if (req1.isEmpty()) {
                continue;
            }
            for (int s2 = 0; s2 < slots; s2++) {
                ItemStack st2 = inputItems.getStackInSlot(s2);
                if (st2.isEmpty() || !testItemIngredient(ing2, st2)) {
                    continue;
                }
                ItemStack req2 = getMatchingItemInstance(ing2, st2);
                if (req2.isEmpty()) {
                    continue;
                }
                for (int s3 = 0; s3 < slots; s3++) {
                    ItemStack st3 = inputItems.getStackInSlot(s3);
                    if (st3.isEmpty() || !testItemIngredient(ing3, st3)) {
                        continue;
                    }
                    ItemStack req3 = getMatchingItemInstance(ing3, st3);
                    if (req3.isEmpty()) {
                        continue;
                    }

                    int[] consumed = new int[slots];
                    consumed[s1] += Math.max(1, req1.getCount());
                    consumed[s2] += Math.max(1, req2.getCount());
                    consumed[s3] += Math.max(1, req3.getCount());

                    boolean enough = true;
                    for (int i = 0; i < slots; i++) {
                        if (consumed[i] > inputItems.getStackInSlot(i).getCount()) {
                            enough = false;
                            break;
                        }
                    }
                    if (!enough) {
                        continue;
                    }

                    Object outObj = getOutputMethod.invoke(recipe, req1, req2, req3);
                    if (!(outObj instanceof ItemStack singleOut) || singleOut.isEmpty()) {
                        continue;
                    }
                    int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int finalBatch = b;
                            final ItemStack outCopy = singleOut.copy();
                            return Optional.of(new MachineDynamicMatch(
                                    1600.0,
                                    80,
                                    finalBatch,
                                    () -> {
                                        MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                    }
                            ));
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Adapts {@code mekanism:recycling} (from {@code mekmm}) for Sakura Disintegrator,
     * rolling exact output probability independently for each parallel batch operation.
     */
    public static Optional<MachineDynamicMatch> matchRecycling(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        RecipeType<?> rt = BuiltInRegistries.RECIPE_TYPE.get(RECYCLING_TYPE_ID);
        if (rt == null) {
            return Optional.empty();
        }
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack st = inputItems.getStackInSlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                Recipe<?> raw = holder.value();
                if (raw.getType() != rt) {
                    continue;
                }
                try {
                    if (!Boolean.TRUE.equals(raw.getClass().getMethod("test", ItemStack.class).invoke(raw, st))) {
                        continue;
                    }
                    Object inputIng = raw.getClass().getMethod("getInput").invoke(raw);
                    ItemStack reqItem = getMatchingItemInstance(inputIng, st);
                    if (reqItem.isEmpty()) {
                        continue;
                    }
                    Object chanceOut = raw.getClass().getMethod("getOutput", ItemStack.class).invoke(raw, reqItem);
                    if (chanceOut == null) {
                        continue;
                    }
                    Object maxOutObj = chanceOut.getClass().getMethod("getMaxChanceOutput").invoke(chanceOut);
                    Object chanceObj = raw.getClass().getMethod("getOutputChance").invoke(raw);
                    if (!(maxOutObj instanceof ItemStack maxOut) || maxOut.isEmpty()
                            || !(chanceObj instanceof Number numChance)) {
                        continue;
                    }
                    double chance = numChance.doubleValue();
                    if (chance <= 0.0) {
                        continue;
                    }
                    int reqCount = Math.max(1, reqItem.getCount());
                    int maxBatch = Math.min(maxParallel, st.getCount() / reqCount);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> maxPossible = MachineDynamicMatch.scaleOutputs(List.of(maxOut), b);
                        if (sink.canFit(maxPossible, Optional.empty())) {
                            final int targetSlot = slot;
                            final int finalBatch = b;
                            final int consumeCount = reqCount * finalBatch;
                            final ItemStack outCopy = maxOut.copy();
                            return Optional.of(new MachineDynamicMatch(1000.0, 60, finalBatch, () -> {
                                inputItems.extractItem(targetSlot, consumeCount, false);
                                int hits = 0;
                                if (chance >= 1.0) {
                                    hits = finalBatch;
                                } else {
                                    for (int i = 0; i < finalBatch; i++) {
                                        if (level.random.nextDouble() < chance) {
                                            hits++;
                                        }
                                    }
                                }
                                if (hits > 0) {
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), hits), Optional.empty());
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

    private static boolean testItemIngredient(Object ing, ItemStack stack) throws Exception {
        Method testMethod = ing.getClass().getMethod("test", ItemStack.class);
        return Boolean.TRUE.equals(testMethod.invoke(ing, stack));
    }

    private static ItemStack getMatchingItemInstance(Object ing, ItemStack stack) throws Exception {
        if (ing == null) {
            return ItemStack.EMPTY;
        }
        Method matchMethod = ing.getClass().getMethod("getMatchingInstance", ItemStack.class);
        Object res = matchMethod.invoke(ing, stack);
        return res instanceof ItemStack s ? s : ItemStack.EMPTY;
    }
}
