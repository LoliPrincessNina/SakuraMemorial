package com.sakurarina.sakuramemorial.menu;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.IStorageProvider;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneKeyHelper;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Unified configuration menu for all individual <b>Mnemosyne Athenaeum</b> functional units:
 * Channel, Cabin (validated Entangled Singularity), Storage Units (generic AEKey Item/Fluid/Chemical/Special
 * filters, Partition-from-Contents, Clear, Bulk Compression, Overflow per-slot Threshold &amp; N:1 conversion),
 * Request Unit (16 generic AEKey slots with Threshold/Batch/Enable/Status), and Quantum Crafter Unit
 * (16 validated pattern slots with Enable/KeepStock/MinInputReserve).
 */
public class MnemosyneUnitConfigMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 264;
    public static final int GUI_HEIGHT_NORMAL = 248;
    public static final int GUI_HEIGHT_OVERFLOW = 270;
    public static final int GUI_HEIGHT_QUANTUM = 278;
    public static final int PLAYER_INV_X = 52;

    public record InputReserve(ItemStack displayStack, long reserve) {
    }

    public record SlotDetail(int index, boolean enabled, long valueA, long valueB, int statusId, List<InputReserve> inputReserves) {
        public SlotDetail(int index, boolean enabled, long valueA, long valueB, int statusId) {
            this(index, enabled, valueA, valueB, statusId, List.of());
        }
    }

    private final BlockPos pos;
    @Nullable
    private final MnemosyneAthenaeumUnitBlockEntity unit;
    private final MnemosyneUnitKind kind;
    private final Player player;
    private final ContainerData data;
    private final SimpleContainer configInv;

    // Client-synced per-slot details (for Overflow thresholds, Request threshold/batch/enabled/status, Quantum enabled/keepStock)
    private List<SlotDetail> clientSlotDetails = List.of();
    private int syncTicker = 0;

    public int getGuiHeight() {
        if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) return GUI_HEIGHT_OVERFLOW;
        if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) return GUI_HEIGHT_QUANTUM;
        return GUI_HEIGHT_NORMAL;
    }

    public int getPlayerInvY() {
        if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) return 186;
        if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) return 194;
        return 164;
    }

    public MnemosyneUnitConfigMenu(int containerId, Inventory inv, FriendlyByteBuf buf) {
        this(containerId, inv, resolveUnit(inv, buf.readBlockPos()));
    }

    public MnemosyneUnitConfigMenu(
            int containerId, Inventory inv, @Nullable MnemosyneAthenaeumUnitBlockEntity unit
    ) {
        super(ModMenus.MNEMOSYNE_UNIT_CONFIG.get(), containerId);
        this.player = inv.player;
        this.unit = unit;
        this.pos = unit != null ? unit.getBlockPos() : BlockPos.ZERO;
        this.kind = unit != null ? unit.getKind() : MnemosyneUnitKind.BLANK;
        this.data = new SimpleContainerData(6);
        addDataSlots(this.data);

        int cfgSize = switch (kind.getCategory()) {
            case CABIN -> 1;
            case STORAGE_OVERFLOW -> 55; // 0..53 filter + 54 convert output
            case STORAGE_BULK -> 1;
            case STORAGE_TIERED, STORAGE_UNSTACKABLE -> 18;
            case REQUEST, QUANTUM_CRAFTER -> 16;
            default -> 0;
        };
        this.configInv = new SimpleContainer(cfgSize);

        refreshConfigInvFromUnit();

        if (kind == MnemosyneUnitKind.CABIN) {
            addSlot(new Slot(configInv, 0, 124, 48));
        } else if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            addSlot(new Slot(configInv, 0, 124, 42));
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            for (int r = 0; r < 6; r++) {
                for (int c = 0; c < 9; c++) {
                    addSlot(new Slot(configInv, r * 9 + c, 17 + c * 18, 27 + r * 18));
                }
            }
            addSlot(new Slot(configInv, 54, 213, 107));
        } else if (kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED
                || kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
            for (int r = 0; r < 2; r++) {
                for (int c = 0; c < 9; c++) {
                    addSlot(new Slot(configInv, r * 9 + c, 52 + c * 18, 48 + r * 18));
                }
            }
        } else if (kind == MnemosyneUnitKind.REQUEST || kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            for (int r = 0; r < 2; r++) {
                for (int c = 0; c < 8; c++) {
                    addSlot(new Slot(configInv, r * 8 + c, 60 + c * 18, 42 + r * 18));
                }
            }
        }

        int invY = getPlayerInvY();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, PLAYER_INV_X + col * 18, invY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, PLAYER_INV_X + col * 18, invY + 58));
        }
    }

    public void refreshConfigInvFromUnit() {
        if (unit == null || unit.getLevel() == null || unit.getLevel().isClientSide) {
            return;
        }
        int cfgSize = configInv.getContainerSize();
        for (int i = 0; i < cfgSize; i++) {
            configInv.setItem(i, ItemStack.EMPTY);
        }
        if (kind == MnemosyneUnitKind.CABIN) {
            configInv.setItem(0, unit.getCabinSingularityInventory().getStackInSlot(0).copy());
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            var list = unit.getQuantumEntries();
            for (int i = 0; i < Math.min(list.size(), cfgSize); i++) {
                configInv.setItem(i, list.get(i).pattern.copy());
            }
        } else if (kind == MnemosyneUnitKind.REQUEST) {
            var list = unit.getRequestEntries();
            for (int i = 0; i < Math.min(list.size(), cfgSize); i++) {
                configInv.setItem(i, MnemosyneKeyHelper.wrapKeyForDisplay(list.get(i).target));
            }
        } else if (kind.isStorageUnit()) {
            MnemosyneStorageSavedData.UnitRecord rec = unit.getStorageRecord();
            if (rec != null) {
                if (kind == MnemosyneUnitKind.STORAGE_BULK) {
                    configInv.setItem(0, MnemosyneKeyHelper.wrapKeyForDisplay(rec.bulkLockedKey));
                } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
                    for (int i = 0; i < Math.min(rec.filters.size(), 54); i++) {
                        configInv.setItem(i, MnemosyneKeyHelper.wrapKeyForDisplay(rec.filters.get(i)));
                    }
                    configInv.setItem(54, MnemosyneKeyHelper.wrapKeyForDisplay(rec.overflowConvertOutput));
                } else {
                    for (int i = 0; i < Math.min(rec.filters.size(), cfgSize); i++) {
                        configInv.setItem(i, MnemosyneKeyHelper.wrapKeyForDisplay(rec.filters.get(i)));
                    }
                }
            }
        }
    }

    @Nullable
    private static MnemosyneAthenaeumUnitBlockEntity resolveUnit(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity be ? be : null;
    }

    public int getConfigSlotCount() {
        return configInv.getContainerSize();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < configInv.getContainerSize()) {
            if (kind == MnemosyneUnitKind.CABIN && unit != null && !player.level().isClientSide) {
                ItemStack carried = getCarried();
                ItemStack current = unit.getCabinSingularityInventory().getStackInSlot(0);
                if (carried.isEmpty() && !current.isEmpty()) {
                    setCarried(current.copy());
                    unit.getCabinSingularityInventory().setItemDirect(0, ItemStack.EMPTY);
                    configInv.setItem(0, ItemStack.EMPTY);
                } else if (!carried.isEmpty()) {
                    if (!QuantumBridgeBlockEntity.isValidEntangledSingularity(carried)) {
                        if (player instanceof ServerPlayer sp) {
                            sp.displayClientMessage(
                                    Component.translatable("message.sakuramemorial.mnemosyne.need_singularity")
                                            .withStyle(ChatFormatting.RED), true);
                        }
                        return;
                    }
                    ItemStack insert = carried.copyWithCount(1);
                    unit.getCabinSingularityInventory().setItemDirect(0, insert);
                    configInv.setItem(0, insert);
                    if (current.isEmpty()) {
                        carried.shrink(1);
                    } else {
                        setCarried(current.copy());
                    }
                }
                broadcastChanges();
                return;
            }
            if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER && unit != null && !player.level().isClientSide) {
                var entry = unit.getQuantumEntries().get(slotId);
                ItemStack carried = getCarried();
                ItemStack cur = entry.pattern;
                if (carried.isEmpty() && !cur.isEmpty()) {
                    setCarried(cur.copy());
                    entry.pattern = ItemStack.EMPTY;
                    entry.minInputStock.clear();
                    configInv.setItem(slotId, ItemStack.EMPTY);
                } else if (!carried.isEmpty()) {
                    if (com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper
                            .decodeAndValidate(carried, player.level()) == null) {
                        return;
                    }
                    entry.pattern = carried.copyWithCount(1);
                    entry.minInputStock.clear();
                    configInv.setItem(slotId, entry.pattern.copy());
                    carried.shrink(1);
                    if (!cur.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(cur);
                    }
                }
                unit.setChanged();
                syncTicker = 0;
                broadcastChanges();
                return;
            }
            // Ghost filter slot for Storage / Request units (left-click: smart extract, right-click: container fluid/chem extract or clear)
            if (unit != null && !player.level().isClientSide) {
                ItemStack carried = getCarried();
                AEKey key = null;
                if (!carried.isEmpty()) {
                    if (button == 1) {
                        key = MnemosyneKeyHelper.extractContainedGenericKey(carried);
                    }
                    if (key == null) {
                        key = MnemosyneKeyHelper.extractKeyFromStack(carried, kind);
                    }
                    if (key == null && button == 0) {
                        // Also try contained fluid/chemical automatically on Fluid/Chem/Special/Overflow/Bulk/Request
                        AEKey contained = MnemosyneKeyHelper.extractContainedGenericKey(carried);
                        if (contained != null && (kind.getCategory() != MnemosyneUnitKind.Category.STORAGE_TIERED
                                || (kind.getMedia() != null && kind.getMedia().accepts(contained)))) {
                            key = contained;
                        }
                    }
                }
                applyGhostKey(slotId, key, player);
                broadcastChanges();
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    public void applyGhostGenericStack(int slotId, @Nullable GenericStack gs, Player player) {
        if (unit == null || player.level().isClientSide || slotId < 0 || slotId >= configInv.getContainerSize()) {
            return;
        }
        AEKey key = gs != null ? gs.what() : null;
        if (key != null && kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED
                && kind.getMedia() != null && !kind.getMedia().accepts(key)) {
            return;
        }
        if (key != null && kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
            if (!(key instanceof appeng.api.stacks.AEItemKey ik) || ik.getItem().getDefaultMaxStackSize() != 1) {
                return;
            }
        }
        applyGhostKey(slotId, key, player);
        broadcastChanges();
    }

    private void applyGhostKey(int slotId, @Nullable AEKey key, Player player) {
        if (unit == null || !(unit.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        if (kind == MnemosyneUnitKind.REQUEST) {
            var entry = unit.getRequestEntries().get(slotId);
            entry.target = key;
            if (key == null) {
                entry.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;
            }
            configInv.setItem(slotId, MnemosyneKeyHelper.wrapKeyForDisplay(key));
            unit.setChanged();
            return;
        }
        if (!kind.isStorageUnit()) {
            return;
        }
        MnemosyneStorageSavedData saved = MnemosyneStorageSavedData.get(sl.getServer());
        MnemosyneStorageSavedData.UnitRecord rec = saved.getOrCreate(unit.getOrCreateStorageId());
        if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            if (!rec.stacks.isEmpty() && rec.cachedTotalBytes.signum() > 0) {
                if (player instanceof ServerPlayer sp) {
                    sp.displayClientMessage(
                            Component.translatable("message.sakuramemorial.mnemosyne.bulk_not_empty")
                                    .withStyle(ChatFormatting.GOLD), true);
                }
                return;
            }
            rec.bulkLockedKey = key;
            configInv.setItem(0, MnemosyneKeyHelper.wrapKeyForDisplay(key));
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            if (slotId == 54) {
                rec.overflowConvertOutput = key;
                configInv.setItem(54, MnemosyneKeyHelper.wrapKeyForDisplay(key));
            } else {
                configInv.setItem(slotId, MnemosyneKeyHelper.wrapKeyForDisplay(key));
                rec.filters.clear();
                for (int i = 0; i < 54; i++) {
                    AEKey k = unwrapSlotKey(configInv.getItem(i));
                    if (k != null && !rec.filters.contains(k)) {
                        rec.filters.add(k);
                    }
                }
            }
        } else {
            configInv.setItem(slotId, MnemosyneKeyHelper.wrapKeyForDisplay(key));
            rec.filters.clear();
            for (int i = 0; i < configInv.getContainerSize(); i++) {
                AEKey k = unwrapSlotKey(configInv.getItem(i));
                if (k != null && !rec.filters.contains(k)) {
                    rec.filters.add(k);
                }
            }
        }
        saved.markDirty();
        notifyStorageUpdated();
    }

    @Nullable
    private static AEKey unwrapSlotKey(ItemStack stack) {
        if (stack.isEmpty()) return null;
        GenericStack gs = GenericStack.unwrapItemStack(stack);
        if (gs != null && gs.what() != null) return gs.what();
        return appeng.api.stacks.AEItemKey.of(stack);
    }

    public void partitionFromContents() {
        if (unit == null || !(unit.getLevel() instanceof ServerLevel sl) || !kind.isStorageUnit()) {
            return;
        }
        MnemosyneStorageSavedData saved = MnemosyneStorageSavedData.get(sl.getServer());
        MnemosyneStorageSavedData.UnitRecord rec = saved.getOrCreate(unit.getOrCreateStorageId());
        int cap = kind == MnemosyneUnitKind.STORAGE_OVERFLOW ? 54 : configInv.getContainerSize();
        rec.filters.clear();
        for (AEKey k : rec.stacks.keySet()) {
            if (rec.filters.size() >= cap) break;
            if (k != null) {
                rec.filters.add(k);
            }
        }
        saved.markDirty();
        refreshConfigInvFromUnit();
        notifyStorageUpdated();
    }

    public void clearFilters() {
        if (unit == null || !(unit.getLevel() instanceof ServerLevel sl) || !kind.isStorageUnit()) {
            return;
        }
        MnemosyneStorageSavedData saved = MnemosyneStorageSavedData.get(sl.getServer());
        MnemosyneStorageSavedData.UnitRecord rec = saved.getOrCreate(unit.getOrCreateStorageId());
        rec.filters.clear();
        rec.overflowThresholds.clear();
        saved.markDirty();
        refreshConfigInvFromUnit();
        notifyStorageUpdated();
    }

    public void setOverflowSlotThreshold(int slotIdx, long threshold) {
        if (unit == null || !(unit.getLevel() instanceof ServerLevel sl)
                || kind != MnemosyneUnitKind.STORAGE_OVERFLOW || slotIdx < 0 || slotIdx >= 54) {
            return;
        }
        AEKey k = unwrapSlotKey(configInv.getItem(slotIdx));
        if (k == null) return;
        MnemosyneStorageSavedData saved = MnemosyneStorageSavedData.get(sl.getServer());
        MnemosyneStorageSavedData.UnitRecord rec = saved.getOrCreate(unit.getOrCreateStorageId());
        rec.overflowThresholds.put(k, Math.max(0L, threshold));
        saved.markDirty();
        syncTicker = 0;
    }

    public void configureRequestSlot(int slotIdx, boolean enabled, long threshold, long batch) {
        if (unit == null || kind != MnemosyneUnitKind.REQUEST
                || slotIdx < 0 || slotIdx >= unit.getRequestEntries().size()) {
            return;
        }
        var e = unit.getRequestEntries().get(slotIdx);
        e.enabled = enabled;
        e.threshold = Math.max(0L, threshold);
        e.batchSize = Math.max(1L, batch);
        unit.setChanged();
        syncTicker = 0;
    }

    public void configureQuantumSlot(int slotIdx, boolean enabled, long keepStock) {
        if (unit == null || kind != MnemosyneUnitKind.QUANTUM_CRAFTER
                || slotIdx < 0 || slotIdx >= unit.getQuantumEntries().size()) {
            return;
        }
        var e = unit.getQuantumEntries().get(slotIdx);
        e.enabled = enabled;
        e.keepStock = Math.max(0L, keepStock);
        unit.setChanged();
        syncTicker = 0;
    }

    public void configureQuantumInputReserve(int slotIdx, int inputIdx, long reserve) {
        if (unit == null || kind != MnemosyneUnitKind.QUANTUM_CRAFTER
                || !(unit.getLevel() instanceof ServerLevel sl)
                || slotIdx < 0 || slotIdx >= unit.getQuantumEntries().size()
                || inputIdx < 0) {
            return;
        }
        var e = unit.getQuantumEntries().get(slotIdx);
        List<AEKey> keys = extractUniquePatternInputKeys(e.pattern, sl);
        if (inputIdx >= keys.size()) {
            return;
        }
        AEKey key = keys.get(inputIdx);
        long clamped = Math.max(0L, reserve);
        if (clamped <= 0L) {
            e.minInputStock.remove(key);
        } else {
            e.minInputStock.put(key, clamped);
        }
        unit.setChanged();
        syncTicker = 0;
    }

    public static List<AEKey> extractUniquePatternInputKeys(ItemStack pattern, ServerLevel level) {
        if (pattern.isEmpty()) return List.of();
        var details = PatternDetailsHelper.decodePattern(pattern, level);
        if (details == null) return List.of();
        List<AEKey> keys = new ArrayList<>();
        for (var input : details.getInputs()) {
            var choices = input.getPossibleInputs();
            if (choices.length > 0 && choices[0] != null && choices[0].what() != null) {
                AEKey k = choices[0].what();
                if (!keys.contains(k)) {
                    keys.add(k);
                }
            }
        }
        return keys;
    }

    private void notifyStorageUpdated() {
        if (unit != null && unit.getOwnerCore() != null) {
            unit.getOwnerCore().markStructureDirty();
            IStorageProvider.requestUpdate(unit.getOwnerCore().getMainNode());
        }
    }

    public void applySlotDetailsSync(List<SlotDetail> details) {
        this.clientSlotDetails = details;
    }

    @Nullable
    public SlotDetail getSlotDetail(int index) {
        for (SlotDetail d : clientSlotDetails) {
            if (d.index() == index) return d;
        }
        return null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (unit != null && unit.getLevel() != null && !unit.getLevel().isClientSide) {
            if (kind == MnemosyneUnitKind.CHANNEL) {
                data.set(0, unit.getChannelFreqId());
            } else if (kind == MnemosyneUnitKind.CABIN) {
                data.set(0, unit.getQuantumLink().getStatus().id());
            } else if (kind.isStorageUnit() && !kind.isInfiniteUnit() && kind != MnemosyneUnitKind.STORAGE_EVERYTHING) {
                MnemosyneStorageSavedData.UnitRecord rec = unit.getStorageRecord();
                if (rec != null) {
                    data.set(0, rec.priority);
                    data.set(1, rec.blacklistMode ? 1 : 0);
                    data.set(2, rec.bulkCompressedView ? 1 : 0);
                    data.set(3, (int) Math.min(Integer.MAX_VALUE, rec.overflowConvertRatio));
                    data.set(4, rec.stacks.size());
                }
            }
            if (player instanceof ServerPlayer sp && syncTicker-- <= 0) {
                syncTicker = 10;
                List<SlotDetail> details = buildSlotDetails();
                if (!details.isEmpty() || kind == MnemosyneUnitKind.STORAGE_OVERFLOW
                        || kind == MnemosyneUnitKind.REQUEST || kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                    PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.SyncUnitConfig(containerId, details));
                }
            }
        }
    }

    private List<SlotDetail> buildSlotDetails() {
        List<SlotDetail> out = new ArrayList<>();
        if (unit == null) return out;
        if (kind == MnemosyneUnitKind.REQUEST) {
            var list = unit.getRequestEntries();
            for (int i = 0; i < list.size(); i++) {
                var e = list.get(i);
                out.add(new SlotDetail(i, e.enabled, e.threshold, e.batchSize, e.status.id()));
            }
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            var list = unit.getQuantumEntries();
            ServerLevel sl = unit.getLevel() instanceof ServerLevel s ? s : null;
            for (int i = 0; i < list.size(); i++) {
                var e = list.get(i);
                List<InputReserve> reserves = new ArrayList<>();
                if (sl != null && !e.pattern.isEmpty()) {
                    for (AEKey k : extractUniquePatternInputKeys(e.pattern, sl)) {
                        reserves.add(new InputReserve(
                                MnemosyneKeyHelper.wrapKeyForDisplay(k),
                                e.minInputStock.getOrDefault(k, 0L)
                        ));
                    }
                }
                out.add(new SlotDetail(i, e.enabled, e.keepStock, e.minInputStock.size(), 0, reserves));
            }
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            MnemosyneStorageSavedData.UnitRecord rec = unit.getStorageRecord();
            if (rec != null) {
                for (int i = 0; i < 54; i++) {
                    AEKey k = unwrapSlotKey(configInv.getItem(i));
                    if (k != null) {
                        long th = rec.overflowThresholds.getOrDefault(k, 0L);
                        out.add(new SlotDetail(i, true, th, 0L, 0));
                    }
                }
            }
        }
        return out;
    }

    public BlockPos getPos() {
        return pos;
    }

    @Nullable
    public MnemosyneAthenaeumUnitBlockEntity getUnit() {
        return unit;
    }

    public MnemosyneUnitKind getKind() {
        return kind;
    }

    public int getData0() {
        return data.get(0);
    }

    public int getData1() {
        return data.get(1);
    }

    public int getData2() {
        return data.get(2);
    }

    public int getData3() {
        return data.get(3);
    }

    public int getData4() {
        return data.get(4);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (unit == null || player.level().isClientSide) {
            return ItemStack.EMPTY;
        }
        int cfgCount = configInv.getContainerSize();
        if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            if (index >= 0 && index < cfgCount) {
                var e = unit.getQuantumEntries().get(index);
                if (!e.pattern.isEmpty() && moveItemStackTo(e.pattern, cfgCount, slots.size(), true)) {
                    if (e.pattern.isEmpty()) {
                        e.minInputStock.clear();
                    }
                    configInv.setItem(index, e.pattern.isEmpty() ? ItemStack.EMPTY : e.pattern.copy());
                    unit.setChanged();
                    syncTicker = 0;
                    return ItemStack.EMPTY;
                }
            } else if (index >= cfgCount && index < slots.size()) {
                Slot invSlot = slots.get(index);
                ItemStack stack = invSlot.getItem();
                if (PatternDetailsHelper.isEncodedPattern(stack)) {
                    if (com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper
                            .decodeAndValidate(stack, player.level()) == null) {
                        return ItemStack.EMPTY;
                    }
                    for (int i = 0; i < unit.getQuantumEntries().size(); i++) {
                        var e = unit.getQuantumEntries().get(i);
                        if (e.pattern.isEmpty()) {
                            e.pattern = stack.copyWithCount(1);
                            e.minInputStock.clear();
                            configInv.setItem(i, e.pattern.copy());
                            stack.shrink(1);
                            invSlot.setChanged();
                            unit.setChanged();
                            syncTicker = 0;
                            break;
                        }
                    }
                }
            }
        } else if (kind == MnemosyneUnitKind.CABIN && index >= cfgCount && index < slots.size()) {
            Slot invSlot = slots.get(index);
            ItemStack stack = invSlot.getItem();
            if (QuantumBridgeBlockEntity.isValidEntangledSingularity(stack)
                    && unit.getCabinSingularityInventory().getStackInSlot(0).isEmpty()) {
                ItemStack single = stack.copyWithCount(1);
                unit.getCabinSingularityInventory().setItemDirect(0, single);
                configInv.setItem(0, single);
                stack.shrink(1);
                invSlot.setChanged();
                unit.setChanged();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return unit == null || player.distanceToSqr(pos.getCenter()) <= 64.0;
    }
}
