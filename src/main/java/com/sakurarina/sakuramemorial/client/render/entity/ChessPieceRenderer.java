package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.ChessPieceModel;
import com.sakurarina.sakuramemorial.entity.ChessPieceEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ChessPieceRenderer extends MobRenderer<ChessPieceEntity, ChessPieceModel> {

    private static final ResourceLocation BLACK =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/chess_piece_black.png");
    private static final ResourceLocation WHITE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/chess_piece_white.png");

    public ChessPieceRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChessPieceModel(ctx.bakeLayer(ChessPieceModel.LAYER_LOCATION)), 0.48F);
    }

    @Override
    public ResourceLocation getTextureLocation(ChessPieceEntity entity) {
        return entity.isBlackSide() ? BLACK : WHITE;
    }
}
