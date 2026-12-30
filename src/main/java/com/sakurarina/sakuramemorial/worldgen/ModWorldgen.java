package com.sakurarina.sakuramemorial.worldgen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.worldgen.processor.LostAstralShipProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.PolarObservatoryProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.SakuraMemorialHallProcessor;
import com.sakurarina.sakuramemorial.worldgen.processor.TreeOfMiraclesProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers all custom structure types, pieces, processors, and datapack worldgen keys
 * for Sakura Memorial's 4 dimension-spanning landmarks.
 */
public final class ModWorldgen {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, SakuraMemorial.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandChessboardPaintFeature> WONDERLAND_CHESSBOARD_PAINT_FEATURE =
            FEATURES.register("wonderland_chessboard_paint",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandChessboardPaintFeature(
                            net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGiantMushroomFeature> WONDERLAND_GIANT_MUSHROOM_FEATURE =
            FEATURES.register("wonderland_giant_mushroom",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGiantMushroomFeature(
                            com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGiantMushroomFeature.Config.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandRoseParterreFeature> WONDERLAND_ROSE_PARTERRE_FEATURE =
            FEATURES.register("wonderland_rose_parterre",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandRoseParterreFeature(
                            net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandCardObeliskFeature> WONDERLAND_CARD_OBELISK_FEATURE =
            FEATURES.register("wonderland_card_obelisk",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandCardObeliskFeature(
                            net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGlacialPrismSpireFeature> WONDERLAND_GLACIAL_PRISM_SPIRE_FEATURE =
            FEATURES.register("wonderland_glacial_prism_spire",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandGlacialPrismSpireFeature(
                            net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.Feature<?>, com.sakurarina.sakuramemorial.worldgen.feature.WonderlandLiquidMemorySpringFeature> WONDERLAND_LIQUID_MEMORY_SPRING_FEATURE =
            FEATURES.register("wonderland_liquid_memory_spring",
                    () -> new com.sakurarina.sakuramemorial.worldgen.feature.WonderlandLiquidMemorySpringFeature(
                            net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    // ==================== Alice in Wonderland Dimension & Biomes ====================
    public static final ResourceKey<net.minecraft.world.level.Level> ALICE_IN_WONDERLAND_LEVEL =
            ResourceKey.create(Registries.DIMENSION, id("alice_in_wonderland"));
    public static final ResourceKey<net.minecraft.world.level.dimension.DimensionType> ALICE_IN_WONDERLAND_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, id("alice_in_wonderland"));
    public static final ResourceKey<net.minecraft.world.level.levelgen.NoiseGeneratorSettings> ALICE_IN_WONDERLAND_NOISE =
            ResourceKey.create(Registries.NOISE_SETTINGS, id("alice_in_wonderland"));

    public static final ResourceKey<Biome> WONDERLAND_RABBIT_MEADOW = biomeKey("wonderland_rabbit_meadow");
    public static final ResourceKey<Biome> TULGEY_MUSHROOM_WOOD = biomeKey("tulgey_mushroom_wood");
    public static final ResourceKey<Biome> MAD_TEA_PARTY_GROVE = biomeKey("mad_tea_party_grove");
    public static final ResourceKey<Biome> QUEEN_ROSE_LABYRINTH = biomeKey("queen_rose_labyrinth");
    public static final ResourceKey<Biome> CHESSBOARD_FIELDS = biomeKey("chessboard_fields");

    // Configured Features
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> TUMTUM_TREE =
            configuredFeatureKey("tumtum_tree");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> TEA_BLOSSOM_TREE =
            configuredFeatureKey("tea_blossom_tree");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> WONDERLAND_BLUE_GIANT_MUSHROOM =
            configuredFeatureKey("wonderland_blue_giant_mushroom");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> WONDERLAND_PINK_GIANT_MUSHROOM =
            configuredFeatureKey("wonderland_pink_giant_mushroom");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> LOOKING_GLASS_ORE_CF =
            configuredFeatureKey("looking_glass_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> SAKURA_ORE_CF =
            configuredFeatureKey("sakura_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> GLACIAL_ORE_CF =
            configuredFeatureKey("glacial_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> ASTRAL_ORE_CF =
            configuredFeatureKey("astral_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> GLACIAL_PRISM_SPIRE_CF =
            configuredFeatureKey("glacial_prism_spire");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> LIQUID_MEMORY_SPRING_CF =
            configuredFeatureKey("liquid_memory_spring");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> WONDERLAND_ROSES_CF =
            configuredFeatureKey("wonderland_roses");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> WONDERLAND_SMALL_MUSHROOMS_CF =
            configuredFeatureKey("wonderland_small_mushrooms");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> ROSE_PARTERRE_CF =
            configuredFeatureKey("rose_parterre");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> CARD_OBELISK_CF =
            configuredFeatureKey("card_obelisk");
    public static final ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> CHESSBOARD_PAINT_CF =
            configuredFeatureKey("chessboard_paint");

    // Placed Features
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> TUMTUM_TREE_PLACED =
            placedFeatureKey("tumtum_tree");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> TEA_BLOSSOM_TREE_PLACED =
            placedFeatureKey("tea_blossom_tree");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> TEA_BLOSSOM_GROVE_PLACED =
            placedFeatureKey("tea_blossom_grove");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> WONDERLAND_BLUE_GIANT_MUSHROOM_PLACED =
            placedFeatureKey("wonderland_blue_giant_mushroom");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> WONDERLAND_PINK_GIANT_MUSHROOM_PLACED =
            placedFeatureKey("wonderland_pink_giant_mushroom");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> LOOKING_GLASS_ORE_PLACED =
            placedFeatureKey("looking_glass_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> SAKURA_ORE_PLACED =
            placedFeatureKey("sakura_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> GLACIAL_ORE_PLACED =
            placedFeatureKey("glacial_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> ASTRAL_ORE_PLACED =
            placedFeatureKey("astral_ore");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> GLACIAL_PRISM_SPIRE_PLACED =
            placedFeatureKey("glacial_prism_spire");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> LIQUID_MEMORY_SPRING_PLACED =
            placedFeatureKey("liquid_memory_spring");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> WONDERLAND_ROSES_PLACED =
            placedFeatureKey("wonderland_roses");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> WONDERLAND_SMALL_MUSHROOMS_PLACED =
            placedFeatureKey("wonderland_small_mushrooms");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> ROSE_PARTERRE_PLACED =
            placedFeatureKey("rose_parterre");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> CARD_OBELISK_PLACED =
            placedFeatureKey("card_obelisk");
    public static final ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> CHESSBOARD_PAINT_PLACED =
            placedFeatureKey("chessboard_paint");

    // Sapling TreeGrowers (hold ResourceKey only — no circular init!)
    public static final net.minecraft.world.level.block.grower.TreeGrower TUMTUM_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    SakuraMemorial.MOD_ID + ":tumtum",
                    java.util.Optional.empty(),
                    java.util.Optional.of(TUMTUM_TREE),
                    java.util.Optional.empty());

    public static final net.minecraft.world.level.block.grower.TreeGrower TEA_BLOSSOM_TREE_GROWER =
            new net.minecraft.world.level.block.grower.TreeGrower(
                    SakuraMemorial.MOD_ID + ":tea_blossom",
                    java.util.Optional.empty(),
                    java.util.Optional.of(TEA_BLOSSOM_TREE),
                    java.util.Optional.empty());

    public static final DeferredHolder<StructureType<?>, StructureType<SakuraTemplateStructure>> SAKURA_TEMPLATE =
            STRUCTURE_TYPES.register("sakura_template", () -> () -> SakuraTemplateStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> SAKURA_TEMPLATE_PIECE =
            STRUCTURE_PIECE_TYPES.register("sakura_template_piece",
                    () -> SakuraTemplateStructurePiece::new);

    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<SakuraMemorialHallProcessor>> SAKURA_MEMORIAL_HALL_PROCESSOR =
            STRUCTURE_PROCESSORS.register("sakura_memorial_hall", () -> () -> SakuraMemorialHallProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<PolarObservatoryProcessor>> POLAR_OBSERVATORY_PROCESSOR =
            STRUCTURE_PROCESSORS.register("polar_observatory", () -> () -> PolarObservatoryProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<LostAstralShipProcessor>> LOST_ASTRAL_SHIP_PROCESSOR =
            STRUCTURE_PROCESSORS.register("lost_astral_ship", () -> () -> LostAstralShipProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<TreeOfMiraclesProcessor>> TREE_OF_MIRACLES_PROCESSOR =
            STRUCTURE_PROCESSORS.register("tree_of_miracles", () -> () -> TreeOfMiraclesProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor>> ALICE_WONDERLAND_PROCESSOR =
            STRUCTURE_PROCESSORS.register("alice_wonderland", () -> () -> com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor.CODEC);

    // Structure ResourceKeys
    public static final ResourceKey<Structure> SAKURA_MEMORIAL_HALL = structureKey("sakura_memorial_hall");
    public static final ResourceKey<Structure> POLAR_OBSERVATORY = structureKey("polar_observatory");
    public static final ResourceKey<Structure> LOST_ASTRAL_SHIP = structureKey("lost_astral_ship");
    public static final ResourceKey<Structure> TREE_OF_MIRACLES = structureKey("tree_of_miracles");
    public static final ResourceKey<Structure> WHITE_RABBIT_HOUSE = structureKey("white_rabbit_house");
    public static final ResourceKey<Structure> MAD_TEA_PARTY_PAVILION = structureKey("mad_tea_party_pavilion");
    public static final ResourceKey<Structure> CATERPILLAR_MUSHROOM_SANCTUARY = structureKey("caterpillar_mushroom_sanctuary");
    public static final ResourceKey<Structure> QUEEN_CROQUET_PALACE = structureKey("queen_croquet_palace");
    public static final ResourceKey<Structure> JABBERWOCK_TUMTUM_LAIR = structureKey("jabberwock_tumtum_lair");
    public static final ResourceKey<Structure> LOOKING_GLASS_CHESS_BOARD = structureKey("looking_glass_chess_board");
    public static final ResourceKey<Structure> HUMPTY_HIGH_WALL = structureKey("humpty_high_wall");
    public static final ResourceKey<Structure> POOL_OF_TEARS = structureKey("pool_of_tears");
    public static final ResourceKey<Structure> LOBSTER_QUADRILLE_COVE = structureKey("lobster_quadrille_cove");

    // StructureSet ResourceKeys
    public static final ResourceKey<StructureSet> SAKURA_MEMORIAL_HALL_SET = structureSetKey("sakura_memorial_hall");
    public static final ResourceKey<StructureSet> POLAR_OBSERVATORY_SET = structureSetKey("polar_observatory");
    public static final ResourceKey<StructureSet> LOST_ASTRAL_SHIP_SET = structureSetKey("lost_astral_ship");
    public static final ResourceKey<StructureSet> TREE_OF_MIRACLES_SET = structureSetKey("tree_of_miracles");
    public static final ResourceKey<StructureSet> WHITE_RABBIT_HOUSE_SET = structureSetKey("white_rabbit_house");
    public static final ResourceKey<StructureSet> MAD_TEA_PARTY_PAVILION_SET = structureSetKey("mad_tea_party_pavilion");
    public static final ResourceKey<StructureSet> CATERPILLAR_MUSHROOM_SANCTUARY_SET = structureSetKey("caterpillar_mushroom_sanctuary");
    public static final ResourceKey<StructureSet> QUEEN_CROQUET_PALACE_SET = structureSetKey("queen_croquet_palace");
    public static final ResourceKey<StructureSet> JABBERWOCK_TUMTUM_LAIR_SET = structureSetKey("jabberwock_tumtum_lair");
    public static final ResourceKey<StructureSet> LOOKING_GLASS_CHESS_BOARD_SET = structureSetKey("looking_glass_chess_board");
    public static final ResourceKey<StructureSet> HUMPTY_HIGH_WALL_SET = structureSetKey("humpty_high_wall");
    public static final ResourceKey<StructureSet> POOL_OF_TEARS_SET = structureSetKey("pool_of_tears");
    public static final ResourceKey<StructureSet> LOBSTER_QUADRILLE_COVE_SET = structureSetKey("lobster_quadrille_cove");

    // ProcessorList ResourceKeys
    public static final ResourceKey<StructureProcessorList> SAKURA_MEMORIAL_HALL_PROCESSORS = processorListKey("sakura_memorial_hall");
    public static final ResourceKey<StructureProcessorList> POLAR_OBSERVATORY_PROCESSORS = processorListKey("polar_observatory");
    public static final ResourceKey<StructureProcessorList> LOST_ASTRAL_SHIP_PROCESSORS = processorListKey("lost_astral_ship");
    public static final ResourceKey<StructureProcessorList> TREE_OF_MIRACLES_PROCESSORS = processorListKey("tree_of_miracles");
    public static final ResourceKey<StructureProcessorList> WHITE_RABBIT_HOUSE_PROCESSORS = processorListKey("white_rabbit_house");
    public static final ResourceKey<StructureProcessorList> MAD_TEA_PARTY_PAVILION_PROCESSORS = processorListKey("mad_tea_party_pavilion");
    public static final ResourceKey<StructureProcessorList> CATERPILLAR_MUSHROOM_SANCTUARY_PROCESSORS = processorListKey("caterpillar_mushroom_sanctuary");
    public static final ResourceKey<StructureProcessorList> QUEEN_CROQUET_PALACE_PROCESSORS = processorListKey("queen_croquet_palace");
    public static final ResourceKey<StructureProcessorList> JABBERWOCK_TUMTUM_LAIR_PROCESSORS = processorListKey("jabberwock_tumtum_lair");
    public static final ResourceKey<StructureProcessorList> LOOKING_GLASS_CHESS_BOARD_PROCESSORS = processorListKey("looking_glass_chess_board");
    public static final ResourceKey<StructureProcessorList> HUMPTY_HIGH_WALL_PROCESSORS = processorListKey("humpty_high_wall");
    public static final ResourceKey<StructureProcessorList> POOL_OF_TEARS_PROCESSORS = processorListKey("pool_of_tears");
    public static final ResourceKey<StructureProcessorList> LOBSTER_QUADRILLE_COVE_PROCESSORS = processorListKey("lobster_quadrille_cove");

    // Biome Tags
    public static final TagKey<Biome> HAS_SAKURA_MEMORIAL_HALL = biomeTag("has_structure/sakura_memorial_hall");
    public static final TagKey<Biome> HAS_POLAR_OBSERVATORY = biomeTag("has_structure/polar_observatory");
    public static final TagKey<Biome> HAS_LOST_ASTRAL_SHIP = biomeTag("has_structure/lost_astral_ship");
    public static final TagKey<Biome> HAS_TREE_OF_MIRACLES = biomeTag("has_structure/tree_of_miracles");
    public static final TagKey<Biome> HAS_WHITE_RABBIT_HOUSE = biomeTag("has_structure/white_rabbit_house");
    public static final TagKey<Biome> HAS_MAD_TEA_PARTY_PAVILION = biomeTag("has_structure/mad_tea_party_pavilion");
    public static final TagKey<Biome> HAS_CATERPILLAR_MUSHROOM_SANCTUARY = biomeTag("has_structure/caterpillar_mushroom_sanctuary");
    public static final TagKey<Biome> HAS_QUEEN_CROQUET_PALACE = biomeTag("has_structure/queen_croquet_palace");
    public static final TagKey<Biome> HAS_JABBERWOCK_TUMTUM_LAIR = biomeTag("has_structure/jabberwock_tumtum_lair");
    public static final TagKey<Biome> HAS_LOOKING_GLASS_CHESS_BOARD = biomeTag("has_structure/looking_glass_chess_board");
    public static final TagKey<Biome> HAS_HUMPTY_HIGH_WALL = biomeTag("has_structure/humpty_high_wall");
    public static final TagKey<Biome> HAS_POOL_OF_TEARS = biomeTag("has_structure/pool_of_tears");
    public static final TagKey<Biome> HAS_LOBSTER_QUADRILLE_COVE = biomeTag("has_structure/lobster_quadrille_cove");

    private ModWorldgen() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path);
    }

    private static ResourceKey<Structure> structureKey(String path) {
        return ResourceKey.create(Registries.STRUCTURE, id(path));
    }

    private static ResourceKey<StructureSet> structureSetKey(String path) {
        return ResourceKey.create(Registries.STRUCTURE_SET, id(path));
    }

    private static ResourceKey<StructureProcessorList> processorListKey(String path) {
        return ResourceKey.create(Registries.PROCESSOR_LIST, id(path));
    }

    private static TagKey<Biome> biomeTag(String path) {
        return TagKey.create(Registries.BIOME, id(path));
    }

    private static ResourceKey<Biome> biomeKey(String path) {
        return ResourceKey.create(Registries.BIOME, id(path));
    }

    private static ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> configuredFeatureKey(String path) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, id(path));
    }

    private static ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> placedFeatureKey(String path) {
        return ResourceKey.create(Registries.PLACED_FEATURE, id(path));
    }

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
        STRUCTURE_PIECE_TYPES.register(eventBus);
        STRUCTURE_PROCESSORS.register(eventBus);
        FEATURES.register(eventBus);
    }
}
