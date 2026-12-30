package com.sakurarina.sakuramemorial.config;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

/**
 * Common pre-world configuration ({@code config/sakuramemorial-common.toml}).
 * <p>
 * Loaded before entering any world and editable from the main-menu Mod Config screen.
 * Governs whether {@code sakuramemorial} structures are allowed to generate independently
 * of the world's vanilla {@code generate_features} toggle.
 */
public final class SakuraCommonConfig {

    public static final ModConfigSpec SPEC;

    // [structures]
    private static final ModConfigSpec.BooleanValue ENABLE_MOD_STRUCTURES;
    private static final ModConfigSpec.BooleanValue ALLOW_MOD_STRUCTURES_IN_SUPERFLAT;
    private static final ModConfigSpec.BooleanValue ENABLE_ALICE_WONDERLAND_STRUCTURES;

    private static final ModConfigSpec.BooleanValue ENABLE_SAKURA_MEMORIAL_HALL;
    private static final ModConfigSpec.BooleanValue ENABLE_POLAR_OBSERVATORY;
    private static final ModConfigSpec.BooleanValue ENABLE_LOST_ASTRAL_SHIP;
    private static final ModConfigSpec.BooleanValue ENABLE_TREE_OF_MIRACLES;

    private static final ModConfigSpec.BooleanValue ENABLE_WHITE_RABBIT_HOUSE;
    private static final ModConfigSpec.BooleanValue ENABLE_MAD_TEA_PARTY_PAVILION;
    private static final ModConfigSpec.BooleanValue ENABLE_CATERPILLAR_MUSHROOM_SANCTUARY;
    private static final ModConfigSpec.BooleanValue ENABLE_QUEEN_CROQUET_PALACE;
    private static final ModConfigSpec.BooleanValue ENABLE_JABBERWOCK_TUMTUM_LAIR;
    private static final ModConfigSpec.BooleanValue ENABLE_LOOKING_GLASS_CHESS_BOARD;
    private static final ModConfigSpec.BooleanValue ENABLE_HUMPTY_HIGH_WALL;
    private static final ModConfigSpec.BooleanValue ENABLE_POOL_OF_TEARS;
    private static final ModConfigSpec.BooleanValue ENABLE_LOBSTER_QUADRILLE_COVE;

    // ==================== Baked Runtime Cache ====================

    private static volatile boolean enableModStructures = true;
    private static volatile boolean allowModStructuresInSuperflat = true;
    private static volatile boolean enableAliceWonderlandStructures = true;

    private static volatile boolean enableSakuraMemorialHall = true;
    private static volatile boolean enablePolarObservatory = true;
    private static volatile boolean enableLostAstralShip = true;
    private static volatile boolean enableTreeOfMiracles = true;

