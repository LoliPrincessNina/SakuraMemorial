package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.DormouseEntity;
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

public class DormouseModel extends EntityModel<DormouseEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "dormouse"), "main");

    private final ModelPart root;
    private final ModelPart head;

    public DormouseModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.0F, 19.0F, -4.0F, 6.0F, 5.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 21.0F, -3.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(28, 16)
                        .addBox(1.5F, -5.5F, -2.0F, 3.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(28, 16)
                        .addBox(-4.5F, -5.5F, -2.0F, 3.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-0.5F, 22.0F, 4.0F, 1.0F, 1.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(DormouseEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.getAwakeTicks() > 0) {
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
            this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        } else {
            this.head.yRot = 0.0F;
            this.head.xRot = 0.25F + Mth.sin(ageInTicks * 0.07F) * 0.08F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.root.render(poseStack, buffer, light, overlay, color);
    }
}
