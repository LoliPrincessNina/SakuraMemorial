package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.KeyCounter;

/**
 * Implemented by {@code NetworkStorageMixin} so {@code StorageServiceMixin} can run the exact same
 * zero-false-positive infinite-cell promotion pass immediately after {@code updateCachedStacks()},
 * even when third-party mods (such as NeoECOAE's {@code NetworkInventoryCache}) bypass
 * {@code NetworkStorage#getAvailableStacks}.
 */
public interface SakuraInfinitePromotable {

    void sakuramemorial$promoteInfiniteStacks(KeyCounter out);
}
