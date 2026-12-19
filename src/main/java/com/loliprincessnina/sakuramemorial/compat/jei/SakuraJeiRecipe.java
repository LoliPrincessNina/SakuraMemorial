package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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
        @Nullable GenericStack genericKeyInput,
        List<Float> itemOutputChances,
        @Nullable ResourceLocation recipeId,
        @Nullable Object chemicalInput2,
        @Nullable Object chemicalOutput2,
        List<GenericStack> extraGenericKeyInputs,
        List<GenericStack> genericKeyOutputs,
        Set<Integer> unconsumedInputIndices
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
            @Nullable String extraRequiresHint,
            @Nullable GenericStack genericKeyInput,
            List<Float> itemOutputChances,
            @Nullable ResourceLocation recipeId,
            @Nullable Object chemicalInput2,
            @Nullable Object chemicalOutput2,
            List<GenericStack> extraGenericKeyInputs,
            List<GenericStack> genericKeyOutputs
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, genericKeyInput,
                itemOutputChances, recipeId, chemicalInput2, chemicalOutput2, extraGenericKeyInputs,
                genericKeyOutputs, Set.of());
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
            @Nullable Object chemicalOutput,
            @Nullable String extraRequiresHint,
            @Nullable GenericStack genericKeyInput,
            List<Float> itemOutputChances,
            @Nullable ResourceLocation recipeId,
            @Nullable Object chemicalInput2,
            @Nullable Object chemicalOutput2
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, genericKeyInput,
                itemOutputChances, recipeId, chemicalInput2, chemicalOutput2, List.of(), List.of());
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
            @Nullable Object chemicalOutput,
            @Nullable String extraRequiresHint,
            @Nullable GenericStack genericKeyInput,
            List<Float> itemOutputChances,
            @Nullable ResourceLocation recipeId
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, genericKeyInput,
                itemOutputChances, recipeId, null, null);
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
            @Nullable Object chemicalOutput,
            @Nullable String extraRequiresHint,
            @Nullable GenericStack genericKeyInput,
            List<Float> itemOutputChances
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, genericKeyInput, itemOutputChances, null);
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
            @Nullable Object chemicalOutput,
            @Nullable String extraRequiresHint,
            @Nullable GenericStack genericKeyInput
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, extraRequiresHint, genericKeyInput, List.of());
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

    public float getOutputChance(int index) {
        if (itemOutputChances == null || index < 0 || index >= itemOutputChances.size()) {
            return 1.0F;
        }
        Float c = itemOutputChances.get(index);
        return c == null ? 1.0F : c;
    }

    public boolean isInputUnconsumed(int index) {
        return unconsumedInputIndices != null && unconsumedInputIndices.contains(index);
    }

    public SakuraJeiRecipe withUnconsumedInputs(Set<Integer> indices) {
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, genericKeyInput, itemOutputChances, recipeId,
                chemicalInput2, chemicalOutput2, extraGenericKeyInputs, genericKeyOutputs,
                indices == null ? Set.of() : Set.copyOf(indices)
        );
    }

    public SakuraJeiRecipe withOutputChances(List<Float> chances) {
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, genericKeyInput,
                chances == null ? List.of() : List.copyOf(chances),
                recipeId, chemicalInput2, chemicalOutput2,
                extraGenericKeyInputs, genericKeyOutputs, unconsumedInputIndices
        );
    }

    public SakuraJeiRecipe withRecipeId(@Nullable ResourceLocation id) {
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, genericKeyInput, itemOutputChances, id,
                chemicalInput2, chemicalOutput2,
                extraGenericKeyInputs, genericKeyOutputs, unconsumedInputIndices
        );
    }

    public SakuraJeiRecipe withSecondaryChemicals(@Nullable Object chemIn2, @Nullable Object chemOut2) {
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, genericKeyInput, itemOutputChances, recipeId,
                chemIn2, chemOut2,
                extraGenericKeyInputs, genericKeyOutputs, unconsumedInputIndices
        );
    }

    public SakuraJeiRecipe withGenericKeyInputs(List<GenericStack> inputs) {
        if (inputs == null || inputs.isEmpty()) {
            return new SakuraJeiRecipe(
                    machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                    itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                    extraRequiresHint, null, itemOutputChances, recipeId,
                    chemicalInput2, chemicalOutput2, List.of(), genericKeyOutputs, unconsumedInputIndices
            );
        }
        GenericStack first = inputs.getFirst();
        List<GenericStack> rest = inputs.size() > 1 ? List.copyOf(inputs.subList(1, inputs.size())) : List.of();
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, first, itemOutputChances, recipeId,
                chemicalInput2, chemicalOutput2, rest, genericKeyOutputs, unconsumedInputIndices
        );
    }

    public SakuraJeiRecipe withGenericKeyOutputs(List<GenericStack> outputs) {
        return new SakuraJeiRecipe(
                machine, mode, functionItem, catalyst, itemInputs, fluidInput,
                itemOutputs, fluidOutput, energy, time, chemicalInput, chemicalOutput,
                extraRequiresHint, genericKeyInput, itemOutputChances, recipeId,
                chemicalInput2, chemicalOutput2,
                extraGenericKeyInputs, outputs == null ? List.of() : List.copyOf(outputs),
                unconsumedInputIndices
        );
    }

    public List<GenericStack> allGenericKeyInputs() {
        boolean hasFirst = genericKeyInput != null && genericKeyInput.amount() > 0L;
        boolean hasExtra = extraGenericKeyInputs != null && !extraGenericKeyInputs.isEmpty();
        if (!hasFirst && !hasExtra) {
            return List.of();
        }
        if (hasFirst && !hasExtra) {
            return List.of(genericKeyInput);
        }
        java.util.ArrayList<GenericStack> combined = new java.util.ArrayList<>();
        if (hasFirst) {
            combined.add(genericKeyInput);
        }
        if (hasExtra) {
            for (GenericStack gs : extraGenericKeyInputs) {
                if (gs != null && gs.amount() > 0L) {
                    combined.add(gs);
                }
            }
        }
        return combined;
    }

    public static SakuraJeiRecipe fromMachineRecipe(RecipeHolder<SakuraMachineRecipe> holder) {
        return fromMachineRecipe(holder.value()).withRecipeId(holder.id());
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
        return recipe.resolveFunctionIngredient();
    }
}
