package com.sakurarina.sakuramemorial.worldgen;

import appeng.api.config.Actionable;
import com.sakurarina.sakuramemorial.item.MemorialStaffItem;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Shared deterministic NBT &amp; chest-slot builders for Sakura Memorial worldgen processors.
 */
public final class StructureLootUtil {

    public static final int CHEST_SIZE = 27;

    private StructureLootUtil() {
    }

    /**
     * Builds a deterministic {@link RandomSource} seeded by world seed, piece origin, and a unique salt.
     * Guarantees identical rolls across every chunk pass of {@code StructureTemplate#placeInWorld}.
     */
    public static RandomSource deterministicRandom(ServerLevelAccessor level, BlockPos origin, long salt) {
        long seed = level.getLevel().getSeed()
                ^ (origin.asLong() * 0x9E3779B97F4A7C15L)
                ^ (salt * 0xBF58476D1CE4E5B9L);
        return RandomSource.create(seed);
    }

    public static int nextIntInclusive(RandomSource rand, int min, int max) {
        if (max <= min) {
            return min;
        }
        return min + rand.nextInt(max - min + 1);
    }

    public static ItemStack resolveStack(String itemId, int count) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
        if (item == Items.AIR || count <= 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, count);
    }

    /**
     * Attaches a standard vanilla {@code LootTable} (and optional {@code LootTableSeed}) to a chest
     * BlockEntity NBT tag while leaving {@code Items} completely absent for lazy generation on first open.
     * Ensures full native compatibility with Jade ("Loot has not been generated yet"), Lootr, and Luck.
     */
    public static CompoundTag createLootTableChestNbt(
            CompoundTag existingNbt,
            ResourceKey<LootTable> lootTable,
            long lootTableSeed
    ) {
        CompoundTag tag = existingNbt != null ? existingNbt.copy() : new CompoundTag();
        tag.putString("id", "minecraft:chest");
        tag.remove("Items");
        tag.putString("LootTable", lootTable.location().toString());
        if (lootTableSeed != 0L) {
            tag.putLong("LootTableSeed", lootTableSeed);
        } else {
            tag.remove("LootTableSeed");
        }
        return tag;
    }

    /**
     * Builds BlockEntity NBT for an {@code AstralPedestalBlockEntity} displaying {@code item}.
     */
    public static CompoundTag createAstralPedestalNbt(
            ItemStack item,
            boolean rotating,
            HolderLookup.Provider registries
    ) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "sakuramemorial:astral_pedestal");
        tag.putBoolean("Rotating", rotating);
        if (item != null && !item.isEmpty()) {
            tag.put("Item", item.copyWithCount(1).save(registries));
        }
        return tag;
    }

    /**
     * Creates a Memorial Staff charged with exactly 1 single-use AE cost ({@link MemorialStaffItem#USE_COST}).
     */
    public static ItemStack createSingleUseMemorialStaff() {
        ItemStack staff = new ItemStack(ModItems.MEMORIAL_STAFF.get(), 1);
        ModItems.MEMORIAL_STAFF.get().injectAEPower(staff, MemorialStaffItem.USE_COST, Actionable.MODULATE);
        return staff;
    }

    /**
     * Builds BlockEntity NBT for an AE2 {@code SkyStoneTankBlockEntity} holding {@code amountMb} of {@code fluid}.
     */
    public static CompoundTag createSkyStoneTankNbt(
            Fluid fluid,
            int amountMb,
            HolderLookup.Provider registries
    ) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "ae2:sky_stone_tank");
        if (amountMb > 0 && fluid != null) {
            FluidTank tank = new FluidTank(16 * 1000);
            tank.setFluid(new FluidStack(fluid, amountMb));
            CompoundTag tankNbt = new CompoundTag();
            tank.writeToNBT(registries, tankNbt);
            tag.put("tank", tankNbt);
        }
        return tag;
    }

    /**
     * Builds BlockEntity NBT for an AE2 {@code CableBusBlockEntity} containing a Pink ME Smart Cable center part.
     */
    public static CompoundTag createPinkSmartCableNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "ae2:cable_bus");
        CompoundTag cablePart = new CompoundTag();
        cablePart.putString("id", "ae2:pink_smart_cable");
        tag.put("cable", cablePart);
        return tag;
    }
}
