package com.sakurarina.sakuramemorial.menu;

import appeng.api.config.CpuSelectionMode;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.network.ControlSomniumPlanispherePayload;
import com.sakurarina.sakuramemorial.network.SyncSomniumPlanisphereGuiPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

/**
 * Enlarged telemetry &amp; live sub-CPU status menu for the <b>Somnium Planisphere Core</b>.
 * <p>
 * Dimensions ({@code 427×226}) reference Neo ECO AE Extension's {@code computation_status}
 * layout (GPLv3, {@code https://github.com/DancingSnow0517/NeoECOAEExtension}).
 */
public class SomniumPlanisphereControllerMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 427;
    public static final int GUI_HEIGHT = 226;

    private final SomniumPlanisphereControllerBlockEntity blockEntity;
    private final Player viewer;
    private int syncTicker = 0;
    private UUID serverSelectedSubId = ControlSomniumPlanispherePayload.EMPTY_UUID;

    // Client-side telemetry snapshot
    private boolean formed = false;
    private boolean online = false;
    private BigInteger totalStorageBytes = BigInteger.ZERO;
    private BigInteger usedStorageBytes = BigInteger.ZERO;
    private boolean infiniteStorage = false;
    private boolean genesisStorage = false;
    private SomniumPlanisphereTier highestStorageTier = SomniumPlanisphereTier.NONE;
    private int storageUnitCount = 0;
    private SomniumPlanisphereTier parallelTier = SomniumPlanisphereTier.NONE;
    private boolean unlimitedThreads = false;
    private int activeSubCpuCount = 0;
    private double powerUsageAePerTick = 0.0;
    private CpuSelectionMode selectionMode = CpuSelectionMode.ANY;
    private boolean showVfx = true;
    private String failureMessage = "";
    private List<SyncSomniumPlanisphereGuiPayload.SubCpuEntry> subCpus = List.of();
    private UUID selectedSubId = ControlSomniumPlanispherePayload.EMPTY_UUID;
    private List<SyncSomniumPlanisphereGuiPayload.StatusItemEntry> selectedStatusItems = List.of();
    private BigInteger byproductDispatchAccum = BigInteger.ZERO;
    private int byproductDispatchInterval = 64;

    public SomniumPlanisphereControllerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SomniumPlanisphereControllerMenu(
            int containerId,
            Inventory playerInventory,
            SomniumPlanisphereControllerBlockEntity blockEntity
    ) {
        super(ModMenus.SOMNIUM_PLANISPHERE_CONTROLLER.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        if (viewer instanceof ServerPlayer sp) {
            forceSyncToPlayer(sp);
        }
    }

    private static SomniumPlanisphereControllerBlockEntity resolveBlockEntity(
            Inventory playerInventory, FriendlyByteBuf extraData
    ) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SomniumPlanisphereControllerBlockEntity ctrl) {
            return ctrl;
        }
        throw new IllegalStateException("Expected SomniumPlanisphereControllerBlockEntity at " + pos);
    }

    public SomniumPlanisphereControllerBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public void setSelectedSubId(UUID subId) {
        this.serverSelectedSubId = subId != null ? subId : ControlSomniumPlanispherePayload.EMPTY_UUID;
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
        var subList = blockEntity.buildGuiSubCpuEntries();
        boolean selStillAlive = !serverSelectedSubId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID)
                && subList.stream().anyMatch(e -> e.subId().equals(serverSelectedSubId));
        if (!selStillAlive) {
            serverSelectedSubId = ControlSomniumPlanispherePayload.EMPTY_UUID;
        }
        var statusItems = blockEntity.buildStatusItemEntries(serverSelectedSubId);

        String failStr = blockEntity.getLastFailureReason() != null
                ? blockEntity.getLastFailureReason().getString()
                : "";
        SyncSomniumPlanisphereGuiPayload payload = new SyncSomniumPlanisphereGuiPayload(
                this.containerId,
                blockEntity.isFormed(),
                blockEntity.isGridOnline(),
                blockEntity.getTotalStorageBytesBig().toString(),
                blockEntity.getUsedStorageBytesBig().toString(),
                blockEntity.isInfiniteStorage(),
                blockEntity.isGenesisStorage(),
                blockEntity.getHighestStorageTier().rank(),
                blockEntity.getStorageUnitCount(),
                blockEntity.getParallelTier().rank(),
                blockEntity.hasUnlimitedThreads(),
                blockEntity.getActiveSubCpuCount(),
                blockEntity.getCurrentPowerUsage(),
                blockEntity.getCpuSelectionMode().ordinal(),
                blockEntity.isShowVfx(),
                failStr,
                subList,
                serverSelectedSubId,
                statusItems,
                blockEntity.getDispatchedBatchAccumulator().toString(),
                Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductDispatchInterval())
        );
        PacketDistributor.sendToPlayer(sp, payload);
    }

    public void applyTelemetry(SyncSomniumPlanisphereGuiPayload p) {
        this.formed = p.formed();
        this.online = p.online();
        this.totalStorageBytes = AstralSpireEnergyFormat.parseSafe(p.totalStorageBytesStr());
        this.usedStorageBytes = AstralSpireEnergyFormat.parseSafe(p.usedStorageBytesStr());
        this.infiniteStorage = p.infiniteStorage();
        this.genesisStorage = p.genesisStorage();
        this.highestStorageTier = SomniumPlanisphereTier.byRank(p.highestStorageTierRank());
        this.storageUnitCount = p.storageUnitCount();
        this.parallelTier = SomniumPlanisphereTier.byRank(p.parallelTierRank());
        this.unlimitedThreads = p.unlimitedThreads();
        this.activeSubCpuCount = p.activeSubCpuCount();
        this.powerUsageAePerTick = p.powerUsageAePerTick();
        CpuSelectionMode[] modes = CpuSelectionMode.values();
        int idx = p.selectionModeOrdinal();
        this.selectionMode = (idx >= 0 && idx < modes.length) ? modes[idx] : CpuSelectionMode.ANY;
        this.showVfx = p.showVfx();
        this.failureMessage = p.failureMessage();
        this.subCpus = p.subCpus();
        this.selectedSubId = p.selectedSubId();
        this.selectedStatusItems = p.selectedStatusItems();
        this.byproductDispatchAccum = AstralSpireEnergyFormat.parseSafe(p.byproductDispatchAccumStr());
        this.byproductDispatchInterval = Math.max(1, p.byproductDispatchInterval());
    }

    // ==================== Client Getters ====================

    public boolean isFormed() { return formed; }
    public boolean isOnline() { return online; }
    public BigInteger getTotalStorageBytesBig() { return totalStorageBytes; }
    public BigInteger getUsedStorageBytesBig() { return usedStorageBytes; }
    public BigInteger getAvailableStorageBytesBig() {
        if (genesisStorage) return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        if (infiniteStorage) return GenesisTierHelper.LONG_MAX_BIG;
        return totalStorageBytes.subtract(usedStorageBytes).max(BigInteger.ZERO);
    }
    public long getTotalStorageBytes() { return GenesisTierHelper.clampToPositiveLong(totalStorageBytes); }
    public long getUsedStorageBytes() { return GenesisTierHelper.clampToPositiveLong(usedStorageBytes); }
    public long getAvailableStorageBytes() {
        return GenesisTierHelper.clampToPositiveLong(getAvailableStorageBytesBig());
    }
    public boolean isInfiniteStorage() { return infiniteStorage; }
    public boolean isGenesisStorage() { return genesisStorage; }
    public SomniumPlanisphereTier getHighestStorageTier() { return highestStorageTier; }
    public int getStorageUnitCount() { return storageUnitCount; }
    public SomniumPlanisphereTier getParallelTier() { return parallelTier; }
    public boolean hasUnlimitedThreads() { return unlimitedThreads; }
    public int getActiveSubCpuCount() { return activeSubCpuCount; }
    public double getPowerUsageAePerTick() { return powerUsageAePerTick; }
    public CpuSelectionMode getSelectionMode() { return selectionMode; }
    public boolean isShowVfx() { return showVfx; }
    public boolean isShowCustomModel() { return blockEntity != null && blockEntity.isShowCustomModel(); }
    public String getFailureMessage() { return failureMessage; }
    public List<SyncSomniumPlanisphereGuiPayload.SubCpuEntry> getSubCpus() { return subCpus; }
    public UUID getSelectedSubId() { return selectedSubId; }
    public List<SyncSomniumPlanisphereGuiPayload.StatusItemEntry> getSelectedStatusItems() { return selectedStatusItems; }
    public BigInteger getByproductDispatchAccum() { return byproductDispatchAccum; }
    public int getByproductDispatchInterval() { return byproductDispatchInterval; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved()) {
            return false;
        }
        // Allow viewing Crafting Status from remote terminals when formed & online,
        // and allow local access within 8 blocks even when unformed/offline so diagnostics stay visible.
        if (blockEntity.isFormed() && blockEntity.isGridOnline()) {
            return true;
        }
        double maxRange = blockEntity.isFormed() ? 48.0 : 8.0;
        return player.level() == blockEntity.getLevel()
                && player.distanceToSqr(
                        blockEntity.getBlockPos().getX() + 0.5,
                        blockEntity.getBlockPos().getY() + 0.5,
                        blockEntity.getBlockPos().getZ() + 0.5) <= maxRange * maxRange;
    }
}
