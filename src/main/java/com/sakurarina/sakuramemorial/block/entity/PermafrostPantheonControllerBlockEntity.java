package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.multiblock.MultiblockSpawnGuard;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.IStackWatcher;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageWatcherNode;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.helpers.patternprovider.PatternContainer;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.BigGenericStack;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper.PatternSignature;
import com.sakurarina.sakuramemorial.network.SyncPermafrostPantheonGuiPayload;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Master controller BlockEntity for the endgame <b>Permafrost Pantheon</b>
 * (永凍聖殿) multiblock.
 * <ul>
 * <li>Displays total ME network energy directly; enforces minimum reserved AE
 * floor (only excess energy may be used).</li>
 * <li>Supports Genesis tier (0t instant direct output with ×4 normal / ×1
 * exempt, BigInteger parallel, Long.MAX_VALUE threads).</li>
 * <li>Enforces strict Fathomless/Genesis full-build checks for Genesis Codex
 * and Creative Cell recipes.</li>
 * <li>Provides controller toggle for VFX rendering (reserved VFX air-space
 * check is always enforced).</li>
 * </ul>
 */
public class PermafrostPantheonControllerBlockEntity extends BlockEntity
        implements ICraftingProvider, PatternContainer, IStorageWatcherNode, MenuProvider {

    public enum UploadResult {
        SUCCESS,
        DUPLICATE,
        INVALID,
        MISSING_MODULE,
        MISSING_CATALYST,
        FULL,
        NO_UPLOAD_UNIT,
        OFFLINE
    }

    public record PlacedPrereq(
            ItemStack stack,
            BlockPos unitPos,
            int unitFree,
            int totalFree
    ) {
    }

    public record UploadOutcome(
            UploadResult result,
            @Nullable BlockPos patternUnitPos,
            int patternUnitFree,
            int patternTotalFree,
            List<PlacedPrereq> autoInstalledModules,
            List<PlacedPrereq> autoInstalledCatalysts,
            List<ItemStack> missingModules,
            List<ItemStack> missingCatalysts,
            List<AEItemKey> craftablePrereqs
    ) {
        public static UploadOutcome of(UploadResult result) {
            return new UploadOutcome(result, null, 0, 0, List.of(), List.of(), List.of(), List.of(), List.of());
        }
    }

    private static final class PendingPrereqOrder {
        final AEItemKey key;
        final boolean isModule;
        final long createdTick;
        @Nullable
        final UUID playerUuid;
        boolean sawCraftingJob = false;
        long jobEndedTick = -1L;

        PendingPrereqOrder(AEItemKey key, boolean isModule, long createdTick, @Nullable UUID playerUuid) {
            this.key = key;
            this.isModule = isModule;
            this.createdTick = createdTick;
            this.playerUuid = playerUuid;
        }
    }

    public enum VisualState {
        OFFLINE(0),
        STANDBY(1),
        CRAFTING(2);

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
                case 2 -> CRAFTING;
                default -> OFFLINE;
            };
        }
    }

    public enum TaskSource {
        PATTERN,
        MANUAL_IO
    }

    public static final class ActiveTask {
        public final TaskSource source;
        @Nullable
        public final AEItemKey patternDefinition;
        public final ItemStack displayIcon;
        public final String displayName;
        public BigInteger parallelCount;
        public int progressTicks;
        public int totalTicks;
        public BigInteger energyRemaining;
        public final List<BigGenericStack> pendingOutputs;
        public boolean waitingForOutputSpace;
        public boolean waitingForPower;

        public ActiveTask(
                TaskSource source,
                @Nullable AEItemKey patternDefinition,
                ItemStack displayIcon,
                String displayName,
                BigInteger parallelCount,
                int totalTicks,
                BigInteger energyRemaining,
                List<BigGenericStack> pendingOutputs) {
            this.source = source;
            this.patternDefinition = patternDefinition;
            this.displayIcon = displayIcon.isEmpty() ? ItemStack.EMPTY : displayIcon.copyWithCount(1);
            this.displayName = displayName;
            this.parallelCount = parallelCount != null && parallelCount.signum() > 0 ? parallelCount : BigInteger.ONE;
            this.progressTicks = 0;
            this.totalTicks = Math.max(0, totalTicks);
            this.energyRemaining = energyRemaining.max(BigInteger.ZERO);
            this.pendingOutputs = new ArrayList<>(pendingOutputs);
            this.waitingForOutputSpace = false;
            this.waitingForPower = false;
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
            tag.putString("Source", source.name());
            if (patternDefinition != null) {
                tag.put("PatternDef", patternDefinition.toTagGeneric(registries));
            }
            if (!displayIcon.isEmpty()) {
                tag.put("Icon", displayIcon.saveOptional(registries));
            }
            tag.putString("Name", displayName);
            tag.putString("ParallelBig", parallelCount.toString());
            tag.putInt("Progress", progressTicks);
            tag.putInt("Total", totalTicks);
            tag.putString("EnergyRem", energyRemaining.toString());
            tag.putBoolean("WaitOut", waitingForOutputSpace);
            tag.putBoolean("WaitPow", waitingForPower);
            ListTag outList = new ListTag();
            for (BigGenericStack gs : pendingOutputs) {
                if (gs != null && gs.amount().signum() > 0) {
                    CompoundTag entry = new CompoundTag();
                    entry.put("Key", gs.what().toTagGeneric(registries));
                    entry.putString("Amt", gs.amount().toString());
                    outList.add(entry);
                }
            }
            tag.put("BigOutputs", outList);
            return tag;
        }

        @Nullable
        public static ActiveTask load(CompoundTag tag, HolderLookup.Provider registries) {
            TaskSource src = "PATTERN".equals(tag.getString("Source")) ? TaskSource.PATTERN : TaskSource.MANUAL_IO;
            AEItemKey patDef = null;
            if (tag.contains("PatternDef", Tag.TAG_COMPOUND)) {
                AEKey k = AEKey.fromTagGeneric(registries, tag.getCompound("PatternDef"));
                if (k instanceof AEItemKey ik) {
                    patDef = ik;
                }
            }
            ItemStack icon = tag.contains("Icon", Tag.TAG_COMPOUND)
                    ? ItemStack.parseOptional(registries, tag.getCompound("Icon"))
                    : ItemStack.EMPTY;
            String name = tag.getString("Name");
            BigInteger parallel = tag.contains("ParallelBig")
                    ? AstralSpireEnergyFormat.parseSafe(tag.getString("ParallelBig")).max(BigInteger.ONE)
                    : BigInteger.valueOf(Math.max(1L, tag.getLong("Parallel")));
            int total = Math.max(0, tag.getInt("Total"));
            BigInteger energyRem = AstralSpireEnergyFormat.parseSafe(tag.getString("EnergyRem"));
            List<BigGenericStack> outs = new ArrayList<>();
            if (tag.contains("BigOutputs", Tag.TAG_LIST)) {
                ListTag outList = tag.getList("BigOutputs", Tag.TAG_COMPOUND);
                for (int i = 0; i < outList.size(); i++) {
                    CompoundTag entry = outList.getCompound(i);
                    AEKey key = AEKey.fromTagGeneric(registries, entry.getCompound("Key"));
                    BigInteger amt = AstralSpireEnergyFormat.parseSafe(entry.getString("Amt"));
                    if (key != null && amt.signum() > 0) {
                        outs.add(new BigGenericStack(key, amt));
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
            ActiveTask task = new ActiveTask(src, patDef, icon, name, parallel, total, energyRem, outs);
            task.progressTicks = Math.max(0, tag.getInt("Progress"));
            task.waitingForOutputSpace = tag.getBoolean("WaitOut");
            task.waitingForPower = tag.getBoolean("WaitPow");
            return task;
        }
    }

    private static final IGridNodeListener<PermafrostPantheonControllerBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(PermafrostPantheonControllerBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(PermafrostPantheonControllerBlockEntity host, IGridNode node, State state) {
            host.onGridStateChanged();
        }

        @Override
        public void onGridChanged(PermafrostPantheonControllerBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }

        @Override
        public void onInWorldConnectionChanged(PermafrostPantheonControllerBlockEntity host, IGridNode node) {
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

    private List<BlockPos> allFunctionalWallPositions = List.of();
    private List<BlockPos> patternUnitPositions = List.of();
    private List<BlockPos> moduleUnitPositions = List.of();
    private List<BlockPos> catalystUnitPositions = List.of();
    @Nullable
    private BlockPos itemInputPos = null;
    @Nullable
    private BlockPos itemOutputPos = null;
    @Nullable
    private BlockPos fluidInputPos = null;
    @Nullable
    private BlockPos fluidOutputPos = null;
    @Nullable
    private BlockPos linkUnitPos = null;
    @Nullable
    private BlockPos anchorUnitPos = null;
    private Set<ChunkPos> coveredChunks = Set.of();

    private PermafrostPantheonTier speedTier = PermafrostPantheonTier.NONE;
    private PermafrostPantheonTier parallelTier = PermafrostPantheonTier.NONE;
    private PermafrostPantheonTier threadTier = PermafrostPantheonTier.NONE;
    private boolean hasUploadUnit = false;
    private boolean hasAnyBlankUnit = false;
    private boolean hasAnyIoUnit = false;
    private boolean hasMultiplicationUnit = false;
    private boolean hasLightningCollapseMatrixUnit = false;

    // Reserve-energy rule: keep at least minReservedAeEnergy inside the ME network
    private BigInteger minReservedAeEnergy = BigInteger.ZERO;
    private boolean showVfx = true;
    private boolean showCustomModel = true;

    // Pattern & Module caches
    private final List<IPatternDetails> cachedPatterns = new ArrayList<>();
    private final Set<PatternSignature> activePatternSignatures = new LinkedHashSet<>();
    private final Map<AEItemKey, PermafrostPantheonRecipeResolver.PatternValidation> patternValidationCache = new ConcurrentHashMap<>();
    private List<ItemStack> cachedEffectiveModules = List.of();
    private List<ItemStack> cachedEffectiveCatalysts = List.of();
    private boolean modulesDirty = true;
    private boolean catalystsDirty = true;
    private boolean patternsDirty = true;

    // Live crafting threads
    private final List<ActiveTask> activeTasks = new ArrayList<>();
    private final List<PendingPrereqOrder> pendingPrereqOrders = new ArrayList<>();
    private volatile boolean prereqPullDue = false;
    private BigInteger completedCraftByproductAccumulator = BigInteger.ZERO;

    // Visual & Client projection sync
    private VisualState visualState = VisualState.OFFLINE;
    private List<ItemStack> clientProjectionItems = List.of();
    private int serverTickCounter = 0;
    private boolean lastSyncedWallOnline = false;

    public PermafrostPantheonControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PERMAFROST_PANTHEON_CONTROLLER.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get())
                .setInWorldNode(false)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0)
                .addService(ICraftingProvider.class, this)
                .addService(IStorageWatcherNode.class, this);
        this.actionSource = IActionSource.ofMachine(mainNode::getNode);
    }

    // ==================== Basic Accessors ====================

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public Direction getFacing() {
        BlockState st = getBlockState();
        return st.hasProperty(PermafrostPantheonControllerBlock.FACING)
                ? st.getValue(PermafrostPantheonControllerBlock.FACING)
                : Direction.NORTH;
    }

    public boolean isFormed() {
        return formed;
    }

    public boolean isGridOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(PermafrostPantheonControllerBlock.ONLINE)
                    && st.getValue(PermafrostPantheonControllerBlock.ONLINE);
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

    public List<ItemStack> getClientProjectionItems() {
        return clientProjectionItems;
    }

    public PermafrostPantheonTier getSpeedTier() {
        return speedTier;
    }

    public PermafrostPantheonTier getParallelTier() {
        return parallelTier;
    }

    public PermafrostPantheonTier getThreadTier() {
        return threadTier;
    }

    public int getEffectiveCraftTicks() {
        return speedTier.craftTicks();
    }

    public BigInteger getEffectiveMaxParallelBig() {
        return parallelTier.maxParallelBig();
    }

    public long getEffectiveMaxParallel() {
        return parallelTier.maxParallel();
    }

    public long getEffectiveMaxThreads() {
        return threadTier.maxThreads();
    }

    public int getActiveThreadCount() {
        return activeTasks.size();
    }

    public int getPatternUnitCount() {
        return patternUnitPositions.size();
    }

    public int getTotalPatternCapacity() {
        return patternUnitPositions.size() * PermafrostPantheonUnitBlockEntity.PATTERN_SLOTS;
    }

    public int getOccupiedPatternCount() {
        return countOccupiedSlots(patternUnitPositions);
    }

    public int getModuleUnitCount() {
        return moduleUnitPositions.size();
    }

    public int getTotalModuleCapacity() {
        return moduleUnitPositions.size() * PermafrostPantheonUnitBlockEntity.MODULE_SLOTS;
    }

    public int getOccupiedModuleCount() {
        return countOccupiedSlots(moduleUnitPositions);
    }

    public int getCatalystUnitCount() {
        return catalystUnitPositions.size();
    }

    public List<BlockPos> getModuleUnitPositions() {
        return moduleUnitPositions;
    }

    public List<BlockPos> getCatalystUnitPositions() {
        return catalystUnitPositions;
    }

    public int getTotalCatalystCapacity() {
        return catalystUnitPositions.size() * PermafrostPantheonUnitBlockEntity.CATALYST_SLOTS;
    }

    public int getOccupiedCatalystCount() {
        return countOccupiedSlots(catalystUnitPositions);
    }

    private int countOccupiedSlots(List<BlockPos> unitPositions) {
        if (level == null || unitPositions.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (BlockPos pos : unitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
                total += unit.getOccupiedSlotCount();
            }
        }
        return total;
    }

    public boolean hasUploadUnit() {
        return hasUploadUnit;
    }

    public boolean hasAnyBlankUnit() {
        return hasAnyBlankUnit;
    }

    public boolean hasAnyIoUnit() {
        return hasAnyIoUnit;
    }

    @Nullable
    public Component getLastFailureReason() {
        return lastFailureReason;
    }

    public BigInteger getMinReservedAeEnergy() {
        return minReservedAeEnergy;
    }

    public void setMinReservedAeEnergy(BigInteger reserved) {
        this.minReservedAeEnergy = reserved == null || reserved.signum() < 0 ? BigInteger.ZERO : reserved;
        setChanged();
    }

    public boolean meetsRequirement(PermafrostPantheonRecipe.Requirement req) {
        return meetsRequirement(req, PermafrostPantheonTier.NONE);
    }

    public boolean meetsMinTier(PermafrostPantheonTier minTier) {
        if (minTier == null || minTier == PermafrostPantheonTier.NONE) {
            return true;
        }
        int need = minTier.rank();
        return speedTier.rank() >= need && parallelTier.rank() >= need && threadTier.rank() >= need;
    }

    public boolean meetsRequirement(PermafrostPantheonRecipe.Requirement req, PermafrostPantheonTier minTier) {
        if (!formed) {
            return false;
        }
        if (!meetsMinTier(minTier)) {
            return false;
        }
        return switch (req) {
            case NONE -> true;
            case FATHOMLESS_STRICT -> speedTier.rank() >= PermafrostPantheonTier.FATHOMLESS.rank()
                    && parallelTier.rank() >= PermafrostPantheonTier.FATHOMLESS.rank()
                    && threadTier.rank() >= PermafrostPantheonTier.FATHOMLESS.rank()
                    && !hasAnyBlankUnit
                    && !hasAnyIoUnit
                    && (patternUnitPositions.size()
                            + moduleUnitPositions.size()
                            + catalystUnitPositions.size()) == PermafrostPantheonBlueprint.TOTAL_SHRINE_SLOTS;
            case GENESIS_STRICT -> speedTier == PermafrostPantheonTier.GENESIS
                    && parallelTier == PermafrostPantheonTier.GENESIS
                    && threadTier == PermafrostPantheonTier.GENESIS
                    && !hasAnyBlankUnit
                    && !hasAnyIoUnit
                    && (patternUnitPositions.size()
                            + moduleUnitPositions.size()
                            + catalystUnitPositions.size()) == PermafrostPantheonBlueprint.TOTAL_SHRINE_SLOTS;
        };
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
    }

    public void onModuleUnitsChanged() {
        this.modulesDirty = true;
    }

    public void onCatalystUnitsChanged() {
        this.catalystsDirty = true;
    }

    public void ensurePatternStatusesUpToDate() {
        if (level != null && !level.isClientSide && formed
                && (patternsDirty || modulesDirty || catalystsDirty)) {
            reconcileDirtyPatterns();
        }
    }

    private void reconcileDirtyPatterns() {
        if (level == null || level.isClientSide || !formed) {
            return;
        }
        if (modulesDirty) {
            List<ItemStack> prevModules = cachedEffectiveModules;
            List<ItemStack> nextModules = computeEffectiveModulesNow();
            cachedEffectiveModules = nextModules;
            modulesDirty = false;
            int diff = classifyItemSetChange(prevModules, nextModules);
            if (diff == 1) {
                patternValidationCache.entrySet().removeIf(e -> !e.getValue().valid());
                patternsDirty = true;
            } else if (diff == 2) {
                patternValidationCache.clear();
                patternsDirty = true;
            }
        }
        if (catalystsDirty) {
            List<ItemStack> prevCatalysts = cachedEffectiveCatalysts;
            List<ItemStack> nextCatalysts = computeEffectiveCatalystsNow();
            cachedEffectiveCatalysts = nextCatalysts;
            catalystsDirty = false;
            int diff = classifyItemSetChange(prevCatalysts, nextCatalysts);
            if (diff == 1) {
                patternValidationCache.entrySet().removeIf(e -> !e.getValue().valid());
                patternsDirty = true;
            } else if (diff == 2) {
                patternValidationCache.clear();
                patternsDirty = true;
            }
        }
        if (patternsDirty) {
            refreshPatternsFromUnits();
        }
    }

    /**
     * Classifies set delta between {@code prev} and {@code next} deduplicated stacks:
     * <ul>
     *   <li>{@code 0}: identical set (no invalidation needed)</li>
     *   <li>{@code 1}: strictly additive (only non-VALID cached patterns need revalidation)</li>
     *   <li>{@code 2}: at least one item was removed (full cache clear required)</li>
     * </ul>
     */
    private static int classifyItemSetChange(List<ItemStack> prev, List<ItemStack> next) {
        boolean removed = false;
        for (ItemStack oldItem : prev) {
            if (!containsSameItemAndComponents(next, oldItem)) {
                removed = true;
                break;
            }
        }
        if (removed) {
            return 2;
        }
        for (ItemStack newItem : next) {
            if (!containsSameItemAndComponents(prev, newItem)) {
                return 1;
            }
        }
        return 0;
    }

    private static boolean containsSameItemAndComponents(List<ItemStack> list, ItemStack target) {
        for (ItemStack s : list) {
            if (ItemStack.isSameItemSameComponents(s, target)) {
                return true;
            }
        }
        return false;
    }

    // ==================== Lifecycle ====================

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, PermafrostPantheonControllerBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            performValidation();
            updateControllerAndWallBlockStates(true);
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
        unlinkAllWallUnits();
        formed = false;
        cachedPatterns.clear();
        updateIdlePowerUsage();
        ICraftingProvider.requestUpdate(mainNode);
    }

    private void onGridStateChanged() {
        updateControllerAndWallBlockStates(false);
        updateStorageWatcherSubscription();
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    public void syncQuantumLinkImmediately() {
        if (level == null || level.isClientSide || !formed || linkUnitPos == null || !level.isLoaded(linkUnitPos)) {
            return;
        }
        if (level.getBlockEntity(linkUnitPos) instanceof PermafrostPantheonUnitBlockEntity linkUnit) {
            linkUnit.getQuantumLinkManager().sync(true, mainNode.getNode());
        }
    }

    private void disconnectQuantumLink() {
        if (level != null && !level.isClientSide && linkUnitPos != null && level.isLoaded(linkUnitPos)
                && level.getBlockEntity(linkUnitPos) instanceof PermafrostPantheonUnitBlockEntity linkUnit) {
            linkUnit.disconnectQuantumLink();
        }
    }

    private void releaseAnchorChunks() {
        if (level != null && !level.isClientSide && anchorUnitPos != null && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof PermafrostPantheonUnitBlockEntity anchorUnit) {
            anchorUnit.releaseAllForcedChunks();
        }
    }

    private void updateIdlePowerUsage() {
        if (!formed) {
            mainNode.setIdlePowerUsage(0.0);
            return;
        }
        double power = linkUnitPos != null ? MultiblockQuantumLinkManager.LINK_IDLE_POWER_AE_PER_TICK : 0.0;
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
        PermafrostPantheonBlueprint.ValidationResult res = PermafrostPantheonBlueprint.validate(level, worldPosition,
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
            boolean moduleListChanged = !this.moduleUnitPositions.equals(res.moduleUnitPositions());
            boolean catalystListChanged = !this.catalystUnitPositions.equals(res.catalystUnitPositions());

            this.formed = true;
            MultiblockSpawnGuard.register(level, worldPosition, getFacing(), PermafrostPantheonBlueprint.get());
            BlockPos prevLinkPos = this.linkUnitPos;
            BlockPos prevAnchorPos = this.anchorUnitPos;
            this.lastFailureReason = null;
            this.linkUnitPos = res.linkUnitPos();
            this.anchorUnitPos = res.anchorUnitPos();
            this.coveredChunks = MultiblockChunkLoadingService.computeCoveredChunks(
                    PermafrostPantheonBlueprint.get(), worldPosition, getFacing());
            this.allFunctionalWallPositions = res.allFunctionalWallPositions();
            this.patternUnitPositions = res.patternUnitPositions();
            this.moduleUnitPositions = res.moduleUnitPositions();
            this.catalystUnitPositions = res.catalystUnitPositions();
            this.itemInputPos = res.itemInputPos();
            this.itemOutputPos = res.itemOutputPos();
            this.fluidInputPos = res.fluidInputPos();
            this.fluidOutputPos = res.fluidOutputPos();
            this.speedTier = res.speedTier();
            this.parallelTier = res.parallelTier();
            this.threadTier = res.threadTier();
            boolean addonChanged = (this.hasMultiplicationUnit != res.hasMultiplicationUnit())
                    || (this.hasLightningCollapseMatrixUnit != res.hasLightningCollapseMatrixUnit());
            this.hasUploadUnit = res.hasUploadUnit();
            this.hasAnyBlankUnit = res.hasAnyBlankUnit();
            this.hasAnyIoUnit = res.hasAnyIoUnit();
            this.hasMultiplicationUnit = res.hasMultiplicationUnit();
            this.hasLightningCollapseMatrixUnit = res.hasLightningCollapseMatrixUnit();

            if (prevLinkPos != null && !prevLinkPos.equals(this.linkUnitPos)
                    && level.isLoaded(prevLinkPos)
                    && level.getBlockEntity(prevLinkPos) instanceof PermafrostPantheonUnitBlockEntity oldLink) {
                oldLink.disconnectQuantumLink();
            }
            if (prevAnchorPos != null && !prevAnchorPos.equals(this.anchorUnitPos)
                    && level.isLoaded(prevAnchorPos)
                    && level.getBlockEntity(prevAnchorPos) instanceof PermafrostPantheonUnitBlockEntity oldAnchor) {
                oldAnchor.releaseAllForcedChunks();
            }

            linkAllWallUnits();
            syncQuantumLinkImmediately();
            updateIdlePowerUsage();
            updateControllerAndWallBlockStates(true);
            updateStorageWatcherSubscription();

            if (!wasFormed || moduleListChanged || catalystListChanged || addonChanged) {
                this.modulesDirty = true;
                this.catalystsDirty = true;
                this.patternValidationCache.clear();
                this.patternsDirty = true;
            }
            if (!wasFormed || patternListChanged || patternsDirty) {
                refreshPatternsFromUnits();
            }
            if (!wasFormed) {
                syncToClient();
            }
            setChanged();
        } else {
            boolean wasFormed = this.formed;
            disconnectQuantumLink();
            releaseAnchorChunks();
            unlinkAllWallUnits();
            this.formed = false;
            MultiblockSpawnGuard.unregister(level, worldPosition);
            this.lastFailureReason = res.failureReason();
            this.linkUnitPos = null;
            this.anchorUnitPos = null;
            this.coveredChunks = Set.of();
            this.allFunctionalWallPositions = List.of();
            this.patternUnitPositions = List.of();
            this.moduleUnitPositions = List.of();
            this.catalystUnitPositions = List.of();
            this.itemInputPos = null;
            this.itemOutputPos = null;
            this.fluidInputPos = null;
            this.fluidOutputPos = null;
            this.speedTier = PermafrostPantheonTier.NONE;
            this.parallelTier = PermafrostPantheonTier.NONE;
            this.threadTier = PermafrostPantheonTier.NONE;
            this.hasUploadUnit = false;
            this.hasAnyBlankUnit = false;
            this.hasAnyIoUnit = false;
            this.hasMultiplicationUnit = false;
            this.hasLightningCollapseMatrixUnit = false;
            this.cachedPatterns.clear();
            this.activePatternSignatures.clear();
            this.patternValidationCache.clear();
            updateIdlePowerUsage();
            updateStorageWatcherSubscription();
            ICraftingProvider.requestUpdate(mainNode);
            setVisualState(VisualState.OFFLINE);
            updateControllerAndWallBlockStates(true);
            if (wasFormed) {
                syncToClient();
            }
            setChanged();
        }
    }

    private void linkAllWallUnits() {
        if (level == null) {
            return;
        }
        boolean online = formed && isGridOnline();
        for (BlockPos pos : allFunctionalWallPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
                unit.setControllerPos(worldPosition);
                unit.setOnlineState(online);
            }
        }
        lastSyncedWallOnline = online;
    }

    private void unlinkAllWallUnits() {
        if (level == null) {
            return;
        }
        for (BlockPos pos : allFunctionalWallPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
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
        if (next.hasProperty(PermafrostPantheonControllerBlock.FORMED)
                && next.getValue(PermafrostPantheonControllerBlock.FORMED) != formed) {
            next = next.setValue(PermafrostPantheonControllerBlock.FORMED, formed);
        }
        if (next.hasProperty(PermafrostPantheonControllerBlock.ONLINE)
                && next.getValue(PermafrostPantheonControllerBlock.ONLINE) != online) {
            next = next.setValue(PermafrostPantheonControllerBlock.ONLINE, online);
        }
        if (next != cur) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }

        if (formed && (forceWalls || online != lastSyncedWallOnline)) {
            for (BlockPos pos : allFunctionalWallPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
                    unit.setOnlineState(online);
                }
            }
            lastSyncedWallOnline = online;
        }
    }

    // ==================== ME Network Total Energy & Reserve Rule
    // ====================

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

    private boolean canPotentiallyPayPower(BigInteger amount) {
        if (amount.signum() <= 0) {
            return true;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isActive()) {
            return false;
        }
        if (GenesisTierHelper.hasInfiniteAePower(grid)) {
            return true;
        }
        BigInteger stored = getNetworkEnergyStored();
        BigInteger usable = stored.subtract(minReservedAeEnergy);
        if (usable.compareTo(amount) < 0) {
            return false;
        }
        double needDouble = amount.doubleValue();
        double sim = grid.getEnergyService().extractAEPower(needDouble, Actionable.SIMULATE, PowerMultiplier.CONFIG);
        return sim >= needDouble - 0.01;
    }

    private boolean consumePowerForTask(BigInteger amount) {
        if (!canPotentiallyPayPower(amount)) {
            return false;
        }
        if (amount.signum() <= 0) {
            return true;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }
        if (GenesisTierHelper.hasInfiniteAePower(grid)) {
            return true;
        }
        grid.getEnergyService().extractAEPower(amount.doubleValue(), Actionable.MODULATE, PowerMultiplier.CONFIG);
        return true;
    }

    // ==================== Pattern & Module Aggregation ====================

    private List<ItemStack> getEffectiveModules() {
        if (!modulesDirty && !cachedEffectiveModules.isEmpty()) {
            return cachedEffectiveModules;
        }
        cachedEffectiveModules = computeEffectiveModulesNow();
        modulesDirty = false;
        return cachedEffectiveModules;
    }

    private List<ItemStack> computeEffectiveModulesNow() {
        List<ItemStack> installed = new ArrayList<>();
        if (level != null) {
            for (BlockPos pos : moduleUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                        && unit.getItemHandler() != null) {
                    ItemStackHandler inv = unit.getItemHandler();
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (!s.isEmpty()) {
                            installed.add(s);
                        }
                    }
                }
            }
        }
        return PermafrostPantheonRecipeResolver.buildEffectiveModules(installed);
    }

    private List<ItemStack> getEffectiveCatalysts() {
        if (!catalystsDirty) {
            return cachedEffectiveCatalysts;
        }
        cachedEffectiveCatalysts = computeEffectiveCatalystsNow();
        catalystsDirty = false;
        return cachedEffectiveCatalysts;
    }

    private List<ItemStack> computeEffectiveCatalystsNow() {
        List<ItemStack> installed = new ArrayList<>();
        if (level != null) {
            for (BlockPos pos : catalystUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                        && unit.getItemHandler() != null) {
                    ItemStackHandler inv = unit.getItemHandler();
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (!s.isEmpty()) {
                            installed.add(s);
                        }
                    }
                }
            }
        }
        return PermafrostPantheonRecipeResolver.buildEffectiveCatalysts(installed);
    }

    private void refreshPatternsFromUnits() {
        cachedPatterns.clear();
        activePatternSignatures.clear();
        if (level != null && formed) {
            List<ItemStack> effModules = getEffectiveModules();
            List<ItemStack> effCatalysts = getEffectiveCatalysts();
            IGrid grid = mainNode.getGrid();
            for (BlockPos pos : patternUnitPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                        && unit.getPatternInventory() != null) {
                    InternalInventory inv = unit.getPatternInventory();
                    for (int i = 0; i < inv.size(); i++) {
                        ItemStack stack = inv.getStackInSlot(i);
                        if (stack.isEmpty()) {
                            unit.setPatternSlotStatus(i, PermafrostPantheonRecipeResolver.PatternStatus.VALID.id());
                            continue;
                        }
                        IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
                        if (!com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                                .isAcceptedSpecialProcessingPattern(details)) {
                            unit.setPatternSlotStatus(i, PermafrostPantheonRecipeResolver.PatternStatus.INVALID.id());
                            continue;
                        }
                        AEItemKey patDef = details.getDefinition();
                        PermafrostPantheonRecipeResolver.PatternValidation validation = patternValidationCache
                                .computeIfAbsent(patDef, k -> PermafrostPantheonRecipeResolver.withAddonUnits(
                                        hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                                        () -> PermafrostPantheonRecipeResolver.validatePattern(
                                                level, details, effModules, effCatalysts, grid, actionSource)));
                        unit.setPatternSlotStatus(i, validation.status().id());
                        if (validation.valid()) {
                            cachedPatterns.add(details);
                            PatternSignature sig = SakuraWonderlandPatternHelper.computeSignature(details);
                            if (sig != null) {
                                activePatternSignatures.add(sig);
                            }
                        }
                    }
                }
            }
        }
        patternsDirty = false;
        ICraftingProvider.requestUpdate(mainNode);
    }

    // ==================== Event-Driven Upload Unit (IStorageWatcherNode)
    // ====================

    private void updateStorageWatcherSubscription() {
        if (storageWatcher == null) {
            return;
        }
        storageWatcher.reset();
        if (formed && hasUploadUnit && mainNode.isActive()) {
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
        if (what instanceof AEItemKey itemKey) {
            if (!pendingPrereqOrders.isEmpty()) {
                for (PendingPrereqOrder ord : pendingPrereqOrders) {
                    if (ord.key.equals(itemKey)) {
                        prereqPullDue = true;
                        break;
                    }
                }
            }
            if (itemKey.hasComponents()) {
                pendingUploadCandidates.add(itemKey);
            }
        }
    }

    private record ValidatedUpload(
            @Nullable IPatternDetails details,
            @Nullable PatternSignature signature,
            PermafrostPantheonRecipeResolver.PatternStatus status) {
        boolean isValid() {
            return status == PermafrostPantheonRecipeResolver.PatternStatus.VALID && details != null
                    && signature != null;
        }
    }

    private ValidatedUpload inspectUploadCandidate(ItemStack stack) {
        if (level == null || stack.isEmpty() || !PatternDetailsHelper.isEncodedPattern(stack)) {
            return new ValidatedUpload(null, null, PermafrostPantheonRecipeResolver.PatternStatus.INVALID);
        }
        IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
        if (!com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                .isAcceptedSpecialProcessingPattern(details)) {
            return new ValidatedUpload(null, null, PermafrostPantheonRecipeResolver.PatternStatus.INVALID);
        }
        PermafrostPantheonRecipeResolver.PatternValidation validation = PermafrostPantheonRecipeResolver
                .withAddonUnits(hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                        () -> PermafrostPantheonRecipeResolver.validatePattern(
                                level, details, getEffectiveModules(), getEffectiveCatalysts(),
                                mainNode.getGrid(), actionSource));
        if (!validation.valid()) {
            return new ValidatedUpload(details, null, validation.status());
        }
        PatternSignature sig = SakuraWonderlandPatternHelper.computeSignature(details);
        if (sig == null) {
            return new ValidatedUpload(details, null, PermafrostPantheonRecipeResolver.PatternStatus.INVALID);
        }
        return new ValidatedUpload(details, sig, PermafrostPantheonRecipeResolver.PatternStatus.VALID);
    }

    public boolean hasDuplicatePatternSignature(ItemStack stack) {
        if (level == null || !formed) {
            return false;
        }
        if (patternsDirty) {
            refreshPatternsFromUnits();
        }
        IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
        PatternSignature sig = SakuraWonderlandPatternHelper.computeSignature(details);
        return sig != null && activePatternSignatures.contains(sig);
    }

    public UploadResult uploadPatternFromStack(ItemStack stack) {
        return uploadPatternSmart(stack, null).result();
    }

    private int countFreeSlotsInUnit(PermafrostPantheonUnitBlockEntity unit) {
        return Math.max(0, unit.getSlotCapacity() - unit.getOccupiedSlotCount());
    }

    private int countTotalFreeSlots(List<BlockPos> unitPositions) {
        if (level == null) {
            return 0;
        }
        int total = 0;
        for (BlockPos pos : unitPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
                total += countFreeSlotsInUnit(unit);
            }
        }
        return total;
    }

    private boolean hasPatternSignatureInAnyUnit(PatternSignature sig) {
        if (activePatternSignatures.contains(sig)) {
            return true;
        }
        if (level == null) {
            return false;
        }
        for (BlockPos pos : patternUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                    && unit.getPatternInventory() != null) {
                InternalInventory inv = unit.getPatternInventory();
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack existing = inv.getStackInSlot(i);
                    if (existing.isEmpty()) {
                        continue;
                    }
                    IPatternDetails d = PatternDetailsHelper.decodePattern(existing, level);
                    PatternSignature existingSig = SakuraWonderlandPatternHelper.computeSignature(d);
                    if (sig.equals(existingSig)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasEmptyUnitSlot(List<BlockPos> unitPositions) {
        if (level == null) {
            return false;
        }
        for (BlockPos pos : unitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                    && unit.getItemHandler() != null) {
                ItemStackHandler inv = unit.getItemHandler();
                for (int i = 0; i < inv.getSlots(); i++) {
                    if (inv.getStackInSlot(i).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Nullable
    private PlacedPrereq insertIntoUnitSlotWithInfo(List<BlockPos> unitPositions, ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return null;
        }
        for (BlockPos pos : unitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
                    && unit.getItemHandler() != null) {
                ItemStackHandler inv = unit.getItemHandler();
                for (int i = 0; i < inv.getSlots(); i++) {
                    if (inv.getStackInSlot(i).isEmpty() && inv.isItemValid(i, stack)) {
                        ItemStack rem = inv.insertItem(i, stack.copyWithCount(1), false);
                        if (rem.isEmpty()) {
                            int unitFree = countFreeSlotsInUnit(unit);
                            int totalFree = countTotalFreeSlots(unitPositions);
                            return new PlacedPrereq(stack.copyWithCount(1), pos.immutable(), unitFree, totalFree);
                        }
                    }
                }
            }
        }
        return null;
    }

    private void registerPendingPrereqOrder(AEItemKey key, boolean isModule, long nowTick, @Nullable UUID playerUuid) {
        for (PendingPrereqOrder existing : pendingPrereqOrders) {
            if (existing.key.equals(key) && existing.isModule == isModule) {
                return;
            }
        }
        pendingPrereqOrders.add(new PendingPrereqOrder(key, isModule, nowTick, playerUuid));
    }

    /**
     * Picks the single best craftable candidate from a list of alternatives (e.g. multiple compatible modules):
     * prefers a candidate with 0 missing ingredients in the ME network, otherwise the one with the fewest missing items.
     */
    @Nullable
    private AEItemKey selectBestCraftableCandidate(
            ICraftingService cs,
            List<ItemStack> candidates,
            boolean isModule
    ) {
        List<AEItemKey> craftable = new ArrayList<>();
        for (ItemStack cand : candidates) {
            if (isModule ? !PermafrostPantheonUnitBlockEntity.isValidModuleItem(cand)
                    : !PermafrostPantheonUnitBlockEntity.isValidCatalystItem(cand)) {
                continue;
            }
            AEItemKey key = AEItemKey.of(cand);
            if (key != null && cs.isCraftable(key)) {
                craftable.add(key);
            }
        }
        if (craftable.isEmpty()) {
            return null;
        }
        if (craftable.size() == 1 || level == null) {
            return craftable.getFirst();
        }
        AEItemKey best = craftable.getFirst();
        int bestMissingTypes = Integer.MAX_VALUE;
        long bestMissingTotal = Long.MAX_VALUE;
        for (AEItemKey key : craftable) {
            try {
                var future = cs.beginCraftingCalculation(
                        level, () -> actionSource, key, 1L, CalculationStrategy.REPORT_MISSING_ITEMS);
                ICraftingPlan plan = future.get(120L, TimeUnit.MILLISECONDS);
                if (plan == null) {
                    continue;
                }
                var missing = plan.missingItems();
                if (!plan.simulation() && missing.isEmpty()) {
                    return key; // Zero missing ingredients — optimal choice immediately
                }
                int types = missing.size();
                long total = 0L;
                for (var entry : missing) {
                    total += Math.max(0L, entry.getLongValue());
                }
                if (types < bestMissingTypes || (types == bestMissingTypes && total < bestMissingTotal)) {
                    bestMissingTypes = types;
                    bestMissingTotal = total;
                    best = key;
                }
            } catch (Throwable ignored) {
            }
        }
        return best;
    }

    /**
     * Smart upload: allows uploading patterns even when required module(s) and/or catalyst(s) are missing,
     * auto-pulls available missing module/catalyst from ME storage into the Pantheon's Module/Catalyst Units,
     * reports exact coordinates &amp; remaining slot counts, picks only the single best craftable alternative
     * (fewest missing ingredients), and registers non-blocking auto-pull watches with post-craft notifications.
     */
    public UploadOutcome uploadPatternSmart(ItemStack stack, @Nullable UUID playerUuid) {
        if (!formed || level == null || level.isClientSide || !mainNode.isActive()) {
            return UploadOutcome.of(UploadResult.OFFLINE);
        }
        if (!hasUploadUnit) {
            return UploadOutcome.of(UploadResult.NO_UPLOAD_UNIT);
        }
        if (patternsDirty) {
            refreshPatternsFromUnits();
        }
        if (stack.isEmpty() || !PatternDetailsHelper.isEncodedPattern(stack)) {
            return UploadOutcome.of(UploadResult.INVALID);
        }
        IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
        if (!com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                .isAcceptedSpecialProcessingPattern(details)) {
            return UploadOutcome.of(UploadResult.INVALID);
        }
        PatternSignature sig = SakuraWonderlandPatternHelper.computeSignature(details);
        if (sig == null) {
            return UploadOutcome.of(UploadResult.INVALID);
        }

        PermafrostPantheonRecipeResolver.MissingDiagnosis diag = PermafrostPantheonRecipeResolver.withAddonUnits(
                hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                () -> PermafrostPantheonRecipeResolver.diagnosePattern(
                        level, details, getEffectiveModules(), getEffectiveCatalysts(),
                        mainNode.getGrid(), actionSource));
        if (!diag.isUploadable()) {
            return UploadOutcome.of(UploadResult.INVALID);
        }
        if (hasPatternSignatureInAnyUnit(sig)) {
            return UploadOutcome.of(UploadResult.DUPLICATE);
        }

        PermafrostPantheonUnitBlockEntity targetUnit = null;
        BlockPos targetPos = null;
        int targetSlot = -1;
        for (BlockPos pos : patternUnitPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
                int free = unit.findFirstEmptyPatternSlot();
                if (free >= 0) {
                    targetUnit = unit;
                    targetPos = pos.immutable();
                    targetSlot = free;
                    break;
                }
            }
        }
        if (targetUnit == null || targetPos == null || targetSlot < 0) {
            return UploadOutcome.of(UploadResult.FULL);
        }

        List<PlacedPrereq> autoInstalledModules = new ArrayList<>();
        List<PlacedPrereq> autoInstalledCatalysts = new ArrayList<>();
        List<ItemStack> remainingMissingModules = new ArrayList<>(diag.candidateModules());
        List<ItemStack> remainingMissingCatalysts = new ArrayList<>(diag.missingCatalysts());
        List<AEItemKey> craftablePrereqs = new ArrayList<>();

        IGrid grid = mainNode.getGrid();
        if (grid != null) {
            MEStorage meStorage = grid.getStorageService().getInventory();

            // 1. Try auto-pulling any ONE satisfied module from ME storage
            if (!remainingMissingModules.isEmpty() && hasEmptyUnitSlot(moduleUnitPositions)) {
                for (ItemStack mod : remainingMissingModules) {
                    if (!PermafrostPantheonUnitBlockEntity.isValidModuleItem(mod)) {
                        continue;
                    }
                    AEItemKey modKey = AEItemKey.of(mod);
                    if (modKey == null) {
                        continue;
                    }
                    if (meStorage.extract(modKey, 1L, Actionable.SIMULATE, actionSource) >= 1L) {
                        long extracted = meStorage.extract(modKey, 1L, Actionable.MODULATE, actionSource);
                        if (extracted >= 1L) {
                            PlacedPrereq placed = insertIntoUnitSlotWithInfo(moduleUnitPositions, mod.copyWithCount(1));
                            if (placed != null) {
                                autoInstalledModules.add(placed);
                                remainingMissingModules.clear();
                                break;
                            } else {
                                meStorage.insert(modKey, extracted, Actionable.MODULATE, actionSource);
                            }
                        }
                    }
                }
            }

            // 2. Try auto-pulling any ONE satisfied catalyst from ME storage
            if (!remainingMissingCatalysts.isEmpty() && hasEmptyUnitSlot(catalystUnitPositions)) {
                for (ItemStack cat : remainingMissingCatalysts) {
                    if (!PermafrostPantheonUnitBlockEntity.isValidCatalystItem(cat)) {
                        continue;
                    }
                    AEItemKey catKey = AEItemKey.of(cat);
                    if (catKey == null) {
                        continue;
                    }
                    if (meStorage.extract(catKey, 1L, Actionable.SIMULATE, actionSource) >= 1L) {
                        long extracted = meStorage.extract(catKey, 1L, Actionable.MODULATE, actionSource);
                        if (extracted >= 1L) {
                            PlacedPrereq placed = insertIntoUnitSlotWithInfo(catalystUnitPositions, cat.copyWithCount(1));
                            if (placed != null) {
                                autoInstalledCatalysts.add(placed);
                                remainingMissingCatalysts.clear();
                                break;
                            } else {
                                meStorage.insert(catKey, extracted, Actionable.MODULATE, actionSource);
                            }
                        }
                    }
                }
            }

            // 3. Pick strictly ONE best craftable module (fewest missing ingredients) & at most ONE craftable catalyst
            ICraftingService craftingService = grid.getCraftingService();
            long nowTick = level.getGameTime();
            if (!remainingMissingModules.isEmpty() && hasEmptyUnitSlot(moduleUnitPositions)) {
                AEItemKey bestMod = selectBestCraftableCandidate(craftingService, remainingMissingModules, true);
                if (bestMod != null) {
                    craftablePrereqs.add(bestMod);
                    registerPendingPrereqOrder(bestMod, true, nowTick, playerUuid);
                }
            }
            if (!remainingMissingCatalysts.isEmpty() && hasEmptyUnitSlot(catalystUnitPositions)) {
                AEItemKey bestCat = selectBestCraftableCandidate(craftingService, remainingMissingCatalysts, false);
                if (bestCat != null) {
                    craftablePrereqs.add(bestCat);
                    registerPendingPrereqOrder(bestCat, false, nowTick, playerUuid);
                }
            }
        }

        if (!targetUnit.setPatternDirect(targetSlot, stack.copyWithCount(1))) {
            return UploadOutcome.of(UploadResult.FULL);
        }
        int unitFree = countFreeSlotsInUnit(targetUnit);
        int totalFree = countTotalFreeSlots(patternUnitPositions);
        setChanged();
        return new UploadOutcome(
                UploadResult.SUCCESS,
                targetPos,
                unitFree,
                totalFree,
                List.copyOf(autoInstalledModules),
                List.copyOf(autoInstalledCatalysts),
                List.copyOf(remainingMissingModules),
                List.copyOf(remainingMissingCatalysts),
                List.copyOf(craftablePrereqs)
        );
    }

    private void drainPendingPrereqOrders() {
        prereqPullDue = false;
        if (pendingPrereqOrders.isEmpty() || level == null || !formed || !hasUploadUnit || !mainNode.isActive()) {
            if (!formed || !hasUploadUnit) {
                pendingPrereqOrders.clear();
            }
            return;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return;
        }
        MEStorage meStorage = grid.getStorageService().getInventory();
        ICraftingService craftingService = grid.getCraftingService();
        long now = level.getGameTime();

        Iterator<PendingPrereqOrder> it = pendingPrereqOrders.iterator();
        while (it.hasNext()) {
            PendingPrereqOrder ord = it.next();
            List<BlockPos> targetUnits = ord.isModule ? moduleUnitPositions : catalystUnitPositions;
            List<ItemStack> effective = ord.isModule ? getEffectiveModules() : getEffectiveCatalysts();

            // Already installed manually or by another order
            ItemStack probe = ord.key.toStack(1);
            boolean alreadyInstalled = false;
            for (ItemStack eff : effective) {
                if (ItemStack.isSameItemSameComponents(eff, probe)) {
                    alreadyInstalled = true;
                    break;
                }
            }
            if (alreadyInstalled) {
                it.remove();
                continue;
            }

            // Try pulling 1 from ME storage into Module / Catalyst Unit
            if (hasEmptyUnitSlot(targetUnits)
                    && meStorage.extract(ord.key, 1L, Actionable.SIMULATE, actionSource) >= 1L) {
                long extracted = meStorage.extract(ord.key, 1L, Actionable.MODULATE, actionSource);
                if (extracted >= 1L) {
                    PlacedPrereq placed = insertIntoUnitSlotWithInfo(targetUnits, probe);
                    if (placed != null) {
                        it.remove();
                        setChanged();
                        if (ord.playerUuid != null && level instanceof ServerLevel sl) {
                            ServerPlayer sp = sl.getServer().getPlayerList().getPlayer(ord.playerUuid);
                            if (sp != null) {
                                com.sakurarina.sakuramemorial.network.PatternUploadPayloads
                                        .notifyPantheonPostCraftAutoPull(sp, placed, ord.isModule);
                            }
                        }
                        continue;
                    } else {
                        meStorage.insert(ord.key, extracted, Actionable.MODULATE, actionSource);
                    }
                }
            }

            // Non-blocking auto-expiry: don't wait indefinitely if craft order was cancelled or lacked ingredients
            boolean activeJob = craftingService.isRequesting(ord.key);
            if (activeJob) {
                ord.sawCraftingJob = true;
                ord.jobEndedTick = -1L;
            } else {
                if (!ord.sawCraftingJob) {
                    if (now - ord.createdTick > 300L) {
                        it.remove();
                        continue;
                    }
                } else {
                    if (ord.jobEndedTick < 0L) {
                        ord.jobEndedTick = now;
                    } else if (now - ord.jobEndedTick > 40L) {
                        it.remove();
                        continue;
                    }
                }
            }
            if (now - ord.createdTick > 12000L) {
                it.remove();
            }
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
        if (patternsDirty) {
            refreshPatternsFromUnits();
        }

        List<AEItemKey> batch = new ArrayList<>(pendingUploadCandidates);
        pendingUploadCandidates.clear();
        MEStorage meStorage = grid.getStorageService().getInventory();

        for (AEItemKey candidate : batch) {
            ItemStack probe = candidate.toStack(1);
            ValidatedUpload validated = inspectUploadCandidate(probe);
            if (!validated.isValid()) {
                continue;
            }
            if (activePatternSignatures.contains(validated.signature())) {
                continue;
            }
            PermafrostPantheonUnitBlockEntity targetUnit = null;
            int targetSlot = -1;
            for (BlockPos pos : patternUnitPositions) {
                if (level.isLoaded(pos)
                        && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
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
                meStorage.insert(candidate, extracted, Actionable.MODULATE, actionSource);
                continue;
            }
            setChanged();
        }
    }

    // ==================== AE2 ICraftingProvider ====================

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        if (!formed) {
            return List.of();
        }
        if (patternsDirty) {
            refreshPatternsFromUnits();
        }
        return cachedPatterns;
    }

    @Override
    public boolean isBusy() {
        if (!formed || !mainNode.isActive()) {
            return true;
        }
        long maxThreads = getEffectiveMaxThreads();
        if ((long) activeTasks.size() < maxThreads) {
            return false;
        }
        boolean unlimitedPar = (parallelTier == PermafrostPantheonTier.GENESIS);
        BigInteger maxParallel = getEffectiveMaxParallelBig();
        for (ActiveTask t : activeTasks) {
            if (t.source == TaskSource.PATTERN && !t.waitingForOutputSpace
                    && t.progressTicks == 0
                    && (unlimitedPar || t.parallelCount.compareTo(maxParallel) < 0)) {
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
        if (!cachedPatterns.contains(patternDetails)) {
            return false;
        }

        AEItemKey patDef = patternDetails.getDefinition();
        PermafrostPantheonRecipeResolver.PatternValidation validation = patternValidationCache.computeIfAbsent(
                patDef,
                k -> PermafrostPantheonRecipeResolver.withAddonUnits(
                        hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                        () -> PermafrostPantheonRecipeResolver.validatePattern(
                                level, patternDetails, getEffectiveModules(), getEffectiveCatalysts(),
                                mainNode.getGrid(), actionSource)));
        if (!validation.valid() || !meetsRequirement(validation.requirement(), validation.minTier())) {
            return false;
        }

        List<GenericStack> rawOutputs = PermafrostPantheonRecipeResolver
                .mergeGenericStacks(patternDetails.getOutputs());
        if (rawOutputs.isEmpty()) {
            return false;
        }

        BigInteger craftEnergy = BigInteger.valueOf(Math.max(1L, Math.round(validation.energyPerCraft())));
        boolean isGenesisInstant = speedTier.isInstantGenesis();

        // Build final outputs (apply ×4 for normal items, ×1 for exempt items when
        // Genesis Speed Unit is installed)
        List<BigGenericStack> finalOutputs = new ArrayList<>(rawOutputs.size());
        for (GenericStack gs : rawOutputs) {
            BigInteger amt = isGenesisInstant
                    ? GenesisTierHelper.applyGenesisSpeedMultiplier(gs.what(), gs.amount())
                    : BigInteger.valueOf(Math.max(0L, gs.amount()));
            if (amt.signum() > 0) {
                finalOutputs.add(new BigGenericStack(gs.what(), amt));
            }
        }
        if (finalOutputs.isEmpty()) {
            return false;
        }

        // Genesis Speed Unit: verify reserve energy BEFORE accepting (so inputs aren't
        // consumed without energy),
        // then delete inputs (handled by AE2 on true) and emit outputs instantaneously!
        if (isGenesisInstant) {
            if (!consumePowerForTask(craftEnergy)) {
                return false;
            }
            IGrid grid = mainNode.getGrid();
            if (grid == null) {
                return false;
            }
            MEStorage meStorage = grid.getStorageService().getInventory();
            List<BigGenericStack> leftovers = new ArrayList<>();
            for (BigGenericStack bg : finalOutputs) {
                BigInteger rem = insertIntoCpusThenMeBigInt(grid, meStorage, bg.what(), bg.amount());
                if (rem.signum() > 0) {
                    leftovers.add(new BigGenericStack(bg.what(), rem));
                }
            }
            if (!leftovers.isEmpty()) {
                // Keep undelivered overflow safely queued so zero items are lost
                GenericStack primary = patternDetails.getPrimaryOutput();
                ActiveTask waitTask = new ActiveTask(
                        TaskSource.PATTERN,
                        patDef,
                        PermafrostPantheonRecipeResolver.iconForKey(primary.what()),
                        primary.what().getDisplayName().getString(),
                        BigInteger.ONE,
                        0,
                        BigInteger.ZERO,
                        leftovers);
                waitTask.waitingForOutputSpace = true;
                activeTasks.add(waitTask);
            }
            setChanged();
            return true;
        }

        boolean unlimitedPar = (parallelTier == PermafrostPantheonTier.GENESIS);
        BigInteger maxParallel = getEffectiveMaxParallelBig();

        // 1. Coalesce into an active thread at tick 0 for the exact same pattern
        for (ActiveTask existing : activeTasks) {
            if (existing.source == TaskSource.PATTERN
                    && !existing.waitingForOutputSpace
                    && existing.progressTicks == 0
                    && patDef.equals(existing.patternDefinition)
                    && (unlimitedPar || existing.parallelCount.compareTo(maxParallel) < 0)) {
                existing.parallelCount = existing.parallelCount.add(BigInteger.ONE);
                existing.mergeOutputs(finalOutputs);
                existing.energyRemaining = existing.energyRemaining.add(craftEnergy);
                setChanged();
                return true;
            }
        }

        // 2. Otherwise allocate a new thread if below effectiveMaxThreads
        if ((long) activeTasks.size() >= getEffectiveMaxThreads()) {
            return false;
        }

        GenericStack primary = patternDetails.getPrimaryOutput();
        ItemStack icon = PermafrostPantheonRecipeResolver.iconForKey(primary.what());
        String displayName = primary.what().getDisplayName().getString();
        ActiveTask task = new ActiveTask(
                TaskSource.PATTERN,
                patDef,
                icon,
                displayName,
                BigInteger.ONE,
                getEffectiveCraftTicks(),
                craftEnergy,
                finalOutputs);
        activeTasks.add(task);
        setChanged();
        return true;
    }

    /**
     * Arbitrary-precision {@link BigInteger} batch push for Somnium Planisphere Genesis orders
     * (e.g. {@code 1e32} crafts dispatched directly up to this Pantheon's {@link BigInteger} parallel cap).
     */
    public BigInteger pushPatternBigBatch(
            IPatternDetails patternDetails,
            KeyCounter[] inputHolder,
            BigInteger requestedBatch
    ) {
        if (!formed || level == null || !mainNode.isActive() || patternDetails == null
                || requestedBatch == null || requestedBatch.signum() <= 0) {
            return BigInteger.ZERO;
        }
        if (!cachedPatterns.contains(patternDetails)) {
            return BigInteger.ZERO;
        }
        AEItemKey patDef = patternDetails.getDefinition();
        PermafrostPantheonRecipeResolver.PatternValidation validation = patternValidationCache.computeIfAbsent(
                patDef,
                k -> PermafrostPantheonRecipeResolver.withAddonUnits(
                        hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                        () -> PermafrostPantheonRecipeResolver.validatePattern(
                                level, patternDetails, getEffectiveModules(), getEffectiveCatalysts(),
                                mainNode.getGrid(), actionSource)));
        if (!validation.valid() || !meetsRequirement(validation.requirement(), validation.minTier())) {
            return BigInteger.ZERO;
        }
        List<GenericStack> rawOutputs = PermafrostPantheonRecipeResolver.mergeGenericStacks(patternDetails.getOutputs());
        if (rawOutputs.isEmpty()) {
            return BigInteger.ZERO;
        }

        BigInteger batch = (parallelTier == PermafrostPantheonTier.GENESIS)
                ? requestedBatch
                : requestedBatch.min(getEffectiveMaxParallelBig().max(BigInteger.ONE));
        BigInteger craftEnergyPerOne = BigInteger.valueOf(Math.max(1L, Math.round(validation.energyPerCraft())));
        boolean isGenesisInstant = speedTier.isInstantGenesis();
        IGrid powerGrid = mainNode.getGrid();
        boolean hasInfinitePower = powerGrid != null && GenesisTierHelper.hasInfiniteAePower(powerGrid);
        if (!hasInfinitePower && !isGenesisInstant) {
            BigInteger usable = getNetworkEnergyStored().subtract(minReservedAeEnergy);
            if (usable.compareTo(craftEnergyPerOne) < 0) {
                return BigInteger.ZERO;
            }
            BigInteger affordable = usable.divide(craftEnergyPerOne);
            if (affordable.signum() <= 0) {
                return BigInteger.ZERO;
            }
            batch = batch.min(affordable);
        }
        BigInteger totalEnergy = (isGenesisInstant && batch.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0)
                ? craftEnergyPerOne.multiply(BigInteger.valueOf(1_000_000L))
                : craftEnergyPerOne.multiply(batch);

        List<BigGenericStack> finalOutputs = new ArrayList<>(rawOutputs.size());
        for (GenericStack gs : rawOutputs) {
            BigInteger baseAmt = BigInteger.valueOf(Math.max(0L, gs.amount())).multiply(batch);
            BigInteger amt = isGenesisInstant
                    ? GenesisTierHelper.applyGenesisSpeedMultiplier(gs.what(), baseAmt)
                    : baseAmt;
            if (amt.signum() > 0) {
                finalOutputs.add(new BigGenericStack(gs.what(), amt));
            }
        }
        if (finalOutputs.isEmpty()) {
            return BigInteger.ZERO;
        }

        if (isGenesisInstant) {
            if (!consumePowerForTask(totalEnergy)) {
                return BigInteger.ZERO;
            }
            IGrid grid = mainNode.getGrid();
            if (grid == null) {
                return BigInteger.ZERO;
            }
            MEStorage meStorage = grid.getStorageService().getInventory();
            List<BigGenericStack> leftovers = new ArrayList<>();
            for (BigGenericStack bg : finalOutputs) {
                BigInteger rem = insertIntoCpusThenMeBigInt(grid, meStorage, bg.what(), bg.amount());
                if (rem.signum() > 0) {
                    leftovers.add(new BigGenericStack(bg.what(), rem));
                }
            }
            if (!leftovers.isEmpty()) {
                GenericStack primary = patternDetails.getPrimaryOutput();
                ActiveTask waitTask = new ActiveTask(
                        TaskSource.PATTERN,
                        patDef,
                        PermafrostPantheonRecipeResolver.iconForKey(primary.what()),
                        primary.what().getDisplayName().getString(),
                        batch,
                        0,
                        BigInteger.ZERO,
                        leftovers);
                waitTask.waitingForOutputSpace = true;
                activeTasks.add(waitTask);
            }
            setChanged();
            return batch;
        }

        if ((long) activeTasks.size() >= getEffectiveMaxThreads()) {
            return BigInteger.ZERO;
        }
        GenericStack primary = patternDetails.getPrimaryOutput();
        ActiveTask task = new ActiveTask(
                TaskSource.PATTERN,
                patDef,
                PermafrostPantheonRecipeResolver.iconForKey(primary.what()),
                primary.what().getDisplayName().getString(),
                batch,
                getEffectiveCraftTicks(),
                totalEnergy,
                finalOutputs);
        activeTasks.add(task);
        setChanged();
        return batch;
    }

    // ==================== AE2 PatternContainer (Pattern Access Terminal
    // Visibility) ====================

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
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit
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
        int totalSlots = unitCount * PermafrostPantheonUnitBlockEntity.PATTERN_SLOTS;
        return new PatternContainerGroup(
                AEItemKey.of(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()),
                getDisplayName(),
                List.of(Component.translatable("gui.sakuramemorial.pantheon.terminal_slots", unitCount, totalSlots)));
    }

    // ==================== Server Tick ====================

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        serverTickCounter++;

        if (validationDirty || ticksUntilValidation <= 0) {
            performValidation();
        } else {
            ticksUntilValidation--;
        }

        if (!formed) {
            setVisualState(VisualState.OFFLINE);
            return;
        }

        if (modulesDirty || catalystsDirty || patternsDirty) {
            reconcileDirtyPatterns();
        }

        updateControllerAndWallBlockStates(false);
        boolean online = isGridOnline();

        if (level.getGameTime() % 20L == 0L) {
            syncQuantumLinkImmediately();
        }
        if (anchorUnitPos != null && level instanceof ServerLevel serverLevel && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof PermafrostPantheonUnitBlockEntity anchorUnit) {
            anchorUnit.syncAnchorChunks(serverLevel, true, online, coveredChunks);
        }

        if (hasUploadUnit && !pendingUploadCandidates.isEmpty()) {
            drainPendingUploadCandidates();
        }
        if (hasUploadUnit && !pendingPrereqOrders.isEmpty() && (prereqPullDue || serverTickCounter % 20 == 0)) {
            drainPendingPrereqOrders();
        }

        // Advance all running threads & deliver finished outputs
        boolean anyRunning = false;
        boolean changed = false;
        Iterator<ActiveTask> it = activeTasks.iterator();
        while (it.hasNext()) {
            ActiveTask task = it.next();
            int currentSpeed = getEffectiveCraftTicks();
            if (task.totalTicks > currentSpeed) {
                task.totalTicks = currentSpeed;
            }

            if (task.progressTicks < task.totalTicks) {
                if (task.energyRemaining.signum() > 0) {
                    if (consumePowerForTask(task.energyRemaining)) {
                        task.energyRemaining = BigInteger.ZERO;
                        task.waitingForPower = false;
                        changed = true;
                    } else {
                        task.waitingForPower = true;
                        continue;
                    }
                }
                task.waitingForPower = false;
                task.progressTicks++;
                anyRunning = true;
                changed = true;
            }

            if (task.progressTicks >= task.totalTicks) {
                boolean finished = task.source == TaskSource.PATTERN
                        ? deliverTaskOutputsToAeNetwork(task)
                        : deliverTaskOutputsToIoUnits(task);
                if (finished) {
                    produceMortalDevotionByproduct(task.parallelCount);
                    it.remove();
                    changed = true;
                } else {
                    task.waitingForOutputSpace = true;
                    anyRunning = true;
                }
            }
        }

        // Patternless Manual / Pipe I/O Mode
        int pollInterval = getEffectiveCraftTicks() <= 5 ? 1 : 4;
        if ((serverTickCounter % pollInterval == 0) && (long) activeTasks.size() < getEffectiveMaxThreads()) {
            if (tryStartManualIoTask()) {
                anyRunning = true;
                changed = true;
            }
        }

        VisualState nextVisual;
        if (!online && activeTasks.isEmpty()) {
            nextVisual = VisualState.OFFLINE;
        } else if (anyRunning || !activeTasks.isEmpty()) {
            nextVisual = VisualState.CRAFTING;
        } else {
            nextVisual = online ? VisualState.STANDBY : VisualState.OFFLINE;
        }

        boolean projChanged = updateProjectionSnapshot();
        if (nextVisual != visualState || projChanged) {
            this.visualState = nextVisual;
            syncToClient();
        }
        if (changed || serverTickCounter % 40 == 0) {
            setChanged();
        }
    }

    private boolean tryStartManualIoTask() {
        if (level == null || !formed) {
            return false;
        }
        PermafrostPantheonUnitBlockEntity itemInUnit = getUnitAt(itemInputPos);
        PermafrostPantheonUnitBlockEntity fluidInUnit = getUnitAt(fluidInputPos);

        ItemStackHandler itemIn = itemInUnit != null ? itemInUnit.getItemHandler() : null;
        FluidTank fluidIn = fluidInUnit != null ? fluidInUnit.getFluidTank() : null;
        if (itemIn == null && fluidIn == null) {
            return false;
        }

        PermafrostPantheonUnitBlockEntity itemOutUnit = getUnitAt(itemOutputPos);
        PermafrostPantheonUnitBlockEntity fluidOutUnit = getUnitAt(fluidOutputPos);

        PermafrostPantheonRecipeResolver.ManualOutputFitChecker fitChecker = (items, fluid) -> {
            if (!items.isEmpty()) {
                if (itemOutUnit == null || itemOutUnit.getItemHandler() == null) {
                    return false;
                }
                if (!canFitItemsInHandler(itemOutUnit.getItemHandler(), items)) {
                    return false;
                }
            }
            if (fluid.isPresent() && !fluid.get().isEmpty()) {
                if (fluidOutUnit == null || fluidOutUnit.getFluidTank() == null) {
                    return false;
                }
                FluidStack fs = fluid.get();
                int filled = fluidOutUnit.getFluidTank().fill(fs, IFluidHandler.FluidAction.SIMULATE);
                if (filled < fs.getAmount()) {
                    return false;
                }
            }
            return true;
        };

        Optional<PermafrostPantheonRecipeResolver.ManualCraftMatch> matched = PermafrostPantheonRecipeResolver
                .withAddonUnits(hasEffectiveMultiplicationUnit(), hasEffectiveLightningMatrixUnit(),
                        () -> PermafrostPantheonRecipeResolver.matchManualIo(
                                level, itemIn, fluidIn, null, getEffectiveModules(), getEffectiveCatalysts(),
                                getEffectiveMaxParallel(), fitChecker, mainNode.getGrid(), actionSource));
        if (matched.isEmpty()) {
            return false;
        }
        PermafrostPantheonRecipeResolver.ManualCraftMatch m = matched.get();
        BigInteger reqEnergy = m.totalEnergy().max(BigInteger.ONE);
        if (!canPotentiallyPayPower(reqEnergy)) {
            return false;
        }

        boolean isGenesisInstant = speedTier.isInstantGenesis();
        List<BigGenericStack> outs = new ArrayList<>(m.outputs().size());
        for (GenericStack gs : m.outputs()) {
            BigInteger amt = isGenesisInstant
                    ? GenesisTierHelper.applyGenesisSpeedMultiplier(gs.what(), gs.amount())
                    : BigInteger.valueOf(Math.max(0L, gs.amount()));
            if (amt.signum() > 0) {
                outs.add(new BigGenericStack(gs.what(), amt));
            }
        }
        if (outs.isEmpty()) {
            return false;
        }

        m.consumeInputsAction().run();
        if (isGenesisInstant) {
            consumePowerForTask(reqEnergy);
        }
        ActiveTask task = new ActiveTask(
                TaskSource.MANUAL_IO,
                null,
                m.displayIcon(),
                m.displayName(),
                BigInteger.valueOf(m.batchCount()),
                getEffectiveCraftTicks(),
                isGenesisInstant ? BigInteger.ZERO : reqEnergy,
                outs);
        if (isGenesisInstant) {
            if (!deliverTaskOutputsToIoUnits(task)) {
                task.waitingForOutputSpace = true;
                activeTasks.add(task);
            }
        } else {
            activeTasks.add(task);
        }
        return true;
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
            BigInteger rem = insertIntoCpusThenMeBigInt(grid, meStorage, gs.what(), gs.amount());
            if (rem.signum() <= 0) {
                task.pendingOutputs.remove(i);
            } else {
                task.pendingOutputs.set(i, new BigGenericStack(gs.what(), rem));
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
            // 2. Fallback to standard 64-bit AE2 CPUs (bounded)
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

    private boolean deliverTaskOutputsToIoUnits(ActiveTask task) {
        PermafrostPantheonUnitBlockEntity itemOutUnit = getUnitAt(itemOutputPos);
        PermafrostPantheonUnitBlockEntity fluidOutUnit = getUnitAt(fluidOutputPos);
        boolean allDelivered = true;

        for (int i = task.pendingOutputs.size() - 1; i >= 0; i--) {
            BigGenericStack gs = task.pendingOutputs.get(i);
            if (gs == null || gs.amount().signum() <= 0) {
                task.pendingOutputs.remove(i);
                continue;
            }
            if (gs.what() instanceof AEItemKey itemKey) {
                if (itemOutUnit == null || itemOutUnit.getItemHandler() == null) {
                    allDelivered = false;
                    continue;
                }
                BigInteger rem = insertItemKeyIntoHandler(itemOutUnit.getItemHandler(), itemKey, gs.amount());
                if (rem.signum() <= 0) {
                    task.pendingOutputs.remove(i);
                } else {
                    task.pendingOutputs.set(i, new BigGenericStack(itemKey, rem));
                    allDelivered = false;
                }
            } else if (gs.what() instanceof AEFluidKey fluidKey) {
                if (fluidOutUnit == null || fluidOutUnit.getFluidTank() == null) {
                    allDelivered = false;
                    continue;
                }
                int toFill = GenesisTierHelper.clampToPositiveInt(gs.amount());
                int filled = fluidOutUnit.getFluidTank().fill(fluidKey.toStack(toFill),
                        IFluidHandler.FluidAction.EXECUTE);
                BigInteger rem = gs.amount().subtract(BigInteger.valueOf(filled));
                if (rem.signum() <= 0) {
                    task.pendingOutputs.remove(i);
                } else {
                    task.pendingOutputs.set(i, new BigGenericStack(fluidKey, rem));
                    allDelivered = false;
                }
            } else {
                IGrid grid = mainNode.getGrid();
                if (grid != null && mainNode.isActive()) {
                    BigInteger rem = GenesisTierHelper.insertBigIntBatched(
                            grid.getStorageService().getInventory(),
                            gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
                    if (rem.signum() <= 0) {
                        task.pendingOutputs.remove(i);
                    } else {
                        task.pendingOutputs.set(i, new BigGenericStack(gs.what(), rem));
                        allDelivered = false;
                    }
                } else {
                    allDelivered = false;
                }
            }
        }
        return allDelivered;
    }

    private static boolean canFitItemsInHandler(ItemStackHandler handler, List<ItemStack> items) {
        ItemStackHandler sim = new ItemStackHandler(handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack s = handler.getStackInSlot(i);
            if (!s.isEmpty()) {
                sim.setStackInSlot(i, s.copy());
            }
        }
        for (ItemStack item : items) {
            if (item.isEmpty()) {
                continue;
            }
            int rem = item.getCount();
            int maxStack = Math.max(1, item.getMaxStackSize());
            while (rem > 0) {
                int chunk = Math.min(maxStack, rem);
                ItemStack left = insertIntoSlots(sim, item.copyWithCount(chunk));
                if (!left.isEmpty()) {
                    return false;
                }
                rem -= chunk;
            }
        }
        return true;
    }

    private static BigInteger insertItemKeyIntoHandler(ItemStackHandler handler, AEItemKey key,
            BigInteger totalAmount) {
        BigInteger rem = totalAmount;
        int maxStack = Math.max(1, key.getMaxStackSize());
        BigInteger maxStackBig = BigInteger.valueOf(maxStack);
        while (rem.signum() > 0) {
            int chunk = rem.compareTo(maxStackBig) >= 0 ? maxStack : rem.intValue();
            ItemStack left = insertIntoSlots(handler, key.toStack(chunk));
            int inserted = chunk - left.getCount();
            rem = rem.subtract(BigInteger.valueOf(inserted));
            if (inserted <= 0) {
                break;
            }
        }
        return rem.max(BigInteger.ZERO);
    }

    private static ItemStack insertIntoSlots(ItemStackHandler handler, ItemStack stack) {
        ItemStack rem = stack;
        for (int i = 0; i < handler.getSlots() && !rem.isEmpty(); i++) {
            rem = handler.insertItem(i, rem, false);
        }
        return rem;
    }

    @Nullable
    private PermafrostPantheonUnitBlockEntity getUnitAt(@Nullable BlockPos pos) {
        if (level == null || pos == null || !level.isLoaded(pos)) {
            return null;
        }
        return level.getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit ? unit : null;
    }

    // ==================== Client Tick & Visual Sync ====================

    public void clientTick() {
        if (level == null || !level.isClientSide || !formed || !showVfx) {
            return;
        }
        if (visualState != VisualState.CRAFTING && visualState != VisualState.STANDBY) {
            return;
        }
        RandomSource rand = level.random;
        if (visualState == VisualState.STANDBY && rand.nextInt(5) != 0) {
            return;
        }
        BlockPos altarBase = MultiblockBlueprint.toWorldPos(worldPosition, PermafrostPantheonBlueprint.ALTAR_BASE_LOCAL,
                getFacing());
        int baseCount = visualState == VisualState.CRAFTING ? 4 : 1;
        int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(baseCount, rand);
        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double rad = 0.6 + rand.nextDouble() * 2.4;
            double px = altarBase.getX() + 0.5 + Math.cos(angle) * rad;
            double py = altarBase.getY() + 0.4 + rand.nextDouble() * 6.0;
            double pz = altarBase.getZ() + 0.5 + Math.sin(angle) * rad;
            level.addParticle(
                    rand.nextBoolean() ? ParticleTypes.SNOWFLAKE : ParticleTypes.END_ROD,
                    px, py, pz,
                    0.0, 0.04 + rand.nextDouble() * 0.06, 0.0);
        }
    }

    private void setVisualState(VisualState next) {
        if (this.visualState != next) {
            this.visualState = next;
            syncToClient();
        }
    }

    private boolean updateProjectionSnapshot() {
        List<ItemStack> next = new ArrayList<>(6);
        for (ActiveTask t : activeTasks) {
            if (next.size() >= 6) {
                break;
            }
            if (!t.displayIcon.isEmpty()) {
                next.add(t.displayIcon.copyWithCount(1));
            }
        }
        if (next.size() != clientProjectionItems.size()) {
            clientProjectionItems = List.copyOf(next);
            return true;
        }
        for (int i = 0; i < next.size(); i++) {
            if (!ItemStack.isSameItemSameComponents(next.get(i), clientProjectionItems.get(i))) {
                clientProjectionItems = List.copyOf(next);
                return true;
            }
        }
        return false;
    }

    public List<SyncPermafrostPantheonGuiPayload.TaskEntry> buildGuiTaskEntries() {
        int limit = Math.min(32, activeTasks.size());
        List<SyncPermafrostPantheonGuiPayload.TaskEntry> list = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            ActiveTask t = activeTasks.get(i);
            list.add(new SyncPermafrostPantheonGuiPayload.TaskEntry(
                    t.displayIcon.copy(),
                    t.displayName,
                    GenesisTierHelper.formatExactOrCompact(t.parallelCount),
                    t.progressTicks,
                    t.totalTicks,
                    t.source == TaskSource.PATTERN,
                    t.waitingForOutputSpace,
                    t.waitingForPower));
        }
        return list;
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.pantheon.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PermafrostPantheonControllerMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence & Sync ====================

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
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putString("MinReservedAe", minReservedAeEnergy.toString());
        tag.putInt("VisualState", visualState.id());

        ListTag tasksTag = new ListTag();
        for (ActiveTask t : activeTasks) {
            tasksTag.add(t.save(registries));
        }
        tag.put("ActiveTasks", tasksTag);
        tag.putString("ByproductCraftAccum", completedCraftByproductAccumulator.toString());
    }

    public BigInteger getCompletedCraftByproductAccumulator() {
        return completedCraftByproductAccumulator;
    }

    public boolean hasEffectiveMultiplicationUnit() {
        return hasMultiplicationUnit && net.neoforged.fml.ModList.get().isLoaded("data_energistics");
    }

    public boolean hasEffectiveLightningMatrixUnit() {
        return hasLightningCollapseMatrixUnit && net.neoforged.fml.ModList.get().isLoaded("ae2lt");
    }

    private void produceMortalDevotionByproduct(BigInteger completedCount) {
        BigInteger count = (completedCount != null && completedCount.signum() > 0) ? completedCount : BigInteger.ONE;
        int interval = Math.max(1,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductCraftInterval());
        long bypAmount = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getPantheonByproductDevotionAmount();
        if (bypAmount <= 0L) {
            return;
        }
        BigInteger intervalBig = BigInteger.valueOf(interval);
        BigInteger combined = this.completedCraftByproductAccumulator.add(count);
        BigInteger[] divRem = combined.divideAndRemainder(intervalBig);
        this.completedCraftByproductAccumulator = divRem[1];
        if (divRem[0].signum() > 0) {
            IGrid grid = mainNode.getGrid();
            if (grid != null && mainNode.isActive()) {
                BigInteger outAmt = divRem[0].multiply(BigInteger.valueOf(bypAmount));
                GenesisTierHelper.insertBigIntBatched(
                        grid.getStorageService().getInventory(),
                        com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.MORTAL_DEVOTION,
                        outAmt,
                        Actionable.MODULATE,
                        actionSource);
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
        if (tag.contains("MinReservedAe")) {
            this.minReservedAeEnergy = AstralSpireEnergyFormat.parseSafe(tag.getString("MinReservedAe"));
        }
        this.visualState = VisualState.byId(tag.getInt("VisualState"));
        if (tag.contains("ByproductCraftAccum")) {
            this.completedCraftByproductAccumulator = AstralSpireEnergyFormat
                    .parseSafe(tag.getString("ByproductCraftAccum")).max(BigInteger.ZERO);
        }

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
        if (tag.contains("ClientProjections", Tag.TAG_LIST)) {
            ListTag projList = tag.getList("ClientProjections", Tag.TAG_COMPOUND);
            List<ItemStack> parsed = new ArrayList<>(projList.size());
            for (int i = 0; i < projList.size(); i++) {
                ItemStack st = ItemStack.parseOptional(registries, projList.getCompound(i));
                if (!st.isEmpty()) {
                    parsed.add(st);
                }
            }
            this.clientProjectionItems = List.copyOf(parsed);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putInt("VisualState", visualState.id());
        ListTag projList = new ListTag();
        for (ItemStack s : clientProjectionItems) {
            if (!s.isEmpty()) {
                projList.add(s.saveOptional(registries));
            }
        }
        tag.put("ClientProjections", projList);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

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
