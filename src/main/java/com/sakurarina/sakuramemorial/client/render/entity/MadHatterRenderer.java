package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.MadHatterModel;
import com.sakurarina.sakuramemorial.entity.MadHatterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the {@link MadHatterEntity} with his oversized 10/6 top hat and teacup.
 */
public class MadHatterRenderer extends MobRenderer<MadHatterEntity, MadHatterModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/mad_hatter.png");

    public MadHatterRenderer(EntityRendererProvider.Context context) {
        super(context, new MadHatterModel(context.bakeLayer(MadHatterModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(MadHatterEntity entity) {
        return TEXTURE;
    }
}
