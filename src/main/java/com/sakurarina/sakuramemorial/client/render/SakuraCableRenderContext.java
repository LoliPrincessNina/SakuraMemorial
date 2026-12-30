package com.sakurarina.sakuramemorial.client.render;

/**
 * Thread-local render flag toggled around AE2's {@code CableBusBakedModel#addCableQuads}
 * and {@code getParticleTextures} so {@code CableBuilder} emits Sakura Memorial cable textures
 * and pastel sakura-pink / crystal-cyan channel strips in-world.
 */
public final class SakuraCableRenderContext {

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SakuraCableRenderContext() {
    }

    public static boolean isActive() {
        return Boolean.TRUE.equals(ACTIVE.get());
    }

    public static void setActive(boolean active) {
        if (active) {
            ACTIVE.set(Boolean.TRUE);
        } else {
            ACTIVE.remove();
        }
    }
}
