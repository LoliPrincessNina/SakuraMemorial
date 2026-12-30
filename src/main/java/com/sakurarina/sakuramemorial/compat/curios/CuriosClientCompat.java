package com.sakurarina.sakuramemorial.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Client-only Curios renderer registration. Isolated from {@link CuriosCompat} so dedicated
 * servers with Curios installed never load client rendering classes.
 */
final class CuriosClientCompat {

    private CuriosClientCompat() {
    }

    static void registerRenderers() {
        CuriosRendererRegistry.register(ModBlocks.AUTHOR_FUMO.asItem(), AuthorFumoCurioRenderer::new);
    }

    private static final class AuthorFumoCurioRenderer implements ICurioRenderer {
        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack matrixStack,
                RenderLayerParent<T, M> renderLayerParent,
                MultiBufferSource renderTypeBuffer,
                int light,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            if (!slotContext.visible()) {
                return;
            }
            if (!(renderLayerParent.getModel() instanceof HeadedModel headed)) {
                return;
            }
            LivingEntity entity = slotContext.entity();
            matrixStack.pushPose();
            headed.getHead().translateAndRotate(matrixStack);
            CustomHeadLayer.translateToHead(matrixStack, false);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    entity,
                    stack,
                    ItemDisplayContext.HEAD,
                    false,
                    matrixStack,
                    renderTypeBuffer,
                    entity.level(),
                    light,
                    OverlayTexture.NO_OVERLAY,
                    entity.getId() + slotContext.index()
            );
            matrixStack.popPose();
        }
    }
}
