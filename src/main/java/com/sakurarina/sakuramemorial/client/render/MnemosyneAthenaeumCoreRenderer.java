package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity.VisualState;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageTier;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

/**
 * Formed-state 3D OBJ &amp; Atrium VFX BlockEntityRenderer for the 5th endgame wonder:
 * <b>Mnemosyne Athenaeum</b> (幻憶秘閣, 47 × 64 × 47).
 * <ul>
 *   <li>Loads procedural Wavefront OBJ models via NeoForge's {@code neoforge:obj} loader registered in
 *       {@code ModelEvent.RegisterAdditional}: lit architectural shell, fullbright emissive stained-glass/ports/runes,
 *       floating Memory Crystal, counter-rotating Golden Rune Rings, and Golden Armillary Spire Finial.</li>
 *   <li>Drives all animated components across 3 visual states: {@link VisualState#OFFLINE},
 *       {@link VisualState#STANDBY}, and {@link VisualState#ACTIVE}.</li>
 *   <li>Supports live toggle between Custom 3D OBJ exterior and pure block view via {@link ClientMultiblockShellRegistry}.</li>
 * </ul>
 */
public final class MnemosyneAthenaeumCoreRenderer implements BlockEntityRenderer<MnemosyneAthenaeumCoreBlockEntity> {

    public static final ModelResourceLocation MODEL_EXTERIOR_SOLID = standalone("special/mnemosyne_athenaeum_exterior_solid");
    public static final ModelResourceLocation MODEL_EXTERIOR_EMISSIVE = standalone("special/mnemosyne_athenaeum_exterior_emissive");
    public static final ModelResourceLocation MODEL_EXTERIOR_GLASS = standalone("special/mnemosyne_athenaeum_exterior_glass");
    public static final ModelResourceLocation MODEL_CRYSTAL = standalone("special/mnemosyne_athenaeum_crystal");
    public static final ModelResourceLocation MODEL_RUNE_RING = standalone("special/mnemosyne_athenaeum_rune_ring");
    public static final ModelResourceLocation MODEL_FINIAL = standalone("special/mnemosyne_athenaeum_finial");
    public static final ModelResourceLocation MODEL_LECTERN_DESK = standalone("special/mnemosyne_athenaeum_lectern_desk");
    public static final ModelResourceLocation MODEL_LECTERN_BLANK = standalone("special/mnemosyne_athenaeum_lectern_blank");
    public static final ModelResourceLocation MODEL_HALL_WIRELESS = standalone("special/mnemosyne_athenaeum_hall_wireless");
    public static final ModelResourceLocation MODEL_HALL_IOPORT = standalone("special/mnemosyne_athenaeum_hall_ioport");
    public static final ModelResourceLocation MODEL_HALL_APOTHIC = standalone("special/mnemosyne_athenaeum_hall_apothic");
    public static final ModelResourceLocation MODEL_HALL_ANCHOR = standalone("special/mnemosyne_athenaeum_hall_anchor");
    public static final ModelResourceLocation MODEL_BADGE_STORAGE = standalone("special/mnemosyne_athenaeum_badge_storage");
    public static final ModelResourceLocation MODEL_BADGE_REQUEST = standalone("special/mnemosyne_athenaeum_badge_request");
    public static final ModelResourceLocation MODEL_BADGE_QUANTUM = standalone("special/mnemosyne_athenaeum_badge_quantum");
    public static final ModelResourceLocation MODEL_BADGE_CHANNEL = standalone("special/mnemosyne_athenaeum_badge_channel");
    public static final ModelResourceLocation MODEL_BADGE_CABIN = standalone("special/mnemosyne_athenaeum_badge_cabin");

    private static final float CRYSTAL_HEIGHT_Y = 25.51F;
    private static final float OCULUS_HEIGHT_Y = 60.11F;

    private static final ResourceLocation BEAM_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");

    private final BookModel bookModel;

