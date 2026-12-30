package com.sakurarina.sakuramemorial.menu;

import appeng.api.storage.StorageCells;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.Objects;

/**
 * Container menu for the 40-slot Sakura Memorial Drive (10x4 storage cell grid).
 */
public class SakuraMemorialDriveMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 220;
    public static final int GROUPS = 4;
    public static final int GROUP_COLS = 2;
    public static final int GROUP_ROWS = 5;
    public static final int GROUP_SIZE = GROUP_COLS * GROUP_ROWS; // 10 cells per group
    public static final int GROUP_GAP = 4;
    public static final int CELL_GRID_X = 10;
    public static final int CELL_GRID_Y = 20;
    public static final int PLAYER_INV_X = 7;
    public static final int PLAYER_INV_Y = 138;

    private final SakuraMemorialDriveBlockEntity blockEntity;
    private final ContainerData data;

    public SakuraMemorialDriveMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SakuraMemorialDriveMenu(int containerId, Inventory playerInventory, SakuraMemorialDriveBlockEntity blockEntity) {
        super(ModMenus.SAKURA_MEMORIAL_DRIVE.get(), containerId);
        this.blockEntity = blockEntity;
        this.data = blockEntity.data;

        IItemHandler cellHandler = blockEntity.getCellInventory();
        for (int i = 0; i < SakuraMemorialDriveBlockEntity.CELL_COUNT; i++) {
            int group = i / GROUP_SIZE;
            int local = i % GROUP_SIZE;
            int col = local % GROUP_COLS;
            int row = local / GROUP_COLS;
            int slotX = CELL_GRID_X + group * (GROUP_COLS * 18 + GROUP_GAP) + col * 18 + 1;
            int slotY = CELL_GRID_Y + row * 18 + 1;
            addSlot(new StorageCellSlot(blockEntity, cellHandler, i, slotX, slotY));
        }

        // Player inventory (27 + 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + row * 18 + 1));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + 58 + 1));
        }

        addDataSlots(data);
    }

    private static SakuraMemorialDriveBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SakuraMemorialDriveBlockEntity drive) {
            return drive;
        }
        throw new IllegalStateException("Expected SakuraMemorialDriveBlockEntity at " + pos);
    }

    public SakuraMemorialDriveBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public boolean isOnline() {
        return data.get(0) != 0;
    }

    public int getPriority() {
        return ((data.get(3) & 0xFFFF) << 16) | (data.get(1) & 0xFFFF);
    }

    public int getInstalledCellCount() {
        return data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int cellEnd = SakuraMemorialDriveBlockEntity.CELL_COUNT;
        int playerEnd = this.slots.size();

        if (index < cellEnd) {
            if (!moveItemStackTo(stack, cellEnd, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!StorageCells.isCellHandled(stack) || !moveItemStackTo(stack, 0, cellEnd, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(Objects.requireNonNull(blockEntity.getLevel()), blockEntity.getBlockPos()),
                player,
                ModBlocks.SAKURA_MEMORIAL_DRIVE.get()
        );
    }

    private static class StorageCellSlot extends SlotItemHandler {
        private final SakuraMemorialDriveBlockEntity blockEntity;

        StorageCellSlot(SakuraMemorialDriveBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !stack.isEmpty() && StorageCells.isCellHandled(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onCellSlotMutated();
        }
    }
}
