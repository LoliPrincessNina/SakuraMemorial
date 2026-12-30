package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.QueenCardProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders {@link QueenCardProjectileEntity} as a spinning razor playing card.
 */
public class QueenCardProjectileRenderer extends EntityRenderer<QueenCardProjectileEntity> {

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_heart.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_spade.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_diamond.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_club.png")
    };

    public QueenCardProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            QueenCardProjectileEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() + (entity.tickCount + partialTick) * 32.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(72.0F));
        poseStack.scale(0.55F, 0.72F, 0.55F);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        PoseStack.Pose pose = poseStack.last();
        // UV maps to the flat front card face of card_soldier_*.png (2..12 / 64, 2..16 / 64)
        float u0 = 2.0F / 64.0F;
        float u1 = 12.0F / 64.0F;
        float v0 = 2.0F / 64.0F;
        float v1 = 16.0F / 64.0F;
        int fullLight = 0xF000F0;

        vc.addVertex(pose, -0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(pose, 0, 0, 1);
        vc.addVertex(pose, 0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(pose, 0, 0, 1);
        vc.addVertex(pose, 0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(pose, 0, 0, 1);
        vc.addVertex(pose, -0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255)
                .setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(pose, 0, 0, 1);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(QueenCardProjectileEntity entity) {
        return TEXTURES[Math.floorMod(entity.getSuit(), TEXTURES.length)];
    }
}
