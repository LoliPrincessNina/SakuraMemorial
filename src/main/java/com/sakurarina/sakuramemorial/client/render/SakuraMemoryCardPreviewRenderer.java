package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardData;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem;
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
 * Renders a semi-transparent glowing Sakura Pink ({@code #F472B6}) wireframe preview
 * around all target machines that will be written when holding a configured
 * {@code sakura_memorial_card} and aiming at a compatible machine.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class SakuraMemoryCardPreviewRenderer {

    // #F472B6 (Sakura Pink)
    private static final float PINK_R = 0xF4 / 255.0F;
    private static final float PINK_G = 0x72 / 255.0F;
    private static final float PINK_B = 0xB6 / 255.0F;

    // Bright inner core highlight (#F9A8D4 / #F472B6 blend)
    private static final float CORE_R = 0xF9 / 255.0F;
    private static final float CORE_G = 0x94 / 255.0F;
    private static final float CORE_B = 0xC8 / 255.0F;

    @Nullable
    private static BlockPos cachedOrigin = null;
    private static boolean cachedDoChain = false;
    private static boolean cachedFuzzy = false;
    private static String cachedSourceMachine = "";
    private static int cachedLimit = -1;
    private static long cachedTickBucket = -1L;
    private static List<BlockPos> cachedTargets = List.of();

    private SakuraMemoryCardPreviewRenderer() {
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
        // Shift + Right-Click on a machine saves its config rather than writing config
        if (player.isShiftKeyDown()) {
            return;
        }

        ItemStack cardStack = findHeldConfiguredCard(player);
        if (cardStack.isEmpty()) {
            return;
        }

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos originPos = blockHit.getBlockPos();
        SakuraMemoryCardData data = SakuraMemoryCardItem.getData(cardStack);
        boolean forceChain = Screen.hasControlDown();
        List<BlockPos> targets = getCachedTargets(level, originPos, data, forceChain);
        if (targets.isEmpty()) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        float phase = (Util.getMillis() % 1800L) / 1800.0F;
        float pulse = 0.5F + 0.5F * Mth.sin(phase * Mth.TWO_PI);

        float fillAlpha = 0.08F + 0.04F * pulse;
        float haloAlpha = 0.42F + 0.16F * pulse;
        float coreAlpha = 0.80F + 0.15F * pulse;

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        // 1. Soft translucent sakura-pink volumetric face glow
        VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
        for (BlockPos pos : targets) {
            double minX = pos.getX() - 0.002;
            double minY = pos.getY() - 0.002;
            double minZ = pos.getZ() - 0.002;
            double maxX = pos.getX() + 1.002;
            double maxY = pos.getY() + 1.002;
            double maxZ = pos.getZ() + 1.002;
            LevelRenderer.addChainedFilledBoxVertices(
                    poseStack, fillConsumer,
                    minX, minY, minZ, maxX, maxY, maxZ,
                    PINK_R, PINK_G, PINK_B, fillAlpha
            );
        }
        bufferSource.endBatch(RenderType.debugFilledBox());

        // 2. Dual-pass glowing Sakura Pink (#F472B6) wireframe (outer soft halo + inner luminous edge)
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        for (BlockPos pos : targets) {
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    pos.getX() - 0.006, pos.getY() - 0.006, pos.getZ() - 0.006,
                    pos.getX() + 1.006, pos.getY() + 1.006, pos.getZ() + 1.006,
                    PINK_R, PINK_G, PINK_B, haloAlpha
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

    private static ItemStack findHeldConfiguredCard(Player player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() instanceof SakuraMemoryCardItem) {
            SakuraMemoryCardData data = SakuraMemoryCardItem.getData(main);
            return (data.hasConfig() && data.hasAnySyncOption()) ? main : ItemStack.EMPTY;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof SakuraMemoryCardItem) {
            SakuraMemoryCardData data = SakuraMemoryCardItem.getData(off);
            return (data.hasConfig() && data.hasAnySyncOption()) ? off : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    private static List<BlockPos> getCachedTargets(
            Level level,
            BlockPos originPos,
            SakuraMemoryCardData data,
            boolean forceChain
    ) {
        boolean doChain = forceChain || data.chainEnabled();
        boolean fuzzy = data.fuzzyMode();
        String sourceMachine = data.sourceMachineId();
        int limit = Mth.clamp(data.chainLimit(), SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
        long tickBucket = level.getGameTime() >> 1; // refresh every 2 ticks (~10 Hz) or immediately on target/key change

        if (tickBucket == cachedTickBucket
                && doChain == cachedDoChain
                && fuzzy == cachedFuzzy
                && limit == cachedLimit
                && Objects.equals(sourceMachine, cachedSourceMachine)
                && Objects.equals(originPos, cachedOrigin)) {
            return cachedTargets;
        }

        cachedOrigin = originPos.immutable();
        cachedDoChain = doChain;
        cachedFuzzy = fuzzy;
        cachedSourceMachine = sourceMachine;
        cachedLimit = limit;
        cachedTickBucket = tickBucket;
        cachedTargets = SakuraMemoryCardItem.collectTargetMachines(level, originPos, data, forceChain);
        return cachedTargets;
    }
}
