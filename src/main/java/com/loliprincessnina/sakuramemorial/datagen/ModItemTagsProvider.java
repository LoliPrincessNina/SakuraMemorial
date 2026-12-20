package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.util.ModTags;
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
                                .add(ModBlocks.SAKURA_PEARL_BLOCK.asItem())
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
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA_PEARL)
                                .add(ModBlocks.SAKURA_PEARL_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_GLACIAL_PRISM)
                                .add(ModBlocks.GLACIAL_PRISM_BLOCK.asItem());
                tag(ModTags.Items.STORAGE_BLOCKS_SAKURA_MEMORIAL)
                                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.asItem());

                tag(Tags.Items.GLASS_BLOCKS)
                                .add(ModBlocks.SAKURA_RIURI.asItem());
                tag(ModTags.Items.GLASS_BLOCKS_SAKURA)
                                .add(ModBlocks.SAKURA_RIURI.asItem());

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
                                .add(ModItems.GLACIAL_PRISM.get());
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

                tag(ModTags.Items.CIRCUITS)
                                .add(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get())
                                .add(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get());
                tag(ModTags.Items.CIRCUITS_ENLIGHTENED_ASTRAL)
                                .add(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get());
                tag(ModTags.Items.CIRCUITS_SAKURA_MEMORIAL)
                                .add(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get());
                tag(ModTags.Items.PROCESSORS)
                                .add(ModItems.SAKURA_MEMORIAL_PROCESSOR.get());
                tag(ModTags.Items.PROCESSORS_SAKURA_MEMORIAL)
                                .add(ModItems.SAKURA_MEMORIAL_PROCESSOR.get());
                tag(Tags.Items.DYES)
                                .add(ModItems.SAKURA_DYE.get());
                tag(ModTags.Items.DYES_SAKURA)
                                .add(ModItems.SAKURA_DYE.get());

                tag(ModTags.Items.COINS)
                                .add(ModItems.COPPER_COIN.get())
                                .add(ModItems.IRON_COIN.get())
                                .add(ModItems.GOLD_COIN.get())
                                .add(ModItems.DIAMOND_COIN.get())
                                .add(ModItems.NETHERITE_COIN.get())
                                .add(ModItems.SAKURA_MEMORIAL_COIN.get());
                tag(ModTags.Items.COINS_COPPER).add(ModItems.COPPER_COIN.get());
                tag(ModTags.Items.COINS_IRON).add(ModItems.IRON_COIN.get());
                tag(ModTags.Items.COINS_GOLD).add(ModItems.GOLD_COIN.get());
                tag(ModTags.Items.COINS_DIAMOND).add(ModItems.DIAMOND_COIN.get());
                tag(ModTags.Items.COINS_NETHERITE).add(ModItems.NETHERITE_COIN.get());
                tag(ModTags.Items.COINS_SAKURA_MEMORIAL).add(ModItems.SAKURA_MEMORIAL_COIN.get());

                // Cryo-Saber: Sword, Axe & Hoe tags + enchantment compatibility
                tag(ItemTags.SWORDS).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.AXES).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.HOES).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.SWORD_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.WEAPON_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.MINING_ENCHANTABLE).add(ModItems.CRYO_SABER.get());
                tag(ItemTags.MINING_LOOT_ENCHANTABLE).add(ModItems.CRYO_SABER.get());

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
        }
}