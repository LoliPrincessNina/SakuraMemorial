package com.sakurarina.sakuramemorial.mixin;

import appeng.me.Grid;
import appeng.me.GridNode;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import com.sakurarina.sakuramemorial.part.SakuraMemorialCablePart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adjusts AE2's per-node channel ceiling strictly for Mnemosyne Athenaeum networking:
 * <ul>
 *   <li>{@link MnemosyneNodeBlockEntity}: exposes the full shared frequency pool ({@code channelUnits × 32}).</li>
 *   <li>{@link MnemosyneAthenaeumCoreBlockEntity}: exposes total capacity across all installed channel units.</li>
 *   <li>{@link SakuraMemorialCablePart}: unlimited capacity ONLY when the grid contains a formed
 *       Mnemosyne Athenaeum Core; otherwise falls back to standard AE2 Smart Cable rules.</li>
 * </ul>
 */
@Mixin(value = GridNode.class, remap = false)
public abstract class GridNodeMixin {

    @Shadow
    @Final
    private Object owner;

    @Shadow
    private Grid myGrid;

    @Inject(method = "getMaxChannels", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$overrideMnemosyneMaxChannels(CallbackInfoReturnable<Integer> cir) {
        if (this.owner instanceof MnemosyneNodeBlockEntity node) {
            cir.setReturnValue(node.getEffectiveMaxChannels());
        } else if (this.owner instanceof MnemosyneAthenaeumCoreBlockEntity core) {
            cir.setReturnValue(core.isFormed() ? Math.max(32, core.getTotalChannelCapacity()) : 0);
        } else if (this.owner instanceof SakuraMemorialCablePart && this.myGrid != null) {
            for (MnemosyneAthenaeumCoreBlockEntity core : this.myGrid.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
                if (core != null && core.isFormed()) {
                    cir.setReturnValue(Integer.MAX_VALUE / 4);
                    return;
                }
            }
        }
    }
}
