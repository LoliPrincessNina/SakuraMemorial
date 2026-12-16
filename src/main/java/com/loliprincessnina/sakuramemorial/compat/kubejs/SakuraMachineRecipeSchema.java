package com.loliprincessnina.sakuramemorial.compat.kubejs;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * KubeJS 7.2 RecipeSchema definitions for Sakura Memorial machines.
 * Supports both:
 * - {@code event.recipes.sakuramemorial.machine_processing(machine, item_outputs, item_inputs)}
 * - {@code event.recipes.sakuramemorial.<machine_name>(item_outputs, item_inputs)}
 * with chainable optional keys: {@code .module(...)}, {@code .catalyst(...)},
 * {@code .fluidInput(...)}, {@code .fluidOutput(...)}, {@code .energy(...)}, {@code .time(...)}.
 */
public interface SakuraMachineRecipeSchema {

    RecipeKey<String> MACHINE = StringComponent.ID.instance().otherKey("machine");
    RecipeKey<List<ItemStack>> ITEM_OUTPUTS = ItemStackComponent.ITEM_STACK.instance().asList().outputKey("item_outputs").optional(List.of());
    RecipeKey<List<SizedIngredient>> ITEM_INPUTS = SizedIngredientComponent.FLAT.instance().asList().inputKey("item_inputs").optional(List.of());
    RecipeKey<String> MODULE = StringComponent.ID.instance().otherKey("module").optional("sakuramemorial:blank_module");
    RecipeKey<Ingredient> CATALYST = IngredientComponent.INGREDIENT.instance().inputKey("catalyst").optional(Ingredient.EMPTY);
    RecipeKey<SizedFluidIngredient> FLUID_INPUT = SizedFluidIngredientComponent.FLAT.instance().inputKey("fluid_input").defaultOptional();
    RecipeKey<FluidStack> FLUID_OUTPUT = FluidStackComponent.FLUID_STACK.instance().outputKey("fluid_output").optional(FluidStack.EMPTY);
    RecipeKey<Double> ENERGY = NumberComponent.DOUBLE.otherKey("energy").optional(1000.0);
    RecipeKey<Integer> TIME = NumberComponent.INT.otherKey("time").optional(100);

    RecipeSchema GENERIC_SCHEMA = new RecipeSchema(
            MACHINE, ITEM_OUTPUTS, ITEM_INPUTS, MODULE, CATALYST, FLUID_INPUT, FLUID_OUTPUT, ENERGY, TIME
    );

    RecipeSchema PER_MACHINE_SCHEMA = new RecipeSchema(
            ITEM_OUTPUTS, ITEM_INPUTS, MODULE, CATALYST, FLUID_INPUT, FLUID_OUTPUT, ENERGY, TIME
    );
}
