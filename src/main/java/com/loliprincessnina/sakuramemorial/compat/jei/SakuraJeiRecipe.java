package com.loliprincessnina.sakuramemorial.compat.jei;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Unified JEI display model for Sakura Memorial's custom machine categories.
 * Always explicitly carries the required Function Slot item (module, mold, or press)
 * plus optional catalyst, item/fluid inputs & outputs, and optional chemical label hints.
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
        @Nullable String extraRequiresHint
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
            @Nullable Object chemicalOutput
    ) {
        this(machine, mode, functionItem, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput,
                energy, time, chemicalInput, chemicalOutput, null);
    }
    public static SakuraJeiRecipe fromMachineRecipe(SakuraMachineRecipe recipe) {
        Ingredient fn = resolveFunctionItem(recipe);
        Optional<Ingredient> cat = recipe.machine().hasCatalystSlot() ? recipe.catalyst() : Optional.empty();
        return new SakuraJeiRecipe(
                recipe.machine(),
                recipe.mode().orElse(null),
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
        if (!recipe.machine().hasCatalystSlot() && recipe.catalyst().isPresent()) {
            return recipe.catalyst().get();
        }
        SakuraMachineMode m = recipe.mode().orElse(null);
        return switch (recipe.machine()) {
            case SAKURA_PHASOR -> {
                if (m == SakuraMachineMode.SOLID_TO_FLUID) yield Ingredient.of(ModItems.MELTING_MODULE.get());
                if (m == SakuraMachineMode.FLUID_TO_SOLID) yield Ingredient.of(ModItems.SOLIDIFICATION_MODULE.get());
                if (m == SakuraMachineMode.VAPORIZATION) yield Ingredient.of(ModItems.VAPORIZATION_MODULE.get());
                if (m == SakuraMachineMode.CONDENSATION) yield Ingredient.of(ModItems.CONDENSATION_MODULE.get());
                if (m == SakuraMachineMode.SUBLIMATION) yield Ingredient.of(ModItems.SUBLIMATION_MODULE.get());
                if (m == SakuraMachineMode.DEPOSITION) yield Ingredient.of(ModItems.DEPOSITION_MODULE.get());
                yield Ingredient.of(ModItems.BLANK_MODULE.get());
            }
            case SAKURA_GERMINATOR -> m == SakuraMachineMode.PLANT_GROWTH
                    ? Ingredient.of(ModItems.PLANTING_MODULE.get())
                    : Ingredient.of(ModItems.CRYSTAL_MODULE.get());
            case SAKURA_COLLAPSOR -> Ingredient.of(ModItems.MATTER_BALL_MODULE.get());
            case SAKURA_SYNTHESIZER -> recipe.catalyst().orElse(Ingredient.of(ModItems.BLANK_MOLD.get()));
            case SAKURA_DISINTEGRATOR -> m == SakuraMachineMode.DECOMPOSE
                    ? Ingredient.of(ModItems.DECOMPOSITION_MODULE.get())
                    : Ingredient.of(ModItems.AE_CRUSHING_MODULE.get());
            case SAKURA_POLYMERIZER -> {
                int count = recipe.itemInputs().size();
                if (count == 2) yield Ingredient.of(ModItems.ALLOYING_MODULE_2X.get());
                if (count == 3) yield Ingredient.of(ModItems.ALLOYING_MODULE_3X.get());
                yield Ingredient.of(ModItems.PROCESSOR_MODULE.get());
            }
            case SAKURA_REFLUENTOR -> {
                if (m == SakuraMachineMode.DYEING) yield Ingredient.of(ModItems.DYEING_MODULE.get());
                if (m == SakuraMachineMode.AE_CHARGER) yield Ingredient.of(ModItems.CHARGER_MODULE.get());
                if (m == SakuraMachineMode.ENLIGHTENING) yield Ingredient.of(ModItems.ENLIGHTENING_MODULE.get());
                if (m == SakuraMachineMode.ATOMIC_RECONSTRUCTOR) yield Ingredient.of(ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get());
                if (m == SakuraMachineMode.EMPOWERER) yield Ingredient.of(ModItems.EMPOWERER_MODULE.get());
                if (m == SakuraMachineMode.POWAH_ENERGIZING) yield Ingredient.of(ModItems.ENERGIZING_ORB_MODULE.get());
                yield Ingredient.of(ModItems.BLANK_MODULE.get());
            }
            default -> Ingredient.EMPTY;
        };
    }
}
