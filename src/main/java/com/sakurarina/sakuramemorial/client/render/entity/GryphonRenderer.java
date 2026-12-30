package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.GryphonModel;
import com.sakurarina.sakuramemorial.entity.GryphonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GryphonRenderer extends MobRenderer<GryphonEntity, GryphonModel> {

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/wonderland/gryphon.png");

    public GryphonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GryphonModel(ctx.bakeLayer(GryphonModel.LAYER_LOCATION)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(GryphonEntity entity) {
        return TEX;
    }
}
