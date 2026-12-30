package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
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
 * Custom 64×64 royal ballgown &amp; heart-scepter model for {@link QueenOfHeartsEntity}.
 * UVs match {@code generate_wonderland_phase3_textures.py} exactly.
 */
public class QueenOfHeartsModel extends EntityModel<QueenOfHeartsEntity> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "queen_of_hearts"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart skirt;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public QueenOfHeartsModel(ModelPart root) {
        this.root = root;
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Lower bell-shaped royal ballgown skirt (Y = 10..24)
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-6.0F, 0.0F, -5.0F, 12.0F, 14.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 10.0F, 0.0F));

        // Corset bodice (Y = 0..10)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 10.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // High Victorian ruffled collar
        body.addOrReplaceChild("collar",
                CubeListBuilder.create()
                        .texOffs(28, 16)
                        .addBox(-5.0F, -5.0F, 2.0F, 10.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Head & sovereign crown (Y = -12.5..0)
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-4.0F, -12.5F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);

        // Arms
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(44, 32)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(4.0F, 1.0F, 0.0F));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(44, 46)
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-4.0F, 1.0F, 0.0F));

        // Heart Scepter held in right hand
        rightArm.addOrReplaceChild("scepter_shaft",
                CubeListBuilder.create()
                        .texOffs(56, 16)
                        .addBox(-2.0F, -6.0F, -3.5F, 1.0F, 16.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        rightArm.addOrReplaceChild("scepter_head",
                CubeListBuilder.create()
                        .texOffs(56, 34)
                        .addBox(-3.0F, -10.0F, -3.5F, 3.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(QueenOfHeartsEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float hover = Mth.sin(ageInTicks * 0.10F) * 0.45F;
        this.body.y = hover;
        this.skirt.y = 10.0F + hover * 0.65F;
        this.skirt.yRot = Mth.sin(limbSwing * 0.5F) * 0.12F * limbSwingAmount;

        int cast = entity.getCastingState();
        if (cast == 3) {
            // Royal Guillotine execution charge — scepter raised high
            this.rightArm.xRot = -2.45F + Mth.sin(ageInTicks * 0.7F) * 0.15F;
            this.leftArm.xRot = -1.65F;
        } else if (cast == 1 || cast == 2 || cast == 4) {
            this.rightArm.xRot = -1.35F + Mth.cos(ageInTicks * 0.45F) * 0.35F;
            this.leftArm.xRot = -0.85F - Mth.sin(ageInTicks * 0.45F) * 0.25F;
        } else {
            float sway = Mth.cos(limbSwing * 0.6662F) * 0.5F * limbSwingAmount;
            this.leftArm.xRot = -0.15F + sway;
            this.rightArm.xRot = -0.55F - sway * 0.5F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
