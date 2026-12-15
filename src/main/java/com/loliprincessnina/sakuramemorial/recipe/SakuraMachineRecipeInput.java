package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Input snapshot passed to {@link SakuraMachineRecipe#matches} when evaluating machine crafting.
 */
public record SakuraMachineRecipeInput(
        SakuraMachineType machineType,
        SakuraMachineMode mode,
        ItemStack catalyst,
        List<ItemStack> itemInputs,
        FluidStack fluidInput
) implements RecipeInput {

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
        if (!catalyst.isEmpty() || !fluidInput.isEmpty()) {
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
