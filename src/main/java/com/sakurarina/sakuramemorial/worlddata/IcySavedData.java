package com.sakurarina.sakuramemorial.worlddata;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.IcyEntity;
import com.sakurarina.sakuramemorial.item.IcySummonState;
import com.sakurarina.sakuramemorial.item.IcyTotemState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Overworld-mounted {@link SavedData} tracking each player's active {@link IcyEntity}
 * across all dimensions, including its last known dimension and {@link BlockPos} for
 * chunk-loaded / unloaded status detection.
 */
public class IcySavedData extends SavedData {

    private static final String DATA_NAME = SakuraMemorial.MOD_ID + "_icy_data";
    private static final String TAG_RECORDS = "Records";
    private static final String TAG_PLAYER_UUID = "PlayerUUID";
    private static final String TAG_ICY_UUID = "IcyUUID";
    private static final String TAG_DIMENSION = "Dimension";
    private static final String TAG_POS_X = "PosX";
    private static final String TAG_POS_Y = "PosY";
    private static final String TAG_POS_Z = "PosZ";
    private static final String TAG_TOTEM_USED = "TotemUsed";

    public static final Factory<IcySavedData> FACTORY = new Factory<>(IcySavedData::new, IcySavedData::load);

    public record IcyRecord(UUID icyUUID, ResourceKey<Level> dimensionKey, BlockPos lastBlockPos, boolean totemUsed) {
    }

    private final Map<UUID, IcyRecord> records = new HashMap<>();

    public IcySavedData() {
    }

