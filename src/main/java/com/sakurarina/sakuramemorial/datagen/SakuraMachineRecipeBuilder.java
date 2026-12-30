package com.sakurarina.sakuramemorial.datagen;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fluent builder for defining custom {@link SakuraMachineRecipe} instances with customizable
 * required Function Slot mold item ID, item/fluid inputs, unconsumed catalyst (e.g. Germinator),
 * item/fluid outputs, AE energy cost, and processing ticks.
 */
public class SakuraMachineRecipeBuilder implements RecipeBuilder {

    private final SakuraMachineType machine;
    private Optional<ResourceLocation> mold = Optional.empty();
    private Optional<Ingredient> catalyst = Optional.empty();
    private final List<SizedIngredient> itemInputs = new ArrayList<>();
    private Optional<SizedFluidIngredient> fluidInput = Optional.empty();
    private final List<SizedFluidIngredient> extraFluidInputs = new ArrayList<>();
    private final List<ItemStack> itemOutputs = new ArrayList<>();
    private Optional<FluidStack> fluidOutput = Optional.empty();
    private final List<GenericStack> genericKeyInputs = new ArrayList<>();
    private final List<GenericStack> genericKeyOutputs = new ArrayList<>();
    private Optional<ChemicalStackSpec> chemicalInput = Optional.empty();
    private final List<ChemicalStackSpec> extraChemicalInputs = new ArrayList<>();
    private Optional<ChemicalStackSpec> chemicalOutput = Optional.empty();
    private final List<ChemicalStackSpec> extraChemicalOutputs = new ArrayList<>();
    private double energy = 1000.0;
    private int time = 100;

    private SakuraMachineRecipeBuilder(SakuraMachineType machine) {
        this.machine = machine;
    }

    public static SakuraMachineRecipeBuilder of(SakuraMachineType machine) {
        return new SakuraMachineRecipeBuilder(machine);
    }

    public SakuraMachineRecipeBuilder module(ItemLike moduleItem) {
        this.mold = Optional.of(BuiltInRegistries.ITEM.getKey(moduleItem.asItem()));
        return this;
    }

    public SakuraMachineRecipeBuilder module(ResourceLocation moduleItemId) {
        this.mold = Optional.of(moduleItemId);
        return this;
    }

    public SakuraMachineRecipeBuilder recipeGroup(ResourceLocation recipeGroupId) {
        this.mold = Optional.of(recipeGroupId);
        return this;
    }

    public SakuraMachineRecipeBuilder recipeGroup(String recipeGroupId) {
        this.mold = Optional.of(ResourceLocation.parse(recipeGroupId));
        return this;
    }

    public SakuraMachineRecipeBuilder mold(ItemLike moldItem) {
        return module(moldItem);
    }

    public SakuraMachineRecipeBuilder mold(ResourceLocation moldItemId) {
        return module(moldItemId);
    }

    public SakuraMachineRecipeBuilder catalyst(ItemLike item) {
        this.catalyst = Optional.of(Ingredient.of(item));
        return this;
    }

    public SakuraMachineRecipeBuilder catalyst(TagKey<Item> tag) {
        this.catalyst = Optional.of(Ingredient.of(tag));
        return this;
    }

    public SakuraMachineRecipeBuilder catalyst(Ingredient ingredient) {
        this.catalyst = Optional.of(ingredient);
        return this;
    }

    public SakuraMachineRecipeBuilder input(ItemLike item, int count) {
        this.itemInputs.add(SizedIngredient.of(item, count));
        return this;
    }

    public SakuraMachineRecipeBuilder input(TagKey<Item> tag, int count) {
        this.itemInputs.add(SizedIngredient.of(tag, count));
        return this;
    }

    public SakuraMachineRecipeBuilder input(SizedIngredient ingredient) {
        this.itemInputs.add(ingredient);
        return this;
    }

    public SakuraMachineRecipeBuilder fluidInput(Fluid fluid, int amount) {
        return fluidInput(SizedFluidIngredient.of(fluid, amount));
    }

    public SakuraMachineRecipeBuilder fluidInput(TagKey<Fluid> tag, int amount) {
        return fluidInput(new SizedFluidIngredient(FluidIngredient.tag(tag), amount));
    }

