package com.sakurarina.sakuramemorial.recipe;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.EnumMap;
import java.util.Map;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<IngredientType<?>, IngredientType<FluidContainerIngredient>> FLUID_CONTAINER_INGREDIENT =
            INGREDIENT_TYPES.register("fluid_container", () -> new IngredientType<>(FluidContainerIngredient.CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SakuraMachineRecipe>> SAKURA_MACHINE_SERIALIZER =
            RECIPE_SERIALIZERS.register("machine_processing", SakuraMachineRecipeSerializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ClearMachineNbtRecipe>> CLEAR_MACHINE_NBT_SERIALIZER =
            RECIPE_SERIALIZERS.register("clear_machine_nbt", () -> new SimpleCraftingRecipeSerializer<>(ClearMachineNbtRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NoRemainderShapelessRecipe>> NO_REMAINDER_SHAPELESS_SERIALIZER =
            RECIPE_SERIALIZERS.register("no_remainder_shapeless", NoRemainderShapelessRecipe.Serializer::new);

    public static final Map<SakuraMachineType, DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SakuraMachineRecipe>>> PER_MACHINE_SERIALIZERS =
            new EnumMap<>(SakuraMachineType.class);

    static {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER || machineType == SakuraMachineType.SAKURA_GENERATOR) {
                continue;
            }
            MapCodec<SakuraMachineRecipe> codec = SakuraMachineRecipe.codecForMachine(machineType);
            DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SakuraMachineRecipe>> holder =
                    RECIPE_SERIALIZERS.<RecipeSerializer<SakuraMachineRecipe>>register(
                            machineType.getId(),
                            () -> new RecipeSerializer<SakuraMachineRecipe>() {
                        @Override
                        public MapCodec<SakuraMachineRecipe> codec() {
                            return codec;
                        }

                        @Override
                        public StreamCodec<RegistryFriendlyByteBuf, SakuraMachineRecipe> streamCodec() {
                            return SakuraMachineRecipe.STREAM_CODEC;
                        }
                    });
            PER_MACHINE_SERIALIZERS.put(machineType, holder);
        }
    }

    public static final DeferredHolder<RecipeType<?>, RecipeType<SakuraMachineRecipe>> SAKURA_MACHINE_TYPE =
            RECIPE_TYPES.register("machine_processing", () -> new RecipeType<SakuraMachineRecipe>() {
                @Override
                public String toString() {
                    return SakuraMemorial.MOD_ID + ":machine_processing";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PermafrostPantheonRecipe>> PERMAFROST_PANTHEON_SERIALIZER =
            RECIPE_SERIALIZERS.register("permafrost_pantheon", PermafrostPantheonRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<PermafrostPantheonRecipe>> PERMAFROST_PANTHEON_TYPE =
            RECIPE_TYPES.register("permafrost_pantheon", () -> new RecipeType<PermafrostPantheonRecipe>() {
                @Override
                public String toString() {
                    return SakuraMemorial.MOD_ID + ":permafrost_pantheon";
                }
            });

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
        INGREDIENT_TYPES.register(eventBus);
    }
}
