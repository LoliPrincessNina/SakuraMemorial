package com.loliprincessnina.sakuramemorial.mixin;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.lang.reflect.Method;

/**
 * Mirrors AE2's world-height upward Annihilation Plane Sky Stone Dust generation:
 * in the Nether ({@code minecraft:the_nether}), placing an ME Annihilation Plane facing UP
 * at max build height generates {@link ModItems#ASTRAL_DUST} instead of Sky Stone Dust.
 */
@Mixin(targets = "appeng.parts.automation.AnnihilationPlanePart", remap = false)
public abstract class AnnihilationPlanePartMixin {

    @Unique
    private static volatile Method sakuramemorial$getBlockEntityMethod;

    @ModifyArg(
            method = "addToWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/stacks/AEItemKey;of(Lnet/minecraft/world/level/ItemLike;)Lappeng/api/stacks/AEItemKey;"
            ),
            index = 0
    )
    private ItemLike sakuramemorial$replaceSkyDustWithAstralDustInNether(ItemLike original) {
        BlockEntity host = sakuramemorial$resolveHostBlockEntity(this);
        if (host != null && host.getLevel() != null && host.getLevel().dimension() == Level.NETHER) {
            return ModItems.ASTRAL_DUST.get();
        }
        return original;
    }

    @Unique
    private static BlockEntity sakuramemorial$resolveHostBlockEntity(Object part) {
        try {
            Method m = sakuramemorial$getBlockEntityMethod;
            if (m == null) {
                m = part.getClass().getMethod("getBlockEntity");
                sakuramemorial$getBlockEntityMethod = m;
            }
            Object res = m.invoke(part);
            return res instanceof BlockEntity be ? be : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
