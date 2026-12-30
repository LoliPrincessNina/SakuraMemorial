package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.DreamwandAnimationMode;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.network.SyncDreamwandAnimationPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side renderer for Dreamwand's 3 animated build/dismantle modes:
 * <ul>
 *   <li>{@link DreamwandAnimationMode#MINIMAL} — subtle pop-in/out glow boxes &amp; particles.</li>
 *   <li>{@link DreamwandAnimationMode#SAKURA_RING} — counter-rotating Sakura/Cyan octagonal magic-circle scan ring,
 *       golden compass spokes, guide beam, wave pop-boxes, and completion shockwave.</li>
 *   <li>{@link DreamwandAnimationMode#STAR_STREAM} — curved quadratic-Bezier starlight comet streams flying
 *       between the controller nexus and each block arriving/leaving in lockstep with ME storage.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class DreamwandAnimationRenderer {

    private static final long STALE_TIMEOUT_TICKS = 40L;
    private static final int FLASH_DURATION_TICKS = 6;
    private static final int SHOCKWAVE_DURATION_TICKS = 18;
    private static final ResourceLocation TEX_SAKURA_OUTER =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/misc/sakura_mirage_outer.png");
    private static final ResourceLocation TEX_SAKURA_INNER =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/misc/sakura_mirage_inner.png");

    private record BlueprintFootprint(BlockPos localCenter, float radius) {
    }

    private static final class PopEffect {
        final BlockPos pos;
        final float r, g, b;
        int age;
        final int maxAge;

        PopEffect(BlockPos pos, int rgb, int maxAge) {
            this.pos = pos;
            this.r = ((rgb >> 16) & 0xFF) / 255.0F;
            this.g = ((rgb >> 8) & 0xFF) / 255.0F;
            this.b = (rgb & 0xFF) / 255.0F;
            this.age = 0;
            this.maxAge = Math.max(2, maxAge);
        }
    }

    private static final class StreamEffect {
        final BlockPos targetPos;
        int age;
        final int maxAge;

        StreamEffect(BlockPos targetPos, int maxAge) {
            this.targetPos = targetPos;
            this.age = 0;
            this.maxAge = Math.max(2, maxAge);
        }
    }

    private static final class AnimSession {
        final BlockPos controllerPos;
        final Direction facing;
        DreamwandAnimationMode mode;
        boolean dismantle;
        DreamwandBlueprint blueprint;
        byte status;
        float prevScanY;
        float scanY;
        float radius;
        double centerX;
        double centerZ;
        long lastSyncTick;
        int finishAge = 0;
        final List<PopEffect> pops = new ArrayList<>();
        final List<StreamEffect> streams = new ArrayList<>();

        AnimSession(BlockPos controllerPos, Direction facing, DreamwandAnimationMode mode,
                    boolean dismantle, DreamwandBlueprint blueprint, float scanY, long tick) {
            this.controllerPos = controllerPos.immutable();
            this.facing = facing;
            this.mode = mode;
            this.dismantle = dismantle;
            this.blueprint = blueprint;
            this.status = SyncDreamwandAnimationPayload.STATUS_UPDATE;
            this.prevScanY = scanY;
            this.scanY = scanY;
            this.lastSyncTick = tick;
            recomputeCenter();
        }

        void recomputeCenter() {
            BlueprintFootprint fp = getFootprint(blueprint);
            BlockPos rotated = MultiblockBlueprint.transformOffset(fp.localCenter, facing);
            this.centerX = controllerPos.getX() + rotated.getX() + 0.5;
            this.centerZ = controllerPos.getZ() + rotated.getZ() + 0.5;
            this.radius = fp.radius;
        }
    }

    private static final Map<DreamwandBlueprint, BlueprintFootprint> FOOTPRINT_CACHE =
            new EnumMap<>(DreamwandBlueprint.class);
    private static final Map<Long, AnimSession> SESSIONS = new ConcurrentHashMap<>();
    private static volatile ResourceKey<Level> activeDim = null;
    private static volatile long clientTick = 0L;

    private DreamwandAnimationRenderer() {
    }

    private static BlueprintFootprint getFootprint(DreamwandBlueprint bpType) {
        return FOOTPRINT_CACHE.computeIfAbsent(bpType, type -> {
            MultiblockBlueprint bp = type.getBlueprint();
            if (bp == null || bp.getEntries().isEmpty()) {
                return new BlueprintFootprint(BlockPos.ZERO, 12.0F);
            }
            int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
            int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
            for (MultiblockBlueprint.Entry e : bp.getEntries()) {
                BlockPos p = e.localOffset();
                if (p.getX() < minX) minX = p.getX();
                if (p.getX() > maxX) maxX = p.getX();
                if (p.getZ() < minZ) minZ = p.getZ();
                if (p.getZ() > maxZ) maxZ = p.getZ();
            }
            int cx = Math.round((minX + maxX) * 0.5F);
            int cz = Math.round((minZ + maxZ) * 0.5F);
            float rad = Math.max(maxX - minX, maxZ - minZ) * 0.5F + 1.2F;
            return new BlueprintFootprint(new BlockPos(cx, 0, cz), Math.max(6.0F, rad));
        });
    }

    public static boolean isDismantling(BlockPos controllerPos) {
        AnimSession s = SESSIONS.get(controllerPos.asLong());
        return s != null && s.dismantle && s.status == SyncDreamwandAnimationPayload.STATUS_UPDATE;
    }

    public static void handlePayload(SyncDreamwandAnimationPayload p) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        ResourceKey<Level> dim = level.dimension();
        if (activeDim != dim) {
            SESSIONS.clear();
            activeDim = dim;
        }
        long key = p.controllerPos().asLong();
        DreamwandAnimationMode mode = DreamwandAnimationMode.byOrdinal(p.animModeOrdinal());
        DreamwandBlueprint bp = DreamwandBlueprint.byOrdinal(p.blueprintOrdinal());

        if (p.status() == SyncDreamwandAnimationPayload.STATUS_ABORTED) {
            SESSIONS.remove(key);
            return;
        }

        AnimSession s = SESSIONS.get(key);
        if (s == null) {
            s = new AnimSession(p.controllerPos(), p.facing(), mode, p.dismantle(), bp, p.scanY(), clientTick);
            SESSIONS.put(key, s);
            if (s.dismantle) {
                ClientMultiblockShellRegistry.markInactive(s.controllerPos);
            }
        }
        s.mode = mode;
        s.dismantle = p.dismantle();
        s.blueprint = bp;
        s.prevScanY = s.scanY;
        s.scanY = p.scanY();
        s.lastSyncTick = clientTick;
        s.status = p.status();
        if (s.dismantle && s.status == SyncDreamwandAnimationPayload.STATUS_UPDATE) {
            ClientMultiblockShellRegistry.markInactive(s.controllerPos);
        }

        long[] primPos = p.primaryPositions();
        int[] primCol = p.primaryColors();
        int popLife = (mode == DreamwandAnimationMode.STAR_STREAM) ? 5 : FLASH_DURATION_TICKS;
        for (int i = 0; i < primPos.length && i < primCol.length; i++) {
            BlockPos bpos = BlockPos.of(primPos[i]);
            s.pops.add(new PopEffect(bpos, primCol[i], popLife));
            if (i % 3 == 0) {
                spawnSampleParticles(level, bpos, s.mode, s.dismantle);
            }
        }

        if (mode == DreamwandAnimationMode.STAR_STREAM) {
            long[] lPos = p.launchedPositions();
            int flight = Math.max(3, p.flightTicks());
            for (long pos : lPos) {
                s.streams.add(new StreamEffect(BlockPos.of(pos), flight));
            }
        }

        if (mode == DreamwandAnimationMode.SAKURA_RING && s.status == SyncDreamwandAnimationPayload.STATUS_UPDATE) {
            for (int i = 0; i < 3; i++) {
                double ang = (clientTick * 0.25 + i * (Math.PI * 2.0 / 3.0));
                double px = s.centerX + Math.cos(ang) * s.radius;
                double pz = s.centerZ + Math.sin(ang) * s.radius;
                level.addParticle(i == 0 ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.END_ROD,
                        px, s.scanY, pz, 0.0, s.dismantle ? -0.04 : 0.04, 0.0);
            }
        }

        if (s.status == SyncDreamwandAnimationPayload.STATUS_FINISHED) {
            s.finishAge = 0;
            if (mode == DreamwandAnimationMode.SAKURA_RING) {
                for (int i = 0; i < 24; i++) {
                    double ang = Math.PI * 2.0 * i / 24.0;
                    double px = s.centerX + Math.cos(ang) * (s.radius * 0.6);
                    double pz = s.centerZ + Math.sin(ang) * (s.radius * 0.6);
                    level.addParticle(ParticleTypes.CHERRY_LEAVES,
                            px, s.scanY, pz, Math.cos(ang) * 0.14, 0.08, Math.sin(ang) * 0.14);
                }
            }
        }
    }

    private static void spawnSampleParticles(
            ClientLevel level, BlockPos pos, DreamwandAnimationMode mode, boolean dismantle
    ) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        double vy = dismantle ? -0.05 : 0.06;
        if (mode == DreamwandAnimationMode.MINIMAL) {
            level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, vy * 0.5, 0.0);
            if ((pos.asLong() & 1L) == 0L) {
                level.addParticle(ParticleTypes.CHERRY_LEAVES, x, y + 0.2, z, 0.0, vy, 0.0);
            }
        } else {
            level.addParticle(dismantle ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.END_ROD, x, y, z, 0.0, vy, 0.0);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        clientTick++;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            SESSIONS.clear();
            activeDim = null;
            return;
        }
        if (activeDim != null && activeDim != level.dimension()) {
            SESSIONS.clear();
            activeDim = level.dimension();
            return;
        }
        if (SESSIONS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Long, AnimSession>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            AnimSession s = it.next().getValue();
            s.pops.removeIf(pe -> ++pe.age >= pe.maxAge);
            s.streams.removeIf(se -> ++se.age >= se.maxAge);

            if (s.status == SyncDreamwandAnimationPayload.STATUS_FINISHED) {
                s.finishAge++;
                if (s.finishAge >= SHOCKWAVE_DURATION_TICKS && s.pops.isEmpty() && s.streams.isEmpty()) {
                    it.remove();
                }
            } else if (clientTick - s.lastSyncTick > STALE_TIMEOUT_TICKS) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || SESSIONS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);

        VertexConsumer fillVc = buf.getBuffer(RenderType.debugFilledBox());
        for (AnimSession s : SESSIONS.values()) {
            renderFills(ps, fillVc, s, partialTick);
        }
        buf.endBatch(RenderType.debugFilledBox());

        VertexConsumer lineVc = buf.getBuffer(RenderType.lines());
        for (AnimSession s : SESSIONS.values()) {
            renderLines(ps, lineVc, s, partialTick);
        }
        buf.endBatch(RenderType.lines());

        boolean hasSakuraMirage = false;
        for (AnimSession s : SESSIONS.values()) {
            if (s.mode == DreamwandAnimationMode.SAKURA_RING) {
                hasSakuraMirage = true;
                break;
            }
        }
        if (hasSakuraMirage) {
            renderSakuraMiragePass(ps, buf, partialTick);
        }

        ps.popPose();
    }

    private static void renderFills(PoseStack ps, VertexConsumer vc, AnimSession s, float partialTick) {
        float time = clientTick + partialTick;

        // 1. Pop flash boxes (MINIMAL / subdued SAKURA_RING shimmer / STAR_STREAM arrival)
        for (PopEffect pe : s.pops) {
            float u = Mth.clamp((pe.age + partialTick) / pe.maxAge, 0.0F, 1.0F);
            float scale = s.dismantle
                    ? Mth.lerp(u, 0.50F, 0.08F)
                    : Mth.lerp(u, 0.12F, 0.52F);
            float baseAlpha = s.mode == DreamwandAnimationMode.STAR_STREAM ? 0.55F
                    : (s.mode == DreamwandAnimationMode.SAKURA_RING ? 0.34F : 0.42F);
            float alpha = (1.0F - u) * baseAlpha;
            float cx = pe.pos.getX() + 0.5F;
            float cy = pe.pos.getY() + 0.5F;
            float cz = pe.pos.getZ() + 0.5F;
            float r = s.mode == DreamwandAnimationMode.STAR_STREAM ? Mth.lerp(u, 1.0F, pe.r)
                    : (s.mode == DreamwandAnimationMode.SAKURA_RING ? Mth.lerp(1.0F - u, pe.r, 1.0F) : pe.r);
            float g = s.mode == DreamwandAnimationMode.STAR_STREAM ? Mth.lerp(u, 0.94F, pe.g)
                    : (s.mode == DreamwandAnimationMode.SAKURA_RING ? Mth.lerp(1.0F - u, pe.g, 0.84F) : pe.g);
            float b = s.mode == DreamwandAnimationMode.STAR_STREAM ? Mth.lerp(u, 0.72F, pe.b)
                    : (s.mode == DreamwandAnimationMode.SAKURA_RING ? Mth.lerp(1.0F - u, pe.b, 0.96F) : pe.b);
            LevelRenderer.addChainedFilledBoxVertices(
                    ps, vc,
                    cx - scale, cy - scale, cz - scale,
                    cx + scale, cy + scale, cz + scale,
                    r, g, b, alpha
            );
        }

        // 2. STAR_STREAM pulsing controller nexus + glowing comet heads + draining dismantle box
        if (s.mode == DreamwandAnimationMode.STAR_STREAM) {
            double nx = s.controllerPos.getX() + 0.5;
            double ny = s.controllerPos.getY() + 0.5;
            double nz = s.controllerPos.getZ() + 0.5;
            float pulse = 0.62F + 0.10F * Mth.sin(time * 0.28F);
            LevelRenderer.addChainedFilledBoxVertices(
                    ps, vc,
                    nx - pulse, ny - pulse, nz - pulse,
                    nx + pulse, ny + pulse, nz + pulse,
                    1.0F, 0.72F, 0.88F, 0.34F
            );

            for (StreamEffect se : s.streams) {
                float u = Mth.clamp((se.age + partialTick) / se.maxAge, 0.0F, 1.0F);
                double[] p = evalBezier(s, se.targetPos, u);
                float hs = 0.24F;
                float r = Mth.lerp(u, 1.0F, 1.0F);
                float g = Mth.lerp(u, 0.58F, 0.90F);
                float b = Mth.lerp(u, 0.86F, 0.52F);
                LevelRenderer.addChainedFilledBoxVertices(
                        ps, vc,
                        p[0] - hs, p[1] - hs, p[2] - hs,
                        p[0] + hs, p[1] + hs, p[2] + hs,
                        r, g, b, 0.72F
                );
                if (s.dismantle) {
                    float tx = se.targetPos.getX();
                    float ty = se.targetPos.getY();
                    float tz = se.targetPos.getZ();
                    LevelRenderer.addChainedFilledBoxVertices(
                            ps, vc,
                            tx + 0.04, ty + 0.04, tz + 0.04,
                            tx + 0.96, ty + 0.96, tz + 0.96,
                            1.0F, 0.84F, 0.44F, (1.0F - u) * 0.26F
                    );
                }
            }
        }
    }

    private static void renderLines(PoseStack ps, VertexConsumer vc, AnimSession s, float partialTick) {
        PoseStack.Pose pose = ps.last();

        // Crisp outline around popping blocks so contact with the magic circle reads clearly
        float popLineScale = s.mode == DreamwandAnimationMode.SAKURA_RING ? 0.78F : 0.85F;
        for (PopEffect pe : s.pops) {
            float u = Mth.clamp((pe.age + partialTick) / pe.maxAge, 0.0F, 1.0F);
            float scale = s.dismantle
                    ? Mth.lerp(u, 0.51F, 0.10F)
                    : Mth.lerp(u, 0.14F, 0.53F);
            float cx = pe.pos.getX() + 0.5F;
            float cy = pe.pos.getY() + 0.5F;
            float cz = pe.pos.getZ() + 0.5F;
            LevelRenderer.renderLineBox(
                    ps, vc,
                    cx - scale, cy - scale, cz - scale,
                    cx + scale, cy + scale, cz + scale,
                    1.0F, 0.88F, 0.96F, (1.0F - u) * popLineScale
            );
        }

        // STAR_STREAM 5-segment tapering Bezier trails + dismantle target wireframes
        if (s.mode == DreamwandAnimationMode.STAR_STREAM) {
            for (StreamEffect se : s.streams) {
                float uHead = Mth.clamp((se.age + partialTick) / se.maxAge, 0.0F, 1.0F);
                int segs = 5;
                double tailSpan = 0.28;
                double[] prev = evalBezier(s, se.targetPos, Math.max(0.0, uHead - tailSpan));
                for (int k = 1; k <= segs; k++) {
                    float tSeg = k / (float) segs;
                    double uSeg = Math.max(0.0, uHead - tailSpan * (1.0 - tSeg));
                    double[] cur = evalBezier(s, se.targetPos, uSeg);
                    float r = Mth.lerp(tSeg, 0.46F, 1.0F);
                    float g = Mth.lerp(tSeg, 0.92F, 0.84F);
                    float b = Mth.lerp(tSeg, 1.0F, 0.58F);
                    float a = Mth.lerp(tSeg, 0.16F, 0.95F);
                    addLineSeg(vc, pose, prev[0], prev[1], prev[2], cur[0], cur[1], cur[2], r, g, b, a);
                    prev = cur;
                }
                if (s.dismantle) {
                    LevelRenderer.renderLineBox(
                            ps, vc,
                            se.targetPos.getX() + 0.01, se.targetPos.getY() + 0.01, se.targetPos.getZ() + 0.01,
                            se.targetPos.getX() + 0.99, se.targetPos.getY() + 0.99, se.targetPos.getZ() + 0.99,
                            1.0F, 0.86F, 0.46F, (1.0F - uHead) * 0.85F
                    );
                }
            }
        }
    }

    private static double[] evalBezier(AnimSession s, BlockPos targetPos, double u) {
        double cx = s.controllerPos.getX() + 0.5;
        double cy = s.controllerPos.getY() + 0.5;
        double cz = s.controllerPos.getZ() + 0.5;
        double tx = targetPos.getX() + 0.5;
        double ty = targetPos.getY() + 0.5;
        double tz = targetPos.getZ() + 0.5;

        double sx = s.dismantle ? tx : cx;
        double sy = s.dismantle ? ty : cy;
        double sz = s.dismantle ? tz : cz;
        double ex = s.dismantle ? cx : tx;
        double ey = s.dismantle ? cy : ty;
        double ez = s.dismantle ? cz : tz;

        double hDist = Math.hypot(ex - sx, ez - sz);
        double mx = (sx + ex) * 0.5;
        double my = Math.max(sy, ey) + 4.5 + 0.18 * hDist;
        double mz = (sz + ez) * 0.5;

        double inv = 1.0 - u;
        return new double[]{
                inv * inv * sx + 2.0 * inv * u * mx + u * u * ex,
                inv * inv * sy + 2.0 * inv * u * my + u * u * ey,
                inv * inv * sz + 2.0 * inv * u * mz + u * u * ez
        };
    }

    private static void renderSakuraMiragePass(PoseStack ps, MultiBufferSource.BufferSource buf, float partialTick) {
        float time = clientTick + partialTick;
        RenderType outerRt = RenderType.beaconBeam(TEX_SAKURA_OUTER, true);
        RenderType innerRt = RenderType.beaconBeam(TEX_SAKURA_INNER, true);
        RenderType whiteRt = RenderType.beaconBeam(ProceduralSculptHelper.WHITE_TEX, true);

        // Pass 1: Outer astrolabe & octagram disc + miniature fast-spinning starlight core crest
        VertexConsumer outerVc = buf.getBuffer(outerRt);
        for (AnimSession s : SESSIONS.values()) {
            if (s.mode != DreamwandAnimationMode.SAKURA_RING) {
                continue;
            }
            boolean fin = s.status == SyncDreamwandAnimationPayload.STATUS_FINISHED;
            float u = fin ? Mth.clamp((s.finishAge + partialTick) / SHOCKWAVE_DURATION_TICKS, 0.0F, 1.0F) : 0.0F;
            float fade = fin ? (1.0F - u) * (1.0F - u) : 1.0F;
            if (fade <= 0.005F) {
                continue;
            }
            float ry = Mth.lerp(partialTick, s.prevScanY, s.scanY);
            float rOut = s.radius * 1.06F * (fin ? 1.0F + 0.32F * u : 1.0F);
            float speedMul = fin ? 1.8F : 1.0F;
            float rotOuter = time * speedMul * (s.dismantle ? -0.022F : 0.022F);

            int oa = Math.round(232 * fade);
            int outerCol = s.dismantle
                    ? FastColor.ARGB32.color(oa, 255, 228, 204)
                    : FastColor.ARGB32.color(oa, 255, 244, 252);
            drawTexturedDiscQuad(ps, outerVc, s.centerX, ry, s.centerZ, rOut, rotOuter, outerCol);

            if (!fin) {
                float rCore = Math.min(3.4F, rOut * 0.20F);
                int coreCol = FastColor.ARGB32.color(205, 210, 248, 255);
                drawTexturedDiscQuad(ps, outerVc, s.centerX, ry + 0.07F, s.centerZ, rCore, rotOuter * 2.3F, coreCol);
            }
        }
        buf.endBatch(outerRt);

        // Pass 2: Counter-rotating 5-petaled notched sakura blossom mandala disc
        VertexConsumer innerVc = buf.getBuffer(innerRt);
        for (AnimSession s : SESSIONS.values()) {
            if (s.mode != DreamwandAnimationMode.SAKURA_RING) {
                continue;
            }
            boolean fin = s.status == SyncDreamwandAnimationPayload.STATUS_FINISHED;
            float u = fin ? Mth.clamp((s.finishAge + partialTick) / SHOCKWAVE_DURATION_TICKS, 0.0F, 1.0F) : 0.0F;
            float fade = fin ? (1.0F - u) * (1.0F - u) : 1.0F;
            if (fade <= 0.005F) {
                continue;
            }
            float ry = Mth.lerp(partialTick, s.prevScanY, s.scanY);
            float rOut = s.radius * 1.06F * (fin ? 1.0F + 0.32F * u : 1.0F);
            float rIn = rOut * 0.63F;
            float speedMul = fin ? 1.8F : 1.0F;
            float rotInner = -time * speedMul * (s.dismantle ? -0.022F : 0.022F) * 1.45F;

            int innerCol = FastColor.ARGB32.color(Math.round(238 * fade), 255, 248, 255);
            drawTexturedDiscQuad(ps, innerVc, s.centerX, ry + 0.035F, s.centerZ, rIn, rotInner, innerCol);
        }
        buf.endBatch(innerRt);

        // Pass 3: 3D cylindrical trailing light-veil skirts + coaxial starlight spindle
        VertexConsumer whiteVc = buf.getBuffer(whiteRt);
        for (AnimSession s : SESSIONS.values()) {
            if (s.mode != DreamwandAnimationMode.SAKURA_RING) {
                continue;
            }
            boolean fin = s.status == SyncDreamwandAnimationPayload.STATUS_FINISHED;
            float u = fin ? Mth.clamp((s.finishAge + partialTick) / SHOCKWAVE_DURATION_TICKS, 0.0F, 1.0F) : 0.0F;
            float fade = fin ? (1.0F - u) * (1.0F - u) : 1.0F;
            if (fade <= 0.005F) {
                continue;
            }
            float ry = Mth.lerp(partialTick, s.prevScanY, s.scanY);
            float rOut = s.radius * 1.06F * (fin ? 1.0F + 0.32F * u : 1.0F);
            float trailDir = s.dismantle ? 1.0F : -1.0F;

            int outerTop = FastColor.ARGB32.color(Math.round(88 * fade),
                    s.dismantle ? 255 : 255, s.dismantle ? 196 : 156, s.dismantle ? 142 : 214);
            int outerBot = FastColor.ARGB32.color(0, 128, 238, 255);
            drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, rOut * 0.915F, 40,
                    ry, ry + trailDir * (fin ? 1.2F + 1.1F * u : 1.8F), outerTop, outerBot);

            if (!fin) {
                int innerTop = FastColor.ARGB32.color(56, 140, 240, 255);
                int innerBot = FastColor.ARGB32.color(0, 140, 240, 255);
                drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, rOut * 0.565F, 36,
                        ry, ry + trailDir * 0.95F, innerTop, innerBot);

                // Smooth coaxial starlight spindle centered directly on the blossom heart
                int spMidCore = FastColor.ARGB32.color(185, 255, 246, 224);
                int spEndCore = FastColor.ARGB32.color(0, 255, 246, 224);
                drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, 0.14F, 16, ry, ry + 2.2F, spMidCore, spEndCore);
                drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, 0.14F, 16, ry, ry - 2.2F, spMidCore, spEndCore);

                int spMidAura = FastColor.ARGB32.color(72, 255, 168, 224);
                int spEndAura = FastColor.ARGB32.color(0, 140, 236, 255);
                drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, 0.34F, 16, ry, ry + 2.2F, spMidAura, spEndAura);
                drawGradientCylinder(ps, whiteVc, s.centerX, s.centerZ, 0.34F, 16, ry, ry - 2.2F, spMidAura, spEndAura);
            }
        }
        buf.endBatch(whiteRt);
    }

    private static void drawTexturedDiscQuad(
            PoseStack ps, VertexConsumer vc,
            double cx, double y, double cz, float radius, float rotRad, int argb
    ) {
        ps.pushPose();
        ps.translate(cx, y, cz);
        ps.mulPose(Axis.YP.rotation(rotRad));
        var m = ps.last().pose();
        int fb = LightTexture.FULL_BRIGHT;
        // Top (+Y CCW)
        vc.addVertex(m, -radius, 0.0F, -radius).setColor(argb).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(m, -radius, 0.0F, radius).setColor(argb).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(m, radius, 0.0F, radius).setColor(argb).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(m, radius, 0.0F, -radius).setColor(argb).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, 1.0F, 0.0F);
        // Bottom (-Y CCW — visible when looking up from beneath!)
        vc.addVertex(m, -radius, 0.0F, radius).setColor(argb).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(m, -radius, 0.0F, -radius).setColor(argb).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(m, radius, 0.0F, -radius).setColor(argb).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(m, radius, 0.0F, radius).setColor(argb).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(0.0F, -1.0F, 0.0F);
        ps.popPose();
    }

    private static void drawGradientCylinder(
            PoseStack ps, VertexConsumer vc,
            double cx, double cz, float radius, int sides,
            float y0, float y1, int col0, int col1
    ) {
        ps.pushPose();
        ps.translate(cx, 0.0, cz);
        var m = ps.last().pose();
        int fb = LightTexture.FULL_BRIGHT;
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float x0 = c0 * radius, z0 = s0 * radius;
            float x1 = c1 * radius, z1 = s1 * radius;
            float nx = (c0 + c1) * 0.5F, nz = (s0 + s1) * 0.5F;
            // Outer & inner windings so the light-veil skirt is visible from every angle
            vc.addVertex(m, x0, y0, z0).setColor(col0).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(nx, 0.0F, nz);
            vc.addVertex(m, x1, y0, z1).setColor(col0).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(nx, 0.0F, nz);
            vc.addVertex(m, x1, y1, z1).setColor(col1).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(nx, 0.0F, nz);
            vc.addVertex(m, x0, y1, z0).setColor(col1).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(nx, 0.0F, nz);

            vc.addVertex(m, x1, y0, z1).setColor(col0).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(-nx, 0.0F, -nz);
            vc.addVertex(m, x0, y0, z0).setColor(col0).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(-nx, 0.0F, -nz);
            vc.addVertex(m, x0, y1, z0).setColor(col1).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(-nx, 0.0F, -nz);
            vc.addVertex(m, x1, y1, z1).setColor(col1).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fb).setNormal(-nx, 0.0F, -nz);
        }
        ps.popPose();
    }

    private static void addLineSeg(
            VertexConsumer vc, PoseStack.Pose pose,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            float r, float g, float b, float a
    ) {
        float dx = (float) (x1 - x0);
        float dy = (float) (y1 - y0);
        float dz = (float) (z1 - z0);
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 1e-4F ? dx / len : 0.0F;
        float ny = len > 1e-4F ? dy / len : 1.0F;
        float nz = len > 1e-4F ? dz / len : 0.0F;
        vc.addVertex(pose, (float) x0, (float) y0, (float) z0).setColor(r, g, b, a).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(r, g, b, a).setNormal(pose, nx, ny, nz);
    }
}
