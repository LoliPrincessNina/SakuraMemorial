package com.sakurarina.sakuramemorial.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Shapeless crafting recipe subclass that suppresses container crafting remainders
 * (used for 1:1 bucket conversions such as {@code sakuramemorial:powder_snow_bucket}
 * &harr; {@code minecraft:powder_snow_bucket} so empty iron buckets are never duplicated).
 */
public class NoRemainderShapelessRecipe extends ShapelessRecipe {

    private final String rawGroup;
    private final CraftingBookCategory rawCategory;
    private final ItemStack rawResult;
    private final NonNullList<Ingredient> rawIngredients;

    public NoRemainderShapelessRecipe(
            String group,
            CraftingBookCategory category,
            ItemStack result,
            NonNullList<Ingredient> ingredients
    ) {
        super(group, category, result, ingredients);
        this.rawGroup = group;
        this.rawCategory = category;
        this.rawResult = result;
        this.rawIngredients = ingredients;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.NO_REMAINDER_SHAPELESS_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<NoRemainderShapelessRecipe> {
        private static final MapCodec<NoRemainderShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.rawGroup),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(r -> r.rawCategory),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.rawResult),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(list -> {
                    Ingredient[] arr = list.toArray(Ingredient[]::new);
                    if (arr.length == 0) {
                        return DataResult.error(() -> "No ingredients for shapeless recipe");
                    }
                    return arr.length > 9
                            ? DataResult.error(() -> "Too many ingredients for shapeless recipe")
                            : DataResult.success(NonNullList.of(Ingredient.EMPTY, arr));
                }, DataResult::success).forGetter(r -> r.rawIngredients)
        ).apply(inst, NoRemainderShapelessRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, NoRemainderShapelessRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<NoRemainderShapelessRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, NoRemainderShapelessRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static NoRemainderShapelessRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            String group = buf.readUtf();
            CraftingBookCategory cat = buf.readEnum(CraftingBookCategory.class);
            int size = buf.readVarInt();
            NonNullList<Ingredient> ings = NonNullList.withSize(size, Ingredient.EMPTY);
            ings.replaceAll(i -> Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
            return new NoRemainderShapelessRecipe(group, cat, result, ings);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buf, NoRemainderShapelessRecipe recipe) {
            buf.writeUtf(recipe.rawGroup);
            buf.writeEnum(recipe.rawCategory);
            buf.writeVarInt(recipe.rawIngredients.size());
            for (Ingredient ing : recipe.rawIngredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ing);
            }
            ItemStack.STREAM_CODEC.encode(buf, recipe.rawResult);
        }
    }
}
