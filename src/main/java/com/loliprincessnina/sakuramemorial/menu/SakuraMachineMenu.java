package com.loliprincessnina.sakuramemorial.menu;

import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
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
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Unified container menu for all 8 Sakura Memorial AE2 machines.
 * Slot ordering:
 * 0. Function slot (1, top-left above energy bar)
 * 1. Item input slots
 * 2. Catalyst slot (0 or 1)
 * 3. Item output slots
 * 4. Upgrade slots (1 AE Output Card + 4 general upgrades, vertical 1+4 column on right)
 * 5. Player main inventory (27) + hotbar (9)
 */
public class SakuraMachineMenu extends AbstractContainerMenu {

    private final SakuraMachineBlockEntity blockEntity;
    private final SakuraMachineType machineType;
    private final ContainerData data;

    private final int functionSlotIndex;
    private final int inputStartIndex;
    private final int inputEndIndex;
    private final int catalystEndIndex;
    private final int outputEndIndex;
    private final int upgradeStartIndex;
    private final int upgradeEndIndex;
    private final int playerInvStartIndex;
    private final int playerInvEndIndex;

    public SakuraMachineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SakuraMachineMenu(int containerId, Inventory playerInventory, SakuraMachineBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.data);
    }

    public SakuraMachineMenu(
            int containerId,
            Inventory playerInventory,
            SakuraMachineBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ModMenus.getType(blockEntity.getMachineType()), containerId);
        this.blockEntity = blockEntity;
        this.machineType = blockEntity.getMachineType();
        this.data = data;

        // 0. Function Slot (top-left above energy bar)
        this.functionSlotIndex = this.slots.size();
        addSlot(new FunctionSlot(
                blockEntity,
                blockEntity.getFunctionSlot(),
                0,
                machineType.getFunctionSlotX() + 1,
                machineType.getFunctionSlotY() + 1,
                machineType
        ));

        // 1. Item Inputs (supports large stack sizes via Capacity Cards)
        this.inputStartIndex = this.slots.size();
        int inCols = Math.max(1, machineType.getItemInputCols());
        for (int i = 0; i < machineType.getItemInputCount(); i++) {
            int col = i % inCols;
            int row = i / inCols;
            addSlot(new LargeStackSlot(
                    blockEntity,
                    blockEntity.getInputItems(),
                    i,
                    machineType.getInputX() + col * 18 + 1,
                    machineType.getInputY() + row * 18 + 1
            ));
        }
        this.inputEndIndex = this.slots.size();

        // 2. Catalyst Slot (unconsumed, e.g. Germinator budding/sapling)
        if (machineType.hasCatalystSlot()) {
            addSlot(new LargeStackSlot(
                    blockEntity,
                    blockEntity.getCatalystItems(),
                    0,
                    machineType.getCatalystX() + 1,
                    machineType.getCatalystY() + 1
            ));
        }
        this.catalystEndIndex = this.slots.size();

        // 3. Item Outputs (extract-only for player placement)
        int outCols = Math.max(1, machineType.getItemOutputCols());
        for (int i = 0; i < machineType.getItemOutputCount(); i++) {
            int col = i % outCols;
            int row = i / outCols;
            addSlot(new OutputSlot(
                    blockEntity,
                    blockEntity.getOutputItems(),
                    i,
                    machineType.getOutputX() + col * 18 + 1,
                    machineType.getOutputY() + row * 18 + 1
            ));
        }
        this.outputEndIndex = this.slots.size();

        // 4. Upgrade Slots (1 + 4 vertical column on right side)
        this.upgradeStartIndex = this.slots.size();
        IItemHandler upgradeHandler = blockEntity.getUpgradeItems();
        int upgX = machineType.getUpgradeSlotX();
        for (int i = 0; i < SakuraMachineType.UPGRADE_SLOTS; i++) {
            addSlot(new MachineUpgradeSlot(
                    blockEntity,
                    upgradeHandler,
                    i,
                    upgX + 1,
                    machineType.getUpgradeSlotY(i) + 1,
                    machineType
            ));
        }
        this.upgradeEndIndex = this.slots.size();

        // 5. Player Inventory
        this.playerInvStartIndex = this.slots.size();
        int invX = machineType.getPlayerInvX();
        int invY = machineType.getPlayerInvY();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, invX + col * 18 + 1, invY + row * 18 + 1));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, invX + col * 18 + 1, invY + 58 + 1));
        }
        this.playerInvEndIndex = this.slots.size();

        addDataSlots(data);
    }

    private static SakuraMachineBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SakuraMachineBlockEntity be) {
            return be;
        }
        throw new IllegalStateException("Expected SakuraMachineBlockEntity at " + pos);
    }

    public SakuraMachineBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public SakuraMachineType getMachineType() {
        return machineType;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public long getStoredEnergy() {
        return unpackLong(2);
    }

    public long getMaxEnergy() {
        return Math.max(1L, unpackLong(6));
    }

    public boolean isGridPowered() {
        return data.get(10) != 0;
    }

    @Nullable
    public SakuraMachineMode getActiveMode() {
        return blockEntity.getActiveMode();
    }

    public boolean hasAeOutputCard() {
        return MachineUpgradeStats.isAeOutputCard(blockEntity.getUpgradeItems().getStackInSlot(MachineUpgradeStats.AE_OUTPUT_SLOT));
    }

    public int getFunctionSlotIndex() {
        return functionSlotIndex;
    }

    public int getUpgradeStartIndex() {
        return upgradeStartIndex;
    }

    public int getUpgradeEndIndex() {
        return upgradeEndIndex;
    }

    public int getInputStartIndex() {
        return inputStartIndex;
    }

    public int getInputEndIndex() {
        return inputEndIndex;
    }

    public long getGeneratorAePerTick() {
        long lo = data.get(11) & 0xFFFFL;
        long hi = data.get(12) & 0xFFFFL;
        return lo | (hi << 16);
    }

    public int getGeneratorActiveParallel() {
        return data.get(13);
    }

    private long unpackLong(int startIndex) {
        long b0 = data.get(startIndex) & 0xFFFFL;
        long b1 = data.get(startIndex + 1) & 0xFFFFL;
        long b2 = data.get(startIndex + 2) & 0xFFFFL;
        long b3 = data.get(startIndex + 3) & 0xFFFFL;
        return b0 | (b1 << 16) | (b2 << 32) | (b3 << 48);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack slotStack = slot.getItem();
        ItemStack copy = slotStack.copy();

        if (index < playerInvStartIndex) {
            if (!moveItemStackTo(slotStack, playerInvStartIndex, playerInvEndIndex, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (machineType.isFunctionItemAllowed(slotStack)) {
                if (!moveItemStackTo(slotStack, functionSlotIndex, functionSlotIndex + 1, false)) {
                    if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (MachineUpgradeStats.isAeOutputCard(slotStack)) {
                if (!moveItemStackTo(slotStack, upgradeStartIndex, upgradeStartIndex + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (MachineUpgradeStats.isGeneralUpgradeCard(slotStack)) {
                if (!moveItemStackTo(slotStack, upgradeStartIndex + 1, upgradeEndIndex, false)) {
                    if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!tryMoveIntoInputsOrCatalyst(slotStack)) {
                return ItemStack.EMPTY;
            }
        }

        if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return copy;
    }

    private boolean tryMoveIntoInputsOrCatalyst(ItemStack stack) {
        if (inputEndIndex > inputStartIndex && moveItemStackTo(stack, inputStartIndex, inputEndIndex, false)) {
            return true;
        }
        if (catalystEndIndex > inputEndIndex) {
            return moveItemStackTo(stack, inputEndIndex, catalystEndIndex, false);
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(Objects.requireNonNull(blockEntity.getLevel()), blockEntity.getBlockPos()),
                player,
                machineType.getBlock()
        );
    }

    private static class FunctionSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;
        private final SakuraMachineType machineType;

        FunctionSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition, SakuraMachineType machineType) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
            this.machineType = machineType;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return machineType.isFunctionItemAllowed(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(true, false);
        }
    }

    private static class LargeStackSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;

        LargeStackSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
        }

        @Override
        public int getMaxStackSize() {
            return getItemHandler().getSlotLimit(getSlotIndex());
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (stack.getMaxStackSize() == 1) {
                return 1;
            }
            return getMaxStackSize();
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(false, false);
        }
    }

    private static class OutputSlot extends LargeStackSlot {
        OutputSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(blockEntity, itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    private static class MachineUpgradeSlot extends SlotItemHandler {
        private final SakuraMachineBlockEntity blockEntity;
        private final SakuraMachineType machineType;
        private final int slotIndex;

        MachineUpgradeSlot(SakuraMachineBlockEntity blockEntity, IItemHandler itemHandler, int index, int xPosition, int yPosition, SakuraMachineType machineType) {
            super(itemHandler, index, xPosition, yPosition);
            this.blockEntity = blockEntity;
            this.machineType = machineType;
            this.slotIndex = index;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return machineType.isUpgradeAllowedForSlot(slotIndex, stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            blockEntity.onMenuSlotChanged(false, true);
        }
    }

    public boolean isInputOrOutputSlot(Slot slot) {
        int idx = slot.index;
        return (idx >= inputStartIndex && idx < inputEndIndex)
                || (idx >= catalystEndIndex && idx < outputEndIndex);
    }
}
