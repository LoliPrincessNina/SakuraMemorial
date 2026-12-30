package com.sakurarina.sakuramemorial.compat.external;

import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Pure-reflection Forbidden &amp; Arcanus (forbidden_arcanus) recipe adapter (zero compile-time dependency).
 * Supports:
 * - Hephaestus Forge split into 5 independent tier modules (Tier 1 ~ Tier 5) on Sakura Dreamweaver,
 *   enforcing each ritual's required forge_tier &lt;= moduleTier and strict AE key essence ratios:
 *     1 Aureal     = 1  radiant_gleam
 *     1 Soul       = 10 abyssal_dread
 *     1 Experience = 1  chrono_echo
 *     1 Blood      = 1  vitality_prima
 * - Dreamweaver essence conversion recipes (Blank Module) turning any F&amp;A essence item or
 *   essence storage container directly into the corresponding Sakura Memorial AE key.
 * - Clibano Combustion multiblock smelting.
 */
public final class ForbiddenArcanusRecipeCompat {

    public static final String MOD_ID = "forbidden_arcanus";
    public static final long AUREAL_RATIO = 1L;
    public static final long SOULS_RATIO = 10L;
    public static final long EXPERIENCE_RATIO = 1L;
    public static final long BLOOD_RATIO = 1L;

