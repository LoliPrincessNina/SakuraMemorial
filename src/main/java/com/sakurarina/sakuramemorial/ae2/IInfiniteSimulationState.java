package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.AEKey;

/**
 * Duck interface implemented by {@code CraftingSimulationStateMixin} so nested simulation states
 * can query infinite-supply status and merge infinite demands without referencing mixin classes directly.
 */
public interface IInfiniteSimulationState {

    boolean sakuramemorial$isKeyInfinite(AEKey what);

    void sakuramemorial$mergeInfiniteExtract(AEKey what, long amount);
}
