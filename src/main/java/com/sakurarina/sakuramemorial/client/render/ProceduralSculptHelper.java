package com.sakurarina.sakuramemorial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * High-precision procedural 3D architectural sculpting primitives for custom multiblock exteriors.
 * Produces smooth, closed, directionally-shaded solids (marble decks, hollow rings, curved arch ribs,
 * fluted pillars, faceted crystals) using vanilla's built-in {@code textures/misc/white.png} with
 * {@code RenderType.entitySolid} or {@code RenderType.entityTranslucent}.
 */
public final class ProceduralSculptHelper {

    public static final ResourceLocation WHITE_TEX =
            ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private ProceduralSculptHelper() {
    }

    /**
     * Closed tapered cylinder / polygonal frustum (top cap, bottom cap, smooth outer walls with directional shading).
     */
    public static void drawFrustum(
            PoseStack ps, VertexConsumer vc,
            float rBottom, float rTop, float yBottom, float yTop, int sides,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float cm = Mth.cos((a0 + a1) * 0.5F), sm = Mth.sin((a0 + a1) * 0.5F);

            // Side face with subtle directional shading so facets read cleanly even without shaders
            float sideShade = 0.80F + 0.14F * Math.abs(cm) + 0.06F * sm;
            int sr = clampColor(r * sideShade);
            int sg = clampColor(g * sideShade);
            int sb = clampColor(b * sideShade);
            putShadedQuad(vc, pose,
                    c0 * rBottom, yBottom, s0 * rBottom,
                    c0 * rTop, yTop, s0 * rTop,
                    c1 * rTop, yTop, s1 * rTop,
                    c1 * rBottom, yBottom, s1 * rBottom,
                    cm, 0.15F, sm, sr, sg, sb, a, light);

            // Top cap (brightest)
            if (rTop > 0.001F) {
                putShadedQuad(vc, pose,
                        0.0F, yTop, 0.0F,
                        c1 * rTop, yTop, s1 * rTop,
                        c0 * rTop, yTop, s0 * rTop,
                        0.0F, yTop, 0.0F,
                        0.0F, 1.0F, 0.0F, r, g, b, a, light);
            }
            // Bottom cap (shadowed)
            if (rBottom > 0.001F) {
                int br = clampColor(r * 0.68F);
                int bg = clampColor(g * 0.68F);
                int bb = clampColor(b * 0.68F);
                putShadedQuad(vc, pose,
                        0.0F, yBottom, 0.0F,
                        c0 * rBottom, yBottom, s0 * rBottom,
                        c1 * rBottom, yBottom, s1 * rBottom,
                        0.0F, yBottom, 0.0F,
                        0.0F, -1.0F, 0.0F, br, bg, bb, a, light);
            }
        }
    }

    /**
     * Closed 3D hollow ring deck (top face, bottom face, outer wall, inner wall) — ideal for sleek circular platforms.
     */
    public static void drawHollowRingDeck(
            PoseStack ps, VertexConsumer vc,
            float rIn, float rOut, float yBottom, float yTop, int sides,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int botR = clampColor(r * 0.68F), botG = clampColor(g * 0.68F), botB = clampColor(b * 0.68F);
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float cm = Mth.cos((a0 + a1) * 0.5F), sm = Mth.sin((a0 + a1) * 0.5F);

            // Top deck (+Y outward CCW: T × R = +Y)
            putShadedQuad(vc, pose,
                    c0 * rIn, yTop, s0 * rIn,
                    c1 * rIn, yTop, s1 * rIn,
                    c1 * rOut, yTop, s1 * rOut,
                    c0 * rOut, yTop, s0 * rOut,
                    0.0F, 1.0F, 0.0F, r, g, b, a, light);

            // Bottom deck (-Y outward CCW: R × T = -Y)
            putShadedQuad(vc, pose,
                    c0 * rIn, yBottom, s0 * rIn,
                    c0 * rOut, yBottom, s0 * rOut,
                    c1 * rOut, yBottom, s1 * rOut,
                    c1 * rIn, yBottom, s1 * rIn,
                    0.0F, -1.0F, 0.0F, botR, botG, botB, a, light);

            // Outer rim wall
            float oShade = 0.82F + 0.12F * Math.abs(cm) + 0.05F * sm;
            putShadedQuad(vc, pose,
                    c0 * rOut, yBottom, s0 * rOut,
                    c0 * rOut, yTop, s0 * rOut,
                    c1 * rOut, yTop, s1 * rOut,
                    c1 * rOut, yBottom, s1 * rOut,
                    cm, 0.0F, sm,
                    clampColor(r * oShade), clampColor(g * oShade), clampColor(b * oShade), a, light);

            // Inner rim wall
            float iShade = 0.74F + 0.10F * Math.abs(cm);
            putShadedQuad(vc, pose,
                    c1 * rIn, yBottom, s1 * rIn,
                    c1 * rIn, yTop, s1 * rIn,
                    c0 * rIn, yTop, s0 * rIn,
                    c0 * rIn, yBottom, s0 * rIn,
                    -cm, 0.0F, -sm,
                    clampColor(r * iShade), clampColor(g * iShade), clampColor(b * iShade), a, light);
        }
    }

    /**
     * Curved quadratic Bezier 3D arch rib in the XY plane (rotate around Y for radial symmetry).
     * Creates sweeping Gothic/celestial flying buttresses and petal-like crescent arches!
     */
    public static void drawCurvedArchRib(
            PoseStack ps, VertexConsumer vc,
            float r0, float y0, float r1, float y1, float r2, float y2,
            float halfWidthZ, float halfThick, int segments,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int darkR = clampColor(r * 0.78F), darkG = clampColor(g * 0.78F), darkB = clampColor(b * 0.78F);
        int sideR = clampColor(r * 0.88F), sideG = clampColor(g * 0.88F), sideB = clampColor(b * 0.88F);

        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;

            float xA = bezier(r0, r1, r2, t0), yA = bezier(y0, y1, y2, t0);
            float xB = bezier(r0, r1, r2, t1), yB = bezier(y0, y1, y2, t1);

            float dx = xB - xA, dy = yB - yA;
            float len = Mth.sqrt(dx * dx + dy * dy);
            if (len < 1e-4F) continue;
            // Unit tangent D = (dx/len, dy/len, 0); outward normal N = (dy/len, -dx/len, 0)
            // so D × (+Z) = +N and N × D = +Z (strictly outward CCW on all 4 walls!).
            float tx = dx / len, ty = dy / len;
            float nx = ty, ny = -tx;

            float axOut = xA + nx * halfThick, ayOut = yA + ny * halfThick;
            float axIn = xA - nx * halfThick, ayIn = yA - ny * halfThick;
            float bxOut = xB + nx * halfThick, byOut = yB + ny * halfThick;
            float bxIn = xB - nx * halfThick, byIn = yB - ny * halfThick;

            // Outer curved face (+N)
            putShadedQuad(vc, pose,
                    axOut, ayOut, -halfWidthZ,
                    bxOut, byOut, -halfWidthZ,
                    bxOut, byOut, halfWidthZ,
                    axOut, ayOut, halfWidthZ,
                    nx, ny, 0.0F, r, g, b, a, light);

            // Inner curved face (-N)
            putShadedQuad(vc, pose,
                    axIn, ayIn, halfWidthZ,
                    bxIn, byIn, halfWidthZ,
                    bxIn, byIn, -halfWidthZ,
                    axIn, ayIn, -halfWidthZ,
                    -nx, -ny, 0.0F, darkR, darkG, darkB, a, light);

            // +Z side wall (N × D = +Z)
            putShadedQuad(vc, pose,
                    axIn, ayIn, halfWidthZ,
                    axOut, ayOut, halfWidthZ,
                    bxOut, byOut, halfWidthZ,
                    bxIn, byIn, halfWidthZ,
                    0.0F, 0.0F, 1.0F, sideR, sideG, sideB, a, light);

            // -Z side wall (N × (-D) = -Z)
            putShadedQuad(vc, pose,
                    bxIn, byIn, -halfWidthZ,
                    bxOut, byOut, -halfWidthZ,
                    axOut, ayOut, -halfWidthZ,
                    axIn, ayIn, -halfWidthZ,
                    0.0F, 0.0F, -1.0F, sideR, sideG, sideB, a, light);

            // Closed start cap (-D)
            if (i == 0) {
                putShadedQuad(vc, pose,
                        axIn, ayIn, -halfWidthZ,
                        axOut, ayOut, -halfWidthZ,
                        axOut, ayOut, halfWidthZ,
                        axIn, ayIn, halfWidthZ,
                        -tx, -ty, 0.0F, sideR, sideG, sideB, a, light);
            }
            // Closed end cap (+D)
            if (i == segments - 1) {
                putShadedQuad(vc, pose,
                        bxIn, byIn, halfWidthZ,
                        bxOut, byOut, halfWidthZ,
                        bxOut, byOut, -halfWidthZ,
                        bxIn, byIn, -halfWidthZ,
                        tx, ty, 0.0F, r, g, b, a, light);
            }
        }
    }

    /**
     * Faceted elongated crystal spire / finial.
     */
    public static void drawCrystalSpire(
            PoseStack ps, VertexConsumer vc,
            float radius, float yBottom, float yMid, float yTop, int sides,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float cm = Mth.cos((a0 + a1) * 0.5F), sm = Mth.sin((a0 + a1) * 0.5F);

            float shade = 0.84F + 0.16F * Math.abs(cm);
            int sr = clampColor(r * shade), sg = clampColor(g * shade), sb = clampColor(b * shade);

            putShadedQuad(vc, pose,
                    0.0F, yTop, 0.0F,
                    c0 * radius, yMid, s0 * radius,
                    c1 * radius, yMid, s1 * radius,
                    0.0F, yTop, 0.0F,
                    cm, 0.45F, sm, r, g, b, a, light);

            putShadedQuad(vc, pose,
                    0.0F, yBottom, 0.0F,
                    c1 * radius, yMid, s1 * radius,
                    c0 * radius, yMid, s0 * radius,
                    0.0F, yBottom, 0.0F,
                    cm, -0.45F, sm, sr, sg, sb, a, light);
        }
    }

    /**
     * Axis-aligned shaded 3D box (for crisp gold trims, buttress plinths, and architectural struts).
     */
    public static void drawBox(
            PoseStack ps, VertexConsumer vc,
            float x0, float y0, float z0, float x1, float y1, float z1,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int topR = r, topG = g, topB = b;
        int botR = clampColor(r * 0.68F), botG = clampColor(g * 0.68F), botB = clampColor(b * 0.68F);
        int xR = clampColor(r * 0.82F), xG = clampColor(g * 0.82F), xB = clampColor(b * 0.82F);
        int zR = clampColor(r * 0.90F), zG = clampColor(g * 0.90F), zB = clampColor(b * 0.90F);

        // +Y
        putShadedQuad(vc, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, topR, topG, topB, a, light);
        // -Y
        putShadedQuad(vc, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, botR, botG, botB, a, light);
        // +Z
        putShadedQuad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, zR, zG, zB, a, light);
        // -Z
        putShadedQuad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, zR, zG, zB, a, light);
        // +X
        putShadedQuad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, xR, xG, xB, a, light);
        // -X
        putShadedQuad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, xR, xG, xB, a, light);
    }

    private static float bezier(float p0, float p1, float p2, float t) {
        float u = 1.0F - t;
        return u * u * p0 + 2.0F * u * t * p1 + t * t * p2;
    }

    private static int clampColor(float v) {
        return Mth.clamp(Math.round(v), 0, 255);
    }

    private static void putShadedQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            int r, int g, int b, int a, int light
    ) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /**
     * UV-mapped closed tapered cylinder / polygonal frustum so marble masonry &amp; fluted pylon textures
     * wrap crisply around bases, pillars, and vaults.
     */
    public static void drawTexturedFrustum(
            PoseStack ps, VertexConsumer vc,
            float rBottom, float rTop, float yBottom, float yTop, int sides,
            float uRepeats, float vRepeats,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int botR = clampColor(r * 0.72F), botG = clampColor(g * 0.72F), botB = clampColor(b * 0.72F);
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float u0 = uRepeats * i / sides;
            float u1 = uRepeats * (i + 1) / sides;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float cm = Mth.cos((a0 + a1) * 0.5F), sm = Mth.sin((a0 + a1) * 0.5F);

            float sideShade = 0.84F + 0.11F * Math.abs(cm) + 0.05F * sm;
            putTexturedQuad(vc, pose,
                    c0 * rBottom, yBottom, s0 * rBottom, u0, vRepeats,
                    c0 * rTop, yTop, s0 * rTop, u0, 0.0F,
                    c1 * rTop, yTop, s1 * rTop, u1, 0.0F,
                    c1 * rBottom, yBottom, s1 * rBottom, u1, vRepeats,
                    cm, 0.12F, sm,
                    clampColor(r * sideShade), clampColor(g * sideShade), clampColor(b * sideShade), a, light);

            if (rTop > 0.001F) {
                putTexturedQuad(vc, pose,
                        0.0F, yTop, 0.0F, 0.5F, 0.5F,
                        c1 * rTop, yTop, s1 * rTop, 0.5F + 0.45F * c1, 0.5F + 0.45F * s1,
                        c0 * rTop, yTop, s0 * rTop, 0.5F + 0.45F * c0, 0.5F + 0.45F * s0,
                        0.0F, yTop, 0.0F, 0.5F, 0.5F,
                        0.0F, 1.0F, 0.0F, r, g, b, a, light);
            }
            if (rBottom > 0.001F) {
                putTexturedQuad(vc, pose,
                        0.0F, yBottom, 0.0F, 0.5F, 0.5F,
                        c0 * rBottom, yBottom, s0 * rBottom, 0.5F + 0.45F * c0, 0.5F + 0.45F * s0,
                        c1 * rBottom, yBottom, s1 * rBottom, 0.5F + 0.45F * c1, 0.5F + 0.45F * s1,
                        0.0F, yBottom, 0.0F, 0.5F, 0.5F,
                        0.0F, -1.0F, 0.0F, botR, botG, botB, a, light);
            }
        }
    }

    /**
     * UV-mapped axis-aligned 3D box (ideal for textured walkways, elevated bridges, and architectural beams).
     */
    public static void drawTexturedBox(
            PoseStack ps, VertexConsumer vc,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float uRep, float vRep,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int botR = clampColor(r * 0.72F), botG = clampColor(g * 0.72F), botB = clampColor(b * 0.72F);
        int xR = clampColor(r * 0.85F), xG = clampColor(g * 0.85F), xB = clampColor(b * 0.85F);
        int zR = clampColor(r * 0.92F), zG = clampColor(g * 0.92F), zB = clampColor(b * 0.92F);

        // +Y
        putTexturedQuad(vc, pose, x0, y1, z0, 0, 0, x0, y1, z1, 0, vRep, x1, y1, z1, uRep, vRep, x1, y1, z0, uRep, 0,
                0, 1, 0, r, g, b, a, light);
        // -Y
        putTexturedQuad(vc, pose, x0, y0, z1, 0, vRep, x0, y0, z0, 0, 0, x1, y0, z0, uRep, 0, x1, y0, z1, uRep, vRep,
                0, -1, 0, botR, botG, botB, a, light);
        // +Z
        putTexturedQuad(vc, pose, x0, y0, z1, 0, vRep, x1, y0, z1, uRep, vRep, x1, y1, z1, uRep, 0, x0, y1, z1, 0, 0,
                0, 0, 1, zR, zG, zB, a, light);
        // -Z
        putTexturedQuad(vc, pose, x1, y0, z0, uRep, vRep, x0, y0, z0, 0, vRep, x0, y1, z0, 0, 0, x1, y1, z0, uRep, 0,
                0, 0, -1, zR, zG, zB, a, light);
        // +X
        putTexturedQuad(vc, pose, x1, y0, z1, 0, vRep, x1, y0, z0, uRep, vRep, x1, y1, z0, uRep, 0, x1, y1, z1, 0, 0,
                1, 0, 0, xR, xG, xB, a, light);
        // -X
        putTexturedQuad(vc, pose, x0, y0, z0, 0, vRep, x0, y0, z1, uRep, vRep, x0, y1, z1, uRep, 0, x0, y1, z0, 0, 0,
                -1, 0, 0, xR, xG, xB, a, light);
    }

    /**
     * Sleek glowing 3D edge bezel framing a single visible functional/controller block at center (cx, cy, cz)
     * so installed modules stand out as sci-fi illuminated sockets without covering their face texture.
     */
    public static void drawBlockSocketFrame(
            PoseStack ps, VertexConsumer vc,
            float cx, float cy, float cz, float halfSize, float thick,
            int r, int g, int b, int a, int light
    ) {
        float x0 = cx - halfSize, x1 = cx + halfSize;
        float y1 = cy + halfSize;
        float z0 = cz - halfSize, z1 = cz + halfSize;
        // Top 4 rim bars (always clearly visible on top-exposed Controller / Core Units)
        drawBox(ps, vc, x0, y1 - thick, z0, x1, y1, z0 + thick, r, g, b, a, light);
        drawBox(ps, vc, x0, y1 - thick, z1 - thick, x1, y1, z1, r, g, b, a, light);
        drawBox(ps, vc, x0, y1 - thick, z0 + thick, x0 + thick, y1, z1 - thick, r, g, b, a, light);
        drawBox(ps, vc, x1 - thick, y1 - thick, z0 + thick, x1, y1, z1 - thick, r, g, b, a, light);
    }

    /**
     * UV-mapped closed 3D hollow ring deck so custom astronomical degree-tick / filigree textures wrap
     * seamlessly around the circumference.
     */
    public static void drawTexturedHollowRingDeck(
            PoseStack ps, VertexConsumer vc,
            float rIn, float rOut, float yBottom, float yTop, int sides, float uRepeats,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int botR = clampColor(r * 0.72F), botG = clampColor(g * 0.72F), botB = clampColor(b * 0.72F);
        for (int i = 0; i < sides; i++) {
            float a0 = (float) (Math.PI * 2.0 * i / sides);
            float a1 = (float) (Math.PI * 2.0 * (i + 1) / sides);
            float u0 = uRepeats * i / sides;
            float u1 = uRepeats * (i + 1) / sides;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float cm = Mth.cos((a0 + a1) * 0.5F), sm = Mth.sin((a0 + a1) * 0.5F);

            // Top deck (+Y outward CCW)
            putTexturedQuad(vc, pose,
                    c0 * rIn, yTop, s0 * rIn, u0, 0.0F,
                    c1 * rIn, yTop, s1 * rIn, u1, 0.0F,
                    c1 * rOut, yTop, s1 * rOut, u1, 1.0F,
                    c0 * rOut, yTop, s0 * rOut, u0, 1.0F,
                    0.0F, 1.0F, 0.0F, r, g, b, a, light);

            // Bottom deck (-Y outward CCW)
            putTexturedQuad(vc, pose,
                    c0 * rIn, yBottom, s0 * rIn, u0, 0.0F,
                    c0 * rOut, yBottom, s0 * rOut, u0, 1.0F,
                    c1 * rOut, yBottom, s1 * rOut, u1, 1.0F,
                    c1 * rIn, yBottom, s1 * rIn, u1, 0.0F,
                    0.0F, -1.0F, 0.0F, botR, botG, botB, a, light);

            // Outer rim wall
            float oShade = 0.86F + 0.10F * Math.abs(cm) + 0.04F * sm;
            putTexturedQuad(vc, pose,
                    c0 * rOut, yBottom, s0 * rOut, u0, 1.0F,
                    c0 * rOut, yTop, s0 * rOut, u0, 0.0F,
                    c1 * rOut, yTop, s1 * rOut, u1, 0.0F,
                    c1 * rOut, yBottom, s1 * rOut, u1, 1.0F,
                    cm, 0.0F, sm,
                    clampColor(r * oShade), clampColor(g * oShade), clampColor(b * oShade), a, light);

            // Inner rim wall
            float iShade = 0.78F + 0.10F * Math.abs(cm);
            putTexturedQuad(vc, pose,
                    c1 * rIn, yBottom, s1 * rIn, u1, 1.0F,
                    c1 * rIn, yTop, s1 * rIn, u1, 0.0F,
                    c0 * rIn, yTop, s0 * rIn, u0, 0.0F,
                    c0 * rIn, yBottom, s0 * rIn, u0, 1.0F,
                    -cm, 0.0F, -sm,
                    clampColor(r * iShade), clampColor(g * iShade), clampColor(b * iShade), a, light);
        }
    }

    /**
     * UV-mapped curved Bezier 3D meridian arc rib so panel seams, gold filigree edges, and central
     * energy conduits flow cleanly along the entire sweep of the arc.
     */
    public static void drawTexturedCurvedArchRib(
            PoseStack ps, VertexConsumer vc,
            float r0, float y0, float r1, float y1, float r2, float y2,
            float halfWidthZ, float halfThick, int segments, float vRepeats,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int darkR = clampColor(r * 0.80F), darkG = clampColor(g * 0.80F), darkB = clampColor(b * 0.80F);
        int sideR = clampColor(r * 0.90F), sideG = clampColor(g * 0.90F), sideB = clampColor(b * 0.90F);

        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;
            float v0 = vRepeats * t0;
            float v1 = vRepeats * t1;

            float xA = bezier(r0, r1, r2, t0), yA = bezier(y0, y1, y2, t0);
            float xB = bezier(r0, r1, r2, t1), yB = bezier(y0, y1, y2, t1);

            float dx = xB - xA, dy = yB - yA;
            float len = Mth.sqrt(dx * dx + dy * dy);
            if (len < 1e-4F) continue;
            float tx = dx / len, ty = dy / len;
            float nx = ty, ny = -tx;

            float axOut = xA + nx * halfThick, ayOut = yA + ny * halfThick;
            float axIn = xA - nx * halfThick, ayIn = yA - ny * halfThick;
            float bxOut = xB + nx * halfThick, byOut = yB + ny * halfThick;
            float bxIn = xB - nx * halfThick, byIn = yB - ny * halfThick;

            // Outer curved face (+N)
            putTexturedQuad(vc, pose,
                    axOut, ayOut, -halfWidthZ, 0.0F, v0,
                    bxOut, byOut, -halfWidthZ, 0.0F, v1,
                    bxOut, byOut, halfWidthZ, 1.0F, v1,
                    axOut, ayOut, halfWidthZ, 1.0F, v0,
                    nx, ny, 0.0F, r, g, b, a, light);

            // Inner curved face (-N)
            putTexturedQuad(vc, pose,
                    axIn, ayIn, halfWidthZ, 1.0F, v0,
                    bxIn, byIn, halfWidthZ, 1.0F, v1,
                    bxIn, byIn, -halfWidthZ, 0.0F, v1,
                    axIn, ayIn, -halfWidthZ, 0.0F, v0,
                    -nx, -ny, 0.0F, darkR, darkG, darkB, a, light);

            // +Z side wall
            putTexturedQuad(vc, pose,
                    axIn, ayIn, halfWidthZ, 0.0F, v0,
                    axOut, ayOut, halfWidthZ, 0.18F, v0,
                    bxOut, byOut, halfWidthZ, 0.18F, v1,
                    bxIn, byIn, halfWidthZ, 0.0F, v1,
                    0.0F, 0.0F, 1.0F, sideR, sideG, sideB, a, light);

            // -Z side wall
            putTexturedQuad(vc, pose,
                    bxIn, byIn, -halfWidthZ, 0.0F, v1,
                    bxOut, byOut, -halfWidthZ, 0.18F, v1,
                    axOut, ayOut, -halfWidthZ, 0.18F, v0,
                    axIn, ayIn, -halfWidthZ, 0.0F, v0,
                    0.0F, 0.0F, -1.0F, sideR, sideG, sideB, a, light);

            if (i == 0) {
                putTexturedQuad(vc, pose,
                        axIn, ayIn, -halfWidthZ, 0.0F, 0.0F,
                        axOut, ayOut, -halfWidthZ, 0.18F, 0.0F,
                        axOut, ayOut, halfWidthZ, 0.18F, 1.0F,
                        axIn, ayIn, halfWidthZ, 0.0F, 1.0F,
                        -tx, -ty, 0.0F, sideR, sideG, sideB, a, light);
            }
            if (i == segments - 1) {
                putTexturedQuad(vc, pose,
                        bxIn, byIn, halfWidthZ, 0.0F, 0.0F,
                        bxOut, byOut, halfWidthZ, 0.18F, 0.0F,
                        bxOut, byOut, -halfWidthZ, 0.18F, 1.0F,
                        bxIn, byIn, -halfWidthZ, 0.0F, 1.0F,
                        tx, ty, 0.0F, r, g, b, a, light);
            }
        }
    }

    /**
     * Double-sided translucent horizontal holographic reticle disc (for Controller &amp; Unit projection consoles).
     */
    public static void drawHoloDisc(
            PoseStack ps, VertexConsumer vc,
            float radius, float y,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        // Top (+Y)
        putTexturedQuad(vc, pose,
                -radius, y, -radius, 0.0F, 0.0F,
                -radius, y, radius, 0.0F, 1.0F,
                radius, y, radius, 1.0F, 1.0F,
                radius, y, -radius, 1.0F, 0.0F,
                0.0F, 1.0F, 0.0F, r, g, b, a, light);
        // Bottom (-Y)
        putTexturedQuad(vc, pose,
                -radius, y, radius, 0.0F, 1.0F,
                -radius, y, -radius, 0.0F, 0.0F,
                radius, y, -radius, 1.0F, 0.0F,
                radius, y, radius, 1.0F, 1.0F,
                0.0F, -1.0F, 0.0F, r, g, b, a, light);
    }

    private static void putTexturedQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0, float u0, float v0,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            float nx, float ny, float nz,
            int r, int g, int b, int a, int light
    ) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(u2, v2)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(u3, v3)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /**
     * Watertight tapered cubic-Bezier crescent arch arm with shared cross-section vertices (zero seam cracks!)
     * and an optional recessed outer groove channel. Splits body faces vs groove-floor faces into separate
     * calls ({@code grooveOnly}) so the outer channel can be rendered in crisp brushed champagne gold while
     * the main structural body stays calm matte deep cosmic violet!
     */
    public static void drawWatertightGroovedCubicArch(
            PoseStack ps, VertexConsumer vc,
            double[] rPts, double[] yPts, float yOffset,
            int segments, boolean grooveOnly,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        int n = segments + 1;
        float[][][] rings = new float[n][8][3];
        float[][] normals = new float[n][2];
        for (int i = 0; i < n; i++) {
            double t = (double) i / segments;
            double x = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.bezier3(rPts, t);
            double y = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.bezier3(yPts, t) + yOffset;
            double dx = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.bezier3Deriv(rPts, t);
            double dy = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.bezier3Deriv(yPts, t);
            double ln = Math.hypot(dx, dy) + 1e-6;
            float nx = (float) (dy / ln);
            float ny = (float) (-dx / ln);
            normals[i][0] = nx;
            normals[i][1] = ny;

            float w = (float) com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.archWidth(t);
            float th = (float) com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.archThick(t);
            float gw = w * 0.34F;
            float gd = th * 0.38F;
            float fx = (float) x, fy = (float) y;

            rings[i][0] = new float[]{fx - nx * th, fy - ny * th, -w};
            rings[i][1] = new float[]{fx + nx * th, fy + ny * th, -w};
            rings[i][2] = new float[]{fx + nx * th, fy + ny * th, -gw};
            rings[i][3] = new float[]{fx + nx * (th - gd), fy + ny * (th - gd), -gw};
            rings[i][4] = new float[]{fx + nx * (th - gd), fy + ny * (th - gd), gw};
            rings[i][5] = new float[]{fx + nx * th, fy + ny * th, gw};
            rings[i][6] = new float[]{fx + nx * th, fy + ny * th, w};
            rings[i][7] = new float[]{fx - nx * th, fy - ny * th, w};
        }

        for (int i = 0; i < segments; i++) {
            float v0 = 2.5F * i / segments;
            float v1 = 2.5F * (i + 1) / segments;
            float nx = (normals[i][0] + normals[i + 1][0]) * 0.5F;
            float ny = (normals[i][1] + normals[i + 1][1]) * 0.5F;
            for (int k = 0; k < 8; k++) {
                boolean isGroove = (k == 2 || k == 3 || k == 4);
                if (grooveOnly != isGroove) continue;
                int kn = (k + 1) % 8;
                float[] a0 = rings[i][k], b0 = rings[i + 1][k], b1 = rings[i + 1][kn], a1 = rings[i][kn];
                float shade = switch (k) {
                    case 1, 5 -> 1.00F;
                    case 3 -> 1.00F;
                    case 2, 4 -> 0.92F;
                    case 0, 6 -> 0.94F;
                    default -> 0.88F;
                };
                // Bias normals gently upward so underside/inner curved facets stay rich violet and never crush to black
                float rawNx = (k == 0 || k == 6) ? 0.0F : (k == 7) ? -nx : nx;
                float rawNy = (k == 0 || k == 6) ? 0.25F : (k == 7) ? Math.max(-0.15F, -ny + 0.35F) : Math.max(0.15F, ny);
                float rawNz = (k == 0) ? -0.95F : (k == 6) ? 0.95F : 0.0F;
                float nLen = Mth.sqrt(rawNx * rawNx + rawNy * rawNy + rawNz * rawNz);
                float qnx = nLen > 1e-4F ? rawNx / nLen : 0.0F;
                float qny = nLen > 1e-4F ? rawNy / nLen : 1.0F;
                float qnz = nLen > 1e-4F ? rawNz / nLen : 0.0F;
                putTexturedQuad(vc, pose,
                        a0[0], a0[1], a0[2], 0.0F, v0,
                        b0[0], b0[1], b0[2], 0.0F, v1,
                        b1[0], b1[1], b1[2], 1.0F, v1,
                        a1[0], a1[1], a1[2], 1.0F, v0,
                        qnx, qny, qnz,
                        clampColor(r * shade), clampColor(g * shade), clampColor(b * shade), a, light);
            }
        }
        // Closed tip cap on main body pass
        if (!grooveOnly) {
            float[][] rT = rings[segments];
            putTexturedQuad(vc, pose,
                    rT[0][0], rT[0][1], rT[0][2], 0, 0,
                    rT[1][0], rT[1][1], rT[1][2], 1, 0,
                    rT[6][0], rT[6][1], rT[6][2], 1, 1,
                    rT[7][0], rT[7][1], rT[7][2], 0, 1,
                    0, 1, 0, r, g, b, a, light);
        }
    }

    /**
     * Smooth UV-mapped 3D sphere (ideal for the suspended Planisphere focal core).
     */
    public static void drawTexturedSphere(
            PoseStack ps, VertexConsumer vc,
            float radius, int stacks, int slices,
            int r, int g, int b, int a, int light
    ) {
        PoseStack.Pose pose = ps.last();
        for (int i = 0; i < stacks; i++) {
            float phi0 = (float) (Math.PI * (-0.5 + (double) i / stacks));
            float phi1 = (float) (Math.PI * (-0.5 + (double) (i + 1) / stacks));
            float v0 = (float) i / stacks;
            float v1 = (float) (i + 1) / stacks;
            for (int j = 0; j < slices; j++) {
                float th0 = (float) (2.0 * Math.PI * j / slices);
                float th1 = (float) (2.0 * Math.PI * (j + 1) / slices);
                float u0 = (float) j / slices;
                float u1 = (float) (j + 1) / slices;

                float x00 = Mth.cos(phi0) * Mth.cos(th0), y00 = Mth.sin(phi0), z00 = Mth.cos(phi0) * Mth.sin(th0);
                float x10 = Mth.cos(phi1) * Mth.cos(th0), y10 = Mth.sin(phi1), z10 = Mth.cos(phi1) * Mth.sin(th0);
                float x11 = Mth.cos(phi1) * Mth.cos(th1), y11 = Mth.sin(phi1), z11 = Mth.cos(phi1) * Mth.sin(th1);
                float x01 = Mth.cos(phi0) * Mth.cos(th1), y01 = Mth.sin(phi0), z01 = Mth.cos(phi0) * Mth.sin(th1);

                float shade = 0.78F + 0.22F * Math.max(0.0F, (y00 + y10) * 0.5F + 0.35F);
                putTexturedQuad(vc, pose,
                        x00 * radius, y00 * radius, z00 * radius, u0, v0,
                        x10 * radius, y10 * radius, z10 * radius, u0, v1,
                        x11 * radius, y11 * radius, z11 * radius, u1, v1,
                        x01 * radius, y01 * radius, z01 * radius, u1, v0,
                        (x00 + x11) * 0.5F, (y00 + y11) * 0.5F, (z00 + z11) * 0.5F,
                        clampColor(r * shade), clampColor(g * shade), clampColor(b * shade), a, light);
            }
        }
    }

    public static int brightLight() {
        return LightTexture.FULL_BRIGHT;
    }

    /**
     * Clean outdoor architectural light floor so marble exteriors never turn muddy dark grey
     * when the controller block sits inside a solid/shaded interior.
     */
    public static int architecturalLight(int packedLight) {
        int block = Math.max(14, LightTexture.block(packedLight));
        int sky = Math.max(15, LightTexture.sky(packedLight));
        return LightTexture.pack(block, sky);
    }
}
