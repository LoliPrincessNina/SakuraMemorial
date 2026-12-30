package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.CardSoldierEntity;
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
 * Custom 64×64 flat playing-card soldier model with halberd/paintbrush weapon.
 */
public class CardSoldierModel extends EntityModel<CardSoldierEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "card_soldier"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public CardSoldierModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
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
                        .texOffs(0, 0)
                        .addBox(-5.0F, -14.0F, -1.0F, 10.0F, 14.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(-3.0F, -6.0F, -2.5F, 6.0F, 6.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        head.addOrReplaceChild("helmet_crest",
                CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-1.0F, -9.5F, -3.0F, 2.0F, 4.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(0.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(5.0F, -10.0F, 0.0F));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(10, 18)
                        .addBox(-2.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-5.0F, -10.0F, 0.0F));

        rightArm.addOrReplaceChild("halberd_shaft",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-1.5F, -8.0F, -2.5F, 1.0F, 16.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        rightArm.addOrReplaceChild("halberd_tip",
                CubeListBuilder.create()
                        .texOffs(8, 32)
                        .addBox(-2.5F, -12.0F, -2.5F, 3.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(20, 18)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(2.4F, 16.0F, 0.0F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(34, 18)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-2.4F, 16.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CardSoldierEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.leftLeg.xRot = walk;
        this.rightLeg.xRot = -walk;
        this.leftArm.xRot = -walk * 0.6F;

        int paintTicks = entity.getPaintingTicks();
        if (paintTicks > 0) {
            this.rightArm.xRot = -1.25F + Mth.sin(ageInTicks * 0.85F) * 0.45F;
        } else {
            this.rightArm.xRot = -0.35F + walk * 0.4F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
