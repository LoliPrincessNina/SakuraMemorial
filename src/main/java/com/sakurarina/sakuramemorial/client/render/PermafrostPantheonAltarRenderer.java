package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity.VisualState;
import com.sakurarina.sakuramemorial.config.SakuraClientConfig;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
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
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

/**
 * Formed-state 3D {@code neoforge:obj} BlockEntityRenderer for <b>Permafrost Pantheon</b>
 * (永凍聖殿, {@code 47 × 46 × 47} — B+C Fusion: Glacial Monolith Cathedral + Snowflake Floor &amp; Sky Halo).
 * <p>
 * Batches ALL cutout draws on {@link Sheets#cutoutBlockSheet()} before ALL translucent draws on
 * {@link Sheets#translucentCullBlockSheet()} to avoid synchronous mid-frame buffer flushes.
 */
public final class PermafrostPantheonAltarRenderer implements BlockEntityRenderer<PermafrostPantheonControllerBlockEntity> {

    public static final ModelResourceLocation MODEL_EXTERIOR_SOLID = standalone("special/permafrost_pantheon_exterior_solid");
    public static final ModelResourceLocation MODEL_EXTERIOR_EMISSIVE = standalone("special/permafrost_pantheon_exterior_emissive");
    public static final ModelResourceLocation MODEL_EXTERIOR_GLASS = standalone("special/permafrost_pantheon_exterior_glass");
    public static final ModelResourceLocation MODEL_SHRINE_PLAQUE = standalone("special/permafrost_pantheon_shrine_plaque");
    public static final ModelResourceLocation MODEL_IO_PORT_BADGE = standalone("special/permafrost_pantheon_io_badge");
    public static final ModelResourceLocation MODEL_PERF_GEM = standalone("special/permafrost_pantheon_perf_gem");
    public static final ModelResourceLocation MODEL_PERF_PARALLEL = standalone("special/permafrost_pantheon_perf_parallel");
    public static final ModelResourceLocation MODEL_PERF_THREAD = standalone("special/permafrost_pantheon_perf_thread");
    public static final ModelResourceLocation MODEL_FORGE_PRISM = standalone("special/permafrost_pantheon_forge_prism");
    public static final ModelResourceLocation MODEL_RUNE_SHIELD = standalone("special/permafrost_pantheon_rune_shield");
    public static final ModelResourceLocation MODEL_SNOWFLAKE_HALO = standalone("special/permafrost_pantheon_snowflake_halo");

    private static final float PRISM_HEIGHT_Y = 6.8F;
    private static final float HALO_LOW_Y = 25.5F;
    private static final float HALO_HIGH_Y = 28.8F;

    private static final ResourceLocation BEAM_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");

    public PermafrostPantheonAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation standalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    public static List<ModelResourceLocation> allObjModels() {
        return List.of(
                MODEL_EXTERIOR_SOLID,
                MODEL_EXTERIOR_EMISSIVE,
                MODEL_EXTERIOR_GLASS,
                MODEL_SHRINE_PLAQUE,
                MODEL_IO_PORT_BADGE,
                MODEL_PERF_GEM,
                MODEL_PERF_PARALLEL,
                MODEL_PERF_THREAD,
                MODEL_FORGE_PRISM,
                MODEL_RUNE_SHIELD,
                MODEL_SNOWFLAKE_HALO
        );
    }

    @Override
    public AABB getRenderBoundingBox(PermafrostPantheonControllerBlockEntity be) {
        BlockPos center = MultiblockBlueprint.toWorldPos(
                be.getBlockPos(),
                new BlockPos(0, -PermafrostPantheonBlueprint.CONTROLLER_TY, -PermafrostPantheonBlueprint.CONTROLLER_CZ),
                be.getFacing()
        );
        return new AABB(
                center.getX() - 26.0, center.getY() - 2.0, center.getZ() - 26.0,
                center.getX() + 27.0, center.getY() + 48.0, center.getZ() + 27.0
        );
    }

    @Override
    public boolean shouldRenderOffScreen(PermafrostPantheonControllerBlockEntity be) {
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
            PermafrostPantheonControllerBlockEntity be,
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
                    ClientMultiblockShellRegistry.StructureKind.PERMAFROST_PANTHEON);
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
        poseStack.translate(0.0, -PermafrostPantheonBlueprint.CONTROLLER_TY, -PermafrostPantheonBlueprint.CONTROLLER_CZ);

        renderAllPasses(be, poseStack, bufferSource, state, time, packedLight, customModel, showVfx);

