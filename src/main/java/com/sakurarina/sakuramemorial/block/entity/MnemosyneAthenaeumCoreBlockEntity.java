package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.pathing.IPathingService;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.util.AECableType;
import com.google.common.collect.ImmutableSet;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumCoreBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.menu.MnemosyneCoreMenu;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAggregateStorage;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitStorage;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockSpawnGuard;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneChannelSavedData;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * Master BlockEntity for the 5th endgame wonder: <b>Mnemosyne Athenaeum</b> (幻憶秘閣).
 * <ul>
 *   <li>Acts as a Super ME Controller (superseding vanilla AE2 controllers without conflict).</li>
 *   <li>Base standby power: {@code 1,000 AE/t} + sum of all installed functional units.</li>
 *   <li>Strictly honors {@link #minReservedAeEnergy} — never drains the main network dry.</li>
 *   <li>Mounts all 128 storage units via {@link MnemosyneAggregateStorage} ({@link IStorageProvider}).</li>
 *   <li>Manages shared frequency channel pools for up to 128 Channel Units (4,096 channels).</li>
 *   <li>Orchestrates 48 Cabin virtual quantum rings, Wireless Access Unit, IO Port, Request Units, and Quantum Crafters.</li>
 * </ul>
 */
public class MnemosyneAthenaeumCoreBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IStorageProvider, ICraftingRequester, MenuProvider {

    public static final double BASE_IDLE_POWER_AE_PER_TICK = 1_000.0;
    public static final int CHANNELS_PER_UNIT = 32;
    private static final int REQUEST_CHECK_INTERVAL = 40;
    private static final int VFX_ACTIVITY_HOLD_TICKS = 60;

    public enum VisualState {
        OFFLINE,
        STANDBY,
        ACTIVE
    }

    private static final Set<MnemosyneAthenaeumCoreBlockEntity> LOADED_CORES = ConcurrentHashMap.newKeySet();

    public static void onConfigReloaded() {
        for (MnemosyneAthenaeumCoreBlockEntity core : LOADED_CORES) {
            if (core != null && !core.isRemoved() && core.level instanceof ServerLevel sl) {
                core.markStructureDirty();
                core.ticksUntilValidation = 0;
                if (core.formed) {
                    core.recomputeChannelPoolsAndRepath(sl);
                }
            }
        }
    }

    private void recomputeChannelPoolsAndRepath(ServerLevel sl) {
        int chPerUnit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMnemosyneChannelsPerUnit();
        Map<Integer, Integer> newPool = new HashMap<>();
        for (BlockPos cp : channelPositions) {
            if (sl.isLoaded(cp) && sl.getBlockEntity(cp) instanceof MnemosyneAthenaeumUnitBlockEntity unit
                    && unit.getKind() == MnemosyneUnitKind.CHANNEL) {
                newPool.merge(unit.getChannelFreqId(), chPerUnit, Integer::sum);
            }
        }
        channelPoolCapacities.clear();
        channelPoolCapacities.putAll(newPool);
        triggerGridRepath();
        setChanged();
        syncClient();
    }

    private static final IGridNodeListener<MnemosyneAthenaeumCoreBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(MnemosyneAthenaeumCoreBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(MnemosyneAthenaeumCoreBlockEntity host, IGridNode node, State state) {
                }

                @Override
                public void onGridChanged(MnemosyneAthenaeumCoreBlockEntity host, IGridNode node) {
                    IStorageProvider.requestUpdate(host.mainNode);
                }

                @Override
                public void onInWorldConnectionChanged(MnemosyneAthenaeumCoreBlockEntity host, IGridNode node) {
                }
            };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final MnemosyneAggregateStorage aggregateStorage = new MnemosyneAggregateStorage();

    private boolean formed = false;
    private boolean validationDirty = true;
    private int ticksUntilValidation = 0;
    private int requestCooldown = 0;
    @Nullable
    private Component lastFailureReason = null;

    // Resolved positions
    @Nullable
    private BlockPos lecternPos = null;
    @Nullable
    private BlockPos wirelessPos = null;
    @Nullable
    private BlockPos ioPortPos = null;
    @Nullable
    private BlockPos anchorPos = null;
    private boolean hasAnchorUnit = false;
    @Nullable
    private BlockPos apothicPos = null;
    private boolean hasApothicUnit = false;
    private boolean legacyCoreTicketsCleared = false;
    private List<BlockPos> storagePositions = List.of();
    private List<BlockPos> requestPositions = List.of();
    private List<BlockPos> quantumPositions = List.of();
    private List<BlockPos> channelPositions = List.of();
    private List<BlockPos> cabinPositions = List.of();
    private Set<ChunkPos> coveredChunks = Set.of();

    // Runtime aggregated stats
    private final Map<Integer, Integer> channelPoolCapacities = new HashMap<>();
    private final Set<GlobalPos> boundNodePositions = ConcurrentHashMap.newKeySet();
    private double totalPowerUsageAePerTick = BASE_IDLE_POWER_AE_PER_TICK;
    private BigInteger minReservedAeEnergy = BigInteger.ZERO;
    private boolean showVfx = true;
    private boolean showCustomModel = true;
    private boolean vfxActive = false;
    private int vfxActivityHoldTicks = 0;
    private boolean storageDirty = false;
    private final Set<ICraftingLink> activeRequestLinks = new HashSet<>();
    private final Map<AEKey, Future<ICraftingPlan>> pendingPlans = new HashMap<>();
    private final Map<AEKey, MnemosyneAthenaeumUnitBlockEntity.RequestEntry> pendingPlanEntries = new HashMap<>();

    // Cached counts for client telemetry
    private int storageUnitCount = 0;
    private int channelUnitCount = 0;
    private int cabinActiveCount = 0;
    private int requestUnitCount = 0;
    private int quantumUnitCount = 0;

    public MnemosyneAthenaeumCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MNEMOSYNE_ATHENAEUM_CORE.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get())
                .setInWorldNode(true)
                .setFlags(GridFlags.DENSE_CAPACITY)
                .setTagName("core")
                .setIdlePowerUsage(BASE_IDLE_POWER_AE_PER_TICK)
                .addService(IStorageProvider.class, this)
                .addService(ICraftingRequester.class, this);
        this.actionSource = IActionSource.ofMachine(mainNode::getNode);
    }

    public Direction getFacing() {
        BlockState st = getBlockState();
        return st.hasProperty(MnemosyneAthenaeumCoreBlock.FACING)
                ? st.getValue(MnemosyneAthenaeumCoreBlock.FACING) : Direction.NORTH;
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public IActionSource getActionSource() {
        return actionSource;
    }

    public MnemosyneAggregateStorage getBigIntegerStorage() {
        return aggregateStorage;
    }

    public boolean isFormed() {
        if (level != null && level.isClientSide && getBlockState().hasProperty(MnemosyneAthenaeumCoreBlock.FORMED)) {
            return formed || getBlockState().getValue(MnemosyneAthenaeumCoreBlock.FORMED);
        }
        return formed;
    }

    public VisualState getVisualState() {
        if (!isFormed() || !isGridOnline()) {
            return VisualState.OFFLINE;
        }
        return vfxActive ? VisualState.ACTIVE : VisualState.STANDBY;
    }

    public void notifyVfxActivity() {
        this.vfxActivityHoldTicks = VFX_ACTIVITY_HOLD_TICKS;
    }

    public boolean isGridOnline() {
        return level != null && level.isClientSide
                ? getBlockState().getValue(MnemosyneAthenaeumCoreBlock.ONLINE)
                : mainNode.isOnline();
    }

    public boolean hasApothicUnit() {
        return hasApothicUnit;
    }

    public boolean hasAnchorUnit() {
        return hasAnchorUnit;
    }

    @Nullable
    public Component getLastFailureReason() {
        return lastFailureReason;
    }

    public BigInteger getMinReservedAeEnergy() {
        return minReservedAeEnergy;
    }

    public void setMinReservedAeEnergy(BigInteger value) {
        this.minReservedAeEnergy = value == null || value.signum() < 0 ? BigInteger.ZERO : value;
        setChanged();
        syncClient();
    }

    public boolean isShowVfx() {
        return showVfx;
    }

    public void setShowVfx(boolean showVfx) {
        this.showVfx = showVfx;
        setChanged();
        syncClient();
    }

    public boolean isShowCustomModel() {
        return showCustomModel;
    }

    public void setShowCustomModel(boolean showCustomModel) {
        this.showCustomModel = showCustomModel;
        setChanged();
        syncClient();
    }

    public double getTotalPowerUsageAePerTick() {
        return totalPowerUsageAePerTick;
    }

    public int getStorageUnitCount() {
        return storageUnitCount;
    }

    public int getChannelUnitCount() {
        return channelUnitCount;
    }

    public int getCabinActiveCount() {
        return cabinActiveCount;
    }

    public int getRequestUnitCount() {
        return requestUnitCount;
    }

    public int getQuantumUnitCount() {
        return quantumUnitCount;
    }

    public List<BlockPos> getRequestPositions() {
        return requestPositions;
    }

    public List<BlockPos> getQuantumPositions() {
        return quantumPositions;
    }

    public List<BlockPos> getChannelPositions() {
        return channelPositions;
    }

    public List<BlockPos> getCabinPositions() {
        return cabinPositions;
    }

    public Map<Integer, Integer> getChannelPoolCapacities() {
        return Collections.unmodifiableMap(channelPoolCapacities);
    }

    @Nullable
    public GlobalPos getCoreGlobalPos() {
        return level != null ? GlobalPos.of(level.dimension(), worldPosition.immutable()) : null;
    }

    public String getFrequencyName(int freqId) {
        if (level instanceof ServerLevel sl && sl.getServer() != null) {
            return MnemosyneChannelSavedData.get(sl.getServer()).getFrequencyName(sl, worldPosition, freqId);
        }
        return "";
    }

    public void setFrequencyName(int freqId, String name) {
        if (level instanceof ServerLevel sl && sl.getServer() != null) {
            MnemosyneChannelSavedData.get(sl.getServer()).setFrequencyName(sl, worldPosition, freqId, name);
        }
    }

    public int getChannelPoolCapacity(int freqId) {
        return channelPoolCapacities.getOrDefault(freqId, 0);
    }

    public int getTotalChannelCapacity() {
        int sum = 0;
        for (int v : channelPoolCapacities.values()) {
            sum += v;
        }
        return sum;
    }

    public void registerBoundNode(MnemosyneNodeBlockEntity node) {
        if (node.getLevel() != null) {
            boundNodePositions.add(GlobalPos.of(node.getLevel().dimension(), node.getBlockPos().immutable()));
        }
    }

    public int getFrequencyPoolUsedChannels(int freqId) {
        if (!(level instanceof ServerLevel sl) || sl.getServer() == null) {
            return 0;
        }
        GlobalPos myPos = getCoreGlobalPos();
        int used = 0;
        var server = sl.getServer();
        boundNodePositions.removeIf(gp -> {
            ServerLevel target = server.getLevel(gp.dimension());
            return target == null || !target.isLoaded(gp.pos())
                    || !(target.getBlockEntity(gp.pos()) instanceof MnemosyneNodeBlockEntity node)
                    || !myPos.equals(node.getLinkedCoreGlobalPos());
        });
        for (GlobalPos gp : boundNodePositions) {
            ServerLevel target = server.getLevel(gp.dimension());
            if (target != null && target.getBlockEntity(gp.pos()) instanceof MnemosyneNodeBlockEntity node
                    && myPos.equals(node.getLinkedCoreGlobalPos())
                    && node.getFrequencyId() == freqId) {
                used += node.getLocalUsedChannels();
            }
        }
        return used;
    }

    public void triggerGridRepath() {
        IGrid grid = mainNode.getGrid();
        if (grid != null) {
            IPathingService pathing = grid.getPathingService();
            pathing.repath();
        }
    }

    public void markStructureDirty() {
        this.validationDirty = true;
    }

    public void forceValidateNow() {
        if (level instanceof ServerLevel sl) {
            validateStructure(sl);
        }
    }

    // ==================== ME Energy Reserve Enforcement ====================

    public BigInteger getNetworkEnergyStored() {
        return GenesisTierHelper.getNetworkAeEnergyStored(mainNode.getGrid());
    }

    public BigInteger getAvailableSurplusEnergy() {
        IGrid grid = mainNode.getGrid();
        if (GenesisTierHelper.hasInfiniteAePower(grid)) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        return getNetworkEnergyStored().subtract(minReservedAeEnergy).max(BigInteger.ZERO);
    }

    public boolean consumeSurplusEnergy(double amount) {
        if (amount <= 0.0) {
            return true;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }
        if (GenesisTierHelper.hasInfiniteAePower(grid)) {
            return true;
        }
        BigInteger surplus = getAvailableSurplusEnergy();
        if (surplus.compareTo(BigInteger.valueOf((long) Math.ceil(amount))) < 0) {
            return false;
        }
        IEnergyService es = grid.getEnergyService();
        double sim = es.extractAEPower(amount, Actionable.SIMULATE, PowerMultiplier.CONFIG);
        if (sim + 1e-6 < amount) {
            return false;
        }
        es.extractAEPower(amount, Actionable.MODULATE, PowerMultiplier.CONFIG);
        return true;
    }

    // ==================== IStorageProvider ====================

    @Override
    public void mountInventories(IStorageMounts mounts) {
        if (formed) {
            mounts.mount(aggregateStorage, 0);
        }
    }

    // ==================== IInWorldGridNodeHost ====================

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Nullable
    @Override
    public IGridNode getActionableNode() {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.DENSE_SMART;
    }

    // ==================== ICraftingRequester ====================

    @Override
    public ImmutableSet<ICraftingLink> getRequestedJobs() {
        return ImmutableSet.copyOf(activeRequestLinks);
    }

    @Override
    public long insertCraftedItems(ICraftingLink link, AEKey what, long amount, Actionable mode) {
        long amt = Math.max(0L, amount);
        if (amt <= 0L) {
            return 0L;
        }
        IGrid grid = mainNode.getGrid();
        if (grid != null) {
            long put = grid.getStorageService().getInventory().insert(what, amt, mode, actionSource);
            if (put >= amt) {
                return put;
            }
            long rem = amt - put;
            long extra = GenesisTierHelper.clampToPositiveLong(
                    aggregateStorage.insertBig(what, BigInteger.valueOf(rem), mode, actionSource));
            return put + extra;
        }
        return GenesisTierHelper.clampToPositiveLong(
                aggregateStorage.insertBig(what, BigInteger.valueOf(amt), mode, actionSource)
        );
    }

    @Override
    public void jobStateChange(ICraftingLink link) {
        if (link.isDone() || link.isCanceled()) {
            activeRequestLinks.remove(link);
        }
    }

    // ==================== Lifecycle & Tick ====================

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            LOADED_CORES.add(this);
            mainNode.create(sl, worldPosition);
            validationDirty = true;
        }
    }

    public void onDestroyed() {
        LOADED_CORES.remove(this);
        if (level instanceof ServerLevel sl) {
            MnemosyneChannelSavedData.get(sl.getServer()).unregisterCore(sl, worldPosition);
            MultiblockSpawnGuard.unregister(sl, worldPosition);
            releaseAnchorChunks(sl, anchorPos);
            releaseLegacyCoreTickets(sl);
            coveredChunks = Set.of();
            disconnectSubUnits(sl);
        }
        mainNode.destroy();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED_CORES.remove(this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        LOADED_CORES.remove(this);
        if (level != null && !level.isClientSide) {
            MultiblockSpawnGuard.unregister(level, worldPosition);
        }
        mainNode.destroy();
    }

    private void releaseAnchorChunks(ServerLevel sl, @Nullable BlockPos pos) {
        if (pos != null && sl.isLoaded(pos)
                && sl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity anchorUnit) {
            anchorUnit.releaseAllForcedChunks();
        }
    }

    private void releaseLegacyCoreTickets(ServerLevel sl) {
        for (ChunkPos cp : coveredChunks) {
            MultiblockChunkLoadingService.getInstance().releaseChunk(sl, worldPosition, cp);
        }
    }

    private void disconnectSubUnits(ServerLevel sl) {
        if (wirelessPos != null && sl.isLoaded(wirelessPos)
                && sl.getBlockEntity(wirelessPos) instanceof MnemosyneWirelessAccessUnitBlockEntity wap) {
            wap.clearCoreLink();
        }
        for (BlockPos cp : cabinPositions) {
            if (sl.isLoaded(cp) && sl.getBlockEntity(cp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.syncQuantumLink(false, null);
            }
        }
        for (BlockPos rp : requestPositions) {
            if (sl.isLoaded(rp) && sl.getBlockEntity(rp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.destroyMeRequesterShadow();
            }
        }
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        if (validationDirty || ticksUntilValidation-- <= 0) {
            ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getMultiblockRevalidateIntervalTicks();
            validationDirty = false;
            validateStructure(sl);
        }

        if (!formed) {
            updateBlockState(sl, false, false);
            return;
        }

        // Keep Wireless Access Unit & Anchor Unit chunk loading synced
        if (wirelessPos != null && sl.isLoaded(wirelessPos)
                && sl.getBlockEntity(wirelessPos) instanceof MnemosyneWirelessAccessUnitBlockEntity wap) {
            wap.syncCoreLink(worldPosition, mainNode.getNode());
        }

        boolean online = mainNode.isOnline();
        updateBlockState(sl, true, online);

        if (anchorPos != null && hasAnchorUnit && sl.isLoaded(anchorPos)
                && sl.getBlockEntity(anchorPos) instanceof MnemosyneAthenaeumUnitBlockEntity anchorUnit) {
            anchorUnit.syncAnchorChunks(sl, true, online, coveredChunks);
        }

        // Enforce surplus energy check for dynamic unit power
        boolean hadActivity = storageDirty || !activeRequestLinks.isEmpty();
        IGrid grid = mainNode.getGrid();
        if (grid != null && online) {
            double extra = Math.max(0.0, totalPowerUsageAePerTick - BASE_IDLE_POWER_AE_PER_TICK);
            boolean surplusOk = extra <= 0.0 || getAvailableSurplusEnergy().compareTo(BigInteger.valueOf((long) Math.ceil(extra))) >= 0;
            mainNode.setIdlePowerUsage(surplusOk ? totalPowerUsageAePerTick : BASE_IDLE_POWER_AE_PER_TICK);

            if (surplusOk) {
                // IO Port tick
                if (ioPortPos != null && sl.isLoaded(ioPortPos)
                        && sl.getBlockEntity(ioPortPos) instanceof MnemosyneAthenaeumUnitBlockEntity io) {
                    io.tickIoPort(this, grid);
                    if (io.getIoLastEffectiveRate() > 0L) {
                        hadActivity = true;
                    }
                }
                // Quantum Crafter units tick
                for (BlockPos qp : quantumPositions) {
                    if (sl.isLoaded(qp) && sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity qUnit) {
                        qUnit.tickQuantumCrafter(this, grid);
                    }
                }
                // Request units tick
                if (requestCooldown-- <= 0) {
                    requestCooldown = REQUEST_CHECK_INTERVAL;
                    tickRequestUnits(sl, grid);
                }
            }
        }

        if (hadActivity) {
            vfxActivityHoldTicks = VFX_ACTIVITY_HOLD_TICKS;
        } else if (vfxActivityHoldTicks > 0) {
            vfxActivityHoldTicks--;
        }
        boolean nextVfxActive = online && vfxActivityHoldTicks > 0;
        if (nextVfxActive != vfxActive) {
            vfxActive = nextVfxActive;
            syncClient();
        }

        if (storageDirty) {
            storageDirty = false;
            IStorageProvider.requestUpdate(mainNode);
        }
    }

    private void tickRequestUnits(ServerLevel sl, IGrid grid) {
        // Sync bidirectional ME Requester shadows (exposing our 16-slot Request Units to external ME Requester Terminals!)
        IGridNode coreNode = mainNode.getNode();
        for (BlockPos rp : requestPositions) {
            if (sl.isLoaded(rp) && sl.getBlockEntity(rp) instanceof MnemosyneAthenaeumUnitBlockEntity rUnit
                    && rUnit.getKind() == MnemosyneUnitKind.REQUEST) {
                rUnit.syncMeRequesterShadow(sl, coreNode, true);
            }
        }

        // Poll completed planning futures (for fallback execution when merequester is absent or shadow inactive)
        pendingPlans.entrySet().removeIf(entry -> {
            Future<ICraftingPlan> fut = entry.getValue();
            if (!fut.isDone()) {
                return false;
            }
            var reqEntry = pendingPlanEntries.remove(entry.getKey());
            try {
                ICraftingPlan plan = fut.get();
                if (plan == null || plan.simulation() || !plan.missingItems().isEmpty()) {
                    if (reqEntry != null) {
                        reqEntry.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.MISSING;
                    }
                    return true;
                }
                var res = grid.getCraftingService().submitJob(plan, this, null, false, actionSource);
                if (res.successful() && res.link() != null) {
                    activeRequestLinks.add(res.link());
                    if (reqEntry != null) {
                        reqEntry.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.CRAFTING;
                    }
                } else if (reqEntry != null) {
                    reqEntry.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;
                }
            } catch (Exception ignored) {
                if (reqEntry != null) {
                    reqEntry.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;
                }
            }
            return true;
        });

        ICraftingService cs = grid.getCraftingService();
        var meInv = grid.getStorageService().getInventory().getAvailableStacks();
        for (BlockPos rp : requestPositions) {
            if (!sl.isLoaded(rp) || !(sl.getBlockEntity(rp) instanceof MnemosyneAthenaeumUnitBlockEntity rUnit)) {
                continue;
            }
            if (rUnit.getKind() != MnemosyneUnitKind.REQUEST) {
                continue;
            }
            // When merequester shadow node is active on the grid, ME Requester executes & updates live statuses natively
            if (rUnit.isMeRequesterShadowActive()) {
                continue;
            }
            for (var req : rUnit.getRequestEntries()) {
                if (!req.enabled || req.target == null || req.threshold <= 0L) {
                    req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;
                    continue;
                }
                if (pendingPlans.containsKey(req.target)) {
                    req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.PLAN;
                    continue;
                }
                long current = meInv.get(req.target);
                long crafting = cs.getRequestedAmount(req.target);
                if (crafting > 0L) {
                    req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.CRAFTING;
                    continue;
                }
                if (current + crafting < req.threshold) {
                    if (cs.isCraftable(req.target)) {
                        long qty = Math.max(req.batchSize, req.threshold - (current + crafting));
                        Future<ICraftingPlan> future = cs.beginCraftingCalculation(
                                sl, () -> actionSource, req.target, qty, appeng.api.networking.crafting.CalculationStrategy.REPORT_MISSING_ITEMS
                        );
                        pendingPlans.put(req.target, future);
                        pendingPlanEntries.put(req.target, req);
                        req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.PLAN;
                    } else {
                        req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.MISSING;
                    }
                } else {
                    req.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;
                }
            }
        }
    }

    private void validateStructure(ServerLevel sl) {
        var res = MnemosyneAthenaeumBlueprint.validate(sl, worldPosition, getFacing());
        if (res.status() == MultiblockBlueprint.Status.UNLOADED) {
            ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getMultiblockUnloadedRetryIntervalTicks();
            return;
        }
        if (res.status() != MultiblockBlueprint.Status.VALID) {
            if (formed) {
                formed = false;
                MultiblockSpawnGuard.unregister(sl, worldPosition);
                MnemosyneChannelSavedData.get(sl.getServer()).unregisterCore(sl, worldPosition);
                releaseAnchorChunks(sl, anchorPos);
                anchorPos = null;
                hasAnchorUnit = false;
                coveredChunks = Set.of();
                disconnectSubUnits(sl);
                aggregateStorage.updateStorages(List.of());
                channelPoolCapacities.clear();
                IStorageProvider.requestUpdate(mainNode);
                triggerGridRepath();
            }
            lastFailureReason = res.failureReason();
            syncClient();
            return;
        }

        boolean wasFormed = formed;
        BlockPos prevAnchorPos = this.anchorPos;
        formed = true;
        lastFailureReason = null;
        lecternPos = res.lecternPos();
        wirelessPos = res.wirelessPos();
        ioPortPos = res.ioPortPos();
        anchorPos = res.anchorPos();
        hasAnchorUnit = res.hasAnchorUnit();
        apothicPos = res.apothicPos();
        hasApothicUnit = res.hasApothicUnit();
        storagePositions = res.storagePositions();
        requestPositions = res.requestPositions();
        quantumPositions = res.quantumCrafterPositions();
        channelPositions = res.channelPositions();
        cabinPositions = res.cabinPositions();

        if (prevAnchorPos != null && !prevAnchorPos.equals(this.anchorPos)) {
            releaseAnchorChunks(sl, prevAnchorPos);
        }

        // Register spawn guard & compute covered chunks (forced ONLY when Anchor Unit is installed!)
        MultiblockSpawnGuard.register(sl, worldPosition, getFacing(), MnemosyneAthenaeumBlueprint.get());
        MnemosyneChannelSavedData.get(sl.getServer()).registerCore(sl, worldPosition);
        Set<ChunkPos> needed = MultiblockChunkLoadingService.computeCoveredChunks(
                MnemosyneAthenaeumBlueprint.get(), worldPosition, getFacing());
        if (!legacyCoreTicketsCleared) {
            legacyCoreTicketsCleared = true;
            for (ChunkPos cp : needed) {
                MultiblockChunkLoadingService.getInstance().releaseChunk(sl, worldPosition, cp);
            }
        }
        coveredChunks = needed;

        // Bind ownerCorePos on all functional units and collect aggregate stats
        double powerSum = BASE_IDLE_POWER_AE_PER_TICK + MnemosyneUnitKind.WIRELESS.getIdlePowerAePerTick();
        if (hasAnchorUnit && anchorPos != null) {
            powerSum += MultiblockChunkLoadingService.computeAnchorPowerUsage(coveredChunks.size());
        }
        List<MnemosyneUnitStorage> storageList = new ArrayList<>();
        MnemosyneStorageSavedData storageData = MnemosyneStorageSavedData.get(sl.getServer());
        MnemosyneUnitStorage.OverflowOutputSink sink = (out, amt, mode, src) -> {
            IGrid g = mainNode.getGrid();
            if (g != null && out != null && amt > 0L) {
                g.getStorageService().getInventory().insert(out, amt, mode, src);
            }
        };

        int sCount = 0;
        for (BlockPos sp : storagePositions) {
            if (sl.getBlockEntity(sp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.setOwnerCorePos(worldPosition);
                if (unit.getKind().isStorageUnit()) {
                    sCount++;
                    powerSum += unit.getKind().getIdlePowerAePerTick();
                    storageList.add(new MnemosyneUnitStorage(
                            unit.getKind(), unit.getOrCreateStorageId(), storageData, sl, sink,
                            () -> storageDirty = true, unit.getCustomInfiniteSpec()
                    ));
                }
            }
        }
        aggregateStorage.updateStorages(storageList);

        int cCount = 0;
        int chPerUnit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMnemosyneChannelsPerUnit();
        Map<Integer, Integer> newPool = new HashMap<>();
        MnemosyneChannelSavedData channelData = MnemosyneChannelSavedData.get(sl.getServer());
        for (BlockPos cp : channelPositions) {
            if (sl.getBlockEntity(cp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.setOwnerCorePos(worldPosition);
                if (unit.getKind() == MnemosyneUnitKind.CHANNEL) {
                    cCount++;
                    powerSum += unit.getKind().getIdlePowerAePerTick();
                    int freq = unit.getChannelFreqId();
                    newPool.merge(freq, chPerUnit, Integer::sum);
                    String unitName = unit.getChannelName();
                    if (!unitName.isEmpty() && channelData.getFrequencyName(sl, worldPosition, freq).isEmpty()) {
                        channelData.setFrequencyName(sl, worldPosition, freq, unitName);
                    }
                }
            }
        }
        boolean poolChanged = !channelPoolCapacities.equals(newPool);
        channelPoolCapacities.clear();
        channelPoolCapacities.putAll(newPool);

        int cbActive = 0;
        for (BlockPos cp : cabinPositions) {
            if (sl.getBlockEntity(cp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.setOwnerCorePos(worldPosition);
                if (unit.getKind() == MnemosyneUnitKind.CABIN) {
                    unit.syncQuantumLink(true, mainNode.getNode());
                    if (unit.isCabinActive()) {
                        cbActive++;
                        powerSum += unit.getDynamicPowerAePerTick();
                    }
                }
            }
        }

        int rCount = 0;
        for (BlockPos rp : requestPositions) {
            if (sl.getBlockEntity(rp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.setOwnerCorePos(worldPosition);
                if (unit.getKind() == MnemosyneUnitKind.REQUEST) {
                    rCount++;
                    powerSum += unit.getKind().getIdlePowerAePerTick();
                }
            }
        }

        int qCount = 0;
        for (BlockPos qp : quantumPositions) {
            if (sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.setOwnerCorePos(worldPosition);
                if (unit.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                    qCount++;
                    powerSum += unit.getKind().getIdlePowerAePerTick();
                }
            }
        }

        if (lecternPos != null && sl.getBlockEntity(lecternPos) instanceof MnemosyneAthenaeumUnitBlockEntity lec) {
            lec.setOwnerCorePos(worldPosition);
        }
        if (ioPortPos != null && sl.getBlockEntity(ioPortPos) instanceof MnemosyneAthenaeumUnitBlockEntity io) {
            io.setOwnerCorePos(worldPosition);
        }
        if (anchorPos != null && sl.getBlockEntity(anchorPos) instanceof MnemosyneAthenaeumUnitBlockEntity anc) {
            anc.setOwnerCorePos(worldPosition);
        }

        this.storageUnitCount = sCount;
        this.channelUnitCount = cCount;
        this.cabinActiveCount = cbActive;
        this.requestUnitCount = rCount;
        this.quantumUnitCount = qCount;
        this.totalPowerUsageAePerTick = powerSum;

        IStorageProvider.requestUpdate(mainNode);
        if (!wasFormed || poolChanged) {
            triggerGridRepath();
        }
        setChanged();
        syncClient();
    }

    private void updateBlockState(ServerLevel sl, boolean isFormed, boolean isOnline) {
        BlockState cur = getBlockState();
        if (cur.hasProperty(MnemosyneAthenaeumCoreBlock.FORMED)
                && (cur.getValue(MnemosyneAthenaeumCoreBlock.FORMED) != isFormed
                || cur.getValue(MnemosyneAthenaeumCoreBlock.ONLINE) != isOnline)) {
            sl.setBlock(worldPosition, cur
                    .setValue(MnemosyneAthenaeumCoreBlock.FORMED, isFormed)
                    .setValue(MnemosyneAthenaeumCoreBlock.ONLINE, isOnline), Block.UPDATE_CLIENTS);
        }
    }

    private void syncClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("MinReservedAe", minReservedAeEnergy.toString());
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        mainNode.saveToNBT(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("MinReservedAe")) {
            try {
                minReservedAeEnergy = new BigInteger(tag.getString("MinReservedAe")).max(BigInteger.ZERO);
            } catch (NumberFormatException ignored) {
                minReservedAeEnergy = BigInteger.ZERO;
            }
        }
        if (tag.contains("ShowVfx")) {
            showVfx = tag.getBoolean("ShowVfx");
        }
        showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        if (level != null && level.isClientSide) {
            readClientSyncData(tag);
        }
        mainNode.loadFromNBT(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putBoolean("VfxActive", vfxActive);
        tag.putBoolean("HasApothic", hasApothicUnit);
        tag.putBoolean("HasAnchor", hasAnchorUnit);
        tag.putString("MinReservedAe", minReservedAeEnergy.toString());
        tag.putDouble("PowerAe", totalPowerUsageAePerTick);
        tag.putInt("StorCnt", storageUnitCount);
        tag.putInt("ChanCnt", channelUnitCount);
        tag.putInt("CabinCnt", cabinActiveCount);
        tag.putInt("ReqCnt", requestUnitCount);
        tag.putInt("QntCnt", quantumUnitCount);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);
        readClientSyncData(tag);
    }

    private void readClientSyncData(CompoundTag tag) {
        if (tag.contains("Formed")) {
            this.formed = tag.getBoolean("Formed");
        }
        if (tag.contains("ShowVfx")) {
            this.showVfx = tag.getBoolean("ShowVfx");
        }
        this.showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        if (tag.contains("VfxActive")) {
            this.vfxActive = tag.getBoolean("VfxActive");
        }
        if (tag.contains("HasApothic")) {
            this.hasApothicUnit = tag.getBoolean("HasApothic");
        }
        if (tag.contains("HasAnchor")) {
            this.hasAnchorUnit = tag.getBoolean("HasAnchor");
        }
        if (tag.contains("PowerAe")) {
            this.totalPowerUsageAePerTick = tag.getDouble("PowerAe");
        }
        if (tag.contains("StorCnt")) {
            this.storageUnitCount = tag.getInt("StorCnt");
        }
        if (tag.contains("ChanCnt")) {
            this.channelUnitCount = tag.getInt("ChanCnt");
        }
        if (tag.contains("CabinCnt")) {
            this.cabinActiveCount = tag.getInt("CabinCnt");
        }
        if (tag.contains("ReqCnt")) {
            this.requestUnitCount = tag.getInt("ReqCnt");
        }
        if (tag.contains("QntCnt")) {
            this.quantumUnitCount = tag.getInt("QntCnt");
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.mnemosyne.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inv, Player player) {
        return new MnemosyneCoreMenu(containerId, inv, this);
    }
}
