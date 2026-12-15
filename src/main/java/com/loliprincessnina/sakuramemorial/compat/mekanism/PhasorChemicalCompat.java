package com.loliprincessnina.sakuramemorial.compat.mekanism;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.machine.SideIoMode;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.radiation.IRadiationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Isolated Mekanism compatibility class for Sakura Phasor's quad chemical tanks
 * (2 input tanks with mutual-exclusion anti-duplicate input + 2 output tanks).
 * Supports radioactive chemicals and triggers native Mekanism radiation dumping on block removal.
 * MUST ONLY be referenced when ModList.get().isLoaded("mekanism") is true.
 */
public final class PhasorChemicalCompat implements IPhasorChemicalHandler, IChemicalHandler {

    private static final BlockCapability<IChemicalHandler, @Nullable Direction> CHEMICAL_CAPABILITY =
            BlockCapability.createSided(
                    ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"),
                    IChemicalHandler.class
            );

    private static volatile boolean appMekLookupAttempted = false;
    @Nullable
    private static volatile Method appMekKeyOfMethod = null;

    private final Runnable onChanged;
    private final ChemicalStack[] tanks = new ChemicalStack[]{
            ChemicalStack.EMPTY, ChemicalStack.EMPTY, ChemicalStack.EMPTY, ChemicalStack.EMPTY
    };
    private long capacity = 64_000L;

