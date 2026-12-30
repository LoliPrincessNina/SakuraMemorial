package com.sakurarina.sakuramemorial.mixin;

import appeng.api.parts.IPart;
import appeng.client.render.cablebus.CableBusRenderState;
import appeng.parts.CableBusContainer;
import com.sakurarina.sakuramemorial.client.render.ISakuraCableRenderState;
import com.sakurarina.sakuramemorial.part.SakuraMemorialCablePart;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CableBusContainer.class, remap = false)
public abstract class CableBusContainerMixin {

    @Shadow
    @Nullable
    public abstract IPart getPart(@Nullable Direction partLocation);

    @Inject(method = "getRenderState", at = @At("RETURN"))
    private void sakuramemorial$tagSakuraCableRenderState(CallbackInfoReturnable<CableBusRenderState> cir) {
        if (this.getPart(null) instanceof SakuraMemorialCablePart
                && cir.getReturnValue() instanceof ISakuraCableRenderState state) {
            state.sakuramemorial$setSakuraCable(true);
        }
    }
}
