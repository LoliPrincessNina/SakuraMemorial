package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.network.SyncSakuraWonderlandGuiPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Unified telemetry, catalysis control, illegal-pattern cleaner, and quick-pattern-deposit menu
 * for the <b>Sakura Wonderland Core</b>.
 */
public class SakuraWonderlandCoreMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 296;
    public static final int GUI_HEIGHT = 262;

    public static final int DEPOSIT_SLOT_X = 256;
    public static final int DEPOSIT_SLOT_Y = 86;

    public static final int PLAYER_INV_X = 68;
    public static final int PLAYER_INV_Y = 185;
    public static final int HOTBAR_Y = 243;

    private final SakuraWonderlandCoreBlockEntity blockEntity;
    private final Player viewer;
    private final SimpleContainer depositContainer = new SimpleContainer(1);
    private int syncTicker = 0;

    // Client-side telemetry snapshot
    private boolean formed = false;
    private boolean online = false;
    private SakuraWonderlandTier speedTier = SakuraWonderlandTier.NONE;
    private SakuraWonderlandTier parallelTier = SakuraWonderlandTier.NONE;
    private SakuraWonderlandTier threadTier = SakuraWonderlandTier.NONE;
    private boolean hasUploadUnit = false;
    private boolean catalysisEnabled = false;
    private boolean catalysisActive = false;
    private long weepingRimeStored = 0L;
    private java.math.BigInteger networkEnergyStored = java.math.BigInteger.ZERO;
    private java.math.BigInteger networkEnergyMax = java.math.BigInteger.ZERO;
    private java.math.BigInteger minReservedAe = java.math.BigInteger.ZERO;
    private boolean showVfx = true;
    private int patternUnitCount = 0;
    private int totalPatternCapacity = 0;
    private int storedPatternCount = 0;
    private int validPatternCount = 0;
    private int illegalPatternCount = 0;
    private int activeThreadCount = 0;
    private int craftAccumulator = 0;
    private long totalCraftsCompleted = 0L;
    private long totalSakuraProduced = 0L;
    private String failureMessage = "";
    private String transferModWhitelist = "ae2,extendedae,ae2cs,advanced_ae,megacells";
    private int transferPatternsPerTick = SakuraWonderlandCoreBlockEntity.DEFAULT_TRANSFER_PER_TICK;
    private boolean transferInProgress = false;
    private int transferDone = 0;
    private int transferTotal = 0;
    private List<SyncSakuraWonderlandGuiPayload.TaskEntry> activeTasks = List.of();

    public SakuraWonderlandCoreMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SakuraWonderlandCoreMenu(
            int containerId,
            Inventory playerInventory,
            SakuraWonderlandCoreBlockEntity blockEntity
    ) {
        super(ModMenus.SAKURA_WONDERLAND_CORE.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        // Slot 0: Quick-deposit molecular pattern slot (handled directly in clicked() and quickMoveStack()
        // so validated non-duplicate patterns route straight into the first free Pattern Unit slot)
        addSlot(new Slot(depositContainer, 0, DEPOSIT_SLOT_X, DEPOSIT_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Player inventory (3×9 + 1×9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col,
                    PLAYER_INV_X + col * 18, HOTBAR_Y));
        }

        if (viewer instanceof ServerPlayer sp) {
            forceSyncToPlayer(sp);
        }
    }

    private static SakuraWonderlandCoreBlockEntity resolveBlockEntity(
            Inventory playerInventory, FriendlyByteBuf extraData
    ) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SakuraWonderlandCoreBlockEntity core) {
            return core;
        }
        throw new IllegalStateException("Expected SakuraWonderlandCoreBlockEntity at " + pos);
    }

    public SakuraWonderlandCoreBlockEntity getBlockEntity() {
        return blockEntity;
    }

    /**
     * Handles clicking directly on the Quick-Deposit Pattern Slot (slot 0) with a carried encoded pattern:
     * runs full validation + deduplication with player feedback and routes directly into a free Pattern Unit slot.
     */
    @Override
    public void clicked(int slotId, int button, net.minecraft.world.inventory.ClickType clickType, Player player) {
        if (slotId == 0) {
            ItemStack carried = getCarried();
            if (!carried.isEmpty() && !player.level().isClientSide) {
                var res = blockEntity.tryDepositPatternManual(carried, player);
                if (res == SakuraWonderlandCoreBlockEntity.DepositResult.SUCCESS) {
                    ItemStack remaining = carried.copy();
                    remaining.shrink(1);
                    setCarried(remaining);
                    if (player instanceof ServerPlayer sp) {
                        forceSyncToPlayer(sp);
                    }
                }
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index <= 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        if (!player.level().isClientSide) {
            var res = blockEntity.tryDepositPatternManual(stack, player);
            if (res == SakuraWonderlandCoreBlockEntity.DepositResult.SUCCESS) {
                ItemStack copy = stack.copy();
                stack.shrink(1);
                if (stack.isEmpty()) {
                    slot.setByPlayer(ItemStack.EMPTY);
                } else {
                    slot.setChanged();
                }
                if (player instanceof ServerPlayer sp) {
                    forceSyncToPlayer(sp);
                }
                return copy;
            }
        }
        return ItemStack.EMPTY;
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
        String failStr = blockEntity.getLastFailureReason() != null
                ? blockEntity.getLastFailureReason().getString()
                : "";
        SyncSakuraWonderlandGuiPayload payload = new SyncSakuraWonderlandGuiPayload(
                this.containerId,
                blockEntity.isFormed(),
                blockEntity.isGridOnline(),
                blockEntity.getSpeedTier().rank(),
                blockEntity.getParallelTier().rank(),
                blockEntity.getThreadTier().rank(),
                blockEntity.hasUploadUnit(),
                blockEntity.isCatalysisEnabled(),
                blockEntity.isCatalysisCurrentlyActive(),
                blockEntity.getNetworkWeepingRimeStored(),
                blockEntity.getNetworkEnergyStored().toString(),
                blockEntity.getNetworkEnergyMax().toString(),
                blockEntity.getMinReservedAeEnergy().toString(),
                blockEntity.isShowVfx(),
                blockEntity.getPatternUnitCount(),
                blockEntity.getTotalPatternCapacity(),
                blockEntity.getTotalStoredPatternCount(),
                blockEntity.getValidPatternCount(),
                blockEntity.getIllegalPatternCount(),
                blockEntity.getActiveThreadCount(),
                blockEntity.getCompletedCraftAccumulator(),
                blockEntity.getTotalCraftsCompleted(),
                blockEntity.getTotalSakuraMemorialProduced(),
                failStr,
                blockEntity.getTransferModWhitelist(),
                blockEntity.getTransferPatternsPerTick(),
                blockEntity.isTransferInProgress(),
                blockEntity.getTransferDoneCount(),
                blockEntity.getTransferTotalCount(),
                blockEntity.buildGuiTaskEntries()
        );
        PacketDistributor.sendToPlayer(sp, payload);
    }

    public void applyTelemetry(SyncSakuraWonderlandGuiPayload p) {
        this.formed = p.formed();
        this.online = p.online();
        this.speedTier = SakuraWonderlandTier.byRank(p.speedTierRank());
        this.parallelTier = SakuraWonderlandTier.byRank(p.parallelTierRank());
        this.threadTier = SakuraWonderlandTier.byRank(p.threadTierRank());
        this.hasUploadUnit = p.hasUploadUnit();
        this.catalysisEnabled = p.catalysisEnabled();
        this.catalysisActive = p.catalysisActive();
        this.weepingRimeStored = p.weepingRimeStored();
        this.networkEnergyStored = parseBig(p.networkEnergyStoredStr());
        this.networkEnergyMax = parseBig(p.networkEnergyMaxStr());
        this.minReservedAe = parseBig(p.minReservedAeStr());
        this.showVfx = p.showVfx();
        this.patternUnitCount = p.patternUnitCount();
        this.totalPatternCapacity = p.totalPatternCapacity();
        this.storedPatternCount = p.storedPatternCount();
        this.validPatternCount = p.validPatternCount();
        this.illegalPatternCount = p.illegalPatternCount();
        this.activeThreadCount = p.activeThreadCount();
        this.craftAccumulator = p.craftAccumulator();
        this.totalCraftsCompleted = p.totalCraftsCompleted();
        this.totalSakuraProduced = p.totalSakuraProduced();
        this.failureMessage = p.failureMessage();
        this.transferModWhitelist = p.transferModWhitelist();
        this.transferPatternsPerTick = p.transferPatternsPerTick();
        this.transferInProgress = p.transferInProgress();
        this.transferDone = p.transferDone();
        this.transferTotal = p.transferTotal();
        this.activeTasks = p.activeTasks();
    }

    // ==================== Client Getters ====================

    public boolean isFormed() { return formed; }
    public boolean isOnline() { return online; }
    public SakuraWonderlandTier getSpeedTier() { return speedTier; }
    public SakuraWonderlandTier getParallelTier() { return parallelTier; }
    public SakuraWonderlandTier getThreadTier() { return threadTier; }
    public boolean hasUploadUnit() { return hasUploadUnit; }
    public boolean isCatalysisEnabled() { return catalysisEnabled; }
    public boolean isCatalysisActive() { return catalysisActive; }
    public long getWeepingRimeStored() { return weepingRimeStored; }
    public java.math.BigInteger getNetworkEnergyStored() { return networkEnergyStored; }
    public java.math.BigInteger getNetworkEnergyMax() { return networkEnergyMax; }
    public java.math.BigInteger getMinReservedAe() { return minReservedAe; }
    public boolean isShowVfx() { return showVfx; }
    public boolean isShowCustomModel() { return blockEntity != null && blockEntity.isShowCustomModel(); }
    public int getPatternUnitCount() { return patternUnitCount; }
    public int getTotalPatternCapacity() { return totalPatternCapacity; }
    public int getStoredPatternCount() { return storedPatternCount; }
    public int getValidPatternCount() { return validPatternCount; }
    public int getIllegalPatternCount() { return illegalPatternCount; }
    public int getActiveThreadCount() { return activeThreadCount; }
    public int getCraftAccumulator() { return craftAccumulator; }
    public long getTotalCraftsCompleted() { return totalCraftsCompleted; }
    public long getTotalSakuraProduced() { return totalSakuraProduced; }
    public String getFailureMessage() { return failureMessage; }
    public String getTransferModWhitelist() { return transferModWhitelist; }
    public int getTransferPatternsPerTick() { return transferPatternsPerTick; }
    public boolean isTransferInProgress() { return transferInProgress && transferTotal > 0; }
    public int getTransferDone() { return transferDone; }
    public int getTransferTotal() { return transferTotal; }
    public List<SyncSakuraWonderlandGuiPayload.TaskEntry> getActiveTasks() { return activeTasks; }

    private static java.math.BigInteger parseBig(String raw) {
        if (raw == null || raw.isBlank()) {
            return java.math.BigInteger.ZERO;
        }
        try {
            java.math.BigInteger val = new java.math.BigInteger(raw.trim());
            return val.signum() > 0 ? val : java.math.BigInteger.ZERO;
        } catch (NumberFormatException ignored) {
            return java.math.BigInteger.ZERO;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved() || blockEntity.getLevel() != player.level()) {
            return false;
        }
        if (!blockEntity.getBlockState().is(ModBlocks.SAKURA_WONDERLAND_CORE.get())) {
            return false;
        }
        double maxRange = blockEntity.isFormed() ? 48.0 : 8.0;
        return player.distanceToSqr(
                blockEntity.getBlockPos().getX() + 0.5,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5) <= maxRange * maxRange;
    }
}
