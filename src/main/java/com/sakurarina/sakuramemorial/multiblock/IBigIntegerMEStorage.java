package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;

import java.math.BigInteger;

/**
 * Extended {@link MEStorage} contract supporting arbitrary-precision {@link BigInteger}
 * transfers without truncating quantities above {@link Long#MAX_VALUE}.
 * <p>
 * Implemented by the <b>Mnemosyne Athenaeum</b> aggregate network storage (and its
 * T7 Genesis / Omniverse / Everything storage units).
 */
public interface IBigIntegerMEStorage extends MEStorage {

    /**
     * Inserts up to {@code amount} of {@code what} into backing BigInteger-capable storage.
     *
     * @return the exact {@link BigInteger} amount accepted
     */
    BigInteger insertBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source);

    /**
     * Extracts up to {@code amount} of {@code what} from backing BigInteger-capable storage.
     *
     * @return the exact {@link BigInteger} amount extracted
     */
    BigInteger extractBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source);

    /**
     * Returns the exact stored quantity of {@code what} as a {@link BigInteger}.
     */
    BigInteger getBigAmount(AEKey what);
}
