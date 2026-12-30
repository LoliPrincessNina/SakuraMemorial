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
import com.sakurarina.sakuramemorial.menu.MnemosyneNodeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Standalone external wireless channel node for the <b>Mnemosyne Athenaeum</b>.
 * <ul>
 *   <li>Must be linked inside a {@link MnemosyneWirelessAccessUnitBlockEntity} before placing to bind to that Athenaeum's network.</li>
 *   <li>Defaults to frequency ID {@code 0}.</li>
 *   <li>Exposes a <b>single unified {@link IGridNode}</b> across all 6 sides with NO per-face
 *       32-channel or 192-channel cap — its max capacity equals the bound Athenaeum's frequency pool
 *       ({@code channelUnits × 32}) via {@code GridNodeMixin}.</li>
 *   <li>All nodes on the same Athenaeum and frequency share that Athenaeum's frequency pool independently of other Athenaeums.</li>
 * </ul>
 */
public class MnemosyneNodeBlockEntity extends BlockEntity implements IInWorldGridNodeHost, MenuProvider {

    public record CoreFreqKey(GlobalPos corePos, int freqId) {
    }

    private static final IGridNodeListener<MnemosyneNodeBlockEntity> LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(MnemosyneNodeBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(MnemosyneNodeBlockEntity host, IGridNode node, State state) {
                }

                @Override
                public void onGridChanged(MnemosyneNodeBlockEntity host, IGridNode node) {
                }

                @Override
                public void onInWorldConnectionChanged(MnemosyneNodeBlockEntity host, IGridNode node) {
                }
            };

    private final IManagedGridNode hubNode;
    @Nullable
    private IGridConnection coreConnection = null;
    @Nullable
    private GlobalPos linkedWirelessPos = null;
    @Nullable
    private GlobalPos linkedCoreGlobalPos = null;

    private int frequencyId = 0;
    private String customLabel = "";
    private int syncCooldown = 0;
    private int livePoolCap = 0;

    // Client-synced telemetry
    private boolean clientOnline = false;
    private int clientPoolCap = 0;
    private int clientPoolUsed = 0;
    private String clientFreqName = "";

