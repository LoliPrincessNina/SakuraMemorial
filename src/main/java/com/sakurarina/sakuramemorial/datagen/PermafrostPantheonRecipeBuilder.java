package com.sakurarina.sakuramemorial.datagen;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class PermafrostPantheonRecipeBuilder {

    private final List<SizedIngredient> itemInputs = new ArrayList<>();
    private final List<SizedFluidIngredient> fluidInputs = new ArrayList<>();
    private final List<GenericStack> genericKeyInputs = new ArrayList<>();
    private final List<ChemicalStackSpec> chemicalInputs = new ArrayList<>();
    private final List<ItemStack> itemOutputs = new ArrayList<>();
    private Optional<FluidStack> fluidOutput = Optional.empty();
    private final List<GenericStack> genericKeyOutputs = new ArrayList<>();
    private final List<ChemicalStackSpec> chemicalOutputs = new ArrayList<>();
    private double energy = 1_000_000.0;
    private int order = 100;
    private PermafrostPantheonRecipe.Requirement requirement = PermafrostPantheonRecipe.Requirement.NONE;
    private PermafrostPantheonTier minTier = PermafrostPantheonTier.NONE;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    private PermafrostPantheonRecipeBuilder() {
    }

    public static PermafrostPantheonRecipeBuilder create() {
        return new PermafrostPantheonRecipeBuilder();
    }

    public PermafrostPantheonRecipeBuilder input(ItemLike item, int count) {
        this.itemInputs.add(SizedIngredient.of(item, count));
        return this;
    }

    public PermafrostPantheonRecipeBuilder input(TagKey<Item> tag, int count) {
        this.itemInputs.add(SizedIngredient.of(tag, count));
        return this;
    }

    public PermafrostPantheonRecipeBuilder input(Ingredient ingredient, int count) {
        this.itemInputs.add(new SizedIngredient(ingredient, count));
        return this;
    }

    public PermafrostPantheonRecipeBuilder fluidInput(Fluid fluid, int amountMb) {
        this.fluidInputs.add(SizedFluidIngredient.of(fluid, amountMb));
        return this;
    }

    public PermafrostPantheonRecipeBuilder keyInput(AEKey key, long amount) {
        this.genericKeyInputs.add(new GenericStack(key, amount));
        return this;
    }

    public PermafrostPantheonRecipeBuilder output(ItemLike item, int count) {
        this.itemOutputs.add(new ItemStack(item, count));
        return this;
    }

    public PermafrostPantheonRecipeBuilder output(ItemStack stack) {
        this.itemOutputs.add(stack.copy());
        return this;
    }

    public PermafrostPantheonRecipeBuilder fluidOutput(Fluid fluid, int amountMb) {
        this.fluidOutput = Optional.of(new FluidStack(fluid, amountMb));
        return this;
    }

    public PermafrostPantheonRecipeBuilder keyOutput(AEKey key, long amount) {
        this.genericKeyOutputs.add(new GenericStack(key, amount));
        return this;
    }

    public PermafrostPantheonRecipeBuilder chemicalInput(ResourceLocation chemicalId, long amount) {
        this.chemicalInputs.add(new ChemicalStackSpec(chemicalId, amount));
        return this;
    }

    public PermafrostPantheonRecipeBuilder chemicalOutput(ResourceLocation chemicalId, long amount) {
        this.chemicalOutputs.add(new ChemicalStackSpec(chemicalId, amount));
        return this;
    }

    public PermafrostPantheonRecipeBuilder energy(double energy) {
        this.energy = energy;
        return this;
    }

    public PermafrostPantheonRecipeBuilder order(int order) {
        this.order = order;
        return this;
    }

    public PermafrostPantheonRecipeBuilder requirement(PermafrostPantheonRecipe.Requirement requirement) {
        this.requirement = requirement != null ? requirement : PermafrostPantheonRecipe.Requirement.NONE;
        return this;
    }

    public PermafrostPantheonRecipeBuilder minTier(PermafrostPantheonTier minTier) {
        this.minTier = minTier != null ? minTier : PermafrostPantheonTier.NONE;
        return this;
    }

    public PermafrostPantheonRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        Optional<SizedFluidIngredient> singleFluid = fluidInputs.size() == 1
                ? Optional.of(fluidInputs.getFirst())
                : Optional.empty();
        List<SizedFluidIngredient> multiFluids = fluidInputs.size() > 1
                ? List.copyOf(fluidInputs)
                : List.of();
        Optional<ChemicalStackSpec> singleChemIn = chemicalInputs.size() == 1
                ? Optional.of(chemicalInputs.getFirst())
                : Optional.empty();
        List<ChemicalStackSpec> multiChemIns = chemicalInputs.size() > 1
                ? List.copyOf(chemicalInputs)
                : List.of();
        Optional<ChemicalStackSpec> singleChemOut = chemicalOutputs.size() == 1
                ? Optional.of(chemicalOutputs.getFirst())
                : Optional.empty();
        List<ChemicalStackSpec> multiChemOuts = chemicalOutputs.size() > 1
                ? List.copyOf(chemicalOutputs)
                : List.of();
        PermafrostPantheonRecipe recipe = new PermafrostPantheonRecipe(
                List.copyOf(itemInputs),
                singleFluid,
                multiFluids,
                List.copyOf(genericKeyInputs),
                singleChemIn,
                multiChemIns,
                List.copyOf(itemOutputs),
                fluidOutput,
                List.copyOf(genericKeyOutputs),
                singleChemOut,
                multiChemOuts,
                energy,
                order,
                requirement,
                minTier
        );
        if (!criteria.isEmpty()) {
            Advancement.Builder adv = recipeOutput.advancement()
                    .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                    .rewards(AdvancementRewards.Builder.recipe(id))
                    .requirements(AdvancementRequirements.Strategy.OR);
            criteria.forEach(adv::addCriterion);
            recipeOutput.accept(id, recipe, adv.build(id.withPrefix("recipes/pantheon/")));
        } else {
            recipeOutput.accept(id, recipe, null);
        }
    }
}
