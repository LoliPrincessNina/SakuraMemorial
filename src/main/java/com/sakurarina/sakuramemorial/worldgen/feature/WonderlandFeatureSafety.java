package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Shared placement guard ensuring decorative/resource features inside Alice in Wonderland
 * never clip into castles, houses, or other generated structures, and only grow on natural soil/grass.
 */
public final class WonderlandFeatureSafety {

    private WonderlandFeatureSafety() {
    }

    /**
     * Returns {@code true} if the footprint centered at {@code origin} with horizontal radius
     * {@code radius} (plus a generous margin) does not intersect any structure bounding box
     * referenced by nearby chunks.
     */
    public static boolean isClearOfStructures(WorldGenLevel level, BlockPos origin, int radius, int margin) {
        int r = radius + margin;
        BoundingBox target = new BoundingBox(
                origin.getX() - r, level.getMinBuildHeight(), origin.getZ() - r,
                origin.getX() + r, level.getMaxBuildHeight(), origin.getZ() + r
        );
        int minChunkX = (origin.getX() - r) >> 4;
        int maxChunkX = (origin.getX() + r) >> 4;
        int minChunkZ = (origin.getZ() - r) >> 4;
        int maxChunkZ = (origin.getZ() + r) >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                ChunkAccess chunk = level.getChunk(cx, cz, ChunkStatus.STRUCTURE_REFERENCES, false);
                if (chunk == null) {
                    continue;
                }
                for (var entry : chunk.getAllReferences().entrySet()) {
                    if (entry.getValue().isEmpty()) {
                        continue;
                    }
                    for (long packedPos : entry.getValue()) {
                        int scx = (int) packedPos;
                        int scz = (int) (packedPos >> 32);
                        if (!level.hasChunk(scx, scz)) {
                            return false;
                        }
                        ChunkAccess startChunk = level.getChunk(scx, scz, ChunkStatus.STRUCTURE_STARTS, false);
                        if (startChunk == null) {
                            continue;
                        }
                        StructureStart start = startChunk.getStartForStructure(entry.getKey());
                        if (start != null && start.isValid() && start.getBoundingBox().intersects(target)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * Returns {@code true} strictly for natural grass/soil surfaces (never chess tiles or palace masonry).
     */
    public static boolean isNaturalWonderlandGround(BlockState state) {
        return state.is(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                || state.is(ModBlocks.WONDERLAND_SOIL.get());
    }

    /**
     * Returns {@code true} if the block above ground is air or a natural low flower/grass.
     */
    public static boolean isClearSurfaceTop(BlockState state) {
        return state.isAir()
                || state.canBeReplaced()
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(ModBlocks.WONDERLAND_WHITE_ROSE.get())
                || state.is(ModBlocks.WONDERLAND_PAINTED_ROSE.get())
                || state.is(ModBlocks.WONDERLAND_RED_ROSE.get());
    }

    /**
     * Combined check for natural terrain features: clear of structures, natural ground footprint, clear sky above.
     */
    public static boolean canPlaceNaturalFeature(WorldGenLevel level, BlockPos origin, int radius, int clearHeight) {
        if (!isClearOfStructures(level, origin, radius, 10)) {
            return false;
        }
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos floor = origin.offset(dx, -1, dz);
                BlockState floorState = level.getBlockState(floor);
                if (!isNaturalWonderlandGround(floorState)) {
                    return false;
                }
                BlockState subState = level.getBlockState(origin.offset(dx, -2, dz));
                if (!subState.is(ModBlocks.WONDERLAND_SOIL.get())
                        && !subState.is(ModBlocks.WONDERLAND_STONE.get())) {
                    return false;
                }
                for (int y = 0; y < clearHeight; y++) {
                    if (!isClearSurfaceTop(level.getBlockState(origin.offset(dx, y, dz)))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
