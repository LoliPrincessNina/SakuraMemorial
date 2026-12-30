package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.MarchHareModel;
import com.sakurarina.sakuramemorial.entity.MarchHareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the lively {@link MarchHareEntity}.
 */
public class MarchHareRenderer extends MobRenderer<MarchHareEntity, MarchHareModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/march_hare.png");

    public MarchHareRenderer(EntityRendererProvider.Context context) {
        super(context, new MarchHareModel(context.bakeLayer(MarchHareModel.LAYER_LOCATION)), 0.38F);
    }

    @Override
    public ResourceLocation getTextureLocation(MarchHareEntity entity) {
        return TEXTURE;
    }
}