    public static IcySavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static IcySavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        IcySavedData data = new IcySavedData();
        ListTag list = tag.getList(TAG_RECORDS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID(TAG_PLAYER_UUID) || !entry.hasUUID(TAG_ICY_UUID) || !entry.contains(TAG_DIMENSION, Tag.TAG_STRING)) {
                continue;
            }
            ResourceLocation dimLoc = ResourceLocation.tryParse(entry.getString(TAG_DIMENSION));
            if (dimLoc == null) {
                continue;
            }
            UUID playerUUID = entry.getUUID(TAG_PLAYER_UUID);
            UUID icyUUID = entry.getUUID(TAG_ICY_UUID);
            ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimLoc);
            BlockPos pos = new BlockPos(
                    entry.getInt(TAG_POS_X),
                    entry.getInt(TAG_POS_Y),
                    entry.getInt(TAG_POS_Z)
            );
            boolean totemUsed = entry.getBoolean(TAG_TOTEM_USED);
            data.records.put(playerUUID, new IcyRecord(icyUUID, dimKey, pos, totemUsed));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, IcyRecord> entry : records.entrySet()) {
            IcyRecord rec = entry.getValue();
            CompoundTag compound = new CompoundTag();
            compound.putUUID(TAG_PLAYER_UUID, entry.getKey());
            compound.putUUID(TAG_ICY_UUID, rec.icyUUID());
            compound.putString(TAG_DIMENSION, rec.dimensionKey().location().toString());
            compound.putInt(TAG_POS_X, rec.lastBlockPos().getX());
            compound.putInt(TAG_POS_Y, rec.lastBlockPos().getY());
            compound.putInt(TAG_POS_Z, rec.lastBlockPos().getZ());
            compound.putBoolean(TAG_TOTEM_USED, rec.totemUsed());
            list.add(compound);
        }
        tag.put(TAG_RECORDS, list);
        return tag;
    }

    @Nullable
    public IcyRecord getRecord(UUID playerUUID) {
        return records.get(playerUUID);
    }

    public boolean hasRecord(UUID playerUUID) {
        return records.containsKey(playerUUID);
    }

    public void putRecord(UUID playerUUID, UUID icyUUID, ResourceKey<Level> dimensionKey, BlockPos pos) {
        putRecord(playerUUID, icyUUID, dimensionKey, pos, false);
    }

    public void putRecord(UUID playerUUID, UUID icyUUID, ResourceKey<Level> dimensionKey, BlockPos pos, boolean totemUsed) {
        BlockPos immutablePos = pos.immutable();
        IcyRecord updated = new IcyRecord(icyUUID, dimensionKey, immutablePos, totemUsed);
        IcyRecord existing = records.get(playerUUID);
        if (!updated.equals(existing)) {
            records.put(playerUUID, updated);
            setDirty();
        }
    }

    public void updatePositionIfMatches(UUID playerUUID, UUID icyUUID, ResourceKey<Level> dimensionKey, BlockPos pos) {
        IcyRecord existing = records.get(playerUUID);
        if (existing != null && existing.icyUUID().equals(icyUUID)) {
            BlockPos immutablePos = pos.immutable();
            if (!existing.dimensionKey().equals(dimensionKey) || !existing.lastBlockPos().equals(immutablePos)) {
                records.put(playerUUID, new IcyRecord(icyUUID, dimensionKey, immutablePos, existing.totemUsed()));
                setDirty();
            }
        }
    }

    public void updateTotemUsedIfMatches(UUID playerUUID, UUID icyUUID, boolean totemUsed) {
        IcyRecord existing = records.get(playerUUID);
        if (existing != null && existing.icyUUID().equals(icyUUID) && existing.totemUsed() != totemUsed) {
            records.put(playerUUID, new IcyRecord(icyUUID, existing.dimensionKey(), existing.lastBlockPos(), totemUsed));
            setDirty();
        }
    }

    public void removeRecord(UUID playerUUID) {
        if (records.remove(playerUUID) != null) {
            setDirty();
        }
    }

    public void removeRecordIfMatches(UUID playerUUID, UUID icyUUID) {
        IcyRecord existing = records.get(playerUUID);
        if (existing != null && existing.icyUUID().equals(icyUUID)) {
            records.remove(playerUUID);
            setDirty();
        }
    }

    /**
     * Locates an alive, currently loaded {@link IcyEntity} matching the record across server levels.
     */
    @Nullable
    public IcyEntity findLoadedIcy(MinecraftServer server, IcyRecord record) {
        ServerLevel recordedLevel = server.getLevel(record.dimensionKey());
        if (recordedLevel != null) {
            Entity entity = recordedLevel.getEntity(record.icyUUID());
            if (entity instanceof IcyEntity icy && icy.isAlive() && !icy.isRemoved()) {
                return icy;
            }
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level == recordedLevel) {
                continue;
            }
            Entity entity = level.getEntity(record.icyUUID());
            if (entity instanceof IcyEntity icy && icy.isAlive() && !icy.isRemoved()) {
                // Keep dimension & position in sync if Icy moved between dimensions
                updatePositionIfMatches(icy.getOwnerUUID(), icy.getUUID(), level.dimension(), icy.blockPosition());
                return icy;
            }
        }
        return null;
    }

    /**
     * Returns whether the given loaded Icy is currently inside an actively loaded &amp; entity-ticking chunk.
     */
    public static boolean isEntityInLoadedChunk(IcyEntity icy) {
        if (!(icy.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos pos = icy.blockPosition();
        return serverLevel.areEntitiesLoaded(ChunkPos.asLong(pos))
                && serverLevel.isPositionEntityTicking(pos);
    }

    /**
     * Resolves the current {@link IcySummonState} for the given player, cleaning up orphaned records
     * only if the recorded chunk is verified to be actively loaded and ticking with no Icy present.
     */
    public IcySummonState resolvePlayerIcyState(MinecraftServer server, UUID playerUUID) {
        IcyRecord record = records.get(playerUUID);
        if (record == null) {
            return IcySummonState.NONE;
        }

        IcyEntity loaded = findLoadedIcy(server, record);
        if (loaded != null) {
            return isEntityInLoadedChunk(loaded) ? IcySummonState.ACTIVE : IcySummonState.UNLOADED;
        }

        ServerLevel expectedLevel = server.getLevel(record.dimensionKey());
        if (expectedLevel != null
                && expectedLevel.areEntitiesLoaded(ChunkPos.asLong(record.lastBlockPos()))
                && expectedLevel.isPositionEntityTicking(record.lastBlockPos())) {
            // Chunk is actively loaded & ticking yet Icy does not exist anywhere -> clean stale record
            removeRecord(playerUUID);
            return IcySummonState.NONE;
        }

        return IcySummonState.UNLOADED;
    }

    /**
     * Resolves the current {@link IcyTotemState} for the given player's living Icy,
     * reusing {@link #resolvePlayerIcyState(MinecraftServer, UUID)} lookup semantics.
     */
    public IcyTotemState resolvePlayerIcyTotemState(MinecraftServer server, UUID playerUUID) {
        IcySummonState summonState = resolvePlayerIcyState(server, playerUUID);
        if (summonState == IcySummonState.NONE) {
            return IcyTotemState.UNSUMMONED;
        }
        IcyRecord record = records.get(playerUUID);
        if (record == null) {
            return IcyTotemState.UNSUMMONED;
        }
        IcyEntity loaded = findLoadedIcy(server, record);
        if (loaded != null) {
            boolean used = loaded.isTotemUsed();
            updateTotemUsedIfMatches(playerUUID, loaded.getUUID(), used);
            return used ? IcyTotemState.USED : IcyTotemState.ACTIVE;
        }
        return record.totemUsed() ? IcyTotemState.USED : IcyTotemState.ACTIVE;
    }

    /**
     * Returns the player's living Icy ONLY if she is currently loaded in an actively ticking chunk.
     */
    @Nullable
    public IcyEntity findRecallableIcy(MinecraftServer server, UUID playerUUID) {
        IcyRecord record = records.get(playerUUID);
        if (record == null) {
            return null;
        }
        IcyEntity loaded = findLoadedIcy(server, record);
        if (loaded != null && isEntityInLoadedChunk(loaded)) {
            return loaded;
        }
        return null;
    }
}
