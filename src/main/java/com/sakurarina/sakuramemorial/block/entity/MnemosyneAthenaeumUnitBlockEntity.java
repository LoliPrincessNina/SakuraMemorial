package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.Settings;
import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.config.ViewItems;
import appeng.api.crafting.IPatternDetails;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.ILinkStatus;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageCells;
import appeng.api.storage.SupplierStorage;
import appeng.api.storage.cells.StorageCell;
import appeng.api.util.IConfigManager;
import appeng.core.localization.GuiText;
import appeng.me.storage.NullInventory;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.compat.merequester.MeRequesterBridge;
import com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec;
import com.sakurarina.sakuramemorial.menu.IMnemosyneTerminalHost;
import com.sakurarina.sakuramemorial.menu.MnemosyneIoPortMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneUnitConfigMenu;
import com.sakurarina.sakuramemorial.menu.ModMenus;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockAnchorUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitStorage;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Unified BlockEntity for all non-wireless <b>Mnemosyne Athenaeum</b>
 * functional units:
 * <ul>
 * <li><b>Storage units</b>: store ONLY a {@link UUID} in BE NBT; all contents
 * live in {@link MnemosyneStorageSavedData}.</li>
 * <li><b>Channel units</b>: frequency ID ({@code 0} default, {@code 1+} custom)
 * + custom channel name.</li>
 * <li><b>Cabin units</b>: entangled singularity slot +
 * {@link MultiblockQuantumLinkManager} virtual quantum ring.</li>
 * <li><b>IO Port</b>: disk ↔ Athenaeum transfer up to {@code Long.MAX_VALUE}/t
 * with dynamic ME reserve throttling.</li>
 * <li><b>Request units</b>: 16 stock-keeping entries with bidirectional
 * {@code merequester} shadow integration.</li>
 * <li><b>Quantum Crafter units</b>: 16 passive non-CPU batch crafting entries
 * (up to 64×/batch, per-input reserve, remainders).</li>
 * <li><b>Lectern</b>: implements {@link IMnemosyneTerminalHost} natively for
 * the AE2-based wide Omniterminal.</li>
 * </ul>
 */
