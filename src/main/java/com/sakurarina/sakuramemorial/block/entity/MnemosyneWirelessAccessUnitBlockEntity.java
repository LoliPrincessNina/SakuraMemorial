package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.GridHelper;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

/**
 * 1F fixed Wireless Access Unit for the <b>Mnemosyne Athenaeum</b>.
 * <p>
 * Subclasses AE2's {@link WirelessAccessPointBlockEntity} directly so it
 * inherits the exact
 * native GUI ({@code WirelessAccessPointMenu}), wireless booster slot, linkable
 * card slots,
 * and full compatibility with every vanilla and third-party wireless terminal
 * (e.g. ae2wtlib).
 */
public class MnemosyneWirelessAccessUnitBlockEntity extends WirelessAccessPointBlockEntity {

    public static final double STANDBY_POWER_AE_PER_TICK = 512.0;

    @Nullable
    private IGridConnection coreLink = null;
    @Nullable
    private BlockPos linkedCorePos = null;

    public MnemosyneWirelessAccessUnitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MNEMOSYNE_WIRELESS_ACCESS_UNIT.get(), pos, state);
        getMainNode().setIdlePowerUsage(STANDBY_POWER_AE_PER_TICK);
    }

    @Override
    public Set<Direction> getGridConnectableSides(appeng.api.orientation.BlockOrientation orientation) {
        return EnumSet.allOf(Direction.class);
    }

    @Override
    public void onReady() {
        super.onReady();
        getMainNode().setIdlePowerUsage(STANDBY_POWER_AE_PER_TICK);
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        updateMnemosyneIdlePower();
    }

    @Override
    public void saveChanges() {
        super.saveChanges();
        updateMnemosyneIdlePower();
    }

    private void updateMnemosyneIdlePower() {
        if (getMainNode().getNode() != null) {
            double boosterBonus = countBoosters() * 16.0;
            getMainNode().setIdlePowerUsage(STANDBY_POWER_AE_PER_TICK + boosterBonus);
        }
    }

    private int countBoosters() {
        var inv = getInternalInventory();
        if (inv.size() > 0) {
            return inv.getStackInSlot(0).getCount();
        }
        return 0;
    }

    @Override
    public double getRange() {
        var inv = getInternalInventory();
        if (inv.size() > 0) {
            var booster = inv.getStackInSlot(0);
            if (!booster.isEmpty()) {
                String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(booster.getItem()).toString().toLowerCase(java.util.Locale.ROOT);
                if (id.contains("infinity") || id.contains("dimension") || id.contains("quantum")) {
                    return Double.MAX_VALUE;
                }
            }
        }
        return Math.max(64.0, super.getRange());
    }

    /**
     * Links this wireless access point internally to its owning Athenaeum Core
     * node.
     */
    public void syncCoreLink(@Nullable BlockPos corePos, @Nullable IGridNode coreNode) {
        if (level == null || level.isClientSide) {
            return;
        }
        if (corePos == null || coreNode == null) {
            clearCoreLink();
            return;
        }
        IGridNode myNode = getMainNode().getNode();
        if (myNode == null) {
            return;
        }
        if (coreLink != null && corePos.equals(linkedCorePos) && myNode.getConnections().contains(coreLink)) {
            return;
        }
        clearCoreLink();
        if (myNode != coreNode) {
            try {
                coreLink = GridHelper.createConnection(myNode, coreNode);
                linkedCorePos = corePos.immutable();
            } catch (IllegalStateException ignored) {
            }
        }
    }

    @Nullable
    public BlockPos getLinkedCorePos() {
        return linkedCorePos;
    }

    public void clearCoreLink() {
        if (coreLink != null) {
            try {
                coreLink.destroy();
            } catch (IllegalStateException ignored) {
            }
            coreLink = null;
        }
        linkedCorePos = null;
    }

    @Override
    public void setRemoved() {
        clearCoreLink();
        super.setRemoved();
    }
}
