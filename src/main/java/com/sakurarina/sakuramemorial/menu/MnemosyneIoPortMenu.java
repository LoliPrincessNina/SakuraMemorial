package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class MnemosyneIoPortMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 232;
    public static final int GUI_HEIGHT = 212;
    public static final int PLAYER_INV_X = 36;
    public static final int PLAYER_INV_Y = 127;

    private final BlockPos pos;
    @Nullable
    private final MnemosyneAthenaeumUnitBlockEntity ioPort;
    private final ContainerData data;
    private String clientRateStr = "4096";
    private String clientEffectiveRateStr = "0";
    private String clientReserveAe = "0";

    public MnemosyneIoPortMenu(int containerId, Inventory inv, FriendlyByteBuf buf) {
        this(containerId, inv, resolveUnit(inv, buf.readBlockPos()));
    }

    public MnemosyneIoPortMenu(int containerId, Inventory inv, @Nullable MnemosyneAthenaeumUnitBlockEntity ioPort) {
        super(ModMenus.MNEMOSYNE_IO_PORT.get(), containerId);
        this.ioPort = ioPort;
        this.pos = ioPort != null ? ioPort.getBlockPos() : BlockPos.ZERO;
        this.data = new SimpleContainerData(2);
        addDataSlots(this.data);

        ItemStackHandler handler = ioPort != null ? ioPort.getIoDiskInventory() : new ItemStackHandler(2);
        addSlot(new SlotItemHandler(handler, 0, 37, 36));
        addSlot(new SlotItemHandler(handler, 1, 179, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Player inventory (aligned to mnemosyne_io_port.png recesses at 35, 126)
        int startY = PLAYER_INV_Y;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, PLAYER_INV_X + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, PLAYER_INV_X + col * 18, startY + 58));
        }

        if (ioPort != null) {
            clientRateStr = ioPort.getIoRatePerTickBig().toString();
            clientEffectiveRateStr = ioPort.getIoLastEffectiveRateBig().toString();
            data.set(0, ioPort.isIoDiskToMe() ? 1 : 0);
            data.set(1, ioPort.isIoThrottled() ? 1 : 0);
        }
    }

    @Nullable
    private static MnemosyneAthenaeumUnitBlockEntity resolveUnit(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity be ? be : null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (ioPort != null) {
            data.set(0, ioPort.isIoDiskToMe() ? 1 : 0);
            data.set(1, ioPort.isIoThrottled() ? 1 : 0);
            if (ioPort.getLevel() instanceof net.minecraft.server.level.ServerLevel sl
                    && sl.getGameTime() % 10 == 0) {
                var core = ioPort.getOwnerCore();
                String res = core != null ? core.getMinReservedAeEnergy().toString() : "0";
                for (var player : sl.players()) {
                    if (player.containerMenu == this) {
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                                player,
                                new com.sakurarina.sakuramemorial.network.MnemosynePayloads.SyncIoGui(
                                        containerId,
                                        ioPort.getIoRatePerTickBig().toString(),
                                        ioPort.getIoLastEffectiveRateBig().toString(),
                                        res
                                )
                        );
                    }
                }
            }
        }
    }

    public void applyServerSync(String rateStr, String effStr, String reserveStr) {
        if (rateStr != null && !rateStr.isEmpty()) {
            clientRateStr = rateStr;
        }
        if (effStr != null && !effStr.isEmpty()) {
            clientEffectiveRateStr = effStr;
        }
        clientReserveAe = reserveStr == null ? "0" : reserveStr;
    }

    public BlockPos getPos() {
        return pos;
    }

    @Nullable
    public MnemosyneAthenaeumUnitBlockEntity getIoPort() {
        return ioPort;
    }

    public boolean isDiskToMe() {
        return data.get(0) != 0;
    }

    public boolean isThrottled() {
        return data.get(1) != 0;
    }

    public String getRatePerTickStr() {
        return clientRateStr;
    }

    public String getEffectiveRateStr() {
        return clientEffectiveRateStr;
    }

    public java.math.BigInteger getRatePerTickBig() {
        try {
            java.math.BigInteger bi = new java.math.BigInteger(clientRateStr);
            return bi.signum() > 0 ? bi : java.math.BigInteger.ONE;
        } catch (NumberFormatException ignored) {
            return java.math.BigInteger.valueOf(4096L);
        }
    }

    public java.math.BigInteger getEffectiveRateBig() {
        try {
            java.math.BigInteger bi = new java.math.BigInteger(clientEffectiveRateStr);
            return bi.signum() > 0 ? bi : java.math.BigInteger.ZERO;
        } catch (NumberFormatException ignored) {
            return java.math.BigInteger.ZERO;
        }
    }

    public String getReserveAe() {
        return clientReserveAe;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return ioPort == null || player.distanceToSqr(pos.getCenter()) <= 64.0;
    }
}
