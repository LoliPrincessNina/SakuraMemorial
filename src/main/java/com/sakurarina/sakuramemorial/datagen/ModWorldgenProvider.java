package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.sakurarina.sakuramemorial.worldgen.SakuraTemplateStructure;
import com.sakurarina.sakuramemorial.worldgen.processor.LostAstralShipProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.PolarObservatoryProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.SakuraMemorialHallProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.TreeOfMiraclesProcessor;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Generates datapack worldgen registries ({@code processor_list},
 * {@code structure}, {@code structure_set})
 * for all 4 Sakura Memorial worldgen structures.
 */
public final class ModWorldgenProvider extends DatapackBuiltinEntriesProvider {

        public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
                        .add(Registries.PROCESSOR_LIST, ModWorldgenProvider::bootstrapProcessors)
                        .add(Registries.STRUCTURE, ModWorldgenProvider::bootstrapStructures)
                        .add(Registries.STRUCTURE_SET, ModWorldgenProvider::bootstrapStructureSets)
                        .add(Registries.CONFIGURED_FEATURE, ModWorldgenProvider::bootstrapConfiguredFeatures)
                        .add(Registries.PLACED_FEATURE, ModWorldgenProvider::bootstrapPlacedFeatures)
                        .add(Registries.BIOME, ModWorldgenProvider::bootstrapBiomes)
                        .add(Registries.DIMENSION_TYPE, ModWorldgenProvider::bootstrapDimensionTypes)
                        .add(Registries.NOISE_SETTINGS, ModWorldgenProvider::bootstrapNoiseSettings)
                        .add(Registries.JUKEBOX_SONG, ModWorldgenProvider::bootstrapJukeboxSongs);

