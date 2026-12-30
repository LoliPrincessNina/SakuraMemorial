package com.sakurarina.sakuramemorial.worlddata;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tracks active <b>Mnemosyne Athenaeum</b> cores and wireless frequency channel
 * pools
 * across all dimensions, allowing standalone <b>Mnemosyne Nodes</b> to locate
 * and bind
 * to the corresponding frequency pool cleanly.
 */
public final class MnemosyneChannelSavedData extends SavedData {

    private static final String DATA_NAME = SakuraMemorial.MOD_ID + "_mnemosyne_channels";
    public static final Factory<MnemosyneChannelSavedData> FACTORY = new Factory<>(MnemosyneChannelSavedData::new,
            MnemosyneChannelSavedData::load);

    public record CoreRef(ResourceKey<Level> dimension, BlockPos pos) {
        public GlobalPos toGlobalPos() {
            return GlobalPos.of(dimension, pos);
        }
    }

    private final Set<CoreRef> registeredCores = new LinkedHashSet<>();
    private final Map<CoreRef, Map<Integer, String>> coreFrequencyNames = new LinkedHashMap<>();

    public MnemosyneChannelSavedData() {
    }

    public static MnemosyneChannelSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public void registerCore(Level level, BlockPos pos) {
        if (registeredCores.add(new CoreRef(level.dimension(), pos.immutable()))) {
            setDirty();
        }
    }

    public void unregisterCore(Level level, BlockPos pos) {
        CoreRef ref = new CoreRef(level.dimension(), pos.immutable());
        boolean changed = registeredCores.remove(ref);
        if (coreFrequencyNames.remove(ref) != null) {
            changed = true;
        }
        if (changed) {
            setDirty();
        }
    }

    public void setFrequencyName(Level level, BlockPos corePos, int freqId, String name) {
        CoreRef ref = new CoreRef(level.dimension(), corePos.immutable());
        if (name == null || name.isBlank()) {
            Map<Integer, String> map = coreFrequencyNames.get(ref);
            if (map != null && map.remove(freqId) != null) {
                if (map.isEmpty()) {
                    coreFrequencyNames.remove(ref);
                }
                setDirty();
            }
        } else {
            String trimmed = name.trim();
            Map<Integer, String> map = coreFrequencyNames.computeIfAbsent(ref, k -> new LinkedHashMap<>());
            if (!trimmed.equals(map.put(freqId, trimmed))) {
                setDirty();
            }
        }
    }

    public String getFrequencyName(Level level, BlockPos corePos, int freqId) {
        Map<Integer, String> map = coreFrequencyNames.get(new CoreRef(level.dimension(), corePos.immutable()));
        return map != null ? map.getOrDefault(freqId, "") : "";
    }

    public Set<CoreRef> getRegisteredCores() {
        return Set.copyOf(registeredCores);
    }

    public static MnemosyneChannelSavedData load(CompoundTag root, HolderLookup.Provider registries) {
        MnemosyneChannelSavedData data = new MnemosyneChannelSavedData();
        ListTag cores = root.getList("Cores", Tag.TAG_COMPOUND);
        for (int i = 0; i < cores.size(); i++) {
            CompoundTag c = cores.getCompound(i);
            ResourceLocation dim = ResourceLocation.tryParse(c.getString("Dim"));
            if (dim == null) {
                continue;
            }
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, dim);
            BlockPos pos = new BlockPos(c.getInt("X"), c.getInt("Y"), c.getInt("Z"));
            data.registeredCores.add(new CoreRef(key, pos));
        }
        ListTag coreNames = root.getList("CoreFreqNames", Tag.TAG_COMPOUND);
        for (int i = 0; i < coreNames.size(); i++) {
            CompoundTag entry = coreNames.getCompound(i);
            ResourceLocation dim = ResourceLocation.tryParse(entry.getString("Dim"));
            if (dim == null) {
                continue;
            }
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, dim);
            BlockPos pos = new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"));
            CoreRef ref = new CoreRef(key, pos);
            ListTag names = entry.getList("Names", Tag.TAG_COMPOUND);
            Map<Integer, String> map = new LinkedHashMap<>();
            for (int j = 0; j < names.size(); j++) {
                CompoundTag n = names.getCompound(j);
                String val = n.getString("N");
                if (!val.isBlank()) {
                    map.put(n.getInt("F"), val);
                }
            }
            if (!map.isEmpty()) {
                data.coreFrequencyNames.put(ref, map);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag cores = new ListTag();
        for (CoreRef ref : registeredCores) {
            CompoundTag c = new CompoundTag();
            c.putString("Dim", ref.dimension().location().toString());
            c.putInt("X", ref.pos().getX());
            c.putInt("Y", ref.pos().getY());
            c.putInt("Z", ref.pos().getZ());
            cores.add(c);
        }
        root.put("Cores", cores);

        ListTag coreNames = new ListTag();
        for (Map.Entry<CoreRef, Map<Integer, String>> e : coreFrequencyNames.entrySet()) {
            if (e.getValue().isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            CoreRef ref = e.getKey();
            entry.putString("Dim", ref.dimension().location().toString());
            entry.putInt("X", ref.pos().getX());
            entry.putInt("Y", ref.pos().getY());
            entry.putInt("Z", ref.pos().getZ());
            ListTag names = new ListTag();
            for (Map.Entry<Integer, String> ne : e.getValue().entrySet()) {
                CompoundTag n = new CompoundTag();
                n.putInt("F", ne.getKey());
                n.putString("N", ne.getValue());
                names.add(n);
            }
            entry.put("Names", names);
            coreNames.add(entry);
        }
        root.put("CoreFreqNames", coreNames);
        return root;
    }
}
