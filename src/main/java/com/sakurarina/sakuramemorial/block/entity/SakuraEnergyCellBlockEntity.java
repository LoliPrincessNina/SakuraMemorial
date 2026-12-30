package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.networking.events.GridPowerStorageStateChanged;
import appeng.api.networking.events.GridPowerStorageStateChanged.PowerEventType;
import appeng.api.util.AECableType;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * AE2 ME network energy cell BlockEntity supporting 64-bit double capacity up to 26.8435456 T AE.
 */
public class SakuraEnergyCellBlockEntity extends BlockEntity implements IInWorldGridNodeHost, IAEPowerStorage {

    private static final IGridNodeListener<SakuraEnergyCellBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(SakuraEnergyCellBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(SakuraEnergyCellBlockEntity host, IGridNode node, State state) {
            host.onGridStateChanged();
        }

        @Override
        public void onGridChanged(SakuraEnergyCellBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }

        @Override
        public void onInWorldConnectionChanged(SakuraEnergyCellBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }
    };

    private final SakuraEnergyCellTier tier;
    private final IManagedGridNode mainNode;
    private long internalCurrentPower = 0L;

    public SakuraEnergyCellBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SakuraEnergyCellTier tier
    ) {
        super(type, pos, state);
        this.tier = tier;
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(tier.getBlock())
                .setInWorldNode(true)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0)
                .addService(IAEPowerStorage.class, this);
    }

    public SakuraEnergyCellTier getTier() {
        return tier;
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, SakuraEnergyCellBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            updateBlockState();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    public boolean isOnline() {
        if (level != null && level.isClientSide) {
            BlockState state = getBlockState();
            return state.hasProperty(SakuraEnergyCellBlock.ONLINE) && state.getValue(SakuraEnergyCellBlock.ONLINE);
        }
        IGridNode node = mainNode.getNode();
        return node != null && !node.getConnections().isEmpty() && mainNode.isOnline();
    }

    private void onGridStateChanged() {
        updateBlockState();
        setChanged();
    }

    private void emitPowerEvent(PowerEventType type) {
        mainNode.ifPresent(grid -> grid.postEvent(new GridPowerStorageStateChanged(this, type)));
    }

    public void setStoredPower(double power) {
        setStoredPowerLong(Math.round(power));
    }

    public void setStoredPowerLong(long power) {
        long max = tier.getMaxPowerLong();
        boolean wasEmpty = this.internalCurrentPower <= 0L;
        boolean wasFull = this.internalCurrentPower >= max;
        this.internalCurrentPower = Math.max(0L, Math.min(max, power));
        if (wasEmpty && this.internalCurrentPower > 0L) {
            emitPowerEvent(PowerEventType.PROVIDE_POWER);
        }
        if (wasFull && this.internalCurrentPower < max) {
            emitPowerEvent(PowerEventType.RECEIVE_POWER);
        }
        updateBlockState();
        setChanged();
    }

    private void updateBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        long max = tier.getMaxPowerLong();
        int fullness;
        if (internalCurrentPower <= 0L) {
            fullness = 0;
        } else {
            double ratio = (double) internalCurrentPower / Math.max(1.0, (double) max);
            fullness = Math.min(SakuraEnergyCellBlock.MAX_FULLNESS, 1 + (int) Math.floor(ratio * 3.999));
        }
        boolean online = isOnline();
        BlockState state = getBlockState();
        BlockState next = state;
        if (next.hasProperty(SakuraEnergyCellBlock.FULLNESS) && next.getValue(SakuraEnergyCellBlock.FULLNESS) != fullness) {
            next = next.setValue(SakuraEnergyCellBlock.FULLNESS, fullness);
        }
        if (next.hasProperty(SakuraEnergyCellBlock.ONLINE) && next.getValue(SakuraEnergyCellBlock.ONLINE) != online) {
            next = next.setValue(SakuraEnergyCellBlock.ONLINE, online);
        }
        if (next != state) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }
    }

    // ==================== IAEPowerStorage ====================

    @Override
    public double injectAEPower(double amt, Actionable mode) {
        if (amt <= 0.0) {
            return 0.0;
        }
        long max = tier.getMaxPowerLong();
        long space = Math.max(0L, max - internalCurrentPower);
        long req = amt >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(amt);
        long accepted = Math.min(req, space);
        if (mode == Actionable.MODULATE && accepted > 0L) {
            boolean wasEmpty = internalCurrentPower <= 0L;
            internalCurrentPower += accepted;
            if (wasEmpty && internalCurrentPower > 0L) {
                emitPowerEvent(PowerEventType.PROVIDE_POWER);
            }
            updateBlockState();
            setChanged();
        }
        return Math.max(0.0, amt - accepted);
    }

    @Override
    public double extractAEPower(double amt, Actionable mode, PowerMultiplier usePowerMultiplier) {
        if (amt <= 0.0 || internalCurrentPower <= 0L) {
            return 0.0;
        }
        long max = tier.getMaxPowerLong();
        double requestedD = usePowerMultiplier.multiply(amt);
        long requested = requestedD >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(requestedD);
        long extracted = Math.min(requested, internalCurrentPower);
        if (mode == Actionable.MODULATE && extracted > 0L) {
            boolean wasFull = internalCurrentPower >= max;
            internalCurrentPower -= extracted;
            if (wasFull && internalCurrentPower < max) {
                emitPowerEvent(PowerEventType.RECEIVE_POWER);
            }
            updateBlockState();
            setChanged();
        }
        return usePowerMultiplier.divide((double) extracted);
    }

    @Override
    public double getAEMaxPower() {
        return tier.getMaxPower();
    }

    @Override
    public double getAECurrentPower() {
        return (double) internalCurrentPower;
    }

    public long getStoredPowerLong() {
        return internalCurrentPower;
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Override
    public AccessRestriction getPowerFlow() {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public int getPriority() {
        return tier.getPriority();
    }

    // ==================== NBT & Sync ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.putLong("StoredPower", internalCurrentPower);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        long raw = tag.contains("StoredPower", net.minecraft.nbt.Tag.TAG_LONG)
                ? tag.getLong("StoredPower")
                : Math.round(tag.getDouble("StoredPower"));
        this.internalCurrentPower = Math.max(0L, Math.min(tier.getMaxPowerLong(), raw));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putLong("StoredPower", internalCurrentPower);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
