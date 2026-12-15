package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SakuraMachineRecipe>> SAKURA_MACHINE_SERIALIZER =
            RECIPE_SERIALIZERS.register("machine_processing", SakuraMachineRecipeSerializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SakuraMachineRecipe>> SAKURA_MACHINE_TYPE =
            RECIPE_TYPES.register("machine_processing", () -> new RecipeType<SakuraMachineRecipe>() {
                @Override
                public String toString() {
                    return SakuraMemorial.MOD_ID + ":machine_processing";
                }
            });

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
    }
}