public class MnemosyneAthenaeumUnitBlockEntity extends BlockEntity
        implements InternalInventoryHost, MenuProvider, IMultiblockAnchorUnitHost, IMnemosyneTerminalHost {

    public static final int REQUEST_SLOT_COUNT = 16;
    public static final int QUANTUM_SLOT_COUNT = 16;
    public static final int QUANTUM_MAX_BATCH = 64;
    public static final double CABIN_ACTIVE_POWER_AE_PER_TICK = 1_000.0;

    public enum RequestStatus {
        IDLE(0),
        PLAN(1),
        CRAFTING(2),
        MISSING(3),
        EXPORT(4);

        private final int id;

        RequestStatus(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static RequestStatus byId(int id) {
            return switch (id) {
                case 1 -> PLAN;
                case 2 -> CRAFTING;
                case 3 -> MISSING;
                case 4 -> EXPORT;
                default -> IDLE;
            };
        }

        public static RequestStatus fromExternalName(@Nullable String name) {
            if (name == null)
                return IDLE;
            return switch (name.toUpperCase(Locale.ROOT)) {
                case "PLAN", "REQUEST" -> PLAN;
                case "LINK", "CPU", "CRAFTING" -> CRAFTING;
                case "MISSING" -> MISSING;
                case "EXPORT" -> EXPORT;
                default -> IDLE;
            };
        }
    }

    public static final class RequestEntry {
        @Nullable
        public AEKey target = null;
        public long threshold = 64L;
        public long batchSize = 64L;
        public boolean enabled = true;
        public RequestStatus status = RequestStatus.IDLE;
    }

    public static final class QuantumEntry {
        public ItemStack pattern = ItemStack.EMPTY;
        public boolean enabled = true;
        public long keepStock = 0L; // 0 = continuous
        public final LinkedHashMap<AEKey, Long> minInputStock = new LinkedHashMap<>();
        public int cooldown = 0;
    }

    private final MnemosyneUnitKind kind;
    @Nullable
    private BlockPos ownerCorePos = null;

    // Storage unit: ONLY UUID persisted in BE NBT (all items live in SavedData!)
    @Nullable
    private UUID storageId = null;

    // KubeJS / DataComponent Custom Infinite Unit spec
    private CustomInfiniteSpec customInfiniteSpec = CustomInfiniteSpec.EMPTY;

    // Channel unit
    private int channelFreqId = 0;
    private String channelName = "";

    // Cabin unit (virtual quantum ring)
    private final AppEngInternalInventory singularityInv = new AppEngInternalInventory(this, 1);
    private final MultiblockQuantumLinkManager quantumLink;

    // Anchor unit (chunk-loading ticket tracker)
    private final MultiblockChunkLoadingService.AnchorTracker anchorTracker;

    // IO Port (slot 0 = input disk, slot 1 = output disk)
    private final ItemStackHandler ioDiskInv = new ItemStackHandler(2) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && !stack.isEmpty() && StorageCells.isCellHandled(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private BigInteger ioRatePerTick = BigInteger.valueOf(4096L);
    private boolean ioDiskToMe = true;
    private BigInteger ioLastEffectiveRate = BigInteger.ZERO;
    private boolean ioThrottled = false;

    // Automation brains
    private final List<RequestEntry> requestEntries = new ArrayList<>();
    private final List<QuantumEntry> quantumEntries = new ArrayList<>();
    @Nullable
    private Object meRequesterShadow = null;

    // Lectern persistent terminal state (View Cells, Config, Last Tab, Apothic
    // Presets)
    private final AppEngInternalInventory lecternViewCells = new AppEngInternalInventory(this, 10);
    private final IConfigManager lecternConfigManager;
    private final MEStorage lecternDynamicStorage;
    private int lecternLastTab = 0;
    private CompoundTag lecternWorkState = new CompoundTag();
    private final ApothicEnchantingBridge.ApothicParams[] lecternApothicPresets = {
            new ApothicEnchantingBridge.ApothicParams(100f, 100f, 100f, 100f, 10, true, false),
            new ApothicEnchantingBridge.ApothicParams(80f, 60f, 80f, 100f, 6, true, false),
            new ApothicEnchantingBridge.ApothicParams(45f, 15f, 20f, 50f, 3, false, false)
    };

    public MnemosyneAthenaeumUnitBlockEntity(
            BlockEntityType<?> type, BlockPos pos, BlockState state, MnemosyneUnitKind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.quantumLink = new MultiblockQuantumLinkManager(this, singularityInv);
        this.anchorTracker = new MultiblockChunkLoadingService.AnchorTracker(this);
        this.lecternConfigManager = IConfigManager.builder((Runnable) this::setChanged)
                .registerSetting(Settings.SORT_BY, SortOrder.NAME)
                .registerSetting(Settings.VIEW_MODE, ViewItems.ALL)
                .registerSetting(Settings.SORT_DIRECTION, SortDir.ASCENDING)
                .build();
        this.lecternDynamicStorage = new SupplierStorage(() -> {
            IGrid g = resolveActiveGrid();
            return g != null ? g.getStorageService().getInventory() : NullInventory.of();
        });
        if (kind == MnemosyneUnitKind.REQUEST) {
            for (int i = 0; i < REQUEST_SLOT_COUNT; i++) {
                requestEntries.add(new RequestEntry());
            }
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            for (int i = 0; i < QUANTUM_SLOT_COUNT; i++) {
                quantumEntries.add(new QuantumEntry());
            }
        }
    }

    public MnemosyneUnitKind getKind() {
        return kind;
    }

    @Nullable
    public BlockPos getOwnerCorePos() {
        return ownerCorePos;
    }

    public void setOwnerCorePos(@Nullable BlockPos corePos) {
        this.ownerCorePos = corePos == null ? null : corePos.immutable();
    }

    @Nullable
    public MnemosyneAthenaeumCoreBlockEntity getOwnerCore() {
        if (level == null || ownerCorePos == null || !level.isLoaded(ownerCorePos)) {
            return null;
        }
        return level.getBlockEntity(ownerCorePos) instanceof MnemosyneAthenaeumCoreBlockEntity c ? c : null;
    }

    // ==================== Storage Unit ====================

    @Nullable
    public UUID getStorageIdOrNull() {
        return storageId;
    }

    public void setStorageId(@Nullable UUID id) {
        this.storageId = id;
        setChanged();
        notifyCoreChanged();
    }

    public UUID getOrCreateStorageId() {
        if (storageId == null) {
            storageId = UUID.randomUUID();
            setChanged();
        }
        return storageId;
    }

    public CustomInfiniteSpec getCustomInfiniteSpec() {
        return customInfiniteSpec;
    }

    public void setCustomInfiniteSpec(@Nullable CustomInfiniteSpec spec) {
        this.customInfiniteSpec = spec != null ? spec : CustomInfiniteSpec.EMPTY;
        setChanged();
        notifyCoreChanged();
        syncClient();
    }

    @Nullable
    public MnemosyneUnitStorage createStorageFacade(
            ServerLevel level,
            @Nullable MnemosyneUnitStorage.OverflowOutputSink sink,
            Runnable onChange) {
        if (!kind.isStorageUnit()) {
            return null;
        }
        MnemosyneStorageSavedData data = MnemosyneStorageSavedData.get(level.getServer());
        return new MnemosyneUnitStorage(kind, getOrCreateStorageId(), data, level, sink, onChange, customInfiniteSpec);
    }

    @Nullable
    public MnemosyneStorageSavedData.UnitRecord getStorageRecord() {
        if (!(level instanceof ServerLevel sl) || !kind.isStorageUnit()) {
            return null;
        }
        return MnemosyneStorageSavedData.get(sl.getServer()).getOrCreate(getOrCreateStorageId());
    }

    // ==================== Channel Unit ====================

    public int getChannelFreqId() {
        return channelFreqId;
    }

    public void setChannelFreqId(int freq) {
        int clamped = Math.max(0, freq);
        if (this.channelFreqId != clamped) {
            this.channelFreqId = clamped;
            setChanged();
            notifyCoreChanged();
            syncClient();
        }
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String name) {
        this.channelName = name == null ? "" : name.trim();
        if (level instanceof ServerLevel) {
            MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
            if (core != null) {
                core.setFrequencyName(channelFreqId, this.channelName);
            }
        }
        setChanged();
        notifyCoreChanged();
        syncClient();
    }

    // ==================== IMultiblockAnchorUnitHost ====================

    @Override
    public void restoreForcedChunk(ChunkPos chunkPos) {
        if (kind == MnemosyneUnitKind.ANCHOR) {
            anchorTracker.restoreChunk(chunkPos);
        }
    }

    @Override
    public void syncAnchorChunks(ServerLevel serverLevel, boolean formed, boolean gridOnline,
            Set<ChunkPos> coveredChunks) {
        if (kind == MnemosyneUnitKind.ANCHOR) {
            anchorTracker.tick(serverLevel, formed, gridOnline, coveredChunks);
        }
    }

    @Override
    public void releaseAllForcedChunks() {
        if (kind == MnemosyneUnitKind.ANCHOR && level instanceof ServerLevel sl) {
            anchorTracker.releaseAll(sl);
        }
    }

    @Override
    public int getForcedChunkCount() {
        return kind == MnemosyneUnitKind.ANCHOR ? anchorTracker.getForcedChunkCount() : 0;
    }

    // ==================== Cabin Unit (Virtual Quantum Ring) ====================

    public AppEngInternalInventory getCabinSingularityInventory() {
        return singularityInv;
    }

    public MultiblockQuantumLinkManager getQuantumLink() {
        return quantumLink;
    }

    public boolean isCabinActive() {
        return kind == MnemosyneUnitKind.CABIN && quantumLink.getQEFrequency() != 0L
                && !quantumLink.hasInvalidSingularity();
    }

    public double getDynamicPowerAePerTick() {
        if (kind == MnemosyneUnitKind.CABIN) {
            return isCabinActive() ? CABIN_ACTIVE_POWER_AE_PER_TICK : 0.0;
        }
        return kind.getIdlePowerAePerTick();
    }

    public String getSingularityDisplayName() {
        ItemStack stack = singularityInv.getStackInSlot(0);
        if (stack.isEmpty()) {
            return "";
        }
        return stack.getHoverName().getString();
    }

    public void syncQuantumLink(boolean formed, @Nullable IGridNode coreNode) {
        if (kind == MnemosyneUnitKind.CABIN) {
            quantumLink.sync(formed, coreNode);
        }
    }

    // ==================== IO Port ====================

    public ItemStackHandler getIoDiskInventory() {
        return ioDiskInv;
    }

    public BigInteger getIoRatePerTickBig() {
        return ioRatePerTick;
    }

    public long getIoRatePerTick() {
        return GenesisTierHelper.clampToPositiveLong(ioRatePerTick);
    }

    public void setIoRatePerTickBig(BigInteger rate) {
        this.ioRatePerTick = (rate == null || rate.signum() <= 0) ? BigInteger.ONE : rate;
        setChanged();
        syncClient();
    }

    public void setIoRatePerTick(long rate) {
        setIoRatePerTickBig(BigInteger.valueOf(Math.max(1L, rate)));
    }

    public boolean isIoDiskToMe() {
        return ioDiskToMe;
    }

    public void setIoDiskToMe(boolean diskToMe) {
        this.ioDiskToMe = diskToMe;
        setChanged();
        syncClient();
    }

    public BigInteger getIoLastEffectiveRateBig() {
        return ioLastEffectiveRate;
    }

    public long getIoLastEffectiveRate() {
        return GenesisTierHelper.clampToPositiveLong(ioLastEffectiveRate);
    }

    public boolean isIoThrottled() {
        return ioThrottled;
    }

    public void tickIoPort(MnemosyneAthenaeumCoreBlockEntity core, IGrid grid) {
        if (kind != MnemosyneUnitKind.IO_PORT) {
            return;
        }
        ItemStack disk = ioDiskInv.getStackInSlot(0);
        if (disk.isEmpty()) {
            ioLastEffectiveRate = BigInteger.ZERO;
            ioThrottled = false;
            return;
        }
        StorageCell cell = StorageCells.getCellInventory(disk, null);
        if (cell == null) {
            ioLastEffectiveRate = BigInteger.ZERO;
            ioThrottled = false;
            return;
        }

        boolean infinitePower = GenesisTierHelper.hasInfiniteAePower(grid);
        BigInteger targetRate = ioRatePerTick.max(BigInteger.ONE);
        BigInteger allowed;
        if (infinitePower) {
            allowed = targetRate;
        } else {
            BigInteger surplusAe = core.getAvailableSurplusEnergy();
            BigInteger maxAffordableItems = surplusAe.multiply(BigInteger.valueOf(8L));
            allowed = targetRate.min(maxAffordableItems);
        }
        if (allowed.signum() <= 0) {
            ioLastEffectiveRate = BigInteger.ZERO;
            ioThrottled = true;
            return;
        }
        ioThrottled = allowed.compareTo(targetRate) < 0;
        ioLastEffectiveRate = allowed;

        MEStorage gridStorage = grid.getStorageService().getInventory();
        MEStorage srcStorage = ioDiskToMe ? cell : gridStorage;
        MEStorage dstStorage = ioDiskToMe ? gridStorage : cell;
        IActionSource src = core.getActionSource();

        com.sakurarina.sakuramemorial.multiblock.IBigIntegerMEStorage cellBig = (cell instanceof com.sakurarina.sakuramemorial.multiblock.IBigIntegerMEStorage b)
                ? b
                : null;

        appeng.api.stacks.KeyCounter avail = srcStorage.getAvailableStacks();
        BigInteger movedTotal = BigInteger.ZERO;
        for (var entry : avail) {
            if (movedTotal.compareTo(allowed) >= 0) {
                break;
            }
            AEKey key = entry.getKey();
            BigInteger remainingBudget = allowed.subtract(movedTotal);

            // Fast O(1) BigInteger path when transferring between a BigInteger-capable cell
            // (e.g. Mnemosyne unit) and ME grid
            if (cellBig != null && remainingBudget.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0) {
                BigInteger availKeyBig = ioDiskToMe
                        ? cellBig.getBigAmount(key)
                        : core.getBigIntegerStorage().getBigAmount(key);
                if (availKeyBig.signum() > 0) {
                    BigInteger want = remainingBudget.min(availKeyBig);
                    if (ioDiskToMe) {
                        BigInteger simTake = cellBig.extractBig(key, want, Actionable.SIMULATE, src);
                        if (simTake.signum() > 0) {
                            BigInteger remSim = GenesisTierHelper.insertBigIntToGrid(grid, gridStorage, key, simTake,
                                    Actionable.SIMULATE, src);
                            BigInteger canPut = simTake.subtract(remSim).max(BigInteger.ZERO);
                            if (canPut.signum() > 0) {
                                if (!infinitePower && !core.consumeSurplusEnergy(canPut.doubleValue() / 8.0)) {
                                    ioThrottled = true;
                                    break;
                                }
                                BigInteger taken = cellBig.extractBig(key, canPut, Actionable.MODULATE, src);
                                if (taken.signum() > 0) {
                                    BigInteger rem = GenesisTierHelper.insertBigIntToGrid(grid, gridStorage, key, taken,
                                            Actionable.MODULATE, src);
                                    if (rem.signum() > 0) {
                                        cellBig.insertBig(key, rem, Actionable.MODULATE, src);
                                    }
                                    movedTotal = movedTotal.add(taken.subtract(rem).max(BigInteger.ZERO));
                                }
                                continue;
                            }
                        }
                    } else {
                        BigInteger simPut = cellBig.insertBig(key, want, Actionable.SIMULATE, src);
                        if (simPut.signum() > 0) {
                            BigInteger simTake = core.getBigIntegerStorage().extractBig(key, simPut,
                                    Actionable.SIMULATE, src);
                            if (simTake.signum() > 0) {
                                if (!infinitePower && !core.consumeSurplusEnergy(simTake.doubleValue() / 8.0)) {
                                    ioThrottled = true;
                                    break;
                                }
                                BigInteger taken = core.getBigIntegerStorage().extractBig(key, simTake,
                                        Actionable.MODULATE, src);
                                if (taken.signum() > 0) {
                                    BigInteger put = cellBig.insertBig(key, taken, Actionable.MODULATE, src);
                                    if (put.compareTo(taken) < 0) {
                                        core.getBigIntegerStorage().insertBig(key, taken.subtract(put),
                                                Actionable.MODULATE, src);
                                    }
                                    movedTotal = movedTotal.add(put);
                                }
                                continue;
                            }
                        }
                    }
                }
            }

            // Standard 64-bit transfer (chunked up to 16 iterations per key when allowed >
            // Long.MAX_VALUE)
            int chunks = 0;
            while (movedTotal.compareTo(allowed) < 0 && chunks++ < 16) {
                long canTake = GenesisTierHelper.clampToPositiveLong(allowed.subtract(movedTotal));
                if (chunks == 1) {
                    canTake = Math.min(canTake, Math.max(0L, entry.getLongValue()));
                }
                if (canTake <= 0L) {
                    break;
                }
                long simTake = srcStorage.extract(key, canTake, Actionable.SIMULATE, src);
                if (simTake <= 0L) {
                    break;
                }
                long simPut = dstStorage.insert(key, simTake, Actionable.SIMULATE, src);
                if (simPut <= 0L) {
                    break;
                }
                if (!infinitePower) {
                    double costAe = Math.max(0.0, simPut / 8.0);
                    if (!core.consumeSurplusEnergy(costAe)) {
                        ioThrottled = true;
                        break;
                    }
                }
                long taken = srcStorage.extract(key, simPut, Actionable.MODULATE, src);
                if (taken <= 0L) {
                    break;
                }
                long put = dstStorage.insert(key, taken, Actionable.MODULATE, src);
                if (put < taken) {
                    srcStorage.insert(key, taken - put, Actionable.MODULATE, src);
                }
                movedTotal = movedTotal.add(BigInteger.valueOf(put));
                if (put < canTake) {
                    break;
                }
            }
        }

        // Only move disk to output slot when truly complete (never eject prematurely
        // when throttled or blocked!)
        boolean finished;
        if (ioDiskToMe) {
            finished = cell.getAvailableStacks().isEmpty();
        } else {
            finished = !ioThrottled && movedTotal.signum() == 0;
        }
        if (finished && ioDiskInv.getStackInSlot(1).isEmpty()) {
            ioDiskInv.setStackInSlot(1, disk.copy());
            ioDiskInv.setStackInSlot(0, ItemStack.EMPTY);
        }
        if (movedTotal.signum() > 0) {
            setChanged();
        }
    }

    // ==================== Automation Brains ====================

    public List<RequestEntry> getRequestEntries() {
        return requestEntries;
    }

    public List<QuantumEntry> getQuantumEntries() {
        return quantumEntries;
    }

    public void syncMeRequesterShadow(ServerLevel sl, @Nullable IGridNode coreNode, boolean formedAndOnline) {
        if (kind != MnemosyneUnitKind.REQUEST) {
            return;
        }
        meRequesterShadow = MeRequesterBridge.syncShadowRequester(
                meRequesterShadow, this, sl, coreNode, formedAndOnline);
    }

    public boolean isMeRequesterShadowActive() {
        return kind == MnemosyneUnitKind.REQUEST && MeRequesterBridge.isShadowActive(meRequesterShadow);
    }

    public void destroyMeRequesterShadow() {
        if (meRequesterShadow != null) {
            MeRequesterBridge.destroyShadowRequester(meRequesterShadow);
            meRequesterShadow = null;
        }
    }

    /**
     * High-throughput passive non-CPU batch crafting (up to
     * {@value #QUANTUM_MAX_BATCH}× per cycle),
     * honoring output {@code keepStock}, per-ingredient {@code minInputStock},
     * crafting remainders
     * (e.g. empty buckets), and full ME grid output insertion.
     */
    public void tickQuantumCrafter(MnemosyneAthenaeumCoreBlockEntity core, IGrid grid) {
        if (kind != MnemosyneUnitKind.QUANTUM_CRAFTER || !(level instanceof ServerLevel sl)) {
            return;
        }
        MEStorage me = grid.getStorageService().getInventory();
        IActionSource src = core.getActionSource();
        var availStacks = me.getAvailableStacks();

        for (QuantumEntry entry : quantumEntries) {
            if (!entry.enabled || entry.pattern.isEmpty()) {
                continue;
            }
            if (entry.cooldown-- > 0) {
                continue;
            }
            entry.cooldown = 2;
            var validated = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper
                    .decodeAndValidate(entry.pattern, sl);
            if (validated == null) {
                continue;
            }
            IPatternDetails details = validated.pattern();
            if (details.getOutputs().isEmpty()) {
                continue;
            }
            GenericStack primaryOut = details.getOutputs().getFirst();
            long maxCrafts = QUANTUM_MAX_BATCH;

            // Output keep-stock ceiling
            if (entry.keepStock > 0L) {
                long inStock = availStacks.get(primaryOut.what());
                if (inStock >= entry.keepStock) {
                    continue;
                }
                long needed = entry.keepStock - inStock;
                long perCraft = Math.max(1L, primaryOut.amount());
                maxCrafts = Math.min(maxCrafts, (needed + perCraft - 1L) / perCraft);
            }

            // Compute maximum feasible batch across all inputs & per-input minimum reserve
            record ChosenInput(AEKey key, long perCraft, @Nullable AEKey remainder) {
            }
            List<ChosenInput> chosen = new ArrayList<>();
            Map<AEKey, Long> perCraftByKey = new LinkedHashMap<>();
            boolean feasible = true;

            for (IPatternDetails.IInput input : details.getInputs()) {
                GenericStack[] choices = input.getPossibleInputs();
                long mult = Math.max(1L, input.getMultiplier());
                ChosenInput picked = null;
                for (GenericStack ch : choices) {
                    long per = ch.amount() * mult;
                    long reserve = entry.minInputStock.getOrDefault(ch.what(), 0L);
                    long have = availStacks.get(ch.what());
                    long alreadyReserved = perCraftByKey.getOrDefault(ch.what(), 0L);
                    if (have - reserve >= alreadyReserved + per
                            && me.extract(ch.what(), alreadyReserved + per, Actionable.SIMULATE, src) >= alreadyReserved
                                    + per) {
                        AEKey rem = input.getRemainingKey(ch.what());
                        picked = new ChosenInput(ch.what(), per, rem);
                        perCraftByKey.merge(ch.what(), per, Long::sum);
                        break;
                    }
                }
                if (picked == null) {
                    feasible = false;
                    break;
                }
                chosen.add(picked);
            }
            if (!feasible) {
                continue;
            }

            for (var e : perCraftByKey.entrySet()) {
                long have = availStacks.get(e.getKey());
                long reserve = entry.minInputStock.getOrDefault(e.getKey(), 0L);
                long usable = Math.max(0L, have - reserve);
                maxCrafts = Math.min(maxCrafts, usable / e.getValue());
                if (maxCrafts <= 0L) {
                    break;
                }
            }
            if (maxCrafts <= 0L) {
                continue;
            }

            // Limit by affordable energy surplus (16 AE per craft)
            BigInteger surplus = core.getAvailableSurplusEnergy();
            long affordable = GenesisTierHelper.clampToPositiveLong(surplus.divide(BigInteger.valueOf(16L)));
            maxCrafts = Math.min(maxCrafts, affordable);
            if (maxCrafts <= 0L) {
                return;
            }

            // Limit by output storage space on the ME network
            for (GenericStack out : details.getOutputs()) {
                long want = out.amount() * maxCrafts;
                long canFit = me.insert(out.what(), want, Actionable.SIMULATE, src);
                if (canFit < out.amount()) {
                    maxCrafts = 0L;
                    break;
                }
                maxCrafts = Math.min(maxCrafts, canFit / out.amount());
            }
            if (maxCrafts <= 0L) {
                continue;
            }

            // Verify exact simulated input extraction for batch size
            for (var e : perCraftByKey.entrySet()) {
                long need = e.getValue() * maxCrafts;
                long sim = me.extract(e.getKey(), need, Actionable.SIMULATE, src);
                if (sim < e.getValue()) {
                    maxCrafts = 0L;
                    break;
                }
                maxCrafts = Math.min(maxCrafts, sim / e.getValue());
            }
            if (maxCrafts <= 0L) {
                continue;
            }

            if (!core.consumeSurplusEnergy(16.0 * maxCrafts)) {
                return;
            }

            // Execute batch craft: extract inputs, emit remainders + outputs into ME grid
            for (var e : perCraftByKey.entrySet()) {
                me.extract(e.getKey(), e.getValue() * maxCrafts, Actionable.MODULATE, src);
            }
            for (ChosenInput ci : chosen) {
                if (ci.remainder() != null) {
                    me.insert(ci.remainder(), ci.perCraft() * maxCrafts, Actionable.MODULATE, src);
                }
            }
            for (GenericStack out : details.getOutputs()) {
                long amt = out.amount() * maxCrafts;
                long inserted = me.insert(out.what(), amt, Actionable.MODULATE, src);
                if (inserted < amt) {
                    core.getBigIntegerStorage().insertBig(
                            out.what(), BigInteger.valueOf(amt - inserted), Actionable.MODULATE, src);
                }
            }
            // Refresh view for next slot in same tick
            availStacks = me.getAvailableStacks();
        }
    }

    // ==================== IMnemosyneTerminalHost (Physical Lectern)
    // ====================

    @Override
    public boolean isWirelessTerminal() {
        return false;
    }

    @Nullable
    @Override
    public MnemosyneAthenaeumCoreBlockEntity resolveAthenaeumCore() {
        return getOwnerCore();
    }

    @Override
    public MEStorage getInventory() {
        return lecternDynamicStorage;
    }

    @Override
    public ILinkStatus getLinkStatus() {
        MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
        if (core == null || !core.isFormed()) {
            return ILinkStatus.ofDisconnected(Component.translatable("gui.sakuramemorial.mnemosyne.status.unformed"));
        }
        if (!core.isGridOnline()) {
            return ILinkStatus.ofDisconnected(GuiText.OutOfPower.text());
        }
        return ILinkStatus.ofConnected();
    }

    @Nullable
    @Override
    public IGridNode getActionableNode() {
        MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
        if (core != null && core.isFormed()) {
            return core.getMainNode().getNode();
        }
        return null;
    }

    @Override
    public IConfigManager getConfigManager() {
        return lecternConfigManager;
    }

    @Override
    public InternalInventory getViewCellStorage() {
        return lecternViewCells;
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.open(ModMenus.MNEMOSYNE_LECTERN_TYPE, player, MenuLocators.forBlockEntity(this), true);
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(MnemosyneUnitKind.LECTERN.getBlock());
    }

    @Override
    public int getLastActiveTab() {
        return lecternLastTab;
    }

    @Override
    public void setLastActiveTab(int tab) {
        this.lecternLastTab = Math.max(0, Math.min(13, tab));
        setChanged();
    }

    @Override
    public ApothicEnchantingBridge.ApothicParams[] getApothicPresets() {
        return lecternApothicPresets;
    }

    @Override
    public void saveApothicPreset(int idx, ApothicEnchantingBridge.ApothicParams params) {
        if (idx >= 0 && idx < lecternApothicPresets.length && params != null) {
            lecternApothicPresets[idx] = params.clamped();
            setChanged();
        }
    }

    @Override
    public CompoundTag getPersistedWorkState() {
        return lecternWorkState.copy();
    }

    @Override
    public void setPersistedWorkState(CompoundTag tag) {
        this.lecternWorkState = tag == null ? new CompoundTag() : tag.copy();
        setChanged();
    }

    // ==================== Tick / Interaction / Lifecycle ====================

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (kind == MnemosyneUnitKind.CABIN) {
            MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
            boolean formed = core != null && core.isFormed();
            quantumLink.sync(formed, formed ? core.getMainNode().getNode() : null);
        }
    }

    public boolean handlePlayerInteract(ServerPlayer player) {
        if (kind == MnemosyneUnitKind.LECTERN) {
            return MenuOpener.open(ModMenus.MNEMOSYNE_LECTERN_TYPE, player, MenuLocators.forBlockEntity(this));
        }
        if (kind == MnemosyneUnitKind.IO_PORT) {
            player.openMenu(new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_io_port");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                    return new MnemosyneIoPortMenu(id, inv, MnemosyneAthenaeumUnitBlockEntity.this);
                }
            }, buf -> buf.writeBlockPos(worldPosition));
            return true;
        }
        if (kind.hasOwnGui()) {
            player.openMenu(this, buf -> buf.writeBlockPos(worldPosition));
            return true;
        }
        return false;
    }

    public void onDestroyed() {
        if (kind == MnemosyneUnitKind.ANCHOR) {
            releaseAllForcedChunks();
        } else if (kind == MnemosyneUnitKind.REQUEST) {
            destroyMeRequesterShadow();
        } else if (kind == MnemosyneUnitKind.CABIN) {
            quantumLink.disconnect(level);
            if (level != null && !level.isClientSide) {
                ItemStack s = singularityInv.getStackInSlot(0);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, s);
                }
            }
        } else if (kind == MnemosyneUnitKind.IO_PORT && level != null && !level.isClientSide) {
            for (int i = 0; i < ioDiskInv.getSlots(); i++) {
                ItemStack s = ioDiskInv.getStackInSlot(i);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, s);
                }
            }
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER && level != null && !level.isClientSide) {
            for (QuantumEntry e : quantumEntries) {
                if (!e.pattern.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, e.pattern);
                }
            }
        } else if (kind == MnemosyneUnitKind.LECTERN && level != null && !level.isClientSide) {
            for (int i = 0; i < lecternViewCells.size(); i++) {
                ItemStack s = lecternViewCells.getStackInSlot(i);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, s);
                }
            }
        }
        notifyCoreChanged();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        destroyMeRequesterShadow();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        destroyMeRequesterShadow();
    }

    private void notifyCoreChanged() {
        MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
        if (core != null) {
            core.markStructureDirty();
        }
    }

    @Override
    public boolean isClientSide() {
        return level != null && level.isClientSide;
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        setChanged();
        if (kind == MnemosyneUnitKind.CABIN) {
            MnemosyneAthenaeumCoreBlockEntity core = getOwnerCore();
            quantumLink.sync(core != null && core.isFormed(), core != null ? core.getMainNode().getNode() : null);
            notifyCoreChanged();
            syncClient();
        }
    }

    @Override
    public void saveChangedInventory(AppEngInternalInventory inv) {
        setChanged();
    }

    public void syncClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // ==================== NBT Persistence (Strictly NO massive storage payload!)
    // ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (ownerCorePos != null) {
            tag.putLong("OwnerCore", ownerCorePos.asLong());
        }
        if (storageId != null) {
            tag.putUUID("StorageId", storageId);
        }
        if (kind == MnemosyneUnitKind.INFINITE_CUSTOM && !customInfiniteSpec.isEmpty()) {
            ListTag list = new ListTag();
            for (String s : customInfiniteSpec.entries()) {
                list.add(net.minecraft.nbt.StringTag.valueOf(s));
            }
            tag.put("CustomInfEntries", list);
            if (!customInfiniteSpec.customTitle().isEmpty()) {
                tag.putString("CustomInfTitle", customInfiniteSpec.customTitle());
            }
            tag.putInt("CustomInfColor", customInfiniteSpec.ledColor());
        }
        if (kind == MnemosyneUnitKind.CHANNEL) {
            tag.putInt("FreqId", channelFreqId);
            tag.putString("ChanName", channelName);
        }
        if (kind == MnemosyneUnitKind.CABIN) {
            singularityInv.writeToNBT(tag, "Singularity", registries);
        }
        if (kind == MnemosyneUnitKind.IO_PORT) {
            tag.put("Disks", ioDiskInv.serializeNBT(registries));
            tag.putString("IoRateBig", ioRatePerTick.toString());
            tag.putLong("IoRate", GenesisTierHelper.clampToPositiveLong(ioRatePerTick));
            tag.putBoolean("IoDiskToMe", ioDiskToMe);
        }
        if (kind == MnemosyneUnitKind.REQUEST) {
            ListTag list = new ListTag();
            for (RequestEntry e : requestEntries) {
                CompoundTag rt = new CompoundTag();
                if (e.target != null) {
                    rt.put("Key", e.target.toTagGeneric(registries));
                }
                rt.putLong("Th", e.threshold);
                rt.putLong("Batch", e.batchSize);
                rt.putBoolean("En", e.enabled);
                list.add(rt);
            }
            tag.put("Requests", list);
        }
        if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            ListTag list = new ListTag();
            for (QuantumEntry e : quantumEntries) {
                CompoundTag qt = new CompoundTag();
                if (!e.pattern.isEmpty()) {
                    qt.put("Pat", e.pattern.saveOptional(registries));
                }
                qt.putBoolean("En", e.enabled);
                qt.putLong("Keep", e.keepStock);
                if (!e.minInputStock.isEmpty()) {
                    ListTag mins = new ListTag();
                    for (var me : e.minInputStock.entrySet()) {
                        if (me.getKey() != null && me.getValue() != null && me.getValue() > 0L) {
                            CompoundTag mt = new CompoundTag();
                            mt.put("K", me.getKey().toTagGeneric(registries));
                            mt.putLong("V", me.getValue());
                            mins.add(mt);
                        }
                    }
                    qt.put("MinIn", mins);
                }
                list.add(qt);
            }
            tag.put("QuantumPats", list);
        }
        if (kind == MnemosyneUnitKind.LECTERN) {
            lecternViewCells.writeToNBT(tag, "ViewCells", registries);
            lecternConfigManager.writeToNBT(tag, registries);
            tag.putInt("LastTab", lecternLastTab);
            if (!lecternWorkState.isEmpty()) {
                tag.put("WorkState", lecternWorkState.copy());
            }
            ListTag presets = new ListTag();
            for (var p : lecternApothicPresets) {
                CompoundTag pt = new CompoundTag();
                pt.putFloat("E", p.eterna());
                pt.putFloat("Q", p.quanta());
                pt.putFloat("A", p.arcana());
                pt.putFloat("R", p.rectification());
                pt.putInt("Cl", p.clues());
                pt.putBoolean("Tr", p.allowTreasure());
                pt.putBoolean("Cu", p.allowCurses());
                presets.add(pt);
            }
            tag.put("ApothPresets", presets);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("OwnerCore")) {
            ownerCorePos = BlockPos.of(tag.getLong("OwnerCore"));
        }
        if (tag.hasUUID("StorageId")) {
            storageId = tag.getUUID("StorageId");
        }
        if (kind == MnemosyneUnitKind.INFINITE_CUSTOM && tag.contains("CustomInfEntries", Tag.TAG_LIST)) {
            ListTag list = tag.getList("CustomInfEntries", Tag.TAG_STRING);
            List<String> entries = new ArrayList<>(list.size());
            for (int i = 0; i < list.size(); i++) {
                entries.add(list.getString(i));
            }
            String title = tag.getString("CustomInfTitle");
            int color = tag.contains("CustomInfColor") ? tag.getInt("CustomInfColor") : -1;
            customInfiniteSpec = new CustomInfiniteSpec(entries, title, color);
        }
        if (kind == MnemosyneUnitKind.CHANNEL) {
            channelFreqId = Math.max(0, tag.getInt("FreqId"));
            channelName = tag.getString("ChanName");
        }
        if (kind == MnemosyneUnitKind.CABIN) {
            singularityInv.readFromNBT(tag, "Singularity", registries);
        }
        if (kind == MnemosyneUnitKind.IO_PORT) {
            if (tag.contains("Disks", Tag.TAG_COMPOUND)) {
                ioDiskInv.deserializeNBT(registries, tag.getCompound("Disks"));
            }
            if (tag.contains("IoRateBig", Tag.TAG_STRING)) {
                try {
                    BigInteger parsed = new BigInteger(tag.getString("IoRateBig"));
                    ioRatePerTick = parsed.signum() > 0 ? parsed : BigInteger.valueOf(4096L);
                } catch (NumberFormatException ignored) {
                    ioRatePerTick = BigInteger.valueOf(4096L);
                }
            } else {
                ioRatePerTick = BigInteger
                        .valueOf(Math.max(1L, tag.contains("IoRate") ? tag.getLong("IoRate") : 4096L));
            }
            ioDiskToMe = !tag.contains("IoDiskToMe") || tag.getBoolean("IoDiskToMe");
        }
        if (kind == MnemosyneUnitKind.REQUEST && tag.contains("Requests", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Requests", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(list.size(), requestEntries.size()); i++) {
                CompoundTag rt = list.getCompound(i);
                RequestEntry e = requestEntries.get(i);
                e.target = rt.contains("Key", Tag.TAG_COMPOUND)
                        ? AEKey.fromTagGeneric(registries, rt.getCompound("Key"))
                        : null;
                e.threshold = Math.max(0L, rt.getLong("Th"));
                e.batchSize = Math.max(1L, rt.contains("Batch") ? rt.getLong("Batch") : 64L);
                e.enabled = !rt.contains("En") || rt.getBoolean("En");
            }
        }
        if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER && tag.contains("QuantumPats", Tag.TAG_LIST)) {
            ListTag list = tag.getList("QuantumPats", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(list.size(), quantumEntries.size()); i++) {
                CompoundTag qt = list.getCompound(i);
                QuantumEntry e = quantumEntries.get(i);
                e.pattern = qt.contains("Pat", Tag.TAG_COMPOUND)
                        ? ItemStack.parseOptional(registries, qt.getCompound("Pat"))
                        : ItemStack.EMPTY;
                e.enabled = !qt.contains("En") || qt.getBoolean("En");
                e.keepStock = Math.max(0L, qt.getLong("Keep"));
                e.minInputStock.clear();
                if (qt.contains("MinIn", Tag.TAG_LIST)) {
                    ListTag mins = qt.getList("MinIn", Tag.TAG_COMPOUND);
                    for (int m = 0; m < mins.size(); m++) {
                        CompoundTag mt = mins.getCompound(m);
                        AEKey mk = AEKey.fromTagGeneric(registries, mt.getCompound("K"));
                        long mv = Math.max(0L, mt.getLong("V"));
                        if (mk != null && mv > 0L) {
                            e.minInputStock.put(mk, mv);
                        }
                    }
                }
            }
        }
        if (kind == MnemosyneUnitKind.LECTERN) {
            lecternViewCells.readFromNBT(tag, "ViewCells", registries);
            lecternConfigManager.readFromNBT(tag, registries);
            lecternLastTab = Math.max(0, Math.min(13, tag.getInt("LastTab")));
            lecternWorkState = tag.contains("WorkState", Tag.TAG_COMPOUND)
                    ? tag.getCompound("WorkState").copy()
                    : new CompoundTag();
            if (tag.contains("ApothPresets", Tag.TAG_LIST)) {
                ListTag presets = tag.getList("ApothPresets", Tag.TAG_COMPOUND);
                for (int i = 0; i < Math.min(presets.size(), lecternApothicPresets.length); i++) {
                    CompoundTag pt = presets.getCompound(i);
                    lecternApothicPresets[i] = new ApothicEnchantingBridge.ApothicParams(
                            pt.getFloat("E"), pt.getFloat("Q"), pt.getFloat("A"), pt.getFloat("R"),
                            pt.getInt("Cl"), pt.getBoolean("Tr"), pt.getBoolean("Cu")).clamped();
                }
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (kind == MnemosyneUnitKind.CHANNEL) {
            tag.putInt("FreqId", channelFreqId);
            tag.putString("ChanName", channelName);
        } else if (kind == MnemosyneUnitKind.IO_PORT) {
            tag.putString("IoRateBig", ioRatePerTick.toString());
            tag.putLong("IoRate", GenesisTierHelper.clampToPositiveLong(ioRatePerTick));
            tag.putBoolean("IoDiskToMe", ioDiskToMe);
        } else if (kind == MnemosyneUnitKind.CABIN) {
            tag.putInt("CabinStatus", quantumLink.getStatus().id());
        } else if (kind == MnemosyneUnitKind.INFINITE_CUSTOM && !customInfiniteSpec.isEmpty()) {
            ListTag list = new ListTag();
            for (String s : customInfiniteSpec.entries()) {
                list.add(net.minecraft.nbt.StringTag.valueOf(s));
            }
            tag.put("CustomInfEntries", list);
            if (!customInfiniteSpec.customTitle().isEmpty()) {
                tag.putString("CustomInfTitle", customInfiniteSpec.customTitle());
            }
            tag.putInt("CustomInfColor", customInfiniteSpec.ledColor());
        }
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        if (kind == MnemosyneUnitKind.INFINITE_CUSTOM && !customInfiniteSpec.customTitle().isEmpty()) {
            return Component.literal(customInfiniteSpec.customTitle());
        }
        return Component.translatable("block.sakuramemorial." + kind.getId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inv, Player player) {
        return new MnemosyneUnitConfigMenu(containerId, inv, this);
    }
}
