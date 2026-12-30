package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandUnitBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.Objects;

/**
 * 54-slot (9×6) molecular pattern bank container menu for <b>Sakura Wonderland Pattern Unit</b>.
 * Enforces {@code IMolecularAssemblerSupportedPattern} compatibility and cross-Wonderland exact I/O
 * deduplication with short player feedback hints on manual insertion attempts.
 */
public class SakuraWonderlandPatternUnitMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int SLOT_START_X = 8;
    public static final int SLOT_START_Y = 18;
    public static final int UNIT_SLOTS = SakuraWonderlandUnitBlockEntity.PATTERN_SLOTS;
    public static final int UNIT_ROWS = 6;
    public static final int PLAYER_INV_Y = SLOT_START_Y + UNIT_ROWS * 18 + 14;
    public static final int GUI_HEIGHT = PLAYER_INV_Y + 82;
    public static final int BUTTON_CLEAR_ILLEGAL = 1;

    private final SakuraWonderlandUnitBlockEntity blockEntity;
    private final net.minecraft.world.inventory.ContainerData illegalMaskData;

    public SakuraWonderlandPatternUnitMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SakuraWonderlandPatternUnitMenu(
            int containerId,
            Inventory playerInventory,
            SakuraWonderlandUnitBlockEntity blockEntity
    ) {
        super(ModMenus.SAKURA_WONDERLAND_PATTERN_UNIT.get(), containerId);
        this.blockEntity = blockEntity;
        this.illegalMaskData = new net.minecraft.world.inventory.ContainerData() {
            @Override
            public int get(int index) {
                int mask = 0;
                int start = index * 14;
                int end = Math.min(UNIT_SLOTS, start + 14);
                for (int i = start; i < end; i++) {
                    if (blockEntity.isSlotIllegal(i)) {
                        mask |= (1 << (i - start));
                    }
                }
                return mask;
            }

            @Override
            public void set(int index, int value) {
                int start = index * 14;
                int end = Math.min(UNIT_SLOTS, start + 14);
                for (int i = start; i < end; i++) {
                    blockEntity.setSlotIllegal(i, (value & (1 << (i - start))) != 0);
                }
            }

            @Override
            public int getCount() {
                return 4; // 4 * 14 = 56 bits >= 54 slots, safe for vanilla short ContainerData sync
            }
        };
        addDataSlots(this.illegalMaskData);

        IItemHandler handler = Objects.requireNonNull(blockEntity.getPatternItemHandler(), "Pattern unit has no item handler");

        // 54 pattern slots (9 × 6)
        for (int i = 0; i < UNIT_SLOTS; i++) {
            int col = i % 9;
            int row = i / 9;
            addSlot(new WonderlandPatternSlot(handler, i,
                    SLOT_START_X + col * 18, SLOT_START_Y + row * 18, blockEntity));
        }

        // Player inventory (27 + 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        SLOT_START_X + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col,
                    SLOT_START_X + col * 18, PLAYER_INV_Y + 58));
        }
    }

    private static SakuraWonderlandUnitBlockEntity resolveBlockEntity(
            Inventory playerInventory, FriendlyByteBuf extraData
    ) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SakuraWonderlandUnitBlockEntity unit) {
            return unit;
        }
        throw new IllegalStateException("Expected SakuraWonderlandUnitBlockEntity at " + pos);
    }

    public SakuraWonderlandUnitBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public boolean isPatternSlotIllegal(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= UNIT_SLOTS) {
            return false;
        }
        int word = slotIndex / 14;
        int bit = slotIndex % 14;
        return (illegalMaskData.get(word) & (1 << bit)) != 0;
    }

    public int getIllegalPatternCount() {
        int count = 0;
        for (int i = 0; i < UNIT_SLOTS; i++) {
            if (isPatternSlotIllegal(i)) {
                count++;
            }
        }
        return count;
    }

    public boolean hasAnyIllegalPattern() {
        for (int i = 0; i < UNIT_SLOTS; i++) {
            if (isPatternSlotIllegal(i)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_CLEAR_ILLEGAL) {
            if (!player.level().isClientSide) {
                int cleared = blockEntity.ejectIllegalPatterns(player);
                if (cleared > 0) {
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.cleared_illegal_unit", cleared)
                                    .withStyle(ChatFormatting.GREEN),
                            true
                    );
                }
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!player.level().isClientSide
                && slotId >= 0 && slotId < UNIT_SLOTS
                && clickType == ClickType.PICKUP
                && !getCarried().isEmpty()) {
            var status = blockEntity.checkPatternInsert(getCarried(), slotId);
            if (status == SakuraWonderlandUnitBlockEntity.InsertCheckStatus.DUPLICATE) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.duplicate_pattern")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
                return;
            } else if (status == SakuraWonderlandUnitBlockEntity.InsertCheckStatus.INVALID_PATTERN) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.invalid_pattern")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int playerEnd = this.slots.size();
        if (index < UNIT_SLOTS) {
            if (!moveItemStackTo(stack, UNIT_SLOTS, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            var status = blockEntity.checkPatternInsert(stack, -1);
            if (status != SakuraWonderlandUnitBlockEntity.InsertCheckStatus.ALLOWED) {
                if (!player.level().isClientSide) {
                    if (status == SakuraWonderlandUnitBlockEntity.InsertCheckStatus.DUPLICATE) {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.duplicate_pattern")
                                        .withStyle(ChatFormatting.YELLOW),
                                true
                        );
                    } else {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.invalid_pattern")
                                        .withStyle(ChatFormatting.RED),
                                true
                        );
                    }
                }
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, 0, UNIT_SLOTS, false)) {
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
                blockEntity.getBlockState().getBlock()
        );
    }

    public static final class WonderlandPatternSlot extends SlotItemHandler {
        private final SakuraWonderlandUnitBlockEntity unit;
        private final int patternIndex;

        WonderlandPatternSlot(
                IItemHandler itemHandler,
                int index,
                int xPosition,
                int yPosition,
                SakuraWonderlandUnitBlockEntity unit
        ) {
            super(itemHandler, index, xPosition, yPosition);
            this.unit = unit;
            this.patternIndex = index;
        }

        public int getPatternIndex() {
            return patternIndex;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return unit.canAcceptPatternInSlot(stack, patternIndex);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }
    }
}
