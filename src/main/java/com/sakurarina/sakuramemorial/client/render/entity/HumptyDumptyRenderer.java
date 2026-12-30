package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.HumptyDumptyModel;
import com.sakurarina.sakuramemorial.entity.HumptyDumptyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HumptyDumptyRenderer extends MobRenderer<HumptyDumptyEntity, HumptyDumptyModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/humpty_dumpty.png");

    public HumptyDumptyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumptyDumptyModel(ctx.bakeLayer(HumptyDumptyModel.LAYER_LOCATION)), 0.48F);
    }

    @Override
    public ResourceLocation getTextureLocation(HumptyDumptyEntity entity) {
        return TEXTURE;
    }
}
