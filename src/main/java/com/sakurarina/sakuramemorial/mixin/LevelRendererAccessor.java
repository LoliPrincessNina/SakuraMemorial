package com.sakurarina.sakuramemorial.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes {@link LevelRenderer#setSectionDirty(int, int, int, boolean)} so multiblock custom-model
 * visibility switches can request immediate main-thread section rebuilds (eliminating Sodium deferred
 * chunk-rebuild Z-fighting frames).
 */
@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {

    @Invoker("setSectionDirty")
    void sakuramemorial$setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread);
}
