package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.ChessQueenModel;
import com.sakurarina.sakuramemorial.entity.WhiteQueenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class WhiteQueenRenderer extends MobRenderer<WhiteQueenEntity, ChessQueenModel<WhiteQueenEntity>> {

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/wonderland/white_queen.png");

    public WhiteQueenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChessQueenModel<>(ctx.bakeLayer(ChessQueenModel.WHITE_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(WhiteQueenEntity entity) {
        return TEX;
    }
}
