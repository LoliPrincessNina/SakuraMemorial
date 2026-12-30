package com.sakurarina.sakuramemorial.mixin;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.crafting.ICraftingWatcherNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.crafting.CraftingLink;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.me.helpers.InterestManager;
import appeng.me.helpers.StackWatcher;
import appeng.me.service.CraftingService;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.sakurarina.sakuramemorial.ae2.crafting.ISomniumCraftingCpu;
import com.sakurarina.sakuramemorial.ae2.crafting.SomniumSubCraftingCpu;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Integrates <b>Somnium Planisphere</b> dynamic-splitting Crafting CPUs cleanly
 * into AE2's
 * {@link CraftingService} while preserving compatibility with:
 * <ul>
 * <li>Vanilla AE2 Crafting CPUs and Molecular Assemblers</li>
 * <li>ExtendedAE Extended Molecular Assemblers and Assembler Matrices</li>
 * <li>AdvancedAE Quantum Computers</li>
 * <li>Neo ECO AE Extension (ECO) and Neo ECO Prototype (ECOP), when
 * installed</li>
 * </ul>
 * Explicitly targeted non-Somnium CPUs are never intercepted, and
 * auto-selection yields cleanly
 * whenever no Somnium CPU qualifies or wins selection.
 */
@Mixin(value = CraftingService.class, remap = false)
public abstract class CraftingServiceMixin {

    @Shadow
    @Final
    private Set<CraftingCPUCluster> craftingCPUClusters;

    @Shadow
    @Final
    private IGrid grid;

    @Shadow
    @Final
    private IEnergyService energyGrid;

    @Shadow
    @Final
    private Set<AEKey> currentlyCrafting;

    @Shadow
    @Final
    private Multimap<AEKey, StackWatcher<ICraftingWatcherNode>> interests;

    @Shadow
    @Final
    private InterestManager<StackWatcher<ICraftingWatcherNode>> interestManager;

    @Shadow
    private boolean updateList;

    @Shadow
    public abstract void addLink(CraftingLink link);

    @Unique
    private final Set<AEKey> sakuramemorial$somniumCrafting = new HashSet<>();

    @Unique
    private long sakuramemorial$lastSomniumChangeTick = -1L;

    @Unique
    private static final Comparator<ICraftingCPU> SAKURAMEMORIAL$FAST_FIRST = Comparator
            .comparing((ICraftingCPU c) -> c instanceof ISomniumCraftingCpu s
                    ? s.getCoProcessorsBig()
                    : java.math.BigInteger.valueOf(Math.max(0, c.getCoProcessors())))
            .reversed()
            .thenComparingLong(ICraftingCPU::getAvailableStorage);

    @Unique
    private static final Comparator<ICraftingCPU> SAKURAMEMORIAL$FAST_LAST = Comparator
            .comparing((ICraftingCPU c) -> c instanceof ISomniumCraftingCpu s
                    ? s.getCoProcessorsBig()
                    : java.math.BigInteger.valueOf(Math.max(0, c.getCoProcessors())))
            .thenComparingLong(ICraftingCPU::getAvailableStorage);

    @Unique
    private List<SomniumPlanisphereControllerBlockEntity> sakuramemorial$getPlanispheres() {
        List<SomniumPlanisphereControllerBlockEntity> list = new ArrayList<>();
        for (SomniumPlanisphereControllerBlockEntity ctrl : this.grid
                .getMachines(SomniumPlanisphereControllerBlockEntity.class)) {
            if (ctrl != null && ctrl.isFormed() && ctrl.isGridOnline()) {
                list.add(ctrl);
            }
        }
        return list;
    }

    @Inject(method = "addNode", at = @At("TAIL"))
    private void sakuramemorial$onAddNode(IGridNode gridNode, @Nullable CompoundTag savedData, CallbackInfo ci) {
        if (gridNode.getOwner() instanceof SomniumPlanisphereControllerBlockEntity) {
            this.updateList = true;
        }
    }

