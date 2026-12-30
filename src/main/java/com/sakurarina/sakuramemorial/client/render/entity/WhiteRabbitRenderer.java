package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.WhiteRabbitModel;
import com.sakurarina.sakuramemorial.entity.WhiteRabbitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for the Alice in Wonderland {@link WhiteRabbitEntity}.
 */
public class WhiteRabbitRenderer extends MobRenderer<WhiteRabbitEntity, WhiteRabbitModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/white_rabbit.png");

    public WhiteRabbitRenderer(EntityRendererProvider.Context context) {
        super(context, new WhiteRabbitModel(context.bakeLayer(WhiteRabbitModel.LAYER_LOCATION)), 0.30F);
    }

    @Override
    public ResourceLocation getTextureLocation(WhiteRabbitEntity entity) {
        return TEXTURE;
    }
}
