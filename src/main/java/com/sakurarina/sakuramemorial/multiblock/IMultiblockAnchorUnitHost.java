package com.sakurarina.sakuramemorial.multiblock;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.Set;

/**
 * Unified interface implemented by all 4 multiblock Anchor Unit BlockEntities
 * so {@link MultiblockChunkLoadingService} can persist, validate, force, and
 * release per-machine chunk tickets uniformly.
 */
public interface IMultiblockAnchorUnitHost {

    void restoreForcedChunk(ChunkPos chunkPos);

    void syncAnchorChunks(ServerLevel level, boolean formed, boolean gridOnline, Set<ChunkPos> coveredChunks);

    void releaseAllForcedChunks();

    int getForcedChunkCount();

    boolean isRemoved();
}
