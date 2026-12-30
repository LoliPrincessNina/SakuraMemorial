package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.MarchHareEntity;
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

/**
 * Custom 64×64 lively March Hare model with wild asymmetrical long ears.
 */
public class MarchHareModel extends EntityModel<MarchHareEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "march_hare"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public MarchHareModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .addBox(-3.0F, -10.0F, -2.5F, 6.0F, 10.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(24, 14)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.0F, 2.2F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -10.0F, 0.0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(-2.0F, -3.0F, -4.8F, 4.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(38, 0)
                        .addBox(-1.0F, -10.0F, -0.5F, 2.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.6F, -5.5F, 0.0F, 0.12F, 0.0F, 0.34F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-1.0F, -10.0F, -0.5F, 2.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.6F, -5.5F, 0.0F, -0.18F, 0.0F, -0.22F));

        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(0.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(3.0F, -8.5F, 0.0F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(10, 32)
                        .addBox(-2.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-3.0F, -8.5F, 0.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(20, 32)
                        .addBox(-1.0F, 0.0F, -2.5F, 2.0F, 8.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(1.8F, 16.0F, 0.5F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(34, 32)
                        .addBox(-1.0F, 0.0F, -2.5F, 2.0F, 8.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-1.8F, 16.0F, 0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MarchHareEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float twitch = Mth.sin(ageInTicks * 0.22F) * 0.12F;
        this.leftEar.zRot = 0.34F + twitch;
        this.rightEar.zRot = -0.22F - twitch * 0.8F;

        float hop = Mth.sin(limbSwing * 0.9F) * limbSwingAmount;
        this.body.y = 16.0F - Math.abs(hop) * 1.4F;
        this.leftLeg.xRot = -hop * 1.0F;
        this.rightLeg.xRot = hop * 1.0F;
        this.leftArm.xRot = -0.5F + hop * 0.65F;
        this.rightArm.xRot = -0.5F - hop * 0.65F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
