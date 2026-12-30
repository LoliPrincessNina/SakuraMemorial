package com.sakurarina.sakuramemorial.ae2.crafting;

import appeng.api.config.Actionable;
import appeng.api.config.CpuSelectionMode;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.features.IPlayerRegistry;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CraftingJobStatus;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.core.network.ClientboundPacket;
import appeng.core.network.clientbound.CraftingJobStatusPacket;
import appeng.crafting.CraftingLink;
import appeng.crafting.execution.CraftingCpuHelper;
import appeng.crafting.execution.CraftingSubmitResult;
import appeng.crafting.inv.ListCraftingInventory;
import appeng.hooks.ticking.TickHandler;
import appeng.me.service.CraftingService;
import appeng.menu.me.common.IncrementalUpdateHelper;
import appeng.menu.me.crafting.CraftingStatus;
import appeng.menu.me.crafting.CraftingStatusEntry;
import com.google.common.collect.ImmutableList;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Dynamically-split sub-CPU created by {@link SomniumPlanisphereControllerBlockEntity} for a single crafting order.
 * <ul>
 *   <li>Storage capacity equals the exact {@code X} bytes required by its assigned crafting plan.</li>
 *   <li>Co-Processor parallelism is dynamically inherited from its parent planisphere controller (overflow-safe up to {@link Long#MAX_VALUE}).</li>
 *   <li>Upon completion or cancellation and full inventory drain back to ME storage, notifies its controller for immediate disposal and byte refund.</li>
 * </ul>
 */
public final class SomniumSubCraftingCpu implements ISomniumCraftingCpu {

    private static final class TaskProgress {
        BigInteger value = BigInteger.ZERO;
    }

    /** Self-contained clone of AE2's ElapsedTimeTracker without package-private method restrictions. */
    private static final class TimeTracker {
        private long lastTime = System.nanoTime();
        private long elapsedTime = 0L;
        private final Reference2LongMap<AEKeyType> startedWork = new Reference2LongOpenHashMap<>(AEKeyTypes.getAll().size());
        private final Reference2LongMap<AEKeyType> completedWork = new Reference2LongOpenHashMap<>(AEKeyTypes.getAll().size());

        TimeTracker() {
        }

        TimeTracker(CompoundTag tag) {
            this.elapsedTime = tag.getLong("elapsedTime");
            readMap(tag.getCompound("startedWork"), startedWork);
            readMap(tag.getCompound("completedWork"), completedWork);
        }

        CompoundTag writeToNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putLong("elapsedTime", elapsedTime);
            tag.put("startedWork", writeMap(startedWork));
            tag.put("completedWork", writeMap(completedWork));
            return tag;
        }

        private static void readMap(CompoundTag tag, Reference2LongMap<AEKeyType> out) {
            for (var type : AEKeyTypes.getAll()) {
                long v = tag.getLong(type.getId().toString());
                if (v > 0L) {
                    out.put(type, v);
                }
            }
        }

        private static CompoundTag writeMap(Reference2LongMap<AEKeyType> in) {
            CompoundTag tag = new CompoundTag();
            for (var entry : in.reference2LongEntrySet()) {
                tag.putLong(entry.getKey().getId().toString(), entry.getLongValue());
            }
            return tag;
        }

        private void updateTime() {
            long now = System.nanoTime();
            this.elapsedTime += Math.max(0L, now - this.lastTime);
            this.lastTime = now;
        }

        private static long satAdd(long a, long b) {
            long r = a + b;
            return r < 0L ? Long.MAX_VALUE : r;
        }

        void addMaxItems(long diff, AEKeyType type) {
            if (diff <= 0L) return;
            updateTime();
            startedWork.merge(type, diff, TimeTracker::satAdd);
        }

        void decrementItems(long diff, AEKeyType type) {
            if (diff <= 0L) return;
            updateTime();
            completedWork.merge(type, diff, TimeTracker::satAdd);
        }

        long getElapsedTime() {
            boolean allDone = true;
            for (var type : AEKeyTypes.getAll()) {
                if (completedWork.getLong(type) < startedWork.getLong(type)) {
                    allDone = false;
                    break;
                }
            }
            return allDone ? this.elapsedTime : (this.elapsedTime + Math.max(0L, System.nanoTime() - this.lastTime));
        }

        float getProgress() {
            double started = 0.0;
            double completed = 0.0;
            for (var type : AEKeyTypes.getAll()) {
                double unit = Math.max(1.0, type.getAmountPerUnit());
                started += startedWork.getLong(type) / unit;
                completed += completedWork.getLong(type) / unit;
            }
            if (started <= 0.0) {
                return 0.0F;
            }
            return Mth.clamp((float) (completed / started), 0.0F, 1.0F);
        }

        long getStartItemCount() {
            return Integer.MAX_VALUE;
        }

        long getRemainingItemCount() {
            return (long) (Integer.MAX_VALUE - (double) getProgress() * Integer.MAX_VALUE);
        }
    }

    private final SomniumPlanisphereControllerBlockEntity controller;
    private final UUID subId;
    private final long allocatedBytes;
    private final BigInteger allocatedBytesBig;
    private final boolean deductedFromMain;

    private final ListCraftingInventory inventory = new ListCraftingInventory(this::postChange);
    private final long[] usedOps = new long[3];
    private final Set<Consumer<AEKey>> listeners = new HashSet<>();

    private boolean hasActiveJob = false;
    private boolean cyclicJob = false;
    private long remainingFinalInputNeed = 0L;
    @Nullable
    private CraftingLink link = null;
    private final ListCraftingInventory waitingFor = new ListCraftingInventory(this::postChange);
    private final Map<AEKey, BigInteger> waitingForBig = new HashMap<>();
    private final Map<AEKey, BigInteger> bigInventory = new HashMap<>();
    private final Set<AEKey> infiniteFundedKeys = new HashSet<>();
    private final Map<AEKey, Long> ignoreNbtWaiting = new HashMap<>();
    private final Map<IPatternDetails, TaskProgress> tasks = new HashMap<>();
    private TimeTracker timeTracker = new TimeTracker();
    @Nullable
    private GenericStack finalOutput = null;
    private long remainingAmount = 0L;
    private BigInteger targetAmountBig = BigInteger.ZERO;
    private BigInteger remainingAmountBig = BigInteger.ZERO;
    @Nullable
    private Integer playerId = null;
    private boolean suspended = false;
    private boolean cantStoreItems = false;
    private long lastModifiedOnTick = TickHandler.instance().getCurrentTick();

    public SomniumSubCraftingCpu(
            SomniumPlanisphereControllerBlockEntity controller,
            UUID subId,
            long allocatedBytes,
            boolean deductedFromMain
    ) {
        this(controller, subId, BigInteger.valueOf(Math.max(0L, allocatedBytes)), deductedFromMain);
    }

    public SomniumSubCraftingCpu(
            SomniumPlanisphereControllerBlockEntity controller,
            UUID subId,
            BigInteger allocatedBytesBig,
            boolean deductedFromMain
    ) {
        this.controller = controller;
        this.subId = subId;
        this.allocatedBytesBig = (allocatedBytesBig != null && allocatedBytesBig.signum() > 0)
                ? allocatedBytesBig : BigInteger.ZERO;
        this.allocatedBytes = GenesisTierHelper.clampToPositiveLong(this.allocatedBytesBig);
        this.deductedFromMain = deductedFromMain;
    }

    public UUID getSubId() {
        return subId;
    }

    public long getAllocatedBytes() {
        return allocatedBytes;
    }

    public BigInteger getAllocatedBytesBig() {
        return allocatedBytesBig;
    }

    public BigInteger getTargetAmountBig() {
        return targetAmountBig;
    }

    public BigInteger getRemainingAmountBig() {
        return remainingAmountBig;
    }

    public boolean isDeductedFromMain() {
        return deductedFromMain;
    }

    public SomniumPlanisphereControllerBlockEntity getController() {
        return controller;
    }

    public boolean isReadyForDisposal() {
        return !hasActiveJob && inventory.list.isEmpty();
    }

    public long getLastModifiedOnTick() {
        return lastModifiedOnTick;
    }

    @Nullable
    public ICraftingLink getLastLink() {
        return hasActiveJob ? link : null;
    }

    @Nullable
    public GenericStack getFinalJobOutput() {
        return hasActiveJob ? finalOutput : null;
    }

    public long getRemainingAmount() {
        return remainingAmount;
    }

    public float getProgressFraction() {
        if (!hasActiveJob) {
            return 1.0F;
        }
        if (targetAmountBig.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0 && targetAmountBig.signum() > 0) {
            BigInteger done = targetAmountBig.subtract(remainingAmountBig).max(BigInteger.ZERO);
            double ratio = done.doubleValue() / targetAmountBig.doubleValue();
            if (Double.isFinite(ratio)) {
                return Mth.clamp((float) ratio, 0.0F, 1.0F);
            }
        }
        return timeTracker.getProgress();
    }

    // ==================== ICraftingCPU / ISomniumCraftingCpu ====================

    @Override
    public boolean isActive() {
        return controller.isFormed() && controller.isGridOnline();
    }

    @Override
    public boolean isMainCpu() {
        return false;
    }

    @Override
    public boolean isBusy() {
        // Dynamically-split sub-CPUs are dedicated to their single job until disposed.
        return true;
    }

    @Nullable
    @Override
    public CraftingJobStatus getJobStatus() {
        if (!hasActiveJob || finalOutput == null) {
            return null;
        }
        long startItems = timeTracker.getStartItemCount();
        long progress = Math.max(0L, startItems - timeTracker.getRemainingItemCount());
        return new CraftingJobStatus(finalOutput, startItems, progress, timeTracker.getElapsedTime());
    }

    @Override
    public void cancelJob() {
        if (!hasActiveJob) {
            storeItems();
            if (isReadyForDisposal()) {
                controller.onSubCpuDisposed(this);
            }
            return;
        }
        finishJob(false);
    }

    @Override
    public long getAvailableStorage() {
        return allocatedBytes;
    }

    @Override
    public int getCoProcessors() {
        return (int) Math.min(Integer.MAX_VALUE, controller.getEffectiveParallel());
    }

    @Override
    public long getCoProcessorsLong() {
        return controller.getEffectiveParallel();
    }

    @Override
    public java.math.BigInteger getCoProcessorsBig() {
        return controller.getEffectiveParallelBig();
    }

    @Nullable
    @Override
    public Component getName() {
        return controller.getCpuDisplayName();
    }

    @Override
    public CpuSelectionMode getSelectionMode() {
        return controller.getCpuSelectionMode();
    }

    @Override
    public boolean canBeAutoSelectedFor(IActionSource source) {
        return false;
    }

    @Override
    public boolean isPreferredFor(IActionSource source) {
        return false;
    }

    @Override
    public boolean isJobSuspended() {
        return hasActiveJob && suspended;
    }

    @Override
    public void setJobSuspended(boolean suspended) {
        if (hasActiveJob && this.suspended != suspended) {
            this.suspended = suspended;
            this.lastModifiedOnTick = TickHandler.instance().getCurrentTick();
            controller.setChanged();
        }
    }

    @Override
    public boolean isCantStoreItems() {
        return cantStoreItems;
    }

    @Override
    public void addListener(Consumer<AEKey> listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Consumer<AEKey> listener) {
        listeners.remove(listener);
    }

    @Override
    public void getAllItems(KeyCounter out) {
        out.addAll(this.inventory.list);
        if (hasActiveJob) {
            out.addAll(this.waitingFor.list);
            for (var entry : this.tasks.entrySet()) {
                for (var output : entry.getKey().getOutputs()) {
                    out.add(output.what(), safeMul(output.amount(),
                            GenesisTierHelper.clampToPositiveLong(entry.getValue().value)));
                }
            }
        }
    }

    @Override
    public CraftingStatus buildCraftingStatus(IncrementalUpdateHelper changes) {
        boolean full = changes.isFullUpdate();
        ImmutableList.Builder<CraftingStatusEntry> entries = ImmutableList.builder();
        for (var what : changes) {
            long storedCount = getStored(what);
            long activeCount = getWaitingFor(what);
            long pendingCount = getPendingOutputs(what);

            AEKey sentStack = (!full && changes.getSerial(what) != null) ? null : what;
            CraftingStatusEntry entry = new CraftingStatusEntry(
                    changes.getOrAssignSerial(what),
                    sentStack,
                    storedCount,
                    activeCount,
                    pendingCount
            );
            entries.add(entry);
            if (entry.isDeleted()) {
                changes.removeSerial(what);
            }
        }
        return new CraftingStatus(
                full,
                timeTracker.getElapsedTime(),
                timeTracker.getRemainingItemCount(),
                timeTracker.getStartItemCount(),
                entries.build(),
                isJobSuspended()
        );
    }

    // ==================== Crafting Job Lifecycle ====================

    @Override
    public ICraftingSubmitResult submitJob(
            IGrid grid,
            ICraftingPlan plan,
            IActionSource src,
            @Nullable ICraftingRequester requester
    ) {
        if (hasActiveJob) {
            return CraftingSubmitResult.CPU_BUSY;
        }
        if (!isActive()) {
            return CraftingSubmitResult.CPU_OFFLINE;
        }
        if (!controller.isGenesisStorage() && plan.bytes() > allocatedBytes) {
            return CraftingSubmitResult.CPU_TOO_SMALL;
        }

        Set<Item> ignoreWhitelist = controller.getIgnoreComponentWhitelist();
        this.bigInventory.clear();
        this.infiniteFundedKeys.clear();
        GenericStack missingIngredient = (plan instanceof SomniumCyclicPlan scp)
                ? tryExtractInitialItemsBig(scp, grid, inventory, bigInventory, infiniteFundedKeys, src, ignoreWhitelist)
                : (ignoreWhitelist.isEmpty()
                        ? CraftingCpuHelper.tryExtractInitialItems(plan, grid, inventory, src)
                        : tryExtractInitialItemsWithIgnoreWhitelist(plan, grid, inventory, src, ignoreWhitelist));
        if (missingIngredient != null) {
            this.bigInventory.clear();
            this.infiniteFundedKeys.clear();
            return CraftingSubmitResult.missingIngredient(missingIngredient);
        }

        Integer pid = src.player()
                .map(p -> p instanceof ServerPlayer sp ? IPlayerRegistry.getPlayerId(sp) : null)
                .orElse(null);
        UUID craftId = UUID.randomUUID();
        CraftingLink linkCpu = new CraftingLink(
                CraftingCpuHelper.generateLinkData(craftId, requester == null, false),
                this
        );

        this.link = linkCpu;
        this.playerId = pid;
        this.finalOutput = plan.finalOutput();
        this.targetAmountBig = (plan instanceof SomniumCyclicPlan scp && scp.exactTargetAmount() != null
                && scp.exactTargetAmount().signum() > 0)
                ? scp.exactTargetAmount()
                : BigInteger.valueOf(Math.max(1L, this.finalOutput.amount()));
        this.remainingAmountBig = this.targetAmountBig;
        this.remainingAmount = GenesisTierHelper.clampToPositiveLong(this.remainingAmountBig);
        this.waitingFor.clear();
        this.waitingForBig.clear();
        this.ignoreNbtWaiting.clear();
        this.tasks.clear();
        this.timeTracker = new TimeTracker();
        this.suspended = false;
        this.cyclicJob = plan instanceof SomniumCyclicPlan scp && scp.cyclic();
        this.remainingFinalInputNeed = 0L;

        for (var entry : plan.emittedItems()) {
            this.waitingFor.insert(entry.getKey(), entry.getLongValue(), Actionable.MODULATE);
            this.waitingForBig.merge(entry.getKey(), BigInteger.valueOf(entry.getLongValue()), BigInteger::add);
            this.timeTracker.addMaxItems(entry.getLongValue(), entry.getKey().getType());
        }
        if (plan instanceof SomniumCyclicPlan scp && scp.exactPatternTimes() != null && !scp.exactPatternTimes().isEmpty()) {
            for (var entry : scp.exactPatternTimes().entrySet()) {
                IPatternDetails details = entry.getKey();
                BigInteger timesBig = entry.getValue();
                if (timesBig == null || timesBig.signum() <= 0) continue;
                TaskProgress tp = this.tasks.computeIfAbsent(details, k -> new TaskProgress());
                tp.value = tp.value.add(timesBig);
                long timesLong = GenesisTierHelper.clampToPositiveLong(timesBig);
                if (this.cyclicJob) {
                    this.remainingFinalInputNeed = TimeTracker.satAdd(
                            this.remainingFinalInputNeed,
                            computePatternFinalInputNeed(details, timesLong, this.finalOutput.what())
                    );
                }
                for (var output : details.getOutputs()) {
                    long amt = safeMul(safeMul(output.amount(), timesLong), output.what().getAmountPerUnit());
                    this.timeTracker.addMaxItems(amt, output.what().getType());
                }
            }
        } else {
            for (var entry : plan.patternTimes().entrySet()) {
                IPatternDetails details = entry.getKey();
                long times = entry.getValue();
                if (times <= 0L) continue;
                TaskProgress tp = this.tasks.computeIfAbsent(details, k -> new TaskProgress());
                tp.value = tp.value.add(BigInteger.valueOf(times));
                if (this.cyclicJob) {
                    this.remainingFinalInputNeed = TimeTracker.satAdd(
                            this.remainingFinalInputNeed,
                            computePatternFinalInputNeed(details, times, this.finalOutput.what())
                    );
                }
                for (var output : details.getOutputs()) {
                    long amt = safeMul(safeMul(output.amount(), times), output.what().getAmountPerUnit());
                    this.timeTracker.addMaxItems(amt, output.what().getType());
                }
            }
        }

        this.hasActiveJob = true;
        this.lastModifiedOnTick = TickHandler.instance().getCurrentTick();
        controller.setChanged();

        notifyJobOwner(CraftingJobStatusPacket.Status.STARTED);

        if (requester != null) {
            CraftingLink linkReq = new CraftingLink(
                    CraftingCpuHelper.generateLinkData(craftId, false, true),
                    requester
            );
            CraftingService craftingService = (CraftingService) grid.getCraftingService();
            craftingService.addLink(linkCpu);
            craftingService.addLink(linkReq);
            return CraftingSubmitResult.successful(linkReq);
        }
        return CraftingSubmitResult.successful(null);
    }

    public void tickCraftingLogic(IEnergyService eg, CraftingService cc) {
        if (!isActive()) {
            return;
        }
        cantStoreItems = false;

        if (!hasActiveJob) {
            storeItems();
            if (!inventory.list.isEmpty()) {
                cantStoreItems = true;
            } else {
                controller.onSubCpuDisposed(this);
            }
            return;
        }

        if (link != null && link.isCanceled()) {
            cancelJob();
            return;
        }

        if (suspended) {
            return;
        }

        // Complete immediately if no pattern tasks remain and no outputs are awaited
        // (also recovers previously saved jobs stuck at 100%)
        if (tasks.isEmpty() && waitingFor.list.isEmpty() && waitingForBig.isEmpty()) {
            finishJob(true);
            return;
        }

        // Overflow-safe BigInteger arithmetic supporting coProcessors beyond Long.MAX_VALUE!
        java.math.BigInteger coProcBig = getCoProcessorsBig().max(java.math.BigInteger.ZERO);
        boolean unlimitedCoProc = coProcBig.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0;
        long remainingOperations;
        if (unlimitedCoProc) {
            remainingOperations = Long.MAX_VALUE;
        } else {
            long maxOpsWindow = GenesisTierHelper.clampToPositiveLong(coProcBig.add(java.math.BigInteger.ONE));
            long recentOps = TimeTracker.satAdd(TimeTracker.satAdd(usedOps[0], usedOps[1]), usedOps[2]);
            remainingOperations = Math.max(0L, maxOpsWindow - recentOps);
        }
        final long started = remainingOperations;
        long tickPushBudgetNanos = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getSomniumTickPushBudgetNanos();

        if (remainingOperations > 0L) {
            long startNanos = System.nanoTime();
            do {
                long pushed = executeCrafting(remainingOperations, cc, eg, controller.getLevel(), startNanos);
                if (pushed > 0L) {
                    if (!unlimitedCoProc) {
                        remainingOperations = Math.max(0L, remainingOperations - pushed);
                    }
                } else {
                    break;
                }
                if (System.nanoTime() - startNanos >= tickPushBudgetNanos) {
                    break;
                }
            } while (remainingOperations > 0L);
        }

        this.usedOps[2] = this.usedOps[1];
        this.usedOps[1] = this.usedOps[0];
        this.usedOps[0] = unlimitedCoProc ? 0L : Math.max(0L, started - remainingOperations);
    }

    private long executeCrafting(
            long maxPatterns,
            CraftingService craftingService,
            IEnergyService energyService,
            @Nullable Level level,
            long startNanos
    ) {
        if (!hasActiveJob || level == null) {
            return 0L;
        }

        long pushedPatterns = 0L;
        Set<Item> ignoreWhitelist = controller.getIgnoreComponentWhitelist();
        var it = tasks.entrySet().iterator();
        taskLoop:
        while (it.hasNext()) {
            var task = it.next();
            if (task.getValue().value.signum() <= 0) {
                it.remove();
                continue;
            }

            IPatternDetails details = task.getKey();
            topUpInventoryForPattern(details);
            KeyCounter expectedOutputs = new KeyCounter();
            KeyCounter expectedContainerItems = new KeyCounter();
            KeyCounter[] craftingContainer = extractPatternInputsForSomnium(
                    details, inventory, level, expectedOutputs, expectedContainerItems, ignoreWhitelist);

            for (var provider : craftingService.getProviders(details)) {
                if (craftingContainer == null) {
                    break;
                }
                if (provider.isBusy()) {
                    continue;
                }

                // Fast path: BigInteger batch dispatch directly into Sakura Wonderland or Permafrost Pantheon
                // (supports both non-consumed reusable catalysts AND arbitrary Genesis BigInteger orders like 1e32!)
                Set<AEKey> reusableCatalysts = findReusableCatalysts(craftingContainer, expectedContainerItems);
                boolean isWonderland = provider instanceof SakuraWonderlandCoreBlockEntity;
                boolean isPantheon = provider instanceof PermafrostPantheonControllerBlockEntity;
                if ((isWonderland || isPantheon)
                        && task.getValue().value.compareTo(BigInteger.ONE) > 0
                        && (!reusableCatalysts.isEmpty()
                                || task.getValue().value.compareTo(BigInteger.valueOf(64L)) >= 0)) {
                    BigInteger maxWantedBig = controller.getParallelTier().isGenesis()
                            ? task.getValue().value
                            : task.getValue().value.min(controller.getEffectiveParallelBig());
                    BigInteger acceptedBatch = tryPushBigBatchToSakuraMultiblock(
                            provider, details, craftingContainer, expectedOutputs, expectedContainerItems,
                            reusableCatalysts, ignoreWhitelist, maxWantedBig, energyService);
                    if (acceptedBatch.signum() > 0) {
                        pushedPatterns = TimeTracker.satAdd(pushedPatterns, GenesisTierHelper.clampToPositiveLong(acceptedBatch));
                        task.getValue().value = task.getValue().value.subtract(acceptedBatch).max(BigInteger.ZERO);
                        controller.setChanged();
                        if (!hasActiveJob) {
                            return pushedPatterns;
                        }
                        if (task.getValue().value.signum() <= 0) {
                            it.remove();
                            continue taskLoop;
                        }
                        if (pushedPatterns >= maxPatterns
                                && !controller.isGenesisStorage()
                                && getCoProcessorsBig().compareTo(GenesisTierHelper.LONG_MAX_BIG) <= 0) {
                            break taskLoop;
                        }
                        if ((pushedPatterns & 255L) == 0L
                                && System.nanoTime() - startNanos >= com.sakurarina.sakuramemorial.config.SakuraServerConfig
                                        .getSomniumTickPushBudgetNanos()) {
                            break taskLoop;
                        }
                        topUpInventoryForPattern(details);
                        expectedOutputs.reset();
                        expectedContainerItems.reset();
                        craftingContainer = extractPatternInputsForSomnium(
                                details, inventory, level, expectedOutputs, expectedContainerItems, ignoreWhitelist);
                        continue;
                    }
                }

                while (craftingContainer != null && !provider.isBusy()) {
                    double patternPower = CraftingCpuHelper.calculatePatternPower(craftingContainer);
                    if (energyService.extractAEPower(patternPower, Actionable.SIMULATE,
                            PowerMultiplier.CONFIG) < patternPower - 0.01) {
                        break taskLoop;
                    }

                    // Pre-register expected outputs & container items BEFORE calling provider.pushPattern(...)!
                    // Synchronous external assemblers / providers (ExtendedAE Assembler Matrix, NeoECO, AE2VE,
                    // AE2MM, AE2CS, AdvancedAE, etc.) may deliver outputs back into insertIntoCpus() synchronously
                    // inside pushPattern(). Pre-registering guarantees SomniumSubCraftingCpu.insert() captures them;
                    // if pushPattern() returns false we cleanly roll back any unconsumed registration.
                    var overloadInfo = com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                            .inspectOverloadPattern(details);
                    Map<AEKey, Long> preWaiting = new HashMap<>();
                    Map<AEKey, Long> preIgnoreNbt = new HashMap<>();
                    for (var expectedOutput : expectedOutputs) {
                        AEKey outKey = expectedOutput.getKey();
                        long outAmt = expectedOutput.getLongValue();
                        if (outAmt <= 0L) continue;
                        waitingFor.insert(outKey, outAmt, Actionable.MODULATE);
                        waitingForBig.merge(outKey, BigInteger.valueOf(outAmt), BigInteger::add);
                        preWaiting.merge(outKey, outAmt, TimeTracker::satAdd);
                        if (overloadInfo.isIgnoreNbtOutputKey(outKey)
                                || isKeyInIgnoreWhitelist(outKey, ignoreWhitelist)) {
                            ignoreNbtWaiting.merge(outKey, outAmt, TimeTracker::satAdd);
                            preIgnoreNbt.merge(outKey, outAmt, TimeTracker::satAdd);
                        }
                    }
                    for (var expectedContainerItem : expectedContainerItems) {
                        AEKey contKey = expectedContainerItem.getKey();
                        long contAmt = expectedContainerItem.getLongValue();
                        if (contAmt <= 0L) continue;
                        waitingFor.insert(contKey, contAmt, Actionable.MODULATE);
                        waitingForBig.merge(contKey, BigInteger.valueOf(contAmt), BigInteger::add);
                        preWaiting.merge(contKey, contAmt, TimeTracker::satAdd);
                        if (isKeyInIgnoreWhitelist(contKey, ignoreWhitelist)) {
                            ignoreNbtWaiting.merge(contKey, contAmt, TimeTracker::satAdd);
                            preIgnoreNbt.merge(contKey, contAmt, TimeTracker::satAdd);
                        }
                    }

                    boolean accepted;
                    try {
                        accepted = provider.pushPattern(details, craftingContainer);
                    } catch (Throwable t) {
                        accepted = false;
                    }

                    if (!accepted) {
                        for (var e : preWaiting.entrySet()) {
                            AEKey k = e.getKey();
                            long amt = e.getValue();
                            waitingFor.extract(k, amt, Actionable.MODULATE);
                            BigInteger curBig = waitingForBig.get(k);
                            if (curBig != null) {
                                BigInteger left = curBig.subtract(BigInteger.valueOf(amt));
                                if (left.signum() > 0) {
                                    waitingForBig.put(k, left);
                                } else {
                                    waitingForBig.remove(k);
                                }
                            }
                        }
                        for (var e : preIgnoreNbt.entrySet()) {
                            AEKey k = e.getKey();
                            long cur = ignoreNbtWaiting.getOrDefault(k, 0L);
                            long left = cur - e.getValue();
                            if (left > 0L) {
                                ignoreNbtWaiting.put(k, left);
                            } else {
                                ignoreNbtWaiting.remove(k);
                            }
                        }
                        break;
                    }

                    energyService.extractAEPower(patternPower, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    pushedPatterns++;
                    controller.recordPatternBatchDispatched(BigInteger.ONE);

                    if (this.cyclicJob && this.finalOutput != null && this.remainingFinalInputNeed > 0L) {
                        long consumedFinal = 0L;
                        for (KeyCounter slot : craftingContainer) {
                            if (slot != null) {
                                consumedFinal = TimeTracker.satAdd(consumedFinal, slot.get(this.finalOutput.what()));
                            }
                        }
                        this.remainingFinalInputNeed = Math.max(0L, this.remainingFinalInputNeed - consumedFinal);
                    }

                    for (var expectedOutput : expectedOutputs) {
                        AEKey outKey = expectedOutput.getKey();
                        long outAmt = expectedOutput.getLongValue();
                        if (outAmt > 0L) {
                            timeTracker.addMaxItems(outAmt, outKey.getType());
                        }
                    }
                    for (var expectedContainerItem : expectedContainerItems) {
                        AEKey contKey = expectedContainerItem.getKey();
                        long contAmt = expectedContainerItem.getLongValue();
                        if (contAmt > 0L) {
                            timeTracker.addMaxItems(contAmt, contKey.getType());
                        }
                    }

                    controller.setChanged();

                    task.getValue().value = task.getValue().value.subtract(BigInteger.ONE).max(BigInteger.ZERO);
                    if (!hasActiveJob) {
                        return pushedPatterns;
                    }
                    if (task.getValue().value.signum() <= 0) {
                        it.remove();
                        continue taskLoop;
                    }

                    if (pushedPatterns >= maxPatterns) {
                        break taskLoop;
                    }
                    if ((pushedPatterns & 255L) == 0L
                            && System.nanoTime() - startNanos >= com.sakurarina.sakuramemorial.config.SakuraServerConfig
                                    .getSomniumTickPushBudgetNanos()) {
                        break taskLoop;
                    }

                    topUpInventoryForPattern(details);
                    expectedOutputs.reset();
                    expectedContainerItems.reset();
                    craftingContainer = extractPatternInputsForSomnium(
                            details, inventory, level, expectedOutputs, expectedContainerItems, ignoreWhitelist);
                }
            }

            if (craftingContainer != null) {
                CraftingCpuHelper.reinjectPatternInputs(inventory, craftingContainer);
            }
        }

        return pushedPatterns;
    }

    private static boolean isKeyInIgnoreWhitelist(@Nullable AEKey key, Set<Item> ignoreWhitelist) {
        return key instanceof AEItemKey ik
                && !ignoreWhitelist.isEmpty()
                && ignoreWhitelist.contains(ik.getItem());
    }

    /**
     * Extracts initial items for a Somnium crafting job. For items in the Planisphere's
     * Component-Ignore Unit whitelist, falls back to extracting any item stack with the
     * same Item ID from ME storage when exact-component stock is insufficient.
     */
    @Nullable
    private static GenericStack tryExtractInitialItemsWithIgnoreWhitelist(
            ICraftingPlan plan,
            IGrid grid,
            ListCraftingInventory cpuInventory,
            IActionSource src,
            Set<Item> ignoreWhitelist
    ) {
        var storage = grid.getStorageService().getInventory();
        for (var entry : plan.usedItems()) {
            AEKey what = entry.getKey();
            long toExtract = entry.getLongValue();
            if (toExtract <= 0L) continue;

            long extracted = storage.extract(what, toExtract, Actionable.MODULATE, src);
            if (extracted > 0L) {
                cpuInventory.insert(what, extracted, Actionable.MODULATE);
            }
            long remaining = toExtract - extracted;

            if (remaining > 0L && isKeyInIgnoreWhitelist(what, ignoreWhitelist)) {
                Item targetItem = ((AEItemKey) what).getItem();
                KeyCounter avail = storage.getAvailableStacks();
                List<AEItemKey> candidates = new ArrayList<>();
                for (var availEntry : avail) {
                    if (availEntry.getKey() instanceof AEItemKey ik
                            && ik.getItem() == targetItem
                            && !ik.equals(what)
                            && availEntry.getLongValue() > 0L) {
                        candidates.add(ik);
                    }
                }
                for (AEItemKey cand : candidates) {
                    if (remaining <= 0L) break;
                    long got = storage.extract(cand, remaining, Actionable.MODULATE, src);
                    if (got > 0L) {
                        cpuInventory.insert(cand, got, Actionable.MODULATE);
                        remaining -= got;
                    }
                }
            }

            if (remaining > 0L) {
                // Atomic rollback: return everything already extracted to ME storage
                for (var held : cpuInventory.list) {
                    long amt = held.getLongValue();
                    if (amt > 0L) {
                        storage.insert(held.getKey(), amt, Actionable.MODULATE, src);
                    }
                }
                cpuInventory.clear();
                return new GenericStack(what, remaining);
            }
        }
        return null;
    }

    /**
     * Pattern input extractor for Somnium Planisphere: tries AE2's standard extraction first,
     * then falls back to Item-ID-only matching for items in the Planisphere's Component-Ignore
     * Unit whitelist (handles durability-consuming tools and component-variant items).
     */
    @Nullable
    private static KeyCounter[] extractPatternInputsForSomnium(
            IPatternDetails details,
            ListCraftingInventory sourceInv,
            Level level,
            KeyCounter expectedOutputs,
            KeyCounter expectedContainerItems,
            Set<Item> ignoreWhitelist
    ) {
        KeyCounter[] standard = CraftingCpuHelper.extractPatternInputs(
                details, sourceInv, level, expectedOutputs, expectedContainerItems);
        if (standard != null || ignoreWhitelist.isEmpty()) {
            return standard;
        }

        expectedOutputs.reset();
        expectedContainerItems.reset();

        IPatternDetails.IInput[] inputs = details.getInputs();
        KeyCounter[] holder = new KeyCounter[inputs.length];
        boolean success = true;

        for (int i = 0; i < inputs.length; i++) {
            IPatternDetails.IInput input = inputs[i];
            GenericStack[] possible = input.getPossibleInputs();
            if (possible == null || possible.length == 0 || possible[0] == null || possible[0].what() == null) {
                success = false;
                break;
            }
            long remaining = safeMul(possible[0].amount(), input.getMultiplier());
            if (remaining <= 0L) {
                continue;
            }
            holder[i] = new KeyCounter();

            // 1. Exact possible inputs first
            for (GenericStack p : possible) {
                if (remaining <= 0L) break;
                if (p == null || p.what() == null) continue;
                long got = sourceInv.extract(p.what(), remaining, Actionable.MODULATE);
                if (got > 0L) {
                    holder[i].add(p.what(), got);
                    AEKey remKey = input.getRemainingKey(p.what());
                    if (remKey != null) {
                        expectedContainerItems.add(remKey, got);
                    }
                    remaining -= got;
                }
            }

            // 2. Item-ID-only fallback for whitelisted items
            if (remaining > 0L) {
                Set<Item> allowedItems = new HashSet<>();
                for (GenericStack p : possible) {
                    if (p != null && isKeyInIgnoreWhitelist(p.what(), ignoreWhitelist)) {
                        allowedItems.add(((AEItemKey) p.what()).getItem());
                    }
                }
                if (!allowedItems.isEmpty()) {
                    List<AEItemKey> candidates = new ArrayList<>();
                    for (var held : sourceInv.list) {
                        if (held.getKey() instanceof AEItemKey ik
                                && allowedItems.contains(ik.getItem())
                                && held.getLongValue() > 0L) {
                            candidates.add(ik);
                        }
                    }
                    for (AEItemKey cand : candidates) {
                        if (remaining <= 0L) break;
                        long got = sourceInv.extract(cand, remaining, Actionable.MODULATE);
                        if (got > 0L) {
                            holder[i].add(cand, got);
                            // If a durability tool breaks on this last craft, getRemainingKey returns null -> no deadlock
                            AEKey remKey = input.getRemainingKey(cand);
                            if (remKey != null) {
                                expectedContainerItems.add(remKey, got);
                            }
                            remaining -= got;
                        }
                    }
                }
            }

            if (remaining > 0L) {
                success = false;
                break;
            }
        }

        if (!success) {
            CraftingCpuHelper.reinjectPatternInputs(sourceInv, holder);
            expectedOutputs.reset();
            expectedContainerItems.reset();
            return null;
        }

        for (GenericStack out : details.getOutputs()) {
            if (out != null && out.what() != null && out.amount() > 0L) {
                expectedOutputs.add(out.what(), out.amount());
            }
        }
        return holder;
    }

    /**
     * Identifies inputs whose crafting remaining key is identical to the input key itself
     * (completely non-consumed catalysts with unchanged components, e.g. Master Infusion Crystal).
     */
    private static Set<AEKey> findReusableCatalysts(KeyCounter[] craftingContainer, KeyCounter expectedContainerItems) {
        if (expectedContainerItems.isEmpty()) {
            return Set.of();
        }
        Set<AEKey> catalysts = null;
        for (var remEntry : expectedContainerItems) {
            AEKey key = remEntry.getKey();
            long remAmt = remEntry.getLongValue();
            if (remAmt <= 0L) continue;
            long inputAmt = 0L;
            for (KeyCounter slot : craftingContainer) {
                if (slot != null) {
                    inputAmt = TimeTracker.satAdd(inputAmt, slot.get(key));
                }
            }
            if (inputAmt == remAmt) {
                if (catalysts == null) catalysts = new HashSet<>();
                catalysts.add(key);
            }
        }
        return catalysts != null ? catalysts : Set.of();
    }

    /**
     * Tops up the 64-bit {@link ListCraftingInventory} from {@link #bigInventory} or
     * {@link #infiniteFundedKeys} so standard pattern extraction never starves on BigInteger orders.
     */
    private void topUpInventoryForPattern(IPatternDetails details) {
        if (bigInventory.isEmpty() && infiniteFundedKeys.isEmpty()) {
            return;
        }
        for (IPatternDetails.IInput input : details.getInputs()) {
            GenericStack[] possible = input.getPossibleInputs();
            if (possible == null) continue;
            for (GenericStack p : possible) {
                if (p == null || p.what() == null) continue;
                AEKey k = p.what();
                long needOne = safeMul(p.amount(), input.getMultiplier());
                if (needOne <= 0L) continue;
                long cur = getStored(k);
                if (cur >= needOne) continue;
                if (infiniteFundedKeys.contains(k)) {
                    long topUp = Math.max(needOne, Math.min(1_000_000L, Long.MAX_VALUE - cur));
                    if (topUp > 0L) {
                        inventory.insert(k, topUp, Actionable.MODULATE);
                    }
                } else {
                    BigInteger availBig = bigInventory.get(k);
                    if (availBig != null && availBig.signum() > 0) {
                        long room = Math.max(0L, Long.MAX_VALUE - cur);
                        long take = Math.min(room, GenesisTierHelper.clampToPositiveLong(availBig));
                        if (take > 0L) {
                            inventory.insert(k, take, Actionable.MODULATE);
                            BigInteger left = availBig.subtract(BigInteger.valueOf(take));
                            if (left.signum() > 0) {
                                bigInventory.put(k, left);
                            } else {
                                bigInventory.remove(k);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Arbitrary-precision {@link BigInteger} initial item extractor for {@link SomniumCyclicPlan}.
     * Keys backed by an Infinite Resource Cell are tracked in {@code infiniteFunded} (zero 64-bit cap),
     * while finite BigInteger stock is extracted from Mnemosyne Athenaeum + ME storage into {@code bigInv}.
     */
    @Nullable
    private static GenericStack tryExtractInitialItemsBig(
            SomniumCyclicPlan plan,
            IGrid grid,
            ListCraftingInventory cpuInventory,
            Map<AEKey, BigInteger> bigInv,
            Set<AEKey> infiniteFunded,
            IActionSource src,
            Set<Item> ignoreWhitelist
    ) {
        var storage = grid.getStorageService().getInventory();
        KeyCounter liveStock = storage.getAvailableStacks();
        Map<AEKey, BigInteger> usedMap = (plan.exactUsedItems() != null && !plan.exactUsedItems().isEmpty())
                ? plan.exactUsedItems()
                : null;

        if (usedMap == null) {
            return ignoreWhitelist.isEmpty()
                    ? CraftingCpuHelper.tryExtractInitialItems(plan, grid, cpuInventory, src)
                    : tryExtractInitialItemsWithIgnoreWhitelist(plan, grid, cpuInventory, src, ignoreWhitelist);
        }

        for (var entry : usedMap.entrySet()) {
            AEKey what = entry.getKey();
            BigInteger toExtract = entry.getValue();
            if (what == null || toExtract == null || toExtract.signum() <= 0) continue;

            // Infinite Resource Cell: inexhaustible supply — record funding without 64-bit truncation!
            if (InfiniteSupplyHelper.isInfiniteAmount(liveStock.get(what))) {
                infiniteFunded.add(what);
                long seedBuf = Math.min(1_000_000L, GenesisTierHelper.clampToPositiveLong(toExtract));
                if (seedBuf > 0L) {
                    cpuInventory.insert(what, seedBuf, Actionable.MODULATE);
                }
                continue;
            }

            BigInteger remaining = toExtract;
            // 1. Direct BigInteger extraction from Mnemosyne Athenaeum when demand > Long.MAX_VALUE
            if (remaining.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0) {
                for (var core : grid.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
                    if (remaining.signum() <= 0) break;
                    if (core != null && core.isFormed() && core.isGridOnline()) {
                        BigInteger got = core.getBigIntegerStorage().extractBig(what, remaining, Actionable.MODULATE, src);
                        if (got.signum() > 0) {
                            storeExtractedBig(what, got, cpuInventory, bigInv);
                            remaining = remaining.subtract(got).max(BigInteger.ZERO);
                        }
                    }
                }
            }

            // 2. Standard ME storage extraction (bounded loop for chunks)
            int guard = 0;
            while (remaining.signum() > 0 && guard++ < 64) {
                long chunk = GenesisTierHelper.clampToPositiveLong(remaining);
                long extracted = storage.extract(what, chunk, Actionable.MODULATE, src);
                if (extracted <= 0L) break;
                storeExtractedBig(what, BigInteger.valueOf(extracted), cpuInventory, bigInv);
                remaining = remaining.subtract(BigInteger.valueOf(extracted)).max(BigInteger.ZERO);
            }

            // 3. Component-Ignore Unit whitelist fallback
            if (remaining.signum() > 0 && isKeyInIgnoreWhitelist(what, ignoreWhitelist)) {
                Item targetItem = ((AEItemKey) what).getItem();
                List<AEItemKey> candidates = new ArrayList<>();
                for (var availEntry : liveStock) {
                    if (availEntry.getKey() instanceof AEItemKey ik
                            && ik.getItem() == targetItem
                            && !ik.equals(what)
                            && availEntry.getLongValue() > 0L) {
                        candidates.add(ik);
                    }
                }
                for (AEItemKey cand : candidates) {
                    if (remaining.signum() <= 0) break;
                    long chunk = GenesisTierHelper.clampToPositiveLong(remaining);
                    long got = storage.extract(cand, chunk, Actionable.MODULATE, src);
                    if (got > 0L) {
                        storeExtractedBig(cand, BigInteger.valueOf(got), cpuInventory, bigInv);
                        remaining = remaining.subtract(BigInteger.valueOf(got)).max(BigInteger.ZERO);
                    }
                }
            }

            if (remaining.signum() > 0) {
                // Atomic rollback
                for (var held : cpuInventory.list) {
                    if (!infiniteFunded.contains(held.getKey()) && held.getLongValue() > 0L) {
                        storage.insert(held.getKey(), held.getLongValue(), Actionable.MODULATE, src);
                    }
                }
                for (var heldBig : bigInv.entrySet()) {
                    if (heldBig.getValue().signum() > 0) {
                        GenesisTierHelper.insertBigIntToGrid(grid, storage, heldBig.getKey(), heldBig.getValue(), Actionable.MODULATE, src);
                    }
                }
                cpuInventory.clear();
                bigInv.clear();
                infiniteFunded.clear();
                return new GenericStack(what, GenesisTierHelper.clampToPositiveLong(remaining));
            }
        }
        return null;
    }

    private static void storeExtractedBig(
            AEKey what,
            BigInteger amount,
            ListCraftingInventory cpuInventory,
            Map<AEKey, BigInteger> bigInv
    ) {
        long cur = cpuInventory.extract(what, Long.MAX_VALUE, Actionable.SIMULATE);
        long room = Math.max(0L, Long.MAX_VALUE - cur);
        BigInteger toNormal = amount.min(BigInteger.valueOf(room));
        if (toNormal.signum() > 0) {
            cpuInventory.insert(what, toNormal.longValueExact(), Actionable.MODULATE);
        }
        BigInteger overflow = amount.subtract(toNormal);
        if (overflow.signum() > 0) {
            bigInv.merge(what, overflow, BigInteger::add);
        }
    }

    /**
     * Batches arbitrary {@link BigInteger} crafting runs directly into Sakura Wonderland or Permafrost
     * Pantheon up to their {@link BigInteger} parallel limit, pre-registering {@link #waitingForBig}
     * so instantaneous Genesis Speed delivery completes synchronously on the same tick.
     */
    private BigInteger tryPushBigBatchToSakuraMultiblock(
            Object provider,
            IPatternDetails details,
            KeyCounter[] firstCraftContainer,
            KeyCounter expectedOutputs,
            KeyCounter expectedContainerItems,
            Set<AEKey> reusableCatalysts,
            Set<Item> ignoreWhitelist,
            BigInteger maxWantedBig,
            IEnergyService energyService
    ) {
        if (maxWantedBig == null || maxWantedBig.compareTo(BigInteger.ONE) <= 0) {
            return BigInteger.ZERO;
        }
        KeyCounter singleConsumables = new KeyCounter();
        for (KeyCounter slot : firstCraftContainer) {
            if (slot == null) continue;
            for (var e : slot) {
                if (!reusableCatalysts.contains(e.getKey()) && e.getLongValue() > 0L) {
                    singleConsumables.add(e.getKey(), e.getLongValue());
                }
            }
        }

        // Determine how many additional crafts can be funded by infiniteFundedKeys + bigInventory + inventory
        BigInteger maxExtra = maxWantedBig.subtract(BigInteger.ONE);
        for (var e : singleConsumables) {
            AEKey key = e.getKey();
            long perCraft = e.getLongValue();
            if (perCraft <= 0L) continue;
            if (infiniteFundedKeys.contains(key)) {
                continue;
            }
            BigInteger avail = BigInteger.valueOf(getStored(key))
                    .add(bigInventory.getOrDefault(key, BigInteger.ZERO));
            maxExtra = maxExtra.min(avail.divide(BigInteger.valueOf(perCraft)));
            if (maxExtra.signum() <= 0) {
                return BigInteger.ZERO;
            }
        }

        BigInteger totalBatchBig = BigInteger.ONE.add(maxExtra);

        // Extract extra finite consumables (skip infiniteFundedKeys)
        Map<AEKey, BigInteger> extractedFiniteExtras = new HashMap<>();
        for (var e : singleConsumables) {
            AEKey key = e.getKey();
            if (infiniteFundedKeys.contains(key)) continue;
            BigInteger need = BigInteger.valueOf(e.getLongValue()).multiply(maxExtra);
            BigInteger got = extractFromCpuBig(key, need);
            if (got.signum() > 0) {
                extractedFiniteExtras.put(key, got);
            }
            if (got.compareTo(need) < 0) {
                for (var r : extractedFiniteExtras.entrySet()) {
                    storeExtractedBig(r.getKey(), r.getValue(), inventory, bigInventory);
                }
                return BigInteger.ZERO;
            }
        }

        // Pre-register expected outputs in waitingForBig BEFORE pushing so Genesis Speed instant
        // delivery resolves synchronously inside pushPatternBigBatch -> insertBig!
        var overloadInfo = com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                .inspectOverloadPattern(details);
        Map<AEKey, BigInteger> preAddedWaiting = new HashMap<>();
        for (var expectedOutput : expectedOutputs) {
            AEKey outKey = expectedOutput.getKey();
            BigInteger outAmt = BigInteger.valueOf(expectedOutput.getLongValue()).multiply(totalBatchBig);
            waitingForBig.merge(outKey, outAmt, BigInteger::add);
            preAddedWaiting.merge(outKey, outAmt, BigInteger::add);
            long clampedOut = GenesisTierHelper.clampToPositiveLong(outAmt);
            if (clampedOut > 0L) {
                waitingFor.insert(outKey, clampedOut, Actionable.MODULATE);
            }
            if (overloadInfo.isIgnoreNbtOutputKey(outKey) || isKeyInIgnoreWhitelist(outKey, ignoreWhitelist)) {
                ignoreNbtWaiting.merge(outKey, clampedOut, TimeTracker::satAdd);
            }
        }
        for (var expectedContainerItem : expectedContainerItems) {
            AEKey contKey = expectedContainerItem.getKey();
            BigInteger contAmt = reusableCatalysts.contains(contKey)
                    ? BigInteger.valueOf(expectedContainerItem.getLongValue())
                    : BigInteger.valueOf(expectedContainerItem.getLongValue()).multiply(totalBatchBig);
            waitingForBig.merge(contKey, contAmt, BigInteger::add);
            preAddedWaiting.merge(contKey, contAmt, BigInteger::add);
            long clampedCont = GenesisTierHelper.clampToPositiveLong(contAmt);
            if (clampedCont > 0L) {
                waitingFor.insert(contKey, clampedCont, Actionable.MODULATE);
            }
            if (isKeyInIgnoreWhitelist(contKey, ignoreWhitelist)) {
                ignoreNbtWaiting.merge(contKey, clampedCont, TimeTracker::satAdd);
            }
            timeTracker.addMaxItems(clampedCont, contKey.getType());
        }

        BigInteger accepted = BigInteger.ZERO;
        if (provider instanceof SakuraWonderlandCoreBlockEntity wonderland) {
            accepted = wonderland.pushPatternBigBatch(details, firstCraftContainer, totalBatchBig, reusableCatalysts);
        } else if (provider instanceof PermafrostPantheonControllerBlockEntity pantheon) {
            accepted = pantheon.pushPatternBigBatch(details, firstCraftContainer, totalBatchBig);
        }

        if (accepted.signum() <= 0) {
            // Rollback pre-registered waiting outputs and extracted extras
            for (var pre : preAddedWaiting.entrySet()) {
                subtractWaitingBig(pre.getKey(), pre.getValue());
            }
            for (var r : extractedFiniteExtras.entrySet()) {
                storeExtractedBig(r.getKey(), r.getValue(), inventory, bigInventory);
            }
            return BigInteger.ZERO;
        }
        controller.recordPatternBatchDispatched(accepted);

        // Adjust waiting & refund unused extras if provider accepted fewer than totalBatchBig
        BigInteger unused = totalBatchBig.subtract(accepted);
        if (unused.signum() > 0) {
            for (var expectedOutput : expectedOutputs) {
                subtractWaitingBig(expectedOutput.getKey(),
                        BigInteger.valueOf(expectedOutput.getLongValue()).multiply(unused));
            }
            for (var expectedContainerItem : expectedContainerItems) {
                if (!reusableCatalysts.contains(expectedContainerItem.getKey())) {
                    subtractWaitingBig(expectedContainerItem.getKey(),
                            BigInteger.valueOf(expectedContainerItem.getLongValue()).multiply(unused));
                }
            }
            for (var e : singleConsumables) {
                if (!infiniteFundedKeys.contains(e.getKey())) {
                    BigInteger refund = BigInteger.valueOf(e.getLongValue()).multiply(unused);
                    if (refund.signum() > 0) {
                        storeExtractedBig(e.getKey(), refund, inventory, bigInventory);
                    }
                }
            }
        }

        if (this.cyclicJob && this.finalOutput != null && this.remainingFinalInputNeed > 0L) {
            long perCraftFinal = singleConsumables.get(this.finalOutput.what());
            long catFinal = reusableCatalysts.contains(this.finalOutput.what())
                    ? expectedContainerItems.get(this.finalOutput.what()) : 0L;
            long consumedFinal = TimeTracker.satAdd(
                    safeMul(perCraftFinal, GenesisTierHelper.clampToPositiveLong(accepted)), catFinal);
            this.remainingFinalInputNeed = Math.max(0L, this.remainingFinalInputNeed - consumedFinal);
        }

        return accepted;
    }

    private BigInteger extractFromCpuBig(AEKey key, BigInteger need) {
        if (need.signum() <= 0) return BigInteger.ZERO;
        BigInteger remaining = need;
        BigInteger fromBig = bigInventory.get(key);
        if (fromBig != null && fromBig.signum() > 0) {
            BigInteger take = fromBig.min(remaining);
            BigInteger left = fromBig.subtract(take);
            if (left.signum() > 0) {
                bigInventory.put(key, left);
            } else {
                bigInventory.remove(key);
            }
            remaining = remaining.subtract(take);
        }
        if (remaining.signum() > 0) {
            long takeLong = inventory.extract(key, GenesisTierHelper.clampToPositiveLong(remaining), Actionable.MODULATE);
            if (takeLong > 0L) {
                remaining = remaining.subtract(BigInteger.valueOf(takeLong));
            }
        }
        return need.subtract(remaining).max(BigInteger.ZERO);
    }

    private void subtractWaitingBig(AEKey key, BigInteger amount) {
        if (key == null || amount == null || amount.signum() <= 0) return;
        BigInteger cur = waitingForBig.get(key);
        if (cur != null) {
            BigInteger next = cur.subtract(amount);
            if (next.signum() > 0) {
                waitingForBig.put(key, next);
            } else {
                waitingForBig.remove(key);
            }
        }
        long clamped = GenesisTierHelper.clampToPositiveLong(amount);
        if (clamped > 0L) {
            waitingFor.extract(key, clamped, Actionable.MODULATE);
        }
    }

    /**
     * Direct O(1) {@link BigInteger} output acceptance from Sakura Wonderland / Permafrost Pantheon.
     */
    public BigInteger insertBig(AEKey what, BigInteger amount, Actionable type) {
        if (what == null || !hasActiveJob || finalOutput == null || amount == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger wanted = waitingForBig.getOrDefault(what, BigInteger.ZERO);
        if (wanted.signum() <= 0) {
            long longWanted = waitingFor.extract(what, Long.MAX_VALUE, Actionable.SIMULATE);
            if (longWanted > 0L) {
                wanted = BigInteger.valueOf(longWanted);
            }
        }
        if (wanted.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger take = amount.min(wanted);
        if (type == Actionable.MODULATE) {
            timeTracker.decrementItems(GenesisTierHelper.clampToPositiveLong(take), what.getType());
            subtractWaitingBig(what, take);
            controller.setChanged();
        }
        if (what.matches(finalOutput)) {
            BigInteger toDeliver = take.min(remainingAmountBig);
            BigInteger leftover = take.subtract(toDeliver);
            BigInteger delivered = BigInteger.ZERO;
            if (toDeliver.signum() > 0) {
                if (toDeliver.compareTo(GenesisTierHelper.LONG_MAX_BIG) <= 0 && link != null) {
                    delivered = BigInteger.valueOf(link.insert(what, toDeliver.longValueExact(), type));
                } else {
                    IGrid grid = controller.getMainNode().getGrid();
                    if (grid != null) {
                        BigInteger rem = GenesisTierHelper.insertBigIntToGrid(
                                grid, grid.getStorageService().getInventory(), what, toDeliver, type, controller.getActionSource());
                        delivered = toDeliver.subtract(rem).max(BigInteger.ZERO);
                    }
                }
            }
            if (type == Actionable.MODULATE) {
                if (leftover.signum() > 0) {
                    storeExtractedBig(what, leftover, inventory, bigInventory);
                }
                postChange(what);
                remainingAmountBig = remainingAmountBig.subtract(delivered).max(BigInteger.ZERO);
                remainingAmount = GenesisTierHelper.clampToPositiveLong(remainingAmountBig);
                if (remainingAmountBig.signum() <= 0 && (!cyclicJob || tasks.isEmpty())) {
                    finishJob(true);
                }
            }
            return delivered.add(leftover);
        } else {
            if (type == Actionable.MODULATE) {
                storeExtractedBig(what, take, inventory, bigInventory);
                postChange(what);
            }
            return take;
        }
    }

    public long insert(AEKey what, long amount, Actionable type) {
        if (what == null || !hasActiveJob || finalOutput == null || amount <= 0L) {
            return 0L;
        }
        long totalAccepted = 0L;

        // 1. Exact AEKey match first
        long exactWanted = waitingFor.extract(what, amount, Actionable.SIMULATE);
        if (exactWanted > 0L) {
            long take = Math.min(amount, exactWanted);
            totalAccepted += acceptWaitingOutput(what, what, take, type);
        }

        // 2. AE2LT Overload Pattern ignore-NBT (ID_ONLY) output fallback: match by Item ID
        if (totalAccepted < amount && hasActiveJob && finalOutput != null
                && what instanceof AEItemKey incomingItem && !ignoreNbtWaiting.isEmpty()) {
            for (var entry : java.util.List.copyOf(ignoreNbtWaiting.entrySet())) {
                if (totalAccepted >= amount || !hasActiveJob || finalOutput == null) {
                    break;
                }
                AEKey expectedKey = entry.getKey();
                long ignoreQuota = entry.getValue();
                if (ignoreQuota <= 0L || expectedKey.equals(what)
                        || !(expectedKey instanceof AEItemKey expectedItem)
                        || expectedItem.getItem() != incomingItem.getItem()) {
                    continue;
                }
                long remainingToInsert = amount - totalAccepted;
                long maxByQuota = Math.min(remainingToInsert, ignoreQuota);
                long waitingAvail = waitingFor.extract(expectedKey, maxByQuota, Actionable.SIMULATE);
                if (waitingAvail <= 0L) {
                    continue;
                }
                totalAccepted += acceptWaitingOutput(what, expectedKey, waitingAvail, type);
            }
        }

        return totalAccepted;
    }

    private long acceptWaitingOutput(AEKey actualIncoming, AEKey matchedWaitingKey, long amount, Actionable type) {
        if (amount <= 0L || !hasActiveJob || finalOutput == null) {
            return 0L;
        }

        if (type == Actionable.MODULATE) {
            timeTracker.decrementItems(amount, matchedWaitingKey.getType());
            subtractWaitingBig(matchedWaitingKey, BigInteger.valueOf(amount));
            Long prevIgnore = ignoreNbtWaiting.get(matchedWaitingKey);
            if (prevIgnore != null) {
                long nextIgnore = prevIgnore - amount;
                if (nextIgnore <= 0L) {
                    ignoreNbtWaiting.remove(matchedWaitingKey);
                } else {
                    ignoreNbtWaiting.put(matchedWaitingKey, nextIgnore);
                }
            }
            controller.setChanged();
        }

        long inserted = amount;
        if (matchedWaitingKey.matches(finalOutput)) {
            if (cyclicJob) {
                // Conserve items needed by pending cyclic steps inside internal inventory
                // before routing surplus net outputs to the requester/ME storage.
                long alreadyStored = getStored(actualIncoming);
                long holdTarget = Math.max(0L, remainingFinalInputNeed - alreadyStored);
                long toHold = Math.min(amount, holdTarget);
                long afterHold = amount - toHold;
                long toDeliver = Math.min(afterHold, remainingAmount);
                long leftoverSeed = afterHold - toDeliver;

                long delivered = 0L;
                if (toDeliver > 0L) {
                    delivered = link != null ? link.insert(actualIncoming, toDeliver, type) : 0L;
                }
                inserted = toHold + delivered + leftoverSeed;

                if (type == Actionable.MODULATE) {
                    if (toHold + leftoverSeed > 0L) {
                        inventory.insert(actualIncoming, toHold + leftoverSeed, Actionable.MODULATE);
                    }
                    postChange(matchedWaitingKey);
                    if (!actualIncoming.equals(matchedWaitingKey)) {
                        postChange(actualIncoming);
                    }
                    remainingAmountBig = remainingAmountBig.subtract(BigInteger.valueOf(toDeliver)).max(BigInteger.ZERO);
                    remainingAmount = GenesisTierHelper.clampToPositiveLong(remainingAmountBig);
                    if (remainingAmountBig.signum() <= 0 && tasks.isEmpty()) {
                        finishJob(true);
                    }
                }
            } else {
                long toDeliver = Math.min(amount, remainingAmount);
                long leftover = amount - toDeliver;
                long delivered = toDeliver > 0L ? (link != null ? link.insert(actualIncoming, toDeliver, type) : 0L) : 0L;
                inserted = delivered + leftover;

                if (type == Actionable.MODULATE) {
                    if (leftover > 0L) {
                        inventory.insert(actualIncoming, leftover, Actionable.MODULATE);
                    }
                    postChange(matchedWaitingKey);
                    if (!actualIncoming.equals(matchedWaitingKey)) {
                        postChange(actualIncoming);
                    }
                    remainingAmountBig = remainingAmountBig.subtract(BigInteger.valueOf(toDeliver)).max(BigInteger.ZERO);
                    remainingAmount = GenesisTierHelper.clampToPositiveLong(remainingAmountBig);
                    if (remainingAmountBig.signum() <= 0) {
                        finishJob(true);
                    }
                }
            }
        } else {
            if (type == Actionable.MODULATE) {
                inventory.insert(actualIncoming, amount, Actionable.MODULATE);
                if (!actualIncoming.equals(matchedWaitingKey)) {
                    postChange(matchedWaitingKey);
                }
            }
        }

        return inserted;
    }

    public boolean isCyclicJob() {
        return cyclicJob;
    }

    public long getRemainingFinalInputNeed() {
        return remainingFinalInputNeed;
    }

    public record StatusItemSnapshot(
            AEKey what,
            long stored,
            long active,
            long pending,
            BigInteger storedBig,
            BigInteger activeBig,
            BigInteger pendingBig
    ) {
    }

    public java.util.List<StatusItemSnapshot> buildStatusItemSnapshot(int maxEntries) {
        KeyCounter all = new KeyCounter();
        getAllItems(all);
        java.util.List<StatusItemSnapshot> out = new java.util.ArrayList<>(Math.min(maxEntries, all.size()));
        for (var entry : all) {
            AEKey key = entry.getKey();
            BigInteger storedBig = getStoredBig(key);
            BigInteger activeBig = getWaitingForBig(key);
            BigInteger pendingBig = getPendingOutputsBig(key);
            if (storedBig.signum() <= 0 && activeBig.signum() <= 0 && pendingBig.signum() <= 0) {
                continue;
            }
            out.add(new StatusItemSnapshot(
                    key,
                    GenesisTierHelper.clampToPositiveLong(storedBig),
                    GenesisTierHelper.clampToPositiveLong(activeBig),
                    GenesisTierHelper.clampToPositiveLong(pendingBig),
                    storedBig,
                    activeBig,
                    pendingBig));
        }
        out.sort((a, b) -> {
            int ca = b.activeBig.add(b.pendingBig).compareTo(a.activeBig.add(a.pendingBig));
            if (ca != 0) return ca;
            return b.storedBig.compareTo(a.storedBig);
        });
        return out.size() > maxEntries ? out.subList(0, maxEntries) : out;
    }

    private static long computePatternFinalInputNeed(IPatternDetails details, long times, AEKey finalWhat) {
        long perRun = 0L;
        for (IPatternDetails.IInput input : details.getInputs()) {
            var possible = input.getPossibleInputs();
            if (possible != null && possible.length > 0 && finalWhat.equals(possible[0].what())) {
                perRun = TimeTracker.satAdd(perRun, safeMul(possible[0].amount(), input.getMultiplier()));
            }
        }
        return safeMul(perRun, times);
    }

    private void finishJob(boolean success) {
        if (!hasActiveJob) {
            return;
        }
        if (link != null) {
            if (success) {
                link.markDone();
            } else {
                link.cancel();
            }
        }

        waitingFor.clear();
        waitingForBig.clear();
        ignoreNbtWaiting.clear();
        for (var entry : tasks.entrySet()) {
            for (var output : entry.getKey().getOutputs()) {
                postChange(output.what());
            }
        }
        tasks.clear();

        notifyJobOwner(success ? CraftingJobStatusPacket.Status.FINISHED : CraftingJobStatusPacket.Status.CANCELLED);

        this.hasActiveJob = false;
        this.cyclicJob = false;
        this.remainingFinalInputNeed = 0L;
        this.link = null;
        this.finalOutput = null;
        this.remainingAmount = 0L;
        this.targetAmountBig = BigInteger.ZERO;
        this.remainingAmountBig = BigInteger.ZERO;
        this.suspended = false;

        // Discard synthetic infinite-cell working buffers before returning finite items to ME storage
        if (!infiniteFundedKeys.isEmpty()) {
            for (AEKey infKey : infiniteFundedKeys) {
                long buf = inventory.extract(infKey, Long.MAX_VALUE, Actionable.SIMULATE);
                if (buf > 0L) {
                    inventory.extract(infKey, buf, Actionable.MODULATE);
                }
                bigInventory.remove(infKey);
            }
            infiniteFundedKeys.clear();
        }
        if (!bigInventory.isEmpty()) {
            IGrid grid = controller.getMainNode().getGrid();
            if (grid != null) {
                var storage = grid.getStorageService().getInventory();
                var itBig = bigInventory.entrySet().iterator();
                while (itBig.hasNext()) {
                    var e = itBig.next();
                    BigInteger rem = GenesisTierHelper.insertBigIntToGrid(
                            grid, storage, e.getKey(), e.getValue(), Actionable.MODULATE, controller.getActionSource());
                    if (rem.signum() <= 0) {
                        itBig.remove();
                    } else {
                        e.setValue(rem);
                    }
                }
            }
        }

        storeItems();
        if (isReadyForDisposal()) {
            controller.onSubCpuDisposed(this);
        } else {
            cantStoreItems = true;
        }
    }

    public void storeItems() {
        if (hasActiveJob || inventory.list.isEmpty()) {
            return;
        }
        IGrid grid = controller.getMainNode().getGrid();
        if (grid == null) {
            return;
        }
        var storage = grid.getStorageService().getInventory();
        for (var entry : inventory.list) {
            postChange(entry.getKey());
            long inserted = storage.insert(entry.getKey(), entry.getLongValue(),
                    Actionable.MODULATE, controller.getActionSource());
            entry.setValue(entry.getLongValue() - inserted);
        }
        inventory.list.removeZeros();
        controller.setChanged();
    }

    public long getStored(AEKey template) {
        return inventory.extract(template, Long.MAX_VALUE, Actionable.SIMULATE);
    }

    public BigInteger getStoredBig(AEKey template) {
        long base = getStored(template);
        BigInteger extra = bigInventory.get(template);
        if (extra == null || extra.signum() <= 0) {
            return BigInteger.valueOf(base);
        }
        return BigInteger.valueOf(base).add(extra);
    }

    public long getWaitingFor(AEKey template) {
        return hasActiveJob ? waitingFor.extract(template, Long.MAX_VALUE, Actionable.SIMULATE) : 0L;
    }

    public BigInteger getWaitingForBig(AEKey template) {
        if (!hasActiveJob) {
            return BigInteger.ZERO;
        }
        BigInteger big = waitingForBig.get(template);
        if (big != null && big.signum() > 0) {
            return big;
        }
        return BigInteger.valueOf(getWaitingFor(template));
    }

    public void getAllWaitingFor(Set<AEKey> out) {
        if (hasActiveJob) {
            for (var entry : waitingFor.list) {
                out.add(entry.getKey());
            }
            out.addAll(waitingForBig.keySet());
        }
    }

    public BigInteger getPendingOutputsBig(AEKey template) {
        BigInteger count = BigInteger.ZERO;
        if (hasActiveJob) {
            for (var t : tasks.entrySet()) {
                BigInteger times = t.getValue().value;
                if (times == null || times.signum() <= 0) continue;
                for (var output : t.getKey().getOutputs()) {
                    if (template.matches(output)) {
                        count = count.add(BigInteger.valueOf(Math.max(0L, output.amount())).multiply(times));
                    }
                }
            }
        }
        return count;
    }

    public long getPendingOutputs(AEKey template) {
        long count = 0L;
        if (hasActiveJob) {
            for (var t : tasks.entrySet()) {
                long times = GenesisTierHelper.clampToPositiveLong(t.getValue().value);
                for (var output : t.getKey().getOutputs()) {
                    if (template.matches(output)) {
                        count = TimeTracker.satAdd(count, safeMul(output.amount(), times));
                    }
                }
            }
        }
        return count;
    }

    private void postChange(AEKey what) {
        lastModifiedOnTick = TickHandler.instance().getCurrentTick();
        for (var listener : listeners) {
            listener.accept(what);
        }
    }

    private void notifyJobOwner(CraftingJobStatusPacket.Status status) {
        lastModifiedOnTick = TickHandler.instance().getCurrentTick();
        if (playerId == null || finalOutput == null || link == null) {
            return;
        }
        Level lvl = controller.getLevel();
        if (lvl == null || lvl.getServer() == null) {
            return;
        }
        ServerPlayer connected = IPlayerRegistry.getConnected(lvl.getServer(), playerId);
        if (connected != null) {
            ClientboundPacket msg = new CraftingJobStatusPacket(
                    link.getCraftingID(),
                    finalOutput.what(),
                    finalOutput.amount(),
                    remainingAmount,
                    status
            );
            connected.connection.send(msg);
        }
    }

    private static long safeMul(long a, long b) {
        if (a <= 0L || b <= 0L) return 0L;
        if (a > Long.MAX_VALUE / b) return Long.MAX_VALUE;
        return a * b;
    }

    // ==================== NBT Persistence ====================

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("SubId", subId);
        tag.putLong("AllocatedBytes", allocatedBytes);
        tag.putString("AllocatedBytesBig", allocatedBytesBig.toString());
        tag.putBoolean("Deducted", deductedFromMain);
        tag.put("Inventory", inventory.writeToNBT(registries));
        if (hasActiveJob && finalOutput != null && link != null) {
            CompoundTag jobTag = new CompoundTag();
            CompoundTag linkTag = new CompoundTag();
            link.writeToNBT(linkTag);
            jobTag.put("link", linkTag);
            jobTag.put("finalOutput", GenericStack.writeTag(registries, finalOutput));
            jobTag.put("waitingFor", waitingFor.writeToNBT(registries));
            jobTag.put("timeTracker", timeTracker.writeToNBT());
            jobTag.putLong("remainingAmount", remainingAmount);
            jobTag.putString("targetAmountBig", targetAmountBig.toString());
            jobTag.putString("remainingAmountBig", remainingAmountBig.toString());
            if (playerId != null) {
                jobTag.putInt("playerId", playerId);
            }
            jobTag.putBoolean("suspended", suspended);
            jobTag.putBoolean("cyclicJob", cyclicJob);
            jobTag.putLong("remainingFinalInputNeed", remainingFinalInputNeed);

            ListTag tasksTag = new ListTag();
            for (var e : tasks.entrySet()) {
                CompoundTag item = e.getKey().getDefinition().toTag(registries);
                item.putLong("#craftingProgress", GenesisTierHelper.clampToPositiveLong(e.getValue().value));
                item.putString("#craftingProgressBig", e.getValue().value.toString());
                tasksTag.add(item);
            }
            jobTag.put("tasks", tasksTag);
            if (!ignoreNbtWaiting.isEmpty()) {
                ListTag ignoreTag = new ListTag();
                for (var e : ignoreNbtWaiting.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null && e.getValue() > 0L) {
                        CompoundTag entryTag = new CompoundTag();
                        entryTag.put("key", e.getKey().toTagGeneric(registries));
                        entryTag.putLong("amount", e.getValue());
                        ignoreTag.add(entryTag);
                    }
                }
                jobTag.put("ignoreNbtWaiting", ignoreTag);
            }
            tag.put("Job", jobTag);
        }
        return tag;
    }

    @Nullable
    public static SomniumSubCraftingCpu load(
            SomniumPlanisphereControllerBlockEntity controller,
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        UUID id = tag.hasUUID("SubId") ? tag.getUUID("SubId") : UUID.randomUUID();
        long bytes = Math.max(0L, tag.getLong("AllocatedBytes"));
        BigInteger bytesBig = BigInteger.valueOf(bytes);
        if (tag.contains("AllocatedBytesBig", Tag.TAG_STRING)) {
            try {
                BigInteger parsed = new BigInteger(tag.getString("AllocatedBytesBig"));
                if (parsed.signum() >= 0) bytesBig = parsed;
            } catch (NumberFormatException ignored) {
            }
        }
        boolean deducted = tag.getBoolean("Deducted");

        SomniumSubCraftingCpu sub = new SomniumSubCraftingCpu(controller, id, bytesBig, deducted);
        sub.inventory.readFromNBT(tag.getList("Inventory", Tag.TAG_COMPOUND), registries);

        if (tag.contains("Job", Tag.TAG_COMPOUND)) {
            CompoundTag jobTag = tag.getCompound("Job");
            GenericStack out = GenericStack.readTag(registries, jobTag.getCompound("finalOutput"));
            if (out != null) {
                sub.finalOutput = out;
                sub.remainingAmount = Math.max(0L, jobTag.getLong("remainingAmount"));
                sub.targetAmountBig = BigInteger.valueOf(Math.max(1L, out.amount()));
                if (jobTag.contains("targetAmountBig", Tag.TAG_STRING)) {
                    try {
                        BigInteger parsed = new BigInteger(jobTag.getString("targetAmountBig"));
                        if (parsed.signum() > 0) sub.targetAmountBig = parsed;
                    } catch (NumberFormatException ignored) {
                    }
                }
                sub.remainingAmountBig = BigInteger.valueOf(sub.remainingAmount);
                if (jobTag.contains("remainingAmountBig", Tag.TAG_STRING)) {
                    try {
                        BigInteger parsed = new BigInteger(jobTag.getString("remainingAmountBig"));
                        if (parsed.signum() >= 0) sub.remainingAmountBig = parsed;
                    } catch (NumberFormatException ignored) {
                    }
                }
                sub.link = new CraftingLink(jobTag.getCompound("link"), sub);
                sub.waitingFor.readFromNBT(jobTag.getList("waitingFor", Tag.TAG_COMPOUND), registries);
                for (var we : sub.waitingFor.list) {
                    if (we.getLongValue() > 0L) {
                        sub.waitingForBig.put(we.getKey(), BigInteger.valueOf(we.getLongValue()));
                    }
                }
                if (jobTag.contains("ignoreNbtWaiting", Tag.TAG_LIST)) {
                    ListTag ignoreTag = jobTag.getList("ignoreNbtWaiting", Tag.TAG_COMPOUND);
                    for (int i = 0; i < ignoreTag.size(); i++) {
                        CompoundTag entryTag = ignoreTag.getCompound(i);
                        AEKey k = AEKey.fromTagGeneric(registries, entryTag.getCompound("key"));
                        long amt = entryTag.getLong("amount");
                        if (k != null && amt > 0L) {
                            sub.ignoreNbtWaiting.merge(k, amt, TimeTracker::satAdd);
                        }
                    }
                }
                sub.timeTracker = new TimeTracker(jobTag.getCompound("timeTracker"));
                sub.playerId = jobTag.contains("playerId", Tag.TAG_INT) ? jobTag.getInt("playerId") : null;
                sub.suspended = jobTag.getBoolean("suspended");
                sub.cyclicJob = jobTag.getBoolean("cyclicJob");
                boolean hasSavedNeed = jobTag.contains("remainingFinalInputNeed", Tag.TAG_LONG);
                sub.remainingFinalInputNeed = hasSavedNeed ? Math.max(0L, jobTag.getLong("remainingFinalInputNeed")) : 0L;

                ListTag tasksTag = jobTag.getList("tasks", Tag.TAG_COMPOUND);
                Level lvl = controller.getLevel();
                if (lvl != null) {
                    for (int i = 0; i < tasksTag.size(); i++) {
                        CompoundTag item = tasksTag.getCompound(i);
                        AEItemKey patKey = AEItemKey.fromTag(registries, item);
                        IPatternDetails details = PatternDetailsHelper.decodePattern(patKey, lvl);
                        if (details != null) {
                            TaskProgress tp = new TaskProgress();
                            tp.value = BigInteger.valueOf(Math.max(0L, item.getLong("#craftingProgress")));
                            if (item.contains("#craftingProgressBig", Tag.TAG_STRING)) {
                                try {
                                    BigInteger parsed = new BigInteger(item.getString("#craftingProgressBig"));
                                    if (parsed.signum() >= 0) tp.value = parsed;
                                } catch (NumberFormatException ignored) {
                                }
                            }
                            if (tp.value.signum() > 0) {
                                sub.tasks.put(details, tp);
                                if (sub.cyclicJob && !hasSavedNeed) {
                                    sub.remainingFinalInputNeed = TimeTracker.satAdd(
                                            sub.remainingFinalInputNeed,
                                            computePatternFinalInputNeed(details, GenesisTierHelper.clampToPositiveLong(tp.value), out.what())
                                    );
                                }
                            }
                        }
                    }
                }
                sub.hasActiveJob = true;
            }
        }
        if (sub.isReadyForDisposal()) {
            return null;
        }
        return sub;
    }

    /**
     * Re-decodes persisted pattern tasks once the controller has a valid {@link Level} on first tick,
     * if {@code loadAdditional} ran before {@code level} was assigned.
     */
    public void rehydrateLinksOnGridReady(CraftingService service) {
        if (hasActiveJob && link != null) {
            service.addLink(link);
        }
    }
}
