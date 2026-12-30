package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Client-side visual indicator for {@code sakura_wonderland_border_barrier}:
 * whenever the local player holds a {@link CosmiliteOmniToolItem} or a Border Barrier block item
 * in either hand, collects nearby barrier blocks sorted strictly <b>nearest-to-farthest</b>
 * and renders distance-faded pink-white wireframe cubes plus soft edge particles.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class SakuraWonderlandBarrierRenderer {

    private static final DustParticleOptions PINK_EDGE_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.89F), 0.72F);
    private static final DustParticleOptions WHITE_EDGE_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.96F, 0.99F), 0.65F);

    private static final List<BlockPos> CACHED_NEARBY_BARRIERS = new ArrayList<>();
    private static long lastScanTick = -1L;

    private SakuraWonderlandBarrierRenderer() {
    }

    private static boolean isHoldingRevealItem(Player player) {
        if (player == null) {
            return false;
        }
        return isRevealStack(player.getMainHandItem()) || isRevealStack(player.getOffhandItem());
    }

    private static boolean isRevealStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof CosmiliteOmniToolItem
                || item == ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.asItem();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.isPaused()) {
            CACHED_NEARBY_BARRIERS.clear();
            return;
        }
        if (!isHoldingRevealItem(player)) {
            if (!CACHED_NEARBY_BARRIERS.isEmpty()) {
                CACHED_NEARBY_BARRIERS.clear();
            }
            return;
        }

        long now = level.getGameTime();
        if (now - lastScanTick >= 4L || now < lastScanTick) {
            lastScanTick = now;
            rescanNearbyBarriers(level, player.blockPosition());
        }

        if (CACHED_NEARBY_BARRIERS.isEmpty()) {
            return;
        }

        int maxParticles = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getWonderlandBarrierMaxParticlesPerTick();
        if (maxParticles <= 0) {
            return;
        }
        RandomSource rand = level.random;
        int pool = Math.min(CACHED_NEARBY_BARRIERS.size(), 160);
        int baseBudget = Math.min(maxParticles, Math.max(pool, 20));
        int budget = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .scaleParticleCount(baseBudget, rand);
        for (int i = 0; i < budget; i++) {
            BlockPos bp = CACHED_NEARBY_BARRIERS.get(rand.nextInt(pool));
            spawnEdgeOutlineParticle(level, bp, rand);
        }
    }

    private static void rescanNearbyBarriers(Level level, BlockPos center) {
        int scanRadius = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getWonderlandBarrierScanRadius();
        int maxRendered = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getWonderlandBarrierMaxRendered();
        List<BlockPos> found = new ArrayList<>();
        Block barrier = ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - scanRadius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + scanRadius);
        int cx = center.getX();
        int cz = center.getZ();
        double maxDistSq = (double) scanRadius * (double) scanRadius;

        for (int y = minY; y <= maxY; y++) {
            for (int dx = -scanRadius; dx <= scanRadius; dx++) {
                for (int dz = -scanRadius; dz <= scanRadius; dz++) {
                    if (dx * dx + (y - center.getY()) * (y - center.getY()) + dz * dz > maxDistSq) {
                        continue;
                    }
                    cursor.set(cx + dx, y, cz + dz);
                    if (level.getBlockState(cursor).is(barrier)) {
                        found.add(cursor.immutable());
                    }
                }
            }
        }

        // Sort strictly from nearest to farthest from the player
        found.sort(Comparator.comparingDouble(bp -> bp.distSqr(center)));

        CACHED_NEARBY_BARRIERS.clear();
        int limit = Math.min(found.size(), maxRendered);
        for (int i = 0; i < limit; i++) {
            CACHED_NEARBY_BARRIERS.add(found.get(i));
        }
    }

    private static void spawnEdgeOutlineParticle(Level level, BlockPos pos, RandomSource rand) {
        int edge = rand.nextInt(12);
        double t = rand.nextDouble();
        double lx, ly, lz;
        switch (edge) {
            case 0 -> { lx = t; ly = 0.02; lz = 0.02; }
            case 1 -> { lx = t; ly = 0.02; lz = 0.98; }
            case 2 -> { lx = t; ly = 0.98; lz = 0.02; }
            case 3 -> { lx = t; ly = 0.98; lz = 0.98; }
            case 4 -> { lx = 0.02; ly = t; lz = 0.02; }
            case 5 -> { lx = 0.98; ly = t; lz = 0.02; }
            case 6 -> { lx = 0.02; ly = t; lz = 0.98; }
            case 7 -> { lx = 0.98; ly = t; lz = 0.98; }
            case 8 -> { lx = 0.02; ly = 0.02; lz = t; }
            case 9 -> { lx = 0.98; ly = 0.02; lz = t; }
            case 10 -> { lx = 0.02; ly = 0.98; lz = t; }
            default -> { lx = 0.98; ly = 0.98; lz = t; }
        }
        DustParticleOptions dust = rand.nextBoolean() ? PINK_EDGE_DUST : WHITE_EDGE_DUST;
        level.addParticle(dust, pos.getX() + lx, pos.getY() + ly, pos.getZ() + lz, 0.0, 0.0, 0.0);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        if (CACHED_NEARBY_BARRIERS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !isHoldingRevealItem(mc.player)) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineVc = bufferSource.getBuffer(RenderType.lines());

        int scanRadius = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .getWonderlandBarrierScanRadius();
        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        for (BlockPos bp : CACHED_NEARBY_BARRIERS) {
            double dist = Math.sqrt(bp.distToCenterSqr(cam.x, cam.y, cam.z));
            float fade = Mth.clamp(1.0F - (float) (dist / (scanRadius + 1.0)), 0.08F, 1.0F);
            LevelRenderer.renderLineBox(
                    poseStack, lineVc,
                    bp.getX() + 0.01, bp.getY() + 0.01, bp.getZ() + 0.01,
                    bp.getX() + 0.99, bp.getY() + 0.99, bp.getZ() + 0.99,
                    1.0F, 0.78F, 0.92F, 0.75F * fade
            );
        }
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }
}
