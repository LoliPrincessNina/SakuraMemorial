package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.implementations.blockentities.IChestOrDrive;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.StorageCell;
import appeng.api.util.AECableType;
import appeng.me.storage.DriveWatcher;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.sakurarina.sakuramemorial.client.render.drive.SakuraDriveModelData;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * 40-slot ME Drive equivalent for Sakura Memorial (4 horizontal faces × 10 slots each).
 * Mounts up to 40 AE2 Storage Cells onto the connected ME Network via {@link IStorageProvider},
 * monitors cell fill states via {@link DriveWatcher}, and syncs cell models + LED states to clients
 * in real time for 4-sided dynamic rendering.
 */
public class SakuraMemorialDriveBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IStorageProvider, IChestOrDrive, MenuProvider {

    public static final int CELL_COUNT = 40;
    private static final double BASE_IDLE_POWER = 2.0;
    private static final String TAG_VISUAL = "DriveVisual";
    private static final String TAG_ONLINE = "Online";
    private static final String TAG_STATES = "States";
    private static final String TAG_ITEMS = "Items";

    private static final IGridNodeListener<SakuraMemorialDriveBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(SakuraMemorialDriveBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(SakuraMemorialDriveBlockEntity host, IGridNode node, State state) {
                    host.onGridStateChanged();
                }

                @Override
                public void onGridChanged(SakuraMemorialDriveBlockEntity host, IGridNode node) {
                    host.onGridStateChanged();
                }

                @Override
                public void onInWorldConnectionChanged(SakuraMemorialDriveBlockEntity host, IGridNode node) {
                    host.onGridStateChanged();
                }
            };

    private final IManagedGridNode mainNode;
    private final DriveWatcher[] driveWatchers = new DriveWatcher[CELL_COUNT];
    private boolean isCached = false;
    private boolean wasOnline = false;

    // Server-side last-synced snapshot (to avoid redundant update packets)
    private boolean syncedOnline = false;
    private final Item[] syncedCellItems = new Item[CELL_COUNT];
    private final CellState[] syncedCellStates = new CellState[CELL_COUNT];

    // Client-side synced visual state for dynamic 4-sided model & 40-LED BER
    private boolean clientOnline = false;
    private boolean clientVisualInitialized = false;
    private final Item[] clientCellItems = new Item[CELL_COUNT];
    private final CellState[] clientCellStates = new CellState[CELL_COUNT];

    private int clientCellCount = 0;
    private int priority = 0;

