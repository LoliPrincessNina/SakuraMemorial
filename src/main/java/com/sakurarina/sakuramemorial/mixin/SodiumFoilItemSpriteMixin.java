package com.sakurarina.sakuramemorial.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Workaround for Sodium 0.8.x {@code ItemRendererMixin}: when an item has glint/foil
 * ({@code isFoil() == true} or enchanted), {@code VertexMultiConsumer} cannot be converted to a
 * Sodium {@code VertexBufferWriter}, so Sodium falls back to vanilla {@code renderQuadList}
 * and skips {@code SpriteUtil.INSTANCE.markSpriteActive(sprite)}. With Sodium's default
 * {@code animate_only_visible_textures = true}, every animated item with foil (such as
 * Hizakura Ingot, Ashes of Dream, Nexus Prism, Yuzakura Ingot, The Community, Essence of Shinra,
 * or enchanted animated weapons) freezes on frame 0 in inventories and JEI.
 */
@Mixin(ItemRenderer.class)
public abstract class SodiumFoilItemSpriteMixin {

    @Unique
    private static boolean sakuramemorial$sodiumChecked = false;
    @Unique
    private static Object sakuramemorial$spriteUtilInstance = null;
    @Unique
    private static MethodHandle sakuramemorial$markSpriteActive = null;

    @Unique
    private static void sakuramemorial$initSodiumBridge() {
        sakuramemorial$sodiumChecked = true;
        try {
            Class<?> spriteUtilClass = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            Field instField = spriteUtilClass.getField("INSTANCE");
            Object inst = instField.get(null);
            if (inst != null) {
                MethodHandle mh = MethodHandles.publicLookup().findVirtual(
                        spriteUtilClass,
                        "markSpriteActive",
                        MethodType.methodType(void.class, TextureAtlasSprite.class)
                );
                sakuramemorial$spriteUtilInstance = inst;
                sakuramemorial$markSpriteActive = mh.bindTo(inst);
            }
        } catch (Throwable ignored) {
            sakuramemorial$spriteUtilInstance = null;
            sakuramemorial$markSpriteActive = null;
        }
    }

    @Inject(method = "renderQuadList", at = @At("HEAD"))
    private void sakuramemorial$markFoilAnimatedSpritesActive(
            PoseStack poseStack,
            VertexConsumer buffer,
            List<BakedQuad> quads,
            ItemStack itemStack,
            int combinedLight,
            int combinedOverlay,
            CallbackInfo ci
    ) {
        if (!sakuramemorial$sodiumChecked) {
            sakuramemorial$initSodiumBridge();
        }
        MethodHandle mark = sakuramemorial$markSpriteActive;
        if (mark == null || quads == null || quads.isEmpty()) {
            return;
        }
        for (int i = 0, len = quads.size(); i < len; i++) {
            TextureAtlasSprite sprite = quads.get(i).getSprite();
            if (sprite != null) {
                try {
                    mark.invokeExact(sprite);
                } catch (Throwable ignored) {
                    sakuramemorial$markSpriteActive = null;
                    return;
                }
            }
        }
    }
}
