package com.loliprincessnina.sakuramemorial.client.model;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.entity.IcyEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Custom chibi floating-fairy 3D model for Icy (冰兒), inspired by the 2D top-down artwork
 * from <i>Twilight Wars</i> (《光暈戰記》).
 * <p>
 * Rendered at 0.68x scale in {@link com.loliprincessnina.sakuramemorial.client.render.entity.IcyRenderer}
 * for an ~0.70-block Allay-like fairy silhouette with high-resolution 64x64 pixel-art detailing:
 * <ul>
 *     <li>{@code head}: pale lavender-white face, blue eyes, layered ice-blue bangs, and glowing forehead ice-star gem</li>
 *     <li>{@code ornament_left} / {@code ornament_right}: pale lavender-white hair orbs + translucent blue-white ice crystal earrings</li>
 *     <li>{@code hair_back} / {@code hair_spikes}: 7 multi-layered radiating ice-blue spikes with tapered tips that wave gracefully</li>
 *     <li>{@code body}: floating ice-blue fairy cloak/skirt with translucent fluttering mantle panels</li>
 * </ul>
 */
public class IcyModel extends HierarchicalModel<IcyEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "icy"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart ornamentLeft;
    private final ModelPart ornamentRight;
    private final ModelPart hairBack;
    private final ModelPart hairSpikes;
    private final ModelPart spikeCenter;
    private final ModelPart spikeLeftInner;
    private final ModelPart spikeRightInner;
    private final ModelPart spikeLeftOuter;
    private final ModelPart spikeRightOuter;
    private final ModelPart spikeTopLeft;
    private final ModelPart spikeTopRight;
    private final ModelPart body;
    private final ModelPart cloakLeft;
    private final ModelPart cloakRight;
    private final ModelPart armLeft;
    private final ModelPart armRight;

    public IcyModel(ModelPart rootPart) {
        super(RenderType::entityTranslucent);
        this.root = rootPart.getChild("root");
        this.head = this.root.getChild("head");
        this.ornamentLeft = this.head.getChild("ornament_left");
        this.ornamentRight = this.head.getChild("ornament_right");
        this.hairBack = this.head.getChild("hair_back");
        this.hairSpikes = this.hairBack.getChild("hair_spikes");
        this.spikeCenter = this.hairSpikes.getChild("spike_center");
        this.spikeLeftInner = this.hairSpikes.getChild("spike_left_inner");
        this.spikeRightInner = this.hairSpikes.getChild("spike_right_inner");
        this.spikeLeftOuter = this.hairSpikes.getChild("spike_left_outer");
        this.spikeRightOuter = this.hairSpikes.getChild("spike_right_outer");
        this.spikeTopLeft = this.hairSpikes.getChild("spike_top_left");
        this.spikeTopRight = this.hairSpikes.getChild("spike_top_right");
        this.body = this.root.getChild("body");
        this.cloakLeft = this.body.getChild("cloak_left");
        this.cloakRight = this.body.getChild("cloak_right");
        this.armLeft = this.body.getChild("arm_left");
        this.armRight = this.body.getChild("arm_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();

        // Root hovered slightly above feet baseline (y=24)
        PartDefinition root = partRoot.addOrReplaceChild(
                "root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 22.0F, 0.0F)
        );

        // ==================== HEAD + FOREHEAD ICE STAR ====================
        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        // Base chibi head (8x8x8) -> UV (0, 0) [32x16]
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
                        // Layered bangs & side hair fringe overlay (8x8x8 + 0.45) -> UV (32, 0) [32x16]
                        .texOffs(32, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.45F)),
                PartPose.offset(0.0F, -8.0F, 0.0F)
        );

        // Center forehead luminous ice-star crystal ornament
        PartDefinition foreheadStar = head.addOrReplaceChild(
                "forehead_star",
                CubeListBuilder.create()
                        // Vertical crystal spike (1x3x1) -> UV (0, 16)
                        .texOffs(0, 16)
                        .addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.15F))
                        // Horizontal crystal bar (3x1x1) -> UV (4, 16)
                        .texOffs(4, 16)
                        .addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)),
                PartPose.offset(0.0F, -6.2F, -4.55F)
        );
        foreheadStar.addOrReplaceChild(
                "forehead_star_core",
                CubeListBuilder.create()
                        // 45-degree diamond core (2x2x1) -> UV (4, 18)
                        .texOffs(4, 18)
                        .addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -0.08F, 0.0F, 0.0F, Mth.HALF_PI * 0.5F)
        );

        // ==================== SIDE HAIR ORBS & ICE CRYSTAL EARRINGS ====================
        head.addOrReplaceChild(
                "ornament_left",
                CubeListBuilder.create()
                        // Pale lavender-white hair orb (3x3x3) -> UV (12, 16)
                        .texOffs(12, 16)
                        .addBox(-0.4F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
                        // Translucent blue-white ice crystal ear ornament (2x4x2) -> UV (24, 16)
                        .texOffs(24, 16)
                        .addBox(0.9F, 0.8F, -0.9F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.25F))
                        // Side crystalline flare shard (1x3x2) -> UV (32, 16)
                        .texOffs(32, 16)
                        .addBox(2.0F, -0.2F, -0.8F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(4.2F, -4.7F, -0.25F, 0.08F, -0.10F, -0.16F)
        );

        head.addOrReplaceChild(
                "ornament_right",
                CubeListBuilder.create()
                        // Pale lavender-white hair orb (3x3x3) -> UV (12, 16)
                        .texOffs(12, 16)
                        .addBox(-2.6F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
                        // Translucent blue-white ice crystal ear ornament (2x4x2) -> UV (24, 16)
                        .texOffs(24, 16)
                        .addBox(-2.9F, 0.8F, -0.9F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.25F))
                        // Side crystalline flare shard (1x3x2) -> UV (32, 16)
                        .texOffs(32, 16)
                        .addBox(-3.0F, -0.2F, -0.8F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-4.2F, -4.7F, -0.25F, 0.08F, 0.10F, 0.16F)
        );

        // ==================== RADIATING LAYERED SPIKY BACK HAIR ====================
        PartDefinition hairBack = head.addOrReplaceChild(
                "hair_back",
                CubeListBuilder.create()
                        // Upper back hair base (8x5x2) -> UV (38, 16)
                        .texOffs(38, 16)
                        .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 5.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, -6.5F, 3.2F, 0.24F, 0.0F, 0.0F)
        );

        PartDefinition hairSpikes = hairBack.addOrReplaceChild(
                "hair_spikes",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 2.2F, 1.0F)
        );

        // 1. Center long main spike + sharp tapered tip
        PartDefinition spikeCenter = hairSpikes.addOrReplaceChild(
                "spike_center",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 9.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.3F, 0.38F, 0.0F, 0.0F)
        );
        spikeCenter.addOrReplaceChild(
                "spike_center_tip",
                CubeListBuilder.create()
                        .texOffs(36, 24)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 8.6F, 0.0F, 0.14F, 0.0F, 0.0F)
        );

        // 2 & 3. Left & right inner flowing spikes + sharp tips
        PartDefinition spikeLeftInner = hairSpikes.addOrReplaceChild(
                "spike_left_inner",
                CubeListBuilder.create()
                        .texOffs(10, 24)
                        .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(2.2F, 0.1F, 0.1F, 0.44F, 0.28F, -0.34F)
        );
        spikeLeftInner.addOrReplaceChild(
                "spike_left_inner_tip",
                CubeListBuilder.create()
                        .texOffs(36, 24)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.12F, 0.0F, -0.08F)
        );

        PartDefinition spikeRightInner = hairSpikes.addOrReplaceChild(
                "spike_right_inner",
                CubeListBuilder.create()
                        .texOffs(10, 24)
                        .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-2.2F, 0.1F, 0.1F, 0.44F, -0.28F, 0.34F)
        );
        spikeRightInner.addOrReplaceChild(
                "spike_right_inner_tip",
                CubeListBuilder.create()
                        .texOffs(36, 24)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.12F, 0.0F, 0.08F)
        );

        // 4 & 5. Left & right outer radiating wing-like spikes + tips
        PartDefinition spikeLeftOuter = hairSpikes.addOrReplaceChild(
                "spike_left_outer",
                CubeListBuilder.create()
                        .texOffs(20, 24)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3.7F, -0.7F, -0.3F, 0.36F, 0.56F, -0.68F)
        );
        spikeLeftOuter.addOrReplaceChild(
                "spike_left_outer_tip",
                CubeListBuilder.create()
                        .texOffs(36, 24)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(0.0F, 6.4F, 0.0F, 0.08F, 0.0F, -0.10F)
        );

        PartDefinition spikeRightOuter = hairSpikes.addOrReplaceChild(
                "spike_right_outer",
                CubeListBuilder.create()
                        .texOffs(20, 24)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-3.7F, -0.7F, -0.3F, 0.36F, -0.56F, 0.68F)
        );
        spikeRightOuter.addOrReplaceChild(
                "spike_right_outer_tip",
                CubeListBuilder.create()
                        .texOffs(36, 24)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(0.0F, 6.4F, 0.0F, 0.08F, 0.0F, 0.10F)
        );

        // 6 & 7. Upper-tier crown-fan spikes (gives the distinctive top-down radiating silhouette)
        hairSpikes.addOrReplaceChild(
                "spike_top_left",
                CubeListBuilder.create()
                        .texOffs(28, 24)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.18F)),
                PartPose.offsetAndRotation(2.0F, -1.9F, 0.25F, 0.88F, 0.42F, -0.50F)
        );

        hairSpikes.addOrReplaceChild(
                "spike_top_right",
                CubeListBuilder.create()
                        .texOffs(28, 24)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.18F)),
                PartPose.offsetAndRotation(-2.0F, -1.9F, 0.25F, 0.88F, -0.42F, 0.50F)
        );

        // ==================== FLOATING ICE-BLUE FAIRY CLOAK / SKIRT ====================
        PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        // Upper bodice / icy collar (5x4x4) -> UV (0, 38)
                        .texOffs(0, 38)
                        .addBox(-2.5F, 0.0F, -2.0F, 5.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                        // Lower flared fairy skirt / cloak (7x5x5) -> UV (18, 38)
                        .texOffs(18, 38)
                        .addBox(-3.5F, 3.5F, -2.5F, 7.0F, 5.0F, 5.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, -8.0F, 0.0F)
        );

        body.addOrReplaceChild(
                "cloak_left",
                CubeListBuilder.create()
                        // Translucent side ice mantle panel (2x5x4) -> UV (42, 38)
                        .texOffs(42, 38)
                        .addBox(0.0F, 0.0F, -2.0F, 2.0F, 5.0F, 4.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(2.5F, 1.2F, 0.3F, 0.14F, -0.10F, -0.32F)
        );

        body.addOrReplaceChild(
                "cloak_right",
                CubeListBuilder.create()
                        // Translucent side ice mantle panel (2x5x4) -> UV (42, 38)
                        .texOffs(42, 38)
                        .addBox(-2.0F, 0.0F, -2.0F, 2.0F, 5.0F, 4.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-2.5F, 1.2F, 0.3F, 0.14F, 0.10F, 0.32F)
        );

        body.addOrReplaceChild(
                "arm_left",
                CubeListBuilder.create()
                        // Delicate fairy sleeve (2x4x2) -> UV (0, 48)
                        .texOffs(0, 48)
                        .addBox(-0.5F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(2.4F, 0.6F, -0.2F, -0.18F, 0.0F, -0.38F)
        );

        body.addOrReplaceChild(
                "arm_right",
                CubeListBuilder.create()
                        // Delicate fairy sleeve (2x4x2) -> UV (0, 48)
                        .texOffs(0, 48)
                        .addBox(-1.5F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-2.4F, 0.6F, -0.2F, -0.18F, 0.0F, 0.38F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(IcyEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        // Gentle fairy floating bobbing
        float hoverPhase = ageInTicks * 0.11F;
        this.root.y += Mth.sin(hoverPhase) * 0.85F;

        // Smooth head look tracking
        this.head.yRot = Mth.clamp(netHeadYaw, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = Mth.clamp(headPitch, -35.0F, 35.0F) * Mth.DEG_TO_RAD;

        // Forward flight lean based on movement speed
        float speedFactor = Mth.clamp(limbSwingAmount * 1.4F, 0.0F, 1.0F);
        this.body.xRot = speedFactor * 0.28F + Mth.cos(hoverPhase) * 0.05F;

        // Soft cloak & sleeve sway
        float cloakWave = Mth.sin(ageInTicks * 0.14F) * 0.08F;
        this.cloakLeft.zRot -= cloakWave + speedFactor * 0.08F;
        this.cloakRight.zRot += cloakWave + speedFactor * 0.08F;
        this.cloakLeft.xRot += speedFactor * 0.22F;
        this.cloakRight.xRot += speedFactor * 0.22F;

        this.armLeft.zRot -= Mth.sin(hoverPhase + 0.6F) * 0.09F;
        this.armRight.zRot += Mth.sin(hoverPhase + 0.6F) * 0.09F;

        // Subtle shimmer sway on side crystal earrings
        float earSway = Mth.sin(ageInTicks * 0.16F) * 0.05F;
        this.ornamentLeft.zRot -= earSway;
        this.ornamentRight.zRot += earSway;

        // Phased undulating wave animation across the radiating spiky back hair
        float hairTime = ageInTicks * 0.15F;
        float trailLift = speedFactor * 0.24F;
        this.hairBack.xRot += Mth.sin(hairTime) * 0.05F + trailLift * 0.4F;

        this.spikeCenter.xRot += Mth.sin(hairTime - 0.3F) * 0.11F + trailLift;
        this.spikeCenter.zRot += Mth.cos(hairTime * 0.7F) * 0.04F;

        this.spikeLeftInner.xRot += Mth.sin(hairTime - 0.8F) * 0.12F + trailLift * 0.9F;
        this.spikeLeftInner.zRot -= Mth.cos(hairTime - 0.6F) * 0.07F;

        this.spikeRightInner.xRot += Mth.sin(hairTime - 1.1F) * 0.12F + trailLift * 0.9F;
        this.spikeRightInner.zRot += Mth.cos(hairTime - 0.9F) * 0.07F;

        this.spikeLeftOuter.xRot += Mth.sin(hairTime - 1.5F) * 0.10F + trailLift * 0.75F;
        this.spikeLeftOuter.zRot -= Mth.cos(hairTime - 1.2F) * 0.09F;

        this.spikeRightOuter.xRot += Mth.sin(hairTime - 1.8F) * 0.10F + trailLift * 0.75F;
        this.spikeRightOuter.zRot += Mth.cos(hairTime - 1.5F) * 0.09F;

        this.spikeTopLeft.xRot += Mth.sin(hairTime - 0.5F) * 0.09F + trailLift * 0.5F;
        this.spikeTopLeft.zRot -= Mth.cos(hairTime - 0.4F) * 0.06F;

        this.spikeTopRight.xRot += Mth.sin(hairTime - 0.9F) * 0.09F + trailLift * 0.5F;
        this.spikeTopRight.zRot += Mth.cos(hairTime - 0.8F) * 0.06F;
    }
}