    public MnemosyneNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MNEMOSYNE_NODE.get(), pos, state);
        this.hubNode = GridHelper.createManagedNode(this, LISTENER)
                .setVisualRepresentation(ModBlocks.MNEMOSYNE_NODE.get())
                .setInWorldNode(true)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setFlags(GridFlags.DENSE_CAPACITY)
                .setTagName("hub")
                .setIdlePowerUsage(4.0);
    }

    @Nullable
    public GlobalPos getLinkedWirelessPos() {
        return linkedWirelessPos;
    }

    public boolean hasLinkedWirelessPos() {
        return linkedWirelessPos != null;
    }

    public void setLinkedWirelessPos(@Nullable GlobalPos pos) {
        GlobalPos normalized = pos != null ? GlobalPos.of(pos.dimension(), pos.pos().immutable()) : null;
        if (!java.util.Objects.equals(this.linkedWirelessPos, normalized)) {
            this.linkedWirelessPos = normalized;
            this.livePoolCap = 0;
            disconnectCore();
            syncCooldown = 0;
            setChanged();
            syncClient();
        }
    }

    @Nullable
    public GlobalPos getLinkedCoreGlobalPos() {
        return linkedCoreGlobalPos;
    }

    @Nullable
    public CoreFreqKey getActiveCoreFreqKey() {
        if (coreConnection != null && linkedCoreGlobalPos != null) {
            return new CoreFreqKey(linkedCoreGlobalPos, frequencyId);
        }
        return null;
    }

    public int getFrequencyId() {
        return frequencyId;
    }

    public void setFrequencyId(int freq) {
        int clamped = Math.max(0, freq);
        if (this.frequencyId != clamped) {
            this.frequencyId = clamped;
            this.livePoolCap = 0;
            disconnectCore();
            syncCooldown = 0;
            setChanged();
            syncClient();
        }
    }

    public String getCustomLabel() {
        return customLabel;
    }

    public void setCustomLabel(String label) {
        this.customLabel = label == null ? "" : label.trim();
        setChanged();
        syncClient();
    }

    public boolean isOnlineToCore() {
        return level != null && level.isClientSide ? clientOnline : (coreConnection != null && linkedCoreGlobalPos != null);
    }

    /**
     * Effective channel capacity exposed by this node: equals the full shared pool capacity
     * ({@code channelUnits × 32}) of {@link #frequencyId} on its bound Athenaeum — zero per-face 32 or 192 cap.
     */
    public int getEffectiveMaxChannels() {
        if (level != null && level.isClientSide) {
            return clientPoolCap;
        }
        if (livePoolCap > 0) {
            return livePoolCap;
        }
        if (level instanceof ServerLevel sl && sl.getServer() != null && linkedCoreGlobalPos != null) {
            ServerLevel targetLevel = sl.getServer().getLevel(linkedCoreGlobalPos.dimension());
            if (targetLevel != null && targetLevel.isLoaded(linkedCoreGlobalPos.pos())
                    && targetLevel.getBlockEntity(linkedCoreGlobalPos.pos()) instanceof MnemosyneAthenaeumCoreBlockEntity core
                    && core.isFormed()) {
                return core.getChannelPoolCapacity(frequencyId);
            }
        }
        return 0;
    }

    public int getClientPoolCap() {
        return clientPoolCap;
    }

    public int getClientPoolUsed() {
        return clientPoolUsed;
    }

    public String getClientFreqName() {
        return clientFreqName;
    }

    public int getLocalUsedChannels() {
        IGridNode node = hubNode.getNode();
        return node != null ? node.getUsedChannels() : 0;
    }

    public IManagedGridNode getHubNode() {
        return hubNode;
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return hubNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.DENSE_SMART;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            hubNode.create(level, worldPosition);
        }
    }

    @Nullable
    private MnemosyneAthenaeumCoreBlockEntity resolveLinkedCore(MinecraftServer server) {
        if (linkedWirelessPos == null) {
            return null;
        }
        ServerLevel targetLevel = server.getLevel(linkedWirelessPos.dimension());
        if (targetLevel == null || !targetLevel.isLoaded(linkedWirelessPos.pos())) {
            return null;
        }
        if (!(targetLevel.getBlockEntity(linkedWirelessPos.pos()) instanceof MnemosyneWirelessAccessUnitBlockEntity wap)) {
            return null;
        }
        BlockPos corePos = wap.getLinkedCorePos();
        if (corePos == null || !targetLevel.isLoaded(corePos)) {
            return null;
        }
        if (targetLevel.getBlockEntity(corePos) instanceof MnemosyneAthenaeumCoreBlockEntity core && core.isFormed()) {
            return core;
        }
        return null;
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel sl) || sl.getServer() == null) {
            return;
        }
        if (syncCooldown-- > 0) {
            return;
        }
        syncCooldown = 20;

        MnemosyneAthenaeumCoreBlockEntity core = resolveLinkedCore(sl.getServer());
        int poolCap = core != null ? core.getChannelPoolCapacity(frequencyId) : 0;
        String freqName = core != null ? core.getFrequencyName(frequencyId) : "";
        int prevPoolCap = this.livePoolCap;
        this.livePoolCap = poolCap;

        if (core != null && core.isFormed() && poolCap > 0) {
            GlobalPos coreGlobalPos = core.getCoreGlobalPos();
            IGridNode coreNode = core.getMainNode().getNode();
            IGridNode hub = hubNode.getNode();
            if (coreGlobalPos != null && coreNode != null && hub != null && coreNode != hub) {
                boolean alive = coreConnection != null
                        && coreGlobalPos.equals(linkedCoreGlobalPos)
                        && hub.getConnections().contains(coreConnection)
                        && coreNode.getConnections().contains(coreConnection);
                if (!alive) {
                    disconnectCore();
                    try {
                        coreConnection = GridHelper.createConnection(hub, coreNode);
                        linkedCoreGlobalPos = coreGlobalPos;
                        core.registerBoundNode(this);
                        core.triggerGridRepath();
                    } catch (IllegalStateException ignored) {
                    }
                } else {
                    core.registerBoundNode(this);
                    if (prevPoolCap != poolCap) {
                        core.triggerGridRepath();
                    }
                }
            }
            clientOnline = coreConnection != null && linkedCoreGlobalPos != null;
            clientPoolCap = poolCap;
            clientPoolUsed = core.getFrequencyPoolUsedChannels(frequencyId);
        } else {
            disconnectCore();
            clientOnline = false;
            clientPoolCap = 0;
            clientPoolUsed = 0;
        }
        clientFreqName = freqName;
        syncClient();
    }

    private void disconnectCore() {
        if (coreConnection != null) {
            try {
                coreConnection.destroy();
            } catch (IllegalStateException ignored) {
            }
            coreConnection = null;
        }
        linkedCoreGlobalPos = null;
    }

    public void onDestroyed() {
        disconnectCore();
        hubNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        disconnectCore();
        hubNode.destroy();
    }

    private void syncClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static void saveGlobalPos(CompoundTag tag, String prefix, @Nullable GlobalPos gp) {
        if (gp != null) {
            tag.putString(prefix + "Dim", gp.dimension().location().toString());
            tag.putInt(prefix + "X", gp.pos().getX());
            tag.putInt(prefix + "Y", gp.pos().getY());
            tag.putInt(prefix + "Z", gp.pos().getZ());
        }
    }

    @Nullable
    private static GlobalPos loadGlobalPos(CompoundTag tag, String prefix) {
        if (!tag.contains(prefix + "Dim")) {
            return null;
        }
        ResourceLocation dim = ResourceLocation.tryParse(tag.getString(prefix + "Dim"));
        if (dim == null) {
            return null;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, dim);
        return GlobalPos.of(key, new BlockPos(tag.getInt(prefix + "X"), tag.getInt(prefix + "Y"), tag.getInt(prefix + "Z")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FrequencyId", frequencyId);
        tag.putString("CustomLabel", customLabel);
        tag.putBoolean("Online", clientOnline);
        tag.putInt("PoolCap", clientPoolCap);
        tag.putInt("PoolUsed", clientPoolUsed);
        tag.putString("FreqName", clientFreqName);
        saveGlobalPos(tag, "Wireless", linkedWirelessPos);
        hubNode.saveToNBT(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        frequencyId = Math.max(0, tag.getInt("FrequencyId"));
        customLabel = tag.getString("CustomLabel");
        clientOnline = tag.getBoolean("Online");
        clientPoolCap = tag.getInt("PoolCap");
        livePoolCap = clientPoolCap;
        clientPoolUsed = tag.getInt("PoolUsed");
        clientFreqName = tag.getString("FreqName");
        linkedWirelessPos = loadGlobalPos(tag, "Wireless");
        hubNode.loadFromNBT(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("FrequencyId", frequencyId);
        tag.putString("CustomLabel", customLabel);
        tag.putBoolean("Online", clientOnline);
        tag.putInt("PoolCap", clientPoolCap);
        tag.putInt("PoolUsed", clientPoolUsed);
        tag.putString("FreqName", clientFreqName);
        saveGlobalPos(tag, "Wireless", linkedWirelessPos);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.sakuramemorial.mnemosyne_node");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inv, Player player) {
        return new MnemosyneNodeMenu(containerId, inv, this);
    }
}
