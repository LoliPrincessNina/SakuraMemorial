package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.MadHatterEntity;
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
 * Custom 64×64 Mad Hatter model with oversized tall 10/6 top hat and porcelain teacup.
 */
public class MadHatterModel extends EntityModel<MadHatterEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mad_hatter"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public MadHatterModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        head.addOrReplaceChild("hat_brim",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-6.0F, -8.5F, -6.0F, 12.0F, 1.0F, 12.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("hat_crown",
                CubeListBuilder.create()
                        .texOffs(0, 30)
                        .addBox(-4.0F, -18.5F, -4.0F, 8.0F, 10.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("hat_card",
                CubeListBuilder.create()
                        .texOffs(50, 16)
                        .addBox(4.0F, -13.0F, -1.5F, 1.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(32, 30)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 10.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        body.addOrReplaceChild("bow_tie",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-3.0F, 0.5F, -2.6F, 6.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(4.0F, 5.0F, 0.0F));

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(12, 49)
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-4.0F, 5.0F, 0.0F));

        rightArm.addOrReplaceChild("teacup",
                CubeListBuilder.create()
                        .texOffs(48, 49)
                        .addBox(-3.0F, 7.0F, -4.5F, 3.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(24, 49)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(1.8F, 14.0F, 0.0F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(36, 49)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-1.8F, 14.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MadHatterEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.6662F) * 0.9F * limbSwingAmount;
        this.leftLeg.xRot = walk;
        this.rightLeg.xRot = -walk;
        this.leftArm.xRot = -walk * 0.6F;

        if (entity.getToastTicks() > 0) {
            this.rightArm.xRot = -1.6F + Mth.sin(ageInTicks * 0.35F) * 0.15F;
            this.head.zRot = Mth.sin(ageInTicks * 0.25F) * 0.12F;
        } else {
            this.rightArm.xRot = -0.55F + Mth.sin(ageInTicks * 0.06F) * 0.08F;
            this.head.zRot = 0.0F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
