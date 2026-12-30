package com.sakurarina.sakuramemorial.mixin;

import appeng.api.storage.MEStorage;
import appeng.api.storage.SupplierStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

@Mixin(value = SupplierStorage.class, remap = false)
public interface SupplierStorageAccessor {

    @Accessor("supplier")
    Supplier<MEStorage> sakuramemorial$getSupplier();
}
