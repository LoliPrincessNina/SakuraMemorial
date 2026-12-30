package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.block.MnemosyneLecternBlock;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.core.Direction;

/**
 * Renders a vanilla-lectern-style 3D open grimoire resting flush on the sloped reading desk of the
 * <b>Mnemosyne Reading Lectern</b>, matching {@link net.minecraft.client.renderer.blockentity.LecternRenderer}.
 */
public class MnemosyneLecternRenderer implements BlockEntityRenderer<MnemosyneAthenaeumUnitBlockEntity> {

    private final BookModel bookModel;

    public MnemosyneLecternRenderer(BlockEntityRendererProvider.Context ctx) {
        this.bookModel = new BookModel(ctx.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public void render(
            MnemosyneAthenaeumUnitBlockEntity be, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, int packedOverlay
    ) {
        if (ClientMultiblockShellRegistry.isHidden(be.getBlockPos())) {
            return;
        }
        Direction facing = be.getBlockState().hasProperty(MnemosyneLecternBlock.FACING)
                ? be.getBlockState().getValue(MnemosyneLecternBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0625F, 0.5F);
        float yRot = facing.getClockWise().toYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
        poseStack.translate(0.0F, -0.125F, 0.0F);
        this.bookModel.setupAnim(0.0F, 0.1F, 0.9F, 1.2F);
        VertexConsumer consumer = EnchantTableRenderer.BOOK_LOCATION.buffer(buffer, RenderType::entitySolid);
        this.bookModel.render(poseStack, consumer, packedLight, packedOverlay, -1);
        poseStack.popPose();
    }
}
