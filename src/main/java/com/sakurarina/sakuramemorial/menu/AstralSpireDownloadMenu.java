package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import com.sakurarina.sakuramemorial.network.SyncAstralSpireDownloadGuiPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Container menu for configuring the Astral Convergence Spire <b>Download Unit</b> auto-pull rules
 * (coolants T1–T3, solid fuel whitelist, fluid fuel whitelist, chemical fuel whitelist, targets, intervals, and batch sizes).
 */
public class AstralSpireDownloadMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 276;
    public static final int GUI_HEIGHT = 248;
    public static final int PLAYER_INV_X = (GUI_WIDTH - 162) / 2; // 57
    public static final int PLAYER_INV_Y = 166;

    private final AstralSpireControllerBlockEntity blockEntity;
    private final Player viewer;
    private int syncTicker = 0;

    // Client-side synced config snapshot
    private final AstralSpireDownloadConfig configSnapshot = new AstralSpireDownloadConfig();
    private boolean mekLoaded = false;
    private boolean appMekLoaded = false;
    private boolean genesisCoolantDisabled = false;
    private int syncVersion = 0;

    public AstralSpireDownloadMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public AstralSpireDownloadMenu(int containerId, Inventory playerInventory, AstralSpireControllerBlockEntity blockEntity) {
        super(ModMenus.ASTRAL_SPIRE_DOWNLOAD.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        // Player Inventory (27 + 9) so players can pick items/buckets/chemical containers directly for ghost filter slots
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
                syncTicker = 10;
            } else {
                syncTicker--;
            }
        }
    }

    public void forceSyncToPlayer(ServerPlayer sp) {
        AstralSpireDownloadConfig cfg = blockEntity.getDownloadConfig();
        List<ItemStack> solids = new ArrayList<>(AstralSpireDownloadConfig.SOLID_FILTER_SLOTS);
        for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
            solids.add(cfg.getSolidFilter(i));
        }
        PacketDistributor.sendToPlayer(sp, new SyncAstralSpireDownloadGuiPayload(
                this.containerId,
                cfg,
                true,
                true,
                true,
                PhasorChemicalBridge.isMekanismLoaded(),
                PhasorChemicalBridge.isMekanismLoaded(),
                PhasorChemicalBridge.isAppMekLoaded(),
                blockEntity.isGenesisCoolantDisabled(),
                solids
        ));
    }

    public void applySync(SyncAstralSpireDownloadGuiPayload p) {
        this.configSnapshot.copyFrom(p.configSnapshot());
        this.mekLoaded = p.mekLoaded();
        this.appMekLoaded = p.appMekLoaded();
        this.genesisCoolantDisabled = p.genesisCoolantDisabled();
        this.syncVersion++;
    }

    public AstralSpireDownloadConfig getConfig() { return configSnapshot; }
    public boolean isMekLoaded() { return mekLoaded; }
    public boolean isAppMekLoaded() { return appMekLoaded; }
    public boolean isGenesisCoolantDisabled() { return genesisCoolantDisabled; }
    public int getSyncVersion() { return syncVersion; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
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
}
