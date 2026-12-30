package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.network.SyncPermafrostPantheonGuiPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;
import java.util.List;

/**
 * Pure telemetry, AE reserve threshold, and VFX-toggle menu for the Permafrost Pantheon Controller.
 */
public class PermafrostPantheonControllerMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 296;
    public static final int GUI_HEIGHT = 236;

    private final PermafrostPantheonControllerBlockEntity blockEntity;
    private final Player viewer;
    private int syncTicker = 0;

    // Client-side telemetry snapshot
    private boolean formed = false;
    private boolean online = false;
    private PermafrostPantheonTier speedTier = PermafrostPantheonTier.NONE;
    private PermafrostPantheonTier parallelTier = PermafrostPantheonTier.NONE;
    private PermafrostPantheonTier threadTier = PermafrostPantheonTier.NONE;
    private int activeThreadCount = 0;
    private String maxThreadsStr = "1";
    private int patternUnitCount = 0;
    private int totalPatternSlots = 0;
    private int moduleUnitCount = 0;
    private BigInteger networkEnergyStored = BigInteger.ZERO;
    private BigInteger networkEnergyMax = BigInteger.ZERO;
    private BigInteger minReservedAe = BigInteger.ZERO;
    private boolean showVfx = true;
    private boolean fullFathomless = false;
    private boolean fullGenesis = false;
    private String failureMessage = "";
    private List<SyncPermafrostPantheonGuiPayload.TaskEntry> activeTasks = List.of();
    private BigInteger byproductCraftAccum = BigInteger.ZERO;
    private int byproductCraftInterval = 32;
    private boolean hasMultiplicationUnit = false;
    private boolean hasLightningMatrixUnit = false;

    public PermafrostPantheonControllerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public PermafrostPantheonControllerMenu(
            int containerId,
            Inventory playerInventory,
            PermafrostPantheonControllerBlockEntity blockEntity
    ) {
        super(ModMenus.PERMAFROST_PANTHEON_CONTROLLER.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        if (viewer instanceof ServerPlayer sp) {
            forceSyncToPlayer(sp);
        }
    }

    private static PermafrostPantheonControllerBlockEntity resolveBlockEntity(
            Inventory playerInventory, FriendlyByteBuf extraData
    ) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof PermafrostPantheonControllerBlockEntity ctrl) {
            return ctrl;
        }
        throw new IllegalStateException("Expected PermafrostPantheonControllerBlockEntity at " + pos);
    }

    public PermafrostPantheonControllerBlockEntity getBlockEntity() {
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
        String failStr = blockEntity.getLastFailureReason() != null
                ? blockEntity.getLastFailureReason().getString()
                : "";
        int patUnits = blockEntity.getPatternUnitCount();
        SyncPermafrostPantheonGuiPayload payload = new SyncPermafrostPantheonGuiPayload(
                this.containerId,
                blockEntity.isFormed(),
                blockEntity.isGridOnline(),
                blockEntity.getSpeedTier().rank(),
                blockEntity.getParallelTier().rank(),
                blockEntity.getThreadTier().rank(),
                blockEntity.getActiveThreadCount(),
                PermafrostPantheonTier.formatThreads(blockEntity.getEffectiveMaxThreads()),
                patUnits,
                patUnits * PermafrostPantheonUnitBlockEntity.PATTERN_SLOTS,
                blockEntity.getModuleUnitCount(),
                blockEntity.getNetworkEnergyStored().toString(),
                blockEntity.getNetworkEnergyMax().toString(),
                blockEntity.getMinReservedAeEnergy().toString(),
                blockEntity.isShowVfx(),
                blockEntity.meetsRequirement(
                        com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT,
                        PermafrostPantheonTier.FATHOMLESS),
                blockEntity.meetsRequirement(
                        com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT,
                        PermafrostPantheonTier.GENESIS),
                failStr,
                blockEntity.buildGuiTaskEntries(),
                blockEntity.getCompletedCraftByproductAccumulator().toString(),
                Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductCraftInterval()),
                blockEntity.hasEffectiveMultiplicationUnit(),
                blockEntity.hasEffectiveLightningMatrixUnit()
        );
        PacketDistributor.sendToPlayer(sp, payload);
    }

    public void applyTelemetry(SyncPermafrostPantheonGuiPayload p) {
        this.formed = p.formed();
        this.online = p.online();
        this.speedTier = PermafrostPantheonTier.byRank(p.speedTierRank());
        this.parallelTier = PermafrostPantheonTier.byRank(p.parallelTierRank());
        this.threadTier = PermafrostPantheonTier.byRank(p.threadTierRank());
        this.activeThreadCount = p.activeThreadCount();
        this.maxThreadsStr = p.maxThreadsStr();
        this.patternUnitCount = p.patternUnitCount();
        this.totalPatternSlots = p.totalPatternSlots();
        this.moduleUnitCount = p.moduleUnitCount();
        this.networkEnergyStored = AstralSpireEnergyFormat.parseSafe(p.networkEnergyStoredStr());
        this.networkEnergyMax = AstralSpireEnergyFormat.parseSafe(p.networkEnergyMaxStr());
        this.minReservedAe = AstralSpireEnergyFormat.parseSafe(p.minReservedAeStr());
        this.showVfx = p.showVfx();
        this.fullFathomless = p.fullFathomless();
        this.fullGenesis = p.fullGenesis();
        this.failureMessage = p.failureMessage();
        this.activeTasks = p.activeTasks();
        this.byproductCraftAccum = AstralSpireEnergyFormat.parseSafe(p.byproductCraftAccumStr());
        this.byproductCraftInterval = Math.max(1, p.byproductCraftInterval());
        this.hasMultiplicationUnit = p.hasMultiplicationUnit();
        this.hasLightningMatrixUnit = p.hasLightningMatrixUnit();
    }

    // ==================== Client Getters ====================

    public boolean isFormed() { return formed; }
    public boolean isOnline() { return online; }
    public PermafrostPantheonTier getSpeedTier() { return speedTier; }
    public PermafrostPantheonTier getParallelTier() { return parallelTier; }
    public PermafrostPantheonTier getThreadTier() { return threadTier; }
    public int getActiveThreadCount() { return activeThreadCount; }
    public String getMaxThreadsStr() { return maxThreadsStr; }
    public int getPatternUnitCount() { return patternUnitCount; }
    public int getTotalPatternSlots() { return totalPatternSlots; }
    public int getModuleUnitCount() { return moduleUnitCount; }
    public BigInteger getNetworkEnergyStored() { return networkEnergyStored; }
    public BigInteger getNetworkEnergyMax() { return networkEnergyMax; }
    public BigInteger getMinReservedAe() { return minReservedAe; }
    public boolean isShowVfx() { return showVfx; }
    public boolean isShowCustomModel() { return blockEntity != null && blockEntity.isShowCustomModel(); }
    public boolean isFullFathomless() { return fullFathomless; }
    public boolean isFullGenesis() { return fullGenesis; }
    public PermafrostPantheonTier getOverallTier() {
        return PermafrostPantheonTier.byRank(
                Math.min(speedTier.rank(), Math.min(parallelTier.rank(), threadTier.rank())));
    }
    public String getFailureMessage() { return failureMessage; }
    public List<SyncPermafrostPantheonGuiPayload.TaskEntry> getActiveTasks() { return activeTasks; }
    public BigInteger getByproductCraftAccum() { return byproductCraftAccum; }
    public int getByproductCraftInterval() { return byproductCraftInterval; }
    public boolean hasMultiplicationUnit() { return hasMultiplicationUnit; }
    public boolean hasLightningMatrixUnit() { return hasLightningMatrixUnit; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved() || blockEntity.getLevel() != player.level()) {
            return false;
        }
        if (!blockEntity.getBlockState().is(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get())) {
            return false;
        }
        double maxRange = blockEntity.isFormed() ? 48.0 : 8.0;
        return player.distanceToSqr(
                blockEntity.getBlockPos().getX() + 0.5,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5) <= maxRange * maxRange;
    }
}
