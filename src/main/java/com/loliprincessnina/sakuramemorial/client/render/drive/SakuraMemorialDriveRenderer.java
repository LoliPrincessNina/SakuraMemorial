package com.loliprincessnina.sakuramemorial.client.render.drive;

import appeng.api.storage.cells.CellState;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumMap;

/**
 * Full-bright BlockEntityRenderer for all 40 storage cell status LEDs across the 4 horizontal
 * faces of {@code sakura_memorial_drive}, matching AE2's {@code CellLedRenderer} colors and
 * powered/unpowered/blink behavior.
 */
public final class SakuraMemorialDriveRenderer implements BlockEntityRenderer<SakuraMemorialDriveBlockEntity> {

    private static final EnumMap<CellState, Vector3f> STATE_COLORS = new EnumMap<>(CellState.class);
    private static final Vector3f UNPOWERED_COLOR = new Vector3f(0.0f, 0.0f, 0.0f);
    private static final Vector3f BLINK_COLOR = new Vector3f(1.0f, 0.5f, 0.5f);

    static {
        for (CellState state : CellState.values()) {
            int rgb = state.getStateColor();
            STATE_COLORS.put(state, new Vector3f(
                    ((rgb >> 16) & 0xFF) / 255.0f,
                    ((rgb >> 8) & 0xFF) / 255.0f,
                    (rgb & 0xFF) / 255.0f
            ));
        }
    }

    // LED cuboid in slot-local coordinates (aligned with AE2's black LED pixel at x=4..5, y=0..1)
    private static final float L = 5.0f / 16.0f;
    private static final float R = 4.0f / 16.0f;
    private static final float T = 1.0f / 16.0f;
    private static final float B = -0.001f / 16.0f;
    private static final float FR = -0.002f / 16.0f;
    private static final float BA = 0.45f / 16.0f;

    private static final float[] LED_QUADS = {
            // Front Face
            R, T, FR, L, T, FR, L, B, FR, R, B, FR,
            // Left Face
            L, T, FR, L, T, BA, L, B, BA, L, B, FR,
            // Right Face
            R, T, BA, R, T, FR, R, B, FR, R, B, BA,
            // Top Face
            R, T, BA, L, T, BA, L, T, FR, R, T, FR,
            // Bottom Face
            R, B, FR, L, B, FR, L, B, BA, R, B, BA
    };

    private static final RenderType LED_RENDER_TYPE = RenderType.create(
            "sakura_memorial_drive_leds",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .createCompositeState(false)
    );

    public SakuraMemorialDriveRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            SakuraMemorialDriveBlockEntity drive,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int packedLight,
            int packedOverlay
    ) {
        Direction facing = drive.getBlockState().hasProperty(SakuraMemorialDriveBlock.FACING)
                ? drive.getBlockState().getValue(SakuraMemorialDriveBlock.FACING)
                : Direction.NORTH;
        int baseRotY = SakuraMemorialDriveBakedModel.rotYForFacing(facing);

        VertexConsumer buffer = buffers.getBuffer(LED_RENDER_TYPE);
        boolean powered = drive.isPowered();

        for (int face = 0; face < 4; face++) {
            int totalRotY = (baseRotY + face * 90) % 360;
            int slotOffset = face * 10;

            // Quick skip if this face has zero cells installed
            boolean anyOnFace = false;
            for (int i = 0; i < 10; i++) {
                if (drive.getCellStatus(slotOffset + i) != CellState.ABSENT) {
                    anyOnFace = true;
                    break;
                }
            }
            if (!anyOnFace) {
                continue;
            }

            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-totalRotY));
            poseStack.translate(-0.5, -0.5, -0.5);

            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 2; col++) {
                    int slot = slotOffset + row * 2 + col;
                    Vector3f color = resolveLedColor(drive, slot, powered);
                    if (color == null) {
                        continue;
                    }

                    poseStack.pushPose();
                    poseStack.translate(
                            SakuraMemorialDriveBakedModel.getSlotOriginX(col),
                            SakuraMemorialDriveBakedModel.getSlotOriginY(row),
                            SakuraMemorialDriveBakedModel.CELL_FRONT_Z
                    );
                    emitLedCuboid(buffer, poseStack.last().pose(), color);
                    poseStack.popPose();
                }
            }

            poseStack.popPose();
        }
    }

    @Nullable
    private static Vector3f resolveLedColor(SakuraMemorialDriveBlockEntity drive, int slot, boolean powered) {
        CellState state = drive.getCellStatus(slot);
        if (state == CellState.ABSENT) {
            return null;
        }
        if (!powered) {
            return UNPOWERED_COLOR;
        }
        Vector3f base = STATE_COLORS.get(state);
        if (base == null) {
            return UNPOWERED_COLOR;
        }
        if (drive.isCellBlinking(slot)) {
            long t = System.currentTimeMillis() % 200;
            float f = (t - 100) / 200.0f + 0.5f;
            f = f < 0.5f ? 4 * f * f * f : 1 - (float) Math.pow(-2 * f + 2, 3) / 2;
            Vector3f blended = new Vector3f(base);
            blended.lerp(BLINK_COLOR, f);
            return blended;
        }
        return base;
    }

    private static void emitLedCuboid(VertexConsumer buffer, Matrix4f pose, Vector3f color) {
        float r = color.x();
        float g = color.y();
        float b = color.z();
        for (int i = 0; i < LED_QUADS.length; i += 3) {
            buffer.addVertex(pose, LED_QUADS[i], LED_QUADS[i + 1], LED_QUADS[i + 2])
                    .setColor(r, g, b, 1.0f);
        }
    }
}
