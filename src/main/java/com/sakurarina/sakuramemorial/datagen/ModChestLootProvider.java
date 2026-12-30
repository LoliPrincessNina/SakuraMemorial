package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeCompat;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.worldgen.ModLootTables;
import guideme.internal.GuideME;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.function.BiConsumer;

/**
 * Generates standard vanilla chest {@link LootTable} JSON files under
 * {@code data/sakuramemorial/loot_table/chests/} for lazy chest generation
 * (full native compatibility with Jade, Lootr, and Luck).
 */
public class ModChestLootProvider implements LootTableSubProvider {

    public ModChestLootProvider(HolderLookup.Provider registries) {
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(ModLootTables.SAKURA_MEMORIAL_HALL_CHEST, buildSakuraMemorialHallChest());
        output.accept(ModLootTables.POLAR_OBSERVATORY_CHEST, buildPolarObservatoryChest());
        output.accept(ModLootTables.LOST_ASTRAL_SHIP_CHEST, buildLostAstralShipChest());
        output.accept(ModLootTables.TREE_OF_MIRACLES_CHEST, buildTreeOfMiraclesChest());
        output.accept(ModLootTables.WHITE_RABBIT_HOUSE_CHEST, buildWhiteRabbitHouseChest());
        output.accept(ModLootTables.MAD_TEA_PARTY_CHEST, buildMadTeaPartyChest());
        output.accept(ModLootTables.CATERPILLAR_SANCTUARY_CHEST, buildCaterpillarSanctuaryChest());
        output.accept(ModLootTables.QUEEN_CROQUET_PALACE_CHEST, buildQueenCroquetPalaceChest());
        output.accept(ModLootTables.JABBERWOCK_TUMTUM_LAIR_CHEST, buildJabberwockLairChest());
        output.accept(ModLootTables.LOOKING_GLASS_CHESS_BOARD_CHEST, buildChessBoardChest());
        output.accept(ModLootTables.HUMPTY_HIGH_WALL_CHEST, buildHumptyWallChest());
        output.accept(ModLootTables.POOL_OF_TEARS_CHEST, buildPoolOfTearsChest());
        output.accept(ModLootTables.WONDERLAND_KEYHOLE_VAULT_CHEST, buildKeyholeVaultChest());
        output.accept(ModLootTables.WHITE_RABBIT_KEYHOLE_VAULT_CHEST, buildWhiteRabbitKeyholeVaultChest());
        output.accept(ModLootTables.QUEEN_KEYHOLE_VAULT_CHEST, buildQueenKeyholeVaultChest());
        output.accept(ModLootTables.LOBSTER_QUADRILLE_COVE_CHEST, buildLobsterQuadrilleCoveChest());
    }

