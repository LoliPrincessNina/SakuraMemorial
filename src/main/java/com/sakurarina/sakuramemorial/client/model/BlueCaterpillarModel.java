package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.BlueCaterpillarEntity;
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
 * Custom 64×64 segmented sapphire Blue Caterpillar model.
 */
public class BlueCaterpillarModel extends EntityModel<BlueCaterpillarEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blue_caterpillar"), "main");

    private final ModelPart root;
    private final ModelPart segUpper;
    private final ModelPart head;
    private final ModelPart leftAntenna;
    private final ModelPart rightAntenna;

    public BlueCaterpillarModel(ModelPart root) {
        this.root = root;
        this.segUpper = root.getChild("seg_upper_torso");
        this.head = this.segUpper.getChild("head");
        this.leftAntenna = this.head.getChild("left_antenna");
        this.rightAntenna = this.head.getChild("right_antenna");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("seg_tail",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, 0.0F, 0.0F, 6.0F, 4.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 20.0F, 4.0F));

        root.addOrReplaceChild("seg_mid",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(-3.5F, 0.0F, -2.0F, 7.0F, 5.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 19.0F, 0.5F));

        root.addOrReplaceChild("seg_lower_torso",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-3.5F, -5.0F, -3.0F, 7.0F, 5.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 20.0F, -2.0F));

        PartDefinition segUpper = root.addOrReplaceChild("seg_upper_torso",
                CubeListBuilder.create()
                        .texOffs(26, 12)
                        .addBox(-3.5F, -6.0F, -3.0F, 7.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 15.0F, -2.5F));

        segUpper.addOrReplaceChild("arm_l1",
                CubeListBuilder.create()
                        .texOffs(0, 42)
                        .addBox(0.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.2F, -1.5F, -2.0F));

        segUpper.addOrReplaceChild("arm_r1",
                CubeListBuilder.create()
                        .texOffs(12, 42)
                        .addBox(-2.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.2F, -1.5F, -2.0F));

        segUpper.addOrReplaceChild("arm_l2",
                CubeListBuilder.create()
                        .texOffs(24, 42)
                        .addBox(0.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.2F, -4.0F, -2.0F));

        segUpper.addOrReplaceChild("arm_r2",
                CubeListBuilder.create()
                        .texOffs(36, 42)
                        .addBox(-2.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.2F, -4.0F, -2.0F));

        PartDefinition head = segUpper.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(-4.0F, -6.0F, -3.5F, 8.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -6.0F, -0.5F));

        head.addOrReplaceChild("left_antenna",
                CubeListBuilder.create()
                        .texOffs(32, 26)
                        .addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.2F, -5.8F, -1.0F, 0.25F, 0.0F, 0.35F));

        head.addOrReplaceChild("right_antenna",
                CubeListBuilder.create()
                        .texOffs(38, 26)
                        .addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.2F, -5.8F, -1.0F, 0.25F, 0.0F, -0.35F));

        head.addOrReplaceChild("hookah_pipe",
                CubeListBuilder.create()
                        .texOffs(48, 42)
                        .addBox(-0.5F, -1.0F, -3.0F, 1.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.5F, -2.5F, 0.65F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BlueCaterpillarEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.7F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.5F;

        float sway = Mth.sin(ageInTicks * 0.08F) * 0.06F;
        this.segUpper.xRot = sway;
        this.leftAntenna.zRot = 0.35F + Mth.sin(ageInTicks * 0.14F) * 0.1F;
        this.rightAntenna.zRot = -0.35F - Mth.sin(ageInTicks * 0.14F) * 0.1F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
