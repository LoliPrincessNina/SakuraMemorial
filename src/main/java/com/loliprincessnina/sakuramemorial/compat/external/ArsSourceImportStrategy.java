package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.storage.MEStorage;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Pure-reflection AE2 {@link StackImportStrategy} allowing AE2 Import Buses attached
 * directly to Ars Nouveau Source Jars (or any {@code ISourceCap} / {@code ISourceTile}
 * block entity) to import Source as {@link SakuraMemorialKey#GENESIS_QUINTESSENCE} at
 * a strict 1:1 ratio.
 * <p>
 * Automatically disabled when Ars Energistique ({@code arseng}) is loaded so that
 * Ars Energistique's native Source Import Bus handling never conflicts; in that case
 * {@link ArsNouveauRecipeCompat#matchArsEngSourceConversion} converts {@code SourceKey}
 * 1:1 into {@code genesis_quintessence} inside the Sakura Dreamweaver.
 */
public final class ArsSourceImportStrategy implements StackImportStrategy {

    private static volatile boolean reflectionInitialized = false;
    @Nullable
    private static volatile BlockCapability<?, Direction> sourceBlockCapability = null;
    @Nullable
    private static volatile Class<?> iSourceTileClass = null;

    private final ServerLevel level;
    private final BlockPos fromPos;
    private final Direction fromSide;

    public ArsSourceImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        initReflection();
        this.level = level;
        this.fromPos = fromPos;
        this.fromSide = fromSide;
    }

    /**
     * Delegates to {@link com.loliprincessnina.sakuramemorial.ae2.strategy.SakuraMemorialBusStrategies#register()},
     * which registers the unified bidirectional Import/Export Bus strategies for {@link SakuraMemorialKeyType}.
     */
    public static void registerIfNeeded() {
        com.loliprincessnina.sakuramemorial.ae2.strategy.SakuraMemorialBusStrategies.register();
    }

    @SuppressWarnings("unchecked")
    private static void initReflection() {
        if (reflectionInitialized) {
            return;
        }
        synchronized (ArsSourceImportStrategy.class) {
            if (reflectionInitialized) {
                return;
            }
            try {
                Class<?> capRegistry = Class.forName("com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry");
                Field capField = capRegistry.getField("SOURCE_CAPABILITY");
                Object capObj = capField.get(null);
                if (capObj instanceof BlockCapability<?, ?> bc) {
                    sourceBlockCapability = (BlockCapability<?, Direction>) bc;
                }
            } catch (Throwable ignored) {
            }
            try {
                iSourceTileClass = Class.forName("com.hollingsworth.arsnouveau.api.source.ISourceTile");
            } catch (Throwable ignored) {
            }
            reflectionInitialized = true;
        }
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(SakuraMemorialKeyType.INSTANCE) || !context.hasOperationsLeft()) {
            return false;
        }
        // Respect Import Bus filter and Inverter Card semantics
        if (context.isInFilter(SakuraMemorialKey.GENESIS_QUINTESSENCE) == context.isInverted()) {
            return false;
        }
        long maxTransfer = (long) context.getOperationsRemaining() * SakuraMemorialKeyType.INSTANCE.getAmountPerOperation();
        if (maxTransfer <= 0L) {
            return false;
        }

        // 1. Prefer NeoForge SOURCE_CAPABILITY (ISourceCap)
        if (sourceBlockCapability != null) {
            Object cap = level.getCapability(sourceBlockCapability, fromPos, fromSide);
            if (cap != null) {
                return transferFromSourceCap(context, cap, maxTransfer);
            }
        }

        // 2. Fallback to ISourceTile block entity
        BlockEntity be = level.getBlockEntity(fromPos);
        if (be != null && iSourceTileClass != null && iSourceTileClass.isInstance(be)) {
            return transferFromSourceTile(context, be, maxTransfer);
        }
        return false;
    }

    private boolean transferFromSourceCap(StackTransferContext context, Object cap, long maxTransfer) {
        try {
            Object canExtractObj = invokeNoArg(cap, "canExtract");
            if (canExtractObj instanceof Boolean b && !b) {
                return false;
            }
            int available = invokeIntNoArg(cap, "getSource");
            if (available <= 0) {
                return false;
            }
            int toExtract = (int) Math.min(available, Math.min(Integer.MAX_VALUE, maxTransfer));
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

            syncSourceBlock(level.getBlockEntity(fromPos));
            long opsUsed = Math.max(1L, inserted / SakuraMemorialKeyType.INSTANCE.getAmountPerOperation());
            context.reduceOperationsRemaining(opsUsed);
            return inserted > 0L;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean transferFromSourceTile(StackTransferContext context, BlockEntity tile, long maxTransfer) {
        try {
            int before = invokeIntNoArg(tile, "getSource");
            if (before <= 0) {
                return false;
            }
            int toExtract = (int) Math.min(before, Math.min(Integer.MAX_VALUE, maxTransfer));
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

            syncSourceBlock(tile);
            long opsUsed = Math.max(1L, inserted / SakuraMemorialKeyType.INSTANCE.getAmountPerOperation());
            context.reduceOperationsRemaining(opsUsed);
            return inserted > 0L;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void syncSourceBlock(@Nullable BlockEntity be) {
        if (be != null) {
            be.setChanged();
            invokeNoArg(be, "updateBlock");
        }
        BlockState state = level.getBlockState(fromPos);
        level.sendBlockUpdated(fromPos, state, state, Block.UPDATE_ALL);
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
