package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.FourSuitCelestialAnchorBlockEntity;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class FourSuitCelestialAnchorMenu extends AbstractContainerMenu {

    public static final int BTN_LOCK_TIME = 10;
    public static final int BTN_LOCK_WEATHER = 11;

    @Nullable
    private final FourSuitCelestialAnchorBlockEntity be;
    private final BlockPos pos;
    private final ContainerData data;

    public FourSuitCelestialAnchorMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, resolveBe(playerInv, buf.readBlockPos()));
    }

    public FourSuitCelestialAnchorMenu(int id, Inventory playerInv, @Nullable FourSuitCelestialAnchorBlockEntity be) {
        super(ModMenus.FOUR_SUIT_CELESTIAL_ANCHOR.get(), id);
        this.be = be;
        this.pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
        this.data = be != null ? be.data : new SimpleContainerData(5);
        addDataSlots(this.data);

        if (be != null) {
            for (int i = 0; i < 4; i++) {
                addSlot(new SlotItemHandler(be.getSuitInventory(), i, 56 + i * 18, 19));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 12 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 12 + col * 18, 198));
        }
    }

    private static FourSuitCelestialAnchorBlockEntity resolveBe(Inventory inv, BlockPos pos) {
        BlockEntity te = inv.player.level().getBlockEntity(pos);
        return te instanceof FourSuitCelestialAnchorBlockEntity a ? a : null;
    }

    public boolean isOnline() { return data.get(0) != 0; }
    public int getSelectedTimeIdx() { return data.get(1); }
    public int getSelectedWeatherIdx() { return data.get(2); }
    public boolean isTimeLocked() { return data.get(3) != 0; }
    public boolean isWeatherLocked() { return data.get(4) != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (be == null || player.level().isClientSide) return false;
        if (id >= 0 && id < WonderlandCelestialAction.values().length) {
            be.executeSwitch(player, WonderlandCelestialAction.byOrdinal(id));
            return true;
        }
        if (id == BTN_LOCK_TIME) {
            be.toggleLock(player, true);
            return true;
        }
        if (id == BTN_LOCK_WEATHER) {
            be.toggleLock(player, false);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 4) {
            if (!moveItemStackTo(stack, 4, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 4, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return be == null || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
