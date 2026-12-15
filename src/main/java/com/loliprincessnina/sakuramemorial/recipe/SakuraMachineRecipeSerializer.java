package com.loliprincessnina.sakuramemorial.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SakuraMachineRecipeSerializer implements RecipeSerializer<SakuraMachineRecipe> {
    @Override
    public MapCodec<SakuraMachineRecipe> codec() {
        return SakuraMachineRecipe.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SakuraMachineRecipe> streamCodec() {
        return SakuraMachineRecipe.STREAM_CODEC;
    }
}
