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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * 16-slot (4x4) GenericStackInv for Sakura Dreamweaver that:
 * 1. Accepts fluids (AEFluidKey) and all non-item AEKeys (rejects AEItemKey).
 * 2. Enforces distinct AEKeys across all slots (no two slots may hold the same AEKey).
 * 3. Scales per-slot capacity dynamically via a supplier (Capacity Cards).
 */
public class DistinctGenericKeyInv extends GenericStackInv {

    public static final int GRID_COLS = 4;
    public static final int GRID_ROWS = 4;
    public static final int SLOT_COUNT = GRID_COLS * GRID_ROWS; // 16

    private final LongSupplier capacitySupplier;

    public DistinctGenericKeyInv(@Nullable Runnable listener, LongSupplier capacitySupplier) {
        super(listener, Mode.STORAGE, SLOT_COUNT);
        this.capacitySupplier = Objects.requireNonNull(capacitySupplier, "capacitySupplier");
    }

    public static boolean isAllowedGenericKey(@Nullable AEKey key) {
        if (key == null) {
            return false;
        }
        return !(key instanceof AEItemKey) && key.getType() != AEKeyType.items();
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
        return type != null && type != AEKeyType.items() && super.isSupportedType(type);
    }

    @Override
    public boolean isAllowedIn(int slot, AEKey what) {
        if (!isAllowedGenericKey(what) || !super.isAllowedIn(slot, what)) {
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
        if (space == AEKeyType.items()) {
            return 0L;
        }
        return Math.max(1L, capacitySupplier.getAsLong());
    }

    @Override
    public long getMaxAmount(AEKey key) {
        if (!isAllowedGenericKey(key)) {
            return 0L;
        }
        return getCapacity(key.getType());
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!isAllowedGenericKey(what) || amount <= 0L) {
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
            if (!isAllowedGenericKey(stack.what())) {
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

    /**
     * Exposes fluid keys stored in the input/output {@link DistinctGenericKeyInv} as a standard
     * NeoForge {@link IFluidHandler} for external pipes and fluid conduits.
     */
    public static final class FluidHandlerView implements IFluidHandler {
        private final DistinctGenericKeyInv input;
        private final DistinctGenericKeyInv output;
        private final boolean allowInsert;
        private final boolean allowExtract;

        public FluidHandlerView(DistinctGenericKeyInv input, DistinctGenericKeyInv output, boolean allowInsert, boolean allowExtract) {
            this.input = input;
            this.output = output;
            this.allowInsert = allowInsert;
            this.allowExtract = allowExtract;
        }

        @Override
        public int getTanks() {
            return input.size() + output.size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            GenericStack gs = tank < input.size() ? input.getStack(tank) : output.getStack(tank - input.size());
            if (gs != null && gs.what() instanceof AEFluidKey fk && gs.amount() > 0L) {
                return fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount()));
            }
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return (int) Math.min(Integer.MAX_VALUE, input.getCapacity(AEKeyType.fluids()));
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return allowInsert && tank >= 0 && tank < input.size() && !stack.isEmpty();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!allowInsert || resource.isEmpty()) {
                return 0;
            }
            AEFluidKey key = AEFluidKey.of(resource);
            Actionable act = action.execute() ? Actionable.MODULATE : Actionable.SIMULATE;
            long inserted = input.insert(key, resource.getAmount(), act, null);
            return (int) Math.min(Integer.MAX_VALUE, inserted);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (!allowExtract || resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            AEFluidKey key = AEFluidKey.of(resource);
            int slot = output.findSlot(key);
            if (slot < 0) {
                return FluidStack.EMPTY;
            }
            Actionable act = action.execute() ? Actionable.MODULATE : Actionable.SIMULATE;
            long extracted = output.extract(slot, key, resource.getAmount(), act);
            return extracted > 0L ? key.toStack((int) Math.min(Integer.MAX_VALUE, extracted)) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (!allowExtract || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            Actionable act = action.execute() ? Actionable.MODULATE : Actionable.SIMULATE;
            for (int i = 0; i < output.size(); i++) {
                AEKey k = output.getKey(i);
                if (k instanceof AEFluidKey fk && output.getAmount(i) > 0L) {
                    long extracted = output.extract(i, fk, maxDrain, act);
                    if (extracted > 0L) {
                        return fk.toStack((int) Math.min(Integer.MAX_VALUE, extracted));
                    }
                }
            }
            return FluidStack.EMPTY;
        }
    }
}
