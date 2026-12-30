package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.CheshireCatEntity;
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
 * Custom 64×64 grinning striped Cheshire Cat model.
 */
public class CheshireCatModel extends EntityModel<CheshireCatEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "cheshire_cat"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tailBase;
    private final ModelPart tailTip;
    private final ModelPart legFL;
    private final ModelPart legFR;
    private final ModelPart legBL;
    private final ModelPart legBR;

    public CheshireCatModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tailBase = root.getChild("tail_base");
        this.tailTip = this.tailBase.getChild("tail_tip");
        this.legFL = root.getChild("leg_fl");
        this.legFR = root.getChild("leg_fr");
        this.legBL = root.getChild("leg_bl");
        this.legBR = root.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -4.0F, -5.0F, 8.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 16.0F, -5.0F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(2.4F, -3.8F, -1.5F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-2.4F, -3.8F, -1.5F));

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-3.0F, -2.5F, -5.5F, 6.0F, 5.0F, 11.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 17.0F, 0.5F));

        PartDefinition tailBase = root.addOrReplaceChild("tail_base",
                CubeListBuilder.create()
                        .texOffs(0, 34)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 16.2F, 5.5F, 0.55F, 0.0F, 0.0F));

        tailBase.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(18, 34)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.65F, 0.0F, 0.0F));

        root.addOrReplaceChild("leg_fl",
                CubeListBuilder.create()
                        .texOffs(0, 44)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(2.0F, 19.0F, -3.2F));

        root.addOrReplaceChild("leg_fr",
                CubeListBuilder.create()
                        .texOffs(10, 44)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-2.0F, 19.0F, -3.2F));

        root.addOrReplaceChild("leg_bl",
                CubeListBuilder.create()
                        .texOffs(20, 44)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(2.0F, 19.0F, 4.0F));

        root.addOrReplaceChild("leg_br",
                CubeListBuilder.create()
                        .texOffs(30, 44)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-2.0F, 19.0F, 4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CheshireCatEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.legFL.xRot = walk;
        this.legBR.xRot = walk;
        this.legFR.xRot = -walk;
        this.legBL.xRot = -walk;

        this.tailBase.yRot = Mth.sin(ageInTicks * 0.12F) * 0.25F;
        this.tailTip.yRot = Mth.cos(ageInTicks * 0.14F) * 0.35F;
    }

    public void renderGrinOnly(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
