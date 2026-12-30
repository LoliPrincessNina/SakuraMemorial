package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.entity.AstralSpireUnitBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-tower auto-pull configuration for the Astral Convergence Spire <b>Download Unit</b>.
 * <ul>
 *   <li><b>Coolants</b>: per-tier enable toggle &amp; keep target (T1 Water, T2 Glacial Aether, T3 Stellar Permafrost)
 *       + shared speed (default <b>50 ticks</b>, <b>1,000 mB</b> per pull).</li>
 *   <li><b>Solid Fuel</b>: enable toggle, keep target per whitelisted item, speed (default <b>50 ticks</b>, <b>64 items</b>),
 *       and 6 whitelist filter slots (prevents accidental burning of rare materials).</li>
 *   <li><b>Fluid Fuel</b>: enable toggle, keep target per whitelisted fluid, speed (default <b>50 ticks</b>, <b>1,000 mB</b>),
 *       and 3 whitelist filter slots.</li>
 *   <li><b>Chemical Fuel</b>: enable toggle, keep target per whitelisted chemical, speed (default <b>50 ticks</b>, <b>1,000 mB</b>),
 *       and 3 whitelist filter slots (Mekanism + Applied Mekanistics).</li>
 * </ul>
 */
public final class AstralSpireDownloadConfig {

    public static final int DEFAULT_INTERVAL_TICKS = 50;
    public static final int DEFAULT_COOLANT_BATCH_MB = 1_000;
    public static final int DEFAULT_SOLID_BATCH_ITEMS = 64;
    public static final int DEFAULT_FLUID_BATCH_MB = 1_000;
    public static final int DEFAULT_CHEMICAL_BATCH_MB = 1_000;

    public static final int MIN_INTERVAL_TICKS = 1;
    public static final int MAX_INTERVAL_TICKS = 1_200;
    public static final int MAX_MB = AstralSpireUnitBlockEntity.TANK_CAPACITY_MB;
    public static final int MAX_SOLID_TARGET = 65_536;
    public static final int MAX_SOLID_BATCH = 4_096;

    public static final int SOLID_FILTER_SLOTS = 6;
    public static final int FLUID_FILTER_SLOTS = 3;
    public static final int CHEMICAL_FILTER_SLOTS = 3;

    // Coolant settings (index 0 = T1, 1 = T2, 2 = T3; selectedCoolant == null means auto-pick first available)
    private final boolean[] coolantEnabled = {false, false, false};
    private final int[] coolantTargetMb = {256_000, 256_000, 256_000};
    private final ResourceLocation[] selectedCoolant = {null, null, null};
    private int coolantIntervalTicks = DEFAULT_INTERVAL_TICKS;
    private int coolantBatchMb = DEFAULT_COOLANT_BATCH_MB;

    // Solid fuel settings
    private boolean solidFuelEnabled = false;
    private int solidFuelTargetCount = 64;
    private int solidFuelIntervalTicks = DEFAULT_INTERVAL_TICKS;
    private int solidFuelBatchCount = DEFAULT_SOLID_BATCH_ITEMS;
    private final ItemStack[] solidFilters = new ItemStack[SOLID_FILTER_SLOTS];

    // Fluid fuel settings
    private boolean fluidFuelEnabled = false;
    private int fluidFuelTargetMb = 16_000;
    private int fluidFuelIntervalTicks = DEFAULT_INTERVAL_TICKS;
    private int fluidFuelBatchMb = DEFAULT_FLUID_BATCH_MB;
    private final ResourceLocation[] fluidFilters = new ResourceLocation[FLUID_FILTER_SLOTS];

    // Chemical fuel settings
    private boolean chemicalFuelEnabled = false;
    private int chemicalFuelTargetMb = 16_000;
    private int chemicalFuelIntervalTicks = DEFAULT_INTERVAL_TICKS;
    private int chemicalFuelBatchMb = DEFAULT_CHEMICAL_BATCH_MB;
    private final ResourceLocation[] chemicalFilters = new ResourceLocation[CHEMICAL_FILTER_SLOTS];

    public AstralSpireDownloadConfig() {
        for (int i = 0; i < SOLID_FILTER_SLOTS; i++) {
            solidFilters[i] = ItemStack.EMPTY;
        }
    }

    public boolean isCoolantEnabled(int tierRank) {
        int idx = tierRank - 1;
        return idx >= 0 && idx < 3 && coolantEnabled[idx];
    }

