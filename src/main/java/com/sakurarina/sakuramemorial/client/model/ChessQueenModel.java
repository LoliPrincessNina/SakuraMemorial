package com.sakurarina.sakuramemorial.client.model;

import com.sakurarina.sakuramemorial.SakuraMemorial;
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
import net.minecraft.world.entity.PathfinderMob;

/**
 * Shared Staunton Chess-Queen gown &amp; sculpted crown model for White Queen and Red Queen.
 */
public class ChessQueenModel<T extends PathfinderMob> extends HierarchicalModel<T> {

    public static final ModelLayerLocation WHITE_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "white_queen"), "main");
    public static final ModelLayerLocation RED_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "red_queen"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart skirt;

    public ChessQueenModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.skirt = root.getChild("skirt");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        // Flared chess-pedestal gown skirt
        part.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-6.0F, -10.0F, -6.0F, 12.0F, 10.0F, 12.0F)
                        .texOffs(0, 44).addBox(-4.5F, -16.0F, -4.5F, 9.0F, 6.0F, 9.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Bodice & regal collar
        part.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.5F, -9.0F, -2.5F, 7.0F, 9.0F, 5.0F)
                        .texOffs(24, 16).addBox(-5.0F, -10.0F, -3.5F, 10.0F, 2.0F, 7.0F),
                PartPose.offset(0.0F, 8.5F, 0.0F));

        // Head + tall Staunton Chess Queen crown
        part.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                        .texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 3.0F, 8.0F)
                        .texOffs(32, 11).addBox(-3.5F, -13.0F, -3.5F, 2.0F, 3.0F, 2.0F)
                        .texOffs(32, 11).addBox(1.5F, -13.0F, -3.5F, 2.0F, 3.0F, 2.0F)
                        .texOffs(32, 11).addBox(-1.0F, -14.5F, -1.0F, 2.0F, 4.5F, 2.0F),
                PartPose.offset(0.0F, -1.0F, 0.0F));

        part.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(44, 16).addBox(0.0F, -1.0F, -1.5F, 2.5F, 10.0F, 3.0F),
                PartPose.offset(3.6F, 0.5F, 0.0F));
        part.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(44, 16).mirror().addBox(-2.5F, -1.0F, -1.5F, 2.5F, 10.0F, 3.0F),
                PartPose.offset(-3.6F, 0.5F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float swing = Mth.cos(limbSwing * 0.7F) * 0.55F * limbSwingAmount;
        this.leftArm.xRot = -swing;
        this.rightArm.xRot = swing;
        this.skirt.xRot = Mth.sin(ageInTicks * 0.08F) * 0.025F;
    }
}
