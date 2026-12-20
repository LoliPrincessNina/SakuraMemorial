package com.loliprincessnina.sakuramemorial.compat.mekanism;

import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Safe bridge that guards all access to {@link PhasorChemicalCompat} behind ModList.get().isLoaded("mekanism"),
 * and guards chemical AE2 export behind ModList.get().isLoaded("appmek").
 */
public final class PhasorChemicalBridge {
    private static final String MEKANISM_MOD_ID = "mekanism";
    private static final String APPMEK_MOD_ID = "appmek";

    private PhasorChemicalBridge() {
    }

    public static boolean isMekanismLoaded() {
        return ModList.get().isLoaded(MEKANISM_MOD_ID);
    }

    public static boolean isAppMekLoaded() {
        return ModList.get().isLoaded(APPMEK_MOD_ID);
    }

    @Nullable
    public static IPhasorChemicalHandler create(Runnable onChanged) {
        if (!isMekanismLoaded()) {
            return null;
        }
        return new PhasorChemicalCompat(onChanged);
    }

    @Nullable
    public static IPhasorChemicalHandler createGeneratorChemicalHandler(Runnable onChanged) {
        if (!isMekanismLoaded()) {
            return null;
        }
        return new PhasorChemicalCompat(onChanged, true, true);
    }

    public static double getGeneratorChemicalBurnTicksPerMb(@Nullable IPhasorChemicalHandler handler, int tank) {
        if (handler == null || !isMekanismLoaded()) {
            return 0.0;
        }
        return PhasorChemicalCompat.getGeneratorChemicalBurnTicksPerMb(handler, tank);
    }

    public static long drainChemical(@Nullable IPhasorChemicalHandler handler, int tank, long maxDrain) {
        if (handler == null || maxDrain <= 0L || !isMekanismLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.drainChemical(handler, tank, maxDrain);
    }

    public static void registerCapabilities(
            RegisterCapabilitiesEvent event,
            BlockEntityType<SakuraMachineBlockEntity> phasorType
    ) {
        if (isMekanismLoaded()) {
            PhasorChemicalCompat.registerCapability(event, phasorType);
        }
    }

    /**
     * Exports chemical from the given Phasor tank into the ME network ONLY if both
     * Mekanism and Applied Mekanistics (appmek) are loaded. Otherwise safely skips.
     */
    public static boolean exportChemicalToAe(
            @Nullable IPhasorChemicalHandler handler,
            int tank,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (handler == null || !isMekanismLoaded() || !isAppMekLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.exportTankToAe(handler, tank, storage, actionSource);
    }

    public static boolean autoPullChemical(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            @Nullable IPhasorChemicalHandler handler
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.autoPullFromNeighbor(level, neighborPos, neighborSide, handler);
    }

    public static boolean autoPushChemical(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            @Nullable IPhasorChemicalHandler handler
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.autoPushToNeighbor(level, neighborPos, neighborSide, handler);
    }

    public static void dumpRadiation(
            @Nullable Level level,
            BlockPos pos,
            @Nullable IPhasorChemicalHandler handler
    ) {
        if (level == null || level.isClientSide || handler == null || !isMekanismLoaded()) {
            return;
        }
        handler.dumpRadiation(level, pos);
    }

    public static java.util.Optional<com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch> matchChemicalContainerBottling(
            net.neoforged.neoforge.items.ItemStackHandler inputItems,
            @Nullable IPhasorChemicalHandler handler,
            int maxParallel,
            com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch.OutputSink sink
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return java.util.Optional.empty();
        }
        return PhasorChemicalCompat.matchChemicalContainerBottling(inputItems, handler, maxParallel, sink);
    }

    public static java.util.Optional<com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch> matchChemicalContainerVacuum(
            net.neoforged.neoforge.items.ItemStackHandler inputItems,
            @Nullable IPhasorChemicalHandler handler,
            int maxParallel,
            com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch.OutputSink sink
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return java.util.Optional.empty();
        }
        return PhasorChemicalCompat.matchChemicalContainerVacuum(inputItems, handler, maxParallel, sink);
    }

    public static void interactChemicalTankWithCarriedItem(
            @Nullable IPhasorChemicalHandler handler,
            int tankIndex,
            boolean isOutputTank,
            boolean hasDualChemicalTanks,
            net.minecraft.server.level.ServerPlayer player,
            net.minecraft.world.inventory.AbstractContainerMenu menu,
            boolean isExtract,
            boolean isShift
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return;
        }
        PhasorChemicalCompat.interactChemicalTankWithCarriedItem(
                handler, tankIndex, isOutputTank, hasDualChemicalTanks, player, menu, isExtract, isShift);
    }

    @Nullable
    public static net.minecraft.resources.ResourceLocation getContainedChemicalId(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty() || !isMekanismLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.getContainedChemicalId(stack);
    }
}
