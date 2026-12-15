package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Set;
import java.util.stream.Collectors;

public class ModBlockLootProvider extends BlockLootSubProvider {

    public ModBlockLootProvider(HolderLookup.Provider lookupProvider) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), lookupProvider);
    }

    @Override
    protected void generate() {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);

        ModBlocks.ALL_BLOCKS.forEach(deferred -> {
            Block block = deferred.get();
            if (isGlassBlocks(block)) {
                dropWhenSilkTouch(block);
            } else if (block == ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get()) {
                // Mirrors AE2 Flawless Budding Quartz: Silk Touch degrades to Flawed; normal drops Crystal Block
                add(block, createSilkTouchOrDegraded(block, ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get(), ModBlocks.SAKURA_CRYSTAL_BLOCK.get()));
            } else if (block == ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get()) {
                add(block, createSilkTouchOrDegraded(block, ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get(), ModBlocks.SAKURA_CRYSTAL_BLOCK.get()));
            } else if (block == ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get()) {
                add(block, createSilkTouchOrDegraded(block, ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get(), ModBlocks.SAKURA_CRYSTAL_BLOCK.get()));
            } else if (block == ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get()) {
                dropOther(block, ModBlocks.SAKURA_CRYSTAL_BLOCK.get());
            } else if (block == ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get()
                    || block == ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get()
                    || block == ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get()) {
                // Buds: Silk Touch -> self; Normal -> 1x Sakura Crystal Dust
                add(block, createSilkTouchDispatchTable(
                        block,
                        applyExplosionDecay(block, LootItem.lootTableItem(ModItems.SAKURA_CRYSTAL_DUST.get()))
                ));
            } else if (block == ModBlocks.SAKURA_CRYSTAL_CLUSTER.get()) {
                // Cluster: Silk Touch -> self; Normal -> 4x Sakura Crystal with Fortune bonus
                add(block, createSilkTouchDispatchTable(
                        block,
                        applyExplosionDecay(block, LootItem.lootTableItem(ModItems.SAKURA_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE))))
                ));
            } else {
                dropSelf(block);
            }
        });
    }

    private LootTable.Builder createSilkTouchOrDegraded(Block minedBlock, Block silkTouchDrop, Block normalDrop) {
        return LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(silkTouchDrop)
                                .when(hasSilkTouch())
                                .otherwise(applyExplosionDecay(minedBlock, LootItem.lootTableItem(normalDrop))))
        );
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.ALL_BLOCKS.stream()
                .map(DeferredBlock::get)
                .collect(Collectors.toList());
    }

    private static boolean isGlassBlocks(Block block) {
        return block == ModBlocks.SAKURA_RIURI.get()
                || block == ModBlocks.SAKURA_MEMORIAL_RIURI.get();
    }
}
