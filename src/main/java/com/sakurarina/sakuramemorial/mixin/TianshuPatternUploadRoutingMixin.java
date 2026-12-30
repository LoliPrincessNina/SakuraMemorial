package com.sakurarina.sakuramemorial.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Soft-compatibility mixin for AE2LT's Tianshu Pattern Terminal auto-upload routing.
 * Registers Sakura Wonderland Core as a valid crafting pattern upload group when AE2LT is installed.
 */
@Pseudo
@Mixin(targets = "com.moakiee.ae2lt.logic.tianshu.terminal.TianshuPatternUploadRouting", remap = false)
public class TianshuPatternUploadRoutingMixin {

    @Unique
    private static final ResourceLocation SAKURAMEMORIAL$WONDERLAND_CORE_ID =
            ResourceLocation.fromNamespaceAndPath("sakuramemorial", "sakura_wonderland_core");

    @Inject(method = "isCraftingUploadGroupId", at = @At("HEAD"), cancellable = true, require = 0)
    private static void sakuramemorial$includeWonderland(ResourceLocation id, CallbackInfoReturnable<Boolean> cir) {
        if (SAKURAMEMORIAL$WONDERLAND_CORE_ID.equals(id)) {
            cir.setReturnValue(true);
        }
    }
}
