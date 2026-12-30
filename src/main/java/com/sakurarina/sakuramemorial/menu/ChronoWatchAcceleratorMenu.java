package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.ChronoWatchAcceleratorBlockEntity;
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
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class ChronoWatchAcceleratorMenu extends AbstractContainerMenu {

    public static final int BTN_REDSTONE = 0;
    public static final int BTN_PARTICLES = 1;

    @Nullable
    private final ChronoWatchAcceleratorBlockEntity be;
    private final BlockPos pos;
    private final ContainerData data;

    public ChronoWatchAcceleratorMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, resolveBe(playerInv, buf.readBlockPos()));
    }

    public ChronoWatchAcceleratorMenu(int id, Inventory playerInv, @Nullable ChronoWatchAcceleratorBlockEntity be) {
        super(ModMenus.CHRONO_WATCH_ACCELERATOR.get(), id);
        this.be = be;
        this.pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
        this.data = be != null ? be.data : new SimpleContainerData(7);
        addDataSlots(this.data);

        if (be != null) {
            IItemHandler h = be.getUpgradeInventory().toItemHandler();
            for (int i = 0; i < ChronoWatchAcceleratorBlockEntity.UPGRADE_SLOTS; i++) {
                addSlot(new SlotItemHandler(h, i, 56 + i * 18, 22) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return ChronoWatchAcceleratorBlockEntity.isValidUpgradeCard(stack);
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 12 + col * 18, 118 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 12 + col * 18, 176));
        }
    }

    private static ChronoWatchAcceleratorBlockEntity resolveBe(Inventory inv, BlockPos pos) {
        BlockEntity te = inv.player.level().getBlockEntity(pos);
        return te instanceof ChronoWatchAcceleratorBlockEntity a ? a : null;
    }

    public boolean isOnline() { return data.get(0) != 0; }
    public int getRadius() { return data.get(1); }
    public int getIntervalTicks() { return data.get(2); }
    public int getStagesPerPulse() { return data.get(3); }
    public int getDiscountPct() { return data.get(4); }
    public int getRedstoneMode() { return data.get(5); }
    public boolean isShowParticles() { return data.get(6) != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (be == null || player.level().isClientSide) return false;
        if (id == BTN_REDSTONE) {
            be.cycleRedstoneMode();
            return true;
        }
        if (id == BTN_PARTICLES) {
            be.toggleParticles();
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
        int uSlots = ChronoWatchAcceleratorBlockEntity.UPGRADE_SLOTS;
        if (index < uSlots) {
            if (!moveItemStackTo(stack, uSlots, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (ChronoWatchAcceleratorBlockEntity.isValidUpgradeCard(stack)) {
            if (!moveItemStackTo(stack, 0, uSlots, false)) return ItemStack.EMPTY;
        } else {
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
