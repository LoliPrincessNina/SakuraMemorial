package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Common contract for multiblock Link Unit endpoints registered inside
 * AE2's {@link appeng.api.features.Locatables#quantumNetworkBridges()}.
 * <p>
 * Paired with {@link com.sakurarina.sakuramemorial.mixin.QuantumClusterMixin}
 * so vanilla AE2 Quantum Bridges and Sakura Memorial multiblock Link Units
 * interoperate bidirectionally without hidden quantum rings.
 */
public interface IMultiblockQuantumLink extends IActionHost {

    /**
     * Whether this link endpoint is formed, has a valid singularity frequency,
     * is not removed, and has a live controller {@link IGridNode}.
     */
    boolean isEndpointActive();

    /**
     * Whether the registry slot occupied by this endpoint is still backed by a live,
     * loaded BlockEntity in {@code callerLevel}'s server (mirrors AE2 {@code QuantumCluster#canUseNode}).
     */
    boolean isEndpointValid(Level callerLevel);

    @Nullable
    IGridNode getEndpointNode();

    @Nullable
    IGridConnection getExternalConnection();

    void setExternalConnection(@Nullable IGridConnection connection);

    void onOppositeLinkChanged();
}
