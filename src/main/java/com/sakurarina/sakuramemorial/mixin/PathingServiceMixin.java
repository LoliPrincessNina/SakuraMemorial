package com.sakurarina.sakuramemorial.mixin;

import appeng.api.networking.IGridNode;
import appeng.api.networking.pathing.ControllerState;
import appeng.me.Grid;
import appeng.me.service.PathingService;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows a formed <b>Mnemosyne Athenaeum Core</b> to act as a Super ME Controller,
 * superseding vanilla AE2 controllers without triggering {@link ControllerState#CONTROLLER_CONFLICT}.
 */
@Mixin(value = PathingService.class, remap = false)
public abstract class PathingServiceMixin {

    @Shadow
    @Final
    private Grid grid;

    @Shadow
    private ControllerState controllerState;

    @Shadow
    private boolean recalculateControllerNextTick;

    @Inject(method = "addNode", at = @At("TAIL"))
    private void sakuramemorial$recalcOnMnemosyneAdd(IGridNode gridNode, CompoundTag savedData, CallbackInfo ci) {
        if (gridNode != null && gridNode.getOwner() instanceof MnemosyneAthenaeumCoreBlockEntity) {
            this.recalculateControllerNextTick = true;
        }
    }

    @Inject(method = "removeNode", at = @At("TAIL"))
    private void sakuramemorial$recalcOnMnemosyneRemove(IGridNode gridNode, CallbackInfo ci) {
        if (gridNode != null && gridNode.getOwner() instanceof MnemosyneAthenaeumCoreBlockEntity) {
            this.recalculateControllerNextTick = true;
        }
    }

    @Inject(method = "repath", at = @At("TAIL"))
    private void sakuramemorial$recalcOnMnemosyneRepath(CallbackInfo ci) {
        if (this.grid != null && !this.grid.getMachines(MnemosyneAthenaeumCoreBlockEntity.class).isEmpty()) {
            this.recalculateControllerNextTick = true;
        }
    }

    @Inject(method = "updateControllerState", at = @At("TAIL"))
    private void sakuramemorial$enableMnemosyneSuperController(CallbackInfo ci) {
        if (this.grid == null) {
            return;
        }
        for (MnemosyneAthenaeumCoreBlockEntity core : this.grid.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
            if (core != null && core.isFormed()) {
                this.controllerState = ControllerState.CONTROLLER_ONLINE;
                return;
            }
        }
    }
}
