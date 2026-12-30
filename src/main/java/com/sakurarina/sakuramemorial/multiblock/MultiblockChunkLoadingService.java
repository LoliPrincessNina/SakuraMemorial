package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.LoadingValidationCallback;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Chunk-loading ticket service for multiblock Anchor Units ({@code XXX_anchor_unit}),
 * mirroring AE2's {@code ChunkLoadingService} and {@code SpatialAnchorBlockEntity}
 * power formula ({@code 80 + n * (n + 1) / 2 AE/t}) while scoping forced chunks strictly
 * to the chunks occupied by the multiblock structure itself.
 */
public final class MultiblockChunkLoadingService implements LoadingValidationCallback {

    public static final int POWERLESS_GRACE_TICKS = 200;

    private static final MultiblockChunkLoadingService INSTANCE = new MultiblockChunkLoadingService();

    private boolean running = true;
    private final TicketController controller = new TicketController(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "multiblock_anchor"),
            this
    );

    private MultiblockChunkLoadingService() {
    }

    public static MultiblockChunkLoadingService getInstance() {
        return INSTANCE;
    }

    /**
     * Exact AE2 Spatial Anchor power consumption formula: {@code 80 + n * (n + 1) / 2 AE/t}.
     */
    public static double computeAnchorPowerUsage(int chunkCount) {
        if (chunkCount <= 0) {
            return 0.0;
        }
        return 80.0 + (chunkCount * (chunkCount + 1)) / 2.0;
    }

    /**
     * Computes the exact set of chunks occupied by the rotated entries of a multiblock blueprint.
     */
    public static Set<ChunkPos> computeCoveredChunks(
            MultiblockBlueprint blueprint,
            BlockPos controllerPos,
            Direction facing
    ) {
        Set<ChunkPos> result = new LinkedHashSet<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = controllerPos.getX();
        int oy = controllerPos.getY();
        int oz = controllerPos.getZ();
        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            result.add(new ChunkPos(cursor.getX() >> 4, cursor.getZ() >> 4));
        }
        return result;
    }

    @Override
    public void validateTickets(ServerLevel level, TicketHelper ticketHelper) {
        ticketHelper.getBlockTickets().forEach((blockPos, chunks) -> {
            BlockEntity be = level.getBlockEntity(blockPos);
            if (be instanceof IMultiblockAnchorUnitHost anchor) {
                for (Long chunkLong : chunks.ticking()) {
                    anchor.restoreForcedChunk(new ChunkPos(chunkLong));
                }
            } else {
                ticketHelper.removeAllTickets(blockPos);
            }
        });
    }

    public boolean forceChunk(ServerLevel level, BlockPos ownerPos, ChunkPos chunkPos) {
        if (!running) {
            return false;
        }
        return controller.forceChunk(level, ownerPos, chunkPos.x, chunkPos.z, true, true);
    }

    public boolean releaseChunk(ServerLevel level, BlockPos ownerPos, ChunkPos chunkPos) {
        if (!running) {
            return false;
        }
        return controller.forceChunk(level, ownerPos, chunkPos.x, chunkPos.z, false, true);
    }

    /**
     * Reusable server-side forced-chunk tracker embedded in each Anchor Unit BlockEntity.
     */
    public static final class AnchorTracker {
        private final BlockEntity owner;
        private final Set<ChunkPos> forcedChunks = new LinkedHashSet<>();
        private int powerlessTicks = 0;

        public AnchorTracker(BlockEntity owner) {
            this.owner = owner;
        }

        public void restoreChunk(ChunkPos chunkPos) {
            forcedChunks.add(chunkPos);
        }

        public int getForcedChunkCount() {
            return forcedChunks.size();
        }

        public void tick(ServerLevel level, boolean formed, boolean gridOnline, Set<ChunkPos> desiredChunks) {
            if (owner.isRemoved() || !formed) {
                releaseAll(level);
                powerlessTicks = 0;
                return;
            }

            if (gridOnline) {
                powerlessTicks = 0;
                reconcile(level, desiredChunks);
                return;
            }

            // Mirror AE2 SpatialAnchorBlockEntity: 200-tick grace period on temporary power loss
            powerlessTicks++;
            if (powerlessTicks > POWERLESS_GRACE_TICKS) {
                releaseAll(level);
                powerlessTicks = 0;
            }
        }

        private void reconcile(ServerLevel level, Set<ChunkPos> desiredChunks) {
            BlockPos ownerPos = owner.getBlockPos();
            var it = forcedChunks.iterator();
            while (it.hasNext()) {
                ChunkPos existing = it.next();
                if (!desiredChunks.contains(existing)) {
                    INSTANCE.releaseChunk(level, ownerPos, existing);
                    it.remove();
                }
            }
            for (ChunkPos target : desiredChunks) {
                if (!forcedChunks.contains(target) && INSTANCE.forceChunk(level, ownerPos, target)) {
                    forcedChunks.add(target);
                }
            }
        }

        public void releaseAll(ServerLevel level) {
            if (forcedChunks.isEmpty()) {
                return;
            }
            BlockPos ownerPos = owner.getBlockPos();
            for (ChunkPos pos : forcedChunks) {
                INSTANCE.releaseChunk(level, ownerPos, pos);
            }
            forcedChunks.clear();
        }
    }

    public static void registerTicketControllers(RegisterTicketControllersEvent event) {
        event.register(INSTANCE.controller);
    }

    @EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
    public static final class GameBusEvents {
        @SubscribeEvent
        public static void onServerAboutToStart(ServerAboutToStartEvent event) {
            INSTANCE.running = true;
        }

        @SubscribeEvent
        public static void onServerStopping(ServerStoppingEvent event) {
            INSTANCE.running = false;
        }
    }
}
