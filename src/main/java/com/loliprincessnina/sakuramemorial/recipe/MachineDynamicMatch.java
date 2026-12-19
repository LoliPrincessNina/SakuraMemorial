package com.loliprincessnina.sakuramemorial.recipe;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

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
            remaining[i] = com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(st) ? 0 : st.getCount();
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

    public static List<ItemStack> scaleOutputs(List<ItemStack> baseOutputs, int batch) {
        if (batch <= 1) {
            return baseOutputs;
        }
        return baseOutputs.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> s.copyWithCount(s.getCount() * batch))
                .toList();
    }
}
