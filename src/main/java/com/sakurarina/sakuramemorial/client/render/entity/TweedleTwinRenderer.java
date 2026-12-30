package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.TweedleTwinModel;
import com.sakurarina.sakuramemorial.entity.TweedleTwinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TweedleTwinRenderer extends MobRenderer<TweedleTwinEntity, TweedleTwinModel> {

    private static final ResourceLocation DUM =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/tweedledum.png");
    private static final ResourceLocation DEE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/tweedledee.png");

    public TweedleTwinRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new TweedleTwinModel(ctx.bakeLayer(TweedleTwinModel.LAYER_LOCATION)), 0.48F);
    }

    @Override
    public ResourceLocation getTextureLocation(TweedleTwinEntity entity) {
        return entity.isDee() ? DEE : DUM;
    }
}
