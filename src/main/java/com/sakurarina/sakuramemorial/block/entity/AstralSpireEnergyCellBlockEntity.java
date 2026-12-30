package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

/**
 * Independent BlockEntity for each Astral Convergence Spire AE or FE energy cell (Sakura ~ Genesis).
 * <ul>
 *   <li>T1–T5 &amp; T6 Fathomless ({@link Long#MAX_VALUE}): maintain their own 64-bit {@code long} buffer
 *       so the multiblock never overflows a single {@code long}.</li>
 *   <li>T7 Genesis (nominal {@code BIG_INT}): acts as an infinite AE/FE source that never deducts
 *       and absorbs any inserted energy.</li>
 * </ul>
 */
public class AstralSpireEnergyCellBlockEntity extends BlockEntity {

    private final AstralSpireCellTier tier;
    private long storedEnergy = 0L;
    @Nullable
    private BlockPos controllerPos;

    @Nullable
    private final IEnergyStorage feEnergyStorage;

    public AstralSpireEnergyCellBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            AstralSpireCellTier tier
    ) {
        super(type, pos, state);
        this.tier = tier;
        this.feEnergyStorage = tier.isFe() ? new SpireFeStorage() : null;
    }

    public AstralSpireCellTier getTier() {
        return tier;
    }

    public long getStoredEnergy() {
        return tier.isGenesis() ? Long.MAX_VALUE : storedEnergy;
    }

    public BigInteger getStoredEnergyBig() {
        return tier.isGenesis() ? tier.getCapacityBig() : BigInteger.valueOf(storedEnergy);
    }

    public long getCapacity() {
        return tier.getCapacity();
    }

    public BigInteger getCapacityBig() {
        return tier.getCapacityBig();
    }

    public long getRemainingSpace() {
        return tier.isGenesis() ? Long.MAX_VALUE : Math.max(0L, tier.getCapacity() - storedEnergy);
    }

    public void setStoredEnergy(long amount) {
        if (tier.isGenesis()) {
            return;
        }
        long clamped = Math.max(0L, Math.min(tier.getCapacity(), amount));
        if (this.storedEnergy != clamped) {
            this.storedEnergy = clamped;
            setChanged();
        }
    }

    public long insertEnergy(long amount, boolean simulate) {
        if (amount <= 0L) {
            return 0L;
        }
        if (tier.isGenesis()) {
            return amount;
        }
        long space = getRemainingSpace();
        long accepted = Math.min(space, amount);
        if (!simulate && accepted > 0L) {
            storedEnergy += accepted;
            setChanged();
        }
        return accepted;
    }

    public long extractEnergy(long amount, boolean simulate) {
        if (amount <= 0L) {
            return 0L;
        }
        if (tier.isGenesis()) {
            return amount;
        }
        if (storedEnergy <= 0L) {
            return 0L;
        }
        long extracted = Math.min(storedEnergy, amount);
        if (!simulate && extracted > 0L) {
            storedEnergy -= extracted;
            setChanged();
        }
        return extracted;
    }

    @Nullable
    public BlockPos getControllerPos() {
        return controllerPos;
    }

    public void setControllerPos(@Nullable BlockPos controllerPos) {
        this.controllerPos = controllerPos;
        setChanged();
    }

    @Nullable
    public AstralSpireControllerBlockEntity getLinkedController() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos)) {
            return null;
        }
        if (level.getBlockEntity(controllerPos) instanceof AstralSpireControllerBlockEntity ctrl && ctrl.isFormed()) {
            return ctrl;
        }
        return null;
    }

    public void setOnlineState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(AstralSpireEnergyCellBlock.ONLINE)
                && state.getValue(AstralSpireEnergyCellBlock.ONLINE) != online) {
            level.setBlock(worldPosition, state.setValue(AstralSpireEnergyCellBlock.ONLINE, online), Block.UPDATE_CLIENTS);
        }
    }

    public boolean tryOpenLinkedControllerGui(Player player) {
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.revalidateImmediately();
            player.openMenu(ctrl, ctrl.getBlockPos());
            return true;
        }
        return false;
    }

    public void notifyControllerOnRemoval() {
        if (level == null || level.isClientSide || controllerPos == null || !level.isLoaded(controllerPos)) {
            return;
        }
        if (level.getBlockEntity(controllerPos) instanceof AstralSpireControllerBlockEntity ctrl) {
            ctrl.requestValidation();
        }
    }

    public void notifyNearbyControllers() {
        if (level == null || level.isClientSide) {
            return;
        }
        int ox = worldPosition.getX();
        int oy = worldPosition.getY();
        int oz = worldPosition.getZ();
        int baseCx = ox >> 4;
        int baseCz = oz >> 4;
        for (int cdx = -2; cdx <= 2; cdx++) {
            for (int cdz = -2; cdz <= 2; cdz++) {
                int cx = baseCx + cdx;
                int cz = baseCz + cdz;
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                for (BlockEntity be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    if (be instanceof AstralSpireControllerBlockEntity ctrl) {
                        BlockPos cp = ctrl.getBlockPos();
                        if (Math.abs(cp.getX() - ox) <= 26
                                && Math.abs(cp.getZ() - oz) <= 26
                                && Math.abs(cp.getY() - oy) <= 12) {
                            ctrl.requestValidation();
                        }
                    }
                }
            }
        }
    }

    /**
     * Pushes FE from this cell / formed tower into adjacent non-spire FE receivers (cables / machines).
     */
    public void pushFeToAdjacentReceivers() {
        if (!tier.isFe() || level == null || level.isClientSide) {
            return;
        }
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(dir);
            if (!level.isLoaded(neighborPos)) {
                continue;
            }
            if (level.getBlockEntity(neighborPos) instanceof AstralSpireEnergyCellBlockEntity) {
                continue;
            }
            IEnergyStorage receiver = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, dir.getOpposite());
            if (receiver == null || !receiver.canReceive()) {
                continue;
            }
            int available = ctrl != null
                    ? (int) Math.min(Integer.MAX_VALUE, ctrl.extractFeFromTower(Integer.MAX_VALUE, true))
                    : (tier.isGenesis() ? Integer.MAX_VALUE : (int) Math.min(Integer.MAX_VALUE, storedEnergy));
            if (available <= 0) {
                break;
            }
            int accepted = receiver.receiveEnergy(available, false);
            if (accepted > 0) {
                if (ctrl != null) {
                    ctrl.extractFeFromTower(accepted, false);
                } else {
                    extractEnergy(accepted, false);
                }
            }
        }
    }

    @Nullable
    public IEnergyStorage getFeEnergyStorage(@Nullable Direction side) {
        return feEnergyStorage;
    }

    private final class SpireFeStorage implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            if (toExtract <= 0) {
                return 0;
            }
            AstralSpireControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null) {
                return (int) Math.min(Integer.MAX_VALUE, ctrl.extractFeFromTower(toExtract, simulate));
            }
            return (int) Math.min(Integer.MAX_VALUE, AstralSpireEnergyCellBlockEntity.this.extractEnergy(toExtract, simulate));
        }

        @Override
        public int getEnergyStored() {
            AstralSpireControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null) {
                BigInteger total = ctrl.getTotalFeStored();
                return total.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) >= 0
                        ? Integer.MAX_VALUE
                        : total.intValue();
            }
            return tier.isGenesis() ? Integer.MAX_VALUE : (int) Math.min(Integer.MAX_VALUE, storedEnergy);
        }

        @Override
        public int getMaxEnergyStored() {
            AstralSpireControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null) {
                BigInteger max = ctrl.getTotalFeCapacity();
                return max.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) >= 0
                        ? Integer.MAX_VALUE
                        : max.intValue();
            }
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("StoredEnergy", storedEnergy);
        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedEnergy = Math.max(0L, Math.min(tier.getCapacity(), tag.getLong("StoredEnergy")));
        this.controllerPos = tag.contains("ControllerPos") ? BlockPos.of(tag.getLong("ControllerPos")) : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putLong("StoredEnergy", storedEnergy);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
