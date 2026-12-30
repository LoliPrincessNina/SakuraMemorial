package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Generates biome tag files controlling which biomes each Sakura Memorial structure spawns in.
 */
public final class ModBiomeTagsProvider extends BiomeTagsProvider {

    public ModBiomeTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModWorldgen.HAS_SAKURA_MEMORIAL_HALL)
                .add(Biomes.CHERRY_GROVE);

        tag(ModWorldgen.HAS_POLAR_OBSERVATORY)
                .add(Biomes.SNOWY_PLAINS)
                .add(Biomes.ICE_SPIKES)
                .add(Biomes.FROZEN_PEAKS);

        tag(ModWorldgen.HAS_LOST_ASTRAL_SHIP)
                .add(Biomes.BASALT_DELTAS)
                .add(Biomes.SOUL_SAND_VALLEY)
                .add(Biomes.NETHER_WASTES);

        tag(ModWorldgen.HAS_TREE_OF_MIRACLES)
                .add(Biomes.END_HIGHLANDS)
                .add(Biomes.END_MIDLANDS);

        tag(ModWorldgen.HAS_WHITE_RABBIT_HOUSE)
                .add(ModWorldgen.WONDERLAND_RABBIT_MEADOW);

        tag(ModWorldgen.HAS_MAD_TEA_PARTY_PAVILION)
                .add(ModWorldgen.MAD_TEA_PARTY_GROVE);

        tag(ModWorldgen.HAS_CATERPILLAR_MUSHROOM_SANCTUARY)
                .add(ModWorldgen.TULGEY_MUSHROOM_WOOD);

        tag(ModWorldgen.HAS_QUEEN_CROQUET_PALACE)
                .add(ModWorldgen.QUEEN_ROSE_LABYRINTH)
                .add(ModWorldgen.CHESSBOARD_FIELDS);

        tag(ModWorldgen.HAS_JABBERWOCK_TUMTUM_LAIR)
                .add(ModWorldgen.TULGEY_MUSHROOM_WOOD);

        tag(ModWorldgen.HAS_LOOKING_GLASS_CHESS_BOARD)
                .add(ModWorldgen.CHESSBOARD_FIELDS);

        tag(ModWorldgen.HAS_HUMPTY_HIGH_WALL)
                .add(ModWorldgen.WONDERLAND_RABBIT_MEADOW)
                .add(ModWorldgen.CHESSBOARD_FIELDS);

        tag(ModWorldgen.HAS_POOL_OF_TEARS)
                .add(ModWorldgen.WONDERLAND_RABBIT_MEADOW);

        tag(ModWorldgen.HAS_LOBSTER_QUADRILLE_COVE)
                .add(ModWorldgen.WONDERLAND_RABBIT_MEADOW)
                .add(ModWorldgen.CHESSBOARD_FIELDS);
    }
}
