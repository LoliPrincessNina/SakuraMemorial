package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.item.SakuraMachineBlockItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Hidden shapeless crafting recipe: 1x Sakura Machine carrying saved NBT -> 1x fresh clean machine.
 * Extends vanilla {@link CustomRecipe} so JEI ignores it by default (zero JEI pollution).
 */
public class ClearMachineNbtRecipe extends CustomRecipe {

    public ClearMachineNbtRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!found.isEmpty()) {
                return false;
            }
            if (!SakuraMachineBlockItem.hasSavedMachineData(stack)) {
                return false;
            }
            found = stack;
        }
        return !found.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && SakuraMachineBlockItem.hasSavedMachineData(stack)) {
                return new ItemStack(stack.getItem(), 1);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CLEAR_MACHINE_NBT_SERIALIZER.get();
    }
}