    private final ItemStackHandler cellInventory = new ItemStackHandler(CELL_COUNT) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !stack.isEmpty() && StorageCells.isCellHandled(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            isCached = false;
            updateState();
            IStorageProvider.requestUpdate(mainNode);
            setChanged();
            syncVisualState(true);
        }
    };

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            boolean isClient = level != null && level.isClientSide;
            return switch (index) {
                case 0 -> (isClient ? clientOnline : isNetworkOnline()) ? 1 : 0;
                case 1 -> priority & 0xFFFF;
                case 2 -> isClient ? clientCellCount : countInstalledCells();
                case 3 -> (priority >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> clientOnline = value != 0;
                case 1 -> priority = (priority & 0xFFFF0000) | (value & 0xFFFF);
                case 2 -> clientCellCount = value;
                case 3 -> priority = ((value & 0xFFFF) << 16) | (priority & 0xFFFF);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public SakuraMemorialDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        Arrays.fill(syncedCellStates, CellState.ABSENT);
        Arrays.fill(clientCellStates, CellState.ABSENT);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(ModBlocks.SAKURA_MEMORIAL_DRIVE.get())
                .setInWorldNode(true)
                .setTagName("proxy")
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(BASE_IDLE_POWER)
                .addService(IStorageProvider.class, this);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, SakuraMemorialDriveBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            isCached = false;
            updateState();
            IStorageProvider.requestUpdate(mainNode);
            boolean online = isNetworkOnline();
            this.wasOnline = online;
            updateOnlineBlockState(online);
            syncVisualState(true);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        persistCells();
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    public void onCellSlotMutated() {
        isCached = false;
        updateState();
        IStorageProvider.requestUpdate(mainNode);
        setChanged();
        syncVisualState(true);
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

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
        return AECableType.SMART;
    }

    private boolean isNetworkOnline() {
        IGridNode node = mainNode.getNode();
        return node != null && !node.getConnections().isEmpty() && mainNode.isOnline();
    }

    private void onGridStateChanged() {
        boolean online = isNetworkOnline();
        updateOnlineBlockState(online);
        if (this.wasOnline != online) {
            this.wasOnline = online;
            IStorageProvider.requestUpdate(mainNode);
            syncVisualState(true);
        }
    }

    private void updateOnlineBlockState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(SakuraMemorialDriveBlock.ONLINE) && state.getValue(SakuraMemorialDriveBlock.ONLINE) != online) {
            level.setBlock(worldPosition, state.setValue(SakuraMemorialDriveBlock.ONLINE, online), Block.UPDATE_CLIENTS);
        }
    }

    private void updateState() {
        if (isCached) {
            return;
        }
        double power = BASE_IDLE_POWER;
        for (int slot = 0; slot < CELL_COUNT; slot++) {
            driveWatchers[slot] = null;
            ItemStack stack = cellInventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                StorageCell cell = StorageCells.getCellInventory(stack, this::onCellContentChanged);
                if (cell != null) {
                    final int trackedSlot = slot;
                    driveWatchers[slot] = new DriveWatcher(cell, () -> onCellStatusChanged(trackedSlot));
                    power += cell.getIdleDrain();
                }
            }
        }
        mainNode.setIdlePowerUsage(power);
        isCached = true;
    }

    private void onCellStatusChanged(int slot) {
        syncVisualState(false);
    }

    private void onCellContentChanged() {
        if (level != null && !level.isClientSide) {
            level.blockEntityChanged(worldPosition);
            syncVisualState(false);
        }
    }

    private void syncVisualState(boolean force) {
        if (level == null || level.isClientSide) {
            return;
        }
        updateState();

        boolean changed = force;
        boolean online = isNetworkOnline();
        if (this.syncedOnline != online) {
            this.syncedOnline = online;
            changed = true;
        }

        for (int slot = 0; slot < CELL_COUNT; slot++) {
            Item item = resolveServerCellItem(slot);
            if (this.syncedCellItems[slot] != item) {
                this.syncedCellItems[slot] = item;
                changed = true;
            }
            CellState status = resolveServerCellStatus(slot);
            if (this.syncedCellStates[slot] != status) {
                this.syncedCellStates[slot] = status;
                changed = true;
            }
        }

        if (changed) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    private Item resolveServerCellItem(int slot) {
        ItemStack stack = cellInventory.getStackInSlot(slot);
        return stack.isEmpty() ? null : stack.getItem();
    }

    private CellState resolveServerCellStatus(int slot) {
        DriveWatcher watcher = driveWatchers[slot];
        return watcher != null ? watcher.getStatus() : CellState.ABSENT;
    }

    @Override
    public void mountInventories(IStorageMounts storageMounts) {
        if (!isNetworkOnline()) {
            return;
        }
        updateState();
        for (DriveWatcher watcher : driveWatchers) {
            if (watcher != null) {
                storageMounts.mount(watcher, priority);
            }
        }
    }

    // ==================== IChestOrDrive ====================

    @Override
    public int getCellCount() {
        return CELL_COUNT;
    }

    @Override
    public CellState getCellStatus(int slot) {
        if (slot < 0 || slot >= CELL_COUNT) {
            return CellState.ABSENT;
        }
        if (level == null || level.isClientSide) {
            return clientCellStates[slot];
        }
        updateState();
        return resolveServerCellStatus(slot);
    }

    @Override
    public boolean isPowered() {
        if (level == null || level.isClientSide) {
            return clientOnline;
        }
        return isNetworkOnline();
    }

    @Override
    public boolean isCellBlinking(int slot) {
        return false;
    }

    @Nullable
    @Override
    public Item getCellItem(int slot) {
        if (slot < 0 || slot >= CELL_COUNT) {
            return null;
        }
        if (level == null || level.isClientSide) {
            return clientCellItems[slot];
        }
        return resolveServerCellItem(slot);
    }

    @Nullable
    @Override
    public MEStorage getCellInventory(int slot) {
        if (slot < 0 || slot >= CELL_COUNT) {
            return null;
        }
        updateState();
        return driveWatchers[slot];
    }

    @Nullable
    @Override
    public StorageCell getOriginalCellInventory(int slot) {
        if (slot < 0 || slot >= CELL_COUNT) {
            return null;
        }
        updateState();
        DriveWatcher watcher = driveWatchers[slot];
        return watcher != null ? watcher.getCell() : null;
    }

    // ==================== Client Model & Visual Sync ====================

    @Override
    public ModelData getModelData() {
        Item[] snapshot = new Item[CELL_COUNT];
        if (level == null || level.isClientSide) {
            System.arraycopy(clientCellItems, 0, snapshot, 0, CELL_COUNT);
        } else {
            for (int i = 0; i < CELL_COUNT; i++) {
                snapshot[i] = resolveServerCellItem(i);
            }
        }
        return SakuraDriveModelData.create(snapshot);
    }

    private CompoundTag writeVisualTag() {
        updateState();
        CompoundTag visual = new CompoundTag();
        visual.putBoolean(TAG_ONLINE, isNetworkOnline());

        byte[] stateOrdinals = new byte[CELL_COUNT];
        CompoundTag itemsTag = new CompoundTag();
        for (int i = 0; i < CELL_COUNT; i++) {
            stateOrdinals[i] = (byte) resolveServerCellStatus(i).ordinal();
            Item item = resolveServerCellItem(i);
            if (item != null && item != Items.AIR) {
                itemsTag.putString("c" + i, BuiltInRegistries.ITEM.getKey(item).toString());
            }
        }
        visual.putByteArray(TAG_STATES, stateOrdinals);
        visual.put(TAG_ITEMS, itemsTag);
        return visual;
    }

    private void readVisualTag(CompoundTag visual) {
        boolean modelChanged = !clientVisualInitialized;
        clientVisualInitialized = true;

        boolean newOnline = visual.getBoolean(TAG_ONLINE);
        if (this.clientOnline != newOnline) {
            this.clientOnline = newOnline;
            modelChanged = true;
        }

        CellState[] allStates = CellState.values();
        byte[] stateOrdinals = visual.getByteArray(TAG_STATES);
        for (int i = 0; i < CELL_COUNT; i++) {
            int ord = i < stateOrdinals.length ? (stateOrdinals[i] & 0xFF) : 0;
            this.clientCellStates[i] = ord < allStates.length ? allStates[ord] : CellState.ABSENT;
        }

        CompoundTag itemsTag = visual.getCompound(TAG_ITEMS);
        int installed = 0;
        for (int i = 0; i < CELL_COUNT; i++) {
            Item resolved = null;
            String key = "c" + i;
            if (itemsTag.contains(key, Tag.TAG_STRING)) {
                ResourceLocation itemId = ResourceLocation.tryParse(itemsTag.getString(key));
                if (itemId != null) {
                    Item candidate = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
                    if (candidate != null && candidate != Items.AIR) {
                        resolved = candidate;
                        installed++;
                    }
                }
            }
            if (this.clientCellItems[i] != resolved) {
                this.clientCellItems[i] = resolved;
                modelChanged = true;
            }
        }
        this.clientCellCount = installed;

        if (modelChanged && level != null && level.isClientSide) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put(TAG_VISUAL, writeVisualTag());
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains(TAG_VISUAL, Tag.TAG_COMPOUND)) {
            readVisualTag(tag.getCompound(TAG_VISUAL));
        }
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        CompoundTag tag = pkt.getTag();
        if (tag != null && tag.contains(TAG_VISUAL, Tag.TAG_COMPOUND)) {
            readVisualTag(tag.getCompound(TAG_VISUAL));
        }
    }

    // ==================== General Accessors & Persistence ====================

    public int getPriority() {
        return priority;
    }

    public boolean isOnline() {
        return isPowered();
    }

    public int getInstalledCellCount() {
        if (level != null && level.isClientSide) {
            return clientCellCount;
        }
        return countInstalledCells();
    }

    public void setPriority(int newPriority) {
        this.priority = newPriority;
        setChanged();
        isCached = false;
        updateState();
        IStorageProvider.requestUpdate(mainNode);
    }

    public ItemStackHandler getCellInventory() {
        return cellInventory;
    }

    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        return cellInventory;
    }

    private int countInstalledCells() {
        int count = 0;
        for (int i = 0; i < CELL_COUNT; i++) {
            if (!cellInventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        persistCells();
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int i = 0; i < CELL_COUNT; i++) {
            ItemStack stack = cellInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack.copy());
            }
        }
        SimpleContainer container = new SimpleContainer(drops.size());
        for (int i = 0; i < drops.size(); i++) {
            container.setItem(i, drops.get(i));
        }
        Containers.dropContents(level, worldPosition, container);
    }

    private void persistCells() {
        for (DriveWatcher watcher : driveWatchers) {
            if (watcher != null) {
                watcher.getCell().persist();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        persistCells();
        mainNode.saveToNBT(tag);
        tag.put("Cells", cellInventory.serializeNBT(registries));
        tag.putInt("Priority", priority);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_VISUAL, Tag.TAG_COMPOUND)) {
            readVisualTag(tag.getCompound(TAG_VISUAL));
            return;
        }
        mainNode.loadFromNBT(tag);
        if (tag.contains("Cells")) {
            cellInventory.deserializeNBT(registries, tag.getCompound("Cells"));
        }
        this.priority = tag.getInt("Priority");
        this.isCached = false;
    }

    @Override
    public Component getDisplayName() {
        return ModBlocks.SAKURA_MEMORIAL_DRIVE.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SakuraMemorialDriveMenu(containerId, playerInventory, this);
    }
}
