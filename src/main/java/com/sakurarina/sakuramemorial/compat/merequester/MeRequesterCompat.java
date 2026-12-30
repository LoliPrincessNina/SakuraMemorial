package com.sakurarina.sakuramemorial.compat.merequester;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.storage.IStorageWatcherNode;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Reflection-isolated runtime adapter for {@code merequester} (ME Requester 1.21.1).
 * Zero compile-time dependency so CI builds pass cleanly with or without {@code merequester}.
 */
final class MeRequesterCompat {

    private static volatile boolean initAttempted = false;
    private static volatile boolean available = false;

    private static Class<?> requesterBeCls;
    private static Class<?> requestHostCls;
    private static Class<?> requestManagerCls;
    private static Class<?> storageManagerCls;
    private static Class<?> statusStateCls;

    private static Constructor<?> requesterBeCtor;
    private static Constructor<?> requestManagerCtor;
    private static Constructor<?> storageManagerCtor;

    private static Field fRequestManager;
    private static Field fRequestStatus;
    private static Field fStorageManager;
    private static Object statusIdle;

    private static Method mGetRequestManager;
    private static Method mGetTerminalName;
    private static Method mGetMainNode;
    private static Method mSetCustomName;
    private static Method mRmSize;
    private static Method mRmGet;
    private static Method mRmSetStack;
    private static Method mReqGetState;
    private static Method mReqGetKey;
    private static Method mReqGetAmount;
    private static Method mReqGetBatch;
    private static Method mReqUpdateState;
    private static Method mReqUpdateAmount;
    private static Method mReqUpdateBatch;
    private static Method mStateType;

    // Tracks our own shadow RequesterBlockEntity instances so we never list them as "external"
    private static final Set<Object> SHADOW_INSTANCES =
            Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    private MeRequesterCompat() {
    }

    private static void ensureInit() {
        if (initAttempted) {
            return;
        }
        synchronized (MeRequesterCompat.class) {
            if (initAttempted) {
                return;
            }
            initAttempted = true;
            try {
                requesterBeCls = Class.forName("com.almostreliable.merequester.requester.RequesterBlockEntity");
                requestHostCls = Class.forName("com.almostreliable.merequester.requester.abstraction.RequestHost");
                requestManagerCls = Class.forName("com.almostreliable.merequester.requester.RequestManager");
                storageManagerCls = Class.forName("com.almostreliable.merequester.requester.StorageManager");
                statusStateCls = Class.forName("com.almostreliable.merequester.requester.status.StatusState");
                Class<?> requestCls = Class.forName("com.almostreliable.merequester.requester.Request");

                requesterBeCtor = requesterBeCls.getConstructor(BlockPos.class, BlockState.class);
                requestManagerCtor = requestManagerCls.getConstructor(requestHostCls, int.class);
                storageManagerCtor = storageManagerCls.getDeclaredConstructor(requesterBeCls, int.class);
                storageManagerCtor.setAccessible(true);

                fRequestManager = requesterBeCls.getDeclaredField("requestManager");
                fRequestManager.setAccessible(true);
                fRequestStatus = requesterBeCls.getDeclaredField("requestStatus");
                fRequestStatus.setAccessible(true);
                fStorageManager = requesterBeCls.getDeclaredField("storageManager");
                fStorageManager.setAccessible(true);
                statusIdle = statusStateCls.getField("IDLE").get(null);

                mGetRequestManager = requesterBeCls.getMethod("getRequestManager");
                mGetTerminalName = requesterBeCls.getMethod("getTerminalName");
                mGetMainNode = requesterBeCls.getMethod("getMainNode");
                mSetCustomName = findMethod(requesterBeCls, "setCustomName", Component.class);
                mRmSize = requestManagerCls.getMethod("size");
                mRmGet = requestManagerCls.getMethod("get", int.class);
                mRmSetStack = requestManagerCls.getMethod("setStack", int.class, GenericStack.class);

                mReqGetState = requestCls.getMethod("getState");
                mReqGetKey = requestCls.getMethod("getKey");
                mReqGetAmount = requestCls.getMethod("getAmount");
                mReqGetBatch = requestCls.getMethod("getBatch");
                mReqUpdateState = requestCls.getMethod("updateState", boolean.class);
                mReqUpdateAmount = requestCls.getMethod("updateAmount", long.class);
                mReqUpdateBatch = requestCls.getMethod("updateBatch", long.class);
                mStateType = statusStateCls.getMethod("type");

                available = true;
            } catch (Throwable t) {
                SakuraMemorial.LOGGER.warn("[Mnemosyne] Failed to bind ME Requester bridge: {}", t.toString());
                available = false;
            }
        }
    }

