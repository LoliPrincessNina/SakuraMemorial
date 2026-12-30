package com.sakurarina.sakuramemorial.mixin;

import appeng.api.config.CpuSelectionMode;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.core.network.clientbound.CraftingStatusPacket;
import appeng.menu.AEBaseMenu;
import appeng.menu.me.common.IncrementalUpdateHelper;
import appeng.menu.me.crafting.CraftingCPUMenu;
import appeng.menu.me.crafting.CraftingStatus;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sakurarina.sakuramemorial.ae2.crafting.ISomniumCraftingCpu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Allows AE2's native {@link CraftingCPUMenu} and {@code CraftingStatusMenu} to inspect live progress,
 * suspend/resume scheduling, and cancel jobs on dynamically-split Somnium Planisphere sub-CPUs.
 */
@Mixin(value = CraftingCPUMenu.class, remap = false)
public abstract class CraftingCPUMenuMixin extends AEBaseMenu {

    @Shadow
    @Final
    private IncrementalUpdateHelper incrementalUpdateHelper;

    @Shadow
    @Final
    private Consumer<AEKey> cpuChangeListener;

    @Shadow
    private boolean cachedSuspend;

    @Shadow
    public CpuSelectionMode schedulingMode;

    @Shadow
    public boolean cantStoreItems;

    @Unique
    @Nullable
    private ISomniumCraftingCpu sakuramemorial$somniumCpu = null;

    protected CraftingCPUMenuMixin(MenuType<?> menuType, int id, Inventory playerInventory, Object host) {
        super(menuType, id, playerInventory, host);
    }

    @WrapMethod(method = "setCPU")
    private void sakuramemorial$onSetCpu(@Nullable ICraftingCPU c, Operation<Void> original) {
        if (c == this.sakuramemorial$somniumCpu && c != null) {
            return;
        }

        if (this.sakuramemorial$somniumCpu != null) {
            this.sakuramemorial$somniumCpu.removeListener(this.cpuChangeListener);
            this.sakuramemorial$somniumCpu = null;
        }

        if (c instanceof ISomniumCraftingCpu somniumCpu) {
            // Clear vanilla CraftingCPUCluster and any other addon's custom CPU state/listeners first.
            original.call((ICraftingCPU) null);
            this.incrementalUpdateHelper.reset();
            this.cachedSuspend = false;
            this.sakuramemorial$somniumCpu = somniumCpu;

            KeyCounter allItems = new KeyCounter();
            somniumCpu.getAllItems(allItems);
            if (allItems.isEmpty()) {
                sendPacketToClient(new CraftingStatusPacket(this.containerId, CraftingStatus.EMPTY));
            } else {
                for (var entry : allItems) {
                    this.incrementalUpdateHelper.addChange(entry.getKey());
                }
            }
            somniumCpu.addListener(this.cpuChangeListener);
            return;
        }

        original.call(c);
    }

    @Inject(method = "cancelCrafting", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$onCancelCrafting(CallbackInfo ci) {
        if (!isClientSide() && this.sakuramemorial$somniumCpu != null) {
            this.sakuramemorial$somniumCpu.cancelJob();
            ci.cancel();
        }
    }

    @Inject(method = "toggleScheduling", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$onToggleScheduling(CallbackInfo ci) {
        if (!isClientSide() && this.sakuramemorial$somniumCpu != null) {
            this.sakuramemorial$somniumCpu.setJobSuspended(!this.sakuramemorial$somniumCpu.isJobSuspended());
            ci.cancel();
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void sakuramemorial$onRemoved(Player player, CallbackInfo ci) {
        if (this.sakuramemorial$somniumCpu != null) {
            this.sakuramemorial$somniumCpu.removeListener(this.cpuChangeListener);
            this.sakuramemorial$somniumCpu = null;
        }
    }

    @Inject(method = "broadcastChanges", at = @At("HEAD"))
    private void sakuramemorial$onBroadcastChanges(CallbackInfo ci) {
        if (isServerSide() && this.sakuramemorial$somniumCpu != null) {
            this.schedulingMode = this.sakuramemorial$somniumCpu.getSelectionMode();
            this.cantStoreItems = this.sakuramemorial$somniumCpu.isCantStoreItems();

            if (this.incrementalUpdateHelper.hasChanges()
                    || this.cachedSuspend != this.sakuramemorial$somniumCpu.isJobSuspended()) {
                CraftingStatus status = this.sakuramemorial$somniumCpu.buildCraftingStatus(this.incrementalUpdateHelper);
                this.incrementalUpdateHelper.commitChanges();
                this.cachedSuspend = status.isSuspended();
                sendPacketToClient(new CraftingStatusPacket(this.containerId, status));
            }
        }
    }
}
