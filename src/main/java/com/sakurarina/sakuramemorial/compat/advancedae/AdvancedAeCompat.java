package com.sakurarina.sakuramemorial.compat.advancedae;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reflection-isolated runtime adapter for AdvancedAE's {@code QuantumCrafterEntity}.
 */
final class AdvancedAeCompat {

    private static volatile boolean initAttempted = false;
    private static volatile boolean available = false;

    private static Class<?> qcEntityCls;
    private static Method mGetTerminalPatternInv;
    private static Method mGetEnabledSlots;
    private static Method mGetInvalidSlots;
    private static Method mGetPatternConfigInputs;
    private static Method mGetPatternConfigOutput;
    private static Method mToggleEnable;
    private static Method mSetStockAmount;
    private static Method mSetMaxCrafted;
    private static Method mGetCustomName;

    private AdvancedAeCompat() {
    }

    private static void ensureInit() {
        if (initAttempted) {
            return;
        }
        synchronized (AdvancedAeCompat.class) {
            if (initAttempted) {
                return;
            }
            initAttempted = true;
            try {
                qcEntityCls = Class.forName("net.pedroksl.advanced_ae.common.entities.QuantumCrafterEntity");
                mGetTerminalPatternInv = qcEntityCls.getMethod("getTerminalPatternInventory");
                mGetEnabledSlots = qcEntityCls.getMethod("getEnabledPatternSlots");
                mGetInvalidSlots = qcEntityCls.getMethod("getInvalidPatternSlots");
                mGetPatternConfigInputs = qcEntityCls.getMethod("getPatternConfigInputs", int.class);
                mGetPatternConfigOutput = qcEntityCls.getMethod("getPatternConfigOutput", int.class);
                mToggleEnable = qcEntityCls.getMethod("toggleEnablePattern", int.class);
                mSetStockAmount = qcEntityCls.getMethod("setStockAmount", int.class, int.class, long.class);
                mSetMaxCrafted = qcEntityCls.getMethod("setMaxCrafted", int.class, long.class);
                try {
                    mGetCustomName = qcEntityCls.getMethod("getCustomName");
                } catch (NoSuchMethodException ignored) {
                    mGetCustomName = null;
                }
                available = true;
            } catch (Throwable t) {
                SakuraMemorial.LOGGER.warn("[Mnemosyne] Failed to bind AdvancedAE QuantumCrafter bridge: {}", t.toString());
                available = false;
            }
        }
    }

    @SuppressWarnings("unchecked")
    static List<AdvancedAeBridge.ExternalQuantumCrafterView> listExternalQuantumCrafters(IGrid grid) {
        ensureInit();
        if (!available) {
            return List.of();
        }
        List<AdvancedAeBridge.ExternalQuantumCrafterView> out = new ArrayList<>();
        try {
            Set<?> machines = grid.getMachines(qcEntityCls);
            for (Object obj : machines) {
                if (!(obj instanceof BlockEntity be) || be.isRemoved()) {
                    continue;
                }
                String name = Component.translatable("gui.sakuramemorial.compat.default_quantum_crafter").getString();
                if (mGetCustomName != null) {
                    Object cn = mGetCustomName.invoke(obj);
                    if (cn instanceof Component c && !c.getString().isEmpty()) {
                        name = c.getString();
                    }
                }
                InternalInventory patInv = (InternalInventory) mGetTerminalPatternInv.invoke(obj);
                List<Boolean> enabledList = (List<Boolean>) mGetEnabledSlots.invoke(obj);
                List<Boolean> invalidList = (List<Boolean>) mGetInvalidSlots.invoke(obj);
                int size = patInv.size();
                List<AdvancedAeBridge.ExternalQuantumSlot> slots = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    ItemStack pat = patInv.getStackInSlot(i).copy();
                    boolean en = enabledList != null && i < enabledList.size() && Boolean.TRUE.equals(enabledList.get(i));
                    boolean inv = invalidList != null && i < invalidList.size() && Boolean.TRUE.equals(invalidList.get(i));
                    long maxCrafted = 0L;
                    Map<AEKey, Long> inputStocks = new LinkedHashMap<>();
                    if (!pat.isEmpty()) {
                        try {
                            Object outPair = mGetPatternConfigOutput.invoke(obj, i);
                            if (outPair instanceof Pair<?, ?> p && p.getSecond() instanceof Long l) {
                                maxCrafted = l;
                            }
                            Object inMap = mGetPatternConfigInputs.invoke(obj, i);
                            if (inMap instanceof Map<?, ?> m) {
                                for (var e : m.entrySet()) {
                                    if (e.getKey() instanceof AEKey k && e.getValue() instanceof Long v) {
                                        inputStocks.put(k, v);
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    slots.add(new AdvancedAeBridge.ExternalQuantumSlot(i, pat, en, inv, maxCrafted, inputStocks));
                }
                out.add(new AdvancedAeBridge.ExternalQuantumCrafterView(be.getBlockPos(), name, slots));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static boolean toggleExternalPatternEnabled(ServerLevel level, BlockPos pos, int slot) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !qcEntityCls.isInstance(be)) {
            return false;
        }
        try {
            mToggleEnable.invoke(be, slot);
            be.setChanged();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean setExternalMaxCrafted(ServerLevel level, BlockPos pos, int slot, long maxCrafted) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !qcEntityCls.isInstance(be)) {
            return false;
        }
        try {
            mSetMaxCrafted.invoke(be, slot, Math.max(0L, maxCrafted));
            be.setChanged();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean setExternalInputStock(ServerLevel level, BlockPos pos, int slot, int inputIdx, long stock) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !qcEntityCls.isInstance(be)) {
            return false;
        }
        try {
            mSetStockAmount.invoke(be, slot, inputIdx, Math.max(0L, stock));
            be.setChanged();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static ItemStack swapExternalPattern(ServerLevel level, BlockPos pos, int slot, ItemStack newPattern) {
        ensureInit();
        if (!available || !level.isLoaded(pos)) {
            return newPattern;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !qcEntityCls.isInstance(be)) {
            return newPattern;
        }
        try {
            InternalInventory inv = (InternalInventory) mGetTerminalPatternInv.invoke(be);
            if (slot < 0 || slot >= inv.size()) {
                return newPattern;
            }
            ItemStack prev = inv.getStackInSlot(slot).copy();
            if (newPattern.isEmpty()) {
                inv.setItemDirect(slot, ItemStack.EMPTY);
            } else {
                inv.setItemDirect(slot, newPattern.copyWithCount(1));
            }
            be.setChanged();
            return prev;
        } catch (Throwable ignored) {
            return newPattern;
        }
    }
}
