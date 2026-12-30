package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.ChessQueenModel;
import com.sakurarina.sakuramemorial.entity.RedQueenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RedQueenRenderer extends MobRenderer<RedQueenEntity, ChessQueenModel<RedQueenEntity>> {

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/wonderland/red_queen.png");

    public RedQueenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChessQueenModel<>(ctx.bakeLayer(ChessQueenModel.RED_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(RedQueenEntity entity) {
        return TEX;
    }
}
