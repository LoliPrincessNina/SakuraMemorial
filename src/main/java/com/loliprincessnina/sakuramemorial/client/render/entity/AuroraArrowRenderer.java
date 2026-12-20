package com.loliprincessnina.sakuramemorial.client.render.entity;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.entity.AuroraArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Standard arrow renderer for all four Aurora Bow projectile types using their dedicated textures.
 */
public class AuroraArrowRenderer<T extends AuroraArrowEntity> extends ArrowRenderer<T> {

    public static final ResourceLocation CRYSTAL_ARROW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/projectiles/crystal_arrow.png");
    public static final ResourceLocation EXPLOSIVE_ARROW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/projectiles/explosive_arrow.png");
    public static final ResourceLocation REBOUND_ARROW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/projectiles/rebound_arrow.png");

    private final ResourceLocation texture;

    public AuroraArrowRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}
