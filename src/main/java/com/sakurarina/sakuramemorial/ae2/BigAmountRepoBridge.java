package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.AEKey;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.function.Function;

/**
 * Bridge interface applied to AE2's client {@code Repo} so Sakura Memorial's own terminal screens
 * ({@code MnemosyneLecternScreen} / {@code MnemosyneWutLecternScreen}) can attach their
 * side-channel {@link BigInteger} amount lookup for accurate amount sorting above {@code 9.22E}
 * without affecting vanilla AE2 or third-party terminals.
 */
public interface BigAmountRepoBridge {

    void sakuramemorial$setBigAmountLookup(@Nullable Function<AEKey, BigInteger> lookup);
}
