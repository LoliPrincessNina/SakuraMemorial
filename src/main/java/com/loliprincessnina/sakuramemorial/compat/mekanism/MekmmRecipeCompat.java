package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.jerry.mekmm.api.recipes.RecyclerRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * Isolated Mekanism: MoreMachine ({@code mekmm}) recipe adapter.
 * Adapts {@code mekanism:pressing} (3-input Pressor recipes) for Sakura Polymerizer's Alloying Module 3X.
 * MUST ONLY be called when {@code ModList.get().isLoaded("mekmm")} is true.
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
            if (raw.getType() != rt || !(raw instanceof TripleItemToItemRecipe recipe)) {
                continue;
            }
            Optional<MachineDynamicMatch> matched = matchTriple(recipe, inputItems, maxParallel, sink);
            if (matched.isPresent()) {
                return matched;
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchTriple(
            TripleItemToItemRecipe recipe,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ItemStackIngredient ing1 = recipe.getFirstInput();
        ItemStackIngredient ing2 = recipe.getSecondInput();
        ItemStackIngredient ing3 = recipe.getThirdInput();
        int slots = inputItems.getSlots();

        for (int s1 = 0; s1 < slots; s1++) {
            ItemStack st1 = inputItems.getStackInSlot(s1);
            if (st1.isEmpty() || !ing1.test(st1)) {
                continue;
            }
            ItemStack req1 = ing1.getMatchingInstance(st1);
            if (req1.isEmpty()) {
                continue;
            }
            for (int s2 = 0; s2 < slots; s2++) {
                ItemStack st2 = inputItems.getStackInSlot(s2);
                if (st2.isEmpty() || !ing2.test(st2)) {
                    continue;
                }
                ItemStack req2 = ing2.getMatchingInstance(st2);
                if (req2.isEmpty()) {
                    continue;
                }
                for (int s3 = 0; s3 < slots; s3++) {
                    ItemStack st3 = inputItems.getStackInSlot(s3);
                    if (st3.isEmpty() || !ing3.test(st3)) {
                        continue;
                    }
                    ItemStack req3 = ing3.getMatchingInstance(st3);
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

                    ItemStack singleOut = recipe.getOutput(req1, req2, req3);
                    if (singleOut.isEmpty()) {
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
     * Adapts {@code mekanism:recycling} ({@link RecyclerRecipe}, from {@code mekmm}) for Sakura Disintegrator,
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
                if (raw.getType() != rt || !(raw instanceof RecyclerRecipe recipe) || !recipe.test(st)) {
                    continue;
                }
                ItemStack reqItem = recipe.getInput().getMatchingInstance(st);
                if (reqItem.isEmpty()) {
                    continue;
                }
                RecyclerRecipe.ChanceOutput chanceOut = recipe.getOutput(reqItem);
                ItemStack maxOut = chanceOut.getMaxChanceOutput();
                double chance = recipe.getOutputChance();
                if (maxOut.isEmpty() || chance <= 0.0) {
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
            }
        }
        return Optional.empty();
    }
}
