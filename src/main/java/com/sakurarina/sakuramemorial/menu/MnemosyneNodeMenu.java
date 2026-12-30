package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class MnemosyneNodeMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 212;
    public static final int GUI_HEIGHT = 128;

    private final BlockPos pos;
    @Nullable
    private final MnemosyneNodeBlockEntity node;
    private final ContainerData data;

    public MnemosyneNodeMenu(int containerId, Inventory inv, FriendlyByteBuf buf) {
        this(containerId, inv, resolveNode(inv, buf.readBlockPos()));
    }

    public MnemosyneNodeMenu(int containerId, Inventory inv, @Nullable MnemosyneNodeBlockEntity node) {
        super(ModMenus.MNEMOSYNE_NODE.get(), containerId);
        this.node = node;
        this.pos = node != null ? node.getBlockPos() : BlockPos.ZERO;
        this.data = new SimpleContainerData(6);
        addDataSlots(this.data);
        if (node != null) {
            data.set(0, node.getFrequencyId());
            data.set(1, node.isOnlineToCore() ? 1 : 0);
            data.set(2, node.getClientPoolCap());
            data.set(3, node.getClientPoolUsed());
            data.set(4, node.getLocalUsedChannels());
            data.set(5, node.hasLinkedWirelessPos() ? 1 : 0);
        }
    }

    @Nullable
    private static MnemosyneNodeBlockEntity resolveNode(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof MnemosyneNodeBlockEntity be ? be : null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (node != null) {
            data.set(0, node.getFrequencyId());
            data.set(1, node.isOnlineToCore() ? 1 : 0);
            data.set(2, node.getClientPoolCap());
            data.set(3, node.getClientPoolUsed());
            data.set(4, node.getLocalUsedChannels());
            data.set(5, node.hasLinkedWirelessPos() ? 1 : 0);
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    @Nullable
    public MnemosyneNodeBlockEntity getNode() {
        return node;
    }

    public int getFreqId() {
        return data.get(0);
    }

    public boolean isOnline() {
        return data.get(1) != 0;
    }

    public int getPoolCap() {
        return data.get(2);
    }

    public int getPoolUsed() {
        return data.get(3);
    }

    public int getLocalUsed() {
        return data.get(4);
    }

    public boolean hasWirelessLink() {
        return data.get(5) != 0;
    }

    public String getCustomLabel() {
        return node != null ? node.getCustomLabel() : "";
    }

    public String getFreqName() {
        return node != null ? node.getClientFreqName() : "";
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return node == null || player.distanceToSqr(pos.getCenter()) <= 64.0;
    }
}