    @Inject(method = "removeNode", at = @At("TAIL"))
    private void sakuramemorial$onRemoveNode(IGridNode gridNode, CallbackInfo ci) {
        if (gridNode.getOwner() instanceof SomniumPlanisphereControllerBlockEntity) {
            this.updateList = true;
        }
    }

    @Inject(method = "updateCPUClusters", at = @At("TAIL"))
    private void sakuramemorial$onUpdateCPUClusters(CallbackInfo ci) {
        for (SomniumPlanisphereControllerBlockEntity ctrl : sakuramemorial$getPlanispheres()) {
            for (SomniumSubCraftingCpu sub : ctrl.getActiveSubCpus()) {
                if (sub.getLastLink() instanceof CraftingLink cl) {
                    this.addLink(cl);
                }
            }
        }
        this.sakuramemorial$lastSomniumChangeTick = -1L;
    }

    @Inject(method = "onServerEndTick", at = @At("TAIL"))
    private void sakuramemorial$onServerEndTick(CallbackInfo ci) {
        List<SomniumPlanisphereControllerBlockEntity> planispheres = sakuramemorial$getPlanispheres();
        if (planispheres.isEmpty() && sakuramemorial$somniumCrafting.isEmpty()) {
            return;
        }

        CraftingService self = (CraftingService) (Object) this;
        long latestChange = 0L;
        for (SomniumPlanisphereControllerBlockEntity ctrl : planispheres) {
            // Iterate snapshot because completed sub-CPUs dispose themselves immediately
            for (SomniumSubCraftingCpu sub : List.copyOf(ctrl.getActiveSubCpus())) {
                sub.tickCraftingLogic(this.energyGrid, self);
                latestChange = Math.max(latestChange, sub.getLastModifiedOnTick());
            }
        }

        // Recompute Somnium waiting-for keys whenever sub-CPUs changed or vanilla
        // rebuilt currentlyCrafting
        boolean vanillaClearedOurs = !sakuramemorial$somniumCrafting.isEmpty()
                && !this.currentlyCrafting.containsAll(sakuramemorial$somniumCrafting);

        if (latestChange != sakuramemorial$lastSomniumChangeTick || vanillaClearedOurs) {
            sakuramemorial$lastSomniumChangeTick = latestChange;

            Set<AEKey> prev = sakuramemorial$somniumCrafting.isEmpty()
                    ? Set.of()
                    : new HashSet<>(sakuramemorial$somniumCrafting);
            sakuramemorial$somniumCrafting.clear();

            for (SomniumPlanisphereControllerBlockEntity ctrl : planispheres) {
                for (SomniumSubCraftingCpu sub : ctrl.getActiveSubCpus()) {
                    sub.getAllWaitingFor(sakuramemorial$somniumCrafting);
                }
            }

            // Keep AE2's currentlyCrafting accurate (retain vanilla + addon CPU keys +
            // current Somnium keys)
            if (!prev.isEmpty()) {
                for (AEKey oldKey : Sets.difference(prev, sakuramemorial$somniumCrafting)) {
                    if (self.getRequestedAmount(oldKey) <= 0L) {
                        this.currentlyCrafting.remove(oldKey);
                    }
                }
            }
            this.currentlyCrafting.addAll(sakuramemorial$somniumCrafting);

            if (!this.interests.isEmpty() && !(prev.isEmpty() && sakuramemorial$somniumCrafting.isEmpty())) {
                Set<AEKey> changed = new HashSet<>();
                changed.addAll(Sets.difference(prev, sakuramemorial$somniumCrafting));
                changed.addAll(Sets.difference(sakuramemorial$somniumCrafting, prev));
                for (AEKey what : changed) {
                    for (var watcher : this.interestManager.get(what)) {
                        watcher.getHost().onRequestChange(what);
                    }
                    for (var watcher : this.interestManager.getAllStacksWatchers()) {
                        watcher.getHost().onRequestChange(what);
                    }
                }
            }
        }
    }

    @Unique
    private static final ThreadLocal<Boolean> SAKURAMEMORIAL$IN_INSERT_INTO_CPUS = ThreadLocal
            .withInitial(() -> Boolean.FALSE);

