package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

public class MnemosyneCoreMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 296;
    public static final int GUI_HEIGHT = 236;

    private final BlockPos corePos;
    @Nullable
    private final MnemosyneAthenaeumCoreBlockEntity core;
    private final ContainerData data;

    // Client-synced snapshot updated via packet
    private BigInteger clientStoredAe = BigInteger.ZERO;
    private BigInteger clientMaxAe = BigInteger.ZERO;
    private BigInteger clientMinReservedAe = BigInteger.ZERO;
    private double clientPowerAe = 0.0;
    private String clientFailureReason = "";

    public MnemosyneCoreMenu(int containerId, Inventory inv, FriendlyByteBuf buf) {
        this(containerId, inv, resolveCore(inv, buf.readBlockPos()));
    }

    public MnemosyneCoreMenu(int containerId, Inventory inv, @Nullable MnemosyneAthenaeumCoreBlockEntity core) {
        super(ModMenus.MNEMOSYNE_CORE.get(), containerId);
        this.core = core;
        this.corePos = core != null ? core.getBlockPos() : BlockPos.ZERO;
        this.data = new SimpleContainerData(11);
        addDataSlots(this.data);
        if (core != null) {
            this.clientMinReservedAe = core.getMinReservedAeEnergy();
            this.clientPowerAe = core.getTotalPowerUsageAePerTick();
        }
    }

    @Nullable
    private static MnemosyneAthenaeumCoreBlockEntity resolveCore(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof MnemosyneAthenaeumCoreBlockEntity be ? be : null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (core != null) {
            data.set(0, core.isFormed() ? 1 : 0);
            data.set(1, core.isGridOnline() ? 1 : 0);
            data.set(2, core.isShowVfx() ? 1 : 0);
            data.set(3, core.hasApothicUnit() ? 1 : 0);
            data.set(4, core.getStorageUnitCount());
            data.set(5, core.getChannelUnitCount());
            data.set(6, core.getCabinActiveCount());
            data.set(7, core.getRequestUnitCount());
            data.set(8, core.getQuantumUnitCount());
            data.set(9, core.getTotalChannelCapacity());
            data.set(10, core.hasAnchorUnit() ? 1 : 0);
            if (core.getLevel() != null && !core.getLevel().isClientSide
                    && core.getLevel().getGameTime() % 10 == 0
                    && core.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) {
                for (var player : sl.players()) {
                    if (player.containerMenu == this) {
                        Component fail = core.getLastFailureReason();
                        BigInteger maxAe = BigInteger.ZERO;
                        var grid = core.getMainNode().getGrid();
                        if (grid != null) {
                            double maxP = grid.getEnergyService().getMaxStoredPower();
                            if (Double.isFinite(maxP) && maxP > 0.0) {
                                maxAe = java.math.BigDecimal.valueOf(maxP).toBigInteger();
                            }
                        }
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                                player,
                                new com.sakurarina.sakuramemorial.network.MnemosynePayloads.SyncCoreGui(
                                        containerId,
                                        core.getNetworkEnergyStored().toString(),
                                        maxAe.toString(),
                                        core.getMinReservedAeEnergy().toString(),
                                        core.getTotalPowerUsageAePerTick(),
                                        fail != null ? fail.getString() : ""
                                )
                        );
                    }
                }
            }
        }
    }

    public void applyServerSync(String storedAe, String maxAe, String reservedAe, double powerAe, String failReason) {
        try {
            this.clientStoredAe = new BigInteger(storedAe);
        } catch (NumberFormatException ignored) {
        }
        try {
            this.clientMaxAe = new BigInteger(maxAe);
        } catch (NumberFormatException ignored) {
        }
        try {
            this.clientMinReservedAe = new BigInteger(reservedAe);
        } catch (NumberFormatException ignored) {
        }
        this.clientPowerAe = powerAe;
        this.clientFailureReason = failReason == null ? "" : failReason;
    }

    public BlockPos getCorePos() {
        return corePos;
    }

    @Nullable
    public MnemosyneAthenaeumCoreBlockEntity getCore() {
        return core;
    }

    public boolean isFormed() {
        return core != null && !core.getLevel().isClientSide ? core.isFormed() : data.get(0) != 0;
    }

    public boolean isOnline() {
        return core != null && !core.getLevel().isClientSide ? core.isGridOnline() : data.get(1) != 0;
    }

    public boolean isShowVfx() {
        return core != null && !core.getLevel().isClientSide ? core.isShowVfx() : data.get(2) != 0;
    }

    public boolean isShowCustomModel() {
        return core != null && core.isShowCustomModel();
    }

    public boolean hasApothic() {
        return core != null && !core.getLevel().isClientSide ? core.hasApothicUnit() : data.get(3) != 0;
    }

    public boolean hasAnchor() {
        return core != null && !core.getLevel().isClientSide ? core.hasAnchorUnit() : data.get(10) != 0;
    }

    public int getStorageCount() {
        return data.get(4);
    }

    public int getChannelCount() {
        return data.get(5);
    }

    public int getCabinActiveCount() {
        return data.get(6);
    }

    public int getRequestCount() {
        return data.get(7);
    }

    public int getQuantumCount() {
        return data.get(8);
    }

    public int getTotalChannelCap() {
        return data.get(9);
    }

    public BigInteger getStoredAe() {
        return clientStoredAe;
    }

    public BigInteger getMaxAe() {
        return clientMaxAe;
    }

    public BigInteger getMinReservedAe() {
        return core != null && core.getLevel() != null && !core.getLevel().isClientSide
                ? core.getMinReservedAeEnergy() : clientMinReservedAe;
    }

    public double getPowerAe() {
        return clientPowerAe;
    }

    public String getFailureReason() {
        return clientFailureReason;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (core == null) {
            return true;
        }
        if (core.isRemoved() || core.getLevel() != player.level()) {
            return false;
        }
        double maxRange = core.isFormed() ? 48.0 : 8.0;
        return player.distanceToSqr(corePos.getCenter()) <= maxRange * maxRange;
    }
}
