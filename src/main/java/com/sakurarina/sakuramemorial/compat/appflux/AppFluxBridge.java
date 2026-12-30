package com.sakurarina.sakuramemorial.compat.appflux;

import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Soft-dependency bridge for Applied Flux ({@code appflux}).
 * All reflective access to Applied Flux classes is isolated inside {@link AppFluxCompat}
 * so the mod runs cleanly without {@code ClassNotFoundException} when Applied Flux is absent.
 */
public final class AppFluxBridge {

    public static final String MOD_ID = "appflux";

    private AppFluxBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /**
     * Returns Applied Flux's {@code FluxKey.of(EnergyType.FE)} singleton, or {@code null} when Applied Flux is absent.
     */
    @Nullable
    public static AEKey getFeFluxKey() {
        if (!isLoaded()) {
            return null;
        }
        return AppFluxCompat.getFeFluxKey();
    }

    /**
     * Pushes up to {@code amount} Forge Energy (FE) directly into the connected AE2 ME network
     * using Applied Flux's {@code FluxKey.of(EnergyType.FE)}.
     *
     * @return exact amount of FE accepted and inserted into the ME network (0 when unavailable or full).
     */
    public static long insertFeToMe(MEStorage storage, long amount, IActionSource actionSource) {
        if (storage == null || amount <= 0L || !isLoaded()) {
            return 0L;
        }
        return AppFluxCompat.insertFeToMe(storage, amount, actionSource);
    }

    /**
     * Simulates how much FE can be accepted by the connected ME network via Applied Flux.
     */
    public static long simulateInsertFeToMe(MEStorage storage, long amount, IActionSource actionSource) {
        if (storage == null || amount <= 0L || !isLoaded()) {
            return 0L;
        }
        return AppFluxCompat.simulateInsertFeToMe(storage, amount, actionSource);
    }
}