    private static LootTable.Builder buildSakuraMemorialHallChest() {
        LootTable.Builder table = LootTable.lootTable();

        // 100% guaranteed: GuideME guidebook x1
        Item guideItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse("guideme:guide"));
        if (guideItem != Items.AIR) {
            table.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(guideItem)
                            .apply(SetComponentsFunction.setComponent(
                                    GuideME.GUIDE_ID_COMPONENT,
                                    GuideMeCompat.GUIDE_ID
                            ))));
        }

        // 100% guaranteed: Blank Module x2
        table.withPool(guaranteedItem(ModItems.BLANK_MODULE.get(), 2, 2));

        // 70% independent each: Sakura / Pearl / Crystal Dusts (8..16)
        table.withPool(chanceItem(0.70F, ModItems.SAKURA_DUST.get(), 8, 16));
        table.withPool(chanceItem(0.70F, ModItems.SAKURA_PEARL_DUST.get(), 8, 16));
        table.withPool(chanceItem(0.70F, ModItems.SAKURA_CRYSTAL_DUST.get(), 8, 16));

        // 50% independent each: Sakura Ingot / Pearl / Crystal (4..8)
        table.withPool(chanceItem(0.50F, ModItems.SAKURA_INGOT.get(), 4, 8));
        table.withPool(chanceItem(0.50F, ModItems.SAKURA_PEARL.get(), 4, 8));
        table.withPool(chanceItem(0.50F, ModItems.SAKURA_CRYSTAL.get(), 4, 8));

        // 100% guaranteed: 2..3 rolls of AE2 base materials (4..12 each)
        LootPool.Builder ae2Pool = LootPool.lootPool()
                .setRolls(UniformGenerator.between(2, 3));
        addExternalItem(ae2Pool, "ae2:certus_quartz_crystal", 1, 4, 12);
        addExternalItem(ae2Pool, "ae2:charged_certus_quartz_crystal", 1, 4, 12);
        addExternalItem(ae2Pool, "ae2:fluix_crystal", 1, 4, 12);
        addExternalItem(ae2Pool, "ae2:quartz_fiber", 1, 4, 12);
        table.withPool(ae2Pool);

        // 40%: Sakura Acceleration Card OR Sakura Energy Card (50%/50%, 3..5)
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.40F))
                .add(itemEntry(ModItems.SAKURA_ACCELERATION_CARD.get(), 1, 3, 5))
                .add(itemEntry(ModItems.SAKURA_ENERGY_CARD.get(), 1, 3, 5)));

        return table;
    }

    private static LootTable.Builder buildPolarObservatoryChest() {
        LootTable.Builder table = LootTable.lootTable();

        // 100% guaranteed: Glacial Prism OR Glacial Dust (50%/50%, 1..8)
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(itemEntry(ModItems.GLACIAL_PRISM.get(), 1, 1, 8))
                .add(itemEntry(ModItems.GLACIAL_DUST.get(), 1, 1, 8)));

        // 65%: Sakura Parallel Card OR Sakura Capacity Card (50%/50%, x1)
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.65F))
                .add(LootItem.lootTableItem(ModItems.SAKURA_PARALLEL_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.SAKURA_CAPACITY_CARD.get())));

        // 50%: AE Output Card x1
        table.withPool(chanceItem(0.50F, ModItems.AE_OUTPUT_CARD.get(), 1, 1));

        // 65%: AE2 Pink Smart Cable x8
        addChanceExternalItem(table, 0.65F, "ae2:pink_smart_cable", 8, 8);

        // Vanilla polar & prismarine supplies
        table.withPool(chanceItem(0.75F, Items.PRISMARINE_SHARD, 16, 64));
        table.withPool(chanceItem(0.75F, Items.PRISMARINE_CRYSTALS, 8, 32));
        table.withPool(chanceItem(0.80F, Items.SNOWBALL, 16, 16));
        table.withPool(chanceItem(0.60F, Items.SNOW_BLOCK, 1, 4));
        table.withPool(chanceItem(0.75F, Items.ICE, 4, 16));
        table.withPool(chanceItem(0.60F, Items.PACKED_ICE, 1, 8));
        table.withPool(chanceItem(0.45F, Items.BLUE_ICE, 1, 4));

        return table;
    }

    private static LootTable.Builder buildLostAstralShipChest() {
        LootTable.Builder table = LootTable.lootTable();

        // 100% guaranteed core items
        table.withPool(guaranteedItem(ModItems.ASTRAL_DUST.get(), 1, 4));
        table.withPool(guaranteedItem(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1, 1));
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.ENLIGHTENED_ASTRAL_PRESS.get()))
                .add(LootItem.lootTableItem(ModItems.SAKURA_MEMORIAL_PRESS.get())));

        // 100% guaranteed weighted 4-choice high-tier upgrade card pool (15% / 15% / 35% / 35%)
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.GLACIAL_CAPACITY_CARD.get()).setWeight(15))
                .add(LootItem.lootTableItem(ModItems.GLACIAL_PARALLEL_CARD.get()).setWeight(15))
                .add(LootItem.lootTableItem(ModItems.ASTRAL_ENERGY_CARD.get()).setWeight(35))
                .add(LootItem.lootTableItem(ModItems.ASTRAL_ACCELERATION_CARD.get()).setWeight(35)));

        // Mid-tier mod & AE2 materials
        addChanceExternalItem(table, 0.65F, "ae2:fluix_dust", 6, 16);
        addChanceExternalItem(table, 0.65F, "ae2:sky_dust", 6, 16);
        addChanceExternalItem(table, 0.25F, "ae2:controller", 1, 1);

        // Metals & Netherite
        table.withPool(chanceItem(0.65F, Items.COPPER_INGOT, 8, 16));
        table.withPool(chanceItem(0.65F, Items.IRON_INGOT, 8, 16));
        table.withPool(chanceItem(0.65F, Items.GOLD_INGOT, 8, 16));
        table.withPool(chanceItem(0.40F, Items.NETHERITE_SCRAP, 1, 3));
        table.withPool(chanceItem(0.10F, Items.NETHERITE_INGOT, 1, 1));

        return table;
    }

    private static LootTable.Builder buildTreeOfMiraclesChest() {
        LootTable.Builder table = LootTable.lootTable();

        // 100% guaranteed independent pools: Blank Module x1 & Miracle Matter x1
        table.withPool(guaranteedItem(ModItems.BLANK_MODULE.get(), 1, 1));
        table.withPool(guaranteedItem(ModItems.MIRACLE_MATTER.get(), 1, 1));

        // 100% guaranteed top-tier upgrade card 4-choice pool (25% each)
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.ASTRAL_PARALLEL_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_CAPACITY_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MIRACLE_ACCELERATION_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MIRACLE_ENERGY_CARD.get())));

        // Random endgame pool
        table.withPool(chanceItem(0.65F, ModItems.GALVANIZED_SAKURA_PEARL.get(), 4, 8));
        table.withPool(chanceItem(0.65F, ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 4, 8));
        table.withPool(chanceItem(0.65F, ModItems.GALVANIZED_SAKURA_INGOT.get(), 4, 8));
        table.withPool(chanceItem(0.75F, ModBlocks.ENERGY_CELL_ASTRAL.asItem(), 1, 1));

        return table;
    }

    private static LootTable.Builder buildWhiteRabbitHouseChest() {
        LootTable.Builder table = LootTable.lootTable();
        table.withPool(guaranteedItem(Items.CLOCK, 1, 1));
        table.withPool(guaranteedItem(Items.GOLDEN_CARROT, 2, 6));
        table.withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 2, 5));
        table.withPool(guaranteedItem(ModItems.DRINK_ME_BOTTLE.get(), 1, 2));
        table.withPool(guaranteedItem(ModItems.EAT_ME_CAKE.get(), 1, 2));
        table.withPool(chanceItem(0.35F, ModItems.WHITE_RABBIT_EGG.get(), 1, 1));
        table.withPool(chanceItem(0.20F, ModItems.WHITE_RABBIT_POCKET_WATCH.get(), 1, 1));
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.45F))
                .add(itemEntry(ModItems.SAKURA_CRYSTAL.get(), 2, 2, 6))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_ACCELERATION_CARD.get()).setWeight(1)));
        return table;
    }

    private static LootTable.Builder buildMadTeaPartyChest() {
        LootTable.Builder table = LootTable.lootTable();
        table.withPool(guaranteedItem(ModItems.WONDERLAND_TEA.get(), 2, 4));
        table.withPool(guaranteedItem(ModItems.EAT_ME_CAKE.get(), 1, 3));
        table.withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 3, 6));
        table.withPool(guaranteedItem(ModBlocks.TEA_BLOSSOM_SAPLING.get(), 2, 4));
        table.withPool(guaranteedItem(Items.CAKE, 1, 1));
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.35F))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_ENERGY_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_PARALLEL_CARD.get())));
        return table;
    }

    private static LootTable.Builder buildCaterpillarSanctuaryChest() {
        LootTable.Builder table = LootTable.lootTable();
        table.withPool(guaranteedItem(ModItems.DRINK_ME_BOTTLE.get(), 1, 2));
        table.withPool(guaranteedItem(ModItems.EAT_ME_CAKE.get(), 1, 2));
        table.withPool(guaranteedItem(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get(), 4, 8));
        table.withPool(guaranteedItem(ModBlocks.WONDERLAND_PINK_MUSHROOM.get(), 4, 8));
        table.withPool(guaranteedItem(ModBlocks.WONDERLAND_SPORE_LANTERN.get(), 2, 6));
        table.withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 3, 7));
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.40F))
                .add(itemEntry(ModItems.ASTRAL_DUST.get(), 2, 2, 6))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_CAPACITY_CARD.get()).setWeight(1)));
        return table;
    }

    private static LootTable.Builder buildQueenCroquetPalaceChest() {
        LootTable.Builder table = LootTable.lootTable();
        table.withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 4, 10));
        table.withPool(guaranteedItem(ModBlocks.CARD_SUIT_HEART_BLOCK.get(), 2, 4));
        table.withPool(guaranteedItem(ModBlocks.CARD_SUIT_SPADE_BLOCK.get(), 2, 4));
        table.withPool(guaranteedItem(ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get(), 2, 4));
        table.withPool(guaranteedItem(ModBlocks.CARD_SUIT_CLUB_BLOCK.get(), 2, 4));
        table.withPool(guaranteedItem(ModBlocks.WONDERLAND_RED_ROSE.get(), 4, 8));
        table.withPool(guaranteedItem(ModBlocks.HEART_PALACE_LAMP.get(), 2, 4));
        table.withPool(guaranteedItem(Items.GOLDEN_APPLE, 1, 2));
        table.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.50F))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_ACCELERATION_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_PARALLEL_CARD.get()))
                .add(LootItem.lootTableItem(ModItems.MEMORIAL_CAPACITY_CARD.get()))
                .add(itemEntry(ModItems.MIRACLE_MATTER.get(), 1, 1, 2)));
        return table;
    }

    private static LootTable.Builder buildJabberwockLairChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 4, 10))
                .withPool(chanceItem(0.75F, ModItems.JABBERWOCK_SCALE.get(), 1, 2))
                .withPool(guaranteedItem(ModItems.WONDERLAND_TEA.get(), 1, 3))
                .withPool(chanceItem(0.45F, Items.DIAMOND_SWORD, 1, 1))
                .withPool(chanceItem(0.40F, ModItems.MEMORIAL_ACCELERATION_CARD.get(), 1, 1));
    }

    private static LootTable.Builder buildChessBoardChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 3, 8))
                .withPool(guaranteedItem(ModBlocks.IVORY_CHESS_TILE.get(), 4, 12))
                .withPool(guaranteedItem(ModBlocks.ONYX_CHESS_TILE.get(), 4, 12))
                .withPool(guaranteedItem(Items.GOLDEN_APPLE, 1, 2))
                .withPool(chanceItem(0.35F, ModItems.WHITE_QUEEN_CROWN_CHARM.get(), 1, 1));
    }

    private static LootTable.Builder buildHumptyWallChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(Items.EGG, 2, 6))
                .withPool(guaranteedItem(Items.GOLDEN_CARROT, 2, 5))
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 2, 5))
                .withPool(guaranteedItem(ModItems.EAT_ME_CAKE.get(), 1, 2))
                .withPool(guaranteedItem(ModItems.FLAMINGO_MALLET.get(), 1, 1));
    }

    private static LootTable.Builder buildPoolOfTearsChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(ModItems.DRINK_ME_BOTTLE.get(), 2, 4))
                .withPool(guaranteedItem(ModItems.WONDERLAND_TEA.get(), 2, 4))
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 3, 7))
                .withPool(guaranteedItem(Items.PRISMARINE_CRYSTALS, 4, 12))
                .withPool(chanceItem(0.65F, ModItems.HEDGEHOG_BALL.get(), 1, 2));
    }

    private static LootTable.Builder buildKeyholeVaultChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(ModItems.DRINK_ME_BOTTLE.get(), 2, 3))
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 6, 12))
                .withPool(guaranteedItem(ModItems.MIRACLE_MATTER.get(), 1, 2))
                .withPool(chanceItem(0.60F, ModItems.WONDERLAND_MUSIC_DISC.get(), 1, 1))
                .withPool(chanceItem(0.50F, ModItems.WHITE_RABBIT_POCKET_WATCH.get(), 1, 1))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModItems.MEMORIAL_ACCELERATION_CARD.get()))
                        .add(LootItem.lootTableItem(ModItems.MEMORIAL_ENERGY_CARD.get()))
                        .add(LootItem.lootTableItem(ModItems.MEMORIAL_CAPACITY_CARD.get()))
                        .add(LootItem.lootTableItem(ModItems.MEMORIAL_PARALLEL_CARD.get())));
    }

    private static LootTable.Builder buildWhiteRabbitKeyholeVaultChest() {
        return buildKeyholeVaultChest()
                .withPool(guaranteedItem(ModBlocks.WHITE_RABBIT_PLUSH.get(), 1, 1));
    }

    private static LootTable.Builder buildQueenKeyholeVaultChest() {
        return buildKeyholeVaultChest()
                .withPool(guaranteedItem(ModBlocks.ROYAL_ROSE_TEASET.get(), 1, 1));
    }

    private static LootTable.Builder buildLobsterQuadrilleCoveChest() {
        return LootTable.lootTable()
                .withPool(guaranteedItem(ModItems.BEAUTIFUL_SOUP.get(), 1, 2))
                .withPool(guaranteedItem(ModItems.LOOKING_GLASS_CRYSTAL.get(), 4, 8))
                .withPool(guaranteedItem(Items.PRISMARINE_CRYSTALS, 6, 12))
                .withPool(guaranteedItem(Items.NAUTILUS_SHELL, 1, 2))
                .withPool(chanceItem(0.35F, ModItems.WONDERLAND_MUSIC_DISC.get(), 1, 1));
    }

    private static LootPool.Builder guaranteedItem(ItemLike item, int min, int max) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(itemEntry(item, 1, min, max));
    }

    private static LootPool.Builder chanceItem(float chance, ItemLike item, int min, int max) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(itemEntry(item, 1, min, max));
    }

    private static LootPoolSingletonContainer.Builder<?> itemEntry(ItemLike item, int weight, int min, int max) {
        LootPoolSingletonContainer.Builder<?> entry = LootItem.lootTableItem(item).setWeight(weight);
        if (min == max) {
            if (min != 1) {
                entry.apply(SetItemCountFunction.setCount(ConstantValue.exactly(min)));
            }
        } else {
            entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
        }
        return entry;
    }

    private static void addExternalItem(LootPool.Builder pool, String itemId, int weight, int min, int max) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
        if (item != Items.AIR) {
            pool.add(itemEntry(item, weight, min, max));
        }
    }

    private static void addChanceExternalItem(LootTable.Builder table, float chance, String itemId, int min, int max) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
        if (item != Items.AIR) {
            table.withPool(chanceItem(chance, item, min, max));
        }
    }
}
