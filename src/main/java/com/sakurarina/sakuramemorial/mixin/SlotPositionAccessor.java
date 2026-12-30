package com.sakurarina.sakuramemorial.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Allows client screens to dynamically reposition container {@link Slot} coordinates
 * (and move scrolled-out slots off-screen) across AE2-style 4 GUI length modes
 * ({@code SHORT / MEDIUM / TALL / FULL}).
 */
@Mixin(Slot.class)
public interface SlotPositionAccessor {

    @Accessor("x")
    @Mutable
    void sakuramemorial$setX(int x);

    @Accessor("y")
    @Mutable
    void sakuramemorial$setY(int y);
}
