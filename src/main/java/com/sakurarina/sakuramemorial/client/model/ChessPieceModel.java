package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.ChessPieceEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ChessPieceModel extends EntityModel<ChessPieceEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "chess_piece"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public ChessPieceModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("base",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, 20.0F, -5.0F, 10.0F, 4.0F, 10.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-4.0F, 8.0F, -4.0F, 8.0F, 12.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        head.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(16, 38)
                        .addBox(-4.0F, -13.0F, -3.0F, 8.0F, 6.0F, 6.0F, new CubeDeformation(-0.5F)),
                PartPose.ZERO);
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 38)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(4.0F, 9.0F, 0.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 38)
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-4.0F, 9.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ChessPieceEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float sw = Mth.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount;
        this.leftArm.xRot = sw;
        this.rightArm.xRot = -sw;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.root.render(poseStack, buffer, light, overlay, color);
    }
}
