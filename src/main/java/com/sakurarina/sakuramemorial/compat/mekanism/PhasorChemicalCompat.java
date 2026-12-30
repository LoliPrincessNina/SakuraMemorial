package com.sakurarina.sakuramemorial.compat.mekanism;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.machine.SideIoMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import com.sakurarina.sakuramemorial.recipe.SakuraBottlingRecipeHelper;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Pure-reflection Mekanism compatibility implementation for Sakura Phasor's quad chemical tanks
 * (2 input tanks with mutual-exclusion anti-duplicate input + 2 output tanks).
 * Supports radioactive chemicals, native Mekanism IChemicalHandler capability via dynamic proxy,
 * AE2 (Applied Mekanistics) export, and native radiation dumping on block removal—with zero
 * compile-time dependency on Mekanism.
 */
public final class PhasorChemicalCompat implements IPhasorChemicalHandler {

    static final class MekReflect {
        static final boolean AVAILABLE;
        static final Class<?> CHEM_STACK_CLASS;
        static final Class<?> I_CHEM_HANDLER_CLASS;
        static final Class<?> ACTION_CLASS;
        static final Object EMPTY_STACK;
        static final Object ACTION_EXECUTE;
        static final Object ACTION_SIMULATE;
        static final BlockCapability<Object, @Nullable Direction> CHEMICAL_CAPABILITY;
        static final ItemCapability<Object, @Nullable Void> ITEM_CHEMICAL_CAPABILITY;

        static final Method IS_EMPTY;
        static final Method GET_AMOUNT;
        static final Method SET_AMOUNT;
        static final Method GROW;
        static final Method SHRINK;
        static final Method COPY;
        static final Method COPY_WITH_AMOUNT;
        static final Method GET_COLOR_REP;
        static final Method GET_TEXT_COMPONENT;
        static final Method GET_CHEMICAL;
        static final Method IS_SAME_CHEMICAL;
        static final Method SAVE_OPTIONAL;
        static final Method PARSE_OPTIONAL;
        static final Method ACTION_EXECUTE_BOOL;
        static final Constructor<?> CHEM_STACK_HOLDER_CTOR;

        static final Method HANDLER_EXTRACT_LONG;
        static final Method HANDLER_EXTRACT_STACK;
        static final Method HANDLER_INSERT_STACK;

        static final Object RADIATION_MANAGER_INSTANCE;
        static final Method DUMP_RADIATION;

        static {
            boolean ok = false;
            Class<?> chemStackCls = null;
            Class<?> iChemHandlerCls = null;
            Class<?> actionCls = null;
            Object empty = null;
            Object actExec = null;
            Object actSim = null;
            BlockCapability<Object, @Nullable Direction> cap = null;
            ItemCapability<Object, @Nullable Void> itemCap = null;
            Method mIsEmpty = null, mGetAmount = null, mSetAmount = null, mGrow = null, mShrink = null;
            Method mCopy = null, mCopyWithAmount = null, mColor = null, mText = null, mGetChem = null;
            Method mSame = null, mSaveOpt = null, mParseOpt = null, mActExecBool = null;
            Constructor<?> holderCtor = null;
            Method mExtractLong = null, mExtractStack = null, mInsertStack = null;
            Object radMgr = null;
            Method mDumpRad = null;

            try {
                chemStackCls = Class.forName("mekanism.api.chemical.ChemicalStack");
                iChemHandlerCls = Class.forName("mekanism.api.chemical.IChemicalHandler");
                actionCls = Class.forName("mekanism.api.Action");

                empty = chemStackCls.getField("EMPTY").get(null);
                actExec = actionCls.getField("EXECUTE").get(null);
                actSim = actionCls.getField("SIMULATE").get(null);

                @SuppressWarnings({"unchecked", "rawtypes"})
                BlockCapability<Object, @Nullable Direction> createdCap = (BlockCapability<Object, @Nullable Direction>)
                        BlockCapability.createSided(
                                ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"),
                                (Class) iChemHandlerCls
                        );
                cap = createdCap;
                @SuppressWarnings({"unchecked", "rawtypes"})
                ItemCapability<Object, @Nullable Void> createdItemCap = (ItemCapability<Object, @Nullable Void>)
                        ItemCapability.createVoid(
                                ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"),
                                (Class) iChemHandlerCls
                        );
                itemCap = createdItemCap;

                mIsEmpty = chemStackCls.getMethod("isEmpty");
                mGetAmount = chemStackCls.getMethod("getAmount");
                mSetAmount = chemStackCls.getMethod("setAmount", long.class);
                mGrow = chemStackCls.getMethod("grow", long.class);
                mShrink = chemStackCls.getMethod("shrink", long.class);
                mCopy = chemStackCls.getMethod("copy");
                mCopyWithAmount = chemStackCls.getMethod("copyWithAmount", long.class);
                mColor = chemStackCls.getMethod("getChemicalColorRepresentation");
                mText = chemStackCls.getMethod("getTextComponent");
                mGetChem = chemStackCls.getMethod("getChemical");
                mSame = chemStackCls.getMethod("isSameChemical", chemStackCls, chemStackCls);
                mSaveOpt = chemStackCls.getMethod("saveOptional", HolderLookup.Provider.class);
                mParseOpt = chemStackCls.getMethod("parseOptional", HolderLookup.Provider.class, CompoundTag.class);
                mActExecBool = actionCls.getMethod("execute");
                holderCtor = chemStackCls.getConstructor(Holder.class, long.class);

                mExtractLong = iChemHandlerCls.getMethod("extractChemical", long.class, actionCls);
                mExtractStack = iChemHandlerCls.getMethod("extractChemical", chemStackCls, actionCls);
                mInsertStack = iChemHandlerCls.getMethod("insertChemical", chemStackCls, actionCls);

                try {
                    Class<?> radCls = Class.forName("mekanism.api.radiation.IRadiationManager");
                    radMgr = radCls.getField("INSTANCE").get(null);
                    mDumpRad = radCls.getMethod("dumpRadiation", Level.class, BlockPos.class, iChemHandlerCls, boolean.class);
                } catch (Throwable ignored) {
                }

                ok = true;
            } catch (Throwable ignored) {
            }

            AVAILABLE = ok;
            CHEM_STACK_CLASS = chemStackCls;
            I_CHEM_HANDLER_CLASS = iChemHandlerCls;
            ACTION_CLASS = actionCls;
            EMPTY_STACK = empty;
            ACTION_EXECUTE = actExec;
            ACTION_SIMULATE = actSim;
            CHEMICAL_CAPABILITY = cap;
            ITEM_CHEMICAL_CAPABILITY = itemCap;

            IS_EMPTY = mIsEmpty;
            GET_AMOUNT = mGetAmount;
            SET_AMOUNT = mSetAmount;
            GROW = mGrow;
            SHRINK = mShrink;
            COPY = mCopy;
            COPY_WITH_AMOUNT = mCopyWithAmount;
            GET_COLOR_REP = mColor;
            GET_TEXT_COMPONENT = mText;
            GET_CHEMICAL = mGetChem;
            IS_SAME_CHEMICAL = mSame;
            SAVE_OPTIONAL = mSaveOpt;
            PARSE_OPTIONAL = mParseOpt;
            ACTION_EXECUTE_BOOL = mActExecBool;
            CHEM_STACK_HOLDER_CTOR = holderCtor;

            HANDLER_EXTRACT_LONG = mExtractLong;
            HANDLER_EXTRACT_STACK = mExtractStack;
            HANDLER_INSERT_STACK = mInsertStack;

            RADIATION_MANAGER_INSTANCE = radMgr;
            DUMP_RADIATION = mDumpRad;
        }
    }

    // ==================== Reflection Helpers (Package-Private for MekanismRecipeCompat) ====================

    static Object emptyStack() {
        return MekReflect.EMPTY_STACK;
    }

