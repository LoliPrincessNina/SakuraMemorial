package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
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
        List<SizedFluidIngredient> allFluids = recipe.allFluidInputs();
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemIns = recipe.allChemicalInputs();
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemOuts = recipe.allChemicalOutputs();
        if (recipe.machine().hasGenericKeySlots()) {
            List<GenericStack> genericIns = new java.util.ArrayList<>();
            for (SizedFluidIngredient sfi : allFluids) {
                FluidStack[] stacks = sfi.getFluids();
                if (stacks.length > 0 && !stacks[0].isEmpty()) {
                    genericIns.add(new GenericStack(
                            appeng.api.stacks.AEFluidKey.of(stacks[0]),
                            Math.max(1L, sfi.amount())
                    ));
                }
            }
            if (recipe.genericKeyInputs() != null) {
                for (GenericStack gs : recipe.genericKeyInputs()) {
                    if (gs != null && gs.what() != null && gs.amount() > 0L) {
                        genericIns.add(gs);
                    }
                }
            }
            Object fallbackChemIn1 = null;
            Object fallbackChemIn2 = null;
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemIns) {
                appeng.api.stacks.AEKey chemKey = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                        .createAeKeyById(cs.chemicalId());
                if (chemKey != null) {
                    genericIns.add(new GenericStack(chemKey, cs.amount()));
                } else {
                    Object chemStack = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                            .createChemicalStackById(cs.chemicalId(), cs.amount());
                    if (chemStack != null) {
                        if (fallbackChemIn1 == null) {
                            fallbackChemIn1 = chemStack;
                        } else if (fallbackChemIn2 == null) {
                            fallbackChemIn2 = chemStack;
                        }
                    }
                }
            }

            List<GenericStack> genericOuts = new java.util.ArrayList<>();
            if (recipe.genericKeyOutputs() != null) {
                for (GenericStack gs : recipe.genericKeyOutputs()) {
                    if (gs != null && gs.what() != null && gs.amount() > 0L) {
                        genericOuts.add(gs);
                    }
                }
            }
            Object fallbackChemOut1 = null;
            Object fallbackChemOut2 = null;
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
                appeng.api.stacks.AEKey chemKey = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                        .createAeKeyById(cs.chemicalId());
                if (chemKey != null) {
                    genericOuts.add(new GenericStack(chemKey, cs.amount()));
                } else {
                    Object chemStack = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                            .createChemicalStackById(cs.chemicalId(), cs.amount());
                    if (chemStack != null) {
                        if (fallbackChemOut1 == null) {
                            fallbackChemOut1 = chemStack;
                        } else if (fallbackChemOut2 == null) {
                            fallbackChemOut2 = chemStack;
                        }
                    }
                }
            }

            return new SakuraJeiRecipe(
                    recipe.machine(),
                    null,
                    fn,
                    cat,
                    recipe.itemInputs(),
                    Optional.empty(),
                    recipe.copyItemOutputs(),
                    recipe.fluidOutput(),
                    recipe.energy(),
                    recipe.time(),
                    fallbackChemIn1,
                    fallbackChemOut1
            ).withSecondaryChemicals(fallbackChemIn2, fallbackChemOut2)
                    .withGenericKeyInputs(genericIns)
                    .withGenericKeyOutputs(genericOuts);
        }
        Object chemInObj = chemIns.isEmpty() ? null
                : com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                .createChemicalStackById(chemIns.getFirst().chemicalId(), chemIns.getFirst().amount());
        Object chemOutObj = chemOuts.isEmpty() ? null
                : com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                .createChemicalStackById(chemOuts.getFirst().chemicalId(), chemOuts.getFirst().amount());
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
                chemInObj,
                chemOutObj
        );
    }

    private static Ingredient resolveFunctionItem(SakuraMachineRecipe recipe) {
        return recipe.resolveFunctionIngredient();
    }
}
