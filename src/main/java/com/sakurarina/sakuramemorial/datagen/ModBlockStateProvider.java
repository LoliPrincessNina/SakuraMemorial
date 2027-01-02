package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier;
import com.sakurarina.sakuramemorial.block.SakuraMachineBlock;
import com.sakurarina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.sakurarina.sakuramemorial.block.SakuraMonolithBlock;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, SakuraMemorial.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 1. Sakura Crystal series
        registerCube(ModBlocks.SAKURA_CRYSTAL_BLOCK.get());
        registerCube(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get());
        registerCube(ModBlocks.SAKURA_CRYSTAL_TILES.get());
        registerPillar(ModBlocks.SAKURA_CRYSTAL_PILLAR.get(), "sakura_crystal_pillar");
        registerCube(ModBlocks.CHISELED_SAKURA_CRYSTAL_BLOCK.get());
        registerStairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), "sakura_crystal_stairs", "sakura_crystal_block");
        registerSlab(ModBlocks.SAKURA_CRYSTAL_SLAB.get(), "sakura_crystal_slab", "sakura_crystal_block");
        registerFence(ModBlocks.SAKURA_CRYSTAL_FENCE.get(), "sakura_crystal_fence", "sakura_crystal_block");
        registerFenceGate(ModBlocks.SAKURA_CRYSTAL_FENCE_GATE.get(), "sakura_crystal_fence_gate", "sakura_crystal_block");
        registerWall(ModBlocks.SAKURA_CRYSTAL_WALL.get(), "sakura_crystal_wall", "sakura_crystal_block");

        // 2. Sakura Pearl series
        registerCube(ModBlocks.SAKURA_PEARL_BLOCK.get());
        registerCube(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get());
        registerCube(ModBlocks.SAKURA_PEARL_TILES.get());
        registerPillar(ModBlocks.SAKURA_PEARL_PILLAR.get(), "sakura_pearl_pillar");
        registerCube(ModBlocks.CHISELED_SAKURA_PEARL_BLOCK.get());
        registerStairs(ModBlocks.SAKURA_PEARL_STAIRS.get(), "sakura_pearl_stairs", "sakura_pearl_block");
        registerSlab(ModBlocks.SAKURA_PEARL_SLAB.get(), "sakura_pearl_slab", "sakura_pearl_block");
        registerFence(ModBlocks.SAKURA_PEARL_FENCE.get(), "sakura_pearl_fence", "sakura_pearl_block");
        registerFenceGate(ModBlocks.SAKURA_PEARL_FENCE_GATE.get(), "sakura_pearl_fence_gate", "sakura_pearl_block");
        registerWall(ModBlocks.SAKURA_PEARL_WALL.get(), "sakura_pearl_wall", "sakura_pearl_block");

        // 3. Glacial Prism series
        registerCube(ModBlocks.GLACIAL_PRISM_BLOCK.get());
        registerGlacialLamp();
        registerPillar(ModBlocks.GLACIAL_PRISM_PILLAR.get(), "glacial_prism_pillar");
        registerCube(ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get());
        registerStairs(ModBlocks.GLACIAL_PRISM_STAIRS.get(), "glacial_prism_stairs", "glacial_prism_block");
        registerSlab(ModBlocks.GLACIAL_PRISM_SLAB.get(), "glacial_prism_slab", "glacial_prism_block");
        registerWall(ModBlocks.GLACIAL_PRISM_WALL.get(), "glacial_prism_wall", "glacial_prism_block");

        // 4. Astral series
        registerCube(ModBlocks.ASTRAL_BLOCK.get());
        registerCube(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get());
        registerCube(ModBlocks.ASTRAL_TILES.get());
        registerCube(ModBlocks.CRACKED_ASTRAL_TILES.get());
        registerPillar(ModBlocks.ASTRAL_PILLAR.get(), "astral_pillar");
        registerCube(ModBlocks.CHISELED_ASTRAL_BLOCK.get());
        registerStairs(ModBlocks.ASTRAL_STAIRS.get(), "astral_stairs", "astral_block");
        registerSlab(ModBlocks.ASTRAL_SLAB.get(), "astral_slab", "astral_block");
        registerWall(ModBlocks.ASTRAL_WALL.get(), "astral_wall", "astral_block");
        registerTrapdoor(ModBlocks.ASTRAL_TRAPDOOR.get(), "astral_trapdoor", "cutout");
        registerDoor(ModBlocks.ASTRAL_DOOR.get(), "astral_door", "cutout");

        // 5. Sakura series
        registerCube(ModBlocks.SAKURA_BLOCK.get());
        registerCube(ModBlocks.GALVANIZED_SAKURA_BLOCK.get());
        registerCube(ModBlocks.SAKURA_TILES.get());
        registerCube(ModBlocks.CRACKED_SAKURA_TILES.get());
        registerPillar(ModBlocks.SAKURA_PILLAR.get(), "sakura_pillar");
        registerCube(ModBlocks.CHISELED_SAKURA_BLOCK.get());
        registerStairs(ModBlocks.SAKURA_STAIRS.get(), "sakura_stairs", "sakura_block");
        registerSlab(ModBlocks.SAKURA_SLAB.get(), "sakura_slab", "sakura_block");
        registerWall(ModBlocks.SAKURA_WALL.get(), "sakura_wall", "sakura_block");
        registerTrapdoor(ModBlocks.SAKURA_TRAPDOOR.get(), "sakura_trapdoor", "translucent");
        registerDoor(ModBlocks.SAKURA_DOOR.get(), "sakura_door", "cutout");

        // 6. Sakura Memorial Block (base only)
        registerCube(ModBlocks.SAKURA_MEMORIAL_BLOCK.get());

        // 7. Sakura Riuri series
        simpleBlockWithItem(
                ModBlocks.SAKURA_RIURI.get(),
                models().cubeAll(ModBlocks.SAKURA_RIURI.getId().getPath(), modLoc("block/sakura_riuri"))
                        .renderType("translucent")
        );
        registerRiuriPane(ModBlocks.SAKURA_RIURI_PANE.get(), "sakura_riuri_pane", "sakura_riuri");
        registerTrapdoor(ModBlocks.SAKURA_RIURI_TRAPDOOR.get(), "sakura_riuri_trapdoor", "cutout");
        registerDoor(ModBlocks.SAKURA_RIURI_DOOR.get(), "sakura_riuri_door", "cutout");

        // 8. Sakura Memorial Riuri series
        simpleBlockWithItem(
                ModBlocks.SAKURA_MEMORIAL_RIURI.get(),
                models().cubeAll(ModBlocks.SAKURA_MEMORIAL_RIURI.getId().getPath(), modLoc("block/sakura_memorial_riuri"))
                        .renderType("translucent")
        );
        registerRiuriPane(ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.get(), "sakura_memorial_riuri_pane", "sakura_memorial_riuri");
        registerTrapdoor(ModBlocks.SAKURA_MEMORIAL_RIURI_TRAPDOOR.get(), "sakura_memorial_riuri_trapdoor", "cutout");
        registerDoor(ModBlocks.SAKURA_MEMORIAL_RIURI_DOOR.get(), "sakura_memorial_riuri_door", "cutout");

        // 9. Machine Cores
        registerCube(ModBlocks.SAKURA_MACHINE_CORE.get());
        registerCube(ModBlocks.FROST_SAKURA_CORE.get());
        registerCube(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get());

        // 10. Astral Pedestal & 3 Monoliths
        simpleBlockWithItem(
                ModBlocks.ASTRAL_PEDESTAL.get(),
                models().getExistingFile(modLoc("block/astral_pedestal"))
        );
        registerMonolith(
                ModBlocks.SAKURA_MONOLITH.get(),
                "sakura_monolith",
                "sakura_crystal_block",
                "sakura_crystal_pillar",
                "sakura_monolith_core"
        );
        registerMonolith(
                ModBlocks.FROST_MONOLITH.get(),
                "frost_monolith",
                "glacial_prism_block",
                "glacial_prism_pillar",
                "frost_monolith_core"
        );
        registerMonolith(
                ModBlocks.STARDUST_MONOLITH.get(),
                "stardust_monolith",
                "astral_block",
                "astral_pillar",
                "stardust_monolith_core"
        );

        // 11. Budding Crystals & Clusters
        registerCube(ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get());
        registerCube(ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get());
        registerCube(ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get());
        registerCube(ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get());
        registerCrystalCluster(ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get(), "small_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get(), "medium_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get(), "large_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.SAKURA_CRYSTAL_CLUSTER.get(), "sakura_crystal_cluster");

        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            registerMachineBlock(machineType);
        }

        for (SakuraEnergyCellTier tier : SakuraEnergyCellTier.values()) {
            registerEnergyCellBlock(tier);
        }

        registerDriveBlock();
        registerPatternProviderBlock();
        registerInterfaceBlock();

        // 12. Astral Convergence Spire Multiblock blocks
        registerCube(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get());
        registerSpireControllerBlock();
        for (var unitKind : com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.values()) {
            if (unitKind.isRegistered() && unitKind.getBlockOrNull() != null) {
                registerSpireOnlineCube(unitKind.getBlockOrNull(), unitKind.getId(),
                        com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock.ONLINE);
            }
        }
        for (var cellTier : com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.values()) {
            registerSpireOnlineCube(cellTier.getBlock(), cellTier.getId(),
                    com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock.ONLINE);
        }

        // 13. Permafrost Pantheon Multiblock blocks (strictly after Astral Convergence Spire)
        registerCube(ModBlocks.PERMAFROST_PANTHEON_CASING.get());
        registerTranslucentCube(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), "permafrost_pantheon_iridescent_glass");
        registerPantheonControllerBlock();
        for (var unitKind : com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.values()) {
            if (unitKind.isRegistered() && unitKind.getBlockOrNull() != null) {
                registerSpireOnlineCube(unitKind.getBlockOrNull(), unitKind.getId(),
                        com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock.ONLINE);
            }
        }

        // 14. Somnium Planisphere Multiblock blocks (strictly after Permafrost Pantheon)
        registerCube(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get());
        registerPlanisphereControllerBlock();
        for (var unitKind : com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.values()) {
            registerSpireOnlineCube(unitKind.getBlock(), unitKind.getId(),
                    com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock.ONLINE);
        }

        // 15. Sakura Wonderland Multiblock blocks (strictly after Somnium Planisphere)
        registerCube(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get());
        registerWonderlandBarrierBlock();
        registerWonderlandCoreBlock();
        for (var unitKind : com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.values()) {
            registerSpireOnlineCube(unitKind.getBlock(), unitKind.getId(),
                    com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock.ONLINE);
        }

        // 16. Mnemosyne Athenaeum Multiblock blocks (47x47x47)
        registerCube(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get());
        registerCube(ModBlocks.MNEMOSYNE_ATHENAEUM_BOOKSHELF.get());
        registerTranslucentCube(ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get(), "mnemosyne_athenaeum_stained_glass");
        simpleBlock(ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get(),
                models().getExistingFile(modLoc("block/mnemosyne_athenaeum_chandelier")));
        registerCube(ModBlocks.MNEMOSYNE_NODE.get());
        {
            ModelFile coreModel = models().cubeAll("mnemosyne_athenaeum_core", modLoc("block/mnemosyne_athenaeum_core"));
            getVariantBuilder(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()).forAllStates(st -> {
                Direction facing = st.getValue(com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumCoreBlock.FACING);
                int rotY = ((int) facing.toYRot() + 180) % 360;
                return ConfiguredModel.builder().modelFile(coreModel).rotationY(rotY).build();
            });
            simpleBlockItem(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get(), coreModel);
        }
        for (var unitKind : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.values()) {
            if (unitKind.isRegistered() && unitKind.getBlockOrNull() != null) {
                if (unitKind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.LECTERN) {
                    ModelFile lecternModel = models().getExistingFile(modLoc("block/mnemosyne_athenaeum_lectern"));
                    horizontalBlock(unitKind.getBlockOrNull(), lecternModel);
                    simpleBlockItem(unitKind.getBlockOrNull(), lecternModel);
                } else {
                    registerCube(unitKind.getBlockOrNull());
                }
            }
        }

        for (ModFluids.FluidEntry fluid : ModFluids.ALL_FLUIDS) {
            simpleBlock(
                    fluid.block().get(),
                    models().getBuilder(fluid.name() + "_fluid_block")
                            .texture("particle", fluid.stillTexture())
            );
        }

        registerAliceWonderlandBlocks();
    }

    private void registerAliceWonderlandBlocks() {
        // 1. Natural Terrain & Mineral
        ModelFile grassModel = models().cubeBottomTop(
                "wonderland_grass_block",
                modLoc("block/wonderland_grass_block_side"),
                modLoc("block/wonderland_soil"),
                modLoc("block/wonderland_grass_block_top")
        );
        getVariantBuilder(ModBlocks.WONDERLAND_GRASS_BLOCK.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(grassModel).build(),
                net.minecraft.world.level.block.SnowyDirtBlock.SNOWY
        );
        simpleBlockItem(ModBlocks.WONDERLAND_GRASS_BLOCK.get(), grassModel);
        registerCube(ModBlocks.WONDERLAND_SOIL.get());
        registerCube(ModBlocks.WONDERLAND_STONE.get());
        registerCube(ModBlocks.WONDERLAND_COBBLESTONE.get());
        registerCube(ModBlocks.WONDERLAND_STONE_BRICKS.get());

        ResourceLocation wBrickTex = modLoc("block/wonderland_stone_bricks");
        stairsBlock(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), wBrickTex);
        simpleBlockItem(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), models().getExistingFile(modLoc("block/wonderland_stone_brick_stairs")));
        ModelFile wBrickDoubleSlab = models().cubeAll("wonderland_stone_brick_slab_double", wBrickTex);
        slabBlock(ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get(), wBrickDoubleSlab.getLocation(), wBrickTex);
        simpleBlockItem(ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get(), models().getExistingFile(modLoc("block/wonderland_stone_brick_slab")));
        wallBlock(ModBlocks.WONDERLAND_STONE_BRICK_WALL.get(), wBrickTex);
        itemModels().wallInventory("wonderland_stone_brick_wall", wBrickTex);

        registerCube(ModBlocks.LOOKING_GLASS_ORE.get());
        registerCube(ModBlocks.SAKURA_ORE.get());
        registerCube(ModBlocks.GLACIAL_ORE.get());
        registerCube(ModBlocks.ASTRAL_ORE.get());
        registerCube(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get());

        // 2. Tumtum Wood & Tea-Blossom Flora
        registerLog(ModBlocks.TUMTUM_LOG.get(), "tumtum_log", "tumtum_log", "tumtum_log_top");
        registerLog(ModBlocks.STRIPPED_TUMTUM_LOG.get(), "stripped_tumtum_log", "stripped_tumtum_log", "stripped_tumtum_log_top");
        registerLog(ModBlocks.TUMTUM_WOOD.get(), "tumtum_wood", "tumtum_log", "tumtum_log");
        registerLog(ModBlocks.STRIPPED_TUMTUM_WOOD.get(), "stripped_tumtum_wood", "stripped_tumtum_log", "stripped_tumtum_log");
        registerCube(ModBlocks.TUMTUM_PLANKS.get());

        ResourceLocation tumPlanksTex = modLoc("block/tumtum_planks");
        stairsBlock(ModBlocks.TUMTUM_STAIRS.get(), tumPlanksTex);
        simpleBlockItem(ModBlocks.TUMTUM_STAIRS.get(), models().getExistingFile(modLoc("block/tumtum_stairs")));
        ModelFile tumDoubleSlab = models().cubeAll("tumtum_slab_double", tumPlanksTex);
        slabBlock(ModBlocks.TUMTUM_SLAB.get(), tumDoubleSlab.getLocation(), tumPlanksTex);
        simpleBlockItem(ModBlocks.TUMTUM_SLAB.get(), models().getExistingFile(modLoc("block/tumtum_slab")));
        fenceBlock(ModBlocks.TUMTUM_FENCE.get(), tumPlanksTex);
        itemModels().fenceInventory("tumtum_fence", tumPlanksTex);
        fenceGateBlock(ModBlocks.TUMTUM_FENCE_GATE.get(), tumPlanksTex);
        simpleBlockItem(ModBlocks.TUMTUM_FENCE_GATE.get(), models().getExistingFile(modLoc("block/tumtum_fence_gate")));
        registerDoor(ModBlocks.TUMTUM_DOOR.get(), "tumtum_door", "cutout");
        registerTrapdoor(ModBlocks.TUMTUM_TRAPDOOR.get(), "tumtum_trapdoor", "cutout");

        registerLog(ModBlocks.TEA_BLOSSOM_LOG.get(), "tea_blossom_log", "tea_blossom_log", "tea_blossom_log_top");
        registerLog(ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get(), "stripped_tea_blossom_log", "stripped_tea_blossom_log", "stripped_tea_blossom_log_top");
        registerLog(ModBlocks.TEA_BLOSSOM_WOOD.get(), "tea_blossom_wood", "tea_blossom_log", "tea_blossom_log");
        registerLog(ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD.get(), "stripped_tea_blossom_wood", "stripped_tea_blossom_log", "stripped_tea_blossom_log");
        registerCube(ModBlocks.TEA_BLOSSOM_PLANKS.get());

        ResourceLocation teaPlanksTex = modLoc("block/tea_blossom_planks");
        stairsBlock(ModBlocks.TEA_BLOSSOM_STAIRS.get(), teaPlanksTex);
        simpleBlockItem(ModBlocks.TEA_BLOSSOM_STAIRS.get(), models().getExistingFile(modLoc("block/tea_blossom_stairs")));
        ModelFile teaDoubleSlab = models().cubeAll("tea_blossom_slab_double", teaPlanksTex);
        slabBlock(ModBlocks.TEA_BLOSSOM_SLAB.get(), teaDoubleSlab.getLocation(), teaPlanksTex);
        simpleBlockItem(ModBlocks.TEA_BLOSSOM_SLAB.get(), models().getExistingFile(modLoc("block/tea_blossom_slab")));
        fenceBlock(ModBlocks.TEA_BLOSSOM_FENCE.get(), teaPlanksTex);
        itemModels().fenceInventory("tea_blossom_fence", teaPlanksTex);
        fenceGateBlock(ModBlocks.TEA_BLOSSOM_FENCE_GATE.get(), teaPlanksTex);
        simpleBlockItem(ModBlocks.TEA_BLOSSOM_FENCE_GATE.get(), models().getExistingFile(modLoc("block/tea_blossom_fence_gate")));
        registerDoor(ModBlocks.TEA_BLOSSOM_DOOR.get(), "tea_blossom_door", "cutout");
        registerTrapdoor(ModBlocks.TEA_BLOSSOM_TRAPDOOR.get(), "tea_blossom_trapdoor", "cutout");

        simpleBlockWithItem(ModBlocks.TUMTUM_LEAVES.get(),
                models().withExistingParent("tumtum_leaves", "block/leaves")
                        .texture("all", modLoc("block/tumtum_leaves")).renderType("cutout_mipped"));
        simpleBlockWithItem(ModBlocks.TEA_BLOSSOM_LEAVES.get(),
                models().withExistingParent("tea_blossom_leaves", "block/leaves")
                        .texture("all", modLoc("block/tea_blossom_leaves")).renderType("cutout_mipped"));
        registerCrossPlant(ModBlocks.TUMTUM_SAPLING.get(), "tumtum_sapling");
        registerCrossPlant(ModBlocks.TEA_BLOSSOM_SAPLING.get(), "tea_blossom_sapling");

        // 3. Caterpillar Giant Mushrooms & Queen's Roses
        registerCube(ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.get());
        registerCube(ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.get());
        registerLog(ModBlocks.WONDERLAND_MUSHROOM_STEM.get(), "wonderland_mushroom_stem", "wonderland_mushroom_stem", "wonderland_mushroom_stem_top");
        registerCube(ModBlocks.WONDERLAND_SPORE_LANTERN.get());
        registerCrossPlant(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get(), "wonderland_blue_mushroom");
        registerCrossPlant(ModBlocks.WONDERLAND_PINK_MUSHROOM.get(), "wonderland_pink_mushroom");
        registerCube(ModBlocks.ROYAL_HEDGE.get());
        registerCrossPlant(ModBlocks.WONDERLAND_WHITE_ROSE.get(), "wonderland_white_rose");
        registerCrossPlant(ModBlocks.WONDERLAND_PAINTED_ROSE.get(), "wonderland_painted_rose");
        registerCrossPlant(ModBlocks.WONDERLAND_RED_ROSE.get(), "wonderland_red_rose");

        // 4. Chessboard & Royal Card-Suit Architecture
        registerCube(ModBlocks.IVORY_CHESS_TILE.get());
        registerStairs(ModBlocks.IVORY_CHESS_STAIRS.get(), "ivory_chess_stairs", "ivory_chess_tile");
        registerSlab(ModBlocks.IVORY_CHESS_SLAB.get(), "ivory_chess_slab", "ivory_chess_tile");
        registerWall(ModBlocks.IVORY_CHESS_WALL.get(), "ivory_chess_wall", "ivory_chess_tile");
        registerPillar(ModBlocks.IVORY_CHESS_PILLAR.get(), "ivory_chess_pillar");

        registerCube(ModBlocks.ONYX_CHESS_TILE.get());
        registerStairs(ModBlocks.ONYX_CHESS_STAIRS.get(), "onyx_chess_stairs", "onyx_chess_tile");
        registerSlab(ModBlocks.ONYX_CHESS_SLAB.get(), "onyx_chess_slab", "onyx_chess_tile");
        registerWall(ModBlocks.ONYX_CHESS_WALL.get(), "onyx_chess_wall", "onyx_chess_tile");
        registerPillar(ModBlocks.ONYX_CHESS_PILLAR.get(), "onyx_chess_pillar");

        registerHorizontalCube(ModBlocks.CARD_SUIT_HEART_BLOCK.get());
        registerHorizontalCube(ModBlocks.CARD_SUIT_SPADE_BLOCK.get());
        registerCube(ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get());
        registerHorizontalCube(ModBlocks.CARD_SUIT_CLUB_BLOCK.get());
        registerCube(ModBlocks.HEART_PALACE_LAMP.get());
        simpleBlockWithItem(
                ModBlocks.LOOKING_GLASS_BLOCK.get(),
                models().cubeAll("looking_glass_block", modLoc("block/looking_glass_block")).renderType("translucent")
        );
        ModelFile lgAnchorModel = models().cubeAll("looking_glass_anchor", modLoc("block/looking_glass_anchor"));
        getVariantBuilder(ModBlocks.LOOKING_GLASS_ANCHOR.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(lgAnchorModel).build(),
                com.sakurarina.sakuramemorial.block.StructureProtectedBlock.FROM_STRUCTURE
        );
        simpleBlockItem(ModBlocks.LOOKING_GLASS_ANCHOR.get(), lgAnchorModel);
        ModelFile altarModel = models().getExistingFile(modLoc("block/queen_trial_altar"));
        horizontalBlock(ModBlocks.QUEEN_TRIAL_ALTAR.get(), altarModel);
        simpleBlockItem(ModBlocks.QUEEN_TRIAL_ALTAR.get(), altarModel);
        ModelFile trophyModel = models().getExistingFile(modLoc("block/queen_of_hearts_trophy"));
        horizontalBlock(ModBlocks.QUEEN_OF_HEARTS_TROPHY.get(), trophyModel);
        simpleBlockItem(ModBlocks.QUEEN_OF_HEARTS_TROPHY.get(), trophyModel);
        ModelFile pedModel = models().cubeBottomTop(
                "chess_promotion_pedestal",
                modLoc("block/chess_promotion_pedestal_side"),
                modLoc("block/ivory_chess_tile"),
                modLoc("block/chess_promotion_pedestal_top")
        );
        getVariantBuilder(ModBlocks.CHESS_PROMOTION_PEDESTAL.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(pedModel).build(),
                com.sakurarina.sakuramemorial.block.ChessPromotionPedestalBlock.TRIAL_ACTIVE
        );
        simpleBlockItem(ModBlocks.CHESS_PROMOTION_PEDESTAL.get(), pedModel);

        ModelFile keyholeModel = models().orientable(
                "wonderland_keyhole_door",
                modLoc("block/wonderland_keyhole_door_side"),
                modLoc("block/wonderland_keyhole_door_front"),
                modLoc("block/wonderland_keyhole_door_top")
        );
        getVariantBuilder(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder()
                        .modelFile(keyholeModel)
                        .rotationY((int) state.getValue(com.sakurarina.sakuramemorial.block.WonderlandKeyholeDoorBlock.FACING).toYRot() + 180)
                        .build(),
                com.sakurarina.sakuramemorial.block.StructureProtectedBlock.FROM_STRUCTURE
        );
        simpleBlockItem(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get(), keyholeModel);

        // Souvenirs & Author Fumo
        ModelFile rabbitPlushModel = models().getExistingFile(modLoc("block/white_rabbit_plush"));
        getVariantBuilder(ModBlocks.WHITE_RABBIT_PLUSH.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder()
                        .modelFile(rabbitPlushModel)
                        .rotationY(((int) state.getValue(com.sakurarina.sakuramemorial.block.WhiteRabbitPlushBlock.FACING).toYRot() + 180) % 360)
                        .build(),
                com.sakurarina.sakuramemorial.block.WhiteRabbitPlushBlock.WATERLOGGED
        );
        simpleBlockItem(ModBlocks.WHITE_RABBIT_PLUSH.get(), rabbitPlushModel);

        ModelFile teasetModel = models().getExistingFile(modLoc("block/royal_rose_teaset"));
        getVariantBuilder(ModBlocks.ROYAL_ROSE_TEASET.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder()
                        .modelFile(teasetModel)
                        .rotationY(((int) state.getValue(com.sakurarina.sakuramemorial.block.RoyalRoseTeasetBlock.FACING).toYRot() + 180) % 360)
                        .build(),
                com.sakurarina.sakuramemorial.block.RoyalRoseTeasetBlock.WATERLOGGED
        );
        simpleBlockItem(ModBlocks.ROYAL_ROSE_TEASET.get(), teasetModel);

        ModelFile fumoParticleModel = models().getBuilder("author_fumo")
                .texture("particle", modLoc("block/wonderland_grass_block_top"));
        // Note: item model author_fumo.json (parent builtin/entity) is hand-authored and left untouched!
        getVariantBuilder(ModBlocks.AUTHOR_FUMO.get()).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(fumoParticleModel).build(),
                com.sakurarina.sakuramemorial.block.AuthorFumoBlock.FACING,
                com.sakurarina.sakuramemorial.block.AuthorFumoBlock.WATERLOGGED
        );

        // Character Fumo plushies (item models are hand-authored builtin/entity in src/main/resources)
        for (var fumo : java.util.List.of(
                ModBlocks.RIURI_FUMO, ModBlocks.SHIORI_FUMO, ModBlocks.VIVIAN_FUMO, ModBlocks.FROSTELLA_FUMO,
                ModBlocks.AYA_FUMO, ModBlocks.ANN_FUMO, ModBlocks.FREYNIA_FUMO,
                ModBlocks.SHADOW_MISTRESS_FUMO, ModBlocks.YINXIN_FUMO, ModBlocks.ARTEMIS_FUMO,
                ModBlocks.FLAMING_SPIRIT_FUMO, ModBlocks.MERCENARY_F_FUMO, ModBlocks.GINA_FUMO,
                ModBlocks.ZHIMENG_FUMO, ModBlocks.EDITH_FUMO, ModBlocks.ICY_FUMO)) {
            String fumoName = fumo.getId().getPath();
            ModelFile fumoModel = models().getBuilder(fumoName)
                    .texture("particle", modLoc("entity/" + fumoName));
            getVariantBuilder(fumo.get()).forAllStatesExcept(
                    state -> ConfiguredModel.builder().modelFile(fumoModel).build(),
                    com.sakurarina.sakuramemorial.block.AuthorFumoBlock.FACING,
                    com.sakurarina.sakuramemorial.block.AuthorFumoBlock.WATERLOGGED
            );
        }

        simpleBlockWithItem(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get(), cubeAll(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get()));

        // Phase 6: Wonderland x AE2 Devices
        {
            ModelFile lgOff = models().cubeAll("looking_glass_pattern_provider", modLoc("block/looking_glass_pattern_provider"));
            ModelFile lgOn = models().cubeAll("looking_glass_pattern_provider_on", modLoc("block/looking_glass_pattern_provider_on"));
            ResourceLocation arrowOff = modLoc("block/looking_glass_pattern_provider_arrow");
            ResourceLocation arrowOn = modLoc("block/looking_glass_pattern_provider_arrow_on");
            ResourceLocation baseOff = modLoc("block/looking_glass_pattern_provider");
            ResourceLocation baseOn = modLoc("block/looking_glass_pattern_provider_on");
            ModelFile lgDirOff = models().cube("looking_glass_pattern_provider_dir", baseOff, baseOff, arrowOff, baseOff, baseOff, baseOff).texture("particle", baseOff);
            ModelFile lgDirOn = models().cube("looking_glass_pattern_provider_dir_on", baseOn, baseOn, arrowOn, baseOn, baseOn, baseOn).texture("particle", baseOn);
            getVariantBuilder(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get()).forAllStates(state -> {
                boolean online = state.getValue(com.sakurarina.sakuramemorial.block.LookingGlassPatternProviderBlock.ONLINE);
                var pd = state.getValue(com.sakurarina.sakuramemorial.block.LookingGlassPatternProviderBlock.PUSH_DIRECTION);
                if (pd == com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock.PushDir.NONE) {
                    return ConfiguredModel.builder().modelFile(online ? lgOn : lgOff).build();
                }
                Direction dir = pd.toDirection();
                int rotX = dir == Direction.UP ? -90 : (dir == Direction.DOWN ? 90 : 0);
                int rotY = switch (dir) {
                    case SOUTH -> 180;
                    case WEST -> 270;
                    case EAST -> 90;
                    default -> 0;
                };
                return ConfiguredModel.builder().modelFile(online ? lgDirOn : lgDirOff).rotationX(rotX).rotationY(rotY).build();
            });
            simpleBlockItem(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get(), lgOff);
        }
        {
            ModelFile chOff = models().cubeAll("cheshire_phase_connector", modLoc("block/cheshire_phase_connector"));
            ModelFile chOn = models().cubeAll("cheshire_phase_connector_on", modLoc("block/cheshire_phase_connector_on"));
            getVariantBuilder(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get()).forAllStates(state ->
                    ConfiguredModel.builder()
                            .modelFile(state.getValue(com.sakurarina.sakuramemorial.block.CheshirePhaseConnectorBlock.ONLINE)
                                    && state.getValue(com.sakurarina.sakuramemorial.block.CheshirePhaseConnectorBlock.LINKED)
                                    ? chOn : chOff)
                            .build()
            );
            simpleBlockItem(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get(), chOff);
        }
        {
            ModelFile cwOff = models().cubeBottomTop("chrono_watch_accelerator",
                    modLoc("block/chrono_watch_accelerator_side"),
                    modLoc("block/chrono_watch_accelerator_bottom"),
                    modLoc("block/chrono_watch_accelerator_top"));
            ModelFile cwOn = models().cubeBottomTop("chrono_watch_accelerator_on",
                    modLoc("block/chrono_watch_accelerator_side_on"),
                    modLoc("block/chrono_watch_accelerator_bottom"),
                    modLoc("block/chrono_watch_accelerator_top_on"));
            getVariantBuilder(ModBlocks.CHRONO_WATCH_ACCELERATOR.get()).forAllStates(state ->
                    ConfiguredModel.builder()
                            .modelFile(state.getValue(com.sakurarina.sakuramemorial.block.ChronoWatchAcceleratorBlock.ONLINE) ? cwOn : cwOff)
                            .build()
            );
            simpleBlockItem(ModBlocks.CHRONO_WATCH_ACCELERATOR.get(), cwOff);
        }
        {
            ModelFile anOff = models().cubeBottomTop("four_suit_celestial_anchor",
                    modLoc("block/four_suit_celestial_anchor_side"),
                    modLoc("block/four_suit_celestial_anchor_bottom"),
                    modLoc("block/four_suit_celestial_anchor_top"));
            ModelFile anOn = models().cubeBottomTop("four_suit_celestial_anchor_on",
                    modLoc("block/four_suit_celestial_anchor_side_on"),
                    modLoc("block/four_suit_celestial_anchor_bottom"),
                    modLoc("block/four_suit_celestial_anchor_top_on"));
            getVariantBuilder(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get()).forAllStates(state ->
                    ConfiguredModel.builder()
                            .modelFile(state.getValue(com.sakurarina.sakuramemorial.block.FourSuitCelestialAnchorBlock.ONLINE)
                                    && state.getValue(com.sakurarina.sakuramemorial.block.FourSuitCelestialAnchorBlock.LOCKED)
                                    ? anOn : anOff)
                            .build()
            );
            simpleBlockItem(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get(), anOff);
        }
    }

    private void registerLog(RotatedPillarBlock block, String name, String sideTex, String endTex) {
        ResourceLocation side = modLoc("block/" + sideTex);
        ResourceLocation end = modLoc("block/" + endTex);
        ModelFile vertical = models().cubeColumn(name, side, end);
        ModelFile horizontal = models().cubeColumnHorizontal(name + "_horizontal", side, end);
        axisBlock(block, vertical, horizontal);
        simpleBlockItem(block, vertical);
    }

    private void registerCrossPlant(Block block, String name) {
        ModelFile cross = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        simpleBlock(block, cross);
        itemModels().withExistingParent(name, "item/generated")
                .texture("layer0", modLoc("block/" + name));
    }

    private void registerCube(Block block) {
        String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile cube = models().cubeAll(name, modLoc("block/" + name));
        if (block instanceof StructureProtectedBlock) {
            getVariantBuilder(block).forAllStatesExcept(
                    state -> ConfiguredModel.builder().modelFile(cube).build(),
                    StructureProtectedBlock.FROM_STRUCTURE
            );
            simpleBlockItem(block, cube);
        } else {
            simpleBlockWithItem(block, cube);
        }
    }

    private void registerHorizontalCube(Block block) {
        String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile cube = models().cubeAll(name, modLoc("block/" + name));
        horizontalBlock(block, cube);
        simpleBlockItem(block, cube);
    }

    private void registerGlacialLamp() {
        ModelFile offModel = models().cubeAll("glacial_prism_lamp_off", modLoc("block/glacial_prism_lamp_off"));
        ModelFile onModel = models().cubeAll("glacial_prism_lamp_on", modLoc("block/glacial_prism_lamp_on"));
        getVariantBuilder(ModBlocks.GLACIAL_PRISM_LAMP.get()).forAllStates(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(RedstoneLampBlock.LIT) ? onModel : offModel)
                        .build()
        );
        simpleBlockItem(ModBlocks.GLACIAL_PRISM_LAMP.get(), offModel);
    }

    private void registerPillar(RotatedPillarBlock pillar, String name) {
        ResourceLocation side = modLoc("block/" + name + "_side");
        ResourceLocation end = modLoc("block/" + name + "_top");
        ModelFile vertical = models().cubeColumn(name, side, end);
        ModelFile horizontal = models().cubeColumnHorizontal(name + "_horizontal", side, end);
        axisBlock(pillar, vertical, horizontal);
        simpleBlockItem(pillar, vertical);
    }

    private void registerStairs(StairBlock stairs, String name, String baseTextureName) {
        ResourceLocation tex = modLoc("block/ctm/" + baseTextureName + "_full");
        stairsBlock(stairs, tex);
        simpleBlockItem(stairs, models().getExistingFile(modLoc("block/" + name)));
    }

    private void registerSlab(SlabBlock slab, String name, String baseTextureName) {
        ResourceLocation tex = modLoc("block/ctm/" + baseTextureName + "_full");
        ModelFile doubleSlab = models().cubeAll(name + "_double", tex);
        slabBlock(slab, doubleSlab.getLocation(), tex);
        simpleBlockItem(slab, models().getExistingFile(modLoc("block/" + name)));
    }

    private void registerWall(WallBlock wall, String name, String baseTextureName) {
        ResourceLocation tex = modLoc("block/" + baseTextureName);
        wallBlock(wall, tex);
        itemModels().wallInventory(name, tex);
    }

    private void registerFence(FenceBlock fence, String name, String baseTextureName) {
        ResourceLocation tex = modLoc("block/" + baseTextureName);
        fenceBlock(fence, tex);
        itemModels().fenceInventory(name, tex);
    }

    private void registerFenceGate(FenceGateBlock gate, String name, String baseTextureName) {
        ResourceLocation tex = modLoc("block/" + baseTextureName);
        fenceGateBlock(gate, tex);
        simpleBlockItem(gate, models().getExistingFile(modLoc("block/" + name)));
    }

    private void registerTrapdoor(TrapDoorBlock trapdoor, String name, String renderType) {
        trapdoorBlockWithRenderType(trapdoor, modLoc("block/" + name), true, renderType);
        simpleBlockItem(trapdoor, models().getExistingFile(modLoc("block/" + name + "_bottom")));
    }

    private void registerDoor(DoorBlock door, String name, String renderType) {
        doorBlockWithRenderType(
                door,
                modLoc("block/" + name + "_bottom"),
                modLoc("block/" + name + "_top"),
                renderType
        );
        itemModels().withExistingParent(name, "item/generated")
                .texture("layer0", modLoc("item/" + name));
    }

    private void registerRiuriPane(IronBarsBlock pane, String paneName, String parentRiuriName) {
        ResourceLocation riuriTex = modLoc("block/" + parentRiuriName);
        paneBlockWithRenderType(pane, riuriTex, riuriTex, "translucent");
        itemModels().withExistingParent(paneName, "item/generated")
                .texture("layer0", riuriTex);
    }

    private void registerMonolith(
            SakuraMonolithBlock monolith,
            String name,
            String baseBlockName,
            String pillarName,
            String corePrefix
    ) {
        ResourceLocation baseTex = modLoc("block/" + baseBlockName);
        ResourceLocation sideTex = modLoc("block/ctm/" + pillarName + "_side_middle");
        ResourceLocation topTex = modLoc("block/" + pillarName + "_top");
        ResourceLocation coreOff = modLoc("block/" + corePrefix + "_off");
        ResourceLocation coreOn = modLoc("block/" + corePrefix + "_on");

        ModelFile lowerOff = models().withExistingParent(name + "_lower_off", modLoc("block/monolith_lower_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex)
                .texture("core", coreOff);
        ModelFile lowerOn = models().withExistingParent(name + "_lower_on", modLoc("block/monolith_lower_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex)
                .texture("core", coreOn);
        ModelFile middle = models().withExistingParent(name + "_middle", modLoc("block/monolith_middle_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex);
        ModelFile upperOff = models().withExistingParent(name + "_upper_off", modLoc("block/monolith_upper_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex)
                .texture("core", coreOff);
        ModelFile upperOn = models().withExistingParent(name + "_upper_on", modLoc("block/monolith_upper_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex)
                .texture("core", coreOn);

        ModelFile itemModel = models().withExistingParent(name + "_inventory", modLoc("block/monolith_item_base"))
                .texture("base", baseTex)
                .texture("side", sideTex)
                .texture("top", topTex)
                .texture("core", coreOn);

        getVariantBuilder(monolith).forAllStatesExcept(state -> {
            SakuraMonolithBlock.MonolithPart part = state.getValue(SakuraMonolithBlock.PART);
            boolean powered = state.getValue(SakuraMonolithBlock.POWERED);
            ModelFile file = switch (part) {
                case LOWER -> powered ? lowerOn : lowerOff;
                case MIDDLE -> middle;
                case UPPER -> powered ? upperOn : upperOff;
            };
            return ConfiguredModel.builder().modelFile(file).build();
        }, SakuraMonolithBlock.RADIUS_STAGE);

        simpleBlockItem(monolith, itemModel);
    }

    private void registerDriveBlock() {
        String id = "sakura_memorial_drive";
        ModelFile onlineModel = models().getExistingFile(modLoc("block/" + id));
        ModelFile offlineModel = models().getExistingFile(modLoc("block/" + id + "_off"));
        ModelFile baseItemModel = models().getExistingFile(modLoc("block/drive/sakura_drive_base_off"));

        getVariantBuilder(ModBlocks.SAKURA_MEMORIAL_DRIVE.get()).forAllStates(state -> {
            Direction facing = state.getValue(SakuraMemorialDriveBlock.FACING);
            boolean online = state.getValue(SakuraMemorialDriveBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onlineModel : offlineModel)
                    .rotationY(rotY)
                    .build();
        });

        simpleBlockItem(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), baseItemModel);
    }

    private void registerPatternProviderBlock() {
        String id = "sakura_memorial_pattern_provider";
        // Omni-directional (NONE) uses the pure symmetric back texture with NO arrows on any face.
        ModelFile omniOff = models().cubeAll(id, modLoc("block/" + id + "_back"));
        ModelFile omniOn = models().cubeAll(id + "_on", modLoc("block/" + id + "_back_on"));
        // Directional: up = front (exit), down = back (no arrow), all 4 sides = upward arrow toward front.
        ModelFile dirOff = models().cube(id + "_dir",
                modLoc("block/" + id + "_back"),
                modLoc("block/" + id + "_front"),
                modLoc("block/" + id + "_side"),
                modLoc("block/" + id + "_side"),
                modLoc("block/" + id + "_side"),
                modLoc("block/" + id + "_side"))
                .texture("particle", modLoc("block/" + id + "_front"));
        ModelFile dirOn = models().cube(id + "_dir_on",
                modLoc("block/" + id + "_back_on"),
                modLoc("block/" + id + "_front_on"),
                modLoc("block/" + id + "_side_on"),
                modLoc("block/" + id + "_side_on"),
                modLoc("block/" + id + "_side_on"),
                modLoc("block/" + id + "_side_on"))
                .texture("particle", modLoc("block/" + id + "_front_on"));

        getVariantBuilder(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get()).forAllStates(state -> {
            var pushDir = state.getValue(com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock.PUSH_DIRECTION);
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock.ONLINE);
            Direction facing = pushDir.toDirection();
            if (facing == null) {
                return ConfiguredModel.builder()
                        .modelFile(online ? omniOn : omniOff)
                        .build();
            }
            int rotX = switch (facing) {
                case UP -> 0;
                case DOWN -> 180;
                default -> 90;
            };
            int rotY = switch (facing) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(online ? dirOn : dirOff)
                    .rotationX(rotX)
                    .rotationY(rotY)
                    .build();
        });
        simpleBlockItem(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), omniOn);
    }

    private void registerInterfaceBlock() {
        String id = "sakura_memorial_interface";
        ModelFile offModel = models().cubeAll(id, modLoc("block/" + id));
        ModelFile onModel = models().cubeAll(id + "_on", modLoc("block/" + id + "_on"));

        getVariantBuilder(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get()).forAllStates(state -> {
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.SakuraMemorialInterfaceBlock.ONLINE);
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .build();
        });
        simpleBlockItem(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), onModel);
    }

    private void registerSpireControllerBlock() {
        String id = "astral_convergence_spire_core";
        ModelFile offModel = models().orientable(id,
                modLoc("block/astral_convergence_spire_blank_unit"),
                modLoc("block/" + id),
                modLoc("block/astral_convergence_spire_blank_unit"));
        ModelFile onModel = models().orientable(id + "_on",
                modLoc("block/astral_convergence_spire_blank_unit_on"),
                modLoc("block/" + id + "_on"),
                modLoc("block/astral_convergence_spire_blank_unit_on"));

        getVariantBuilder(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()).forAllStatesExcept(state -> {
            Direction facing = state.getValue(com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock.FACING);
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        }, com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock.FORMED);

        simpleBlockItem(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get(), offModel);
    }

    private void registerTranslucentCube(Block block, String id) {
        ModelFile model = models().cubeAll(id, modLoc("block/" + id)).renderType("translucent");
        simpleBlockWithItem(block, model);
    }

    private void registerPantheonControllerBlock() {
        String id = "permafrost_pantheon_core";
        ModelFile offModel = models().orientable(id,
                modLoc("block/permafrost_pantheon_blank_unit"),
                modLoc("block/" + id),
                modLoc("block/permafrost_pantheon_blank_unit"));
        ModelFile onModel = models().orientable(id + "_on",
                modLoc("block/permafrost_pantheon_blank_unit_on"),
                modLoc("block/" + id + "_on"),
                modLoc("block/permafrost_pantheon_blank_unit_on"));

        getVariantBuilder(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()).forAllStatesExcept(state -> {
            Direction facing = state.getValue(com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock.FACING);
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        }, com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock.FORMED);

        simpleBlockItem(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get(), offModel);
    }

    private void registerPlanisphereControllerBlock() {
        String id = "somnium_planisphere_core";
        ModelFile offModel = models().orientable(id,
                modLoc("block/somnium_planisphere_blank_unit"),
                modLoc("block/" + id),
                modLoc("block/somnium_planisphere_blank_unit"));
        ModelFile onModel = models().orientable(id + "_on",
                modLoc("block/somnium_planisphere_blank_unit_on"),
                modLoc("block/" + id + "_on"),
                modLoc("block/somnium_planisphere_blank_unit_on"));

        getVariantBuilder(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()).forAllStatesExcept(state -> {
            Direction facing = state.getValue(com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock.FACING);
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        }, com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock.FORMED);

        simpleBlockItem(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get(), offModel);
    }

    private void registerWonderlandBarrierBlock() {
        String id = "sakura_wonderland_border_barrier";
        ModelFile barrierModel = models().getBuilder(id)
                .texture("particle", modLoc("item/" + id));
        simpleBlock(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get(), barrierModel);
        itemModels().withExistingParent(id, "item/generated")
                .texture("layer0", modLoc("item/" + id));
    }

    private void registerWonderlandCoreBlock() {
        String id = "sakura_wonderland_core";
        ResourceLocation blankOff = modLoc("block/sakura_wonderland_blank_unit");
        ResourceLocation blankOn = modLoc("block/sakura_wonderland_blank_unit_on");
        ResourceLocation coreOff = modLoc("block/" + id);
        ResourceLocation coreOn = modLoc("block/" + id + "_on");

        ModelFile offModel = models().cube(id, blankOff, coreOff, coreOff, blankOff, blankOff, blankOff)
                .texture("particle", coreOff);
        ModelFile onModel = models().cube(id + "_on", blankOn, coreOn, coreOn, blankOn, blankOn, blankOn)
                .texture("particle", coreOn);

        getVariantBuilder(ModBlocks.SAKURA_WONDERLAND_CORE.get()).forAllStatesExcept(state -> {
            Direction facing = state.getValue(com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock.FACING);
            boolean online = state.getValue(com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        }, com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock.FORMED);

        simpleBlockItem(ModBlocks.SAKURA_WONDERLAND_CORE.get(), offModel);
    }

    private void registerSpireOnlineCube(
            Block block,
            String id,
            net.minecraft.world.level.block.state.properties.BooleanProperty onlineProp
    ) {
        ModelFile offModel = models().cubeAll(id, modLoc("block/" + id));
        ModelFile onModel = models().cubeAll(id + "_on", modLoc("block/" + id + "_on"));
        getVariantBuilder(block).forAllStates(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(onlineProp) ? onModel : offModel)
                        .build()
        );
        simpleBlockItem(block, offModel);
    }

    private void registerEnergyCellBlock(SakuraEnergyCellTier tier) {
        Block block = tier.getBlock();
        String id = tier.getId();
        ModelFile[] onlineModels = new ModelFile[SakuraEnergyCellBlock.MAX_FULLNESS + 1];
        ModelFile[] offlineModels = new ModelFile[SakuraEnergyCellBlock.MAX_FULLNESS + 1];
        for (int f = 0; f <= SakuraEnergyCellBlock.MAX_FULLNESS; f++) {
            onlineModels[f] = models().cubeAll(id + "_" + f, modLoc("block/" + id + "_" + f));
            offlineModels[f] = models().cubeAll(id + "_" + f + "_off", modLoc("block/" + id + "_" + f + "_off"));
        }
        getVariantBuilder(block).forAllStates(state -> {
            int f = state.getValue(SakuraEnergyCellBlock.FULLNESS);
            boolean online = state.getValue(SakuraEnergyCellBlock.ONLINE);
            return ConfiguredModel.builder()
                    .modelFile(online ? onlineModels[f] : offlineModels[f])
                    .build();
        });
        simpleBlockItem(block, offlineModels[0]);
    }

    private void registerMachineBlock(SakuraMachineType machineType) {
        String id = machineType.getId();
        if (models().existingFileHelper.exists(modLoc("blockstates/" + id + ".json"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES)) {
            return;
        }
        if (!models().existingFileHelper.exists(modLoc("textures/block/" + id + "_front.png"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES)) {
            return;
        }
        ResourceLocation parentBase = modLoc("block/sakura_machine_base");
        ResourceLocation topOff = modLoc("block/" + id + "_top");
        ResourceLocation topOn = models().existingFileHelper.exists(
                modLoc("textures/block/" + id + "_top_on.png"),
                net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                ? modLoc("block/" + id + "_top_on")
                : topOff;
        ResourceLocation frontOff = modLoc("block/" + id + "_front");
        ResourceLocation frontOn = modLoc("block/" + id + "_front_on");

        ModelFile offModel = models().withExistingParent(id, parentBase)
                .texture("front", frontOff)
                .texture("top", topOff);
        ModelFile onModel = models().withExistingParent(id + "_on", parentBase)
                .texture("front", frontOn)
                .texture("top", topOn);

        getVariantBuilder(machineType.getBlock()).forAllStates(state -> {
            Direction facing = state.getValue(SakuraMachineBlock.FACING);
            boolean working = state.getValue(SakuraMachineBlock.WORKING);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(working ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        });

        simpleBlockItem(machineType.getBlock(), offModel);
    }

    private void registerCrystalCluster(Block block, String name) {
        ModelFile crossModel = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(AmethystClusterBlock.FACING);
            int rotX = switch (facing) {
                case UP -> 0;
                case DOWN -> 180;
                default -> 90;
            };
            int rotY = switch (facing) {
                case SOUTH -> 180;
                case WEST -> 270;
                case EAST -> 90;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(crossModel)
                    .rotationX(rotX)
                    .rotationY(rotY)
                    .build();
        }, AmethystClusterBlock.WATERLOGGED);

        itemModels().withExistingParent(name, "item/generated")
                .texture("layer0", modLoc("block/" + name));
    }
}
