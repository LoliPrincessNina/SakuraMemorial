package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity.VisualState;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind;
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
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

/**
 * Formed-state 3D OBJ &amp; Tea-Party Clockwork VFX BlockEntityRenderer for <b>Sakura Wonderland</b>
 * (繁櫻幻夢仙境 — <i>Mad Hatter's Sakura Tea Pavilion</i>, 47 × 48 × 47).
 * <ul>
 *   <li>Loads Wavefront OBJ assets via NeoForge's {@code neoforge:obj} loader registered in
 *       {@code ModelEvent.RegisterAdditional}: solid architecture &amp; twin sakura trees, fullbright
 *       pocket-watch floor dial &amp; AE2 plaques, translucent barrier dome &amp; mushroom caps,
 *       floating crystal teapot prism, dual counter-rotating golden clockwork gear rings, orbiting
 *       porcelain teacups, and glowing molecular pattern cards.</li>
 *   <li>Drives all animations across 4 visual states: {@link VisualState#OFFLINE},
 *       {@link VisualState#STANDBY}, {@link VisualState#ACTIVE}, and {@link VisualState#CATALYZED}.</li>
 * </ul>
 */
public final class SakuraWonderlandCoreRenderer implements BlockEntityRenderer<SakuraWonderlandCoreBlockEntity> {

    public static final ModelResourceLocation MODEL_EXTERIOR_SOLID = standalone("special/sakura_wonderland_exterior_solid");
    public static final ModelResourceLocation MODEL_EXTERIOR_EMISSIVE = standalone("special/sakura_wonderland_exterior_emissive");
    public static final ModelResourceLocation MODEL_EXTERIOR_GLASS = standalone("special/sakura_wonderland_exterior_glass");
    public static final ModelResourceLocation MODEL_TEAPOT = standalone("special/sakura_wonderland_teapot");
    public static final ModelResourceLocation MODEL_CLOCK_RING = standalone("special/sakura_wonderland_clock_ring");
    public static final ModelResourceLocation MODEL_TEACUP = standalone("special/sakura_wonderland_teacup");
    public static final ModelResourceLocation MODEL_PATTERN_CARD = standalone("special/sakura_wonderland_pattern_card");
    public static final ModelResourceLocation MODEL_LINK_BADGE = standalone("special/sakura_wonderland_link_badge");
    public static final ModelResourceLocation MODEL_UNIT_GEM = standalone("special/sakura_wonderland_unit_gem");
    public static final ModelResourceLocation MODEL_PARALLEL_GEM = standalone("special/sakura_wonderland_parallel_gem");
    public static final ModelResourceLocation MODEL_THREAD_GEM = standalone("special/sakura_wonderland_thread_gem");
    public static final ModelResourceLocation MODEL_PATTERN_PLAQUE = standalone("special/sakura_wonderland_pattern_plaque");

    private static final float HEART_HEIGHT_Y = 12.2F;
    private static final ResourceLocation BEAM_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");

    public SakuraWonderlandCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation standalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    public static List<ModelResourceLocation> allObjModels() {
        return List.of(
                MODEL_EXTERIOR_SOLID,
                MODEL_EXTERIOR_EMISSIVE,
                MODEL_EXTERIOR_GLASS,
                MODEL_TEAPOT,
                MODEL_CLOCK_RING,
                MODEL_TEACUP,
                MODEL_PATTERN_CARD,
                MODEL_LINK_BADGE,
                MODEL_UNIT_GEM,
                MODEL_PARALLEL_GEM,
                MODEL_THREAD_GEM,
                MODEL_PATTERN_PLAQUE
        );
    }

    @Override
    public AABB getRenderBoundingBox(SakuraWonderlandCoreBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(
                p.getX() - 26.0, p.getY() - 8.0, p.getZ() - 26.0,
                p.getX() + 27.0, p.getY() + 48.0, p.getZ() + 27.0
        );
    }

