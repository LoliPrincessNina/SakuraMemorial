package com.sakurarina.sakuramemorial.util;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> ICE_PROJECTILES = TagKey.create(
                Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ice_projectiles")
        );
    }

    public static class Blocks {
        public static final TagKey<Block> INCORRECT_FOR_COSMILITE_OMNI_TOOL = TagKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "incorrect_for_cosmilite_omni_tool")
        );
    }

    public static class Items {
        public static final TagKey<Item> STORAGE_BLOCKS_ASTRAL = tag("c", "storage_blocks/astral");
        public static final TagKey<Item> STORAGE_BLOCKS_ENLIGHTENED_ASTRAL = tag("c", "storage_blocks/enlightened_astral");
        public static final TagKey<Item> STORAGE_BLOCKS_SAKURA = tag("c", "storage_blocks/sakura");
        public static final TagKey<Item> STORAGE_BLOCKS_GALVANIZED_SAKURA = tag("c", "storage_blocks/galvanized_sakura");
        public static final TagKey<Item> STORAGE_BLOCKS_SAKURA_CRYSTAL = tag("c", "storage_blocks/sakura_crystal");
        public static final TagKey<Item> STORAGE_BLOCKS_GALVANIZED_SAKURA_CRYSTAL = tag("c", "storage_blocks/galvanized_sakura_crystal");
        public static final TagKey<Item> STORAGE_BLOCKS_SAKURA_PEARL = tag("c", "storage_blocks/sakura_pearl");
        public static final TagKey<Item> STORAGE_BLOCKS_GALVANIZED_SAKURA_PEARL = tag("c", "storage_blocks/galvanized_sakura_pearl");
        public static final TagKey<Item> STORAGE_BLOCKS_GLACIAL_PRISM = tag("c", "storage_blocks/glacial_prism");
        public static final TagKey<Item> STORAGE_BLOCKS_SAKURA_MEMORIAL = tag("c", "storage_blocks/sakura_memorial");
        public static final TagKey<Item> GLASS_BLOCKS_SAKURA = tag("c", "glass_blocks/sakura");

        public static final TagKey<Item> MOLDS = tag("c", "molds");
        public static final TagKey<Item> MODULES = tag("c", "modules");
        public static final TagKey<Item> PRESSES = tag("c", "presses");

        public static final TagKey<Item> DUSTS_ASTRAL = tag("c", "dusts/astral");
        public static final TagKey<Item> DUSTS_SAKURA = tag("c", "dusts/sakura");
        public static final TagKey<Item> DUSTS_SAKURA_CRYSTAL = tag("c", "dusts/sakura_crystal");
        public static final TagKey<Item> DUSTS_SAKURA_PEARL = tag("c", "dusts/sakura_pearl");
        public static final TagKey<Item> DUSTS_GLACIAL = tag("c", "dusts/glacial");
        public static final TagKey<Item> DUSTS_GLACIAL_PRISM = tag("c", "dusts/glacial_prism");
        public static final TagKey<Item> DUSTS_SAKURA_MEMORIAL = tag("c", "dusts/sakura_memorial");

        public static final TagKey<Item> NUGGETS_ASTRAL = tag("c", "nuggets/astral");
        public static final TagKey<Item> NUGGETS_SAKURA = tag("c", "nuggets/sakura");
        public static final TagKey<Item> NUGGETS_SAKURA_MEMORIAL = tag("c", "nuggets/sakura_memorial");

        public static final TagKey<Item> INGOTS_ASTRAL = tag("c", "ingots/astral");
        public static final TagKey<Item> INGOTS_ENLIGHTENED_ASTRAL = tag("c", "ingots/enlightened_astral");
        public static final TagKey<Item> INGOTS_SAKURA = tag("c", "ingots/sakura");
        public static final TagKey<Item> INGOTS_GALVANIZED_SAKURA = tag("c", "ingots/galvanized_sakura");
        public static final TagKey<Item> INGOTS_SAKURA_MEMORIAL = tag("c", "ingots/sakura_memorial");

        public static final TagKey<Item> GEMS_SAKURA_CRYSTAL = tag("c", "gems/sakura_crystal");
        public static final TagKey<Item> GEMS_GALVANIZED_SAKURA_CRYSTAL = tag("c", "gems/galvanized_sakura_crystal");
        public static final TagKey<Item> GEMS_SAKURA_PEARL = tag("c", "gems/sakura_pearl");
        public static final TagKey<Item> GEMS_GALVANIZED_SAKURA_PEARL = tag("c", "gems/galvanized_sakura_pearl");
        public static final TagKey<Item> GEMS_GLACIAL_PRISM = tag("c", "gems/glacial_prism");
        public static final TagKey<Item> GEMS_STARDUST_SHARD = tag("c", "gems/stardust_shard");

        public static final TagKey<Item> CIRCUITS = tag("c", "circuits");
        public static final TagKey<Item> CIRCUITS_ENLIGHTENED_ASTRAL = tag("c", "circuits/enlightened_astral");
        public static final TagKey<Item> CIRCUITS_SAKURA_MEMORIAL = tag("c", "circuits/sakura_memorial");
        public static final TagKey<Item> CIRCUITS_MIRACLE = tag("c", "circuits/miracle");
        public static final TagKey<Item> PROCESSORS = tag("c", "processors");
        public static final TagKey<Item> PROCESSORS_SAKURA_MEMORIAL = tag("c", "processors/sakura_memorial");
        public static final TagKey<Item> PROCESSORS_MIRACLE = tag("c", "processors/miracle");
        public static final TagKey<Item> DYES_SAKURA = tag("c", "dyes/sakura");

        public static final TagKey<Item> COINS = tag("c", "coins");
        public static final TagKey<Item> COINS_COPPER = tag("c", "coins/copper");
        public static final TagKey<Item> COINS_IRON = tag("c", "coins/iron");
        public static final TagKey<Item> COINS_GOLD = tag("c", "coins/gold");
        public static final TagKey<Item> COINS_SAKURA = tag("c", "coins/sakura");
        public static final TagKey<Item> COINS_DIAMOND = tag("c", "coins/diamond");
        public static final TagKey<Item> COINS_GLACIAL = tag("c", "coins/glacial");
        public static final TagKey<Item> COINS_NETHERITE = tag("c", "coins/netherite");
        public static final TagKey<Item> COINS_SAKURA_MEMORIAL = tag("c", "coins/sakura_memorial");
        public static final TagKey<Item> COINS_MIRACLE = tag("c", "coins/miracle");
        public static final TagKey<Item> COINS_FATHOMLESS = tag("c", "coins/fathomless");

        public static final TagKey<Item> JUNK_CONDENSE_BLACKLIST = tag(SakuraMemorial.MOD_ID, "junk_condense_blacklist");
        public static final TagKey<Item> JUNK_CONDENSE_WHITELIST = tag(SakuraMemorial.MOD_ID, "junk_condense_whitelist");

        private static TagKey<Item> tag(String namespace, String path) {
            return TagKey.create(Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(namespace, path));
        }
    }
}