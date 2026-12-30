package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.CardSoldierModel;
import com.sakurarina.sakuramemorial.entity.CardSoldierEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders {@link CardSoldierEntity} with suit-specific 64×64 textures (Heart, Spade, Diamond, Club).
 */
public class CardSoldierRenderer extends MobRenderer<CardSoldierEntity, CardSoldierModel> {

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_heart.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_spade.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_diamond.png"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/card_soldier_club.png")
    };

    public CardSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new CardSoldierModel(context.bakeLayer(CardSoldierModel.LAYER_LOCATION)), 0.42F);
    }

    @Override
    public ResourceLocation getTextureLocation(CardSoldierEntity entity) {
        return TEXTURES[Math.floorMod(entity.getSuit(), TEXTURES.length)];
    }
}
