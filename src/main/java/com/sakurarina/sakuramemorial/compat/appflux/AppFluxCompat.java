package com.sakurarina.sakuramemorial.compat.appflux;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Reflection-isolated Applied Flux ({@code appflux}) FE storage key adapter.
 * Must only be touched through {@link AppFluxBridge} when {@code appflux} is loaded.
 */
final class AppFluxCompat {

    private static volatile boolean initialized = false;
    @Nullable
    private static volatile AEKey cachedFeKey = null;

    private AppFluxCompat() {
    }

    @Nullable
    static AEKey getFeFluxKey() {
        if (initialized) {
            return cachedFeKey;
        }
        initialized = true;
        try {
            Class<?> fluxKeyCls = Class.forName("com.glodblock.github.appflux.common.me.key.FluxKey");
            Class<?> energyTypeCls = Class.forName("com.glodblock.github.appflux.common.me.key.type.EnergyType");
            Object feEnum = energyTypeCls.getField("FE").get(null);
            Method ofMethod = fluxKeyCls.getMethod("of", energyTypeCls);
            Object key = ofMethod.invoke(null, feEnum);
            if (key instanceof AEKey aeKey) {
                cachedFeKey = aeKey;
            }
        } catch (Throwable ignored) {
            cachedFeKey = null;
        }
        return cachedFeKey;
    }

    static long simulateInsertFeToMe(MEStorage storage, long amount, IActionSource actionSource) {
        AEKey feKey = getFeFluxKey();
        if (feKey == null || amount <= 0L) {
            return 0L;
        }
        return storage.insert(feKey, amount, Actionable.SIMULATE, actionSource);
    }

    static long insertFeToMe(MEStorage storage, long amount, IActionSource actionSource) {
        AEKey feKey = getFeFluxKey();
        if (feKey == null || amount <= 0L) {
            return 0L;
        }
        long sim = storage.insert(feKey, amount, Actionable.SIMULATE, actionSource);
        if (sim <= 0L) {
            return 0L;
        }
        return storage.insert(feKey, sim, Actionable.MODULATE, actionSource);
    }
}