    @Inject(method = "insertIntoCpus", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$onInsertIntoCpus(
            AEKey what, long amount, Actionable type, CallbackInfoReturnable<Long> cir) {
        if (SAKURAMEMORIAL$IN_INSERT_INTO_CPUS.get() || what == null || amount <= 0L) {
            return;
        }
        List<SomniumPlanisphereControllerBlockEntity> planispheres = sakuramemorial$getPlanispheres();
        if (planispheres.isEmpty()) {
            return;
        }
        long accepted = 0L;
        for (SomniumPlanisphereControllerBlockEntity ctrl : planispheres) {
            for (SomniumSubCraftingCpu sub : List.copyOf(ctrl.getActiveSubCpus())) {
                if (accepted >= amount) {
                    break;
                }
                long before = accepted;
                accepted += sub.insert(what, amount - accepted, type);
                if (accepted > before && type == Actionable.MODULATE) {
                    com.sakurarina.sakuramemorial.SakuraMemorial.LOGGER.debug(
                            "[SomniumCPU] insertIntoCpus ACCEPTED {}x {} into sub-CPU {} (remaining={})",
                            accepted - before, what, sub.getSubId(), amount - accepted);
                }
            }
            if (accepted >= amount) {
                break;
            }
        }
        if (accepted <= 0L) {
            // Nothing accepted by Somnium -> let vanilla, AdvancedAE, ECO, etc. run
            // untouched.
            return;
        }
        if (accepted >= amount) {
            cir.setReturnValue(accepted);
            return;
        }
        // Partially accepted -> forward the remainder to vanilla / AdvancedAE / ECO
        // with re-entrancy guard.
        SAKURAMEMORIAL$IN_INSERT_INTO_CPUS.set(Boolean.TRUE);
        try {
            long rest = ((CraftingService) (Object) this).insertIntoCpus(what, amount - accepted, type);
            cir.setReturnValue(accepted + rest);
        } finally {
            SAKURAMEMORIAL$IN_INSERT_INTO_CPUS.set(Boolean.FALSE);
        }
    }

    @Inject(method = "submitJob", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$onSubmitJob(
            ICraftingPlan job,
            ICraftingRequester requestingMachine,
            ICraftingCPU target,
            boolean prioritizePower,
            IActionSource src,
            CallbackInfoReturnable<ICraftingSubmitResult> cir) {
        if (job.simulation()) {
            return;
        }
        if (target instanceof ISomniumCraftingCpu somniumCpu) {
            cir.setReturnValue(somniumCpu.submitJob(this.grid, job, src, requestingMachine));
            return;
        }
        // Never intercept an explicitly targeted non-Somnium CPU (vanilla AE2, AAE
        // Quantum Computer, ECO, etc.)
        if (target != null) {
            return;
        }

        // Auto-select across vanilla CraftingCPUClusters and Somnium Planisphere main
        // CPUs.
        // Only cancel vanilla/addon dispatch when a Somnium Planisphere CPU actually
        // qualifies AND wins;
        // otherwise return so AE2, AdvancedAE, and ECO/ECOP run their own selection
        // logic unimpeded.
        List<SomniumPlanisphereControllerBlockEntity> planispheres = sakuramemorial$getPlanispheres();
        if (planispheres.isEmpty()) {
            return;
        }

        // Auto-select across ALL idle CPUs exposed on this network (vanilla AE2,
        // AdvancedAE Quantum Computer,
        // NeoECO, AE2LT, and Somnium Planisphere main CPUs). Only cancel dispatch when
        // a Somnium CPU actually wins.
        List<ICraftingCPU> valid = new ArrayList<>();
        boolean anyValidSomnium = false;

        for (ICraftingCPU cpu : ((CraftingService) (Object) this).getCpus()) {
            if (cpu == null || cpu.isBusy() || cpu.getAvailableStorage() < job.bytes()) {
                continue;
            }
            if (cpu instanceof CraftingCPUCluster cluster) {
                if (!cluster.isActive() || !cluster.canBeAutoSelectedFor(src)) {
                    continue;
                }
            } else if (cpu instanceof ISomniumCraftingCpu somnium) {
                if (!somnium.isMainCpu() || !somnium.isActive() || !somnium.canBeAutoSelectedFor(src)) {
                    continue;
                }
                anyValidSomnium = true;
            } else {
                // Respect selection mode on third-party CPUs (AdvancedAE / NeoECO / etc.)
                var mode = cpu.getSelectionMode();
                boolean allowed = switch (mode) {
                    case ANY -> true;
                    case PLAYER_ONLY -> src.player().isPresent();
                    case MACHINE_ONLY -> src.player().isEmpty();
                };
                if (!allowed) {
                    continue;
                }
            }
            valid.add(cpu);
        }

        if (!anyValidSomnium || valid.isEmpty()) {
            return;
        }

        valid.sort((a, b) -> {
            boolean firstPref = sakuramemorial$isPreferred(a, src);
            boolean secondPref = sakuramemorial$isPreferred(b, src);
            if (firstPref != secondPref) {
                return Boolean.compare(secondPref, firstPref);
            }
            return prioritizePower
                    ? SAKURAMEMORIAL$FAST_FIRST.compare(a, b)
                    : SAKURAMEMORIAL$FAST_LAST.compare(a, b);
        });

        ICraftingCPU chosen = valid.getFirst();
        if (chosen instanceof ISomniumCraftingCpu somniumCpu) {
            cir.setReturnValue(somniumCpu.submitJob(this.grid, job, src, requestingMachine));
        }
        // If a vanilla cluster won, let vanilla (and AAE/ECO mixins) handle dispatch
        // normally.
    }

    @Unique
    private static boolean sakuramemorial$isPreferred(ICraftingCPU cpu, IActionSource src) {
        if (cpu instanceof CraftingCPUCluster cluster) {
            return cluster.isPreferredFor(src);
        }
        if (cpu instanceof ISomniumCraftingCpu somnium) {
            return somnium.isPreferredFor(src);
        }
        return false;
    }

    @Inject(method = "getCpus", at = @At("RETURN"), cancellable = true)
    private void sakuramemorial$onGetCpus(CallbackInfoReturnable<ImmutableSet<ICraftingCPU>> cir) {
        List<SomniumPlanisphereControllerBlockEntity> planispheres = sakuramemorial$getPlanispheres();
        if (planispheres.isEmpty()) {
            return;
        }
        ImmutableSet.Builder<ICraftingCPU> builder = ImmutableSet.builder();
        builder.addAll(cir.getReturnValue());
        for (SomniumPlanisphereControllerBlockEntity ctrl : planispheres) {
            builder.add(ctrl.getMainCpu());
            for (SomniumSubCraftingCpu sub : ctrl.getActiveSubCpus()) {
                builder.add(sub);
            }
        }
        cir.setReturnValue(builder.build());
    }

    @Inject(method = "getRequestedAmount", at = @At("RETURN"), cancellable = true)
    private void sakuramemorial$onGetRequestedAmount(AEKey what, CallbackInfoReturnable<Long> cir) {
        long total = cir.getReturnValue();
        for (SomniumPlanisphereControllerBlockEntity ctrl : sakuramemorial$getPlanispheres()) {
            for (SomniumSubCraftingCpu sub : ctrl.getActiveSubCpus()) {
                long add = sub.getWaitingFor(what);
                long sum = total + add;
                total = ((total ^ sum) & (add ^ sum)) < 0L ? Long.MAX_VALUE : sum;
            }
        }
        cir.setReturnValue(total);
    }

    @Inject(method = "hasCpu", at = @At("RETURN"), cancellable = true)
    private void sakuramemorial$onHasCpu(ICraftingCPU cpu, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        if (cpu instanceof ISomniumCraftingCpu) {
            for (SomniumPlanisphereControllerBlockEntity ctrl : sakuramemorial$getPlanispheres()) {
                if (ctrl.ownsCpu(cpu)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }
}