    public SakuraMachineRecipeBuilder fluidInput(SizedFluidIngredient ingredient) {
        if (this.fluidInput.isEmpty()) {
            this.fluidInput = Optional.of(ingredient);
        } else {
            this.extraFluidInputs.add(ingredient);
        }
        return this;
    }

    public SakuraMachineRecipeBuilder output(ItemLike item, int count) {
        this.itemOutputs.add(new ItemStack(item, count));
        return this;
    }

    public SakuraMachineRecipeBuilder output(ItemStack stack) {
        this.itemOutputs.add(stack.copy());
        return this;
    }

    public SakuraMachineRecipeBuilder fluidOutput(Fluid fluid, int amount) {
        this.fluidOutput = Optional.of(new FluidStack(fluid, amount));
        return this;
    }

    public SakuraMachineRecipeBuilder fluidOutput(FluidStack stack) {
        this.fluidOutput = Optional.of(stack.copy());
        return this;
    }

    public SakuraMachineRecipeBuilder genericKeyInput(AEKey key, long amount) {
        this.genericKeyInputs.add(new GenericStack(key, amount));
        return this;
    }

    public SakuraMachineRecipeBuilder genericKeyOutput(AEKey key, long amount) {
        this.genericKeyOutputs.add(new GenericStack(key, amount));
        return this;
    }

    public SakuraMachineRecipeBuilder chemicalInput(ResourceLocation chemicalId, long amount) {
        ChemicalStackSpec spec = new ChemicalStackSpec(chemicalId, amount);
        if (this.chemicalInput.isEmpty()) {
            this.chemicalInput = Optional.of(spec);
        } else {
            this.extraChemicalInputs.add(spec);
        }
        return this;
    }

    public SakuraMachineRecipeBuilder chemicalOutput(ResourceLocation chemicalId, long amount) {
        ChemicalStackSpec spec = new ChemicalStackSpec(chemicalId, amount);
        if (this.chemicalOutput.isEmpty()) {
            this.chemicalOutput = Optional.of(spec);
        } else {
            this.extraChemicalOutputs.add(spec);
        }
        return this;
    }

    public SakuraMachineRecipeBuilder energy(double aeEnergy) {
        this.energy = aeEnergy;
        return this;
    }

    public SakuraMachineRecipeBuilder time(int ticks) {
        this.time = ticks;
        return this;
    }

    @Override
    public SakuraMachineRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this;
    }

    @Override
    public SakuraMachineRecipeBuilder group(@Nullable String groupName) {
        return this;
    }

    @Override
    public Item getResult() {
        return itemOutputs.isEmpty() ? machine.getBlock().asItem() : itemOutputs.getFirst().getItem();
    }

    @Override
    public void save(RecipeOutput output, ResourceLocation id) {
        SakuraMachineRecipe recipe = new SakuraMachineRecipe(
                machine,
                mold,
                catalyst,
                List.copyOf(itemInputs),
                fluidInput,
                List.copyOf(extraFluidInputs),
                List.copyOf(itemOutputs),
                fluidOutput,
                List.copyOf(genericKeyInputs),
                List.copyOf(genericKeyOutputs),
                chemicalInput,
                List.copyOf(extraChemicalInputs),
                chemicalOutput,
                List.copyOf(extraChemicalOutputs),
                energy,
                time
        );
        output.accept(id, recipe, null);
    }

    public void save(RecipeOutput output, ResourceLocation id, ICondition... conditions) {
        SakuraMachineRecipe recipe = new SakuraMachineRecipe(
                machine,
                mold,
                catalyst,
                List.copyOf(itemInputs),
                fluidInput,
                List.copyOf(extraFluidInputs),
                List.copyOf(itemOutputs),
                fluidOutput,
                List.copyOf(genericKeyInputs),
                List.copyOf(genericKeyOutputs),
                chemicalInput,
                List.copyOf(extraChemicalInputs),
                chemicalOutput,
                List.copyOf(extraChemicalOutputs),
                energy,
                time
        );
        output.accept(id, recipe, null, conditions);
    }
}
