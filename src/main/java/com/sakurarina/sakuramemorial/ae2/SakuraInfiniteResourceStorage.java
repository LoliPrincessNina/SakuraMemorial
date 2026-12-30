package com.sakurarina.sakuramemorial.ae2;

/**
 * Marker interface for Sakura Memorial {@link appeng.api.storage.MEStorage} implementations
 * that can provide an inexhaustible ({@code ∞}) supply of their exposed keys (such as the
 * Astral Convergence Spire's Genesis FE Energy Cell or Mnemosyne Infinite Resource / Everything
 * storage units).
 * <p>
 * Checked directly by {@link InfiniteSupplyHelper} so AE2 terminals and NeoECOAE snapshots
 * consistently display {@code ∞} even when finite cells holding the same key exist on the network.
 */
public interface SakuraInfiniteResourceStorage {

    /**
     * @return {@code true} while this storage is actively providing an inexhaustible ({@code ∞}) supply
     */
    boolean isInfiniteSupply();
}
