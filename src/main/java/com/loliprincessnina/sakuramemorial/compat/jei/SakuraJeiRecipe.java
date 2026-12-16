package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Unified JEI display model for Sakura Memorial's custom machine categories.
 * Displays the required Function Slot item (resolved directly from {@link SakuraMachineRecipe#mold()}),
 * plus optional catalyst, item/fluid inputs & outputs, and optional chemical stacks.
 */
public record SakuraJeiRecipe(
        SakuraMachineType machine,
        @Nullable SakuraMachineMode mode,
        Ingredient functionItem,
        Optional<Ingredient> catalyst,
        List<SizedIngredient> itemInputs,
        Optional<SizedFluidIngredient> fluidInput,
        List<ItemStack> itemOutputs,
        Optional<FluidStack> fluidOutput,
        double energy,
        int time,
        @Nullable Object chemicalInput,
        @Nullable Object chemicalOutput,
        @Nullable String extraRequiresHint,
        @Nullable GenericStack genericKeyInput
) {
    public SakuraJeiRecipe(
            SakuraMachineType machine,
            @Nullable SakuraMachineMode mode,
            Ingredient functionItem,
            Optional<Ingredient> catalyst,
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            double energy,
            int time,
            @Nullable Object chemicalInput,
            @Nullable Object chemicalOutput,
            @Nullable String extraRequiresHint
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, null);
    }

    public SakuraJeiRecipe(
            SakuraMachineType machine,
            @Nullable SakuraMachineMode mode,
            Ingredient functionItem,
            Optional<Ingredient> catalyst,
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            double energy,
            int time,
            @Nullable Object chemicalInput,
            @Nullable Object chemicalOutput
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, null, null);
    }

    public static SakuraJeiRecipe fromMachineRecipe(SakuraMachineRecipe recipe) {
        Ingredient fn = resolveFunctionItem(recipe);
        Optional<Ingredient> cat = recipe.machine().hasCatalystSlot() ? recipe.catalyst() : Optional.empty();
        return new SakuraJeiRecipe(
                recipe.machine(),
                null,
                fn,
                cat,
                recipe.itemInputs(),
                recipe.fluidInput(),
                recipe.copyItemOutputs(),
                recipe.fluidOutput(),
                recipe.energy(),
                recipe.time(),
                null,
                null
        );
    }

    private static Ingredient resolveFunctionItem(SakuraMachineRecipe recipe) {
        Item item = BuiltInRegistries.ITEM.get(recipe.resolveEffectiveMoldId());
        if (item != Items.AIR) {
            return Ingredient.of(item);
        }
        return Ingredient.of(ModItems.BLANK_MODULE.get());
    }
}
