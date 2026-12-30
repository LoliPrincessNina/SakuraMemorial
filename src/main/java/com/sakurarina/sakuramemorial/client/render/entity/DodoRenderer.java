package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.DodoModel;
import com.sakurarina.sakuramemorial.entity.DodoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DodoRenderer extends MobRenderer<DodoEntity, DodoModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/dodo.png");

    public DodoRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DodoModel(ctx.bakeLayer(DodoModel.LAYER_LOCATION)), 0.44F);
    }

    @Override
    public ResourceLocation getTextureLocation(DodoEntity entity) {
        return TEXTURE;
    }
}
