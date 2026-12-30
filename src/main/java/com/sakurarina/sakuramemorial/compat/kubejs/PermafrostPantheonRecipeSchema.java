package com.sakurarina.sakuramemorial.compat.kubejs;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.EnumComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * KubeJS 7.2 {@link RecipeSchema} for the endgame <b>Permafrost Pantheon</b> multiblock
 * ({@code sakuramemorial:permafrost_pantheon}).
 * <p>
 * Supports:
 * <ul>
 *   <li>{@code event.recipes.sakuramemorial.permafrost_pantheon(item_outputs, item_inputs)}</li>
 *   <li>{@code event.recipes.sakuramemorial.permafrost_pantheon(item_outputs)}</li>
 *   <li>{@code event.recipes.sakuramemorial.permafrost_pantheon()} (for pure AEKey / fluid / chemical recipes)</li>
 * </ul>
 * with chainable options: {@code .fluidInput(...)}, {@code .fluidInputs([...])}, {@code .fluidOutput(...)},
 * {@code .genericKeyInputs([...])} / {@code .keyInputs([...])},
 * {@code .genericKeyOutputs([...])} / {@code .keyOutputs([...])},
 * {@code .chemicalInput(...)}, {@code .chemicalInputs([...])},
 * {@code .chemicalOutput(...)}, {@code .chemicalOutputs([...])},
 * {@code .energy(...)}, {@code .order(...)}, {@code .requirement('none'|'fathomless_strict'|'genesis_strict')},
 * and {@code .minTier('none'|'sakura'|'glacial'|'astral'|'memorial'|'miracle'|'fathomless'|'genesis')}.
 */
public interface PermafrostPantheonRecipeSchema {

    RecipeComponentType<PermafrostPantheonRecipe.Requirement> REQUIREMENT_TYPE = EnumComponent.of(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pantheon_requirement"),
            PermafrostPantheonRecipe.Requirement.class,
            PermafrostPantheonRecipe.Requirement.CODEC
    );

    RecipeComponentType<PermafrostPantheonTier> MIN_TIER_TYPE = EnumComponent.of(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pantheon_tier"),
            PermafrostPantheonTier.class,
            PermafrostPantheonTier.CODEC
    );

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

    RecipeKey<Double> ENERGY = NumberComponent.DOUBLE.otherKey("energy").optional(1_000_000.0);
    RecipeKey<Integer> ORDER = NumberComponent.INT.otherKey("order").optional(100);
    RecipeKey<PermafrostPantheonRecipe.Requirement> REQUIREMENT = REQUIREMENT_TYPE
            .otherKey("requirement")
            .optional(PermafrostPantheonRecipe.Requirement.NONE);
    RecipeKey<PermafrostPantheonTier> MIN_TIER = MIN_TIER_TYPE
            .otherKey("min_tier")
            .optional(PermafrostPantheonTier.NONE);

    RecipeSchema SCHEMA = new RecipeSchema(
            ITEM_OUTPUTS, ITEM_INPUTS,
            FLUID_INPUT, FLUID_INPUTS, FLUID_OUTPUT,
            GENERIC_KEY_INPUTS, GENERIC_KEY_OUTPUTS,
            CHEMICAL_INPUT, CHEMICAL_INPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS,
            ENERGY, ORDER, REQUIREMENT, MIN_TIER
    )
            .constructor(ITEM_OUTPUTS, ITEM_INPUTS)
            .constructor(ITEM_OUTPUTS)
            .constructor()
            .uniqueIds(List.of(ITEM_OUTPUTS, FLUID_OUTPUT, GENERIC_KEY_OUTPUTS, CHEMICAL_OUTPUT, CHEMICAL_OUTPUTS));
}
