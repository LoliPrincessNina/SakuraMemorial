package com.sakurarina.sakuramemorial.mixin;

import appeng.api.features.Locatables;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.me.cluster.implementations.QuantumCluster;
import appeng.me.service.helpers.ConnectionWrapper;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockQuantumLink;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Allows vanilla AE2 {@link QuantumCluster} bridges to link cleanly and bidirectionally
 * with Sakura Memorial multiblock {@code XXX_link_unit} endpoints registered in
 * {@link Locatables#quantumNetworkBridges()}.
 */
@Mixin(value = QuantumCluster.class, remap = false)
public abstract class QuantumClusterMixin {

    @Shadow
    private boolean isDestroyed;
    @Shadow
    private boolean registered;
    @Shadow
    private ConnectionWrapper connection;
    @Shadow
    private long thisSide;
    @Shadow
    private long otherSide;
    @Shadow
    private QuantumBridgeBlockEntity center;

    @Shadow
    private boolean canUseNode(long qe) {
        throw new AssertionError();
    }

    @Shadow
    private boolean isActive() {
        throw new AssertionError();
    }

    @Shadow
    private IGridNode getNode() {
        throw new AssertionError();
    }

    @Unique
    private IMultiblockQuantumLink sakuramemorial$linkedEndpoint;

    @Inject(method = "canUseNode", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$checkMultiblockEndpointValidity(long qe, CallbackInfoReturnable<Boolean> cir) {
        Level level = this.center.getLevel();
        if (level == null) {
            return;
        }
        IActionHost existing = Locatables.quantumNetworkBridges().get(level, qe);
        if (existing instanceof IMultiblockQuantumLink link) {
            cir.setReturnValue(!link.isEndpointValid(level));
        }
    }

    @Inject(method = "updateStatus", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$handleMultiblockLinkUpdate(boolean updateGrid, CallbackInfo ci) {
        Level level = this.center.getLevel();
        if (level == null || level.isClientSide) {
            return;
        }

        long qe = this.center.getQEFrequency();
        boolean hadLink = this.sakuramemorial$linkedEndpoint != null;
        boolean targetsMultiblock = qe != 0L && (
                Locatables.quantumNetworkBridges().get(level, qe) instanceof IMultiblockQuantumLink
                        || Locatables.quantumNetworkBridges().get(level, -qe) instanceof IMultiblockQuantumLink
        );

        if (!hadLink && !targetsMultiblock) {
            return;
        }

        // Handle transition away from a multiblock link
        if (hadLink && !targetsMultiblock) {
            sakuramemorial$clearMultiblockConnection();
            if (qe != 0L) {
                // Let vanilla proceed to bind to any vanilla QuantumCluster peer
                return;
            }
            if (this.thisSide != 0L) {
                Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
                this.thisSide = 0L;
                this.otherSide = 0L;
            }
            ci.cancel();
            return;
        }

        // Sync registration keys identically to QuantumCluster#updateStatus, guarding dual conflicts
        if (this.thisSide != qe && this.thisSide != -qe) {
            if (qe != 0L) {
                if (this.thisSide != 0L) {
                    Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
                }
                if (this.canUseNode(-qe)) {
                    this.otherSide = qe;
                    this.thisSide = -qe;
                    Locatables.quantumNetworkBridges().register(level, this.thisSide, (QuantumCluster) (Object) this);
                } else if (this.canUseNode(qe)) {
                    this.thisSide = qe;
                    this.otherSide = -qe;
                    Locatables.quantumNetworkBridges().register(level, this.thisSide, (QuantumCluster) (Object) this);
                } else {
                    this.thisSide = 0L;
                    this.otherSide = 0L;
                    sakuramemorial$clearMultiblockConnection();
                    ci.cancel();
                    return;
                }
            } else {
                Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
                this.otherSide = 0L;
                this.thisSide = 0L;
            }
        }

        IActionHost myOtherSide = this.otherSide == 0L
                ? null
                : Locatables.quantumNetworkBridges().get(level, this.otherSide);

        if (!(myOtherSide instanceof IMultiblockQuantumLink sideB)) {
            if (hadLink) {
                sakuramemorial$clearMultiblockConnection();
            }
            if (myOtherSide instanceof QuantumCluster) {
                return; // Let vanilla link QuantumCluster <-> QuantumCluster
            }
            ci.cancel();
            return;
        }

        if (this.isActive() && sideB.isEndpointActive()) {
            IGridNode nodeA = this.getNode();
            IGridNode nodeB = sideB.getEndpointNode();
            if (nodeA != null && nodeB != null && nodeA != nodeB) {
                IGridConnection current = this.connection != null ? this.connection.getConnection() : null;
                if (MultiblockQuantumLinkManager.isConnectionAliveBetween(current, nodeA, nodeB)
                        && sideB.getExternalConnection() == current) {
                    this.sakuramemorial$linkedEndpoint = sideB;
                    ci.cancel();
                    return;
                }

                sakuramemorial$clearMultiblockConnection();
                IGridConnection otherConn = sideB.getExternalConnection();
                if (otherConn != null) {
                    MultiblockQuantumLinkManager.safeDestroy(otherConn);
                    sideB.setExternalConnection(null);
                }

                IGridConnection created = GridHelper.createConnection(nodeA, nodeB);
                this.connection = new ConnectionWrapper(created);
                sideB.setExternalConnection(created);
                this.sakuramemorial$linkedEndpoint = sideB;
                ci.cancel();
                return;
            }
        }

        sakuramemorial$clearMultiblockConnection();
        sideB.setExternalConnection(null);
        ci.cancel();
    }

    @Unique
    private void sakuramemorial$clearMultiblockConnection() {
        IMultiblockQuantumLink prev = this.sakuramemorial$linkedEndpoint;
        this.sakuramemorial$linkedEndpoint = null;
        if (this.connection != null && this.connection.getConnection() != null) {
            MultiblockQuantumLinkManager.safeDestroy(this.connection.getConnection());
            this.connection.setConnection(null);
            this.connection = new ConnectionWrapper(null);
        }
        if (prev != null) {
            prev.setExternalConnection(null);
        }
    }
}