        poseStack.popPose();
    }

    private void renderAllPasses(
            PermafrostPantheonControllerBlockEntity be,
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
        boolean crafting = state == VisualState.CRAFTING;

        float solidDim = online ? 1.0F : 0.74F;
        float er, eg, eb;
        int emLight;
        if (!online) {
            er = 0.44F; eg = 0.48F; eb = 0.60F;
            emLight = archLight;
        } else if (crafting) {
            float p = 0.96F + 0.04F * Mth.sin(time * 0.14F);
            er = p; eg = 1.0F; eb = 1.0F;
            emLight = fullBright;
        } else {
            float p = 0.90F + 0.04F * Mth.sin(time * 0.05F);
            er = p; eg = p * 0.98F; eb = 1.0F;
            emLight = fullBright;
        }

        // Exact 60s/rev idle (0.30 deg/tick) & 15s/rev crafting (1.20 deg/tick)
        float haloDeg = crafting ? (time * 1.20F) : (online ? time * 0.30F : 0.0F);
        float haloHiDeg = crafting ? (-time * 1.80F) : (online ? -time * 0.45F : 22.5F);
        float shieldOrbitDeg = crafting ? (time * 1.20F) : (online ? time * 0.30F : 0.0F);
        float shieldR = crafting ? 3.35F : (online ? 2.45F : 1.65F);
        float shieldTilt = crafting ? 20.0F : (online ? 8.0F : 0.0F);
        float prismDeg = crafting ? (-time * 1.50F) : (online ? -time * 0.40F : 0.0F);
        float bob = crafting ? (0.34F * Mth.sin(time * 0.095F)) : (online ? 0.20F * Mth.sin(time * 0.045F) : 0.0F);

        float vr = online ? (crafting ? 1.0F : 0.90F) : 0.48F;
        float vg = online ? 1.0F : 0.55F;
        float vb = online ? 1.0F : 0.68F;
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
            // 6 Orbiting B3 Ice-Crystal Rune Shields
            BakedModel shieldModel = mm.getModel(MODEL_RUNE_SHIELD);
            if (shieldModel != missing) {
                for (int i = 0; i < 6; i++) {
                    float angDeg = i * 60.0F + shieldOrbitDeg;
                    float rad = angDeg * Mth.DEG_TO_RAD;
                    float sx = Mth.cos(rad) * shieldR;
                    float sz = Mth.sin(rad) * shieldR;
                    float sy = PRISM_HEIGHT_Y + bob + (online ? 0.16F * Mth.sin(time * 0.08F + i * 1.05F) : 0.0F);
                    ps.pushPose();
                    ps.translate(sx, sy, sz);
                    ps.mulPose(Axis.YP.rotationDegrees(-angDeg + 90.0F));
                    ps.mulPose(Axis.XP.rotationDegrees(shieldTilt));
                    renderer.renderModel(ps.last(), cutoutVc, null, shieldModel,
                            vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                    ps.popPose();
                }
            }

            // Dual Counter-Rotating C3 3D Crystalline Snowflake Sky Halos
            BakedModel haloModel = mm.getModel(MODEL_SNOWFLAKE_HALO);
            if (haloModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, HALO_LOW_Y + bob * 0.5F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(haloDeg));
                renderer.renderModel(ps.last(), cutoutVc, null, haloModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                ps.pushPose();
                ps.translate(0.0F, HALO_HIGH_Y - bob * 0.4F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(haloHiDeg));
                ps.scale(0.62F, 0.62F, 0.62F);
                renderer.renderModel(ps.last(), cutoutVc, null, haloModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // ==================== Pass 2: ALL Translucent OBJ Draws Together ====================
        VertexConsumer glassVc = buf.getBuffer(translucentType);
        if (customModel) {
            BakedModel glassModel = mm.getModel(MODEL_EXTERIOR_GLASS);
            if (glassModel != missing) {
                renderer.renderModel(ps.last(), glassVc, null, glassModel,
                        er, eg, eb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
            }
        }

        if (showVfx) {
            BakedModel prismModel = mm.getModel(MODEL_FORGE_PRISM);
            if (prismModel != missing) {
                float pulse = crafting ? (1.0F + 0.06F * Mth.sin(time * 0.14F)) : 1.0F;
                ps.pushPose();
                ps.translate(0.0F, PRISM_HEIGHT_Y + bob, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(prismDeg));
                ps.scale(pulse, pulse, pulse);
                renderer.renderModel(ps.last(), glassVc, null, prismModel,
                        vr, vg, vb, vLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }

            // ==================== Pass 3: Polar Aurora Beam & Holographic Projections ====================
            if (online) {
                VertexConsumer beamVc = buf.getBuffer(RenderType.beaconBeam(BEAM_TEXTURE, true));
                float coreR = crafting ? 0.34F : 0.16F;
                int coreA = crafting ? 210 : 95;
                drawColumn(ps, beamVc, true, coreR, 1.2F, 35.5F, 218, 248, 255, coreA);

                if (crafting) {
                    VertexConsumer glowVc = buf.getBuffer(RenderType.lightning());
                    drawColumn(ps, glowVc, false, 0.78F, 1.2F, 35.5F, 128, 224, 255, 118);
                    drawColumn(ps, glowVc, false, 1.32F, 1.2F, 35.5F, 168, 148, 255, 52);

                    List<ItemStack> items = be.getClientProjectionItems();
                    if (!items.isEmpty() && be.getLevel() != null) {
                        ItemRenderer itemRenderer = mc.getItemRenderer();
                        int count = items.size();
                        float orbitR = count == 1 ? 0.0F : 2.35F;
                        for (int i = 0; i < count; i++) {
                            ItemStack stack = items.get(i);
                            if (stack.isEmpty()) continue;
                            double ang = (Math.PI * 2.0 * i / count) + time * 0.045;
                            float ix = (float) (Math.cos(ang) * orbitR);
                            float iz = (float) (Math.sin(ang) * orbitR);
                            float iy = 8.4F + 0.32F * Mth.sin(time * 0.11F + i * 1.3F);
                            ps.pushPose();
                            ps.translate(ix, iy, iz);
                            ps.mulPose(Axis.YP.rotationDegrees(time * 2.4F + i * 60.0F));
                            float sc = count == 1 ? 1.75F : 1.25F;
                            ps.scale(sc, sc, sc);
                            itemRenderer.renderStatic(
                                    stack, ItemDisplayContext.GROUND, fullBright,
                                    OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), i
                            );
                            ps.popPose();
                        }
                    }
                }
            }
        }
    }

    private void renderDynamicSlots(
            PermafrostPantheonControllerBlockEntity be,
            Level level,
            ModelManager mm,
            ModelBlockRenderer renderer,
            PoseStack ps,
            VertexConsumer vc,
            RenderType cutoutType,
            float er, float eg, float eb, int emLight, float time
    ) {
        BakedModel shrinePlaqueModel = mm.getModel(MODEL_SHRINE_PLAQUE);
        BakedModel ioBadgeModel = mm.getModel(MODEL_IO_PORT_BADGE);
        BakedModel perfGemModel = mm.getModel(MODEL_PERF_GEM);
        BakedModel missing = mm.getMissingModel();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = be.getBlockPos().getX();
        int oy = be.getBlockPos().getY();
        int oz = be.getBlockPos().getZ();
        Direction facing = be.getFacing();
        int ctrlTy = PermafrostPantheonBlueprint.CONTROLLER_TY;
        int ctrlCz = PermafrostPantheonBlueprint.CONTROLLER_CZ;

        // 1. 288 Quadrant Shrine Slots
        if (shrinePlaqueModel != missing) {
            for (PermafrostPantheonBlueprint.ShrineSlotInfo slot : PermafrostPantheonBlueprint.getShrineSlots()) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                        new BlockPos(slot.cx(), slot.ty() - ctrlTy, slot.cz() - ctrlCz), facing);
                Block blk = level.getBlockState(cursor).getBlock();
                if (!(blk instanceof PermafrostPantheonUnitBlock unitBlk)) continue;
                PermafrostPantheonUnitKind kind = unitBlk.getUnitKind();
                if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) continue;

                float[] rgb = unitTint(kind, time);
                ps.pushPose();
                ps.translate(slot.cx(), slot.ty(), slot.cz());
                ps.mulPose(Axis.YP.rotationDegrees(slot.inwardYawDeg()));
                renderer.renderModel(ps.last(), vc, null, shrinePlaqueModel,
                        er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // 2. 4 Front-Row I/O Unit Slots
        if (ioBadgeModel != missing) {
            for (int[] off : PermafrostPantheonBlueprint.IO_SLOT_OFFSETS) {
                int cx = off[0], ty = off[1], cz = off[2];
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                        new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
                Block blk = level.getBlockState(cursor).getBlock();
                if (!(blk instanceof PermafrostPantheonUnitBlock unitBlk)) continue;
                PermafrostPantheonUnitKind kind = unitBlk.getUnitKind();
                if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) continue;

                float[] rgb = unitTint(kind, time);
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, ioBadgeModel,
                        er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // 3. 6 Interchangeable Core Performance Slots (distinct 3D shapes per category!)
        BakedModel perfParallelModel = mm.getModel(MODEL_PERF_PARALLEL);
        BakedModel perfThreadModel = mm.getModel(MODEL_PERF_THREAD);
        for (int[] off : PermafrostPantheonBlueprint.PERF_SLOT_OFFSETS) {
            int cx = off[0], ty = off[1], cz = off[2];
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                    new BlockPos(cx, ty - ctrlTy, cz - ctrlCz), facing);
            Block blk = level.getBlockState(cursor).getBlock();
            if (!(blk instanceof PermafrostPantheonUnitBlock unitBlk)) continue;
            PermafrostPantheonUnitKind kind = unitBlk.getUnitKind();
            if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) continue;

            BakedModel model = switch (kind.getCategory()) {
                case PARALLEL -> perfParallelModel;
                case THREAD -> perfThreadModel;
                case LINK, ANCHOR, UPLOAD -> ioBadgeModel;
                default -> perfGemModel;
            };
            if (model == missing) continue;
            float[] rgb = unitTint(kind, time);
            ps.pushPose();
            ps.translate(cx, ty, cz);
            renderer.renderModel(ps.last(), vc, null, model,
                    er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            ps.popPose();
        }
    }

    private static float[] unitTint(PermafrostPantheonUnitKind kind, float time) {
        return switch (kind.getCategory()) {
            case PATTERN -> new float[]{0.58F, 0.92F, 1.0F};
            case MODULE -> new float[]{0.82F, 0.66F, 1.0F};
            case CATALYST -> new float[]{1.0F, 0.72F, 0.88F};
            case ITEM_INPUT -> new float[]{0.56F, 1.0F, 0.78F};
            case ITEM_OUTPUT -> new float[]{1.0F, 0.84F, 0.50F};
            case FLUID_INPUT -> new float[]{0.48F, 0.84F, 1.0F};
            case FLUID_OUTPUT -> new float[]{1.0F, 0.66F, 0.52F};
            case UPLOAD -> new float[]{0.64F, 1.0F, 0.90F};
            case LINK -> new float[]{0.62F, 0.92F, 1.0F};
            case ANCHOR -> new float[]{0.68F, 0.86F, 1.0F};
            case SPEED, PARALLEL, THREAD -> tierTint(kind.getTier(), time);
            default -> new float[]{0.92F, 0.94F, 1.0F};
        };
    }

    private static float[] tierTint(PermafrostPantheonTier tier, float time) {
        return switch (tier) {
            case SAKURA -> new float[]{1.0F, 0.74F, 0.88F};
            case GLACIAL -> new float[]{0.56F, 0.94F, 1.0F};
            case ASTRAL -> new float[]{0.76F, 0.64F, 1.0F};
            case MEMORIAL -> new float[]{1.0F, 0.58F, 0.84F};
            case MIRACLE -> new float[]{1.0F, 0.90F, 0.56F};
            case FATHOMLESS -> new float[]{0.52F, 1.0F, 0.90F};
            case GENESIS -> {
                float h = (time * 0.015F) % 1.0F;
                int c = Mth.hsvToRgb(h, 0.45F, 1.0F);
                yield new float[]{((c >> 16) & 0xFF) / 255.0F, ((c >> 8) & 0xFF) / 255.0F, (c & 0xFF) / 255.0F};
            }
            default -> new float[]{0.92F, 0.96F, 1.0F};
        };
    }

    private static void drawColumn(
            PoseStack ps, VertexConsumer vc, boolean beamFormat, float radius, float yMin, float yMax,
            int r, int g, int b, int a
    ) {
        PoseStack.Pose pose = ps.last();
        final int sides = 8;
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;
            addQuadDouble(vc, pose, beamFormat, x0, yMin, z0, x0, yMax, z0, x1, yMax, z1, x1, yMin, z1, r, g, b, a);
        }
    }

    private static void addQuadDouble(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3,
            int r, int g, int b, int a
    ) {
        addQuad(vc, pose, beamFormat, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b, a);
        addQuad(vc, pose, beamFormat, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, r, g, b, a);
    }

    private static void addQuad(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3,
            int r, int g, int b, int a
    ) {
        addV(vc, pose, beamFormat, x0, y0, z0, r, g, b, a, 0.0F, 0.0F);
        addV(vc, pose, beamFormat, x1, y1, z1, r, g, b, a, 0.0F, 1.0F);
        addV(vc, pose, beamFormat, x2, y2, z2, r, g, b, a, 1.0F, 1.0F);
        addV(vc, pose, beamFormat, x3, y3, z3, r, g, b, a, 1.0F, 0.0F);
    }

    private static void addV(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x, float y, float z, int r, int g, int b, int a, float u, float v
    ) {
        if (beamFormat) {
            vc.addVertex(pose, x, y, z)
                    .setColor(r, g, b, a)
                    .setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
        } else {
            vc.addVertex(pose, x, y, z).setColor(r, g, b, a);
        }
    }
}
