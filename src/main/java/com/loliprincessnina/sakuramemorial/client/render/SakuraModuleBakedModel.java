package com.loliprincessnina.sakuramemorial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Wraps the baked item model for {@code sakuramemorial:filled_module} so Minecraft delegates
 * rendering to {@link SakuraModuleItemRenderer} via {@code IClientItemExtensions},
 * while preserving the delegate model's item transforms (inventory, hand, ground, JEI).
 */
public final class SakuraModuleBakedModel extends BakedModelWrapper<BakedModel> {

    public SakuraModuleBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext cameraTransformType, PoseStack poseStack, boolean applyLeftHandTransform) {
        originalModel.applyTransform(cameraTransformType, poseStack, applyLeftHandTransform);
        return this;
    }
}
