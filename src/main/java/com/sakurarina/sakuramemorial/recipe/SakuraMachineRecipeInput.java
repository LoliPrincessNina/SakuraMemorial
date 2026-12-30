package com.sakurarina.sakuramemorial.recipe;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Input snapshot passed to {@link SakuraMachineRecipe#matches} when evaluating machine crafting.
 * Carries the installed Function Slot item ({@code functionItem}, matched against the recipe's {@code mold} item ID),
 * the optional dedicated catalyst slot item, all input slot stacks, fluid tank contents,
 * Dreamweaver generic AEKey inputs, and Phasor/Bottling/Vacuum chemical tank inputs.
 */
public record SakuraMachineRecipeInput(
        SakuraMachineType machineType,
        ItemStack functionItem,
        ItemStack catalyst,
        List<ItemStack> itemInputs,
        FluidStack fluidInput,
        List<FluidStack> multiFluidInputs,
        List<GenericStack> genericKeyInputs,
        List<ChemicalStackSpec> chemicalInputs
) implements RecipeInput {

    public SakuraMachineRecipeInput(
            SakuraMachineType machineType,
            ItemStack functionItem,
            ItemStack catalyst,
            List<ItemStack> itemInputs,
            FluidStack fluidInput
    ) {
        this(machineType, functionItem, catalyst, itemInputs, fluidInput, List.of(), List.of(), List.of());
    }

    public SakuraMachineRecipeInput(
            SakuraMachineType machineType,
            ItemStack functionItem,
            ItemStack catalyst,
            List<ItemStack> itemInputs,
            FluidStack fluidInput,
            List<FluidStack> multiFluidInputs
    ) {
        this(machineType, functionItem, catalyst, itemInputs, fluidInput, multiFluidInputs, List.of(), List.of());
    }

    public long getGenericKeyAmount(appeng.api.stacks.AEKey key) {
        if (key == null || genericKeyInputs == null || genericKeyInputs.isEmpty()) {
            return 0L;
        }
        long total = 0L;
        for (GenericStack gs : genericKeyInputs) {
            if (gs != null && gs.amount() > 0L && key.equals(gs.what())) {
                total += gs.amount();
            }
        }
        return total;
    }

    public long getChemicalAmount(net.minecraft.resources.ResourceLocation chemicalId) {
        if (chemicalId == null || chemicalInputs == null || chemicalInputs.isEmpty()) {
            return 0L;
        }
        long total = 0L;
        for (ChemicalStackSpec spec : chemicalInputs) {
            if (spec != null && !spec.isEmpty() && chemicalId.equals(spec.chemicalId())) {
                total += spec.amount();
            }
        }
        return total;
    }

    @Override
    public ItemStack getItem(int index) {
        if (index < 0 || index >= itemInputs.size()) {
            return ItemStack.EMPTY;
        }
        return itemInputs.get(index);
    }

    @Override
    public int size() {
        return itemInputs.size();
    }

    @Override
    public boolean isEmpty() {
        if (!functionItem.isEmpty() || !catalyst.isEmpty() || !fluidInput.isEmpty()) {
            return false;
        }
        if (multiFluidInputs != null && !multiFluidInputs.isEmpty()) {
            return false;
        }
        if (genericKeyInputs != null && !genericKeyInputs.isEmpty()) {
            return false;
        }
        if (chemicalInputs != null && !chemicalInputs.isEmpty()) {
            return false;
        }
        for (ItemStack stack : itemInputs) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
