package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.machine.RedstoneControlMode;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import com.sakurarina.sakuramemorial.network.SyncAstralSpireGuiPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;

/**
 * Container menu for the Astral Convergence Spire Controller.
 * Layout:
 * - Left area: telemetry dashboard (no battery/function/upgrade slots)
 * - Right area: 4×4 (16 slots) solid fuel item input grid
 * - Bottom: standard player inventory
 */
public class AstralSpireControllerMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 276;
    public static final int GUI_HEIGHT = 216;

    public static final int INPUT_GRID_X = 195;
    public static final int INPUT_GRID_Y = 34;

    public static final int PLAYER_INV_X = (GUI_WIDTH - 162) / 2; // 57
    public static final int PLAYER_INV_Y = 134;

    private final AstralSpireControllerBlockEntity blockEntity;
    private final Player viewer;
    private int syncTicker = 0;

    // Client-side synced telemetry snapshot
    private boolean formed = false;
    private boolean online = false;
    private boolean appFluxActive = false;
    private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
    private AstralSpireControllerBlockEntity.VisualState visualState = AstralSpireControllerBlockEntity.VisualState.OFFLINE;
    private AstralSpireFuelHelper.CoolantTier activeCoolantTier = AstralSpireFuelHelper.CoolantTier.NONE;
    private int burnRemaining = 0;
    private int burnMax = 0;
    private int coolantT1Mb = 0;
    private int coolantT2Mb = 0;
    private int coolantT3Mb = 0;
    private BigInteger aeStored = BigInteger.ZERO;
    private BigInteger aeMax = BigInteger.ZERO;
    private BigInteger feStored = BigInteger.ZERO;
    private BigInteger feMax = BigInteger.ZERO;
    private BigInteger totalGenAe = BigInteger.ZERO;
    private long passiveAe = 0L;
    private long fuelAe = 0L;
    private String dimKey = "gui.sakuramemorial.spire.dim.overworld_day";
    private String dimMultText = "×1";
    private String failureMessage = "";
    private boolean showVfx = true;
    private boolean genesisCoolantDisabled = false;
    private boolean aeInfinite = false;
    private boolean feInfinite = false;
    private boolean hasDownloadUnit = false;
    private boolean hasUploadUnit = false;
    private BigInteger byproductAeAccum = BigInteger.ZERO;
    private long byproductAeThreshold = 16_000_000L;

    public AstralSpireControllerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public AstralSpireControllerMenu(int containerId, Inventory playerInventory, AstralSpireControllerBlockEntity blockEntity) {
        super(ModMenus.ASTRAL_SPIRE_CONTROLLER.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        // 1. 4×4 Item Input Slots (indices 0..15)
        IItemHandler inputHandler = blockEntity.getInputItems();
        for (int i = 0; i < AstralSpireControllerBlockEntity.INPUT_SLOTS; i++) {
            int col = i % 4;
            int row = i / 4;
            int sx = INPUT_GRID_X + col * 18 + 1;
            int sy = INPUT_GRID_Y + row * 18 + 1;
            addSlot(new FuelInputSlot(inputHandler, i, sx, sy));
        }

        // 2. Player Inventory (27 + 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + row * 18 + 1));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col,
                    PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + 58 + 1));
        }

        if (viewer instanceof ServerPlayer sp) {
            forceSyncToPlayer(sp);
        }
    }

    private static AstralSpireControllerBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof AstralSpireControllerBlockEntity ctrl) {
            return ctrl;
        }
        throw new IllegalStateException("Expected AstralSpireControllerBlockEntity at " + pos);
    }

    public AstralSpireControllerBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (viewer instanceof ServerPlayer sp) {
            if (syncTicker <= 0) {
                forceSyncToPlayer(sp);
                syncTicker = 4;
            } else {
                syncTicker--;
            }
        }
    }

    public void forceSyncToPlayer(ServerPlayer sp) {
        int[] coolants = blockEntity.getCoolantTierAmountsMb();
        String failStr;
        if (!blockEntity.isFormed() && blockEntity.getLastFailureReason() != null) {
            failStr = blockEntity.getLastFailureReason().getString();
        } else {
            failStr = "";
        }
        SyncAstralSpireGuiPayload payload = new SyncAstralSpireGuiPayload(
                this.containerId,
                blockEntity.isFormed(),
                blockEntity.isGridOnline(),
                blockEntity.hasUploadUnitInstalled() && blockEntity.isGridOnline(),
                blockEntity.getRedstoneMode().ordinal(),
                blockEntity.getVisualState().id(),
                blockEntity.getActiveCoolantTier().rank(),
                blockEntity.getBurnTicksRemaining(),
                blockEntity.getBurnTicksMax(),
                coolants[1],
                coolants[2],
                coolants[3],
                blockEntity.getTotalAeStored().toString(),
                blockEntity.getTotalAeCapacity().toString(),
                blockEntity.getTotalFeStored().toString(),
                blockEntity.getTotalFeCapacity().toString(),
                blockEntity.getCurrentTotalGenAePerTick().toString(),
                blockEntity.getCurrentPassiveAePerTick(),
                blockEntity.getCurrentFuelAePerTick(),
                blockEntity.getCurrentDimKey(),
                blockEntity.getCurrentDimMultText(),
                failStr,
                blockEntity.isShowVfx(),
                blockEntity.isGenesisCoolantDisabled(),
                blockEntity.isAeInfinite(),
                blockEntity.isFeInfinite(),
                blockEntity.hasDownloadUnitInstalled(),
                blockEntity.hasUploadUnitInstalled(),
                blockEntity.getGeneratedAeByproductAccumulator().toString(),
                Math.max(1_000L, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductAeThreshold())
        );
        PacketDistributor.sendToPlayer(sp, payload);
    }

    public void applyTelemetry(SyncAstralSpireGuiPayload p) {
        this.formed = p.formed();
        this.online = p.online();
        this.appFluxActive = p.appFluxActive();
        RedstoneControlMode[] modes = RedstoneControlMode.values();
        this.redstoneMode = (p.redstoneModeOrdinal() >= 0 && p.redstoneModeOrdinal() < modes.length)
                ? modes[p.redstoneModeOrdinal()]
                : RedstoneControlMode.IGNORE;
        this.visualState = AstralSpireControllerBlockEntity.VisualState.byId(p.visualStateId());
        this.activeCoolantTier = AstralSpireFuelHelper.CoolantTier.fromRank(p.activeCoolantRank());
        this.burnRemaining = p.burnRemaining();
        this.burnMax = p.burnMax();
        this.coolantT1Mb = p.coolantT1Mb();
        this.coolantT2Mb = p.coolantT2Mb();
        this.coolantT3Mb = p.coolantT3Mb();
        this.aeStored = AstralSpireEnergyFormat.parseSafe(p.aeStoredStr());
        this.aeMax = AstralSpireEnergyFormat.parseSafe(p.aeMaxStr());
        this.feStored = AstralSpireEnergyFormat.parseSafe(p.feStoredStr());
        this.feMax = AstralSpireEnergyFormat.parseSafe(p.feMaxStr());
        this.totalGenAe = AstralSpireEnergyFormat.parseSafe(p.totalGenStr());
        this.passiveAe = p.passiveAe();
        this.fuelAe = p.fuelAe();
        this.dimKey = p.dimKey();
        this.dimMultText = p.dimMultText();
        this.failureMessage = p.failureMessage();
        this.showVfx = p.showVfx();
        this.genesisCoolantDisabled = p.genesisCoolantDisabled();
        this.aeInfinite = p.aeInfinite();
        this.feInfinite = p.feInfinite();
        this.hasDownloadUnit = p.hasDownloadUnit();
        this.hasUploadUnit = p.hasUploadUnit();
        this.byproductAeAccum = AstralSpireEnergyFormat.parseSafe(p.byproductAeAccumStr());
        this.byproductAeThreshold = Math.max(1_000L, p.byproductAeThreshold());
    }

    // ==================== Client Getters ====================

    public boolean isFormed() { return formed; }
    public boolean isOnline() { return online; }
    public boolean isAppFluxActive() { return appFluxActive; }
    public RedstoneControlMode getRedstoneMode() { return redstoneMode; }
    public AstralSpireControllerBlockEntity.VisualState getVisualState() { return visualState; }
    public AstralSpireFuelHelper.CoolantTier getActiveCoolantTier() { return activeCoolantTier; }
    public int getBurnRemaining() { return burnRemaining; }
    public int getBurnMax() { return burnMax; }
    public int getCoolantT1Mb() { return coolantT1Mb; }
    public int getCoolantT2Mb() { return coolantT2Mb; }
    public int getCoolantT3Mb() { return coolantT3Mb; }
    public BigInteger getAeStored() { return aeStored; }
    public BigInteger getAeMax() { return aeMax; }
    public BigInteger getFeStored() { return feStored; }
    public BigInteger getFeMax() { return feMax; }
    public BigInteger getTotalGenAe() { return totalGenAe; }
    public long getPassiveAe() { return passiveAe; }
    public long getFuelAe() { return fuelAe; }
    public String getDimKey() { return dimKey; }
    public String getDimMultText() { return dimMultText; }
    public String getFailureMessage() { return failureMessage; }
    public boolean isShowVfx() { return showVfx; }
    public boolean isShowCustomModel() { return blockEntity != null && blockEntity.isShowCustomModel(); }
    public boolean isGenesisCoolantDisabled() { return genesisCoolantDisabled; }
    public boolean isAeInfinite() { return aeInfinite; }
    public boolean isFeInfinite() { return feInfinite; }
    public boolean hasDownloadUnit() { return hasDownloadUnit; }
    public boolean hasUploadUnit() { return hasUploadUnit; }
    public BigInteger getByproductAeAccum() { return byproductAeAccum; }
    public long getByproductAeThreshold() { return byproductAeThreshold; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int inputEnd = AstralSpireControllerBlockEntity.INPUT_SLOTS;
        int playerEnd = this.slots.size();

        if (index < inputEnd) {
            if (!moveItemStackTo(stack, inputEnd, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else if (AstralSpireFuelHelper.isAllowedSolidFuel(stack)) {
            if (!moveItemStackTo(stack, 0, inputEnd, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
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
        if (blockEntity == null || blockEntity.isRemoved() || blockEntity.getLevel() != player.level()) {
            return false;
        }
        if (!blockEntity.getBlockState().is(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get())) {
            return false;
        }
        double maxRange = blockEntity.isFormed() ? 48.0 : 8.0;
        return player.distanceToSqr(
                blockEntity.getBlockPos().getX() + 0.5,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5) <= maxRange * maxRange;
    }

    private static final class FuelInputSlot extends SlotItemHandler {
        FuelInputSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return AstralSpireFuelHelper.isAllowedSolidFuel(stack);
        }
    }
}