    static boolean isEmpty(@Nullable Object stack) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return true;
        }
        try {
            return Boolean.TRUE.equals(MekReflect.IS_EMPTY.invoke(stack));
        } catch (Throwable t) {
            return true;
        }
    }

    static long getAmount(@Nullable Object stack) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return 0L;
        }
        try {
            return ((Number) MekReflect.GET_AMOUNT.invoke(stack)).longValue();
        } catch (Throwable t) {
            return 0L;
        }
    }

    static void setAmount(@Nullable Object stack, long amount) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return;
        }
        try {
            MekReflect.SET_AMOUNT.invoke(stack, amount);
        } catch (Throwable ignored) {
        }
    }

    static void grow(@Nullable Object stack, long amount) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return;
        }
        try {
            MekReflect.GROW.invoke(stack, amount);
        } catch (Throwable ignored) {
        }
    }

    static void shrink(@Nullable Object stack, long amount) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return;
        }
        try {
            MekReflect.SHRINK.invoke(stack, amount);
        } catch (Throwable ignored) {
        }
    }

    static Object copy(@Nullable Object stack) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return MekReflect.EMPTY_STACK;
        }
        try {
            return MekReflect.COPY.invoke(stack);
        } catch (Throwable t) {
            return MekReflect.EMPTY_STACK;
        }
    }

    static Object copyWithAmount(@Nullable Object stack, long amount) {
        if (!MekReflect.AVAILABLE || stack == null || amount <= 0L) {
            return MekReflect.EMPTY_STACK;
        }
        try {
            return MekReflect.COPY_WITH_AMOUNT.invoke(stack, amount);
        } catch (Throwable t) {
            return MekReflect.EMPTY_STACK;
        }
    }

    static boolean isSameChemical(@Nullable Object a, @Nullable Object b) {
        if (!MekReflect.AVAILABLE || a == null || b == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(MekReflect.IS_SAME_CHEMICAL.invoke(null, a, b));
        } catch (Throwable t) {
            return false;
        }
    }

    @Nullable
    static Object getChemical(@Nullable Object stack) {
        if (!MekReflect.AVAILABLE || stack == null) {
            return null;
        }
        try {
            return MekReflect.GET_CHEMICAL.invoke(stack);
        } catch (Throwable t) {
            return null;
        }
    }

    static Object createStackFromHolder(Holder<?> holder, long amount) {
        if (!MekReflect.AVAILABLE || holder == null) {
            return MekReflect.EMPTY_STACK;
        }
        try {
            return MekReflect.CHEM_STACK_HOLDER_CTOR.newInstance(holder, amount);
        } catch (Throwable t) {
            return MekReflect.EMPTY_STACK;
        }
    }

    private static boolean isExecuteAction(@Nullable Object action) {
        if (!MekReflect.AVAILABLE || action == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(MekReflect.ACTION_EXECUTE_BOOL.invoke(action));
        } catch (Throwable t) {
            return false;
        }
    }

    // ==================== Instance State ====================

    private static volatile boolean appMekLookupAttempted = false;
    @Nullable
    private static volatile Method appMekKeyOfMethod = null;

    private final Runnable onChanged;
    private final boolean singleInputTank;
    private final boolean generatorFuelOnly;
    private final boolean spireFuelMode;
    @Nullable
    private final java.util.function.Predicate<ResourceLocation> customInputValidator;
    private final Object[] tanks;
    private long capacity = 64_000L;
    @Nullable
    private final Object fullProxy;

    public PhasorChemicalCompat(Runnable onChanged) {
        this(onChanged, false, false, false, null, true);
    }

    public PhasorChemicalCompat(Runnable onChanged, boolean singleInputTank, boolean generatorFuelOnly) {
        this(onChanged, singleInputTank, generatorFuelOnly, false, null, !generatorFuelOnly);
    }

    public PhasorChemicalCompat(Runnable onChanged, boolean singleInputTank, boolean generatorFuelOnly, boolean spireFuelMode) {
        this(onChanged, singleInputTank, generatorFuelOnly, spireFuelMode, null, !generatorFuelOnly);
    }

    public PhasorChemicalCompat(
            Runnable onChanged,
            boolean singleInputTank,
            boolean generatorFuelOnly,
            boolean spireFuelMode,
            @Nullable java.util.function.Predicate<ResourceLocation> customInputValidator,
            boolean allowOutput
    ) {
        this.onChanged = onChanged;
        this.singleInputTank = singleInputTank;
        this.generatorFuelOnly = generatorFuelOnly;
        this.spireFuelMode = spireFuelMode;
        this.customInputValidator = customInputValidator;
        Object empty = MekReflect.EMPTY_STACK;
        this.tanks = new Object[]{empty, empty, empty, empty};
        this.fullProxy = MekReflect.AVAILABLE ? createHandlerProxy(true, allowOutput) : null;
    }

    private Object createHandlerProxy(boolean allowInput, boolean allowOutput) {
        InvocationHandler ih = (proxy, method, args) -> {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && (args == null || args.length == 0)) {
                return "SakuraPhasorChemicalProxy";
            }
            return switch (name) {
                case "getChemicalTanks" -> TANK_COUNT;
                case "getChemicalInTank" -> getChemicalInTank(((Number) args[0]).intValue());
                case "setChemicalInTank" -> {
                    setChemicalInTank(((Number) args[0]).intValue(), args[1]);
                    yield null;
                }
                case "getChemicalTankCapacity" -> capacity;
                case "isValid" -> allowInput && isValid(((Number) args[0]).intValue(), args[1]);
                case "insertChemical" -> {
                    if (args.length == 3) {
                        yield allowInput ? insertChemical(((Number) args[0]).intValue(), args[1], isExecuteAction(args[2]))
                                : (args[1] == null ? emptyStack() : args[1]);
                    }
                    yield allowInput ? insertChemical(args[0], isExecuteAction(args[1]))
                            : (args[0] == null ? emptyStack() : args[0]);
                }
                case "extractChemical" -> {
                    if (!allowOutput) {
                        yield emptyStack();
                    }
                    if (args.length == 3) {
                        yield extractChemical(((Number) args[0]).intValue(), ((Number) args[1]).longValue(), isExecuteAction(args[2]));
                    }
                    if (args[0] instanceof Number n) {
                        yield extractChemicalAny(n.longValue(), isExecuteAction(args[1]));
                    }
                    yield extractChemicalMatching(args[0], isExecuteAction(args[1]));
                }
                default -> null;
            };
        };
        return Proxy.newProxyInstance(
                MekReflect.I_CHEM_HANDLER_CLASS.getClassLoader(),
                new Class<?>[]{MekReflect.I_CHEM_HANDLER_CLASS},
                ih
        );
    }

    // ==================== Capability Registration & Static Bridges ====================

    public static void registerCapability(
            RegisterCapabilitiesEvent event,
            BlockEntityType<SakuraMachineBlockEntity> phasorType
    ) {
        if (!MekReflect.AVAILABLE || MekReflect.CHEMICAL_CAPABILITY == null) {
            return;
        }
        event.registerBlockEntity(MekReflect.CHEMICAL_CAPABILITY, phasorType, (be, side) -> {
            IPhasorChemicalHandler handler = be.getChemicalHandler();
            if (!(handler instanceof PhasorChemicalCompat chemHandler)) {
                return null;
            }
            if (side == null) {
                return chemHandler.fullProxy;
            }
            SideIoMode mode = be.getSideMode(side);
            if (mode == SideIoMode.NONE) {
                return null;
            }
            return chemHandler.createHandlerProxy(mode.canInput(), mode.canOutput());
        });
    }

    public static <T extends net.minecraft.world.level.block.entity.BlockEntity> void registerGenericUnitCapability(
            RegisterCapabilitiesEvent event,
            BlockEntityType<T> unitType,
            java.util.function.Function<T, @Nullable IPhasorChemicalHandler> getter
    ) {
        if (!MekReflect.AVAILABLE || MekReflect.CHEMICAL_CAPABILITY == null) {
            return;
        }
        event.registerBlockEntity(MekReflect.CHEMICAL_CAPABILITY, unitType, (be, side) -> {
            IPhasorChemicalHandler handler = getter.apply(be);
            if (!(handler instanceof PhasorChemicalCompat chemHandler)) {
                return null;
            }
            return chemHandler.fullProxy;
        });
    }

    public static boolean exportTankToAe(
            IPhasorChemicalHandler handler,
            int tank,
            @Nullable appeng.api.networking.IGrid grid,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || !isValidIndex(tank)) {
            return false;
        }
        Object stack = compat.tanks[tank];
        long amt = getAmount(stack);
        if (isEmpty(stack) || amt <= 0L) {
            return false;
        }
        AEKey key = createAppMekKey(stack);
        if (key == null) {
            return false;
        }
        long inserted = 0L;
        if (grid != null && grid.getCraftingService() instanceof appeng.me.service.CraftingService cs) {
            inserted += cs.insertIntoCpus(key, amt, Actionable.MODULATE);
        }
        long rem = amt - inserted;
        if (rem > 0L && storage != null) {
            long sim = storage.insert(key, rem, Actionable.SIMULATE, actionSource);
            if (sim > 0L) {
                inserted += storage.insert(key, sim, Actionable.MODULATE, actionSource);
            }
        }
        if (inserted <= 0L) {
            return false;
        }
        long remain = amt - inserted;
        compat.tanks[tank] = remain <= 0L ? emptyStack() : copyWithAmount(stack, remain);
        compat.onChanged.run();
        return true;
    }

    public static boolean exportTankToAe(
            IPhasorChemicalHandler handler,
            int tank,
            MEStorage storage,
            IActionSource actionSource
    ) {
        return exportTankToAe(handler, tank, null, storage, actionSource);
    }

    @Nullable
    private static AEKey createAppMekKey(Object stack) {
        if (!appMekLookupAttempted) {
            appMekLookupAttempted = true;
            try {
                Class<?> keyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
                appMekKeyOfMethod = keyClass.getMethod("of", MekReflect.CHEM_STACK_CLASS);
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
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat)) {
            return false;
        }
        Object neighbor = level.getCapability(MekReflect.CHEMICAL_CAPABILITY, neighborPos, neighborSide);
        if (neighbor == null) {
            return false;
        }
        boolean movedAny = false;
        int[] inputIndices = {INPUT_TANK, INPUT_TANK_2};
        try {
            for (int idx : inputIndices) {
                long space = compat.capacity - getAmount(compat.tanks[idx]);
                if (space <= 0L) {
                    continue;
                }
                long maxMove = Math.min(space, 16_000L);
                Object existing = compat.tanks[idx];
                Object simExtracted = isEmpty(existing)
                        ? MekReflect.HANDLER_EXTRACT_LONG.invoke(neighbor, maxMove, MekReflect.ACTION_SIMULATE)
                        : MekReflect.HANDLER_EXTRACT_STACK.invoke(neighbor, copyWithAmount(existing, maxMove), MekReflect.ACTION_SIMULATE);
                if (isEmpty(simExtracted)) {
                    continue;
                }
                Object remainderSim = compat.insertChemical(idx, simExtracted, false);
                long accepted = getAmount(simExtracted) - getAmount(remainderSim);
                if (accepted <= 0L) {
                    continue;
                }
                Object actualExtracted = MekReflect.HANDLER_EXTRACT_STACK.invoke(
                        neighbor, copyWithAmount(simExtracted, accepted), MekReflect.ACTION_EXECUTE);
                if (isEmpty(actualExtracted)) {
                    continue;
                }
                compat.insertChemical(idx, actualExtracted, true);
                movedAny = true;
            }
        } catch (Throwable ignored) {
        }
        return movedAny;
    }

    public static boolean autoPushToNeighbor(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            IPhasorChemicalHandler handler
    ) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat)) {
            return false;
        }
        Object neighbor = level.getCapability(MekReflect.CHEMICAL_CAPABILITY, neighborPos, neighborSide);
        if (neighbor == null) {
            return false;
        }
        boolean movedAny = false;
        int[] outputIndices = {OUTPUT_TANK, OUTPUT_TANK_2};
        try {
            for (int idx : outputIndices) {
                Object output = compat.tanks[idx];
                if (isEmpty(output)) {
                    continue;
                }
                long maxMove = Math.min(getAmount(output), 16_000L);
                Object toPush = copyWithAmount(output, maxMove);
                Object remainderSim = MekReflect.HANDLER_INSERT_STACK.invoke(neighbor, toPush, MekReflect.ACTION_SIMULATE);
                long accepted = getAmount(toPush) - getAmount(remainderSim);
                if (accepted <= 0L) {
                    continue;
                }
                Object actualRem = MekReflect.HANDLER_INSERT_STACK.invoke(
                        neighbor, copyWithAmount(output, accepted), MekReflect.ACTION_EXECUTE);
                long moved = accepted - getAmount(actualRem);
                if (moved <= 0L) {
                    continue;
                }
                compat.extractChemical(idx, moved, true);
                movedAny = true;
            }
        } catch (Throwable ignored) {
        }
        return movedAny;
    }

    // ==================== IPhasorChemicalHandler ====================

    @Override
    public void setTankCapacity(long capacity) {
        this.capacity = Math.max(1_000L, capacity);
        for (int i = 0; i < TANK_COUNT; i++) {
            if (!isEmpty(tanks[i]) && getAmount(tanks[i]) > this.capacity) {
                setAmount(tanks[i], this.capacity);
            }
        }
    }

    @Override
    public long getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public long getChemicalAmount(int tank) {
        return isValidIndex(tank) ? getAmount(tanks[tank]) : 0L;
    }

    @Override
    public boolean isTankEmpty(int tank) {
        return !isValidIndex(tank) || isEmpty(tanks[tank]);
    }

    @Override
    public int getChemicalTint(int tank) {
        if (!MekReflect.AVAILABLE || !isValidIndex(tank) || isEmpty(tanks[tank])) {
            return 0xFFFFFFFF;
        }
        try {
            return ((Number) MekReflect.GET_COLOR_REP.invoke(tanks[tank])).intValue();
        } catch (Throwable t) {
            return 0xFFFFFFFF;
        }
    }

    @Override
    @Nullable
    public Component getChemicalDisplayName(int tank) {
        if (!MekReflect.AVAILABLE || !isValidIndex(tank) || isEmpty(tanks[tank])) {
            return null;
        }
        try {
            return (Component) MekReflect.GET_TEXT_COMPONENT.invoke(tanks[tank]);
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    @Nullable
    public ResourceLocation getChemicalId(int tank) {
        if (!MekReflect.AVAILABLE || !isValidIndex(tank) || isEmpty(tanks[tank])) {
            return null;
        }
        return extractChemicalId(tanks[tank]);
    }

    @Override
    public void clearTank(int tank) {
        if (isValidIndex(tank) && !isEmpty(tanks[tank])) {
            tanks[tank] = emptyStack();
            onChanged.run();
        }
    }

    @Override
    public void dumpRadiation(Level level, BlockPos pos) {
        if (!MekReflect.AVAILABLE || level == null || level.isClientSide
                || MekReflect.RADIATION_MANAGER_INSTANCE == null || MekReflect.DUMP_RADIATION == null || fullProxy == null) {
            return;
        }
        try {
            MekReflect.DUMP_RADIATION.invoke(MekReflect.RADIATION_MANAGER_INSTANCE, level, pos, fullProxy, true);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void saveToNbt(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag chemTag = new CompoundTag();
        chemTag.putLong("Capacity", capacity);
        if (MekReflect.AVAILABLE) {
            try {
                if (!isEmpty(tanks[INPUT_TANK])) {
                    chemTag.put("Input", (Tag) MekReflect.SAVE_OPTIONAL.invoke(tanks[INPUT_TANK], registries));
                }
                if (!isEmpty(tanks[INPUT_TANK_2])) {
                    chemTag.put("Input2", (Tag) MekReflect.SAVE_OPTIONAL.invoke(tanks[INPUT_TANK_2], registries));
                }
                if (!isEmpty(tanks[OUTPUT_TANK])) {
                    chemTag.put("Output", (Tag) MekReflect.SAVE_OPTIONAL.invoke(tanks[OUTPUT_TANK], registries));
                }
                if (!isEmpty(tanks[OUTPUT_TANK_2])) {
                    chemTag.put("Output2", (Tag) MekReflect.SAVE_OPTIONAL.invoke(tanks[OUTPUT_TANK_2], registries));
                }
            } catch (Throwable ignored) {
            }
        }
        tag.put("ChemicalTanks", chemTag);
    }

    @Override
    public void loadFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < TANK_COUNT; i++) {
            tanks[i] = emptyStack();
        }
        if (!tag.contains("ChemicalTanks")) {
            return;
        }
        CompoundTag chemTag = tag.getCompound("ChemicalTanks");
        if (chemTag.contains("Capacity")) {
            capacity = Math.max(64_000L, chemTag.getLong("Capacity"));
        }
        if (MekReflect.AVAILABLE) {
            try {
                if (chemTag.contains("Input")) {
                    tanks[INPUT_TANK] = MekReflect.PARSE_OPTIONAL.invoke(null, registries, chemTag.getCompound("Input"));
                }
                if (chemTag.contains("Input2")) {
                    tanks[INPUT_TANK_2] = MekReflect.PARSE_OPTIONAL.invoke(null, registries, chemTag.getCompound("Input2"));
                }
                if (chemTag.contains("Output")) {
                    tanks[OUTPUT_TANK] = MekReflect.PARSE_OPTIONAL.invoke(null, registries, chemTag.getCompound("Output"));
                }
                if (chemTag.contains("Output2")) {
                    tanks[OUTPUT_TANK_2] = MekReflect.PARSE_OPTIONAL.invoke(null, registries, chemTag.getCompound("Output2"));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Tank Operations ====================

    private Object getChemicalInTank(int tank) {
        return isValidIndex(tank) ? tanks[tank] : emptyStack();
    }

    private void setChemicalInTank(int tank, @Nullable Object stack) {
        if (isValidIndex(tank)) {
            tanks[tank] = stack == null ? emptyStack() : copy(stack);
            if (!isEmpty(tanks[tank]) && getAmount(tanks[tank]) > capacity) {
                setAmount(tanks[tank], capacity);
            }
            onChanged.run();
        }
    }

    private boolean isOtherInputHoldingSame(int targetTank, Object stack) {
        int other = (targetTank == INPUT_TANK) ? INPUT_TANK_2 : INPUT_TANK;
        return !isEmpty(tanks[other]) && isSameChemical(tanks[other], stack);
    }

    private boolean isValid(int tank, @Nullable Object stack) {
        if (isEmpty(stack)) {
            return false;
        }
        if (singleInputTank) {
            if (tank != INPUT_TANK) {
                return false;
            }
        } else if (tank != INPUT_TANK && tank != INPUT_TANK_2) {
            return false;
        }
        if (generatorFuelOnly && !isAcceptedFuelStack(stack)) {
            return false;
        }
        if (customInputValidator != null) {
            ResourceLocation id = extractChemicalId(stack);
            if (id == null || !customInputValidator.test(id)) {
                return false;
            }
        }
        return !singleInputTank ? !isOtherInputHoldingSame(tank, stack) : true;
    }

    private Object insertChemical(int tank, @Nullable Object stack, boolean execute) {
        if (isEmpty(stack)) {
            return stack == null ? emptyStack() : stack;
        }
        if (singleInputTank) {
            if (tank != INPUT_TANK) {
                return stack;
            }
        } else if (tank != INPUT_TANK && tank != INPUT_TANK_2) {
            return stack;
        }
        if (generatorFuelOnly && !isAcceptedFuelStack(stack)) {
            return stack;
        }
        if (customInputValidator != null) {
            ResourceLocation id = extractChemicalId(stack);
            if (id == null || !customInputValidator.test(id)) {
                return stack;
            }
        }
        if (!singleInputTank && isOtherInputHoldingSame(tank, stack)) {
            return stack;
        }
        Object existing = tanks[tank];
        if (!isEmpty(existing) && !isSameChemical(existing, stack)) {
            return stack;
        }
        long space = capacity - getAmount(existing);
        if (space <= 0L) {
            return stack;
        }
        long stackAmt = getAmount(stack);
        long toInsert = Math.min(space, stackAmt);
        if (execute) {
            if (isEmpty(existing)) {
                tanks[tank] = copyWithAmount(stack, toInsert);
            } else {
                grow(existing, toInsert);
            }
            onChanged.run();
        }
        long remainder = stackAmt - toInsert;
        return remainder <= 0L ? emptyStack() : copyWithAmount(stack, remainder);
    }

    private Object insertChemical(@Nullable Object stack, boolean execute) {
        if (isEmpty(stack)) {
            return emptyStack();
        }
        if (singleInputTank) {
            return insertChemical(INPUT_TANK, stack, execute);
        }
        if (!isEmpty(tanks[INPUT_TANK]) && isSameChemical(tanks[INPUT_TANK], stack)) {
            return insertChemical(INPUT_TANK, stack, execute);
        }
        if (!isEmpty(tanks[INPUT_TANK_2]) && isSameChemical(tanks[INPUT_TANK_2], stack)) {
            return insertChemical(INPUT_TANK_2, stack, execute);
        }
        if (isEmpty(tanks[INPUT_TANK])) {
            return insertChemical(INPUT_TANK, stack, execute);
        }
        if (isEmpty(tanks[INPUT_TANK_2])) {
            return insertChemical(INPUT_TANK_2, stack, execute);
        }
        return stack;
    }

    // ==================== Generator Chemical Fuel Support ====================

    private static volatile boolean chemFuelDataMapLookedUp = false;
    @Nullable
    private static volatile Object chemFuelDataMapType = null;

    @Nullable
    private static Object getChemicalFuelDataMapType() {
        if (chemFuelDataMapLookedUp) {
            return chemFuelDataMapType;
        }
        chemFuelDataMapLookedUp = true;
        try {
            Class<?> dmCls = Class.forName("mekanism.api.datamaps.IMekanismDataMapTypes");
            Object instance = dmCls.getField("INSTANCE").get(null);
            Method m = dmCls.getMethod("chemicalFuel");
            chemFuelDataMapType = m.invoke(instance);
        } catch (Throwable ignored) {
        }
        return chemFuelDataMapType;
    }

    /**
     * Resolves Mekanism Gas-Burning Generator fuel value in Sakura Generator burn ticks per 1 mB
     * (where 1 burn tick = 20 AE = 40 FE = 100 J).
     * Checks Mekanism 10.7 NeoForge DataMap {@code chemicalFuel()} first, then legacy ChemicalAttributes.Fuel,
     * and finally falls back to known Mekanism gas fuels (Hydrogen, Ethene).
     */
    public static double getChemicalFuelBurnTicksPerMb(@Nullable Object chemStack) {
        if (!MekReflect.AVAILABLE || isEmpty(chemStack)) {
            return 0.0;
        }
        // 1. Mekanism 10.7+ DataMap lookup on Holder<Chemical>
        try {
            Object dmType = getChemicalFuelDataMapType();
            if (dmType != null) {
                Method getHolder = chemStack.getClass().getMethod("getChemicalHolder");
                Object holder = getHolder.invoke(chemStack);
                if (holder != null) {
                    Method getData = holder.getClass().getMethod("getData",
                            Class.forName("net.neoforged.neoforge.registries.datamaps.DataMapType"));
                    Object fuelData = getData.invoke(holder, dmType);
                    if (fuelData != null) {
                        double joulesPerMb = extractJoulesPerMbFromFuelObject(fuelData);
                        if (joulesPerMb > 0.0) {
                            return joulesPerMb / 100.0;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Legacy Mekanism ChemicalAttributes.Fuel attribute lookup
        try {
            Object chemical = getChemical(chemStack);
            if (chemical != null) {
                Class<?> fuelAttrCls = Class.forName("mekanism.api.chemical.attribute.ChemicalAttributes$Fuel");
                Method getAttr = chemical.getClass().getMethod("get", Class.class);
                Object fuelAttr = getAttr.invoke(chemical, fuelAttrCls);
                if (fuelAttr != null) {
                    double joulesPerMb = extractJoulesPerMbFromFuelObject(fuelAttr);
                    if (joulesPerMb > 0.0) {
                        return joulesPerMb / 100.0;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 3. Fallback by chemical registry ID (Hydrogen / Ethene)
        try {
            Method getTypeRegistryName = chemStack.getClass().getMethod("getTypeRegistryName");
            Object idObj = getTypeRegistryName.invoke(chemStack);
            if (idObj instanceof ResourceLocation rl) {
                return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper
                        .getKnownChemicalFuelBurnTicksPerMb(rl);
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getHolder = chemStack.getClass().getMethod("getChemicalHolder");
            Object holder = getHolder.invoke(chemStack);
            if (holder instanceof Holder<?> h) {
                ResourceLocation rl = h.unwrapKey().map(k -> k.location()).orElse(null);
                return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper
                        .getKnownChemicalFuelBurnTicksPerMb(rl);
            }
        } catch (Throwable ignored) {
        }
        return 0.0;
    }

    private static double extractJoulesPerMbFromFuelObject(Object fuelObj) {
        try {
            Method mDensity = fuelObj.getClass().getMethod("energyDensity");
            Object val = mDensity.invoke(fuelObj);
            if (val instanceof Number n && n.doubleValue() > 0.0) {
                return n.doubleValue();
            }
        } catch (Throwable ignored) {
        }
        try {
            Method mDensity = fuelObj.getClass().getMethod("getEnergyDensity");
            Object val = mDensity.invoke(fuelObj);
            if (val instanceof Number n && n.doubleValue() > 0.0) {
                return n.doubleValue();
            }
        } catch (Throwable ignored) {
        }
        try {
            long energyPerTick = 0L;
            int burnTicks = 1;
            for (String mName : new String[]{"energyPerTick", "getEnergyPerTick"}) {
                try {
                    Object v = fuelObj.getClass().getMethod(mName).invoke(fuelObj);
                    if (v instanceof Number n) {
                        energyPerTick = n.longValue();
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            for (String mName : new String[]{"burnTicks", "getBurnTicks"}) {
                try {
                    Object v = fuelObj.getClass().getMethod(mName).invoke(fuelObj);
                    if (v instanceof Number n) {
                        burnTicks = Math.max(1, n.intValue());
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (energyPerTick > 0L) {
                return (double) energyPerTick * (double) burnTicks;
            }
        } catch (Throwable ignored) {
        }
        return 0.0;
    }

    private boolean isAcceptedFuelStack(@Nullable Object stack) {
        if (isEmpty(stack)) {
            return false;
        }
        if (spireFuelMode) {
            ResourceLocation id = extractChemicalId(stack);
            if (com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.isExclusiveChemicalFuel(id)) {
                return true;
            }
        }
        return getChemicalFuelBurnTicksPerMb(stack) > 0.0;
    }

    public static double getGeneratorChemicalBurnTicksPerMb(IPhasorChemicalHandler handler, int tank) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || !isValidIndex(tank)) {
            return 0.0;
        }
        return getChemicalFuelBurnTicksPerMb(compat.tanks[tank]);
    }

    public static long drainChemical(IPhasorChemicalHandler handler, int tank, long maxDrain) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat)
                || !isValidIndex(tank) || maxDrain <= 0L) {
            return 0L;
        }
        Object existing = compat.tanks[tank];
        if (isEmpty(existing)) {
            return 0L;
        }
        long amt = getAmount(existing);
        long toDrain = Math.min(amt, maxDrain);
        if (toDrain <= 0L) {
            return 0L;
        }
        shrink(existing, toDrain);
        if (isEmpty(existing)) {
            compat.tanks[tank] = emptyStack();
        }
        compat.onChanged.run();
        return toDrain;
    }

    private Object extractChemical(int tank, long amount, boolean execute) {
        if ((tank != OUTPUT_TANK && tank != OUTPUT_TANK_2) || amount <= 0L || isEmpty(tanks[tank])) {
            return emptyStack();
        }
        Object existing = tanks[tank];
        long toExtract = Math.min(amount, getAmount(existing));
        Object extracted = copyWithAmount(existing, toExtract);
        if (execute) {
            shrink(existing, toExtract);
            if (isEmpty(existing)) {
                tanks[tank] = emptyStack();
            }
            onChanged.run();
        }
        return extracted;
    }

    private Object extractChemicalAny(long amount, boolean execute) {
        Object res = extractChemical(OUTPUT_TANK, amount, execute);
        if (!isEmpty(res)) {
            return res;
        }
        return extractChemical(OUTPUT_TANK_2, amount, execute);
    }

    private Object extractChemicalMatching(@Nullable Object requested, boolean execute) {
        if (isEmpty(requested)) {
            return emptyStack();
        }
        long reqAmt = getAmount(requested);
        if (!isEmpty(tanks[OUTPUT_TANK]) && isSameChemical(tanks[OUTPUT_TANK], requested)) {
            return extractChemical(OUTPUT_TANK, reqAmt, execute);
        }
        if (!isEmpty(tanks[OUTPUT_TANK_2]) && isSameChemical(tanks[OUTPUT_TANK_2], requested)) {
            return extractChemical(OUTPUT_TANK_2, reqAmt, execute);
        }
        return emptyStack();
    }

    private static boolean isValidIndex(int tank) {
        return tank >= 0 && tank < TANK_COUNT;
    }

    // ==================== Internal Recipe Helpers ====================

    public Object getInputChemical() {
        return tanks[INPUT_TANK];
    }

    public Object getInputChemical(int idx) {
        return (idx == 0) ? tanks[INPUT_TANK] : (idx == 1 ? tanks[INPUT_TANK_2] : emptyStack());
    }

    public long drainInputChemical(long amount, boolean execute) {
        return drainInputChemical(0, amount, execute);
    }

    public long drainInputChemical(int idx, long amount, boolean execute) {
        int tank = (idx == 1) ? INPUT_TANK_2 : INPUT_TANK;
        if (amount <= 0L || isEmpty(tanks[tank])) {
            return 0L;
        }
        long drained = Math.min(amount, getAmount(tanks[tank]));
        if (execute && drained > 0L) {
            shrink(tanks[tank], drained);
            if (isEmpty(tanks[tank])) {
                tanks[tank] = emptyStack();
            }
            onChanged.run();
        }
        return drained;
    }

    public boolean canFitOutputChemical(@Nullable Object stack) {
        return canFitOutputChemicals(stack, emptyStack());
    }

    public boolean canFitOutputChemicals(@Nullable Object first, @Nullable Object second) {
        Object sim0 = copy(tanks[OUTPUT_TANK]);
        Object sim1 = copy(tanks[OUTPUT_TANK_2]);
        Object[] toPlace = {first, second};
        for (Object s : toPlace) {
            if (isEmpty(s)) {
                continue;
            }
            long sAmt = getAmount(s);
            if (!isEmpty(sim0) && isSameChemical(sim0, s)) {
                if (getAmount(sim0) + sAmt > capacity) {
                    return false;
                }
                grow(sim0, sAmt);
            } else if (!isEmpty(sim1) && isSameChemical(sim1, s)) {
                if (getAmount(sim1) + sAmt > capacity) {
                    return false;
                }
                grow(sim1, sAmt);
            } else if (isEmpty(sim0)) {
                if (sAmt > capacity) {
                    return false;
                }
                sim0 = copy(s);
            } else if (isEmpty(sim1)) {
                if (sAmt > capacity) {
                    return false;
                }
                sim1 = copy(s);
            } else {
                return false;
            }
        }
        return true;
    }

    public void fillOutputChemical(@Nullable Object stack) {
        fillOutputChemicals(stack, emptyStack());
    }

    public void fillOutputChemicals(@Nullable Object first, @Nullable Object second) {
        Object[] toPlace = {first, second};
        boolean changed = false;
        for (Object s : toPlace) {
            if (isEmpty(s)) {
                continue;
            }
            long sAmt = getAmount(s);
            if (!isEmpty(tanks[OUTPUT_TANK]) && isSameChemical(tanks[OUTPUT_TANK], s)) {
                setAmount(tanks[OUTPUT_TANK], Math.min(capacity, getAmount(tanks[OUTPUT_TANK]) + sAmt));
                changed = true;
            } else if (!isEmpty(tanks[OUTPUT_TANK_2]) && isSameChemical(tanks[OUTPUT_TANK_2], s)) {
                setAmount(tanks[OUTPUT_TANK_2], Math.min(capacity, getAmount(tanks[OUTPUT_TANK_2]) + sAmt));
                changed = true;
            } else if (isEmpty(tanks[OUTPUT_TANK])) {
                tanks[OUTPUT_TANK] = copyWithAmount(s, Math.min(capacity, sAmt));
                changed = true;
            } else if (isEmpty(tanks[OUTPUT_TANK_2])) {
                tanks[OUTPUT_TANK_2] = copyWithAmount(s, Math.min(capacity, sAmt));
                changed = true;
            }
        }
        if (changed) {
            onChanged.run();
        }
    }

    /**
     * Fills a Mekanism chemical container item (non-bucket, non-glass-bottle) from tank 0 (INPUT_TANK).
     * Parallel Card scales the per-cycle transfer volume (1,000 mB * maxParallel).
     * If the container becomes completely full (or stack count > 1), it moves to output;
     * otherwise a single partially filled container remains in the input slot until full.
     */
    public static Optional<MachineDynamicMatch> matchChemicalContainerBottling(
            ItemStackHandler inputItems,
            IPhasorChemicalHandler handler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!MekReflect.AVAILABLE || MekReflect.ITEM_CHEMICAL_CAPABILITY == null || !(handler instanceof PhasorChemicalCompat chem)) {
            return Optional.empty();
        }
        Object inChem = chem.getInputChemical();
        if (isEmpty(inChem)) {
            return Optional.empty();
        }
        long maxTransferPerCycle = 1000L * Math.max(1, maxParallel);
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE)) {
                continue;
            }
            try {
                ItemStack singleCopy = stack.copyWithCount(1);
                Object itemCap = singleCopy.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                if (itemCap == null) {
                    continue;
                }
                long attemptAmt = Math.min(getAmount(inChem), maxTransferPerCycle);
                Object remObj = MekReflect.HANDLER_INSERT_STACK.invoke(itemCap, copyWithAmount(inChem, attemptAmt), MekReflect.ACTION_EXECUTE);
                long filled = attemptAmt - getAmount(remObj);
                if (filled <= 0L) {
                    continue;
                }
                Object probeRem = MekReflect.HANDLER_INSERT_STACK.invoke(itemCap, copyWithAmount(inChem, 1L), MekReflect.ACTION_SIMULATE);
                boolean isFull = !isEmpty(probeRem);
                boolean moveToOutput = isFull || stack.getCount() > 1;
                if (moveToOutput && !sink.canFit(List.of(singleCopy), Optional.empty())) {
                    continue;
                }
                final int targetSlot = slot;
                final long finalCap = maxTransferPerCycle;
                double energy = SakuraBottlingRecipeHelper.BOTTLING_ENERGY * Math.max(1.0, Math.ceil(filled / 1000.0));
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        SakuraBottlingRecipeHelper.BOTTLING_TICKS,
                        1,
                        () -> {
                            try {
                                ItemStack cur = inputItems.getStackInSlot(targetSlot);
                                Object avail = chem.getInputChemical();
                                if (cur.isEmpty() || isEmpty(avail)) {
                                    return;
                                }
                                ItemStack execCopy = cur.copyWithCount(1);
                                Object execCap = execCopy.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                                if (execCap == null) {
                                    return;
                                }
                                long execAttempt = Math.min(getAmount(avail), finalCap);
                                Object execRem = MekReflect.HANDLER_INSERT_STACK.invoke(execCap, copyWithAmount(avail, execAttempt), MekReflect.ACTION_EXECUTE);
                                long actualFilled = execAttempt - getAmount(execRem);
                                if (actualFilled <= 0L) {
                                    return;
                                }
                                chem.drainInputChemical(actualFilled, true);
                                Object postProbe = MekReflect.HANDLER_INSERT_STACK.invoke(execCap, copyWithAmount(avail, 1L), MekReflect.ACTION_SIMULATE);
                                boolean nowFull = !isEmpty(postProbe);
                                if (nowFull || cur.getCount() > 1) {
                                    inputItems.extractItem(targetSlot, 1, false);
                                    sink.deliver(List.of(execCopy), Optional.empty());
                                } else {
                                    inputItems.setStackInSlot(targetSlot, execCopy);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                ));
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Drains Mekanism chemical container items into the machine's chemical output tank
     * for {@code SAKURA_VACUUM_STATION}. Parallel Card scales max transfer per cycle.
     */
    public static Optional<MachineDynamicMatch> matchChemicalContainerVacuum(
            ItemStackHandler inputItems,
            IPhasorChemicalHandler handler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!MekReflect.AVAILABLE || MekReflect.ITEM_CHEMICAL_CAPABILITY == null || !(handler instanceof PhasorChemicalCompat chem)) {
            return Optional.empty();
        }
        long space = chem.capacity - getAmount(chem.tanks[OUTPUT_TANK]);
        if (space <= 0L) {
            return Optional.empty();
        }
        long maxTransferPerCycle = 1000L * Math.max(1, maxParallel);
        long attemptCap = Math.min(space, maxTransferPerCycle);
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE)) {
                continue;
            }
            try {
                ItemStack singleCopy = stack.copyWithCount(1);
                Object itemCap = singleCopy.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                if (itemCap == null) {
                    continue;
                }
                Object simExtracted = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, attemptCap, MekReflect.ACTION_SIMULATE);
                long drained = getAmount(simExtracted);
                if (drained <= 0L) {
                    continue;
                }
                if (!isEmpty(chem.tanks[OUTPUT_TANK]) && !isSameChemical(chem.tanks[OUTPUT_TANK], simExtracted)) {
                    continue;
                }
                // Execute on probe copy to inspect remaining chemical & container state
                Object execProbe = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, attemptCap, MekReflect.ACTION_EXECUTE);
                long probeDrained = getAmount(execProbe);
                if (probeDrained <= 0L) {
                    continue;
                }
                Object postProbe = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, 1L, MekReflect.ACTION_SIMULATE);
                boolean isEmptyNow = isEmpty(postProbe);
                boolean moveToOutput = isEmptyNow || stack.getCount() > 1;
                if (moveToOutput && !sink.canFit(List.of(singleCopy), Optional.empty())) {
                    continue;
                }
                final int targetSlot = slot;
                final long finalCap = maxTransferPerCycle;
                double energy = com.sakurarina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.VACUUM_ENERGY
                        * Math.max(1.0, Math.ceil(probeDrained / 1000.0));
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        com.sakurarina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.VACUUM_TICKS,
                        1,
                        () -> {
                            try {
                                ItemStack cur = inputItems.getStackInSlot(targetSlot);
                                long curSpace = chem.capacity - getAmount(chem.tanks[OUTPUT_TANK]);
                                if (cur.isEmpty() || curSpace <= 0L) {
                                    return;
                                }
                                ItemStack execCopy = cur.copyWithCount(1);
                                Object execCap = execCopy.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                                if (execCap == null) {
                                    return;
                                }
                                long execAttempt = Math.min(curSpace, finalCap);
                                Object sim = MekReflect.HANDLER_EXTRACT_LONG.invoke(execCap, execAttempt, MekReflect.ACTION_SIMULATE);
                                if (isEmpty(sim) || (!isEmpty(chem.tanks[OUTPUT_TANK]) && !isSameChemical(chem.tanks[OUTPUT_TANK], sim))) {
                                    return;
                                }
                                Object actual = MekReflect.HANDLER_EXTRACT_LONG.invoke(execCap, execAttempt, MekReflect.ACTION_EXECUTE);
                                long moved = getAmount(actual);
                                if (moved <= 0L) {
                                    return;
                                }
                                if (isEmpty(chem.tanks[OUTPUT_TANK])) {
                                    chem.tanks[OUTPUT_TANK] = copyWithAmount(actual, moved);
                                } else {
                                    setAmount(chem.tanks[OUTPUT_TANK], getAmount(chem.tanks[OUTPUT_TANK]) + moved);
                                }
                                chem.onChanged.run();
                                Object remCheck = MekReflect.HANDLER_EXTRACT_LONG.invoke(execCap, 1L, MekReflect.ACTION_SIMULATE);
                                boolean nowEmpty = isEmpty(remCheck);
                                if (nowEmpty || cur.getCount() > 1) {
                                    inputItems.extractItem(targetSlot, 1, false);
                                    sink.deliver(List.of(execCopy), Optional.empty());
                                } else {
                                    inputItems.setStackInSlot(targetSlot, execCopy);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                ));
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Handles direct GUI click on a chemical tank with a carried Mekanism chemical container item.
     * - Left-click (isExtract = false): insert from item into tank (rejected on output tanks).
     * - Right-click (isExtract = true): extract from tank into item.
     * - Normal click: up to 1,000 mB; Shift-click: as much as possible.
     */
    public static void interactChemicalTankWithCarriedItem(
            IPhasorChemicalHandler handler,
            int tankIndex,
            boolean isOutputTank,
            boolean hasDualChemicalTanks,
            net.minecraft.server.level.ServerPlayer player,
            net.minecraft.world.inventory.AbstractContainerMenu menu,
            boolean isExtract,
            boolean isShift
    ) {
        if (!MekReflect.AVAILABLE || MekReflect.ITEM_CHEMICAL_CAPABILITY == null || !(handler instanceof PhasorChemicalCompat chem)) {
            return;
        }
        if (isOutputTank && !isExtract) {
            return;
        }
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return;
        }
        try {
            if (!isExtract) {
                // Insert from carried chemical container -> machine chemical tank
                long maxTransfer = isShift ? Long.MAX_VALUE : 1000L;
                int maxItems = isShift ? carried.getCount() : 1;
                int otherInputTank = (tankIndex == INPUT_TANK) ? INPUT_TANK_2 : INPUT_TANK;
                boolean changed = false;

                for (int i = 0; i < maxItems && !carried.isEmpty(); i++) {
                    long space = chem.capacity - getAmount(chem.tanks[tankIndex]);
                    if (space <= 0L) {
                        break;
                    }
                    ItemStack single = carried.copyWithCount(1);
                    Object itemCap = single.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                    if (itemCap == null) {
                        break;
                    }
                    long reqAmt = Math.min(space, maxTransfer);
                    Object simExtracted = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, reqAmt, MekReflect.ACTION_SIMULATE);
                    if (isEmpty(simExtracted)) {
                        break;
                    }
                    // Must match existing chemical in target tank (if non-empty)
                    if (!isEmpty(chem.tanks[tankIndex]) && !isSameChemical(chem.tanks[tankIndex], simExtracted)) {
                        break;
                    }
                    // Anti-duplicate across dual input tanks on Sakura Phasor
                    if (hasDualChemicalTanks && !isEmpty(chem.tanks[otherInputTank])
                            && isSameChemical(chem.tanks[otherInputTank], simExtracted)) {
                        break;
                    }
                    Object actualExtracted = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, reqAmt, MekReflect.ACTION_EXECUTE);
                    long moved = getAmount(actualExtracted);
                    if (moved <= 0L) {
                        break;
                    }
                    if (isEmpty(chem.tanks[tankIndex])) {
                        chem.tanks[tankIndex] = copyWithAmount(actualExtracted, moved);
                    } else {
                        setAmount(chem.tanks[tankIndex], getAmount(chem.tanks[tankIndex]) + moved);
                    }
                    changed = true;
                    if (carried.getCount() == 1) {
                        menu.setCarried(single);
                        carried = single;
                        break;
                    } else {
                        carried.shrink(1);
                        if (carried.isEmpty()) {
                            menu.setCarried(single);
                        } else {
                            player.getInventory().placeItemBackInInventory(single);
                        }
                    }
                }
                if (changed) {
                    chem.onChanged.run();
                }
            } else {
                // Extract from machine chemical tank -> carried chemical container
                Object avail = chem.tanks[tankIndex];
                if (isEmpty(avail)) {
                    return;
                }
                long maxTransfer = isShift ? Long.MAX_VALUE : 1000L;
                int maxItems = isShift ? carried.getCount() : 1;
                boolean changed = false;

                for (int i = 0; i < maxItems && !carried.isEmpty(); i++) {
                    avail = chem.tanks[tankIndex];
                    long availAmt = getAmount(avail);
                    if (availAmt <= 0L) {
                        break;
                    }
                    ItemStack single = carried.copyWithCount(1);
                    Object itemCap = single.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
                    if (itemCap == null) {
                        break;
                    }
                    long attempt = Math.min(availAmt, maxTransfer);
                    Object remObj = MekReflect.HANDLER_INSERT_STACK.invoke(itemCap, copyWithAmount(avail, attempt), MekReflect.ACTION_EXECUTE);
                    long filled = attempt - getAmount(remObj);
                    if (filled <= 0L) {
                        break;
                    }
                    long newAmt = availAmt - filled;
                    if (newAmt <= 0L) {
                        chem.tanks[tankIndex] = MekReflect.EMPTY_STACK;
                    } else {
                        setAmount(chem.tanks[tankIndex], newAmt);
                    }
                    changed = true;
                    if (carried.getCount() == 1) {
                        menu.setCarried(single);
                        carried = single;
                        break;
                    } else {
                        carried.shrink(1);
                        if (carried.isEmpty()) {
                            menu.setCarried(single);
                        } else {
                            player.getInventory().placeItemBackInInventory(single);
                        }
                    }
                }
                if (changed) {
                    chem.onChanged.run();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Extracts the registry ID ({@link ResourceLocation}) of the first non-empty chemical
     * stored inside an item container via Mekanism's {@code IChemicalHandler} item capability.
     */
    @Nullable
    public static ResourceLocation getContainedChemicalId(ItemStack stack) {
        if (!MekReflect.AVAILABLE || stack.isEmpty() || MekReflect.ITEM_CHEMICAL_CAPABILITY == null) {
            return null;
        }
        try {
            Object itemCap = stack.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
            if (itemCap == null) {
                return null;
            }
            Method getTanks = MekReflect.I_CHEM_HANDLER_CLASS.getMethod("getChemicalTanks");
            Method getInTank = MekReflect.I_CHEM_HANDLER_CLASS.getMethod("getChemicalInTank", int.class);
            int tanks = ((Number) getTanks.invoke(itemCap)).intValue();
            for (int i = 0; i < tanks; i++) {
                Object chemStack = getInTank.invoke(itemCap, i);
                if (!isEmpty(chemStack)) {
                    ResourceLocation id = extractChemicalId(chemStack);
                    if (id != null) {
                        return id;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static long getContainedChemicalAmount(ItemStack stack) {
        if (!MekReflect.AVAILABLE || stack.isEmpty() || MekReflect.ITEM_CHEMICAL_CAPABILITY == null) {
            return 0L;
        }
        try {
            Object itemCap = stack.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
            if (itemCap == null) {
                return 0L;
            }
            Method getTanks = MekReflect.I_CHEM_HANDLER_CLASS.getMethod("getChemicalTanks");
            Method getInTank = MekReflect.I_CHEM_HANDLER_CLASS.getMethod("getChemicalInTank", int.class);
            int tanks = ((Number) getTanks.invoke(itemCap)).intValue();
            for (int i = 0; i < tanks; i++) {
                Object chemStack = getInTank.invoke(itemCap, i);
                if (!isEmpty(chemStack)) {
                    return getAmount(chemStack);
                }
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    public static long[] drainFromChemicalContainerItem(ItemStack singleCopy, long amount, boolean execute) {
        if (!MekReflect.AVAILABLE || singleCopy.isEmpty() || amount <= 0L || MekReflect.ITEM_CHEMICAL_CAPABILITY == null) {
            return new long[]{0L, 0L};
        }
        try {
            Object itemCap = singleCopy.getCapability(MekReflect.ITEM_CHEMICAL_CAPABILITY);
            if (itemCap == null) {
                return new long[]{0L, 0L};
            }
            Object act = execute ? MekReflect.ACTION_EXECUTE : MekReflect.ACTION_SIMULATE;
            Object extracted = MekReflect.HANDLER_EXTRACT_LONG.invoke(itemCap, amount, act);
            long drained = getAmount(extracted);
            long remaining = getContainedChemicalAmount(singleCopy);
            if (!execute) {
                remaining = Math.max(0L, remaining - drained);
            }
            return new long[]{drained, remaining};
        } catch (Throwable ignored) {
        }
        return new long[]{0L, 0L};
    }

    @Nullable
    public static ResourceLocation extractChemicalId(@Nullable Object chemStack) {
        if (!MekReflect.AVAILABLE || isEmpty(chemStack)) {
            return null;
        }
        try {
            Method m = chemStack.getClass().getMethod("getTypeRegistryName");
            Object res = m.invoke(chemStack);
            if (res instanceof ResourceLocation rl) {
                return rl;
            }
        } catch (Throwable ignored) {
        }
        try {
            Object holderObj = chemStack.getClass().getMethod("getChemicalHolder").invoke(chemStack);
            if (holderObj instanceof Holder<?> holder) {
                return holder.unwrapKey().map(k -> k.location()).orElse(null);
            }
        } catch (Throwable ignored) {
        }
        try {
            Object chem = getChemical(chemStack);
            if (chem != null) {
                Object res = chem.getClass().getMethod("getRegistryName").invoke(chem);
                if (res instanceof ResourceLocation rl) {
                    return rl;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    public static Object createChemicalStackById(ResourceLocation id, long amount) {
        if (!MekReflect.AVAILABLE || id == null || amount <= 0L) {
            return null;
        }
        try {
            Class<?> apiCls = Class.forName("mekanism.api.MekanismAPI");
            Object registry = apiCls.getField("CHEMICAL_REGISTRY").get(null);
            if (registry instanceof net.minecraft.core.Registry<?> reg) {
                var holderOpt = reg.getHolder(id);
                if (holderOpt.isPresent() && MekReflect.CHEM_STACK_HOLDER_CTOR != null) {
                    return MekReflect.CHEM_STACK_HOLDER_CTOR.newInstance(holderOpt.get(), amount);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    public static ResourceLocation getChemicalId(IPhasorChemicalHandler handler, int tank) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || !isValidIndex(tank)) {
            return null;
        }
        Object stack = compat.tanks[tank];
        return isEmpty(stack) ? null : extractChemicalId(stack);
    }

    public static boolean isAllowedChemicalFuelId(ResourceLocation id) {
        Object probe = createChemicalStackById(id, 1L);
        return probe != null && getChemicalFuelBurnTicksPerMb(probe) > 0.0;
    }

    public static boolean isAllowedSpireChemicalFuelId(ResourceLocation id) {
        Object probe = createChemicalStackById(id, 1L);
        if (probe == null) {
            return false;
        }
        return com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.isExclusiveChemicalFuel(id)
                || (com.sakurarina.sakuramemorial.config.SakuraServerConfig.isSpireInheritBasicGeneratorFuels()
                        && getChemicalFuelBurnTicksPerMb(probe) > 0.0);
    }

    @Nullable
    public static Component getChemicalDisplayNameById(ResourceLocation id) {
        Object probe = createChemicalStackById(id, 1L);
        if (probe == null || MekReflect.GET_TEXT_COMPONENT == null) {
            return null;
        }
        try {
            return (Component) MekReflect.GET_TEXT_COMPONENT.invoke(probe);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isRegisteredChemical(ResourceLocation id) {
        return createChemicalStackById(id, 1L) != null;
    }

    @Nullable
    public static com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec extractChemicalSpec(@Nullable Object maybeStack) {
        if (!MekReflect.AVAILABLE || maybeStack == null || !MekReflect.CHEM_STACK_CLASS.isInstance(maybeStack)) {
            return null;
        }
        if (isEmpty(maybeStack)) {
            return null;
        }
        ResourceLocation id = extractChemicalId(maybeStack);
        long amt = getAmount(maybeStack);
        if (id == null || amt <= 0L) {
            return null;
        }
        return new com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec(id, amt);
    }

    @Nullable
    public static AEKey createAeKeyById(ResourceLocation id) {
        Object stack = createChemicalStackById(id, 1L);
        return stack == null ? null : createAppMekKey(stack);
    }

    public static long getInputChemicalAmountById(IPhasorChemicalHandler handler, ResourceLocation id, boolean dualTanks) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || id == null) {
            return 0L;
        }
        long total = 0L;
        int maxTank = dualTanks ? INPUT_TANK_2 : INPUT_TANK;
        for (int t = INPUT_TANK; t <= maxTank; t++) {
            Object st = compat.tanks[t];
            if (!isEmpty(st) && id.equals(extractChemicalId(st))) {
                total += getAmount(st);
            }
        }
        return total;
    }

    public static long drainInputChemicalById(IPhasorChemicalHandler handler, ResourceLocation id, long amount, boolean dualTanks) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || id == null || amount <= 0L) {
            return 0L;
        }
        long remaining = amount;
        boolean changed = false;
        int maxTank = dualTanks ? INPUT_TANK_2 : INPUT_TANK;
        for (int t = INPUT_TANK; t <= maxTank && remaining > 0L; t++) {
            Object st = compat.tanks[t];
            if (!isEmpty(st) && id.equals(extractChemicalId(st))) {
                long take = Math.min(remaining, getAmount(st));
                if (take > 0L) {
                    shrink(st, take);
                    if (isEmpty(st)) {
                        compat.tanks[t] = emptyStack();
                    }
                    remaining -= take;
                    changed = true;
                }
            }
        }
        if (changed) {
            compat.onChanged.run();
        }
        return amount - remaining;
    }

    public static boolean canFitOutputChemicalById(IPhasorChemicalHandler handler, ResourceLocation id, long amount, boolean dualTanks) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || id == null || amount <= 0L) {
            return false;
        }
        Object stack = createChemicalStackById(id, amount);
        if (isEmpty(stack)) {
            return false;
        }
        if (dualTanks) {
            return compat.canFitOutputChemical(stack);
        }
        Object existing = compat.tanks[OUTPUT_TANK];
        if (isEmpty(existing)) {
            return amount <= compat.capacity;
        }
        return isSameChemical(existing, stack) && getAmount(existing) + amount <= compat.capacity;
    }

    public static long fillOutputChemicalById(IPhasorChemicalHandler handler, ResourceLocation id, long amount, boolean dualTanks) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat) || id == null || amount <= 0L) {
            return 0L;
        }
        Object stack = createChemicalStackById(id, amount);
        if (isEmpty(stack)) {
            return 0L;
        }
        int maxTank = dualTanks ? OUTPUT_TANK_2 : OUTPUT_TANK;
        long remaining = amount;
        boolean changed = false;
        for (int t = OUTPUT_TANK; t <= maxTank && remaining > 0L; t++) {
            Object existing = compat.tanks[t];
            if (!isEmpty(existing) && isSameChemical(existing, stack)) {
                long space = Math.max(0L, compat.capacity - getAmount(existing));
                long add = Math.min(space, remaining);
                if (add > 0L) {
                    grow(existing, add);
                    remaining -= add;
                    changed = true;
                }
            }
        }
        for (int t = OUTPUT_TANK; t <= maxTank && remaining > 0L; t++) {
            if (isEmpty(compat.tanks[t])) {
                long add = Math.min(compat.capacity, remaining);
                if (add > 0L) {
                    compat.tanks[t] = copyWithAmount(stack, add);
                    remaining -= add;
                    changed = true;
                }
            }
        }
        if (changed) {
            compat.onChanged.run();
        }
        return amount - remaining;
    }

    public static long pullChemicalFuelFromAe(
            IPhasorChemicalHandler handler,
            int tank,
            ResourceLocation chemicalId,
            long maxAmount,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat)
                || !isValidIndex(tank) || chemicalId == null || maxAmount <= 0L) {
            return 0L;
        }
        Object cur = compat.tanks[tank];
        long curAmt = isEmpty(cur) ? 0L : getAmount(cur);
        if (!isEmpty(cur)) {
            ResourceLocation curId = extractChemicalId(cur);
            if (curId == null || !curId.equals(chemicalId)) {
                return 0L;
            }
        }
        long space = Math.max(0L, compat.capacity - curAmt);
        long want = Math.min(space, maxAmount);
        if (want <= 0L) {
            return 0L;
        }
        Object stack = createChemicalStackById(chemicalId, want);
        if (stack == null || !compat.isAcceptedFuelStack(stack)) {
            return 0L;
        }
        AEKey key = createAppMekKey(stack);
        if (key == null) {
            return 0L;
        }
        long sim = storage.extract(key, want, Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return 0L;
        }
        long extracted = storage.extract(key, sim, Actionable.MODULATE, actionSource);
        if (extracted <= 0L) {
            return 0L;
        }
        if (isEmpty(cur)) {
            compat.tanks[tank] = copyWithAmount(stack, extracted);
        } else {
            compat.tanks[tank] = copyWithAmount(cur, curAmt + extracted);
        }
        compat.onChanged.run();
        return extracted;
    }

    public static long pullChemicalFromAe(
            IPhasorChemicalHandler handler,
            int tank,
            ResourceLocation chemicalId,
            long maxAmount,
            MEStorage storage,
            IActionSource actionSource
    ) {
        if (!MekReflect.AVAILABLE || !(handler instanceof PhasorChemicalCompat compat)
                || !isValidIndex(tank) || chemicalId == null || maxAmount <= 0L) {
            return 0L;
        }
        Object cur = compat.tanks[tank];
        long curAmt = isEmpty(cur) ? 0L : getAmount(cur);
        if (!isEmpty(cur)) {
            ResourceLocation curId = extractChemicalId(cur);
            if (curId == null || !curId.equals(chemicalId)) {
                return 0L;
            }
        }
        long space = Math.max(0L, compat.capacity - curAmt);
        long want = Math.min(space, maxAmount);
        if (want <= 0L) {
            return 0L;
        }
        Object stack = createChemicalStackById(chemicalId, want);
        if (stack == null || !compat.isValid(tank, stack)) {
            return 0L;
        }
        AEKey key = createAppMekKey(stack);
        if (key == null) {
            return 0L;
        }
        long sim = storage.extract(key, want, Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return 0L;
        }
        long extracted = storage.extract(key, sim, Actionable.MODULATE, actionSource);
        if (extracted <= 0L) {
            return 0L;
        }
        if (isEmpty(cur)) {
            compat.tanks[tank] = copyWithAmount(stack, extracted);
        } else {
            compat.tanks[tank] = copyWithAmount(cur, curAmt + extracted);
        }
        compat.onChanged.run();
        return extracted;
    }

    public static int getChemicalTintById(ResourceLocation id) {
        Object probe = createChemicalStackById(id, 1L);
        if (probe == null || MekReflect.GET_COLOR_REP == null) {
            return 0xFFB86CFF;
        }
        try {
            int rgb = ((Number) MekReflect.GET_COLOR_REP.invoke(probe)).intValue();
            return 0xFF000000 | (rgb & 0x00FFFFFF);
        } catch (Throwable ignored) {
            return 0xFFB86CFF;
        }
    }
}
