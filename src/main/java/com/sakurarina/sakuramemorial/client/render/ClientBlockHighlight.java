package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalDouble;

/**
 * Through-wall (x-ray) world-space highlight box for locating Pattern Providers, Request Units,
 * and Quantum Crafters directly from the <b>Mnemosyne Omniterminal</b>.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ClientBlockHighlight {

    private static final RenderType XRAY_FILL = RenderType.create(
            "sakuramemorial_highlight_fill",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLE_STRIP,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .createCompositeState(false)
    );

    private static final RenderType XRAY_LINES = RenderType.create(
            "sakuramemorial_highlight_lines",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(3.0)))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .createCompositeState(false)
    );

    @Nullable
    private static BlockPos targetPos;
    @Nullable
    private static ResourceLocation targetDim;
    private static long expiresAtMs = 0L;

    private ClientBlockHighlight() {
    }

    public static void highlight(BlockPos pos, @Nullable ResourceLocation dimension, long durationMs) {
        targetPos = pos.immutable();
        targetDim = dimension;
        expiresAtMs = System.currentTimeMillis() + Math.max(1000L, durationMs);
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        if (targetPos == null || System.currentTimeMillis() > expiresAtMs) {
            targetPos = null;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || (targetDim != null && !mc.level.dimension().location().equals(targetDim))) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);

        float pulse = 0.65f + 0.35f * (float) Math.sin(System.currentTimeMillis() / 160.0);
        AABB box = new AABB(targetPos).inflate(0.025);

        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        LevelRenderer.addChainedFilledBoxVertices(
                pose, buf.getBuffer(XRAY_FILL),
                box.minX, box.minY, box.minZ,
                box.maxX, box.maxY, box.maxZ,
                1.0f, 0.55f, 0.85f, 0.25f * pulse
        );
        buf.endBatch(XRAY_FILL);

        LevelRenderer.renderLineBox(pose, buf.getBuffer(XRAY_LINES), box, 1.0f, 0.65f, 0.90f, pulse);
        buf.endBatch(XRAY_LINES);

        pose.popPose();
    }
}
