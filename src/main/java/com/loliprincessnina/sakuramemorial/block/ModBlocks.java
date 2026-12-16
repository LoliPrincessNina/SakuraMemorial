package com.loliprincessnina.sakuramemorial.block;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModBlocks {

        public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SakuraMemorial.MOD_ID);
        public static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

        public static final DeferredBlock<Block> SAKURA_CRYSTAL_BLOCK = registerBlock("sakura_crystal_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(3f, 4f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .mapColor(MapColor.COLOR_PINK)));

        public static final DeferredBlock<Block> SAKURA_PEARL_BLOCK = registerBlock("sakura_pearl_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(3f, 4f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .mapColor(MapColor.COLOR_PINK)));

        public static final DeferredBlock<Block> ASTRAL_BLOCK = registerBlock("astral_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(10f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)));

        public static final DeferredBlock<Block> ENLIGHTENED_ASTRAL_BLOCK = registerBlock("enlightened_astral_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(10f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)));

        public static final DeferredBlock<Block> SAKURA_BLOCK = registerBlock("sakura_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(5f, 6f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.METAL)
                                        .mapColor(MapColor.COLOR_PINK)));

        public static final DeferredBlock<Block> GALVANIZED_SAKURA_BLOCK = registerBlock("galvanized_sakura_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(5f, 6f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.METAL)
                                        .lightLevel(state -> 8)
                                        .mapColor(MapColor.COLOR_PINK)));

        public static final DeferredBlock<Block> SAKURA_MEMORIAL_BLOCK = registerBlock("sakura_memorial_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(25f, 1800f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.ANCIENT_DEBRIS)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)));

        public static final DeferredBlock<Block> SAKURA_RIURI = registerBlock("sakura_riuri",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.3f)
                                        .noOcclusion()
                                        .sound(SoundType.GLASS)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .isValidSpawn((state, getter, pos, type) -> false)
                                        .isViewBlocking((state, getter, pos) -> false)
                                        .isSuffocating((state, getter, pos) -> false)));

        public static final DeferredBlock<Block> SAKURA_MEMORIAL_RIURI = registerBlock("sakura_memorial_riuri",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.3f)
                                        .noOcclusion()
                                        .sound(SoundType.GLASS)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .isValidSpawn((state, getter, pos, type) -> false)
                                        .isViewBlocking((state, getter, pos) -> false)
                                        .isSuffocating((state, getter, pos) -> false)));

        public static final DeferredBlock<Block> SAKURA_MACHINE_CORE = registerBlock("sakura_machine_core",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(5f, 6f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.METAL)
                                        .mapColor(MapColor.COLOR_PINK)));

        public static final DeferredBlock<Block> SAKURA_MEMORIAL_MACHINE_CORE = registerBlock(
                        "sakura_memorial_machine_core",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(25f, 1800f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.ANCIENT_DEBRIS)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)));

        // 繁櫻水晶母岩（破損 / 開裂 / 有瑕 / 無瑕）
        public static final DeferredBlock<BuddingSakuraCrystalBlock> DAMAGED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "damaged_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false, SAKURA_CRYSTAL_BLOCK));
        public static final DeferredBlock<BuddingSakuraCrystalBlock> CHIPPED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "chipped_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false,
                                        DAMAGED_BUDDING_SAKURA_CRYSTAL));
        public static final DeferredBlock<BuddingSakuraCrystalBlock> FLAWED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "flawed_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false,
                                        CHIPPED_BUDDING_SAKURA_CRYSTAL));
        public static final DeferredBlock<BuddingSakuraCrystalBlock> FLAWLESS_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "flawless_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), true, null));

        // 繁櫻水晶芽與晶簇
        public static final DeferredBlock<AmethystClusterBlock> SMALL_SAKURA_CRYSTAL_BUD = registerBlock(
                        "small_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(3.0F, 4.0F, clusterProperties(1, SoundType.SMALL_AMETHYST_BUD)));
        public static final DeferredBlock<AmethystClusterBlock> MEDIUM_SAKURA_CRYSTAL_BUD = registerBlock(
                        "medium_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(4.0F, 3.0F,
                                        clusterProperties(2, SoundType.MEDIUM_AMETHYST_BUD)));
        public static final DeferredBlock<AmethystClusterBlock> LARGE_SAKURA_CRYSTAL_BUD = registerBlock(
                        "large_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(5.0F, 3.0F, clusterProperties(4, SoundType.LARGE_AMETHYST_BUD)));
        public static final DeferredBlock<AmethystClusterBlock> SAKURA_CRYSTAL_CLUSTER = registerBlock(
                        "sakura_crystal_cluster",
                        () -> new AmethystClusterBlock(7.0F, 3.0F, clusterProperties(5, SoundType.AMETHYST_CLUSTER)));

        public static final DeferredBlock<SakuraMachineBlock> SAKURA_PHASOR = registerMachine(
                        SakuraMachineType.SAKURA_PHASOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_CALCINER = registerMachine(
                        SakuraMachineType.SAKURA_CALCINER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_GERMINATOR = registerMachine(
                        SakuraMachineType.SAKURA_GERMINATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_COLLAPSOR = registerMachine(
                        SakuraMachineType.SAKURA_COLLAPSOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_SYNTHESIZER = registerMachine(
                        SakuraMachineType.SAKURA_SYNTHESIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_DISINTEGRATOR = registerMachine(
                        SakuraMachineType.SAKURA_DISINTEGRATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_POLYMERIZER = registerMachine(
                        SakuraMachineType.SAKURA_POLYMERIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_REFLUENTOR = registerMachine(
                        SakuraMachineType.SAKURA_REFLUENTOR);
        public static final DeferredBlock<SakuraMachineBlock> OMNI_GALVANIZER = registerMachine(
                        SakuraMachineType.OMNI_GALVANIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_GENERATOR = registerMachine(
                        SakuraMachineType.SAKURA_GENERATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_MIXER = registerMachine(
                        SakuraMachineType.SAKURA_MIXER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_BOTTLING_STATION = registerMachine(
                        SakuraMachineType.SAKURA_BOTTLING_STATION);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_VACUUM_STATION = registerMachine(
                        SakuraMachineType.SAKURA_VACUUM_STATION);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_FUSION_CORE = registerMachine(
                        SakuraMachineType.SAKURA_FUSION_CORE);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_DREAMWEAVER = registerMachine(
                        SakuraMachineType.SAKURA_DREAMWEAVER);

        public static final DeferredBlock<SakuraMemorialDriveBlock> SAKURA_MEMORIAL_DRIVE = registerBlock(
                        "sakura_memorial_drive", SakuraMemorialDriveBlock::new);

        // 4-Tier Sakura Memorial Energy Cells (No GUI, 16x per tier from AE2 Dense
        // Energy Cell)
        public static final DeferredBlock<SakuraEnergyCellBlock> BASIC_SAKURA_MEMORIAL_ENERGY_CELL = registerEnergyCell(
                        SakuraEnergyCellTier.BASIC);
        public static final DeferredBlock<SakuraEnergyCellBlock> ADVANCED_SAKURA_MEMORIAL_ENERGY_CELL = registerEnergyCell(
                        SakuraEnergyCellTier.ADVANCED);
        public static final DeferredBlock<SakuraEnergyCellBlock> ELITE_SAKURA_MEMORIAL_ENERGY_CELL = registerEnergyCell(
                        SakuraEnergyCellTier.ELITE);
        public static final DeferredBlock<SakuraEnergyCellBlock> ULTIMATE_SAKURA_MEMORIAL_ENERGY_CELL = registerEnergyCell(
                        SakuraEnergyCellTier.ULTIMATE);

        private static BlockBehaviour.Properties buddingProperties() {
                return BlockBehaviour.Properties.of()
                                .randomTicks()
                                .strength(3f, 5f)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.AMETHYST)
                                .mapColor(MapColor.COLOR_PINK)
                                .pushReaction(PushReaction.DESTROY);
        }

        private static BlockBehaviour.Properties clusterProperties(int lightLevel, SoundType sound) {
                return BlockBehaviour.Properties.of()
                                .noOcclusion()
                                .strength(1.5f)
                                .requiresCorrectToolForDrops()
                                .sound(sound)
                                .lightLevel(state -> lightLevel)
                                .mapColor(MapColor.COLOR_PINK)
                                .pushReaction(PushReaction.DESTROY);
        }

        private static DeferredBlock<SakuraMachineBlock> registerMachine(SakuraMachineType machineType) {
                DeferredBlock<SakuraMachineBlock> block = registerBlock(machineType.getId(),
                                () -> new SakuraMachineBlock(machineType));
                machineType.bindBlock(block);
                return block;
        }

        private static DeferredBlock<SakuraEnergyCellBlock> registerEnergyCell(SakuraEnergyCellTier tier) {
                DeferredBlock<SakuraEnergyCellBlock> block = BLOCKS.register(tier.getId(),
                                () -> new SakuraEnergyCellBlock(tier));
                ALL_BLOCKS.add(block);
                ModItems.ITEMS.register(tier.getId(),
                                () -> new com.loliprincessnina.sakuramemorial.item.SakuraEnergyCellBlockItem(
                                                block.get(), new Item.Properties().stacksTo(1)));
                tier.bindBlock(block);
                return block;
        }

        private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
                DeferredBlock<T> toReturn = BLOCKS.register(name, block);
                registerBlockItem(name, toReturn);
                ALL_BLOCKS.add(toReturn);
                return toReturn;
        }

        private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
                ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        }

        public static void register(IEventBus eventBus) {
                BLOCKS.register(eventBus);
        }
}
