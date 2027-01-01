package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Client-only Thermal Tracker glow: reveals living entities within a 5-chunk (80-block) sphere
 * exclusively on the wearer's screen.
 */
@Mixin(Minecraft.class)
public abstract class ThermalTrackerClientMixin {

    private static final double THERMAL_RANGE_SQ = 80.0D * 80.0D;

    @SuppressWarnings("resource")
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$thermalTrackerGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = (Minecraft) (Object) this;
        Player viewer = mc.player;
        if (viewer == null || entity == viewer || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (viewer.distanceToSqr(entity) <= THERMAL_RANGE_SQ
                && CuriosBridge.hasEquippedCurio(viewer, ModItems.THERMAL_TRACKER.get())) {
            cir.setReturnValue(true);
        }
    }
}
