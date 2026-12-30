package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.JabberwockModel;
import com.sakurarina.sakuramemorial.entity.JabberwockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class JabberwockRenderer extends MobRenderer<JabberwockEntity, JabberwockModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/jabberwock.png");

    public JabberwockRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new JabberwockModel(ctx.bakeLayer(JabberwockModel.LAYER_LOCATION)), 0.9F);
    }

    @Override
    protected void scale(JabberwockEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(JabberwockEntity entity) {
        return TEXTURE;
    }
}
