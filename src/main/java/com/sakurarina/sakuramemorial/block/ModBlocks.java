package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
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
        public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(SakuraMemorial.MOD_ID);
        public static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

        // ==================== 1. 繁櫻水晶塊系列 ====================
        public static final DeferredBlock<Block> SAKURA_CRYSTAL_BLOCK = registerBlock("sakura_crystal_block",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> GALVANIZED_SAKURA_CRYSTAL_BLOCK = registerBlock(
                        "galvanized_sakura_crystal_block",
                        () -> new Block(crystalBaseProperties().lightLevel(state -> 8)),
                        SakuraNameStyle.GALVANIZED_SAKURA, false);
        public static final DeferredBlock<Block> SAKURA_CRYSTAL_TILES = registerBlock("sakura_crystal_tiles",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<RotatedPillarBlock> SAKURA_CRYSTAL_PILLAR = registerBlock(
                        "sakura_crystal_pillar",
                        () -> new RotatedPillarBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> CHISELED_SAKURA_CRYSTAL_BLOCK = registerBlock(
                        "chiseled_sakura_crystal_block",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<StairBlock> SAKURA_CRYSTAL_STAIRS = registerBlock("sakura_crystal_stairs",
                        () -> new StairBlock(SAKURA_CRYSTAL_BLOCK.get().defaultBlockState(), crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<SlabBlock> SAKURA_CRYSTAL_SLAB = registerBlock("sakura_crystal_slab",
                        () -> new SlabBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<FenceBlock> SAKURA_CRYSTAL_FENCE = registerBlock("sakura_crystal_fence",
                        () -> new FenceBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<FenceGateBlock> SAKURA_CRYSTAL_FENCE_GATE = registerBlock(
                        "sakura_crystal_fence_gate",
                        () -> new FenceGateBlock(crystalBaseProperties(), SoundEvents.FENCE_GATE_OPEN,
                                        SoundEvents.FENCE_GATE_CLOSE),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<WallBlock> SAKURA_CRYSTAL_WALL = registerBlock("sakura_crystal_wall",
                        () -> new WallBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);

        // ==================== 2. 繁櫻珍珠塊系列 ====================
        public static final DeferredBlock<Block> SAKURA_PEARL_BLOCK = registerBlock("sakura_pearl_block",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> GALVANIZED_SAKURA_PEARL_BLOCK = registerBlock(
                        "galvanized_sakura_pearl_block",
                        () -> new Block(crystalBaseProperties().lightLevel(state -> 8)),
                        SakuraNameStyle.GALVANIZED_SAKURA, false);
        public static final DeferredBlock<Block> SAKURA_PEARL_TILES = registerBlock("sakura_pearl_tiles",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<RotatedPillarBlock> SAKURA_PEARL_PILLAR = registerBlock(
                        "sakura_pearl_pillar",
                        () -> new RotatedPillarBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> CHISELED_SAKURA_PEARL_BLOCK = registerBlock(
                        "chiseled_sakura_pearl_block",
                        () -> new Block(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<StairBlock> SAKURA_PEARL_STAIRS = registerBlock("sakura_pearl_stairs",
                        () -> new StairBlock(SAKURA_PEARL_BLOCK.get().defaultBlockState(), crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<SlabBlock> SAKURA_PEARL_SLAB = registerBlock("sakura_pearl_slab",
                        () -> new SlabBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<FenceBlock> SAKURA_PEARL_FENCE = registerBlock("sakura_pearl_fence",
                        () -> new FenceBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<FenceGateBlock> SAKURA_PEARL_FENCE_GATE = registerBlock(
                        "sakura_pearl_fence_gate",
                        () -> new FenceGateBlock(crystalBaseProperties(), SoundEvents.FENCE_GATE_OPEN,
                                        SoundEvents.FENCE_GATE_CLOSE),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<WallBlock> SAKURA_PEARL_WALL = registerBlock("sakura_pearl_wall",
                        () -> new WallBlock(crystalBaseProperties()),
                        SakuraNameStyle.SAKURA, false);

        // ==================== 3. 霜華靈髓塊系列 ====================
        public static final DeferredBlock<Block> GLACIAL_PRISM_BLOCK = registerBlock("glacial_prism_block",
                        () -> new Block(glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<RedstoneLampBlock> GLACIAL_PRISM_LAMP = registerBlock("glacial_prism_lamp",
                        () -> new RedstoneLampBlock(BlockBehaviour.Properties.of()
                                        .strength(3f, 4f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.GLASS)
                                        .mapColor(MapColor.ICE)
                                        .lightLevel(state -> state.getValue(RedstoneLampBlock.LIT) ? 15 : 0)
                                        .hasPostProcess((state, getter, pos) -> state.getValue(RedstoneLampBlock.LIT))
                                        .emissiveRendering(
                                                        (state, getter, pos) -> state.getValue(RedstoneLampBlock.LIT))),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<RotatedPillarBlock> GLACIAL_PRISM_PILLAR = registerBlock(
                        "glacial_prism_pillar",
                        () -> new RotatedPillarBlock(glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<Block> CHISELED_GLACIAL_PRISM_BLOCK = registerBlock(
                        "chiseled_glacial_prism_block",
                        () -> new Block(glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<StairBlock> GLACIAL_PRISM_STAIRS = registerBlock("glacial_prism_stairs",
                        () -> new StairBlock(GLACIAL_PRISM_BLOCK.get().defaultBlockState(), glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<SlabBlock> GLACIAL_PRISM_SLAB = registerBlock("glacial_prism_slab",
                        () -> new SlabBlock(glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);
        public static final DeferredBlock<WallBlock> GLACIAL_PRISM_WALL = registerBlock("glacial_prism_wall",
                        () -> new WallBlock(glacialBaseProperties()),
                        SakuraNameStyle.GLACIAL, false);

        // ==================== 4. 星宇塊系列 ====================
        public static final DeferredBlock<Block> ASTRAL_BLOCK = registerBlock("astral_block",
                        () -> new StructureProtectedBlock(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<Block> ENLIGHTENED_ASTRAL_BLOCK = registerBlock("enlightened_astral_block",
                        () -> new StructureProtectedBlock(astralBaseProperties()),
                        SakuraNameStyle.ENLIGHTENED_ASTRAL, true);
        public static final DeferredBlock<Block> ASTRAL_TILES = registerBlock("astral_tiles",
                        () -> new Block(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<Block> CRACKED_ASTRAL_TILES = registerBlock("cracked_astral_tiles",
                        () -> new Block(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<RotatedPillarBlock> ASTRAL_PILLAR = registerBlock("astral_pillar",
                        () -> new RotatedPillarBlock(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<Block> CHISELED_ASTRAL_BLOCK = registerBlock("chiseled_astral_block",
                        () -> new Block(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<StairBlock> ASTRAL_STAIRS = registerBlock("astral_stairs",
                        () -> new StairBlock(ASTRAL_BLOCK.get().defaultBlockState(), astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<SlabBlock> ASTRAL_SLAB = registerBlock("astral_slab",
                        () -> new SlabBlock(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<WallBlock> ASTRAL_WALL = registerBlock("astral_wall",
                        () -> new WallBlock(astralBaseProperties()),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<TrapDoorBlock> ASTRAL_TRAPDOOR = registerBlock("astral_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.ASTRAL, astralBaseProperties()
                                        .noOcclusion()
                                        .isValidSpawn((s, g, p, t) -> false)),
                        SakuraNameStyle.ASTRAL, true);
        public static final DeferredBlock<DoorBlock> ASTRAL_DOOR = registerBlock("astral_door",
                        () -> new DoorBlock(ModBlockSetTypes.ASTRAL, astralBaseProperties()
                                        .noOcclusion()
                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.ASTRAL, true);

        // ==================== 5. 繁櫻塊系列 ====================
        public static final DeferredBlock<Block> SAKURA_BLOCK = registerBlock("sakura_block",
                        () -> new StructureProtectedBlock(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> GALVANIZED_SAKURA_BLOCK = registerBlock("galvanized_sakura_block",
                        () -> new StructureProtectedBlock(sakuraBaseProperties().lightLevel(state -> 8)),
                        SakuraNameStyle.GALVANIZED_SAKURA, false);
        public static final DeferredBlock<Block> SAKURA_TILES = registerBlock("sakura_tiles",
                        () -> new Block(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> CRACKED_SAKURA_TILES = registerBlock("cracked_sakura_tiles",
                        () -> new Block(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<RotatedPillarBlock> SAKURA_PILLAR = registerBlock("sakura_pillar",
                        () -> new RotatedPillarBlock(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<Block> CHISELED_SAKURA_BLOCK = registerBlock("chiseled_sakura_block",
                        () -> new Block(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<StairBlock> SAKURA_STAIRS = registerBlock("sakura_stairs",
                        () -> new StairBlock(SAKURA_BLOCK.get().defaultBlockState(), sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<SlabBlock> SAKURA_SLAB = registerBlock("sakura_slab",
                        () -> new SlabBlock(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<WallBlock> SAKURA_WALL = registerBlock("sakura_wall",
                        () -> new WallBlock(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<TrapDoorBlock> SAKURA_TRAPDOOR = registerBlock("sakura_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.SAKURA, sakuraBaseProperties()
                                        .noOcclusion()
                                        .isValidSpawn((s, g, p, t) -> false)),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<DoorBlock> SAKURA_DOOR = registerBlock("sakura_door",
                        () -> new DoorBlock(ModBlockSetTypes.SAKURA, sakuraBaseProperties()
                                        .noOcclusion()
                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.SAKURA, false);

        // ==================== 6. 繁櫻幻憶塊（僅本體） ====================
        public static final DeferredBlock<Block> SAKURA_MEMORIAL_BLOCK = registerBlock("sakura_memorial_block",
                        () -> new StructureProtectedBlock(BlockBehaviour.Properties.of()
                                        .strength(25f, 1800f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.ANCIENT_DEBRIS)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);

        // ==================== 7. 繁櫻琉璃系列（琉璃 -> 琉璃片 -> 活板門 -> 門） ====================
        public static final DeferredBlock<Block> SAKURA_RIURI = registerBlock("sakura_riuri",
                        () -> new TransparentBlock(riuriBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<IronBarsBlock> SAKURA_RIURI_PANE = registerBlock("sakura_riuri_pane",
                        () -> new IronBarsBlock(riuriBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<TrapDoorBlock> SAKURA_RIURI_TRAPDOOR = registerBlock("sakura_riuri_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.RIURI, riuriBaseProperties()),
                        SakuraNameStyle.SAKURA, false);
        public static final DeferredBlock<DoorBlock> SAKURA_RIURI_DOOR = registerBlock("sakura_riuri_door",
                        () -> new DoorBlock(ModBlockSetTypes.RIURI,
                                        riuriBaseProperties().pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.SAKURA, false);

        // ==================== 8. 繁櫻幻憶琉璃系列（琉璃 -> 琉璃片 -> 活板門 -> 門） ====================
        public static final DeferredBlock<Block> SAKURA_MEMORIAL_RIURI = registerBlock("sakura_memorial_riuri",
                        () -> new TransparentBlock(riuriBaseProperties()),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);
        public static final DeferredBlock<IronBarsBlock> SAKURA_MEMORIAL_RIURI_PANE = registerBlock(
                        "sakura_memorial_riuri_pane",
                        () -> new IronBarsBlock(riuriBaseProperties()),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);
        public static final DeferredBlock<TrapDoorBlock> SAKURA_MEMORIAL_RIURI_TRAPDOOR = registerBlock(
                        "sakura_memorial_riuri_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.RIURI, riuriBaseProperties()),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);
        public static final DeferredBlock<DoorBlock> SAKURA_MEMORIAL_RIURI_DOOR = registerBlock(
                        "sakura_memorial_riuri_door",
                        () -> new DoorBlock(ModBlockSetTypes.RIURI,
                                        riuriBaseProperties().pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);

        // ==================== 9. 機器核心（嚴格依進度排序：繁櫻 -> 霜櫻 -> 幻憶） ====================
        public static final DeferredBlock<Block> SAKURA_MACHINE_CORE = registerBlock("sakura_machine_core",
                        () -> new Block(sakuraBaseProperties()),
                        SakuraNameStyle.SAKURA, false);

        public static final DeferredBlock<Block> FROST_SAKURA_CORE = registerBlock("frost_sakura_core",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(8f, 12f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .lightLevel(state -> 10)
                                        .mapColor(MapColor.ICE)),
                        SakuraNameStyle.FROST_SAKURA, false);

        public static final DeferredBlock<Block> SAKURA_MEMORIAL_MACHINE_CORE = registerBlock(
                        "sakura_memorial_machine_core",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(25f, 1800f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.ANCIENT_DEBRIS)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_PINK)
                                        .hasPostProcess((state, getter, pos) -> true)
                                        .emissiveRendering((state, getter, pos) -> true)),
                        SakuraNameStyle.SAKURA_MEMORIAL, true);

        // ==================== 10. 星空展示台 -> 3 個氛圍塔柱（位於母岩之前） ====================
        public static final DeferredBlock<AstralPedestalBlock> ASTRAL_PEDESTAL = registerBlock("astral_pedestal",
                        () -> new AstralPedestalBlock(BlockBehaviour.Properties.of()
                                        .strength(8f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .noOcclusion()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .lightLevel(state -> 12)
                                        .mapColor(MapColor.COLOR_PURPLE)),
                        SakuraNameStyle.ENLIGHTENED_ASTRAL, true);

        public static final DeferredBlock<SakuraMonolithBlock> SAKURA_MONOLITH = registerBlock("sakura_monolith",
                        () -> new SakuraMonolithBlock(SakuraMonolithBlock.MonolithType.SAKURA,
                                        BlockBehaviour.Properties.of()
                                                        .strength(3f, 5f)
                                                        .requiresCorrectToolForDrops()
                                                        .noOcclusion()
                                                        .sound(SoundType.AMETHYST)
                                                        .lightLevel(state -> state.getValue(SakuraMonolithBlock.POWERED)
                                                                        ? 12
                                                                        : 0)
                                                        .mapColor(MapColor.COLOR_PINK)
                                                        .pushReaction(PushReaction.BLOCK)),
                        SakuraNameStyle.SAKURA, false);

        public static final DeferredBlock<SakuraMonolithBlock> FROST_MONOLITH = registerBlock("frost_monolith",
                        () -> new SakuraMonolithBlock(SakuraMonolithBlock.MonolithType.FROST,
                                        BlockBehaviour.Properties.of()
                                                        .strength(3f, 5f)
                                                        .requiresCorrectToolForDrops()
                                                        .noOcclusion()
                                                        .sound(SoundType.GLASS)
                                                        .lightLevel(state -> state.getValue(SakuraMonolithBlock.POWERED)
                                                                        ? 15
                                                                        : 7)
                                                        .mapColor(MapColor.ICE)
                                                        .pushReaction(PushReaction.BLOCK)),
                        SakuraNameStyle.GLACIAL, false);

        public static final DeferredBlock<SakuraMonolithBlock> STARDUST_MONOLITH = registerBlock("stardust_monolith",
                        () -> new SakuraMonolithBlock(SakuraMonolithBlock.MonolithType.STARDUST,
                                        BlockBehaviour.Properties.of()
                                                        .strength(10f, 1200f)
                                                        .requiresCorrectToolForDrops()
                                                        .noOcclusion()
                                                        .sound(SoundType.NETHERITE_BLOCK)
                                                        .lightLevel(state -> state.getValue(SakuraMonolithBlock.POWERED)
                                                                        ? 15
                                                                        : 7)
                                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                                                        .pushReaction(PushReaction.BLOCK)),
                        SakuraNameStyle.ASTRAL, true);

        // ==================== 11. 繁櫻水晶母岩（破損 / 開裂 / 有瑕 / 無瑕） ====================
        public static final DeferredBlock<BuddingSakuraCrystalBlock> DAMAGED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "damaged_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false, SAKURA_CRYSTAL_BLOCK),
                        SakuraNameStyle.BUDDING_DAMAGED, false);
        public static final DeferredBlock<BuddingSakuraCrystalBlock> CHIPPED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "chipped_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false,
                                        DAMAGED_BUDDING_SAKURA_CRYSTAL),
                        SakuraNameStyle.BUDDING_CHIPPED, false);
        public static final DeferredBlock<BuddingSakuraCrystalBlock> FLAWED_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "flawed_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), false,
                                        CHIPPED_BUDDING_SAKURA_CRYSTAL),
                        SakuraNameStyle.BUDDING_FLAWED, false);
        public static final DeferredBlock<BuddingSakuraCrystalBlock> FLAWLESS_BUDDING_SAKURA_CRYSTAL = registerBlock(
                        "flawless_budding_sakura_crystal",
                        () -> new BuddingSakuraCrystalBlock(buddingProperties(), true, null),
                        SakuraNameStyle.BUDDING_FLAWLESS, false);

        // 繁櫻水晶芽與晶簇
        public static final DeferredBlock<AmethystClusterBlock> SMALL_SAKURA_CRYSTAL_BUD = registerBlock(
                        "small_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(3.0F, 4.0F, clusterProperties(1, SoundType.SMALL_AMETHYST_BUD)),
                        SakuraNameStyle.SAKURA_BUD, false);
        public static final DeferredBlock<AmethystClusterBlock> MEDIUM_SAKURA_CRYSTAL_BUD = registerBlock(
                        "medium_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(4.0F, 3.0F,
                                        clusterProperties(2, SoundType.MEDIUM_AMETHYST_BUD)),
                        SakuraNameStyle.SAKURA_BUD, false);
        public static final DeferredBlock<AmethystClusterBlock> LARGE_SAKURA_CRYSTAL_BUD = registerBlock(
                        "large_sakura_crystal_bud",
                        () -> new AmethystClusterBlock(5.0F, 3.0F, clusterProperties(4, SoundType.LARGE_AMETHYST_BUD)),
                        SakuraNameStyle.SAKURA_BUD, false);
        public static final DeferredBlock<AmethystClusterBlock> SAKURA_CRYSTAL_CLUSTER = registerBlock(
                        "sakura_crystal_cluster",
                        () -> new AmethystClusterBlock(7.0F, 3.0F, clusterProperties(5, SoundType.AMETHYST_CLUSTER)),
                        SakuraNameStyle.SAKURA, false);

        // 2-7. 基礎與功能站
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_GENERATOR = registerMachine(
                        SakuraMachineType.SAKURA_GENERATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_GALVANIZER = registerMachine(
                        SakuraMachineType.SAKURA_GALVANIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_FORGER = registerMachine(
                        SakuraMachineType.SAKURA_FORGER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_VACUUM_STATION = registerMachine(
                        SakuraMachineType.SAKURA_VACUUM_STATION);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_BOTTLING_STATION = registerMachine(
                        SakuraMachineType.SAKURA_BOTTLING_STATION);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_MIXER = registerMachine(
                        SakuraMachineType.SAKURA_MIXER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_TIDEVEIL = registerMachine(
                        SakuraMachineType.SAKURA_TIDEVEIL);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_HARMONIZER = registerMachine(
                        SakuraMachineType.SAKURA_HARMONIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_EMPORIUM = registerMachine(
                        SakuraMachineType.SAKURA_EMPORIUM);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_STARBREAKER = registerMachine(
                        SakuraMachineType.SAKURA_STARBREAKER);

        // 4.2 - 4.11 模塊驅動加工機器
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_POLYMERIZER = registerMachine(
                        SakuraMachineType.SAKURA_POLYMERIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_REFLUENTOR = registerMachine(
                        SakuraMachineType.SAKURA_REFLUENTOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_CALCINER = registerMachine(
                        SakuraMachineType.SAKURA_CALCINER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_GERMINATOR = registerMachine(
                        SakuraMachineType.SAKURA_GERMINATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_DISINTEGRATOR = registerMachine(
                        SakuraMachineType.SAKURA_DISINTEGRATOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_PHASOR = registerMachine(
                        SakuraMachineType.SAKURA_PHASOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_SYNTHESIZER = registerMachine(
                        SakuraMachineType.SAKURA_SYNTHESIZER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_COLLAPSOR = registerMachine(
                        SakuraMachineType.SAKURA_COLLAPSOR);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_DREAMWEAVER = registerMachine(
                        SakuraMachineType.SAKURA_DREAMWEAVER);
        public static final DeferredBlock<SakuraMachineBlock> SAKURA_FABRICATOR = registerMachine(
                        SakuraMachineType.SAKURA_FABRICATOR);

        // 4.12 儲存系統
        public static final DeferredBlock<SakuraMemorialDriveBlock> SAKURA_MEMORIAL_DRIVE = registerBlock(
                        "sakura_memorial_drive", SakuraMemorialDriveBlock::new, SakuraNameStyle.MACHINE_DRIVE, false);
        public static final DeferredBlock<SakuraMemorialPatternProviderBlock> SAKURA_MEMORIAL_PATTERN_PROVIDER = registerBlock(
                        "sakura_memorial_pattern_provider", SakuraMemorialPatternProviderBlock::new, SakuraNameStyle.SAKURA_MEMORIAL, false);
        public static final DeferredBlock<SakuraMemorialInterfaceBlock> SAKURA_MEMORIAL_INTERFACE = registerBlock(
                        "sakura_memorial_interface", SakuraMemorialInterfaceBlock::new, SakuraNameStyle.SAKURA_MEMORIAL, false);

        // 4.13 7-Tier Energy Cells (strictly ordered AFTER Drive in registration & JEI)
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_SAKURA = registerEnergyCell(
                        SakuraEnergyCellTier.SAKURA);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_GLACIAL = registerEnergyCell(
                        SakuraEnergyCellTier.GLACIAL);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_ASTRAL = registerEnergyCell(
                        SakuraEnergyCellTier.ASTRAL);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_MEMORIAL = registerEnergyCell(
                        SakuraEnergyCellTier.MEMORIAL);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_MIRACLE = registerEnergyCell(
                        SakuraEnergyCellTier.MIRACLE);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_FATHOMLESS = registerEnergyCell(
                        SakuraEnergyCellTier.FATHOMLESS);
        public static final DeferredBlock<SakuraEnergyCellBlock> ENERGY_CELL_GENESIS = registerEnergyCell(
                        SakuraEnergyCellTier.GENESIS);

        // ==================== 12. 終局大型多方塊：星界聚能塔（Core -> Casing -> Blank -> Single-tier -> Grouped-tier） ====================
        public static final DeferredBlock<AstralSpireControllerBlock> ASTRAL_CONVERGENCE_SPIRE_CONTROLLER = registerBlock(
                        "astral_convergence_spire_core",
                        AstralSpireControllerBlock::new,
                        SakuraNameStyle.ASTRAL_SPIRE_CONTROLLER, true);

        public static final DeferredBlock<Block> ASTRAL_CONVERGENCE_SPIRE_CASING = registerBlock(
                        "astral_convergence_spire_casing",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(15f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .mapColor(MapColor.COLOR_PURPLE)),
                        SakuraNameStyle.ASTRAL_SPIRE_CASING, true);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.BLANK);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.COOLANT);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.SOLID_FUEL);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.FLUID_FUEL);

        @org.jetbrains.annotations.Nullable
        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_CHEMICAL_FUEL_UNIT = registerConditionalSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.CHEMICAL_FUEL);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.DOWNLOAD);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.UPLOAD);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.LINK);

        public static final DeferredBlock<AstralSpireUnitBlock> ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT = registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.ANCHOR);

        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_SAKURA = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_SAKURA);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_GLACIAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_GLACIAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_ASTRAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_ASTRAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MEMORIAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_MEMORIAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MIRACLE = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_MIRACLE);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_FATHOMLESS = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_FATHOMLESS);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_AE_CELL_GENESIS = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.AE_GENESIS);

        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_SAKURA = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_SAKURA);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_GLACIAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_GLACIAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_ASTRAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_ASTRAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MEMORIAL = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_MEMORIAL);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MIRACLE = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_MIRACLE);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_FATHOMLESS = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_FATHOMLESS);
        public static final DeferredBlock<AstralSpireEnergyCellBlock> ASTRAL_CONVERGENCE_SPIRE_FE_CELL_GENESIS = registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.FE_GENESIS);

        // ==================== 13. 終局大型多方塊：永凍聖殿（Core -> Casing -> Glass -> Blank -> Single-tier -> Grouped-tier） ====================
        public static final DeferredBlock<PermafrostPantheonControllerBlock> PERMAFROST_PANTHEON_CONTROLLER = registerBlock(
                        "permafrost_pantheon_core",
                        PermafrostPantheonControllerBlock::new,
                        SakuraNameStyle.PERMAFROST_CONTROLLER, true);

        public static final DeferredBlock<Block> PERMAFROST_PANTHEON_CASING = registerBlock(
                        "permafrost_pantheon_casing",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(16f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .mapColor(MapColor.ICE)),
                        SakuraNameStyle.PERMAFROST_CASING, true);

        public static final DeferredBlock<Block> PERMAFROST_PANTHEON_IRIDESCENT_GLASS = registerBlock(
                        "permafrost_pantheon_iridescent_glass",
                        () -> new TransparentBlock(iridescentGlassProperties()),
                        SakuraNameStyle.PERMAFROST_GLASS, true);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_BLANK_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.BLANK);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_ITEM_INPUT_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.ITEM_INPUT);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.ITEM_OUTPUT);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_FLUID_INPUT_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.FLUID_INPUT);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.FLUID_OUTPUT);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PATTERN_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PATTERN);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_MODULE_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.MODULE);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_CATALYST_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.CATALYST);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_UPLOAD_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.UPLOAD);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_LINK_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.LINK);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_ANCHOR_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.ANCHOR);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_LIGHTNING_COLLAPSE_MATRIX_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.LIGHTNING_COLLAPSE_MATRIX);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_MULTIPLICATION_UNIT = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.MULTIPLICATION);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_SAKURA = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_SAKURA);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_GLACIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_GLACIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_ASTRAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_ASTRAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_MEMORIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_MEMORIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_MIRACLE = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_MIRACLE);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_FATHOMLESS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_FATHOMLESS);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_SPEED_UNIT_GENESIS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.SPEED_GENESIS);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_SAKURA = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_SAKURA);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_GLACIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_GLACIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_ASTRAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_ASTRAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_MEMORIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_MEMORIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_MIRACLE = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_MIRACLE);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_FATHOMLESS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_FATHOMLESS);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_PARALLEL_UNIT_GENESIS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.PARALLEL_GENESIS);

        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_SAKURA = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_SAKURA);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_GLACIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_GLACIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_ASTRAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_ASTRAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_MEMORIAL = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_MEMORIAL);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_MIRACLE = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_MIRACLE);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_FATHOMLESS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_FATHOMLESS);
        public static final DeferredBlock<PermafrostPantheonUnitBlock> PERMAFROST_PANTHEON_THREAD_UNIT_GENESIS = registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.THREAD_GENESIS);

        // ==================== 14. 終局大型多方塊：織夢星盤（Core -> Casing -> Blank -> Single-tier -> Grouped-tier） ====================
        public static final DeferredBlock<SomniumPlanisphereControllerBlock> SOMNIUM_PLANISPHERE_CONTROLLER = registerBlock(
                        "somnium_planisphere_core",
                        SomniumPlanisphereControllerBlock::new,
                        SakuraNameStyle.SOMNIUM_CONTROLLER, true);

        public static final DeferredBlock<Block> SOMNIUM_PLANISPHERE_CASING = registerBlock(
                        "somnium_planisphere_casing",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(16f, 1200f)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.NETHERITE_BLOCK)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.SOMNIUM_CASING, true);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_BLANK_UNIT = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.BLANK);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_THREAD_UNIT = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.THREAD);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_LINK_UNIT = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.LINK);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_ANCHOR_UNIT = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.ANCHOR);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_IGNORE_COMPONENT_UNIT = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.IGNORE_COMPONENT);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_SAKURA = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_SAKURA);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_GLACIAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_GLACIAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_ASTRAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_ASTRAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_MEMORIAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_MEMORIAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_MIRACLE = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_MIRACLE);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_FATHOMLESS = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_FATHOMLESS);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_STORAGE_UNIT_GENESIS = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.STORAGE_GENESIS);

        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_SAKURA = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_SAKURA);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_GLACIAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_GLACIAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_ASTRAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_ASTRAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MEMORIAL = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_MEMORIAL);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MIRACLE = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_MIRACLE);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_FATHOMLESS = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_FATHOMLESS);
        public static final DeferredBlock<SomniumPlanisphereUnitBlock> SOMNIUM_PLANISPHERE_PARALLEL_UNIT_GENESIS = registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.PARALLEL_GENESIS);

        // ==================== 15. 終局大型多方塊：繁櫻幻夢仙境（Core -> Border/Barrier -> Blank -> Single-tier -> Grouped-tier） ====================
        public static final DeferredBlock<SakuraWonderlandCoreBlock> SAKURA_WONDERLAND_CORE = registerBlock(
                        "sakura_wonderland_core",
                        SakuraWonderlandCoreBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<SakuraWonderlandBorderBlock> SAKURA_WONDERLAND_BORDER_BLOCK = registerBlock(
                        "sakura_wonderland_border_block",
                        SakuraWonderlandBorderBlock::new,
                        SakuraNameStyle.WONDERLAND_BORDER, true);

        public static final DeferredBlock<SakuraWonderlandBorderBarrierBlock> SAKURA_WONDERLAND_BORDER_BARRIER = registerBlock(
                        "sakura_wonderland_border_barrier",
                        SakuraWonderlandBorderBarrierBlock::new,
                        SakuraNameStyle.WONDERLAND_BARRIER, true);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_BLANK_UNIT = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.BLANK);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PATTERN_UNIT = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PATTERN);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_UPLOAD_UNIT = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.UPLOAD);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_LINK_UNIT = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.LINK);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_ANCHOR_UNIT = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.ANCHOR);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_SAKURA = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_SAKURA);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_GLACIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_GLACIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_ASTRAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_ASTRAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_MEMORIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_MEMORIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_MIRACLE = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_MIRACLE);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_FATHOMLESS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_FATHOMLESS);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_SPEED_UNIT_GENESIS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.SPEED_GENESIS);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_SAKURA = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_SAKURA);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_GLACIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_GLACIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_ASTRAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_ASTRAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_MEMORIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_MEMORIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_MIRACLE = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_MIRACLE);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_FATHOMLESS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_FATHOMLESS);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_PARALLEL_UNIT_GENESIS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.PARALLEL_GENESIS);

        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_SAKURA = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_SAKURA);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_GLACIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_GLACIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_ASTRAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_ASTRAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_MEMORIAL = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_MEMORIAL);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_MIRACLE = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_MIRACLE);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_FATHOMLESS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_FATHOMLESS);
        public static final DeferredBlock<SakuraWonderlandUnitBlock> SAKURA_WONDERLAND_THREAD_UNIT_GENESIS = registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.THREAD_GENESIS);

        // ==================== 16. 終局大型多方塊：幻憶秘閣（Mnemosyne Athenaeum, 47x47x47） ====================
        public static final DeferredBlock<MnemosyneAthenaeumCoreBlock> MNEMOSYNE_ATHENAEUM_CORE = registerBlock(
                        "mnemosyne_athenaeum_core",
                        () -> new MnemosyneAthenaeumCoreBlock(MnemosyneAthenaeumCoreBlock.defaultProperties()),
                        SakuraNameStyle.MNEMOSYNE_CORE, true);

        public static final DeferredBlock<Block> MNEMOSYNE_ATHENAEUM_CASING = registerBlock(
                        "mnemosyne_athenaeum_casing",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(6.0F, 600.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .lightLevel(state -> 4)
                                        .mapColor(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, true);

        public static final DeferredBlock<Block> MNEMOSYNE_ATHENAEUM_BOOKSHELF = registerBlock(
                        "mnemosyne_athenaeum_bookshelf",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(3.0F, 120.0F)
                                        .sound(SoundType.WOOD)
                                        .lightLevel(state -> 2)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<TransparentBlock> MNEMOSYNE_ATHENAEUM_STAINED_GLASS = registerBlock(
                        "mnemosyne_athenaeum_stained_glass",
                        () -> new TransparentBlock(iridescentGlassProperties()),
                        SakuraNameStyle.MNEMOSYNE_CASING, true);

        public static final DeferredBlock<MnemosyneChandelierBlock> MNEMOSYNE_ATHENAEUM_CHANDELIER = registerBlock(
                        "mnemosyne_athenaeum_chandelier",
                        MnemosyneChandelierBlock::new,
                        SakuraNameStyle.MNEMOSYNE_CORE, true);

        public static final DeferredBlock<MnemosyneNodeBlock> MNEMOSYNE_NODE = registerBlock(
                        "mnemosyne_node",
                        MnemosyneNodeBlock::new,
                        SakuraNameStyle.MNEMOSYNE_NODE, true);

        public static final java.util.Map<com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind, DeferredBlock<MnemosyneAthenaeumUnitBlock>> MNEMOSYNE_UNITS =
                        registerAllMnemosyneUnits();

        // ==================== 17. 愛麗絲夢遊仙境維度（Alice in Wonderland） ====================
        // 17.1 自然地貌與礦物
        public static final DeferredBlock<WonderlandGrassBlock> WONDERLAND_GRASS_BLOCK = registerBlock(
                        "wonderland_grass_block",
                        () -> new WonderlandGrassBlock(BlockBehaviour.Properties.of()
                                        .randomTicks()
                                        .strength(0.75F)
                                        .sound(SoundType.GRASS)
                                        .mapColor(MapColor.EMERALD)),
                        SakuraNameStyle.WONDERLAND_UNIT, false);

        public static final DeferredBlock<Block> WONDERLAND_SOIL = registerBlock(
                        "wonderland_soil",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.65F)
                                        .sound(SoundType.GRAVEL)
                                        .mapColor(MapColor.DIRT)),
                        SakuraNameStyle.WONDERLAND_UNIT, false);

        public static final DeferredBlock<Block> WONDERLAND_STONE = registerBlock(
                        "wonderland_stone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(1.8F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<Block> WONDERLAND_COBBLESTONE = registerBlock(
                        "wonderland_cobblestone",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(2.2F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<Block> WONDERLAND_STONE_BRICKS = registerBlock(
                        "wonderland_stone_bricks",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(2.0F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<StairBlock> WONDERLAND_STONE_BRICK_STAIRS = registerBlock(
                        "wonderland_stone_brick_stairs",
                        () -> new StairBlock(WONDERLAND_STONE_BRICKS.get().defaultBlockState(),
                                        BlockBehaviour.Properties.of().strength(2.0F, 6.0F)
                                                        .requiresCorrectToolForDrops().sound(SoundType.STONE)
                                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<SlabBlock> WONDERLAND_STONE_BRICK_SLAB = registerBlock(
                        "wonderland_stone_brick_slab",
                        () -> new SlabBlock(BlockBehaviour.Properties.of().strength(2.0F, 6.0F)
                                        .requiresCorrectToolForDrops().sound(SoundType.STONE)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<WallBlock> WONDERLAND_STONE_BRICK_WALL = registerBlock(
                        "wonderland_stone_brick_wall",
                        () -> new WallBlock(BlockBehaviour.Properties.of().strength(2.0F, 6.0F)
                                        .requiresCorrectToolForDrops().sound(SoundType.STONE)
                                        .mapColor(MapColor.COLOR_LIGHT_GRAY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<net.minecraft.world.level.block.DropExperienceBlock> LOOKING_GLASS_ORE = registerBlock(
                        "looking_glass_ore",
                        () -> new net.minecraft.world.level.block.DropExperienceBlock(
                                        net.minecraft.util.valueproviders.UniformInt.of(3, 6),
                                        BlockBehaviour.Properties.of()
                                                        .strength(3.0F, 5.0F)
                                                        .requiresCorrectToolForDrops()
                                                        .sound(SoundType.STONE)
                                                        .lightLevel(state -> 4)
                                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<Block> SAKURA_ORE = registerBlock(
                        "sakura_ore",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(3.2F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)
                                        .lightLevel(state -> 4)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.SAKURA, false);

        public static final DeferredBlock<net.minecraft.world.level.block.DropExperienceBlock> GLACIAL_ORE = registerBlock(
                        "glacial_ore",
                        () -> new net.minecraft.world.level.block.DropExperienceBlock(
                                        net.minecraft.util.valueproviders.UniformInt.of(3, 7),
                                        BlockBehaviour.Properties.of()
                                                        .strength(3.5F, 6.0F)
                                                        .requiresCorrectToolForDrops()
                                                        .sound(SoundType.STONE)
                                                        .lightLevel(state -> 5)
                                                        .mapColor(MapColor.ICE)),
                        SakuraNameStyle.GLACIAL, false);

        public static final DeferredBlock<Block> ASTRAL_ORE = registerBlock(
                        "astral_ore",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(4.5F, 9.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)
                                        .lightLevel(state -> 6)
                                        .mapColor(MapColor.COLOR_PURPLE)),
                        SakuraNameStyle.ASTRAL, true);

        public static final DeferredBlock<Block> LOOKING_GLASS_CRYSTAL_BLOCK = registerBlock(
                        "looking_glass_crystal_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(3.0F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .lightLevel(state -> 8)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        // 17.2 奇想木與茶香花木
        public static final DeferredBlock<RotatedPillarBlock> STRIPPED_TUMTUM_LOG = registerBlock(
                        "stripped_tumtum_log",
                        () -> new RotatedPillarBlock(tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<RotatedPillarBlock> STRIPPED_TUMTUM_WOOD = registerBlock(
                        "stripped_tumtum_wood",
                        () -> new RotatedPillarBlock(tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<RotatedPillarBlock> TUMTUM_LOG = registerBlock(
                        "tumtum_log",
                        () -> new RotatedPillarBlock(tumtumWoodProperties()) {
                                @Override
                                public net.minecraft.world.level.block.state.BlockState getToolModifiedState(
                                                net.minecraft.world.level.block.state.BlockState state,
                                                net.minecraft.world.item.context.UseOnContext context,
                                                net.neoforged.neoforge.common.ItemAbility itemAbility,
                                                boolean simulate) {
                                        if (itemAbility == net.neoforged.neoforge.common.ItemAbilities.AXE_STRIP) {
                                                return STRIPPED_TUMTUM_LOG.get().defaultBlockState()
                                                                .setValue(AXIS, state.getValue(AXIS));
                                        }
                                        return super.getToolModifiedState(state, context, itemAbility, simulate);
                                }
                        },
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<RotatedPillarBlock> TUMTUM_WOOD = registerBlock(
                        "tumtum_wood",
                        () -> new RotatedPillarBlock(tumtumWoodProperties()) {
                                @Override
                                public net.minecraft.world.level.block.state.BlockState getToolModifiedState(
                                                net.minecraft.world.level.block.state.BlockState state,
                                                net.minecraft.world.item.context.UseOnContext context,
                                                net.neoforged.neoforge.common.ItemAbility itemAbility,
                                                boolean simulate) {
                                        if (itemAbility == net.neoforged.neoforge.common.ItemAbilities.AXE_STRIP) {
                                                return STRIPPED_TUMTUM_WOOD.get().defaultBlockState()
                                                                .setValue(AXIS, state.getValue(AXIS));
                                        }
                                        return super.getToolModifiedState(state, context, itemAbility, simulate);
                                }
                        },
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<Block> TUMTUM_PLANKS = registerBlock(
                        "tumtum_planks",
                        () -> new Block(tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<StairBlock> TUMTUM_STAIRS = registerBlock(
                        "tumtum_stairs",
                        () -> new StairBlock(TUMTUM_PLANKS.get().defaultBlockState(), tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<SlabBlock> TUMTUM_SLAB = registerBlock(
                        "tumtum_slab",
                        () -> new SlabBlock(tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<FenceBlock> TUMTUM_FENCE = registerBlock(
                        "tumtum_fence",
                        () -> new FenceBlock(tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<FenceGateBlock> TUMTUM_FENCE_GATE = registerBlock(
                        "tumtum_fence_gate",
                        () -> new FenceGateBlock(ModBlockSetTypes.TUMTUM_WOOD, tumtumWoodProperties()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<DoorBlock> TUMTUM_DOOR = registerBlock(
                        "tumtum_door",
                        () -> new DoorBlock(ModBlockSetTypes.TUMTUM, tumtumWoodProperties().noOcclusion()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<TrapDoorBlock> TUMTUM_TRAPDOOR = registerBlock(
                        "tumtum_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.TUMTUM, tumtumWoodProperties().noOcclusion()),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<RotatedPillarBlock> STRIPPED_TEA_BLOSSOM_LOG = registerBlock(
                        "stripped_tea_blossom_log",
                        () -> new RotatedPillarBlock(teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<RotatedPillarBlock> STRIPPED_TEA_BLOSSOM_WOOD = registerBlock(
                        "stripped_tea_blossom_wood",
                        () -> new RotatedPillarBlock(teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<RotatedPillarBlock> TEA_BLOSSOM_LOG = registerBlock(
                        "tea_blossom_log",
                        () -> new RotatedPillarBlock(teaBlossomWoodProperties()) {
                                @Override
                                public net.minecraft.world.level.block.state.BlockState getToolModifiedState(
                                                net.minecraft.world.level.block.state.BlockState state,
                                                net.minecraft.world.item.context.UseOnContext context,
                                                net.neoforged.neoforge.common.ItemAbility itemAbility,
                                                boolean simulate) {
                                        if (itemAbility == net.neoforged.neoforge.common.ItemAbilities.AXE_STRIP) {
                                                return STRIPPED_TEA_BLOSSOM_LOG.get().defaultBlockState()
                                                                .setValue(AXIS, state.getValue(AXIS));
                                        }
                                        return super.getToolModifiedState(state, context, itemAbility, simulate);
                                }
                        },
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<RotatedPillarBlock> TEA_BLOSSOM_WOOD = registerBlock(
                        "tea_blossom_wood",
                        () -> new RotatedPillarBlock(teaBlossomWoodProperties()) {
                                @Override
                                public net.minecraft.world.level.block.state.BlockState getToolModifiedState(
                                                net.minecraft.world.level.block.state.BlockState state,
                                                net.minecraft.world.item.context.UseOnContext context,
                                                net.neoforged.neoforge.common.ItemAbility itemAbility,
                                                boolean simulate) {
                                        if (itemAbility == net.neoforged.neoforge.common.ItemAbilities.AXE_STRIP) {
                                                return STRIPPED_TEA_BLOSSOM_WOOD.get().defaultBlockState()
                                                                .setValue(AXIS, state.getValue(AXIS));
                                        }
                                        return super.getToolModifiedState(state, context, itemAbility, simulate);
                                }
                        },
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<Block> TEA_BLOSSOM_PLANKS = registerBlock(
                        "tea_blossom_planks",
                        () -> new Block(teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<StairBlock> TEA_BLOSSOM_STAIRS = registerBlock(
                        "tea_blossom_stairs",
                        () -> new StairBlock(TEA_BLOSSOM_PLANKS.get().defaultBlockState(), teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<SlabBlock> TEA_BLOSSOM_SLAB = registerBlock(
                        "tea_blossom_slab",
                        () -> new SlabBlock(teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<FenceBlock> TEA_BLOSSOM_FENCE = registerBlock(
                        "tea_blossom_fence",
                        () -> new FenceBlock(teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<FenceGateBlock> TEA_BLOSSOM_FENCE_GATE = registerBlock(
                        "tea_blossom_fence_gate",
                        () -> new FenceGateBlock(ModBlockSetTypes.TEA_BLOSSOM_WOOD, teaBlossomWoodProperties()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<DoorBlock> TEA_BLOSSOM_DOOR = registerBlock(
                        "tea_blossom_door",
                        () -> new DoorBlock(ModBlockSetTypes.TEA_BLOSSOM, teaBlossomWoodProperties().noOcclusion()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<TrapDoorBlock> TEA_BLOSSOM_TRAPDOOR = registerBlock(
                        "tea_blossom_trapdoor",
                        () -> new TrapDoorBlock(ModBlockSetTypes.TEA_BLOSSOM, teaBlossomWoodProperties().noOcclusion()),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<net.minecraft.world.level.block.LeavesBlock> TUMTUM_LEAVES = registerBlock(
                        "tumtum_leaves",
                        () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of()
                                        .strength(0.2F)
                                        .randomTicks()
                                        .sound(SoundType.CHERRY_LEAVES)
                                        .noOcclusion()
                                        .isValidSpawn((s, g, p, t) -> false)
                                        .isSuffocating((s, g, p) -> false)
                                        .isViewBlocking((s, g, p) -> false)
                                        .pushReaction(PushReaction.DESTROY)
                                        .mapColor(MapColor.COLOR_PURPLE)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<net.minecraft.world.level.block.LeavesBlock> TEA_BLOSSOM_LEAVES = registerBlock(
                        "tea_blossom_leaves",
                        () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of()
                                        .strength(0.2F)
                                        .randomTicks()
                                        .sound(SoundType.CHERRY_LEAVES)
                                        .noOcclusion()
                                        .isValidSpawn((s, g, p, t) -> false)
                                        .isSuffocating((s, g, p) -> false)
                                        .isViewBlocking((s, g, p) -> false)
                                        .pushReaction(PushReaction.DESTROY)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<net.minecraft.world.level.block.SaplingBlock> TUMTUM_SAPLING = registerBlock(
                        "tumtum_sapling",
                        () -> new net.minecraft.world.level.block.SaplingBlock(
                                        com.sakurarina.sakuramemorial.worldgen.ModWorldgen.TUMTUM_TREE_GROWER,
                                        BlockBehaviour.Properties.of()
                                                        .noCollission()
                                                        .randomTicks()
                                                        .instabreak()
                                                        .sound(SoundType.GRASS)
                                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<net.minecraft.world.level.block.SaplingBlock> TEA_BLOSSOM_SAPLING = registerBlock(
                        "tea_blossom_sapling",
                        () -> new net.minecraft.world.level.block.SaplingBlock(
                                        com.sakurarina.sakuramemorial.worldgen.ModWorldgen.TEA_BLOSSOM_TREE_GROWER,
                                        BlockBehaviour.Properties.of()
                                                        .noCollission()
                                                        .randomTicks()
                                                        .instabreak()
                                                        .sound(SoundType.GRASS)
                                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        // 17.3 智蟲螢光巨蕈與紅心玫瑰
        public static final DeferredBlock<Block> WONDERLAND_BLUE_MUSHROOM_BLOCK = registerBlock(
                        "wonderland_blue_mushroom_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.5F)
                                        .sound(SoundType.WOOD)
                                        .lightLevel(state -> 6)
                                        .mapColor(MapColor.COLOR_LIGHT_BLUE)),
                        SakuraNameStyle.GLACIAL, false);

        public static final DeferredBlock<Block> WONDERLAND_PINK_MUSHROOM_BLOCK = registerBlock(
                        "wonderland_pink_mushroom_block",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.5F)
                                        .sound(SoundType.WOOD)
                                        .lightLevel(state -> 6)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<RotatedPillarBlock> WONDERLAND_MUSHROOM_STEM = registerBlock(
                        "wonderland_mushroom_stem",
                        () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                                        .strength(0.6F)
                                        .sound(SoundType.WOOD)
                                        .mapColor(MapColor.SNOW)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<Block> WONDERLAND_SPORE_LANTERN = registerBlock(
                        "wonderland_spore_lantern",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.8F)
                                        .sound(SoundType.SHROOMLIGHT)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_LIGHT_BLUE)),
                        SakuraNameStyle.GLACIAL, false);

        public static final DeferredBlock<WonderlandMushroomPlantBlock> WONDERLAND_BLUE_MUSHROOM = registerBlock(
                        "wonderland_blue_mushroom",
                        () -> new WonderlandMushroomPlantBlock(BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .randomTicks()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .lightLevel(state -> 6)
                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.GLACIAL, false);

        public static final DeferredBlock<WonderlandMushroomPlantBlock> WONDERLAND_PINK_MUSHROOM = registerBlock(
                        "wonderland_pink_mushroom",
                        () -> new WonderlandMushroomPlantBlock(BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .randomTicks()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .lightLevel(state -> 6)
                                        .pushReaction(PushReaction.DESTROY)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<Block> ROYAL_HEDGE = registerBlock(
                        "royal_hedge",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(0.6F, 1.5F)
                                        .sound(SoundType.GRASS)
                                        .mapColor(MapColor.EMERALD)),
                        SakuraNameStyle.WONDERLAND_UNIT, false);

        public static final DeferredBlock<WonderlandRoseBlock> WONDERLAND_RED_ROSE = registerBlock(
                        "wonderland_red_rose",
                        () -> new WonderlandRoseBlock(
                                        net.minecraft.world.effect.MobEffects.REGENERATION, 5.0F,
                                        wonderlandFlowerProperties(), null),
                        SakuraNameStyle.TIER_SUPREME, false);

        public static final DeferredBlock<WonderlandRoseBlock> WONDERLAND_PAINTED_ROSE = registerBlock(
                        "wonderland_painted_rose",
                        () -> new WonderlandRoseBlock(
                                        net.minecraft.world.effect.MobEffects.LUCK, 8.0F,
                                        wonderlandFlowerProperties(), WONDERLAND_RED_ROSE),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<WonderlandRoseBlock> WONDERLAND_WHITE_ROSE = registerBlock(
                        "wonderland_white_rose",
                        () -> new WonderlandRoseBlock(
                                        net.minecraft.world.effect.MobEffects.NIGHT_VISION, 5.0F,
                                        wonderlandFlowerProperties(), WONDERLAND_PAINTED_ROSE),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        // 17.4 棋盤與撲克宮廷建築
        public static final DeferredBlock<Block> IVORY_CHESS_TILE = registerBlock(
                        "ivory_chess_tile",
                        () -> new Block(chessTileProperties(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<StairBlock> IVORY_CHESS_STAIRS = registerBlock(
                        "ivory_chess_stairs",
                        () -> new StairBlock(IVORY_CHESS_TILE.get().defaultBlockState(),
                                        chessTileProperties(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<SlabBlock> IVORY_CHESS_SLAB = registerBlock(
                        "ivory_chess_slab",
                        () -> new SlabBlock(chessTileProperties(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<WallBlock> IVORY_CHESS_WALL = registerBlock(
                        "ivory_chess_wall",
                        () -> new WallBlock(chessTileProperties(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<RotatedPillarBlock> IVORY_CHESS_PILLAR = registerBlock(
                        "ivory_chess_pillar",
                        () -> new RotatedPillarBlock(chessTileProperties(MapColor.SNOW)),
                        SakuraNameStyle.MNEMOSYNE_CASING, false);

        public static final DeferredBlock<Block> ONYX_CHESS_TILE = registerBlock(
                        "onyx_chess_tile",
                        () -> new Block(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<StairBlock> ONYX_CHESS_STAIRS = registerBlock(
                        "onyx_chess_stairs",
                        () -> new StairBlock(ONYX_CHESS_TILE.get().defaultBlockState(),
                                        chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<SlabBlock> ONYX_CHESS_SLAB = registerBlock(
                        "onyx_chess_slab",
                        () -> new SlabBlock(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<WallBlock> ONYX_CHESS_WALL = registerBlock(
                        "onyx_chess_wall",
                        () -> new WallBlock(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<RotatedPillarBlock> ONYX_CHESS_PILLAR = registerBlock(
                        "onyx_chess_pillar",
                        () -> new RotatedPillarBlock(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<Block> CARD_SUIT_HEART_BLOCK = registerBlock(
                        "card_suit_heart_block",
                        () -> new CardSuitEmblemBlock(chessTileProperties(MapColor.COLOR_RED)),
                        SakuraNameStyle.TIER_SUPREME, false);

        public static final DeferredBlock<Block> CARD_SUIT_SPADE_BLOCK = registerBlock(
                        "card_suit_spade_block",
                        () -> new CardSuitEmblemBlock(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<Block> CARD_SUIT_DIAMOND_BLOCK = registerBlock(
                        "card_suit_diamond_block",
                        () -> new Block(chessTileProperties(MapColor.COLOR_RED)),
                        SakuraNameStyle.TIER_SUPREME, false);

        public static final DeferredBlock<Block> CARD_SUIT_CLUB_BLOCK = registerBlock(
                        "card_suit_club_block",
                        () -> new CardSuitEmblemBlock(chessTileProperties(MapColor.COLOR_BLACK)),
                        SakuraNameStyle.RELIC_MEMORIAL, false);

        public static final DeferredBlock<Block> HEART_PALACE_LAMP = registerBlock(
                        "heart_palace_lamp",
                        () -> new Block(BlockBehaviour.Properties.of()
                                        .strength(2.0F, 6.0F)
                                        .sound(SoundType.GLASS)
                                        .lightLevel(state -> 15)
                                        .mapColor(MapColor.COLOR_PINK)),
                        SakuraNameStyle.WONDERLAND_CORE, false);

        public static final DeferredBlock<TransparentBlock> LOOKING_GLASS_BLOCK = registerBlock(
                        "looking_glass_block",
                        () -> new TransparentBlock(BlockBehaviour.Properties.of()
                                        .strength(1.2F, 6.0F)
                                        .noOcclusion()
                                        .sound(SoundType.GLASS)
                                        .lightLevel(state -> 4)
                                        .mapColor(MapColor.ICE)
                                        .isValidSpawn((s, g, p, t) -> false)
                                        .isViewBlocking((s, g, p) -> false)
                                        .isSuffocating((s, g, p) -> false)),
                        SakuraNameStyle.WONDERLAND_BARRIER, false);

        public static final DeferredBlock<LookingGlassAnchorBlock> LOOKING_GLASS_ANCHOR = registerBlock(
                        "looking_glass_anchor",
                        () -> new LookingGlassAnchorBlock(BlockBehaviour.Properties.of()
                                        .strength(3.5F, 3600000.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.AMETHYST)
                                        .lightLevel(state -> 12)
                                        .mapColor(MapColor.GOLD)),
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<QueenTrialAltarBlock> QUEEN_TRIAL_ALTAR = registerBlock(
                        "queen_trial_altar",
                        QueenTrialAltarBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<QueenTrophyBlock> QUEEN_OF_HEARTS_TROPHY = registerBlock(
                        "queen_of_hearts_trophy",
                        QueenTrophyBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<ChessPromotionPedestalBlock> CHESS_PROMOTION_PEDESTAL = registerBlock(
                        "chess_promotion_pedestal",
                        ChessPromotionPedestalBlock::new,
                        SakuraNameStyle.WONDERLAND_BARRIER, true);

        public static final DeferredBlock<WonderlandKeyholeDoorBlock> WONDERLAND_KEYHOLE_DOOR = registerBlock(
                        "wonderland_keyhole_door",
                        WonderlandKeyholeDoorBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        // 17.5 仙境紀念品與作者 Fumo
        public static final DeferredBlock<WhiteRabbitPlushBlock> WHITE_RABBIT_PLUSH = registerBlock(
                        "white_rabbit_plush",
                        WhiteRabbitPlushBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<RoyalRoseTeasetBlock> ROYAL_ROSE_TEASET = registerBlock(
                        "royal_rose_teaset",
                        RoyalRoseTeasetBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        // Fumo Plushies (1/2): Author, Flower Fairy & Original Characters (8)
        public static final DeferredBlock<AuthorFumoBlock> AUTHOR_FUMO = registerAuthorFumoBlock("author_fumo", null, false);
        public static final DeferredBlock<AuthorFumoBlock> RIURI_FUMO = registerAuthorFumoBlock(
                        "riuri_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/riuri_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> SHIORI_FUMO = registerAuthorFumoBlock(
                        "shiori_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/shiori_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> VIVIAN_FUMO = registerAuthorFumoBlock(
                        "vivian_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/vivian_fumo.png"),
                        true);
        public static final DeferredBlock<AuthorFumoBlock> FROSTELLA_FUMO = registerAuthorFumoBlock(
                        "frostella_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/frostella_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> AYA_FUMO = registerAuthorFumoBlock(
                        "aya_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/aya_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> ANN_FUMO = registerAuthorFumoBlock(
                        "ann_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/ann_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> FREYNIA_FUMO = registerAuthorFumoBlock(
                        "freynia_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/freynia_fumo.png"),
                        false);

        // Fumo Plushies (2/2): Twilight Wars Original Heroines (9) — Shadow -> Royal -> Mercenary -> Ice Spirit
        public static final DeferredBlock<AuthorFumoBlock> SHADOW_MISTRESS_FUMO = registerAuthorFumoBlock(
                        "shadow_mistress_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/shadow_mistress_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> YINXIN_FUMO = registerAuthorFumoBlock(
                        "yinxin_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/yinxin_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> ARTEMIS_FUMO = registerAuthorFumoBlock(
                        "artemis_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/artemis_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> FLAMING_SPIRIT_FUMO = registerAuthorFumoBlock(
                        "flaming_spirit_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/flaming_spirit_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> MERCENARY_F_FUMO = registerAuthorFumoBlock(
                        "mercenary_f_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/mercenary_f_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> GINA_FUMO = registerAuthorFumoBlock(
                        "gina_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/gina_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> ZHIMENG_FUMO = registerAuthorFumoBlock(
                        "zhimeng_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/zhimeng_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> EDITH_FUMO = registerAuthorFumoBlock(
                        "edith_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/edith_fumo.png"),
                        false);
        public static final DeferredBlock<AuthorFumoBlock> ICY_FUMO = registerAuthorFumoBlock(
                        "icy_fumo",
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        SakuraMemorial.MOD_ID, "textures/entity/icy_fumo.png"),
                        false);

        public static final DeferredBlock<TwinStarQuantumBridgeBlock> TWIN_STAR_QUANTUM_BRIDGE = registerBlock(
                        "twin_star_quantum_bridge",
                        TwinStarQuantumBridgeBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        // Phase 6: Wonderland x AE2 Devices
        public static final DeferredBlock<LookingGlassPatternProviderBlock> LOOKING_GLASS_PATTERN_PROVIDER = registerBlock(
                        "looking_glass_pattern_provider",
                        LookingGlassPatternProviderBlock::new,
                        SakuraNameStyle.WONDERLAND_BARRIER, true);

        public static final DeferredBlock<CheshirePhaseConnectorBlock> CHESHIRE_PHASE_CONNECTOR = registerBlock(
                        "cheshire_phase_connector",
                        CheshirePhaseConnectorBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<ChronoWatchAcceleratorBlock> CHRONO_WATCH_ACCELERATOR = registerBlock(
                        "chrono_watch_accelerator",
                        ChronoWatchAcceleratorBlock::new,
                        SakuraNameStyle.WONDERLAND_CORE, true);

        public static final DeferredBlock<FourSuitCelestialAnchorBlock> FOUR_SUIT_CELESTIAL_ANCHOR = registerBlock(
                        "four_suit_celestial_anchor",
                        FourSuitCelestialAnchorBlock::new,
                        SakuraNameStyle.WONDERLAND_BARRIER, true);

        private static BlockBehaviour.Properties tumtumWoodProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(2.0F, 3.0F)
                                .sound(SoundType.WOOD)
                                .mapColor(MapColor.COLOR_PURPLE);
        }

        private static BlockBehaviour.Properties teaBlossomWoodProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(2.0F, 3.0F)
                                .sound(SoundType.WOOD)
                                .mapColor(MapColor.TERRACOTTA_PINK);
        }

        private static BlockBehaviour.Properties chessTileProperties(MapColor color) {
                return BlockBehaviour.Properties.of()
                                .strength(2.5F, 6.0F)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.STONE)
                                .mapColor(color);
        }

        private static BlockBehaviour.Properties wonderlandFlowerProperties() {
                return BlockBehaviour.Properties.of()
                                .noCollission()
                                .instabreak()
                                .sound(SoundType.GRASS)
                                .offsetType(BlockBehaviour.OffsetType.XZ)
                                .pushReaction(PushReaction.DESTROY);
        }

        private static BlockBehaviour.Properties crystalBaseProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(3f, 4f)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.AMETHYST)
                                .mapColor(MapColor.COLOR_PINK);
        }

        private static BlockBehaviour.Properties glacialBaseProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(3f, 4f)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.GLASS)
                                .lightLevel(state -> 15)
                                .mapColor(MapColor.ICE)
                                .hasPostProcess((state, getter, pos) -> true)
                                .emissiveRendering((state, getter, pos) -> true);
        }

        private static BlockBehaviour.Properties astralBaseProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(10f, 1200f)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.NETHERITE_BLOCK)
                                .lightLevel(state -> 15)
                                .mapColor(MapColor.COLOR_LIGHT_GRAY)
                                .hasPostProcess((state, getter, pos) -> true)
                                .emissiveRendering((state, getter, pos) -> true);
        }

        private static BlockBehaviour.Properties sakuraBaseProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(5f, 6f)
                                .requiresCorrectToolForDrops()
                                .sound(SoundType.METAL)
                                .mapColor(MapColor.COLOR_PINK);
        }

        private static BlockBehaviour.Properties riuriBaseProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(0.3f)
                                .noOcclusion()
                                .sound(SoundType.GLASS)
                                .mapColor(MapColor.COLOR_PINK)
                                .isValidSpawn((state, getter, pos, type) -> false)
                                .isViewBlocking((state, getter, pos) -> false)
                                .isSuffocating((state, getter, pos) -> false);
        }

        private static BlockBehaviour.Properties iridescentGlassProperties() {
                return BlockBehaviour.Properties.of()
                                .strength(2.5f, 1200f)
                                .noOcclusion()
                                .sound(SoundType.GLASS)
                                .lightLevel(state -> 7)
                                .mapColor(MapColor.ICE)
                                .isValidSpawn((state, getter, pos, type) -> false)
                                .isViewBlocking((state, getter, pos) -> false)
                                .isSuffocating((state, getter, pos) -> false);
        }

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
                DeferredBlock<SakuraMachineBlock> block = BLOCKS.register(machineType.getId(),
                                () -> new SakuraMachineBlock(machineType));
                ALL_BLOCKS.add(block);
                SakuraNameStyle style = SakuraNameStyle.forMachine(machineType);
                BLOCK_ITEMS.register(machineType.getId(),
                                () -> new com.sakurarina.sakuramemorial.item.SakuraMachineBlockItem(
                                                block.get(), style.applyTo(new Item.Properties())));
                machineType.bindBlock(block);
                return block;
        }

        private static DeferredBlock<SakuraEnergyCellBlock> registerEnergyCell(SakuraEnergyCellTier tier) {
                DeferredBlock<SakuraEnergyCellBlock> block = BLOCKS.register(tier.getId(),
                                () -> new SakuraEnergyCellBlock(tier));
                ALL_BLOCKS.add(block);
                SakuraNameStyle style = SakuraNameStyle.forEnergyCell(tier);
                BLOCK_ITEMS.register(tier.getId(),
                                () -> new com.sakurarina.sakuramemorial.item.SakuraEnergyCellBlockItem(
                                                block.get(), style.applyTo(new Item.Properties().stacksTo(1))));
                tier.bindBlock(block);
                return block;
        }

        private static DeferredBlock<AstralSpireUnitBlock> registerSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind kind) {
                DeferredBlock<AstralSpireUnitBlock> block = registerBlock(
                                kind.getId(),
                                () -> new AstralSpireUnitBlock(kind),
                                kind.getNameStyle(),
                                true);
                kind.bindBlock(block);
                return block;
        }

        @org.jetbrains.annotations.Nullable
        private static DeferredBlock<AstralSpireUnitBlock> registerConditionalSpireUnit(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind kind) {
                if (kind.requiresMekanism() && !com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge.isMekanismLoaded()) {
                        kind.bindBlock(null);
                        return null;
                }
                return registerSpireUnit(kind);
        }

        private static DeferredBlock<AstralSpireEnergyCellBlock> registerSpireEnergyCell(
                        com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier tier) {
                DeferredBlock<AstralSpireEnergyCellBlock> block = BLOCKS.register(tier.getId(),
                                () -> new AstralSpireEnergyCellBlock(tier));
                ALL_BLOCKS.add(block);
                BLOCK_ITEMS.register(tier.getId(),
                                () -> new com.sakurarina.sakuramemorial.item.AstralSpireEnergyCellBlockItem(
                                                block.get(),
                                                tier.getNameStyle().applyTo(new Item.Properties().fireResistant().stacksTo(1))));
                tier.bindBlock(block);
                return block;
        }

        private static DeferredBlock<PermafrostPantheonUnitBlock> registerPantheonUnit(
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind kind) {
                DeferredBlock<PermafrostPantheonUnitBlock> block = registerBlock(
                                kind.getId(),
                                () -> new PermafrostPantheonUnitBlock(kind),
                                kind.getNameStyle(),
                                true);
                kind.bindBlock(block);
                return block;
        }

        private static DeferredBlock<SomniumPlanisphereUnitBlock> registerPlanisphereUnit(
                        com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind kind) {
                DeferredBlock<SomniumPlanisphereUnitBlock> block = registerBlock(
                                kind.getId(),
                                () -> new SomniumPlanisphereUnitBlock(kind),
                                kind.getNameStyle(),
                                true);
                kind.bindBlock(block);
                return block;
        }

        private static java.util.Map<com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind, DeferredBlock<MnemosyneAthenaeumUnitBlock>> registerAllMnemosyneUnits() {
                java.util.Map<com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind, DeferredBlock<MnemosyneAthenaeumUnitBlock>> map =
                                new java.util.EnumMap<>(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.class);
                for (var kind : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.values()) {
                        if (!kind.isAvailable()) {
                                kind.bindBlock(null);
                                continue;
                        }
                        DeferredBlock<MnemosyneAthenaeumUnitBlock> block;
                        if (kind.isInfiniteUnit()) {
                                block = BLOCKS.register(kind.getId(), () -> new MnemosyneAthenaeumUnitBlock(kind));
                                BLOCK_ITEMS.register(kind.getId(), () -> new SakuraNameStyle.StyledBlockItem(
                                                block.get(),
                                                kind.getNameStyle().applyTo(new Item.Properties().fireResistant()),
                                                kind.getNameStyle()) {
                                        @Override
                                        public net.minecraft.network.chat.Component getStaticGradientName(
                                                        net.minecraft.world.item.ItemStack stack) {
                                                if (kind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_CUSTOM) {
                                                        var spec = stack.get(com.sakurarina.sakuramemorial.item.ModDataComponents.CUSTOM_INFINITE_SPEC.get());
                                                        if (spec != null && !spec.customTitle().isEmpty()) {
                                                                return kind.getNameStyle().apply(
                                                                                net.minecraft.network.chat.Component.literal(spec.customTitle()));
                                                        }
                                                }
                                                return super.getStaticGradientName(stack);
                                        }

                                        @Override
                                        public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(
                                                        net.minecraft.world.item.ItemStack stack) {
                                                java.util.List<appeng.api.stacks.AEKey> keys;
                                                if (kind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_CUSTOM) {
                                                        var spec = stack.get(com.sakurarina.sakuramemorial.item.ModDataComponents.CUSTOM_INFINITE_SPEC.get());
                                                        keys = spec != null ? spec.resolveKeys() : java.util.List.of();
                                                } else {
                                                        keys = com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType
                                                                        .resolveGroupKeys(kind.getInfiniteThemeGroup());
                                                }
                                                return com.sakurarina.sakuramemorial.item.tooltip.InfiniteResourceTooltipComponent
                                                                .create(keys);
                                        }
                                });
                                ALL_BLOCKS.add(block);
                        } else {
                                block = registerBlock(
                                                kind.getId(),
                                                () -> kind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.LECTERN
                                                                ? new MnemosyneLecternBlock()
                                                                : new MnemosyneAthenaeumUnitBlock(kind),
                                                kind.getNameStyle(),
                                                true);
                        }
                        kind.bindBlock(block);
                        map.put(kind, block);
                }
                return map;
        }

        private static DeferredBlock<SakuraWonderlandUnitBlock> registerWonderlandUnit(
                        com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind kind) {
                DeferredBlock<SakuraWonderlandUnitBlock> block = registerBlock(
                                kind.getId(),
                                () -> new SakuraWonderlandUnitBlock(kind),
                                kind.getNameStyle(),
                                true);
                kind.bindBlock(block);
                return block;
        }

        private static DeferredBlock<AuthorFumoBlock> registerAuthorFumoBlock(
                        String name,
                        @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceLocation fixedSkinTexture,
                        boolean hasWitchHat) {
                DeferredBlock<AuthorFumoBlock> block = BLOCKS.register(name,
                                () -> new AuthorFumoBlock(fixedSkinTexture, hasWitchHat));
                ALL_BLOCKS.add(block);
                BLOCK_ITEMS.register(name, () -> new com.sakurarina.sakuramemorial.item.AuthorFumoBlockItem(
                                block.get(),
                                SakuraNameStyle.WONDERLAND_CORE.applyTo(new Item.Properties().fireResistant().stacksTo(1))));
                return block;
        }

        private static <T extends Block> DeferredBlock<T> registerBlock(
                        String name, Supplier<T> block, SakuraNameStyle nameStyle, boolean fireResistant) {
                DeferredBlock<T> toReturn = BLOCKS.register(name, block);
                registerBlockItem(name, toReturn, nameStyle, fireResistant);
                ALL_BLOCKS.add(toReturn);
                return toReturn;
        }

        private static <T extends Block> void registerBlockItem(
                        String name, DeferredBlock<T> block, SakuraNameStyle nameStyle, boolean fireResistant) {
                BLOCK_ITEMS.register(name, () -> {
                        Item.Properties props = new Item.Properties();
                        if (fireResistant) {
                                props = props.fireResistant();
                        }
                        return nameStyle.createBlockItem(block.get(), props);
                });
        }

        public static void register(IEventBus eventBus) {
                BLOCKS.register(eventBus);
                BLOCK_ITEMS.register(eventBus);
        }
}
