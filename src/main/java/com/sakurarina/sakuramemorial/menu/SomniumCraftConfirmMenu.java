package com.sakurarina.sakuramemorial.menu;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.ae2.crafting.SomniumCyclePlanner;
import com.sakurarina.sakuramemorial.ae2.crafting.SomniumCyclicPlan;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import com.sakurarina.sakuramemorial.network.SomniumCraftingPayloads;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Container menu for the dedicated <b>Somnium Planisphere Confirm-Order GUI</b> ({@code 330×260}).
 * <p>
 * Dimensions reference Neo ECO AE Extension's {@code eco_craft_confirm.json} layout
 * (GPLv3, {@code https://github.com/DancingSnow0517/NeoECOAEExtension}).
 */
public class SomniumCraftConfirmMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 356;
    public static final int GUI_HEIGHT = 286;

    private final SomniumPlanisphereControllerBlockEntity blockEntity;
    private final Player viewer;
    @Nullable
    private final Runnable returnToOrigin;
    private boolean initialSyncPending = true;

    // Server-side planning state
    @Nullable
    private AEKey targetKey;
    private BigInteger requestedAmount = BigInteger.ONE;
    private boolean allowCycles = true;
    private String searchQuery = "";
    private List<AEKey> filteredCraftables = List.of();
    @Nullable
    private SomniumCyclicPlan currentPlan;
    private String statusMessage = "";

    // Client-side synced snapshot
    private SomniumCraftingPayloads.SyncOrderPayload snapshot;

    public SomniumCraftConfirmMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData), null, 1L, null);
    }

    public SomniumCraftConfirmMenu(
            int containerId,
            Inventory playerInventory,
            SomniumPlanisphereControllerBlockEntity blockEntity,
            @Nullable AEKey initialTarget,
            long initialAmount
    ) {
        this(containerId, playerInventory, blockEntity, initialTarget, initialAmount, null);
    }

    public SomniumCraftConfirmMenu(
            int containerId,
            Inventory playerInventory,
            SomniumPlanisphereControllerBlockEntity blockEntity,
            @Nullable AEKey initialTarget,
            long initialAmount,
            @Nullable Runnable returnToOrigin
    ) {
        super(ModMenus.SOMNIUM_CRAFT_CONFIRM.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;
        this.returnToOrigin = returnToOrigin;
        this.targetKey = initialTarget;
        this.requestedAmount = BigInteger.valueOf(Math.max(1L, initialAmount));

        if (viewer instanceof ServerPlayer) {
            refreshCraftables();
            if (targetKey != null) {
                runPlan();
            }
            // Defer packet send until broadcastChanges() so ClientboundOpenScreenPacket arrives first!
            initialSyncPending = true;
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (initialSyncPending && viewer instanceof ServerPlayer sp) {
            initialSyncPending = false;
            sendSnapshot(sp);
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

    public void handleAction(ServerPlayer sp, SomniumCraftingPayloads.ControlOrderPayload p) {
        switch (p.action()) {
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_SELECT_CRAFTABLE -> {
                int idx = p.indexOrFlag();
                if (idx >= 0 && idx < filteredCraftables.size()) {
                    this.targetKey = filteredCraftables.get(idx);
                    this.requestedAmount = p.resolveAmountBig();
                    this.statusMessage = "";
                    runPlan();
                }
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_AMOUNT -> {
                this.requestedAmount = p.resolveAmountBig();
                this.statusMessage = "";
                if (this.targetKey != null) {
                    runPlan();
                }
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_TOGGLE_CYCLES -> {
                this.allowCycles = !this.allowCycles;
                this.statusMessage = "";
                if (this.targetKey != null) {
                    runPlan();
                }
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_REPLAN -> {
                this.statusMessage = "";
                refreshCraftables();
                if (this.targetKey != null) {
                    runPlan();
                }
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_SEARCH -> {
                this.searchQuery = p.searchQuery() == null ? "" : p.searchQuery().trim();
                refreshCraftables();
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_START_JOB -> {
                BigInteger requested = p.resolveAmountBig();
                if (!requested.equals(this.requestedAmount)) {
                    this.requestedAmount = requested;
                    this.currentPlan = null;
                }
                if (this.currentPlan == null && this.targetKey != null) {
                    runPlan();
                }
                if (this.currentPlan == null || this.currentPlan.simulation()) {
                    this.statusMessage = Component.translatable("gui.sakuramemorial.planisphere.confirm.err_missing").getString();
                    sendSnapshot(sp);
                    return;
                }
                IGrid grid = blockEntity.getMainNode().getGrid();
                if (grid == null) {
                    this.statusMessage = Component.translatable("gui.sakuramemorial.planisphere.confirm.err_offline").getString();
                    sendSnapshot(sp);
                    return;
                }
                ICraftingSubmitResult res = blockEntity.submitCraftingJob(
                        grid, this.currentPlan, IActionSource.ofPlayer(sp), null);
                if (res.successful()) {
                    if (returnToOrigin != null) {
                        returnToOrigin.run();
                    } else {
                        sp.openMenu(blockEntity, blockEntity.getBlockPos());
                    }
                    return;
                } else {
                    this.statusMessage = res.errorDetail() != null
                            ? res.errorDetail().toString()
                            : (res.errorCode() != null ? res.errorCode().name() : "FAILED");
                }
            }
            case SomniumCraftingPayloads.ControlOrderPayload.ACTION_BACK_TO_STATUS -> {
                if (returnToOrigin != null) {
                    returnToOrigin.run();
                } else {
                    sp.openMenu(blockEntity, blockEntity.getBlockPos());
                }
                return;
            }
            default -> {
            }
        }
        sendSnapshot(sp);
    }

    private void refreshCraftables() {
        IGrid grid = blockEntity.getMainNode().getGrid();
        if (grid == null) {
            this.filteredCraftables = List.of();
            return;
        }
        String q = searchQuery.toLowerCase(Locale.ROOT);
        List<AEKey> list = new ArrayList<>();
        for (AEKey key : grid.getCraftingService().getCraftables(k -> true)) {
            if (q.isEmpty() || key.getDisplayName().getString().toLowerCase(Locale.ROOT).contains(q)) {
                list.add(key);
            }
        }
        list.sort(Comparator.comparing(k -> k.getDisplayName().getString()));
        this.filteredCraftables = list.size() > 96 ? list.subList(0, 96) : list;
    }

    private void runPlan() {
        IGrid grid = blockEntity.getMainNode().getGrid();
        if (grid == null || targetKey == null) {
            this.currentPlan = null;
            return;
        }
        this.currentPlan = SomniumCyclePlanner.planBig(
                grid, targetKey, requestedAmount, allowCycles, blockEntity.getIgnoreComponentWhitelist());
    }

    private void sendSnapshot(ServerPlayer sp) {
        List<SomniumCraftingPayloads.SyncOrderPayload.ReportRow> report = new ArrayList<>();
        List<SomniumCraftingPayloads.SyncOrderPayload.CycleRow> cycles = new ArrayList<>();
        boolean cyclic = false;
        boolean zeroDelta = false;
        boolean sim = true;
        long bytes = 0L;
        BigInteger bytesBig = BigInteger.ZERO;
        BigInteger deliveredBig = requestedAmount;

        if (currentPlan != null) {
            cyclic = currentPlan.cyclic();
            zeroDelta = currentPlan.zeroDeltaCycle();
            sim = currentPlan.simulation();
            bytes = currentPlan.bytes();
            bytesBig = currentPlan.exactBytes() != null ? currentPlan.exactBytes() : BigInteger.valueOf(bytes);
            deliveredBig = currentPlan.exactTargetAmount() != null
                    ? currentPlan.exactTargetAmount()
                    : (currentPlan.finalOutput() != null ? BigInteger.valueOf(currentPlan.finalOutput().amount()) : requestedAmount);

            Map<AEKey, BigInteger> craftTotalsBig = new LinkedHashMap<>();
            if (currentPlan.exactPatternTimes() != null && !currentPlan.exactPatternTimes().isEmpty()) {
                for (var e : currentPlan.exactPatternTimes().entrySet()) {
                    IPatternDetails pat = e.getKey();
                    BigInteger runs = e.getValue();
                    for (GenericStack out : pat.getOutputs()) {
                        if (out != null && out.what() != null && out.amount() > 0L) {
                            craftTotalsBig.merge(out.what(), BigInteger.valueOf(out.amount()).multiply(runs), BigInteger::add);
                        }
                    }
                }
            } else {
                for (var e : currentPlan.patternTimes().entrySet()) {
                    IPatternDetails pat = e.getKey();
                    BigInteger runs = BigInteger.valueOf(Math.max(0L, e.getValue()));
                    for (GenericStack out : pat.getOutputs()) {
                        if (out != null && out.what() != null && out.amount() > 0L) {
                            craftTotalsBig.merge(out.what(), BigInteger.valueOf(out.amount()).multiply(runs), BigInteger::add);
                        }
                    }
                }
            }

            java.util.Set<AEKey> keys = new java.util.LinkedHashSet<>();
            if (currentPlan.exactMissingItems() != null) keys.addAll(currentPlan.exactMissingItems().keySet());
            for (var e : currentPlan.missingItems()) keys.add(e.getKey());
            keys.addAll(craftTotalsBig.keySet());
            if (currentPlan.exactUsedItems() != null) keys.addAll(currentPlan.exactUsedItems().keySet());
            for (var e : currentPlan.usedItems()) keys.add(e.getKey());

            IGrid liveGrid = blockEntity.getMainNode().getGrid();
            KeyCounter liveStock = liveGrid != null
                    ? liveGrid.getStorageService().getInventory().getAvailableStacks()
                    : null;

            int cap = 0;
            for (AEKey k : keys) {
                if (cap++ >= 128) break;
                BigInteger usedBig = (currentPlan.exactUsedItems() != null && currentPlan.exactUsedItems().containsKey(k))
                        ? currentPlan.exactUsedItems().get(k)
                        : BigInteger.valueOf(currentPlan.usedItems().get(k));
                BigInteger craftBig = craftTotalsBig.getOrDefault(k, BigInteger.ZERO);
                BigInteger missBig = (currentPlan.exactMissingItems() != null && currentPlan.exactMissingItems().containsKey(k))
                        ? currentPlan.exactMissingItems().get(k)
                        : BigInteger.valueOf(currentPlan.missingItems().get(k));
                boolean isInf = liveStock != null && InfiniteSupplyHelper.isInfiniteAmount(liveStock.get(k));
                long storedDisplay = isInf
                        ? InfiniteSupplyHelper.INFINITE_SENTINEL
                        : com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.clampToPositiveLong(usedBig);
                String storedBigStr = isInf ? Long.toString(InfiniteSupplyHelper.INFINITE_SENTINEL) : usedBig.toString();
                report.add(new SomniumCraftingPayloads.SyncOrderPayload.ReportRow(
                        k,
                        PermafrostPantheonRecipeResolver.iconForKey(k),
                        k.getDisplayName().getString(),
                        storedDisplay,
                        com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.clampToPositiveLong(craftBig),
                        com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.clampToPositiveLong(missBig),
                        storedBigStr,
                        craftBig.toString(),
                        missBig.toString()
                ));
            }
            report.sort((a, b) -> {
                int c = Long.compare(b.missing(), a.missing());
                if (c != 0) return c;
                return Long.compare(b.craft(), a.craft());
            });

            for (SomniumCyclicPlan.CycleSummary cs : currentPlan.cycles()) {
                StringBuilder chainStr = new StringBuilder();
                for (int i = 0; i < cs.chainKeys().size(); i++) {
                    if (i > 0) chainStr.append(" → ");
                    String nm = cs.chainKeys().get(i).getDisplayName().getString();
                    if (nm.length() > 10) nm = nm.substring(0, 9) + "…";
                    chainStr.append(nm);
                }
                cycles.add(new SomniumCraftingPayloads.SyncOrderPayload.CycleRow(
                        cs.anchorKey(),
                        PermafrostPantheonRecipeResolver.iconForKey(cs.anchorKey()),
                        cs.anchorKey().getDisplayName().getString(),
                        cs.seedRequired(),
                        cs.loopCount(),
                        cs.netDeltaPerLoop(),
                        cs.stepCount(),
                        cs.zeroDelta(),
                        chainStr.toString()
                ));
            }
        }

        List<SomniumCraftingPayloads.SyncOrderPayload.CraftableRow> craftableRows =
                new ArrayList<>(filteredCraftables.size());
        for (int i = 0; i < filteredCraftables.size(); i++) {
            AEKey k = filteredCraftables.get(i);
            craftableRows.add(new SomniumCraftingPayloads.SyncOrderPayload.CraftableRow(
                    i,
                    k,
                    PermafrostPantheonRecipeResolver.iconForKey(k),
                    k.getDisplayName().getString()
            ));
        }

        PacketDistributor.sendToPlayer(sp, new SomniumCraftingPayloads.SyncOrderPayload(
                this.containerId,
                targetKey != null,
                targetKey != null ? PermafrostPantheonRecipeResolver.iconForKey(targetKey) : ItemStack.EMPTY,
                targetKey != null ? targetKey.getDisplayName().getString() : "",
                com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.clampToPositiveLong(requestedAmount),
                com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.clampToPositiveLong(deliveredBig),
                allowCycles,
                cyclic,
                zeroDelta,
                sim,
                bytes,
                blockEntity.getAvailableStorageBytes(),
                blockEntity.isInfiniteStorage(),
                blockEntity.isGenesisStorage(),
                blockEntity.getParallelTier().rank(),
                statusMessage,
                report,
                cycles,
                craftableRows,
                requestedAmount.toString(),
                deliveredBig.toString(),
                bytesBig.toString()
        ));
    }

    public void applySnapshot(SomniumCraftingPayloads.SyncOrderPayload s) {
        this.snapshot = s;
    }

    @Nullable
    public SomniumCraftingPayloads.SyncOrderPayload getSnapshot() {
        return snapshot;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved()) {
            return false;
        }
        // Remote terminal ordering can be far away from the Planisphere Controller when formed & online;
        // also keep local access within 8 blocks alive across brief power flickers.
        if (blockEntity.isFormed() && blockEntity.isGridOnline()) {
            return true;
        }
        return player.level() == blockEntity.getLevel()
                && player.distanceToSqr(
                        blockEntity.getBlockPos().getX() + 0.5,
                        blockEntity.getBlockPos().getY() + 0.5,
                        blockEntity.getBlockPos().getZ() + 0.5) <= 64.0;
    }
}
