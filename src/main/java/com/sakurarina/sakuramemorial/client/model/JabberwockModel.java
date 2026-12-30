package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.JabberwockEntity;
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

public class JabberwockModel extends EntityModel<JabberwockEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "jabberwock"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart tail;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public JabberwockModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftWing = this.body.getChild("left_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.tail = this.body.getChild("tail");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-5.0F, -12.0F, -4.0F, 10.0F, 12.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -12.0F, -1.0F));
        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.0F, -4.0F, -9.0F, 6.0F, 4.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create().texOffs(54, 0)
                        .addBox(2.0F, -12.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create().texOffs(54, 0)
                        .addBox(-4.0F, -12.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(36, 16)
                        .addBox(0.0F, -5.0F, 0.0F, 12.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(5.0F, -8.0F, 3.0F));
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(36, 16).mirror()
                        .addBox(-12.0F, -5.0F, 0.0F, 12.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-5.0F, -8.0F, 3.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 36)
                        .addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 14.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.0F, 4.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(36, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(3.2F, 14.0F, 0.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(36, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-3.2F, 14.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(JabberwockEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float flap = Mth.sin(ageInTicks * 0.22F) * 0.45F;
        this.leftWing.yRot = -0.35F + flap;
        this.rightWing.yRot = 0.35F - flap;
        this.tail.yRot = Mth.cos(ageInTicks * 0.14F) * 0.3F;
        float walk = Mth.cos(limbSwing * 0.6662F) * 0.9F * limbSwingAmount;
        this.leftLeg.xRot = walk;
        this.rightLeg.xRot = -walk;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.root.render(poseStack, buffer, light, overlay, color);
    }
}
