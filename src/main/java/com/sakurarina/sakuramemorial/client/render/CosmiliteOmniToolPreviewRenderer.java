package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.OmniToolChainShape;
import com.sakurarina.sakuramemorial.util.ChainMiningHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Renders a luminous cosmic cyan-violet wireframe &amp; translucent box preview around all blocks
 * that will be chain-mined when holding a {@link CosmiliteOmniToolItem} with chain mode enabled
 * or while holding {@code Ctrl}.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class CosmiliteOmniToolPreviewRenderer {

    // Cosmic Cyan-Violet glow (#4DEEEA inner core, #B266FF outer halo)
    private static final float HALO_R = 0xB2 / 255.0F;
    private static final float HALO_G = 0x66 / 255.0F;
    private static final float HALO_B = 0xFF / 255.0F;

    private static final float CORE_R = 0x4D / 255.0F;
    private static final float CORE_G = 0xEE / 255.0F;
    private static final float CORE_B = 0xEA / 255.0F;

    @Nullable
    private static BlockPos cachedOrigin = null;
    @Nullable
    private static Block cachedBlock = null;
    @Nullable
    private static OmniToolChainShape cachedShape = null;
    @Nullable
    private static Direction cachedFacing = null;
    private static int cachedPlayerFootY = Integer.MIN_VALUE;
    private static int cachedLimit = -1;
    private static int cachedAffordable = -1;
    private static boolean cachedDoChain = false;
    private static long cachedTickBucket = -1L;
    private static List<BlockPos> cachedTargets = List.of();
    private static int lastRenderedTargetCount = 0;

    private CosmiliteOmniToolPreviewRenderer() {
    }

    public static int getLastRenderedTargetCount() {
        return lastRenderedTargetCount;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        lastRenderedTargetCount = 0;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.options.hideGui) {
            return;
        }

        ItemStack toolStack = player.getMainHandItem();
        if (toolStack.isEmpty() || !(toolStack.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return;
        }

        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(toolStack);
        boolean forceChain = Screen.hasControlDown();
        if (!forceChain && !data.chainEnabled()) {
            return;
        }

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos originPos = blockHit.getBlockPos();
        BlockState originState = level.getBlockState(originPos);
        if (originState.isAir() || originState.getBlock() instanceof LiquidBlock
                || !omniTool.canMineBlockForPlayer(toolStack, originState, player)) {
            return;
        }

        int maxAffordable;
        if (player.getAbilities().instabuild) {
            maxAffordable = Integer.MAX_VALUE;
        } else {
            double cost = data.getMiningEnergyCost();
            maxAffordable = (int) Math.floor((omniTool.getAECurrentPower(toolStack) + 1e-6) / cost);
            if (maxAffordable <= 0) {
                return;
            }
        }

        List<BlockPos> targets = getCachedTargets(
                level, player, originPos, originState, toolStack, data, forceChain, maxAffordable
        );
        if (targets.isEmpty()) {
            return;
        }
        lastRenderedTargetCount = targets.size();

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        float phase = (Util.getMillis() % 1800L) / 1800.0F;
        float pulse = 0.5F + 0.5F * Mth.sin(phase * Mth.TWO_PI);

        float fillAlpha = 0.08F + 0.04F * pulse;
        float haloAlpha = 0.45F + 0.16F * pulse;
        float coreAlpha = 0.82F + 0.14F * pulse;

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        // 1. Soft translucent volumetric fill
        VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
        for (BlockPos pos : targets) {
            LevelRenderer.addChainedFilledBoxVertices(
                    poseStack, fillConsumer,
                    pos.getX() - 0.002, pos.getY() - 0.002, pos.getZ() - 0.002,
                    pos.getX() + 1.002, pos.getY() + 1.002, pos.getZ() + 1.002,
                    HALO_R, HALO_G, HALO_B, fillAlpha
            );
        }
        bufferSource.endBatch(RenderType.debugFilledBox());

        // 2. Dual-pass glowing wireframe outline
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        for (BlockPos pos : targets) {
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    pos.getX() - 0.006, pos.getY() - 0.006, pos.getZ() - 0.006,
                    pos.getX() + 1.006, pos.getY() + 1.006, pos.getZ() + 1.006,
                    HALO_R, HALO_G, HALO_B, haloAlpha
            );
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    pos.getX() - 0.0025, pos.getY() - 0.0025, pos.getZ() - 0.0025,
                    pos.getX() + 1.0025, pos.getY() + 1.0025, pos.getZ() + 1.0025,
                    CORE_R, CORE_G, CORE_B, coreAlpha
            );
        }
        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private static List<BlockPos> getCachedTargets(
            Level level,
            Player player,
            BlockPos originPos,
            BlockState originState,
            ItemStack toolStack,
            CosmiliteOmniToolData data,
            boolean forceChain,
            int maxAffordable
    ) {
        boolean doChain = forceChain || data.chainEnabled();
        Direction facing = player.getDirection();
        int footY = player.getBlockY();
        int effectiveLimit = Mth.clamp(data.chainLimit(), CosmiliteOmniToolData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
        long tickBucket = level.getGameTime() >> 1;

        if (tickBucket == cachedTickBucket
                && doChain == cachedDoChain
                && effectiveLimit == cachedLimit
                && maxAffordable == cachedAffordable
                && data.chainShape() == cachedShape
                && facing == cachedFacing
                && footY == cachedPlayerFootY
                && originState.getBlock() == cachedBlock
                && Objects.equals(originPos, cachedOrigin)) {
            return cachedTargets;
        }

        cachedOrigin = originPos.immutable();
        cachedBlock = originState.getBlock();
        cachedShape = data.chainShape();
        cachedFacing = facing;
        cachedPlayerFootY = footY;
        cachedLimit = effectiveLimit;
        cachedAffordable = maxAffordable;
        cachedDoChain = doChain;
        cachedTickBucket = tickBucket;
        cachedTargets = ChainMiningHelper.collectOmniToolTargets(
                level, player, originPos, originState, toolStack, data, forceChain, maxAffordable
        );
        return cachedTargets;
    }
}
