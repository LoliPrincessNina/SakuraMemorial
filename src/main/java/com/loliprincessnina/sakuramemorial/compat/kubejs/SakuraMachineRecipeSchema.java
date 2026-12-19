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
 * with chainable optional keys: {@code .recipeGroup(...)}, {@code .catalyst(...)},
 * {@code .fluidInput(...)}, {@code .fluidOutput(...)}, {@code .energy(...)}, {@code .time(...)}.
 *
 * {@code recipe_group} accepts any {@code ResourceLocation} string:
 * - A {@code filled} module recipe_group (including sub-paths like {@code create:mixing_heated})
 * - A Fluid ID (matched via FluidUtil Capability, e.g. {@code minecraft:water})
 * - A Chemical ID (matched via Mekanism Chemical Capability, e.g. {@code mekanism:hydrogen})
 * - A regular Item ID (defaults to {@code sakuramemorial:blank})
 */
public interface SakuraMachineRecipeSchema {

    RecipeKey<String> MACHINE = StringComponent.ID.instance().otherKey("machine");
    RecipeKey<List<ItemStack>> ITEM_OUTPUTS = ItemStackComponent.ITEM_STACK.instance().asList().outputKey("item_outputs").optional(List.of());
    RecipeKey<List<SizedIngredient>> ITEM_INPUTS = SizedIngredientComponent.FLAT.instance().asList().inputKey("item_inputs").optional(List.of());
    RecipeKey<String> RECIPE_GROUP = StringComponent.ID.instance().otherKey("recipe_group").optional("sakuramemorial:blank_module");
    RecipeKey<Ingredient> CATALYST = IngredientComponent.INGREDIENT.instance().inputKey("catalyst").optional(Ingredient.EMPTY);
    RecipeKey<SizedFluidIngredient> FLUID_INPUT = SizedFluidIngredientComponent.FLAT.instance().inputKey("fluid_input").defaultOptional();
    RecipeKey<FluidStack> FLUID_OUTPUT = FluidStackComponent.FLUID_STACK.instance().outputKey("fluid_output").optional(FluidStack.EMPTY);
    RecipeKey<Double> ENERGY = NumberComponent.DOUBLE.otherKey("energy").optional(16000.0);
    RecipeKey<Integer> TIME = NumberComponent.INT.otherKey("time").optional(200);

    RecipeSchema GENERIC_SCHEMA = new RecipeSchema(
            MACHINE, ITEM_OUTPUTS, ITEM_INPUTS, RECIPE_GROUP, CATALYST, FLUID_INPUT, FLUID_OUTPUT, ENERGY, TIME
    );

    RecipeSchema PER_MACHINE_SCHEMA = new RecipeSchema(
            ITEM_OUTPUTS, ITEM_INPUTS, RECIPE_GROUP, CATALYST, FLUID_INPUT, FLUID_OUTPUT, ENERGY, TIME
    );
}
