package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.Objects;

/**
 * Shared container menu for Permafrost Pantheon inventory-bearing units:
 * <ul>
 *   <li>Pattern Unit: 54 slots (9×6) accepting AE2 processing patterns</li>
 *   <li>Module Unit: 54 slots (9×6) accepting machine modules, molds, presses, and villager workstations</li>
 *   <li>Item Input / Item Output Units: 27 slots (9×3)</li>
 * </ul>
 */
public class PermafrostPantheonUnitMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int SLOT_START_X = 8;
    public static final int SLOT_START_Y = 18;

    private final PermafrostPantheonUnitBlockEntity blockEntity;
    private final PermafrostPantheonUnitKind unitKind;
    private final int unitSlots;
    private final int unitRows;
    private final int playerInvY;
    private final int guiHeight;
    /** 8 packed 16-bit shorts × 7 slots/short × 2 bits/slot = 56 slots (>= 54 pattern slots). */
    private final ContainerData patternStatusData = new SimpleContainerData(8);

    public PermafrostPantheonUnitMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public PermafrostPantheonUnitMenu(
            int containerId,
            Inventory playerInventory,
            PermafrostPantheonUnitBlockEntity blockEntity
    ) {
        super(ModMenus.PERMAFROST_PANTHEON_UNIT.get(), containerId);
        this.blockEntity = blockEntity;
        this.unitKind = blockEntity.getUnitKind();

        IItemHandler handler = Objects.requireNonNull(blockEntity.getItemHandler(), "Unit has no item handler");
        this.unitSlots = handler.getSlots();
        this.unitRows = Math.max(1, (unitSlots + 8) / 9);
        this.playerInvY = SLOT_START_Y + unitRows * 18 + 14;
        this.guiHeight = playerInvY + 82;

        // 1. Unit inventory slots (9 columns × 3 or 6 rows)
        for (int i = 0; i < unitSlots; i++) {
            int col = i % 9;
            int row = i / 9;
            int sx = SLOT_START_X + col * 18;
            int sy = SLOT_START_Y + row * 18;
            addSlot(new PantheonUnitSlot(handler, i, sx, sy, unitKind, blockEntity));
        }

        // 2. Player inventory (27 + 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        SLOT_START_X + col * 18, playerInvY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col,
                    SLOT_START_X + col * 18, playerInvY + 58));
        }

        addDataSlots(this.patternStatusData);
        syncPatternStatusesToData();
    }

    private void syncPatternStatusesToData() {
        if (unitKind != PermafrostPantheonUnitKind.PATTERN
                || blockEntity.getLevel() == null
                || blockEntity.getLevel().isClientSide) {
            return;
        }
        PermafrostPantheonControllerBlockEntity ctrl = blockEntity.getLinkedController();
        if (ctrl != null) {
            ctrl.ensurePatternStatusesUpToDate();
        }
        for (int word = 0; word < 8; word++) {
            int packed = 0;
            for (int bitIdx = 0; bitIdx < 7; bitIdx++) {
                int slot = word * 7 + bitIdx;
                if (slot >= PermafrostPantheonUnitBlockEntity.PATTERN_SLOTS) {
                    break;
                }
                int st = blockEntity.getPatternSlotStatus(slot) & 0x3;
                packed |= (st << (bitIdx * 2));
            }
            patternStatusData.set(word, packed);
        }
    }

    @Override
    public void broadcastChanges() {
        syncPatternStatusesToData();
        super.broadcastChanges();
    }

    public PermafrostPantheonRecipeResolver.PatternStatus getPatternSlotStatus(int slot) {
        if (unitKind != PermafrostPantheonUnitKind.PATTERN
                || slot < 0 || slot >= PermafrostPantheonUnitBlockEntity.PATTERN_SLOTS) {
            return PermafrostPantheonRecipeResolver.PatternStatus.VALID;
        }
        int word = slot / 7;
        int shift = (slot % 7) * 2;
        int id = (patternStatusData.get(word) >>> shift) & 0x3;
        return PermafrostPantheonRecipeResolver.PatternStatus.byId(id);
    }

    private static PermafrostPantheonUnitBlockEntity resolveBlockEntity(
            Inventory playerInventory, FriendlyByteBuf extraData
    ) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof PermafrostPantheonUnitBlockEntity unit) {
            return unit;
        }
        throw new IllegalStateException("Expected PermafrostPantheonUnitBlockEntity at " + pos);
    }

    public PermafrostPantheonUnitBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public PermafrostPantheonUnitKind getUnitKind() {
        return unitKind;
    }

    public int getUnitSlots() {
        return unitSlots;
    }

    public int getUnitRows() {
        return unitRows;
    }

    public int getPlayerInvY() {
        return playerInvY;
    }

    public int getGuiHeight() {
        return guiHeight;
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
        if (index < unitSlots) {
            if (!moveItemStackTo(stack, unitSlots, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (unitKind == PermafrostPantheonUnitKind.ITEM_OUTPUT) {
                return ItemStack.EMPTY;
            }
            if (unitKind == PermafrostPantheonUnitKind.PATTERN
                    && !PermafrostPantheonUnitBlockEntity.isValidProcessingPattern(stack, blockEntity.getLevel())) {
                return ItemStack.EMPTY;
            }
            if (unitKind == PermafrostPantheonUnitKind.MODULE
                    && !PermafrostPantheonUnitBlockEntity.isValidModuleItem(stack)) {
                return ItemStack.EMPTY;
            }
            if (unitKind == PermafrostPantheonUnitKind.CATALYST
                    && !PermafrostPantheonUnitBlockEntity.isValidCatalystItem(stack)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, 0, unitSlots, false)) {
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

    public static final class PantheonUnitSlot extends SlotItemHandler {
        private final PermafrostPantheonUnitKind kind;
        private final PermafrostPantheonUnitBlockEntity unit;

        PantheonUnitSlot(
                IItemHandler itemHandler,
                int index,
                int xPosition,
                int yPosition,
                PermafrostPantheonUnitKind kind,
                PermafrostPantheonUnitBlockEntity unit
        ) {
            super(itemHandler, index, xPosition, yPosition);
            this.kind = kind;
            this.unit = unit;
        }

        public boolean isPatternSlot() {
            return kind == PermafrostPantheonUnitKind.PATTERN;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return switch (kind) {
                case PATTERN -> PermafrostPantheonUnitBlockEntity.isValidProcessingPattern(stack, unit.getLevel());
                case MODULE -> PermafrostPantheonUnitBlockEntity.isValidModuleItem(stack);
                case CATALYST -> PermafrostPantheonUnitBlockEntity.isValidCatalystItem(stack);
                case ITEM_OUTPUT -> false;
                default -> true;
            };
        }

        @Override
        public int getMaxStackSize() {
            if (kind == PermafrostPantheonUnitKind.PATTERN
                    || kind == PermafrostPantheonUnitKind.MODULE
                    || kind == PermafrostPantheonUnitKind.CATALYST) {
                return 1;
            }
            return super.getMaxStackSize();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (kind == PermafrostPantheonUnitKind.PATTERN
                    || kind == PermafrostPantheonUnitKind.MODULE
                    || kind == PermafrostPantheonUnitKind.CATALYST) {
                return 1;
            }
            return super.getMaxStackSize(stack);
        }
    }
}
