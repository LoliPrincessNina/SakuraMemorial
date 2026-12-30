package com.sakurarina.sakuramemorial.compat.external;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.crafting.pattern.AECraftingPattern;
import appeng.crafting.pattern.AEProcessingPattern;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Soft-dependency bridge for converting standard AE2 patterns into addon-specific patterns
 * directly inside the Mnemosyne Terminal's Pattern Encoding tab:
 * <ul>
 *   <li>0: AdvancedAE ({@code advanced_ae:adv_processing_pattern}) with per-input direction mapping</li>
 *   <li>1: AE2CS ({@code ae2cs:resonating_pattern})</li>
 *   <li>2: AE2LT ({@code ae2lt:overload_pattern}) with per-slot {@code MatchMode.ID_ONLY} ignore-NBT toggles</li>
 *   <li>3: Some Useless Things ({@code useless_mod:omniversal_pattern}, wireless terminal bound target)</li>
 * </ul>
 */
public final class AddonPatternConverterBridge {

    public static final int TARGET_ADVANCED_AE = 0;
    public static final int TARGET_AE2CS = 1;
    public static final int TARGET_AE2LT = 2;
    public static final int TARGET_USELESS_MOD = 3;

    public static final String NBT_USELESS_TARGET_POS = "UselessConvPos";
    public static final String NBT_USELESS_TARGET_DIM = "UselessConvDim";

    public record ConvertOutcome(boolean success, ItemStack result, Component message) {
        public static ConvertOutcome ok(ItemStack stack, Component msg) {
            return new ConvertOutcome(true, stack, msg);
        }

        public static ConvertOutcome fail(Component msg) {
            return new ConvertOutcome(false, ItemStack.EMPTY, msg);
        }
    }

    private AddonPatternConverterBridge() {
    }

    public static boolean isAdvancedAeLoaded() {
        return ModList.get().isLoaded("advanced_ae");
    }

    public static boolean isAe2csLoaded() {
        return ModList.get().isLoaded("ae2cs");
    }

    public static boolean isAe2ltLoaded() {
        return ModList.get().isLoaded("ae2lt");
    }

    public static boolean isUselessModLoaded() {
        return ModList.get().isLoaded("useless_mod");
    }

    public static boolean isAnyLoaded() {
        return isAdvancedAeLoaded() || isAe2csLoaded() || isAe2ltLoaded() || isUselessModLoaded();
    }