    public MnemosyneAthenaeumCoreRenderer(BlockEntityRendererProvider.Context context) {
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    private static ModelResourceLocation standalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    public static List<ModelResourceLocation> allObjModels() {
        return List.of(
                MODEL_EXTERIOR_SOLID,
                MODEL_EXTERIOR_EMISSIVE,
                MODEL_EXTERIOR_GLASS,
                MODEL_CRYSTAL,
                MODEL_RUNE_RING,
                MODEL_FINIAL,
                MODEL_LECTERN_DESK,
                MODEL_LECTERN_BLANK,
                MODEL_HALL_WIRELESS,
                MODEL_HALL_IOPORT,
                MODEL_HALL_APOTHIC,
                MODEL_HALL_ANCHOR,
                MODEL_BADGE_STORAGE,
                MODEL_BADGE_REQUEST,
                MODEL_BADGE_QUANTUM,
                MODEL_BADGE_CHANNEL,
                MODEL_BADGE_CABIN
        );
    }

    @Override
    public AABB getRenderBoundingBox(MnemosyneAthenaeumCoreBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(
                p.getX() - 28.0, p.getY() - 6.0, p.getZ() - 28.0,
                p.getX() + 29.0, p.getY() + 64.0, p.getZ() + 29.0
        );
    }

    @Override
    public boolean shouldRenderOffScreen(MnemosyneAthenaeumCoreBlockEntity be) {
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
            MnemosyneAthenaeumCoreBlockEntity be,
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
                    ClientMultiblockShellRegistry.StructureKind.MNEMOSYNE_ATHENAEUM);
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
        poseStack.translate(0.5, -MnemosyneAthenaeumBlueprint.CORE_TY, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingRotationDegrees(be.getFacing())));

        if (customModel || showVfx) {
            renderAllPasses(be, poseStack, bufferSource, state, time, packedLight, customModel, showVfx);
        }

