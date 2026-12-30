package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.multiblock.MultiblockSpawnGuard;
import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.networking.events.GridPowerStorageStateChanged;
import appeng.api.networking.events.GridPowerStorageStateChanged.PowerEventType;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.compat.appflux.AppFluxBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper;
import com.sakurarina.sakuramemorial.machine.RedstoneControlMode;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.CoolantTier;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.IBigIntegerMEStorage;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;

/**
 * Master BlockEntity for the <b>Astral Convergence Spire</b> (星界聚能塔).
 * <ul>
 * <li>Occupies exactly 1 AE2 channel for the entire tower; stores zero power
 * internally.</li>
 * <li>Delegates AE/FE storage sequentially across independent cell
 * BlockEntities (overflow-proof).</li>
 * <li>Synchronizes ONLINE wireless state across back &amp; both 5×5 side
 * functional walls.</li>
 * <li>Enforces chunk-load-safe cached structure validation, distinct T1/T2/T3
 * coolant tiers,
 * T3 per-second (20-tick) vs T2/T1 per-tick consumption, optional AppFlux FE→ME
 * export,
 * and 4-stage central 7×7 visual state sync.</li>
 * </ul>
 */
public class AstralSpireControllerBlockEntity extends BlockEntity
        implements IAEPowerStorage, IStorageProvider, MenuProvider {

    public static final int INPUT_SLOTS = 16; // 4×4

    public enum VisualState {
        OFFLINE(0),
        STANDBY(1),
        GENERATING(2),
        FULL(3);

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
                case 2 -> GENERATING;
                case 3 -> FULL;
                default -> OFFLINE;
            };
        }
    }

    private static final IGridNodeListener<AstralSpireControllerBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(AstralSpireControllerBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(AstralSpireControllerBlockEntity host, IGridNode node, State state) {
            host.onGridStateChanged();
        }

        @Override
        public void onGridChanged(AstralSpireControllerBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }

        @Override
        public void onInWorldConnectionChanged(AstralSpireControllerBlockEntity host, IGridNode node) {
            host.onGridStateChanged();
        }
    };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;

    private final ItemStackHandler inputItems;
    private final AstralSpireDownloadConfig downloadConfig = new AstralSpireDownloadConfig();

    private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
    private boolean lastRedstonePowered = false;
    private int pulsePendingTicks = 0;

    // Auto-pull timers for the Download Unit
    private int coolantPullTimer = 0;
    private int solidPullTimer = 0;
    private int fluidPullTimer = 0;
    private int chemicalPullTimer = 0;

    // Cached structure formation state
    private boolean formed = false;
    private boolean validationDirty = true;
    private int ticksUntilValidation = 0;
    @Nullable
    private Component lastFailureReason = null;

    private List<BlockPos> aeCellPositions = List.of();
    private List<BlockPos> feCellPositions = List.of();
    private List<BlockPos> coolantUnitPositions = List.of();
    private List<BlockPos> solidFuelPositions = List.of();
    private List<BlockPos> fluidFuelPositions = List.of();
    private List<BlockPos> chemicalFuelPositions = List.of();
    private List<BlockPos> downloadUnitPositions = List.of();
    private List<BlockPos> uploadUnitPositions = List.of();
    private List<BlockPos> allFunctionalWallPositions = List.of();
    @Nullable
    private BlockPos linkUnitPos = null;
    @Nullable
    private BlockPos anchorUnitPos = null;
    private Set<ChunkPos> coveredChunks = Set.of();
    private boolean aeHasGenesis = false;
    private boolean feHasGenesis = false;

    // Runtime generation, fuel & coolant state
    private int burnTicksRemaining = 0;
    private int burnTicksMax = 0;
    private long activeFuelBaseAePerTick = 0L;
    private int activeFuelParallel = 0;

    private int activeCoolantTicksRemaining = 0;
    private double activeCoolantMultiplier = 1.0;
    private CoolantTier activeCoolantTier = CoolantTier.NONE;

    private BigInteger currentTotalGenAePerTick = BigInteger.ZERO;
    private BigInteger generatedAeByproductAccumulator = BigInteger.ZERO;
    private long currentPassiveAePerTick = 0L;
    private String currentDimKey = "gui.sakuramemorial.spire.dim.overworld_day";
    private String currentDimMultText = "×1";
    private long currentFuelAePerTick = 0L;

    private VisualState visualState = VisualState.OFFLINE;
    private boolean showVfx = true;
    private boolean showCustomModel = true;
    private int serverTickCounter = 0;
    private boolean lastSyncedWallOnline = false;

    public AstralSpireControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASTRAL_SPIRE_CONTROLLER.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get())
                .setInWorldNode(false)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0)
                .addService(IAEPowerStorage.class, this)
                .addService(IStorageProvider.class, this);
        this.actionSource = IActionSource.ofMachine(mainNode::getNode);

        this.inputItems = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return AstralSpireFuelHelper.isAllowedSolidFuel(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public boolean hasDownloadUnitInstalled() {
        return formed && !downloadUnitPositions.isEmpty();
    }

    public boolean hasUploadUnitInstalled() {
        return formed && !uploadUnitPositions.isEmpty();
    }

    public boolean hasAppFluxUploadActive() {
        return AppFluxBridge.isLoaded() && hasUploadUnitInstalled();
    }

    public AstralSpireDownloadConfig getDownloadConfig() {
        return downloadConfig;
    }

    public void markDownloadConfigChanged() {
        setChanged();
        syncToClient();
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public ItemStackHandler getInputItems() {
        return inputItems;
    }

    public RedstoneControlMode getRedstoneMode() {
        return redstoneMode;
    }

    public void cycleRedstoneMode(boolean reverse) {
        this.redstoneMode = reverse ? redstoneMode.previous() : redstoneMode.next();
        setChanged();
        syncToClient();
    }

    public void onNeighborRedstoneChanged() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        if (nowPowered && !lastRedstonePowered && redstoneMode == RedstoneControlMode.PULSE) {
            pulsePendingTicks = 200;
        }
        lastRedstonePowered = nowPowered;
    }

    private boolean isRedstoneAllowed() {
        if (level == null) {
            return true;
        }
        boolean powered = level.hasNeighborSignal(worldPosition);
        return switch (redstoneMode) {
            case IGNORE -> true;
            case HIGH -> powered;
            case LOW -> !powered;
            case PULSE -> pulsePendingTicks > 0;
        };
    }

    public Direction getFacing() {
        BlockState st = getBlockState();
        return st.hasProperty(AstralSpireControllerBlock.FACING)
                ? st.getValue(AstralSpireControllerBlock.FACING)
                : Direction.NORTH;
    }

    public boolean isFormed() {
        return formed;
    }

    public boolean isAeInfinite() {
        return formed && aeHasGenesis;
    }

    public boolean isFeInfinite() {
        return formed && feHasGenesis;
    }

    public boolean isGenesisCoolantDisabled() {
        return formed && (aeHasGenesis || feHasGenesis);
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

    public CoolantTier getActiveCoolantTier() {
        return activeCoolantTier;
    }

    public BigInteger getCurrentTotalGenAePerTick() {
        return currentTotalGenAePerTick;
    }

    public long getCurrentPassiveAePerTick() {
        return currentPassiveAePerTick;
    }

    public String getCurrentDimKey() {
        return currentDimKey;
    }

    public String getCurrentDimMultText() {
        return currentDimMultText;
    }

    public long getCurrentFuelAePerTick() {
        return currentFuelAePerTick;
    }

    public int getBurnTicksRemaining() {
        return burnTicksRemaining;
    }

    public int getBurnTicksMax() {
        return burnTicksMax;
    }

    @Nullable
    public Component getLastFailureReason() {
        return lastFailureReason;
    }

    public boolean isGridOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(AstralSpireControllerBlock.ONLINE) && st.getValue(AstralSpireControllerBlock.ONLINE);
        }
        return mainNode.isOnline();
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

    // ==================== Lifecycle ====================

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, AstralSpireControllerBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            lastRedstonePowered = level.hasNeighborSignal(worldPosition);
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
        updateIdlePowerUsage();
    }

    private void onGridStateChanged() {
        updateControllerAndWallBlockStates(false);
        setChanged();
    }

    public void syncQuantumLinkImmediately() {
        if (level == null || level.isClientSide || !formed || linkUnitPos == null || !level.isLoaded(linkUnitPos)) {
            return;
        }
        if (level.getBlockEntity(linkUnitPos) instanceof AstralSpireUnitBlockEntity linkUnit) {
            linkUnit.getQuantumLinkManager().sync(true, mainNode.getNode());
        }
    }

    private void disconnectQuantumLink() {
        if (level != null && !level.isClientSide && linkUnitPos != null && level.isLoaded(linkUnitPos)
                && level.getBlockEntity(linkUnitPos) instanceof AstralSpireUnitBlockEntity linkUnit) {
            linkUnit.disconnectQuantumLink();
        }
    }

    private void releaseAnchorChunks() {
        if (level != null && !level.isClientSide && anchorUnitPos != null && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof AstralSpireUnitBlockEntity anchorUnit) {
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

    // ==================== Structure Validation & Wireless Sharing
    // ====================

    private void performValidation() {
        if (level == null || level.isClientSide) {
            return;
        }
        AstralSpireBlueprint.ValidationResult result = AstralSpireBlueprint.validate(level, worldPosition, getFacing());
        if (result.status() == MultiblockBlueprint.Status.UNLOADED) {
            // Edge chunks not loaded yet: preserve formed state and retry later!
            validationDirty = true;
            ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMultiblockUnloadedRetryIntervalTicks();
            return;
        }
        validationDirty = false;
        ticksUntilValidation = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMultiblockRevalidateIntervalTicks();

        if (result.status() == MultiblockBlueprint.Status.VALID) {
            boolean wasFormed = this.formed;
            this.formed = true;
            MultiblockSpawnGuard.register(level, worldPosition, getFacing(), AstralSpireBlueprint.get());
            this.lastFailureReason = null;
            this.aeCellPositions = result.aeCellPositions();
            this.feCellPositions = result.feCellPositions();
            this.coolantUnitPositions = result.coolantUnitPositions();
            this.solidFuelPositions = result.solidFuelPositions();
            this.fluidFuelPositions = result.fluidFuelPositions();
            this.chemicalFuelPositions = result.chemicalFuelPositions();
            this.downloadUnitPositions = result.downloadUnitPositions();
            this.uploadUnitPositions = result.uploadUnitPositions();
            BlockPos prevAnchorPos = this.anchorUnitPos;
            BlockPos prevLinkPos = this.linkUnitPos;
            this.allFunctionalWallPositions = result.allFunctionalWallPositions();
            this.linkUnitPos = result.linkUnitPos();
            this.anchorUnitPos = result.anchorUnitPos();
            this.coveredChunks = MultiblockChunkLoadingService.computeCoveredChunks(
                    AstralSpireBlueprint.get(), worldPosition, getFacing());
            this.aeHasGenesis = result.aeHasGenesis();
            this.feHasGenesis = result.feHasGenesis();

            if (prevLinkPos != null && !prevLinkPos.equals(this.linkUnitPos)
                    && level.isLoaded(prevLinkPos)
                    && level.getBlockEntity(prevLinkPos) instanceof AstralSpireUnitBlockEntity oldLink) {
                oldLink.disconnectQuantumLink();
            }
            if (prevAnchorPos != null && !prevAnchorPos.equals(this.anchorUnitPos)
                    && level.isLoaded(prevAnchorPos)
                    && level.getBlockEntity(prevAnchorPos) instanceof AstralSpireUnitBlockEntity oldAnchor) {
                oldAnchor.releaseAllForcedChunks();
            }

            linkAllWallUnits();
            syncQuantumLinkImmediately();
            updateIdlePowerUsage();
            updateControllerAndWallBlockStates(true);
            IStorageProvider.requestUpdate(mainNode);
            if (!wasFormed) {
                emitPowerEvent(PowerEventType.PROVIDE_POWER);
                emitPowerEvent(PowerEventType.RECEIVE_POWER);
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
            this.lastFailureReason = result.failureReason();
            this.aeCellPositions = List.of();
            this.feCellPositions = List.of();
            this.coolantUnitPositions = List.of();
            this.solidFuelPositions = List.of();
            this.fluidFuelPositions = List.of();
            this.chemicalFuelPositions = List.of();
            this.downloadUnitPositions = List.of();
            this.uploadUnitPositions = List.of();
            this.allFunctionalWallPositions = List.of();
            this.linkUnitPos = null;
            this.anchorUnitPos = null;
            this.coveredChunks = Set.of();
            this.aeHasGenesis = false;
            this.feHasGenesis = false;
            this.currentTotalGenAePerTick = BigInteger.ZERO;
            this.activeCoolantTier = CoolantTier.NONE;
            updateIdlePowerUsage();
            setVisualState(VisualState.OFFLINE);
            updateControllerAndWallBlockStates(true);
            IStorageProvider.requestUpdate(mainNode);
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
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AstralSpireEnergyCellBlockEntity cell) {
                cell.setControllerPos(worldPosition);
                cell.setOnlineState(online);
            } else if (be instanceof AstralSpireUnitBlockEntity unit) {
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
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AstralSpireEnergyCellBlockEntity cell) {
                if (worldPosition.equals(cell.getControllerPos())) {
                    cell.setControllerPos(null);
                }
                cell.setOnlineState(false);
            } else if (be instanceof AstralSpireUnitBlockEntity unit) {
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
        if (next.hasProperty(AstralSpireControllerBlock.FORMED)
                && next.getValue(AstralSpireControllerBlock.FORMED) != formed) {
            next = next.setValue(AstralSpireControllerBlock.FORMED, formed);
        }
        if (next.hasProperty(AstralSpireControllerBlock.ONLINE)
                && next.getValue(AstralSpireControllerBlock.ONLINE) != online) {
            next = next.setValue(AstralSpireControllerBlock.ONLINE, online);
        }
        if (next != cur) {
            level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        }

        if (formed && (forceWalls || online != lastSyncedWallOnline)) {
            for (BlockPos pos : allFunctionalWallPositions) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof AstralSpireEnergyCellBlockEntity cell) {
                    cell.setOnlineState(online);
                } else if (be instanceof AstralSpireUnitBlockEntity unit) {
                    unit.setOnlineState(online);
                }
            }
            lastSyncedWallOnline = online;
        }
    }

    // ==================== Coolant Distinct Tier Guard ====================

    /**
     * Enforces distinct T1 / T2 / T3 binding across up to 3 coolant units:
     * no two coolant units in the same tower may hold the same coolant tier.
     */
    public boolean canCoolantUnitAcceptTier(BlockPos askingUnitPos, CoolantTier candidateTier) {
        if (candidateTier == CoolantTier.NONE || level == null) {
            return false;
        }
        for (BlockPos pos : coolantUnitPositions) {
            if (pos.equals(askingUnitPos) || !level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit
                    && unit.getHeldCoolantTier() == candidateTier) {
                return false;
            }
        }
        return true;
    }

    /**
     * Snapshot of stored coolant amounts by tier [T1, T2, T3] and capacities [T1,
     * T2, T3] for GUI display (includes both fluid and Mekanism chemical coolants).
     */
    public int[] getCoolantTierAmountsMb() {
        int[] amounts = new int[4]; // index 1=T1, 2=T2, 3=T3
        if (level == null || !formed) {
            return amounts;
        }
        for (BlockPos pos : coolantUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit) {
                if (unit.getCoolantTank() != null && !unit.getCoolantTank().isEmpty()) {
                    FluidStack fs = unit.getCoolantTank().getFluid();
                    CoolantTier tier = AstralSpireFuelHelper.resolveCoolantTier(fs);
                    if (tier != CoolantTier.NONE && amounts[tier.rank()] == 0) {
                        amounts[tier.rank()] = fs.getAmount();
                    }
                } else if (unit.getChemicalHandler() != null
                        && !unit.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
                    ResourceLocation chemId = unit.getChemicalHandler().getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
                    CoolantTier tier = AstralSpireFuelHelper.resolveChemicalCoolantTier(chemId);
                    if (tier != CoolantTier.NONE && amounts[tier.rank()] == 0) {
                        long amt = unit.getChemicalHandler().getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                        amounts[tier.rank()] = (int) Math.min(Integer.MAX_VALUE, amt);
                    }
                } else if (unit.hasSolidCoolantStored()) {
                    ItemStack first = unit.getFirstSolidCoolantStack();
                    CoolantTier tier = AstralSpireFuelHelper.resolveSolidCoolantTier(first);
                    if (tier != CoolantTier.NONE && amounts[tier.rank()] == 0) {
                        int count = unit.getTotalSolidCoolantCount();
                        int maxCap = Math.max(1, AstralSpireUnitBlockEntity.SOLID_COOLANT_SLOTS * first.getMaxStackSize());
                        long scaled = ((long) count * AstralSpireUnitBlockEntity.TANK_CAPACITY_MB) / maxCap;
                        amounts[tier.rank()] = (int) Math.max(1L, Math.min(AstralSpireUnitBlockEntity.TANK_CAPACITY_MB, scaled));
                    }
                }
            }
        }
        return amounts;
    }

    // ==================== Server Tick ====================

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        serverTickCounter++;

        // 1. Cached / periodic validation
        if (validationDirty || ticksUntilValidation <= 0) {
            performValidation();
        } else {
            ticksUntilValidation--;
        }

        if (pulsePendingTicks > 0) {
            pulsePendingTicks--;
        }

        if (!formed) {
            currentTotalGenAePerTick = BigInteger.ZERO;
            currentPassiveAePerTick = 0L;
            currentFuelAePerTick = 0L;
            activeCoolantTier = CoolantTier.NONE;
            setVisualState(VisualState.OFFLINE);
            return;
        }

        updateControllerAndWallBlockStates(false);
        boolean online = isGridOnline();

        if (level.getGameTime() % 20L == 0L) {
            syncQuantumLinkImmediately();
        }
        if (anchorUnitPos != null && level instanceof ServerLevel serverLevel && level.isLoaded(anchorUnitPos)
                && level.getBlockEntity(anchorUnitPos) instanceof AstralSpireUnitBlockEntity anchorUnit) {
            anchorUnit.syncAnchorChunks(serverLevel, true, online, coveredChunks);
        }

        boolean genesisAe = aeHasGenesis;
        boolean genesisFe = feHasGenesis;
        boolean anyGenesis = genesisAe || genesisFe;

        // 1c. Download Unit auto-pull (coolants & whitelisted fuels from ME Network)
        if (online && !downloadUnitPositions.isEmpty()) {
            tickDownloadUnitAutoPull(anyGenesis);
        }

        // 2. Upload Unit: Coolant Byproduct -> ME push (AppFlux FE is directly mounted as MEStorage via IStorageProvider)
        if (online && hasUploadUnitInstalled() && !coolantUnitPositions.isEmpty() && serverTickCounter % 5 == 0) {
            pushCoolantByproductsToMe();
        }

        // 3. Push FE from FE cells to adjacent external FE receivers every tick
        if (!feCellPositions.isEmpty()) {
            for (BlockPos fePos : feCellPositions) {
                if (level.isLoaded(fePos)
                        && level.getBlockEntity(fePos) instanceof AstralSpireEnergyCellBlockEntity feCell) {
                    feCell.pushFeToAdjacentReceivers();
                }
            }
        }

        // 3b. Fully infinite Genesis mode (Genesis AE and either no FE cells or Genesis
        // FE):
        // Unlimited AE/FE supply, coolant mechanism completely disabled, no fuel
        // consumed.
        if (genesisAe && (feCellPositions.isEmpty() || genesisFe)) {
            this.currentPassiveAePerTick = 0L;
            this.currentFuelAePerTick = 0L;
            this.activeCoolantTier = CoolantTier.NONE;
            this.currentTotalGenAePerTick = GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
            if (online) {
                long bypAmount = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                        .getSpireByproductVoltaicAmount();
                IGrid grid = mainNode.getGrid();
                if (bypAmount > 0L && grid != null && mainNode.isActive()) {
                    GenesisTierHelper.insertBigIntBatched(
                            grid.getStorageService().getInventory(),
                            com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VOLTAIC_SURGE,
                            BigInteger.valueOf(bypAmount).multiply(BigInteger.valueOf(64L)),
                            Actionable.MODULATE,
                            actionSource);
                }
            }
            setVisualState(VisualState.FULL);
            return;
        }

        // 4. Compute passive breakdown (always up-to-date for GUI display)
        BlockPos apexAbove = MultiblockBlueprint.toWorldPos(worldPosition, AstralSpireBlueprint.APEX_ABOVE_LOCAL,
                getFacing());
        AstralSpireFuelHelper.PassiveBreakdown passive = AstralSpireFuelHelper.computePassive(level, worldPosition,
                apexAbove);
        this.currentPassiveAePerTick = passive.passiveAePerTick();
        this.currentDimKey = passive.dimKey();
        this.currentDimMultText = passive.multiplierText();

        // 5. Check Full-Storage State & Redstone Pause
        boolean storageFull = isTotalStorageFull();
        boolean canAppFluxAccept = false;

        if (!isRedstoneAllowed()) {
            currentTotalGenAePerTick = BigInteger.ZERO;
            currentFuelAePerTick = 0L;
            if (storageFull) {
                setVisualState(VisualState.FULL);
            } else if (online || getTotalAeStored().signum() > 0 || getTotalFeStored().signum() > 0) {
                setVisualState(VisualState.STANDBY);
            } else {
                setVisualState(VisualState.OFFLINE);
            }
            return;
        }

        if (storageFull && !canAppFluxAccept) {
            currentTotalGenAePerTick = BigInteger.ZERO;
            currentFuelAePerTick = 0L;
            if (anyGenesis) {
                this.activeCoolantTier = CoolantTier.NONE;
            }
            setVisualState(VisualState.FULL);
            return;
        }

        // 6. Coolant consumption (disabled whenever a valid Genesis cell is installed;
        // otherwise T3 -> T2 -> T1)
        CoolantTier prevCoolant = this.activeCoolantTier;
        this.activeCoolantTier = anyGenesis ? CoolantTier.NONE : consumeCoolantTick();
        if (this.activeCoolantTier != prevCoolant) {
            syncToClient();
        }

        // 7. Fuel consumption & burn step
        int speedMult = 1;
        if (burnTicksRemaining <= 0) {
            consumeNextFuelBatch();
        }
        long fuelAeThisTick = 0L;
        if (burnTicksRemaining > 0) {
            int step = Math.min(burnTicksRemaining, speedMult);
            fuelAeThisTick = safeMultiplyLong(activeFuelBaseAePerTick, step);
            burnTicksRemaining -= step;
            if (burnTicksRemaining <= 0) {
                burnTicksRemaining = 0;
                burnTicksMax = 0;
                activeFuelBaseAePerTick = 0L;
                activeFuelParallel = 0;
            }
        }
        this.currentFuelAePerTick = fuelAeThisTick;

        // 8. Final generation = (Passive + Fuel) * CoolantMultiplier (exact BigDecimal)
        BigInteger baseGen = BigInteger.valueOf(passive.passiveAePerTick())
                .add(BigInteger.valueOf(fuelAeThisTick));
        BigInteger totalGenAe = (activeCoolantTier == CoolantTier.NONE || activeCoolantMultiplier <= 0.0)
                ? baseGen
                : new java.math.BigDecimal(baseGen)
                        .multiply(java.math.BigDecimal.valueOf(activeCoolantMultiplier))
                        .toBigInteger();
        this.currentTotalGenAePerTick = totalGenAe;

        // 9. Deposit AE sequentially into finite AE cells + FE (1 AE = 2 FE) into
        // finite FE cells / AppFlux
        if (totalGenAe.signum() > 0) {
            if (!genesisAe) {
                depositAeToTower(totalGenAe);
            }
            if (!genesisFe) {
                BigInteger genFe = totalGenAe.multiply(BigInteger.valueOf(AstralSpireFuelHelper.FE_PER_AE));
                if (!feCellPositions.isEmpty()) {
                    depositFeToTower(genFe);
                }
            }
            if (online) {
                produceVoltaicSurgeByproduct(totalGenAe);
            }
        }

        // 10. Update visual state (FULL if just reached 100%, else GENERATING)
        if (isTotalStorageFull() && !canAppFluxAccept) {
            setVisualState(VisualState.FULL);
        } else {
            setVisualState(VisualState.GENERATING);
        }

        if (serverTickCounter % 20 == 0) {
            setChanged();
        }
    }

    private CoolantTier consumeCoolantTick() {
        // Active batch coolant window still ticking down (supported for ANY tier T1..T3)
        if (activeCoolantTicksRemaining > 0 && activeCoolantTier != CoolantTier.NONE) {
            activeCoolantTicksRemaining--;
            return activeCoolantTier;
        }
        activeCoolantTicksRemaining = 0;
        activeCoolantMultiplier = 1.0;

        if (level == null || coolantUnitPositions.isEmpty()) {
            return CoolantTier.NONE;
        }

        // Select highest-priority coolant with sufficient amount (fluid, chemical, or solid):
        // tier DESC -> multiplier DESC -> whitelist order ASC
        AstralSpireUnitBlockEntity bestUnit = null;
        FluidTank bestFluidTank = null;
        IPhasorChemicalHandler bestChemHandler = null;
        ItemStackHandler bestSolidInv = null;
        AstralSpireFuelHelper.CoolantSpec bestSpec = null;

        for (BlockPos pos : coolantUnitPositions) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit)) {
                continue;
            }

            // 1. Fluid coolant input
            if (unit.getCoolantTank() != null && !unit.getCoolantTank().isEmpty()) {
                FluidTank tank = unit.getCoolantTank();
                AstralSpireFuelHelper.CoolantSpec spec = AstralSpireFuelHelper.resolveCoolantSpec(tank.getFluid());
                if (spec != null && tank.getFluidAmount() >= spec.mbPerInterval()
                        && canAcceptCoolantByproduct(unit, spec)) {
                    if (bestSpec == null || isHigherCoolantPriority(spec, bestSpec)) {
                        bestSpec = spec;
                        bestUnit = unit;
                        bestFluidTank = tank;
                        bestChemHandler = null;
                        bestSolidInv = null;
                    }
                }
            }

            // 2. Mekanism chemical coolant input
            if (unit.getChemicalHandler() != null
                    && !unit.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
                IPhasorChemicalHandler chem = unit.getChemicalHandler();
                ResourceLocation chemId = chem.getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
                long chemAmt = chem.getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                AstralSpireFuelHelper.CoolantSpec spec = AstralSpireFuelHelper.resolveChemicalCoolantSpec(chemId);
                if (spec != null && chemAmt >= spec.mbPerInterval()
                        && canAcceptCoolantByproduct(unit, spec)) {
                    if (bestSpec == null || isHigherCoolantPriority(spec, bestSpec)) {
                        bestSpec = spec;
                        bestUnit = unit;
                        bestFluidTank = null;
                        bestChemHandler = chem;
                        bestSolidInv = null;
                    }
                }
            }

            // 3. Solid coolant input
            if (unit.getSolidCoolantInventory() != null && unit.hasSolidCoolantStored()) {
                ItemStack first = unit.getFirstSolidCoolantStack();
                AstralSpireFuelHelper.CoolantSpec spec = AstralSpireFuelHelper.resolveSolidCoolantSpec(first);
                if (spec != null && unit.getTotalSolidCoolantCount() >= spec.mbPerInterval()
                        && canAcceptCoolantByproduct(unit, spec)) {
                    if (bestSpec == null || isHigherCoolantPriority(spec, bestSpec)) {
                        bestSpec = spec;
                        bestUnit = unit;
                        bestFluidTank = null;
                        bestChemHandler = null;
                        bestSolidInv = unit.getSolidCoolantInventory();
                    }
                }
            }
        }

        if (bestUnit != null && bestSpec != null) {
            boolean consumed = false;
            if (bestFluidTank != null) {
                FluidStack drained = bestFluidTank.drain(bestSpec.mbPerInterval(), IFluidHandler.FluidAction.EXECUTE);
                consumed = drained.getAmount() >= bestSpec.mbPerInterval();
            } else if (bestChemHandler != null) {
                long drained = PhasorChemicalBridge.drainChemical(
                        bestChemHandler, IPhasorChemicalHandler.INPUT_TANK, bestSpec.mbPerInterval());
                consumed = drained >= bestSpec.mbPerInterval();
            } else if (bestSolidInv != null) {
                int need = bestSpec.mbPerInterval();
                int taken = 0;
                for (int i = 0; i < bestSolidInv.getSlots() && taken < need; i++) {
                    ItemStack st = bestSolidInv.getStackInSlot(i);
                    if (!st.isEmpty() && st.getItem() == bestSpec.item()) {
                        ItemStack ext = bestSolidInv.extractItem(i, need - taken, false);
                        taken += ext.getCount();
                    }
                }
                consumed = taken >= need;
            }
            if (consumed) {
                if (bestSpec.hasByproduct() && bestSpec.byproduct() != null) {
                    emitCoolantByproduct(bestUnit, bestSpec.byproduct());
                }
                activeCoolantTicksRemaining = Math.max(0, bestSpec.intervalTicks() - 1);
                activeCoolantMultiplier = bestSpec.multiplier();
                return bestSpec.coolantTier();
            }
        }
        return CoolantTier.NONE;
    }

    private boolean canAcceptCoolantByproduct(
            AstralSpireUnitBlockEntity unit,
            AstralSpireFuelHelper.CoolantSpec spec
    ) {
        if (!spec.hasByproduct() || spec.byproduct() == null
                || !com.sakurarina.sakuramemorial.config.SakuraServerConfig.isSpireCoolantByproductBlockWhenFull()) {
            return true;
        }
        AstralSpireFuelHelper.CoolantByproductSpec bp = spec.byproduct();
        long remaining = bp.amountMb();

        // Check if Upload Unit can push directly to ME storage
        if (hasUploadUnitInstalled() && isGridOnline()) {
            IGrid grid = mainNode.getGrid();
            if (grid != null) {
                MEStorage storage = grid.getStorageService().getInventory();
                if (!bp.isChemical()) {
                    Fluid f = BuiltInRegistries.FLUID.get(bp.id());
                    if (f != Fluids.EMPTY) {
                        long simMe = storage.insert(AEFluidKey.of(f), remaining, Actionable.SIMULATE, actionSource);
                        remaining -= Math.min(remaining, simMe);
                    }
                } else if (PhasorChemicalBridge.isMekanismLoaded() && PhasorChemicalBridge.isAppMekLoaded()) {
                    appeng.api.stacks.AEKey key = PhasorChemicalBridge.createAeKeyById(bp.id());
                    if (key != null) {
                        long simMe = storage.insert(key, remaining, Actionable.SIMULATE, actionSource);
                        remaining -= Math.min(remaining, simMe);
                    }
                }
            }
        }
        if (remaining <= 0L) {
            return true;
        }

        // Check unit byproduct output tank capacity
        if (!bp.isChemical()) {
            Fluid f = BuiltInRegistries.FLUID.get(bp.id());
            if (f == Fluids.EMPTY || unit.getCoolantByproductTank() == null) {
                return false;
            }
            int fit = unit.getCoolantByproductTank().fill(
                    new FluidStack(f, (int) Math.min(Integer.MAX_VALUE, remaining)),
                    IFluidHandler.FluidAction.SIMULATE);
            return fit >= remaining;
        } else {
            return unit.getChemicalHandler() != null
                    && PhasorChemicalBridge.canFitOutputChemicalById(unit.getChemicalHandler(), bp.id(), remaining, false);
        }
    }

    private void emitCoolantByproduct(
            AstralSpireUnitBlockEntity unit,
            AstralSpireFuelHelper.CoolantByproductSpec bp
    ) {
        long remaining = bp.amountMb();
        if (remaining <= 0L) {
            return;
        }

        // 1. If Upload Unit is installed & online, export directly to ME storage first
        if (hasUploadUnitInstalled() && isGridOnline()) {
            IGrid grid = mainNode.getGrid();
            if (grid != null) {
                MEStorage storage = grid.getStorageService().getInventory();
                if (!bp.isChemical()) {
                    Fluid f = BuiltInRegistries.FLUID.get(bp.id());
                    if (f != Fluids.EMPTY) {
                        long inserted = storage.insert(AEFluidKey.of(f), remaining, Actionable.MODULATE, actionSource);
                        remaining -= Math.min(remaining, inserted);
                    }
                } else if (PhasorChemicalBridge.isMekanismLoaded() && PhasorChemicalBridge.isAppMekLoaded()) {
                    appeng.api.stacks.AEKey key = PhasorChemicalBridge.createAeKeyById(bp.id());
                    if (key != null) {
                        long inserted = storage.insert(key, remaining, Actionable.MODULATE, actionSource);
                        remaining -= Math.min(remaining, inserted);
                    }
                }
            }
        }

        if (remaining <= 0L) {
            return;
        }

        // 2. Buffer remainder in the coolant unit's byproduct output tank (overflow discarded when full)
        if (!bp.isChemical()) {
            Fluid f = BuiltInRegistries.FLUID.get(bp.id());
            if (f != Fluids.EMPTY && unit.getCoolantByproductTank() != null) {
                unit.getCoolantByproductTank().fill(
                        new FluidStack(f, (int) Math.min(Integer.MAX_VALUE, remaining)),
                        IFluidHandler.FluidAction.EXECUTE);
            }
        } else if (unit.getChemicalHandler() != null) {
            PhasorChemicalBridge.fillOutputChemicalById(unit.getChemicalHandler(), bp.id(), remaining, false);
        }
    }

    private void pushCoolantByproductsToMe() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || level == null) {
            return;
        }
        MEStorage storage = grid.getStorageService().getInventory();
        for (BlockPos pos : coolantUnitPositions) {
            if (!level.isLoaded(pos)
                    || !(level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit)) {
                continue;
            }
            // Fluid byproduct buffer -> ME
            FluidTank bpTank = unit.getCoolantByproductTank();
            if (bpTank != null && !bpTank.isEmpty()) {
                FluidStack fs = bpTank.getFluid();
                AEFluidKey key = AEFluidKey.of(fs.getFluid());
                long sim = storage.insert(key, fs.getAmount(), Actionable.SIMULATE, actionSource);
                if (sim > 0L) {
                    long inserted = storage.insert(key, sim, Actionable.MODULATE, actionSource);
                    if (inserted > 0L) {
                        bpTank.drain((int) Math.min(Integer.MAX_VALUE, inserted), IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
            // Chemical byproduct buffer -> ME (via Applied Mekanistics)
            IPhasorChemicalHandler chem = unit.getChemicalHandler();
            if (chem != null && !chem.isTankEmpty(IPhasorChemicalHandler.OUTPUT_TANK)) {
                PhasorChemicalBridge.exportChemicalToAe(
                        chem, IPhasorChemicalHandler.OUTPUT_TANK, grid, storage, actionSource);
            }
        }
    }

    private static boolean isHigherCoolantPriority(
            AstralSpireFuelHelper.CoolantSpec candidate,
            AstralSpireFuelHelper.CoolantSpec current
    ) {
        if (candidate.tier() != current.tier()) {
            return candidate.tier() > current.tier();
        }
        int multCmp = Double.compare(candidate.multiplier(), current.multiplier());
        if (multCmp != 0) {
            return multCmp > 0;
        }
        return candidate.orderIndex() < current.orderIndex();
    }

    private void tickDownloadUnitAutoPull(boolean anyGenesis) {
        IGrid grid = mainNode.getGrid();
        if (grid == null || level == null) {
            return;
        }
        MEStorage storage = grid.getStorageService().getInventory();

        // 1. Coolant auto-pull (skipped when Genesis disables coolant mechanics)
        if (!anyGenesis && !coolantUnitPositions.isEmpty()) {
            if (coolantPullTimer > 0) {
                coolantPullTimer--;
            } else {
                coolantPullTimer = Math.max(0, downloadConfig.getCoolantIntervalTicks() - 1);
                pullCoolantsFromMe(storage);
            }
        }

        // 2. Solid fuel auto-pull (whitelisted items only)
        if (downloadConfig.isSolidFuelEnabled()) {
            if (solidPullTimer > 0) {
                solidPullTimer--;
            } else {
                solidPullTimer = Math.max(0, downloadConfig.getSolidFuelIntervalTicks() - 1);
                pullSolidFuelsFromMe(storage);
            }
        }

        // 3. Fluid fuel auto-pull (whitelisted fluids only)
        if (downloadConfig.isFluidFuelEnabled() && !fluidFuelPositions.isEmpty()) {
            if (fluidPullTimer > 0) {
                fluidPullTimer--;
            } else {
                fluidPullTimer = Math.max(0, downloadConfig.getFluidFuelIntervalTicks() - 1);
                pullFluidFuelsFromMe(storage);
            }
        }

        // 4. Chemical fuel auto-pull (whitelisted chemicals; requires Mekanism +
        // Applied Mekanistics)
        if (downloadConfig.isChemicalFuelEnabled()
                && !chemicalFuelPositions.isEmpty()
                && PhasorChemicalBridge.isMekanismLoaded()
                && PhasorChemicalBridge.isAppMekLoaded()) {
            if (chemicalPullTimer > 0) {
                chemicalPullTimer--;
            } else {
                chemicalPullTimer = Math.max(0, downloadConfig.getChemicalFuelIntervalTicks() - 1);
                pullChemicalFuelsFromMe(storage);
            }
        }
    }

    private void pullCoolantsFromMe(MEStorage storage) {
        int batch = downloadConfig.getCoolantBatchMb();
        if (batch <= 0)
            return;

        for (int tierRank = 3; tierRank >= 1; tierRank--) {
            if (!downloadConfig.isCoolantEnabled(tierRank))
                continue;
            int targetMb = downloadConfig.getCoolantTargetMb(tierRank);
            if (targetMb <= 0)
                continue;
            List<AstralSpireFuelHelper.CoolantSpec> tierCoolants = AstralSpireFuelHelper.getCoolantsForTier(tierRank);
            if (tierCoolants.isEmpty())
                continue;

            CoolantTier tier = CoolantTier.fromRank(tierRank);
            ResourceLocation selectedId = downloadConfig.getSelectedCoolant(tierRank);
            AstralSpireFuelHelper.CoolantSpec selectedSpec = null;
            if (selectedId != null) {
                for (AstralSpireFuelHelper.CoolantSpec spec : tierCoolants) {
                    if (spec.id().equals(selectedId)) {
                        selectedSpec = spec;
                        break;
                    }
                }
            }

            AstralSpireUnitBlockEntity existingUnit = null;
            for (BlockPos pos : coolantUnitPositions) {
                if (!level.isLoaded(pos))
                    continue;
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                        && u.getHeldCoolantTier() == tier) {
                    existingUnit = u;
                    break;
                }
            }

            if (existingUnit != null) {
                if (existingUnit.getCoolantTank() != null && !existingUnit.getCoolantTank().isEmpty()) {
                    FluidTank tank = existingUnit.getCoolantTank();
                    Fluid heldFluid = AstralSpireFuelHelper.normalizeToSource(tank.getFluid().getFluid());
                    if (selectedSpec != null && (selectedSpec.isChemical() || heldFluid != selectedSpec.fluid())) {
                        continue;
                    }
                    int cur = tank.getFluidAmount();
                    int need = Math.min(batch, Math.min(targetMb - cur, tank.getSpace()));
                    if (need <= 0 || heldFluid == Fluids.EMPTY)
                        continue;
                    tryPullFluidIntoTank(storage, heldFluid, tank, need);
                } else if (existingUnit.getChemicalHandler() != null
                        && !existingUnit.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)
                        && PhasorChemicalBridge.isMekanismLoaded()
                        && PhasorChemicalBridge.isAppMekLoaded()) {
                    IPhasorChemicalHandler chem = existingUnit.getChemicalHandler();
                    ResourceLocation heldId = chem.getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
                    if (heldId == null)
                        continue;
                    if (selectedSpec != null && (!selectedSpec.isChemical() || !heldId.equals(selectedSpec.id()))) {
                        continue;
                    }
                    long cur = chem.getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                    long space = Math.max(0L, chem.getTankCapacity(IPhasorChemicalHandler.INPUT_TANK) - cur);
                    long need = Math.min(batch, Math.min(targetMb - cur, space));
                    if (need <= 0L)
                        continue;
                    PhasorChemicalBridge.pullChemicalFromAe(
                            chem, IPhasorChemicalHandler.INPUT_TANK, heldId, need, storage, actionSource);
                } else if (existingUnit.hasSolidCoolantStored() && existingUnit.getSolidCoolantInventory() != null) {
                    ItemStack held = existingUnit.getFirstSolidCoolantStack();
                    if (selectedSpec != null && (!selectedSpec.isSolid() || held.getItem() != selectedSpec.item())) {
                        continue;
                    }
                    int cur = existingUnit.getTotalSolidCoolantCount();
                    int maxCap = AstralSpireUnitBlockEntity.SOLID_COOLANT_SLOTS * held.getMaxStackSize();
                    int cappedTarget = Math.min(targetMb, maxCap);
                    int need = Math.min(batch, cappedTarget - cur);
                    if (need <= 0)
                        continue;
                    tryPullSolidCoolantIntoUnit(storage, held.getItem(), existingUnit.getSolidCoolantInventory(), need);
                }
                continue;
            }

            AstralSpireUnitBlockEntity emptyUnit = null;
            for (BlockPos pos : coolantUnitPositions) {
                if (!level.isLoaded(pos))
                    continue;
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                        && !u.hasAnyCoolantInput()
                        && canCoolantUnitAcceptTier(pos, tier)) {
                    emptyUnit = u;
                    break;
                }
            }
            if (emptyUnit == null)
                continue;

            int need = Math.min(batch, Math.min(targetMb, AstralSpireUnitBlockEntity.TANK_CAPACITY_MB));
            if (need <= 0)
                continue;
            if (selectedSpec != null) {
                tryPullCoolantSpecIntoUnit(storage, selectedSpec, emptyUnit, need);
            } else {
                for (AstralSpireFuelHelper.CoolantSpec spec : tierCoolants) {
                    if (tryPullCoolantSpecIntoUnit(storage, spec, emptyUnit, need) > 0L) {
                        break;
                    }
                }
            }
        }
    }

    private long tryPullCoolantSpecIntoUnit(
            MEStorage storage,
            AstralSpireFuelHelper.CoolantSpec spec,
            AstralSpireUnitBlockEntity unit,
            int need
    ) {
        if (spec.isSolid()) {
            if (spec.item() == null || unit.getSolidCoolantInventory() == null) {
                return 0L;
            }
            int maxCap = AstralSpireUnitBlockEntity.SOLID_COOLANT_SLOTS * spec.item().getDefaultMaxStackSize();
            return tryPullSolidCoolantIntoUnit(storage, spec.item(), unit.getSolidCoolantInventory(), Math.min(need, maxCap));
        }
        if (!spec.isChemical()) {
            if (spec.fluid() == null || unit.getCoolantTank() == null) {
                return 0L;
            }
            return tryPullFluidIntoTank(storage, spec.fluid(), unit.getCoolantTank(), need);
        }
        if (unit.getChemicalHandler() == null
                || !PhasorChemicalBridge.isMekanismLoaded()
                || !PhasorChemicalBridge.isAppMekLoaded()) {
            return 0L;
        }
        return PhasorChemicalBridge.pullChemicalFromAe(
                unit.getChemicalHandler(), IPhasorChemicalHandler.INPUT_TANK, spec.id(), need, storage, actionSource);
    }

    private int tryPullSolidCoolantIntoUnit(
            MEStorage storage,
            net.minecraft.world.item.Item item,
            ItemStackHandler inv,
            int need
    ) {
        if (item == net.minecraft.world.item.Items.AIR || need <= 0) {
            return 0;
        }
        ItemStack template = new ItemStack(item);
        AEItemKey key = AEItemKey.of(template);
        long sim = storage.extract(key, need, Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return 0;
        }
        long extracted = storage.extract(key, sim, Actionable.MODULATE, actionSource);
        if (extracted <= 0L) {
            return 0;
        }
        int rem = insertIntoHandler(inv, template, (int) extracted);
        if (rem > 0) {
            storage.insert(key, rem, Actionable.MODULATE, actionSource);
        }
        return (int) extracted - rem;
    }

    private int tryPullFluidIntoTank(MEStorage storage, Fluid fluid, FluidTank tank, int need) {
        if (fluid == Fluids.EMPTY || need <= 0) {
            return 0;
        }
        AEFluidKey key = AEFluidKey.of(fluid);
        long sim = storage.extract(key, need, Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return 0;
        }
        int fit = tank.fill(new FluidStack(fluid, (int) sim), IFluidHandler.FluidAction.SIMULATE);
        if (fit <= 0) {
            return 0;
        }
        long taken = storage.extract(key, fit, Actionable.MODULATE, actionSource);
        if (taken > 0L) {
            return tank.fill(new FluidStack(fluid, (int) taken), IFluidHandler.FluidAction.EXECUTE);
        }
        return 0;
    }

    private void pullSolidFuelsFromMe(MEStorage storage) {
        int batch = downloadConfig.getSolidFuelBatchCount();
        int targetPerItem = downloadConfig.getSolidFuelTargetCount();
        if (batch <= 0 || targetPerItem <= 0)
            return;

        List<ItemStack> filters = downloadConfig.getActiveSolidFilters();
        if (filters.isEmpty())
            return;

        int budget = batch;
        for (ItemStack filter : filters) {
            if (budget <= 0)
                break;
            if (!AstralSpireFuelHelper.isAllowedSolidFuel(filter))
                continue;

            int existing = countSolidFuelItem(filter);
            int need = Math.min(budget, targetPerItem - existing);
            if (need <= 0)
                continue;

            AEItemKey key = AEItemKey.of(filter);
            long sim = storage.extract(key, need, Actionable.SIMULATE, actionSource);
            if (sim <= 0L)
                continue;

            long extracted = storage.extract(key, sim, Actionable.MODULATE, actionSource);
            if (extracted <= 0L)
                continue;

            int remaining = (int) extracted;
            // Fill Solid Fuel Units first, then controller 4×4 input grid
            for (BlockPos pos : solidFuelPositions) {
                if (remaining <= 0)
                    break;
                if (!level.isLoaded(pos))
                    continue;
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                        && u.getSolidFuelInventory() != null) {
                    remaining = insertIntoHandler(u.getSolidFuelInventory(), filter, remaining);
                }
            }
            if (remaining > 0) {
                remaining = insertIntoHandler(inputItems, filter, remaining);
            }
            if (remaining > 0) {
                storage.insert(key, remaining, Actionable.MODULATE, actionSource);
            }
            int inserted = (int) extracted - remaining;
            if (inserted > 0) {
                budget -= inserted;
                setChanged();
            }
        }
    }

    private int countSolidFuelItem(ItemStack target) {
        int count = 0;
        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack s = inputItems.getStackInSlot(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, target)) {
                count += s.getCount();
            }
        }
        for (BlockPos pos : solidFuelPositions) {
            if (!level.isLoaded(pos))
                continue;
            if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                    && u.getSolidFuelInventory() != null) {
                var inv = u.getSolidFuelInventory();
                for (int i = 0; i < inv.getSlots(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, target)) {
                        count += s.getCount();
                    }
                }
            }
        }
        return count;
    }

    private static int insertIntoHandler(ItemStackHandler handler, ItemStack template, int amount) {
        int rem = amount;
        for (int i = 0; i < handler.getSlots() && rem > 0; i++) {
            ItemStack toInsert = template.copyWithCount(Math.min(rem, template.getMaxStackSize()));
            ItemStack leftover = handler.insertItem(i, toInsert, false);
            int inserted = toInsert.getCount() - leftover.getCount();
            rem -= inserted;
        }
        return rem;
    }

    private void pullFluidFuelsFromMe(MEStorage storage) {
        int batch = downloadConfig.getFluidFuelBatchMb();
        int targetMb = downloadConfig.getFluidFuelTargetMb();
        if (batch <= 0 || targetMb <= 0)
            return;

        List<ResourceLocation> filters = downloadConfig.getActiveFluidFilters();
        if (filters.isEmpty())
            return;

        int budget = batch;
        for (ResourceLocation id : filters) {
            if (budget <= 0)
                break;
            Fluid fluid = BuiltInRegistries.FLUID.get(id);
            if (fluid == Fluids.EMPTY || !AstralSpireFuelHelper.isAllowedFluidFuel(new FluidStack(fluid, 1))) {
                continue;
            }
            int existing = 0;
            for (BlockPos pos : fluidFuelPositions) {
                if (!level.isLoaded(pos))
                    continue;
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u && u.getFluidFuelTank() != null) {
                    FluidStack fs = u.getFluidFuelTank().getFluid();
                    if (!fs.isEmpty() && fs.getFluid() == fluid) {
                        existing += fs.getAmount();
                    }
                }
            }
            int need = Math.min(budget, targetMb - existing);
            if (need <= 0)
                continue;

            AEFluidKey key = AEFluidKey.of(fluid);
            long sim = storage.extract(key, need, Actionable.SIMULATE, actionSource);
            if (sim <= 0L)
                continue;

            int leftToFill = (int) sim;
            for (int pass = 0; pass < 2 && leftToFill > 0; pass++) {
                for (BlockPos pos : fluidFuelPositions) {
                    if (leftToFill <= 0 || !level.isLoaded(pos))
                        continue;
                    if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                            && u.getFluidFuelTank() != null) {
                        FluidTank tank = u.getFluidFuelTank();
                        if (pass == 0 && (tank.isEmpty() || tank.getFluid().getFluid() != fluid))
                            continue;
                        if (pass == 1 && !tank.isEmpty())
                            continue;
                        int fit = tank.fill(new FluidStack(fluid, leftToFill), IFluidHandler.FluidAction.SIMULATE);
                        if (fit <= 0)
                            continue;
                        long taken = storage.extract(key, fit, Actionable.MODULATE, actionSource);
                        if (taken > 0L) {
                            tank.fill(new FluidStack(fluid, (int) taken), IFluidHandler.FluidAction.EXECUTE);
                            leftToFill -= (int) taken;
                            budget -= (int) taken;
                        }
                    }
                }
            }
        }
    }

    private void pullChemicalFuelsFromMe(MEStorage storage) {
        int batch = downloadConfig.getChemicalFuelBatchMb();
        int targetMb = downloadConfig.getChemicalFuelTargetMb();
        if (batch <= 0 || targetMb <= 0)
            return;

        List<ResourceLocation> filters = downloadConfig.getActiveChemicalFilters();
        if (filters.isEmpty())
            return;

        int budget = batch;
        for (ResourceLocation id : filters) {
            if (budget <= 0)
                break;
            if (!PhasorChemicalBridge.isAllowedSpireChemicalFuel(id))
                continue;

            long existing = 0L;
            for (BlockPos pos : chemicalFuelPositions) {
                if (!level.isLoaded(pos))
                    continue;
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                        && u.getChemicalHandler() != null) {
                    ResourceLocation curId = u.getChemicalHandler().getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
                    if (id.equals(curId)) {
                        existing += u.getChemicalHandler().getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                    }
                }
            }
            long need = Math.min(budget, targetMb - existing);
            if (need <= 0L)
                continue;

            for (int pass = 0; pass < 2 && need > 0L; pass++) {
                for (BlockPos pos : chemicalFuelPositions) {
                    if (need <= 0L || !level.isLoaded(pos))
                        continue;
                    if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity u
                            && u.getChemicalHandler() != null) {
                        IPhasorChemicalHandler chem = u.getChemicalHandler();
                        boolean empty = chem.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK);
                        ResourceLocation curId = chem.getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
                        if (pass == 0 && (empty || !id.equals(curId)))
                            continue;
                        if (pass == 1 && !empty)
                            continue;
                        long pulled = PhasorChemicalBridge.pullChemicalFuelFromAe(
                                chem, IPhasorChemicalHandler.INPUT_TANK, id, need, storage, actionSource);
                        if (pulled > 0L) {
                            need -= pulled;
                            budget -= (int) Math.min(budget, pulled);
                        }
                    }
                }
            }
        }
    }

    private void consumeNextFuelBatch() {
        int maxParallel = 1;
        int unitsConsumed = 0;
        long totalRateAePerTick = 0L;
        BigInteger totalFuelEnergy = BigInteger.ZERO;

        // 1. Controller 4×4 input slots
        long[] res = pullSolidFuelFromHandler(inputItems, maxParallel - unitsConsumed);
        unitsConsumed += (int) res[0];
        totalRateAePerTick = safeAddLong(totalRateAePerTick, res[1]);
        totalFuelEnergy = totalFuelEnergy.add(BigInteger.valueOf(res[2]));

        // 2. Solid Fuel Units on left/right walls
        if (level != null && unitsConsumed < maxParallel) {
            for (BlockPos pos : solidFuelPositions) {
                if (unitsConsumed >= maxParallel || !level.isLoaded(pos)) {
                    break;
                }
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit
                        && unit.getSolidFuelInventory() != null) {
                    long[] uRes = pullSolidFuelFromHandler(unit.getSolidFuelInventory(), maxParallel - unitsConsumed);
                    unitsConsumed += (int) uRes[0];
                    totalRateAePerTick = safeAddLong(totalRateAePerTick, uRes[1]);
                    totalFuelEnergy = totalFuelEnergy.add(BigInteger.valueOf(uRes[2]));
                }
            }
        }

        // 3. Fluid Fuel Units on left/right walls (exclusive Spire fluid fuels
        // prioritized over inherited generator fluids)
        if (level != null && unitsConsumed < maxParallel) {
            int defaultUnitMb = GeneratorFuelHelper.FLUID_UNIT_MB;
            long defaultAePerTick = Math.round(GeneratorFuelHelper.AE_PER_BURN_TICK);
            for (BlockPos pos : fluidFuelPositions) {
                if (unitsConsumed >= maxParallel || !level.isLoaded(pos)) {
                    break;
                }
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit
                        && unit.getFluidFuelTank() != null) {
                    FluidTank tank = unit.getFluidFuelTank();
                    if (tank.isEmpty()) {
                        continue;
                    }
                    AstralSpireFuelHelper.FluidFuelSpec exclusiveFluid = AstralSpireFuelHelper
                            .getExclusiveFluidFuelSpec(tank.getFluid());
                    if (exclusiveFluid != null) {
                        int unitMb = exclusiveFluid.unitMb();
                        if (tank.getFluidAmount() < unitMb) {
                            continue;
                        }
                        int availUnits = tank.getFluidAmount() / unitMb;
                        int takeUnits = Math.min(maxParallel - unitsConsumed, availUnits);
                        FluidStack drained = tank.drain(takeUnits * unitMb, IFluidHandler.FluidAction.EXECUTE);
                        if (!drained.isEmpty()) {
                            int actualUnits = Math.max(1, drained.getAmount() / unitMb);
                            long rate = exclusiveFluid.baseAePerTick();
                            long burnTicksTotal = safeMultiplyLong(exclusiveFluid.burnTicksPerUnit(), actualUnits);
                            unitsConsumed += actualUnits;
                            totalRateAePerTick = safeAddLong(totalRateAePerTick, safeMultiplyLong(rate, actualUnits));
                            totalFuelEnergy = totalFuelEnergy
                                    .add(BigInteger.valueOf(burnTicksTotal).multiply(BigInteger.valueOf(rate)));
                        }
                        continue;
                    }
                    if (!com.sakurarina.sakuramemorial.config.SakuraServerConfig.isSpireInheritBasicGeneratorFuels()) {
                        continue;
                    }
                    if (tank.getFluidAmount() < defaultUnitMb) {
                        continue;
                    }
                    double ticksPerMb = GeneratorFuelHelper.getFluidBurnTicksPerMb(tank.getFluid());
                    if (ticksPerMb <= 0.0) {
                        continue;
                    }
                    int availUnits = tank.getFluidAmount() / defaultUnitMb;
                    int takeUnits = Math.min(maxParallel - unitsConsumed, availUnits);
                    FluidStack drained = tank.drain(takeUnits * defaultUnitMb, IFluidHandler.FluidAction.EXECUTE);
                    if (!drained.isEmpty()) {
                        int actualUnits = Math.max(1, drained.getAmount() / defaultUnitMb);
                        long burnTicksTotal = Math.max(1L, Math.round(drained.getAmount() * ticksPerMb));
                        unitsConsumed += actualUnits;
                        totalRateAePerTick = safeAddLong(totalRateAePerTick,
                                safeMultiplyLong(defaultAePerTick, actualUnits));
                        totalFuelEnergy = totalFuelEnergy
                                .add(BigInteger.valueOf(burnTicksTotal).multiply(BigInteger.valueOf(defaultAePerTick)));
                    }
                }
            }
        }

        // 4. Chemical Fuel Units on left/right walls (Mekanism soft-compat; exclusive
        // Spire chemicals prioritized)
        if (level != null && unitsConsumed < maxParallel && !chemicalFuelPositions.isEmpty()) {
            int defaultUnitMb = GeneratorFuelHelper.CHEMICAL_UNIT_MB;
            long defaultAePerTick = Math.round(GeneratorFuelHelper.AE_PER_BURN_TICK);
            for (BlockPos pos : chemicalFuelPositions) {
                if (unitsConsumed >= maxParallel || !level.isLoaded(pos)) {
                    break;
                }
                if (level.getBlockEntity(pos) instanceof AstralSpireUnitBlockEntity unit
                        && unit.getChemicalHandler() != null) {
                    IPhasorChemicalHandler chem = unit.getChemicalHandler();
                    if (chem.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
                        continue;
                    }
                    long amt = chem.getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                    if (amt <= 0L) {
                        continue;
                    }
                    ResourceLocation chemId = PhasorChemicalBridge.getChemicalId(chem,
                            IPhasorChemicalHandler.INPUT_TANK);
                    AstralSpireFuelHelper.ChemicalFuelSpec exclusiveChem = AstralSpireFuelHelper
                            .getExclusiveChemicalFuelSpec(chemId);
                    if (exclusiveChem != null) {
                        long unitMb = exclusiveChem.unitMb();
                        if (amt < unitMb) {
                            continue;
                        }
                        long availUnits = amt / unitMb;
                        int takeUnits = (int) Math.min(maxParallel - unitsConsumed, availUnits);
                        long drained = PhasorChemicalBridge.drainChemical(chem, IPhasorChemicalHandler.INPUT_TANK,
                                (long) takeUnits * unitMb);
                        if (drained > 0L) {
                            int actualUnits = Math.max(1, (int) (drained / unitMb));
                            long rate = exclusiveChem.baseAePerTick();
                            long burnTicksTotal = safeMultiplyLong(exclusiveChem.burnTicksPerUnit(), actualUnits);
                            unitsConsumed += actualUnits;
                            totalRateAePerTick = safeAddLong(totalRateAePerTick, safeMultiplyLong(rate, actualUnits));
                            totalFuelEnergy = totalFuelEnergy
                                    .add(BigInteger.valueOf(burnTicksTotal).multiply(BigInteger.valueOf(rate)));
                        }
                        continue;
                    }
                    if (!com.sakurarina.sakuramemorial.config.SakuraServerConfig.isSpireInheritBasicGeneratorFuels()) {
                        continue;
                    }
                    double ticksPerMb = PhasorChemicalBridge.getGeneratorChemicalBurnTicksPerMb(chem,
                            IPhasorChemicalHandler.INPUT_TANK);
                    if (ticksPerMb <= 0.0) {
                        continue;
                    }
                    long availUnits = amt >= defaultUnitMb ? (amt / defaultUnitMb) : 1L;
                    int takeUnits = (int) Math.min(maxParallel - unitsConsumed, availUnits);
                    long drainMb = amt >= defaultUnitMb ? (long) takeUnits * defaultUnitMb : amt;
                    long drained = PhasorChemicalBridge.drainChemical(chem, IPhasorChemicalHandler.INPUT_TANK, drainMb);
                    if (drained > 0L) {
                        int actualUnits = drained >= defaultUnitMb ? Math.max(1, (int) (drained / defaultUnitMb)) : 1;
                        long burnTicksTotal = Math.max(1L, Math.round(drained * ticksPerMb));
                        unitsConsumed += actualUnits;
                        totalRateAePerTick = safeAddLong(totalRateAePerTick,
                                safeMultiplyLong(defaultAePerTick, actualUnits));
                        totalFuelEnergy = totalFuelEnergy
                                .add(BigInteger.valueOf(burnTicksTotal).multiply(BigInteger.valueOf(defaultAePerTick)));
                    }
                }
            }
        }

        if (unitsConsumed > 0 && totalRateAePerTick > 0L) {
            int duration = Math.max(1, totalFuelEnergy.divide(BigInteger.valueOf(totalRateAePerTick)).intValue());
            this.activeFuelParallel = unitsConsumed;
            this.activeFuelBaseAePerTick = totalRateAePerTick;
            this.burnTicksMax = duration;
            this.burnTicksRemaining = duration;
            setChanged();
        }
    }

    /**
     * Returns {@code [unitsConsumed, sumBaseAePerTick, sumTotalEnergyAe]}.
     */
    private static long[] pullSolidFuelFromHandler(ItemStackHandler handler, int maxUnits) {
        long units = 0L;
        long sumRate = 0L;
        long sumEnergy = 0L;
        if (maxUnits <= 0) {
            return new long[] { 0L, 0L, 0L };
        }
        // Pass 1: prioritize exclusive high-tier fuels first; Pass 2: inherited solid
        // fuels
        for (int pass = 0; pass < 2 && units < maxUnits; pass++) {
            for (int slot = 0; slot < handler.getSlots() && units < maxUnits; slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                AstralSpireFuelHelper.FuelSpec spec = (pass == 0)
                        ? AstralSpireFuelHelper.getExclusiveFuelSpec(stack)
                        : AstralSpireFuelHelper.getSolidFuelSpec(stack);
                if (spec == null) {
                    continue;
                }
                int take = (int) Math.min(maxUnits - units, stack.getCount());
                ItemStack extracted = handler.extractItem(slot, take, false);
                if (!extracted.isEmpty()) {
                    int n = extracted.getCount();
                    units += n;
                    sumRate = safeAddLong(sumRate, safeMultiplyLong(spec.baseAePerTick(), n));
                    sumEnergy = safeAddLong(sumEnergy,
                            safeMultiplyLong(safeMultiplyLong(spec.baseAePerTick(), spec.burnTicks()), n));
                }
            }
        }
        return new long[] { units, sumRate, sumEnergy };
    }

    // ==================== Separate Cell Storage & On-Demand Pulling (NO long
    // Overflow!) ====================

    public BigInteger getTotalAeStored() {
        if (!formed || level == null) {
            return BigInteger.ZERO;
        }
        if (isAeInfinite()) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger total = BigInteger.ZERO;
        for (BlockPos pos : aeCellPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                total = total.add(cell.getStoredEnergyBig());
            }
        }
        return total;
    }

    public BigInteger getTotalAeCapacity() {
        if (!formed || level == null) {
            return BigInteger.ZERO;
        }
        if (isAeInfinite()) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger total = BigInteger.ZERO;
        for (BlockPos pos : aeCellPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                total = total.add(cell.getCapacityBig());
            }
        }
        return total;
    }

    public BigInteger getTotalFeStored() {
        if (!formed || level == null) {
            return BigInteger.ZERO;
        }
        if (isFeInfinite()) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger total = BigInteger.ZERO;
        for (BlockPos pos : feCellPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                total = total.add(cell.getStoredEnergyBig());
            }
        }
        return total;
    }

    public BigInteger getTotalFeCapacity() {
        if (!formed || level == null) {
            return BigInteger.ZERO;
        }
        if (isFeInfinite()) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger total = BigInteger.ZERO;
        for (BlockPos pos : feCellPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                total = total.add(cell.getCapacityBig());
            }
        }
        return total;
    }

    public boolean isTotalStorageFull() {
        if (!formed || level == null) {
            return false;
        }
        if (!isAeInfinite()) {
            for (BlockPos pos : aeCellPositions) {
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                    if (cell.getRemainingSpace() > 0L) {
                        return false;
                    }
                }
            }
        }
        if (!isFeInfinite()) {
            for (BlockPos pos : feCellPositions) {
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                    if (cell.getRemainingSpace() > 0L) {
                        return false;
                    }
                }
            }
        }
        return !aeCellPositions.isEmpty();
    }

    private BigInteger depositAeToTower(BigInteger amount) {
        if (level == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger remaining = amount;
        boolean wasEmpty = getTotalAeStored().signum() == 0;
        for (BlockPos pos : aeCellPositions) {
            if (remaining.signum() <= 0) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long chunk = remaining.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
                long accepted = cell.insertEnergy(chunk, false);
                if (accepted > 0L) {
                    remaining = remaining.subtract(BigInteger.valueOf(accepted));
                }
            }
        }
        if (wasEmpty && remaining.compareTo(amount) < 0) {
            emitPowerEvent(PowerEventType.PROVIDE_POWER);
        }
        return remaining;
    }

    private BigInteger depositFeToTower(BigInteger amount) {
        if (level == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger remaining = amount;
        for (BlockPos pos : feCellPositions) {
            if (remaining.signum() <= 0) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long chunk = remaining.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
                long accepted = cell.insertEnergy(chunk, false);
                if (accepted > 0L) {
                    remaining = remaining.subtract(BigInteger.valueOf(accepted));
                }
            }
        }
        return remaining;
    }

    /**
     * On-demand sequential FE extraction across all FE energy cells in this tower.
     */
    public long extractFeFromTower(long maxExtract, boolean simulate) {
        if (!formed || level == null || maxExtract <= 0L) {
            return 0L;
        }
        if (isFeInfinite()) {
            return maxExtract;
        }
        long remaining = maxExtract;
        long extractedTotal = 0L;
        for (BlockPos pos : feCellPositions) {
            if (remaining <= 0L) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long got = cell.extractEnergy(remaining, simulate);
                if (got > 0L) {
                    extractedTotal += got;
                    remaining -= got;
                }
            }
        }
        return extractedTotal;
    }

    /**
     * Overflow-proof {@link BigInteger} sequential FE insertion across all FE energy cells in this tower.
     *
     * @return exact {@link BigInteger} FE accepted
     */
    public BigInteger insertFeIntoTowerBig(BigInteger amount, boolean simulate) {
        if (!formed || level == null || amount == null || amount.signum() <= 0 || feCellPositions.isEmpty()) {
            return BigInteger.ZERO;
        }
        if (isFeInfinite()) {
            return amount;
        }
        BigInteger remaining = amount;
        for (BlockPos pos : feCellPositions) {
            if (remaining.signum() <= 0) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long chunk = GenesisTierHelper.clampToPositiveLong(remaining);
                long accepted = cell.insertEnergy(chunk, simulate);
                if (accepted > 0L) {
                    remaining = remaining.subtract(BigInteger.valueOf(accepted));
                }
            }
        }
        return amount.subtract(remaining).max(BigInteger.ZERO);
    }

    /**
     * Overflow-proof {@link BigInteger} sequential FE extraction across all FE energy cells in this tower.
     *
     * @return exact {@link BigInteger} FE extracted
     */
    public BigInteger extractFeFromTowerBig(BigInteger maxExtract, boolean simulate) {
        if (!formed || level == null || maxExtract == null || maxExtract.signum() <= 0 || feCellPositions.isEmpty()) {
            return BigInteger.ZERO;
        }
        if (isFeInfinite()) {
            return maxExtract;
        }
        BigInteger remaining = maxExtract;
        for (BlockPos pos : feCellPositions) {
            if (remaining.signum() <= 0) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long chunk = GenesisTierHelper.clampToPositiveLong(remaining);
                long got = cell.extractEnergy(chunk, simulate);
                if (got > 0L) {
                    remaining = remaining.subtract(BigInteger.valueOf(got));
                }
            }
        }
        return maxExtract.subtract(remaining).max(BigInteger.ZERO);
    }

    // ==================== Applied Flux (appflux) Direct MEStorage FE Mounting ====================

    private final AstralSpireFeNetworkStorage feNetworkStorage = new AstralSpireFeNetworkStorage();

    @Override
    public void mountInventories(IStorageMounts storageMounts) {
        if (formed && !feCellPositions.isEmpty() && AppFluxBridge.isLoaded() && AppFluxBridge.getFeFluxKey() != null) {
            storageMounts.mount(feNetworkStorage, 0);
        }
    }

    /**
     * Exposes this Spire's FE Energy Cells directly as part of the AE2 ME network when Applied Flux
     * is installed (with Genesis FE Cell providing {@link InfiniteSupplyHelper#INFINITE_SENTINEL} {@code ∞} FE,
     * and finite FE cells exposing overflow-proof {@link BigInteger} capacity via {@link IBigIntegerMEStorage}).
     */
    private final class AstralSpireFeNetworkStorage
            implements IBigIntegerMEStorage, com.sakurarina.sakuramemorial.ae2.SakuraInfiniteResourceStorage {

        @Override
        public boolean isInfiniteSupply() {
            return formed && !feCellPositions.isEmpty() && isFeInfinite();
        }

        @Override
        public BigInteger insertBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
            AEKey feKey = AppFluxBridge.getFeFluxKey();
            if (!formed || feKey == null || !feKey.equals(what) || amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            return insertFeIntoTowerBig(amount, mode == Actionable.SIMULATE);
        }

        @Override
        public BigInteger extractBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
            AEKey feKey = AppFluxBridge.getFeFluxKey();
            if (!formed || feKey == null || !feKey.equals(what) || amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            return extractFeFromTowerBig(amount, mode == Actionable.SIMULATE);
        }

        @Override
        public BigInteger getBigAmount(AEKey what) {
            AEKey feKey = AppFluxBridge.getFeFluxKey();
            if (!formed || feKey == null || !feKey.equals(what) || feCellPositions.isEmpty()) {
                return BigInteger.ZERO;
            }
            return isFeInfinite() ? GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED : getTotalFeStored();
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0L) return 0L;
            return GenesisTierHelper.clampToPositiveLong(insertBig(what, BigInteger.valueOf(amount), mode, source));
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0L) return 0L;
            return GenesisTierHelper.clampToPositiveLong(extractBig(what, BigInteger.valueOf(amount), mode, source));
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            AEKey feKey = AppFluxBridge.getFeFluxKey();
            if (!formed || feKey == null || feCellPositions.isEmpty()) {
                return;
            }
            if (isFeInfinite()) {
                out.add(feKey, InfiniteSupplyHelper.INFINITE_SENTINEL);
            } else {
                BigInteger totalFe = getTotalFeStored();
                if (totalFe.signum() > 0) {
                    out.add(feKey, GenesisTierHelper.clampToPositiveLong(totalFe));
                }
            }
        }

        @Override
        public Component getDescription() {
            return Component.translatable("block.sakuramemorial.astral_convergence_spire_controller");
        }
    }

    // ==================== IAEPowerStorage (Delegates Directly to AE Cells!)
    // ====================

    private void emitPowerEvent(PowerEventType type) {
        mainNode.ifPresent(grid -> grid.postEvent(new GridPowerStorageStateChanged(this, type)));
    }

    @Override
    public double injectAEPower(double amt, Actionable mode) {
        if (!formed || level == null || amt <= 0.0 || aeCellPositions.isEmpty()) {
            return amt;
        }
        if (isAeInfinite()) {
            return 0.0;
        }
        boolean simulate = (mode == Actionable.SIMULATE);
        long want = amt >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(amt);
        if (want <= 0L) {
            return amt;
        }
        long remaining = want;
        boolean wasEmpty = !simulate && getTotalAeStored().signum() == 0;
        for (BlockPos pos : aeCellPositions) {
            if (remaining <= 0L) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long accepted = cell.insertEnergy(remaining, simulate);
                remaining -= accepted;
            }
        }
        long totalAccepted = want - remaining;
        if (wasEmpty && totalAccepted > 0L) {
            emitPowerEvent(PowerEventType.PROVIDE_POWER);
        }
        return Math.max(0.0, amt - (double) totalAccepted);
    }

    @Override
    public double extractAEPower(double amt, Actionable mode, PowerMultiplier usePowerMultiplier) {
        if (!formed || level == null || amt <= 0.0 || aeCellPositions.isEmpty()) {
            return 0.0;
        }
        if (isAeInfinite()) {
            return amt;
        }
        double requestedDouble = usePowerMultiplier.multiply(amt);
        long want = requestedDouble >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(requestedDouble);
        if (want <= 0L) {
            return 0.0;
        }
        boolean simulate = (mode == Actionable.SIMULATE);
        boolean wasFull = !simulate && isTotalStorageFull();
        long remaining = want;
        for (BlockPos pos : aeCellPositions) {
            if (remaining <= 0L) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
                long got = cell.extractEnergy(remaining, simulate);
                remaining -= got;
            }
        }
        long extracted = want - remaining;
        if (wasFull && extracted > 0L) {
            emitPowerEvent(PowerEventType.RECEIVE_POWER);
        }
        return usePowerMultiplier.divide((double) extracted);
    }

    @Override
    public double getAEMaxPower() {
        return getTotalAeCapacity().doubleValue();
    }

    @Override
    public double getAECurrentPower() {
        return getTotalAeStored().doubleValue();
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Override
    public AccessRestriction getPowerFlow() {
        return formed ? AccessRestriction.READ_WRITE : AccessRestriction.NO_ACCESS;
    }

    @Override
    public int getPriority() {
        return 500;
    }

    // ==================== Client Tick (Decorative Core & Thruster Particles)
    // ====================

    public void clientTick() {
        if (level == null || !level.isClientSide || !formed || !showVfx) {
            return;
        }
        if (visualState == VisualState.OFFLINE) {
            return;
        }
        RandomSource rand = level.getRandom();
        Direction facing = getFacing();
        BlockPos corePos = MultiblockBlueprint.toWorldPos(worldPosition, AstralSpireBlueprint.CORE_CENTER_LOCAL,
                facing);
        double cx = corePos.getX() + 0.5;
        double cy = corePos.getY() + 0.5;
        double cz = corePos.getZ() + 0.5;

        if (com.sakurarina.sakuramemorial.config.SakuraClientConfig.getParticleDensityMultiplier() <= 0.0) {
            return;
        }
        if (visualState == VisualState.STANDBY) {
            if (rand.nextInt(10) == 0) {
                int standbyCount = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                        .scaleParticleCount(1, rand);
                for (int i = 0; i < standbyCount; i++) {
                    double angle = rand.nextDouble() * Math.PI * 2.0;
                    double rad = 1.2 + rand.nextDouble() * 1.4;
                    level.addParticle(ParticleTypes.END_ROD,
                            cx + Math.cos(angle) * rad,
                            cy + (rand.nextDouble() - 0.5) * 4.0,
                            cz + Math.sin(angle) * rad,
                            0.0, 0.015, 0.0);
                }
            }
            return;
        }

        // GENERATING or FULL: Swirling Sakura petals + cosmic stardust inside the 7×7
        // well
        int baseCount = (visualState == VisualState.FULL) ? 4 : 3;
        int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(baseCount, rand);
        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double rad = 1.0 + rand.nextDouble() * 2.3;
            double px = cx + Math.cos(angle) * rad;
            double py = cy + (rand.nextDouble() - 0.5) * 14.0;
            double pz = cz + Math.sin(angle) * rad;
            double vx = -Math.sin(angle) * 0.04;
            double vz = Math.cos(angle) * 0.04;

            if (rand.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.CHERRY_LEAVES, px, py, pz, vx, 0.03, vz);
            } else if (activeCoolantTier == CoolantTier.T3_STELLAR_PERMAFROST && rand.nextBoolean()) {
                level.addParticle(ParticleTypes.SNOWFLAKE, px, py, pz, vx * 1.2, 0.04, vz * 1.2);
            } else {
                level.addParticle(ParticleTypes.END_ROD, px, py, pz, vx, 0.045, vz);
            }
        }

        // Purely decorative downward stardust thruster plume beneath bottom nozzle
        // (zero damage/block destruction)
        if (visualState == VisualState.GENERATING && rand.nextInt(2) == 0) {
            int plumeCount = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(1, rand);
            BlockPos nozzlePos = MultiblockBlueprint.toWorldPos(worldPosition,
                    AstralSpireBlueprint.THRUSTER_NOZZLE_LOCAL, facing);
            for (int i = 0; i < plumeCount; i++) {
                double nx = nozzlePos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 4.5;
                double ny = nozzlePos.getY() + 0.2;
                double nz = nozzlePos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 4.5;
                level.addParticle(
                        activeCoolantTier == CoolantTier.T3_STELLAR_PERMAFROST ? ParticleTypes.SNOWFLAKE
                                : ParticleTypes.END_ROD,
                        nx, ny, nz,
                        (rand.nextDouble() - 0.5) * 0.04,
                        0.18 + rand.nextDouble() * 0.14,
                        (rand.nextDouble() - 0.5) * 0.04);
            }
        }
    }

    // ==================== Visual State Sync & Menu ====================

    private void setVisualState(VisualState next) {
        if (this.visualState != next) {
            this.visualState = next;
            syncToClient();
        }
    }

    public void syncToClient() {
        if (level != null && !level.isClientSide) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.astral_spire.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AstralSpireControllerMenu(containerId, playerInventory, this);
    }

    // ==================== NBT & Client Sync ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.put("InputItems", inputItems.serializeNBT(registries));
        tag.put("DownloadConfig", downloadConfig.save(registries));
        tag.putString("RedstoneMode", redstoneMode.getSerializedName());
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putInt("VisualState", visualState.id());
        tag.putInt("BurnRem", burnTicksRemaining);
        tag.putInt("BurnMax", burnTicksMax);
        tag.putLong("FuelBaseAe", activeFuelBaseAePerTick);
        tag.putInt("FuelParallel", activeFuelParallel);
        tag.putInt("T3CoolantTicks", activeCoolantTicksRemaining);
        tag.putDouble("ActiveCoolantMult", activeCoolantMultiplier);
        tag.putInt("ActiveCoolant", activeCoolantTier.rank());
        tag.putString("ByproductAeAccum", generatedAeByproductAccumulator.toString());
    }

    public BigInteger getGeneratedAeByproductAccumulator() {
        return generatedAeByproductAccumulator;
    }

    private void produceVoltaicSurgeByproduct(BigInteger generatedAe) {
        if (generatedAe == null || generatedAe.signum() <= 0) {
            return;
        }
        long threshold = Math.max(1_000L,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductAeThreshold());
        long bypAmount = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductVoltaicAmount();
        if (bypAmount <= 0L) {
            return;
        }
        BigInteger threshBig = BigInteger.valueOf(threshold);
        BigInteger combined = this.generatedAeByproductAccumulator.add(generatedAe);
        BigInteger[] divRem = combined.divideAndRemainder(threshBig);
        this.generatedAeByproductAccumulator = divRem[1];
        if (divRem[0].signum() > 0) {
            IGrid grid = mainNode.getGrid();
            if (grid != null && mainNode.isActive()) {
                BigInteger outAmt = divRem[0].multiply(BigInteger.valueOf(bypAmount));
                GenesisTierHelper.insertBigIntBatched(
                        grid.getStorageService().getInventory(),
                        com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VOLTAIC_SURGE,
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
        if (tag.contains("InputItems")) {
            inputItems.deserializeNBT(registries, tag.getCompound("InputItems"));
        }
        if (tag.contains("DownloadConfig")) {
            downloadConfig.load(tag.getCompound("DownloadConfig"), registries);
        }
        if (tag.contains("RedstoneMode")) {
            String rm = tag.getString("RedstoneMode");
            for (RedstoneControlMode mode : RedstoneControlMode.values()) {
                if (mode.getSerializedName().equals(rm)) {
                    redstoneMode = mode;
                    break;
                }
            }
        }
        formed = tag.getBoolean("Formed");
        showVfx = !tag.contains("ShowVfx") || tag.getBoolean("ShowVfx");
        showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        visualState = VisualState.byId(tag.getInt("VisualState"));
        burnTicksRemaining = Math.max(0, tag.getInt("BurnRem"));
        burnTicksMax = Math.max(0, tag.getInt("BurnMax"));
        activeFuelBaseAePerTick = Math.max(0L, tag.getLong("FuelBaseAe"));
        activeFuelParallel = Math.max(0, tag.getInt("FuelParallel"));
        activeCoolantTicksRemaining = Math.max(0, tag.getInt("T3CoolantTicks"));
        activeCoolantTier = CoolantTier.fromRank(tag.getInt("ActiveCoolant"));
        if (tag.contains("ByproductAeAccum")) {
            generatedAeByproductAccumulator = com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat
                    .parseSafe(tag.getString("ByproductAeAccum")).max(BigInteger.ZERO);
        }
        activeCoolantMultiplier = tag.contains("ActiveCoolantMult")
                ? Math.max(0.1, tag.getDouble("ActiveCoolantMult"))
                : activeCoolantTier.multiplier();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("ShowVfx", showVfx);
        tag.putBoolean("ShowCustomModel", showCustomModel);
        tag.putInt("VisualState", visualState.id());
        tag.putInt("ActiveCoolant", activeCoolantTier.rank());
        tag.putString("RedstoneMode", redstoneMode.getSerializedName());
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        formed = tag.getBoolean("Formed");
        showVfx = !tag.contains("ShowVfx") || tag.getBoolean("ShowVfx");
        showCustomModel = !tag.contains("ShowCustomModel") || tag.getBoolean("ShowCustomModel");
        visualState = VisualState.byId(tag.getInt("VisualState"));
        activeCoolantTier = CoolantTier.fromRank(tag.getInt("ActiveCoolant"));
        if (tag.contains("RedstoneMode")) {
            String rm = tag.getString("RedstoneMode");
            for (RedstoneControlMode mode : RedstoneControlMode.values()) {
                if (mode.getSerializedName().equals(rm)) {
                    redstoneMode = mode;
                    break;
                }
            }
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private static long safeAddLong(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0L) {
            return Long.MAX_VALUE;
        }
        return r;
    }

    private static long safeMultiplyLong(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }
}
