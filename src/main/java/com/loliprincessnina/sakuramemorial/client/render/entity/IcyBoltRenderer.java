package com.loliprincessnina.sakuramemorial.client.render.entity;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.entity.IcyBoltEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders {@link IcyBoltEntity} as a glowing, spinning 3D crystalline ice-qi orb/star.
 */
public class IcyBoltRenderer extends EntityRenderer<IcyBoltEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/icy_bolt.png");

    public IcyBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(IcyBoltEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, entity.getBbHeight() * 0.5F, 0.0F);

        float spin = (entity.tickCount + partialTicks) * 16.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        float r = 0.24F;
        int fullBright = LightTexture.FULL_BRIGHT;

        // Three orthogonal crossed crystalline quads for crisp 3D volume from every angle
        renderDoubleSidedQuad(poseStack, consumer, r, fullBright);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderDoubleSidedQuad(poseStack, consumer, r, fullBright);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        renderDoubleSidedQuad(poseStack, consumer, r * 0.92F, fullBright);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static void renderDoubleSidedQuad(PoseStack poseStack, VertexConsumer consumer, float r, int light) {
        PoseStack.Pose pose = poseStack.last();
        // Front
        consumer.addVertex(pose, -r, -r, 0.0F).setColor(255, 255, 255, 235).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, r, -r, 0.0F).setColor(255, 255, 255, 235).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, r, r, 0.0F).setColor(255, 255, 255, 235).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, -r, r, 0.0F).setColor(255, 255, 255, 235).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        // Back
        consumer.addVertex(pose, -r, r, 0.0F).setColor(255, 255, 255, 235).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
        consumer.addVertex(pose, r, r, 0.0F).setColor(255, 255, 255, 235).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
        consumer.addVertex(pose, r, -r, 0.0F).setColor(255, 255, 255, 235).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
        consumer.addVertex(pose, -r, -r, 0.0F).setColor(255, 255, 255, 235).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(IcyBoltEntity entity) {
        return TEXTURE;
    }
}
