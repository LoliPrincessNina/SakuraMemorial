package com.sakurarina.sakuramemorial.menu;

import appeng.api.config.Actionable;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.helpers.patternprovider.PatternProviderReturnInventory;
import appeng.util.ConfigMenuInventory;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 54-slot (9x6) menu + vanilla-AE2-compatible 9-slot Return Inventory for the Sakura Memorial Pattern Provider.
 * Slot layout:
 * <ul>
 *   <li>{@code 0..53}: 54 Encoded Pattern slots</li>
 *   <li>{@code 54..62}: 9 Return Inventory slots (GenericStack items/fluids/chemicals)</li>
 *   <li>{@code 63..89}: Player Inventory (27)</li>
 *   <li>{@code 90..98}: Player Hotbar (9)</li>
 * </ul>
 */
public class SakuraMemorialPatternProviderMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 254;
    public static final int GRID_COLS = 9;
    public static final int GRID_ROWS = 6;
    public static final int PATTERN_SLOTS = SakuraMemorialPatternProviderBlockEntity.PATTERN_SLOTS;
    public static final int RETURN_SLOTS = SakuraMemorialPatternProviderBlockEntity.RETURN_SLOTS;
    public static final int RETURN_START = PATTERN_SLOTS;
    public static final int PLAYER_START = PATTERN_SLOTS + RETURN_SLOTS;
    public static final int GRID_X = 8;
    public static final int GRID_Y = 20;
    public static final int PLAYER_INV_X = 8;
    public static final int PLAYER_INV_Y = 172;
    public static final int HOTBAR_Y = 230;

    private final SakuraMemorialPatternProviderBlockEntity blockEntity;
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final PatternProviderReturnInventory returnInv;
    private final ConfigMenuInventory returnMenuWrapper;

    public SakuraMemorialPatternProviderMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData.readBlockPos()));
    }

    public SakuraMemorialPatternProviderMenu(
            int containerId,
            Inventory playerInventory,
            SakuraMemorialPatternProviderBlockEntity blockEntity
    ) {
        super(ModMenus.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), containerId);
        this.blockEntity = blockEntity;
        this.access = blockEntity != null && blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;
        this.data = blockEntity != null ? blockEntity.data : new SimpleContainerData(8);
        this.returnInv = blockEntity != null
                ? blockEntity.getReturnInv()
                : new PatternProviderReturnInventory(() -> {});
        this.returnMenuWrapper = this.returnInv.createMenuWrapper();

        IItemHandler patternHandler = blockEntity != null
                ? blockEntity.getPatternInventory().toItemHandler()
                : new ItemStackHandler(PATTERN_SLOTS);

        // 0..53: 54 Pattern Slots
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int slotIndex = row * GRID_COLS + col;
                addSlot(new SlotItemHandler(patternHandler, slotIndex, GRID_X + col * 18, GRID_Y + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !stack.isEmpty() && PatternDetailsHelper.isEncodedPattern(stack);
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }
                });
            }
        }

        // 54..62: 9 GenericStack Return Inventory Slots
        for (int col = 0; col < RETURN_SLOTS; col++) {
            addSlot(new ReturnInvSlot(col, GRID_X + col * 18, GRID_Y + GRID_ROWS * 18 + 14));
        }

        // 63..89: Player Inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18));
            }
        }

        // 90..98: Player Hotbar
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y));
        }

        addDataSlots(this.data);
    }

    private static SakuraMemorialPatternProviderBlockEntity resolveBlockEntity(Inventory inv, BlockPos pos) {
        BlockEntity be = inv.player.level().getBlockEntity(pos);
        return be instanceof SakuraMemorialPatternProviderBlockEntity pp ? pp : null;
    }

    public SakuraMemorialPatternProviderBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public PatternProviderReturnInventory getReturnInv() {
        return returnInv;
    }

    public boolean isOnline() {
        return data.get(0) != 0;
    }

    public boolean isBlockingMode() {
        return data.get(1) != 0;
    }

    public SakuraMemorialPatternProviderBlockEntity.LockMode getLockMode() {
        return SakuraMemorialPatternProviderBlockEntity.LockMode.byOrdinal(data.get(2));
    }

    public boolean isFacingOnly() {
        return data.get(3) != 0;
    }

    public boolean isLocked() {
        return data.get(4) != 0;
    }

    public int getPriority() {
        return ((data.get(7) & 0xFFFF) << 16) | (data.get(5) & 0xFFFF);
    }

    public boolean isHideInTerminal() {
        return data.get(6) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (blockEntity == null || player.level().isClientSide) {
            return false;
        }
        return switch (id) {
            case 0 -> {
                blockEntity.toggleBlockingMode();
                yield true;
            }
            case 1 -> {
                blockEntity.cycleLockMode();
                yield true;
            }
            case 2 -> {
                blockEntity.toggleFacingOnly();
                yield true;
            }
            case 3 -> {
                blockEntity.clearLock();
                yield true;
            }
            case 4 -> {
                blockEntity.toggleHideInTerminal();
                yield true;
            }
            default -> false;
        };
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= RETURN_START && slotId < PLAYER_START) {
            if (!player.level().isClientSide && blockEntity != null) {
                handleReturnSlotClick(slotId - RETURN_START, button, clickType, player);
                broadcastChanges();
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    private void handleReturnSlotClick(int rIdx, int button, ClickType clickType, Player player) {
        if (rIdx < 0 || rIdx >= returnInv.size()) {
            return;
        }
        GenericStack existing = returnInv.getStack(rIdx);
        ItemStack carried = getCarried();

        // Shift-click on return slot -> extract real item stack into player inventory
        if (clickType == ClickType.QUICK_MOVE) {
            if (existing != null && existing.what() instanceof AEItemKey itemKey && existing.amount() > 0L) {
                int want = (int) Math.min(itemKey.getMaxStackSize(), existing.amount());
                long extracted = returnInv.extract(rIdx, itemKey, want, Actionable.MODULATE);
                if (extracted > 0L) {
                    ItemStack stack = itemKey.toStack((int) extracted);
                    if (!moveItemStackTo(stack, PLAYER_START, slots.size(), true)) {
                        // Put back whatever didn't fit
                        if (!stack.isEmpty()) {
                            returnInv.insert(rIdx, itemKey, stack.getCount(), Actionable.MODULATE);
                        }
                    } else if (!stack.isEmpty()) {
                        returnInv.insert(rIdx, itemKey, stack.getCount(), Actionable.MODULATE);
                    }
                    blockEntity.setChanged();
                }
            }
            return;
        }

        if (clickType != ClickType.PICKUP) {
            return;
        }

        // Empty cursor: extract item stack from return slot (left = full stack, right = half)
        if (carried.isEmpty()) {
            if (existing != null && existing.what() instanceof AEItemKey itemKey && existing.amount() > 0L) {
                int max = (int) Math.min(itemKey.getMaxStackSize(), existing.amount());
                int want = (button == 1) ? Math.max(1, (max + 1) / 2) : max;
                long extracted = returnInv.extract(rIdx, itemKey, want, Actionable.MODULATE);
                if (extracted > 0L) {
                    setCarried(itemKey.toStack((int) extracted));
                    blockEntity.setChanged();
                }
            }
            return;
        }

        // Holding a fluid container over a fluid return slot -> fill container from return slot
        if (existing != null && existing.what() instanceof AEFluidKey fluidKey && existing.amount() > 0L) {
            ItemStack single = carried.copyWithCount(1);
            IFluidHandlerItem fh = single.getCapability(Capabilities.FluidHandler.ITEM);
            if (fh != null) {
                int toFill = (int) Math.min(Integer.MAX_VALUE, existing.amount());
                int filled = fh.fill(fluidKey.toStack(toFill), IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                    returnInv.extract(rIdx, fluidKey, filled, Actionable.MODULATE);
                    ItemStack filledContainer = fh.getContainer();
                    if (carried.getCount() == 1) {
                        setCarried(filledContainer);
                    } else {
                        carried.shrink(1);
                        if (!player.getInventory().add(filledContainer)) {
                            player.drop(filledContainer, false);
                        }
                    }
                    blockEntity.setChanged();
                    return;
                }
            }
        }

        // Holding a filled fluid container over empty/matching slot -> empty fluid into return path (on right-click or matching fluid)
        if (button == 1 || (existing != null && existing.what() instanceof AEFluidKey)) {
            ItemStack single = carried.copyWithCount(1);
            IFluidHandlerItem fh = single.getCapability(Capabilities.FluidHandler.ITEM);
            if (fh != null) {
                FluidStack drained = fh.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
                if (!drained.isEmpty()) {
                    AEFluidKey fk = AEFluidKey.of(drained);
                    if (fk != null) {
                        long acc = blockEntity.insertReturned(fk, drained.getAmount(), Actionable.SIMULATE);
                        if (acc >= drained.getAmount()) {
                            FluidStack realDrained = fh.drain((int) acc, IFluidHandler.FluidAction.EXECUTE);
                            if (!realDrained.isEmpty()) {
                                blockEntity.insertReturned(fk, realDrained.getAmount(), Actionable.MODULATE);
                                ItemStack emptied = fh.getContainer();
                                if (carried.getCount() == 1) {
                                    setCarried(emptied);
                                } else {
                                    carried.shrink(1);
                                    if (!player.getInventory().add(emptied)) {
                                        player.drop(emptied, false);
                                    }
                                }
                                blockEntity.setChanged();
                                return;
                            }
                        }
                    }
                }
            }
        }

        // Otherwise insert held item into the Pattern Provider return path (CPUs -> ME -> ReturnInv)
        AEItemKey heldKey = AEItemKey.of(carried);
        if (heldKey != null) {
            int toPush = (button == 1) ? 1 : carried.getCount();
            long inserted = blockEntity.insertReturned(heldKey, toPush, Actionable.MODULATE);
            if (inserted > 0L) {
                carried.shrink((int) inserted);
                if (carried.isEmpty()) {
                    setCarried(ItemStack.EMPTY);
                }
                blockEntity.setChanged();
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= RETURN_START && index < PLAYER_START) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();

        if (index < PATTERN_SLOTS) {
            if (!moveItemStackTo(stack, PLAYER_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (PatternDetailsHelper.isEncodedPattern(stack)) {
                if (!moveItemStackTo(stack, 0, PATTERN_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get());
    }

    /**
     * Read/sync slot wrapper exposing each {@link GenericStack} inside {@link PatternProviderReturnInventory}
     * via AE2's {@link ConfigMenuInventory} while all actual clicks are handled safely by
     * {@link #handleReturnSlotClick} so dummy {@code WrappedGenericStack} items can never enter player inventories.
     */
    private final class ReturnInvSlot extends Slot {
        private final int returnSlotIndex;

        ReturnInvSlot(int returnSlotIndex, int x, int y) {
            super(new SimpleContainer(1), 0, x, y);
            this.returnSlotIndex = returnSlotIndex;
        }

        @Override
        public ItemStack getItem() {
            return returnMenuWrapper.getStackInSlot(returnSlotIndex);
        }

        @Override
        public void set(ItemStack stack) {
            returnMenuWrapper.setItemDirect(returnSlotIndex, stack);
            setChanged();
        }

        @Override
        public void setChanged() {
            if (blockEntity != null) {
                blockEntity.setChanged();
            }
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return Integer.MAX_VALUE;
        }
    }
}
