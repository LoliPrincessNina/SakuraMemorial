package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockUnitSlotHelper;
import com.sakurarina.sakuramemorial.multiblock.MultiblockUnitSlotHelper.HeldUnitInfo;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Highlights replaceable multiblock unit slots in the world whenever the player holds
 * a multiblock unit (main hand or offhand).
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class MultiblockUnitSlotHighlightRenderer {

    private static final double MAX_SLOT_RENDER_DIST_SQ = 96.0 * 96.0;
    private static final int XRAY_GUIDE_THRESHOLD = 8;

    // Warm luminous gold/amber palette — high contrast across all 5 multiblock themes
    private static final float FILL_R = 1.00F;
    private static final float FILL_G = 0.78F;
    private static final float FILL_B = 0.22F;

    private static final float LINE_R = 1.00F;
    private static final float LINE_G = 0.90F;
    private static final float LINE_B = 0.45F;

    @Nullable
    private static ResourceKey<Level> cachedDim;
    @Nullable
    private static Block cachedHeldBlock;
    @Nullable
    private static ChunkPos cachedPlayerChunk;
    private static long cachedTickBucket = -1L;
    private static List<BlockPos> cachedTargets = List.of();

    private MultiblockUnitSlotHighlightRenderer() {
    }

    public static void invalidateCache() {
        cachedTickBucket = -1L;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.options.hideGui) {
            return;
        }

        HeldUnitInfo held = resolveHeldUnit(player);
        if (held == null) {
            return;
        }

        rebuildCacheIfNeeded(level, player, held);
        if (cachedTargets.isEmpty()) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        float phase = (Util.getMillis() % 1600L) / 1600.0F;
        float pulse = 0.5F + 0.5F * Mth.sin(phase * Mth.TWO_PI);
        float fillAlpha = 0.14F + 0.06F * pulse;
        float lineAlpha = 0.78F + 0.20F * pulse;

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        // 1. Soft glowing translucent fill on replaceable slots
        VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
        for (BlockPos pos : cachedTargets) {
            if (pos.distToCenterSqr(cam.x, cam.y, cam.z) > MAX_SLOT_RENDER_DIST_SQ) {
                continue;
            }
            LevelRenderer.addChainedFilledBoxVertices(
                    poseStack, fillConsumer,
                    pos.getX() - 0.004, pos.getY() - 0.004, pos.getZ() - 0.004,
                    pos.getX() + 1.004, pos.getY() + 1.004, pos.getZ() + 1.004,
                    FILL_R, FILL_G, FILL_B, fillAlpha
            );
        }
        bufferSource.endBatch(RenderType.debugFilledBox());

        // 2. Crisp luminous wireframe outline
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        for (BlockPos pos : cachedTargets) {
            if (pos.distToCenterSqr(cam.x, cam.y, cam.z) > MAX_SLOT_RENDER_DIST_SQ) {
                continue;
            }
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    pos.getX() - 0.006, pos.getY() - 0.006, pos.getZ() - 0.006,
                    pos.getX() + 1.006, pos.getY() + 1.006, pos.getZ() + 1.006,
                    LINE_R, LINE_G, LINE_B, lineAlpha
            );
        }
        bufferSource.endBatch(RenderType.lines());

        // 3. Subtle through-wall locator outline for rare/small slot sets (e.g. Apothic under Core, I/O, Core Func)
        if (cachedTargets.size() <= XRAY_GUIDE_THRESHOLD) {
            RenderSystem.disableDepthTest();
            VertexConsumer xrayLines = bufferSource.getBuffer(RenderType.lines());
            float xrayAlpha = 0.32F + 0.14F * pulse;
            for (BlockPos pos : cachedTargets) {
                if (pos.distToCenterSqr(cam.x, cam.y, cam.z) > MAX_SLOT_RENDER_DIST_SQ) {
                    continue;
                }
                LevelRenderer.renderLineBox(
                        poseStack, xrayLines,
                        pos.getX() - 0.008, pos.getY() - 0.008, pos.getZ() - 0.008,
                        pos.getX() + 1.008, pos.getY() + 1.008, pos.getZ() + 1.008,
                        LINE_R, LINE_G, LINE_B, xrayAlpha
                );
            }
            bufferSource.endBatch(RenderType.lines());
            RenderSystem.enableDepthTest();
        }

        poseStack.popPose();
    }

    @Nullable
    private static HeldUnitInfo resolveHeldUnit(Player player) {
        HeldUnitInfo main = MultiblockUnitSlotHelper.classifyStack(player.getMainHandItem());
        if (main != null) {
            return main;
        }
        return MultiblockUnitSlotHelper.classifyStack(player.getOffhandItem());
    }

    private static void rebuildCacheIfNeeded(Level level, Player player, HeldUnitInfo held) {
        long tickBucket = level.getGameTime() / 5L;
        ChunkPos playerChunk = player.chunkPosition();
        if (tickBucket == cachedTickBucket
                && held.block() == cachedHeldBlock
                && Objects.equals(playerChunk, cachedPlayerChunk)
                && Objects.equals(level.dimension(), cachedDim)) {
            return;
        }

        cachedDim = level.dimension();
        cachedHeldBlock = held.block();
        cachedPlayerChunk = playerChunk;
        cachedTickBucket = tickBucket;

        Block controllerBlock = held.blueprint().getControllerBlock();
        if (controllerBlock == null) {
            cachedTargets = List.of();
            return;
        }

        List<MultiblockBlueprint.Entry> allSlots = MultiblockUnitSlotHelper.getUnitSlotEntries(held.blueprint());
        if (allSlots.isEmpty()) {
            cachedTargets = List.of();
            return;
        }

        BlockState heldDefaultState = held.block().defaultBlockState();
        List<MultiblockBlueprint.Entry> matchingSlots = new ArrayList<>();
        for (MultiblockBlueprint.Entry entry : allSlots) {
            if (entry.matcher().matches(heldDefaultState)) {
                matchingSlots.add(entry);
            }
        }
        if (matchingSlots.isEmpty()) {
            cachedTargets = List.of();
            return;
        }

        List<BlockPos> targets = new ArrayList<>();
        Set<BlockPos> dedup = new HashSet<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerCx = playerChunk.x;
        int centerCz = playerChunk.z;
        for (int cx = centerCx - MultiblockUnitSlotHelper.CHUNK_SCAN_RADIUS;
             cx <= centerCx + MultiblockUnitSlotHelper.CHUNK_SCAN_RADIUS; cx++) {
            for (int cz = centerCz - MultiblockUnitSlotHelper.CHUNK_SCAN_RADIUS;
                 cz <= centerCz + MultiblockUnitSlotHelper.CHUNK_SCAN_RADIUS; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockState ctrlState = be.getBlockState();
                    if (!ctrlState.is(controllerBlock)) {
                        continue;
                    }
                    BlockPos ctrlPos = be.getBlockPos();
                    if (ctrlPos.distToCenterSqr(player.getX(), player.getY(), player.getZ())
                            > MultiblockUnitSlotHelper.MAX_CONTROLLER_DIST_SQ) {
                        continue;
                    }
                    Direction facing = DreamwandBlueprint.getControllerFacing(ctrlState);
                    int ox = ctrlPos.getX();
                    int oy = ctrlPos.getY();
                    int oz = ctrlPos.getZ();

                    for (MultiblockBlueprint.Entry entry : matchingSlots) {
                        MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                        if (!level.isLoaded(cursor)) {
                            continue;
                        }
                        BlockState actual = level.getBlockState(cursor);
                        if (MultiblockUnitSlotHelper.isReplaceableForHighlight(actual, entry, held)) {
                            BlockPos immutable = cursor.immutable();
                            if (dedup.add(immutable)) {
                                targets.add(immutable);
                            }
                        }
                    }
                }
            }
        }

        cachedTargets = targets;
    }
}
