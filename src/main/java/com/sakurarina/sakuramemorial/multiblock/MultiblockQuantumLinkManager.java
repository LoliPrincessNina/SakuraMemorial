package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.features.Locatables;
import appeng.api.ids.AEComponents;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.me.cluster.implementations.QuantumCluster;
import appeng.util.inv.AppEngInternalInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Manages the AE2 quantum entanglement link owned by a multiblock {@code XXX_link_unit}.
 * <p>
 * Registers inside {@link Locatables#quantumNetworkBridges()} using the exact same
 * {@code +freq / -freq} pairing scheme as AE2's {@link QuantumCluster}, allowing seamless
 * links between:
 * <ul>
 *   <li>Multiblock Link Unit &lt;-&gt; Vanilla AE2 Quantum Bridge (via {@code QuantumClusterMixin})</li>
 *   <li>Multiblock Link Unit &lt;-&gt; Multiblock Link Unit (direct)</li>
 * </ul>
 */
public final class MultiblockQuantumLinkManager implements IMultiblockQuantumLink {

    public static final double LINK_IDLE_POWER_AE_PER_TICK = 22.0;

    public enum Status {
        UNFORMED(0),
        NO_SINGULARITY(1),
        INVALID_SINGULARITY(2),
        WAITING(3),
        LINKED(4),
        CONFLICT(5);

        private final int id;

        Status(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static Status byId(int id) {
            return switch (id) {
                case 1 -> NO_SINGULARITY;
                case 2 -> INVALID_SINGULARITY;
                case 3 -> WAITING;
                case 4 -> LINKED;
                case 5 -> CONFLICT;
                default -> UNFORMED;
            };
        }
    }

    private final BlockEntity owner;
    private final AppEngInternalInventory singularityInventory;

    private boolean formed = false;
    @Nullable
    private IGridNode controllerNode = null;
    private long thisSide = 0L;
    private long otherSide = 0L;
    private boolean conflict = false;
    @Nullable
    private IGridConnection connection = null;

    public MultiblockQuantumLinkManager(BlockEntity owner, AppEngInternalInventory singularityInventory) {
        this.owner = owner;
        this.singularityInventory = singularityInventory;
    }

    public long getQEFrequency() {
        ItemStack stack = singularityInventory.getStackInSlot(0);
        if (stack.isEmpty()) {
            return 0L;
        }
        return stack.getOrDefault(AEComponents.ENTANGLED_SINGULARITY_ID, 0L);
    }

    public boolean hasInvalidSingularity() {
        ItemStack stack = singularityInventory.getStackInSlot(0);
        return !stack.isEmpty() && !QuantumBridgeBlockEntity.isValidEntangledSingularity(stack);
    }

    public Status getStatus() {
        if (!formed) {
            return Status.UNFORMED;
        }
        ItemStack stack = singularityInventory.getStackInSlot(0);
        if (stack.isEmpty()) {
            return Status.NO_SINGULARITY;
        }
        if (!QuantumBridgeBlockEntity.isValidEntangledSingularity(stack) || getQEFrequency() == 0L) {
            return Status.INVALID_SINGULARITY;
        }
        if (conflict) {
            return Status.CONFLICT;
        }
        if (isLinked()) {
            return Status.LINKED;
        }
        return Status.WAITING;
    }

    public boolean isLinked() {
        if (connection == null || controllerNode == null) {
            return false;
        }
        return isConnectionAlive(connection, controllerNode);
    }

    /**
     * Synchronizes registry membership and peer {@link IGridConnection}.
     * Must NOT require {@code mainNode.isOnline()} because this quantum link is how
     * the controller joins the ME network in the first place.
     */
    public void sync(boolean formed, @Nullable IGridNode controllerNode) {
        Level level = owner.getLevel();
        if (level == null || level.isClientSide) {
            return;
        }

        this.formed = formed;
        this.controllerNode = controllerNode;
        this.conflict = false;

        long qe = getQEFrequency();
        if (!formed || owner.isRemoved() || controllerNode == null || qe == 0L) {
            disconnect(level);
            return;
        }

        // Update Locatables registration when singularity frequency changes (or first register)
        if (this.thisSide != qe && this.thisSide != -qe) {
            destroyActiveConnectionAndNotifyPeer(level);
            if (this.thisSide != 0L) {
                if (Locatables.quantumNetworkBridges().get(level, this.thisSide) == this) {
                    Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
                }
                this.thisSide = 0L;
                this.otherSide = 0L;
            }

            if (canUseKey(level, -qe)) {
                this.otherSide = qe;
                this.thisSide = -qe;
                Locatables.quantumNetworkBridges().register(level, this.thisSide, this);
            } else if (canUseKey(level, qe)) {
                this.thisSide = qe;
                this.otherSide = -qe;
                Locatables.quantumNetworkBridges().register(level, this.thisSide, this);
            } else {
                this.conflict = true;
                return;
            }
        } else if (this.thisSide != 0L && Locatables.quantumNetworkBridges().get(level, this.thisSide) != this) {
            // Restore if another stale entry cleared ours
            if (canUseKey(level, this.thisSide)) {
                Locatables.quantumNetworkBridges().register(level, this.thisSide, this);
            } else {
                this.thisSide = 0L;
                this.otherSide = 0L;
                this.conflict = true;
                return;
            }
        }

        if (this.otherSide == 0L) {
            destroyActiveConnection();
            return;
        }

        IActionHost peer = Locatables.quantumNetworkBridges().get(level, this.otherSide);
        if (peer instanceof QuantumCluster vanillaCluster) {
            // Delegate connection ownership cleanly to QuantumClusterMixin so vanilla keeps its ConnectionWrapper synced
            vanillaCluster.updateStatus(true);
            return;
        }

        if (peer instanceof IMultiblockQuantumLink otherLink) {
            if (otherLink.isEndpointActive()) {
                IGridNode nodeA = this.controllerNode;
                IGridNode nodeB = otherLink.getEndpointNode();
                if (nodeA != null && nodeB != null && nodeA != nodeB) {
                    if (isConnectionAliveBetween(this.connection, nodeA, nodeB)
                            && otherLink.getExternalConnection() == this.connection) {
                        return;
                    }
                    destroyActiveConnection();
                    IGridConnection otherConn = otherLink.getExternalConnection();
                    if (otherConn != null) {
                        safeDestroy(otherConn);
                        otherLink.setExternalConnection(null);
                    }
                    IGridConnection created = GridHelper.createConnection(nodeA, nodeB);
                    this.connection = created;
                    otherLink.setExternalConnection(created);
                    return;
                }
            }
        }

        destroyActiveConnection();
    }

    public void disconnect(@Nullable Level level) {
        this.formed = false;
        if (level != null && !level.isClientSide) {
            destroyActiveConnectionAndNotifyPeer(level);
            if (this.thisSide != 0L) {
                if (Locatables.quantumNetworkBridges().get(level, this.thisSide) == this) {
                    Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
                }
            }
        } else {
            destroyActiveConnection();
        }
        this.thisSide = 0L;
        this.otherSide = 0L;
        this.controllerNode = null;
        this.conflict = false;
    }

    private void destroyActiveConnectionAndNotifyPeer(Level level) {
        long prevOther = this.otherSide;
        IActionHost peer = prevOther != 0L ? Locatables.quantumNetworkBridges().get(level, prevOther) : null;
        destroyActiveConnection();
        if (prevOther != 0L && this.thisSide != 0L
                && Locatables.quantumNetworkBridges().get(level, this.thisSide) == this) {
            Locatables.quantumNetworkBridges().unregister(level, this.thisSide);
            this.thisSide = 0L;
            this.otherSide = 0L;
        }
        if (peer instanceof QuantumCluster vanillaCluster) {
            vanillaCluster.updateStatus(true);
        } else if (peer instanceof IMultiblockQuantumLink otherLink) {
            otherLink.onOppositeLinkChanged();
        }
    }

    private void destroyActiveConnection() {
        IGridConnection old = this.connection;
        this.connection = null;
        if (old != null) {
            safeDestroy(old);
        }
    }

    private boolean canUseKey(Level level, long key) {
        IActionHost existing = Locatables.quantumNetworkBridges().get(level, key);
        if (existing == null || existing == this) {
            return true;
        }
        if (existing instanceof IMultiblockQuantumLink otherLink) {
            return !otherLink.isEndpointValid(level);
        }
        if (existing instanceof QuantumCluster qc) {
            if (qc.isDestroyed()) {
                return true;
            }
            QuantumBridgeBlockEntity center = qc.getCenter();
            if (center == null || center.getLevel() == null || center.isRemoved()) {
                return true;
            }
            Level qcLevel = center.getLevel();
            if (qcLevel.getServer() == null) {
                return true;
            }
            BlockPos pos = center.getBlockPos();
            if (!qcLevel.isLoaded(pos)) {
                return true;
            }
            ServerLevel current = qcLevel.getServer().getLevel(qcLevel.dimension());
            return current != qcLevel || qcLevel.getBlockEntity(pos) != center;
        }
        return true;
    }

    public static boolean isConnectionAlive(@Nullable IGridConnection conn, IGridNode nodeA) {
        if (conn == null) {
            return false;
        }
        IGridNode a = conn.a();
        IGridNode b = conn.b();
        if (a != nodeA && b != nodeA) {
            return false;
        }
        return nodeA.getConnections().contains(conn);
    }

    public static boolean isConnectionAliveBetween(@Nullable IGridConnection conn, IGridNode nodeA, IGridNode nodeB) {
        if (conn == null) {
            return false;
        }
        IGridNode a = conn.a();
        IGridNode b = conn.b();
        boolean endpointsMatch = (a == nodeA && b == nodeB) || (a == nodeB && b == nodeA);
        return endpointsMatch && nodeA.getConnections().contains(conn) && nodeB.getConnections().contains(conn);
    }

    public static void safeDestroy(@Nullable IGridConnection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.destroy();
        } catch (IllegalStateException ignored) {
            // Already destroyed by the opposite node teardown
        }
    }

    // ==================== IMultiblockQuantumLink ====================

    @Override
    public boolean isEndpointActive() {
        return !owner.isRemoved()
                && formed
                && this.thisSide != 0L
                && controllerNode != null
                && owner.getLevel() != null
                && !owner.getLevel().isClientSide;
    }

    @Override
    public boolean isEndpointValid(Level callerLevel) {
        Level level = owner.getLevel();
        if (level == null || owner.isRemoved() || level.getServer() == null) {
            return false;
        }
        BlockPos pos = owner.getBlockPos();
        if (!level.isLoaded(pos)) {
            return false;
        }
        ServerLevel current = level.getServer().getLevel(level.dimension());
        return current == level && level.getBlockEntity(pos) == owner;
    }

    @Nullable
    @Override
    public IGridNode getEndpointNode() {
        return controllerNode;
    }

    @Nullable
    @Override
    public IGridConnection getExternalConnection() {
        return connection;
    }

    @Override
    public void setExternalConnection(@Nullable IGridConnection connection) {
        this.connection = connection;
    }

    @Override
    public void onOppositeLinkChanged() {
        sync(this.formed, this.controllerNode);
    }

    @Nullable
    @Override
    public IGridNode getActionableNode() {
        return controllerNode;
    }
}
