package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.event.CosmiliteOmniToolExtraEvents;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies {@link Player#noPhysics} immediately after vanilla resets {@code this.noPhysics = this.isSpectator()}
 * at the top of {@link Player#tick()}, so Cosmilite Omni-Tool's Free Phase (noclip) mode works smoothly on
 * both client and server movement ticks.
 */
@Mixin(Player.class)
public abstract class PlayerPhaseMixin {

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void sakuramemorial$applyOmniToolPhase(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.isSpectator()) {
            return;
        }
        // Flight Lock: whenever the player has creative flight capability, keep flight locked on
        if (CosmiliteOmniToolExtraEvents.hasActiveFlightLock(self)) {
            if (!self.getAbilities().flying) {
                self.getAbilities().flying = true;
                if (!self.level().isClientSide) {
                    self.onUpdateAbilities();
                }
            }
        }
        // Free Phase (noclip): ONLY active while flying
        if (self.getAbilities().flying && CosmiliteOmniToolExtraEvents.hasEnabledPhaseTool(self)) {
            self.noPhysics = true;
        }
    }
}
