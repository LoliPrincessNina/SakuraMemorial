package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.WhiteRabbitEntity;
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
 * Custom 64×64 entity model for the Alice in Wonderland {@link WhiteRabbitEntity}:
 * snow-white rabbit in a royal crimson-and-gold waistcoat &amp; bow tie holding a golden pocket watch.
 * Smoothly switches between an upright polite butler stance inside a formed Sakura Wonderland
 * and a quadruped hopping stance outside.
 */
public class WhiteRabbitModel extends EntityModel<WhiteRabbitEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "white_rabbit"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tail;
    private final ModelPart pocketWatch;

    public WhiteRabbitModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.pocketWatch = this.body.getChild("pocket_watch");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Waistcoat-clad torso
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-3.0F, -7.0F, -2.5F, 6.0F, 7.0F, 5.0F, CubeDeformation.NONE)
                        // White ruffled collar / bow tie bump
                        .texOffs(22, 16)
                        .addBox(-2.0F, -7.5F, -2.8F, 4.0F, 1.5F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 19.0F, 0.0F));

        // Fluffy tail
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(24, 24)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 2.5F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -1.5F, 2.2F));

        // Head
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -5.0F, -3.5F, 6.0F, 5.0F, 5.5F, CubeDeformation.NONE)
                        // Snout & nose
                        .texOffs(24, 0)
                        .addBox(-1.5F, -2.2F, -4.5F, 3.0F, 2.0F, 1.5F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -7.0F, -0.2F));

        // Tall ears with sakura-pink inner lining
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-1.0F, -6.5F, -0.5F, 2.0F, 7.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.6F, -4.6F, -0.3F, -0.08F, -0.1F, 0.14F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(44, 0)
                        .addBox(-1.0F, -6.5F, -0.5F, 2.0F, 7.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.6F, -4.6F, -0.3F, -0.08F, 0.1F, -0.14F));

        // Forepaws / arms
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 30)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(3.5F, -5.5F, -0.5F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(10, 30)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-3.5F, -5.5F, -0.5F));

        // Golden Pocket Watch
        body.addOrReplaceChild("pocket_watch",
                CubeListBuilder.create()
                        .texOffs(32, 16)
                        .addBox(-1.5F, -1.5F, -0.75F, 3.0F, 3.0F, 1.2F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -3.2F, -3.4F));

        // Hind legs
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(20, 32)
                        .addBox(-1.2F, 0.0F, -2.5F, 2.4F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(1.8F, 19.0F, 0.5F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(34, 32)
                        .addBox(-1.2F, 0.0F, -2.5F, 2.4F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-1.8F, 19.0F, 0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(WhiteRabbitEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float earTwitch = Mth.sin(ageInTicks * 0.14F) * 0.05F;
        this.leftEar.xRot = -0.08F + earTwitch;
        this.rightEar.xRot = -0.08F - earTwitch * 0.6F;

        if (entity.isPoliteStanding()) {
            // Upright polite butler stance: tall body, paws folded gently around golden pocket watch
            this.body.xRot = 0.0F;
            this.body.y = 19.0F + Mth.sin(ageInTicks * 0.08F) * 0.12F;
            this.leftArm.xRot = -0.85F;
            this.leftArm.zRot = 0.35F;
            this.rightArm.xRot = -0.85F;
            this.rightArm.zRot = -0.35F;
            this.leftLeg.xRot = 0.0F;
            this.rightLeg.xRot = 0.0F;
            this.pocketWatch.visible = true;
            this.pocketWatch.xRot = -0.15F;
            this.pocketWatch.y = -3.2F + Mth.sin(ageInTicks * 0.08F) * 0.15F;
            this.tail.xRot = 0.1F;
        } else {
            // Frantic running/hopping rabbit stance
            float hop = Mth.sin(limbSwing * 0.9F) * limbSwingAmount;
            this.body.xRot = 0.42F + Math.abs(hop) * 0.15F;
            this.body.y = 20.0F - Math.abs(hop) * 1.4F;
            this.head.xRot -= 0.35F;
            this.leftArm.xRot = -0.4F + hop * 0.9F;
            this.leftArm.zRot = 0.0F;
            this.rightArm.xRot = -0.4F - hop * 0.9F;
            this.rightArm.zRot = 0.0F;
            this.leftLeg.xRot = -hop * 1.15F;
            this.rightLeg.xRot = hop * 1.15F;
            this.pocketWatch.visible = true;
            this.pocketWatch.xRot = -0.42F + hop * 0.25F;
            this.pocketWatch.y = -3.0F;
            this.tail.xRot = -0.25F + hop * 0.2F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
