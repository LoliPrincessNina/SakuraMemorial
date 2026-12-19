package com.loliprincessnina.sakuramemorial.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import java.util.stream.Stream;

/**
 * Custom NeoForge ingredient that matches ANY item holding a specific fluid via
 * NeoForge's {@code Capabilities.FluidHandler.ITEM} capability (without hardcoding bucket IDs).
 * Displays the fluid's bucket item in JEI / recipe viewers when available.
 */
public record FluidContainerIngredient(ResourceLocation fluidId) implements ICustomIngredient {

    public static final MapCodec<FluidContainerIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("fluid").forGetter(FluidContainerIngredient::fluidId)
    ).apply(inst, FluidContainerIngredient::new));

    public static Ingredient of(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        return new FluidContainerIngredient(id).toVanilla();
    }

    public static Ingredient of(ResourceLocation fluidId) {
        return new FluidContainerIngredient(fluidId).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation contained = FunctionItemMatcher.extractContainedFluidId(stack);
        return contained != null && contained.equals(this.fluidId);
    }

    @Override
    public Stream<ItemStack> getItems() {
        Fluid fluid = BuiltInRegistries.FLUID.get(this.fluidId);
        if (fluid != null && fluid != Fluids.EMPTY) {
            Item bucket = fluid.getBucket();
            if (bucket != Items.AIR) {
                return Stream.of(new ItemStack(bucket));
            }
        }
        return Stream.empty();
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return ModRecipes.FLUID_CONTAINER_INGREDIENT.get();
    }
}
