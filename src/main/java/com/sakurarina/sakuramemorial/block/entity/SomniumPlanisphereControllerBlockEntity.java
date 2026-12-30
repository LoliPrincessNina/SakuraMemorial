package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.multiblock.MultiblockSpawnGuard;
import appeng.api.config.CpuSelectionMode;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.events.GridCraftingCpuChange;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.GenericStack;
import appeng.crafting.execution.CraftingSubmitResult;
import appeng.me.service.CraftingService;
import com.sakurarina.sakuramemorial.ae2.crafting.SomniumMainCraftingCpu;
import com.sakurarina.sakuramemorial.ae2.crafting.SomniumSubCraftingCpu;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.network.SyncSomniumPlanisphereGuiPayload;
import java.math.BigInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Master controller BlockEntity for the endgame <b>Somnium Planisphere</b>
 * (織夢星盤) dynamic-splitting Crafting CPU multiblock.
 * <ul>
 * <li>Occupies 1 AE channel via the concealed horizontal 3×3 Quantum Ring
 * behind it.</li>
 * <li>Exposes 1 primary AE2 Crafting CPU that dynamically splits sub-CPUs per
 * crafting order.</li>
 * <li>T1–T5 Storage: immediately deducts {@code X} bytes when a sub-CPU splits
 * and refunds {@code X} bytes on disposal.</li>
 * <li>T6 Fathomless Storage: infinite {@code Long.MAX_VALUE} pool that is never
 * deducted.</li>
 * <li>Pure AE power (no coolant): <b>100 AE/t</b> idle (0 sub-CPUs), <b>6,400 ×
 * N AE/t</b> running (N &gt; 0 sub-CPUs, idle 100 AE/t NOT added).</li>
 * </ul>
 */
