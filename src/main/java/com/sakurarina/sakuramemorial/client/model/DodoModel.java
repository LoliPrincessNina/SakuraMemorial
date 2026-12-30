package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.DodoEntity;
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

public class DodoModel extends EntityModel<DodoEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "dodo"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftFoot;
    private final ModelPart rightFoot;

    public DodoModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftFoot = root.getChild("left_foot");
        this.rightFoot = root.getChild("right_foot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, 10.0F, -6.0F, 10.0F, 9.0F, 12.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 24)
                        .addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 11.0F, -5.0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create().texOffs(28, 24)
                        .addBox(-1.5F, -4.5F, -8.5F, 3.0F, 3.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(5.0F, 11.5F, -3.0F, 2.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-7.0F, 11.5F, -3.0F, 2.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(20, 40)
                        .addBox(-2.0F, 10.0F, 5.5F, 4.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("left_foot",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(2.4F, 19.0F, 0.0F));
        root.addOrReplaceChild("right_foot",
                CubeListBuilder.create().texOffs(36, 40)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-2.4F, 19.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(DodoEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float walk = Mth.cos(limbSwing * 0.85F) * 0.9F * limbSwingAmount;
        this.leftFoot.xRot = walk;
        this.rightFoot.xRot = -walk;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.root.render(poseStack, buffer, light, overlay, color);
    }
}
