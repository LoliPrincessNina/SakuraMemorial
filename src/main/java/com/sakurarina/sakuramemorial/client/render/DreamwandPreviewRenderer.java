package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.item.DreamwandData;
import com.sakurarina.sakuramemorial.item.DreamwandItem;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Client-side holographic blueprint preview renderer for {@link DreamwandItem}:
 * <ul>
 * <li>Renders translucent ghost blocks for missing blueprint positions
 * (surface-culled for smooth FPS).</li>
 * <li>Hides already-correct blocks so players can see clearly inside large
 * multiblocks.</li>
 * <li>Highlights obstructing / mismatched non-air blocks with vivid pulsing red
 * boxes &amp; outlines.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class DreamwandPreviewRenderer {

    private record GhostEntry(BlockPos worldPos, BlockState state, float r, float g, float b) {
    }

    @Nullable
    private static ResourceKey<Level> cachedDim;
    @Nullable
    private static BlockPos cachedAnchor;
    @Nullable
    private static Direction cachedFacing;
    @Nullable
    private static DreamwandBlueprint cachedBlueprint;
    private static long cachedTickBucket = -1L;
    private static List<GhostEntry> cachedMissing = List.of();
    private static List<BlockPos> cachedConflicts = List.of();

    private DreamwandPreviewRenderer() {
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

        DreamwandData data = findActivePreviewData(player);
        if (data == null) {
            return;
        }
        GlobalPos bound = data.boundPos().get();
        if (!bound.dimension().equals(level.dimension())) {
            return;
        }
        BlockPos anchor = bound.pos();
        Direction facing = data.boundFacing().get();
        DreamwandBlueprint bpType = data.blueprint();

        rebuildCacheIfNeeded(level, anchor, facing, bpType);

        if (cachedMissing.isEmpty() && cachedConflicts.isEmpty()) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        double maxRenderDistSq = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getDreamwandPreviewRenderDistSq();
        float ghostAlpha = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getDreamwandGhostAlpha();

        // 1. Fast batched translucent holographic boxes (surface-culled, FULL structure
        // — zero 4096 cap!)
        if (!cachedMissing.isEmpty()) {
            VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
            for (GhostEntry ghost : cachedMissing) {
                if (ghost.worldPos.distToCenterSqr(cam.x, cam.y, cam.z) > maxRenderDistSq) {
                    continue;
                }
                float r = ghost.r > 0.01F || ghost.g > 0.01F || ghost.b > 0.01F ? ghost.r : 0.78F;
                float gr = ghost.r > 0.01F || ghost.g > 0.01F || ghost.b > 0.01F ? ghost.g : 0.62F;
                float b = ghost.r > 0.01F || ghost.g > 0.01F || ghost.b > 0.01F ? ghost.b : 0.92F;
                int x = ghost.worldPos.getX();
                int y = ghost.worldPos.getY();
                int z = ghost.worldPos.getZ();
                LevelRenderer.addChainedFilledBoxVertices(
                        poseStack, fillConsumer,
                        x + 0.02, y + 0.02, z + 0.02,
                        x + 0.98, y + 0.98, z + 0.98,
                        r, gr, b, ghostAlpha);
            }
            bufferSource.endBatch(RenderType.debugFilledBox());

            // Subtle sakura-cyan guide frame around missing controller slot so player knows
            // where to place it!
            BlockState anchorState = level.getBlockState(anchor);
            if (anchorState.isAir()) {
                VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
                LevelRenderer.renderLineBox(
                        poseStack, lines,
                        anchor.getX() - 0.01, anchor.getY() - 0.01, anchor.getZ() - 0.01,
                        anchor.getX() + 1.01, anchor.getY() + 1.01, anchor.getZ() + 1.01,
                        0.45F, 0.92F, 1.0F, 0.95F);
                bufferSource.endBatch(RenderType.lines());
            }
        }

        // 2. Vivid pulsing red conflict fill + crisp red wireframe outline
        if (!cachedConflicts.isEmpty()) {
            float phase = (Util.getMillis() % 1100L) / 1100.0F;
            float pulse = 0.5F + 0.5F * Mth.sin(phase * Mth.TWO_PI);
            float fillAlpha = 0.24F + 0.16F * pulse;
            float lineAlpha = 0.80F + 0.20F * pulse;

            VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
            for (BlockPos pos : cachedConflicts) {
                if (pos.distToCenterSqr(cam.x, cam.y, cam.z) > maxRenderDistSq) {
                    continue;
                }
                LevelRenderer.addChainedFilledBoxVertices(
                        poseStack, fillConsumer,
                        pos.getX() - 0.005, pos.getY() - 0.005, pos.getZ() - 0.005,
                        pos.getX() + 1.005, pos.getY() + 1.005, pos.getZ() + 1.005,
                        1.0F, 0.14F, 0.18F, fillAlpha);
            }
            bufferSource.endBatch(RenderType.debugFilledBox());

            VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
            for (BlockPos pos : cachedConflicts) {
                if (pos.distToCenterSqr(cam.x, cam.y, cam.z) > maxRenderDistSq) {
                    continue;
                }
                LevelRenderer.renderLineBox(
                        poseStack, lineConsumer,
                        pos.getX() - 0.008, pos.getY() - 0.008, pos.getZ() - 0.008,
                        pos.getX() + 1.008, pos.getY() + 1.008, pos.getZ() + 1.008,
                        1.0F, 0.10F, 0.16F, lineAlpha);
            }
            bufferSource.endBatch(RenderType.lines());
        }

        poseStack.popPose();
    }

    @Nullable
    private static DreamwandData findActivePreviewData(Player player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() instanceof DreamwandItem) {
            DreamwandData d = DreamwandItem.getData(main);
            if (d.hasBoundPreview()) {
                return d;
            }
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof DreamwandItem) {
            DreamwandData d = DreamwandItem.getData(off);
            if (d.hasBoundPreview()) {
                return d;
            }
        }
        return null;
    }

    private static void rebuildCacheIfNeeded(
            Level level,
            BlockPos anchor,
            Direction facing,
            DreamwandBlueprint bpType) {
        long tickBucket = level.getGameTime() / 10L;
        if (tickBucket == cachedTickBucket
                && bpType == cachedBlueprint
                && facing == cachedFacing
                && Objects.equals(anchor, cachedAnchor)
                && Objects.equals(level.dimension(), cachedDim)) {
            return;
        }
        cachedDim = level.dimension();
        cachedAnchor = anchor.immutable();
        cachedFacing = facing;
        cachedBlueprint = bpType;
        cachedTickBucket = tickBucket;

        MultiblockBlueprint bp = bpType.getBlueprint();
        if (bp == null) {
            cachedMissing = List.of();
            cachedConflicts = List.of();
            return;
        }

        List<GhostEntry> missing = new ArrayList<>();
        List<BlockPos> conflicts = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = anchor.getX();
        int oy = anchor.getY();
        int oz = anchor.getZ();

        for (MultiblockBlueprint.Entry entry : bp.getEntries()) {
            if (bpType.isFreeAccessRole(entry.role())) {
                continue;
            }
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            if (!level.isLoaded(cursor)) {
                continue;
            }
            BlockState actual = level.getBlockState(cursor);

            if (bpType.isRequiredAirRole(entry.role())) {
                if (!actual.isAir()) {
                    conflicts.add(cursor.immutable());
                }
                continue;
            }

            if (entry.matcher().matches(actual)) {
                // Already placed correctly -> hide preview to avoid obscuring view
                continue;
            }

            if (!actual.isAir()) {
                // Obstructing / mismatched non-air block -> vivid red conflict highlight
                conflicts.add(cursor.immutable());
                continue;
            }

            BlockState canonical = entry.matcher().canonicalState();
            if (canonical.isAir()) {
                continue;
            }
            BlockState rotated = MultiblockBlueprint.transformState(canonical, facing);
            MapColor mc = rotated.getMapColor(level, cursor);
            int rgb = mc.col;
            missing.add(new GhostEntry(
                    cursor.immutable(),
                    rotated,
                    ((rgb >> 16) & 0xFF) / 255.0F,
                    ((rgb >> 8) & 0xFF) / 255.0F,
                    (rgb & 0xFF) / 255.0F));
        }

        // Surface culling: hide completely enclosed interior missing blocks so large
        // multiblocks render smoothly
        java.util.HashSet<BlockPos> occupiedSet = new java.util.HashSet<>(missing.size() * 2);
        for (GhostEntry g : missing) {
            occupiedSet.add(g.worldPos);
        }
        List<GhostEntry> surface = new ArrayList<>(missing.size());
        BlockPos.MutableBlockPos nbr = new BlockPos.MutableBlockPos();
        for (GhostEntry g : missing) {
            boolean allCovered = true;
            for (Direction d : Direction.values()) {
                nbr.setWithOffset(g.worldPos, d);
                if (!occupiedSet.contains(nbr) && !level.getBlockState(nbr).isSolidRender(level, nbr)) {
                    allCovered = false;
                    break;
                }
            }
            if (!allCovered) {
                surface.add(g);
            }
        }

        cachedMissing = surface;
        cachedConflicts = conflicts;
    }
}