public class SomniumPlanisphereControllerBlockEntity extends BlockEntity
        implements MenuProvider {

    public static final int BASE_MAX_THREADS = 4;
    public static final double IDLE_POWER_AE_PER_TICK = 100.0;
    public static final double RUNNING_POWER_PER_SUB_CPU = 6_400.0;

    public enum VisualState {
        OFFLINE(0),
        STANDBY(1),
        ACTIVE(2);

        private final int id;

        VisualState(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static VisualState byId(int id) {
            return switch (id) {
                case 1 -> STANDBY;
                case 2 -> ACTIVE;
                default -> OFFLINE;
            };
        }
    }

    private static final IGridNodeListener<SomniumPlanisphereControllerBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(SomniumPlanisphereControllerBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(SomniumPlanisphereControllerBlockEntity host, IGridNode node, State state) {
            host.onGridStateChanged();
        }

        @Override
        public void onGridChanged(SomniumPlanisphereControllerBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }

        @Override
        public void onInWorldConnectionChanged(SomniumPlanisphereControllerBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }
    };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final SomniumMainCraftingCpu mainCpu;

    // Structure state
    private boolean formed = false;
    private boolean validationDirty = true;
    private int ticksUntilValidation = 0;
    @Nullable
    private Component lastFailureReason = null;
    private List<BlockPos> allFunctionalUnitPositions = List.of();
    private List<BlockPos> ignoreComponentUnitPositions = List.of();
    @Nullable
    private BlockPos linkUnitPos = null;
    @Nullable
    private BlockPos anchorUnitPos = null;
    private Set<ChunkPos> coveredChunks = Set.of();

    // Resolved hardware capabilities (BigInteger-safe for Genesis tier)
    private BigInteger totalStorageBytes = BigInteger.ZERO;
    private boolean infiniteStorage = false;
    private boolean genesisStorage = false;
    private SomniumPlanisphereTier highestStorageTier = SomniumPlanisphereTier.NONE;
    private int storageUnitCount = 0;
    private SomniumPlanisphereTier parallelTier = SomniumPlanisphereTier.NONE;
    private boolean unlimitedThreads = false;

    // Dynamic sub-CPUs
    private final List<SomniumSubCraftingCpu> activeSubCpus = new ArrayList<>();
    private BigInteger allocatedSubCpuBytes = BigInteger.ZERO;
    private BigInteger dispatchedBatchAccumulator = BigInteger.ZERO;
    @Nullable
    private ListTag deferredSubCpuNbt = null;

    // Configuration
    private CpuSelectionMode cpuSelectionMode = CpuSelectionMode.ANY;
    @Nullable
    private Component customName = null;
    private boolean showVfx = true;
    private boolean showCustomModel = true;

    // Client visual state
    private VisualState visualState = VisualState.OFFLINE;
    private int clientActiveSubCpuCount = 0;
    private boolean lastSyncedWallOnline = false;

    public SomniumPlanisphereControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOMNIUM_PLANISPHERE_CONTROLLER.get(), pos, state);
        this.mainCpu = new SomniumMainCraftingCpu(this);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get())
                .setInWorldNode(false)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0);
        this.actionSource = IActionSource.ofMachine(mainNode::getNode);
    }

    // ==================== Static Pure Energy Formula (Unit-Testable)
    // ====================

    /**
     * Computes exact AE/t power usage:
     * <ul>
     * <li>Unformed: {@code 0 AE/t}</li>
     * <li>Idle ({@code activeSubCpuCount == 0}): {@code 100 AE/t}</li>
     * <li>Running ({@code activeSubCpuCount > 0}):
     * {@code 6,400 × activeSubCpuCount AE/t} (idle 100 AE/t NOT added!)</li>
     * </ul>
     */
    public static double computePowerUsage(boolean formed, int activeSubCpuCount) {
        if (!formed) {
            return 0.0;
        }
        if (activeSubCpuCount <= 0) {
            return IDLE_POWER_AE_PER_TICK;
        }
        return RUNNING_POWER_PER_SUB_CPU * activeSubCpuCount;
    }

    // ==================== Accessors ====================

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public IActionSource getActionSource() {
        return actionSource;
    }

    public SomniumMainCraftingCpu getMainCpu() {
        return mainCpu;
    }

    public List<SomniumSubCraftingCpu> getActiveSubCpus() {
        return Collections.unmodifiableList(activeSubCpus);
    }

    public int getActiveSubCpuCount() {
        return level != null && level.isClientSide ? clientActiveSubCpuCount : activeSubCpus.size();
    }

    public Direction getFacing() {
        BlockState st = getBlockState();
        return st.hasProperty(SomniumPlanisphereControllerBlock.FACING)
                ? st.getValue(SomniumPlanisphereControllerBlock.FACING)
                : Direction.NORTH;
    }

    public boolean isFormed() {
        return formed;
    }

    public boolean isGridOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(SomniumPlanisphereControllerBlock.ONLINE)
                    && st.getValue(SomniumPlanisphereControllerBlock.ONLINE);
        }
        return mainNode.isOnline();
    }

    public VisualState getVisualState() {
        return visualState;
    }

    public boolean isShowVfx() {
        return showVfx;
    }

    public void toggleShowVfx() {
        this.showVfx = !this.showVfx;
        setChanged();
        syncToClient();
    }

    public boolean isShowCustomModel() {
        return showCustomModel;
    }

    public void toggleShowCustomModel() {
        this.showCustomModel = !this.showCustomModel;
        setChanged();
        syncToClient();
    }

    public BigInteger getTotalStorageBytesBig() {
        return totalStorageBytes;
    }

    public long getTotalStorageBytes() {
        return GenesisTierHelper.clampToPositiveLong(totalStorageBytes);
    }

    public boolean isInfiniteStorage() {
        return infiniteStorage;
    }

    public boolean isGenesisStorage() {
        return genesisStorage;
    }

    public BigInteger getUsedStorageBytesBig() {
        return infiniteStorage ? BigInteger.ZERO : allocatedSubCpuBytes.max(BigInteger.ZERO);
    }

    public long getUsedStorageBytes() {
        return GenesisTierHelper.clampToPositiveLong(getUsedStorageBytesBig());
    }

    public BigInteger getAvailableStorageBytesBig() {
        if (!formed) {
            return BigInteger.ZERO;
        }
        if (genesisStorage) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        if (infiniteStorage) {
            return GenesisTierHelper.LONG_MAX_BIG;
        }
        return totalStorageBytes.subtract(allocatedSubCpuBytes).max(BigInteger.ZERO);
    }

    public long getAvailableStorageBytes() {
        return GenesisTierHelper.clampToPositiveLong(getAvailableStorageBytesBig());
    }

    public SomniumPlanisphereTier getHighestStorageTier() {
        return highestStorageTier;
    }

    public int getStorageUnitCount() {
        return storageUnitCount;
    }

    public SomniumPlanisphereTier getParallelTier() {
        return parallelTier;
    }

    public BigInteger getEffectiveParallelBig() {
        return parallelTier.parallelCountBig();
    }

    public long getEffectiveParallel() {
        return parallelTier.parallelCount();
    }

    public boolean hasUnlimitedThreads() {
        return unlimitedThreads;
    }

    public boolean hasIgnoreComponentUnit() {
        return formed && !ignoreComponentUnitPositions.isEmpty();
    }

    /**
     * Collects the live union of all whitelisted items across every installed
     * {@link com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind#IGNORE_COMPONENT}
     * unit in this Planisphere (excluding all Sakura Memorial modules).
     */
    public Set<net.minecraft.world.item.Item> getIgnoreComponentWhitelist() {
        if (!formed || level == null || ignoreComponentUnitPositions.isEmpty()) {
            return Set.of();
        }
        java.util.Set<net.minecraft.world.item.Item> out = new java.util.HashSet<>();
        for (BlockPos pos : ignoreComponentUnitPositions) {
            if (!level.isLoaded(pos)) continue;
            if (level.getBlockEntity(pos) instanceof SomniumPlanisphereUnitBlockEntity unit) {
                unit.collectIgnoreWhitelistItems(out);
            }
        }
        return out;
    }

    public boolean isItemComponentIgnored(@Nullable net.minecraft.world.item.Item item) {
        if (!SomniumPlanisphereUnitBlockEntity.isAllowedIgnoreWhitelistItem(item)
                || !formed || level == null || ignoreComponentUnitPositions.isEmpty()) {
            return false;
        }
        return getIgnoreComponentWhitelist().contains(item);
    }

    public int getMaxThreads() {
        return unlimitedThreads ? Integer.MAX_VALUE : BASE_MAX_THREADS;
    }

    public boolean canAcceptNewThread() {
        return formed && isGridOnline() && (unlimitedThreads || activeSubCpus.size() < BASE_MAX_THREADS);
    }

    public double getCurrentPowerUsage() {
        double base = computePowerUsage(formed, activeSubCpus.size());
        if (!formed) {
            return base;
        }
        double extra = linkUnitPos != null ? MultiblockQuantumLinkManager.LINK_IDLE_POWER_AE_PER_TICK : 0.0;
        if (anchorUnitPos != null) {
            extra += MultiblockChunkLoadingService.computeAnchorPowerUsage(coveredChunks.size());
        }
        return base + extra;
    }

    public CpuSelectionMode getCpuSelectionMode() {
        return cpuSelectionMode;
    }

    public void cycleCpuSelectionMode() {
        CpuSelectionMode[] vals = CpuSelectionMode.values();
        this.cpuSelectionMode = vals[(this.cpuSelectionMode.ordinal() + 1) % vals.length];
        postCpuChangeEvent();
        setChanged();
    }

    public void setCustomName(@Nullable Component name) {
        this.customName = name;
        setChanged();
    }

    public Component getCpuDisplayName() {
        return customName != null ? customName : Component.translatable("gui.sakuramemorial.planisphere.title");
    }

    @Nullable
    public Component getLastFailureReason() {
        return lastFailureReason;
    }

    public void requestValidation() {
        this.validationDirty = true;
        this.ticksUntilValidation = 0;
    }

    public void revalidateImmediately() {
        if (level != null && !level.isClientSide) {
            performValidation();
        }
    }

    // ==================== Dynamic Sub-CPU Splitting & Disposal
    // ====================

    public ICraftingSubmitResult submitCraftingJob(
            IGrid grid,
            ICraftingPlan plan,
            IActionSource src,
            @Nullable ICraftingRequester requester) {
        if (!formed || !isGridOnline()) {
            return CraftingSubmitResult.CPU_OFFLINE;
        }
        if (!unlimitedThreads && activeSubCpus.size() >= BASE_MAX_THREADS) {
            return CraftingSubmitResult.CPU_BUSY;
        }
        long reqBytes = Math.max(0L, plan.bytes());
        BigInteger reqBytesBig = (plan instanceof com.sakurarina.sakuramemorial.ae2.crafting.SomniumCyclicPlan scp
                && scp.exactBytes() != null)
                ? scp.exactBytes()
                : BigInteger.valueOf(reqBytes);
        if (genesisStorage) {
            // T7 Genesis Storage Unit: unbounded BigInteger storage pool (never deducted)
        } else if (infiniteStorage) {
            // T6 Fathomless Storage Unit: Long.MAX_VALUE pool (rejects > Long.MAX_VALUE BigInteger orders)
            if (reqBytesBig.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0) {
                return CraftingSubmitResult.CPU_TOO_SMALL;
            }
        } else if (getAvailableStorageBytesBig().compareTo(reqBytesBig) < 0) {
            return CraftingSubmitResult.CPU_TOO_SMALL;
        }

        boolean deduct = !infiniteStorage;
        SomniumSubCraftingCpu sub = new SomniumSubCraftingCpu(this, UUID.randomUUID(), reqBytesBig, deduct);

        ICraftingSubmitResult result = sub.submitJob(grid, plan, src, requester);
        if (!result.successful()) {
            // Submission failed (e.g., missing ingredient) — discard sub-CPU with zero
            // deduction
            return result;
        }

        if (deduct) {
            this.allocatedSubCpuBytes = this.allocatedSubCpuBytes.add(reqBytesBig);
        }
        this.activeSubCpus.add(sub);
        updatePowerUsage();
        postCpuChangeEvent();
        syncVisualIfNeeded();
        setChanged();
        return result;
    }

    public void onSubCpuDisposed(SomniumSubCraftingCpu sub) {
        if (this.activeSubCpus.remove(sub)) {
            if (sub.isDeductedFromMain()) {
                this.allocatedSubCpuBytes = this.allocatedSubCpuBytes
                        .subtract(sub.getAllocatedBytesBig())
                        .max(BigInteger.ZERO);
            }
            if (this.activeSubCpus.isEmpty()) {
                this.allocatedSubCpuBytes = BigInteger.ZERO;
            }
            updatePowerUsage();
            postCpuChangeEvent();
            syncVisualIfNeeded();
            setChanged();
        }
    }

    /**
     * Direct O(1) {@link BigInteger} output delivery from Sakura Wonderland / Permafrost Pantheon
     * into any active split sub-CPU awaiting {@code what}.
     */
    public BigInteger insertIntoSubCpusBig(
            appeng.api.stacks.AEKey what,
            BigInteger amount,
            appeng.api.config.Actionable mode
    ) {
        if (what == null || amount == null || amount.signum() <= 0 || activeSubCpus.isEmpty()) {
            return BigInteger.ZERO;
        }
        BigInteger rem = amount;
        for (SomniumSubCraftingCpu sub : new ArrayList<>(activeSubCpus)) {
            if (rem.signum() <= 0) break;
            BigInteger accepted = sub.insertBig(what, rem, mode);
            if (accepted.signum() > 0) {
                rem = rem.subtract(accepted).max(BigInteger.ZERO);
            }
        }
        return amount.subtract(rem).max(BigInteger.ZERO);
    }

    public void cancelSubCpuById(UUID subId) {
        for (SomniumSubCraftingCpu sub : List.copyOf(activeSubCpus)) {
            if (sub.getSubId().equals(subId)) {
                sub.cancelJob();
                return;
            }
        }
    }

    public void toggleSuspendSubCpuById(UUID subId) {
        for (SomniumSubCraftingCpu sub : activeSubCpus) {
            if (sub.getSubId().equals(subId)) {
                sub.setJobSuspended(!sub.isJobSuspended());
                return;
            }
        }
    }

    public void cancelAllSubCpus() {
        for (SomniumSubCraftingCpu sub : List.copyOf(activeSubCpus)) {
            sub.cancelJob();
        }
    }

    public boolean ownsCpu(Object cpu) {
        if (cpu == mainCpu) {
            return formed && isGridOnline();
        }
        if (cpu instanceof SomniumSubCraftingCpu sub) {
            return activeSubCpus.contains(sub);
        }
        return false;
    }

    private void updatePowerUsage() {
        mainNode.setIdlePowerUsage(getCurrentPowerUsage());
    }

    private void postCpuChangeEvent() {
        IGridNode node = mainNode.getNode();
        if (node != null && node.getGrid() != null) {
            node.getGrid().postEvent(new GridCraftingCpuChange(node));
        }
    }

    // ==================== Lifecycle ====================

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, SomniumPlanisphereControllerBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            if (deferredSubCpuNbt != null) {
                loadSubCpusFromTag(deferredSubCpuNbt, level.registryAccess());
                deferredSubCpuNbt = null;
            }
            mainNode.create(level, worldPosition);
            performValidation();
            updateControllerAndWallBlockStates(true);
            updatePowerUsage();
            rehydrateSubCpuLinks();
            postCpuChangeEvent();
        }
    }

    private void rehydrateSubCpuLinks() {
        IGrid grid = mainNode.getGrid();
        if (grid != null && grid.getCraftingService() instanceof CraftingService cs) {
            for (SomniumSubCraftingCpu sub : activeSubCpus) {
                sub.rehydrateLinksOnGridReady(cs);
            }
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        disconnectQuantumLink();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        disconnectQuantumLink();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        mainNode.destroy();
    }

    public void onControllerBroken() {
        disconnectQuantumLink();
        releaseAnchorChunks();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        cancelAllSubCpus();
        unlinkAllFunctionalUnits();
        formed = false;
        updatePowerUsage();
        postCpuChangeEvent();
    }

    private void onGridStateChanged() {
        updateControllerAndWallBlockStates(false);
        updatePowerUsage();
        rehydrateSubCpuLinks();
        postCpuChangeEvent();
        syncVisualIfNeeded();
        setChanged();
    }

    public void syncQuantumLinkImmediately() {
        if (level == null || level.isClientSide || !formed || linkUnitPos == null || !level.isLoaded(linkUnitPos)) {
            return;
        }
        if (level.getBlockEntity(linkUnitPos) instanceof SomniumPlanisphereUnitBlockEntity linkUnit) {
            linkUnit.getQuantumLinkManager().sync(true, mainNode.getNode());
        }
    }

    private void disconnectQuantumLink() {
        if (level != null && !level.isClientSide && linkUnitPos != null && level.isLoaded(linkUnitPos)
                && level.getBlockEntity(linkUnitPos) instanceof SomniumPlanisphereUnitBlockEntity linkUnit) {
            linkUnit.disconnectQuantumLink();
        }
    }

    private void releaseAnchorChunks() {
        if (level != null && !level.isClientSide && anchorUnitPos != null && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof SomniumPlanisphereUnitBlockEntity anchorUnit) {
            anchorUnit.releaseAllForcedChunks();
        }
    }

    // ==================== Chunk-Safe Structure Validation ====================

    private void performValidation() {
        if (level == null || level.isClientSide) {
            return;
        }
        SomniumPlanisphereBlueprint.ValidationResult res = SomniumPlanisphereBlueprint.validate(level, worldPosition,
                getFacing());
        if (res.status() == MultiblockBlueprint.Status.UNLOADED) {
            validationDirty = true;
            ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getMultiblockUnloadedRetryIntervalTicks();
            return;
        }

        validationDirty = false;
        ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getMultiblockRevalidateIntervalTicks();

        if (res.status() == MultiblockBlueprint.Status.VALID) {
            boolean wasFormed = this.formed;
            boolean statsChanged = !this.totalStorageBytes.equals(res.totalStorageBytes())
                    || this.infiniteStorage != res.infiniteStorage()
                    || this.genesisStorage != res.genesisStorage()
                    || this.parallelTier != res.parallelTier()
                    || this.unlimitedThreads != res.unlimitedThreads();

            this.formed = true;
            MultiblockSpawnGuard.register(level, worldPosition, getFacing(), SomniumPlanisphereBlueprint.get());
            BlockPos prevLinkPos = this.linkUnitPos;
            BlockPos prevAnchorPos = this.anchorUnitPos;
            this.lastFailureReason = null;
            this.linkUnitPos = res.linkUnitPos();
            this.anchorUnitPos = res.anchorUnitPos();
            this.coveredChunks = MultiblockChunkLoadingService.computeCoveredChunks(
                    SomniumPlanisphereBlueprint.get(), worldPosition, getFacing());
            this.allFunctionalUnitPositions = res.allFunctionalUnitPositions();
            this.ignoreComponentUnitPositions = res.ignoreComponentUnitPositions();
            this.totalStorageBytes = res.totalStorageBytes();
            this.infiniteStorage = res.infiniteStorage();
            this.genesisStorage = res.genesisStorage();
            this.highestStorageTier = res.highestStorageTier();
            this.storageUnitCount = res.storageUnitCount();
            this.parallelTier = res.parallelTier();
            this.unlimitedThreads = res.unlimitedThreads();

            if (prevLinkPos != null && !prevLinkPos.equals(this.linkUnitPos)
                    && level.isLoaded(prevLinkPos)
                    && level.getBlockEntity(prevLinkPos) instanceof SomniumPlanisphereUnitBlockEntity oldLink) {
                oldLink.disconnectQuantumLink();
            }
            if (prevAnchorPos != null && !prevAnchorPos.equals(this.anchorUnitPos)
                    && level.isLoaded(prevAnchorPos)
                    && level.getBlockEntity(prevAnchorPos) instanceof SomniumPlanisphereUnitBlockEntity oldAnchor) {
                oldAnchor.releaseAllForcedChunks();
            }

            linkAllFunctionalUnits();
            syncQuantumLinkImmediately();
            updateControllerAndWallBlockStates(true);
            updatePowerUsage();

            if (!wasFormed || statsChanged) {
                postCpuChangeEvent();
                syncVisualIfNeeded();
                syncToClient();
            }
            setChanged();
        } else {
            boolean wasFormed = this.formed;
            disconnectQuantumLink();
            releaseAnchorChunks();
            unlinkAllFunctionalUnits();
            this.formed = false;
            MultiblockSpawnGuard.unregister(level, worldPosition);
            this.lastFailureReason = res.failureReason();
            this.linkUnitPos = null;
            this.anchorUnitPos = null;
            this.coveredChunks = Set.of();
            this.allFunctionalUnitPositions = List.of();
            this.ignoreComponentUnitPositions = List.of();
            this.totalStorageBytes = BigInteger.ZERO;
            this.infiniteStorage = false;
            this.genesisStorage = false;
            this.highestStorageTier = SomniumPlanisphereTier.NONE;
            this.storageUnitCount = 0;
            this.parallelTier = SomniumPlanisphereTier.NONE;
            this.unlimitedThreads = false;

            updatePowerUsage();
            updateControllerAndWallBlockStates(true);
            setVisualState(VisualState.OFFLINE, 0);
            if (wasFormed) {
                postCpuChangeEvent();
                syncToClient();
            }
            setChanged();
        }
    }

    private void linkAllFunctionalUnits() {
        if (level == null) {
            return;
        }
        boolean online = formed && isGridOnline();
        for (BlockPos pos : allFunctionalUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof SomniumPlanisphereUnitBlockEntity unit) {
                unit.setControllerPos(worldPosition);
                unit.setOnlineState(online);
            }
        }
        lastSyncedWallOnline = online;
    }

    private void unlinkAllFunctionalUnits() {
        if (level == null) {
            return;
        }
        for (BlockPos pos : allFunctionalUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof SomniumPlanisphereUnitBlockEntity unit) {
                if (worldPosition.equals(unit.getControllerPos())) {
                    unit.setControllerPos(null);
                }
                unit.setOnlineState(false);
            }
        }
        lastSyncedWallOnline = false;
    }

    private void updateControllerAndWallBlockStates(boolean forceWalls) {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean online = formed && isGridOnline();
        BlockState cur = getBlockState();
        BlockState next = cur;
        if (next.hasProperty(SomniumPlanisphereControllerBlock.FORMED)
                && next.getValue(SomniumPlanisphereControllerBlock.FORMED) != formed) {
            next = next.setValue(SomniumPlanisphereControllerBlock.FORMED, formed);
        }
        if (next.hasProperty(SomniumPlanisphereControllerBlock.ONLINE)
                && next.getValue(SomniumPlanisphereControllerBlock.ONLINE) != online) {
            next = next.setValue(SomniumPlanisphereControllerBlock.ONLINE, online);
        }
        if (next != cur) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }

        if (formed && (forceWalls || online != lastSyncedWallOnline)) {
            for (BlockPos pos : allFunctionalUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof SomniumPlanisphereUnitBlockEntity unit) {
                    unit.setOnlineState(online);
                }
            }
            lastSyncedWallOnline = online;
        }
    }

    // ==================== Server & Client Tick ====================

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (validationDirty || ticksUntilValidation <= 0) {
            performValidation();
        } else {
            ticksUntilValidation--;
        }

        if (!formed) {
            setVisualState(VisualState.OFFLINE, 0);
            return;
        }

        updateControllerAndWallBlockStates(false);
        if (level.getGameTime() % 20L == 0L) {
            syncQuantumLinkImmediately();
        }
        if (anchorUnitPos != null && level instanceof ServerLevel serverLevel && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof SomniumPlanisphereUnitBlockEntity anchorUnit) {
            anchorUnit.syncAnchorChunks(serverLevel, true, isGridOnline(), coveredChunks);
        }
        updatePowerUsage();
        syncVisualIfNeeded();
    }

    private void syncVisualIfNeeded() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean online = formed && isGridOnline();
        int count = activeSubCpus.size();
        VisualState next = !online ? VisualState.OFFLINE : (count > 0 ? VisualState.ACTIVE : VisualState.STANDBY);
        setVisualState(next, count);
    }

    private void setVisualState(VisualState next, int activeCount) {
        if (this.visualState != next || this.clientActiveSubCpuCount != activeCount) {
            this.visualState = next;
            this.clientActiveSubCpuCount = activeCount;
            syncToClient();
        }
    }

    public void clientTick() {
        if (level == null || !level.isClientSide || !formed || !showVfx) {
            return;
        }
        if (visualState == VisualState.OFFLINE) {
            return;
        }
        RandomSource rand = level.random;
        if (visualState == VisualState.STANDBY && rand.nextInt(4) != 0) {
            return;
        }
        BlockPos corePos = MultiblockBlueprint.toWorldPos(worldPosition, SomniumPlanisphereBlueprint.CORE_CENTER_LOCAL,
                getFacing());
        int baseCount = visualState == VisualState.ACTIVE ? Math.min(6, 2 + clientActiveSubCpuCount) : 1;
        int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(baseCount, rand);
        for (int i = 0; i < count; i++) {
            double ang = rand.nextDouble() * Math.PI * 2.0;
            double rad = 1.4 + rand.nextDouble() * 4.5;
            double px = corePos.getX() + 0.5 + Math.cos(ang) * rad;
            double py = corePos.getY() + 0.5 + (rand.nextDouble() - 0.5) * 2.6;
            double pz = corePos.getZ() + 0.5 + Math.sin(ang) * rad;
            level.addParticle(
                    rand.nextBoolean() ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.END_ROD,
                    px, py, pz,
                    -Math.sin(ang) * 0.04, 0.015, Math.cos(ang) * 0.04);
        }
    }

    // ==================== GUI Sync Snapshot ====================

    public List<SyncSomniumPlanisphereGuiPayload.SubCpuEntry> buildGuiSubCpuEntries() {
        int limit = Math.min(48, activeSubCpus.size());
        List<SyncSomniumPlanisphereGuiPayload.SubCpuEntry> out = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            SomniumSubCraftingCpu sub = activeSubCpus.get(i);
            GenericStack finalOut = sub.getFinalJobOutput();
            ItemStack icon = finalOut != null
                    ? PermafrostPantheonRecipeResolver.iconForKey(finalOut.what())
                    : ItemStack.EMPTY;
            String name = finalOut != null
                    ? finalOut.what().getDisplayName().getString()
                    : Component.translatable("gui.sakuramemorial.planisphere.draining").getString();
            long targetAmt = finalOut != null ? finalOut.amount() : 0L;
            out.add(new SyncSomniumPlanisphereGuiPayload.SubCpuEntry(
                    sub.getSubId(),
                    icon,
                    name,
                    targetAmt,
                    sub.getRemainingAmount(),
                    sub.getAllocatedBytes(),
                    sub.getProgressFraction(),
                    sub.isJobSuspended(),
                    sub.isCantStoreItems(),
                    sub.isCyclicJob(),
                    sub.getTargetAmountBig().toString(),
                    sub.getAllocatedBytesBig().toString()));
        }
        return out;
    }

    public List<SyncSomniumPlanisphereGuiPayload.StatusItemEntry> buildStatusItemEntries(UUID subId) {
        if (subId == null || (subId.getMostSignificantBits() == 0L && subId.getLeastSignificantBits() == 0L)) {
            return List.of();
        }
        for (SomniumSubCraftingCpu sub : activeSubCpus) {
            if (sub.getSubId().equals(subId)) {
                var snap = sub.buildStatusItemSnapshot(128);
                List<SyncSomniumPlanisphereGuiPayload.StatusItemEntry> out = new ArrayList<>(snap.size());
                for (var s : snap) {
                    out.add(new SyncSomniumPlanisphereGuiPayload.StatusItemEntry(
                            PermafrostPantheonRecipeResolver.iconForKey(s.what()),
                            s.what().getDisplayName().getString(),
                            s.stored(),
                            s.active(),
                            s.pending(),
                            s.storedBig().toString(),
                            s.activeBig().toString(),
                            s.pendingBig().toString()));
                }
                return out;
            }
        }
        return List.of();
    }

    public void openOrderConsole(
            net.minecraft.server.level.ServerPlayer player,
            @Nullable appeng.api.stacks.AEKey initialTarget,
            long initialAmount) {
        openOrderConsole(player, initialTarget, initialAmount, null);
    }

    public void openOrderConsole(
            net.minecraft.server.level.ServerPlayer player,
            @Nullable appeng.api.stacks.AEKey initialTarget,
            long initialAmount,
            @Nullable Runnable returnToOrigin) {
        player.openMenu(
                new net.minecraft.world.SimpleMenuProvider(
                        (cid, inv, p) -> new com.sakurarina.sakuramemorial.menu.SomniumCraftConfirmMenu(
                                cid, inv, this, initialTarget, Math.max(1L, initialAmount), returnToOrigin),
                        Component.translatable("gui.sakuramemorial.planisphere.confirm.title")),
                buf -> buf.writeBlockPos(worldPosition));
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return getCpuDisplayName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SomniumPlanisphereControllerMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence & Client Sync ====================

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
        }
    }

    private void loadSubCpusFromTag(ListTag listTag, HolderLookup.Provider registries) {
        this.activeSubCpus.clear();
        this.allocatedSubCpuBytes = BigInteger.ZERO;
        for (int i = 0; i < listTag.size(); i++) {
            SomniumSubCraftingCpu loaded = SomniumSubCraftingCpu.load(this, listTag.getCompound(i), registries);
            if (loaded != null) {
                this.activeSubCpus.add(loaded);
                if (loaded.isDeductedFromMain()) {
                    this.allocatedSubCpuBytes = this.allocatedSubCpuBytes
                            .add(BigInteger.valueOf(loaded.getAllocatedBytes()));
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putInt("SelectionMode", cpuSelectionMode.ordinal());
        tag.putInt("VisualState", visualState.id());
        if (customName != null) {
            tag.putString("CustomName", Component.Serializer.toJson(customName, registries));
        }

        ListTag subList = new ListTag();
        for (SomniumSubCraftingCpu sub : activeSubCpus) {
            subList.add(sub.save(registries));
        }
        tag.put("SubCpus", subList);
        tag.putString("ByproductDispatchAccum", dispatchedBatchAccumulator.toString());
    }

    public BigInteger getDispatchedBatchAccumulator() {
        return dispatchedBatchAccumulator;
    }

    public void recordPatternBatchDispatched(BigInteger batchCount) {
        if (batchCount == null || batchCount.signum() <= 0 || level == null || level.isClientSide) {
            return;
        }
        int interval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductDispatchInterval());
        long bypAmount = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductCosmicAmount();
        if (bypAmount <= 0L) {
            return;
        }
        BigInteger intervalBig = BigInteger.valueOf(interval);
        BigInteger combined = this.dispatchedBatchAccumulator.add(batchCount);
        BigInteger[] divRem = combined.divideAndRemainder(intervalBig);
        this.dispatchedBatchAccumulator = divRem[1];
        if (divRem[0].signum() > 0) {
            IGrid grid = mainNode.getGrid();
            if (grid != null && mainNode.isActive()) {
                BigInteger outAmt = divRem[0].multiply(BigInteger.valueOf(bypAmount));
                GenesisTierHelper.insertBigIntBatched(
                        grid.getStorageService().getInventory(),
                        com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.COSMIC_REVERIE,
                        outAmt,
                        appeng.api.config.Actionable.MODULATE,
                        this.actionSource);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        this.formed = tag.getBoolean("Formed");
        this.showVfx = !tag.contains("ShowVfx") || tag.getBoolean("ShowVfx");
        this.showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        int modeOrd = tag.getInt("SelectionMode");
        CpuSelectionMode[] modes = CpuSelectionMode.values();
        this.cpuSelectionMode = (modeOrd >= 0 && modeOrd < modes.length) ? modes[modeOrd] : CpuSelectionMode.ANY;
        this.visualState = VisualState.byId(tag.getInt("VisualState"));
        if (tag.contains("ByproductDispatchAccum")) {
            this.dispatchedBatchAccumulator = com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat
                    .parseSafe(tag.getString("ByproductDispatchAccum")).max(BigInteger.ZERO);
        }
        this.clientActiveSubCpuCount = tag.getInt("ClientActiveSubCpus");
        if (tag.contains("CustomName", Tag.TAG_STRING)) {
            this.customName = Component.Serializer.fromJson(tag.getString("CustomName"), registries);
        } else {
            this.customName = null;
        }

        if (tag.contains("SubCpus", Tag.TAG_LIST)) {
            ListTag list = tag.getList("SubCpus", Tag.TAG_COMPOUND);
            if (level != null) {
                loadSubCpusFromTag(list, registries);
            } else {
                // Defer pattern decoding until onFirstTick() when level is non-null
                this.deferredSubCpuNbt = list.copy();
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putInt("VisualState", visualState.id());
        tag.putInt("ClientActiveSubCpus", activeSubCpus.size());
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
