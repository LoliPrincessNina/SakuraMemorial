package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Client-only Thermal Tracker outline tinting:
 * Red = hostile, Green = ally, Yellow = neutral.
 */
@Mixin(Entity.class)
public abstract class ThermalTrackerColorMixin {

    private static final double THERMAL_RANGE_SQ = 80.0D * 80.0D;

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$thermalTrackerColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (!self.level().isClientSide || !(self instanceof LivingEntity living)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player viewer = mc.player;
        if (viewer == null || self == viewer || viewer.distanceToSqr(self) > THERMAL_RANGE_SQ) {
            return;
        }
        if (!CuriosBridge.hasEquippedCurio(viewer, ModItems.THERMAL_TRACKER.get())) {
            return;
        }
        if (living instanceof Enemy) {
            cir.setReturnValue(0xFF3838); // Red: hostile
        } else if (living instanceof Player
                || living instanceof AbstractVillager
                || living instanceof IronGolem
                || (living instanceof TamableAnimal pet && pet.isTame())) {
            cir.setReturnValue(0x44FF66); // Green: ally
        } else {
            cir.setReturnValue(0xFFE144); // Yellow: neutral
        }
    }
}
