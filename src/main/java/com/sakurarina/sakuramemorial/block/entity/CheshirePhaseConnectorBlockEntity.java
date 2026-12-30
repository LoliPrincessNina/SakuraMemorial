package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.util.AECableType;
import com.sakurarina.sakuramemorial.block.CheshirePhaseConnectorBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Dense-capacity wireless wall-piercing 1-to-1 AE2 grid connection bridge.
 */
public class CheshirePhaseConnectorBlockEntity extends BlockEntity implements IInWorldGridNodeHost {

    private static final double IDLE_POWER = 8.0;

    private static final IGridNodeListener<CheshirePhaseConnectorBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(CheshirePhaseConnectorBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(CheshirePhaseConnectorBlockEntity host, IGridNode node, State state) {
                    host.updateBlockState();
                }

                @Override
                public void onGridChanged(CheshirePhaseConnectorBlockEntity host, IGridNode node) {
                    host.updateBlockState();
                }

                @Override
                public void onInWorldConnectionChanged(CheshirePhaseConnectorBlockEntity host, IGridNode node) {
                    host.updateBlockState();
                }
            };

    private final IManagedGridNode mainNode;
    @Nullable
    private BlockPos partnerPos = null;
    @Nullable
    private IGridConnection activeConnection = null;

    public CheshirePhaseConnectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHESHIRE_PHASE_CONNECTOR.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.DENSE_CAPACITY)
                .setIdlePowerUsage(IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get())
                .setInWorldNode(true);
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Nullable
    public BlockPos getPartnerPos() {
        return partnerPos;
    }

    public boolean isPhaseLinked() {
        return activeConnection != null && partnerPos != null && isWithinRange(partnerPos);
    }

    private boolean isWithinRange(BlockPos other) {
        int maxRange = SakuraServerConfig.getCheshirePhaseMaxRange();
        return worldPosition.distSqr(other) <= (double) maxRange * maxRange;
    }

    public void linkWith(CheshirePhaseConnectorBlockEntity other) {
        unlinkBoth();
        other.unlinkBoth();
        this.partnerPos = other.worldPosition.immutable();
        other.partnerPos = this.worldPosition.immutable();
        setChanged();
        other.setChanged();
        syncConnection();
        updateBlockState();
        other.updateBlockState();
    }

    public void unlinkBoth() {
        destroyConnection();
        BlockPos old = this.partnerPos;
        this.partnerPos = null;
        setChanged();
        if (old != null && level != null && !level.isClientSide && level.isLoaded(old)) {
            if (level.getBlockEntity(old) instanceof CheshirePhaseConnectorBlockEntity other
                    && worldPosition.equals(other.partnerPos)) {
                other.destroyConnection();
                other.partnerPos = null;
                other.setChanged();
                other.updateBlockState();
            }
        }
        updateBlockState();
    }

    private void destroyConnection() {
        if (activeConnection != null) {
            IGridConnection conn = activeConnection;
            activeConnection = null;
            conn.destroy();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CheshirePhaseConnectorBlockEntity be) {
        if (level.isClientSide) return;
        if (level.getGameTime() % 20L == 0L) {
            be.syncConnection();
            be.updateBlockState();
        }
    }

    private void syncConnection() {
        if (level == null || level.isClientSide) return;
        if (partnerPos == null) {
            destroyConnection();
            return;
        }
        if (!isWithinRange(partnerPos)) {
            destroyConnection();
            return;
        }
        if (!level.isLoaded(partnerPos)) {
            return;
        }
        BlockEntity otherBe = level.getBlockEntity(partnerPos);
        if (!(otherBe instanceof CheshirePhaseConnectorBlockEntity other)
                || !worldPosition.equals(other.partnerPos)) {
            destroyConnection();
            partnerPos = null;
            setChanged();
            return;
        }
        // Only the lower-pos endpoint initiates the single shared IGridConnection
        if (activeConnection != null) {
            IGridNode myNode = mainNode.getNode();
            IGridNode otherNode = other.mainNode.getNode();
            if (myNode == null || otherNode == null
                    || (activeConnection.a() != myNode && activeConnection.b() != myNode)) {
                destroyConnection();
            } else {
                other.activeConnection = this.activeConnection;
                return;
            }
        }
        if (other.activeConnection != null) {
            this.activeConnection = other.activeConnection;
            return;
        }
        IGridNode myNode = mainNode.getNode();
        IGridNode otherNode = other.mainNode.getNode();
        if (myNode != null && otherNode != null) {
            try {
                IGridConnection conn = GridHelper.createConnection(myNode, otherNode);
                this.activeConnection = conn;
                other.activeConnection = conn;
            } catch (IllegalStateException ignored) {
                // Already directly connected
            }
        }
    }

    private void updateBlockState() {
        if (level == null || level.isClientSide) return;
        boolean online = mainNode.isActive() && mainNode.isPowered();
        boolean linked = isPhaseLinked();
        BlockState st = getBlockState();
        if (st.hasProperty(CheshirePhaseConnectorBlock.ONLINE)
                && (st.getValue(CheshirePhaseConnectorBlock.ONLINE) != online
                || st.getValue(CheshirePhaseConnectorBlock.LINKED) != linked)) {
            level.setBlock(worldPosition, st
                    .setValue(CheshirePhaseConnectorBlock.ONLINE, online)
                    .setValue(CheshirePhaseConnectorBlock.LINKED, linked), 3);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            syncConnection();
            updateBlockState();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        destroyConnection();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        destroyConnection();
        mainNode.destroy();
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.DENSE_SMART;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        if (partnerPos != null) {
            tag.putLong("PartnerPos", partnerPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        partnerPos = tag.contains("PartnerPos") ? BlockPos.of(tag.getLong("PartnerPos")) : null;
    }
}
