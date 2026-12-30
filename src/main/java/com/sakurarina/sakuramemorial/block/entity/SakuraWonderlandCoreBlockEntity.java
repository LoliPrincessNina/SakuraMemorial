package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.multiblock.MultiblockSpawnGuard;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.IStackWatcher;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageWatcherNode;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import appeng.helpers.patternprovider.PatternContainer;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandCoreMenu;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.BigGenericStack;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper.PatternSignature;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper.ValidatedPattern;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.network.SyncSakuraWonderlandGuiPayload;
import net.minecraft.ChatFormatting;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Master controller BlockEntity for the endgame <b>Sakura Wonderland</b>
 * (繁櫻幻夢仙境) molecular assembly matrix:
 * <ul>
 * <li>1 AE2 channel on Core via concealed vertical 3×3 Quantum Ring
 * underneath.</li>
 * <li>Up to 128 Pattern Units × 54 slots = 6,912 molecular patterns, exposed as
 * {@link ICraftingProvider} &amp; {@link PatternContainer}.</li>
 * <li>6-tier Speed / Parallel / Thread scaling, with T6 Fathomless Speed Unit
 * executing zero-simulation direct deduct-input/emit-output.</li>
 * <li>Optional Weeping Rime Catalysis (+1 tier for T0–T5 at 100 Weeping
 * Rime/execution, auto-fallback when &lt; 100;
 * T6 never consumes Weeping Rime; T5 Speed catalyzed to 1t still runs standard
 * simulation).</li>
 * <li>Byproduct: every 64 completed crafts injects 1,000 Sakura Memorial AEKey
 * into ME network (overflow discarded silently).</li>
 * <li>Power: 100 AE/t standby when formed + 10 AE per successful craft.</li>
 * <li>Event-driven Upload Unit via {@link IStorageWatcherNode} (zero per-tick
 * network scanning) + exact I/O deduplication
 * + login/startup/reload legality validation + one-click Clear Illegal Patterns
 * action.</li>
 * </ul>
 */
