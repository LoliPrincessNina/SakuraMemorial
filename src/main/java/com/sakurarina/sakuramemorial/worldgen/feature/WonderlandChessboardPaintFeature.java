package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Paints alternating 4×4 ivory/onyx chessboard squares across the surface of the
 * {@code chessboard_fields} biome during chunk generation (pure public API, zero access transformers).
 */
public class WonderlandChessboardPaintFeature extends Feature<NoneFeatureConfiguration> {

    public WonderlandChessboardPaintFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int baseX = (origin.getX() >> 4) << 4;
        int baseZ = (origin.getZ() >> 4) << 4;
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        for (int dx = 0; dx < 16; dx++) {
            int wx = baseX + dx;
            int cellX = wx >> 2;
            for (int dz = 0; dz < 16; dz++) {
                int wz = baseZ + dz;
                int cellZ = wz >> 2;
                if (((cellX + cellZ) & 1) == 0) {
                    continue; // Keep ivory
                }
                int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, wx, wz);
                for (int y = topY; y >= Math.max(level.getMinBuildHeight(), topY - 4); y--) {
                    pos.set(wx, y, wz);
                    if (level.getBlockState(pos).is(ivory.getBlock())) {
                        level.setBlock(pos, onyx, 2);
                        changed = true;
                        break;
                    }
                }
            }
        }
        return changed;
    }
}
