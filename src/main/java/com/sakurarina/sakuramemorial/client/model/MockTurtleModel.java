package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.MockTurtleEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MockTurtleModel extends HierarchicalModel<MockTurtleEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mock_turtle"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftFront;
    private final ModelPart rightFront;
    private final ModelPart leftBack;
    private final ModelPart rightBack;

    public MockTurtleModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftFront = root.getChild("left_front");
        this.rightFront = root.getChild("right_front");
        this.leftBack = root.getChild("left_back");
        this.rightBack = root.getChild("right_back");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        // Domed emerald shell
        part.addOrReplaceChild("shell",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -9.0F, -6.0F, 12.0F, 6.0F, 12.0F)
                        .texOffs(0, 18).addBox(-4.5F, -11.0F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Calf belly
        part.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -3.5F, -5.0F, 10.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Gentle calf head + little horns & ears
        part.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 5.0F, 6.0F)
                        .texOffs(24, 42).addBox(-2.0F, -0.5F, -8.0F, 4.0F, 2.5F, 2.0F)
                        .texOffs(36, 32).addBox(-3.2F, -5.5F, -3.5F, 1.4F, 2.5F, 1.4F)
                        .texOffs(36, 32).addBox(1.8F, -5.5F, -3.5F, 1.4F, 2.5F, 1.4F)
                        .texOffs(0, 48).addBox(-5.5F, -2.0F, -3.0F, 2.5F, 1.5F, 2.0F)
                        .texOffs(0, 48).addBox(3.0F, -2.0F, -3.0F, 2.5F, 1.5F, 2.0F),
                PartPose.offset(0.0F, 18.5F, -5.5F));

        part.addOrReplaceChild("left_front",
                CubeListBuilder.create().texOffs(12, 48).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 3.5F, 4.0F),
                PartPose.offset(5.5F, 20.5F, -3.5F));
        part.addOrReplaceChild("right_front",
                CubeListBuilder.create().texOffs(12, 48).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 3.5F, 4.0F),
                PartPose.offset(-5.5F, 20.5F, -3.5F));
        part.addOrReplaceChild("left_back",
                CubeListBuilder.create().texOffs(26, 48).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 3.5F, 4.0F),
                PartPose.offset(5.0F, 20.5F, 4.0F));
        part.addOrReplaceChild("right_back",
                CubeListBuilder.create().texOffs(26, 48).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 3.5F, 4.0F),
                PartPose.offset(-5.0F, 20.5F, 4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MockTurtleEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) + 0.08F + Mth.sin(ageInTicks * 0.08F) * 0.04F;
        float swing = Mth.cos(limbSwing * 0.7F) * 0.45F * limbSwingAmount;
        this.leftFront.xRot = swing;
        this.rightBack.xRot = swing;
        this.rightFront.xRot = -swing;
        this.leftBack.xRot = -swing;
    }
}
