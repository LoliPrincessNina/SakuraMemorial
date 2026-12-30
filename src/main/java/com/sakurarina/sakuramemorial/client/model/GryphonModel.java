package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.GryphonEntity;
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

public class GryphonModel extends HierarchicalModel<GryphonEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "gryphon"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftFront;
    private final ModelPart rightFront;
    private final ModelPart leftBack;
    private final ModelPart rightBack;
    private final ModelPart tail;

    public GryphonModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.leftFront = root.getChild("left_front");
        this.rightFront = root.getChild("right_front");
        this.leftBack = root.getChild("left_back");
        this.rightBack = root.getChild("right_back");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        // Lion torso
        part.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 26).addBox(-4.5F, -4.0F, -7.0F, 9.0F, 7.0F, 14.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        // Eagle head, tufts & golden beak
        part.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -5.0F, -6.0F, 7.0F, 6.0F, 7.0F)
                        .texOffs(32, 0).addBox(-1.5F, -2.5F, -9.5F, 3.0F, 2.5F, 3.5F)
                        .texOffs(0, 14).addBox(-3.8F, -7.0F, -1.5F, 1.5F, 3.0F, 2.0F)
                        .texOffs(0, 14).addBox(2.3F, -7.0F, -1.5F, 1.5F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 10.0F, -7.0F));

        // Flapping feathered wings
        part.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(32, 32).addBox(0.0F, -0.5F, -3.5F, 9.0F, 1.5F, 8.0F),
                PartPose.offset(4.5F, 11.0F, -2.0F));
        part.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(32, 32).mirror().addBox(-9.0F, -0.5F, -3.5F, 9.0F, 1.5F, 8.0F),
                PartPose.offset(-4.5F, 11.0F, -2.0F));

        // 4 legs
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 48).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F);
        part.addOrReplaceChild("left_front", leg, PartPose.offset(3.0F, 17.0F, -5.0F));
        part.addOrReplaceChild("right_front", leg, PartPose.offset(-3.0F, 17.0F, -5.0F));
        part.addOrReplaceChild("left_back", leg, PartPose.offset(3.0F, 17.0F, 5.0F));
        part.addOrReplaceChild("right_back", leg, PartPose.offset(-3.0F, 17.0F, 5.0F));

        // Tufted tail
        part.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(16, 48).addBox(-0.8F, -0.8F, 0.0F, 1.6F, 1.6F, 8.0F)
                        .texOffs(32, 48).addBox(-1.5F, -1.5F, 7.5F, 3.0F, 3.0F, 2.5F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 7.0F, -0.45F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(GryphonEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float flap = entity.onGround()
                ? 0.22F + Mth.sin(ageInTicks * 0.1F) * 0.1F
                : Mth.sin(ageInTicks * 0.7F) * 0.65F;
        this.leftWing.zRot = -flap;
        this.rightWing.zRot = flap;
        float legSwing = Mth.cos(limbSwing * 0.75F) * 0.6F * limbSwingAmount;
        this.leftFront.xRot = legSwing;
        this.rightBack.xRot = legSwing;
        this.rightFront.xRot = -legSwing;
        this.leftBack.xRot = -legSwing;
        this.tail.yRot = Mth.sin(ageInTicks * 0.14F) * 0.25F;
    }
}
