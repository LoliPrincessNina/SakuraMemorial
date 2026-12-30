package com.sakurarina.sakuramemorial.mixin;

import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.menu.slot.RestrictedInputSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Minimal accessor exposing AE2's encoded pattern output slot on {@link PatternEncodingTermMenu}
 * so server-side upload handlers read the authoritative server slot stack.
 */
@Mixin(value = PatternEncodingTermMenu.class, remap = false)
public interface PatternEncodingTermMenuAccessor {
    @Accessor("encodedPatternSlot")
    RestrictedInputSlot sakuramemorial$getEncodedPatternSlot();
}
