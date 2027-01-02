package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity.VisualState;
import com.sakurarina.sakuramemorial.config.SakuraClientConfig;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

/**
 * Formed-state 3D {@code neoforge:obj} BlockEntityRenderer for <b>Somnium Planisphere</b>
 * (織夢星盤, {@code 47 × 44 × 47}):
 * <ul>
 *   <li>Nebula-purple (~65%) + Champagne starlight-gold (~22%) + Sakura-pink crystal &amp; moonlight-lavender trim (~13%).</li>
 *   <li>Open-air Cross Star-Bridges &amp; Hollow Central Oculus Ring Deck revealing the cosmic-nebula Star-Pool at {@code (0, 0)}.</li>
 *   <li>16 inner lotus-calyx storage pedestals + 48 outer twin-arched parapet niches (dynamic per-block indicators).</li>
 *   <li>3-state animated sky centerpiece: Horizontal Clockwork Planisphere Wheel + 4 counter-rotating sub-gears
 *       + 3A vertical faceted Sakura-Diamond Spire + twin golden helical ribbons + tilted equatorial ring.</li>
 * </ul>
 */
public final class SomniumPlanisphereCoreRenderer implements BlockEntityRenderer<SomniumPlanisphereControllerBlockEntity> {

    public static final ModelResourceLocation MODEL_EXTERIOR_SOLID = standalone("special/somnium_planisphere_exterior_solid");
    public static final ModelResourceLocation MODEL_EXTERIOR_EMISSIVE = standalone("special/somnium_planisphere_exterior_emissive");
    public static final ModelResourceLocation MODEL_EXTERIOR_GLASS = standalone("special/somnium_planisphere_exterior_glass");
    public static final ModelResourceLocation MODEL_LINK_BADGE = standalone("special/somnium_planisphere_link_badge");
    public static final ModelResourceLocation MODEL_CORE_GEM = standalone("special/somnium_planisphere_core_gem");
    public static final ModelResourceLocation MODEL_PEDESTAL_CRYSTAL = standalone("special/somnium_planisphere_pedestal_crystal");
    public static final ModelResourceLocation MODEL_NICHE_PLAQUE = standalone("special/somnium_planisphere_niche_plaque");
    public static final ModelResourceLocation MODEL_CLOCK_WHEEL = standalone("special/somnium_planisphere_clock_wheel");
    public static final ModelResourceLocation MODEL_SUB_GEAR = standalone("special/somnium_planisphere_sub_gear");
    public static final ModelResourceLocation MODEL_STAR_SPIRE = standalone("special/somnium_planisphere_star_spire");
    public static final ModelResourceLocation MODEL_HELIX_RIBBON = standalone("special/somnium_planisphere_helix_ribbon");
    public static final ModelResourceLocation MODEL_EQUATORIAL_RING = standalone("special/somnium_planisphere_equatorial_ring");

    private static final float WHEEL_HEIGHT_Y = 26.0F;
    private static final float SUB_GEAR_OFFSET = 7.2F;

    public SomniumPlanisphereCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation standalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    public static List<ModelResourceLocation> allObjModels() {
        return List.of(
                MODEL_EXTERIOR_SOLID,
                MODEL_EXTERIOR_EMISSIVE,
                MODEL_EXTERIOR_GLASS,
                MODEL_LINK_BADGE,
                MODEL_CORE_GEM,
                MODEL_PEDESTAL_CRYSTAL,
                MODEL_NICHE_PLAQUE,
                MODEL_CLOCK_WHEEL,
                MODEL_SUB_GEAR,
                MODEL_STAR_SPIRE,
                MODEL_HELIX_RIBBON,
                MODEL_EQUATORIAL_RING
        );
    }

    @Override
    public AABB getRenderBoundingBox(SomniumPlanisphereControllerBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(
                p.getX() - 26.0, p.getY() - 7.0, p.getZ() - 26.0,
                p.getX() + 27.0, p.getY() + 40.0, p.getZ() + 27.0
        );
    }

    @Override
    public boolean shouldRenderOffScreen(SomniumPlanisphereControllerBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return SakuraClientConfig.getMultiblockVfxViewDistance();
    }