    private static final ResourceKey<Registry<Object>> RITUAL_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(MOD_ID, "hephaestus_forge/ritual"));

    private static final double ESSENCE_CONVERSION_ENERGY = 800.0;
    private static final int ESSENCE_CONVERSION_TIME = 20;

    private ForbiddenArcanusRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Strict Essence -> AEKey Mapping ====================

    @Nullable
    public static GenericStack mapEssence(String essenceTypeName, int amount) {
        if (essenceTypeName == null || amount <= 0) {
            return null;
        }
        return switch (essenceTypeName.toLowerCase(Locale.ROOT)) {
            case "aureal" -> new GenericStack(SakuraMemorialKey.RADIANT_GLEAM, amount * AUREAL_RATIO);
            case "souls" -> new GenericStack(SakuraMemorialKey.ABYSSAL_DREAD, amount * SOULS_RATIO);
            case "experience" -> new GenericStack(SakuraMemorialKey.CHRONO_ECHO, amount * EXPERIENCE_RATIO);
            case "blood" -> new GenericStack(SakuraMemorialKey.VITALITY_PRIMA, amount * BLOOD_RATIO);
            default -> null;
        };
    }

    private static List<GenericStack> extractRequiredEssenceKeys(Object ritual) {
        List<GenericStack> keys = new ArrayList<>();
        Object reqs = invokeNoArg(ritual, "requirements");
        if (reqs == null) {
            return keys;
        }
        Object essences = invokeNoArg(reqs, "essences");
        if (essences == null) {
            return keys;
        }
        int aureal = extractInt(invokeNoArg(essences, "aureal"), 0);
        int souls = extractInt(invokeNoArg(essences, "souls"), 0);
        int experience = extractInt(invokeNoArg(essences, "experience"), 0);
        int blood = extractInt(invokeNoArg(essences, "blood"), 0);
        if (aureal > 0) {
            keys.add(new GenericStack(SakuraMemorialKey.RADIANT_GLEAM, aureal * AUREAL_RATIO));
        }
        if (souls > 0) {
            keys.add(new GenericStack(SakuraMemorialKey.ABYSSAL_DREAD, souls * SOULS_RATIO));
        }
        if (experience > 0) {
            keys.add(new GenericStack(SakuraMemorialKey.CHRONO_ECHO, experience * EXPERIENCE_RATIO));
        }
        if (blood > 0) {
            keys.add(new GenericStack(SakuraMemorialKey.VITALITY_PRIMA, blood * BLOOD_RATIO));
        }
        return keys;
    }

    // ==================== Hephaestus Forge (Tier 1 ~ Tier 5 on Sakura Dreamweaver) ====================

    public static Optional<MachineDynamicMatch> matchHephaestusForge(
            Level level,
            int moduleTier,
            ItemStackHandler inputItems,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        Optional<Registry<Object>> regOpt = level.registryAccess().registry(RITUAL_REGISTRY_KEY);
        if (regOpt.isEmpty()) {
            return Optional.empty();
        }
        for (Map.Entry<ResourceKey<Object>, Object> entry : regOpt.get().entrySet()) {
            Object ritual = entry.getValue();
            try {
                int reqTier = extractRequiredForgeTier(ritual);
                if (reqTier > moduleTier) {
                    continue;
                }
                Ingredient mainIng = extractIngredient(invokeNoArg(ritual, "mainIngredient"));
                if (mainIng == null || mainIng.isEmpty()) {
                    continue;
                }
                ItemStack out = extractRitualResult(ritual, mainIng);
                if (out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(out)) {
                    continue;
                }
                List<GenericStack> reqKeys = extractRequiredEssenceKeys(ritual);
                if (!reqKeys.isEmpty() && keyIn == null) {
                    continue;
                }
                int keyBatch = maxParallel;
                boolean hasAllKeys = true;
                for (GenericStack req : reqKeys) {
                    long avail = keyIn.getAmountOf(req.what());
                    if (avail < req.amount()) {
                        hasAllKeys = false;
                        break;
                    }
                    keyBatch = (int) Math.min(keyBatch, avail / req.amount());
                }
                if (!hasAllKeys || keyBatch <= 0) {
                    continue;
                }

                List<Ingredient> allIngs = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                allIngs.add(mainIng);
                counts.add(1);
                Object inputsObj = invokeNoArg(ritual, "inputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object ri : list) {
                        Ingredient ing = extractIngredient(invokeNoArg(ri, "ingredient"));
                        int amt = Math.max(1, extractInt(invokeNoArg(ri, "amount"), 1));
                        if (ing != null && !ing.isEmpty()) {
                            allIngs.add(ing);
                            counts.add(amt);
                        }
                    }
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, allIngs, counts);
                if (consumed == null) {
                    continue;
                }
                int itemBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int maxBatch = Math.min(itemBatch, keyBatch);
                double energy = 1600.0 * Math.max(1, reqTier);
                int time = Math.min(200, Math.max(40, extractInt(invokeNoArg(ritual, "duration"), 100) / 5));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, List.of(), List.of())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        final List<GenericStack> reqKeysCopy = List.copyOf(reqKeys);
                        return Optional.of(new MachineDynamicMatch(energy, time, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            if (keyIn != null) {
                                for (GenericStack req : reqKeysCopy) {
                                    int slot = keyIn.findSlot(req.what());
                                    if (slot >= 0) {
                                        keyIn.extract(slot, req.what(), req.amount() * finalBatch, Actionable.MODULATE);
                                    }
                                }
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), List.of(), List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver Essence Item -> AEKey Conversion ====================

    public static Optional<MachineDynamicMatch> matchEssenceConversion(
            ItemStackHandler inputItems,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        try {
            Class<?> essenceHelper = Class.forName("com.stal111.forbidden_arcanus.common.essence.EssenceHelper");
            Method getEssenceValue = essenceHelper.getMethod("getEssenceValue", ItemStack.class);
            Method getEssenceStorage = essenceHelper.getMethod("getEssenceStorage", ItemStack.class);

            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                if (stack.isEmpty() || stack.is(Items.EXPERIENCE_BOTTLE)) {
                    continue;
                }
                // 1. Direct essence_value items (EssenceDataInput: arcane crystal dust, souls, experience bottle, etc.)
                Object optVal = getEssenceValue.invoke(null, stack);
                if (optVal instanceof Optional<?> opt && opt.isPresent()) {
                    GenericStack mapped = mapEssenceValueObject(opt.get());
                    if (mapped != null) {
                        int maxBatch = Math.min(maxParallel, stack.getCount());
                        for (int b = maxBatch; b >= 1; b--) {
                            GenericStack outKey = new GenericStack(mapped.what(), mapped.amount() * b);
                            if (sink.canFit(List.of(), List.of(), List.of(outKey))) {
                                final int finalSlot = slot;
                                final int finalBatch = b;
                                final GenericStack finalOut = outKey;
                                return Optional.of(new MachineDynamicMatch(
                                        ESSENCE_CONVERSION_ENERGY,
                                        ESSENCE_CONVERSION_TIME,
                                        finalBatch,
                                        () -> {
                                            inputItems.extractItem(finalSlot, finalBatch, false);
                                            sink.deliver(List.of(), List.of(), List.of(finalOut));
                                        }
                                ));
                            }
                        }
                    }
                }

                // 2. EssenceStorage containers (EssenceStorageInput: blood_test_tube, essence_utrem_jar, etc.)
                Object optStorage = getEssenceStorage.invoke(null, stack);
                if (optStorage instanceof Optional<?> opt && opt.isPresent()) {
                    Object storage = opt.get();
                    Object valObj = invokeNoArg(storage, "value");
                    GenericStack mapped = mapEssenceValueObject(valObj);
                    if (mapped != null) {
                        ItemStack remainder = createEmptiedStorageRemainder(stack);
                        List<ItemStack> itemOuts = remainder.isEmpty() ? List.of() : List.of(remainder);
                        if (sink.canFit(itemOuts, List.of(), List.of(mapped))) {
                            final int finalSlot = slot;
                            final List<ItemStack> finalItemOuts = itemOuts;
                            final GenericStack finalOut = mapped;
                            return Optional.of(new MachineDynamicMatch(
                                    ESSENCE_CONVERSION_ENERGY,
                                    ESSENCE_CONVERSION_TIME,
                                    1,
                                    () -> {
                                        inputItems.extractItem(finalSlot, 1, false);
                                        sink.deliver(finalItemOuts, List.of(), List.of(finalOut));
                                    }
                            ));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectEssenceConversionJeiRecipes() {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient blankModule = Ingredient.of(ModItems.BLANK_MODULE.get());
        try {
            Class<?> essenceHelper = Class.forName("com.stal111.forbidden_arcanus.common.essence.EssenceHelper");
            Method getEssenceValue = essenceHelper.getMethod("getEssenceValue", ItemStack.class);

            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.EXPERIENCE_BOTTLE) {
                    continue;
                }
                ItemStack sample = item.getDefaultInstance();
                if (sample.isEmpty()) {
                    continue;
                }
                Object optVal = getEssenceValue.invoke(null, sample);
                if (!(optVal instanceof Optional<?> opt) || opt.isEmpty()) {
                    continue;
                }
                GenericStack mapped = mapEssenceValueObject(opt.get());
                if (mapped == null) {
                    continue;
                }
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                        SakuraMemorial.MOD_ID,
                        "dreamweaver_fa_essence/" + itemId.getNamespace() + "_" + itemId.getPath()
                );
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        blankModule,
                        Optional.empty(),
                        List.of(SizedIngredient.of(item, 1)),
                        Optional.empty(),
                        List.of(),
                        Optional.empty(),
                        ESSENCE_CONVERSION_ENERGY,
                        ESSENCE_CONVERSION_TIME,
                        null,
                        null
                ).withGenericKeyOutputs(List.of(mapped)).withRecipeId(recipeId));
            }

            // Also expose filled Blood Test Tube -> vitality_prima (3,000 Blood = 3,000 vitality_prima) + empty Test Tube
            Item bloodTubeItem = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MOD_ID, "blood_test_tube"));
            Item emptyTubeItem = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MOD_ID, "test_tube"));
            if (bloodTubeItem != Items.AIR) {
                Class<?> essenceTypeClass = Class.forName("com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType");
                Object bloodEnum = essenceTypeClass.getMethod("valueOf", String.class).invoke(null, "BLOOD");
                int maxBlood = 3000;
                try {
                    Class<?> bloodTubeClass = Class.forName("com.stal111.forbidden_arcanus.common.item.BloodTestTubeItem");
                    maxBlood = bloodTubeClass.getField("MAX_BLOOD").getInt(null);
                } catch (Throwable ignored) {
                }
                Method createStorageItem = essenceHelper.getMethod("createStorageItem", Item.class, essenceTypeClass, int.class, int.class);
                Object filledStackObj = createStorageItem.invoke(null, bloodTubeItem, bloodEnum, maxBlood, maxBlood);
                if (filledStackObj instanceof ItemStack filledStack && !filledStack.isEmpty()) {
                    List<ItemStack> outItems = emptyTubeItem != Items.AIR ? List.of(new ItemStack(emptyTubeItem, 1)) : List.of();
                    results.add(new SakuraJeiRecipe(
                            SakuraMachineType.SAKURA_DREAMWEAVER,
                            SakuraMachineMode.DREAMWEAVING,
                            blankModule,
                            Optional.empty(),
                            List.of(new SizedIngredient(net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false, filledStack), 1)),
                            Optional.empty(),
                            outItems,
                            Optional.empty(),
                            ESSENCE_CONVERSION_ENERGY,
                            ESSENCE_CONVERSION_TIME,
                            null,
                            null
                    ).withGenericKeyOutputs(List.of(new GenericStack(SakuraMemorialKey.VITALITY_PRIMA, maxBlood * BLOOD_RATIO)))
                            .withRecipeId(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "dreamweaver_fa_essence/blood_test_tube")));
                }
            }
        } catch (Throwable ignored) {
        }
        return results;
    }

    @Nullable
    private static GenericStack mapEssenceValueObject(@Nullable Object essenceValue) {
        if (essenceValue == null) {
            return null;
        }
        int amount = extractInt(invokeNoArg(essenceValue, "amount"), 0);
        if (amount <= 0) {
            return null;
        }
        Object typeObj = invokeNoArg(essenceValue, "type");
        if (typeObj == null) {
            return null;
        }
        Object serialized = invokeNoArg(typeObj, "getSerializedName");
        String typeName = serialized instanceof String s ? s : typeObj.toString();
        return mapEssence(typeName, amount);
    }

    private static ItemStack createEmptiedStorageRemainder(ItemStack input) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(input.getItem());
        if (MOD_ID.equals(id.getNamespace())) {
            if ("blood_test_tube".equals(id.getPath())) {
                Item emptyTube = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MOD_ID, "test_tube"));
                if (emptyTube != Items.AIR) {
                    return new ItemStack(emptyTube, 1);
                }
            } else if ("essence_utrem_jar".equals(id.getPath())) {
                Item emptyJar = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MOD_ID, "utrem_jar"));
                if (emptyJar != Items.AIR) {
                    return new ItemStack(emptyJar, 1);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    // ==================== Clibano Combustion ====================

    public static Optional<MachineDynamicMatch> matchClibanoCombustion(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "forbidden_arcanus:clibano_combustion")) {
            Recipe<?> recipe = holder.value();
            try {
                NonNullList<Ingredient> ings = recipe.getIngredients();
                List<Ingredient> valid = new ArrayList<>();
                List<Integer> cnts = new ArrayList<>();
                for (Ingredient ing : ings) {
                    if (ing != null && !ing.isEmpty()) {
                        valid.add(ing);
                        cnts.add(1);
                    }
                }
                if (valid.isEmpty()) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out == null || out.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(out)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, valid, cnts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int time = Math.max(20, extractInt(invokeNoArg(recipe, "getDefaultCookingTime"), 80));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, time, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectHephaestusForgeJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        Optional<Registry<Object>> regOpt = level.registryAccess().registry(RITUAL_REGISTRY_KEY);
        if (regOpt.isEmpty()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        for (Map.Entry<ResourceKey<Object>, Object> entry : regOpt.get().entrySet()) {
            Object ritual = entry.getValue();
            try {
                int reqTier = Math.max(1, Math.min(5, extractRequiredForgeTier(ritual)));
                Ingredient mainIng = extractIngredient(invokeNoArg(ritual, "mainIngredient"));
                if (mainIng == null || mainIng.isEmpty()) continue;
                ItemStack out = extractRitualResult(ritual, mainIng);
                if (out.isEmpty()) continue;

                List<SizedIngredient> inputs = new ArrayList<>();
                inputs.add(new SizedIngredient(mainIng, 1));
                Object inputsObj = invokeNoArg(ritual, "inputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object ri : list) {
                        Ingredient ing = extractIngredient(invokeNoArg(ri, "ingredient"));
                        int amt = Math.max(1, extractInt(invokeNoArg(ri, "amount"), 1));
                        if (ing != null && !ing.isEmpty()) {
                            inputs.add(new SizedIngredient(ing, amt));
                        }
                    }
                }
                List<GenericStack> reqKeys = extractRequiredEssenceKeys(ritual);
                ResourceLocation group = groupForTier(reqTier);
                Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        fn,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        1600.0 * reqTier,
                        60,
                        null,
                        null
                ).withGenericKeyInputs(reqKeys).withRecipeId(entry.getKey().location()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectClibanoJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.FA_CLIBANO_COMBUSTION);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "forbidden_arcanus:clibano_combustion")) {
            Recipe<?> recipe = holder.value();
            try {
                List<SizedIngredient> inputs = new ArrayList<>();
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing != null && !ing.isEmpty()) {
                        inputs.add(new SizedIngredient(ing, 1));
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (inputs.isEmpty() || out == null || out.isEmpty()) continue;
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_CALCINER,
                        SakuraMachineMode.SMELTING,
                        fn,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out.copy()),
                        Optional.empty(),
                        1200.0,
                        80,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Helpers ====================

    private static ResourceLocation groupForTier(int tier) {
        return switch (tier) {
            case 1 -> ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_1;
            case 2 -> ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_2;
            case 3 -> ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_3;
            case 4 -> ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_4;
            default -> ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_5;
        };
    }

    private static int extractRequiredForgeTier(Object ritual) {
        Object reqs = invokeNoArg(ritual, "requirements");
        if (reqs == null) return 1;
        Object tierPred = invokeNoArg(reqs, "tier");
        if (tierPred == null) return 1;
        if (tierPred instanceof Number n) return n.intValue();
        Object t = invokeNoArg(tierPred, "tier");
        if (t instanceof Number n) return n.intValue();
        return 1;
    }

    private static ItemStack extractRitualResult(Object ritual, Ingredient mainIng) {
        Object resObj = invokeNoArg(ritual, "result");
        if (resObj == null) return ItemStack.EMPTY;
        String clsName = resObj.getClass().getSimpleName();
        // Skip in-world forge tier upgrade rituals
        if (clsName.contains("UpgradeTier")) {
            return ItemStack.EMPTY;
        }
        ItemStack sampleMain = ItemStack.EMPTY;
        ItemStack[] items = mainIng.getItems();
        if (items.length > 0) {
            sampleMain = items[0].copy();
        }
        try {
            Method m = resObj.getClass().getMethod("getResultItem", ItemStack.class);
            m.setAccessible(true);
            Object r = m.invoke(resObj, sampleMain);
            if (r instanceof ItemStack is && !is.isEmpty()) {
                return is.copy();
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private static Ingredient extractIngredient(@Nullable Object o) {
        if (o instanceof Ingredient ing) return ing;
        if (o instanceof SizedIngredient si) return si.ingredient();
        return null;
    }

    private static int extractInt(@Nullable Object o, int fallback) {
        return o instanceof Number n ? n.intValue() : fallback;
    }

    private static boolean matchesWhitelist(ItemStack out) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        return target == null || target.isEmpty() || GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
    }

    @Nullable
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