    private static volatile boolean enableWhiteRabbitHouse = true;
    private static volatile boolean enableMadTeaPartyPavilion = true;
    private static volatile boolean enableCaterpillarMushroomSanctuary = true;
    private static volatile boolean enableQueenCroquetPalace = true;
    private static volatile boolean enableJabberwockTumtumLair = true;
    private static volatile boolean enableLookingGlassChessBoard = true;
    private static volatile boolean enableHumptyHighWall = true;
    private static volatile boolean enablePoolOfTears = true;
    private static volatile boolean enableLobsterQuadrilleCove = true;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Structure generation rules loaded before entering a world. "
                        + "When enabled, Sakura Memorial structures ignore the world's vanilla 'Generate Structures' toggle.")
                .translation("sakuramemorial.configuration.structures")
                .push("structures");

        ENABLE_MOD_STRUCTURES = b
                .comment("Master toggle for all Sakura Memorial structure generation (ignores vanilla generate_features=false).")
                .translation("sakuramemorial.configuration.structures.enableModStructures")
                .define("enableModStructures", true);
        ALLOW_MOD_STRUCTURES_IN_SUPERFLAT = b
                .comment("Allow Sakura Memorial structures to be considered in Superflat worlds whose biome matches the structure's biome tag.")
                .translation("sakuramemorial.configuration.structures.allowModStructuresInSuperflat")
                .define("allowModStructuresInSuperflat", true);
        ENABLE_ALICE_WONDERLAND_STRUCTURES = b
                .comment("Group toggle for all 9 structures inside the Alice in Wonderland dimension.")
                .translation("sakuramemorial.configuration.structures.enableAliceWonderlandStructures")
                .define("enableAliceWonderlandStructures", true);

        ENABLE_SAKURA_MEMORIAL_HALL = b
                .comment("Allow Sakura Memorial Hall to generate in Cherry Grove biomes.")
                .translation("sakuramemorial.configuration.structures.enableSakuraMemorialHall")
                .define("enableSakuraMemorialHall", true);
        ENABLE_POLAR_OBSERVATORY = b
                .comment("Allow Polar Observatory to generate in snowy biomes.")
                .translation("sakuramemorial.configuration.structures.enablePolarObservatory")
                .define("enablePolarObservatory", true);
        ENABLE_LOST_ASTRAL_SHIP = b
                .comment("Allow Lost Astral Ship to generate in the Nether.")
                .translation("sakuramemorial.configuration.structures.enableLostAstralShip")
                .define("enableLostAstralShip", true);
        ENABLE_TREE_OF_MIRACLES = b
                .comment("Allow Tree of Miracles to generate on outer End islands.")
                .translation("sakuramemorial.configuration.structures.enableTreeOfMiracles")
                .define("enableTreeOfMiracles", true);

        ENABLE_WHITE_RABBIT_HOUSE = b
                .comment("Allow White Rabbit's House to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableWhiteRabbitHouse")
                .define("enableWhiteRabbitHouse", true);
        ENABLE_MAD_TEA_PARTY_PAVILION = b
                .comment("Allow Mad Tea-Party Pavilion to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableMadTeaPartyPavilion")
                .define("enableMadTeaPartyPavilion", true);
        ENABLE_CATERPILLAR_MUSHROOM_SANCTUARY = b
                .comment("Allow Caterpillar Mushroom Sanctuary to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableCaterpillarMushroomSanctuary")
                .define("enableCaterpillarMushroomSanctuary", true);
        ENABLE_QUEEN_CROQUET_PALACE = b
                .comment("Allow Queen of Hearts' Royal Citadel to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableQueenCroquetPalace")
                .define("enableQueenCroquetPalace", true);
        ENABLE_JABBERWOCK_TUMTUM_LAIR = b
                .comment("Allow Jabberwock's Tumtum Lair to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableJabberwockTumtumLair")
                .define("enableJabberwockTumtumLair", true);
        ENABLE_LOOKING_GLASS_CHESS_BOARD = b
                .comment("Allow Looking-Glass Chessboard to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableLookingGlassChessBoard")
                .define("enableLookingGlassChessBoard", true);
        ENABLE_HUMPTY_HIGH_WALL = b
                .comment("Allow Humpty Dumpty's High Wall to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableHumptyHighWall")
                .define("enableHumptyHighWall", true);
        ENABLE_POOL_OF_TEARS = b
                .comment("Allow Pool of Tears to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enablePoolOfTears")
                .define("enablePoolOfTears", true);
        ENABLE_LOBSTER_QUADRILLE_COVE = b
                .comment("Allow Lobster Quadrille Cove to generate in Wonderland.")
                .translation("sakuramemorial.configuration.structures.enableLobsterQuadrilleCove")
                .define("enableLobsterQuadrilleCove", true);

        b.pop();

        SPEC = b.build();
    }

    private SakuraCommonConfig() {
    }

    public static void bake() {
        enableModStructures = ConfigSanitizer.safeBoolean(ENABLE_MOD_STRUCTURES.get(), true);
        allowModStructuresInSuperflat = ConfigSanitizer.safeBoolean(ALLOW_MOD_STRUCTURES_IN_SUPERFLAT.get(), true);
        enableAliceWonderlandStructures = ConfigSanitizer.safeBoolean(ENABLE_ALICE_WONDERLAND_STRUCTURES.get(), true);

        enableSakuraMemorialHall = ConfigSanitizer.safeBoolean(ENABLE_SAKURA_MEMORIAL_HALL.get(), true);
        enablePolarObservatory = ConfigSanitizer.safeBoolean(ENABLE_POLAR_OBSERVATORY.get(), true);
        enableLostAstralShip = ConfigSanitizer.safeBoolean(ENABLE_LOST_ASTRAL_SHIP.get(), true);
        enableTreeOfMiracles = ConfigSanitizer.safeBoolean(ENABLE_TREE_OF_MIRACLES.get(), true);

        enableWhiteRabbitHouse = ConfigSanitizer.safeBoolean(ENABLE_WHITE_RABBIT_HOUSE.get(), true);
        enableMadTeaPartyPavilion = ConfigSanitizer.safeBoolean(ENABLE_MAD_TEA_PARTY_PAVILION.get(), true);
        enableCaterpillarMushroomSanctuary = ConfigSanitizer.safeBoolean(ENABLE_CATERPILLAR_MUSHROOM_SANCTUARY.get(), true);
        enableQueenCroquetPalace = ConfigSanitizer.safeBoolean(ENABLE_QUEEN_CROQUET_PALACE.get(), true);
        enableJabberwockTumtumLair = ConfigSanitizer.safeBoolean(ENABLE_JABBERWOCK_TUMTUM_LAIR.get(), true);
        enableLookingGlassChessBoard = ConfigSanitizer.safeBoolean(ENABLE_LOOKING_GLASS_CHESS_BOARD.get(), true);
        enableHumptyHighWall = ConfigSanitizer.safeBoolean(ENABLE_HUMPTY_HIGH_WALL.get(), true);
        enablePoolOfTears = ConfigSanitizer.safeBoolean(ENABLE_POOL_OF_TEARS.get(), true);
        enableLobsterQuadrilleCove = ConfigSanitizer.safeBoolean(ENABLE_LOBSTER_QUADRILLE_COVE.get(), true);

        SakuraMemorial.LOGGER.info(
                "[SakuraConfig] Common config baked (enableModStructures={}, superflat={}, wonderland={})",
                enableModStructures, allowModStructuresInSuperflat, enableAliceWonderlandStructures);
    }

    public static boolean isModStructuresEnabled() {
        return enableModStructures;
    }

    public static boolean isAllowModStructuresInSuperflat() {
        return allowModStructuresInSuperflat;
    }

    public static boolean isStructureAllowed(@Nullable ResourceLocation id) {
        if (id == null || !SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return true;
        }
        if (!enableModStructures) {
            return false;
        }
        String path = id.getPath();
        return switch (path) {
            case "sakura_memorial_hall" -> enableSakuraMemorialHall;
            case "polar_observatory" -> enablePolarObservatory;
            case "lost_astral_ship" -> enableLostAstralShip;
            case "tree_of_miracles", "tree_of_miracles_lower", "tree_of_miracles_upper" -> enableTreeOfMiracles;
            case "white_rabbit_house" -> enableAliceWonderlandStructures && enableWhiteRabbitHouse;
            case "mad_tea_party_pavilion" -> enableAliceWonderlandStructures && enableMadTeaPartyPavilion;
            case "caterpillar_mushroom_sanctuary" -> enableAliceWonderlandStructures && enableCaterpillarMushroomSanctuary;
            case "queen_croquet_palace" -> enableAliceWonderlandStructures && enableQueenCroquetPalace;
            case "jabberwock_tumtum_lair" -> enableAliceWonderlandStructures && enableJabberwockTumtumLair;
            case "looking_glass_chess_board" -> enableAliceWonderlandStructures && enableLookingGlassChessBoard;
            case "humpty_high_wall" -> enableAliceWonderlandStructures && enableHumptyHighWall;
            case "pool_of_tears" -> enableAliceWonderlandStructures && enablePoolOfTears;
            case "lobster_quadrille_cove" -> enableAliceWonderlandStructures && enableLobsterQuadrilleCove;
            default -> true;
        };
    }
}
