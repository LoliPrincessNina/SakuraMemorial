package com.loliprincessnina.sakuramemorial.client.render.entity;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.client.model.IcyModel;
import com.loliprincessnina.sakuramemorial.entity.IcyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for {@link IcyEntity} using a 0.68x chibi scale (~0.70 blocks tall),
 * translucent crystal support, and an emissive glow layer for her forehead star crystal and eyes.
 */
public class IcyRenderer extends MobRenderer<IcyEntity, IcyModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/icy.png");
    private static final RenderType GLOW_RENDER_TYPE = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/icy_glow.png")
    );

    public IcyRenderer(EntityRendererProvider.Context context) {
        super(context, new IcyModel(context.bakeLayer(IcyModel.LAYER_LOCATION)), 0.26F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW_RENDER_TYPE;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(IcyEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(IcyEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.68F, 0.68F, 0.68F);
    }

    @Override
    protected int getBlockLightLevel(IcyEntity entity, BlockPos pos) {
        // Gentle luminous ice-spirit presence (like Allay)
        return Math.max(10, super.getBlockLightLevel(entity, pos));
    }
}
