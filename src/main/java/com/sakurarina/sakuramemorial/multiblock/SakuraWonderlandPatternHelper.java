package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pattern decoding, universal {@link IMolecularAssemblerSupportedPattern} compatibility checks,
 * exact input/output deduplication signatures, recipe legality verification, and crafting execution
 * helpers for <b>Sakura Wonderland</b>.
 */
public final class SakuraWonderlandPatternHelper {

    private SakuraWonderlandPatternHelper() {
    }

    /**
     * Canonical exact-equality signature representing a pattern's full input list (Key &amp; amount)
     * and full output list (Key &amp; amount).
     */
    public record PatternSignature(
            Map<AEKey, Long> inputs,
            Map<AEKey, Long> outputs
    ) {
    }

    public record ValidatedPattern(
            IMolecularAssemblerSupportedPattern pattern,
            PatternSignature signature
    ) {
    }

    /**
     * Decodes and strictly validates that {@code stack} is a legal molecular-assembler-supported pattern:
     * <ol>
     *   <li>{@link PatternDetailsHelper#decodePattern(ItemStack, Level)} returns non-null.</li>
     *   <li>Decoded details implement {@link IMolecularAssemblerSupportedPattern} (crafting, stonecutting,
     *       smithing, and any third-party molecular assembler extension).</li>
     *   <li>Inputs and outputs are non-empty and structurally well-formed.</li>
     *   <li>Dry-run simulation via {@code fillCraftingGrid + assemble} confirms the underlying recipe
     *       is currently valid and produces a non-empty output stack in {@code level}.</li>
     * </ol>
     */
    @Nullable
    public static ValidatedPattern decodeAndValidate(ItemStack stack, @Nullable Level level) {
        if (stack.isEmpty() || level == null || !PatternDetailsHelper.isEncodedPattern(stack)) {
            return null;
        }
        try {
            IPatternDetails decoded = PatternDetailsHelper.decodePattern(stack, level);
            if (!(decoded instanceof IMolecularAssemblerSupportedPattern maPattern)) {
                return null;
            }
            IPatternDetails.IInput[] inputs = maPattern.getInputs();
            List<GenericStack> outputs = maPattern.getOutputs();
            if (inputs == null || inputs.length == 0 || outputs == null || outputs.isEmpty()) {
                return null;
            }
            for (IPatternDetails.IInput in : inputs) {
                if (in == null || in.getMultiplier() <= 0L) {
                    return null;
                }
                GenericStack[] possible = in.getPossibleInputs();
                if (possible == null || possible.length == 0 || possible[0] == null
                        || possible[0].what() == null || possible[0].amount() <= 0L) {
                    return null;
                }
            }
            for (GenericStack out : outputs) {
                if (out == null || out.what() == null || out.amount() <= 0L) {
                    return null;
                }
            }

            // Verify recipe validity with a clean dry-run assemble call
            if (!verifyRecipeValid(maPattern, level)) {
                return null;
            }

            PatternSignature sig = computeSignature(maPattern);
            if (sig == null) {
                return null;
            }
            return new ValidatedPattern(maPattern, sig);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Fast structural check usable when {@code level} may be null (client UI tooltip / preview).
     * When {@code level != null}, delegates to full {@link #decodeAndValidate(ItemStack, Level)}.
     */
    public static boolean isValidMolecularPattern(ItemStack stack, @Nullable Level level) {
        if (stack.isEmpty() || !PatternDetailsHelper.isEncodedPattern(stack)) {
            return false;
        }
        if (level == null) {
            return true;
        }
        return decodeAndValidate(stack, level) != null;
    }

    /**
     * Computes the exact input/output deduplication signature for a decoded pattern:
     * full input map (AEKey -> total quantity) + full output map (AEKey -> total quantity).
     */
    @Nullable
    public static PatternSignature computeSignature(IPatternDetails details) {
        if (details == null) {
            return null;
        }
        IPatternDetails.IInput[] inputs = details.getInputs();
        List<GenericStack> outputs = details.getOutputs();
        if (inputs == null || inputs.length == 0 || outputs == null || outputs.isEmpty()) {
            return null;
        }

        Map<AEKey, Long> inMap = new LinkedHashMap<>();
        for (IPatternDetails.IInput input : inputs) {
            if (input == null || input.getMultiplier() <= 0L) {
                return null;
            }
            GenericStack[] possible = input.getPossibleInputs();
            if (possible == null || possible.length == 0 || possible[0] == null
                    || possible[0].what() == null || possible[0].amount() <= 0L) {
                return null;
            }
            long totalAmt = saturatedMul(possible[0].amount(), input.getMultiplier());
            inMap.merge(possible[0].what(), totalAmt, SakuraWonderlandPatternHelper::saturatedAdd);
        }

        Map<AEKey, Long> outMap = new LinkedHashMap<>();
        for (GenericStack out : outputs) {
            if (out == null || out.what() == null || out.amount() <= 0L) {
                return null;
            }
            outMap.merge(out.what(), out.amount(), SakuraWonderlandPatternHelper::saturatedAdd);
        }

        if (inMap.isEmpty() || outMap.isEmpty()) {
            return null;
        }
        return new PatternSignature(Collections.unmodifiableMap(inMap), Collections.unmodifiableMap(outMap));
    }

    /**
     * Dry-run verifies that an {@link IMolecularAssemblerSupportedPattern} still resolves to a valid
     * recipe in {@code level} (guarding against datapack/mod removals or recipe edits).
     */
    private static boolean verifyRecipeValid(IMolecularAssemblerSupportedPattern pattern, Level level) {
        try {
            IPatternDetails.IInput[] inputs = pattern.getInputs();
            KeyCounter[] dryHolder = new KeyCounter[inputs.length];
            for (int i = 0; i < inputs.length; i++) {
                KeyCounter kc = new KeyCounter();
                GenericStack primary = inputs[i].getPossibleInputs()[0];
                kc.add(primary.what(), saturatedMul(primary.amount(), inputs[i].getMultiplier()));
                dryHolder[i] = kc;
            }

            NonNullList<ItemStack> grid = NonNullList.withSize(9, ItemStack.EMPTY);
            pattern.fillCraftingGrid(dryHolder, (slot, stack) -> {
                if (slot >= 0 && slot < 9 && stack != null) {
                    grid.set(slot, stack);
                }
            });
            CraftingInput craftInput = CraftingInput.ofPositioned(3, 3, grid).input();
            ItemStack assembled = pattern.assemble(craftInput, level);
            return assembled != null && !assembled.isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Executes standard crafting-grid simulation ({@code fillCraftingGrid → assemble → getRemainingItems})
     * used for T0–T5 (including T5 Speed Unit boosted to 1t via Weeping Rime Catalysis).
     * <p>
     * Uses a defensive copy of {@code inputHolder} so if simulation fails and returns {@code null},
     * AE2's Crafting CPU cleanly reinjects the original unmodified {@code inputHolder} with zero item loss.
     */
    @Nullable
    public static List<GenericStack> simulateStandardCraft(
            IMolecularAssemblerSupportedPattern pattern,
            KeyCounter[] inputHolder,
            Level level
    ) {
        if (pattern == null || inputHolder == null || level == null) {
            return null;
        }
        try {
            KeyCounter[] workingCopy = copyKeyCounters(inputHolder);
            NonNullList<ItemStack> grid = NonNullList.withSize(9, ItemStack.EMPTY);
            pattern.fillCraftingGrid(workingCopy, (slot, stack) -> {
                if (slot >= 0 && slot < 9 && stack != null) {
                    grid.set(slot, stack);
                }
            });
            CraftingInput craftInput = CraftingInput.ofPositioned(3, 3, grid).input();
            ItemStack assembled = pattern.assemble(craftInput, level);
            if (assembled == null || assembled.isEmpty()) {
                return null;
            }
            assembled.onCraftedBySystem(level);

            Map<AEKey, Long> merged = new LinkedHashMap<>();
            AEItemKey mainOut = AEItemKey.of(assembled);
            if (mainOut != null) {
                merged.merge(mainOut, (long) assembled.getCount(), SakuraWonderlandPatternHelper::saturatedAdd);
            }

            NonNullList<ItemStack> remainders = pattern.getRemainingItems(craftInput);
            for (ItemStack rem : remainders) {
                if (rem != null && !rem.isEmpty()) {
                    AEItemKey remKey = AEItemKey.of(rem);
                    if (remKey != null) {
                        merged.merge(remKey, (long) rem.getCount(), SakuraWonderlandPatternHelper::saturatedAdd);
                    }
                }
            }

            if (merged.isEmpty()) {
                return null;
            }
            // Commit consumption onto the caller's KeyCounter[] only after simulation succeeds
            for (int i = 0; i < inputHolder.length; i++) {
                inputHolder[i].reset();
                inputHolder[i].addAll(workingCopy[i]);
            }
            return mapToGenericList(merged);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Executes T6 Fathomless Speed Unit direct deduct-input/emit-output bypass for a validated legal pattern:
     * completely skips crafting-grid construction and {@code assemble()}, reading declared pattern outputs
     * and any container remaining keys directly from the pattern definition and consumed inputs.
     */
    @Nullable
    public static List<GenericStack> executeFathomlessDirectCraft(
            IMolecularAssemblerSupportedPattern pattern,
            KeyCounter[] inputHolder
    ) {
        if (pattern == null || inputHolder == null) {
            return null;
        }
        List<GenericStack> declaredOutputs = pattern.getOutputs();
        if (declaredOutputs == null || declaredOutputs.isEmpty()) {
            return null;
        }

        Map<AEKey, Long> merged = new LinkedHashMap<>();
        for (GenericStack out : declaredOutputs) {
            if (out != null && out.what() != null && out.amount() > 0L) {
                merged.merge(out.what(), out.amount(), SakuraWonderlandPatternHelper::saturatedAdd);
            }
        }

        // Preserve any container remainder keys (e.g. empty buckets) declared by pattern inputs
        IPatternDetails.IInput[] inputs = pattern.getInputs();
        int len = Math.min(inputs.length, inputHolder.length);
        for (int i = 0; i < len; i++) {
            IPatternDetails.IInput in = inputs[i];
            KeyCounter kc = inputHolder[i];
            if (in == null || kc == null || kc.isEmpty()) {
                continue;
            }
            for (var entry : kc) {
                AEKey key = entry.getKey();
                long count = entry.getLongValue();
                if (key == null || count <= 0L) {
                    continue;
                }
                AEKey rem = in.getRemainingKey(key);
                if (rem != null) {
                    merged.merge(rem, count, SakuraWonderlandPatternHelper::saturatedAdd);
                }
            }
            kc.reset();
        }

        return merged.isEmpty() ? null : mapToGenericList(merged);
    }

    private static KeyCounter[] copyKeyCounters(KeyCounter[] source) {
        KeyCounter[] copy = new KeyCounter[source.length];
        for (int i = 0; i < source.length; i++) {
            KeyCounter kc = new KeyCounter();
            if (source[i] != null) {
                kc.addAll(source[i]);
            }
            copy[i] = kc;
        }
        return copy;
    }

    private static List<GenericStack> mapToGenericList(Map<AEKey, Long> map) {
        List<GenericStack> out = new ArrayList<>(map.size());
        for (Map.Entry<AEKey, Long> e : map.entrySet()) {
            if (e.getKey() != null && e.getValue() > 0L) {
                out.add(new GenericStack(e.getKey(), e.getValue()));
            }
        }
        return out;
    }

    public static long saturatedAdd(long a, long b) {
        long r = a + b;
        return ((a ^ r) & (b ^ r)) < 0L ? Long.MAX_VALUE : r;
    }

    public static long saturatedMul(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }
}
