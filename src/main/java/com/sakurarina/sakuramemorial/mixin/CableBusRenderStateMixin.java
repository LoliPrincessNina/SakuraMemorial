package com.sakurarina.sakuramemorial.mixin;

import appeng.client.render.cablebus.CableBusRenderState;
import com.sakurarina.sakuramemorial.client.render.ISakuraCableRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CableBusRenderState.class, remap = false)
public abstract class CableBusRenderStateMixin implements ISakuraCableRenderState {

    @Unique
    private boolean sakuramemorial$sakuraCable;

    @Override
    public boolean sakuramemorial$isSakuraCable() {
        return this.sakuramemorial$sakuraCable;
    }

    @Override
    public void sakuramemorial$setSakuraCable(boolean value) {
        this.sakuramemorial$sakuraCable = value;
    }

    @Inject(method = "hashCode", at = @At("RETURN"), cancellable = true)
    private void sakuramemorial$appendHashCode(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(cir.getReturnValueI() * 31 + (this.sakuramemorial$sakuraCable ? 1231 : 1237));
    }

    @Inject(method = "equals", at = @At("RETURN"), cancellable = true)
    private void sakuramemorial$checkEquals(Object obj, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && obj instanceof ISakuraCableRenderState other) {
            if (this.sakuramemorial$sakuraCable != other.sakuramemorial$isSakuraCable()) {
                cir.setReturnValue(false);
            }
        }
    }
}
