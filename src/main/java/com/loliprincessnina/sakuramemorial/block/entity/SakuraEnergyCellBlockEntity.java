package com.loliprincessnina.sakuramemorial.block.entity;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.util.AECableType;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier;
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
            host.setChanged();
        }
    };

    private final SakuraEnergyCellTier tier;
    private final IManagedGridNode mainNode;
    private double internalCurrentPower = 0.0;
    private int lastFullness = -1;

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
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            updateFullnessState();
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

    public void setStoredPower(double power) {
        this.internalCurrentPower = Math.max(0.0, Math.min(tier.getMaxPower(), power));
        updateFullnessState();
        setChanged();
    }

    private void updateFullnessState() {
        if (level == null || level.isClientSide) {
            return;
        }
        double max = tier.getMaxPower();
        int fullness;
        if (internalCurrentPower <= 0.001) {
            fullness = 0;
        } else {
            double ratio = internalCurrentPower / max;
            fullness = Math.min(SakuraEnergyCellBlock.MAX_FULLNESS, 1 + (int) Math.floor(ratio * 3.999));
        }
        if (fullness != lastFullness) {
            lastFullness = fullness;
            BlockState state = getBlockState();
            if (state.hasProperty(SakuraEnergyCellBlock.FULLNESS) && state.getValue(SakuraEnergyCellBlock.FULLNESS) != fullness) {
                level.setBlock(worldPosition, state.setValue(SakuraEnergyCellBlock.FULLNESS, fullness), Block.UPDATE_CLIENTS);
            }
        }
    }

    // ==================== IAEPowerStorage ====================

    @Override
    public double injectAEPower(double amt, Actionable mode) {
        if (amt <= 0.0) {
            return 0.0;
        }
        double max = tier.getMaxPower();
        double space = Math.max(0.0, max - internalCurrentPower);
        double accepted = Math.min(amt, space);
        if (mode == Actionable.MODULATE && accepted > 0.0) {
            internalCurrentPower += accepted;
            updateFullnessState();
            setChanged();
        }
        return amt - accepted;
    }

    @Override
    public double extractAEPower(double amt, Actionable mode, PowerMultiplier usePowerMultiplier) {
        if (amt <= 0.0 || internalCurrentPower <= 0.0) {
            return 0.0;
        }
        double requested = usePowerMultiplier.multiply(amt);
        double extracted = Math.min(requested, internalCurrentPower);
        if (mode == Actionable.MODULATE && extracted > 0.0) {
            internalCurrentPower -= extracted;
            updateFullnessState();
            setChanged();
        }
        return usePowerMultiplier.divide(extracted);
    }

    @Override
    public double getAEMaxPower() {
        return tier.getMaxPower();
    }

    @Override
    public double getAECurrentPower() {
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
        tag.putDouble("StoredPower", internalCurrentPower);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        this.internalCurrentPower = Math.max(0.0, Math.min(tier.getMaxPower(), tag.getDouble("StoredPower")));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putDouble("StoredPower", internalCurrentPower);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
