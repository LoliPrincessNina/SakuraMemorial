package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.BlueCaterpillarModel;
import com.sakurarina.sakuramemorial.entity.BlueCaterpillarEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the philosophical {@link BlueCaterpillarEntity}.
 */
public class BlueCaterpillarRenderer extends MobRenderer<BlueCaterpillarEntity, BlueCaterpillarModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/blue_caterpillar.png");

    public BlueCaterpillarRenderer(EntityRendererProvider.Context context) {
        super(context, new BlueCaterpillarModel(context.bakeLayer(BlueCaterpillarModel.LAYER_LOCATION)), 0.48F);
    }

    @Override
    public ResourceLocation getTextureLocation(BlueCaterpillarEntity entity) {
        return TEXTURE;
    }
}
