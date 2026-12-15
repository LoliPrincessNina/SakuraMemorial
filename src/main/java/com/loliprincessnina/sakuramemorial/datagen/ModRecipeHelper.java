package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class ModRecipeHelper {

    // ====== 打包/拆解 ======

    public static void packing3x3(Block result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result.asItem());
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void packing3x3(Block result, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result.asItem());
        String ingredientName = getTagName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void packing3x3(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void packing3x3(ItemLike result, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void unpacking3x3(ItemLike result, Block ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient.asItem());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, 9)
                .requires(ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shapeless/" + resultName + "_from_" + ingredientName));
    }

    public static void unpacking3x3(ItemLike result, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, 9)
                .requires(ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shapeless/" + resultName + "_from_" + ingredientName));
    }

    public static void unpacking3x3(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, 9)
                .requires(ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shapeless/" + resultName + "_from_" + ingredientName));
    }

    public static void packing2x2(Block result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result.asItem());
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("XX")
                .pattern("XX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void packing2x2(Block result, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result.asItem());
        String ingredientName = getTagName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("XX")
                .pattern("XX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    public static void unpacking2x2(ItemLike result, Block ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient.asItem());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, 4)
                .requires(ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shapeless/" + resultName + "_from_" + ingredientName));
    }

    public static void unpacking2x2(ItemLike result, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, 4)
                .requires(ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shapeless/" + resultName + "_from_" + ingredientName));
    }

    // ====== 熔煉/高爐/煙燻/營火 ======

    public static void smelting(ItemLike result, ItemLike ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/" + resultName + "_from_" + ingredientName));
    }

    public static void smelting(ItemLike result, TagKey<Item> ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/" + resultName + "_from_" + ingredientName));
    }

    public static void blasting(ItemLike result, ItemLike ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/" + resultName + "_from_" + ingredientName));
    }

    public static void blasting(ItemLike result, TagKey<Item> ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/" + resultName + "_from_" + ingredientName));
    }

    public static void smoking(ItemLike result, ItemLike ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smoking/" + resultName + "_from_" + ingredientName));
    }

    public static void smoking(ItemLike result, TagKey<Item> ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smoking/" + resultName + "_from_" + ingredientName));
    }

    public static void campfireCooking(ItemLike result, ItemLike ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "campfireCooking/" + resultName + "_from_" + ingredientName));
    }

    public static void campfireCooking(ItemLike result, TagKey<Item> ingredient, RecipeOutput output, float experience, int cookingTime) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, cookingTime)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "campfireCooking/" + resultName + "_from_" + ingredientName));
    }

    // ====== 鍛造 ======

    public static void smithing(ItemLike result, ItemLike template, ItemLike base, ItemLike addition, RecipeOutput output) {
        String resultName = getItemName(result);
        String baseName = getItemName(base);

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(template),
                        Ingredient.of(base),
                        Ingredient.of(addition),
                        RecipeCategory.MISC,
                        result.asItem())
                .unlocks("has_" + baseName, has(base))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smithing/" + resultName + "_from_" + baseName));
    }

    public static void smithing(ItemLike result, ItemLike template, TagKey<Item> base, ItemLike addition, RecipeOutput output) {
        String resultName = getItemName(result);
        String baseName = getTagName(base);

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(template),
                        Ingredient.of(base),
                        Ingredient.of(addition),
                        RecipeCategory.MISC,
                        result.asItem())
                .unlocks("has_" + baseName, has(base))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smithing/" + resultName + "_from_" + baseName));
    }

    // ====== 石切 ======

    public static void stonecutting(ItemLike result, int count, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingredient), RecipeCategory.MISC, result, count)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "stonecutting/" + resultName + "_from_" + ingredientName));
    }

    public static void stonecutting(ItemLike result, int count, TagKey<Item> ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getTagName(ingredient);

        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingredient), RecipeCategory.MISC, result, count)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "stonecutting/" + resultName + "_from_" + ingredientName));
    }

    // ====== 木材配方 ======

    /**
     * 木材 → 門 x12
     */
    public static void door(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result, 12)
                .pattern("XX")
                .pattern("XX")
                .pattern("XX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    /**
     * 木材 → 活板門 x8
     */
    public static void trapdoor(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result, 8)
                .pattern("XXX")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    /**
     * 木材 → 壓力板 x4
     */
    public static void pressurePlates(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, result, 4)
                .pattern("XX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    /**
     * 木材 → 船 x4
     */
    public static void boat(ItemLike result, ItemLike ingredient, RecipeOutput output) {
        String resultName = getItemName(result);
        String ingredientName = getItemName(ingredient);

        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, result, 4)
                .pattern("X X")
                .pattern("XXX")
                .define('X', ingredient)
                .unlockedBy("has_" + ingredientName, has(ingredient))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "shaped/" + resultName + "_from_" + ingredientName));
    }

    // ====== 輔助方法 ======

    private static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> has(TagKey<Item> tag) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(
                ItemPredicate.Builder.item().of(tag).build()
        );
    }

    private static String getItemName(ItemLike item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    private static String getItemName(Item item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    private static String getTagName(TagKey<Item> tag) {
        return tag.location().getPath().replace("/", "_");
    }
}