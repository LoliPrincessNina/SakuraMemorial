package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Self-contained, zero-dependency 3D multiblock scene renderer for GUI/JEI viewports.
 * <p>
 * Designed specifically for massive Sakura Memorial multiblocks (up to 47×47×47):
 * <ul>
 *   <li>Uses a read-only virtual {@link BlockAndTintGetter} so native NeoForge CTM connected models
 *       and face culling work identically to the live world.</li>
 *   <li>Pre-bakes each structure's geometry once into static GPU {@link VertexBuffer}s (3–4 draw calls/frame)
 *       instead of issuing per-block draw calls every frame.</li>
 *   <li>Renders off-screen into a dedicated {@link TextureTarget} FBO with its own depth buffer, preventing
 *       any Z-fighting or scissor/depth interference with JEI slots, tooltips, or shaders.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class MultiblockPreviewSceneRenderer {

    public enum SliceMode {
        ALL,
        BELOW_OR_EQUAL,
        SINGLE_LAYER
    }

    public static final class CameraState {
        public static final float DEFAULT_YAW = -38.0F;
        public static final float DEFAULT_PITCH = 24.0F;
        public static final float DEFAULT_ZOOM = 1.0F;
        public static final float MIN_ZOOM = 0.45F;
        public static final float MAX_ZOOM = 4.50F;

        private float yaw = DEFAULT_YAW;
        private float pitch = DEFAULT_PITCH;
        private float zoom = DEFAULT_ZOOM;
        private float panX = 0.0F;
        private float panY = 0.0F;
        private boolean autoRotate = true;
        private SliceMode sliceMode = SliceMode.ALL;
        private int sliceY = -1;
        private long lastTickNanos = 0L;

        public float yaw() {
            return yaw;
        }

        public float pitch() {
            return pitch;
        }

        public float zoom() {
            return zoom;
        }

        public boolean autoRotate() {
            return autoRotate;
        }

        public void toggleAutoRotate() {
            autoRotate = !autoRotate;
            lastTickNanos = System.nanoTime();
        }

        public SliceMode sliceMode() {
            return sliceMode;
        }

        public int resolvedSliceY(int minY, int maxY) {
            if (sliceY < minY || sliceY > maxY) {
                sliceY = maxY;
            }
            return sliceY;
        }

        public void reset(int maxY) {
            yaw = DEFAULT_YAW;
            pitch = DEFAULT_PITCH;
            zoom = DEFAULT_ZOOM;
            panX = 0.0F;
            panY = 0.0F;
            autoRotate = true;
            sliceMode = SliceMode.ALL;
            sliceY = maxY;
            lastTickNanos = System.nanoTime();
        }

        public void orbit(double dragX, double dragY) {
            autoRotate = false;
            yaw = (yaw + (float) (dragX * 0.85)) % 360.0F;
            pitch = Mth.clamp(pitch + (float) (dragY * 0.65), -85.0F, 85.0F);
        }

        public void pan(double dragX, double dragY, float boundingRadius) {
            autoRotate = false;
            float factor = (boundingRadius * 0.008F) / Math.max(0.35F, zoom);
            float limit = boundingRadius * 1.1F;
            panX = Mth.clamp(panX + (float) dragX * factor, -limit, limit);
            panY = Mth.clamp(panY - (float) dragY * factor, -limit, limit);
        }

        public void adjustZoom(double scrollDelta) {
            float mul = scrollDelta > 0 ? 1.14F : (1.0F / 1.14F);
            zoom = Mth.clamp(zoom * mul, MIN_ZOOM, MAX_ZOOM);
        }

        public void cycleSliceMode(int minY, int maxY) {
            sliceMode = switch (sliceMode) {
                case ALL -> {
                    if (sliceY < minY || sliceY >= maxY) {
                        sliceY = Math.max(minY, (minY + maxY) / 2);
                    }
                    yield SliceMode.BELOW_OR_EQUAL;
                }
                case BELOW_OR_EQUAL -> SliceMode.SINGLE_LAYER;
                case SINGLE_LAYER -> SliceMode.ALL;
            };
        }

        public void stepSlice(int delta, int minY, int maxY) {
            if (sliceMode == SliceMode.ALL) {
                sliceMode = SliceMode.BELOW_OR_EQUAL;
                sliceY = Mth.clamp(delta < 0 ? maxY + delta : minY + delta, minY, maxY);
            } else {
                int current = resolvedSliceY(minY, maxY);
                sliceY = Mth.clamp(current + delta, minY, maxY);
            }
        }

        void tickAutoRotate() {
            long now = System.nanoTime();
            if (lastTickNanos != 0L && autoRotate) {
                float dt = Math.min(0.1F, (now - lastTickNanos) / 1_000_000_000.0F);
                yaw = (yaw + dt * 16.0F) % 360.0F;
            }
            lastTickNanos = now;
        }
    }

    public static final class StructureData {
        private final String id;
        private final Map<BlockPos, BlockState> blocks;
        private final int minY;
        private final int maxY;
        private final float centerX, centerY, centerZ;
        private final float boundingRadius;

        private StructureData(
                String id,
                Map<BlockPos, BlockState> blocks,
                int minX, int minY, int minZ,
                int maxX, int maxY, int maxZ
        ) {
            this.id = id;
            this.blocks = blocks;
            this.minY = minY;
            this.maxY = maxY;
            float sizeX = (maxX - minX) + 1.0F;
            float sizeY = (maxY - minY) + 1.0F;
            float sizeZ = (maxZ - minZ) + 1.0F;
            this.centerX = minX + sizeX * 0.5F;
            this.centerY = minY + sizeY * 0.5F;
            this.centerZ = minZ + sizeZ * 0.5F;
            this.boundingRadius = 0.5F * (float) Math.sqrt(sizeX * sizeX + sizeY * sizeY + sizeZ * sizeZ);
        }

        public String id() {
            return id;
        }

        public int minY() {
            return minY;
        }

        public int maxY() {
            return maxY;
        }

        public int layerCount() {
            return (maxY - minY) + 1;
        }

        public int totalBlocks() {
            return blocks.size();
        }

        public float boundingRadius() {
            return boundingRadius;
        }
    }

    private record SliceCacheKey(String id, SliceMode mode, int sliceY) {
    }

    private static final class BakedScene implements AutoCloseable {
        @Nullable
        final VertexBuffer solid;
        @Nullable
        final VertexBuffer cutoutMipped;
        @Nullable
        final VertexBuffer cutout;
        @Nullable
        final VertexBuffer translucent;
        final int visibleBlocks;

        BakedScene(
                @Nullable VertexBuffer solid,
                @Nullable VertexBuffer cutoutMipped,
                @Nullable VertexBuffer cutout,
                @Nullable VertexBuffer translucent,
                int visibleBlocks
        ) {
            this.solid = solid;
            this.cutoutMipped = cutoutMipped;
            this.cutout = cutout;
            this.translucent = translucent;
            this.visibleBlocks = visibleBlocks;
        }

        @Override
        public void close() {
            if (solid != null) solid.close();
            if (cutoutMipped != null) cutoutMipped.close();
            if (cutout != null) cutout.close();
            if (translucent != null) translucent.close();
        }
    }

    private static final int MAX_SLICED_CACHE = 4;
    private static final Map<String, StructureData> STRUCTURE_CACHE = new HashMap<>();
    private static final Map<String, BakedScene> FULL_VBO_CACHE = new HashMap<>();
    private static final Map<SliceCacheKey, BakedScene> SLICED_VBO_CACHE = new LinkedHashMap<>(8, 0.75F, true);

    @Nullable
    private static TextureTarget fbo;
    private static int fboWidth = 0;
    private static int fboHeight = 0;

    private MultiblockPreviewSceneRenderer() {
    }

    public static StructureData getOrLoadStructure(String id, Supplier<Map<BlockPos, BlockState>> blockSupplier) {
        return STRUCTURE_CACHE.computeIfAbsent(id, key -> buildStructureData(key, blockSupplier.get()));
    }

    private static StructureData buildStructureData(String id, Map<BlockPos, BlockState> rawBlocks) {
        Map<BlockPos, BlockState> nonAir = new HashMap<>(rawBlocks.size());
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (Map.Entry<BlockPos, BlockState> e : rawBlocks.entrySet()) {
            BlockState st = e.getValue();
            if (st == null || st.isAir()) {
                continue;
            }
            BlockPos pos = e.getKey().immutable();
            nonAir.put(pos, st);
            if (pos.getX() < minX) minX = pos.getX();
            if (pos.getY() < minY) minY = pos.getY();
            if (pos.getZ() < minZ) minZ = pos.getZ();
            if (pos.getX() > maxX) maxX = pos.getX();
            if (pos.getY() > maxY) maxY = pos.getY();
            if (pos.getZ() > maxZ) maxZ = pos.getZ();
        }
        if (nonAir.isEmpty()) {
            return new StructureData(id, Map.of(), 0, 0, 0, 0, 0, 0);
        }
        return new StructureData(id, Collections.unmodifiableMap(nonAir), minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * Renders the multiblock 3D preview into the specified GUI rectangle and returns the
     * number of visible blocks in the currently rendered slice.
     */
    public static int renderViewport(
            GuiGraphics guiGraphics,
            StructureData data,
            CameraState cam,
            int vpX,
            int vpY,
            int vpW,
            int vpH,
            int bgRgb
    ) {
        Minecraft mc = Minecraft.getInstance();
        cam.tickAutoRotate();

        int activeSliceY = cam.resolvedSliceY(data.minY(), data.maxY());
        BakedScene scene = getOrBakeScene(data, cam.sliceMode(), activeSliceY);

        double guiScale = mc.getWindow().getGuiScale();
        int targetW = Mth.clamp((int) Math.round(vpW * guiScale), 128, 1024);
        int targetH = Mth.clamp((int) Math.round(vpH * guiScale), 128, 1024);

        // Flush queued 2D GUI draws BEFORE touching any FBO state (creating/resizing
        // a TextureTarget internally binds & unbinds FBOs and changes glViewport!)
        guiGraphics.flush();

        // Preserve active framebuffer, viewport, scissor, fog, and projection state
        int prevFbo = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] prevViewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, prevViewport);

        boolean hadScissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int[] scissorBox = hadScissor ? new int[4] : null;
        if (hadScissor) {
            GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, scissorBox);
            RenderSystem.disableScissor();
        }

        float prevFogStart = RenderSystem.getShaderFogStart();
        float prevFogEnd = RenderSystem.getShaderFogEnd();
        float[] prevColor = RenderSystem.getShaderColor().clone();
        RenderSystem.backupProjectionMatrix();

        try {
            ensureFbo(targetW, targetH);
            if (fbo == null) {
                return scene.visibleBlocks;
            }
            // Note: Do NOT call RenderTarget#clear() after bindWrite() because RenderTarget#clear()
            // calls unbindWrite() (binding FBO 0) before returning! Bind once and clear directly.
            fbo.bindWrite(true);
            float bgR = ((bgRgb >> 16) & 0xFF) / 255.0F;
            float bgG = ((bgRgb >> 8) & 0xFF) / 255.0F;
            float bgB = (bgRgb & 0xFF) / 255.0F;
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(true);
            RenderSystem.clearColor(bgR, bgG, bgB, 1.0F);
            RenderSystem.clearDepth(1.0);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

            float aspect = (float) targetW / (float) targetH;
            float fovRad = (float) Math.toRadians(32.0);
            float halfFovSin = (float) Math.sin(fovRad * 0.5);
            float fitDistance = (data.boundingRadius * 0.88F) / halfFovSin;
            float dist = Math.max(4.0F, fitDistance / Math.max(0.25F, cam.zoom));
            float zNear = 0.5F;
            float zFar = dist + data.boundingRadius * 3.5F + 128.0F;

            Matrix4f projMat = new Matrix4f().perspective(fovRad, aspect, zNear, zFar);
            Matrix4f mvMat = new Matrix4f()
                    .translation(cam.panX, cam.panY, -dist)
                    .rotateX((float) Math.toRadians(cam.pitch))
                    .rotateY((float) Math.toRadians(cam.yaw))
                    .translate(-data.centerX, -data.centerY, -data.centerZ);

            RenderSystem.setProjectionMatrix(projMat, VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.setShaderFogStart(1_000_000.0F);
            RenderSystem.setShaderFogEnd(2_000_000.0F);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            mc.gameRenderer.lightTexture().turnOnLightLayer();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();

            // Pass 1: Solid
            if (scene.solid != null) {
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                drawVboPass(mc, scene.solid, mvMat, projMat, GameRenderer.getRendertypeSolidShader(), true);
            }
            // Pass 2: Cutout Mipped (leaves, grass, etc.)
            if (scene.cutoutMipped != null) {
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                drawVboPass(mc, scene.cutoutMipped, mvMat, projMat, GameRenderer.getRendertypeCutoutMippedShader(), true);
            }
            // Pass 3: Cutout (chandeliers, end rods, transparent cutouts)
            if (scene.cutout != null) {
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                drawVboPass(mc, scene.cutout, mvMat, projMat, GameRenderer.getRendertypeCutoutShader(), false);
            }
            // Pass 4: Translucent (stained glass, riuri, iridescent glass)
            if (scene.translucent != null) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.depthMask(false);
                drawVboPass(mc, scene.translucent, mvMat, projMat, GameRenderer.getRendertypeTranslucentShader(), true);
            }
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            mc.gameRenderer.lightTexture().turnOffLightLayer();
            AbstractTexture atlas = mc.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
            atlas.setFilter(false, true);
            RenderSystem.setShaderFogStart(prevFogStart);
            RenderSystem.setShaderFogEnd(prevFogEnd);
            RenderSystem.setShaderColor(prevColor[0], prevColor[1], prevColor[2], prevColor[3]);
            RenderSystem.restoreProjectionMatrix();
            if (prevFbo == mc.getMainRenderTarget().frameBufferId) {
                mc.getMainRenderTarget().bindWrite(true);
            } else {
                GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, prevFbo);
                RenderSystem.viewport(prevViewport[0], prevViewport[1], prevViewport[2], prevViewport[3]);
            }
            if (hadScissor && scissorBox != null) {
                RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
            }
        }

        // Blit the off-screen FBO color texture into the JEI GUI viewport
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, fbo.getColorTextureId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Matrix4f guiMat = guiGraphics.pose().last().pose();
        float x0 = vpX;
        float y0 = vpY;
        float x1 = vpX + vpW;
        float y1 = vpY + vpH;

        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buf.addVertex(guiMat, x0, y0, 0.0F).setUv(0.0F, 1.0F);
        buf.addVertex(guiMat, x0, y1, 0.0F).setUv(0.0F, 0.0F);
        buf.addVertex(guiMat, x1, y1, 0.0F).setUv(1.0F, 0.0F);
        buf.addVertex(guiMat, x1, y0, 0.0F).setUv(1.0F, 1.0F);
        BufferUploader.drawWithShader(buf.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        return scene.visibleBlocks;
    }

    private static void drawVboPass(
            Minecraft mc,
            VertexBuffer vbo,
            Matrix4f mvMat,
            Matrix4f projMat,
            @Nullable ShaderInstance shader,
            boolean mipmap
    ) {
        if (shader == null || vbo.isInvalid()) {
            return;
        }
        AbstractTexture atlas = mc.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
        atlas.setFilter(false, mipmap);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        if (shader.CHUNK_OFFSET != null) {
            shader.CHUNK_OFFSET.set(0.0F, 0.0F, 0.0F);
        }
        vbo.bind();
        vbo.drawWithShader(mvMat, projMat, shader);
        VertexBuffer.unbind();
    }

    private static void ensureFbo(int width, int height) {
        if (fbo != null && fboWidth == width && fboHeight == height) {
            return;
        }
        if (fbo != null) {
            fbo.destroyBuffers();
        }
        fbo = new TextureTarget(width, height, true, Minecraft.ON_OSX);
        fbo.setFilterMode(GL11.GL_LINEAR);
        fboWidth = width;
        fboHeight = height;
    }

    private static BakedScene getOrBakeScene(StructureData data, SliceMode sliceMode, int sliceY) {
        if (sliceMode == SliceMode.ALL) {
            return FULL_VBO_CACHE.computeIfAbsent(data.id(), k -> bakeScene(data, SliceMode.ALL, data.maxY()));
        }
        SliceCacheKey key = new SliceCacheKey(data.id(), sliceMode, sliceY);
        BakedScene existing = SLICED_VBO_CACHE.get(key);
        if (existing != null) {
            return existing;
        }
        BakedScene baked = bakeScene(data, sliceMode, sliceY);
        SLICED_VBO_CACHE.put(key, baked);
        if (SLICED_VBO_CACHE.size() > MAX_SLICED_CACHE) {
            Iterator<Map.Entry<SliceCacheKey, BakedScene>> it = SLICED_VBO_CACHE.entrySet().iterator();
            if (it.hasNext()) {
                Map.Entry<SliceCacheKey, BakedScene> eldest = it.next();
                eldest.getValue().close();
                it.remove();
            }
        }
        return baked;
    }

    private static BakedScene bakeScene(StructureData data, SliceMode sliceMode, int sliceY) {
        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher blockRenderer = mc.getBlockRenderer();
        VirtualMultiblockLevel virtualLevel = new VirtualMultiblockLevel(data, sliceMode, sliceY);

        ByteBufferBuilder solidBytes = new ByteBufferBuilder(262_144);
        ByteBufferBuilder cutoutMippedBytes = new ByteBufferBuilder(65_536);
        ByteBufferBuilder cutoutBytes = new ByteBufferBuilder(65_536);
        ByteBufferBuilder translucentBytes = new ByteBufferBuilder(131_072);

        try {
            BufferBuilder solidBuf = new BufferBuilder(solidBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            BufferBuilder cutoutMippedBuf = new BufferBuilder(cutoutMippedBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            BufferBuilder cutoutBuf = new BufferBuilder(cutoutBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            BufferBuilder translucentBuf = new BufferBuilder(translucentBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);

            PoseStack poseStack = new PoseStack();
            RandomSource rand = RandomSource.create();
            int visibleCount = 0;

            ModelBlockRenderer.enableCaching();
            try {
                for (Map.Entry<BlockPos, BlockState> entry : data.blocks.entrySet()) {
                    BlockPos pos = entry.getKey();
                    if (!virtualLevel.isVisibleY(pos.getY())) {
                        continue;
                    }
                    BlockState state = entry.getValue();
                    if (state.isAir()) {
                        continue;
                    }
                    visibleCount++;

                    FluidState fluidState = state.getFluidState();
                    if (!fluidState.isEmpty()) {
                        RenderType fluidRt = ItemBlockRenderTypes.getRenderLayer(fluidState);
                        BufferBuilder target = selectBucket(fluidRt, solidBuf, cutoutMippedBuf, cutoutBuf, translucentBuf);
                        VertexConsumer offsetConsumer = new SectionOffsetVertexConsumer(
                                target,
                                (pos.getX() >> 4) << 4,
                                (pos.getY() >> 4) << 4,
                                (pos.getZ() >> 4) << 4
                        );
                        blockRenderer.renderLiquid(pos, virtualLevel, offsetConsumer, state, fluidState);
                    }

                    if (state.getRenderShape() != RenderShape.MODEL) {
                        continue;
                    }

                    BakedModel model = blockRenderer.getBlockModel(state);
                    ModelData modelData = model.getModelData(virtualLevel, pos, state, ModelData.EMPTY);
                    rand.setSeed(state.getSeed(pos));
                    ChunkRenderTypeSet renderTypes = model.getRenderTypes(state, rand, modelData);

                    for (RenderType rt : renderTypes) {
                        BufferBuilder target = selectBucket(rt, solidBuf, cutoutMippedBuf, cutoutBuf, translucentBuf);
                        poseStack.pushPose();
                        poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
                        rand.setSeed(state.getSeed(pos));
                        blockRenderer.renderBatched(state, pos, virtualLevel, poseStack, target, true, rand, modelData, rt);
                        poseStack.popPose();
                    }
                }
            } finally {
                ModelBlockRenderer.clearCache();
            }

            VertexBuffer solidVbo = uploadOrNull(solidBuf.build());
            VertexBuffer cutoutMippedVbo = uploadOrNull(cutoutMippedBuf.build());
            VertexBuffer cutoutVbo = uploadOrNull(cutoutBuf.build());
            VertexBuffer translucentVbo = uploadOrNull(translucentBuf.build());
            return new BakedScene(solidVbo, cutoutMippedVbo, cutoutVbo, translucentVbo, visibleCount);
        } finally {
            solidBytes.close();
            cutoutMippedBytes.close();
            cutoutBytes.close();
            translucentBytes.close();
        }
    }

    private static BufferBuilder selectBucket(
            RenderType rt,
            BufferBuilder solid,
            BufferBuilder cutoutMipped,
            BufferBuilder cutout,
            BufferBuilder translucent
    ) {
        if (rt == RenderType.solid()) {
            return solid;
        }
        if (rt == RenderType.cutoutMipped()) {
            return cutoutMipped;
        }
        if (rt == RenderType.cutout()) {
            return cutout;
        }
        return translucent;
    }

    @Nullable
    private static VertexBuffer uploadOrNull(@Nullable MeshData mesh) {
        if (mesh == null) {
            return null;
        }
        VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vbo.bind();
        vbo.upload(mesh);
        VertexBuffer.unbind();
        return vbo;
    }

    /**
     * Releases all cached GPU VBOs and off-screen FBO safely on the render thread.
     * Invoked on resource pack reload and world logout to prevent VRAM leaks.
     */
    public static void invalidateAll() {
        RenderSystem.recordRenderCall(() -> {
            for (BakedScene scene : FULL_VBO_CACHE.values()) {
                scene.close();
            }
            FULL_VBO_CACHE.clear();
            for (BakedScene scene : SLICED_VBO_CACHE.values()) {
                scene.close();
            }
            SLICED_VBO_CACHE.clear();
            if (fbo != null) {
                fbo.destroyBuffers();
                fbo = null;
                fboWidth = 0;
                fboHeight = 0;
            }
        });
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        invalidateAll();
    }

    /**
     * Lightweight read-only {@link BlockAndTintGetter} backing both NeoForge CTM models
     * and standard face-culling during static VBO baking.
     */
    private static final class VirtualMultiblockLevel implements BlockAndTintGetter {
        private final StructureData data;
        private final SliceMode sliceMode;
        private final int sliceY;
        private final int minBuildHeight;
        private final int height;
        @Nullable
        private final Biome sampleBiome;

        VirtualMultiblockLevel(StructureData data, SliceMode sliceMode, int sliceY) {
            this.data = data;
            this.sliceMode = sliceMode;
            this.sliceY = sliceY;
            this.minBuildHeight = data.minY - 16;
            this.height = Math.max(128, (data.maxY - data.minY) + 48);
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.player != null) {
                this.sampleBiome = mc.level.getBiome(mc.player.blockPosition()).value();
            } else {
                this.sampleBiome = null;
            }
        }

        boolean isVisibleY(int y) {
            return switch (sliceMode) {
                case ALL -> true;
                case BELOW_OR_EQUAL -> y <= sliceY;
                case SINGLE_LAYER -> y == sliceY;
            };
        }

        @Override
        public float getShade(Direction direction, boolean shade) {
            if (!shade) {
                return 1.0F;
            }
            return switch (direction) {
                case DOWN -> 0.55F;
                case UP -> 1.0F;
                case NORTH, SOUTH -> 0.82F;
                case WEST, EAST -> 0.68F;
            };
        }

        @Override
        public LevelLightEngine getLightEngine() {
            Minecraft mc = Minecraft.getInstance();
            return mc.level != null ? mc.level.getLightEngine() : null;
        }

        @Override
        public int getBrightness(LightLayer lightType, BlockPos pos) {
            return 15;
        }

        @Override
        public int getRawBrightness(BlockPos pos, int amount) {
            return 15;
        }

        @Override
        public boolean canSeeSky(BlockPos pos) {
            return true;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            if (sampleBiome != null) {
                return resolver.getColor(sampleBiome, pos.getX(), pos.getZ());
            }
            return 0xFF7CBD6B;
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            if (!isVisibleY(pos.getY())) {
                return Blocks.AIR.defaultBlockState();
            }
            return data.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return height;
        }

        @Override
        public int getMinBuildHeight() {
            return minBuildHeight;
        }
    }

    /**
     * Offsets section-local vertices produced by {@link BlockRenderDispatcher#renderLiquid}
     * back into full structure coordinates.
     */
    private static final class SectionOffsetVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float ox, oy, oz;

        SectionOffsetVertexConsumer(VertexConsumer delegate, int ox, int oy, int oz) {
            this.delegate = delegate;
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x + ox, y + oy, z + oz);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}
