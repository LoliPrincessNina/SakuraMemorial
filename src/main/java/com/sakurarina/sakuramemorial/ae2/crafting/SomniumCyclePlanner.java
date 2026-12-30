package com.sakurarina.sakuramemorial.ae2.crafting;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import net.minecraft.world.item.Item;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Clean-room bounded circular crafting planner for the <b>Somnium Planisphere</b> exclusive
 * crafting system.
 * <p>
 * Supports:
 * <ul>
 *   <li>Standard acyclic DAG recipes (using a bounded snapshot DFS solver with zero global hooks).</li>
 *   <li>Net-positive growth/breeding cycles (e.g. {@code A + Catalyst -> B -> 2×A}).</li>
 *   <li>Byproduct cycles (e.g. {@code A -> B + C, B -> A}, ordering {@code C}).</li>
 *   <li>Zero-delta round-trip cycles starting and ending at the same item (e.g. {@code A -> B -> A}).</li>
 *   <li>Self-loops (e.g. {@code A + Dust -> 2×A}).</li>
 * </ul>
 * <p>
 * Conceptual design reference: Neo ECO AE Extension (ECO) cycle planning concepts,
 * {@code https://github.com/DancingSnow0517/NeoECOAEExtension} (GPLv3).
 * All graph traversal, Tarjan SCC decomposition, cycle balance math, and DAG resolution
 * below are independently implemented for Sakura Memorial.
 */
public final class SomniumCyclePlanner {

    private static final int MAX_VISITED_KEYS = 256;
    private static final int MAX_PATTERNS = 512;
    private static final int MAX_CYCLE_LEN = 8;
    private static final int MAX_CYCLES = 24;
    private static final int MAX_DAG_DEPTH = 14;

    private SomniumCyclePlanner() {
    }

    private record PatternEdge(
            IPatternDetails pattern,
            Map<AEKey, Long> inputs,
            Map<AEKey, Long> outputs,
            Map<AEKey, Long> reusableCatalysts
    ) {
    }

    private record CycleStep(PatternEdge edge, AEKey inKey, AEKey outKey, long consumed, long produced) {
    }

    private record Rational(BigInteger num, BigInteger den) {
        static final Rational ONE = new Rational(BigInteger.ONE, BigInteger.ONE);

        static Rational of(BigInteger n, BigInteger d) {
            if (n.signum() == 0) return new Rational(BigInteger.ZERO, BigInteger.ONE);
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            return new Rational(n.divide(g), d.divide(g));
        }

        Rational mul(BigInteger n, BigInteger d) {
            return of(num.multiply(n), den.multiply(d));
        }
    }

    private static final class CandidateResult {
        final SomniumCyclicPlan plan;
        final int missingTypes;
        final long missingTotal;
        final boolean positiveDelta;
        final long totalPatternRuns;

        CandidateResult(SomniumCyclicPlan plan, boolean positiveDelta) {
            this.plan = plan;
            this.positiveDelta = positiveDelta;
            int mt = 0;
            long sum = 0L;
            for (var e : plan.missingItems()) {
                mt++;
                sum = satAdd(sum, e.getLongValue());
            }
            this.missingTypes = mt;
            this.missingTotal = sum;
            long runs = 0L;
            for (long v : plan.patternTimes().values()) {
                runs = satAdd(runs, v);
            }
            this.totalPatternRuns = runs;
        }
    }

    /**
     * Plans a crafting order on the given ME network.
     *
     * @param grid         active AE2 network grid
     * @param targetKey    target output key
     * @param targetAmount desired amount (&gt;= 1)
     * @param allowCycles  whether circular recipes starting/ending at the same product are permitted
     * @return an immutable {@link SomniumCyclicPlan} (never {@code null})
     */
    public static SomniumCyclicPlan plan(IGrid grid, AEKey targetKey, long targetAmount, boolean allowCycles) {
        return plan(grid, targetKey, targetAmount, allowCycles, Set.of());
    }

    /**
     * Plans a crafting order on the given ME network, optionally ignoring item components for
     * whitelisted items from the Planisphere's Component-Ignore Units.
     */
    public static SomniumCyclicPlan plan(
            IGrid grid,
            AEKey targetKey,
            long targetAmount,
            boolean allowCycles,
            Set<Item> ignoreComponentItems
    ) {
        return planBig(grid, targetKey, BigInteger.valueOf(Math.max(1L, targetAmount)), allowCycles, ignoreComponentItems);
    }

    /**
     * Plans an arbitrary {@link BigInteger}-scale crafting order on the given ME network (supporting
     * Genesis Storage orders such as {@code 1e32} without 64-bit truncation or false missing materials).
     */
    public static SomniumCyclicPlan planBig(
            IGrid grid,
            AEKey targetKey,
            BigInteger targetAmountBig,
            boolean allowCycles,
            Set<Item> ignoreComponentItems
    ) {
        Set<Item> safeIgnore = ignoreComponentItems != null ? ignoreComponentItems : Set.of();
        BigInteger safeAmountBig = (targetAmountBig == null || targetAmountBig.signum() <= 0)
                ? BigInteger.ONE : targetAmountBig;
        long safeAmount = clampLong(safeAmountBig);
        boolean isBigOrder = safeAmountBig.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0;
        long deadline = System.nanoTime()
                + com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumCyclePlannerTimeoutNanos();
        ICraftingService crafting = grid.getCraftingService();
        KeyCounter networkStock = new KeyCounter();
        networkStock.addAll(grid.getStorageService().getInventory().getAvailableStacks());
        if (!safeIgnore.isEmpty()) {
            // Aggregate component-variant stock under each whitelisted item's canonical key for planning
            Map<Item, Long> itemTotals = new HashMap<>();
            for (var e : networkStock) {
                if (e.getKey() instanceof AEItemKey ik && safeIgnore.contains(ik.getItem())) {
                    long cur = itemTotals.getOrDefault(ik.getItem(), 0L);
                    itemTotals.put(ik.getItem(), InfiniteSupplyHelper.isInfiniteAmount(cur) || InfiniteSupplyHelper.isInfiniteAmount(e.getLongValue())
                            ? Long.MAX_VALUE
                            : satAdd(cur, e.getLongValue()));
                }
            }
            for (var e : itemTotals.entrySet()) {
                AEItemKey canonical = AEItemKey.of(e.getKey());
                if (canonical != null && e.getValue() > networkStock.get(canonical)) {
                    networkStock.set(canonical, e.getValue());
                }
            }
        }

        // Build bounded backward pattern graph from targetKey
        Map<AEKey, List<PatternEdge>> producers = new LinkedHashMap<>();
        Set<AEKey> visitedKeys = new HashSet<>();
        Deque<AEKey> queue = new ArrayDeque<>();
        queue.add(targetKey);
        visitedKeys.add(targetKey);
        int patternCount = 0;

        while (!queue.isEmpty() && visitedKeys.size() <= MAX_VISITED_KEYS
                && patternCount < MAX_PATTERNS && System.nanoTime() < deadline) {
            AEKey key = queue.poll();
            Collection<IPatternDetails> found = crafting.getCraftingFor(key);
            if (found == null || found.isEmpty()) {
                continue;
            }
            List<PatternEdge> edgeList = new ArrayList<>();
            for (IPatternDetails details : found) {
                if (patternCount >= MAX_PATTERNS) break;
                PatternEdge edge = toEdge(details);
                if (edge == null) continue;
                edgeList.add(edge);
                patternCount++;
                for (AEKey inKey : edge.inputs.keySet()) {
                    if (visitedKeys.size() < MAX_VISITED_KEYS && visitedKeys.add(inKey)) {
                        queue.add(inKey);
                    }
                }
                for (AEKey catKey : edge.reusableCatalysts.keySet()) {
                    if (visitedKeys.size() < MAX_VISITED_KEYS && visitedKeys.add(catKey)) {
                        queue.add(catKey);
                    }
                }
            }
            if (!edgeList.isEmpty()) {
                producers.put(key, edgeList);
            }
        }

        List<CandidateResult> candidates = new ArrayList<>();

        // 1. Always evaluate standard acyclic DAG plan first (using exact BigInteger math so
        //    huge orders like 1e32 or 4 * Long.MAX_VALUE with infinite ingredients never false-miss)
        SomniumCyclicPlan dagPlan = solveAcyclicDagBig(targetKey, safeAmountBig, producers, networkStock, deadline);
        if (dagPlan != null) {
            candidates.add(new CandidateResult(dagPlan, true));
        }

        // 2. If cycles are permitted (and within 64-bit cycle balance range), run Tarjan SCC & elementary cycle search
        if (allowCycles && !isBigOrder && System.nanoTime() < deadline && !producers.isEmpty()) {
            List<List<CycleStep>> cycles = findCandidateCycles(targetKey, producers, deadline);
            for (List<CycleStep> cycle : cycles) {
                if (System.nanoTime() >= deadline) break;
                SomniumCyclicPlan cycPlan = evaluateCycle(targetKey, safeAmount, cycle, producers, networkStock, deadline);
                if (cycPlan != null) {
                    boolean positive = !cycPlan.zeroDeltaCycle();
                    candidates.add(new CandidateResult(cycPlan, positive));
                }
            }
        }

        if (candidates.isEmpty()) {
            KeyCounter missing = new KeyCounter();
            missing.add(targetKey, safeAmount);
            return new SomniumCyclicPlan(
                    new GenericStack(targetKey, safeAmount),
                    computeBytes(new KeyCounter(), missing, Map.of()),
                    true,
                    false,
                    new KeyCounter(),
                    new KeyCounter(),
                    missing,
                    Map.of(),
                    false,
                    false,
                    new KeyCounter(),
                    List.of()
            );
        }

        // Prefer: zero missing -> non-zero-delta growth over zero-delta round-trip -> fewest missing types -> fewest runs -> smallest bytes
        candidates.sort(Comparator
                .comparing((CandidateResult c) -> c.missingTypes > 0)
                .thenComparing((CandidateResult c) -> !c.positiveDelta)
                .thenComparingInt(c -> c.missingTypes)
                .thenComparingLong(c -> c.missingTotal)
                .thenComparingLong(c -> c.totalPatternRuns)
                .thenComparingLong(c -> c.plan.bytes()));

        CandidateResult best = candidates.getFirst();
        SomniumCyclicPlan p = best.plan;
        List<SomniumCyclicPlan.CycleSummary> displayCycles = p.cycles();
        if (displayCycles.isEmpty() && allowCycles) {
            List<SomniumCyclicPlan.CycleSummary> collected = new ArrayList<>();
            for (CandidateResult c : candidates) {
                if (!c.plan.cycles().isEmpty()) {
                    collected.addAll(c.plan.cycles());
                }
            }
            if (!collected.isEmpty()) {
                displayCycles = collected;
            }
        }
        boolean multi = p.multiplePaths() || candidates.size() > 1;
        if (multi != p.multiplePaths() || displayCycles != p.cycles()) {
            return new SomniumCyclicPlan(
                    p.finalOutput(), p.bytes(), p.simulation(), multi,
                    p.usedItems(), p.emittedItems(), p.missingItems(), p.patternTimes(),
                    p.cyclic(), p.zeroDeltaCycle(), p.seedItems(), displayCycles,
                    p.exactTargetAmount(), p.exactBytes(), p.exactPatternTimes(),
                    p.exactUsedItems(), p.exactMissingItems()
            );
        }
        return p;
    }

    /**
     * Quick check if a standard AE2 {@link ICraftingPlan} is already usable as a Planisphere plan.
     */
    public static SomniumCyclicPlan wrapVanillaPlan(ICraftingPlan plan) {
        return new SomniumCyclicPlan(
                plan.finalOutput(),
                plan.bytes(),
                plan.simulation(),
                plan.multiplePaths(),
                plan.usedItems(),
                plan.emittedItems(),
                plan.missingItems(),
                plan.patternTimes(),
                false,
                false,
                new KeyCounter(),
                List.of()
        );
    }

    // ==================== Pattern Graph Extraction ====================

    private static PatternEdge toEdge(IPatternDetails details) {
        Map<AEKey, Long> inputs = new LinkedHashMap<>();
        Map<AEKey, Long> reusableCatalysts = new LinkedHashMap<>();
        Map<AEKey, Long> outputs = new LinkedHashMap<>();
        for (IPatternDetails.IInput input : details.getInputs()) {
            GenericStack[] possible = input.getPossibleInputs();
            if (possible == null || possible.length == 0) {
                return null;
            }
            AEKey primary = possible[0].what();
            long amt = satMul(possible[0].amount(), input.getMultiplier());
            if (primary != null && amt > 0L) {
                AEKey remaining = input.getRemainingKey(primary);
                if (remaining != null && remaining.equals(primary)) {
                    // Non-consumed catalyst with identical components: only 1x seed needed across all runs
                    reusableCatalysts.merge(primary, amt, Math::max);
                } else {
                    inputs.merge(primary, amt, SomniumCyclePlanner::satAdd);
                    if (remaining != null) {
                        outputs.merge(remaining, amt, SomniumCyclePlanner::satAdd);
                    }
                }
            }
        }
        for (GenericStack out : details.getOutputs()) {
            if (out != null && out.what() != null && out.amount() > 0L) {
                outputs.merge(out.what(), out.amount(), SomniumCyclePlanner::satAdd);
            }
        }
        if (outputs.isEmpty()) {
            return null;
        }
        return new PatternEdge(details, inputs, outputs, reusableCatalysts);
    }

    // ==================== Tarjan SCC & Elementary Cycle Discovery ====================

    private static List<List<CycleStep>> findCandidateCycles(
            AEKey targetKey,
            Map<AEKey, List<PatternEdge>> producers,
            long deadline
    ) {
        // Build directed adjacency: outKey -> List<CycleStep> going backwards toward inKey
        Map<AEKey, List<CycleStep>> revAdj = new HashMap<>();
        Set<AEKey> allNodes = new HashSet<>(producers.keySet());
        for (var entry : producers.entrySet()) {
            AEKey outKey = entry.getKey();
            for (PatternEdge edge : entry.getValue()) {
                long prod = edge.outputs.getOrDefault(outKey, 0L);
                if (prod <= 0L) continue;
                for (var inEntry : edge.inputs.entrySet()) {
                    AEKey inKey = inEntry.getKey();
                    long cons = inEntry.getValue();
                    if (cons <= 0L) continue;
                    revAdj.computeIfAbsent(outKey, k -> new ArrayList<>())
                            .add(new CycleStep(edge, inKey, outKey, cons, prod));
                    allNodes.add(inKey);
                }
            }
        }

        // Tarjan SCC on revAdj
        List<Set<AEKey>> sccs = computeTarjanSccs(allNodes, revAdj);
        List<List<CycleStep>> found = new ArrayList<>();

        for (Set<AEKey> scc : sccs) {
            if (System.nanoTime() >= deadline || found.size() >= MAX_CYCLES) break;
            if (!scc.contains(targetKey)) {
                // Also allow byproduct cycles where some pattern inside the SCC emits targetKey!
                boolean producesTarget = false;
                for (AEKey node : scc) {
                    for (CycleStep st : revAdj.getOrDefault(node, List.of())) {
                        if (st.edge.outputs.containsKey(targetKey)) {
                            producesTarget = true;
                            break;
                        }
                    }
                    if (producesTarget) break;
                }
                if (!producesTarget) {
                    continue;
                }
            }
            if (scc.size() == 1) {
                AEKey solo = scc.iterator().next();
                for (CycleStep st : revAdj.getOrDefault(solo, List.of())) {
                    if (st.inKey.equals(solo)) {
                        found.add(List.of(st));
                        if (found.size() >= MAX_CYCLES) break;
                    }
                }
                continue;
            }

            // Pick anchor key: prefer targetKey if inside SCC, otherwise first node in SCC
            AEKey anchor = scc.contains(targetKey) ? targetKey : scc.iterator().next();
            List<CycleStep> path = new ArrayList<>();
            Set<AEKey> onPath = new HashSet<>();
            onPath.add(anchor);
            dfsCycles(anchor, anchor, scc, revAdj, path, onPath, found, deadline);
        }

        return found;
    }

    private static List<Set<AEKey>> computeTarjanSccs(Set<AEKey> nodes, Map<AEKey, List<CycleStep>> adj) {
        Map<AEKey, Integer> index = new HashMap<>();
        Map<AEKey, Integer> lowlink = new HashMap<>();
        Deque<AEKey> stack = new ArrayDeque<>();
        Set<AEKey> onStack = new HashSet<>();
        List<Set<AEKey>> sccs = new ArrayList<>();
        int[] nextIdx = {0};

        for (AEKey node : nodes) {
            if (!index.containsKey(node)) {
                tarjanVisit(node, adj, index, lowlink, stack, onStack, sccs, nextIdx);
            }
        }
        return sccs;
    }

    private static void tarjanVisit(
            AEKey v,
            Map<AEKey, List<CycleStep>> adj,
            Map<AEKey, Integer> index,
            Map<AEKey, Integer> lowlink,
            Deque<AEKey> stack,
            Set<AEKey> onStack,
            List<Set<AEKey>> sccs,
            int[] nextIdx
    ) {
        index.put(v, nextIdx[0]);
        lowlink.put(v, nextIdx[0]);
        nextIdx[0]++;
        stack.push(v);
        onStack.add(v);

        for (CycleStep st : adj.getOrDefault(v, List.of())) {
            AEKey w = st.inKey;
            if (!index.containsKey(w)) {
                tarjanVisit(w, adj, index, lowlink, stack, onStack, sccs, nextIdx);
                lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
            } else if (onStack.contains(w)) {
                lowlink.put(v, Math.min(lowlink.get(v), index.get(w)));
            }
        }

        if (lowlink.get(v).equals(index.get(v))) {
            Set<AEKey> comp = new HashSet<>();
            while (true) {
                AEKey w = stack.pop();
                onStack.remove(w);
                comp.add(w);
                if (w.equals(v)) break;
            }
            sccs.add(comp);
        }
    }

    private static void dfsCycles(
            AEKey anchor,
            AEKey current,
            Set<AEKey> scc,
            Map<AEKey, List<CycleStep>> revAdj,
            List<CycleStep> path,
            Set<AEKey> onPath,
            List<List<CycleStep>> found,
            long deadline
    ) {
        if (found.size() >= MAX_CYCLES || path.size() >= MAX_CYCLE_LEN || System.nanoTime() >= deadline) {
            return;
        }
        for (CycleStep st : revAdj.getOrDefault(current, List.of())) {
            AEKey next = st.inKey;
            if (!scc.contains(next)) continue;
            if (next.equals(anchor)) {
                List<CycleStep> cyc = new ArrayList<>(path.size() + 1);
                cyc.addAll(path);
                cyc.add(st);
                // Reverse so cycle flows forward: inKey -> outKey -> ... -> anchor
                Collections.reverse(cyc);
                found.add(cyc);
                if (found.size() >= MAX_CYCLES) return;
                continue;
            }
            if (onPath.contains(next)) continue;
            path.add(st);
            onPath.add(next);
            dfsCycles(anchor, next, scc, revAdj, path, onPath, found, deadline);
            onPath.remove(next);
            path.removeLast();
        }
    }

    // ==================== Exact Cycle Balancing & Evaluation ====================

    private static SomniumCyclicPlan evaluateCycle(
            AEKey targetKey,
            long targetAmount,
            List<CycleStep> cycle,
            Map<AEKey, List<PatternEdge>> producers,
            KeyCounter networkStock,
            long deadline
    ) {
        int k = cycle.size();
        if (k == 0) return null;

        // Solve exact rational multipliers r[0..k-1] along forward cycle K_0 -> K_1 -> ... -> K_0
        Rational[] mult = new Rational[k];
        mult[0] = Rational.ONE;
        for (int i = 1; i < k; i++) {
            CycleStep prev = cycle.get(i - 1);
            CycleStep cur = cycle.get(i);
            mult[i] = mult[i - 1].mul(BigInteger.valueOf(prev.produced), BigInteger.valueOf(cur.consumed));
        }

        // Scale to minimal positive integers via LCM of denominators / GCD of numerators
        BigInteger lcmDen = BigInteger.ONE;
        for (Rational r : mult) {
            lcmDen = lcm(lcmDen, r.den);
        }
        BigInteger[] mInt = new BigInteger[k];
        BigInteger gcdAll = null;
        for (int i = 0; i < k; i++) {
            mInt[i] = mult[i].num.multiply(lcmDen.divide(mult[i].den));
            if (mInt[i].signum() <= 0) return null;
            gcdAll = gcdAll == null ? mInt[i] : gcdAll.gcd(mInt[i]);
        }
        if (gcdAll != null && gcdAll.compareTo(BigInteger.ONE) > 0) {
            for (int i = 0; i < k; i++) {
                mInt[i] = mInt[i].divide(gcdAll);
            }
        }

        // Compute net delta per key for 1 balanced loop
        Map<AEKey, BigInteger> delta = new LinkedHashMap<>();
        for (int i = 0; i < k; i++) {
            PatternEdge edge = cycle.get(i).edge;
            BigInteger mi = mInt[i];
            for (var in : edge.inputs.entrySet()) {
                delta.merge(in.getKey(), BigInteger.valueOf(in.getValue()).multiply(mi).negate(), BigInteger::add);
            }
            for (var out : edge.outputs.entrySet()) {
                delta.merge(out.getKey(), BigInteger.valueOf(out.getValue()).multiply(mi), BigInteger::add);
            }
        }

        AEKey anchorKey = cycle.get(0).inKey;
        BigInteger anchorDelta = delta.getOrDefault(anchorKey, BigInteger.ZERO);
        BigInteger targetDelta = delta.getOrDefault(targetKey, BigInteger.ZERO);

        boolean zeroDelta = false;
        BigInteger loops;
        BigInteger seedRequired;
        long deliveredTarget;

        if (targetDelta.signum() > 0 && anchorDelta.signum() >= 0) {
            // Net-positive growth cycle OR byproduct cycle
            loops = ceilDiv(BigInteger.valueOf(targetAmount), targetDelta);
            seedRequired = BigInteger.valueOf(cycle.get(0).consumed).multiply(mInt[0]);
            deliveredTarget = targetAmount;
        } else if (targetKey.equals(anchorKey) && anchorDelta.signum() == 0) {
            // Zero-delta round-trip cycle (A -> B -> A): execute requested loops while conserving seed
            BigInteger perLoopFlow = BigInteger.valueOf(cycle.get(0).consumed).multiply(mInt[0]);
            if (perLoopFlow.signum() <= 0) return null;
            zeroDelta = true;
            loops = ceilDiv(BigInteger.valueOf(targetAmount), perLoopFlow);
            seedRequired = perLoopFlow;
            deliveredTarget = Math.min(clampLong(seedRequired), targetAmount);
        } else {
            return null;
        }

        // Guard against absurd overflow loops
        if (loops.signum() <= 0 || loops.compareTo(BigInteger.valueOf(Long.MAX_VALUE / 4)) > 0) {
            return null;
        }

        // Verify all non-anchor cycle intermediates are non-negative
        for (int i = 1; i < k; i++) {
            AEKey inter = cycle.get(i).inKey;
            if (!inter.equals(anchorKey) && delta.getOrDefault(inter, BigInteger.ZERO).signum() < 0) {
                return null;
            }
        }

        // Aggregate pattern run counts, seed demand, and external input demands
        Map<IPatternDetails, Long> patternTimes = new LinkedHashMap<>();
        for (int i = 0; i < k; i++) {
            BigInteger runs = mInt[i].multiply(loops);
            if (runs.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) >= 0) return null;
            patternTimes.merge(cycle.get(i).edge.pattern, runs.longValueExact(), SomniumCyclePlanner::satAdd);
        }

        KeyCounter workingStock = new KeyCounter();
        workingStock.addAll(networkStock);
        KeyCounter usedItems = new KeyCounter();
        KeyCounter missingItems = new KeyCounter();
        KeyCounter seedItems = new KeyCounter();

        long seedLong = clampLong(seedRequired);
        seedItems.add(anchorKey, seedLong);
        long availSeed = workingStock.get(anchorKey);
        if (InfiniteSupplyHelper.isInfiniteAmount(availSeed)) {
            usedItems.set(anchorKey, InfiniteSupplyHelper.satAddFinite(usedItems.get(anchorKey), seedLong));
        } else {
            long drawnSeed = Math.min(availSeed, seedLong);
            if (drawnSeed > 0L) {
                workingStock.remove(anchorKey, drawnSeed);
                usedItems.add(anchorKey, drawnSeed);
            }
            if (drawnSeed < seedLong) {
                missingItems.add(anchorKey, seedLong - drawnSeed);
            }
        }

        // Resolve external inputs (delta < 0) from remaining stock or acyclic sub-crafting
        Set<AEKey> cycleKeySet = new HashSet<>();
        for (CycleStep st : cycle) {
            cycleKeySet.add(st.inKey);
            cycleKeySet.add(st.outKey);
        }

        for (var e : delta.entrySet()) {
            if (e.getValue().signum() >= 0) continue;
            AEKey extKey = e.getKey();
            long extNeeded = clampLong(e.getValue().negate().multiply(loops));
            if (extNeeded <= 0L) continue;
            resolveDemand(extKey, extNeeded, producers, workingStock, usedItems, missingItems,
                    patternTimes, cycleKeySet, 0, deadline);
        }

        List<AEKey> chain = new ArrayList<>(k + 1);
        for (CycleStep st : cycle) {
            chain.add(st.inKey);
        }
        chain.add(anchorKey);

        SomniumCyclicPlan.CycleSummary summary = new SomniumCyclicPlan.CycleSummary(
                anchorKey,
                seedLong,
                loops.longValueExact(),
                zeroDelta ? 0L : clampLong(targetDelta),
                k,
                zeroDelta,
                chain
        );

        long bytes = computeBytes(usedItems, missingItems, patternTimes);
        return new SomniumCyclicPlan(
                new GenericStack(targetKey, Math.max(1L, deliveredTarget)),
                bytes,
                !missingItems.isEmpty(),
                false,
                usedItems,
                new KeyCounter(),
                missingItems,
                patternTimes,
                true,
                zeroDelta,
                seedItems,
                List.of(summary)
        );
    }

    // ==================== Bounded Acyclic DAG Resolver (Exact BigInteger) ====================

    private static SomniumCyclicPlan solveAcyclicDagBig(
            AEKey targetKey,
            BigInteger targetAmountBig,
            Map<AEKey, List<PatternEdge>> producers,
            KeyCounter networkStock,
            long deadline
    ) {
        if (!producers.containsKey(targetKey)) {
            return null;
        }
        Set<AEKey> infiniteKeys = new HashSet<>();
        Map<AEKey, BigInteger> workingStock = new HashMap<>();
        for (var e : networkStock) {
            long v = e.getLongValue();
            if (InfiniteSupplyHelper.isInfiniteAmount(v)) {
                infiniteKeys.add(e.getKey());
            } else if (v > 0L) {
                workingStock.put(e.getKey(), BigInteger.valueOf(v));
            }
        }
        Map<AEKey, BigInteger> exactUsed = new LinkedHashMap<>();
        Map<AEKey, BigInteger> exactMissing = new LinkedHashMap<>();
        Map<IPatternDetails, BigInteger> exactPatternTimes = new LinkedHashMap<>();

        boolean ok = resolveCraftOnlyBig(targetKey, targetAmountBig, producers, workingStock, infiniteKeys,
                exactUsed, exactMissing, exactPatternTimes, new HashSet<>(), 0, deadline);
        if (!ok && exactPatternTimes.isEmpty()) {
            return null;
        }

        // Compute exact BigInteger required bytes
        BigInteger exactBytes = BigInteger.ZERO;
        for (BigInteger v : exactUsed.values()) {
            if (v.signum() > 0) exactBytes = exactBytes.add(v);
        }
        for (BigInteger v : exactMissing.values()) {
            if (v.signum() > 0) exactBytes = exactBytes.add(v);
        }
        for (var e : exactPatternTimes.entrySet()) {
            BigInteger runs = e.getValue();
            for (GenericStack out : e.getKey().getOutputs()) {
                if (out != null && out.amount() > 0L) {
                    exactBytes = exactBytes.add(BigInteger.valueOf(out.amount()).multiply(runs));
                }
            }
        }
        if (exactBytes.signum() <= 0) {
            exactBytes = BigInteger.ONE;
        }

        // Build clamped 64-bit AE2 ICraftingPlan views
        KeyCounter usedCounter = new KeyCounter();
        for (var e : exactUsed.entrySet()) {
            if (e.getValue().signum() > 0) {
                usedCounter.set(e.getKey(), clampLong(e.getValue()));
            }
        }
        KeyCounter missingCounter = new KeyCounter();
        for (var e : exactMissing.entrySet()) {
            if (e.getValue().signum() > 0) {
                missingCounter.set(e.getKey(), clampLong(e.getValue()));
            }
        }
        Map<IPatternDetails, Long> clampedPatternTimes = new LinkedHashMap<>();
        for (var e : exactPatternTimes.entrySet()) {
            if (e.getValue().signum() > 0) {
                clampedPatternTimes.put(e.getKey(), clampLong(e.getValue()));
            }
        }

        return new SomniumCyclicPlan(
                new GenericStack(targetKey, clampLong(targetAmountBig)),
                clampLong(exactBytes),
                !exactMissing.isEmpty(),
                false,
                usedCounter,
                new KeyCounter(),
                missingCounter,
                clampedPatternTimes,
                false,
                false,
                new KeyCounter(),
                List.of(),
                targetAmountBig,
                exactBytes,
                exactPatternTimes,
                exactUsed,
                exactMissing
        );
    }

    private static boolean resolveCraftOnlyBig(
            AEKey key,
            BigInteger amount,
            Map<AEKey, List<PatternEdge>> producers,
            Map<AEKey, BigInteger> stock,
            Set<AEKey> infiniteKeys,
            Map<AEKey, BigInteger> used,
            Map<AEKey, BigInteger> missing,
            Map<IPatternDetails, BigInteger> patternTimes,
            Set<AEKey> activeStack,
            int depth,
            long deadline
    ) {
        if (depth > MAX_DAG_DEPTH || activeStack.contains(key) || System.nanoTime() >= deadline) {
            missing.merge(key, amount, BigInteger::add);
            return false;
        }
        List<PatternEdge> list = producers.get(key);
        if (list == null || list.isEmpty()) {
            missing.merge(key, amount, BigInteger::add);
            return false;
        }
        PatternEdge chosen = list.getFirst();
        long perRunOut = chosen.outputs.getOrDefault(key, 0L);
        if (perRunOut <= 0L) {
            missing.merge(key, amount, BigInteger::add);
            return false;
        }
        BigInteger runs = ceilDiv(amount, BigInteger.valueOf(perRunOut));
        patternTimes.merge(chosen.pattern, runs, BigInteger::add);

        activeStack.add(key);
        for (var cat : chosen.reusableCatalysts.entrySet()) {
            // Non-consumed catalyst: only require 1x seed (not multiplied by runs)
            BigInteger catNeed = BigInteger.valueOf(cat.getValue());
            BigInteger alreadyUsed = used.getOrDefault(cat.getKey(), BigInteger.ZERO);
            if (alreadyUsed.compareTo(catNeed) < 0) {
                resolveDemandBig(cat.getKey(), catNeed.subtract(alreadyUsed), producers, stock, infiniteKeys,
                        used, missing, patternTimes, activeStack, depth + 1, deadline);
            }
        }
        for (var in : chosen.inputs.entrySet()) {
            long perRunIn = in.getValue();
            if (perRunIn <= 0L) continue;
            BigInteger need = BigInteger.valueOf(perRunIn).multiply(runs);
            resolveDemandBig(in.getKey(), need, producers, stock, infiniteKeys,
                    used, missing, patternTimes, activeStack, depth + 1, deadline);
        }
        activeStack.remove(key);
        return true;
    }

    private static void resolveDemandBig(
            AEKey key,
            BigInteger amount,
            Map<AEKey, List<PatternEdge>> producers,
            Map<AEKey, BigInteger> stock,
            Set<AEKey> infiniteKeys,
            Map<AEKey, BigInteger> used,
            Map<AEKey, BigInteger> missing,
            Map<IPatternDetails, BigInteger> patternTimes,
            Set<AEKey> activeStack,
            int depth,
            long deadline
    ) {
        if (infiniteKeys.contains(key)) {
            // Inexhaustible supply from Creative / Infinity cell: satisfy full BigInteger demand without depleting stock!
            used.merge(key, amount, BigInteger::add);
            return;
        }
        BigInteger avail = stock.getOrDefault(key, BigInteger.ZERO);
        BigInteger take = avail.min(amount);
        if (take.signum() > 0) {
            BigInteger left = avail.subtract(take);
            if (left.signum() > 0) {
                stock.put(key, left);
            } else {
                stock.remove(key);
            }
            used.merge(key, take, BigInteger::add);
        }
        BigInteger rem = amount.subtract(take);
        if (rem.signum() <= 0) {
            return;
        }
        if (depth > MAX_DAG_DEPTH || activeStack.contains(key) || System.nanoTime() >= deadline
                || !producers.containsKey(key)) {
            missing.merge(key, rem, BigInteger::add);
            return;
        }
        resolveCraftOnlyBig(key, rem, producers, stock, infiniteKeys, used, missing, patternTimes, activeStack, depth, deadline);
    }

    private static boolean resolveCraftOnly(
            AEKey key,
            long amount,
            Map<AEKey, List<PatternEdge>> producers,
            KeyCounter stock,
            KeyCounter used,
            KeyCounter missing,
            Map<IPatternDetails, Long> patternTimes,
            Set<AEKey> activeStack,
            int depth,
            long deadline
    ) {
        if (depth > MAX_DAG_DEPTH || activeStack.contains(key) || System.nanoTime() >= deadline) {
            missing.add(key, amount);
            return false;
        }
        List<PatternEdge> list = producers.get(key);
        if (list == null || list.isEmpty()) {
            missing.add(key, amount);
            return false;
        }
        PatternEdge chosen = list.getFirst();
        long perRunOut = chosen.outputs.getOrDefault(key, 0L);
        if (perRunOut <= 0L) {
            missing.add(key, amount);
            return false;
        }
        long runs = (amount + perRunOut - 1L) / perRunOut;
        patternTimes.merge(chosen.pattern, runs, SomniumCyclePlanner::satAdd);

        activeStack.add(key);
        for (var cat : chosen.reusableCatalysts.entrySet()) {
            // Non-consumed catalyst: only require 1x seed (not multiplied by runs)
            if (used.get(cat.getKey()) < cat.getValue()) {
                long needCat = cat.getValue() - used.get(cat.getKey());
                resolveDemand(cat.getKey(), needCat, producers, stock, used, missing, patternTimes, activeStack, depth + 1, deadline);
            }
        }
        for (var in : chosen.inputs.entrySet()) {
            long perRunIn = in.getValue();
            if (perRunIn > 0L && runs > Long.MAX_VALUE / perRunIn) {
                if (InfiniteSupplyHelper.isInfiniteAmount(stock.get(in.getKey()))) {
                    used.set(in.getKey(), Long.MAX_VALUE);
                    continue;
                }
                missing.add(in.getKey(), Long.MAX_VALUE);
                continue;
            }
            long need = satMul(perRunIn, runs);
            resolveDemand(in.getKey(), need, producers, stock, used, missing, patternTimes, activeStack, depth + 1, deadline);
        }
        activeStack.remove(key);
        return true;
    }

    private static void resolveDemand(
            AEKey key,
            long amount,
            Map<AEKey, List<PatternEdge>> producers,
            KeyCounter stock,
            KeyCounter used,
            KeyCounter missing,
            Map<IPatternDetails, Long> patternTimes,
            Set<AEKey> activeStack,
            int depth,
            long deadline
    ) {
        long avail = stock.get(key);
        if (InfiniteSupplyHelper.isInfiniteAmount(avail)) {
            // Inexhaustible supply from Creative / Infinity cell: satisfy full demand without depleting stock!
            used.set(key, InfiniteSupplyHelper.satAddFinite(used.get(key), amount));
            return;
        }
        long take = Math.min(avail, amount);
        if (take > 0L) {
            stock.remove(key, take);
            used.add(key, take);
        }
        long rem = amount - take;
        if (rem <= 0L) {
            return;
        }
        if (depth > MAX_DAG_DEPTH || activeStack.contains(key) || System.nanoTime() >= deadline
                || !producers.containsKey(key)) {
            missing.add(key, rem);
            return;
        }
        resolveCraftOnly(key, rem, producers, stock, used, missing, patternTimes, activeStack, depth, deadline);
    }

    // ==================== Math Helpers ====================

    private static long computeBytes(KeyCounter used, KeyCounter missing, Map<IPatternDetails, Long> patternTimes) {
        long bytes = 0L;
        for (var e : used) {
            bytes = satAdd(bytes, e.getLongValue());
        }
        for (var e : missing) {
            bytes = satAdd(bytes, e.getLongValue());
        }
        for (var e : patternTimes.entrySet()) {
            long runs = e.getValue();
            for (GenericStack out : e.getKey().getOutputs()) {
                if (out != null && out.amount() > 0L) {
                    bytes = satAdd(bytes, satMul(out.amount(), runs));
                }
            }
        }
        return Math.max(1L, bytes);
    }

    private static BigInteger lcm(BigInteger a, BigInteger b) {
        if (a.signum() == 0 || b.signum() == 0) return BigInteger.ZERO;
        return a.divide(a.gcd(b)).multiply(b).abs();
    }

    private static BigInteger ceilDiv(BigInteger num, BigInteger den) {
        BigInteger[] qr = num.divideAndRemainder(den);
        return qr[1].signum() > 0 ? qr[0].add(BigInteger.ONE) : qr[0];
    }

    private static long clampLong(BigInteger v) {
        if (v == null || v.signum() <= 0) return 0L;
        if (v.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) >= 0) return Long.MAX_VALUE;
        return v.longValueExact();
    }

    private static long satAdd(long a, long b) {
        long r = a + b;
        return ((a ^ r) & (b ^ r)) < 0L ? Long.MAX_VALUE : r;
    }

    private static long satMul(long a, long b) {
        if (a <= 0L || b <= 0L) return 0L;
        if (a > Long.MAX_VALUE / b) return Long.MAX_VALUE;
        return a * b;
    }
}
