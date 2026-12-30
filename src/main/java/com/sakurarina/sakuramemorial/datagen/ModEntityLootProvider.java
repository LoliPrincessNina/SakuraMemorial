package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.EntityEquipmentPredicate;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Generates standard entity {@link LootTable} JSON files under {@code data/sakuramemorial/loot_table/entities/}
 * for all Alice in Wonderland mobs (including fire-aspect/burning auto-smelted meat drops with Looting).
 */
public class ModEntityLootProvider implements LootTableSubProvider {

    private final HolderLookup.Provider registries;

    public ModEntityLootProvider(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(ModEntities.WHITE_RABBIT.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_WONDERLAND_HARE.get(), 1, 2))
                        .withPool(poolRange(Items.RABBIT_HIDE, 0, 2))
                        .withPool(chancePool(0.45F, Items.GOLD_NUGGET, 1, 3))
                        .withPool(chancePool(0.15F, Items.CLOCK, 1, 1)));

        output.accept(ModEntities.CARD_SOLDIER.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(Items.PAPER, 1, 3))
                        .withPool(chancePool(0.5F, Items.RED_DYE, 1, 2))
                        .withPool(chancePool(0.25F, ModItems.LOOKING_GLASS_CRYSTAL.get(), 1, 2)));

        output.accept(ModEntities.CHESHIRE_CAT.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(chancePool(0.65F, ModItems.LOOKING_GLASS_CRYSTAL.get(), 1, 2))
                        .withPool(chancePool(0.35F, Items.AMETHYST_SHARD, 1, 3)));

        output.accept(ModEntities.MAD_HATTER.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(ModItems.WONDERLAND_TEA.get(), 1, 2))
                        .withPool(chancePool(0.5F, ModItems.EAT_ME_CAKE.get(), 1, 1)));

        output.accept(ModEntities.MARCH_HARE.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_WONDERLAND_HARE.get(), 1, 2))
                        .withPool(poolRange(Items.RABBIT_HIDE, 1, 2))
                        .withPool(chancePool(0.45F, ModBlocks.TEA_BLOSSOM_SAPLING.get(), 1, 2)));

        output.accept(ModEntities.BLUE_CATERPILLAR.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get(), 1, 3))
                        .withPool(chancePool(0.5F, ModBlocks.WONDERLAND_PINK_MUSHROOM.get(), 1, 2))
                        .withPool(chancePool(0.35F, ModItems.DRINK_ME_BOTTLE.get(), 1, 1)));

        output.accept(ModEntities.JABBERWOCK.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_JABBERWOCK_MEAT.get(), 3, 5))
                        .withPool(poolRange(ModItems.JABBERWOCK_SCALE.get(), 1, 2))
                        .withPool(poolRange(ModItems.JABBERWOCK_EYE.get(), 1, 1))
                        .withPool(poolRange(ModItems.LOOKING_GLASS_CRYSTAL.get(), 6, 12)));

        output.accept(ModEntities.CHESS_PIECE.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(ModBlocks.IVORY_CHESS_TILE.get(), 1, 2))
                        .withPool(chancePool(0.35F, ModItems.LOOKING_GLASS_CRYSTAL.get(), 1, 2)));

        output.accept(ModEntities.TWEEDLE_TWIN.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(Items.IRON_NUGGET, 1, 3))
                        .withPool(chancePool(0.45F, ModItems.EAT_ME_CAKE.get(), 1, 1)));

        output.accept(ModEntities.HUMPTY_DUMPTY.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(Items.EGG, 1, 3))
                        .withPool(chancePool(0.4F, ModItems.LOOKING_GLASS_CRYSTAL.get(), 1, 2)));

        output.accept(ModEntities.DORMOUSE.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_WONDERLAND_MORSEL.get(), 1, 2))
                        .withPool(chancePool(0.6F, Items.SUGAR, 1, 2))
                        .withPool(chancePool(0.35F, ModItems.WONDERLAND_TEA.get(), 1, 1)));

        output.accept(ModEntities.CROQUET_HEDGEHOG.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_WONDERLAND_MORSEL.get(), 1, 2))
                        .withPool(poolRange(ModItems.HEDGEHOG_BALL.get(), 1, 1)));

        output.accept(ModEntities.DODO.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_DODO_MEAT.get(), 1, 3))
                        .withPool(poolRange(Items.FEATHER, 1, 3))
                        .withPool(chancePool(0.4F, Items.PRISMARINE_CRYSTALS, 1, 2)));

        output.accept(ModEntities.MOCK_TURTLE.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_MOCK_TURTLE_MEAT.get(), 1, 2))
                        .withPool(chancePool(0.35F, ModItems.BEAUTIFUL_SOUP.get(), 1, 1))
                        .withPool(chancePool(0.45F, Items.PRISMARINE_CRYSTALS, 1, 3)));

        output.accept(ModEntities.GRYPHON.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(meatPool(ModItems.RAW_GRYPHON_MEAT.get(), 2, 3))
                        .withPool(poolRange(Items.FEATHER, 2, 4))
                        .withPool(chancePool(0.45F, ModItems.LOOKING_GLASS_CRYSTAL.get(), 1, 3))
                        .withPool(chancePool(0.15F, ModItems.WONDERLAND_MUSIC_DISC.get(), 1, 1)));

        output.accept(ModEntities.WHITE_QUEEN.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(ModItems.LOOKING_GLASS_CRYSTAL.get(), 2, 5))
                        .withPool(chancePool(0.35F, ModItems.WONDERLAND_TEA.get(), 1, 2)));

        output.accept(ModEntities.RED_QUEEN.get().getDefaultLootTable(),
                LootTable.lootTable()
                        .withPool(poolRange(ModItems.LOOKING_GLASS_CRYSTAL.get(), 2, 5))
                        .withPool(chancePool(0.35F, ModItems.EAT_ME_CAKE.get(), 1, 2)));
    }

    private AnyOfCondition.Builder shouldSmeltLoot() {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return AnyOfCondition.anyOf(
                LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnFire(true))
                ),
                LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.DIRECT_ATTACKER,
                        EntityPredicate.Builder.entity().equipment(
                                EntityEquipmentPredicate.Builder.equipment().mainhand(
                                        ItemPredicate.Builder.item().withSubPredicate(
                                                ItemSubPredicates.ENCHANTMENTS,
                                                ItemEnchantmentsPredicate.enchantments(
                                                        List.of(new EnchantmentPredicate(
                                                                enchantments.getOrThrow(EnchantmentTags.SMELTS_LOOT),
                                                                MinMaxBounds.Ints.ANY))
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private LootPool.Builder meatPool(ItemLike rawMeat, int min, int max) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(rawMeat)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                        .apply(SmeltItemFunction.smelted().when(shouldSmeltLoot()))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                this.registries, UniformGenerator.between(0.0F, 1.0F))));
    }

    private static LootPool.Builder poolRange(ItemLike item, int min, int max) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))));
    }

    private static LootPool.Builder chancePool(float chance, ItemLike item, int min, int max) {
        return poolRange(item, min, max)
                .when(LootItemRandomChanceCondition.randomChance(chance));
    }
}
