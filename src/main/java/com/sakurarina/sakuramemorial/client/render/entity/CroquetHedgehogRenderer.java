package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.CroquetHedgehogModel;
import com.sakurarina.sakuramemorial.entity.CroquetHedgehogEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CroquetHedgehogRenderer extends MobRenderer<CroquetHedgehogEntity, CroquetHedgehogModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/croquet_hedgehog.png");

    public CroquetHedgehogRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CroquetHedgehogModel(ctx.bakeLayer(CroquetHedgehogModel.LAYER_LOCATION)), 0.30F);
    }

    @Override
    public ResourceLocation getTextureLocation(CroquetHedgehogEntity entity) {
        return TEXTURE;
    }
}
