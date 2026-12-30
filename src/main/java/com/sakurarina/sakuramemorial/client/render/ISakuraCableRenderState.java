package com.sakurarina.sakuramemorial.client.render;

/**
 * Duck interface mixed into AE2's {@code CableBusRenderState} so the cable model cache
 * distinguishes {@code SakuraMemorialCablePart} from vanilla Fluix Transparent Smart Cables.
 */
public interface ISakuraCableRenderState {
    boolean sakuramemorial$isSakuraCable();
    void sakuramemorial$setSakuraCable(boolean value);
}