    private static float facingRotationDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F; // NORTH (-Z)
        };
    }

    @Override
    public void render(
            SomniumPlanisphereControllerBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        boolean dismantling = DreamwandAnimationRenderer.isDismantling(be.getBlockPos());
        boolean wantsCustomModel = !dismantling && be.isFormed() && be.isShowCustomModel();
        boolean customModel = false;
        if (wantsCustomModel) {
            customModel = ClientMultiblockShellRegistry.markActiveAndCheckReady(
                    be.getLevel(), be.getBlockPos(), be.getFacing(),
                    ClientMultiblockShellRegistry.StructureKind.SOMNIUM_PLANISPHERE);
        } else {
            ClientMultiblockShellRegistry.markInactive(be.getBlockPos());
        }

        boolean showVfx = !dismantling && be.isFormed() && be.isShowVfx() && (!wantsCustomModel || customModel);
        if (!customModel && !showVfx) {
            return;
        }

        VisualState state = be.getVisualState();
        float time = (be.getLevel() != null ? (be.getLevel().getGameTime() % 240000L) : 0L) + partialTick;

        // Transform to exact ground-aligned structure space: (0, 0, 0) = (cx=0, ty=0, cz=0) for ALL 4 facings!
        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingRotationDegrees(be.getFacing())));
        poseStack.translate(0.0, -SomniumPlanisphereBlueprint.CONTROLLER_TY, -SomniumPlanisphereBlueprint.CONTROLLER_CZ);

        if (customModel || showVfx) {
            renderAllPasses(be, poseStack, bufferSource, state, time, packedLight, customModel, showVfx);
        }

        poseStack.popPose();
    }

    private void renderAllPasses(
            SomniumPlanisphereControllerBlockEntity be,
            PoseStack ps, MultiBufferSource buf, VisualState state, float time, int packedLight,
            boolean customModel, boolean showVfx
    ) {
        Minecraft mc = Minecraft.getInstance();
        ModelManager mm = mc.getModelManager();
        ModelBlockRenderer renderer = mc.getBlockRenderer().getModelRenderer();
        BakedModel missing = mm.getMissingModel();

        int archLight = ProceduralSculptHelper.architecturalLight(packedLight);
        int fullBright = LightTexture.FULL_BRIGHT;
        boolean online = state != VisualState.OFFLINE;
        boolean active = state == VisualState.ACTIVE;

        float solidDim = online ? 1.0F : 0.76F;
        float er, eg, eb;
        int emLight;
        if (!online) {
            er = 0.45F; eg = 0.40F; eb = 0.54F;
            emLight = archLight;
        } else if (active) {
            float p = 0.96F + 0.04F * Mth.sin(time * 0.14F);
            er = 1.0F; eg = p; eb = 1.0F;
            emLight = fullBright;
        } else {
            float p = 0.90F + 0.04F * Mth.sin(time * 0.05F);
            er = p; eg = p * 0.95F; eb = 1.0F;
            emLight = fullBright;
        }

        int ringLight = online ? fullBright : archLight;
        float dim = online ? 1.0F : 0.56F;
        // Main wheel: exact 60s/rev idle (0.30 deg/tick) & 15s/rev active (1.20 deg/tick)
        float wheelDeg = active ? (time * 1.20F) : (online ? time * 0.30F : 0.0F);
        float subDeg = active ? (-time * 5.04F) : (online ? -time * 1.26F : 0.0F);
        float helixDeg = active ? (-time * 2.40F) : (online ? -time * 0.60F : 0.0F);
        float eqDeg = active ? (time * 1.80F) : (online ? time * 0.45F : 0.0F);
        float spireDeg = active ? (time * 0.90F) : (online ? time * 0.225F : 0.0F);
        float bob = active ? (0.38F * Mth.sin(time * 0.095F)) : (online ? 0.24F * Mth.sin(time * 0.045F) : 0.0F);

        RenderType cutoutType = Sheets.cutoutBlockSheet();
        RenderType translucentType = Sheets.translucentCullBlockSheet();

        // ==================== Pass 1: ALL Cutout OBJ Draws Together ====================
        VertexConsumer cutoutVc = buf.getBuffer(cutoutType);

        if (customModel) {
            BakedModel solidModel = mm.getModel(MODEL_EXTERIOR_SOLID);
            if (solidModel != missing) {
                renderer.renderModel(ps.last(), cutoutVc, null, solidModel,
                        solidDim, solidDim, solidDim, archLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            BakedModel emModel = mm.getModel(MODEL_EXTERIOR_EMISSIVE);
            if (emModel != missing) {
                renderer.renderModel(ps.last(), cutoutVc, null, emModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            // Dynamic per-slot indicators (never display crystals/badges on Blank Units or Casings!)
            Level level = be.getLevel();
            if (level != null) {
                renderDynamicFunctionalSlots(be, level, mm, renderer, ps, cutoutVc, cutoutType, er, eg, eb, emLight, time);
            }
        }

        // Sky centerpiece opaque cutout parts
        ps.pushPose();
        ps.translate(0.0F, WHEEL_HEIGHT_Y, 0.0F);

        if (customModel) {
            // 1. Giant Horizontal Clockwork Planisphere Gear Wheel + 4 Meshing Quadrant Sub-Gears
            BakedModel wheelModel = mm.getModel(MODEL_CLOCK_WHEEL);
            BakedModel subGearModel = mm.getModel(MODEL_SUB_GEAR);
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(wheelDeg));
            if (wheelModel != missing) {
                renderer.renderModel(ps.last(), cutoutVc, null, wheelModel,
                        dim, dim, dim, ringLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }
            if (subGearModel != missing) {
                for (float sx : new float[]{-SUB_GEAR_OFFSET, SUB_GEAR_OFFSET}) {
                    for (float sz : new float[]{-SUB_GEAR_OFFSET, SUB_GEAR_OFFSET}) {
                        ps.pushPose();
                        ps.translate(sx, 0.0F, sz);
                        ps.mulPose(Axis.YP.rotationDegrees(subDeg));
                        renderer.renderModel(ps.last(), cutoutVc, null, subGearModel,
                                dim, dim, dim, ringLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                        ps.popPose();
                    }
                }
            }
            ps.popPose();

            // 2. Twin Counter-Rotating Golden Helical Filigree Ribbons (3A)
            BakedModel helixModel = mm.getModel(MODEL_HELIX_RIBBON);
            if (helixModel != missing) {
                for (int arm = 0; arm < 2; arm++) {
                    ps.pushPose();
                    ps.translate(0.0F, bob * 0.45F, 0.0F);
                    ps.mulPose(Axis.YP.rotationDegrees(helixDeg + arm * 180.0F));
                    renderer.renderModel(ps.last(), cutoutVc, null, helixModel,
                            dim, dim, dim, ringLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                    ps.popPose();
                }
            }
        }

        // 3. Delicate Tilted Golden Equatorial Ring (shown in both custom 3D and block+VFX modes!)
        if (showVfx) {
            BakedModel eqModel = mm.getModel(MODEL_EQUATORIAL_RING);
            if (eqModel != missing) {
                ps.pushPose();
                ps.mulPose(Axis.XP.rotationDegrees(24.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(14.0F));
                ps.mulPose(Axis.YP.rotationDegrees(eqDeg));
                renderer.renderModel(ps.last(), cutoutVc, null, eqModel,
                        dim, dim, dim, ringLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        ps.popPose();

        // ==================== Pass 2: ALL Translucent OBJ Draws Together ====================
        if (customModel) {
            VertexConsumer glassVc = buf.getBuffer(translucentType);

            BakedModel glassModel = mm.getModel(MODEL_EXTERIOR_GLASS);
            if (glassModel != missing) {
                renderer.renderModel(ps.last(), glassVc, null, glassModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
            }

            BakedModel spireModel = mm.getModel(MODEL_STAR_SPIRE);
            if (spireModel != missing) {
                float sr = online ? 1.0F : 0.58F;
                float sg = online ? (active ? 0.96F : 0.90F) : 0.48F;
                float sb = online ? 1.0F : 0.62F;
                ps.pushPose();
                ps.translate(0.0F, WHEEL_HEIGHT_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(spireDeg));
                renderer.renderModel(ps.last(), glassVc, null, spireModel,
                        sr, sg, sb, ringLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }
        }
    }

    private void renderDynamicFunctionalSlots(
            SomniumPlanisphereControllerBlockEntity be,
            Level level,
            ModelManager mm,
            ModelBlockRenderer renderer,
            PoseStack ps,
            VertexConsumer vc,
            RenderType cutoutType,
            float er, float eg, float eb, int emLight, float time
    ) {
        BakedModel linkModel = mm.getModel(MODEL_LINK_BADGE);
        BakedModel coreGemModel = mm.getModel(MODEL_CORE_GEM);
        BakedModel pedestalCrystalModel = mm.getModel(MODEL_PEDESTAL_CRYSTAL);
        BakedModel nichePlaqueModel = mm.getModel(MODEL_NICHE_PLAQUE);
        BakedModel missing = mm.getMissingModel();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = be.getBlockPos().getX();
        int oy = be.getBlockPos().getY();
        int oz = be.getBlockPos().getZ();
        Direction facing = be.getFacing();
        int ctrlTy = SomniumPlanisphereBlueprint.CONTROLLER_TY;
        int ctrlCz = SomniumPlanisphereBlueprint.CONTROLLER_CZ;

        // 1. 8 Core Unit slots flanking North bridgehead Controller
        for (int[] off : SomniumPlanisphereBlueprint.CORE_SLOT_OFFSETS) {
            int cx = off[0], ty = off[1], cz = off[2];
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                    new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
            Block blk = level.getBlockState(cursor).getBlock();
            if (!(blk instanceof SomniumPlanisphereUnitBlock unitBlk)) continue;
            SomniumPlanisphereUnitKind kind = unitBlk.getUnitKind();
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.BLANK) continue;

            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.LINK && linkModel != missing) {
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, linkModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            } else if (coreGemModel != missing) {
                float[] rgb = unitTint(kind, time);
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, coreGemModel,
                        er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // 2. 16 Inner Lotus-Calyx Storage Pedestals (ty = 5)
        if (pedestalCrystalModel != missing) {
            for (int[] off : SomniumPlanisphereBlueprint.INNER_PEDESTAL_OFFSETS) {
                int cx = off[0], ty = off[1], cz = off[2];
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                        new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
                Block blk = level.getBlockState(cursor).getBlock();
                if (!(blk instanceof SomniumPlanisphereUnitBlock unitBlk)) continue;
                SomniumPlanisphereUnitKind kind = unitBlk.getUnitKind();
                if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.BLANK) continue;

                float[] rgb = unitTint(kind, time);
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, pedestalCrystalModel,
                        er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // 3. 48 Outer Curved Parapet Twin-Slot Niches (ty = 4, facing inward toward plaza center)
        if (nichePlaqueModel != missing) {
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    for (int[] p : SomniumPlanisphereBlueprint.OUTER_NICHE_QUADRANT) {
                        int cx = sx * p[0];
                        int cz = sz * p[1];
                        int ty = 4;
                        MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                                new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
                        Block blk = level.getBlockState(cursor).getBlock();
                        if (!(blk instanceof SomniumPlanisphereUnitBlock unitBlk)) continue;
                        SomniumPlanisphereUnitKind kind = unitBlk.getUnitKind();
                        if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.BLANK) continue;

                        float[] rgb = unitTint(kind, time);
                        float yawDeg = (p[0] >= p[1])
                                ? (sx > 0 ? 90.0F : -90.0F)
                                : (sz > 0 ? 0.0F : 180.0F);
                        ps.pushPose();
                        ps.translate(cx, ty, cz);
                        ps.mulPose(Axis.YP.rotationDegrees(yawDeg));
                        renderer.renderModel(ps.last(), vc, null, nichePlaqueModel,
                                er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                        ps.popPose();
                    }
                }
            }
        }
    }

    private static float[] unitTint(SomniumPlanisphereUnitKind kind, float time) {
        return switch (kind.getCategory()) {
            case LINK -> new float[]{0.62F, 0.92F, 1.0F};
            case ANCHOR -> new float[]{0.62F, 1.0F, 0.86F};
            case THREAD -> new float[]{1.0F, 0.88F, 0.56F};
            case IGNORE_COMPONENT -> new float[]{1.0F, 0.52F, 0.96F};
            case PARALLEL, STORAGE -> tierTint(kind.getTier(), time);
            default -> new float[]{0.92F, 0.86F, 0.98F};
        };
    }

    private static float[] tierTint(SomniumPlanisphereTier tier, float time) {
        return switch (tier) {
            case SAKURA -> new float[]{1.0F, 0.72F, 0.88F};
            case GLACIAL -> new float[]{0.56F, 0.92F, 1.0F};
            case ASTRAL -> new float[]{0.76F, 0.62F, 1.0F};
            case MEMORIAL -> new float[]{1.0F, 0.56F, 0.82F};
            case MIRACLE -> new float[]{1.0F, 0.88F, 0.54F};
            case FATHOMLESS -> new float[]{0.54F, 1.0F, 0.90F};
            case GENESIS -> {
                float h = (time * 0.015F) % 1.0F;
                int c = Mth.hsvToRgb(h, 0.45F, 1.0F);
                yield new float[]{((c >> 16) & 0xFF) / 255.0F, ((c >> 8) & 0xFF) / 255.0F, (c & 0xFF) / 255.0F};
            }
            default -> new float[]{0.95F, 0.88F, 0.98F};
        };
    }
}
