package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.MemorialStaffData;
import com.sakurarina.sakuramemorial.item.MemorialStaffItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
 * Renders a luminous wireframe &amp; translucent box preview around all blocks that will be
 * chain-harvested when holding a {@link MemorialStaffItem} with chain mode enabled and aiming
 * at a harvestable target block.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class MemorialStaffPreviewRenderer {

    // Soft Sakura-Violet glow (#E879F9 outer halo, #F9A8D4 inner luminous core)
    private static final float HALO_R = 0xE8 / 255.0F;
    private static final float HALO_G = 0x79 / 255.0F;
    private static final float HALO_B = 0xF9 / 255.0F;

    private static final float CORE_R = 0xF9 / 255.0F;
    private static final float CORE_G = 0xA8 / 255.0F;
    private static final float CORE_B = 0xD4 / 255.0F;

    @Nullable
    private static BlockPos cachedOrigin = null;
    @Nullable
    private static Block cachedBlock = null;
    private static int cachedLimit = -1;
    private static long cachedTickBucket = -1L;
    private static List<BlockPos> cachedTargets = List.of();

    private MemorialStaffPreviewRenderer() {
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

        boolean forceChain = Screen.hasControlDown();
        ItemStack staffStack = findHeldStaffForChainPreview(player, forceChain);
        if (staffStack.isEmpty() || !(staffStack.getItem() instanceof MemorialStaffItem staffItem)) {
            return;
        }

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos originPos = blockHit.getBlockPos();
        BlockState originState = level.getBlockState(originPos);
        if (!MemorialStaffItem.isClientHarvestableTarget(originState)) {
            return;
        }

        MemorialStaffData data = MemorialStaffItem.getData(staffStack);
        int desiredLimit = Mth.clamp(
                data.chainLimit(),
                MemorialStaffData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
        int effectiveLimit;
        if (player.getAbilities().instabuild) {
            effectiveLimit = desiredLimit;
        } else {
            int maxAffordable = (int) Math.floor((staffItem.getAECurrentPower(staffStack) + 1e-6) / MemorialStaffItem.USE_COST);
            if (maxAffordable <= 0) {
                return;
            }
            effectiveLimit = Math.min(desiredLimit, maxAffordable);
        }

        List<BlockPos> targets = getCachedTargets(level, originPos, originState.getBlock(), effectiveLimit);
        if (targets.isEmpty()) {
            return;
        }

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

    private static ItemStack findHeldStaffForChainPreview(Player player, boolean forceChain) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() instanceof MemorialStaffItem) {
            return (forceChain || MemorialStaffItem.getData(main).chainEnabled()) ? main : ItemStack.EMPTY;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof MemorialStaffItem) {
            return (forceChain || MemorialStaffItem.getData(off).chainEnabled()) ? off : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    private static List<BlockPos> getCachedTargets(
            Level level,
            BlockPos originPos,
            Block targetBlock,
            int effectiveLimit
    ) {
        long tickBucket = level.getGameTime() >> 1;
        if (tickBucket == cachedTickBucket
                && effectiveLimit == cachedLimit
                && targetBlock == cachedBlock
                && Objects.equals(originPos, cachedOrigin)) {
            return cachedTargets;
        }

        cachedOrigin = originPos.immutable();
        cachedBlock = targetBlock;
        cachedLimit = effectiveLimit;
        cachedTickBucket = tickBucket;
        cachedTargets = MemorialStaffItem.collectChainBlocks(level, originPos, targetBlock, effectiveLimit);
        return cachedTargets;
    }
}
