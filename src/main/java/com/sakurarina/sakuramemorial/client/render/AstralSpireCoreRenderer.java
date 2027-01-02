package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.VisualState;
import com.sakurarina.sakuramemorial.config.SakuraClientConfig;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.CoolantTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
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
 * Formed-state 3D {@code neoforge:obj} BlockEntityRenderer for <b>Astral Convergence Spire</b>
 * (星界聚能塔, {@code 47 × 80 × 47} — Concept 2 Dyson-Cage + Concept 1 Solar-Eclipse Crown &amp; Sakura-Cyan Fusion).
 * <p>
 * Batches ALL cutout draws on {@link Sheets#cutoutBlockSheet()} before ALL translucent draws on
 * {@link Sheets#translucentCullBlockSheet()} to eliminate synchronous mid-frame buffer flushes.
 */
public final class AstralSpireCoreRenderer implements BlockEntityRenderer<AstralSpireControllerBlockEntity> {

    public static final ModelResourceLocation MODEL_EXTERIOR_SOLID = standalone("special/astral_spire_exterior_solid");
    public static final ModelResourceLocation MODEL_EXTERIOR_EMISSIVE = standalone("special/astral_spire_exterior_emissive");
    public static final ModelResourceLocation MODEL_EXTERIOR_GLASS = standalone("special/astral_spire_exterior_glass");
    public static final ModelResourceLocation MODEL_CORE_BADGE = standalone("special/astral_spire_core_badge");
    public static final ModelResourceLocation MODEL_CELL_PLAQUE = standalone("special/astral_spire_cell_plaque");
    public static final ModelResourceLocation MODEL_CELL_PLAQUE_FE = standalone("special/astral_spire_cell_plaque_fe");
    public static final ModelResourceLocation MODEL_FUEL_PLAQUE = standalone("special/astral_spire_fuel_plaque");
    public static final ModelResourceLocation MODEL_DYSON_RING = standalone("special/astral_spire_dyson_ring");
    public static final ModelResourceLocation MODEL_STAR_FILAMENTS = standalone("special/astral_spire_star_filaments");
    public static final ModelResourceLocation MODEL_WHITE_HOLE_BILLBOARD = standalone("special/astral_spire_white_hole_billboard");
    public static final ModelResourceLocation MODEL_BLACK_HOLE_BILLBOARD = standalone("special/astral_spire_black_hole_billboard");
    public static final ModelResourceLocation MODEL_CORONA_HALO = standalone("special/astral_spire_corona_halo");
    public static final ModelResourceLocation MODEL_PLASMA_BEAM = standalone("special/astral_spire_plasma_beam");

    private static final float DYSON_CENTER_Y = 36.0F;
    private static final float ECLIPSE_CENTER_Y = 77.5F;

    public AstralSpireCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation standalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    public static List<ModelResourceLocation> allObjModels() {
        return List.of(
                MODEL_EXTERIOR_SOLID,
                MODEL_EXTERIOR_EMISSIVE,
                MODEL_EXTERIOR_GLASS,
                MODEL_CORE_BADGE,
                MODEL_CELL_PLAQUE,
                MODEL_CELL_PLAQUE_FE,
                MODEL_FUEL_PLAQUE,
                MODEL_DYSON_RING,
                MODEL_STAR_FILAMENTS,
                MODEL_WHITE_HOLE_BILLBOARD,
                MODEL_BLACK_HOLE_BILLBOARD,
                MODEL_CORONA_HALO,
                MODEL_PLASMA_BEAM
        );
    }

    @Override
    public AABB getRenderBoundingBox(AstralSpireControllerBlockEntity be) {
        BlockPos center = MultiblockBlueprint.toWorldPos(
                be.getBlockPos(),
                new BlockPos(0, -AstralSpireBlueprint.CONTROLLER_TY, -AstralSpireBlueprint.CONTROLLER_CZ),
                be.getFacing()
        );
        return new AABB(
                center.getX() - 27.0, center.getY() - 2.0, center.getZ() - 27.0,
                center.getX() + 28.0, center.getY() + 112.0, center.getZ() + 28.0
        );
    }

    @Override
    public boolean shouldRenderOffScreen(AstralSpireControllerBlockEntity be) {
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
            AstralSpireControllerBlockEntity be,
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
                    ClientMultiblockShellRegistry.StructureKind.ASTRAL_SPIRE);
        } else {
            ClientMultiblockShellRegistry.markInactive(be.getBlockPos());
        }

        boolean showVfx = !dismantling && be.isFormed() && be.isShowVfx() && (!wantsCustomModel || customModel);
        if (!customModel && !showVfx) {
            return;
        }

        VisualState state = be.getVisualState();
        CoolantTier coolant = be.getActiveCoolantTier();
        float time = (be.getLevel() != null ? (be.getLevel().getGameTime() % 240000L) : 0L) + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingRotationDegrees(be.getFacing())));
        poseStack.translate(0.0, -AstralSpireBlueprint.CONTROLLER_TY, -AstralSpireBlueprint.CONTROLLER_CZ);

        renderAllPasses(be, poseStack, bufferSource, state, coolant, time, packedLight, customModel, showVfx);

        poseStack.popPose();
    }

    private void renderAllPasses(
            AstralSpireControllerBlockEntity be,
            PoseStack ps, MultiBufferSource buf, VisualState state, CoolantTier coolant, float time,
            int packedLight, boolean customModel, boolean showVfx
    ) {
        Minecraft mc = Minecraft.getInstance();
        ModelManager mm = mc.getModelManager();
        ModelBlockRenderer renderer = mc.getBlockRenderer().getModelRenderer();
        BakedModel missing = mm.getMissingModel();

        int archLight = ProceduralSculptHelper.architecturalLight(packedLight);
        int fullBright = LightTexture.FULL_BRIGHT;
        boolean online = state != VisualState.OFFLINE;
        boolean generating = state == VisualState.GENERATING;
        boolean full = state == VisualState.FULL;

        float solidDim = online ? 1.0F : 0.72F;
        float er, eg, eb;
        int emLight;
        if (!online) {
            er = 0.44F; eg = 0.40F; eb = 0.54F;
            emLight = archLight;
        } else if (full) {
            float p = 0.96F + 0.04F * Mth.sin(time * 0.08F);
            er = 1.0F; eg = p * 0.94F; eb = 0.78F;
            emLight = fullBright;
        } else if (generating) {
            float p = 0.94F + 0.06F * Mth.sin(time * 0.14F);
            er = p; eg = 1.0F; eb = 1.0F;
            emLight = fullBright;
        } else {
            float p = 0.90F + 0.04F * Mth.sin(time * 0.05F);
            er = 1.0F; eg = p; eb = 0.96F;
            emLight = fullBright;
        }

        float[] starRgb = starTint(state, coolant, time);
        float dysonBaseDeg = generating ? (time * 1.20F) : (full ? time * 0.60F : (online ? time * 0.30F : 0.0F));
        float haloDeg = generating ? (time * 1.10F) : (full ? time * 0.75F : (online ? time * 0.30F : 0.0F));
        float bob = generating ? (0.45F * Mth.sin(time * 0.095F)) : (online ? 0.25F * Mth.sin(time * 0.045F) : 0.0F);
        int vLight = online ? fullBright : archLight;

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

            Level level = be.getLevel();
            if (level != null) {
                renderDynamicSlots(be, level, mm, renderer, ps, cutoutVc, cutoutType, er, eg, eb, emLight, time);
            }
        }

        if (showVfx) {
            BakedModel dysonModel = mm.getModel(MODEL_DYSON_RING);
            if (dysonModel != missing) {
                float vr = online ? (full ? 1.0F : 0.96F) : 0.45F;
                float vg = online ? (full ? 0.90F : 0.94F) : 0.40F;
                float vb = online ? (full ? 0.68F : 0.96F) : 0.52F;

                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(dysonBaseDeg));
                ps.mulPose(Axis.XP.rotationDegrees(16.0F));
                renderer.renderModel(ps.last(), cutoutVc, null, dysonModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(-dysonBaseDeg * 1.25F + 42.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(32.0F));
                ps.mulPose(Axis.XP.rotationDegrees(-24.0F));
                ps.scale(0.84F, 0.84F, 0.84F);
                renderer.renderModel(ps.last(), cutoutVc, null, dysonModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(dysonBaseDeg * 1.6F - 18.0F));
                ps.mulPose(Axis.XP.rotationDegrees(72.0F));
                ps.scale(0.68F, 0.68F, 0.68F);
                renderer.renderModel(ps.last(), cutoutVc, null, dysonModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }

            BakedModel filamentsModel = mm.getModel(MODEL_STAR_FILAMENTS);
            if (filamentsModel != missing) {
                float ir = online ? (0.78F + 0.22F * starRgb[0]) : 0.40F;
                float ig = online ? (0.78F + 0.22F * starRgb[1]) : 0.34F;
                float ib = online ? (0.78F + 0.22F * starRgb[2]) : 0.48F;
                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(dysonBaseDeg * 1.15F));
                ps.mulPose(Axis.XP.rotationDegrees(online ? time * 0.45F : 0.0F));
                renderer.renderModel(ps.last(), cutoutVc, null, filamentsModel,
                        ir, ig, ib, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }

            BakedModel haloModel = mm.getModel(MODEL_CORONA_HALO);
            if (haloModel != missing) {
                float hr = online ? 1.0F : 0.48F;
                float hg = online ? (generating ? starRgb[1] * 0.45F + 0.55F : 0.90F) : 0.44F;
                float hb = online ? (generating ? starRgb[2] * 0.55F + 0.40F : 0.66F) : 0.52F;

                ps.pushPose();
                ps.translate(0.0F, ECLIPSE_CENTER_Y + bob * 0.4F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(haloDeg));
                ps.mulPose(Axis.XP.rotationDegrees(24.0F));
                renderer.renderModel(ps.last(), cutoutVc, null, haloModel,
                        hr, hg, hb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, ECLIPSE_CENTER_Y + bob * 0.4F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(-haloDeg * 1.15F + 90.0F));
                ps.mulPose(Axis.XP.rotationDegrees(-24.0F));
                renderer.renderModel(ps.last(), cutoutVc, null, haloModel,
                        hr, hg, hb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // ==================== Pass 2: ALL Translucent OBJ Draws Together (strict inside-out order) ====================
        VertexConsumer glassVc = buf.getBuffer(translucentType);
        if (showVfx) {
            // 1. Two-segment Plasma Beam on fixed translucent sheet (ZERO lightning/depth occlusion, terminates inside Black Hole!)
            if (online) {
                BakedModel beamModel = mm.getModel(MODEL_PLASMA_BEAM);
                if (beamModel != missing) {
                    float lowerY0 = 1.05F;
                    float lowerY1 = DYSON_CENTER_Y + bob - 0.95F;
                    float upperY0 = DYSON_CENTER_Y + bob + 0.95F;
                    float upperY1 = ECLIPSE_CENTER_Y + bob * 0.4F - 1.55F;

                    float coreR = full ? 0.25F : (generating ? 0.21F : 0.12F);
                    float outerR = full ? 0.56F : (generating ? 0.48F : 0.28F);
                    float coreSpin = time * (generating ? 2.4F : 0.9F);
                    float outerSpin = -time * (generating ? 1.6F : 0.6F);

                    float cr = 0.62F + 0.38F * starRgb[0];
                    float cg = 0.62F + 0.38F * starRgb[1];
                    float cb = 0.62F + 0.38F * starRgb[2];

                    // Inner core pass FIRST (lower then upper)
                    for (float[] seg : new float[][]{{lowerY0, lowerY1}, {upperY0, upperY1}}) {
                        float h = seg[1] - seg[0];
                        if (h <= 0.05F) continue;
                        ps.pushPose();
                        ps.translate(0.0F, seg[0], 0.0F);
                        ps.mulPose(Axis.YP.rotationDegrees(coreSpin));
                        ps.scale(coreR, h, coreR);
                        renderer.renderModel(ps.last(), glassVc, null, beamModel,
                                cr, cg, cb, fullBright, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                        ps.popPose();
                    }
                    // Outer plasma sheath pass SECOND (lower then upper)
                    for (float[] seg : new float[][]{{lowerY0, lowerY1}, {upperY0, upperY1}}) {
                        float h = seg[1] - seg[0];
                        if (h <= 0.05F) continue;
                        ps.pushPose();
                        ps.translate(0.0F, seg[0], 0.0F);
                        ps.mulPose(Axis.YP.rotationDegrees(outerSpin));
                        ps.scale(outerR, h, outerR);
                        renderer.renderModel(ps.last(), glassVc, null, beamModel,
                                starRgb[0], starRgb[1], starRgb[2], fullBright, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                        ps.popPose();
                    }
                }
            }

            float cancelYawDeg = -facingRotationDegrees(be.getFacing());
            var camRot = mc.getEntityRenderDispatcher().cameraOrientation();

            // 2. White Hole camera-facing radial glow Billboards (inner incandescent + outer soft halo)
            BakedModel whModel = mm.getModel(MODEL_WHITE_HOLE_BILLBOARD);
            if (whModel != missing) {
                float pulse = generating ? (1.0F + 0.06F * Mth.sin(time * 0.14F)) : (online ? 1.0F + 0.03F * Mth.sin(time * 0.05F) : 0.90F);
                float wr = online ? (0.82F + 0.18F * starRgb[0]) : 0.42F;
                float wg = online ? (0.82F + 0.18F * starRgb[1]) : 0.36F;
                float wb = online ? (0.82F + 0.18F * starRgb[2]) : 0.50F;

                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(cancelYawDeg));
                ps.mulPose(camRot);
                ps.mulPose(Axis.ZP.rotationDegrees(online ? time * 0.55F : 0.0F));
                float sInner = 3.6F * pulse;
                ps.scale(sInner, sInner, 1.0F);
                renderer.renderModel(ps.last(), glassVc, null, whModel,
                        wr, wg, wb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, DYSON_CENTER_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(cancelYawDeg));
                ps.mulPose(camRot);
                ps.mulPose(Axis.ZP.rotationDegrees(online ? -time * 0.35F + 15.0F : 15.0F));
                float sOuter = 4.4F * pulse;
                ps.scale(sOuter, sOuter, 1.0F);
                renderer.renderModel(ps.last(), glassVc, null, whModel,
                        starRgb[0], starRgb[1], starRgb[2], vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }

            // 3. Black Hole camera-facing singularity + Einstein photon ring + sakura-gold corona Billboard
            BakedModel bhModel = mm.getModel(MODEL_BLACK_HOLE_BILLBOARD);
            if (bhModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, ECLIPSE_CENTER_Y + bob * 0.4F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(cancelYawDeg));
                ps.mulPose(camRot);
                ps.mulPose(Axis.ZP.rotationDegrees(online ? time * 0.25F : 0.0F));
                ps.scale(4.45F, 4.45F, 1.0F);
                renderer.renderModel(ps.last(), glassVc, null, bhModel,
                        1.0F, 1.0F, 1.0F, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }
        }

        // 4. Outer perimeter sakura-cyan conduits & skylights
        if (customModel) {
            BakedModel glassModel = mm.getModel(MODEL_EXTERIOR_GLASS);
            if (glassModel != missing) {
                renderer.renderModel(ps.last(), glassVc, null, glassModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
            }
        }
    }

    private void renderDynamicSlots(
            AstralSpireControllerBlockEntity be,
            Level level,
            ModelManager mm,
            ModelBlockRenderer renderer,
            PoseStack ps,
            VertexConsumer vc,
            RenderType cutoutType,
            float er, float eg, float eb, int emLight, float time
    ) {
        BakedModel coreBadgeModel = mm.getModel(MODEL_CORE_BADGE);
        BakedModel cellPlaqueModel = mm.getModel(MODEL_CELL_PLAQUE);
        BakedModel cellPlaqueFeModel = mm.getModel(MODEL_CELL_PLAQUE_FE);
        BakedModel fuelPlaqueModel = mm.getModel(MODEL_FUEL_PLAQUE);
        BakedModel missing = mm.getMissingModel();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = be.getBlockPos().getX();
        int oy = be.getBlockPos().getY();
        int oz = be.getBlockPos().getZ();
        Direction facing = be.getFacing();
        int ctrlTy = AstralSpireBlueprint.CONTROLLER_TY;
        int ctrlCz = AstralSpireBlueprint.CONTROLLER_CZ;

        if (coreBadgeModel != missing) {
            for (int[] off : AstralSpireBlueprint.CORE_FUNC_OFFSETS) {
                int cx = off[0], ty = off[1], cz = off[2];
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                        new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
                Block blk = level.getBlockState(cursor).getBlock();
                if (!(blk instanceof AstralSpireUnitBlock unitBlk)) continue;
                AstralSpireUnitKind kind = unitBlk.getUnitKind();
                if (kind == AstralSpireUnitKind.BLANK) continue;

                float[] rgb = unitTint(kind);
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, coreBadgeModel,
                        er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        for (AstralSpireBlueprint.CellSlotInfo slot : AstralSpireBlueprint.getCellWallSlots()) {
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                    new BlockPos(slot.cx(), slot.ty() - ctrlTy, slot.cz() - ctrlCz), facing);
            Block blk = level.getBlockState(cursor).getBlock();
            float[] rgb;
            BakedModel plaqueModel;
            if (blk instanceof AstralSpireEnergyCellBlock cellBlk) {
                rgb = cellTint(cellBlk.getTier(), time);
                plaqueModel = cellBlk.getTier().isAe() ? cellPlaqueModel : cellPlaqueFeModel;
            } else if (blk instanceof AstralSpireUnitBlock unitBlk && unitBlk.getUnitKind() != AstralSpireUnitKind.BLANK) {
                rgb = unitTint(unitBlk.getUnitKind());
                plaqueModel = fuelPlaqueModel;
            } else {
                continue;
            }
            if (plaqueModel == missing) continue;
            ps.pushPose();
            ps.translate(slot.cx(), slot.ty(), slot.cz());
            ps.mulPose(Axis.YP.rotationDegrees(slot.inwardYawDeg()));
            renderer.renderModel(ps.last(), vc, null, plaqueModel,
                    er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            ps.popPose();
        }
    }

    private static float[] starTint(VisualState state, CoolantTier coolant, float time) {
        if (state == VisualState.OFFLINE) {
            return new float[]{0.34F, 0.28F, 0.44F};
        }
        if (state == VisualState.FULL) {
            return new float[]{1.0F, 0.88F, 0.48F};
        }
        if (state == VisualState.GENERATING) {
            return switch (coolant) {
                case T3_STELLAR_PERMAFROST -> new float[]{0.56F, 0.88F, 1.0F};
                case T2_GLACIAL_AETHER -> new float[]{0.48F, 0.96F, 0.96F};
                case T1_WATER -> new float[]{0.58F, 0.82F, 1.0F};
                default -> new float[]{1.0F, 0.68F, 0.84F};
            };
        }
        float p = 0.5F + 0.5F * Mth.sin(time * 0.03F);
        return new float[]{1.0F, 0.68F + 0.20F * p, 0.84F - 0.14F * p};
    }

    private static float[] unitTint(AstralSpireUnitKind kind) {
        return switch (kind) {
            case COOLANT -> new float[]{0.48F, 0.90F, 1.0F};
            case SOLID_FUEL -> new float[]{1.0F, 0.64F, 0.34F};
            case FLUID_FUEL -> new float[]{0.42F, 0.78F, 1.0F};
            case CHEMICAL_FUEL -> new float[]{0.86F, 0.52F, 1.0F};
            case DOWNLOAD -> new float[]{0.46F, 0.96F, 0.98F};
            case UPLOAD -> new float[]{0.52F, 1.0F, 0.68F};
            case LINK -> new float[]{0.64F, 0.88F, 1.0F};
            case ANCHOR -> new float[]{0.76F, 0.78F, 1.0F};
            default -> new float[]{0.92F, 0.92F, 0.98F};
        };
    }

    private static float[] cellTint(AstralSpireCellTier tier, float time) {
        if (tier.isGenesis()) {
            float h = (time * 0.015F) % 1.0F;
            int c = Mth.hsvToRgb(h, 0.45F, 1.0F);
            return new float[]{((c >> 16) & 0xFF) / 255.0F, ((c >> 8) & 0xFF) / 255.0F, (c & 0xFF) / 255.0F};
        }
        if (tier.isAe()) {
            return switch (tier) {
                case AE_SAKURA -> new float[]{1.0F, 0.72F, 0.88F};
                case AE_GLACIAL -> new float[]{0.52F, 0.92F, 1.0F};
                case AE_ASTRAL -> new float[]{0.74F, 0.62F, 1.0F};
                case AE_MEMORIAL -> new float[]{1.0F, 0.56F, 0.84F};
                case AE_MIRACLE -> new float[]{1.0F, 0.90F, 0.52F};
                default -> new float[]{0.48F, 1.0F, 0.90F};
            };
        }
        return switch (tier) {
            case FE_SAKURA -> new float[]{1.0F, 0.78F, 0.56F};
            case FE_GLACIAL -> new float[]{0.68F, 0.92F, 0.98F};
            case FE_ASTRAL -> new float[]{0.96F, 0.72F, 0.48F};
            case FE_MEMORIAL -> new float[]{1.0F, 0.64F, 0.46F};
            case FE_MIRACLE -> new float[]{1.0F, 0.86F, 0.36F};
            default -> new float[]{1.0F, 0.96F, 0.62F};
        };
    }
}
