package com.sakurarina.sakuramemorial.mixin;

import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.api.networking.IGrid;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.items.tools.powered.WirelessTerminalItem;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneWirelessAccessUnitBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows AE2's {@link WirelessTerminalMenuHost} (and all wireless terminals including ae2wtlib)
 * to discover {@link MnemosyneWirelessAccessUnitBlockEntity} on the linked grid.
 * <p>
 * AE2's {@code Grid#getMachines(Class)} performs an exact {@code Class} lookup for
 * {@code WirelessAccessPointBlockEntity.class}, which misses subclasses registered under their own class.
 */
@Mixin(value = WirelessTerminalMenuHost.class, remap = false)
public abstract class WirelessTerminalMenuHostMixin<T extends WirelessTerminalItem> extends ItemMenuHost<T> {

    protected WirelessTerminalMenuHostMixin() {
        super(null, null, null);
    }

    @Shadow
    private IWirelessAccessPoint currentAccessPoint;

    @Shadow
    protected double currentDistanceFromGrid;

    @Shadow
    protected double currentRemainingRange;

    @Shadow
    @Nullable
    private IGrid getLinkedGrid(ItemStack stack) {
        return null;
    }

    @Inject(method = "updateConnectedAccessPoint", at = @At("TAIL"))
    private void sakuramemorial$checkMnemosyneWirelessUnits(CallbackInfo ci) {
        IGrid grid = getLinkedGrid(getItemStack());
        if (grid == null) {
            return;
        }
        double bestDist = this.currentAccessPoint != null ? this.currentDistanceFromGrid : Double.MAX_VALUE;
        for (MnemosyneWirelessAccessUnitBlockEntity unit : grid.getMachines(MnemosyneWirelessAccessUnitBlockEntity.class)) {
            if (unit == null || !unit.isActive()) {
                continue;
            }
            var loc = unit.getLocation();
            double range = unit.getRange();
            boolean crossDim = range >= Double.MAX_VALUE / 2.0;
            if (!crossDim && loc.getLevel() != getPlayer().level()) {
                continue;
            }
            double dist = crossDim
                    ? 0.0
                    : Math.sqrt(getPlayer().distanceToSqr(
                            loc.getPos().getX() + 0.5,
                            loc.getPos().getY() + 0.5,
                            loc.getPos().getZ() + 0.5));
            if (dist <= range && dist < bestDist) {
                bestDist = dist;
                this.currentAccessPoint = unit;
                this.currentDistanceFromGrid = dist;
                this.currentRemainingRange = crossDim ? Double.MAX_VALUE : Math.max(0.0, range - dist);
            }
        }
    }
}
