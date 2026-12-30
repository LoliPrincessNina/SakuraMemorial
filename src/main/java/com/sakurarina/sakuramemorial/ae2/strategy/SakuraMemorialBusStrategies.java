package com.sakurarina.sakuramemorial.ae2.strategy;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import appeng.api.AECapabilities;
import net.minecraft.network.chat.Component;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import com.sakurarina.sakuramemorial.compat.external.ArsNouveauRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Unified AE2 {@link StackImportStrategy} and {@link StackExportStrategy} for
 * {@link SakuraMemorialKeyType}.
 * <p>
 * Registered unconditionally so that {@code StackWorldBehaviors.withImportStrategy()} and
 * {@code StackWorldBehaviors.withExportStrategy()} always include {@link SakuraMemorialKeyType},
 * enabling drag-and-drop and filter configuration on AE2 Import/Export Buses regardless of optional
 * compat mods.
 * <p>
 * Supported adjacent targets:
 * <ol>
 *     <li>Any block exposing {@link AECapabilities#GENERIC_INTERNAL_INV} (e.g. Sakura Dreamweaver)</li>
 *     <li>Ars Nouveau Source Jars ({@code ISourceCap} / {@code ISourceTile}) &lt;-&gt;
 *         {@link SakuraMemorialKey#GENESIS_QUINTESSENCE} (1:1; disabled when {@code arseng} is loaded)</li>
 *     <li>Forbidden &amp; Arcanus Hephaestus Forge &lt;-&gt;
 *         {@code radiant_gleam} (Aureal 1:1), {@code abyssal_dread} (Souls 10:1),
 *         {@code chrono_echo} (Experience 1:1), {@code vitality_prima} (Blood 1:1)</li>
 * </ol>
 */
public final class SakuraMemorialBusStrategies {

    private static volatile boolean registered = false;

    // Ars Nouveau reflection cache
    private static volatile boolean arsReflectionInit = false;
    private static volatile boolean arsDirectBusEnabled = false;
    @Nullable
    private static volatile BlockCapability<?, Direction> arsSourceBlockCapability = null;
    @Nullable
    private static volatile Class<?> arsISourceTileClass = null;

    // Forbidden & Arcanus reflection cache
    private static volatile boolean faReflectionInit = false;
    private static volatile boolean faLoaded = false;
    @Nullable
    private static volatile Class<?> faForgeBeClass = null;
    @Nullable
    private static volatile Method faGetEssenceManagerMethod = null;
    @Nullable
    private static volatile Method faGetEssenceMethod = null;
    @Nullable
    private static volatile Method faSetEssenceMethod = null;
    @Nullable
    private static volatile Field faMaxEssencesField = null;
    @Nullable
    private static volatile Method faEssencesDefGetMethod = null;
    private static volatile List<ForgeEssenceMapping> faMappings = List.of();

    private record ForgeEssenceMapping(SakuraMemorialKey key, Object essenceTypeEnum, long keysPerEssence) {
    }

    private SakuraMemorialBusStrategies() {
    }

    /**
     * Must be called during {@code FMLCommonSetupEvent#enqueueWork}.
     */
    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        initArsReflection();
        initFaReflection();

        StackImportStrategy.register(SakuraMemorialKeyType.INSTANCE, UnifiedImportStrategy::new);
        StackExportStrategy.register(SakuraMemorialKeyType.INSTANCE, UnifiedExportStrategy::new);
        ExternalStorageStrategy.register(SakuraMemorialKeyType.INSTANCE, UnifiedExternalStorageStrategy::new);

        SakuraMemorial.LOGGER.info(
                "[Sakura Memorial] Registered unified AE2 Import/Export Bus strategies for SakuraMemorialKeyType "
                        + "(Ars direct Source Jar={}, Hephaestus Forge={}).",
                arsDirectBusEnabled, faLoaded && faForgeBeClass != null
        );
    }

    @SuppressWarnings("unchecked")
    private static void initArsReflection() {
        if (arsReflectionInit) {
            return;
        }
        arsReflectionInit = true;
        if (!ModList.get().isLoaded(ArsNouveauRecipeCompat.MOD_ID)) {
            return;
        }
        if (ModList.get().isLoaded(ArsNouveauRecipeCompat.ARSENG_MOD_ID)) {
            SakuraMemorial.LOGGER.info(
                    "[Sakura Memorial] Ars Energistique (arseng) detected; skipping direct Source Jar bus transfer "
                            + "to prevent conflicts."
            );
            return;
        }
        arsDirectBusEnabled = true;
        try {
            Class<?> capRegistry = Class.forName("com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry");
            Field capField = capRegistry.getField("SOURCE_CAPABILITY");
            Object capObj = capField.get(null);
            if (capObj instanceof BlockCapability<?, ?> bc) {
                arsSourceBlockCapability = (BlockCapability<?, Direction>) bc;
            }
        } catch (Throwable ignored) {
        }
        try {
            arsISourceTileClass = Class.forName("com.hollingsworth.arsnouveau.api.source.ISourceTile");
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void initFaReflection() {
        if (faReflectionInit) {
            return;
        }
        faReflectionInit = true;
        if (!ModList.get().isLoaded(ForbiddenArcanusRecipeCompat.MOD_ID)) {
            return;
        }
        faLoaded = true;
        try {
            faForgeBeClass = Class.forName(
                    "com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity");
            Class<?> essenceManagerClass = Class.forName(
                    "com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceManager");
            Class<?> essenceTypeClass = Class.forName(
                    "com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType");
            Class<?> essencesDefClass = Class.forName(
                    "com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition");

            faGetEssenceManagerMethod = faForgeBeClass.getMethod("getEssenceManager");
            faGetEssenceManagerMethod.setAccessible(true);

            faGetEssenceMethod = essenceManagerClass.getMethod("getEssence", essenceTypeClass);
            faGetEssenceMethod.setAccessible(true);

            faSetEssenceMethod = essenceManagerClass.getMethod("setEssence", essenceTypeClass, int.class);
            faSetEssenceMethod.setAccessible(true);

            faMaxEssencesField = essenceManagerClass.getDeclaredField("maxEssences");
            faMaxEssencesField.setAccessible(true);

            faEssencesDefGetMethod = essencesDefClass.getMethod("get", essenceTypeClass);
            faEssencesDefGetMethod.setAccessible(true);

            Class<? extends Enum> enumCls = (Class<? extends Enum>) essenceTypeClass;
            Object aureal = Enum.valueOf(enumCls, "AUREAL");
            Object souls = Enum.valueOf(enumCls, "SOULS");
            Object experience = Enum.valueOf(enumCls, "EXPERIENCE");
            Object blood = Enum.valueOf(enumCls, "BLOOD");

            faMappings = List.of(
                    new ForgeEssenceMapping(SakuraMemorialKey.RADIANT_GLEAM, aureal, ForbiddenArcanusRecipeCompat.AUREAL_RATIO),
                    new ForgeEssenceMapping(SakuraMemorialKey.ABYSSAL_DREAD, souls, ForbiddenArcanusRecipeCompat.SOULS_RATIO),
                    new ForgeEssenceMapping(SakuraMemorialKey.CHRONO_ECHO, experience, ForbiddenArcanusRecipeCompat.EXPERIENCE_RATIO),
                    new ForgeEssenceMapping(SakuraMemorialKey.VITALITY_PRIMA, blood, ForbiddenArcanusRecipeCompat.BLOOD_RATIO)
            );
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.debug("[Sakura Memorial] Unable to initialize Hephaestus Forge bus reflection: {}", t.toString());
            faForgeBeClass = null;
            faMappings = List.of();
        }
    }

    /**
     * Explicit Import Bus filter check complying with AE2 whitelist / Inverter Card semantics:
     * <ul>
     *     <li>Empty filter (with or without Inverter Card): allowed</li>
     *     <li>Non-empty filter, no Inverter Card: allowed iff {@code key} is listed</li>
     *     <li>Non-empty filter, Inverter Card installed: allowed iff {@code key} is NOT listed</li>
     * </ul>
     */
    private static boolean isAllowedByImportFilter(StackTransferContext context, AEKey key) {
        if (!context.isKeyTypeEnabled(key.getType())) {
            return false;
        }
        var filter = context.getFilter();
        if (filter.isEmpty()) {
            return true;
        }
        boolean listed = filter.isListed(key);
        return context.isInverted() ? !listed : listed;
    }

    // ==================== Unified Import Strategy ====================

    private static final class UnifiedImportStrategy implements StackImportStrategy {
        private final ServerLevel level;
        private final BlockPos fromPos;
        private final Direction fromSide;

        UnifiedImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
            this.level = level;
            this.fromPos = fromPos;
            this.fromSide = fromSide;
        }

        @Override
        public boolean transfer(StackTransferContext context) {
            if (!context.isKeyTypeEnabled(SakuraMemorialKeyType.INSTANCE) || !context.hasOperationsLeft()) {
                return false;
            }
            boolean didWork = false;

            // 1. GenericInternalInventory (e.g. Sakura Dreamweaver, AE2 Interfaces)
            GenericInternalInventory genericInv = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, fromPos, fromSide);
            if (genericInv != null) {
                didWork |= transferFromGenericInv(context, genericInv);
            }

            // 2. Ars Nouveau Source Jar -> genesis_quintessence (1:1, only when arseng is absent)
            if (arsDirectBusEnabled && context.hasOperationsLeft()
                    && isAllowedByImportFilter(context, SakuraMemorialKey.GENESIS_QUINTESSENCE)) {
                didWork |= transferFromArsSource(context);
            }

            // 3. Forbidden & Arcanus Hephaestus Forge -> 4 essence AEKeys
            if (faForgeBeClass != null && !faMappings.isEmpty() && context.hasOperationsLeft()) {
                BlockEntity be = level.getBlockEntity(fromPos);
                if (be != null && faForgeBeClass.isInstance(be)) {
                    didWork |= transferFromHephaestusForge(context, be);
                }
            }

            return didWork;
        }

        private boolean transferFromGenericInv(StackTransferContext context, GenericInternalInventory inv) {
            boolean didWork = false;
            MEStorage storage = context.getInternalStorage().getInventory();
            int amountPerOp = SakuraMemorialKeyType.INSTANCE.getAmountPerOperation();

            for (int slot = 0; slot < inv.size() && context.hasOperationsLeft(); slot++) {
                AEKey key = inv.getKey(slot);
                long available = inv.getAmount(slot);
                if (!(key instanceof SakuraMemorialKey) || available <= 0L) {
                    continue;
                }
                if (!isAllowedByImportFilter(context, key)) {
                    continue;
                }
                long maxTransfer = (long) context.getOperationsRemaining() * amountPerOp;
                if (maxTransfer <= 0L) {
                    break;
                }
                long candidate = Math.min(available, maxTransfer);
                long simExtract = inv.extract(slot, key, candidate, Actionable.SIMULATE);
                if (simExtract <= 0L) {
                    continue;
                }
                long simInsert = storage.insert(key, simExtract, Actionable.SIMULATE, context.getActionSource());
                if (simInsert <= 0L) {
                    continue;
                }
                long extracted = inv.extract(slot, key, simInsert, Actionable.MODULATE);
                if (extracted <= 0L) {
                    continue;
                }
                long inserted = storage.insert(key, extracted, Actionable.MODULATE, context.getActionSource());
                if (inserted < extracted) {
                    inv.insert(slot, key, extracted - inserted, Actionable.MODULATE);
                }
                if (inserted > 0L) {
                    long opsUsed = Math.max(1L, inserted / amountPerOp);
                    context.reduceOperationsRemaining(opsUsed);
                    didWork = true;
                }
            }
            return didWork;
        }

        private boolean transferFromArsSource(StackTransferContext context) {
            long maxTransfer = (long) context.getOperationsRemaining() * SakuraMemorialKeyType.INSTANCE.getAmountPerOperation();
            if (maxTransfer <= 0L) {
                return false;
            }
            if (arsSourceBlockCapability != null) {
                Object cap = level.getCapability(arsSourceBlockCapability, fromPos, fromSide);
                if (cap != null) {
                    return transferFromArsSourceCap(context, cap, maxTransfer);
                }
            }
            BlockEntity be = level.getBlockEntity(fromPos);
            if (be != null && arsISourceTileClass != null && arsISourceTileClass.isInstance(be)) {
                return transferFromArsSourceTile(context, be, maxTransfer);
            }
            return false;
        }

        private boolean transferFromArsSourceCap(StackTransferContext context, Object cap, long maxTransfer) {
            try {
                Object canExtractObj = invokeNoArg(cap, "canExtract");
                if (canExtractObj instanceof Boolean b && !b) {
                    return false;
                }
                int available = invokeIntNoArg(cap, "getSource");
                if (available <= 0) {
                    return false;
                }
                int toExtract = (int) Math.min(available, Math.min(Integer.MAX_VALUE, maxTransfer / ArsNouveauRecipeCompat.SOURCE_RATIO));
                if (toExtract <= 0) {
                    return false;
                }
                Method extractMethod = cap.getClass().getMethod("extractSource", int.class, boolean.class);
                extractMethod.setAccessible(true);

                int simExtracted = ((Number) extractMethod.invoke(cap, toExtract, true)).intValue();
                if (simExtracted <= 0) {
                    return false;
                }

                MEStorage storage = context.getInternalStorage().getInventory();
                long insertable = storage.insert(
                        SakuraMemorialKey.GENESIS_QUINTESSENCE,
                        simExtracted * ArsNouveauRecipeCompat.SOURCE_RATIO,
                        Actionable.SIMULATE,
                        context.getActionSource()
                );
                int capExtract = (int) Math.min(simExtracted, insertable / ArsNouveauRecipeCompat.SOURCE_RATIO);
                if (capExtract <= 0) {
                    return false;
                }

                int extracted = ((Number) extractMethod.invoke(cap, capExtract, false)).intValue();
                if (extracted <= 0) {
                    return false;
                }

                long inserted = storage.insert(
                        SakuraMemorialKey.GENESIS_QUINTESSENCE,
                        extracted * ArsNouveauRecipeCompat.SOURCE_RATIO,
                        Actionable.MODULATE,
                        context.getActionSource()
                );
                long leftover = extracted - (inserted / ArsNouveauRecipeCompat.SOURCE_RATIO);
                if (leftover > 0L) {
                    try {
                        Method receiveMethod = cap.getClass().getMethod("receiveSource", int.class, boolean.class);
                        receiveMethod.setAccessible(true);
                        receiveMethod.invoke(cap, (int) Math.min(Integer.MAX_VALUE, leftover), false);
                    } catch (Throwable ignored) {
                    }
                }

                syncBlock(level, fromPos, level.getBlockEntity(fromPos), true);
                long opsUsed = Math.max(1L, inserted / SakuraMemorialKeyType.INSTANCE.getAmountPerOperation());
                context.reduceOperationsRemaining(opsUsed);
                return inserted > 0L;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private boolean transferFromArsSourceTile(StackTransferContext context, BlockEntity tile, long maxTransfer) {
            try {
                int before = invokeIntNoArg(tile, "getSource");
                if (before <= 0) {
                    return false;
                }
                int toExtract = (int) Math.min(before, Math.min(Integer.MAX_VALUE, maxTransfer / ArsNouveauRecipeCompat.SOURCE_RATIO));
                if (toExtract <= 0) {
                    return false;
                }
                MEStorage storage = context.getInternalStorage().getInventory();
                long insertable = storage.insert(
                        SakuraMemorialKey.GENESIS_QUINTESSENCE,
                        toExtract * ArsNouveauRecipeCompat.SOURCE_RATIO,
                        Actionable.SIMULATE,
                        context.getActionSource()
                );
                int tileExtract = (int) Math.min(toExtract, insertable / ArsNouveauRecipeCompat.SOURCE_RATIO);
                if (tileExtract <= 0) {
                    return false;
                }

                Method removeMethod = tile.getClass().getMethod("removeSource", int.class);
                removeMethod.setAccessible(true);
                removeMethod.invoke(tile, tileExtract);

                int after = invokeIntNoArg(tile, "getSource");
                int actuallyRemoved = Math.max(0, before - after);
                if (actuallyRemoved <= 0) {
                    return false;
                }

                long inserted = storage.insert(
                        SakuraMemorialKey.GENESIS_QUINTESSENCE,
                        actuallyRemoved * ArsNouveauRecipeCompat.SOURCE_RATIO,
                        Actionable.MODULATE,
                        context.getActionSource()
                );
                long leftover = actuallyRemoved - (inserted / ArsNouveauRecipeCompat.SOURCE_RATIO);
                if (leftover > 0L) {
                    try {
                        Method addMethod = tile.getClass().getMethod("addSource", int.class);
                        addMethod.setAccessible(true);
                        addMethod.invoke(tile, (int) Math.min(Integer.MAX_VALUE, leftover));
                    } catch (Throwable ignored) {
                    }
                }

                syncBlock(level, fromPos, tile, true);
                long opsUsed = Math.max(1L, inserted / SakuraMemorialKeyType.INSTANCE.getAmountPerOperation());
                context.reduceOperationsRemaining(opsUsed);
                return inserted > 0L;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private boolean transferFromHephaestusForge(StackTransferContext context, BlockEntity forgeBe) {
            boolean didWork = false;
            try {
                Object manager = faGetEssenceManagerMethod.invoke(forgeBe);
                if (manager == null) {
                    return false;
                }
                MEStorage storage = context.getInternalStorage().getInventory();
                int amountPerOp = SakuraMemorialKeyType.INSTANCE.getAmountPerOperation();

                for (ForgeEssenceMapping mapping : faMappings) {
                    if (!context.hasOperationsLeft()) {
                        break;
                    }
                    if (!isAllowedByImportFilter(context, mapping.key())) {
                        continue;
                    }
                    int current = ((Number) faGetEssenceMethod.invoke(manager, mapping.essenceTypeEnum())).intValue();
                    if (current <= 0) {
                        continue;
                    }
                    long maxKeyTransfer = (long) context.getOperationsRemaining() * amountPerOp;
                    long maxEssenceByOps = maxKeyTransfer / mapping.keysPerEssence();
                    if (maxEssenceByOps <= 0L) {
                        continue;
                    }
                    int candidateEssence = (int) Math.min(current, Math.min(Integer.MAX_VALUE, maxEssenceByOps));
                    long candidateKeys = candidateEssence * mapping.keysPerEssence();

                    long simInsertKeys = storage.insert(mapping.key(), candidateKeys, Actionable.SIMULATE, context.getActionSource());
                    int essenceToExtract = (int) Math.min(candidateEssence, simInsertKeys / mapping.keysPerEssence());
                    if (essenceToExtract <= 0) {
                        continue;
                    }

                    long keysToInsert = essenceToExtract * mapping.keysPerEssence();
                    faSetEssenceMethod.invoke(manager, mapping.essenceTypeEnum(), current - essenceToExtract);

                    long insertedKeys = storage.insert(mapping.key(), keysToInsert, Actionable.MODULATE, context.getActionSource());
                    long uninsertedEssence = essenceToExtract - (insertedKeys / mapping.keysPerEssence());
                    if (uninsertedEssence > 0L) {
                        int curNow = ((Number) faGetEssenceMethod.invoke(manager, mapping.essenceTypeEnum())).intValue();
                        faSetEssenceMethod.invoke(manager, mapping.essenceTypeEnum(), curNow + (int) uninsertedEssence);
                    }

                    if (insertedKeys > 0L) {
                        long opsUsed = Math.max(1L, insertedKeys / amountPerOp);
                        context.reduceOperationsRemaining(opsUsed);
                        didWork = true;
                    }
                }
                if (didWork) {
                    syncBlock(level, fromPos, forgeBe, false);
                }
            } catch (Throwable ignored) {
            }
            return didWork;
        }
    }

    // ==================== Unified Export Strategy ====================

    private static final class UnifiedExportStrategy implements StackExportStrategy {
        private final ServerLevel level;
        private final BlockPos toPos;
        private final Direction toSide;

        UnifiedExportStrategy(ServerLevel level, BlockPos toPos, Direction toSide) {
            this.level = level;
            this.toPos = toPos;
            this.toSide = toSide;
        }

        @Override
        public long transfer(StackTransferContext context, AEKey what, long maxAmount) {
            if (!(what instanceof SakuraMemorialKey) || maxAmount <= 0L) {
                return 0L;
            }
            MEStorage storage = context.getInternalStorage().getInventory();
            long extractable = StorageHelper.poweredExtraction(
                    context.getEnergySource(),
                    storage,
                    what,
                    maxAmount,
                    context.getActionSource(),
                    Actionable.SIMULATE
            );
            if (extractable <= 0L) {
                return 0L;
            }
            long insertable = push(what, extractable, Actionable.SIMULATE);
            if (insertable <= 0L) {
                return 0L;
            }
            long extracted = StorageHelper.poweredExtraction(
                    context.getEnergySource(),
                    storage,
                    what,
                    insertable,
                    context.getActionSource(),
                    Actionable.MODULATE
            );
            if (extracted <= 0L) {
                return 0L;
            }
            long inserted = push(what, extracted, Actionable.MODULATE);
            if (inserted < extracted) {
                storage.insert(what, extracted - inserted, Actionable.MODULATE, context.getActionSource());
            }
            return inserted;
        }

        @Override
        public long push(AEKey what, long maxAmount, Actionable mode) {
            if (!(what instanceof SakuraMemorialKey sakuraKey) || maxAmount <= 0L) {
                return 0L;
            }

            // 1. GenericInternalInventory (e.g. Sakura Dreamweaver, AE2 Interfaces)
            GenericInternalInventory genericInv = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, toPos, toSide);
            if (genericInv != null) {
                long inserted = pushToGenericInv(genericInv, sakuraKey, maxAmount, mode);
                if (inserted > 0L) {
                    return inserted;
                }
            }

            // 2. Ars Nouveau Source Jar <- genesis_quintessence (1:1, only when arseng is absent)
            if (arsDirectBusEnabled && sakuraKey == SakuraMemorialKey.GENESIS_QUINTESSENCE) {
                long inserted = pushToArsSource(maxAmount, mode);
                if (inserted > 0L) {
                    return inserted;
                }
            }

            // 3. Forbidden & Arcanus Hephaestus Forge <- 4 essence AEKeys
            if (faForgeBeClass != null && !faMappings.isEmpty()) {
                ForgeEssenceMapping mapping = findFaMapping(sakuraKey);
                if (mapping != null) {
                    BlockEntity be = level.getBlockEntity(toPos);
                    if (be != null && faForgeBeClass.isInstance(be)) {
                        return pushToHephaestusForge(be, mapping, maxAmount, mode);
                    }
                }
            }

            return 0L;
        }

        private long pushToGenericInv(GenericInternalInventory inv, AEKey what, long maxAmount, Actionable mode) {
            long remaining = maxAmount;
            // First try slots already containing the same key
            for (int slot = 0; slot < inv.size() && remaining > 0L; slot++) {
                if (what.equals(inv.getKey(slot))) {
                    long accepted = inv.insert(slot, what, remaining, mode);
                    remaining -= accepted;
                }
            }
            // Then try empty slots
            for (int slot = 0; slot < inv.size() && remaining > 0L; slot++) {
                if (inv.getKey(slot) == null) {
                    long accepted = inv.insert(slot, what, remaining, mode);
                    remaining -= accepted;
                }
            }
            return maxAmount - remaining;
        }

        private long pushToArsSource(long maxKeyAmount, Actionable mode) {
            int maxSource = (int) Math.min(Integer.MAX_VALUE, maxKeyAmount / ArsNouveauRecipeCompat.SOURCE_RATIO);
            if (maxSource <= 0) {
                return 0L;
            }
            boolean simulate = (mode == Actionable.SIMULATE);

            // 1. Prefer NeoForge SOURCE_CAPABILITY (ISourceCap)
            if (arsSourceBlockCapability != null) {
                Object cap = level.getCapability(arsSourceBlockCapability, toPos, toSide);
                if (cap != null) {
                    try {
                        Object canReceiveObj = invokeNoArg(cap, "canReceive");
                        if (canReceiveObj instanceof Boolean b && !b) {
                            return 0L;
                        }
                        Method receiveMethod = cap.getClass().getMethod("receiveSource", int.class, boolean.class);
                        receiveMethod.setAccessible(true);
                        int accepted = ((Number) receiveMethod.invoke(cap, maxSource, simulate)).intValue();
                        if (!simulate && accepted > 0) {
                            syncBlock(level, toPos, level.getBlockEntity(toPos), true);
                        }
                        return accepted > 0 ? accepted * ArsNouveauRecipeCompat.SOURCE_RATIO : 0L;
                    } catch (Throwable ignored) {
                    }
                }
            }

            // 2. Fallback to ISourceTile block entity
            BlockEntity be = level.getBlockEntity(toPos);
            if (be != null && arsISourceTileClass != null && arsISourceTileClass.isInstance(be)) {
                try {
                    Object canAcceptObj = invokeNoArg(be, "canAcceptSource");
                    if (canAcceptObj instanceof Boolean b && !b) {
                        return 0L;
                    }
                    int cur = invokeIntNoArg(be, "getSource");
                    int max = invokeIntNoArg(be, "getMaxSource");
                    int space = Math.max(0, max - cur);
                    int accepted = Math.min(space, maxSource);
                    if (accepted <= 0) {
                        return 0L;
                    }
                    if (!simulate) {
                        Method addMethod = be.getClass().getMethod("addSource", int.class);
                        addMethod.setAccessible(true);
                        addMethod.invoke(be, accepted);
                        int after = invokeIntNoArg(be, "getSource");
                        int actuallyAdded = Math.max(0, after - cur);
                        if (actuallyAdded > 0) {
                            syncBlock(level, toPos, be, true);
                        }
                        return actuallyAdded * ArsNouveauRecipeCompat.SOURCE_RATIO;
                    }
                    return accepted * ArsNouveauRecipeCompat.SOURCE_RATIO;
                } catch (Throwable ignored) {
                }
            }
            return 0L;
        }

        private long pushToHephaestusForge(
                BlockEntity forgeBe, ForgeEssenceMapping mapping, long maxKeyAmount, Actionable mode
        ) {
            try {
                Object manager = faGetEssenceManagerMethod.invoke(forgeBe);
                if (manager == null) {
                    return 0L;
                }
                int current = ((Number) faGetEssenceMethod.invoke(manager, mapping.essenceTypeEnum())).intValue();
                int max = readMaxEssence(manager, mapping.essenceTypeEnum());
                int space = Math.max(0, max - current);
                if (space <= 0) {
                    return 0L;
                }
                long wholeEssenceAvailable = maxKeyAmount / mapping.keysPerEssence();
                if (wholeEssenceAvailable <= 0L) {
                    return 0L;
                }
                int toInject = (int) Math.min(space, Math.min(Integer.MAX_VALUE, wholeEssenceAvailable));
                if (toInject <= 0) {
                    return 0L;
                }
                if (mode == Actionable.MODULATE) {
                    faSetEssenceMethod.invoke(manager, mapping.essenceTypeEnum(), current + toInject);
                    syncBlock(level, toPos, forgeBe, false);
                }
                return toInject * mapping.keysPerEssence();
            } catch (Throwable ignored) {
                return 0L;
            }
        }
    }

    // ==================== Unified External Storage Strategy ====================

    private static final class UnifiedExternalStorageStrategy implements ExternalStorageStrategy {
        private final ServerLevel level;
        private final BlockPos fromPos;
        private final Direction fromSide;

        UnifiedExternalStorageStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
            this.level = level;
            this.fromPos = fromPos;
            this.fromSide = fromSide;
        }

        @Override
        @Nullable
        public MEStorage createWrapper(boolean extractableOnly, Runnable injectOrExtractCallback) {
            GenericInternalInventory genericInv = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, fromPos, fromSide);
            if (genericInv == null) {
                return null;
            }
            return new MEStorage() {
                @Override
                public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
                    if (extractableOnly || !genericInv.canInsert() || !(what instanceof SakuraMemorialKey) || amount <= 0L) {
                        return 0L;
                    }
                    long remaining = amount;
                    for (int slot = 0; slot < genericInv.size() && remaining > 0L; slot++) {
                        if (what.equals(genericInv.getKey(slot))) {
                            remaining -= genericInv.insert(slot, what, remaining, mode);
                        }
                    }
                    for (int slot = 0; slot < genericInv.size() && remaining > 0L; slot++) {
                        if (genericInv.getKey(slot) == null) {
                            remaining -= genericInv.insert(slot, what, remaining, mode);
                        }
                    }
                    long inserted = amount - remaining;
                    if (inserted > 0L && mode == Actionable.MODULATE) {
                        injectOrExtractCallback.run();
                    }
                    return inserted;
                }

                @Override
                public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
                    if (!genericInv.canExtract() || !(what instanceof SakuraMemorialKey) || amount <= 0L) {
                        return 0L;
                    }
                    long remaining = amount;
                    for (int slot = 0; slot < genericInv.size() && remaining > 0L; slot++) {
                        if (what.equals(genericInv.getKey(slot))) {
                            remaining -= genericInv.extract(slot, what, remaining, mode);
                        }
                    }
                    long extracted = amount - remaining;
                    if (extracted > 0L && mode == Actionable.MODULATE) {
                        injectOrExtractCallback.run();
                    }
                    return extracted;
                }

                @Override
                public void getAvailableStacks(KeyCounter out) {
                    for (int slot = 0; slot < genericInv.size(); slot++) {
                        AEKey key = genericInv.getKey(slot);
                        long amt = genericInv.getAmount(slot);
                        if (key instanceof SakuraMemorialKey && amt > 0L) {
                            out.add(key, amt);
                        }
                    }
                }

                @Override
                public Component getDescription() {
                    return level.getBlockState(fromPos).getBlock().getName();
                }
            };
        }
    }

    // ==================== Helpers ====================

    @Nullable
    private static ForgeEssenceMapping findFaMapping(SakuraMemorialKey key) {
        for (ForgeEssenceMapping m : faMappings) {
            if (m.key() == key) {
                return m;
            }
        }
        return null;
    }

    private static int readMaxEssence(Object manager, Object essenceTypeEnum) {
        try {
            Object maxDef = faMaxEssencesField.get(manager);
            if (maxDef != null) {
                Object val = faEssencesDefGetMethod.invoke(maxDef, essenceTypeEnum);
                if (val instanceof Number n) {
                    return Math.max(0, n.intValue());
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static void syncBlock(ServerLevel level, BlockPos pos, @Nullable BlockEntity be, boolean callUpdateBlock) {
        if (be != null) {
            be.setChanged();
            if (callUpdateBlock) {
                invokeNoArg(be, "updateBlock");
            }
        }
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }

    @Nullable
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int invokeIntNoArg(@Nullable Object target, String methodName) {
        Object res = invokeNoArg(target, methodName);
        return res instanceof Number n ? n.intValue() : 0;
    }
}