        poseStack.popPose();
    }

    // ==================== NeoForge OBJ Architectural Shell & 3-State Atrium VFX ====================

    private void renderAllPasses(
            MnemosyneAthenaeumCoreBlockEntity be,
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
        int emissiveLight;
        switch (state) {
            case OFFLINE -> {
                er = 0.45F; eg = 0.42F; eb = 0.55F;
                emissiveLight = archLight;
            }
            case STANDBY -> {
                float glow = 0.94F + 0.04F * Mth.sin(time * 0.05F);
                er = glow; eg = glow * 0.98F; eb = 1.0F;
                emissiveLight = fullBright;
            }
            default -> { // ACTIVE
                float glow = 0.98F + 0.02F * Mth.sin(time * 0.14F);
                er = glow; eg = glow; eb = 1.0F;
                emissiveLight = fullBright;
            }
        }

        float bob = switch (state) {
            case OFFLINE -> 0.0F;
            case STANDBY -> 0.35F * Mth.sin(time * 0.045F);
            case ACTIVE -> 0.48F * Mth.sin(time * 0.095F);
        };
        float pulse = switch (state) {
            case OFFLINE -> 0.92F;
            case STANDBY -> 1.0F + 0.04F * Mth.sin(time * 0.055F);
            case ACTIVE -> 1.0F + 0.08F * Mth.sin(time * 0.14F);
        };

        // ==================== Pass 1: ALL Cutout OBJ Draws Together ====================
        VertexConsumer cutoutVc = buf.getBuffer(cutoutType);

        if (customModel) {
            // 1. Solid architectural shell (lit marble, gold trim, spandrels, sakura wood, bookshelves)
            BakedModel solidModel = mm.getModel(MODEL_EXTERIOR_SOLID);
            if (solidModel != missing) {
                float dim = state == VisualState.OFFLINE ? 0.78F : 1.0F;
                renderer.renderModel(ps.last(), cutoutVc, null, solidModel,
                        dim, dim, dim, archLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            // 2. Opaque fullbright emissives (floor rune array, AE2 ports, chandelier drops)
            BakedModel emissiveModel = mm.getModel(MODEL_EXTERIOR_EMISSIVE);
            if (emissiveModel != missing) {
                renderer.renderModel(ps.last(), cutoutVc, null, emissiveModel,
                        er, eg, eb, emissiveLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            }

            // 2b. Dynamic functional units (lectern, 4 central pedestals, 336 wall-mounted unit badges)
            Level level = be.getLevel();
            if (level != null) {
                renderDynamicUnits(be, level, mm, renderer, ps, cutoutVc, cutoutType, er, eg, eb, emissiveLight, archLight, time);
            }

            // 3. Animated Golden Armillary Spire Finial atop the dome oculus
            BakedModel finialModel = mm.getModel(MODEL_FINIAL);
            if (finialModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, OCULUS_HEIGHT_Y, 0.0F);
                float spin = switch (state) {
                    case OFFLINE -> 0.0F;
                    case STANDBY -> time * 0.45F;
                    case ACTIVE -> time * 1.35F;
                };
                ps.mulPose(Axis.YP.rotationDegrees(spin));
                renderer.renderModel(ps.last(), cutoutVc, null, finialModel,
                        1.0F, 1.0F, 1.0F, state == VisualState.OFFLINE ? archLight : fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        if (showVfx) {
            // Counter-Rotating Golden Rune Rings OBJ
            BakedModel ringModel = mm.getModel(MODEL_RUNE_RING);
            if (ringModel != missing) {
                float rSpeed = switch (state) {
                    case OFFLINE -> 0.0F;
                    case STANDBY -> 0.50F;
                    case ACTIVE -> 1.40F;
                };
                float rr = state == VisualState.OFFLINE ? 0.55F : 1.0F;
                float rg = state == VisualState.OFFLINE ? 0.50F : 0.96F;
                float rb = state == VisualState.OFFLINE ? 0.58F : 0.90F;

                // Outer tilted golden rune ring #1
                ps.pushPose();
                ps.translate(0.0F, CRYSTAL_HEIGHT_Y + bob * 0.6F, 0.0F);
                ps.mulPose(Axis.XP.rotationDegrees(26.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(12.0F));
                ps.mulPose(Axis.YP.rotationDegrees(time * rSpeed));
                renderer.renderModel(ps.last(), cutoutVc, null, ringModel,
                        rr, rg, rb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();

                // Counter-rotating golden rune ring #2
                ps.pushPose();
                ps.translate(0.0F, CRYSTAL_HEIGHT_Y - bob * 0.6F, 0.0F);
                ps.mulPose(Axis.XP.rotationDegrees(-26.0F));
                ps.mulPose(Axis.ZP.rotationDegrees(-14.0F));
                ps.mulPose(Axis.YP.rotationDegrees(-time * rSpeed * 0.82F + 35.0F));
                ps.scale(1.06F, 1.06F, 1.06F);
                renderer.renderModel(ps.last(), cutoutVc, null, ringModel,
                        rr, rg, rb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // ==================== Pass 2: ALL Translucent OBJ Draws Together ====================
        VertexConsumer glassVc = buf.getBuffer(translucentType);
        if (customModel) {
            // Dedicated translucent stained-glass shell (sakura dome + 2F/3F stained-glass windows)
            BakedModel glassModel = mm.getModel(MODEL_EXTERIOR_GLASS);
            if (glassModel != missing) {
                renderer.renderModel(ps.last(), glassVc, null, glassModel,
                        er, eg, eb, emissiveLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
            }
        }

        if (showVfx) {
            // Floating Memory Crystal OBJ
            BakedModel crystalModel = mm.getModel(MODEL_CRYSTAL);
            if (crystalModel != missing) {
                ps.pushPose();
                ps.translate(0.0F, CRYSTAL_HEIGHT_Y + bob, 0.0F);
                float crystalSpin = switch (state) {
                    case OFFLINE -> 0.0F;
                    case STANDBY -> time * 0.55F;
                    case ACTIVE -> time * 1.45F;
                };
                ps.mulPose(Axis.YP.rotationDegrees(crystalSpin));
                ps.scale(pulse, pulse, pulse);
                float cr = state == VisualState.OFFLINE ? 0.46F : 1.0F;
                float cg = state == VisualState.OFFLINE ? 0.42F : 1.0F;
                float cb = state == VisualState.OFFLINE ? 0.58F : 1.0F;
                renderer.renderModel(ps.last(), glassVc, null, crystalModel,
                        cr, cg, cb, fullBright,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, translucentType);
                ps.popPose();
            }

            // ==================== Pass 3: Orbiting Akashic Grimoires (BookModel entity pass) ====================
            switch (state) {
                case OFFLINE -> renderOfflineBooks(ps, buf);
                case STANDBY -> renderFloatingGrimoires(ps, buf, time, 12, 0.015F, 0.008F, false);
                case ACTIVE -> renderFloatingGrimoires(ps, buf, time, 16, 0.032F, 0.018F, true);
            }

            // ==================== Pass 4: Luminous Central Memory Tether & Rising Pulse Rings ====================
            if (state != VisualState.OFFLINE) {
                boolean active = state == VisualState.ACTIVE;
                VertexConsumer beamVc = buf.getBuffer(RenderType.beaconBeam(BEAM_TEXTURE, true));
                drawVerticalBeam(ps, beamVc, true, active ? 0.14F : 0.09F, 7.2F, 52.5F,
                        255, active ? 242 : 232, 255, active ? 215 : 155);

                VertexConsumer glowVc = buf.getBuffer(RenderType.lightning());
                drawVerticalBeam(ps, glowVc, false, active ? 0.42F : 0.24F, 7.2F, 52.5F,
                        212, 188, 255, active ? 80 : 45);
                drawRisingMemoryPulses(ps, glowVc, time, active ? 8 : 4, active ? 0.020F : 0.0085F,
                        active ? 1.45F : 0.95F, 255, 188, 244, active ? 128 : 82);
            }
        }
    }

    private void renderDynamicUnits(
            MnemosyneAthenaeumCoreBlockEntity be,
            Level level,
            ModelManager mm,
            ModelBlockRenderer renderer,
            PoseStack ps,
            VertexConsumer vc,
            RenderType cutoutType,
            float er, float eg, float eb, int emLight, int archLight, float time
    ) {
        BakedModel missing = mm.getMissingModel();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = be.getBlockPos().getX();
        int oy = be.getBlockPos().getY();
        int oz = be.getBlockPos().getZ();
        Direction facing = be.getFacing();
        int coreTy = MnemosyneAthenaeumBlueprint.CORE_TY;

        // 1. Lectern slot (0, 5, 0)
        MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, new BlockPos(0, 5 - coreTy, 0), facing);
        Block lecBlk = level.getBlockState(cursor).getBlock();
        boolean hasLectern = lecBlk instanceof MnemosyneAthenaeumUnitBlock u && u.getKind() == MnemosyneUnitKind.LECTERN;
        BakedModel lecModel = mm.getModel(hasLectern ? MODEL_LECTERN_DESK : MODEL_LECTERN_BLANK);
        if (lecModel != missing) {
            ps.pushPose();
            ps.translate(0.0F, 5.0F, 0.0F);
            renderer.renderModel(ps.last(), vc, null, lecModel,
                    1.0F, 1.0F, 1.0F, hasLectern ? emLight : archLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            ps.popPose();
        }

        // 2. 4 Central Hall pedestal toppers (±4, 4, ±4)
        for (int[] off : MnemosyneAthenaeumBlueprint.CENTRAL_HALL_OFFSETS) {
            int cx = off[0], ty = off[1], cz = off[2];
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, new BlockPos(cx, ty - coreTy, cz), facing);
            Block blk = level.getBlockState(cursor).getBlock();
            if (!(blk instanceof MnemosyneAthenaeumUnitBlock unitBlk)) continue;
            MnemosyneUnitKind kind = unitBlk.getKind();
            if (kind == MnemosyneUnitKind.BLANK) continue;

            ModelResourceLocation loc;
            float tr, tg, tb;
            switch (kind.getCategory()) {
                case WIRELESS -> { loc = MODEL_HALL_WIRELESS; tr = 1.0F; tg = 1.0F; tb = 1.0F; }
                case IO_PORT -> { loc = MODEL_HALL_IOPORT; tr = 0.56F; tg = 0.96F; tb = 1.0F; }
                case APOTHIC -> { loc = MODEL_HALL_APOTHIC; tr = 0.90F; tg = 0.62F; tb = 1.0F; }
                case ANCHOR -> { loc = MODEL_HALL_ANCHOR; tr = 0.72F; tg = 0.86F; tb = 1.0F; }
                default -> { continue; }
            }
            BakedModel m = mm.getModel(loc);
            if (m != missing) {
                ps.pushPose();
                ps.translate(cx, ty, cz);
                renderer.renderModel(ps.last(), vc, null, m,
                        er * tr, eg * tg, eb * tb, emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
                ps.popPose();
            }
        }

        // 3. All 336 wall-mounted unit slots (128 storage + 16 request + 16 quantum + 128 channel + 48 cabin)
        BakedModel mStorage = mm.getModel(MODEL_BADGE_STORAGE);
        BakedModel mRequest = mm.getModel(MODEL_BADGE_REQUEST);
        BakedModel mQuantum = mm.getModel(MODEL_BADGE_QUANTUM);
        BakedModel mChannel = mm.getModel(MODEL_BADGE_CHANNEL);
        BakedModel mCabin = mm.getModel(MODEL_BADGE_CABIN);

        for (MnemosyneAthenaeumBlueprint.WallSlotInfo slot : MnemosyneAthenaeumBlueprint.getWallSlots()) {
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz,
                    new BlockPos(slot.cx(), slot.ty() - coreTy, slot.cz()), facing);
            Block blk = level.getBlockState(cursor).getBlock();
            if (!(blk instanceof MnemosyneAthenaeumUnitBlock unitBlk)) continue;
            MnemosyneUnitKind kind = unitBlk.getKind();
            if (kind == MnemosyneUnitKind.BLANK) continue;

            BakedModel badge;
            float[] rgb;
            switch (slot.zone()) {
                case STORAGE -> {
                    badge = mStorage;
                    rgb = storageTint(kind, time);
                }
                case REQUEST -> {
                    badge = mRequest;
                    rgb = new float[]{1.0F, 0.76F, 0.42F};
                }
                case QUANTUM_CRAFTER -> {
                    badge = mQuantum;
                    rgb = new float[]{0.80F, 0.56F, 1.0F};
                }
                case CHANNEL -> {
                    badge = mChannel;
                    rgb = new float[]{0.44F, 0.94F, 1.0F};
                }
                case CABIN -> {
                    badge = mCabin;
                    rgb = new float[]{1.0F, 0.68F, 0.88F};
                }
                default -> { continue; }
            }
            if (badge == missing) continue;
            ps.pushPose();
            ps.translate(slot.cx(), slot.ty(), slot.cz());
            ps.mulPose(Axis.YP.rotationDegrees(slot.inwardYawDeg()));
            renderer.renderModel(ps.last(), vc, null, badge,
                    er * rgb[0], eg * rgb[1], eb * rgb[2], emLight, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, cutoutType);
            ps.popPose();
        }
    }

    private static float[] storageTint(MnemosyneUnitKind kind, float time) {
        if (kind == MnemosyneUnitKind.STORAGE_OMNIVERSE || kind == MnemosyneUnitKind.STORAGE_EVERYTHING
                || kind.getTier() == MnemosyneStorageTier.GENESIS) {
            float h = (time * 0.015F) % 1.0F;
            int c = Mth.hsvToRgb(h, 0.46F, 1.0F);
            return new float[]{((c >> 16) & 0xFF) / 255.0F, ((c >> 8) & 0xFF) / 255.0F, (c & 0xFF) / 255.0F};
        }
        return switch (kind.getCategory()) {
            case STORAGE_BULK -> new float[]{1.0F, 0.84F, 0.44F};
            case STORAGE_UNSTACKABLE -> new float[]{1.0F, 0.62F, 0.56F};
            case STORAGE_OVERFLOW -> new float[]{0.64F, 0.96F, 0.68F};
            case STORAGE_INFINITE -> switch (kind) {
                case INFINITE_FLUIDS -> new float[]{0.42F, 0.82F, 1.0F};
                case INFINITE_TERRAIN -> new float[]{0.56F, 0.92F, 0.58F};
                case INFINITE_STONE -> new float[]{0.78F, 0.82F, 0.88F};
                case INFINITE_FROST -> new float[]{0.64F, 0.96F, 1.0F};
                case INFINITE_DYE -> new float[]{1.0F, 0.64F, 0.92F};
                case INFINITE_SAKURA -> new float[]{1.0F, 0.72F, 0.86F};
                case INFINITE_AE2 -> new float[]{0.68F, 0.62F, 1.0F};
                case INFINITE_ESSENCE -> new float[]{0.88F, 0.58F, 1.0F};
                case INFINITE_MONUMENT -> new float[]{1.0F, 0.82F, 0.65F};
                case INFINITE_CHEMICALS -> new float[]{0.46F, 1.0F, 0.84F};
                default -> new float[]{0.92F, 0.84F, 1.0F};
            };
            case STORAGE_TIERED -> {
                MnemosyneStorageTier tier = kind.getTier();
                if (tier == null) yield new float[]{0.94F, 0.94F, 1.0F};
                yield switch (tier) {
                    case SAKURA -> new float[]{1.0F, 0.72F, 0.86F};
                    case GLACIAL -> new float[]{0.50F, 0.92F, 1.0F};
                    case ASTRAL -> new float[]{0.74F, 0.62F, 1.0F};
                    case MEMORIAL -> new float[]{1.0F, 0.56F, 0.84F};
                    case MIRACLE -> new float[]{1.0F, 0.88F, 0.48F};
                    case FATHOMLESS -> new float[]{0.48F, 1.0F, 0.90F};
                    default -> new float[]{1.0F, 1.0F, 1.0F};
                };
            }
            default -> new float[]{0.94F, 0.94F, 1.0F};
        };
    }

    // ==================== Floating Akashic Grimoires ====================

    private void renderOfflineBooks(PoseStack ps, MultiBufferSource buf) {
        VertexConsumer bookVc = EnchantTableRenderer.BOOK_LOCATION.buffer(buf, RenderType::entitySolid);
        int dimTint = FastColor.ARGB32.color(255, 130, 118, 155);
        for (int i = 0; i < 6; i++) {
            float angle = (float) (Math.PI * 2.0 * i / 6.0);
            float r = 6.2F;
            ps.pushPose();
            ps.translate(Mth.cos(angle) * r, CRYSTAL_HEIGHT_Y - 5.5F, Mth.sin(angle) * r);
            ps.mulPose(Axis.YP.rotation(-angle));
            ps.mulPose(Axis.ZP.rotationDegrees(78.0F));
            ps.scale(0.95F, 0.95F, 0.95F);
            this.bookModel.setupAnim(0.0F, 0.0F, 0.0F, 0.0F);
            this.bookModel.render(ps, bookVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, dimTint);
            ps.popPose();
        }
    }

    private void renderFloatingGrimoires(
            PoseStack ps,
            MultiBufferSource buf,
            float time,
            int totalBooks,
            float angularSpeed,
            float riseSpeed,
            boolean active
    ) {
        VertexConsumer bookVc = EnchantTableRenderer.BOOK_LOCATION.buffer(buf, RenderType::entityTranslucent);
        int perStrand = totalBooks / 2;

        for (int i = 0; i < totalBooks; i++) {
            int strand = i & 1;
            int idx = i / 2;

            float phase = ((idx / (float) perStrand) + time * riseSpeed) % 1.0F;
            float y = (CRYSTAL_HEIGHT_Y - 12.0F) + phase * 24.0F;

            float edgeFade = Mth.clamp(Math.min(phase, 1.0F - phase) * 5.0F, 0.0F, 1.0F);
            int alpha = (int) ((active ? 245 : 220) * edgeFade);
            if (alpha <= 8) {
                continue;
            }

            float waistBoost = Mth.sin(phase * Mth.PI);
            float radius = (active ? 6.4F : 6.0F) + 1.8F * waistBoost;

            float helixAngle = time * angularSpeed + phase * (float) (Math.PI * 3.0) + strand * Mth.PI;
            float bx = Mth.cos(helixAngle) * radius;
            float bz = Mth.sin(helixAngle) * radius;
            float localBob = 0.22F * Mth.sin(time * (active ? 0.12F : 0.06F) + i * 1.3F);

            int tint = switch (i % 4) {
                case 0 -> FastColor.ARGB32.color(alpha, 255, 212, 238);
                case 1 -> FastColor.ARGB32.color(alpha, 206, 236, 255);
                case 2 -> FastColor.ARGB32.color(alpha, 228, 212, 255);
                default -> FastColor.ARGB32.color(alpha, 255, 248, 252);
            };

            float flipWave = (time * (active ? 0.075F : 0.032F) + i * 0.37F) % 1.0F;
            float rightFlip = Mth.clamp(Mth.sin(flipWave * Mth.PI), 0.0F, 1.0F);
            float leftFlip = Mth.clamp(Mth.sin(((flipWave + 0.5F) % 1.0F) * Mth.PI) * 0.65F, 0.0F, 1.0F);
            float openAmount = (active ? 1.18F : 0.98F) + 0.14F * Mth.sin(time * 0.06F + i);

            ps.pushPose();
            ps.translate(bx, y + localBob, bz);
            ps.mulPose(Axis.YP.rotation(-helixAngle + Mth.HALF_PI * 0.35F));
            ps.mulPose(Axis.ZP.rotationDegrees(62.0F + 8.0F * Mth.sin(time * 0.05F + i)));
            float scale = (active ? 1.15F : 1.02F) * (0.88F + 0.20F * waistBoost);
            ps.scale(scale, scale, scale);

            this.bookModel.setupAnim(0.0F, leftFlip, rightFlip, openAmount);
            this.bookModel.render(ps, bookVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tint);
            ps.popPose();
        }
    }

    // ==================== Conduit & Pulse Ring Primitives ====================

    private static void drawRisingMemoryPulses(
            PoseStack ps, VertexConsumer glowVc,
            float time, int count, float speed, float maxRadius,
            int r, int g, int b, int maxAlpha
    ) {
        for (int i = 0; i < count; i++) {
            float phase = ((i / (float) count) + time * speed) % 1.0F;
            float y = 8.0F + phase * 43.0F;
            float fade = Mth.sin(phase * Mth.PI);
            int alpha = (int) (maxAlpha * fade);
            if (alpha <= 4) {
                continue;
            }
            float radius = 0.45F + (maxRadius - 0.45F) * (0.35F + 0.65F * fade);
            ps.pushPose();
            ps.translate(0.0F, y, 0.0F);
            ps.mulPose(Axis.YP.rotationDegrees(time * 0.8F + i * 45.0F));
            drawFlatOctagonRing(ps, glowVc, false, radius, 0.09F, r, g, b, alpha);
            ps.popPose();
        }
    }

    private static void drawFlatOctagonRing(
            PoseStack ps, VertexConsumer vc, boolean beamFormat,
            float radius, float halfWidth,
            int r, int g, int b, int a
    ) {
        PoseStack.Pose pose = ps.last();
        final int sides = 8;
        float rIn = Math.max(0.05F, radius - halfWidth);
        float rOut = radius + halfWidth;
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            putQuadDoubleSided(vc, pose, beamFormat,
                    rIn * c0, 0, rIn * s0,
                    rOut * c0, 0, rOut * s0,
                    rOut * c1, 0, rOut * s1,
                    rIn * c1, 0, rIn * s1,
                    r, g, b, a);
        }
    }

    private static void drawVerticalBeam(
            PoseStack ps, VertexConsumer vc, boolean beamFormat,
            float radius, float yMin, float yMax,
            int r, int g, int b, int a
    ) {
        PoseStack.Pose pose = ps.last();
        final int sides = 8;
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;
            putQuadDoubleSided(vc, pose, beamFormat,
                    x0, yMin, z0,
                    x0, yMax, z0,
                    x1, yMax, z1,
                    x1, yMin, z1,
                    r, g, b, a);
        }
    }

    private static void putQuadDoubleSided(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            int r, int g, int b, int a
    ) {
        putQuad(vc, pose, beamFormat, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b, a);
        putQuad(vc, pose, beamFormat, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, r, g, b, a);
    }

    private static void putQuad(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            int r, int g, int b, int a
    ) {
        addV(vc, pose, beamFormat, x0, y0, z0, r, g, b, a, 0.0F, 0.0F);
        addV(vc, pose, beamFormat, x1, y1, z1, r, g, b, a, 0.0F, 1.0F);
        addV(vc, pose, beamFormat, x2, y2, z2, r, g, b, a, 1.0F, 1.0F);
        addV(vc, pose, beamFormat, x3, y3, z3, r, g, b, a, 1.0F, 0.0F);
    }

    private static void addV(
            VertexConsumer vc, PoseStack.Pose pose, boolean beamFormat,
            float x, float y, float z,
            int r, int g, int b, int a, float u, float v
    ) {
        if (beamFormat) {
            vc.addVertex(pose, x, y, z)
                    .setColor(r, g, b, a)
                    .setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
        } else {
            vc.addVertex(pose, x, y, z)
                    .setColor(r, g, b, a);
        }
    }
}
