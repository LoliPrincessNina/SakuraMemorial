package com.sakurarina.sakuramemorial.menu;

import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockLinkUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Shared single-slot Quantum Link Chamber menu for all 4 multiblock Link Units:
 * {@code astral_convergence_spire_link_unit}, {@code permafrost_pantheon_link_unit},
 * {@code sakura_wonderland_link_unit}, and {@code somnium_planisphere_link_unit}.
 */
public class MultiblockLinkMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 168;
    public static final int SINGULARITY_SLOT_X = 80;
    public static final int SINGULARITY_SLOT_Y = 37;
    public static final int PLAYER_INV_X = 8;
    public static final int PLAYER_INV_Y = 86;
    public static final int HOTBAR_Y = 144;

    private static final int DATA_THEME = 0;
    private static final int DATA_STATUS = 1;
    private static final int DATA_ONLINE = 2;
    private static final int DATA_COUNT = 3;

    @Nullable
    private final BlockEntity blockEntity;
    private final ContainerData data;

    public MultiblockLinkMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveHost(playerInventory.player.level(), extraData.readBlockPos()), true);
    }

    public MultiblockLinkMenu(int containerId, Inventory playerInventory, @Nullable IMultiblockLinkUnitHost host) {
        this(containerId, playerInventory, host, false);
    }

    private MultiblockLinkMenu(
            int containerId,
            Inventory playerInventory,
            @Nullable IMultiblockLinkUnitHost host,
            boolean clientSide
    ) {
        this(containerId, playerInventory,
                host instanceof BlockEntity be ? be : null,
                host != null ? host.getSingularityInventory() : null,
                clientSide
                        ? createClientData(host)
                        : (host != null ? createServerData(host) : new SimpleContainerData(DATA_COUNT)));
    }

    private MultiblockLinkMenu(
            int containerId,
            Inventory playerInventory,
            @Nullable BlockEntity blockEntity,
            @Nullable AppEngInternalInventory singularityInv,
            ContainerData data
    ) {
        super(ModMenus.MULTIBLOCK_LINK_UNIT.get(), containerId);
        this.blockEntity = blockEntity;
        this.data = data;
        this.addDataSlots(data);

        IItemHandler slotHandler = singularityInv != null
                ? new SingularitySlotHandler(singularityInv)
                : new ItemStackHandler(1);
        this.addSlot(new SlotItemHandler(slotHandler, 0, SINGULARITY_SLOT_X, SINGULARITY_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return QuantumBridgeBlockEntity.isValidEntangledSingularity(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return 1;
            }
        });

        // Player inventory (3×9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        // Hotbar (1×9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col,
                    PLAYER_INV_X + col * 18, HOTBAR_Y));
        }
    }

    @Nullable
    private static IMultiblockLinkUnitHost resolveHost(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof IMultiblockLinkUnitHost host ? host : null;
    }

    private static ContainerData createClientData(@Nullable IMultiblockLinkUnitHost host) {
        SimpleContainerData clientData = new SimpleContainerData(DATA_COUNT);
        if (host != null) {
            clientData.set(DATA_THEME, host.getLinkTheme().id());
        }
        return clientData;
    }

    private static ContainerData createServerData(IMultiblockLinkUnitHost host) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case DATA_THEME -> host.getLinkTheme().id();
                    case DATA_STATUS -> host.getQuantumLinkManager().getStatus().id();
                    case DATA_ONLINE -> host.isLinkUnitGridOnline() ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                // Server-authoritative
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    public IMultiblockLinkUnitHost.Theme getTheme() {
        return IMultiblockLinkUnitHost.Theme.byId(data.get(DATA_THEME));
    }

    public MultiblockQuantumLinkManager.Status getLinkStatus() {
        return MultiblockQuantumLinkManager.Status.byId(data.get(DATA_STATUS));
    }

    public boolean isGridOnline() {
        return data.get(DATA_ONLINE) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved()) {
            return false;
        }
        Level level = blockEntity.getLevel();
        BlockPos pos = blockEntity.getBlockPos();
        if (level == null || level.getBlockEntity(pos) != blockEntity) {
            return false;
        }
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index == 0) {
            if (!this.moveItemStackTo(stack, 1, 37, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!QuantumBridgeBlockEntity.isValidEntangledSingularity(stack)) {
                return ItemStack.EMPTY;
            }
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    private static final class SingularitySlotHandler implements IItemHandlerModifiable {
        private final AppEngInternalInventory backing;

        SingularitySlotHandler(AppEngInternalInventory backing) {
            this.backing = backing;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            backing.setItemDirect(slot, stack);
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return backing.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return backing.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return backing.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return QuantumBridgeBlockEntity.isValidEntangledSingularity(stack);
        }
    }
}
