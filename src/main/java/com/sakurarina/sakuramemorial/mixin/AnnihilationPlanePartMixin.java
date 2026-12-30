package com.sakurarina.sakuramemorial.mixin;

import appeng.api.behaviors.PickupStrategy;
import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.stacks.AEKey;
import appeng.parts.automation.AnnihilationPlanePart;
import com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.UUID;

/**
 * Extends AE2's {@link AnnihilationPlanePart} with:
 * <ol>
 *   <li>Nether top-of-world upward Astral Dust generation (mirroring Sky Stone Dust).</li>
 *   <li>Custom air harvesting (Ethereal Haze, Abyssal Dread, Blight Ichor) on the same 200-tick cycle.</li>
 *   <li>Custom block/fluid harvesting (Weeping Rime, Vitality Prima, Radiant Gleam, liquid XP -&gt; Chrono Echo)
 *       using vanilla Annihilation Plane pickup cycles without dropping normal items.</li>
 * </ol>
 */
@Mixin(value = AnnihilationPlanePart.class, remap = false)
public abstract class AnnihilationPlanePartMixin {

    @Unique
    private int sakuramemorial$airHarvestTicks;

    @Invoker("insertIntoGrid")
    protected abstract long sakuramemorial$insertIntoGrid(AEKey what, long amount, Actionable mode);

    @ModifyArg(
            method = "addToWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/stacks/AEItemKey;of(Lnet/minecraft/world/level/ItemLike;)Lappeng/api/stacks/AEItemKey;"
            ),
            index = 0
    )
    private ItemLike sakuramemorial$replaceSkyDustWithAstralDustInNether(ItemLike original) {
        AnnihilationPlanePart self = (AnnihilationPlanePart) (Object) this;
        BlockEntity host = self.getBlockEntity();
        if (host != null && host.getLevel() != null && host.getLevel().dimension() == Level.NETHER) {
            return ModItems.ASTRAL_DUST.get();
        }
        return original;
    }

    @Inject(method = "addToWorld", at = @At("TAIL"))
    private void sakuramemorial$resetAirHarvestOnAddToWorld(CallbackInfo ci) {
        this.sakuramemorial$airHarvestTicks = 0;
    }

    /**
     * Runs right after vanilla {@code continuousGeneration} (Sky Stone / Astral Dust at world top)
     * and after {@code pickupStrategies.reset()}, right before vanilla {@code tryPickup} loops.
     */
    @Inject(
            method = "tickingRequest",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/parts/automation/AnnihilationPlanePart;getPickupStrategies()Ljava/util/List;",
                    ordinal = 1
            ),
            cancellable = true
    )
    private void sakuramemorial$handleCustomAeKeyHarvest(
            IGridNode node,
            int ticksSinceLastCall,
            CallbackInfoReturnable<TickRateModulation> cir
    ) {
        AnnihilationPlanePart self = (AnnihilationPlanePart) (Object) this;
        BlockEntity host = self.getBlockEntity();
        if (host == null || !(host.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        Direction side = self.getSide();
        BlockPos hostPos = host.getBlockPos();
        BlockPos targetPos = hostPos.relative(side);

        // 1. Air harvesting (configurable cycle, default 200 ticks)
        Optional<AnnihilationPlaneHarvestHelper.AirHarvestOutput> airOut =
                AnnihilationPlaneHarvestHelper.resolveAirHarvest(serverLevel, hostPos, targetPos);
        if (airOut.isPresent()) {
            int interval = Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getAnnihilationAirHarvestIntervalTicks());
            this.sakuramemorial$airHarvestTicks += ticksSinceLastCall;
            if (this.sakuramemorial$airHarvestTicks >= interval) {
                long cycles = this.sakuramemorial$airHarvestTicks / interval;
                long totalAmount = cycles * airOut.get().amountPerCycle();
                if (totalAmount > 0L) {
                    this.sakuramemorial$insertIntoGrid(airOut.get().key(), totalAmount, Actionable.MODULATE);
                }
                this.sakuramemorial$airHarvestTicks -= (int) (cycles * interval);
            }
            cir.setReturnValue(TickRateModulation.IDLE);
            return;
        }

        // Not performing air harvesting -> reset accumulator so stale ticks never leak across block changes
        this.sakuramemorial$airHarvestTicks = 0;

        if (!com.sakurarina.sakuramemorial.config.SakuraServerConfig.isAnnihilationEnableNonAirHarvest()) {
            return;
        }

        // 2. Block / fluid harvesting (vanilla Annihilation Plane URGENT / IDLE lifecycle)
        UUID ownerUuid = node.getOwningPlayerProfileId();
        PickupStrategy.Result result = AnnihilationPlaneHarvestHelper.tryBlockOrFluidHarvest(
                serverLevel,
                targetPos,
                side.getOpposite(),
                ownerUuid,
                node.getGrid().getEnergyService(),
                this::sakuramemorial$insertIntoGrid
        );
        if (result == PickupStrategy.Result.PICKED_UP) {
            cir.setReturnValue(TickRateModulation.URGENT);
        } else if (result == PickupStrategy.Result.CANT_STORE) {
            cir.setReturnValue(TickRateModulation.IDLE);
        }
    }
}
