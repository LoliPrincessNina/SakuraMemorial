package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import appeng.helpers.IPriorityHost;
import appeng.helpers.InterfaceLogicHost;
import appeng.me.service.CraftingService;
import appeng.menu.ISubMenu;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraMemorialInterfaceBlock;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialInterfaceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.OptionalInt;

/**
 * High-capacity (36 config + 36 storage slots, 9×4) native AE2 Interface for
 * Sakura Memorial.
 * <p>
 * Key features:
 * <ul>
 * <li>Supports items, fluids, {@link SakuraMemorialKeyType}, and Mekanism
 * chemicals (soft-compat via {@code appmek}).</li>
 * <li>Overflow-safe {@code long} capacities up to {@link #MAX_SLOT_AMOUNT} with
 * no {@code int} truncation.</li>
 * <li>When external machines/pipes push outputs in, prioritizes
 * {@link CraftingService#insertIntoCpus(AEKey, long, Actionable)} first (waking
 * vanilla CPUs and
 * {@code SomniumSubCraftingCpu}), then inserts remainder into the ME Network,
 * and finally local buffers.</li>
 * <li>Periodic stocking keeps storage slots matched to config filters and
 * pushes excess back to CPUs/ME.</li>
 * </ul>
 */
public class SakuraMemorialInterfaceBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IPriorityHost, MenuProvider {

    public static final int SLOT_COUNT = 36;
    public static final long MAX_SLOT_AMOUNT = Long.MAX_VALUE / 4L;
    private static final double BASE_IDLE_POWER = 2.0;

    private static final IGridNodeListener<SakuraMemorialInterfaceBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(SakuraMemorialInterfaceBlockEntity host, IGridNode node) {
            host.setChanged();
        }

        @Override
        public void onStateChanged(SakuraMemorialInterfaceBlockEntity host, IGridNode node, State state) {
            host.updateOnlineState();
        }

        @Override
        public void onGridChanged(SakuraMemorialInterfaceBlockEntity host, IGridNode node) {
            host.updateOnlineState();
        }

