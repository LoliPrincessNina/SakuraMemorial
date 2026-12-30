package com.sakurarina.sakuramemorial.worlddata;

import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Overworld-mounted {@link SavedData} persisting all <b>Mnemosyne Athenaeum</b> storage unit
 * inventories outside BlockEntity sync tags (preventing client packet overflow / disconnects).
 * <p>
 * Every storage unit block owns a unique {@link UUID} pointing to a {@link UnitRecord} inside
 * this data store. Quantities are stored as exact arbitrary-precision {@link BigInteger}s.
 */
public final class MnemosyneStorageSavedData extends SavedData {

    private static final String DATA_NAME = SakuraMemorial.MOD_ID + "_mnemosyne_storage";
    public static final Factory<MnemosyneStorageSavedData> FACTORY =
            new Factory<>(MnemosyneStorageSavedData::new, MnemosyneStorageSavedData::load);

    public static final class UnitRecord {
        public final LinkedHashMap<AEKey, BigInteger> stacks = new LinkedHashMap<>();
        public final List<AEKey> filters = new ArrayList<>();
        public final LinkedHashMap<AEKey, Long> overflowThresholds = new LinkedHashMap<>();
        public boolean blacklistMode = false;
        public int priority = 0;
        @Nullable
        public AEKey bulkLockedKey = null;
        public boolean bulkCompressedView = false;
        @Nullable
        public AEKey overflowConvertOutput = null;
        public long overflowConvertRatio = 256L;
        public long overflowBuffer = 0L;
        public BigInteger cachedTotalBytes = BigInteger.ZERO;

        public void recomputeTotalBytes() {
            BigInteger sum = BigInteger.ZERO;
            for (BigInteger amt : stacks.values()) {
                if (amt != null && amt.signum() > 0) {
                    sum = sum.add(amt);
                }
            }
            cachedTotalBytes = sum;
        }

        public boolean matchesFilter(AEKey key) {
            if (filters.isEmpty()) {
                return true;
            }
            boolean contains = filters.contains(key);
            return blacklistMode ? !contains : contains;
        }
    }

    private final Map<UUID, UnitRecord> records = new LinkedHashMap<>();

    public MnemosyneStorageSavedData() {
    }

    public static MnemosyneStorageSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public UnitRecord getOrCreate(UUID id) {
        return records.computeIfAbsent(id, k -> {
            setDirty();
            return new UnitRecord();
        });
    }

    @Nullable
    public UnitRecord getRecord(UUID id) {
        return records.get(id);
    }

    public void removeRecord(UUID id) {
        if (records.remove(id) != null) {
            setDirty();
        }
    }

    public void markDirty() {
        setDirty();
    }

    public static MnemosyneStorageSavedData load(CompoundTag root, HolderLookup.Provider registries) {
        MnemosyneStorageSavedData data = new MnemosyneStorageSavedData();
        ListTag list = root.getList("Units", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag u = list.getCompound(i);
            if (!u.hasUUID("Id")) {
                continue;
            }
            UUID id = u.getUUID("Id");
            UnitRecord rec = new UnitRecord();
            rec.blacklistMode = u.getBoolean("Blacklist");
            rec.priority = u.getInt("Priority");
            rec.bulkCompressedView = u.getBoolean("BulkComp");
            rec.overflowConvertRatio = Math.max(1L, u.contains("ConvRatio") ? u.getLong("ConvRatio") : 256L);
            rec.overflowBuffer = Math.max(0L, u.getLong("ConvBuf"));

            if (u.contains("BulkKey", Tag.TAG_COMPOUND)) {
                rec.bulkLockedKey = AEKey.fromTagGeneric(registries, u.getCompound("BulkKey"));
            }
            if (u.contains("ConvOut", Tag.TAG_COMPOUND)) {
                rec.overflowConvertOutput = AEKey.fromTagGeneric(registries, u.getCompound("ConvOut"));
            }

            ListTag fList = u.getList("Filters", Tag.TAG_COMPOUND);
            for (int j = 0; j < fList.size(); j++) {
                AEKey k = AEKey.fromTagGeneric(registries, fList.getCompound(j));
                if (k != null) {
                    rec.filters.add(k);
                }
            }

            ListTag tList = u.getList("Thresholds", Tag.TAG_COMPOUND);
            for (int j = 0; j < tList.size(); j++) {
                CompoundTag te = tList.getCompound(j);
                AEKey k = AEKey.fromTagGeneric(registries, te.getCompound("K"));
                long th = te.getLong("T");
                if (k != null && th >= 0L) {
                    rec.overflowThresholds.put(k, th);
                }
            }

            ListTag sList = u.getList("Stacks", Tag.TAG_COMPOUND);
            for (int j = 0; j < sList.size(); j++) {
                CompoundTag se = sList.getCompound(j);
                AEKey k = AEKey.fromTagGeneric(registries, se.getCompound("K"));
                if (k == null) {
                    continue;
                }
                BigInteger v = null;
                if (se.contains("VB", Tag.TAG_BYTE_ARRAY)) {
                    byte[] bytes = se.getByteArray("VB");
                    if (bytes.length > 0) {
                        v = new BigInteger(bytes);
                    }
                } else if (se.contains("V", Tag.TAG_STRING)) {
                    try {
                        v = new BigInteger(se.getString("V"));
                    } catch (NumberFormatException ignored) {
                    }
                }
                if (v != null && v.signum() > 0) {
                    rec.stacks.put(k, v);
                }
            }
            rec.recomputeTotalBytes();
            data.records.put(id, rec);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, UnitRecord> entry : records.entrySet()) {
            UnitRecord rec = entry.getValue();
            CompoundTag u = new CompoundTag();
            u.putUUID("Id", entry.getKey());
            u.putBoolean("Blacklist", rec.blacklistMode);
            u.putInt("Priority", rec.priority);
            u.putBoolean("BulkComp", rec.bulkCompressedView);
            u.putLong("ConvRatio", rec.overflowConvertRatio);
            u.putLong("ConvBuf", rec.overflowBuffer);

            if (rec.bulkLockedKey != null) {
                u.put("BulkKey", rec.bulkLockedKey.toTagGeneric(registries));
            }
            if (rec.overflowConvertOutput != null) {
                u.put("ConvOut", rec.overflowConvertOutput.toTagGeneric(registries));
            }

            ListTag fList = new ListTag();
            for (AEKey k : rec.filters) {
                if (k != null) {
                    fList.add(k.toTagGeneric(registries));
                }
            }
            u.put("Filters", fList);

            ListTag tList = new ListTag();
            for (Map.Entry<AEKey, Long> te : rec.overflowThresholds.entrySet()) {
                if (te.getKey() != null && te.getValue() != null) {
                    CompoundTag ct = new CompoundTag();
                    ct.put("K", te.getKey().toTagGeneric(registries));
                    ct.putLong("T", te.getValue());
                    tList.add(ct);
                }
            }
            u.put("Thresholds", tList);

            ListTag sList = new ListTag();
            for (Map.Entry<AEKey, BigInteger> se : rec.stacks.entrySet()) {
                if (se.getKey() != null && se.getValue() != null && se.getValue().signum() > 0) {
                    CompoundTag cs = new CompoundTag();
                    cs.put("K", se.getKey().toTagGeneric(registries));
                    // Binary two's-complement byte array: 2.4x smaller than decimal string & avoids NBT 65535-byte writeUTF limit
                    cs.putByteArray("VB", se.getValue().toByteArray());
                    sList.add(cs);
                }
            }
            u.put("Stacks", sList);
            list.add(u);
        }
        root.put("Units", list);
        return root;
    }
}