    public PhasorChemicalCompat(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public static void registerCapability(
            RegisterCapabilitiesEvent event,
            BlockEntityType<SakuraMachineBlockEntity> phasorType
    ) {
        event.registerBlockEntity(CHEMICAL_CAPABILITY, phasorType, (be, side) -> {
            IPhasorChemicalHandler handler = be.getChemicalHandler();
            if (!(handler instanceof PhasorChemicalCompat chemHandler)) {
                return null;
            }
            if (side == null) {
                return chemHandler;
            }
            SideIoMode mode = be.getSideMode(side);
            if (mode == SideIoMode.NONE) {
                return null;
            }
            return new SidedChemicalView(chemHandler, mode.canInput(), mode.canOutput());
        });
    }

    public static boolean exportTankToAe(
            IPhasorChemicalHandler handler,
            int tank,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (!(handler instanceof PhasorChemicalCompat compat) || !isValidIndex(tank)) {
            return false;
        }
        ChemicalStack stack = compat.tanks[tank];
        if (stack.isEmpty() || stack.getAmount() <= 0L) {
            return false;
        }
        AEKey key = createAppMekKey(stack);
        if (key == null) {
            return false;
        }
        long sim = storage.insert(key, stack.getAmount(), Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return false;
        }
        long inserted = storage.insert(key, sim, Actionable.MODULATE, actionSource);
        if (inserted <= 0L) {
            return false;
        }
        long remain = stack.getAmount() - inserted;
        compat.tanks[tank] = remain <= 0L ? ChemicalStack.EMPTY : stack.copyWithAmount(remain);
        compat.onChanged.run();
        return true;
    }

    @Nullable
    private static AEKey createAppMekKey(ChemicalStack stack) {
        if (!appMekLookupAttempted) {
            appMekLookupAttempted = true;
            try {
                Class<?> keyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
                appMekKeyOfMethod = keyClass.getMethod("of", ChemicalStack.class);
            } catch (Throwable ignored) {
                appMekKeyOfMethod = null;
            }
        }
        Method method = appMekKeyOfMethod;
        if (method == null) {
            return null;
        }
        try {
            Object keyObj = method.invoke(null, stack);
            return keyObj instanceof AEKey aeKey ? aeKey : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean autoPullFromNeighbor(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            IPhasorChemicalHandler handler
    ) {
        if (!(handler instanceof PhasorChemicalCompat compat)) {
            return false;
        }
        IChemicalHandler neighbor = level.getCapability(CHEMICAL_CAPABILITY, neighborPos, neighborSide);
        if (neighbor == null) {
            return false;
        }
        boolean movedAny = false;
        int[] inputIndices = {INPUT_TANK, INPUT_TANK_2};
        for (int idx : inputIndices) {
            long space = compat.capacity - compat.tanks[idx].getAmount();
            if (space <= 0L) {
                continue;
            }
            long maxMove = Math.min(space, 16_000L);
            ChemicalStack existing = compat.tanks[idx];
            ChemicalStack simExtracted = existing.isEmpty()
                    ? neighbor.extractChemical(maxMove, Action.SIMULATE)
                    : neighbor.extractChemical(existing.copyWithAmount(maxMove), Action.SIMULATE);
            if (simExtracted.isEmpty()) {
                continue;
            }
            ChemicalStack remainderSim = compat.insertChemical(idx, simExtracted, Action.SIMULATE);
            long accepted = simExtracted.getAmount() - remainderSim.getAmount();
            if (accepted <= 0L) {
                continue;
            }
            ChemicalStack actualExtracted = neighbor.extractChemical(simExtracted.copyWithAmount(accepted), Action.EXECUTE);
            if (actualExtracted.isEmpty()) {
                continue;
            }
            compat.insertChemical(idx, actualExtracted, Action.EXECUTE);
            movedAny = true;
        }
        return movedAny;
    }

    public static boolean autoPushToNeighbor(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            IPhasorChemicalHandler handler
    ) {
        if (!(handler instanceof PhasorChemicalCompat compat)) {
            return false;
        }
        IChemicalHandler neighbor = level.getCapability(CHEMICAL_CAPABILITY, neighborPos, neighborSide);
        if (neighbor == null) {
            return false;
        }
        boolean movedAny = false;
        int[] outputIndices = {OUTPUT_TANK, OUTPUT_TANK_2};
        for (int idx : outputIndices) {
            ChemicalStack output = compat.tanks[idx];
            if (output.isEmpty()) {
                continue;
            }
            long maxMove = Math.min(output.getAmount(), 16_000L);
            ChemicalStack toPush = output.copyWithAmount(maxMove);
            ChemicalStack remainderSim = neighbor.insertChemical(toPush, Action.SIMULATE);
            long accepted = toPush.getAmount() - remainderSim.getAmount();
            if (accepted <= 0L) {
                continue;
            }
            ChemicalStack actualRem = neighbor.insertChemical(output.copyWithAmount(accepted), Action.EXECUTE);
            long moved = accepted - actualRem.getAmount();
            if (moved <= 0L) {
                continue;
            }
            compat.extractChemical(idx, moved, Action.EXECUTE);
            movedAny = true;
        }
        return movedAny;
    }

    // ==================== IPhasorChemicalHandler ====================

    @Override
    public void setTankCapacity(long capacity) {
        this.capacity = Math.max(1_000L, capacity);
        for (int i = 0; i < TANK_COUNT; i++) {
            if (!tanks[i].isEmpty() && tanks[i].getAmount() > this.capacity) {
                tanks[i].setAmount(this.capacity);
            }
        }
    }

    @Override
    public long getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public long getChemicalAmount(int tank) {
        return isValidIndex(tank) ? tanks[tank].getAmount() : 0L;
    }

    @Override
    public boolean isTankEmpty(int tank) {
        return !isValidIndex(tank) || tanks[tank].isEmpty();
    }

    @Override
    public int getChemicalTint(int tank) {
        if (!isValidIndex(tank) || tanks[tank].isEmpty()) {
            return 0xFFFFFFFF;
        }
        return tanks[tank].getChemicalColorRepresentation();
    }

    @Override
    @Nullable
    public Component getChemicalDisplayName(int tank) {
        if (!isValidIndex(tank) || tanks[tank].isEmpty()) {
            return null;
        }
        return tanks[tank].getTextComponent();
    }

    @Override
    public void clearTank(int tank) {
        if (isValidIndex(tank) && !tanks[tank].isEmpty()) {
            tanks[tank] = ChemicalStack.EMPTY;
            onChanged.run();
        }
    }

    @Override
    public void dumpRadiation(Level level, BlockPos pos) {
        if (level == null || level.isClientSide) {
            return;
        }
        try {
            IRadiationManager.INSTANCE.dumpRadiation(level, pos, this, true);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void saveToNbt(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag chemTag = new CompoundTag();
        chemTag.putLong("Capacity", capacity);
        try {
            if (!tanks[INPUT_TANK].isEmpty()) {
                chemTag.put("Input", tanks[INPUT_TANK].saveOptional(registries));
            }
            if (!tanks[INPUT_TANK_2].isEmpty()) {
                chemTag.put("Input2", tanks[INPUT_TANK_2].saveOptional(registries));
            }
            if (!tanks[OUTPUT_TANK].isEmpty()) {
                chemTag.put("Output", tanks[OUTPUT_TANK].saveOptional(registries));
            }
            if (!tanks[OUTPUT_TANK_2].isEmpty()) {
                chemTag.put("Output2", tanks[OUTPUT_TANK_2].saveOptional(registries));
            }
        } catch (Throwable ignored) {
        }
        tag.put("ChemicalTanks", chemTag);
    }

    @Override
    public void loadFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < TANK_COUNT; i++) {
            tanks[i] = ChemicalStack.EMPTY;
        }
        if (!tag.contains("ChemicalTanks")) {
            return;
        }
        CompoundTag chemTag = tag.getCompound("ChemicalTanks");
        if (chemTag.contains("Capacity")) {
            capacity = Math.max(64_000L, chemTag.getLong("Capacity"));
        }
        try {
            if (chemTag.contains("Input")) {
                tanks[INPUT_TANK] = ChemicalStack.parseOptional(registries, chemTag.getCompound("Input"));
            }
            if (chemTag.contains("Input2")) {
                tanks[INPUT_TANK_2] = ChemicalStack.parseOptional(registries, chemTag.getCompound("Input2"));
            }
            if (chemTag.contains("Output")) {
                tanks[OUTPUT_TANK] = ChemicalStack.parseOptional(registries, chemTag.getCompound("Output"));
            }
            if (chemTag.contains("Output2")) {
                tanks[OUTPUT_TANK_2] = ChemicalStack.parseOptional(registries, chemTag.getCompound("Output2"));
            }
        } catch (Throwable ignored) {
        }
    }

    // ==================== IChemicalHandler ====================

    @Override
    public int getChemicalTanks() {
        return TANK_COUNT;
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        return isValidIndex(tank) ? tanks[tank] : ChemicalStack.EMPTY;
    }

    @Override
    public void setChemicalInTank(int tank, ChemicalStack stack) {
        if (isValidIndex(tank)) {
            tanks[tank] = stack == null ? ChemicalStack.EMPTY : stack.copy();
            if (!tanks[tank].isEmpty() && tanks[tank].getAmount() > capacity) {
                tanks[tank].setAmount(capacity);
            }
            onChanged.run();
        }
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        return capacity;
    }

    private boolean isOtherInputHoldingSame(int targetTank, ChemicalStack stack) {
        int other = (targetTank == INPUT_TANK) ? INPUT_TANK_2 : INPUT_TANK;
        return !tanks[other].isEmpty() && ChemicalStack.isSameChemical(tanks[other], stack);
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        if ((tank != INPUT_TANK && tank != INPUT_TANK_2) || stack == null || stack.isEmpty()) {
            return false;
        }
        // Allows radioactive chemicals; enforces distinct chemicals across Input Tank 1 & 2
        return !isOtherInputHoldingSame(tank, stack);
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        if ((tank != INPUT_TANK && tank != INPUT_TANK_2) || stack == null || stack.isEmpty()) {
            return stack == null ? ChemicalStack.EMPTY : stack;
        }
        // Anti-duplicate: forbid inserting the same chemical into the second input tank
        if (isOtherInputHoldingSame(tank, stack)) {
            return stack;
        }
        ChemicalStack existing = tanks[tank];
        if (!existing.isEmpty() && !ChemicalStack.isSameChemical(existing, stack)) {
            return stack;
        }
        long space = capacity - existing.getAmount();
        if (space <= 0) {
            return stack;
        }
        long toInsert = Math.min(space, stack.getAmount());
        if (action.execute()) {
            if (existing.isEmpty()) {
                tanks[tank] = stack.copyWithAmount(toInsert);
            } else {
                existing.grow(toInsert);
            }
            onChanged.run();
        }
        long remainder = stack.getAmount() - toInsert;
        return remainder <= 0 ? ChemicalStack.EMPTY : stack.copyWithAmount(remainder);
    }

    @Override
    public ChemicalStack insertChemical(ChemicalStack stack, Action action) {
        if (stack == null || stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        // Route strictly to the matching tank if already present (never duplicate across input tanks)
        if (!tanks[INPUT_TANK].isEmpty() && ChemicalStack.isSameChemical(tanks[INPUT_TANK], stack)) {
            return insertChemical(INPUT_TANK, stack, action);
        }
        if (!tanks[INPUT_TANK_2].isEmpty() && ChemicalStack.isSameChemical(tanks[INPUT_TANK_2], stack)) {
            return insertChemical(INPUT_TANK_2, stack, action);
        }
        if (tanks[INPUT_TANK].isEmpty()) {
            return insertChemical(INPUT_TANK, stack, action);
        }
        if (tanks[INPUT_TANK_2].isEmpty()) {
            return insertChemical(INPUT_TANK_2, stack, action);
        }
        return stack;
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        if ((tank != OUTPUT_TANK && tank != OUTPUT_TANK_2) || amount <= 0 || tanks[tank].isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        ChemicalStack existing = tanks[tank];
        long toExtract = Math.min(amount, existing.getAmount());
        ChemicalStack extracted = existing.copyWithAmount(toExtract);
        if (action.execute()) {
            existing.shrink(toExtract);
            if (existing.isEmpty()) {
                tanks[tank] = ChemicalStack.EMPTY;
            }
            onChanged.run();
        }
        return extracted;
    }

    private static boolean isValidIndex(int tank) {
        return tank >= 0 && tank < TANK_COUNT;
    }

    // ==================== Internal Recipe Helpers ====================

    public ChemicalStack getInputChemical() {
        return tanks[INPUT_TANK];
    }

    public ChemicalStack getInputChemical(int idx) {
        return (idx == 0) ? tanks[INPUT_TANK] : (idx == 1 ? tanks[INPUT_TANK_2] : ChemicalStack.EMPTY);
    }

    public long drainInputChemical(long amount, boolean execute) {
        return drainInputChemical(0, amount, execute);
    }

    public long drainInputChemical(int idx, long amount, boolean execute) {
        int tank = (idx == 1) ? INPUT_TANK_2 : INPUT_TANK;
        if (amount <= 0L || tanks[tank].isEmpty()) {
            return 0L;
        }
        long drained = Math.min(amount, tanks[tank].getAmount());
        if (execute && drained > 0L) {
            tanks[tank].shrink(drained);
            if (tanks[tank].isEmpty()) {
                tanks[tank] = ChemicalStack.EMPTY;
            }
            onChanged.run();
        }
        return drained;
    }

    public boolean canFitOutputChemical(ChemicalStack stack) {
        return canFitOutputChemicals(stack, ChemicalStack.EMPTY);
    }

    public boolean canFitOutputChemicals(ChemicalStack first, ChemicalStack second) {
        ChemicalStack sim0 = tanks[OUTPUT_TANK].copy();
        ChemicalStack sim1 = tanks[OUTPUT_TANK_2].copy();
        ChemicalStack[] toPlace = {first, second};
        for (ChemicalStack s : toPlace) {
            if (s == null || s.isEmpty()) {
                continue;
            }
            if (!sim0.isEmpty() && ChemicalStack.isSameChemical(sim0, s)) {
                if (sim0.getAmount() + s.getAmount() > capacity) {
                    return false;
                }
                sim0.grow(s.getAmount());
            } else if (!sim1.isEmpty() && ChemicalStack.isSameChemical(sim1, s)) {
                if (sim1.getAmount() + s.getAmount() > capacity) {
                    return false;
                }
                sim1.grow(s.getAmount());
            } else if (sim0.isEmpty()) {
                if (s.getAmount() > capacity) {
                    return false;
                }
                sim0 = s.copy();
            } else if (sim1.isEmpty()) {
                if (s.getAmount() > capacity) {
                    return false;
                }
                sim1 = s.copy();
            } else {
                return false;
            }
        }
        return true;
    }

    public void fillOutputChemical(ChemicalStack stack) {
        fillOutputChemicals(stack, ChemicalStack.EMPTY);
    }

    public void fillOutputChemicals(ChemicalStack first, ChemicalStack second) {
        ChemicalStack[] toPlace = {first, second};
        boolean changed = false;
        for (ChemicalStack s : toPlace) {
            if (s == null || s.isEmpty()) {
                continue;
            }
            if (!tanks[OUTPUT_TANK].isEmpty() && ChemicalStack.isSameChemical(tanks[OUTPUT_TANK], s)) {
                tanks[OUTPUT_TANK].setAmount(Math.min(capacity, tanks[OUTPUT_TANK].getAmount() + s.getAmount()));
                changed = true;
            } else if (!tanks[OUTPUT_TANK_2].isEmpty() && ChemicalStack.isSameChemical(tanks[OUTPUT_TANK_2], s)) {
                tanks[OUTPUT_TANK_2].setAmount(Math.min(capacity, tanks[OUTPUT_TANK_2].getAmount() + s.getAmount()));
                changed = true;
            } else if (tanks[OUTPUT_TANK].isEmpty()) {
                tanks[OUTPUT_TANK] = s.copyWithAmount(Math.min(capacity, s.getAmount()));
                changed = true;
            } else if (tanks[OUTPUT_TANK_2].isEmpty()) {
                tanks[OUTPUT_TANK_2] = s.copyWithAmount(Math.min(capacity, s.getAmount()));
                changed = true;
            }
        }
        if (changed) {
            onChanged.run();
        }
    }

    private record SidedChemicalView(PhasorChemicalCompat delegate, boolean allowInput, boolean allowOutput)
            implements IChemicalHandler {

        @Override
        public int getChemicalTanks() {
            return delegate.getChemicalTanks();
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return delegate.getChemicalInTank(tank);
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            delegate.setChemicalInTank(tank, stack);
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return delegate.getChemicalTankCapacity(tank);
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return allowInput && delegate.isValid(tank, stack);
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            if (!allowInput) {
                return stack == null ? ChemicalStack.EMPTY : stack;
            }
            return delegate.insertChemical(tank, stack, action);
        }

        @Override
        public ChemicalStack insertChemical(ChemicalStack stack, Action action) {
            if (!allowInput) {
                return stack == null ? ChemicalStack.EMPTY : stack;
            }
            return delegate.insertChemical(stack, action);
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            if (!allowOutput) {
                return ChemicalStack.EMPTY;
            }
            return delegate.extractChemical(tank, amount, action);
        }
    }
}
