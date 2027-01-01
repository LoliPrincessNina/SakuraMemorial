package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.util.AECableType;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.TwinStarQuantumBridgeBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AE2 cross-dimension bridge block entity for the <b>Twin-Star Quantum Bridge</b>.
 * Links two loaded bridge endpoints sharing the same {@code pairId} ONLY when they reside in
 * <b>different dimensions</b>.
 */
public class TwinStarQuantumBridgeBlockEntity extends BlockEntity implements IInWorldGridNodeHost {

    private static final Map<String, Set<TwinStarQuantumBridgeBlockEntity>> ACTIVE_BY_PAIR = new ConcurrentHashMap<>();

    public static void clearAllActive() {
        ACTIVE_BY_PAIR.clear();
    }

    private static final IGridNodeListener<TwinStarQuantumBridgeBlockEntity> LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(TwinStarQuantumBridgeBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(TwinStarQuantumBridgeBlockEntity host, IGridNode node, State state) {
                }

                @Override
                public void onGridChanged(TwinStarQuantumBridgeBlockEntity host, IGridNode node) {
                }

                @Override
                public void onInWorldConnectionChanged(TwinStarQuantumBridgeBlockEntity host, IGridNode node) {
                }
            };

    private final IManagedGridNode mainNode;
    private String pairId = "DEFAULT";
    @Nullable
    private IGridConnection quantumConnection = null;
    private boolean sameDimensionConflict = false;
    private int tickCounter = 0;

    public TwinStarQuantumBridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TWIN_STAR_QUANTUM_BRIDGE.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, LISTENER)
                .setVisualRepresentation(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get())
                .setInWorldNode(true)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setFlags(GridFlags.DENSE_CAPACITY)
                .setTagName("twinstar")
                .setIdlePowerUsage(8.0);
    }

    public String getPairId() {
        return this.pairId;
    }

    public void setPairId(String id) {
        String clean = (id == null || id.isBlank()) ? "DEFAULT" : id.trim();
        if (!clean.equals(this.pairId)) {
            unregisterActive();
            disconnectBridge();
            this.pairId = clean;
            registerActive();
            setChanged();
        }
    }

    private void registerActive() {
        if (this.level != null && !this.level.isClientSide) {
            ACTIVE_BY_PAIR.computeIfAbsent(this.pairId, k -> ConcurrentHashMap.newKeySet()).add(this);
        }
    }

    private void unregisterActive() {
        Set<TwinStarQuantumBridgeBlockEntity> set = ACTIVE_BY_PAIR.get(this.pairId);
        if (set != null) {
            set.remove(this);
            if (set.isEmpty()) {
                ACTIVE_BY_PAIR.remove(this.pairId);
            }
        }
    }

    private void disconnectBridge() {
        if (this.quantumConnection != null) {
            try {
                this.quantumConnection.destroy();
            } catch (Exception ignored) {
            }
            this.quantumConnection = null;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide) {
            this.mainNode.create(this.level, this.worldPosition);
            registerActive();
        }
    }

    @Override
    public void setRemoved() {
        unregisterActive();
        disconnectBridge();
        this.mainNode.destroy();
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        unregisterActive();
        disconnectBridge();
        this.mainNode.destroy();
        super.onChunkUnloaded();
    }

    public void serverTick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        tickCounter++;
        if (tickCounter % 20 != 0) {
            return;
        }
        registerActive();
        IGridNode myNode = this.mainNode.getNode();
        if (myNode == null) {
            return;
        }

        Set<TwinStarQuantumBridgeBlockEntity> peers = ACTIVE_BY_PAIR.get(this.pairId);
        if (peers == null || peers.size() < 2) {
            sameDimensionConflict = false;
            disconnectBridge();
            return;
        }

        TwinStarQuantumBridgeBlockEntity partner = null;
        boolean foundSameDim = false;
        for (TwinStarQuantumBridgeBlockEntity candidate : peers) {
            if (candidate == this || candidate.isRemoved() || candidate.getLevel() == null) {
                continue;
            }
            if (candidate.getLevel().dimension().equals(this.level.dimension())) {
                foundSameDim = true;
            } else {
                partner = candidate;
                break;
            }
        }

        if (partner == null) {
            sameDimensionConflict = foundSameDim;
            disconnectBridge();
            return;
        }

        sameDimensionConflict = false;
        IGridNode otherNode = partner.mainNode.getNode();
        if (otherNode == null) {
            disconnectBridge();
            return;
        }

        // Only connect from the deterministically smaller dimension string to avoid duplicate connections
        if (this.quantumConnection == null && partner.quantumConnection == null) {
            if (this.level.dimension().location().toString().compareTo(partner.getLevel().dimension().location().toString()) < 0) {
                try {
                    this.quantumConnection = GridHelper.createConnection(myNode, otherNode);
                } catch (IllegalStateException ignored) {
                    // Already connected
                }
            }
        }
    }

    public Component getStatusComponent() {
        boolean linked = this.quantumConnection != null || hasActivePartnerConnection();
        if (linked) {
            return Component.translatable("message.sakuramemorial.twin_star_quantum_bridge.linked", this.pairId)
                    .withStyle(ChatFormatting.GREEN);
        }
        if (this.sameDimensionConflict) {
            return Component.translatable("message.sakuramemorial.twin_star_quantum_bridge.same_dim", this.pairId)
                    .withStyle(ChatFormatting.RED);
        }
        return Component.translatable("message.sakuramemorial.twin_star_quantum_bridge.waiting", this.pairId)
                .withStyle(ChatFormatting.YELLOW);
    }

    private boolean hasActivePartnerConnection() {
        Set<TwinStarQuantumBridgeBlockEntity> peers = ACTIVE_BY_PAIR.get(this.pairId);
        if (peers == null) return false;
        for (TwinStarQuantumBridgeBlockEntity p : peers) {
            if (p != this && p.quantumConnection != null) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return this.mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.DENSE_SMART;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString(TwinStarQuantumBridgeBlock.NBT_PAIR_ID, this.pairId);
        this.mainNode.saveToNBT(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TwinStarQuantumBridgeBlock.NBT_PAIR_ID)) {
            this.pairId = tag.getString(TwinStarQuantumBridgeBlock.NBT_PAIR_ID);
        }
        this.mainNode.loadFromNBT(tag);
    }
}
