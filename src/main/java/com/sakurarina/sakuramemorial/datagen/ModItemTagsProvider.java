package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {

        public ModItemTagsProvider(PackOutput output,
                        CompletableFuture<HolderLookup.Provider> lookupProvider,
                        CompletableFuture<TagsProvider.TagLookup<Block>> blockTagsProvider,
                        ExistingFileHelper existingFileHelper) {
                super(output, lookupProvider, blockTagsProvider, SakuraMemorial.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
                tag(Tags.Items.STORAGE_BLOCKS)
                                .add(ModBlocks.ASTRAL_BLOCK.asItem())
                                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.asItem())
                                .add(ModBlocks.SAKURA_BLOCK.asItem())
                                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.asItem())
                                .add(ModBlocks.SAKURA_CRYSTAL_BLOCK.asItem())
                                .add(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.asItem())
                                .add(ModBlocks.SAKURA_PEARL_BLOCK.asItem())
                                .add(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.asItem())
                                .add(ModBlocks.GLACIAL_PRISM_BLOCK.asItem())
                                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_ASTRAL)
                                .add(ModBlocks.ASTRAL_BLOCK.asItem())
                                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_ENLIGHTENED_ASTRAL)
                                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA)
                                .add(ModBlocks.SAKURA_BLOCK.asItem())
                                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA)
                                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA_CRYSTAL)
                                .add(ModBlocks.SAKURA_CRYSTAL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA_CRYSTAL)
                                .add(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA_PEARL)
                                .add(ModBlocks.SAKURA_PEARL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA_PEARL)
                                .add(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_GLACIAL_PRISM)
                                .add(ModBlocks.GLACIAL_PRISM_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA_MEMORIAL)
                                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.asItem());

                tag(Tags.Items.GLASS_BLOCKS)
                                .add(ModBlocks.SAKURA_RIURI.asItem())
                                .add(ModBlocks.SAKURA_MEMORIAL_RIURI.asItem())
                                .add(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.asItem())
                                .add(ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.asItem());
                tag(ModTags.Items.GLASS_BLOCKS_SAKURA)
                                .add(ModBlocks.SAKURA_RIURI.asItem());
                tag(Tags.Items.GLASS_PANES)
                                .add(ModBlocks.SAKURA_RIURI_PANE.asItem())
                                .add(ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.asItem());

                copy(net.minecraft.tags.BlockTags.STAIRS, ItemTags.STAIRS);
                copy(net.minecraft.tags.BlockTags.SLABS, ItemTags.SLABS);
                copy(net.minecraft.tags.BlockTags.WALLS, ItemTags.WALLS);
                copy(net.minecraft.tags.BlockTags.FENCES, ItemTags.FENCES);
                copy(net.minecraft.tags.BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
                copy(net.minecraft.tags.BlockTags.DOORS, ItemTags.DOORS);
                copy(net.minecraft.tags.BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);

                tag(ModTags.Items.PRESSES)
                                .add(ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                                .add(ModItems.SAKURA_MEMORIAL_PRESS.get())
                                .add(ModItems.COSMILITE_PRESS.get());

                tag(ModTags.Items.MODULES)
                                .add(ModItems.BLANK_MODULE.get())
                                .add(ModItems.FILLED_MODULE.get())
                                .addOptional(ResourceLocation.parse("ae2:tiny_tnt"))
                                .addOptional(ResourceLocation.parse("ae2lt:overload_tnt"));

                tag(Tags.Items.DUSTS)
                                .add(ModItems.ASTRAL_DUST.get())
                                .add(ModItems.SAKURA_DUST.get())
                                .add(ModItems.SAKURA_CRYSTAL_DUST.get())
                                .add(ModItems.SAKURA_PEARL_DUST.get())
                                .add(ModItems.GLACIAL_DUST.get())
                                .add(ModItems.SAKURA_MEMORIAL_DUST.get());
                tag(ModTags.Items.DUSTS_ASTRAL)
                                .add(ModItems.ASTRAL_DUST.get());
                tag(ModTags.Items.DUSTS_SAKURA)
                                .add(ModItems.SAKURA_DUST.get());
                tag(ModTags.Items.DUSTS_SAKURA_CRYSTAL)
                                .add(ModItems.SAKURA_CRYSTAL_DUST.get());
                tag(ModTags.Items.DUSTS_SAKURA_PEARL)
                                .add(ModItems.SAKURA_PEARL_DUST.get());
                tag(ModTags.Items.DUSTS_GLACIAL)
                                .add(ModItems.GLACIAL_DUST.get());
                tag(ModTags.Items.DUSTS_GLACIAL_PRISM)
                                .add(ModItems.GLACIAL_DUST.get());
                tag(ModTags.Items.DUSTS_SAKURA_MEMORIAL)
                                .add(ModItems.SAKURA_MEMORIAL_DUST.get());

                tag(Tags.Items.NUGGETS)
                                .add(ModItems.ASTRAL_NUGGET.get())
                                .add(ModItems.SAKURA_NUGGET.get())
                                .add(ModItems.SAKURA_MEMORIAL_NUGGET.get());
                tag(ModTags.Items.NUGGETS_ASTRAL)
                                .add(ModItems.ASTRAL_NUGGET.get());
                tag(ModTags.Items.NUGGETS_SAKURA)
                                .add(ModItems.SAKURA_NUGGET.get());
                tag(ModTags.Items.NUGGETS_SAKURA_MEMORIAL)
                                .add(ModItems.SAKURA_MEMORIAL_NUGGET.get());

                tag(Tags.Items.INGOTS)
                                .add(ModItems.ASTRAL_INGOT.get())
                                .add(ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                                .add(ModItems.SAKURA_INGOT.get())
                                .add(ModItems.GALVANIZED_SAKURA_INGOT.get())
                                .add(ModItems.SAKURA_MEMORIAL_ALLOY.get());
                tag(ModTags.Items.INGOTS_ASTRAL)
                                .add(ModItems.ASTRAL_INGOT.get())
                                .add(ModItems.ENLIGHTENED_ASTRAL_INGOT.get());
                tag(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL)
                                .add(ModItems.ENLIGHTENED_ASTRAL_INGOT.get());
                tag(ModTags.Items.INGOTS_SAKURA)
                                .add(ModItems.SAKURA_INGOT.get())
                                .add(ModItems.GALVANIZED_SAKURA_INGOT.get());
                tag(ModTags.Items.INGOTS_GALVANIZED_SAKURA)
                                .add(ModItems.GALVANIZED_SAKURA_INGOT.get());
                tag(ModTags.Items.INGOTS_SAKURA_MEMORIAL)
                                .add(ModItems.SAKURA_MEMORIAL_ALLOY.get());

                tag(Tags.Items.GEMS)
                                .add(ModItems.SAKURA_CRYSTAL.get())
                                .add(ModItems.GALVANIZED_SAKURA_CRYSTAL.get())
                                .add(ModItems.SAKURA_PEARL.get())
                                .add(ModItems.GALVANIZED_SAKURA_PEARL.get())
                                .add(ModItems.GLACIAL_PRISM.get())
                                .add(ModItems.STARDUST_SHARD.get());
                tag(ModTags.Items.GEMS_SAKURA_CRYSTAL)
                                .add(ModItems.SAKURA_CRYSTAL.get())
                                .add(ModItems.GALVANIZED_SAKURA_CRYSTAL.get());
                tag(ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL)
                                .add(ModItems.GALVANIZED_SAKURA_CRYSTAL.get());
                tag(ModTags.Items.GEMS_SAKURA_PEARL)
                                .add(ModItems.SAKURA_PEARL.get())
                                .add(ModItems.GALVANIZED_SAKURA_PEARL.get());
                tag(ModTags.Items.GEMS_GALVANIZED_SAKURA_PEARL)
                                .add(ModItems.GALVANIZED_SAKURA_PEARL.get());
                tag(ModTags.Items.GEMS_GLACIAL_PRISM)
                                .add(ModItems.GLACIAL_PRISM.get());
                tag(ModTags.Items.GEMS_STARDUST_SHARD)
                                .add(ModItems.STARDUST_SHARD.get());

                tag(ModTags.Items.CIRCUITS)
                                .add(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get())
                                .add(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get())
                                .add(ModItems.MIRACLE_WAFER.get());
                tag(ModTags.Items.CIRCUITS_ENLIGHTENED_ASTRAL)
                                .add(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get());
                tag(ModTags.Items.CIRCUITS_SAKURA_MEMORIAL)
                                .add(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get());
                tag(ModTags.Items.CIRCUITS_MIRACLE)
                                .add(ModItems.MIRACLE_WAFER.get());
                tag(ModTags.Items.PROCESSORS)
                                .add(ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                                .add(ModItems.MIRACLE_PROCESSOR.get());
                tag(ModTags.Items.PROCESSORS_SAKURA_MEMORIAL)
                                .add(ModItems.SAKURA_MEMORIAL_PROCESSOR.get());
                tag(ModTags.Items.PROCESSORS_MIRACLE)
                                .add(ModItems.MIRACLE_PROCESSOR.get());
                tag(Tags.Items.DYES)
                                .add(ModItems.SAKURA_DYE.get());
                tag(ModTags.Items.DYES_SAKURA)
                                .add(ModItems.SAKURA_DYE.get());

                tag(ModTags.Items.COINS)
                                .add(ModItems.COPPER_COIN.get())
                                .add(ModItems.IRON_COIN.get())
                                .add(ModItems.GOLD_COIN.get())
                                .add(ModItems.SAKURA_COIN.get())
                                .add(ModItems.DIAMOND_COIN.get())
                                .add(ModItems.GLACIAL_COIN.get())
                                .add(ModItems.NETHERITE_COIN.get())
                                .add(ModItems.SAKURA_MEMORIAL_COIN.get())
                                .add(ModItems.MIRACLE_COIN.get())
                                .add(ModItems.FATHOMLESS_COIN.get());
                tag(ModTags.Items.COINS_COPPER).add(ModItems.COPPER_COIN.get());
                tag(ModTags.Items.COINS_IRON).add(ModItems.IRON_COIN.get());
                tag(ModTags.Items.COINS_GOLD).add(ModItems.GOLD_COIN.get());
                tag(ModTags.Items.COINS_SAKURA).add(ModItems.SAKURA_COIN.get());
                tag(ModTags.Items.COINS_DIAMOND).add(ModItems.DIAMOND_COIN.get());
                tag(ModTags.Items.COINS_GLACIAL).add(ModItems.GLACIAL_COIN.get());
                tag(ModTags.Items.COINS_NETHERITE).add(ModItems.NETHERITE_COIN.get());
                tag(ModTags.Items.COINS_SAKURA_MEMORIAL).add(ModItems.SAKURA_MEMORIAL_COIN.get());
                tag(ModTags.Items.COINS_MIRACLE).add(ModItems.MIRACLE_COIN.get());
                tag(ModTags.Items.COINS_FATHOMLESS).add(ModItems.FATHOMLESS_COIN.get());

                // Cryo-Saber: Sword, Axe & Hoe tags + enchantment compatibility
                tag(ItemTags.SWORDS).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.AXES).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.HOES).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.SWORD_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.WEAPON_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.MINING_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.MINING_LOOT_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                // Mystical Agriculture & Malum soft-compat weapon tags
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("mysticalagriculture", "enchantable/mystical_enlightenment")))
                                .add(ModItems.CRYO_SABER.get());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("mysticalagriculture", "enchantable/soul_siphoner")))
                                .add(ModItems.CRYO_SABER.get());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("malum", "soul_shatter_capable_weapon")))
                                .add(ModItems.CRYO_SABER.get())
                                .add(ModItems.AURORA_BOW.get());

                // Aurora Bow: Bow & Crossbow enchantment tags (Quick Charge, Infinity, Mending excluded in AuroraBowItem)
                tag(ItemTags.BOW_ENCHANTABLE).add(ModItems.AURORA_BOW.get());
                tag(ItemTags.CROSSBOW_ENCHANTABLE).add(ModItems.AURORA_BOW.get());
                tag(Tags.Items.TOOLS_BOW).add(ModItems.AURORA_BOW.get());

                // Cosmilite Omni-Tool: Unbreaking/modded tool enchants via supportsEnchantment + standard wrench tags
                tag(Tags.Items.TOOLS).add(ModItems.COSMILITE_OMNI_TOOL.get());
                tag(Tags.Items.TOOLS_WRENCH).add(ModItems.COSMILITE_OMNI_TOOL.get());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "wrenches")))
                                .add(ModItems.COSMILITE_OMNI_TOOL.get());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("ae2", "quartz_wrench")))
                                .add(ModItems.COSMILITE_OMNI_TOOL.get());
                tag(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.COSMILITE_OMNI_TOOL.get());

                // Memorial Riuri Armor Set: slot & armor enchantment tags
                tag(ItemTags.HEAD_ARMOR).add(ModItems.MEMORIAL_RIURI_VEIL.get());
                tag(ItemTags.CHEST_ARMOR).add(ModItems.MEMORIAL_RIURI_PLUME.get());
                tag(ItemTags.LEG_ARMOR).add(ModItems.MEMORIAL_RIURI_SILKS.get());
                tag(ItemTags.FOOT_ARMOR).add(ModItems.MEMORIAL_RIURI_CHIMES.get());
                tag(ItemTags.HEAD_ARMOR_ENCHANTABLE).add(ModItems.MEMORIAL_RIURI_VEIL.get());
                tag(ItemTags.CHEST_ARMOR_ENCHANTABLE).add(ModItems.MEMORIAL_RIURI_PLUME.get());
                tag(ItemTags.LEG_ARMOR_ENCHANTABLE).add(ModItems.MEMORIAL_RIURI_SILKS.get());
                tag(ItemTags.FOOT_ARMOR_ENCHANTABLE).add(ModItems.MEMORIAL_RIURI_CHIMES.get());
                tag(ItemTags.ARMOR_ENCHANTABLE)
                                .add(ModItems.MEMORIAL_RIURI_VEIL.get())
                                .add(ModItems.MEMORIAL_RIURI_PLUME.get())
                                .add(ModItems.MEMORIAL_RIURI_SILKS.get())
                                .add(ModItems.MEMORIAL_RIURI_CHIMES.get());
                tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                                .add(ModItems.MEMORIAL_RIURI_VEIL.get())
                                .add(ModItems.MEMORIAL_RIURI_PLUME.get())
                                .add(ModItems.MEMORIAL_RIURI_SILKS.get())
                                .add(ModItems.MEMORIAL_RIURI_CHIMES.get());

                // Dedicated Curios custom slot tags (optional so tag loading never fails without Curios / AE2WTLib)
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "cryo_soul")))
                                .addOptional(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "cryo_soul"));
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "mnemosyne_terminal")))
                                .addOptional(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wireless_mnemosyne_terminal"));
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "pocket_watch")))
                                .add(ModItems.WHITE_RABBIT_POCKET_WATCH.get());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "head")))
                                .add(ModBlocks.AUTHOR_FUMO.asItem());
                tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                                .add(ModBlocks.AUTHOR_FUMO.asItem());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "music_discs")))
                                .add(ModItems.WONDERLAND_MUSIC_DISC.get());

                // Alice in Wonderland block/item tags
                copy(net.minecraft.tags.BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
                copy(net.minecraft.tags.BlockTags.PLANKS, ItemTags.PLANKS);
                copy(net.minecraft.tags.BlockTags.LEAVES, ItemTags.LEAVES);
                copy(net.minecraft.tags.BlockTags.SAPLINGS, ItemTags.SAPLINGS);
                copy(net.minecraft.tags.BlockTags.SMALL_FLOWERS, ItemTags.SMALL_FLOWERS);
                copy(net.minecraft.tags.BlockTags.DIRT, ItemTags.DIRT);
                tag(Tags.Items.GEMS).add(ModItems.LOOKING_GLASS_CRYSTAL.get());
                tag(Tags.Items.STORAGE_BLOCKS).add(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.asItem());
                tag(Tags.Items.GLASS_BLOCKS).add(ModBlocks.LOOKING_GLASS_BLOCK.asItem());

                // Top-level ORES tag only (intentionally no c:ores/<material> subtags)
                tag(Tags.Items.ORES)
                                .add(ModBlocks.LOOKING_GLASS_ORE.asItem())
                                .add(ModBlocks.SAKURA_ORE.asItem())
                                .add(ModBlocks.GLACIAL_ORE.asItem())
                                .add(ModBlocks.ASTRAL_ORE.asItem());

                // Wonderland Foods & Meats
                tag(Tags.Items.FOODS)
                                .add(ModItems.WONDERLAND_TEA.get())
                                .add(ModItems.EAT_ME_CAKE.get())
                                .add(ModItems.DRINK_ME_BOTTLE.get())
                                .add(ModItems.BEAUTIFUL_SOUP.get())
                                .add(ModItems.RAW_WONDERLAND_HARE.get())
                                .add(ModItems.COOKED_WONDERLAND_HARE.get())
                                .add(ModItems.RAW_DODO_MEAT.get())
                                .add(ModItems.COOKED_DODO_MEAT.get())
                                .add(ModItems.RAW_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.COOKED_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.RAW_GRYPHON_MEAT.get())
                                .add(ModItems.COOKED_GRYPHON_MEAT.get())
                                .add(ModItems.RAW_WONDERLAND_MORSEL.get())
                                .add(ModItems.COOKED_WONDERLAND_MORSEL.get())
                                .add(ModItems.RAW_JABBERWOCK_MEAT.get())
                                .add(ModItems.COOKED_JABBERWOCK_MEAT.get())
                                .add(ModItems.QUEEN_STOLEN_BERRY_TART.get())
                                .add(ModItems.MAD_TEA_GLAZED_HARE.get())
                                .add(ModItems.CAUCUS_HERB_ROAST_DODO.get())
                                .add(ModItems.TULGEY_MUSHROOM_GRYPHON_STEW.get())
                                .add(ModItems.ROYAL_JABBERWOCK_BANQUET.get());
                tag(Tags.Items.FOODS_RAW_MEAT)
                                .add(ModItems.RAW_WONDERLAND_HARE.get())
                                .add(ModItems.RAW_DODO_MEAT.get())
                                .add(ModItems.RAW_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.RAW_GRYPHON_MEAT.get())
                                .add(ModItems.RAW_WONDERLAND_MORSEL.get())
                                .add(ModItems.RAW_JABBERWOCK_MEAT.get());
                tag(Tags.Items.FOODS_COOKED_MEAT)
                                .add(ModItems.COOKED_WONDERLAND_HARE.get())
                                .add(ModItems.COOKED_DODO_MEAT.get())
                                .add(ModItems.COOKED_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.COOKED_GRYPHON_MEAT.get())
                                .add(ModItems.COOKED_WONDERLAND_MORSEL.get())
                                .add(ModItems.COOKED_JABBERWOCK_MEAT.get());
                tag(ItemTags.MEAT)
                                .add(ModItems.RAW_WONDERLAND_HARE.get())
                                .add(ModItems.COOKED_WONDERLAND_HARE.get())
                                .add(ModItems.RAW_DODO_MEAT.get())
                                .add(ModItems.COOKED_DODO_MEAT.get())
                                .add(ModItems.RAW_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.COOKED_MOCK_TURTLE_MEAT.get())
                                .add(ModItems.RAW_GRYPHON_MEAT.get())
                                .add(ModItems.COOKED_GRYPHON_MEAT.get())
                                .add(ModItems.RAW_WONDERLAND_MORSEL.get())
                                .add(ModItems.COOKED_WONDERLAND_MORSEL.get())
                                .add(ModItems.RAW_JABBERWOCK_MEAT.get())
                                .add(ModItems.COOKED_JABBERWOCK_MEAT.get());
                tag(Tags.Items.FOODS_PIE).add(ModItems.QUEEN_STOLEN_BERRY_TART.get());
                tag(Tags.Items.FOODS_SOUP)
                                .add(ModItems.BEAUTIFUL_SOUP.get())
                                .add(ModItems.TULGEY_MUSHROOM_GRYPHON_STEW.get());
                tag(Tags.Items.MUSHROOMS)
                                .add(ModBlocks.WONDERLAND_BLUE_MUSHROOM.asItem())
                                .add(ModBlocks.WONDERLAND_PINK_MUSHROOM.asItem());
        }
}