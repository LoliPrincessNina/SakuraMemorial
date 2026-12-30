package com.sakurarina.sakuramemorial.worlddata;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent registry for Alice in Wonderland 0.5x shrinking keyhole secret vaults.
 * While a vault's chest remains unopened ({@code unlocked == false}), its entire shell is
 * immune to mining, explosions, Omni-Tool, Memorial Staff, Dreamwand, and Free Phase clipping.
 */
public class WonderlandKeyholeVaultSavedData extends SavedData {

    private static final String DATA_NAME = SakuraMemorial.MOD_ID + "_wonderland_keyhole_vaults";

    public static final class VaultRecord {
        public final UUID id;
        public final BoundingBox vaultBox;
        public final BlockPos doorPos;
        public final BlockPos chestPos;
        public final BlockPos exitPos;
        public boolean unlocked;

        public VaultRecord(UUID id, BoundingBox vaultBox, BlockPos doorPos,
                           BlockPos chestPos, BlockPos exitPos, boolean unlocked) {
            this.id = id;
            this.vaultBox = vaultBox;
            this.doorPos = doorPos;
            this.chestPos = chestPos;
            this.exitPos = exitPos;
            this.unlocked = unlocked;
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putIntArray("Box", new int[]{
                    vaultBox.minX(), vaultBox.minY(), vaultBox.minZ(),
                    vaultBox.maxX(), vaultBox.maxY(), vaultBox.maxZ()
            });
            tag.putLong("Door", doorPos.asLong());
            tag.putLong("Chest", chestPos.asLong());
            tag.putLong("Exit", exitPos.asLong());
            tag.putBoolean("Unlocked", unlocked);
            return tag;
        }

        static VaultRecord load(CompoundTag tag) {
            UUID id = tag.getUUID("Id");
            int[] b = tag.getIntArray("Box");
            BoundingBox box = new BoundingBox(b[0], b[1], b[2], b[3], b[4], b[5]);
            return new VaultRecord(
                    id,
                    box,
                    BlockPos.of(tag.getLong("Door")),
                    BlockPos.of(tag.getLong("Chest")),
                    BlockPos.of(tag.getLong("Exit")),
                    tag.getBoolean("Unlocked")
            );
        }
    }

    private final Map<UUID, VaultRecord> vaults = new LinkedHashMap<>();

    public WonderlandKeyholeVaultSavedData() {
    }

    public static WonderlandKeyholeVaultSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(WonderlandKeyholeVaultSavedData::new, WonderlandKeyholeVaultSavedData::load),
                DATA_NAME
        );
    }

    public static WonderlandKeyholeVaultSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        WonderlandKeyholeVaultSavedData data = new WonderlandKeyholeVaultSavedData();
        ListTag list = tag.getList("Vaults", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            VaultRecord rec = VaultRecord.load(list.getCompound(i));
            data.vaults.put(rec.id, rec);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (VaultRecord rec : vaults.values()) {
            list.add(rec.save());
        }
        tag.put("Vaults", list);
        return tag;
    }

    public void registerVaultIfAbsent(BoundingBox vaultBox, BlockPos doorPos, BlockPos chestPos, BlockPos exitPos) {
        for (VaultRecord existing : vaults.values()) {
            if (existing.doorPos.equals(doorPos)) {
                return;
            }
        }
        VaultRecord rec = new VaultRecord(UUID.randomUUID(), vaultBox, doorPos, chestPos, exitPos, false);
        vaults.put(rec.id, rec);
        setDirty();
    }

    public List<VaultRecord> getAllVaults() {
        return new ArrayList<>(vaults.values());
    }

    @Nullable
    public VaultRecord findLockedVaultContaining(BlockPos pos) {
        for (VaultRecord rec : vaults.values()) {
            if (!rec.unlocked && rec.vaultBox.isInside(pos)) {
                return rec;
            }
        }
        return null;
    }

    @Nullable
    public VaultRecord findLockedVaultByChest(BlockPos chestPos) {
        for (VaultRecord rec : vaults.values()) {
            if (!rec.unlocked && rec.chestPos.equals(chestPos)) {
                return rec;
            }
        }
        return null;
    }

    public static boolean isInLockedVault(ServerLevel level, BlockPos pos) {
        return get(level).findLockedVaultContaining(pos) != null;
    }
}
