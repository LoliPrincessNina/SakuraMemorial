package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.LookingGlassPatternProviderBlockEntity;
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
import org.jetbrains.annotations.Nullable;

public class LookingGlassPatternProviderMenu extends AbstractContainerMenu {

    public static final int BTN_UNBIND = 0;
    public static final int BTN_BLOCKING = 1;
    public static final int BTN_LOCK = 2;
    public static final int BTN_PRIO_M10 = 3;
    public static final int BTN_PRIO_M1 = 4;
    public static final int BTN_PRIO_P1 = 5;
    public static final int BTN_PRIO_P10 = 6;
    public static final int BTN_FOLLOW_MASTER = 7;

    @Nullable
    private final LookingGlassPatternProviderBlockEntity be;
    private final BlockPos pos;
    private final ContainerData data;

    public LookingGlassPatternProviderMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, resolveBe(playerInv, buf.readBlockPos()));
    }

    public LookingGlassPatternProviderMenu(int id, Inventory playerInv, LookingGlassPatternProviderBlockEntity be) {
        super(ModMenus.LOOKING_GLASS_PATTERN_PROVIDER.get(), id);
        this.be = be;
        this.pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
        this.data = be != null ? be.data : new SimpleContainerData(9);
        addDataSlots(this.data);

        // Player inventory (no physical pattern slots — read-only mirror)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 12 + col * 18, 108 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 12 + col * 18, 166));
        }
    }

    private static LookingGlassPatternProviderBlockEntity resolveBe(Inventory inv, BlockPos pos) {
        BlockEntity te = inv.player.level().getBlockEntity(pos);
        return te instanceof LookingGlassPatternProviderBlockEntity m ? m : null;
    }

    @Nullable
    public LookingGlassPatternProviderBlockEntity getBlockEntity() {
        return be;
    }

    public BlockPos getPos() {
        return pos;
    }

    public boolean isOnline() { return data.get(0) != 0; }
    public boolean isBound() { return data.get(1) != 0; }
    public boolean isMasterValid() { return data.get(2) != 0; }
    public int getMirroredCount() { return data.get(3); }
    public boolean isBlocking() { return data.get(4) != 0; }
    public int getLockModeOrd() { return data.get(5); }
    public int getPriority() { return (data.get(7) << 16) | (data.get(6) & 0xFFFF); }
    public boolean isFollowMasterSettings() { return data.get(8) != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (be == null || player.level().isClientSide) return false;
        switch (id) {
            case BTN_UNBIND -> be.unbindMaster();
            case BTN_BLOCKING -> be.toggleBlockingMode();
            case BTN_LOCK -> be.cycleLockMode();
            case BTN_PRIO_M10 -> be.adjustPriority(-10);
            case BTN_PRIO_M1 -> be.adjustPriority(-1);
            case BTN_PRIO_P1 -> be.adjustPriority(1);
            case BTN_PRIO_P10 -> be.adjustPriority(10);
            case BTN_FOLLOW_MASTER -> be.toggleFollowMasterSettings();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return be == null || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
