package com.sakurarina.sakuramemorial.compat.kubejs;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.EnumComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * KubeJS 7.2 {@link RecipeSchema} definitions for all Sakura Memorial singleblock machines:
 * <ul>
 *   <li>{@code event.recipes.sakuramemorial.machine_processing(machine, item_outputs, item_inputs)}</li>
 *   <li>{@code event.recipes.sakuramemorial.sakura_dreamweaver(item_outputs, item_inputs)} — full
 *       AE2 {@code generic_key_inputs}/{@code generic_key_outputs}, multi-fluid &amp; chemical support</li>
 *   <li>{@code event.recipes.sakuramemorial.<machine_id>(item_outputs, item_inputs)} — all other
 *       processing machines, including chemical support for Phasor / Bottling / Vacuum Station</li>
 * </ul>
 */
public interface SakuraMachineRecipeSchema {

    RecipeComponentType<SakuraMachineType> MACHINE_TYPE = EnumComponent.of(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_type"),
            SakuraMachineType.class,
            SakuraMachineType.CODEC
    );

    RecipeKey<SakuraMachineType> MACHINE = MACHINE_TYPE.otherKey("machine");

    RecipeKey<List<ItemStack>> ITEM_OUTPUTS = ItemStackComponent.ITEM_STACK.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .outputKey("item_outputs")
            .defaultOptional();

    RecipeKey<List<SizedIngredient>> ITEM_INPUTS = SizedIngredientComponent.FLAT.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .inputKey("item_inputs")
            .defaultOptional();

    RecipeKey<String> RECIPE_GROUP = StringComponent.ID.instance()
            .otherKey("recipe_group")
            .alt("module", "mold")
            .optional("sakuramemorial:blank_module");

    RecipeKey<Ingredient> CATALYST = IngredientComponent.OPTIONAL_INGREDIENT.instance()
            .inputKey("catalyst")
            .defaultOptional();

    RecipeKey<SizedFluidIngredient> FLUID_INPUT = SizedFluidIngredientComponent.FLAT.instance()
            .inputKey("fluid_input")
            .defaultOptional();

    RecipeKey<List<SizedFluidIngredient>> FLUID_INPUTS = SizedFluidIngredientComponent.FLAT.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .inputKey("fluid_inputs")
            .defaultOptional();

    RecipeKey<FluidStack> FLUID_OUTPUT = FluidStackComponent.OPTIONAL_FLUID_STACK.instance()
            .outputKey("fluid_output")
            .defaultOptional();

    RecipeKey<List<GenericStack>> GENERIC_KEY_INPUTS = GenericKeyComponent.TYPE.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .inputKey("generic_key_inputs")
            .defaultOptional()
            .functionNames("genericKeyInputs", "keyInputs");

    RecipeKey<List<GenericStack>> GENERIC_KEY_OUTPUTS = GenericKeyComponent.TYPE.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .outputKey("generic_key_outputs")
            .defaultOptional()
            .functionNames("genericKeyOutputs", "keyOutputs");

    RecipeKey<ChemicalStackSpec> CHEMICAL_INPUT = ChemicalStackComponent.TYPE.instance()
            .inputKey("chemical_input")
            .defaultOptional();

    RecipeKey<List<ChemicalStackSpec>> CHEMICAL_INPUTS = ChemicalStackComponent.TYPE.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .inputKey("chemical_inputs")
            .defaultOptional();

    RecipeKey<ChemicalStackSpec> CHEMICAL_OUTPUT = ChemicalStackComponent.TYPE.instance()
            .outputKey("chemical_output")
            .defaultOptional();

    RecipeKey<List<ChemicalStackSpec>> CHEMICAL_OUTPUTS = ChemicalStackComponent.TYPE.instance()
            .asList()
            .withBounds(IntBounds.OPTIONAL)
            .outputKey("chemical_outputs")
            .defaultOptional();

    RecipeKey<Double> ENERGY = NumberComponent.DOUBLE.otherKey("energy").optional(16000.0);
    RecipeKey<Integer> TIME = NumberComponent.INT.otherKey("time").optional(200);

    RecipeSchema GENERIC_SCHEMA = new RecipeSchema(
            MACHINE, ITEM_OUTPUTS, ITEM_INPUTS, RECIPE_GROUP, CATALYST,
            FLUID_INPUT, FLUID_INPUTS, FLUID_OUTPUT,
            GENERIC_KEY_INPUTS, GENERIC_KEY_OUTPUTS,
            CHEMICAL_INPUT, CHEMICAL_INPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS,
            ENERGY, TIME
    )
            .constructor(MACHINE, ITEM_OUTPUTS, ITEM_INPUTS)
            .constructor(MACHINE, ITEM_OUTPUTS)
            .constructor(MACHINE)
            .uniqueIds(List.of(ITEM_OUTPUTS, FLUID_OUTPUT, GENERIC_KEY_OUTPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS));

    RecipeSchema PER_MACHINE_SCHEMA = new RecipeSchema(
            ITEM_OUTPUTS, ITEM_INPUTS, RECIPE_GROUP, CATALYST,
            FLUID_INPUT, FLUID_INPUTS, FLUID_OUTPUT,
            GENERIC_KEY_INPUTS, GENERIC_KEY_OUTPUTS,
            CHEMICAL_INPUT, CHEMICAL_INPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS,
            ENERGY, TIME
    )
            .constructor(ITEM_OUTPUTS, ITEM_INPUTS)
            .constructor(ITEM_OUTPUTS)
            .constructor()
            .uniqueIds(List.of(ITEM_OUTPUTS, FLUID_OUTPUT, GENERIC_KEY_OUTPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS));

    /**
     * Dedicated schema for the refactored Sakura Dreamweaver (16+16 item grid + 16+16 AEKey /
     * multi-fluid / chemical grid, without a catalyst slot).
     */
    RecipeSchema DREAMWEAVER_SCHEMA = new RecipeSchema(
            ITEM_OUTPUTS, ITEM_INPUTS, RECIPE_GROUP,
            FLUID_INPUT, FLUID_INPUTS, FLUID_OUTPUT,
            GENERIC_KEY_INPUTS, GENERIC_KEY_OUTPUTS,
            CHEMICAL_INPUT, CHEMICAL_INPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS,
            ENERGY, TIME
    )
            .constructor(ITEM_OUTPUTS, ITEM_INPUTS)
            .constructor(ITEM_OUTPUTS)
            .constructor()
            .uniqueIds(List.of(ITEM_OUTPUTS, FLUID_OUTPUT, GENERIC_KEY_OUTPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS));
}
