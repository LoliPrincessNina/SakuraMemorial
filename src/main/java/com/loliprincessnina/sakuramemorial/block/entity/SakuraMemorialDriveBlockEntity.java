package com.loliprincessnina.sakuramemorial.block.entity;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.StorageCell;
import appeng.api.util.AECableType;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 40-slot ME Drive equivalent for Sakura Memorial.
 * Mounts up to 40 AE2 Storage Cells onto the connected ME Network via {@link IStorageProvider}.
 */
public class SakuraMemorialDriveBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IStorageProvider, MenuProvider {

    public static final int CELL_COUNT = 40;
    private static final double BASE_IDLE_POWER = 2.0;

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
            };

    private final IManagedGridNode mainNode;
    private final StorageCell[] mountedCells = new StorageCell[CELL_COUNT];
    private boolean isCached = false;
    private boolean wasOnline = false;
    private boolean clientOnline = false;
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
        }
    };

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            boolean isClient = level != null && level.isClientSide;
            return switch (index) {
                case 0 -> (isClient ? clientOnline : mainNode.isOnline()) ? 1 : 0;
                case 1 -> priority;
                case 2 -> isClient ? clientCellCount : countInstalledCells();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> clientOnline = value != 0;
                case 1 -> priority = value;
                case 2 -> clientCellCount = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public SakuraMemorialDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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
            updateState();
            IStorageProvider.requestUpdate(mainNode);
            updateOnlineBlockState(mainNode.isOnline());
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
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    private void onGridStateChanged() {
        boolean online = mainNode.isOnline();
        if (this.wasOnline != online) {
            this.wasOnline = online;
            IStorageProvider.requestUpdate(mainNode);
            updateOnlineBlockState(online);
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
            mountedCells[slot] = null;
            ItemStack stack = cellInventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                StorageCell cell = StorageCells.getCellInventory(stack, this::onCellContentChanged);
                if (cell != null) {
                    mountedCells[slot] = cell;
                    power += cell.getIdleDrain();
                }
            }
        }
        mainNode.setIdlePowerUsage(power);
        isCached = true;
    }

    private void onCellContentChanged() {
        if (level != null && !level.isClientSide) {
            level.blockEntityChanged(worldPosition);
        }
    }

    @Override
    public void mountInventories(IStorageMounts storageMounts) {
        if (!mainNode.isOnline()) {
            return;
        }
        updateState();
        for (StorageCell cell : mountedCells) {
            if (cell != null) {
                storageMounts.mount(cell, priority);
            }
        }
    }

    public int getPriority() {
        return priority;
    }

    public boolean isOnline() {
        return mainNode.isOnline();
    }

    public int getInstalledCellCount() {
        int count = 0;
        for (int i = 0; i < CELL_COUNT; i++) {
            if (!cellInventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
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
        for (StorageCell cell : mountedCells) {
            if (cell != null) {
                cell.persist();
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
