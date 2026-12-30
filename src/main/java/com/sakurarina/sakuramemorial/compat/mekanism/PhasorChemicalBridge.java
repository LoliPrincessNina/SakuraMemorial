package com.sakurarina.sakuramemorial.compat.mekanism;

import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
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

    public static boolean isRegisteredChemical(@Nullable net.minecraft.resources.ResourceLocation id) {
        return id != null && isMekanismLoaded() && PhasorChemicalCompat.isRegisteredChemical(id);
    }

    @Nullable
    public static Object createChemicalStackById(@Nullable net.minecraft.resources.ResourceLocation id, long amount) {
        if (id == null || amount <= 0L || !isMekanismLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.createChemicalStackById(id, amount);
    }

    @Nullable
    public static appeng.api.stacks.AEKey createAeKeyById(@Nullable net.minecraft.resources.ResourceLocation id) {
        if (id == null || !isMekanismLoaded() || !isAppMekLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.createAeKeyById(id);
    }

    @Nullable
    public static com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec extractChemicalSpec(@Nullable Object maybeStack) {
        if (maybeStack == null || !isMekanismLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.extractChemicalSpec(maybeStack);
    }

    public static long getInputChemicalAmountById(
            @Nullable IPhasorChemicalHandler handler,
            @Nullable net.minecraft.resources.ResourceLocation id,
            boolean dualTanks
    ) {
        if (handler == null || id == null || !isMekanismLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.getInputChemicalAmountById(handler, id, dualTanks);
    }

    public static long drainInputChemicalById(
            @Nullable IPhasorChemicalHandler handler,
            @Nullable net.minecraft.resources.ResourceLocation id,
            long amount,
            boolean dualTanks
    ) {
        if (handler == null || id == null || amount <= 0L || !isMekanismLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.drainInputChemicalById(handler, id, amount, dualTanks);
    }

    public static boolean canFitOutputChemicalById(
            @Nullable IPhasorChemicalHandler handler,
            @Nullable net.minecraft.resources.ResourceLocation id,
            long amount,
            boolean dualTanks
    ) {
        if (handler == null || id == null || amount <= 0L || !isMekanismLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.canFitOutputChemicalById(handler, id, amount, dualTanks);
    }

    public static long fillOutputChemicalById(
            @Nullable IPhasorChemicalHandler handler,
            @Nullable net.minecraft.resources.ResourceLocation id,
            long amount,
            boolean dualTanks
    ) {
        if (handler == null || id == null || amount <= 0L || !isMekanismLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.fillOutputChemicalById(handler, id, amount, dualTanks);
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

    @Nullable
    public static IPhasorChemicalHandler createSpireChemicalFuelHandler(Runnable onChanged) {
        if (!isMekanismLoaded()) {
            return null;
        }
        PhasorChemicalCompat handler = new PhasorChemicalCompat(onChanged, true, true, true);
        handler.setTankCapacity(256_000L);
        return handler;
    }

    @Nullable
    public static IPhasorChemicalHandler createSpireChemicalCoolantHandler(
            Runnable onChanged,
            java.util.function.Predicate<net.minecraft.resources.ResourceLocation> inputValidator
    ) {
        if (!isMekanismLoaded()) {
            return null;
        }
        PhasorChemicalCompat handler = new PhasorChemicalCompat(onChanged, true, false, false, inputValidator, true);
        handler.setTankCapacity(256_000L);
        return handler;
    }

    @Nullable
    public static IPhasorChemicalHandler createPantheonChemicalHandler(Runnable onChanged) {
        if (!isMekanismLoaded()) {
            return null;
        }
        PhasorChemicalCompat handler = new PhasorChemicalCompat(onChanged, true, false);
        handler.setTankCapacity(256_000L);
        return handler;
    }

    public static <T extends net.minecraft.world.level.block.entity.BlockEntity> void registerUnitCapability(
            RegisterCapabilitiesEvent event,
            BlockEntityType<T> unitType,
            java.util.function.Function<T, @Nullable IPhasorChemicalHandler> getter
    ) {
        if (isMekanismLoaded()) {
            PhasorChemicalCompat.registerGenericUnitCapability(event, unitType, getter);
        }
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
            @Nullable appeng.api.networking.IGrid grid,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (handler == null || !isMekanismLoaded() || !isAppMekLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.exportTankToAe(handler, tank, grid, storage, actionSource);
    }

    public static boolean exportChemicalToAe(
            @Nullable IPhasorChemicalHandler handler,
            int tank,
            MEStorage storage,
            IActionSource actionSource
    ) {
        return exportChemicalToAe(handler, tank, null, storage, actionSource);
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

    public static java.util.Optional<com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch> matchChemicalContainerBottling(
            net.neoforged.neoforge.items.ItemStackHandler inputItems,
            @Nullable IPhasorChemicalHandler handler,
            int maxParallel,
            com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch.OutputSink sink
    ) {
        if (handler == null || !isMekanismLoaded()) {
            return java.util.Optional.empty();
        }
        return PhasorChemicalCompat.matchChemicalContainerBottling(inputItems, handler, maxParallel, sink);
    }

    public static java.util.Optional<com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch> matchChemicalContainerVacuum(
            net.neoforged.neoforge.items.ItemStackHandler inputItems,
            @Nullable IPhasorChemicalHandler handler,
            int maxParallel,
            com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch.OutputSink sink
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

    public static long getContainedChemicalAmount(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty() || !isMekanismLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.getContainedChemicalAmount(stack);
    }

    /**
     * Drains up to {@code amount} mB from a Mekanism chemical container item (mutating the given single-item copy).
     * Returns {@code [drainedAmount, remainingAmount]}.
     */
    public static long[] drainFromChemicalContainerItem(net.minecraft.world.item.ItemStack singleCopy, long amount, boolean execute) {
        if (singleCopy.isEmpty() || amount <= 0L || !isMekanismLoaded()) {
            return new long[]{0L, 0L};
        }
        return PhasorChemicalCompat.drainFromChemicalContainerItem(singleCopy, amount, execute);
    }

    /**
     * Pulls up to {@code maxAmount} mB of the specified Mekanism chemical fuel from AE2 ME Storage
     * (via Applied Mekanistics) into the given handler tank. Returns exact mB transferred.
     */
    public static long pullChemicalFuelFromAe(
            @Nullable IPhasorChemicalHandler handler,
            int tank,
            net.minecraft.resources.ResourceLocation chemicalId,
            long maxAmount,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (handler == null || chemicalId == null || maxAmount <= 0L
                || !isMekanismLoaded() || !isAppMekLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.pullChemicalFuelFromAe(handler, tank, chemicalId, maxAmount, storage, actionSource);
    }

    /**
     * Pulls up to {@code maxAmount} mB of any accepted Mekanism chemical (validated by the target handler's
     * {@code isValid} rule, e.g. Spire chemical coolants) from AE2 ME Storage via Applied Mekanistics.
     */
    public static long pullChemicalFromAe(
            @Nullable IPhasorChemicalHandler handler,
            int tank,
            net.minecraft.resources.ResourceLocation chemicalId,
            long maxAmount,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (handler == null || chemicalId == null || maxAmount <= 0L
                || !isMekanismLoaded() || !isAppMekLoaded()) {
            return 0L;
        }
        return PhasorChemicalCompat.pullChemicalFromAe(handler, tank, chemicalId, maxAmount, storage, actionSource);
    }

    public static int getChemicalTintById(@Nullable net.minecraft.resources.ResourceLocation chemicalId) {
        if (chemicalId == null || !isMekanismLoaded()) {
            return 0xFFB86CFF;
        }
        return PhasorChemicalCompat.getChemicalTintById(chemicalId);
    }

    @Nullable
    public static net.minecraft.resources.ResourceLocation getChemicalId(@Nullable IPhasorChemicalHandler handler, int tank) {
        if (handler == null || !isMekanismLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.getChemicalId(handler, tank);
    }

    public static boolean isAllowedChemicalFuel(net.minecraft.resources.ResourceLocation chemicalId) {
        if (chemicalId == null || !isMekanismLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.isAllowedChemicalFuelId(chemicalId);
    }

    public static boolean isAllowedSpireChemicalFuel(net.minecraft.resources.ResourceLocation chemicalId) {
        if (chemicalId == null || !isMekanismLoaded()) {
            return false;
        }
        return PhasorChemicalCompat.isAllowedSpireChemicalFuelId(chemicalId);
    }

    @Nullable
    public static net.minecraft.network.chat.Component getChemicalDisplayNameById(net.minecraft.resources.ResourceLocation chemicalId) {
        if (chemicalId == null || !isMekanismLoaded()) {
            return null;
        }
        return PhasorChemicalCompat.getChemicalDisplayNameById(chemicalId);
    }
}
