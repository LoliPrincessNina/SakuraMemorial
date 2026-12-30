package com.sakurarina.sakuramemorial.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;
import java.util.function.IntPredicate;

/**
 * Result of a dynamically adapted recipe lookup (vanilla packing/unpacking, AE2, Mekanism,
 * EnderIO, Powah, Actually Additions, Data Energistics).
 */
public record MachineDynamicMatch(
        double baseEnergy,
        int baseDuration,
        int batchCount,
        Runnable completeAction
) {
    /**
     * Callback interface passed from SakuraMachineBlockEntity into compat helpers so compat
     * classes stay decoupled from BlockEntity internals.
     */
    public interface OutputSink {
        boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid);

        void deliver(List<ItemStack> items, Optional<FluidStack> fluid);
    }

    /**
     * Helper to greedily match a list of ingredients across arbitrary slots in an ItemStackHandler.
     * Returns per-slot consume counts, or null if not all ingredients can be satisfied.
     */
    public static int[] matchIngredients(ItemStackHandler handler, List<net.minecraft.world.item.crafting.Ingredient> ingredients, List<Integer> counts) {
        int slots = handler.getSlots();
        int[] remaining = new int[slots];
        for (int i = 0; i < slots; i++) {
            ItemStack st = handler.getStackInSlot(i);
            remaining[i] = com.sakurarina.sakuramemorial.item.ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[slots];
        for (int idx = 0; idx < ingredients.size(); idx++) {
            var ing = ingredients.get(idx);
            int needed = counts.get(idx);
            if (ing.isEmpty() || needed <= 0) {
                continue;
            }
            for (int s = 0; s < slots && needed > 0; s++) {
                ItemStack stack = handler.getStackInSlot(s);
                if (remaining[s] > 0 && !stack.isEmpty() && ing.test(stack)) {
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

    public static int computeMaxBatch(ItemStackHandler handler, int[] singleConsume, int maxParallel) {
        int maxBatch = maxParallel;
        for (int i = 0; i < singleConsume.length; i++) {
            if (singleConsume[i] > 0) {
                int avail = handler.getStackInSlot(i).getCount();
                maxBatch = Math.min(maxBatch, avail / singleConsume[i]);
            }
        }
        return maxBatch;
    }

    public static void extractAll(ItemStackHandler handler, int[] singleConsume, int batch) {
        for (int i = 0; i < singleConsume.length; i++) {
            if (singleConsume[i] > 0) {
                handler.extractItem(i, singleConsume[i] * batch, false);
            }
        }
    }

    /**
     * Checks whether {@code handler} contains enough items across all slots (pooling identical/matching
     * stacks across multiple slots) to satisfy {@code batch} crafts of {@code ingredients}/{@code counts}.
     */
    public static int[] matchIngredientsForBatch(
            ItemStackHandler handler, List<Ingredient> ingredients, List<Integer> counts, int batch
    ) {
        if (batch <= 0) {
            return null;
        }
        int slots = handler.getSlots();
        int[] remaining = new int[slots];
        for (int i = 0; i < slots; i++) {
            ItemStack st = handler.getStackInSlot(i);
            remaining[i] = com.sakurarina.sakuramemorial.item.ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[slots];
        for (int idx = 0; idx < ingredients.size(); idx++) {
            var ing = ingredients.get(idx);
            int singleNeed = counts.get(idx);
            if (ing.isEmpty() || singleNeed <= 0) {
                continue;
            }
            long needed = (long) singleNeed * batch;
            for (int s = 0; s < slots && needed > 0L; s++) {
                ItemStack stack = handler.getStackInSlot(s);
                if (remaining[s] > 0 && !stack.isEmpty() && ing.test(stack)) {
                    int take = (int) Math.min(needed, remaining[s]);
                    remaining[s] -= take;
                    consumed[s] += take;
                    needed -= take;
                }
            }
            if (needed > 0L) {
                return null;
            }
        }
        return consumed;
    }

    /**
     * Computes the maximum batch count {@code <= maxParallel} by pooling matching items across all input slots.
     * Solves parallel clamping when unstackable items or multi-slot splits span multiple slots.
     */
    public static int computePooledMaxBatch(
            ItemStackHandler handler, List<Ingredient> ingredients, List<Integer> counts, int maxParallel
    ) {
        if (maxParallel <= 0) {
            return 0;
        }
        int slots = handler.getSlots();
        int hi = maxParallel;
        for (int idx = 0; idx < ingredients.size(); idx++) {
            var ing = ingredients.get(idx);
            int reqCount = counts.get(idx);
            if (ing.isEmpty() || reqCount <= 0) {
                continue;
            }
            long totalAvail = 0L;
            for (int s = 0; s < slots; s++) {
                ItemStack st = handler.getStackInSlot(s);
                if (!st.isEmpty()
                        && !com.sakurarina.sakuramemorial.item.ModItems.isPlaceholder(st)
                        && ing.test(st)) {
                    totalAvail += st.getCount();
                }
            }
            long possible = totalAvail / reqCount;
            if (possible <= 0L) {
                return 0;
            }
            hi = (int) Math.min(hi, possible);
        }
        if (hi <= 0) {
            return 0;
        }
        if (matchIngredientsForBatch(handler, ingredients, counts, hi) != null) {
            return hi;
        }
        if (matchIngredientsForBatch(handler, ingredients, counts, 1) == null) {
            return 0;
        }
        int lo = 1;
        int high = hi - 1;
        while (lo < high) {
            int mid = lo + ((high - lo + 1) >>> 1);
            if (matchIngredientsForBatch(handler, ingredients, counts, mid) != null) {
                lo = mid;
            } else {
                high = mid - 1;
            }
        }
        return lo;
    }

    /**
     * Extracts {@code batch} crafts worth of ingredients across all matching input slots.
     */
    public static void extractPooled(
            ItemStackHandler handler, List<Ingredient> ingredients, List<Integer> counts, int batch
    ) {
        int[] consumed = matchIngredientsForBatch(handler, ingredients, counts, batch);
        if (consumed == null) {
            return;
        }
        for (int i = 0; i < consumed.length; i++) {
            if (consumed[i] > 0) {
                handler.extractItem(i, consumed[i], false);
            }
        }
    }

    /**
     * Finds the largest batch in {@code [1, maxBatch]} for which {@code canFit.test(batch)} returns true,
     * using an O(1) fast path at {@code maxBatch} and O(log N) binary search otherwise.
     */
    public static int findMaxFittingBatch(int maxBatch, IntPredicate canFit) {
        if (maxBatch <= 0) {
            return 0;
        }
        if (canFit.test(maxBatch)) {
            return maxBatch;
        }
        if (maxBatch == 1 || !canFit.test(1)) {
            return 0;
        }
        int lo = 1;
        int hi = maxBatch - 1;
        while (lo < hi) {
            int mid = lo + ((hi - lo + 1) >>> 1);
            if (canFit.test(mid)) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        return lo;
    }

    public static List<ItemStack> scaleOutputs(List<ItemStack> baseOutputs, int batch) {
        if (batch <= 1) {
            return baseOutputs;
        }
        return baseOutputs.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> s.copyWithCount((int) Math.min(Integer.MAX_VALUE, (long) s.getCount() * batch)))
                .toList();
    }
}