    public void setCoolantEnabled(int tierRank, boolean enabled) {
        int idx = tierRank - 1;
        if (idx >= 0 && idx < 3) {
            coolantEnabled[idx] = enabled;
        }
    }

    public int getCoolantTargetMb(int tierRank) {
        int idx = tierRank - 1;
        return (idx >= 0 && idx < 3) ? coolantTargetMb[idx] : 0;
    }

    public void setCoolantTargetMb(int tierRank, int mb) {
        int idx = tierRank - 1;
        if (idx >= 0 && idx < 3) {
            coolantTargetMb[idx] = clamp(mb, 0, MAX_MB);
        }
    }

    @Nullable
    public ResourceLocation getSelectedCoolant(int tierRank) {
        int idx = tierRank - 1;
        return (idx >= 0 && idx < 3) ? selectedCoolant[idx] : null;
    }

    public void setSelectedCoolant(int tierRank, @Nullable ResourceLocation fluidId) {
        int idx = tierRank - 1;
        if (idx >= 0 && idx < 3) {
            selectedCoolant[idx] = fluidId;
        }
    }

    public int getCoolantIntervalTicks() { return coolantIntervalTicks; }
    public void setCoolantIntervalTicks(int v) { coolantIntervalTicks = clamp(v, MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS); }

    public int getCoolantBatchMb() { return coolantBatchMb; }
    public void setCoolantBatchMb(int v) { coolantBatchMb = clamp(v, 1, MAX_MB); }

    public boolean isSolidFuelEnabled() { return solidFuelEnabled; }
    public void setSolidFuelEnabled(boolean v) { solidFuelEnabled = v; }

    public int getSolidFuelTargetCount() { return solidFuelTargetCount; }
    public void setSolidFuelTargetCount(int v) { solidFuelTargetCount = clamp(v, 0, MAX_SOLID_TARGET); }

    public int getSolidFuelIntervalTicks() { return solidFuelIntervalTicks; }
    public void setSolidFuelIntervalTicks(int v) { solidFuelIntervalTicks = clamp(v, MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS); }

    public int getSolidFuelBatchCount() { return solidFuelBatchCount; }
    public void setSolidFuelBatchCount(int v) { solidFuelBatchCount = clamp(v, 1, MAX_SOLID_BATCH); }

    public ItemStack getSolidFilter(int idx) {
        return (idx >= 0 && idx < SOLID_FILTER_SLOTS) ? solidFilters[idx] : ItemStack.EMPTY;
    }

    public void setSolidFilter(int idx, ItemStack stack) {
        if (idx >= 0 && idx < SOLID_FILTER_SLOTS) {
            solidFilters[idx] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        }
    }

    public boolean isFluidFuelEnabled() { return fluidFuelEnabled; }
    public void setFluidFuelEnabled(boolean v) { fluidFuelEnabled = v; }

    public int getFluidFuelTargetMb() { return fluidFuelTargetMb; }
    public void setFluidFuelTargetMb(int v) { fluidFuelTargetMb = clamp(v, 0, MAX_MB); }

    public int getFluidFuelIntervalTicks() { return fluidFuelIntervalTicks; }
    public void setFluidFuelIntervalTicks(int v) { fluidFuelIntervalTicks = clamp(v, MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS); }

    public int getFluidFuelBatchMb() { return fluidFuelBatchMb; }
    public void setFluidFuelBatchMb(int v) { fluidFuelBatchMb = clamp(v, 1, MAX_MB); }

    @Nullable
    public ResourceLocation getFluidFilter(int idx) {
        return (idx >= 0 && idx < FLUID_FILTER_SLOTS) ? fluidFilters[idx] : null;
    }

    public void setFluidFilter(int idx, @Nullable ResourceLocation id) {
        if (idx >= 0 && idx < FLUID_FILTER_SLOTS) {
            fluidFilters[idx] = id;
        }
    }

    public boolean isChemicalFuelEnabled() { return chemicalFuelEnabled; }
    public void setChemicalFuelEnabled(boolean v) { chemicalFuelEnabled = v; }

    public int getChemicalFuelTargetMb() { return chemicalFuelTargetMb; }
    public void setChemicalFuelTargetMb(int v) { chemicalFuelTargetMb = clamp(v, 0, MAX_MB); }

    public int getChemicalFuelIntervalTicks() { return chemicalFuelIntervalTicks; }
    public void setChemicalFuelIntervalTicks(int v) { chemicalFuelIntervalTicks = clamp(v, MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS); }

