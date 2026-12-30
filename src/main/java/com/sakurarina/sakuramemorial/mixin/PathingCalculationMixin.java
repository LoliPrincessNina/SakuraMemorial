package com.sakurarina.sakuramemorial.mixin;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.blockentity.networking.ControllerBlockEntity;
import appeng.me.GridNode;
import appeng.me.pathfinding.PathingCalculation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.GlobalPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds formed <b>Mnemosyne Athenaeum Cores</b> and bound <b>Mnemosyne Node</b> hubs as
 * controller roots inside AE2's {@link PathingCalculation}, and strictly enforces each
 * Athenaeum's isolated per-frequency channel pool across all nodes bound to that core &amp; frequency ID.
 */
@Mixin(value = PathingCalculation.class, remap = false)
public abstract class PathingCalculationMixin {

    @Shadow
    @Final
    private IGrid grid;

    @Unique
    private final Object2IntOpenHashMap<MnemosyneNodeBlockEntity.CoreFreqKey> sakuramemorial$freqPoolCaps = new Object2IntOpenHashMap<>();

    @Unique
    private final Object2IntOpenHashMap<MnemosyneNodeBlockEntity.CoreFreqKey> sakuramemorial$freqPoolUsed = new Object2IntOpenHashMap<>();

    @Unique
    private boolean sakuramemorial$poolsInitialized = false;

    @WrapOperation(
            method = {"<init>", "propagateAssignments"},
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/networking/IGrid;getMachineNodes(Ljava/lang/Class;)Ljava/lang/Iterable;"
            )
    )
    private Iterable<IGridNode> sakuramemorial$includeMnemosyneRoots(
            IGrid instance,
            Class<?> machineClass,
            Operation<Iterable<IGridNode>> original) {
        Iterable<IGridNode> vanilla = original.call(instance, machineClass);
        if (machineClass != ControllerBlockEntity.class) {
            return vanilla;
        }
        List<IGridNode> combined = new ArrayList<>();
        for (IGridNode n : vanilla) {
            combined.add(n);
        }
        boolean hasFormedCore = false;
        for (MnemosyneAthenaeumCoreBlockEntity core : instance.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
            if (core != null && core.isFormed()) {
                hasFormedCore = true;
                IGridNode n = core.getMainNode().getNode();
                if (n != null) {
                    combined.add(n);
                }
            }
        }
        if (hasFormedCore) {
            for (MnemosyneNodeBlockEntity node : instance.getMachines(MnemosyneNodeBlockEntity.class)) {
                if (node != null && node.isOnlineToCore()) {
                    IGridNode hub = node.getHubNode().getNode();
                    if (hub != null) {
                        combined.add(hub);
                    }
                }
            }
        }
        return combined;
    }

    @WrapOperation(
            method = {"<init>", "propagateAssignments"},
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/networking/IGridNode;getConnections()Ljava/util/List;"
            )
    )
    private List<IGridConnection> sakuramemorial$excludeConnectionsBetweenSeededRoots(
            IGridNode instance,
            Operation<List<IGridConnection>> original) {
        List<IGridConnection> raw = original.call(instance);
        List<IGridConnection> filtered = null;
        for (int i = 0; i < raw.size(); i++) {
            IGridConnection gc = raw.get(i);
            Object otherOwner = gc.getOtherSide(instance).getOwner();
            boolean otherIsMnemosyneRoot =
                    (otherOwner instanceof MnemosyneAthenaeumCoreBlockEntity core && core.isFormed())
                            || (otherOwner instanceof MnemosyneNodeBlockEntity node && node.isOnlineToCore());
            if (otherIsMnemosyneRoot) {
                if (filtered == null) {
                    filtered = new ArrayList<>(raw.size());
                    for (int j = 0; j < i; j++) {
                        filtered.add(raw.get(j));
                    }
                }
            } else if (filtered != null) {
                filtered.add(gc);
            }
        }
        return filtered != null ? filtered : raw;
    }

    @Unique
    private void sakuramemorial$initFrequencyPools() {
        if (sakuramemorial$poolsInitialized) {
            return;
        }
        sakuramemorial$poolsInitialized = true;
        for (MnemosyneAthenaeumCoreBlockEntity core : this.grid.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
            if (core != null && core.isFormed()) {
                GlobalPos corePos = core.getCoreGlobalPos();
                if (corePos != null) {
                    core.getChannelPoolCapacities().forEach((freq, cap) ->
                            sakuramemorial$freqPoolCaps.put(
                                    new MnemosyneNodeBlockEntity.CoreFreqKey(corePos, freq),
                                    cap.intValue()));
                }
            }
        }
    }

    @Unique
    private MnemosyneNodeBlockEntity.CoreFreqKey sakuramemorial$resolveMnemosyneNodeKey(GridNode start) {
        appeng.me.pathfinding.IPathItem cursor = start;
        int guard = 0;
        while (cursor != null && guard++ < 4096) {
            if (cursor instanceof GridNode gn && gn.getOwner() instanceof MnemosyneNodeBlockEntity node) {
                return node.getActiveCoreFreqKey();
            }
            cursor = cursor.getControllerRoute();
        }
        return null;
    }

    @Inject(method = "tryUseChannel", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$checkFrequencyPoolCap(GridNode node, CallbackInfoReturnable<Boolean> cir) {
        MnemosyneNodeBlockEntity.CoreFreqKey key = sakuramemorial$resolveMnemosyneNodeKey(node);
        if (key == null) {
            return;
        }
        sakuramemorial$initFrequencyPools();
        int cap = sakuramemorial$freqPoolCaps.getInt(key);
        int used = sakuramemorial$freqPoolUsed.getInt(key);
        if (used >= cap) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tryUseChannel", at = @At("RETURN"))
    private void sakuramemorial$recordFrequencyPoolUse(GridNode node, CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        MnemosyneNodeBlockEntity.CoreFreqKey key = sakuramemorial$resolveMnemosyneNodeKey(node);
        if (key != null) {
            sakuramemorial$freqPoolUsed.addTo(key, 1);
        }
    }
}
