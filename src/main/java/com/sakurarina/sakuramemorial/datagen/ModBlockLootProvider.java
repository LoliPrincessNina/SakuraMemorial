package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraMonolithBlock;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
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
            if (isSilkTouchGlass(block)) {
                dropWhenSilkTouch(block);
            } else if (block instanceof SlabBlock) {
                add(block, createSlabItemTable(block));
            } else if (block instanceof DoorBlock) {
                add(block, createDoorTable(block));
            } else if (block instanceof SakuraMonolithBlock) {
                add(block, createSinglePropConditionTable(
                        block,
                        SakuraMonolithBlock.PART,
                        SakuraMonolithBlock.MonolithPart.LOWER
                ));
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
            } else if (block == ModBlocks.QUEEN_TRIAL_ALTAR.get()
                    || block == ModBlocks.CHESS_PROMOTION_PEDESTAL.get()) {
                // Uses .noLootTable() / Bedrock properties since these blocks are permanently unbreakable
            } else if (block == ModBlocks.MNEMOSYNE_NODE.get()
                    || block == ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get()) {
                // Handled by Block#playerWillDestroy to preserve NBT custom data / PairId cleanly without duplicate drops
                add(block, LootTable.lootTable());
            } else if (block == ModBlocks.WONDERLAND_GRASS_BLOCK.get()) {
                add(block, createSingleItemTableWithSilkTouch(block, ModBlocks.WONDERLAND_SOIL.get()));
            } else if (block == ModBlocks.WONDERLAND_STONE.get()) {
                add(block, createSingleItemTableWithSilkTouch(block, ModBlocks.WONDERLAND_COBBLESTONE.get()));
            } else if (block == ModBlocks.LOOKING_GLASS_ORE.get()) {
                add(block, createSilkTouchDispatchTable(
                        block,
                        applyExplosionDecay(block, LootItem.lootTableItem(ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(
                                        net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(1.0F, 2.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE))))
                ));
            } else if (block == ModBlocks.GLACIAL_ORE.get()) {
                add(block, createOreDrop(block, ModItems.GLACIAL_PRISM.get()));
            } else if (block == ModBlocks.TUMTUM_LEAVES.get()) {
                add(block, createLeavesDrops(block, ModBlocks.TUMTUM_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (block == ModBlocks.TEA_BLOSSOM_LEAVES.get()) {
                add(block, createLeavesDrops(block, ModBlocks.TEA_BLOSSOM_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (block instanceof StructureProtectedBlock
                    || block == ModBlocks.LOOKING_GLASS_ANCHOR.get()
                    || block == ModBlocks.WONDERLAND_KEYHOLE_DOOR.get()) {
                add(block, LootTable.lootTable().withPool(
                        applyExplosionCondition(block, LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(block))
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(StructureProtectedBlock.FROM_STRUCTURE, false))))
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
                .filter(b -> b != ModBlocks.QUEEN_TRIAL_ALTAR.get()
                        && b != ModBlocks.CHESS_PROMOTION_PEDESTAL.get())
                .collect(Collectors.toList());
    }

    private static boolean isSilkTouchGlass(Block block) {
        return block == ModBlocks.SAKURA_RIURI.get()
                || block == ModBlocks.SAKURA_MEMORIAL_RIURI.get()
                || block == ModBlocks.SAKURA_RIURI_PANE.get()
                || block == ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.get()
                || block == ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get()
                || block == ModBlocks.LOOKING_GLASS_BLOCK.get();
    }
}