    @Override
    public boolean shouldRenderOffScreen(SakuraWonderlandCoreBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return com.sakurarina.sakuramemorial.config.SakuraClientConfig.getMultiblockVfxViewDistance();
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
            SakuraWonderlandCoreBlockEntity be,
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
                    ClientMultiblockShellRegistry.StructureKind.SAKURA_WONDERLAND);
        } else {
            ClientMultiblockShellRegistry.markInactive(be.getBlockPos());
        }

        boolean showVfx = !dismantling && be.isFormed() && be.isShowVfx() && (!wantsCustomModel || customModel);
        if (!customModel && !showVfx) {
            return;
        }

        VisualState state = be.getVisualState();
        float time = (be.getLevel() != null ? (be.getLevel().getGameTime() % 240000L) : 0L) + partialTick;

        // Ground-aligned structure space: origin at (0, ty=0, 0), facing NORTH (-Z) before yaw rotation
        poseStack.pushPose();
        poseStack.translate(0.5, -SakuraWonderlandBlueprint.CORE_TY, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingRotationDegrees(be.getFacing())));

        if (customModel || showVfx) {
            renderAllPasses(be, poseStack, bufferSource, state, time, packedLight, customModel, showVfx);
        }

        poseStack.popPose();
    }

    private void renderAllPasses(
            SakuraWonderlandCoreBlockEntity be,
            PoseStack ps, MultiBufferSource buf, VisualState state, float time, int packedLight,
            boolean customModel, boolean showVfx
    ) {
        Minecraft mc = Minecraft.getInstance();
        ModelManager mm = mc.getModelManager();
        ModelBlockRenderer renderer = mc.getBlockRenderer().getModelRenderer();
        BakedModel missing = mm.getMissingModel();

        int archLight = ProceduralSculptHelper.architecturalLight(packedLight);
        int fullBright = LightTexture.FULL_BRIGHT;
        RenderType cutoutType = Sheets.cutoutBlockSheet();
        RenderType translucentType = Sheets.translucentCullBlockSheet();

        float er, eg, eb;
        int emLight;
        switch (state) {
            case OFFLINE -> {
                er = 0.48F; eg = 0.44F; eb = 0.56F;
                emLight = archLight;
            }
            case STANDBY -> {
                float p = 0.94F + 0.04F * Mth.sin(time * 0.05F);
                er = p; eg = p * 0.97F; eb = 1.0F;
                emLight = fullBright;
            }
            case ACTIVE -> {
                float p = 0.98F + 0.02F * Mth.sin(time * 0.14F);
                er = 1.0F; eg = p * 0.96F; eb = p;
                emLight = fullBright;
            }
            default -> { // CATALYZED — crisp glacial-cyan + lavender-frost bloom
                er = 0.78F; eg = 0.96F; eb = 1.0F;
                emLight = fullBright;
            }
        }

        float bob = switch (state) {
            case OFFLINE -> 0.0F;
            case STANDBY -> 0.25F * Mth.sin(time * 0.045F);
            case ACTIVE -> 0.35F * Mth.sin(time * 0.095F);
            case CATALYZED -> 0.42F * Mth.sin(time * 0.17F);
        };
        float speed = switch (state) {
            case OFFLINE -> 0.0F;
            case STANDBY -> 0.50F;
            case ACTIVE -> 1.55F;
            case CATALYZED -> 3.10F;
        };
        float pourTilt = switch (state) {
            case OFFLINE -> 0.0F;
            case STANDBY -> 8.0F + 3.0F * Mth.sin(time * 0.04F);
            case ACTIVE -> 18.0F + 4.0F * Mth.sin(time * 0.10F);
            case CATALYZED -> 24.0F + 5.0F * Mth.sin(time * 0.18F);
        };

        float rr = state == VisualState.OFFLINE ? 0.55F : (state == VisualState.CATALYZED ? 0.72F : 1.0F);
        float rg = state == VisualState.OFFLINE ? 0.50F : (state == VisualState.CATALYZED ? 0.96F : 0.96F);
        float rb = state == VisualState.OFFLINE ? 0.58F : 1.0F;

        // ==================== Pass 1: ALL Cutout OBJ Draws Together ====================
        VertexConsumer cutoutVc = buf.getBuffer(cutoutType);

        if (customModel) {
            // 1. Solid architectural shell (chessboard plaza, Victorian gazebo, twin sakura trees, 288 cabinets)
            BakedModel solidModel = mm.getModel(MODEL_EXTERIOR_SOLID);
            if (solidModel != missing) {
                float dim = state == VisualState.OFFLINE ? 0.78F : 1.0F;
                renderer.renderModel(ps.last(), cutoutVc, null, solidModel,
                        dim, dim, dim, archLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            // 2. Emissive opaque details (1C golden pocket-watch floor dial & hands, AE2 plaques, card medallions)
            BakedModel emModel = mm.getModel(MODEL_EXTERIOR_EMISSIVE);
            if (emModel != missing) {
                renderer.renderModel(ps.last(), cutoutVc, null, emModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            // 2b. Dynamic functional pedestal badges + installed Pattern Cabinet plaques (#9)
            if (be.getLevel() != null) {
                BakedModel linkBadgeModel = mm.getModel(MODEL_LINK_BADGE);
                BakedModel unitGemModel = mm.getModel(MODEL_UNIT_GEM);
                BakedModel parallelGemModel = mm.getModel(MODEL_PARALLEL_GEM);
                BakedModel threadGemModel = mm.getModel(MODEL_THREAD_GEM);
                BakedModel patternPlaqueModel = mm.getModel(MODEL_PATTERN_PLAQUE);
                BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
                int ox = be.getBlockPos().getX();
                int oy = be.getBlockPos().getY();
                int oz = be.getBlockPos().getZ();
                Direction facing = be.getFacing();
                for (int[] off : SakuraWonderlandBlueprint.FUNC_SLOT_OFFSETS) {
                    int lx = off[0];
                    int lz = off[1];
                    MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, new BlockPos(lx, 0, lz), facing);
                    Block blk = be.getLevel().getBlockState(cursor).getBlock();
                    if (!(blk instanceof SakuraWonderlandUnitBlock unitBlk)) {
                        continue;
                    }
                    SakuraWonderlandUnitKind kind = unitBlk.getUnitKind();
                    SakuraWonderlandUnitKind.Category cat = kind.getCategory();
                    if (cat == SakuraWonderlandUnitKind.Category.BLANK) {
                        continue;
                    }
                    if (cat == SakuraWonderlandUnitKind.Category.LINK) {
                        if (linkBadgeModel != missing) {
                            ps.pushPose();
                            ps.translate(lx, 0.0F, lz);
                            renderer.renderModel(ps.last(), cutoutVc, null, linkBadgeModel,
                                    er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                            ps.popPose();
                        }
                    } else {
                        BakedModel gemModel = switch (cat) {
                            case PARALLEL -> parallelGemModel;
                            case THREAD -> threadGemModel;
                            default -> unitGemModel;
                        };
                        if (gemModel != missing) {
                            float[] rgb = switch (cat) {
                                case SPEED, PARALLEL, THREAD -> tierTint(kind.getTier(), time);
                                case UPLOAD -> new float[]{0.68F, 1.0F, 0.90F};
                                case ANCHOR -> new float[]{0.72F, 0.90F, 1.0F};
                                default -> new float[]{1.0F, 1.0F, 1.0F};
                            };
                            ps.pushPose();
                            ps.translate(lx, 0.0F, lz);
                            renderer.renderModel(ps.last(), cutoutVc, null, gemModel,
                                    er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                            ps.popPose();
                        }
                    }
                }

                // 288 Quadrant Pattern Cabinet slots: render cartridge plaque only when PATTERN unit is installed
                if (patternPlaqueModel != missing) {
                    int coreTy = SakuraWonderlandBlueprint.CORE_TY;
                    int coreCz = SakuraWonderlandBlueprint.CORE_CZ;
                    for (SakuraWonderlandBlueprint.PatternSlotInfo slot : SakuraWonderlandBlueprint.getPatternSlots()) {
                        MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                                new BlockPos(slot.cx(), slot.ty() - coreTy, slot.cz() - coreCz), facing);
                        Block blk = be.getLevel().getBlockState(cursor).getBlock();
                        if (!(blk instanceof SakuraWonderlandUnitBlock unitBlk)
                                || unitBlk.getUnitKind().getCategory() != SakuraWonderlandUnitKind.Category.PATTERN) {
                            continue;
                        }
                        ps.pushPose();
                        ps.translate(slot.cx(), slot.ty(), slot.cz());
                        ps.mulPose(Axis.YP.rotationDegrees(slot.inwardYawDeg()));
                        renderer.renderModel(ps.last(), cutoutVc, null, patternPlaqueModel,
                                er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                        ps.popPose();
                    }
                }
            }
        }

        if (showVfx) {
            // Dual counter-rotating toothed golden pocket-watch gear rings
            BakedModel ringModel = mm.getModel(MODEL_CLOCK_RING);
            if (ringModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, HEART_HEIGHT_Y + bob * 0.5F, 0.0F);
                ps.mulPose(Axis.XP.rotationDegrees(22.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(10.0F));
                ps.mulPose(Axis.YP.rotationDegrees(time * speed));
                renderer.renderModel(ps.last(), cutoutVc, null, ringModel,
                        rr, rg, rb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, HEART_HEIGHT_Y - bob * 0.4F, 0.0F);
                ps.mulPose(Axis.XP.rotationDegrees(-24.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(-14.0F));
                ps.mulPose(Axis.YP.rotationDegrees(-time * speed * 1.18F));
                ps.scale(0.76F, 0.76F, 0.76F);
                renderer.renderModel(ps.last(), cutoutVc, null, ringModel,
                        rr, rg, rb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }

            // Orbiting porcelain teacups & 1B glowing pattern cards
            BakedModel cupModel = mm.getModel(MODEL_TEACUP);
            BakedModel cardModel = mm.getModel(MODEL_PATTERN_CARD);
            if (cupModel != missing || cardModel != missing) {
                int count = state == VisualState.OFFLINE ? 3 : 4;
                for (int i = 0; i < count; i++) {
                    float baseAng = i * (360.0F / count) + time * (speed * 0.85F);
                    float rad = Mth.DEG_TO_RAD * baseAng;
                    float ox = Mth.cos(rad) * 4.4F;
                    float oz = Mth.sin(rad) * 4.4F;
                    float oy = HEART_HEIGHT_Y - 1.1F + 0.35F * Mth.sin(time * 0.06F + i * 1.57F);

                    if (cupModel != missing) {
                        ps.pushPose();
                        ps.translate(ox, oy, oz);
                        ps.mulPose(Axis.YP.rotationDegrees(-baseAng + 90.0F));
                        renderer.renderModel(ps.last(), cutoutVc, null, cupModel,
                                rr, rg, rb, fullBright,
                                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                        ps.popPose();
                    }

                    if (cardModel != missing) {
                        float cAng = baseAng + 45.0F;
                        float cr = Mth.DEG_TO_RAD * cAng;
                        float cx = Mth.cos(cr) * 5.2F;
                        float cz = Mth.sin(cr) * 5.2F;
                        float cy = HEART_HEIGHT_Y + 0.9F + 0.40F * Mth.cos(time * 0.07F + i * 1.3F);
                        ps.pushPose();
                        ps.translate(cx, cy, cz);
                        ps.mulPose(Axis.YP.rotationDegrees(-cAng + 90.0F));
                        ps.mulPose(Axis.ZP.rotationDegrees(10.0F * Mth.sin(time * 0.05F + i)));
                        renderer.renderModel(ps.last(), cutoutVc, null, cardModel,
                                rr, rg, rb, fullBright,
                                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                        ps.popPose();
                    }
                }
            }
        }

        // ==================== Pass 2: ALL Translucent OBJ Draws Together ====================
        VertexConsumer glassVc = buf.getBuffer(translucentType);
        if (customModel) {
            // Dedicated translucent layer (gossamer magical barrier dome, pastel mushroom caps, potion vials)
            BakedModel glassModel = mm.getModel(MODEL_EXTERIOR_GLASS);
            if (glassModel != missing) {
                renderer.renderModel(ps.last(), glassVc, null, glassModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
            }
        }

        if (showVfx) {
            // Translucent faceted crystal teapot prism
            BakedModel teapotModel = mm.getModel(MODEL_TEAPOT);
            if (teapotModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, HEART_HEIGHT_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(state == VisualState.OFFLINE ? 0.0F : time * speed * 0.55F));
                ps.mulPose(Axis.ZP.rotationDegrees(-pourTilt));
                float pulse = state == VisualState.OFFLINE ? 0.92F : (1.0F + 0.04F * Mth.sin(time * 0.12F));
                ps.scale(pulse, pulse, pulse);
                renderer.renderModel(ps.last(), glassVc, null, teapotModel,
                        rr, rg, rb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }

            // ==================== Pass 3: Pouring Molecular Starlight Assembly Beam ====================
            if (state == VisualState.ACTIVE || state == VisualState.CATALYZED) {
                VertexConsumer beamVc = buf.getBuffer(RenderType.beaconBeam(BEAM_TEXTURE, true));
                int br = state == VisualState.CATALYZED ? 128 : 255;
                int bg = state == VisualState.CATALYZED ? 242 : 196;
                int bb = state == VisualState.CATALYZED ? 255 : 238;
                int ba = state == VisualState.CATALYZED ? 150 : 112;
                float beamR = state == VisualState.CATALYZED ? 0.44F : 0.28F;
                float yBot = 5.05F;
                float yTop = HEART_HEIGHT_Y - 1.2F + bob;
                int col = FastColor.ARGB32.color(ba, br, bg, bb);
                for (int i = 0; i < 4; i++) {
                    float a0 = i * Mth.HALF_PI + time * 0.06F;
                    float a1 = (i + 1) * Mth.HALF_PI + time * 0.06F;
                    float x0 = Mth.cos(a0) * beamR, z0 = Mth.sin(a0) * beamR;
                    float x1 = Mth.cos(a1) * beamR, z1 = Mth.sin(a1) * beamR;
                    float vTop = (yTop - yBot) * 0.35F - time * 0.08F;
                    var m = ps.last().pose();
                    beamVc.addVertex(m, x0, yBot, z0).setColor(col).setUv(0.0F, vTop).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0, 1, 0);
                    beamVc.addVertex(m, x1, yBot, z1).setColor(col).setUv(1.0F, vTop).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0, 1, 0);
                    beamVc.addVertex(m, x1, yTop, z1).setColor(col).setUv(1.0F, vTop - 2.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0, 1, 0);
                    beamVc.addVertex(m, x0, yTop, z0).setColor(col).setUv(0.0F, vTop - 2.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0, 1, 0);
                }
            }
        }
    }

    private static float[] tierTint(SakuraWonderlandTier tier, float time) {
        return switch (tier) {
            case SAKURA -> new float[]{1.0F, 0.72F, 0.88F};
            case GLACIAL -> new float[]{0.52F, 0.92F, 1.0F};
            case ASTRAL -> new float[]{0.74F, 0.62F, 1.0F};
            case MEMORIAL -> new float[]{1.0F, 0.56F, 0.84F};
            case MIRACLE -> new float[]{1.0F, 0.88F, 0.48F};
            case FATHOMLESS -> new float[]{0.48F, 1.0F, 0.90F};
            case GENESIS -> {
                float h = (time * 0.015F) % 1.0F;
                int c = Mth.hsvToRgb(h, 0.45F, 1.0F);
                yield new float[]{((c >> 16) & 0xFF) / 255.0F, ((c >> 8) & 0xFF) / 255.0F, (c & 0xFF) / 255.0F};
            }
            default -> new float[]{1.0F, 1.0F, 1.0F};
        };
    }
}
