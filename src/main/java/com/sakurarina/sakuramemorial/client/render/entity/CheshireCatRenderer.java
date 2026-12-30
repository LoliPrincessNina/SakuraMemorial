package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.CheshireCatModel;
import com.sakurarina.sakuramemorial.entity.CheshireCatEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Renders {@link CheshireCatEntity} with a 3-state vanishing illusion:
 * full body, translucent fading body, and floating luminous grin/eyes only.
 */
public class CheshireCatRenderer extends MobRenderer<CheshireCatEntity, CheshireCatModel> {

    private static final ResourceLocation BODY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/cheshire_cat.png");
    private static final ResourceLocation GRIN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/cheshire_cat_grin.png");

    public CheshireCatRenderer(EntityRendererProvider.Context context) {
        super(context, new CheshireCatModel(context.bakeLayer(CheshireCatModel.LAYER_LOCATION)), 0.35F);
        this.addLayer(new TranslucentFadeLayer(this));
        this.addLayer(new CheshireGrinLayer(this));
    }

    @Nullable
    @Override
    protected RenderType getRenderType(CheshireCatEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (entity.getVanishState() != CheshireCatEntity.STATE_VISIBLE) {
            return null;
        }
        return super.getRenderType(entity, bodyVisible, translucent, glowing);
    }

    @Override
    public ResourceLocation getTextureLocation(CheshireCatEntity entity) {
        return BODY_TEXTURE;
    }

    private static final class TranslucentFadeLayer extends RenderLayer<CheshireCatEntity, CheshireCatModel> {
        TranslucentFadeLayer(RenderLayerParent<CheshireCatEntity, CheshireCatModel> parent) {
            super(parent);
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                CheshireCatEntity entity,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            if (entity.getVanishState() != CheshireCatEntity.STATE_FADING) {
                return;
            }
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(BODY_TEXTURE));
            this.getParentModel().renderToBuffer(
                    poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 0x62FFFFFF);
        }
    }

    private static final class CheshireGrinLayer extends RenderLayer<CheshireCatEntity, CheshireCatModel> {
        CheshireGrinLayer(RenderLayerParent<CheshireCatEntity, CheshireCatModel> parent) {
            super(parent);
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                CheshireCatEntity entity,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            VertexConsumer vc = buffer.getBuffer(RenderType.eyes(GRIN_TEXTURE));
            this.getParentModel().renderGrinOnly(
                    poseStack, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
    }
}
