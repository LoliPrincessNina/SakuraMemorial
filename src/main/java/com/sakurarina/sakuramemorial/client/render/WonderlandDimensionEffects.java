package com.sakurarina.sakuramemorial.client.render;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Custom dreamy golden-rose twilight sky &amp; horizon effects for <b>Alice in Wonderland</b>.
 */
public final class WonderlandDimensionEffects extends DimensionSpecialEffects {

    public WonderlandDimensionEffects() {
        super(192.0F, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        // Blend softly toward warm pastel sakura-lavender twilight so the horizon stays dreamy
        double r = MthLerp(brightness, 0.34, fogColor.x * 0.92 + 0.14);
        double g = MthLerp(brightness, 0.22, fogColor.y * 0.86 + 0.08);
        double b = MthLerp(brightness, 0.42, fogColor.z * 0.96 + 0.14);
        return new Vec3(Math.min(1.0, r), Math.min(1.0, g), Math.min(1.0, b));
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    private static double MthLerp(float t, double a, double b) {
        return a + (b - a) * t;
    }
}