    public static boolean tryBindUselessTarget(ItemStack terminalStack, Level level, BlockPos pos) {
        if (!isUselessModLoaded() || terminalStack.isEmpty() || level.isClientSide) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return false;
        }
        String clsName = be.getClass().getName();
        boolean isMoldHub = clsName.contains("useless")
                && (clsName.contains("MoldHub") || clsName.contains("AlloyFurnace"));
        if (!isMoldHub) {
            return false;
        }
        CustomData existing = terminalStack.get(ModDataComponents.MNEMOSYNE_WORK_STATE.get());
        CompoundTag tag = existing != null ? existing.copyTag() : new CompoundTag();
        tag.putLong(NBT_USELESS_TARGET_POS, pos.asLong());
        tag.putString(NBT_USELESS_TARGET_DIM, level.dimension().location().toString());
        terminalStack.set(ModDataComponents.MNEMOSYNE_WORK_STATE.get(), CustomData.of(tag));
        return true;
    }

    public static ConvertOutcome convert(
            int target,
            ServerLevel level,
            ItemStack sourcePattern,
            @Nullable CompoundTag persistedWorkState,
            boolean isWireless) {
        return convert(target, level, sourcePattern, persistedWorkState, isWireless, null);
    }

    public static ConvertOutcome convert(
            int target,
            ServerLevel level,
            ItemStack sourcePattern,
            @Nullable CompoundTag persistedWorkState,
            boolean isWireless,
            @Nullable String options) {
        if (sourcePattern.isEmpty() || !PatternDetailsHelper.isEncodedPattern(sourcePattern)) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.need_pattern"));
        }
        return switch (target) {
            case TARGET_ADVANCED_AE -> convertAdvancedAe(level, sourcePattern, options);
            case TARGET_AE2CS -> convertAe2cs(sourcePattern);
            case TARGET_AE2LT -> convertAe2lt(level, sourcePattern, options);
            case TARGET_USELESS_MOD -> convertUselessMod(level, sourcePattern, persistedWorkState, isWireless);
            default -> ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.unknown_target"));
        };
    }

    /**
     * Converts to AdvancedAE processing pattern.
     * {@code options} format: {@code "dir:0=north,1=up,..."} mapping sparse input slot index to {@link Direction}.
     */
    private static ConvertOutcome convertAdvancedAe(ServerLevel level, ItemStack source, @Nullable String options) {
        if (!isAdvancedAeLoaded()) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.mod_missing", "AdvancedAE"));
        }
        IPatternDetails details = PatternDetailsHelper.decodePattern(source, level);
        if (!(details instanceof AEProcessingPattern proc)) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.adv_ae.processing_only"));
        }
        try {
            HashMap<AEKey, Direction> dirMap = new HashMap<>();
            if (options != null && options.startsWith("dir:")) {
                List<GenericStack> sparseInputs = proc.getSparseInputs();
                // Build dense non-null list to match UI slot ordering
                List<AEKey> nonNullKeys = sparseInputs.stream()
                        .filter(gs -> gs != null && gs.what() != null)
                        .map(GenericStack::what)
                        .toList();
                String body = options.substring(4);
                for (String token : body.split(",")) {
                    int eq = token.indexOf('=');
                    if (eq <= 0 || eq >= token.length() - 1) continue;
                    try {
                        int idx = Integer.parseInt(token.substring(0, eq).trim());
                        Direction dir = Direction.byName(token.substring(eq + 1).trim().toLowerCase(Locale.ROOT));
                        if (dir != null && idx >= 0 && idx < nonNullKeys.size()) {
                            dirMap.put(nonNullKeys.get(idx), dir);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            Class<?> encoderCls = Class.forName("net.pedroksl.advanced_ae.common.patterns.AdvPatternDetailsEncoder");
            Method encode = encoderCls.getMethod("encodeProcessingPattern", List.class, List.class, HashMap.class);
            Object res = encode.invoke(null, proc.getSparseInputs(), proc.getSparseOutputs(), dirMap);
            if (res instanceof ItemStack out && !out.isEmpty()) {
                return ConvertOutcome.ok(out, Component.translatable("message.sakuramemorial.pattern_conv.adv_ae.ok"));
            }
        } catch (Throwable t) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.failed",
                    "AdvancedAE", t.getClass().getSimpleName()));
        }
        return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.empty_result", "AdvancedAE"));
    }

    private static ConvertOutcome convertAe2cs(ItemStack source) {
        if (!isAe2csLoaded()) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.mod_missing", "AE2CS"));
        }
        try {
            Class<?> detailsCls = Class.forName("io.github.lounode.ae2cs.common.me.crafting.ResonatingPatternDetails");
            Method encode = detailsCls.getMethod("encode", ItemStack.class);
            Object res = encode.invoke(null, source);
            if (res instanceof ItemStack out && !out.isEmpty()) {
                return ConvertOutcome.ok(out, Component.translatable("message.sakuramemorial.pattern_conv.ae2cs.ok"));
            }
        } catch (Throwable t) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.ae2cs.fail"));
        }
        return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.empty_result", "AE2CS"));
    }

    /**
     * Converts to AE2LT Overload Pattern.
     * {@code options} format: {@code "in:0,2;out:0"} listing 0-based input/output slot indices to toggle to {@code MatchMode.ID_ONLY}.
     */
    private static ConvertOutcome convertAe2lt(ServerLevel level, ItemStack source, @Nullable String options) {
        if (!isAe2ltLoaded()) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.mod_missing", "AE2LT"));
        }
        try {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2lt:overload_pattern"));
            if (item == Items.AIR) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.failed",
                        "AE2LT", "ae2lt:overload_pattern"));
            }
            Class<?> parserCls = Class.forName("com.moakiee.ae2lt.overload.runtime.pattern.PatternDefinitionParser");
            Object parsed = null;
            for (Method m : parserCls.getMethods()) {
                if (m.getParameterCount() == 2 && m.getParameterTypes()[0] == ItemStack.class
                        && Level.class.isAssignableFrom(m.getParameterTypes()[1])) {
                    Object r = m.invoke(null, source, level);
                    parsed = (r instanceof Optional<?> opt) ? opt.orElse(null) : r;
                    if (parsed != null) break;
                }
            }
            if (parsed == null) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.ae2lt.parse_fail"));
            }
            Class<?> editStateCls = Class.forName("com.moakiee.ae2lt.overload.runtime.pattern.OverloadPatternEditState");
            Method fromPattern = null;
            for (Method m : editStateCls.getMethods()) {
                if ("fromPattern".equals(m.getName()) && m.getParameterCount() == 3) {
                    fromPattern = m;
                    break;
                }
            }
            if (fromPattern == null) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.failed",
                        "AE2LT", "API"));
            }
            Object state = fromPattern.invoke(null, parsed, null, false);

            // Apply per-slot ignore-NBT (ID_ONLY) toggles from options ("in:0,1;out:0")
            if (options != null && !options.isEmpty()) {
                Set<Integer> toggleIns = new HashSet<>();
                Set<Integer> toggleOuts = new HashSet<>();
                for (String part : options.split(";")) {
                    if (part.startsWith("in:")) {
                        parseIndexList(part.substring(3), toggleIns);
                    } else if (part.startsWith("out:")) {
                        parseIndexList(part.substring(4), toggleOuts);
                    }
                }
                if (!toggleIns.isEmpty()) {
                    Method toggleIn = editStateCls.getMethod("toggleInputMode", int.class);
                    for (int idx : toggleIns) {
                        state = toggleIn.invoke(state, idx);
                    }
                }
                if (!toggleOuts.isEmpty()) {
                    Method toggleOut = editStateCls.getMethod("toggleOutputMode", int.class);
                    for (int idx : toggleOuts) {
                        state = toggleOut.invoke(state, idx);
                    }
                }
            }

            Object encodedOverload = editStateCls.getMethod("toEncodedPattern").invoke(state);

            Class<?> snapshotCls = Class.forName("com.moakiee.ae2lt.overload.runtime.pattern.SourcePatternSnapshot");
            Object snapshot = null;
            for (Method m : snapshotCls.getMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == ItemStack.class) {
                    Object r = m.invoke(null, source);
                    snapshot = (r instanceof Optional<?> opt) ? opt.orElse(null) : r;
                    if (snapshot != null) break;
                }
            }
            Class<?> hostKindCls = Class.forName("com.moakiee.ae2lt.overload.runtime.pattern.PatternExecutionHostKind");
            Object hostKind = hostKindCls.getEnumConstants()[0];

            Class<?> payloadCls = Class.forName("com.moakiee.ae2lt.overload.runtime.pattern.OverloadPatternPayload");
            Object payload = payloadCls.getConstructors()[0].newInstance(hostKind, snapshot, encodedOverload);

            Method createStack = item.getClass().getMethod("createStack", payloadCls);
            Object res = createStack.invoke(item, payload);
            if (res instanceof ItemStack out && !out.isEmpty()) {
                return ConvertOutcome.ok(out, Component.translatable("message.sakuramemorial.pattern_conv.ae2lt.ok"));
            }
        } catch (Throwable t) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.failed",
                    "AE2LT", t.getClass().getSimpleName()));
        }
        return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.empty_result", "AE2LT"));
    }

    private static void parseIndexList(String csv, Set<Integer> out) {
        if (csv == null || csv.isEmpty()) return;
        for (String tok : csv.split(",")) {
            String t = tok.trim();
            if (t.isEmpty()) continue;
            try {
                int v = Integer.parseInt(t);
                if (v >= 0) out.add(v);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static ConvertOutcome convertUselessMod(
            ServerLevel level,
            ItemStack source,
            @Nullable CompoundTag workState,
            boolean isWireless) {
        if (!isUselessModLoaded()) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.mod_missing", "Useless Mod"));
        }
        if (!isWireless) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.wireless_only"));
        }
        if (workState == null || !workState.contains(NBT_USELESS_TARGET_POS)
                || !workState.contains(NBT_USELESS_TARGET_DIM)) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.not_bound"));
        }
        try {
            BlockPos targetPos = BlockPos.of(workState.getLong(NBT_USELESS_TARGET_POS));
            ResourceLocation dimId = ResourceLocation.tryParse(workState.getString(NBT_USELESS_TARGET_DIM));
            if (dimId == null || level.getServer() == null) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.invalid_dim"));
            }
            ServerLevel targetLevel = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimId));
            if (targetLevel == null || !targetLevel.isLoaded(targetPos)) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.unloaded"));
            }
            BlockEntity be = targetLevel.getBlockEntity(targetPos);
            if (be == null) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.missing_target"));
            }

            Map<?, ?> moldsMap = extractUselessMolds(be);
            Class<?> moldMatcherCls = Class.forName("com.sorrowmist.useless.content.recipe.MoldMatcher");
            Object preparedMolds = moldMatcherCls.getMethod("prepare", Map.class).invoke(null, moldsMap);

            IPatternDetails details = PatternDetailsHelper.decodePattern(source, targetLevel);
            if (details == null) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.decode_fail"));
            }

            Class<?> selectorCls = Class.forName(
                    "com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternRecipeSelector");
            Class<?> preparedCls = Class.forName("com.sorrowmist.useless.content.recipe.MoldMatcher$PreparedMolds");
            Optional<?> entryOpt;
            if (details instanceof AECraftingPattern craftingPattern) {
                Method selCraft = selectorCls.getMethod("selectCrafting", Level.class, AECraftingPattern.class,
                        preparedCls);
                entryOpt = (Optional<?>) selCraft.invoke(null, targetLevel, craftingPattern, preparedMolds);
            } else {
                Method sel = selectorCls.getMethod("select", Level.class, IPatternDetails.class, preparedCls);
                entryOpt = (Optional<?>) sel.invoke(null, targetLevel, details, preparedMolds);
            }
            if (entryOpt == null || entryOpt.isEmpty()) {
                return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.useless.no_match"));
            }

            Class<?> entryCls = Class.forName("com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeCatalog$Entry");
            Class<?> encCls = Class.forName(
                    "com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternEncoding");
            Method encode = encCls.getMethod("encode", ItemStack.class, IPatternDetails.class, entryCls, Level.class);
            Object res = encode.invoke(null, source, details, entryOpt.get(), targetLevel);
            if (res instanceof ItemStack out && !out.isEmpty()) {
                return ConvertOutcome.ok(out, Component.translatable("message.sakuramemorial.pattern_conv.useless.ok"));
            }
        } catch (Throwable t) {
            return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.failed",
                    "Useless Mod", t.getClass().getSimpleName()));
        }
        return ConvertOutcome.fail(Component.translatable("message.sakuramemorial.pattern_conv.empty_result", "Useless Mod"));
    }

    private static Map<?, ?> extractUselessMolds(BlockEntity be) {
        for (String methodName : new String[] { "getInstalledMolds", "collectMolds", "getMoldCounts", "getMolds",
                "snapshotMolds" }) {
            try {
                Method m = be.getClass().getMethod(methodName);
                if (m.getParameterCount() == 0 && Map.class.isAssignableFrom(m.getReturnType())) {
                    Object res = m.invoke(be);
                    if (res instanceof Map<?, ?> map) {
                        return map;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Map.of();
    }
}
