package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.event.CosmiliteOmniToolExtraEvents;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;

/**
 * Client-side flight inertia cancellation and Builder Wand / Angel Core wireframe preview
 * for {@link CosmiliteOmniToolItem}.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class CosmiliteOmniToolClientEvents {

    private CosmiliteOmniToolClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !player.getAbilities().flying) {
            return;
        }
        if (!CosmiliteOmniToolExtraEvents.hasCancelFlightInertiaTool(player)) {
            return;
        }
        if (Math.abs(player.xxa) < 1e-3F && Math.abs(player.zza) < 1e-3F) {
            Vec3 vel = player.getDeltaMovement();
            double nx = Math.abs(vel.x) < 0.01 ? 0.0 : vel.x * 0.2;
            double nz = Math.abs(vel.z) < 0.01 ? 0.0 : vel.z * 0.2;
            player.setDeltaMovement(nx, vel.y, nz);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.options.hideGui || player.isShiftKeyDown()) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof CosmiliteOmniToolItem)) {
            return;
        }
        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(held);
        if (!data.builderMode()) {
            return;
        }

        HitResult hit = mc.hitResult;
        List<BlockPos> targets;
        boolean isAngelPreview = false;

        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            int maxCount = Math.min(64, Math.max(1, data.chainLimit()));
            targets = CosmiliteOmniToolItem.collectBuilderExtendTargets(
                    level, player, blockHit.getBlockPos(), blockHit.getDirection(), maxCount);
        } else if (data.angelCore()) {
            BlockPos angelPos = CosmiliteOmniToolItem.computeAngelCoreTarget(level, player, player.getOffhandItem());
            if (angelPos == null) {
                return;
            }
            targets = List.of(angelPos);
            isAngelPreview = true;
        } else {
            return;
        }

        if (targets.isEmpty()) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        float phase = (Util.getMillis() % 1600L) / 1600.0F;
        float pulse = 0.5F + 0.5F * Mth.sin(phase * Mth.TWO_PI);

        // Builder Wand: luminous cyan-aqua; Angel Core: warm gold-sakura
        float r = isAngelPreview ? 1.0F : 0.35F;
        float g = isAngelPreview ? 0.80F : 0.90F;
        float b = isAngelPreview ? 0.92F : 1.0F;
        float fillAlpha = 0.12F + 0.06F * pulse;
        float lineAlpha = 0.78F + 0.20F * pulse;

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        VertexConsumer fillConsumer = bufferSource.getBuffer(RenderType.debugFilledBox());
        for (BlockPos pos : targets) {
            LevelRenderer.addChainedFilledBoxVertices(
                    poseStack, fillConsumer,
                    pos.getX() + 0.01, pos.getY() + 0.01, pos.getZ() + 0.01,
                    pos.getX() + 0.99, pos.getY() + 0.99, pos.getZ() + 0.99,
                    r, g, b, fillAlpha
            );
        }
        bufferSource.endBatch(RenderType.debugFilledBox());

        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        for (BlockPos pos : targets) {
            LevelRenderer.renderLineBox(
                    poseStack, lineConsumer,
                    pos.getX() - 0.004, pos.getY() - 0.004, pos.getZ() - 0.004,
                    pos.getX() + 1.004, pos.getY() + 1.004, pos.getZ() + 1.004,
                    r, g, b, lineAlpha
            );
        }
        bufferSource.endBatch(RenderType.lines());

        poseStack.popPose();
    }
}
