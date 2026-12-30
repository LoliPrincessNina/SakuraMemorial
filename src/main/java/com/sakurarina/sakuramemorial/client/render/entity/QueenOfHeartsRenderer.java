package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.QueenOfHeartsModel;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders {@link QueenOfHeartsEntity} using her custom 64×64 royal model.
 */
public class QueenOfHeartsRenderer extends MobRenderer<QueenOfHeartsEntity, QueenOfHeartsModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/queen_of_hearts.png");

    public QueenOfHeartsRenderer(EntityRendererProvider.Context context) {
        super(context, new QueenOfHeartsModel(context.bakeLayer(QueenOfHeartsModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    protected void scale(QueenOfHeartsEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.04F, 1.04F, 1.04F);
    }

    @Override
    public ResourceLocation getTextureLocation(QueenOfHeartsEntity entity) {
        return TEXTURE;
    }
}
