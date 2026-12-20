package com.loliprincessnina.sakuramemorial.client.render;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Dynamic item renderer for {@code sakuramemorial:filled} modules.
 * <ul>
 *     <li>No-NBT {@code filled}: falls back to the {@code blank} module base texture.</li>
 *     <li>13 mold-like {@code recipe_group}s: renders their dedicated redrawn mold baked model directly
 *         (no dynamic machine icon overlay).</li>
 *     <li>All other {@code recipe_group}s: renders the {@code blank} module base texture plus the
 *         corresponding machine/item icon dynamically centered and fitted inside the recessed cavity
 *         (following the {@code ae2ltpp} BEWLR compositing pattern).</li>
 * </ul>
 */
public final class SakuraModuleItemRenderer extends BlockEntityWithoutLevelRenderer {

    // Aligned to the central recessed area on 32x32 blank.png, leaving only ~1px clearance from the metallic border
    private static final float TARGET_CENTER_X = 0.50F;
    private static final float TARGET_CENTER_Y = 0.515625F;
    private static final float TARGET_CENTER_Z = 0.57F;
    private static final float TARGET_SCALE_3D = 0.625F;
    private static final float TARGET_SCALE_2D = 0.625F;
    private static final float TARGET_DEPTH_SCALE = 0.009F;

    private ItemStack blankStackCache;

    public SakuraModuleItemRenderer() {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels()
        );
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);

        // 1. Exception: 13 mold-like modules render their dedicated redrawn texture directly
        ModelResourceLocation moldModelLoc = ClientModuleIconResolver.resolveMoldModelLocation(group);
        if (moldModelLoc != null) {
            renderStandaloneModel(moldModelLoc, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        // 2. Render blank base (also serves as fallback when group == null)
        renderBase(poseStack, buffer, packedLight, packedOverlay);

        // 3. Dynamically overlay target machine/item icon for general filled modules
        if (group != null) {
            ItemStack target = ClientModuleIconResolver.resolveTargetIconStack(group);
            if (!target.isEmpty()) {
                renderTarget(target, poseStack, buffer, packedLight, packedOverlay);
            }
        }
    }

    private ItemStack getBlankStack() {
        if (blankStackCache == null || blankStackCache.isEmpty()) {
            blankStackCache = new ItemStack(ModItems.BLANK_MODULE.get());
        }
        return blankStackCache;
    }

    private void renderBase(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        Minecraft.getInstance().getItemRenderer().renderStatic(
                getBlankStack(),
                ItemDisplayContext.NONE,
                packedLight,
                packedOverlay,
                poseStack,
                buffer,
                null,
                0
        );
        poseStack.popPose();
    }

    private void renderStandaloneModel(
            ModelResourceLocation modelLocation,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel moldModel = mc.getModelManager().getModel(modelLocation);
        if (moldModel == mc.getModelManager().getMissingModel()) {
            renderBase(poseStack, buffer, packedLight, packedOverlay);
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        ItemRenderer itemRenderer = mc.getItemRenderer();
        itemRenderer.render(
                getBlankStack(),
                ItemDisplayContext.NONE,
                false,
                poseStack,
                buffer,
                packedLight,
                packedOverlay,
                moldModel
        );
        poseStack.popPose();
    }

    private static void renderTarget(
            ItemStack target,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel targetModel = itemRenderer.getModel(target, null, null, 0);
        float scale = (targetModel != null && targetModel.isGui3d()) ? TARGET_SCALE_3D : TARGET_SCALE_2D;

        poseStack.pushPose();
        poseStack.translate(TARGET_CENTER_X, TARGET_CENTER_Y, TARGET_CENTER_Z);
        poseStack.scale(scale, scale, TARGET_DEPTH_SCALE);
        itemRenderer.renderStatic(
                target,
                ItemDisplayContext.GUI,
                packedLight,
                packedOverlay,
                poseStack,
                buffer,
                null,
                0
        );
        poseStack.popPose();
    }
}
