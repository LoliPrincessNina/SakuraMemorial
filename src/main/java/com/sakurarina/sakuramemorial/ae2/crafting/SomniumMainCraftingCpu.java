package com.sakurarina.sakuramemorial.ae2.crafting;

import appeng.api.config.CpuSelectionMode;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CraftingJobStatus;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.menu.me.common.IncrementalUpdateHelper;
import appeng.menu.me.crafting.CraftingStatus;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * The single primary Crafting CPU exposed to the AE2 network by a formed
 * {@link SomniumPlanisphereControllerBlockEntity}.
 * <p>
 * Remains idle and selectable until the thread limit (4 without Thread Unit; unlimited with Thread Unit)
 * is reached, dynamically splitting a {@link SomniumSubCraftingCpu} for each accepted crafting order.
 */
public final class SomniumMainCraftingCpu implements ISomniumCraftingCpu {

    private final SomniumPlanisphereControllerBlockEntity controller;

    public SomniumMainCraftingCpu(SomniumPlanisphereControllerBlockEntity controller) {
        this.controller = controller;
    }

    public SomniumPlanisphereControllerBlockEntity getController() {
        return controller;
    }

    @Override
    public boolean isActive() {
        return controller.isFormed() && controller.isGridOnline();
    }

    @Override
    public boolean isMainCpu() {
        return true;
    }

    @Override
    public boolean isBusy() {
        return !controller.canAcceptNewThread();
    }

    @Nullable
    @Override
    public CraftingJobStatus getJobStatus() {
        return null;
    }

    @Override
    public void cancelJob() {
        // Primary CPU holds no direct job; individual jobs live on split sub-CPUs.
    }

    @Override
    public long getAvailableStorage() {
        return controller.getAvailableStorageBytes();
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
        return switch (getSelectionMode()) {
            case ANY -> true;
            case PLAYER_ONLY -> source.player().isPresent();
            case MACHINE_ONLY -> source.player().isEmpty();
        };
    }

    @Override
    public boolean isPreferredFor(IActionSource source) {
        return switch (getSelectionMode()) {
            case ANY -> false;
            case PLAYER_ONLY -> source.player().isPresent();
            case MACHINE_ONLY -> source.player().isEmpty();
        };
    }

    @Override
    public boolean isJobSuspended() {
        return false;
    }

    @Override
    public void setJobSuspended(boolean suspended) {
    }

    @Override
    public boolean isCantStoreItems() {
        return false;
    }

    @Override
    public void addListener(Consumer<AEKey> listener) {
    }

    @Override
    public void removeListener(Consumer<AEKey> listener) {
    }

    @Override
    public void getAllItems(KeyCounter out) {
    }

    @Override
    public CraftingStatus buildCraftingStatus(IncrementalUpdateHelper changes) {
        return CraftingStatus.EMPTY;
    }

    @Override
    public ICraftingSubmitResult submitJob(
            IGrid grid,
            ICraftingPlan plan,
            IActionSource src,
            @Nullable ICraftingRequester requester
    ) {
        return controller.submitCraftingJob(grid, plan, src, requester);
    }
}