public class SakuraWonderlandCoreBlockEntity extends BlockEntity
        implements ICraftingProvider, PatternContainer, IStorageWatcherNode, MenuProvider {

    public static final double IDLE_POWER_AE_PER_TICK = 100.0;
    public static final double CRAFT_ENERGY_COST_AE = 10.0;
    public static final long CATALYSIS_RIME_COST = 100L;
    public static final int BYPRODUCT_CRAFT_INTERVAL = 64;
    public static final long BYPRODUCT_SAKURA_AMOUNT = 1_000L;

    // Server-side registry + epoch counter for login / server-start /
    // datapack-reload revalidation
    private static final Set<SakuraWonderlandCoreBlockEntity> LOADED_CORES = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger GLOBAL_REVALIDATION_EPOCH = new AtomicInteger(0);

    public enum VisualState {
        OFFLINE(0),
        STANDBY(1),
        ACTIVE(2),
        CATALYZED(3);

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
                case 3 -> CATALYZED;
                default -> OFFLINE;
            };
        }
    }

    public enum DepositResult {
        SUCCESS,
        NOT_FORMED,
        INVALID_PATTERN,
        DUPLICATE,
        NO_SPACE
    }

    public enum UploadResult {
        SUCCESS,
        DUPLICATE,
        INVALID,
        FULL,
        NO_UPLOAD_UNIT,
        OFFLINE
    }

    private record PatternSlotRef(BlockPos unitPos, int slot) {
    }

    public static final class ActiveTask {
        public final AEItemKey patternDefinition;
        public final ItemStack displayIcon;
        public final String displayName;
        public BigInteger parallelCount;
        public final BigInteger maxParallel;
        public int progressTicks;
        public int totalTicks;
        public final boolean catalyzed;
        public final List<BigGenericStack> pendingOutputs;
        public boolean waitingForOutputSpace;

        public ActiveTask(
                AEItemKey patternDefinition,
                ItemStack displayIcon,
                String displayName,
                BigInteger parallelCount,
                BigInteger maxParallel,
                int totalTicks,
                boolean catalyzed,
                List<BigGenericStack> pendingOutputs) {
            this.patternDefinition = patternDefinition;
            this.displayIcon = displayIcon.isEmpty() ? ItemStack.EMPTY : displayIcon.copyWithCount(1);
            this.displayName = displayName;
            this.parallelCount = parallelCount != null && parallelCount.signum() > 0 ? parallelCount : BigInteger.ONE;
            this.maxParallel = maxParallel != null && maxParallel.signum() > 0 ? maxParallel : BigInteger.ONE;
            this.progressTicks = 0;
            this.totalTicks = Math.max(0, totalTicks);
            this.catalyzed = catalyzed;
            this.pendingOutputs = new ArrayList<>(pendingOutputs);
            this.waitingForOutputSpace = false;
        }

        public void mergeOutputs(List<BigGenericStack> extra) {
            Map<AEKey, BigInteger> map = new LinkedHashMap<>();
            for (BigGenericStack gs : pendingOutputs) {
                if (gs != null && gs.amount().signum() > 0) {
                    map.merge(gs.what(), gs.amount(), BigInteger::add);
                }
            }
            for (BigGenericStack gs : extra) {
                if (gs != null && gs.amount().signum() > 0) {
                    map.merge(gs.what(), gs.amount(), BigInteger::add);
                }
            }
            pendingOutputs.clear();
            for (Map.Entry<AEKey, BigInteger> e : map.entrySet()) {
                pendingOutputs.add(new BigGenericStack(e.getKey(), e.getValue()));
            }
        }

        public CompoundTag save(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.put("PatternDef", patternDefinition.toTagGeneric(registries));
            if (!displayIcon.isEmpty()) {
                tag.put("Icon", displayIcon.saveOptional(registries));
            }
            tag.putString("Name", displayName);
            tag.putString("ParallelStr", parallelCount.toString());
            tag.putString("MaxParallelStr", maxParallel.toString());
            tag.putInt("Progress", progressTicks);
            tag.putInt("Total", totalTicks);
            tag.putBoolean("Catalyzed", catalyzed);
            tag.putBoolean("WaitOut", waitingForOutputSpace);
            ListTag outList = new ListTag();
            for (BigGenericStack gs : pendingOutputs) {
                if (gs != null && gs.amount().signum() > 0) {
                    CompoundTag entry = new CompoundTag();
                    entry.put("Key", gs.what().toTagGeneric(registries));
                    entry.putString("AmountStr", gs.amount().toString());
                    outList.add(entry);
                }
            }
            tag.put("BigOutputs", outList);
            return tag;
        }

        @Nullable
        public static ActiveTask load(CompoundTag tag, HolderLookup.Provider registries) {
            if (!tag.contains("PatternDef", Tag.TAG_COMPOUND)) {
                return null;
            }
            AEKey k = AEKey.fromTagGeneric(registries, tag.getCompound("PatternDef"));
            if (!(k instanceof AEItemKey patDef)) {
                return null;
            }
            ItemStack icon = tag.contains("Icon", Tag.TAG_COMPOUND)
                    ? ItemStack.parseOptional(registries, tag.getCompound("Icon"))
                    : ItemStack.EMPTY;
            String name = tag.getString("Name");
            BigInteger parallel = parsePositiveBig(tag, "ParallelStr", "Parallel", BigInteger.ONE);
            BigInteger maxPar = GenesisTierHelper.maxBig(parallel,
                    parsePositiveBig(tag, "MaxParallelStr", "MaxParallel", parallel));
            int total = Math.max(0, tag.getInt("Total"));
            boolean cat = tag.getBoolean("Catalyzed");
            List<BigGenericStack> outs = new ArrayList<>();
            if (tag.contains("BigOutputs", Tag.TAG_LIST)) {
                ListTag outList = tag.getList("BigOutputs", Tag.TAG_COMPOUND);
                for (int i = 0; i < outList.size(); i++) {
                    CompoundTag e = outList.getCompound(i);
                    AEKey key = AEKey.fromTagGeneric(registries, e.getCompound("Key"));
                    if (key == null)
                        continue;
                    try {
                        BigInteger amt = new BigInteger(e.getString("AmountStr"));
                        if (amt.signum() > 0) {
                            outs.add(new BigGenericStack(key, amt));
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            } else if (tag.contains("Outputs", Tag.TAG_LIST)) {
                ListTag outList = tag.getList("Outputs", Tag.TAG_COMPOUND);
                for (int i = 0; i < outList.size(); i++) {
                    GenericStack gs = GenericStack.readTag(registries, outList.getCompound(i));
                    if (gs != null && gs.amount() > 0L) {
                        outs.add(BigGenericStack.of(gs));
                    }
                }
            }
            if (outs.isEmpty()) {
                return null;
            }
            ActiveTask task = new ActiveTask(patDef, icon, name, parallel, maxPar, total, cat, outs);
            task.progressTicks = Math.max(0, tag.getInt("Progress"));
            task.waitingForOutputSpace = tag.getBoolean("WaitOut");
            return task;
        }

        private static BigInteger parsePositiveBig(CompoundTag tag, String strKey, String legacyLongKey,
                BigInteger fallback) {
            if (tag.contains(strKey, Tag.TAG_STRING)) {
                try {
                    BigInteger val = new BigInteger(tag.getString(strKey));
                    return val.signum() > 0 ? val : fallback;
                } catch (NumberFormatException ignored) {
                }
            }
            if (tag.contains(legacyLongKey)) {
                long legacy = tag.getLong(legacyLongKey);
                if (legacy > 0L) {
                    return BigInteger.valueOf(legacy);
                }
            }
            return fallback;
        }
    }

    private static final IGridNodeListener<SakuraWonderlandCoreBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(SakuraWonderlandCoreBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(SakuraWonderlandCoreBlockEntity host, IGridNode node, State state) {
            host.onGridStateChanged();
        }

        @Override
        public void onGridChanged(SakuraWonderlandCoreBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }

        @Override
        public void onInWorldConnectionChanged(SakuraWonderlandCoreBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }
    };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;

    @Nullable
    private IStackWatcher storageWatcher;
    private final Set<AEItemKey> pendingUploadCandidates = new LinkedHashSet<>();

    // Structure state
    private boolean formed = false;
    private boolean validationDirty = true;
    private int ticksUntilValidation = 0;
    @Nullable
    private Component lastFailureReason = null;

    private List<BlockPos> allFunctionalUnitPositions = List.of();
    private List<BlockPos> patternUnitPositions = List.of();
    @Nullable
    private BlockPos linkUnitPos = null;
    @Nullable
    private BlockPos anchorUnitPos = null;
    private Set<ChunkPos> coveredChunks = Set.of();

    private SakuraWonderlandTier speedTier = SakuraWonderlandTier.NONE;
    private SakuraWonderlandTier parallelTier = SakuraWonderlandTier.NONE;
    private SakuraWonderlandTier threadTier = SakuraWonderlandTier.NONE;
    private boolean hasUploadUnit = false;

    // Core features & persisted counters
    private boolean catalysisEnabled = false;
    private int catalysisCraftAccumulator = 0;
    private String transferModWhitelist = "ae2,extendedae,ae2cs,advanced_ae,megacells";

    // Tick-throttled whitelisted pattern transfer state (configurable 1..1024 patterns/tick, default 16, zero pattern loss)
    public static final int DEFAULT_TRANSFER_PER_TICK = 16;
    public static final int MAX_TRANSFER_PER_TICK = 1024;
    private int transferPatternsPerTick = DEFAULT_TRANSFER_PER_TICK;
    private record TransferTarget(appeng.helpers.patternprovider.PatternContainer container, int slot) {}
    private final java.util.ArrayDeque<TransferTarget> transferQueue = new java.util.ArrayDeque<>();
    private boolean transferInProgress = false;
    private int transferDoneCount = 0;
    private int transferTotalCount = 0;
    private int transferMovedCount = 0;
    private int transferSkippedDupCount = 0;
    @Nullable
    private java.util.UUID transferInitiatorId = null;
    private BigInteger minReservedAeEnergy = BigInteger.ZERO;
    private boolean showVfx = true;
    private boolean showCustomModel = true;
    private int completedCraftAccumulator = 0; // remainder 0..63 toward next 1,000 Sakura Memorial
    private long totalCraftsCompleted = 0L;
    private long totalSakuraMemorialProduced = 0L;

    // Pattern legality & deduplication caches
    private final List<IPatternDetails> cachedValidPatterns = new ArrayList<>();
    private final Map<AEItemKey, IMolecularAssemblerSupportedPattern> validPatternsByDef = new LinkedHashMap<>();
    private final Map<PatternSignature, PatternSlotRef> activeSignatureIndex = new LinkedHashMap<>();
    private final List<PatternSlotRef> illegalPatternSlots = new ArrayList<>();
    private int totalStoredPatternCount = 0;
    private int illegalPatternCount = 0;
    private boolean patternsDirty = true;
    private int lastValidatedEpoch = -1;

    // Active crafting tasks
    private final List<ActiveTask> activeTasks = new ArrayList<>();

    // Visual sync
    private VisualState visualState = VisualState.OFFLINE;
    private boolean lastSyncedWallOnline = false;
    private int serverTickCounter = 0;

    public SakuraWonderlandCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAKURA_WONDERLAND_CORE.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.SAKURA_WONDERLAND_CORE.get())
                .setInWorldNode(false)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0)
                .addService(ICraftingProvider.class, this)
                .addService(IStorageWatcherNode.class, this);
        this.actionSource = IActionSource.ofMachine(mainNode::getNode);
    }

    // ==================== Global Revalidation Hooks ====================

    public static void bumpGlobalRevalidationEpoch() {
        GLOBAL_REVALIDATION_EPOCH.incrementAndGet();
    }

    public static void triggerGlobalPatternRevalidation() {
        GLOBAL_REVALIDATION_EPOCH.incrementAndGet();
        for (SakuraWonderlandCoreBlockEntity core : LOADED_CORES) {
            if (core != null && !core.isRemoved() && core.level != null && !core.level.isClientSide) {
                core.revalidateAllStoredPatterns();
            }
        }
    }

    public static void clearLoadedRegistry() {
        LOADED_CORES.clear();
    }

    /**
     * Checks whether {@code pos} lies within the bounding volume of any currently formed Sakura Wonderland
     * in {@code level}. Used by {@link com.sakurarina.sakuramemorial.event.SakuraWonderlandEvents}
     * to block bonemeal / sneak-grow catalysis and randomTick tree growth inside the garden.
     */
    public static boolean isInsideAnyFormedWonderland(net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
        return findFormedWonderlandContaining(level, pos) != null;
    }

    @Nullable
    public static SakuraWonderlandCoreBlockEntity findFormedWonderlandContaining(
            net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
        if (level == null || pos == null || LOADED_CORES.isEmpty()) {
            return null;
        }
        for (SakuraWonderlandCoreBlockEntity core : LOADED_CORES) {
            if (core == null || core.isRemoved() || !core.formed || core.level != level) {
                continue;
            }
            BlockPos cp = core.worldPosition;
            int dx = Math.abs(pos.getX() - cp.getX());
            int dz = Math.abs(pos.getZ() - cp.getZ());
            int dy = pos.getY() - cp.getY();
            if (dx <= 23 && dz <= 23 && dy >= -2 && dy <= 44) {
                return core;
            }
        }
        return null;
    }

    /**
     * Checks whether the physical installed Speed, Parallel, and Thread units all meet
     * {@code minTier} (ignoring temporary Weeping Rime catalysis, matching Permafrost Pantheon).
     */
    public boolean meetsMinPhysicalTier(SakuraWonderlandTier minTier) {
        if (minTier == null || minTier == SakuraWonderlandTier.NONE) {
            return true;
        }
        int need = minTier.rank();
        return this.formed
                && this.speedTier.rank() >= need
                && this.parallelTier.rank() >= need
                && this.threadTier.rank() >= need;
    }

    // ==================== Accessors ====================

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public Direction getFacing() {
        BlockState st = getBlockState();
        return st.hasProperty(SakuraWonderlandCoreBlock.FACING)
                ? st.getValue(SakuraWonderlandCoreBlock.FACING)
                : Direction.NORTH;
    }

    public boolean isFormed() {
        return formed;
    }

    public boolean isGridOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(SakuraWonderlandCoreBlock.ONLINE)
                    && st.getValue(SakuraWonderlandCoreBlock.ONLINE);
        }
        return mainNode.isOnline();
    }

    public VisualState getVisualState() {
        return visualState;
    }

    public SakuraWonderlandTier getSpeedTier() {
        return speedTier;
    }

    public SakuraWonderlandTier getParallelTier() {
        return parallelTier;
    }

    public SakuraWonderlandTier getThreadTier() {
        return threadTier;
    }

    public boolean hasUploadUnit() {
        return hasUploadUnit;
    }

    public boolean isCatalysisEnabled() {
        return catalysisEnabled;
    }

    public void toggleCatalysis() {
        if (com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L) {
            if (this.catalysisEnabled) {
                this.catalysisEnabled = false;
                setChanged();
                syncVisualIfNeeded();
            }
            return;
        }
        this.catalysisEnabled = !this.catalysisEnabled;
        setChanged();
        syncVisualIfNeeded();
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

    public String getTransferModWhitelist() {
        return transferModWhitelist;
    }

    public boolean isTransferInProgress() {
        return transferInProgress && transferTotalCount > 0;
    }

    public int getTransferDoneCount() {
        return transferDoneCount;
    }

    public int getTransferTotalCount() {
        return transferTotalCount;
    }

    public int getTransferPatternsPerTick() {
        return transferPatternsPerTick;
    }

    public void setTransferPatternsPerTick(int rate) {
        this.transferPatternsPerTick = Math.max(1, Math.min(MAX_TRANSFER_PER_TICK, rate));
        setChanged();
    }

    public void setTransferModWhitelist(@Nullable String raw) {
        if (raw == null) {
            this.transferModWhitelist = "";
        } else {
            this.transferModWhitelist = raw.trim();
        }
        setChanged();
    }

    /**
     * Initiates a tick-throttled, pattern-loss-safe batch transfer from whitelisted AE2 {@link appeng.helpers.patternprovider.PatternContainer}s
     * on the same ME network. Scans eligible slots once, queues them, and processes up to {@value #TRANSFER_PATTERNS_PER_TICK}
     * slots per server tick so large networks never freeze and progress is visible in GUI/Jade.
     */
    public void transferPatternsFromNetwork(@Nullable net.minecraft.server.level.ServerPlayer player, @Nullable String whitelistOverride) {
        if (whitelistOverride != null) {
            int sep = whitelistOverride.indexOf('|');
            if (sep >= 0) {
                String ratePart = whitelistOverride.substring(0, sep).trim();
                String wlPart = whitelistOverride.substring(sep + 1);
                try {
                    setTransferPatternsPerTick(Integer.parseInt(ratePart));
                } catch (NumberFormatException ignored) {
                }
                setTransferModWhitelist(wlPart);
            } else {
                setTransferModWhitelist(whitelistOverride);
            }
        }
        if (!formed || level == null || level.isClientSide) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.not_formed", ChatFormatting.RED);
            return;
        }
        if (transferInProgress) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.transfer.already_running", ChatFormatting.YELLOW);
            return;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.transfer.offline", ChatFormatting.RED);
            return;
        }
        java.util.Set<String> allowedMods = new java.util.LinkedHashSet<>();
        for (String token : transferModWhitelist.split("[,;\\s]+")) {
            String trimmed = token.trim().toLowerCase(java.util.Locale.ROOT);
            if (!trimmed.isEmpty()) {
                allowedMods.add(trimmed);
            }
        }
        if (allowedMods.isEmpty()) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.transfer.empty_whitelist", ChatFormatting.YELLOW);
            return;
        }

        transferQueue.clear();
        int skippedDup = 0;
        java.util.Set<SakuraWonderlandPatternHelper.PatternSignature> plannedSigs = new java.util.HashSet<>();

        for (appeng.helpers.patternprovider.PatternContainer container : grid.getMachines(appeng.helpers.patternprovider.PatternContainer.class)) {
            if (!isSafeTransferSource(container, allowedMods)) {
                continue;
            }
            appeng.api.inventories.InternalInventory inv = container.getTerminalPatternInventory();
            if (inv == null) {
                continue;
            }
            for (int i = 0; i < inv.size(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(stack, level);
                if (validated == null) {
                    continue;
                }
                if (hasDuplicateSignature(validated.signature(), null, -1) || !plannedSigs.add(validated.signature())) {
                    skippedDup++;
                    continue;
                }
                // Verify container supports non-destructive simulated extraction matching the exact stack
                ItemStack sim = inv.extractItem(i, 1, true);
                if (sim.isEmpty() || !ItemStack.isSameItemSameComponents(sim, stack)) {
                    continue;
                }
                transferQueue.addLast(new TransferTarget(container, i));
            }
        }

        if (transferQueue.isEmpty()) {
            if (player != null) {
                player.displayClientMessage(Component.translatable(
                        "message.sakuramemorial.wonderland.transfer.none", skippedDup)
                        .withStyle(ChatFormatting.GRAY), false);
            }
            return;
        }

        this.transferInProgress = true;
        this.transferTotalCount = transferQueue.size();
        this.transferDoneCount = 0;
        this.transferMovedCount = 0;
        this.transferSkippedDupCount = skippedDup;
        this.transferInitiatorId = player != null ? player.getUUID() : null;
    }

    private void tickPatternTransfer() {
        if (!transferInProgress || level == null || level.isClientSide) {
            return;
        }
        if (!formed || !isGridOnline()) {
            finishPatternTransfer(false);
            return;
        }
        int processedThisTick = 0;
        int tickLimit = Math.max(1, Math.min(MAX_TRANSFER_PER_TICK, transferPatternsPerTick));
        boolean hitFull = false;
        while (processedThisTick < tickLimit && !transferQueue.isEmpty()) {
            TransferTarget target = transferQueue.pollFirst();
            processedThisTick++;
            transferDoneCount++;
            if (target == null || target.container() == null) {
                continue;
            }
            if (target.container() instanceof BlockEntity be && be.isRemoved()) {
                continue;
            }
            appeng.api.inventories.InternalInventory inv = target.container().getTerminalPatternInventory();
            if (inv == null || target.slot() < 0 || target.slot() >= inv.size()) {
                continue;
            }
            ItemStack preview = inv.getStackInSlot(target.slot());
            if (preview.isEmpty()) {
                continue;
            }
            // Atomic extract-first transaction: never insert before real extraction succeeds,
            // and always roll back (or return to ME / drop safely) on any rejection so zero patterns are ever swallowed.
            ItemStack extracted;
            try {
                extracted = inv.extractItem(target.slot(), 1, false);
            } catch (Throwable t) {
                continue;
            }
            if (extracted.isEmpty()) {
                continue;
            }
            ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(extracted, level);
            if (validated == null) {
                returnPatternSafely(inv, target.slot(), extracted);
                continue;
            }
            if (hasDuplicateSignature(validated.signature(), null, -1)) {
                transferSkippedDupCount++;
                returnPatternSafely(inv, target.slot(), extracted);
                continue;
            }
            if (!insertValidatedPatternIntoFirstFreeSlot(extracted.copyWithCount(1), validated)) {
                returnPatternSafely(inv, target.slot(), extracted);
                hitFull = true;
                break;
            }
            transferMovedCount++;
        }

        if (hitFull || transferQueue.isEmpty()) {
            finishPatternTransfer(hitFull);
        }
    }

    private void returnPatternSafely(appeng.api.inventories.InternalInventory originInv, int originSlot, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack leftover = stack;
        try {
            leftover = originInv.insertItem(originSlot, stack, false);
        } catch (Throwable ignored) {
        }
        if (!leftover.isEmpty()) {
            IGrid grid = mainNode.getGrid();
            if (grid != null && mainNode.isActive()) {
                AEItemKey key = AEItemKey.of(leftover);
                if (key != null) {
                    long inserted = grid.getStorageService().getInventory()
                            .insert(key, leftover.getCount(), Actionable.MODULATE, actionSource);
                    if (inserted >= leftover.getCount()) {
                        return;
                    }
                    leftover = leftover.copyWithCount((int) (leftover.getCount() - inserted));
                }
            }
        }
        if (!leftover.isEmpty() && level != null) {
            net.minecraft.world.Containers.dropItemStack(
                    level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, leftover);
        }
    }

    private void finishPatternTransfer(boolean full) {
        int moved = this.transferMovedCount;
        int dup = this.transferSkippedDupCount;
        java.util.UUID initiator = this.transferInitiatorId;
        this.transferQueue.clear();
        this.transferInProgress = false;
        this.transferDoneCount = 0;
        this.transferTotalCount = 0;
        this.transferMovedCount = 0;
        this.transferSkippedDupCount = 0;
        this.transferInitiatorId = null;

        if (initiator != null && level != null && level.getServer() != null) {
            net.minecraft.server.level.ServerPlayer player = level.getServer().getPlayerList().getPlayer(initiator);
            if (player != null) {
                if (full) {
                    player.displayClientMessage(Component.translatable(
                            "message.sakuramemorial.wonderland.transfer.result_full", moved, dup)
                            .withStyle(ChatFormatting.YELLOW), false);
                } else if (moved > 0) {
                    player.displayClientMessage(Component.translatable(
                            "message.sakuramemorial.wonderland.transfer.result", moved, dup)
                            .withStyle(ChatFormatting.GREEN), false);
                } else {
                    player.displayClientMessage(Component.translatable(
                            "message.sakuramemorial.wonderland.transfer.none", dup)
                            .withStyle(ChatFormatting.GRAY), false);
                }
            }
        }
    }

    private boolean isSafeTransferSource(
            @Nullable appeng.helpers.patternprovider.PatternContainer container,
            java.util.Set<String> allowedMods
    ) {
        if (container == null || container == this
                || container instanceof SakuraWonderlandCoreBlockEntity
                || container instanceof PermafrostPantheonControllerBlockEntity) {
            return false;
        }
        // Skip mirror / virtual / proxy pattern providers (e.g. ae2cs / extendedae_plus MirrorPatternProviderBlockEntity)
        // by both class name and registry path to prevent double-extraction or pattern loss.
        String clsName = container.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        if (clsName.contains("mirror") || clsName.contains("virtual") || clsName.contains("proxy") || clsName.contains("fake")) {
            return false;
        }
        String regPath = resolvePatternContainerPath(container);
        if (regPath != null && (regPath.contains("mirror") || regPath.contains("proxy"))) {
            return false;
        }
        String sourceModId = resolvePatternContainerModId(container);
        return sourceModId != null && allowedMods.contains(sourceModId);
    }

    @Nullable
    private static String resolvePatternContainerPath(appeng.helpers.patternprovider.PatternContainer container) {
        if (container instanceof BlockEntity be) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());
            return id != null ? id.getPath().toLowerCase(java.util.Locale.ROOT) : null;
        }
        if (container instanceof appeng.api.parts.IPart part) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(part.getPartItem().asItem());
            return id != null ? id.getPath().toLowerCase(java.util.Locale.ROOT) : null;
        }
        return null;
    }

    @Nullable
    private static String resolvePatternContainerModId(appeng.helpers.patternprovider.PatternContainer container) {
        if (container instanceof BlockEntity be) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());
            return id != null ? id.getNamespace().toLowerCase(java.util.Locale.ROOT) : null;
        }
        if (container instanceof appeng.api.parts.IPart part) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(part.getPartItem().asItem());
            return id != null ? id.getNamespace().toLowerCase(java.util.Locale.ROOT) : null;
        }
        // Fallback for non-BlockEntity/IPart multiblock hosts via terminal group icon
        try {
            var group = container.getTerminalGroup();
            if (group != null && group.icon() != null) {
                net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(group.icon().getItem());
                if (id != null && !"minecraft".equals(id.getNamespace())) {
                    return id.getNamespace().toLowerCase(java.util.Locale.ROOT);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public BigInteger getMinReservedAeEnergy() {
        return minReservedAeEnergy;
    }

    public void setMinReservedAeEnergy(BigInteger value) {
        this.minReservedAeEnergy = (value != null && value.signum() > 0) ? value : BigInteger.ZERO;
        setChanged();
    }

    public BigInteger getNetworkEnergyStored() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return BigInteger.ZERO;
        }
        return GenesisTierHelper.getNetworkAeEnergyStored(grid);
    }

    public BigInteger getNetworkEnergyMax() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return BigInteger.ZERO;
        }
        return GenesisTierHelper.getNetworkAeEnergyMax(grid);
    }

    public boolean anyTierBenefitsFromCatalysis() {
        return speedTier.canCatalyze() || parallelTier.canCatalyze() || threadTier.canCatalyze();
    }

    private boolean needsCatalysisRimePaymentNow() {
        int interval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisConsumeInterval());
        return catalysisCraftAccumulator <= 0 || catalysisCraftAccumulator >= interval;
    }

    public boolean isCatalysisCurrentlyActive() {
        long rimeCost = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost();
        if (rimeCost <= 0L || !formed || !catalysisEnabled || !anyTierBenefitsFromCatalysis()) {
            return false;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return false;
        }
        if (!needsCatalysisRimePaymentNow()) {
            return true;
        }
        return simulateExtractWeepingRime(grid, rimeCost);
    }

    public long getNetworkWeepingRimeStored() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return 0L;
        }
        return grid.getStorageService().getCachedInventory().get(SakuraMemorialKey.WEEPING_RIME);
    }

    public int getPatternUnitCount() {
        return patternUnitPositions.size();
    }

    public int getTotalPatternCapacity() {
        return patternUnitPositions.size() * SakuraWonderlandUnitBlockEntity.PATTERN_SLOTS;
    }

    public int getTotalStoredPatternCount() {
        return totalStoredPatternCount;
    }

    public int getValidPatternCount() {
        return cachedValidPatterns.size();
    }

    public int getIllegalPatternCount() {
        return illegalPatternCount;
    }

    public int getActiveThreadCount() {
        return activeTasks.size();
    }

    public int getCompletedCraftAccumulator() {
        return completedCraftAccumulator;
    }

    public long getTotalCraftsCompleted() {
        return totalCraftsCompleted;
    }

    public long getTotalSakuraMemorialProduced() {
        return totalSakuraMemorialProduced;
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

    public void onPatternUnitsChanged() {
        this.patternsDirty = true;
        if (level != null && !level.isClientSide && formed) {
            revalidateAllStoredPatterns();
        }
    }

    // ==================== Lifecycle ====================

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, SakuraWonderlandCoreBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            LOADED_CORES.add(this);
            mainNode.create(level, worldPosition);
            performValidation();
            updateCoreAndUnitBlockStates(true);
            updateIdlePowerUsage();
            updateStorageWatcherSubscription();
            if (formed) {
                revalidateAllStoredPatterns();
            }
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED_CORES.remove(this);
        disconnectQuantumLink();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        pendingUploadCandidates.clear();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        LOADED_CORES.remove(this);
        disconnectQuantumLink();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        pendingUploadCandidates.clear();
        mainNode.destroy();
    }

    public void onCoreBroken() {
        LOADED_CORES.remove(this);
        disconnectQuantumLink();
        releaseAnchorChunks();
        MultiblockSpawnGuard.unregister(level, worldPosition);
        unlinkAllFunctionalUnits();
        formed = false;
        cachedValidPatterns.clear();
        validPatternsByDef.clear();
        activeSignatureIndex.clear();
        illegalPatternSlots.clear();
        pendingUploadCandidates.clear();
        updateIdlePowerUsage();
        updateStorageWatcherSubscription();
        ICraftingProvider.requestUpdate(mainNode);
    }

    private void onGridStateChanged() {
        updateCoreAndUnitBlockStates(false);
        updateIdlePowerUsage();
        updateStorageWatcherSubscription();
        ICraftingProvider.requestUpdate(mainNode);
        syncVisualIfNeeded();
        setChanged();
    }

    public void syncQuantumLinkImmediately() {
        if (level == null || level.isClientSide || !formed || linkUnitPos == null || !level.isLoaded(linkUnitPos)) {
            return;
        }
        if (level.getBlockEntity(linkUnitPos) instanceof SakuraWonderlandUnitBlockEntity linkUnit) {
            linkUnit.getQuantumLinkManager().sync(true, mainNode.getNode());
        }
    }

    private void disconnectQuantumLink() {
        if (level != null && !level.isClientSide && linkUnitPos != null && level.isLoaded(linkUnitPos)
                && level.getBlockEntity(linkUnitPos) instanceof SakuraWonderlandUnitBlockEntity linkUnit) {
            linkUnit.disconnectQuantumLink();
        }
    }

    private void releaseAnchorChunks() {
        if (level != null && !level.isClientSide && anchorUnitPos != null && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof SakuraWonderlandUnitBlockEntity anchorUnit) {
            anchorUnit.releaseAllForcedChunks();
        }
    }

    private void updateIdlePowerUsage() {
        if (!formed) {
            mainNode.setIdlePowerUsage(0.0);
            return;
        }
        double power = IDLE_POWER_AE_PER_TICK;
        if (linkUnitPos != null) {
            power += MultiblockQuantumLinkManager.LINK_IDLE_POWER_AE_PER_TICK;
        }
        if (anchorUnitPos != null) {
            power += MultiblockChunkLoadingService.computeAnchorPowerUsage(coveredChunks.size());
        }
        mainNode.setIdlePowerUsage(power);
    }

    // ==================== Chunk-Safe Structure Validation ====================

    private void performValidation() {
        if (level == null || level.isClientSide) {
            return;
        }
        SakuraWonderlandBlueprint.ValidationResult res = SakuraWonderlandBlueprint.validate(level, worldPosition,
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
            boolean patternListChanged = !this.patternUnitPositions.equals(res.patternUnitPositions());
            boolean uploadChanged = this.hasUploadUnit != res.hasUploadUnit();

            this.formed = true;
            MultiblockSpawnGuard.register(level, worldPosition, getFacing(), SakuraWonderlandBlueprint.get());
            BlockPos prevLinkPos = this.linkUnitPos;
            BlockPos prevAnchorPos = this.anchorUnitPos;
            this.lastFailureReason = null;
            this.linkUnitPos = res.linkUnitPos();
            this.anchorUnitPos = res.anchorUnitPos();
            this.coveredChunks = MultiblockChunkLoadingService.computeCoveredChunks(
                    SakuraWonderlandBlueprint.get(), worldPosition, getFacing());
            this.allFunctionalUnitPositions = res.allFunctionalUnitPositions();
            this.patternUnitPositions = res.patternUnitPositions();
            this.speedTier = res.speedTier();
            this.parallelTier = res.parallelTier();
            this.threadTier = res.threadTier();
            this.hasUploadUnit = res.hasUploadUnit();

            if (prevLinkPos != null && !prevLinkPos.equals(this.linkUnitPos)
                    && level.isLoaded(prevLinkPos)
                    && level.getBlockEntity(prevLinkPos) instanceof SakuraWonderlandUnitBlockEntity oldLink) {
                oldLink.disconnectQuantumLink();
            }
            if (prevAnchorPos != null && !prevAnchorPos.equals(this.anchorUnitPos)
                    && level.isLoaded(prevAnchorPos)
                    && level.getBlockEntity(prevAnchorPos) instanceof SakuraWonderlandUnitBlockEntity oldAnchor) {
                oldAnchor.releaseAllForcedChunks();
            }

            linkAllFunctionalUnits();
            syncQuantumLinkImmediately();
            updateCoreAndUnitBlockStates(true);
            updateIdlePowerUsage();
            if (!wasFormed || uploadChanged) {
                updateStorageWatcherSubscription();
            }
            if (!wasFormed || patternListChanged || patternsDirty
                    || lastValidatedEpoch != GLOBAL_REVALIDATION_EPOCH.get()) {
                revalidateAllStoredPatterns();
            }
            syncVisualIfNeeded();
            if (!wasFormed) {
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
            this.patternUnitPositions = List.of();
            this.speedTier = SakuraWonderlandTier.NONE;
            this.parallelTier = SakuraWonderlandTier.NONE;
            this.threadTier = SakuraWonderlandTier.NONE;
            this.hasUploadUnit = false;

            cachedValidPatterns.clear();
            validPatternsByDef.clear();
            activeSignatureIndex.clear();
            illegalPatternSlots.clear();
            totalStoredPatternCount = 0;
            illegalPatternCount = 0;
            pendingUploadCandidates.clear();

            updateIdlePowerUsage();
            updateStorageWatcherSubscription();
            ICraftingProvider.requestUpdate(mainNode);
            updateCoreAndUnitBlockStates(true);
            setVisualState(VisualState.OFFLINE);
            if (wasFormed) {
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
            if (level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
                unit.setCorePos(worldPosition);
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
            if (level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
                if (worldPosition.equals(unit.getCorePos())) {
                    unit.setCorePos(null);
                }
                unit.setOnlineState(false);
            }
        }
        lastSyncedWallOnline = false;
    }

    private void updateCoreAndUnitBlockStates(boolean forceUnits) {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean online = formed && isGridOnline();
        BlockState cur = getBlockState();
        BlockState next = cur;
        if (next.hasProperty(SakuraWonderlandCoreBlock.FORMED)
                && next.getValue(SakuraWonderlandCoreBlock.FORMED) != formed) {
            next = next.setValue(SakuraWonderlandCoreBlock.FORMED, formed);
        }
        if (next.hasProperty(SakuraWonderlandCoreBlock.ONLINE)
                && next.getValue(SakuraWonderlandCoreBlock.ONLINE) != online) {
            next = next.setValue(SakuraWonderlandCoreBlock.ONLINE, online);
        }
        if (next != cur) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }

        if (formed && (forceUnits || online != lastSyncedWallOnline)) {
            for (BlockPos pos : allFunctionalUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
                    unit.setOnlineState(online);
                }
            }
            lastSyncedWallOnline = online;
        }
    }

    // ==================== Pattern Validation, Deduplication & Illegal Clearing
    // ====================

    /**
     * Checks whether any stored pattern inside Wonderland already has the exact
     * same input/output
     * signature as {@code signature} (optionally excluding
     * {@code ignoreUnitPos, ignoreSlot}).
     */
    public boolean hasDuplicateSignature(
            PatternSignature signature,
            @Nullable BlockPos ignoreUnitPos,
            int ignoreSlot) {
        if (signature == null) {
            return false;
        }
        if (patternsDirty) {
            revalidateAllStoredPatterns();
        }
        PatternSlotRef existing = activeSignatureIndex.get(signature);
        if (existing == null) {
            return false;
        }
        return ignoreUnitPos == null
                || !existing.unitPos().equals(ignoreUnitPos)
                || existing.slot() != ignoreSlot;
    }

    /**
     * Full legality &amp; deduplication scan across all installed Pattern Units.
     * Quarantine guarantee: any pattern failing
     * {@link SakuraWonderlandPatternHelper#decodeAndValidate}
     * is marked illegal, excluded from {@link #getAvailablePatterns()}, and barred
     * from T6 direct execution.
     */
    public void revalidateAllStoredPatterns() {
        cachedValidPatterns.clear();
        validPatternsByDef.clear();
        activeSignatureIndex.clear();
        illegalPatternSlots.clear();
        totalStoredPatternCount = 0;
        illegalPatternCount = 0;
        lastValidatedEpoch = GLOBAL_REVALIDATION_EPOCH.get();

        if (level != null && !level.isClientSide && formed) {
            for (BlockPos pos : patternUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (!(level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit)) {
                    continue;
                }
                InternalInventory inv = unit.getPatternInventory();
                if (inv == null) {
                    continue;
                }
                unit.clearAllIllegalFlags();

                for (int slot = 0; slot < inv.size(); slot++) {
                    ItemStack stack = inv.getStackInSlot(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    totalStoredPatternCount++;
                    ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(stack, level);
                    if (validated == null) {
                        unit.setSlotIllegal(slot, true);
                        illegalPatternSlots.add(new PatternSlotRef(pos, slot));
                        illegalPatternCount++;
                        continue;
                    }
                    // Register in deduplication index & legal AE2 provider list
                    PatternSlotRef ref = new PatternSlotRef(pos, slot);
                    if (!activeSignatureIndex.containsKey(validated.signature())) {
                        activeSignatureIndex.put(validated.signature(), ref);
                        AEItemKey def = validated.pattern().getDefinition();
                        if (!validPatternsByDef.containsKey(def)) {
                            validPatternsByDef.put(def, validated.pattern());
                            cachedValidPatterns.add(validated.pattern());
                        }
                    }
                }
            }
        }

        patternsDirty = false;
        ICraftingProvider.requestUpdate(mainNode);
    }

    /**
     * Extracts ALL illegal patterns from every installed Pattern Unit, places them
     * into the player's
     * inventory (dropping overflow at the player's feet), and immediately refreshes
     * AE2's pattern cache.
     */
    public int clearIllegalPatterns(ServerPlayer player) {
        if (level == null || level.isClientSide || !formed) {
            return 0;
        }
        revalidateAllStoredPatterns();
        if (illegalPatternSlots.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.no_illegal_patterns")
                            .withStyle(ChatFormatting.GREEN),
                    true);
            return 0;
        }

        int removed = 0;
        for (PatternSlotRef ref : List.copyOf(illegalPatternSlots)) {
            if (!level.isLoaded(ref.unitPos())) {
                continue;
            }
            if (!(level.getBlockEntity(ref.unitPos()) instanceof SakuraWonderlandUnitBlockEntity unit)) {
                continue;
            }
            InternalInventory inv = unit.getPatternInventory();
            if (inv == null) {
                continue;
            }
            ItemStack illegalStack = inv.getStackInSlot(ref.slot());
            if (illegalStack.isEmpty()) {
                continue;
            }
            ItemStack extracted = illegalStack.copy();
            unit.setPatternDirect(ref.slot(), ItemStack.EMPTY);
            unit.setSlotIllegal(ref.slot(), false);
            removed++;

            if (!player.getInventory().add(extracted) && !extracted.isEmpty()) {
                Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), extracted);
            }
        }

        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        revalidateAllStoredPatterns();
        setChanged();

        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.cleared_illegal_patterns", removed)
                        .withStyle(ChatFormatting.AQUA),
                true);
        return removed;
    }

    /**
     * Deposits a single encoded molecular pattern from a manual player action in
     * the Core UI into the first
     * free Pattern Unit slot, enforcing full validation and exact input/output
     * deduplication.
     */
    public DepositResult tryDepositPatternManual(ItemStack stack, @Nullable Player player) {
        if (!formed || level == null || level.isClientSide) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.not_formed", ChatFormatting.RED);
            return DepositResult.NOT_FORMED;
        }
        ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(stack, level);
        if (validated == null) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.invalid_pattern", ChatFormatting.RED);
            return DepositResult.INVALID_PATTERN;
        }
        if (hasDuplicateSignature(validated.signature(), null, -1)) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.duplicate_pattern", ChatFormatting.YELLOW);
            return DepositResult.DUPLICATE;
        }
        if (!insertValidatedPatternIntoFirstFreeSlot(stack.copyWithCount(1), validated)) {
            sendPlayerHint(player, "message.sakuramemorial.wonderland.pattern_units_full", ChatFormatting.RED);
            return DepositResult.NO_SPACE;
        }
        sendPlayerHint(player, "message.sakuramemorial.wonderland.pattern_deposited", ChatFormatting.GREEN);
        return DepositResult.SUCCESS;
    }

    public record UploadPlacement(
            UploadResult result,
            @Nullable BlockPos unitPos,
            int unitFree,
            int totalFree
    ) {
        public static UploadPlacement of(UploadResult result) {
            return new UploadPlacement(result, null, 0, 0);
        }
    }

    public UploadResult uploadPatternFromStack(ItemStack stack) {
        return uploadPatternWithPlacement(stack).result();
    }

    public UploadPlacement uploadPatternWithPlacement(ItemStack stack) {
        if (!formed || level == null || level.isClientSide || !mainNode.isActive()) {
            return UploadPlacement.of(UploadResult.OFFLINE);
        }
        if (!hasUploadUnit) {
            return UploadPlacement.of(UploadResult.NO_UPLOAD_UNIT);
        }
        ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(stack, level);
        if (validated == null) {
            return UploadPlacement.of(UploadResult.INVALID);
        }
        if (hasDuplicateSignature(validated.signature(), null, -1)) {
            return UploadPlacement.of(UploadResult.DUPLICATE);
        }
        BlockPos placedPos = insertValidatedPatternIntoFirstFreeSlotWithPos(stack.copyWithCount(1), validated);
        if (placedPos == null) {
            return UploadPlacement.of(UploadResult.FULL);
        }
        int unitFree = 0;
        int totalFree = 0;
        for (BlockPos pos : patternUnitPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity u
                    && u.getPatternInventory() != null) {
                InternalInventory inv = u.getPatternInventory();
                int free = 0;
                for (int i = 0; i < inv.size(); i++) {
                    if (inv.getStackInSlot(i).isEmpty()) {
                        free++;
                    }
                }
                totalFree += free;
                if (pos.equals(placedPos)) {
                    unitFree = free;
                }
            }
        }
        return new UploadPlacement(UploadResult.SUCCESS, placedPos, unitFree, totalFree);
    }

    private boolean insertValidatedPatternIntoFirstFreeSlot(ItemStack singlePattern, ValidatedPattern validated) {
        return insertValidatedPatternIntoFirstFreeSlotWithPos(singlePattern, validated) != null;
    }

    @Nullable
    private BlockPos insertValidatedPatternIntoFirstFreeSlotWithPos(ItemStack singlePattern, ValidatedPattern validated) {
        if (level == null || !formed) {
            return null;
        }
        for (BlockPos pos : patternUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit)) {
                continue;
            }
            int freeSlot = unit.findFirstEmptyPatternSlot();
            if (freeSlot < 0) {
                continue;
            }
            unit.setPatternDirect(freeSlot, singlePattern);
            // Update local caches immediately for O(1) subsequent dedup checks
            PatternSlotRef ref = new PatternSlotRef(pos, freeSlot);
            activeSignatureIndex.put(validated.signature(), ref);
            AEItemKey def = validated.pattern().getDefinition();
            if (!validPatternsByDef.containsKey(def)) {
                validPatternsByDef.put(def, validated.pattern());
                cachedValidPatterns.add(validated.pattern());
            }
            totalStoredPatternCount++;
            ICraftingProvider.requestUpdate(mainNode);
            setChanged();
            return pos.immutable();
        }
        return null;
    }

    private static void sendPlayerHint(@Nullable Player player, String key, ChatFormatting color) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(key).withStyle(color), true);
        }
    }

    // ==================== Event-Driven Upload Unit (IStorageWatcherNode)
    // ====================

    private void updateStorageWatcherSubscription() {
        if (storageWatcher == null) {
            return;
        }
        storageWatcher.reset();
        if (formed && hasUploadUnit && mainNode.isActive()) {
            // AE2 fires onStackChange ONLY when a stack's stored quantity changes — zero
            // per-tick full-network scanning!
            storageWatcher.setWatchAll(true);
        } else {
            pendingUploadCandidates.clear();
        }
    }

    @Override
    public void updateWatcher(IStackWatcher newWatcher) {
        this.storageWatcher = newWatcher;
        updateStorageWatcherSubscription();
    }

    @Override
    public void onStackChange(AEKey what, long amount) {
        if (!formed || !hasUploadUnit || level == null || level.isClientSide || amount <= 0L) {
            return;
        }
        if (what instanceof AEItemKey itemKey && itemKey.hasComponents()) {
            // Enqueue candidate and process cleanly on the next serverTick to avoid
            // mutating MEStorage during StorageService iteration
            pendingUploadCandidates.add(itemKey);
        }
    }

    private void drainPendingUploadCandidates() {
        if (pendingUploadCandidates.isEmpty()) {
            return;
        }
        if (!formed || !hasUploadUnit || level == null || !mainNode.isActive()) {
            pendingUploadCandidates.clear();
            return;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            pendingUploadCandidates.clear();
            return;
        }

        List<AEItemKey> batch = new ArrayList<>(pendingUploadCandidates);
        pendingUploadCandidates.clear();
        MEStorage meStorage = grid.getStorageService().getInventory();

        for (AEItemKey candidate : batch) {
            // Quick capacity check before decoding
            if (totalStoredPatternCount >= getTotalPatternCapacity()) {
                break;
            }
            ItemStack probe = candidate.toStack(1);
            ValidatedPattern validated = SakuraWonderlandPatternHelper.decodeAndValidate(probe, level);
            if (validated == null) {
                continue;
            }
            if (hasDuplicateSignature(validated.signature(), null, -1)) {
                continue;
            }
            // Verify target free slot exists before extracting from ME
            SakuraWonderlandUnitBlockEntity targetUnit = null;
            int targetSlot = -1;
            for (BlockPos pos : patternUnitPositions) {
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
                    int free = unit.findFirstEmptyPatternSlot();
                    if (free >= 0) {
                        targetUnit = unit;
                        targetSlot = free;
                        break;
                    }
                }
            }
            if (targetUnit == null || targetSlot < 0) {
                break;
            }

            long simulated = meStorage.extract(candidate, 1L, Actionable.SIMULATE, actionSource);
            if (simulated < 1L) {
                continue;
            }
            long extracted = meStorage.extract(candidate, 1L, Actionable.MODULATE, actionSource);
            if (extracted < 1L) {
                continue;
            }

            if (!targetUnit.setPatternDirect(targetSlot, probe)) {
                // Rollback safely if slot insertion somehow failed
                meStorage.insert(candidate, extracted, Actionable.MODULATE, actionSource);
                continue;
            }
            PatternSlotRef ref = new PatternSlotRef(targetUnit.getBlockPos(), targetSlot);
            activeSignatureIndex.put(validated.signature(), ref);
            AEItemKey def = validated.pattern().getDefinition();
            if (!validPatternsByDef.containsKey(def)) {
                validPatternsByDef.put(def, validated.pattern());
                cachedValidPatterns.add(validated.pattern());
            }
            totalStoredPatternCount++;
            ICraftingProvider.requestUpdate(mainNode);
            setChanged();
        }
    }

    // ==================== AE2 ICraftingProvider ====================

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        if (!formed) {
            return List.of();
        }
        if (patternsDirty || lastValidatedEpoch != GLOBAL_REVALIDATION_EPOCH.get()) {
            revalidateAllStoredPatterns();
        }
        return cachedValidPatterns;
    }

    @Override
    public boolean isBusy() {
        if (!formed || !mainNode.isActive()) {
            return true;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return true;
        }

        long rimeCost = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost();
        boolean canCatalyze = rimeCost > 0L && catalysisEnabled && anyTierBenefitsFromCatalysis()
                && (!needsCatalysisRimePaymentNow() || simulateExtractWeepingRime(grid, rimeCost));
        long effectiveMaxThreads = canCatalyze ? threadTier.catalyzed().maxThreads() : threadTier.maxThreads();
        if ((long) activeTasks.size() < effectiveMaxThreads) {
            return false;
        }

        // Allow coalescing into freshly queued threads within their parallel limit
        for (ActiveTask t : activeTasks) {
            boolean unlimitedPar = t.maxParallel.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0;
            if (!t.waitingForOutputSpace && t.progressTicks == 0
                    && (unlimitedPar || t.parallelCount.compareTo(t.maxParallel) < 0)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (!formed || level == null || !mainNode.isActive() || patternDetails == null) {
            return false;
        }
        if (patternsDirty || lastValidatedEpoch != GLOBAL_REVALIDATION_EPOCH.get()) {
            revalidateAllStoredPatterns();
        }

        // Strict legality check: illegal patterns are NEVER present in
        // validPatternsByDef
        AEItemKey patDef = patternDetails.getDefinition();
        IMolecularAssemblerSupportedPattern validated = validPatternsByDef.get(patDef);
        if (validated == null) {
            return false;
        }

        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }

        // Enforce minimum reserved AE floor (only excess energy may be consumed)
        BigInteger requiredAe = BigInteger.valueOf((long) Math.ceil(CRAFT_ENERGY_COST_AE));
        if (getNetworkEnergyStored().subtract(minReservedAeEnergy).compareTo(requiredAe) < 0) {
            return false;
        }

        IEnergyService energyService = grid.getEnergyService();
        if (energyService.extractAEPower(CRAFT_ENERGY_COST_AE, Actionable.SIMULATE,
                PowerMultiplier.CONFIG) < CRAFT_ENERGY_COST_AE - 0.01) {
            return false;
        }

        // T6 Fathomless or T7 Genesis Speed Unit executes direct
        // deduct-input/emit-output bypass!
        // T5 Speed boosted to 1t via Weeping Rime Catalysis strictly executes standard
        // simulation.
        boolean isGenesisSpeed = (this.speedTier == SakuraWonderlandTier.GENESIS);
        boolean useDirectBypass = isGenesisSpeed || (this.speedTier == SakuraWonderlandTier.FATHOMLESS);

        // 1. Try coalescing into an active thread at tick 0 for the exact same pattern
        // (up to task.maxParallel)
        if (!isGenesisSpeed) {
            for (ActiveTask existing : activeTasks) {
                boolean unlimitedPar = existing.maxParallel.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0;
                if (!existing.waitingForOutputSpace
                        && existing.progressTicks == 0
                        && patDef.equals(existing.patternDefinition)
                        && (unlimitedPar || existing.parallelCount.compareTo(existing.maxParallel) < 0)) {
                    List<GenericStack> rawOutputs = useDirectBypass
                            ? SakuraWonderlandPatternHelper.executeFathomlessDirectCraft(validated, inputHolder)
                            : SakuraWonderlandPatternHelper.simulateStandardCraft(validated, inputHolder, level);
                    if (rawOutputs == null || rawOutputs.isEmpty()) {
                        return false;
                    }
                    energyService.extractAEPower(CRAFT_ENERGY_COST_AE, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    existing.parallelCount = existing.parallelCount.add(BigInteger.ONE);
                    existing.mergeOutputs(toBigOutputs(rawOutputs, false));
                    setChanged();
                    return true;
                }
            }
        }

        // 2. Allocate a new thread execution; evaluate Weeping Rime Catalysis (T0..T5
        // only; T6/T7 never consume Rime)
        long rimeCost = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost();
        int catalysisInterval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisConsumeInterval());
        boolean needsCatalysis = rimeCost > 0L && catalysisEnabled && anyTierBenefitsFromCatalysis();
        boolean needsRimePayment = needsCatalysisRimePaymentNow();
        boolean canCatalyze = needsCatalysis && (!needsRimePayment || simulateExtractWeepingRime(grid, rimeCost));
        long allowedThreads = canCatalyze ? threadTier.catalyzed().maxThreads() : threadTier.maxThreads();
        if (!isGenesisSpeed && (long) activeTasks.size() >= allowedThreads) {
            return false;
        }

        // Execute craft first so failed simulations consume zero AE and zero Weeping
        // Rime
        List<GenericStack> rawOutputs = useDirectBypass
                ? SakuraWonderlandPatternHelper.executeFathomlessDirectCraft(validated, inputHolder)
                : SakuraWonderlandPatternHelper.simulateStandardCraft(validated, inputHolder, level);
        if (rawOutputs == null || rawOutputs.isEmpty()) {
            return false;
        }

        energyService.extractAEPower(CRAFT_ENERGY_COST_AE, Actionable.MODULATE, PowerMultiplier.CONFIG);

        boolean appliedCatalysis = false;
        if (canCatalyze) {
            if (!needsRimePayment) {
                appliedCatalysis = true;
                catalysisCraftAccumulator = (catalysisCraftAccumulator + 1) % catalysisInterval;
            } else {
                MEStorage meStorage = grid.getStorageService().getInventory();
                long taken = meStorage.extract(SakuraMemorialKey.WEEPING_RIME, rimeCost, Actionable.MODULATE,
                        actionSource);
                if (taken >= rimeCost) {
                    appliedCatalysis = true;
                    catalysisCraftAccumulator = (catalysisInterval <= 1) ? 0 : 1;
                } else if (taken > 0L) {
                    // Return partial extraction safely and fall back to base tier
                    meStorage.insert(SakuraMemorialKey.WEEPING_RIME, taken, Actionable.MODULATE, actionSource);
                }
            }
        }

        int craftTicks = appliedCatalysis ? speedTier.catalyzed().craftTicks() : speedTier.craftTicks();
        BigInteger taskMaxParallel = appliedCatalysis ? parallelTier.catalyzed().maxParallelBig()
                : parallelTier.maxParallelBig();
        List<BigGenericStack> outputs = toBigOutputs(rawOutputs, isGenesisSpeed);

        GenericStack primary = validated.getPrimaryOutput();
        ItemStack icon = PermafrostPantheonRecipeResolver.iconForKey(primary.what());
        String displayName = primary.what().getDisplayName().getString();
        ActiveTask task = new ActiveTask(
                patDef,
                icon,
                displayName,
                BigInteger.ONE,
                taskMaxParallel,
                craftTicks,
                appliedCatalysis,
                outputs);

        // Genesis Speed Unit (0t): skip processing delay and inject immediately (queue
        // overflow safely if AE full)
        if (isGenesisSpeed) {
            if (deliverTaskOutputsToAeNetwork(task)) {
                onTaskCompleted(task.parallelCount);
                setChanged();
                return true;
            }
            task.waitingForOutputSpace = true;
        }

        activeTasks.add(task);
        setChanged();
        return true;
    }

    /**
     * Pushes a batched crafting execution where {@code reusableCatalysts} (e.g. Mystical Agriculture Master Infusion
     * Crystal) are NOT consumed and keep identical components. Executes up to this Wonderland's parallel unit cap in
     * a single thread, multiplying normal outputs by the accepted batch while strictly returning only 1× of each
     * reusable catalyst to prevent duplication.
     *
     * @return accepted batch count in {@code [0, requestedBatch]}
     */
    public long pushPatternReusableCatalystBatch(
            IPatternDetails patternDetails,
            KeyCounter[] singleInputHolder,
            long requestedBatch,
            Set<AEKey> reusableCatalysts
    ) {
        if (requestedBatch <= 0L) {
            return 0L;
        }
        return GenesisTierHelper.clampToPositiveLong(
                pushPatternBigBatch(patternDetails, singleInputHolder, BigInteger.valueOf(requestedBatch), reusableCatalysts));
    }

    /**
     * Arbitrary-precision {@link BigInteger} batch push for Somnium Planisphere Genesis orders
     * (supporting both normal patterns and non-consumed reusable-catalyst patterns up to this
     * Wonderland's {@link BigInteger} parallel unit limit, e.g. {@code 1e32} in a single tick).
     */
    public BigInteger pushPatternBigBatch(
            IPatternDetails patternDetails,
            KeyCounter[] singleInputHolder,
            BigInteger requestedBatch,
            Set<AEKey> reusableCatalysts
    ) {
        if (!formed || level == null || !mainNode.isActive() || patternDetails == null
                || requestedBatch == null || requestedBatch.signum() <= 0) {
            return BigInteger.ZERO;
        }
        if (patternsDirty || lastValidatedEpoch != GLOBAL_REVALIDATION_EPOCH.get()) {
            revalidateAllStoredPatterns();
        }
        AEItemKey patDef = patternDetails.getDefinition();
        IMolecularAssemblerSupportedPattern validated = validPatternsByDef.get(patDef);
        if (validated == null) {
            return BigInteger.ZERO;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return BigInteger.ZERO;
        }

        boolean isGenesisSpeed = (this.speedTier == SakuraWonderlandTier.GENESIS);
        boolean useDirectBypass = isGenesisSpeed || (this.speedTier == SakuraWonderlandTier.FATHOMLESS);

        long rimeCost = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost();
        int catalysisInterval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisConsumeInterval());
        boolean needsCatalysis = rimeCost > 0L && catalysisEnabled && anyTierBenefitsFromCatalysis();
        boolean needsRimePayment = needsCatalysisRimePaymentNow();
        boolean canCatalyze = needsCatalysis && (!needsRimePayment || simulateExtractWeepingRime(grid, rimeCost));
        long allowedThreads = canCatalyze ? threadTier.catalyzed().maxThreads() : threadTier.maxThreads();
        if (!isGenesisSpeed && (long) activeTasks.size() >= allowedThreads) {
            return BigInteger.ZERO;
        }

        SakuraWonderlandTier effParallelTier = canCatalyze ? parallelTier.catalyzed() : parallelTier;
        BigInteger batch = (effParallelTier == SakuraWonderlandTier.GENESIS)
                ? requestedBatch
                : requestedBatch.min(effParallelTier.maxParallelBig().max(BigInteger.ONE));

        boolean infiniteAe = GenesisTierHelper.hasInfiniteAePower(grid);
        IEnergyService energyService = grid.getEnergyService();
        double totalEnergy = 0.0;
        if (!infiniteAe) {
            BigInteger availAboveFloor = getNetworkEnergyStored().subtract(minReservedAeEnergy);
            if (availAboveFloor.signum() <= 0) {
                return BigInteger.ZERO;
            }
            boolean isBigIntScale = batch.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0;
            if (isBigIntScale && isGenesisSpeed) {
                totalEnergy = Math.min(CRAFT_ENERGY_COST_AE * 1_000_000.0, availAboveFloor.doubleValue());
                double simEnergy = energyService.extractAEPower(totalEnergy, Actionable.SIMULATE, PowerMultiplier.CONFIG);
                if (simEnergy < CRAFT_ENERGY_COST_AE - 0.01) {
                    return BigInteger.ZERO;
                }
                totalEnergy = simEnergy;
            } else {
                long perCraftCeil = Math.max(1L, (long) Math.ceil(CRAFT_ENERGY_COST_AE));
                BigInteger maxByFloor = availAboveFloor.divide(BigInteger.valueOf(perCraftCeil));
                batch = batch.min(maxByFloor);
                if (batch.signum() <= 0) {
                    return BigInteger.ZERO;
                }
                totalEnergy = CRAFT_ENERGY_COST_AE * batch.doubleValue();
                if (!Double.isFinite(totalEnergy)) {
                    totalEnergy = Double.MAX_VALUE / 4.0;
                }
                double simEnergy = energyService.extractAEPower(totalEnergy, Actionable.SIMULATE, PowerMultiplier.CONFIG);
                if (simEnergy < totalEnergy - 0.01) {
                    long affordable = (long) Math.floor((simEnergy + 0.01) / CRAFT_ENERGY_COST_AE);
                    if (affordable <= 0L) {
                        return BigInteger.ZERO;
                    }
                    batch = batch.min(BigInteger.valueOf(affordable));
                    totalEnergy = CRAFT_ENERGY_COST_AE * batch.doubleValue();
                }
            }
        }

        List<GenericStack> rawOutputs = useDirectBypass
                ? SakuraWonderlandPatternHelper.executeFathomlessDirectCraft(validated, singleInputHolder)
                : SakuraWonderlandPatternHelper.simulateStandardCraft(validated, singleInputHolder, level);
        if (rawOutputs == null || rawOutputs.isEmpty()) {
            return BigInteger.ZERO;
        }

        energyService.extractAEPower(totalEnergy, Actionable.MODULATE, PowerMultiplier.CONFIG);

        boolean appliedCatalysis = false;
        if (canCatalyze) {
            if (!needsRimePayment) {
                appliedCatalysis = true;
                catalysisCraftAccumulator = (catalysisCraftAccumulator + 1) % catalysisInterval;
            } else {
                MEStorage meStorage = grid.getStorageService().getInventory();
                long taken = meStorage.extract(SakuraMemorialKey.WEEPING_RIME, rimeCost, Actionable.MODULATE,
                        actionSource);
                if (taken >= rimeCost) {
                    appliedCatalysis = true;
                    catalysisCraftAccumulator = (catalysisInterval <= 1) ? 0 : 1;
                } else if (taken > 0L) {
                    meStorage.insert(SakuraMemorialKey.WEEPING_RIME, taken, Actionable.MODULATE, actionSource);
                }
            }
        }

        int craftTicks = appliedCatalysis ? speedTier.catalyzed().craftTicks() : speedTier.craftTicks();
        SakuraWonderlandTier finalParallelTier = appliedCatalysis ? parallelTier.catalyzed() : parallelTier;
        BigInteger finalMaxParallel = finalParallelTier.maxParallelBig();
        if (finalParallelTier != SakuraWonderlandTier.GENESIS) {
            batch = batch.min(finalMaxParallel.max(BigInteger.ONE));
        }

        Set<AEKey> safeCatalysts = reusableCatalysts != null ? reusableCatalysts : Set.of();
        List<BigGenericStack> outputs = toBigOutputsForReusableCatalystBatch(
                rawOutputs, batch, safeCatalysts, isGenesisSpeed);

        GenericStack primary = validated.getPrimaryOutput();
        ItemStack icon = PermafrostPantheonRecipeResolver.iconForKey(primary.what());
        String displayName = primary.what().getDisplayName().getString();
        ActiveTask task = new ActiveTask(
                patDef,
                icon,
                displayName,
                batch,
                finalMaxParallel,
                craftTicks,
                appliedCatalysis,
                outputs);

        if (isGenesisSpeed) {
            if (deliverTaskOutputsToAeNetwork(task)) {
                onTaskCompleted(task.parallelCount);
                setChanged();
                return batch;
            }
            task.waitingForOutputSpace = true;
        }

        activeTasks.add(task);
        setChanged();
        return batch;
    }

    private static List<BigGenericStack> toBigOutputsForReusableCatalystBatch(
            List<GenericStack> raw,
            BigInteger batchBig,
            Set<AEKey> reusableCatalysts,
            boolean applyGenesisMultiplier
    ) {
        List<BigGenericStack> out = new ArrayList<>(raw.size());
        for (GenericStack gs : raw) {
            if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                continue;
            }
            // Reusable catalysts are NEVER multiplied by batch or Genesis multiplier (strict anti-dupe)
            if (reusableCatalysts != null && reusableCatalysts.contains(gs.what())) {
                out.add(new BigGenericStack(gs.what(), BigInteger.valueOf(gs.amount())));
                continue;
            }
            BigInteger unitAmt = applyGenesisMultiplier
                    ? GenesisTierHelper.applyGenesisSpeedMultiplier(gs.what(), gs.amount())
                    : BigInteger.valueOf(gs.amount());
            BigInteger amt = unitAmt.multiply(batchBig);
            if (amt.signum() > 0) {
                out.add(new BigGenericStack(gs.what(), amt));
            }
        }
        return out;
    }

    private static List<BigGenericStack> toBigOutputs(List<GenericStack> raw, boolean applyGenesisMultiplier) {
        List<BigGenericStack> out = new ArrayList<>(raw.size());
        for (GenericStack gs : raw) {
            if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                continue;
            }
            BigInteger amt = applyGenesisMultiplier
                    ? GenesisTierHelper.applyGenesisSpeedMultiplier(gs.what(), gs.amount())
                    : BigInteger.valueOf(gs.amount());
            if (amt.signum() > 0) {
                out.add(new BigGenericStack(gs.what(), amt));
            }
        }
        return out;
    }

    private boolean simulateExtractWeepingRime(IGrid grid, long amount) {
        if (amount <= 0L) {
            return true;
        }
        MEStorage storage = grid.getStorageService().getInventory();
        return storage.extract(SakuraMemorialKey.WEEPING_RIME, amount, Actionable.SIMULATE, actionSource) >= amount;
    }

    // ==================== AE2 PatternContainer (Pattern Access Terminal)
    // ====================

    @Nullable
    @Override
    public IGrid getGrid() {
        return mainNode.getGrid();
    }

    @Override
    public boolean isVisibleInTerminal() {
        return formed && !patternUnitPositions.isEmpty();
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        List<InternalInventory> children = new ArrayList<>(patternUnitPositions.size());
        if (level != null && formed) {
            for (BlockPos pos : patternUnitPositions) {
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit
                        && unit.getPatternInventory() != null) {
                    children.add(unit.getPatternInventory());
                }
            }
        }
        if (children.isEmpty()) {
            return InternalInventory.empty();
        }
        return new CompositeInternalInventory(children);
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        int unitCount = patternUnitPositions.size();
        int totalSlots = getTotalPatternCapacity();
        return new PatternContainerGroup(
                AEItemKey.of(ModBlocks.SAKURA_WONDERLAND_CORE.get()),
                getDisplayName(),
                List.of(Component.translatable("gui.sakuramemorial.wonderland.terminal_slots", unitCount, totalSlots)));
    }

    // ==================== Server & Client Tick ====================

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        serverTickCounter++;

        // 1. Periodic / dirty structure validation
        if (validationDirty || ticksUntilValidation <= 0) {
            performValidation();
        } else {
            ticksUntilValidation--;
        }

        if (!formed) {
            setVisualState(VisualState.OFFLINE);
            return;
        }

        // 2. Check global login/reload revalidation epoch
        if (patternsDirty || lastValidatedEpoch != GLOBAL_REVALIDATION_EPOCH.get()) {
            revalidateAllStoredPatterns();
        }

        updateCoreAndUnitBlockStates(false);

        if (level.getGameTime() % 20L == 0L) {
            syncQuantumLinkImmediately();
        }
        if (anchorUnitPos != null && level instanceof ServerLevel serverLevel && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof SakuraWonderlandUnitBlockEntity anchorUnit) {
            anchorUnit.syncAnchorChunks(serverLevel, true, isGridOnline(), coveredChunks);
        }

        // 3. Process event-driven Upload Unit candidates (O(1) no-op when empty)
        if (hasUploadUnit && !pendingUploadCandidates.isEmpty()) {
            drainPendingUploadCandidates();
        }
        // 3b. Process tick-throttled whitelisted pattern transfer queue
        if (transferInProgress) {
            tickPatternTransfer();
        }

        // 4. Advance active tasks & deliver completed outputs to ME network
        boolean anyActive = false;
        boolean anyCatalyzed = false;
        boolean changed = false;

        Iterator<ActiveTask> it = activeTasks.iterator();
        while (it.hasNext()) {
            ActiveTask task = it.next();
            if (task.catalyzed) {
                anyCatalyzed = true;
            }
            if (task.progressTicks < task.totalTicks) {
                task.progressTicks++;
                anyActive = true;
                changed = true;
            }
            if (task.progressTicks >= task.totalTicks) {
                if (deliverTaskOutputsToAeNetwork(task)) {
                    onTaskCompleted(task.parallelCount);
                    it.remove();
                    changed = true;
                } else {
                    task.waitingForOutputSpace = true;
                    anyActive = true;
                }
            }
        }

        syncVisualState(anyActive, anyCatalyzed);
        if (changed || serverTickCounter % 40 == 0) {
            setChanged();
        }
    }

    private boolean deliverTaskOutputsToAeNetwork(ActiveTask task) {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return false;
        }
        MEStorage meStorage = grid.getStorageService().getInventory();
        boolean allDelivered = true;

        for (int i = task.pendingOutputs.size() - 1; i >= 0; i--) {
            BigGenericStack gs = task.pendingOutputs.get(i);
            if (gs == null || gs.amount().signum() <= 0) {
                task.pendingOutputs.remove(i);
                continue;
            }
            BigInteger remaining = insertIntoCpusThenMeBigInt(grid, meStorage, gs.what(), gs.amount());
            if (remaining.signum() <= 0) {
                task.pendingOutputs.remove(i);
            } else {
                task.pendingOutputs.set(i, new BigGenericStack(gs.what(), remaining));
                allDelivered = false;
            }
        }
        return allDelivered;
    }

    private BigInteger insertIntoCpusThenMeBigInt(
            IGrid grid,
            MEStorage meStorage,
            AEKey what,
            BigInteger amount) {
        if (amount == null || amount.signum() <= 0 || what == null) {
            return BigInteger.ZERO;
        }
        BigInteger rem = amount;
        if (grid != null) {
            // 1. O(1) BigInteger direct delivery into Somnium Planisphere sub-CPUs
            for (var planisphere : grid.getMachines(SomniumPlanisphereControllerBlockEntity.class)) {
                if (rem.signum() <= 0) break;
                if (planisphere != null && planisphere.isFormed() && planisphere.isGridOnline()) {
                    BigInteger accepted = planisphere.insertIntoSubCpusBig(what, rem, Actionable.MODULATE);
                    if (accepted.signum() > 0) {
                        rem = rem.subtract(accepted).max(BigInteger.ZERO);
                    }
                }
            }
            // 2. Fallback to standard 64-bit AE2 CPUs (bounded to prevent 10^13 iterations on BigInt remainders)
            if (rem.signum() > 0 && grid.getCraftingService() instanceof appeng.me.service.CraftingService cs) {
                int guard = 0;
                while (rem.signum() > 0 && guard++ < 64) {
                    long chunk = GenesisTierHelper.clampToPositiveLong(rem);
                    if (chunk <= 0L) {
                        break;
                    }
                    long accepted = cs.insertIntoCpus(what, chunk, Actionable.MODULATE);
                    if (accepted <= 0L) {
                        break;
                    }
                    rem = rem.subtract(BigInteger.valueOf(accepted));
                }
            }
        }
        if (rem.signum() > 0 && meStorage != null) {
            rem = GenesisTierHelper.insertBigIntToGrid(grid, meStorage, what, rem, Actionable.MODULATE, actionSource);
        }
        return rem;
    }

    /**
     * Records completed crafts and injects 1,000 Sakura Memorial AEKey into the ME
     * network
     * for every 64 completed crafts. Overflow is discarded silently without
     * blocking crafting.
     */
    private void onTaskCompleted(BigInteger completedCount) {
        if (completedCount == null || completedCount.signum() <= 0) {
            return;
        }
        long clamped = GenesisTierHelper.clampToPositiveLong(completedCount);
        this.totalCraftsCompleted = SakuraWonderlandPatternHelper.saturatedAdd(this.totalCraftsCompleted, clamped);
        int bypInterval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductCraftInterval());
        long bypAmount = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getWonderlandByproductSakuraAmount();
        if (bypAmount <= 0L) {
            this.completedCraftAccumulator = Math.min(this.completedCraftAccumulator, bypInterval - 1);
            return;
        }
        BigInteger combined = BigInteger.valueOf(this.completedCraftAccumulator).add(completedCount);
        BigInteger interval = BigInteger.valueOf(bypInterval);
        BigInteger[] divRem = combined.divideAndRemainder(interval);
        long batches = GenesisTierHelper.clampToPositiveLong(divRem[0]);
        this.completedCraftAccumulator = divRem[1].intValue();

        if (batches > 0L) {
            BigInteger sakuraAmount = BigInteger.valueOf(batches).multiply(BigInteger.valueOf(bypAmount));
            IGrid grid = mainNode.getGrid();
            if (grid != null && mainNode.isActive()) {
                BigInteger remaining = GenesisTierHelper.insertBigIntBatched(
                        grid.getStorageService().getInventory(),
                        SakuraMemorialKey.SAKURA_MEMORIAL,
                        sakuraAmount,
                        Actionable.MODULATE,
                        actionSource);
                BigInteger inserted = sakuraAmount.subtract(remaining).max(BigInteger.ZERO);
                if (inserted.signum() > 0) {
                    this.totalSakuraMemorialProduced = SakuraWonderlandPatternHelper.saturatedAdd(
                            this.totalSakuraMemorialProduced, GenesisTierHelper.clampToPositiveLong(inserted));
                }
            }
        }
    }

    private void syncVisualIfNeeded() {
        syncVisualState(!activeTasks.isEmpty(), activeTasks.stream().anyMatch(t -> t.catalyzed));
    }

    private void syncVisualState(boolean anyActive, boolean anyCatalyzed) {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean online = formed && isGridOnline();
        VisualState next;
        if (!online) {
            next = VisualState.OFFLINE;
        } else if (anyActive || !activeTasks.isEmpty()) {
            next = anyCatalyzed ? VisualState.CATALYZED : VisualState.ACTIVE;
        } else {
            next = VisualState.STANDBY;
        }
        setVisualState(next);
    }

    private void setVisualState(VisualState next) {
        if (this.visualState != next) {
            this.visualState = next;
            syncToClient();
        }
    }

    public void clientTick() {
        if (level == null || !level.isClientSide || !formed || !showVfx || visualState == VisualState.OFFLINE) {
            return;
        }
        RandomSource rand = level.random;
        if (visualState == VisualState.STANDBY && rand.nextInt(4) != 0) {
            return;
        }
        BlockPos heartPos = MultiblockBlueprint.toWorldPos(
                worldPosition, SakuraWonderlandBlueprint.HEART_CENTER_LOCAL, getFacing());
        int baseCount = (visualState == VisualState.ACTIVE || visualState == VisualState.CATALYZED) ? 4 : 1;
        int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(baseCount, rand);
        for (int i = 0; i < count; i++) {
            double ang = rand.nextDouble() * Math.PI * 2.0;
            double rad = 1.2 + rand.nextDouble() * 3.8;
            double px = heartPos.getX() + 0.5 + Math.cos(ang) * rad;
            double py = heartPos.getY() + 0.5 + (rand.nextDouble() - 0.5) * 3.2;
            double pz = heartPos.getZ() + 0.5 + Math.sin(ang) * rad;
            var particle = switch (visualState) {
                case CATALYZED -> rand.nextBoolean() ? ParticleTypes.SNOWFLAKE : ParticleTypes.CHERRY_LEAVES;
                case ACTIVE -> rand.nextBoolean() ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.HAPPY_VILLAGER;
                default -> ParticleTypes.CHERRY_LEAVES;
            };
            level.addParticle(particle, px, py, pz,
                    -Math.sin(ang) * 0.03, 0.015, Math.cos(ang) * 0.03);
        }
    }

    // ==================== GUI Sync Snapshot ====================

    public List<SyncSakuraWonderlandGuiPayload.TaskEntry> buildGuiTaskEntries() {
        int limit = Math.min(32, activeTasks.size());
        List<SyncSakuraWonderlandGuiPayload.TaskEntry> out = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            ActiveTask t = activeTasks.get(i);
            out.add(new SyncSakuraWonderlandGuiPayload.TaskEntry(
                    t.displayIcon.copy(),
                    t.displayName,
                    GenesisTierHelper.formatExactOrCompact(t.parallelCount),
                    t.progressTicks,
                    t.totalTicks,
                    t.catalyzed,
                    t.waitingForOutputSpace));
        }
        return out;
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.wonderland.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SakuraWonderlandCoreMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence & Client Sync ====================

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("CatalysisEnabled", catalysisEnabled);
        tag.putInt("CatalysisCraftAccumulator", catalysisCraftAccumulator);
        tag.putString("MinReservedAe", minReservedAeEnergy.toString());
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putString("TransferModWhitelist", transferModWhitelist);
        tag.putInt("TransferPatternsPerTick", transferPatternsPerTick);
        tag.putInt("CraftAccumulator", completedCraftAccumulator);
        tag.putLong("TotalCrafts", totalCraftsCompleted);
        tag.putLong("TotalSakuraProduced", totalSakuraMemorialProduced);
        tag.putInt("VisualState", visualState.id());

        ListTag tasksTag = new ListTag();
        for (ActiveTask t : activeTasks) {
            tasksTag.add(t.save(registries));
        }
        tag.put("ActiveTasks", tasksTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        this.formed = tag.getBoolean("Formed");
        this.catalysisEnabled = tag.getBoolean("CatalysisEnabled");
        this.catalysisCraftAccumulator = Math.max(0, tag.getInt("CatalysisCraftAccumulator"));
        if (tag.contains("MinReservedAe", Tag.TAG_STRING)) {
            try {
                BigInteger parsed = new BigInteger(tag.getString("MinReservedAe"));
                this.minReservedAeEnergy = parsed.signum() > 0 ? parsed : BigInteger.ZERO;
            } catch (NumberFormatException ignored) {
                this.minReservedAeEnergy = BigInteger.ZERO;
            }
        } else {
            this.minReservedAeEnergy = BigInteger.ZERO;
        }
        this.showVfx = !tag.contains("ShowVfx") || tag.getBoolean("ShowVfx");
        this.showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        if (tag.contains("TransferModWhitelist", Tag.TAG_STRING)) {
            this.transferModWhitelist = tag.getString("TransferModWhitelist");
        }
        if (tag.contains("TransferPatternsPerTick", Tag.TAG_INT)) {
            this.transferPatternsPerTick = Math.max(1, Math.min(MAX_TRANSFER_PER_TICK, tag.getInt("TransferPatternsPerTick")));
        }
        this.completedCraftAccumulator = Math.max(0, tag.getInt("CraftAccumulator"));
        this.totalCraftsCompleted = Math.max(0L, tag.getLong("TotalCrafts"));
        this.totalSakuraMemorialProduced = Math.max(0L, tag.getLong("TotalSakuraProduced"));
        this.visualState = VisualState.byId(tag.getInt("VisualState"));

        this.activeTasks.clear();
        if (tag.contains("ActiveTasks", Tag.TAG_LIST)) {
            ListTag tasksTag = tag.getList("ActiveTasks", Tag.TAG_COMPOUND);
            for (int i = 0; i < tasksTag.size(); i++) {
                ActiveTask loaded = ActiveTask.load(tasksTag.getCompound(i), registries);
                if (loaded != null) {
                    activeTasks.add(loaded);
                }
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Formed", formed);
        tag.putInt("VisualState", visualState.id());
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ==================== Composite InternalInventory for Pattern Access Terminal
    // ====================

    private static final class CompositeInternalInventory implements InternalInventory {
        private final List<InternalInventory> children;
        private final int[] offsets;
        private final int totalSize;

        CompositeInternalInventory(List<InternalInventory> children) {
            this.children = children;
            this.offsets = new int[children.size()];
            int sum = 0;
            for (int i = 0; i < children.size(); i++) {
                offsets[i] = sum;
                sum += children.get(i).size();
            }
            this.totalSize = sum;
        }

        private int locateChild(int globalSlot) {
            for (int i = offsets.length - 1; i >= 0; i--) {
                if (globalSlot >= offsets[i]) {
                    return i;
                }
            }
            return 0;
        }

        @Override
        public int size() {
            return totalSize;
        }

        @Override
        public ItemStack getStackInSlot(int slotIndex) {
            if (slotIndex < 0 || slotIndex >= totalSize)
                return ItemStack.EMPTY;
            int idx = locateChild(slotIndex);
            return children.get(idx).getStackInSlot(slotIndex - offsets[idx]);
        }

        @Override
        public void setItemDirect(int slotIndex, ItemStack stack) {
            if (slotIndex < 0 || slotIndex >= totalSize)
                return;
            int idx = locateChild(slotIndex);
            children.get(idx).setItemDirect(slotIndex - offsets[idx], stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot < 0 || slot >= totalSize)
                return 0;
            int idx = locateChild(slot);
            return children.get(idx).getSlotLimit(slot - offsets[idx]);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot < 0 || slot >= totalSize)
                return false;
            int idx = locateChild(slot);
            return children.get(idx).isItemValid(slot - offsets[idx], stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot < 0 || slot >= totalSize)
                return stack;
            int idx = locateChild(slot);
            return children.get(idx).insertItem(slot - offsets[idx], stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot >= totalSize)
                return ItemStack.EMPTY;
            int idx = locateChild(slot);
            return children.get(idx).extractItem(slot - offsets[idx], amount, simulate);
        }
    }
}
