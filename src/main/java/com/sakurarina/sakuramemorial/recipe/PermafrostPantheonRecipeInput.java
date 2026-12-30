package com.sakurarina.sakuramemorial.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Lightweight RecipeInput for matching {@link PermafrostPantheonRecipe}s.
 */
public record PermafrostPantheonRecipeInput(
        List<ItemStack> itemInputs,
        FluidStack fluidInput
) implements RecipeInput {

    @Override
    public ItemStack getItem(int index) {
        return (index >= 0 && index < itemInputs.size()) ? itemInputs.get(index) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return itemInputs.size();
    }

    @Override
    public boolean isEmpty() {
        if (!fluidInput.isEmpty()) {
            return false;
        }
        for (ItemStack s : itemInputs) {
            if (!s.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
