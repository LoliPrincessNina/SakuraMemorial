package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.DormouseModel;
import com.sakurarina.sakuramemorial.entity.DormouseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DormouseRenderer extends MobRenderer<DormouseEntity, DormouseModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/dormouse.png");

    public DormouseRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DormouseModel(ctx.bakeLayer(DormouseModel.LAYER_LOCATION)), 0.28F);
    }

    @Override
    public ResourceLocation getTextureLocation(DormouseEntity entity) {
        return TEXTURE;
    }
}
