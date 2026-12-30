package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.AECapabilities;
import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.helpers.patternprovider.PatternProviderReturnInventory;
import appeng.me.service.CraftingService;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialPatternProviderMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * High-capacity (54-slot) native AE2 Pattern Provider for Sakura Memorial.
 * <p>
 * Key guarantees:
 * <ul>
 *   <li>Atomic full-batch {@code SIMULATE} pre-check across all input keys (items, fluids,
 *       chemicals via {@code MEStorage}/{@code GenericInternalInventory}, and {@code SakuraMemorialKey}).
 *       Uses virtual slot/tank snapshots so multiple distinct inputs never double-book the same empty slot.</li>
 *   <li>Supports stacks larger than 64 (compatible with {@code SakuraMachineBlockEntity.LargeStackItemHandler}).</li>
 *   <li>Routes {@code blank_module} safely into target {@code inputItems} via {@code IItemHandler} / {@code MEStorage}.</li>
 *   <li>Supports Blocking Mode, Lock Crafting Mode, Directional Push (all sides vs facing only), and Priority.</li>
 *   <li>Return-item insertion routes directly to {@link CraftingService#insertIntoCpus} first (waking both
 *       vanilla CPUs and {@code SomniumSubCraftingCpu}), then into ME storage.</li>
 * </ul>
 */
public class SakuraMemorialPatternProviderBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, ICraftingProvider, PatternContainer, InternalInventoryHost, MenuProvider {

    public static final int PATTERN_SLOTS = 54;
    public static final int RETURN_SLOTS = PatternProviderReturnInventory.NUMBER_OF_SLOTS;
    private static final double BASE_IDLE_POWER = 2.0;

    public enum LockMode {
        NONE,
        UNTIL_RETURNED,
        UNTIL_REDSTONE_HIGH,
        UNTIL_REDSTONE_LOW;

        public LockMode next() {
            LockMode[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }

        public static LockMode byOrdinal(int ord) {
            LockMode[] vals = values();
            return vals[Math.floorMod(ord, vals.length)];
        }
    }

    private static final IGridNodeListener<SakuraMemorialPatternProviderBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(SakuraMemorialPatternProviderBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(SakuraMemorialPatternProviderBlockEntity host, IGridNode node, State state) {
                    host.updateOnlineState();
                }

                @Override
                public void onGridChanged(SakuraMemorialPatternProviderBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                    ICraftingProvider.requestUpdate(host.mainNode);
                }

                @Override
                public void onInWorldConnectionChanged(SakuraMemorialPatternProviderBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                }
            };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final AppEngInternalInventory patternInv = new AppEngInternalInventory(this, PATTERN_SLOTS, 1);

    private final List<IPatternDetails> cachedPatterns = new ArrayList<>();
    private boolean patternsDirty = true;
    private boolean wasOnline = false;

    private boolean blockingMode = false;
    private LockMode lockMode = LockMode.NONE;
    private boolean facingOnly = false;
    private boolean hideInTerminal = false;
    private int priority = 0;

    // Pending result expectation when lockMode == UNTIL_RETURNED
    private final Map<AEKey, Long> expectedOutputs = new LinkedHashMap<>();

    // Vanilla-AE2-compatible 9-slot Return Inventory (buffers items/fluids/chemicals when ME is full/offline)
    private final PatternProviderReturnInventory returnInv = new PatternProviderReturnInventory(this::onReturnInvChanged);

    private final ReturnMeStorage returnMeStorage = new ReturnMeStorage();
    private final ReturnItemHandler returnItemHandler = new ReturnItemHandler();
    private final ReturnFluidHandler returnFluidHandler = new ReturnFluidHandler();

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isNetworkOnline() ? 1 : 0;
                case 1 -> blockingMode ? 1 : 0;
                case 2 -> lockMode.ordinal();
                case 3 -> facingOnly ? 1 : 0;
                case 4 -> isLocked() ? 1 : 0;
                case 5 -> priority & 0xFFFF;
                case 6 -> hideInTerminal ? 1 : 0;
                case 7 -> (priority >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 1 -> blockingMode = value != 0;
                case 2 -> lockMode = LockMode.byOrdinal(value);
                case 3 -> facingOnly = value != 0;
                case 5 -> priority = (priority & 0xFFFF0000) | (value & 0xFFFF);
                case 6 -> hideInTerminal = value != 0;
                case 7 -> priority = ((value & 0xFFFF) << 16) | (priority & 0xFFFF);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 8;
        }
    };

    public SakuraMemorialPatternProviderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(BASE_IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get())
                .addService(ICraftingProvider.class, this)
                .setInWorldNode(true);
        this.actionSource = IActionSource.ofMachine(() -> mainNode.getNode());
    }

    @Nullable
    private appeng.api.networking.security.IActionHost getGridNodeIfPresent() {
        return () -> mainNode.getNode();
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public AppEngInternalInventory getPatternInventory() {
        return patternInv;
    }

    public PatternProviderReturnInventory getReturnInv() {
        return returnInv;
    }

    private void onReturnInvChanged() {
        setChanged();
    }

    public MEStorage getReturnMeStorage() {
        return returnMeStorage;
    }

    public IItemHandler getReturnItemHandler() {
        return returnItemHandler;
    }

    public IFluidHandler getReturnFluidHandler() {
        return returnFluidHandler;
    }

    public boolean isBlockingMode() {
        return blockingMode;
    }

    public void toggleBlockingMode() {
        this.blockingMode = !this.blockingMode;
        setChanged();
    }

    public LockMode getLockMode() {
        return lockMode;
    }

    public void cycleLockMode() {
        this.lockMode = this.lockMode.next();
        if (this.lockMode != LockMode.UNTIL_RETURNED) {
            this.expectedOutputs.clear();
        }
        setChanged();
    }

    public boolean isFacingOnly() {
        return facingOnly;
    }

    public void toggleFacingOnly() {
        this.facingOnly = !this.facingOnly;
        setChanged();
    }

    public boolean isHideInTerminal() {
        return hideInTerminal;
    }

    public void toggleHideInTerminal() {
        this.hideInTerminal = !this.hideInTerminal;
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    public void clearLock() {
        if (!expectedOutputs.isEmpty()) {
            expectedOutputs.clear();
            setChanged();
        }
    }

    public boolean isNetworkOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(SakuraMemorialPatternProviderBlock.ONLINE)
                    && st.getValue(SakuraMemorialPatternProviderBlock.ONLINE);
        }
        return mainNode.isActive() && mainNode.isPowered();
    }

    private boolean isLocked() {
        if (lockMode == LockMode.NONE) {
            return false;
        }
        if (lockMode == LockMode.UNTIL_RETURNED) {
            return !expectedOutputs.isEmpty();
        }
        if (level == null) {
            return false;
        }
        boolean powered = level.hasNeighborSignal(worldPosition);
        return lockMode == LockMode.UNTIL_REDSTONE_HIGH ? !powered : powered;
    }

    public void onNeighborChanged() {
        if (level != null && !level.isClientSide) {
            setChanged();
        }
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, SakuraMemorialPatternProviderBlockEntity be
    ) {
        if (level.isClientSide) {
            return;
        }
        if (!be.returnInv.isEmpty() && be.isNetworkOnline()) {
            be.flushReturnInventory();
        }
        if (level.getGameTime() % 20L == 0L) {
            be.updateOnlineState();
        }
    }

    private void updateOnlineState() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean online = isNetworkOnline();
        if (online != wasOnline) {
            wasOnline = online;
            BlockState state = getBlockState();
            if (state.hasProperty(SakuraMemorialPatternProviderBlock.ONLINE)
                    && state.getValue(SakuraMemorialPatternProviderBlock.ONLINE) != online) {
                level.setBlock(worldPosition, state.setValue(SakuraMemorialPatternProviderBlock.ONLINE, online), 3);
            }
            setChanged();
        }
    }

    // ==================== Lifecycle ====================

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            patternsDirty = true;
            updateOnlineState();
            ICraftingProvider.requestUpdate(mainNode);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        SimpleContainer container = new SimpleContainer(PATTERN_SLOTS);
        for (int i = 0; i < PATTERN_SLOTS; i++) {
            container.setItem(i, patternInv.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, container);
        List<ItemStack> returnDrops = new ArrayList<>();
        returnInv.addDrops(returnDrops, level, worldPosition);
        for (ItemStack drop : returnDrops) {
            if (!drop.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), drop);
            }
        }
        returnInv.clear();
    }

    // ==================== InternalInventoryHost ====================

    @Override
    public void saveChangedInventory(AppEngInternalInventory inv) {
        patternsDirty = true;
        rebuildPatternCache();
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        patternsDirty = true;
        rebuildPatternCache();
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    @Override
    public boolean isClientSide() {
        return level != null && level.isClientSide;
    }

    private void rebuildPatternCache() {
        cachedPatterns.clear();
        if (level == null || level.isClientSide) {
            return;
        }
        for (int i = 0; i < PATTERN_SLOTS; i++) {
            ItemStack stack = patternInv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
                if (details != null) {
                    cachedPatterns.add(details);
                }
            }
        }
        patternsDirty = false;
    }

    // ==================== IInWorldGridNodeHost ====================

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    // ==================== ICraftingProvider ====================

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        if (patternsDirty) {
            rebuildPatternCache();
        }
        return cachedPatterns;
    }

    @Override
    public int getPatternPriority() {
        return priority;
    }

    @Override
    public boolean isBusy() {
        return isLocked();
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (level == null || level.isClientSide || !isNetworkOnline() || isLocked()) {
            return false;
        }
        if (patternDetails == null || inputHolder == null) {
            return false;
        }

        // Aggregate all inputs across KeyCounter[] using overflow-safe long addition
        LinkedHashMap<AEKey, Long> aggregated = new LinkedHashMap<>();
        for (KeyCounter counter : inputHolder) {
            if (counter == null) {
                continue;
            }
            for (var entry : counter) {
                AEKey key = entry.getKey();
                long amt = entry.getLongValue();
                if (key != null && amt > 0L) {
                    aggregated.merge(key, amt, SakuraMemorialPatternProviderBlockEntity::safeAdd);
                }
            }
        }
        if (aggregated.isEmpty()) {
            return false;
        }

        List<Direction> dirs = getCandidateDirections();
        for (Direction dir : dirs) {
            BlockPos targetPos = worldPosition.relative(dir);
            Direction accessSide = dir.getOpposite();
            if (!level.isLoaded(targetPos)) {
                continue;
            }
            BlockEntity targetBe = level.getBlockEntity(targetPos);
            if (targetBe == null) {
                continue;
            }
            if (blockingMode && hasAnyExistingInput(targetPos, accessSide, targetBe)) {
                continue;
            }
            if (tryPushBatchAtomic(targetPos, accessSide, targetBe, aggregated)) {
                if (lockMode == LockMode.UNTIL_RETURNED) {
                    recordExpectedOutputs(patternDetails);
                }
                return true;
            }
        }
        return false;
    }

    private List<Direction> getCandidateDirections() {
        if (getBlockState().hasProperty(SakuraMemorialPatternProviderBlock.PUSH_DIRECTION)) {
            Direction pushDir = getBlockState().getValue(SakuraMemorialPatternProviderBlock.PUSH_DIRECTION).toDirection();
            if (pushDir != null) {
                return List.of(pushDir);
            }
        }
        return List.of(Direction.values());
    }

    private boolean hasAnyExistingInput(BlockPos targetPos, Direction accessSide, BlockEntity targetBe) {
        return hasAnyExistingInputAt(level, targetPos, accessSide, targetBe);
    }

    public static boolean hasAnyExistingInputAt(Level level, BlockPos targetPos, Direction accessSide, BlockEntity targetBe) {
        if (targetBe instanceof SakuraMachineBlockEntity machine) {
            var inputs = machine.getInputItems();
            for (int i = 0; i < inputs.getSlots(); i++) {
                ItemStack st = inputs.getStackInSlot(i);
                if (!st.isEmpty() && !ModItems.isPlaceholder(st)) {
                    return true;
                }
            }
        }
        GenericInternalInventory genericInv = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, targetPos, accessSide);
        if (genericInv != null) {
            for (int i = 0; i < genericInv.size(); i++) {
                if (genericInv.getKey(i) != null && genericInv.getAmount(i) > 0L) {
                    return true;
                }
            }
        }
        IItemHandler itemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, accessSide);
        if (itemHandler != null) {
            for (int i = 0; i < itemHandler.getSlots(); i++) {
                ItemStack st = itemHandler.getStackInSlot(i);
                if (!st.isEmpty() && !ModItems.isPlaceholder(st)) {
                    return true;
                }
            }
        }
        IFluidHandler fluidHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, accessSide);
        if (fluidHandler != null) {
            for (int i = 0; i < fluidHandler.getTanks(); i++) {
                if (!fluidHandler.getFluidInTank(i).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Performs a full atomic {@code SIMULATE} pre-check for every input key in {@code aggregated},
     * using virtual slot/tank snapshots so distinct items/keys never double-book the same empty slot.
     * Only executes {@code MODULATE} if 100% of all inputs can be accepted.
     */
    private boolean tryPushBatchAtomic(
            BlockPos targetPos,
            Direction accessSide,
            BlockEntity targetBe,
            LinkedHashMap<AEKey, Long> aggregated
    ) {
        return tryPushBatchAtomicAt(level, actionSource, targetPos, accessSide, targetBe, aggregated);
    }

    public static boolean tryPushBatchAtomicAt(
            Level level,
            IActionSource actionSource,
            BlockPos targetPos,
            Direction accessSide,
            BlockEntity targetBe,
            LinkedHashMap<AEKey, Long> aggregated
    ) {
        MEStorage targetMe = level.getCapability(AECapabilities.ME_STORAGE, targetPos, accessSide);
        GenericInternalInventory targetGeneric = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, targetPos, accessSide);
        IItemHandler targetItems = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, accessSide);
        IFluidHandler targetFluids = level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, accessSide);

        // Separate keys by transport type
        List<Map.Entry<AEItemKey, Long>> itemEntries = new ArrayList<>();
        List<Map.Entry<AEKey, Long>> genericEntries = new ArrayList<>();
        for (var entry : aggregated.entrySet()) {
            if (entry.getKey() instanceof AEItemKey itemKey) {
                itemEntries.add(Map.entry(itemKey, entry.getValue()));
            } else {
                genericEntries.add(entry);
            }
        }

        // Case 1: Target exposes ME_STORAGE (e.g. Sakura Dreamweaver, Sakura Memorial Interface)
        // For SakuraMachineBlockEntity, also validate item slots virtually so two distinct items
        // never claim the same single empty slot during SIMULATE.
        if (targetMe != null && !(targetBe instanceof SakuraMachineBlockEntity)) {
            if (!canAcceptAllViaMeStorage(actionSource, targetMe, aggregated)) {
                return false;
            }
            for (var entry : aggregated.entrySet()) {
                targetMe.insert(entry.getKey(), entry.getValue(), Actionable.MODULATE, actionSource);
            }
            return true;
        }

        // Case 2: Target exposes GENERIC_INTERNAL_INV supporting all keys (e.g. Dreamweaver, AE2 Interface)
        if (targetGeneric != null && targetGeneric.canInsert()) {
            boolean allSupported = true;
            for (AEKey key : aggregated.keySet()) {
                if (!targetGeneric.isSupportedType(key)) {
                    allSupported = false;
                    break;
                }
            }
            if (allSupported) {
                List<SlotWrite> plan = planGenericInvWrites(targetGeneric, aggregated);
                if (plan == null) {
                    return false;
                }
                targetGeneric.beginBatch();
                try {
                    for (SlotWrite w : plan) {
                        targetGeneric.insert(w.slot, w.key, w.amount, Actionable.MODULATE);
                    }
                } finally {
                    targetGeneric.endBatch();
                }
                return true;
            }
        }

        // Case 3: Combined atomic plan across ItemHandler (items) + GenericInv/MEStorage/FluidHandler (non-items)
        // Handles all SakuraMachineBlockEntity machines (including large >64 stacks and blank_module into inputItems),
        // Dreamweaver (items in ItemHandler, fluids/chemicals/SakuraMemorialKey in GenericInv/MEStorage), and vanilla/mod machines.
        List<ItemSlotWrite> itemPlan = null;
        if (!itemEntries.isEmpty()) {
            if (targetItems == null) {
                return false;
            }
            itemPlan = planItemHandlerWrites(targetItems, itemEntries);
            if (itemPlan == null) {
                return false;
            }
        }

        List<SlotWrite> genericPlan = null;
        List<Map.Entry<AEKey, Long>> meFallbackEntries = new ArrayList<>();
        List<Map.Entry<AEFluidKey, Long>> fluidFallbackEntries = new ArrayList<>();

        if (!genericEntries.isEmpty()) {
            List<Map.Entry<AEKey, Long>> viaGeneric = new ArrayList<>();
            for (var entry : genericEntries) {
                AEKey key = entry.getKey();
                if (targetGeneric != null && targetGeneric.canInsert() && targetGeneric.isSupportedType(key)) {
                    viaGeneric.add(entry);
                } else if (targetMe != null) {
                    meFallbackEntries.add(entry);
                } else if (key instanceof AEFluidKey fluidKey && targetFluids != null) {
                    fluidFallbackEntries.add(Map.entry(fluidKey, entry.getValue()));
                } else {
                    // No compatible transport for this key (e.g. chemical without appmek or SakuraMemorialKey)
                    return false;
                }
            }

            if (!viaGeneric.isEmpty()) {
                LinkedHashMap<AEKey, Long> map = new LinkedHashMap<>();
                for (var e : viaGeneric) {
                    map.put(e.getKey(), e.getValue());
                }
                genericPlan = planGenericInvWrites(targetGeneric, map);
                if (genericPlan == null) {
                    return false;
                }
            }

            if (!meFallbackEntries.isEmpty()) {
                LinkedHashMap<AEKey, Long> map = new LinkedHashMap<>();
                for (var e : meFallbackEntries) {
                    map.put(e.getKey(), e.getValue());
                }
                if (!canAcceptAllViaMeStorage(actionSource, targetMe, map)) {
                    return false;
                }
            }

            if (!fluidFallbackEntries.isEmpty()) {
                if (!canAcceptAllViaFluidHandler(targetFluids, fluidFallbackEntries)) {
                    return false;
                }
            }
        }

        // === COMMIT PHASE (all pre-checks passed 100%) ===
        if (itemPlan != null && targetItems != null) {
            for (ItemSlotWrite w : itemPlan) {
                long rem = w.amount;
                while (rem > 0L) {
                    int chunk = (int) Math.min(Integer.MAX_VALUE, rem);
                    ItemStack leftover = targetItems.insertItem(w.slot, w.key.toStack(chunk), false);
                    int inserted = chunk - leftover.getCount();
                    if (inserted <= 0) {
                        break;
                    }
                    rem -= inserted;
                }
            }
        }
        if (genericPlan != null && targetGeneric != null) {
            targetGeneric.beginBatch();
            try {
                for (SlotWrite w : genericPlan) {
                    targetGeneric.insert(w.slot, w.key, w.amount, Actionable.MODULATE);
                }
            } finally {
                targetGeneric.endBatch();
            }
        }
        if (!meFallbackEntries.isEmpty() && targetMe != null) {
            for (var e : meFallbackEntries) {
                targetMe.insert(e.getKey(), e.getValue(), Actionable.MODULATE, actionSource);
            }
        }
        if (!fluidFallbackEntries.isEmpty() && targetFluids != null) {
            for (var e : fluidFallbackEntries) {
                long rem = e.getValue();
                while (rem > 0L) {
                    int chunk = (int) Math.min(Integer.MAX_VALUE, rem);
                    int filled = targetFluids.fill(e.getKey().toStack(chunk), IFluidHandler.FluidAction.EXECUTE);
                    if (filled <= 0) {
                        break;
                    }
                    rem -= filled;
                }
            }
        }
        return true;
    }

    private static boolean canAcceptAllViaMeStorage(IActionSource actionSource, MEStorage meStorage, Map<AEKey, Long> entries) {
        for (var entry : entries.entrySet()) {
            long sim = meStorage.insert(entry.getKey(), entry.getValue(), Actionable.SIMULATE, actionSource);
            if (sim < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    private record ItemSlotWrite(int slot, AEItemKey key, long amount) {
    }

    private record SlotWrite(int slot, AEKey key, long amount) {
    }

    /**
     * Simulates fitting all item inputs across {@code handler} using a virtual slot snapshot
     * so two distinct items can never double-book the same single empty slot, and handles >64 stacks cleanly.
     */
    @Nullable
    private static List<ItemSlotWrite> planItemHandlerWrites(
            IItemHandler handler,
            List<Map.Entry<AEItemKey, Long>> items
    ) {
        int slots = handler.getSlots();
        if (slots <= 0) {
            return null;
        }
        AEItemKey[] vKey = new AEItemKey[slots];
        long[] vCount = new long[slots];
        int[] vLimit = new int[slots];
        for (int s = 0; s < slots; s++) {
            ItemStack st = handler.getStackInSlot(s);
            if (!st.isEmpty()) {
                vKey[s] = AEItemKey.of(st);
                vCount[s] = st.getCount();
            }
            vLimit[s] = Math.max(0, handler.getSlotLimit(s));
        }

        List<ItemSlotWrite> plan = new ArrayList<>();
        for (var entry : items) {
            AEItemKey key = entry.getKey();
            long remaining = entry.getValue();
            ItemStack probe = key.toStack(1);

            // Pass 1: merge into existing matching slots
            for (int s = 0; s < slots && remaining > 0L; s++) {
                if (vKey[s] == null || !vKey[s].equals(key)) {
                    continue;
                }
                if (!handler.isItemValid(s, probe)) {
                    continue;
                }
                long cap = vLimit[s];
                long space = cap - vCount[s];
                if (space <= 0L) {
                    continue;
                }
                long toTry = Math.min(remaining, space);
                // Double-check against the handler's own SIMULATE insert
                int simChunk = (int) Math.min(Integer.MAX_VALUE, toTry);
                ItemStack leftover = handler.insertItem(s, key.toStack(simChunk), true);
                int accepted = simChunk - leftover.getCount();
                if (accepted > 0) {
                    long put = Math.min(toTry, accepted);
                    vCount[s] += put;
                    remaining -= put;
                    plan.add(new ItemSlotWrite(s, key, put));
                }
            }

            // Pass 2: fill empty slots
            for (int s = 0; s < slots && remaining > 0L; s++) {
                if (vKey[s] != null) {
                    continue;
                }
                if (!handler.isItemValid(s, probe)) {
                    continue;
                }
                long cap = vLimit[s];
                if (cap <= 0L) {
                    continue;
                }
                long toTry = Math.min(remaining, cap);
                int simChunk = (int) Math.min(Integer.MAX_VALUE, toTry);
                ItemStack leftover = handler.insertItem(s, key.toStack(simChunk), true);
                int accepted = simChunk - leftover.getCount();
                if (accepted > 0) {
                    long put = Math.min(toTry, accepted);
                    vKey[s] = key;
                    vCount[s] = put;
                    remaining -= put;
                    plan.add(new ItemSlotWrite(s, key, put));
                }
            }

            if (remaining > 0L) {
                return null;
            }
        }
        return plan;
    }

    /**
     * Simulates fitting all keys into {@code inv} using a virtual snapshot of its slots
     * so multiple distinct keys never claim the same empty slot.
     */
    @Nullable
    private static List<SlotWrite> planGenericInvWrites(
            GenericInternalInventory inv,
            Map<AEKey, Long> entries
    ) {
        int slots = inv.size();
        if (slots <= 0) {
            return null;
        }
        AEKey[] vKey = new AEKey[slots];
        long[] vAmount = new long[slots];
        for (int s = 0; s < slots; s++) {
            vKey[s] = inv.getKey(s);
            vAmount[s] = inv.getAmount(s);
        }

        List<SlotWrite> plan = new ArrayList<>();
        for (var entry : entries.entrySet()) {
            AEKey key = entry.getKey();
            long remaining = entry.getValue();
            long maxPerSlot = inv.getMaxAmount(key);
            if (maxPerSlot <= 0L) {
                return null;
            }

            // Pass 1: merge into existing matching slots
            for (int s = 0; s < slots && remaining > 0L; s++) {
                if (vKey[s] == null || !vKey[s].equals(key)) {
                    continue;
                }
                if (!inv.isAllowedIn(s, key)) {
                    continue;
                }
                long space = maxPerSlot - vAmount[s];
                if (space <= 0L) {
                    continue;
                }
                long toTry = Math.min(remaining, space);
                long accepted = inv.insert(s, key, toTry, Actionable.SIMULATE);
                if (accepted > 0L) {
                    long put = Math.min(toTry, accepted);
                    vAmount[s] += put;
                    remaining -= put;
                    plan.add(new SlotWrite(s, key, put));
                }
            }

            // Pass 2: empty slots
            for (int s = 0; s < slots && remaining > 0L; s++) {
                if (vKey[s] != null) {
                    continue;
                }
                if (!inv.isAllowedIn(s, key)) {
                    continue;
                }
                long toTry = Math.min(remaining, maxPerSlot);
                long accepted = inv.insert(s, key, toTry, Actionable.SIMULATE);
                if (accepted > 0L) {
                    long put = Math.min(toTry, accepted);
                    vKey[s] = key;
                    vAmount[s] = put;
                    remaining -= put;
                    plan.add(new SlotWrite(s, key, put));
                }
            }

            if (remaining > 0L) {
                return null;
            }
        }
        return plan;
    }

    /**
     * Simulates fitting all fluids across {@code handler}'s tanks using a virtual snapshot.
     */
    private static boolean canAcceptAllViaFluidHandler(
            IFluidHandler handler,
            List<Map.Entry<AEFluidKey, Long>> fluids
    ) {
        int tanks = handler.getTanks();
        if (tanks <= 0) {
            return false;
        }
        AEFluidKey[] vKey = new AEFluidKey[tanks];
        long[] vAmt = new long[tanks];
        long[] vCap = new long[tanks];
        for (int t = 0; t < tanks; t++) {
            FluidStack fs = handler.getFluidInTank(t);
            if (!fs.isEmpty()) {
                vKey[t] = AEFluidKey.of(fs);
                vAmt[t] = fs.getAmount();
            }
            vCap[t] = Math.max(0L, handler.getTankCapacity(t));
        }

        for (var entry : fluids) {
            AEFluidKey key = entry.getKey();
            long remaining = entry.getValue();
            FluidStack probe = key.toStack(1);

            for (int t = 0; t < tanks && remaining > 0L; t++) {
                if (vKey[t] == null || !vKey[t].equals(key)) {
                    continue;
                }
                if (!handler.isFluidValid(t, probe)) {
                    continue;
                }
                long space = vCap[t] - vAmt[t];
                if (space > 0L) {
                    long put = Math.min(remaining, space);
                    vAmt[t] += put;
                    remaining -= put;
                }
            }
            for (int t = 0; t < tanks && remaining > 0L; t++) {
                if (vKey[t] != null) {
                    continue;
                }
                if (!handler.isFluidValid(t, probe)) {
                    continue;
                }
                if (vCap[t] > 0L) {
                    long put = Math.min(remaining, vCap[t]);
                    vKey[t] = key;
                    vAmt[t] = put;
                    remaining -= put;
                }
            }
            if (remaining > 0L) {
                return false;
            }
        }
        return true;
    }

    private void recordExpectedOutputs(IPatternDetails patternDetails) {
        expectedOutputs.clear();
        for (GenericStack out : patternDetails.getOutputs()) {
            if (out != null && out.what() != null && out.amount() > 0L) {
                expectedOutputs.merge(out.what(), out.amount(), SakuraMemorialPatternProviderBlockEntity::safeAdd);
            }
        }
        setChanged();
    }

    private void onOutputReturned(AEKey key, long amount) {
        if (expectedOutputs.isEmpty() || key == null || amount <= 0L) {
            return;
        }
        Long need = expectedOutputs.get(key);
        if (need != null) {
            if (amount >= need) {
                expectedOutputs.remove(key);
            } else {
                expectedOutputs.put(key, need - amount);
            }
            setChanged();
        }
    }

    private long insertIntoCpusThenMe(AEKey key, long amount, Actionable mode) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        IGrid grid = mainNode.getGrid();
        long accepted = 0L;
        if (grid != null && grid.getCraftingService() instanceof CraftingService cs) {
            accepted += cs.insertIntoCpus(key, amount, mode);
        }
        long rem = amount - accepted;
        if (rem > 0L && grid != null && grid.getStorageService() != null) {
            MEStorage storage = grid.getStorageService().getInventory();
            if (storage != null) {
                accepted += storage.insert(key, rem, mode, actionSource);
            }
        }
        if (mode == Actionable.MODULATE && accepted > 0L) {
            onOutputReturned(key, accepted);
        }
        return accepted;
    }

    /**
     * Routes returned outputs into Crafting CPUs -> ME Storage first; if the ME network is offline or full,
     * buffers the remainder into the 9-slot {@link #returnInv} just like AE2's vanilla Pattern Provider.
     */
    public long insertReturned(AEKey key, long amount, Actionable mode) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        long accepted = insertIntoCpusThenMe(key, amount, mode);
        long rem = amount - accepted;
        if (rem > 0L) {
            long buffered = returnInv.insert(key, rem, mode, actionSource);
            if (mode == Actionable.MODULATE && buffered > 0L) {
                onOutputReturned(key, buffered);
                setChanged();
            }
            accepted += buffered;
        }
        return accepted;
    }

    private void flushReturnInventory() {
        boolean changed = false;
        for (int i = 0; i < returnInv.size(); i++) {
            GenericStack gs = returnInv.getStack(i);
            if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                continue;
            }
            long inserted = insertIntoCpusThenMe(gs.what(), gs.amount(), Actionable.MODULATE);
            if (inserted >= gs.amount()) {
                returnInv.setStack(i, null);
                changed = true;
            } else if (inserted > 0L) {
                returnInv.setStack(i, new GenericStack(gs.what(), gs.amount() - inserted));
                changed = true;
            }
        }
        if (changed) {
            setChanged();
        }
    }

    private static long safeAdd(long a, long b) {
        long r = a + b;
        return r < 0L ? Long.MAX_VALUE : r;
    }

    // ==================== PatternContainer ====================

    @Nullable
    @Override
    public IGrid getGrid() {
        return mainNode.getGrid();
    }

    @Override
    public boolean isVisibleInTerminal() {
        return !hideInTerminal;
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        return patternInv;
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        AEItemKey icon = AEItemKey.of(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get());
        Component name = ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get().getName();
        return new PatternContainerGroup(icon, name, List.of());
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SakuraMemorialPatternProviderMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        patternInv.writeToNBT(tag, "Patterns", registries);
        tag.putBoolean("BlockingMode", blockingMode);
        tag.putInt("LockMode", lockMode.ordinal());
        tag.putBoolean("FacingOnly", facingOnly);
        tag.putBoolean("HideInTerminal", hideInTerminal);
        tag.putInt("Priority", priority);

        ListTag expList = new ListTag();
        for (var entry : expectedOutputs.entrySet()) {
            net.minecraft.nbt.Tag encoded = GenericStack.writeTag(registries, new GenericStack(entry.getKey(), entry.getValue()));
            if (encoded != null) {
                CompoundTag ct = new CompoundTag();
                ct.put("Stack", encoded);
                expList.add(ct);
            }
        }
        tag.put("ExpectedOutputs", expList);

        returnInv.writeToChildTag(tag, "ReturnInv", registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        patternInv.readFromNBT(tag, "Patterns", registries);
        blockingMode = tag.getBoolean("BlockingMode");
        lockMode = LockMode.byOrdinal(tag.getInt("LockMode"));
        facingOnly = tag.getBoolean("FacingOnly");
        hideInTerminal = tag.getBoolean("HideInTerminal");
        priority = tag.getInt("Priority");

        expectedOutputs.clear();
        ListTag expList = tag.getList("ExpectedOutputs", Tag.TAG_COMPOUND);
        for (int i = 0; i < expList.size(); i++) {
            GenericStack gs = GenericStack.readTag(registries, expList.getCompound(i).getCompound("Stack"));
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                expectedOutputs.merge(gs.what(), gs.amount(), SakuraMemorialPatternProviderBlockEntity::safeAdd);
            }
        }

        returnInv.clear();
        if (tag.contains("ReturnInv")) {
            returnInv.readFromChildTag(tag, "ReturnInv", registries);
        }
        // Migrate any legacy PendingReturns buffer seamlessly into ReturnInv
        if (tag.contains("PendingReturns", Tag.TAG_LIST)) {
            ListTag retList = tag.getList("PendingReturns", Tag.TAG_COMPOUND);
            for (int i = 0; i < retList.size(); i++) {
                GenericStack gs = GenericStack.readTag(registries, retList.getCompound(i).getCompound("Stack"));
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    returnInv.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
                }
            }
        }
        patternsDirty = true;
    }

    // ==================== Return-Path Adapters ====================

    private final class ReturnMeStorage implements MEStorage {
        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return insertReturned(what, amount, mode);
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return 0L;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
        }

        @Override
        public Component getDescription() {
            return SakuraMemorialPatternProviderBlockEntity.this.getDisplayName();
        }
    }

    private final class ReturnItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return RETURN_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= returnInv.size()) {
                return ItemStack.EMPTY;
            }
            GenericStack gs = returnInv.getStack(slot);
            if (gs != null && gs.what() instanceof AEItemKey itemKey && gs.amount() > 0L) {
                return itemKey.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount()));
            }
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            AEItemKey key = AEItemKey.of(stack);
            if (key == null) {
                return stack;
            }
            long inserted = insertReturned(key, stack.getCount(), simulate ? Actionable.SIMULATE : Actionable.MODULATE);
            int rem = stack.getCount() - (int) Math.min(stack.getCount(), inserted);
            return rem <= 0 ? ItemStack.EMPTY : stack.copyWithCount(rem);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !stack.isEmpty();
        }
    }

    private final class ReturnFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return !stack.isEmpty();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            AEFluidKey key = AEFluidKey.of(resource);
            if (key == null) {
                return 0;
            }
            long inserted = insertReturned(key, resource.getAmount(),
                    action.simulate() ? Actionable.SIMULATE : Actionable.MODULATE);
            return (int) Math.min(Integer.MAX_VALUE, inserted);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
