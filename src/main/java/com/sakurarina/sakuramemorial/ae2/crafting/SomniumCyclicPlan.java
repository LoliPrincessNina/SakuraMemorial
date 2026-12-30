package com.sakurarina.sakuramemorial.ae2.crafting;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable crafting plan produced by {@link SomniumCyclePlanner} for the
 * <b>Somnium Planisphere</b> exclusive crafting GUI and CPU.
 * <p>
 * Carries exact {@link BigInteger} quantities and byte totals alongside the clamped 64-bit
 * AE2 {@link ICraftingPlan} views so T7 Genesis Storage Units can plan and execute arbitrary
 * {@code BigInteger}-scale orders (e.g. {@code 1e32}) without 64-bit truncation or false missing items.
 */
public record SomniumCyclicPlan(
        GenericStack finalOutput,
        long bytes,
        boolean simulation,
        boolean multiplePaths,
        KeyCounter usedItems,
        KeyCounter emittedItems,
        KeyCounter missingItems,
        Map<IPatternDetails, Long> patternTimes,
        boolean cyclic,
        boolean zeroDeltaCycle,
        KeyCounter seedItems,
        List<CycleSummary> cycles,
        BigInteger exactTargetAmount,
        BigInteger exactBytes,
        Map<IPatternDetails, BigInteger> exactPatternTimes,
        Map<AEKey, BigInteger> exactUsedItems,
        Map<AEKey, BigInteger> exactMissingItems
) implements ICraftingPlan {

    public SomniumCyclicPlan(
            GenericStack finalOutput,
            long bytes,
            boolean simulation,
            boolean multiplePaths,
            KeyCounter usedItems,
            KeyCounter emittedItems,
            KeyCounter missingItems,
            Map<IPatternDetails, Long> patternTimes,
            boolean cyclic,
            boolean zeroDeltaCycle,
            KeyCounter seedItems,
            List<CycleSummary> cycles
    ) {
        this(
                finalOutput, bytes, simulation, multiplePaths, usedItems, emittedItems, missingItems,
                patternTimes, cyclic, zeroDeltaCycle, seedItems, cycles,
                finalOutput != null ? BigInteger.valueOf(Math.max(1L, finalOutput.amount())) : BigInteger.ONE,
                BigInteger.valueOf(Math.max(1L, bytes)),
                toBigPatternMap(patternTimes),
                toBigKeyMap(usedItems),
                toBigKeyMap(missingItems)
        );
    }

    private static Map<IPatternDetails, BigInteger> toBigPatternMap(Map<IPatternDetails, Long> src) {
        Map<IPatternDetails, BigInteger> out = new LinkedHashMap<>();
        if (src != null) {
            for (var e : src.entrySet()) {
                if (e.getValue() != null && e.getValue() > 0L) {
                    out.put(e.getKey(), BigInteger.valueOf(e.getValue()));
                }
            }
        }
        return out;
    }

    private static Map<AEKey, BigInteger> toBigKeyMap(KeyCounter src) {
        Map<AEKey, BigInteger> out = new LinkedHashMap<>();
        if (src != null) {
            for (var e : src) {
                if (e.getLongValue() > 0L) {
                    out.put(e.getKey(), BigInteger.valueOf(e.getLongValue()));
                }
            }
        }
        return out;
    }

    /**
     * Human-readable summary of a single detected circular crafting loop displayed in the
     * Planisphere {@code 330×260} confirm-order side panel.
     */
    public record CycleSummary(
            AEKey anchorKey,
            long seedRequired,
            long loopCount,
            long netDeltaPerLoop,
            int stepCount,
            boolean zeroDelta,
            List<AEKey> chainKeys
    ) {
    }
}
