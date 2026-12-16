package com.loliprincessnina.sakuramemorial.machine;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.helpers.externalstorage.GenericStackInv;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * 8-slot (2x4) GenericStackInv for Sakura Dreamweaver that:
 * 1. Strictly rejects AEItemKey and AEFluidKey (only accepts non-item, non-fluid AEKeys).
 * 2. Enforces distinct AEKeys across all slots (no two slots may hold the same AEKey).
 * 3. Scales per-slot capacity dynamically via a supplier (Capacity Cards).
 */
public class DistinctGenericKeyInv extends GenericStackInv {

    public static final int SLOT_COUNT = 8;

    private final LongSupplier capacitySupplier;

    public DistinctGenericKeyInv(@Nullable Runnable listener, LongSupplier capacitySupplier) {
        super(listener, Mode.STORAGE, SLOT_COUNT);
        this.capacitySupplier = Objects.requireNonNull(capacitySupplier, "capacitySupplier");
    }

    public static boolean isNonItemNonFluidKey(@Nullable AEKey key) {
        if (key == null) {
            return false;
        }
        return !(key instanceof AEItemKey) && !(key instanceof AEFluidKey)
                && key.getType() != AEKeyType.items()
                && key.getType() != AEKeyType.fluids();
    }

    @Override
    public boolean isSupportedType(AEKeyType type) {
        return type != null && type != AEKeyType.items() && type != AEKeyType.fluids() && super.isSupportedType(type);
    }

    @Override
    public boolean isAllowedIn(int slot, AEKey what) {
        if (!isNonItemNonFluidKey(what) || !super.isAllowedIn(slot, what)) {
            return false;
        }
        // Disallow inserting into this slot if another slot already stores the same AEKey
        for (int i = 0; i < size(); i++) {
            if (i != slot && what.equals(getKey(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long getCapacity(AEKeyType space) {
        if (space == AEKeyType.items() || space == AEKeyType.fluids()) {
            return 0L;
        }
        return Math.max(1L, capacitySupplier.getAsLong());
    }

    @Override
    public long getMaxAmount(AEKey key) {
        if (!isNonItemNonFluidKey(key)) {
            return 0L;
        }
        return getCapacity(key.getType());
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!isNonItemNonFluidKey(what) || amount <= 0L) {
            return 0L;
        }
        // Prefer existing slot holding the same key
        for (int i = 0; i < size(); i++) {
            if (what.equals(getKey(i))) {
                return insert(i, what, amount, mode);
            }
        }
        // Otherwise place into first empty slot
        for (int i = 0; i < size(); i++) {
            if (getKey(i) == null) {
                return insert(i, what, amount, mode);
            }
        }
        return 0L;
    }

    public long getAmountOf(AEKey what) {
        if (what == null) {
            return 0L;
        }
        for (int i = 0; i < size(); i++) {
            if (what.equals(getKey(i))) {
                return getAmount(i);
            }
        }
        return 0L;
    }

    public int findSlot(AEKey what) {
        if (what == null) {
            return -1;
        }
        for (int i = 0; i < size(); i++) {
            if (what.equals(getKey(i))) {
                return i;
            }
        }
        return -1;
    }

    public boolean canFitAll(List<GenericStack> toInsert) {
        if (toInsert == null || toInsert.isEmpty()) {
            return true;
        }
        Map<AEKey, Long> needed = new HashMap<>();
        for (GenericStack stack : toInsert) {
            if (stack == null || stack.amount() <= 0L) {
                continue;
            }
            if (!isNonItemNonFluidKey(stack.what())) {
                return false;
            }
            needed.merge(stack.what(), stack.amount(), Long::sum);
        }
        int freeSlots = 0;
        for (int i = 0; i < size(); i++) {
            if (getKey(i) == null) {
                freeSlots++;
            }
        }
        for (Map.Entry<AEKey, Long> entry : needed.entrySet()) {
            AEKey key = entry.getKey();
            long req = entry.getValue();
            long cap = getMaxAmount(key);
            int existing = findSlot(key);
            if (existing >= 0) {
                if (getAmount(existing) + req > cap) {
                    return false;
                }
            } else {
                if (freeSlots <= 0 || req > cap) {
                    return false;
                }
                freeSlots--;
            }
        }
        return true;
    }

    /**
     * Exposes input (slots 0..7, insert-only) and output (slots 8..15, extract-only)
     * as a single AE2 GenericInternalInventory for external pipes / ME pattern providers / buses.
     */
    public static final class SidedView implements GenericInternalInventory {
        private final DistinctGenericKeyInv input;
        private final DistinctGenericKeyInv output;
        private final boolean allowInsert;
        private final boolean allowExtract;

        public SidedView(DistinctGenericKeyInv input, DistinctGenericKeyInv output, boolean allowInsert, boolean allowExtract) {
            this.input = input;
            this.output = output;
            this.allowInsert = allowInsert;
            this.allowExtract = allowExtract;
        }

        @Override
        public int size() {
            return input.size() + output.size();
        }

        @Override
        public @Nullable GenericStack getStack(int slot) {
            return slot < input.size() ? input.getStack(slot) : output.getStack(slot - input.size());
        }

        @Override
        public @Nullable AEKey getKey(int slot) {
            return slot < input.size() ? input.getKey(slot) : output.getKey(slot - input.size());
        }

        @Override
        public long getAmount(int slot) {
            return slot < input.size() ? input.getAmount(slot) : output.getAmount(slot - input.size());
        }

        @Override
        public long getMaxAmount(AEKey key) {
            return input.getMaxAmount(key);
        }

        @Override
        public long getCapacity(AEKeyType space) {
            return input.getCapacity(space);
        }

        @Override
        public boolean canInsert() {
            return allowInsert;
        }

        @Override
        public boolean canExtract() {
            return allowExtract;
        }

        @Override
        public void setStack(int slot, @Nullable GenericStack newStack) {
            // External callers must use insert / extract
        }

        @Override
        public boolean isSupportedType(AEKeyType type) {
            return input.isSupportedType(type);
        }

        @Override
        public boolean isAllowedIn(int slot, AEKey what) {
            if (!allowInsert || slot < 0 || slot >= input.size()) {
                return false;
            }
            return input.isAllowedIn(slot, what);
        }

        @Override
        public long insert(int slot, AEKey what, long amount, Actionable mode) {
            if (!allowInsert || slot < 0 || slot >= input.size()) {
                return 0L;
            }
            return input.insert(slot, what, amount, mode);
        }

        @Override
        public long extract(int slot, AEKey what, long amount, Actionable mode) {
            if (!allowExtract || slot < input.size() || slot >= size()) {
                return 0L;
            }
            return output.extract(slot - input.size(), what, amount, mode);
        }

        @Override
        public void beginBatch() {
            input.beginBatch();
            output.beginBatch();
        }

        @Override
        public void endBatch() {
            input.endBatch();
            output.endBatch();
        }

        @Override
        public void endBatchSuppressed() {
            input.endBatchSuppressed();
            output.endBatchSuppressed();
        }

        @Override
        public void onChange() {
            input.onChange();
            output.onChange();
        }
    }
}
