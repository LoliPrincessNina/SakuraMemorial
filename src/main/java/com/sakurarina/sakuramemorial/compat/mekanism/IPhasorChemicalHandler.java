package com.sakurarina.sakuramemorial.compat.mekanism;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Mekanism-free interface for the quad chemical tanks (2 inputs + 2 outputs)
 * on the Sakura Phasor. Only instantiated when Mekanism is loaded.
 */
public interface IPhasorChemicalHandler {

    int INPUT_TANK = 0;
    int INPUT_TANK_2 = 1;
    int OUTPUT_TANK = 2;
    int OUTPUT_TANK_2 = 3;
    int TANK_COUNT = 4;

    void setTankCapacity(long capacity);

    long getTankCapacity(int tank);

    long getChemicalAmount(int tank);

    boolean isTankEmpty(int tank);

    int getChemicalTint(int tank);

    @Nullable
    Component getChemicalDisplayName(int tank);

    @Nullable
    default net.minecraft.resources.ResourceLocation getChemicalId(int tank) {
        return null;
    }

    void clearTank(int tank);

    void dumpRadiation(Level level, BlockPos pos);

    void saveToNbt(CompoundTag tag, HolderLookup.Provider registries);

    void loadFromNbt(CompoundTag tag, HolderLookup.Provider registries);
}
