package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumUnitBlock;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * {@link ICellHandler} adapter allowing <b>Mnemosyne Athenaeum</b> finite/tiered/bulk/unstackable/overflow/omniverse
 * storage unit block items to be transferred directly in AE2's ME IO Port and Mnemosyne's own IO Port,
 * just like regular ME Storage Cells.
 */
public final class MnemosyneStorageUnitCellHandler implements ICellHandler {

    public static final MnemosyneStorageUnitCellHandler INSTANCE = new MnemosyneStorageUnitCellHandler();

    private MnemosyneStorageUnitCellHandler() {
    }

    @Nullable
    public static MnemosyneUnitKind resolveTransferableKind(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof MnemosyneAthenaeumUnitBlock ub) {
            MnemosyneUnitKind kind = ub.getKind();
            if (kind.isStorageUnit() && !kind.isInfiniteUnit() && kind != MnemosyneUnitKind.STORAGE_EVERYTHING) {
                return kind;
            }
        }
        return null;
    }

    @Override
    public boolean isCell(ItemStack is) {
        return resolveTransferableKind(is) != null;
    }

    @Nullable
    @Override
    public StorageCell getCellInventory(ItemStack is, @Nullable ISaveProvider host) {
        MnemosyneUnitKind kind = resolveTransferableKind(is);
        if (kind == null) {
            return null;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        MnemosyneStorageSavedData savedData = MnemosyneStorageSavedData.get(server);
        ServerLevel level = server.overworld();
        return new MnemosyneUnitStorageCell(is, kind, savedData, level, host);
    }

    private static final class MnemosyneUnitStorageCell implements StorageCell, IBigIntegerMEStorage {
        private final ItemStack stack;
        private final MnemosyneUnitKind kind;
        private final MnemosyneStorageSavedData savedData;
        @Nullable
        private final ServerLevel level;
        @Nullable
        private final ISaveProvider host;
        @Nullable
        private UUID storageId;
        @Nullable
        private MnemosyneUnitStorage delegate;
        private boolean isPersisted = true;

        MnemosyneUnitStorageCell(
                ItemStack stack,
                MnemosyneUnitKind kind,
                MnemosyneStorageSavedData savedData,
                @Nullable ServerLevel level,
                @Nullable ISaveProvider host
        ) {
            this.stack = stack;
            this.kind = kind;
            this.savedData = savedData;
            this.level = level;
            this.host = host;
            this.storageId = extractStorageId(stack);
            if (this.storageId != null) {
                this.delegate = new MnemosyneUnitStorage(kind, this.storageId, savedData, level, null, this::onChanged);
            }
        }

        @Nullable
        private static UUID extractStorageId(ItemStack stack) {
            UUID id = stack.get(ModDataComponents.MNEMOSYNE_STORAGE_ID.get());
            if (id != null) {
                return id;
            }
            // Fallback: Ctrl+Middle-Click / NBT-preserving tools store StorageId inside BLOCK_ENTITY_DATA
            CustomData beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
            if (beData != null) {
                CompoundTag tag = beData.copyTag();
                if (tag.hasUUID("StorageId")) {
                    return tag.getUUID("StorageId");
                }
            }
            return null;
        }

        @Nullable
        private MnemosyneUnitStorage resolveDelegate() {
            if (delegate == null) {
                UUID id = extractStorageId(stack);
                if (id != null) {
                    this.storageId = id;
                    this.delegate = new MnemosyneUnitStorage(kind, id, savedData, level, null, this::onChanged);
                }
            }
            return delegate;
        }

        private MnemosyneUnitStorage ensureDelegateForWrite() {
            if (resolveDelegate() == null) {
                storageId = UUID.randomUUID();
                stack.set(ModDataComponents.MNEMOSYNE_STORAGE_ID.get(), storageId);
                delegate = new MnemosyneUnitStorage(kind, storageId, savedData, level, null, this::onChanged);
            }
            return delegate;
        }

        /**
         * Follows AE2's {@code BasicCellInventory} contract: mark dirty and notify the host
         * (which calls {@link #persist()} when saving); only call {@link #persist()} directly
         * when there is no host. NEVER call {@code host.saveChanges()} from inside {@link #persist()}.
         */
        private void onChanged() {
            this.isPersisted = false;
            if (host != null) {
                host.saveChanges();
            } else {
                persist();
            }
        }

        @Override
        public CellState getStatus() {
            MnemosyneUnitStorage del = resolveDelegate();
            if (del == null || del.getRecord().stacks.isEmpty()) {
                return CellState.EMPTY;
            }
            return CellState.NOT_EMPTY;
        }

        @Override
        public double getIdleDrain() {
            // Cap standalone cell idle drain so AE2/ECOP ME Chests (1,600 AE internal buffer)
            // never brown out when inspecting high-tier Mnemosyne storage units.
            return Math.min(kind.getIdlePowerAePerTick(), 8.0);
        }

        @Override
        public void persist() {
            if (this.isPersisted) {
                return;
            }
            if (delegate != null && storageId != null) {
                MnemosyneStorageSavedData.UnitRecord rec = delegate.getRecord();
                boolean hasData = !rec.stacks.isEmpty() || !rec.filters.isEmpty()
                        || rec.bulkLockedKey != null || rec.priority != 0;
                if (hasData) {
                    stack.set(ModDataComponents.MNEMOSYNE_STORAGE_ID.get(), storageId);
                    stack.set(ModDataComponents.MNEMOSYNE_STORAGE_SUMMARY.get(),
                            new ModDataComponents.MnemosyneStorageSummary(
                                    rec.stacks.size(), rec.cachedTotalBytes.toString()));
                } else {
                    stack.remove(ModDataComponents.MNEMOSYNE_STORAGE_ID.get());
                    stack.remove(ModDataComponents.MNEMOSYNE_STORAGE_SUMMARY.get());
                }
            }
            this.isPersisted = true;
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0L) {
                return 0L;
            }
            if (delegate == null) {
                if (mode == Actionable.SIMULATE) {
                    // Simulate with an ephemeral in-memory SavedData without dirtying real SavedData or ItemStack
                    UUID probeId = UUID.randomUUID();
                    MnemosyneUnitStorage probe = new MnemosyneUnitStorage(
                            kind, probeId, new MnemosyneStorageSavedData(), level, null, () -> {});
                    return probe.insert(what, amount, Actionable.SIMULATE, source);
                }
                ensureDelegateForWrite();
            }
            long inserted = delegate.insert(what, amount, mode, source);
            if (mode == Actionable.MODULATE && inserted > 0L) {
                onChanged();
            }
            return inserted;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            MnemosyneUnitStorage del = resolveDelegate();
            if (del == null || amount <= 0L) {
                return 0L;
            }
            long extracted = del.extract(what, amount, mode, source);
            if (mode == Actionable.MODULATE && extracted > 0L) {
                onChanged();
            }
            return extracted;
        }

        @Override
        public java.math.BigInteger insertBig(AEKey what, java.math.BigInteger amount, Actionable mode, IActionSource source) {
            if (amount == null || amount.signum() <= 0) {
                return java.math.BigInteger.ZERO;
            }
            if (delegate == null) {
                if (mode == Actionable.SIMULATE) {
                    UUID probeId = UUID.randomUUID();
                    MnemosyneUnitStorage probe = new MnemosyneUnitStorage(
                            kind, probeId, new MnemosyneStorageSavedData(), level, null, () -> {});
                    return probe.insertBig(what, amount, Actionable.SIMULATE, source);
                }
                ensureDelegateForWrite();
            }
            java.math.BigInteger inserted = delegate.insertBig(what, amount, mode, source);
            if (mode == Actionable.MODULATE && inserted.signum() > 0) {
                onChanged();
            }
            return inserted;
        }

        @Override
        public java.math.BigInteger extractBig(AEKey what, java.math.BigInteger amount, Actionable mode, IActionSource source) {
            MnemosyneUnitStorage del = resolveDelegate();
            if (del == null || amount == null || amount.signum() <= 0) {
                return java.math.BigInteger.ZERO;
            }
            java.math.BigInteger extracted = del.extractBig(what, amount, mode, source);
            if (mode == Actionable.MODULATE && extracted.signum() > 0) {
                onChanged();
            }
            return extracted;
        }

        @Override
        public java.math.BigInteger getBigAmount(AEKey what) {
            MnemosyneUnitStorage del = resolveDelegate();
            return del != null ? del.getBigAmount(what) : java.math.BigInteger.ZERO;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            MnemosyneUnitStorage del = resolveDelegate();
            if (del != null) {
                del.getAvailableStacks(out);
            }
        }

        @Override
        public Component getDescription() {
            return stack.getHoverName();
        }
    }
}