    public int getChemicalFuelBatchMb() { return chemicalFuelBatchMb; }
    public void setChemicalFuelBatchMb(int v) { chemicalFuelBatchMb = clamp(v, 1, MAX_MB); }

    @Nullable
    public ResourceLocation getChemicalFilter(int idx) {
        return (idx >= 0 && idx < CHEMICAL_FILTER_SLOTS) ? chemicalFilters[idx] : null;
    }

    public void setChemicalFilter(int idx, @Nullable ResourceLocation id) {
        if (idx >= 0 && idx < CHEMICAL_FILTER_SLOTS) {
            chemicalFilters[idx] = id;
        }
    }

    public List<ItemStack> getActiveSolidFilters() {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : solidFilters) {
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    public List<ResourceLocation> getActiveFluidFilters() {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation rl : fluidFilters) {
            if (rl != null) {
                out.add(rl);
            }
        }
        return out;
    }

    public List<ResourceLocation> getActiveChemicalFilters() {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation rl : chemicalFilters) {
            if (rl != null) {
                out.add(rl);
            }
        }
        return out;
    }

    public void copyFrom(AstralSpireDownloadConfig other) {
        for (int i = 0; i < 3; i++) {
            this.coolantEnabled[i] = other.coolantEnabled[i];
            this.coolantTargetMb[i] = other.coolantTargetMb[i];
            this.selectedCoolant[i] = other.selectedCoolant[i];
        }
        this.coolantIntervalTicks = other.coolantIntervalTicks;
        this.coolantBatchMb = other.coolantBatchMb;

        this.solidFuelEnabled = other.solidFuelEnabled;
        this.solidFuelTargetCount = other.solidFuelTargetCount;
        this.solidFuelIntervalTicks = other.solidFuelIntervalTicks;
        this.solidFuelBatchCount = other.solidFuelBatchCount;
        for (int i = 0; i < SOLID_FILTER_SLOTS; i++) {
            this.solidFilters[i] = other.solidFilters[i].copy();
        }

        this.fluidFuelEnabled = other.fluidFuelEnabled;
        this.fluidFuelTargetMb = other.fluidFuelTargetMb;
        this.fluidFuelIntervalTicks = other.fluidFuelIntervalTicks;
        this.fluidFuelBatchMb = other.fluidFuelBatchMb;
        System.arraycopy(other.fluidFilters, 0, this.fluidFilters, 0, FLUID_FILTER_SLOTS);

        this.chemicalFuelEnabled = other.chemicalFuelEnabled;
        this.chemicalFuelTargetMb = other.chemicalFuelTargetMb;
        this.chemicalFuelIntervalTicks = other.chemicalFuelIntervalTicks;
        this.chemicalFuelBatchMb = other.chemicalFuelBatchMb;
        System.arraycopy(other.chemicalFilters, 0, this.chemicalFilters, 0, CHEMICAL_FILTER_SLOTS);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < 3; i++) {
            tag.putBoolean("CoolEn" + i, coolantEnabled[i]);
            tag.putInt("CoolTarget" + i, coolantTargetMb[i]);
            if (selectedCoolant[i] != null) {
                tag.putString("CoolFluid" + i, selectedCoolant[i].toString());
            }
        }
        tag.putInt("CoolInt", coolantIntervalTicks);
        tag.putInt("CoolBatch", coolantBatchMb);

        tag.putBoolean("SolidEn", solidFuelEnabled);
        tag.putInt("SolidTarget", solidFuelTargetCount);
        tag.putInt("SolidInt", solidFuelIntervalTicks);
        tag.putInt("SolidBatch", solidFuelBatchCount);
        ListTag solidList = new ListTag();
        for (int i = 0; i < SOLID_FILTER_SLOTS; i++) {
            if (!solidFilters[i].isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("Slot", i);
                entry.put("Item", solidFilters[i].save(registries));
                solidList.add(entry);
            }
        }
        tag.put("SolidFilters", solidList);

        tag.putBoolean("FluidEn", fluidFuelEnabled);
        tag.putInt("FluidTarget", fluidFuelTargetMb);
        tag.putInt("FluidInt", fluidFuelIntervalTicks);
        tag.putInt("FluidBatch", fluidFuelBatchMb);
        ListTag fluidList = new ListTag();
        for (int i = 0; i < FLUID_FILTER_SLOTS; i++) {
            if (fluidFilters[i] != null) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("Slot", i);
                entry.putString("Id", fluidFilters[i].toString());
                fluidList.add(entry);
            }
        }
        tag.put("FluidFilters", fluidList);

        tag.putBoolean("ChemEn", chemicalFuelEnabled);
        tag.putInt("ChemTarget", chemicalFuelTargetMb);
        tag.putInt("ChemInt", chemicalFuelIntervalTicks);
        tag.putInt("ChemBatch", chemicalFuelBatchMb);
        ListTag chemList = new ListTag();
        for (int i = 0; i < CHEMICAL_FILTER_SLOTS; i++) {
            if (chemicalFilters[i] != null) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("Slot", i);
                entry.putString("Id", chemicalFilters[i].toString());
                chemList.add(entry);
            }
        }
        tag.put("ChemFilters", chemList);
        return tag;
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < 3; i++) {
            coolantEnabled[i] = tag.getBoolean("CoolEn" + i);
            coolantTargetMb[i] = tag.contains("CoolTarget" + i) ? clamp(tag.getInt("CoolTarget" + i), 0, MAX_MB) : 256_000;
            String cf = tag.getString("CoolFluid" + i);
            selectedCoolant[i] = cf.isEmpty() ? null : ResourceLocation.tryParse(cf);
        }
        coolantIntervalTicks = tag.contains("CoolInt") ? clamp(tag.getInt("CoolInt"), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS) : DEFAULT_INTERVAL_TICKS;
        coolantBatchMb = tag.contains("CoolBatch") ? clamp(tag.getInt("CoolBatch"), 1, MAX_MB) : DEFAULT_COOLANT_BATCH_MB;

        solidFuelEnabled = tag.getBoolean("SolidEn");
        solidFuelTargetCount = tag.contains("SolidTarget") ? clamp(tag.getInt("SolidTarget"), 0, MAX_SOLID_TARGET) : 64;
        solidFuelIntervalTicks = tag.contains("SolidInt") ? clamp(tag.getInt("SolidInt"), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS) : DEFAULT_INTERVAL_TICKS;
        solidFuelBatchCount = tag.contains("SolidBatch") ? clamp(tag.getInt("SolidBatch"), 1, MAX_SOLID_BATCH) : DEFAULT_SOLID_BATCH_ITEMS;
        for (int i = 0; i < SOLID_FILTER_SLOTS; i++) {
            solidFilters[i] = ItemStack.EMPTY;
        }
        ListTag solidList = tag.getList("SolidFilters", Tag.TAG_COMPOUND);
        for (int i = 0; i < solidList.size(); i++) {
            CompoundTag entry = solidList.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < SOLID_FILTER_SLOTS && entry.contains("Item")) {
                solidFilters[slot] = ItemStack.parseOptional(registries, entry.getCompound("Item"));
                if (!solidFilters[slot].isEmpty()) {
                    solidFilters[slot] = solidFilters[slot].copyWithCount(1);
                }
            }
        }

        fluidFuelEnabled = tag.getBoolean("FluidEn");
        fluidFuelTargetMb = tag.contains("FluidTarget") ? clamp(tag.getInt("FluidTarget"), 0, MAX_MB) : 16_000;
        fluidFuelIntervalTicks = tag.contains("FluidInt") ? clamp(tag.getInt("FluidInt"), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS) : DEFAULT_INTERVAL_TICKS;
        fluidFuelBatchMb = tag.contains("FluidBatch") ? clamp(tag.getInt("FluidBatch"), 1, MAX_MB) : DEFAULT_FLUID_BATCH_MB;
        for (int i = 0; i < FLUID_FILTER_SLOTS; i++) {
            fluidFilters[i] = null;
        }
        ListTag fluidList = tag.getList("FluidFilters", Tag.TAG_COMPOUND);
        for (int i = 0; i < fluidList.size(); i++) {
            CompoundTag entry = fluidList.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < FLUID_FILTER_SLOTS) {
                ResourceLocation rl = ResourceLocation.tryParse(entry.getString("Id"));
                fluidFilters[slot] = rl;
            }
        }

        chemicalFuelEnabled = tag.getBoolean("ChemEn");
        chemicalFuelTargetMb = tag.contains("ChemTarget") ? clamp(tag.getInt("ChemTarget"), 0, MAX_MB) : 16_000;
        chemicalFuelIntervalTicks = tag.contains("ChemInt") ? clamp(tag.getInt("ChemInt"), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS) : DEFAULT_INTERVAL_TICKS;
        chemicalFuelBatchMb = tag.contains("ChemBatch") ? clamp(tag.getInt("ChemBatch"), 1, MAX_MB) : DEFAULT_CHEMICAL_BATCH_MB;
        for (int i = 0; i < CHEMICAL_FILTER_SLOTS; i++) {
            chemicalFilters[i] = null;
        }
        ListTag chemList = tag.getList("ChemFilters", Tag.TAG_COMPOUND);
        for (int i = 0; i < chemList.size(); i++) {
            CompoundTag entry = chemList.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < CHEMICAL_FILTER_SLOTS) {
                ResourceLocation rl = ResourceLocation.tryParse(entry.getString("Id"));
                chemicalFilters[slot] = rl;
            }
        }
    }

    public void encodeScalars(FriendlyByteBuf buf) {
        for (int i = 0; i < 3; i++) {
            buf.writeBoolean(coolantEnabled[i]);
            buf.writeVarInt(coolantTargetMb[i]);
            buf.writeUtf(selectedCoolant[i] != null ? selectedCoolant[i].toString() : "", 128);
        }
        buf.writeVarInt(coolantIntervalTicks);
        buf.writeVarInt(coolantBatchMb);

        buf.writeBoolean(solidFuelEnabled);
        buf.writeVarInt(solidFuelTargetCount);
        buf.writeVarInt(solidFuelIntervalTicks);
        buf.writeVarInt(solidFuelBatchCount);

        buf.writeBoolean(fluidFuelEnabled);
        buf.writeVarInt(fluidFuelTargetMb);
        buf.writeVarInt(fluidFuelIntervalTicks);
        buf.writeVarInt(fluidFuelBatchMb);
        for (int i = 0; i < FLUID_FILTER_SLOTS; i++) {
            buf.writeUtf(fluidFilters[i] != null ? fluidFilters[i].toString() : "", 128);
        }

        buf.writeBoolean(chemicalFuelEnabled);
        buf.writeVarInt(chemicalFuelTargetMb);
        buf.writeVarInt(chemicalFuelIntervalTicks);
        buf.writeVarInt(chemicalFuelBatchMb);
        for (int i = 0; i < CHEMICAL_FILTER_SLOTS; i++) {
            buf.writeUtf(chemicalFilters[i] != null ? chemicalFilters[i].toString() : "", 128);
        }
    }

    public void decodeScalars(FriendlyByteBuf buf) {
        for (int i = 0; i < 3; i++) {
            coolantEnabled[i] = buf.readBoolean();
            coolantTargetMb[i] = clamp(buf.readVarInt(), 0, MAX_MB);
            String cf = buf.readUtf(128);
            selectedCoolant[i] = cf.isEmpty() ? null : ResourceLocation.tryParse(cf);
        }
        coolantIntervalTicks = clamp(buf.readVarInt(), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS);
        coolantBatchMb = clamp(buf.readVarInt(), 1, MAX_MB);

        solidFuelEnabled = buf.readBoolean();
        solidFuelTargetCount = clamp(buf.readVarInt(), 0, MAX_SOLID_TARGET);
        solidFuelIntervalTicks = clamp(buf.readVarInt(), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS);
        solidFuelBatchCount = clamp(buf.readVarInt(), 1, MAX_SOLID_BATCH);

        fluidFuelEnabled = buf.readBoolean();
        fluidFuelTargetMb = clamp(buf.readVarInt(), 0, MAX_MB);
        fluidFuelIntervalTicks = clamp(buf.readVarInt(), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS);
        fluidFuelBatchMb = clamp(buf.readVarInt(), 1, MAX_MB);
        for (int i = 0; i < FLUID_FILTER_SLOTS; i++) {
            String s = buf.readUtf(128);
            fluidFilters[i] = s.isEmpty() ? null : ResourceLocation.tryParse(s);
        }

        chemicalFuelEnabled = buf.readBoolean();
        chemicalFuelTargetMb = clamp(buf.readVarInt(), 0, MAX_MB);
        chemicalFuelIntervalTicks = clamp(buf.readVarInt(), MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS);
        chemicalFuelBatchMb = clamp(buf.readVarInt(), 1, MAX_MB);
        for (int i = 0; i < CHEMICAL_FILTER_SLOTS; i++) {
            String s = buf.readUtf(128);
            chemicalFilters[i] = s.isEmpty() ? null : ResourceLocation.tryParse(s);
        }
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