    @Nullable
    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> cur = cls; cur != null; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    static List<MeRequesterBridge.ExternalRequesterView> listExternalRequesters(IGrid grid) {
        ensureInit();
        if (!available) {
            return List.of();
        }
        List<MeRequesterBridge.ExternalRequesterView> out = new ArrayList<>();
        try {
            Set<?> machines = grid.getMachines(requesterBeCls);
            for (Object obj : machines) {
                if (obj == null || SHADOW_INSTANCES.contains(obj) || !(obj instanceof BlockEntity be)) {
                    continue;
                }
                if (be.isRemoved()) {
                    continue;
                }
                Component nameComp = (Component) mGetTerminalName.invoke(obj);
                String name = nameComp != null
                        ? nameComp.getString()
                        : Component.translatable("gui.sakuramemorial.compat.default_me_requester").getString();
                Object rm = mGetRequestManager.invoke(obj);
                Object statusArr = fRequestStatus.get(obj);
                int size = (int) mRmSize.invoke(rm);
                List<MeRequesterBridge.ExternalRequestSlot> slots = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    Object req = mRmGet.invoke(rm, i);
                    boolean state = (boolean) mReqGetState.invoke(req);
                    AEKey key = (AEKey) mReqGetKey.invoke(req);
                    long amt = (long) mReqGetAmount.invoke(req);
                    long batch = (long) mReqGetBatch.invoke(req);
                    String statusName = readStatusName(statusArr, i);
                    slots.add(new MeRequesterBridge.ExternalRequestSlot(i, state, key, amt, batch, statusName));
                }
                out.add(new MeRequesterBridge.ExternalRequesterView(be.getBlockPos(), name, slots));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static boolean updateExternalRequest(
            ServerLevel level, BlockPos pos, int slot, boolean enabled, long threshold, long batch
    ) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !requesterBeCls.isInstance(be)) {
            return false;
        }
        try {
            Object rm = mGetRequestManager.invoke(be);
            int size = (int) mRmSize.invoke(rm);
            if (slot < 0 || slot >= size) {
                return false;
            }
            Object req = mRmGet.invoke(rm, slot);
            mReqUpdateState.invoke(req, enabled);
            mReqUpdateAmount.invoke(req, Math.max(0L, threshold));
            mReqUpdateBatch.invoke(req, Math.max(1L, batch));
            be.setChanged();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean setExternalRequestKey(ServerLevel level, BlockPos pos, int slot, @Nullable AEKey key) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !requesterBeCls.isInstance(be)) {
            return false;
        }
        try {
            Object rm = mGetRequestManager.invoke(be);
            int size = (int) mRmSize.invoke(rm);
            if (slot < 0 || slot >= size) {
                return false;
            }
            mRmSetStack.invoke(rm, slot, key == null ? null : new GenericStack(key, 1L));
            be.setChanged();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String readStatusName(@Nullable Object statusArr, int idx) {
        if (statusArr == null || idx < 0 || idx >= Array.getLength(statusArr)) {
            return "IDLE";
        }
        try {
            Object stateObj = Array.get(statusArr, idx);
            if (stateObj == null) {
                return "IDLE";
            }
            Object typeObj = mStateType.invoke(stateObj);
            return typeObj != null ? typeObj.toString() : "IDLE";
        } catch (Throwable ignored) {
            return "IDLE";
        }
    }

    // ==================== Outbound Shadow RequesterBlockEntity ====================

    private record EntrySnapshot(boolean enabled, @Nullable AEKey key, long threshold, long batch) {
    }

    private static final class ShadowHandle {
        final BlockEntity shadowBe;
        final IManagedGridNode shadowMainNode;
        @Nullable
        IGridConnection coreConn;
        @Nullable
        IGridNode linkedCoreNode;
        final EntrySnapshot[] lastMirror = new EntrySnapshot[MnemosyneAthenaeumUnitBlockEntity.REQUEST_SLOT_COUNT];

        ShadowHandle(BlockEntity shadowBe, IManagedGridNode shadowMainNode) {
            this.shadowBe = shadowBe;
            this.shadowMainNode = shadowMainNode;
        }
    }

    @Nullable
    static Object syncShadowRequester(
            @Nullable Object existingHandle,
            MnemosyneAthenaeumUnitBlockEntity unit,
            ServerLevel level,
            @Nullable IGridNode coreNode,
            boolean active
    ) {
        ensureInit();
        if (!available || !active || coreNode == null || unit.isRemoved()) {
            destroyShadowRequester(existingHandle);
            return null;
        }
        ShadowHandle handle = existingHandle instanceof ShadowHandle sh ? sh : null;
        try {
            if (handle == null) {
                handle = createShadow(unit, level);
                if (handle == null) {
                    return null;
                }
            }
            // Maintain virtual link to Athenaeum Core node
            IGridNode shadowNode = handle.shadowMainNode.getNode();
            if (shadowNode == null) {
                handle.shadowMainNode.create(level, unit.getBlockPos());
                shadowNode = handle.shadowMainNode.getNode();
            }
            if (shadowNode != null && shadowNode != coreNode) {
                boolean alive = handle.coreConn != null
                        && handle.linkedCoreNode == coreNode
                        && shadowNode.getConnections().contains(handle.coreConn)
                        && coreNode.getConnections().contains(handle.coreConn);
                if (!alive) {
                    if (handle.coreConn != null) {
                        try {
                            handle.coreConn.destroy();
                        } catch (IllegalStateException ignored) {
                        }
                        handle.coreConn = null;
                    }
                    try {
                        handle.coreConn = GridHelper.createConnection(shadowNode, coreNode);
                        handle.linkedCoreNode = coreNode;
                    } catch (IllegalStateException ignored) {
                    }
                }
            }

            // Bidirectional mirror: unit.getRequestEntries() <-> shadow RequestManager (16 slots)
            mirrorEntries(handle, unit);
            return handle;
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.debug("[Mnemosyne] Shadow ME Requester sync error: {}", t.toString());
            return handle;
        }
    }

    @Nullable
    private static ShadowHandle createShadow(MnemosyneAthenaeumUnitBlockEntity unit, ServerLevel level) {
        try {
            int count = MnemosyneAthenaeumUnitBlockEntity.REQUEST_SLOT_COUNT;
            BlockEntity shadow = (BlockEntity) requesterBeCtor.newInstance(unit.getBlockPos(), unit.getBlockState());
            shadow.setLevel(level);
            // Resize shadow's internal arrays to 16 slots to match Mnemosyne Request Unit
            Object rm16 = requestManagerCtor.newInstance(shadow, count);
            Object statusArr16 = Array.newInstance(statusStateCls, count);
            for (int i = 0; i < count; i++) {
                Array.set(statusArr16, i, statusIdle);
            }
            Object sm16 = storageManagerCtor.newInstance(shadow, count);
            fRequestManager.set(shadow, rm16);
            fRequestStatus.set(shadow, statusArr16);
            fStorageManager.set(shadow, sm16);

            IManagedGridNode mainNode = (IManagedGridNode) mGetMainNode.invoke(shadow);
            mainNode.setExposedOnSides(EnumSet.noneOf(Direction.class));
            mainNode.setIdlePowerUsage(0.0);
            if (sm16 instanceof IStorageWatcherNode watcherNode) {
                mainNode.addService(IStorageWatcherNode.class, watcherNode);
            }
            if (mSetCustomName != null) {
                BlockPos p = unit.getBlockPos();
                mSetCustomName.invoke(shadow, Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_request_unit")
                        .append(" [" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"));
            }
            SHADOW_INSTANCES.add(shadow);
            mainNode.create(level, unit.getBlockPos());

            ShadowHandle handle = new ShadowHandle(shadow, mainNode);
            // Seed shadow from unit's persisted RequestEntries
            var entries = unit.getRequestEntries();
            for (int i = 0; i < Math.min(count, entries.size()); i++) {
                var e = entries.get(i);
                Object req = mRmGet.invoke(rm16, i);
                mRmSetStack.invoke(rm16, i, e.target == null ? null : new GenericStack(e.target, 1L));
                mReqUpdateState.invoke(req, e.enabled);
                mReqUpdateAmount.invoke(req, Math.max(0L, e.threshold));
                mReqUpdateBatch.invoke(req, Math.max(1L, e.batchSize));
                handle.lastMirror[i] = new EntrySnapshot(e.enabled, e.target, e.threshold, e.batchSize);
            }
            return handle;
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.warn("[Mnemosyne] Failed to create shadow ME Requester: {}", t.toString());
            return null;
        }
    }

    private static void mirrorEntries(ShadowHandle handle, MnemosyneAthenaeumUnitBlockEntity unit) throws Throwable {
        Object rm = mGetRequestManager.invoke(handle.shadowBe);
        Object statusArr = fRequestStatus.get(handle.shadowBe);
        var entries = unit.getRequestEntries();
        int count = Math.min(entries.size(), (int) mRmSize.invoke(rm));
        boolean unitChanged = false;

        for (int i = 0; i < count; i++) {
            var e = entries.get(i);
            Object req = mRmGet.invoke(rm, i);
            EntrySnapshot unitSnap = new EntrySnapshot(e.enabled, e.target, e.threshold, e.batchSize);
            EntrySnapshot shadowSnap = new EntrySnapshot(
                    (boolean) mReqGetState.invoke(req),
                    (AEKey) mReqGetKey.invoke(req),
                    (long) mReqGetAmount.invoke(req),
                    (long) mReqGetBatch.invoke(req)
            );
            EntrySnapshot prev = handle.lastMirror[i];

            if (!Objects.equals(unitSnap, prev)) {
                // Unit was edited (via UnitConfigMenu or Mnemosyne Lectern) -> push to shadow
                if (!Objects.equals(shadowSnap.key(), unitSnap.key())) {
                    mRmSetStack.invoke(rm, i, unitSnap.key() == null ? null : new GenericStack(unitSnap.key(), 1L));
                }
                mReqUpdateState.invoke(req, unitSnap.enabled());
                mReqUpdateAmount.invoke(req, Math.max(0L, unitSnap.threshold()));
                mReqUpdateBatch.invoke(req, Math.max(1L, unitSnap.batch()));
                handle.lastMirror[i] = unitSnap;
            } else if (!Objects.equals(shadowSnap, prev)) {
                // Shadow was edited externally (via ME Requester Terminal!) -> pull into unit
                e.enabled = shadowSnap.enabled();
                e.target = shadowSnap.key();
                e.threshold = Math.max(0L, shadowSnap.threshold());
                e.batchSize = Math.max(1L, shadowSnap.batch());
                handle.lastMirror[i] = shadowSnap;
                unitChanged = true;
            }

            // Mirror live status from shadow's ME Requester state machine into unit entry
            e.status = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.fromExternalName(readStatusName(statusArr, i));
        }

        if (unitChanged) {
            unit.setChanged();
        }
    }

    static boolean isShadowActive(@Nullable Object handleObj) {
        if (!(handleObj instanceof ShadowHandle h)) {
            return false;
        }
        return h.shadowMainNode.isOnline() && h.coreConn != null;
    }

    static void destroyShadowRequester(@Nullable Object handleObj) {
        if (!(handleObj instanceof ShadowHandle h)) {
            return;
        }
        SHADOW_INSTANCES.remove(h.shadowBe);
        if (h.coreConn != null) {
            try {
                h.coreConn.destroy();
            } catch (IllegalStateException ignored) {
            }
            h.coreConn = null;
        }
        h.linkedCoreNode = null;
        try {
            h.shadowMainNode.destroy();
        } catch (Throwable ignored) {
        }
    }
}