        @Override
        public void onInWorldConnectionChanged(SakuraMemorialInterfaceBlockEntity host, IGridNode node) {
            host.updateOnlineState();
        }
    };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final IActionSource interfaceRequestSource;

    private final GenericStack[] configSlots = new GenericStack[SLOT_COUNT];
    private final GenericStack[] storageSlots = new GenericStack[SLOT_COUNT];

    private boolean cpuPriorityReturn = true;
    private boolean autoReturnExcess = true;
    private int priority = 0;
    private boolean wasOnline = false;
    private int syncCounter = 0;

    private final InterfaceMeStorage meStorageAdapter = new InterfaceMeStorage();
    private final InterfaceGenericInv genericInvAdapter = new InterfaceGenericInv();
    private final InterfaceItemHandler itemHandlerAdapter = new InterfaceItemHandler();
    private final InterfaceFluidHandler fluidHandlerAdapter = new InterfaceFluidHandler();

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isNetworkOnline() ? 1 : 0;
                case 1 -> cpuPriorityReturn ? 1 : 0;
                case 2 -> autoReturnExcess ? 1 : 0;
                case 3 -> priority & 0xFFFF;
                case 4 -> (priority >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 1 -> cpuPriorityReturn = value != 0;
                case 2 -> autoReturnExcess = value != 0;
                case 3 -> priority = (priority & 0xFFFF0000) | (value & 0xFFFF);
                case 4 -> priority = ((value & 0xFFFF) << 16) | (priority & 0xFFFF);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public SakuraMemorialInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(BASE_IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get())
                .setInWorldNode(true);
        this.actionSource = IActionSource.ofMachine(() -> mainNode.getNode());
        this.interfaceRequestSource = IActionSource.ofMachine(() -> mainNode.getNode());
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public MEStorage getMeStorage() {
        return meStorageAdapter;
    }

    public GenericInternalInventory getGenericInv() {
        return genericInvAdapter;
    }

    public IItemHandler getItemHandler() {
        return itemHandlerAdapter;
    }

    public IFluidHandler getFluidHandler() {
        return fluidHandlerAdapter;
    }

    public boolean isNetworkOnline() {
        if (level != null && level.isClientSide) {
            BlockState st = getBlockState();
            return st.hasProperty(SakuraMemorialInterfaceBlock.ONLINE)
                    && st.getValue(SakuraMemorialInterfaceBlock.ONLINE);
        }
        return mainNode.isActive() && mainNode.isPowered();
    }

    public boolean isCpuPriorityReturn() {
        return cpuPriorityReturn;
    }

    public void toggleCpuPriorityReturn() {
        this.cpuPriorityReturn = !this.cpuPriorityReturn;
        setChanged();
    }

    public boolean isAutoReturnExcess() {
        return autoReturnExcess;
    }

    public void toggleAutoReturnExcess() {
        this.autoReturnExcess = !this.autoReturnExcess;
        setChanged();
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setPriority(int priority) {
        this.priority = priority;
        setChanged();
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get());
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        player.openMenu(this, worldPosition);
    }

    private OptionalInt getRequestInterfacePriority(IActionSource source) {
        if (source == null) {
            return OptionalInt.empty();
        }
        return source.machine()
                .map(host -> {
                    IGridNode otherNode = host.getActionableNode();
                    if (otherNode == null) {
                        return OptionalInt.empty();
                    }
                    Object owner = otherNode.getOwner();
                    if (owner instanceof IPriorityHost ph
                            && (owner instanceof SakuraMemorialInterfaceBlockEntity
                                    || owner instanceof InterfaceLogicHost)) {
                        return OptionalInt.of(ph.getPriority());
                    }
                    return OptionalInt.empty();
                })
                .orElseGet(OptionalInt::empty);
    }

    private boolean isSameGrid(IActionSource source) {
        if (source == null || mainNode.getGrid() == null) {
            return false;
        }
        IGrid otherGrid = source.machine()
                .map(host -> host.getActionableNode())
                .map(IGridNode::getGrid)
                .orElse(null);
        return otherGrid == mainNode.getGrid();
    }

    public int getSyncCounter() {
        return syncCounter;
    }

    private void markSlotsDirty() {
        syncCounter++;
        setChanged();
    }

    @Nullable
    public GenericStack getConfigSlot(int slot) {
        return (slot >= 0 && slot < SLOT_COUNT) ? configSlots[slot] : null;
    }

    public void setConfigSlot(int slot, @Nullable GenericStack stack) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        if (stack == null || stack.what() == null || stack.amount() <= 0L
                || !isSupportedKeyType(stack.what().getType())) {
            configSlots[slot] = null;
        } else {
            configSlots[slot] = new GenericStack(stack.what(), Math.min(MAX_SLOT_AMOUNT, stack.amount()));
        }
        markSlotsDirty();
    }

    @Nullable
    public GenericStack getStorageSlot(int slot) {
        return (slot >= 0 && slot < SLOT_COUNT) ? storageSlots[slot] : null;
    }

    public void setStorageSlot(int slot, @Nullable GenericStack stack) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        if (stack == null || stack.what() == null || stack.amount() <= 0L
                || !isSupportedKeyType(stack.what().getType())) {
            storageSlots[slot] = null;
        } else {
            storageSlots[slot] = new GenericStack(stack.what(), Math.min(MAX_SLOT_AMOUNT, stack.amount()));
        }
        markSlotsDirty();
    }

    public GenericStack[] copyConfigSlots() {
        return configSlots.clone();
    }

    public GenericStack[] copyStorageSlots() {
        return storageSlots.clone();
    }

    public static boolean isSupportedKeyType(@Nullable AEKeyType type) {
        if (type == null) {
            return false;
        }
        if (type == AEKeyType.items() || type == AEKeyType.fluids() || type == SakuraMemorialKeyType.INSTANCE) {
            return true;
        }
        if (PhasorChemicalBridge.isAppMekLoaded()) {
            String ns = type.getId().getNamespace();
            return "appmek".equals(ns) || "mekanism".equals(ns);
        }
        return false;
    }

    // ==================== Lifecycle & Tick ====================

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            updateOnlineState();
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

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, SakuraMemorialInterfaceBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        long gameTime = level.getGameTime();
        if (gameTime % 20L == 0L) {
            be.updateOnlineState();
        }
        if (gameTime % 5L == 0L && be.isNetworkOnline()) {
            be.updateStocking();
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
            if (state.hasProperty(SakuraMemorialInterfaceBlock.ONLINE)
                    && state.getValue(SakuraMemorialInterfaceBlock.ONLINE) != online) {
                level.setBlock(worldPosition, state.setValue(SakuraMemorialInterfaceBlock.ONLINE, online), 3);
            }
            setChanged();
        }
    }

    /**
     * Routes incoming external keys to AE2 Crafting CPUs (including Somnium
     * Planisphere sub-CPUs)
     * FIRST when {@link #cpuPriorityReturn} is enabled, then stores the remainder
     * into the ME Network,
     * and finally falls back to local storage slots if the network is full or
     * offline.
     */
    public long insertExternal(AEKey key, long amount, Actionable mode) {
        if (key == null || amount <= 0L || !isSupportedKeyType(key.getType())) {
            return 0L;
        }
        long remaining = amount;
        IGrid grid = mainNode.getGrid();

        if (cpuPriorityReturn && grid != null && grid.getCraftingService() instanceof CraftingService cs) {
            long cpuAccepted = cs.insertIntoCpus(key, remaining, mode);
            remaining -= cpuAccepted;
        }

        if (remaining > 0L && isNetworkOnline() && grid != null && grid.getStorageService() != null) {
            MEStorage netStorage = grid.getStorageService().getInventory();
            if (netStorage != null) {
                long netAccepted = netStorage.insert(key, remaining, mode, actionSource);
                remaining -= netAccepted;
            }
        }

        if (remaining > 0L) {
            long bufAccepted = insertIntoLocalBuffer(key, remaining, mode);
            remaining -= bufAccepted;
        }

        return amount - remaining;
    }

    private long insertIntoLocalBuffer(AEKey key, long amount, Actionable mode) {
        if (amount <= 0L) {
            return 0L;
        }
        long remaining = amount;
        boolean changed = false;

        // Pass 1: merge into matching slots
        for (int i = 0; i < SLOT_COUNT && remaining > 0L; i++) {
            GenericStack cur = storageSlots[i];
            if (cur != null && cur.what().equals(key)) {
                long space = MAX_SLOT_AMOUNT - cur.amount();
                if (space > 0L) {
                    long put = Math.min(remaining, space);
                    if (mode == Actionable.MODULATE) {
                        storageSlots[i] = new GenericStack(key, cur.amount() + put);
                        changed = true;
                    }
                    remaining -= put;
                }
            }
        }

        // Pass 2: empty slots (prefer unconfigured slots or slots configured for this
        // key)
        for (int i = 0; i < SLOT_COUNT && remaining > 0L; i++) {
            if (storageSlots[i] == null) {
                GenericStack cfg = configSlots[i];
                if (cfg == null || cfg.what().equals(key)) {
                    long put = Math.min(remaining, MAX_SLOT_AMOUNT);
                    if (mode == Actionable.MODULATE) {
                        storageSlots[i] = new GenericStack(key, put);
                        changed = true;
                    }
                    remaining -= put;
                }
            }
        }

        if (changed) {
            markSlotsDirty();
        }
        return amount - remaining;
    }

    /**
     * Routes completed outputs to Crafting CPUs FIRST, then stores any surplus in
     * the ME Network.
     */
    private long insertIntoCpusThenMe(AEKey key, long amount) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        IGrid grid = mainNode.getGrid();
        long accepted = 0L;
        if (cpuPriorityReturn && grid != null && grid.getCraftingService() instanceof CraftingService cs) {
            accepted += cs.insertIntoCpus(key, amount, Actionable.MODULATE);
        }
        long rem = amount - accepted;
        if (rem > 0L && grid != null && grid.getStorageService() != null) {
            MEStorage netStorage = grid.getStorageService().getInventory();
            if (netStorage != null) {
                long sim = netStorage.insert(key, rem, Actionable.SIMULATE, interfaceRequestSource);
                if (sim > 0L) {
                    accepted += netStorage.insert(key, sim, Actionable.MODULATE, interfaceRequestSource);
                }
            }
        }
        return accepted;
    }

    private void updateStocking() {
        IGrid grid = mainNode.getGrid();
        if (grid == null || grid.getStorageService() == null) {
            return;
        }
        MEStorage netStorage = grid.getStorageService().getInventory();
        if (netStorage == null) {
            return;
        }

        boolean changed = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            GenericStack cfg = configSlots[i];
            GenericStack cur = storageSlots[i];

            if (cfg == null) {
                if (autoReturnExcess && cur != null && cur.amount() > 0L) {
                    long moved = insertIntoCpusThenMe(cur.what(), cur.amount());
                    if (moved >= cur.amount()) {
                        storageSlots[i] = null;
                        changed = true;
                    } else if (moved > 0L) {
                        storageSlots[i] = new GenericStack(cur.what(), cur.amount() - moved);
                        changed = true;
                    }
                }
                continue;
            }

            // Config is set: first return mismatched items
            if (cur != null && !cur.what().equals(cfg.what())) {
                if (autoReturnExcess) {
                    long moved = insertIntoCpusThenMe(cur.what(), cur.amount());
                    if (moved >= cur.amount()) {
                        storageSlots[i] = null;
                        cur = null;
                        changed = true;
                    } else if (moved > 0L) {
                        cur = new GenericStack(cur.what(), cur.amount() - moved);
                        storageSlots[i] = cur;
                        changed = true;
                    }
                }
                if (cur != null) {
                    continue;
                }
            }

            long curAmt = cur == null ? 0L : cur.amount();
            long targetAmt = cfg.amount();
            if (curAmt < targetAmt) {
                long need = targetAmt - curAmt;
                long pulled = netStorage.extract(cfg.what(), need, Actionable.MODULATE, interfaceRequestSource);
                if (pulled > 0L) {
                    storageSlots[i] = new GenericStack(cfg.what(), curAmt + pulled);
                    changed = true;
                }
            } else if (curAmt > targetAmt && autoReturnExcess) {
                long excess = curAmt - targetAmt;
                long moved = insertIntoCpusThenMe(cfg.what(), excess);
                if (moved > 0L) {
                    long newAmt = curAmt - moved;
                    storageSlots[i] = newAmt <= 0L ? null : new GenericStack(cfg.what(), newAmt);
                    changed = true;
                }
            }
        }

        if (changed) {
            markSlotsDirty();
        }
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            GenericStack gs = storageSlots[i];
            if (gs != null && gs.what() instanceof AEItemKey itemKey && gs.amount() > 0L) {
                long rem = gs.amount();
                int maxStack = Math.max(1, itemKey.getMaxStackSize());
                int dropsLeft = 64; // safety cap against dropping millions of item entities
                while (rem > 0L && dropsLeft-- > 0) {
                    int drop = (int) Math.min(maxStack, rem);
                    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                            itemKey.toStack(drop));
                    rem -= drop;
                }
            }
            storageSlots[i] = null;
        }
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

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return ModBlocks.SAKURA_MEMORIAL_INTERFACE.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SakuraMemorialInterfaceMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.putBoolean("CpuPriorityReturn", cpuPriorityReturn);
        tag.putBoolean("AutoReturnExcess", autoReturnExcess);
        tag.putInt("Priority", priority);
        saveGenericArray(tag, "ConfigSlots", configSlots, registries);
        saveGenericArray(tag, "StorageSlots", storageSlots, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        cpuPriorityReturn = !tag.contains("CpuPriorityReturn") || tag.getBoolean("CpuPriorityReturn");
        autoReturnExcess = !tag.contains("AutoReturnExcess") || tag.getBoolean("AutoReturnExcess");
        priority = tag.getInt("Priority");
        loadGenericArray(tag, "ConfigSlots", configSlots, registries);
        loadGenericArray(tag, "StorageSlots", storageSlots, registries);
    }

    private static void saveGenericArray(
            CompoundTag parent, String key, GenericStack[] array, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < array.length; i++) {
            GenericStack gs = array[i];
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                net.minecraft.nbt.Tag encoded = GenericStack.writeTag(registries, gs);
                if (encoded != null) {
                    CompoundTag entry = new CompoundTag();
                    entry.putInt("Slot", i);
                    entry.put("Stack", encoded);
                    list.add(entry);
                }
            }
        }
        parent.put(key, list);
    }

    private static void loadGenericArray(
            CompoundTag parent, String key, GenericStack[] array, HolderLookup.Provider registries) {
        for (int i = 0; i < array.length; i++) {
            array[i] = null;
        }
        ListTag list = parent.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < array.length) {
                GenericStack gs = GenericStack.readTag(registries, entry.getCompound("Stack"));
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    array[slot] = new GenericStack(gs.what(), Math.min(MAX_SLOT_AMOUNT, gs.amount()));
                }
            }
        }
    }

    // ==================== MEStorage Adapter ====================

    private final class InterfaceMeStorage implements MEStorage {
        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (what == null || amount <= 0L || !isSupportedKeyType(what.getType())) {
                return 0L;
            }
            // Prevent ping-pong loops with other interfaces (ours or AE2's) on the same
            // grid
            if (getRequestInterfacePriority(source).isPresent() && isSameGrid(source)) {
                return 0L;
            }
            // Storage Bus access operates strictly on local buffer to avoid ME -> Bus -> ME
            // recursion
            return insertIntoLocalBuffer(what, amount, mode);
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (what == null || amount <= 0L) {
                return 0L;
            }
            // Respect priority between interfaces on the same grid to prevent ping-pong
            // stocking
            OptionalInt requestPriority = getRequestInterfacePriority(source);
            if (requestPriority.isPresent() && requestPriority.getAsInt() <= getPriority() && isSameGrid(source)) {
                return 0L;
            }
            long remaining = amount;
            boolean changed = false;
            for (int i = 0; i < SLOT_COUNT && remaining > 0L; i++) {
                GenericStack cur = storageSlots[i];
                if (cur != null && cur.what().equals(what) && cur.amount() > 0L) {
                    long take = Math.min(remaining, cur.amount());
                    if (mode == Actionable.MODULATE) {
                        long left = cur.amount() - take;
                        storageSlots[i] = left <= 0L ? null : new GenericStack(what, left);
                        changed = true;
                    }
                    remaining -= take;
                }
            }
            if (changed) {
                markSlotsDirty();
            }
            return amount - remaining;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            for (int i = 0; i < SLOT_COUNT; i++) {
                GenericStack cur = storageSlots[i];
                if (cur != null && cur.what() != null && cur.amount() > 0L) {
                    out.add(cur.what(), cur.amount());
                }
            }
        }

        @Override
        public Component getDescription() {
            return SakuraMemorialInterfaceBlockEntity.this.getDisplayName();
        }
    }

    // ==================== GenericInternalInventory Adapter ====================

    private final class InterfaceGenericInv implements GenericInternalInventory {
        private int batchDepth = 0;
        private boolean dirtyInBatch = false;

        @Override
        public int size() {
            return SLOT_COUNT;
        }

        @Nullable
        @Override
        public GenericStack getStack(int slot) {
            return getStorageSlot(slot);
        }

        @Nullable
        @Override
        public AEKey getKey(int slot) {
            GenericStack gs = getStorageSlot(slot);
            return gs == null ? null : gs.what();
        }

        @Override
        public long getAmount(int slot) {
            GenericStack gs = getStorageSlot(slot);
            return gs == null ? 0L : gs.amount();
        }

        @Override
        public long getMaxAmount(AEKey key) {
            return MAX_SLOT_AMOUNT;
        }

        @Override
        public long getCapacity(AEKeyType space) {
            return isSupportedKeyType(space) ? MAX_SLOT_AMOUNT : 0L;
        }

        @Override
        public boolean canInsert() {
            return true;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public void setStack(int slot, @Nullable GenericStack stack) {
            if (slot < 0 || slot >= SLOT_COUNT) {
                return;
            }
            storageSlots[slot] = (stack != null && stack.what() != null && stack.amount() > 0L
                    && isSupportedKeyType(stack.what().getType()))
                            ? new GenericStack(stack.what(), Math.min(MAX_SLOT_AMOUNT, stack.amount()))
                            : null;
            onChange();
        }

        @Override
        public boolean isSupportedType(AEKeyType type) {
            return isSupportedKeyType(type);
        }

        @Override
        public boolean isAllowedIn(int slot, AEKey key) {
            if (slot < 0 || slot >= SLOT_COUNT || key == null || !isSupportedKeyType(key.getType())) {
                return false;
            }
            GenericStack cfg = configSlots[slot];
            return cfg == null || cfg.what().equals(key);
        }

        @Override
        public long insert(int slot, AEKey what, long amount, Actionable mode) {
            if (slot < 0 || slot >= SLOT_COUNT || what == null || amount <= 0L || !isAllowedIn(slot, what)) {
                return 0L;
            }
            // Route through priority CPU return when inserting externally
            long remaining = amount;
            if (cpuPriorityReturn) {
                IGrid grid = mainNode.getGrid();
                if (grid != null && grid.getCraftingService() instanceof CraftingService cs) {
                    remaining -= cs.insertIntoCpus(what, remaining, mode);
                }
            }
            if (remaining <= 0L) {
                return amount;
            }
            GenericStack cur = storageSlots[slot];
            if (cur != null && !cur.what().equals(what)) {
                return amount - remaining;
            }
            long curAmt = cur == null ? 0L : cur.amount();
            long space = MAX_SLOT_AMOUNT - curAmt;
            long put = Math.min(remaining, Math.max(0L, space));
            if (put > 0L && mode == Actionable.MODULATE) {
                storageSlots[slot] = new GenericStack(what, curAmt + put);
                onChange();
            }
            return (amount - remaining) + put;
        }

        @Override
        public long extract(int slot, AEKey what, long amount, Actionable mode) {
            if (slot < 0 || slot >= SLOT_COUNT || what == null || amount <= 0L) {
                return 0L;
            }
            GenericStack cur = storageSlots[slot];
            if (cur == null || !cur.what().equals(what) || cur.amount() <= 0L) {
                return 0L;
            }
            long take = Math.min(amount, cur.amount());
            if (mode == Actionable.MODULATE) {
                long left = cur.amount() - take;
                storageSlots[slot] = left <= 0L ? null : new GenericStack(what, left);
                onChange();
            }
            return take;
        }

        @Override
        public void beginBatch() {
            batchDepth++;
        }

        @Override
        public void endBatch() {
            if (batchDepth > 0) {
                batchDepth--;
            }
            if (batchDepth == 0 && dirtyInBatch) {
                dirtyInBatch = false;
                markSlotsDirty();
            }
        }

        @Override
        public void endBatchSuppressed() {
            if (batchDepth > 0) {
                batchDepth--;
            }
            if (batchDepth == 0) {
                dirtyInBatch = false;
            }
        }

        @Override
        public void onChange() {
            if (batchDepth > 0) {
                dirtyInBatch = true;
            } else {
                markSlotsDirty();
            }
        }
    }

    // ==================== NeoForge ItemHandler Adapter ====================

    private final class InterfaceItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOT_COUNT;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            GenericStack gs = getStorageSlot(slot);
            if (gs != null && gs.what() instanceof AEItemKey itemKey && gs.amount() > 0L) {
                int count = (int) Math.min(Integer.MAX_VALUE, gs.amount());
                return itemKey.toStack(count);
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
            long inserted = insertExternal(key, stack.getCount(), simulate ? Actionable.SIMULATE : Actionable.MODULATE);
            int rem = stack.getCount() - (int) Math.min(stack.getCount(), inserted);
            return rem <= 0 ? ItemStack.EMPTY : stack.copyWithCount(rem);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || slot < 0 || slot >= SLOT_COUNT) {
                return ItemStack.EMPTY;
            }
            GenericStack cur = storageSlots[slot];
            if (cur == null || !(cur.what() instanceof AEItemKey itemKey) || cur.amount() <= 0L) {
                return ItemStack.EMPTY;
            }
            long take = Math.min(amount, cur.amount());
            if (!simulate) {
                long left = cur.amount() - take;
                storageSlots[slot] = left <= 0L ? null : new GenericStack(itemKey, left);
                markSlotsDirty();
            }
            return itemKey.toStack((int) Math.min(Integer.MAX_VALUE, take));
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

    // ==================== NeoForge FluidHandler Adapter ====================

    private final class InterfaceFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return SLOT_COUNT;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            GenericStack gs = getStorageSlot(tank);
            if (gs != null && gs.what() instanceof AEFluidKey fluidKey && gs.amount() > 0L) {
                return fluidKey.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount()));
            }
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
            long inserted = insertExternal(key, resource.getAmount(),
                    action.simulate() ? Actionable.SIMULATE : Actionable.MODULATE);
            return (int) Math.min(Integer.MAX_VALUE, inserted);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            AEFluidKey key = AEFluidKey.of(resource);
            if (key == null) {
                return FluidStack.EMPTY;
            }
            long extracted = meStorageAdapter.extract(key, resource.getAmount(),
                    action.simulate() ? Actionable.SIMULATE : Actionable.MODULATE, actionSource);
            return extracted <= 0L ? FluidStack.EMPTY : key.toStack((int) Math.min(Integer.MAX_VALUE, extracted));
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            for (int i = 0; i < SLOT_COUNT; i++) {
                GenericStack cur = storageSlots[i];
                if (cur != null && cur.what() instanceof AEFluidKey fluidKey && cur.amount() > 0L) {
                    long take = Math.min(maxDrain, cur.amount());
                    if (action.execute()) {
                        long left = cur.amount() - take;
                        storageSlots[i] = left <= 0L ? null : new GenericStack(fluidKey, left);
                        markSlotsDirty();
                    }
                    return fluidKey.toStack((int) Math.min(Integer.MAX_VALUE, take));
                }
            }
            return FluidStack.EMPTY;
        }
    }
}