        public ModWorldgenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
                super(output, registries, BUILDER, Set.of(SakuraMemorial.MOD_ID));
        }

        private static void bootstrapProcessors(BootstrapContext<StructureProcessorList> context) {
                context.register(
                                ModWorldgen.SAKURA_MEMORIAL_HALL_PROCESSORS,
                                new StructureProcessorList(List.of(SakuraMemorialHallProcessor.INSTANCE)));
                context.register(
                                ModWorldgen.POLAR_OBSERVATORY_PROCESSORS,
                                new StructureProcessorList(List.of(PolarObservatoryProcessor.INSTANCE)));
                context.register(
                                ModWorldgen.LOST_ASTRAL_SHIP_PROCESSORS,
                                new StructureProcessorList(List.of(LostAstralShipProcessor.INSTANCE)));
                context.register(
                                ModWorldgen.TREE_OF_MIRACLES_PROCESSORS,
                                new StructureProcessorList(List.of(TreeOfMiraclesProcessor.INSTANCE)));
                context.register(
                                ModWorldgen.WHITE_RABBIT_HOUSE_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.WHITE_RABBIT_HOUSE_CHEST))));
                context.register(
                                ModWorldgen.MAD_TEA_PARTY_PAVILION_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.MAD_TEA_PARTY_CHEST))));
                context.register(
                                ModWorldgen.CATERPILLAR_MUSHROOM_SANCTUARY_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.CATERPILLAR_SANCTUARY_CHEST))));
                context.register(
                                ModWorldgen.QUEEN_CROQUET_PALACE_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.QUEEN_CROQUET_PALACE_CHEST))));
                context.register(
                                ModWorldgen.JABBERWOCK_TUMTUM_LAIR_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.JABBERWOCK_TUMTUM_LAIR_CHEST))));
                context.register(
                                ModWorldgen.LOOKING_GLASS_CHESS_BOARD_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.LOOKING_GLASS_CHESS_BOARD_CHEST))));
                context.register(
                                ModWorldgen.HUMPTY_HIGH_WALL_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.HUMPTY_HIGH_WALL_CHEST))));
                context.register(
                                ModWorldgen.POOL_OF_TEARS_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.POOL_OF_TEARS_CHEST))));
                context.register(
                                ModWorldgen.LOBSTER_QUADRILLE_COVE_PROCESSORS,
                                new StructureProcessorList(List.of(
                                                new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                                                                com.sakurarina.sakuramemorial.worldgen.ModLootTables.LOBSTER_QUADRILLE_COVE_CHEST))));
        }

        private static void bootstrapStructures(BootstrapContext<Structure> context) {
                HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
                HolderGetter<StructureProcessorList> processors = context.lookup(Registries.PROCESSOR_LIST);

                // 1. Sakura Memorial Hall (43 x 31 x 43, Y=0..2 subterranean plinth ->
                // groundLevelDelta = 3)
                context.register(
                                ModWorldgen.SAKURA_MEMORIAL_HALL,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_SAKURA_MEMORIAL_HALL),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("sakura_memorial_hall"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(ModWorldgen.SAKURA_MEMORIAL_HALL_PROCESSORS)));

                // 2. Polar Observatory (37 x 28 x 37, Y=0..2 subterranean plinth ->
                // groundLevelDelta = 3)
                context.register(
                                ModWorldgen.POLAR_OBSERVATORY,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_POLAR_OBSERVATORY),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("polar_observatory"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(ModWorldgen.POLAR_OBSERVATORY_PROCESSORS)));

                // 3. Lost Astral Ship (41 x 17 x 19, Y=0..2 keel & under-hull ->
                // groundLevelDelta = 3)
                context.register(
                                ModWorldgen.LOST_ASTRAL_SHIP,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_LOST_ASTRAL_SHIP),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.NONE),
                                                ModWorldgen.id("lost_astral_ship"),
                                                SakuraTemplateStructure.PlacementMode.NETHER_SHELF,
                                                3,
                                                processors.getOrThrow(ModWorldgen.LOST_ASTRAL_SHIP_PROCESSORS)));

                // 4. Tree of Miracles (85 x 75 x 85 umbrella World Tree via vertical 2-part
                // trunk + 8-direction canopy wings!)
                context.register(
                                ModWorldgen.TREE_OF_MIRACLES,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_TREE_OF_MIRACLES),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("tree_of_miracles_lower"),
                                                Optional.of(ModWorldgen.id("tree_of_miracles_upper")),
                                                38,
                                                List.of(
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_n"), 8, 46,
                                                                                -20),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_s"), 8, 46,
                                                                                39),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_w"), -20,
                                                                                46, 8),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_e"), 39,
                                                                                49, 8),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_nw"), -15,
                                                                                46, -15),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_ne"), 33,
                                                                                46, -15),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_sw"), -15,
                                                                                46, 33),
                                                                new SakuraTemplateStructure.AttachedPiece(ModWorldgen
                                                                                .id("tree_of_miracles_canopy_se"), 33,
                                                                                46, 33)),
                                                SakuraTemplateStructure.PlacementMode.END_ISLAND,
                                                3,
                                                processors.getOrThrow(ModWorldgen.TREE_OF_MIRACLES_PROCESSORS)));

                // 5. White Rabbit's House (21 x 16 x 21)
                context.register(
                                ModWorldgen.WHITE_RABBIT_HOUSE,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_WHITE_RABBIT_HOUSE),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("white_rabbit_house"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                2,
                                                processors.getOrThrow(ModWorldgen.WHITE_RABBIT_HOUSE_PROCESSORS)));

                // 6. Mad Hatter's Tea-Party Pavilion (27 x 14 x 19)
                context.register(
                                ModWorldgen.MAD_TEA_PARTY_PAVILION,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(
                                                                                ModWorldgen.HAS_MAD_TEA_PARTY_PAVILION),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("mad_tea_party_pavilion"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                2,
                                                processors.getOrThrow(ModWorldgen.MAD_TEA_PARTY_PAVILION_PROCESSORS)));

                // 7. Caterpillar's Blue Mushroom Sanctuary (23 x 22 x 23)
                context.register(
                                ModWorldgen.CATERPILLAR_MUSHROOM_SANCTUARY,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(
                                                                                ModWorldgen.HAS_CATERPILLAR_MUSHROOM_SANCTUARY),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("caterpillar_mushroom_sanctuary"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                2,
                                                processors.getOrThrow(
                                                                ModWorldgen.CATERPILLAR_MUSHROOM_SANCTUARY_PROCESSORS)));

                // 8. Queen of Hearts' Grand Royal Citadel (137 x 96 x 161)
                context.register(
                                ModWorldgen.QUEEN_CROQUET_PALACE,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_QUEEN_CROQUET_PALACE),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("queen_croquet_palace"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(ModWorldgen.QUEEN_CROQUET_PALACE_PROCESSORS)));

                // 9. Jabberwock's Tumtum Lair (31 x 28 x 35)
                context.register(
                                ModWorldgen.JABBERWOCK_TUMTUM_LAIR,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(
                                                                                ModWorldgen.HAS_JABBERWOCK_TUMTUM_LAIR),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("jabberwock_tumtum_lair"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(ModWorldgen.JABBERWOCK_TUMTUM_LAIR_PROCESSORS)));

                // 10. Looking-Glass Promotion Chessboard (29 x 14 x 35)
                context.register(
                                ModWorldgen.LOOKING_GLASS_CHESS_BOARD,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(
                                                                                ModWorldgen.HAS_LOOKING_GLASS_CHESS_BOARD),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("looking_glass_chess_board"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(
                                                                ModWorldgen.LOOKING_GLASS_CHESS_BOARD_PROCESSORS)));

                // 11. Humpty Dumpty's High Wall (19 x 14 x 15)
                context.register(
                                ModWorldgen.HUMPTY_HIGH_WALL,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_HUMPTY_HIGH_WALL),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("humpty_high_wall"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                3,
                                                processors.getOrThrow(ModWorldgen.HUMPTY_HIGH_WALL_PROCESSORS)));

                // 12. Pool of Tears (29 x 12 x 29)
                context.register(
                                ModWorldgen.POOL_OF_TEARS,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(ModWorldgen.HAS_POOL_OF_TEARS),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("pool_of_tears"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                5,
                                                processors.getOrThrow(ModWorldgen.POOL_OF_TEARS_PROCESSORS)));

                // 13. Lobster Quadrille Cove (31 x 15 x 31)
                context.register(
                                ModWorldgen.LOBSTER_QUADRILLE_COVE,
                                new SakuraTemplateStructure(
                                                new Structure.StructureSettings(
                                                                biomes.getOrThrow(
                                                                                ModWorldgen.HAS_LOBSTER_QUADRILLE_COVE),
                                                                Map.of(),
                                                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                TerrainAdjustment.BEARD_THIN),
                                                ModWorldgen.id("lobster_quadrille_cove"),
                                                SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE,
                                                4,
                                                processors.getOrThrow(ModWorldgen.LOBSTER_QUADRILLE_COVE_PROCESSORS)));
        }

        private static void bootstrapStructureSets(BootstrapContext<StructureSet> context) {
                HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

                context.register(
                                ModWorldgen.SAKURA_MEMORIAL_HALL_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.SAKURA_MEMORIAL_HALL),
                                                new RandomSpreadStructurePlacement(24, 10, RandomSpreadType.LINEAR,
                                                                20260401)));

                context.register(
                                ModWorldgen.POLAR_OBSERVATORY_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.POLAR_OBSERVATORY),
                                                new RandomSpreadStructurePlacement(28, 10, RandomSpreadType.LINEAR,
                                                                20260402)));

                context.register(
                                ModWorldgen.LOST_ASTRAL_SHIP_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.LOST_ASTRAL_SHIP),
                                                new RandomSpreadStructurePlacement(26, 10, RandomSpreadType.LINEAR,
                                                                20260403)));

                context.register(
                                ModWorldgen.TREE_OF_MIRACLES_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.TREE_OF_MIRACLES),
                                                new RandomSpreadStructurePlacement(34, 16, RandomSpreadType.TRIANGULAR,
                                                                20260404)));

                context.register(
                                ModWorldgen.WHITE_RABBIT_HOUSE_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.WHITE_RABBIT_HOUSE),
                                                new RandomSpreadStructurePlacement(14, 6, RandomSpreadType.LINEAR,
                                                                20260501)));

                context.register(
                                ModWorldgen.MAD_TEA_PARTY_PAVILION_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.MAD_TEA_PARTY_PAVILION),
                                                new RandomSpreadStructurePlacement(14, 6, RandomSpreadType.LINEAR,
                                                                20260502)));

                context.register(
                                ModWorldgen.CATERPILLAR_MUSHROOM_SANCTUARY_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.CATERPILLAR_MUSHROOM_SANCTUARY),
                                                new RandomSpreadStructurePlacement(15, 6, RandomSpreadType.LINEAR,
                                                                20260503)));

                context.register(
                                ModWorldgen.QUEEN_CROQUET_PALACE_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.QUEEN_CROQUET_PALACE),
                                                new RandomSpreadStructurePlacement(36, 16, RandomSpreadType.TRIANGULAR,
                                                                20260504)));

                context.register(
                                ModWorldgen.JABBERWOCK_TUMTUM_LAIR_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.JABBERWOCK_TUMTUM_LAIR),
                                                new RandomSpreadStructurePlacement(20, 8, RandomSpreadType.LINEAR,
                                                                20260505)));

                context.register(
                                ModWorldgen.LOOKING_GLASS_CHESS_BOARD_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.LOOKING_GLASS_CHESS_BOARD),
                                                new RandomSpreadStructurePlacement(18, 7, RandomSpreadType.LINEAR,
                                                                20260506)));

                context.register(
                                ModWorldgen.HUMPTY_HIGH_WALL_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.HUMPTY_HIGH_WALL),
                                                new RandomSpreadStructurePlacement(18, 7, RandomSpreadType.LINEAR,
                                                                20260507)));

                context.register(
                                ModWorldgen.POOL_OF_TEARS_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.POOL_OF_TEARS),
                                                new RandomSpreadStructurePlacement(19, 8, RandomSpreadType.LINEAR,
                                                                20260508)));

                context.register(
                                ModWorldgen.LOBSTER_QUADRILLE_COVE_SET,
                                new StructureSet(
                                                structures.getOrThrow(ModWorldgen.LOBSTER_QUADRILLE_COVE),
                                                new RandomSpreadStructurePlacement(20, 8, RandomSpreadType.LINEAR,
                                                                20260509)));
        }

        // ==================== Alice in Wonderland Worldgen ====================

        private static void bootstrapConfiguredFeatures(
                        BootstrapContext<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> context) {
                var logState = com.sakurarina.sakuramemorial.block.ModBlocks.TUMTUM_LOG.get().defaultBlockState();
                var teaLogState = com.sakurarina.sakuramemorial.block.ModBlocks.TEA_BLOSSOM_LOG.get().defaultBlockState();
                var tumtumLeaves = com.sakurarina.sakuramemorial.block.ModBlocks.TUMTUM_LEAVES.get()
                                .defaultBlockState();
                var teaLeaves = com.sakurarina.sakuramemorial.block.ModBlocks.TEA_BLOSSOM_LEAVES.get()
                                .defaultBlockState();
                var soilState = com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();

                // 1. Tumtum Tree (forking fairytale plum-violet canopy)
                context.register(
                                ModWorldgen.TUMTUM_TREE,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.TREE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration.TreeConfigurationBuilder(
                                                                net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(logState),
                                                                new net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer(
                                                                                6, 2, 2),
                                                                net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(tumtumLeaves),
                                                                new net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer(
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(2),
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(0),
                                                                                3),
                                                                new net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize(
                                                                                1, 0, 2))
                                                                .dirt(net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(soilState))
                                                                .ignoreVines()
                                                                .build()));

                // 2. Tea-Blossom Tree (branching golden-pink cherry canopy with zero decaying
                // leaves)
                context.register(
                                ModWorldgen.TEA_BLOSSOM_TREE,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.TREE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration.TreeConfigurationBuilder(
                                                                net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(teaLogState),
                                                                new net.minecraft.world.level.levelgen.feature.trunkplacers.CherryTrunkPlacer(
                                                                                6, 2, 1,
                                                                                net.minecraft.util.valueproviders.UniformInt
                                                                                                .of(2, 3),
                                                                                net.minecraft.util.valueproviders.UniformInt
                                                                                                .of(2, 3),
                                                                                net.minecraft.util.valueproviders.UniformInt
                                                                                                .of(-3, -2),
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(1)),
                                                                net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(teaLeaves),
                                                                new net.minecraft.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer(
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(3),
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(0),
                                                                                net.minecraft.util.valueproviders.ConstantInt
                                                                                                .of(4),
                                                                                0.30F, 1.0F, 0.14F, 0.0F),
                                                                new net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize(
                                                                                1, 0, 2))
                                                                .dirt(net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
                                                                                .simple(soilState))
                                                                .ignoreVines()
                                                                .build()));

                // 3. Caterpillar Luminous Giant Mushrooms (Blue & Pink)
                context.register(
                                ModWorldgen.WONDERLAND_BLUE_GIANT_MUSHROOM,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_GIANT_MUSHROOM_FEATURE.get(),
                                                new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGiantMushroomFeature.Config(
                                                                false)));
                context.register(
                                ModWorldgen.WONDERLAND_PINK_GIANT_MUSHROOM,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_GIANT_MUSHROOM_FEATURE.get(),
                                                new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGiantMushroomFeature.Config(
                                                                true)));

                // 4. Looking-Glass, Sakura, Glacial & Astral Ores (replacing wonderland_stone)
                var wonderlandStoneTarget = new net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest(
                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_STONE.get());
                context.register(
                                ModWorldgen.LOOKING_GLASS_ORE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.ORE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration(
                                                                List.of(net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration
                                                                                .target(
                                                                                                wonderlandStoneTarget,
                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.LOOKING_GLASS_ORE
                                                                                                                .get()
                                                                                                                .defaultBlockState())),
                                                                7)));
                context.register(
                                ModWorldgen.SAKURA_ORE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.ORE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration(
                                                                List.of(net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration
                                                                                .target(
                                                                                                wonderlandStoneTarget,
                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.SAKURA_ORE
                                                                                                                .get()
                                                                                                                .defaultBlockState())),
                                                                8)));
                context.register(
                                ModWorldgen.GLACIAL_ORE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.ORE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration(
                                                                List.of(net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration
                                                                                .target(
                                                                                                wonderlandStoneTarget,
                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.GLACIAL_ORE
                                                                                                                .get()
                                                                                                                .defaultBlockState())),
                                                                7)));
                context.register(
                                ModWorldgen.ASTRAL_ORE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.ORE,
                                                new net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration(
                                                                List.of(net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration
                                                                                .target(
                                                                                                wonderlandStoneTarget,
                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.ASTRAL_ORE
                                                                                                                .get()
                                                                                                                .defaultBlockState())),
                                                                5,
                                                                0.25F)));
                context.register(
                                ModWorldgen.GLACIAL_PRISM_SPIRE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_GLACIAL_PRISM_SPIRE_FEATURE.get(),
                                                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE));
                context.register(
                                ModWorldgen.LIQUID_MEMORY_SPRING_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_LIQUID_MEMORY_SPRING_FEATURE.get(),
                                                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE));

                // 5. Wonderland Rose Patch (white / painted / red roses)
                var roseStates = new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                                net.minecraft.util.random.SimpleWeightedRandomList.<net.minecraft.world.level.block.state.BlockState>builder()
                                                .add(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_WHITE_ROSE
                                                                .get().defaultBlockState(), 2)
                                                .add(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PAINTED_ROSE
                                                                .get().defaultBlockState(), 2)
                                                .add(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_RED_ROSE
                                                                .get().defaultBlockState(), 3)
                                                .build());
                context.register(
                                ModWorldgen.WONDERLAND_ROSES_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.FLOWER,
                                                new net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration(
                                                                42, 6, 3,
                                                                net.minecraft.data.worldgen.placement.PlacementUtils
                                                                                .onlyWhenEmpty(
                                                                                                net.minecraft.world.level.levelgen.feature.Feature.SIMPLE_BLOCK,
                                                                                                new net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration(
                                                                                                                roseStates)))));

                // 6. Small Glowing Mushrooms Patch
                var mushStates = new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                                net.minecraft.util.random.SimpleWeightedRandomList.<net.minecraft.world.level.block.state.BlockState>builder()
                                                .add(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_BLUE_MUSHROOM
                                                                .get().defaultBlockState(), 3)
                                                .add(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PINK_MUSHROOM
                                                                .get().defaultBlockState(), 2)
                                                .build());
                context.register(
                                ModWorldgen.WONDERLAND_SMALL_MUSHROOMS_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                net.minecraft.world.level.levelgen.feature.Feature.RANDOM_PATCH,
                                                new net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration(
                                                                28, 6, 3,
                                                                net.minecraft.data.worldgen.placement.PlacementUtils
                                                                                .onlyWhenEmpty(
                                                                                                net.minecraft.world.level.levelgen.feature.Feature.SIMPLE_BLOCK,
                                                                                                new net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration(
                                                                                                                mushStates)))));

                // 7. Rose Parterre & Card-Suit Obelisk
                context.register(
                                ModWorldgen.ROSE_PARTERRE_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_ROSE_PARTERRE_FEATURE.get(),
                                                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE));
                context.register(
                                ModWorldgen.CARD_OBELISK_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_CARD_OBELISK_FEATURE.get(),
                                                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE));
                context.register(
                                ModWorldgen.CHESSBOARD_PAINT_CF,
                                new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(
                                                ModWorldgen.WONDERLAND_CHESSBOARD_PAINT_FEATURE.get(),
                                                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE));
        }

        private static void bootstrapPlacedFeatures(
                        BootstrapContext<net.minecraft.world.level.levelgen.placement.PlacedFeature> context) {
                var cf = context.lookup(Registries.CONFIGURED_FEATURE);

                var treeSurface = List.of(
                                net.minecraft.world.level.levelgen.placement.InSquarePlacement.spread(),
                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                net.minecraft.world.level.levelgen.placement.BiomeFilter.biome());

                context.register(ModWorldgen.TUMTUM_TREE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.TUMTUM_TREE),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(2),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter
                                                                                .forPredicate(
                                                                                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
                                                                                                                .matchesBlocks(
                                                                                                                                net.minecraft.core.Direction.DOWN
                                                                                                                                                .getNormal(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_GRASS_BLOCK
                                                                                                                                                .get(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SOIL
                                                                                                                                                .get())),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.TEA_BLOSSOM_TREE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.TEA_BLOSSOM_TREE),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(2),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter
                                                                                .forPredicate(
                                                                                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
                                                                                                                .matchesBlocks(
                                                                                                                                net.minecraft.core.Direction.DOWN
                                                                                                                                                .getNormal(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_GRASS_BLOCK
                                                                                                                                                .get(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SOIL
                                                                                                                                                .get())),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.TEA_BLOSSOM_GROVE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.TEA_BLOSSOM_TREE),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(4),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter
                                                                                .forPredicate(
                                                                                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
                                                                                                                .matchesBlocks(
                                                                                                                                net.minecraft.core.Direction.DOWN
                                                                                                                                                .getNormal(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_GRASS_BLOCK
                                                                                                                                                .get(),
                                                                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SOIL
                                                                                                                                                .get())),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.WONDERLAND_BLUE_GIANT_MUSHROOM_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.WONDERLAND_BLUE_GIANT_MUSHROOM),
                                                prependCount(2, treeSurface)));

                context.register(ModWorldgen.WONDERLAND_PINK_GIANT_MUSHROOM_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.WONDERLAND_PINK_GIANT_MUSHROOM),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(2),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.LOOKING_GLASS_ORE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.LOOKING_GLASS_ORE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(10),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.world.level.levelgen.placement.HeightRangePlacement
                                                                                .uniform(
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(-32),
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(64)),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.SAKURA_ORE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.SAKURA_ORE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(10),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.world.level.levelgen.placement.HeightRangePlacement
                                                                                .triangle(
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(-24),
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(68)),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.GLACIAL_ORE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.GLACIAL_ORE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(8),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.world.level.levelgen.placement.HeightRangePlacement
                                                                                .triangle(
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(-48),
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(48)),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.ASTRAL_ORE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.ASTRAL_ORE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(6),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.world.level.levelgen.placement.HeightRangePlacement
                                                                                .triangle(
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(-64),
                                                                                                net.minecraft.world.level.levelgen.VerticalAnchor
                                                                                                                .absolute(20)),
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.GLACIAL_PRISM_SPIRE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.GLACIAL_PRISM_SPIRE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(24),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.LIQUID_MEMORY_SPRING_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.LIQUID_MEMORY_SPRING_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(26),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.WONDERLAND_ROSES_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.WONDERLAND_ROSES_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(2),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.WONDERLAND_SMALL_MUSHROOMS_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.WONDERLAND_SMALL_MUSHROOMS_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.CountPlacement
                                                                                .of(2),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.ROSE_PARTERRE_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.ROSE_PARTERRE_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(10),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.CARD_OBELISK_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.CARD_OBELISK_CF),
                                                List.of(
                                                                net.minecraft.world.level.levelgen.placement.RarityFilter
                                                                                .onAverageOnceEvery(5),
                                                                net.minecraft.world.level.levelgen.placement.InSquarePlacement
                                                                                .spread(),
                                                                net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                                                                net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                                .biome())));

                context.register(ModWorldgen.CHESSBOARD_PAINT_PLACED,
                                new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                                                cf.getOrThrow(ModWorldgen.CHESSBOARD_PAINT_CF),
                                                List.of(net.minecraft.world.level.levelgen.placement.BiomeFilter
                                                                .biome())));
        }

        private static List<net.minecraft.world.level.levelgen.placement.PlacementModifier> prependCount(
                        int count, List<net.minecraft.world.level.levelgen.placement.PlacementModifier> base) {
                java.util.ArrayList<net.minecraft.world.level.levelgen.placement.PlacementModifier> out = new java.util.ArrayList<>();
                out.add(net.minecraft.world.level.levelgen.placement.CountPlacement.of(count));
                out.addAll(base);
                return out;
        }

        private static void bootstrapBiomes(BootstrapContext<Biome> context) {
                var placed = context.lookup(Registries.PLACED_FEATURE);
                var carvers = context.lookup(Registries.CONFIGURED_CARVER);

                // 1. White Rabbit Meadow
                context.register(ModWorldgen.WONDERLAND_RABBIT_MEADOW,
                                buildWonderlandBiome(placed, carvers,
                                                0.75F, 0.55F,
                                                0xF8B8E6, 0xFFB8E2, 0x7FE3FF, 0x2F9CE8,
                                                0x6FE6A4, 0x7FF0B0,
                                                new net.minecraft.world.level.biome.AmbientParticleSettings(
                                                                net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES,
                                                                0.002F),
                                                gen -> {
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_PRISM_SPIRE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LIQUID_MEMORY_SPRING_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LOOKING_GLASS_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.SAKURA_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ASTRAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.TEA_BLOSSOM_TREE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_ROSES_PLACED));
                                                },
                                                spawns -> {
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_RABBIT
                                                                                                        .get(),
                                                                                        6, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.MARCH_HARE
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.DODO
                                                                                                        .get(),
                                                                                        5, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.TWEEDLE_TWIN
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.MOCK_TURTLE
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.GRYPHON
                                                                                                        .get(),
                                                                                        3, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.RABBIT,
                                                                                        8, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.SHEEP,
                                                                                        8, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.HORSE,
                                                                                        5, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.CHICKEN,
                                                                                        6, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.PIG,
                                                                                        5, 2, 3));
                                                }));

                // 2. Tulgey Mushroom Wood
                context.register(ModWorldgen.TULGEY_MUSHROOM_WOOD,
                                buildWonderlandBiome(placed, carvers,
                                                0.45F, 0.85F,
                                                0xC8A8FF, 0xA888FF, 0x5CE8F5, 0x2B72D6,
                                                0x4EC4A8, 0x7E8FF5,
                                                new net.minecraft.world.level.biome.AmbientParticleSettings(
                                                                net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR,
                                                                0.008F),
                                                gen -> {
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_PRISM_SPIRE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LIQUID_MEMORY_SPRING_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LOOKING_GLASS_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.SAKURA_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ASTRAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_BLUE_GIANT_MUSHROOM_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_PINK_GIANT_MUSHROOM_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.TUMTUM_TREE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_SMALL_MUSHROOMS_PLACED));
                                                },
                                                spawns -> {
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CHESHIRE_CAT
                                                                                                        .get(),
                                                                                        6, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.BLUE_CATERPILLAR
                                                                                                        .get(),
                                                                                        5, 1, 1));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.MOOSHROOM,
                                                                                        6, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.FROG,
                                                                                        7, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.FOX,
                                                                                        6, 1, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.RABBIT,
                                                                                        6, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.SNIFFER,
                                                                                        2, 1, 2));
                                                }));

                // 3. Mad Tea-Party Grove
                context.register(ModWorldgen.MAD_TEA_PARTY_GROVE,
                                buildWonderlandBiome(placed, carvers,
                                                0.85F, 0.45F,
                                                0xFFD4E8, 0xFFC2DC, 0x9EF0E8, 0x45A8E0,
                                                0x8CE89A, 0xFF9ED4,
                                                new net.minecraft.world.level.biome.AmbientParticleSettings(
                                                                net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES,
                                                                0.006F),
                                                gen -> {
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LIQUID_MEMORY_SPRING_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LOOKING_GLASS_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.SAKURA_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ASTRAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.TEA_BLOSSOM_GROVE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_ROSES_PLACED));
                                                },
                                                spawns -> {
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.MARCH_HARE
                                                                                                        .get(),
                                                                                        7, 1, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.MAD_HATTER
                                                                                                        .get(),
                                                                                        3, 1, 1));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_RABBIT
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.DORMOUSE
                                                                                                        .get(),
                                                                                        6, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.TWEEDLE_TWIN
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.MOCK_TURTLE
                                                                                                        .get(),
                                                                                        4, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.GRYPHON
                                                                                                        .get(),
                                                                                        3, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.RABBIT,
                                                                                        8, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.FOX,
                                                                                        6, 1, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.CAT,
                                                                                        5, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.SHEEP,
                                                                                        6, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.CHICKEN,
                                                                                        6, 2, 4));
                                                }));

                // 4. Queen's Rose Labyrinth
                context.register(ModWorldgen.QUEEN_ROSE_LABYRINTH,
                                buildWonderlandBiome(placed, carvers,
                                                0.80F, 0.70F,
                                                0xFFAED0, 0xFF94BE, 0x86D8F5, 0x357CD9,
                                                0x58D68D, 0x52BE80,
                                                new net.minecraft.world.level.biome.AmbientParticleSettings(
                                                                net.minecraft.core.particles.ParticleTypes.END_ROD,
                                                                0.002F),
                                                gen -> {
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LIQUID_MEMORY_SPRING_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LOOKING_GLASS_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.SAKURA_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ASTRAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ROSE_PARTERRE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.WONDERLAND_ROSES_PLACED));
                                                },
                                                spawns -> {
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CARD_SOLDIER
                                                                                                        .get(),
                                                                                        10, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_RABBIT
                                                                                                        .get(),
                                                                                        3, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CROQUET_HEDGEHOG
                                                                                                        .get(),
                                                                                        6, 1, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.RABBIT,
                                                                                        8, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.CAT,
                                                                                        6, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.SHEEP,
                                                                                        6, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.HORSE,
                                                                                        4, 1, 2));
                                                }));

                // 5. Looking-Glass Chessboard Fields
                context.register(ModWorldgen.CHESSBOARD_FIELDS,
                                buildWonderlandBiome(placed, carvers,
                                                0.50F, 0.25F,
                                                0xE8D8FF, 0xD8B8FF, 0xB8E8FF, 0x6AA8F0,
                                                0xD4B8FF, 0xC8D4FF,
                                                new net.minecraft.world.level.biome.AmbientParticleSettings(
                                                                net.minecraft.core.particles.ParticleTypes.END_ROD,
                                                                0.003F),
                                                gen -> {
                                                        gen.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.CHESSBOARD_PAINT_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_PRISM_SPIRE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.LOOKING_GLASS_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.SAKURA_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.GLACIAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.ASTRAL_ORE_PLACED));
                                                        gen.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES,
                                                                        placed.getOrThrow(
                                                                                        ModWorldgen.CARD_OBELISK_PLACED));
                                                },
                                                spawns -> {
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CARD_SOLDIER
                                                                                                        .get(),
                                                                                        10, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CHESHIRE_CAT
                                                                                                        .get(),
                                                                                        3, 1, 1));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.CHESS_PIECE
                                                                                                        .get(),
                                                                                        5, 1, 2));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_QUEEN
                                                                                                        .get(),
                                                                                        2, 1, 1));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        com.sakurarina.sakuramemorial.entity.ModEntities.RED_QUEEN
                                                                                                        .get(),
                                                                                        2, 1, 1));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.HORSE,
                                                                                        7, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.SHEEP,
                                                                                        7, 2, 4));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.RABBIT,
                                                                                        6, 2, 3));
                                                        spawns.addSpawn(net.minecraft.world.entity.MobCategory.CREATURE,
                                                                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                                                                        net.minecraft.world.entity.EntityType.COW,
                                                                                        5, 2, 3));
                                                }));
        }

        private static Biome buildWonderlandBiome(
                        HolderGetter<net.minecraft.world.level.levelgen.placement.PlacedFeature> placed,
                        HolderGetter<net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver<?>> carvers,
                        float temperature,
                        float downfall,
                        int fogColor,
                        int skyColor,
                        int waterColor,
                        int waterFogColor,
                        int grassColor,
                        int foliageColor,
                        net.minecraft.world.level.biome.AmbientParticleSettings particle,
                        java.util.function.Consumer<net.minecraft.world.level.biome.BiomeGenerationSettings.Builder> features,
                        java.util.function.Consumer<net.minecraft.world.level.biome.MobSpawnSettings.Builder> spawns) {
                var gen = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(placed, carvers);
                features.accept(gen);
                var mobSpawns = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
                spawns.accept(mobSpawns);
                var effects = new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
                                .fogColor(fogColor)
                                .skyColor(skyColor)
                                .waterColor(waterColor)
                                .waterFogColor(waterFogColor)
                                .grassColorOverride(grassColor)
                                .foliageColorOverride(foliageColor)
                                .ambientParticle(particle)
                                .backgroundMusic(new net.minecraft.sounds.Music(
                                                com.sakurarina.sakuramemorial.sound.ModSounds.WONDERLAND_BGM,
                                                6000, 14000, false))
                                .build();
                return new Biome.BiomeBuilder()
                                .hasPrecipitation(false)
                                .temperature(temperature)
                                .downfall(downfall)
                                .specialEffects(effects)
                                .mobSpawnSettings(mobSpawns.build())
                                .generationSettings(gen.build())
                                .build();
        }

        private static void bootstrapDimensionTypes(
                        BootstrapContext<net.minecraft.world.level.dimension.DimensionType> context) {
                context.register(
                                ModWorldgen.ALICE_IN_WONDERLAND_TYPE,
                                new net.minecraft.world.level.dimension.DimensionType(
                                                java.util.OptionalLong.of(11500L), // Eternal golden-rose 6-o'clock
                                                                                   // tea-party twilight
                                                true, // hasSkyLight
                                                false, // hasCeiling
                                                false, // ultraWarm
                                                true, // natural
                                                1.0, // coordinateScale
                                                true, // bedWorks (never explode!)
                                                true, // respawnAnchorWorks
                                                -64, // minY
                                                384, // height
                                                384, // logicalHeight
                                                net.minecraft.tags.BlockTags.INFINIBURN_OVERWORLD,
                                                ModWorldgen.id("alice_in_wonderland"),
                                                0.12F, // gentle ambient light
                                                new net.minecraft.world.level.dimension.DimensionType.MonsterSettings(
                                                                false, false,
                                                                net.minecraft.util.valueproviders.UniformInt.of(0, 7),
                                                                0)));
        }

        private static void bootstrapNoiseSettings(
                        BootstrapContext<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> context) {
                var noises = context.lookup(Registries.NOISE);

                var yGrad = net.minecraft.world.level.levelgen.DensityFunctions.yClampedGradient(56, 112, 1.0, -1.0);
                var hills = net.minecraft.world.level.levelgen.DensityFunctions.add(
                                net.minecraft.world.level.levelgen.DensityFunctions.mul(
                                                net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                                                noises.getOrThrow(
                                                                                net.minecraft.world.level.levelgen.Noises.CONTINENTALNESS),
                                                                0.25, 0.0),
                                                net.minecraft.world.level.levelgen.DensityFunctions.constant(0.55)),
                                net.minecraft.world.level.levelgen.DensityFunctions.mul(
                                                net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                                                noises.getOrThrow(
                                                                                net.minecraft.world.level.levelgen.Noises.EROSION),
                                                                0.5, 0.0),
                                                net.minecraft.world.level.levelgen.DensityFunctions.constant(0.28)));
                var detail = net.minecraft.world.level.levelgen.DensityFunctions.mul(
                                net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.RIDGE),
                                                0.85, 0.35),
                                net.minecraft.world.level.levelgen.DensityFunctions.constant(0.16));
                var initialDensity = net.minecraft.world.level.levelgen.DensityFunctions.add(yGrad, hills);
                var finalDensity = net.minecraft.world.level.levelgen.DensityFunctions.add(initialDensity, detail);

                var tempNoise = net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.TEMPERATURE), 0.25, 0.0);
                var humidNoise = net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.VEGETATION), 0.25, 0.0);
                var contNoise = net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.CONTINENTALNESS), 0.25,
                                0.0);
                var erosNoise = net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.EROSION), 0.25, 0.0);
                var ridgeNoise = net.minecraft.world.level.levelgen.DensityFunctions.noise(
                                noises.getOrThrow(net.minecraft.world.level.levelgen.Noises.RIDGE), 0.25, 0.0);

                var router = new net.minecraft.world.level.levelgen.NoiseRouter(
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                tempNoise,
                                humidNoise,
                                contNoise,
                                erosNoise,
                                yGrad,
                                ridgeNoise,
                                initialDensity,
                                finalDensity,
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                net.minecraft.world.level.levelgen.DensityFunctions.zero(),
                                net.minecraft.world.level.levelgen.DensityFunctions.zero());

                var bedrockRule = net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                net.minecraft.world.level.levelgen.SurfaceRules.verticalGradient(
                                                "bedrock_floor",
                                                net.minecraft.world.level.levelgen.VerticalAnchor.bottom(),
                                                net.minecraft.world.level.levelgen.VerticalAnchor.aboveBottom(5)),
                                net.minecraft.world.level.levelgen.SurfaceRules.state(
                                                net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState()));

                var chessboardTop = net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                net.minecraft.world.level.levelgen.SurfaceRules.isBiome(ModWorldgen.CHESSBOARD_FIELDS),
                                net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                                net.minecraft.world.level.levelgen.SurfaceRules.ON_FLOOR,
                                                net.minecraft.world.level.levelgen.SurfaceRules.state(
                                                                com.sakurarina.sakuramemorial.block.ModBlocks.IVORY_CHESS_TILE
                                                                                .get().defaultBlockState())));

                var grassAndSoil = net.minecraft.world.level.levelgen.SurfaceRules.sequence(
                                net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                                net.minecraft.world.level.levelgen.SurfaceRules.ON_FLOOR,
                                                net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                                                net.minecraft.world.level.levelgen.SurfaceRules
                                                                                .waterBlockCheck(-1, 0),
                                                                net.minecraft.world.level.levelgen.SurfaceRules.state(
                                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_GRASS_BLOCK
                                                                                                .get()
                                                                                                .defaultBlockState()))),
                                net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                                net.minecraft.world.level.levelgen.SurfaceRules.UNDER_FLOOR,
                                                net.minecraft.world.level.levelgen.SurfaceRules.state(
                                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SOIL
                                                                                .get().defaultBlockState())));

                var surfaceRules = net.minecraft.world.level.levelgen.SurfaceRules.sequence(
                                bedrockRule,
                                net.minecraft.world.level.levelgen.SurfaceRules.ifTrue(
                                                net.minecraft.world.level.levelgen.SurfaceRules
                                                                .abovePreliminarySurface(),
                                                net.minecraft.world.level.levelgen.SurfaceRules.sequence(
                                                                chessboardTop,
                                                                grassAndSoil)));

                context.register(
                                ModWorldgen.ALICE_IN_WONDERLAND_NOISE,
                                new net.minecraft.world.level.levelgen.NoiseGeneratorSettings(
                                                net.minecraft.world.level.levelgen.NoiseSettings.create(-64, 384, 1, 2),
                                                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_STONE.get()
                                                                .defaultBlockState(),
                                                net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(),
                                                router,
                                                surfaceRules,
                                                List.of(),
                                                62, // seaLevel
                                                false, // disableMobGeneration
                                                false, // aquifersEnabled
                                                false, // oreVeinsEnabled
                                                false // useLegacyRandomSource
                                ));
        }

        private static void bootstrapJukeboxSongs(BootstrapContext<net.minecraft.world.item.JukeboxSong> context) {
                context.register(
                                com.sakurarina.sakuramemorial.sound.ModSounds.GOLDEN_SIX_OCLOCK_WALTZ_KEY,
                                new net.minecraft.world.item.JukeboxSong(
                                                com.sakurarina.sakuramemorial.sound.ModSounds.GOLDEN_SIX_OCLOCK_WALTZ,
                                                net.minecraft.network.chat.Component.translatable(
                                                                "jukebox_song.sakuramemorial.golden_six_oclock_waltz"),
                                                64.0F,
                                                13));
        }
}
