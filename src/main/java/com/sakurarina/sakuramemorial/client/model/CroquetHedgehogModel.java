package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.CroquetHedgehogEntity;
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

public class CroquetHedgehogModel extends EntityModel<CroquetHedgehogEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "croquet_hedgehog"), "main");

    private final ModelPart root;
    private final ModelPart ball;

    public CroquetHedgehogModel(ModelPart root) {
        this.root = root;
        this.ball = root.getChild("ball");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition ball = root.addOrReplaceChild("ball",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 21.0F, 0.0F));
        ball.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(0, 18)
                        .addBox(-2.0F, -1.0F, -6.5F, 4.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CroquetHedgehogEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.getRollTicks() > 0) {
            this.ball.xRot = ageInTicks * 0.75F;
        } else {
            this.ball.xRot = 0.0F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.root.render(poseStack, buffer, light, overlay, color);
    }
}
