package com.sakurarina.sakuramemorial.worldgen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Standard vanilla chest {@link LootTable} keys for all four Sakura Memorial worldgen structures.
 */
public final class ModLootTables {

    public static final ResourceKey<LootTable> SAKURA_MEMORIAL_HALL_CHEST = chest("sakura_memorial_hall");
    public static final ResourceKey<LootTable> POLAR_OBSERVATORY_CHEST = chest("polar_observatory");
    public static final ResourceKey<LootTable> LOST_ASTRAL_SHIP_CHEST = chest("lost_astral_ship");
    public static final ResourceKey<LootTable> TREE_OF_MIRACLES_CHEST = chest("tree_of_miracles");

    // Alice in Wonderland Landmarks
    public static final ResourceKey<LootTable> WHITE_RABBIT_HOUSE_CHEST = chest("white_rabbit_house");
    public static final ResourceKey<LootTable> MAD_TEA_PARTY_CHEST = chest("mad_tea_party_pavilion");
    public static final ResourceKey<LootTable> CATERPILLAR_SANCTUARY_CHEST = chest("caterpillar_mushroom_sanctuary");
    public static final ResourceKey<LootTable> QUEEN_CROQUET_PALACE_CHEST = chest("queen_croquet_palace");
    public static final ResourceKey<LootTable> JABBERWOCK_TUMTUM_LAIR_CHEST = chest("jabberwock_tumtum_lair");
    public static final ResourceKey<LootTable> LOOKING_GLASS_CHESS_BOARD_CHEST = chest("looking_glass_chess_board");
    public static final ResourceKey<LootTable> HUMPTY_HIGH_WALL_CHEST = chest("humpty_high_wall");
    public static final ResourceKey<LootTable> POOL_OF_TEARS_CHEST = chest("pool_of_tears");
    public static final ResourceKey<LootTable> WONDERLAND_KEYHOLE_VAULT_CHEST = chest("wonderland_keyhole_vault");
    public static final ResourceKey<LootTable> WHITE_RABBIT_KEYHOLE_VAULT_CHEST = chest("white_rabbit_keyhole_vault");
    public static final ResourceKey<LootTable> QUEEN_KEYHOLE_VAULT_CHEST = chest("queen_keyhole_vault");
    public static final ResourceKey<LootTable> LOBSTER_QUADRILLE_COVE_CHEST = chest("lobster_quadrille_cove");

    private ModLootTables() {
    }

    private static ResourceKey<LootTable> chest(String name) {
        return ResourceKey.create(
                Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "chests/" + name)
        );
    }
}
