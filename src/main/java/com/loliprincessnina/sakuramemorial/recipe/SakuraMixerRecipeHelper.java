package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.brewing.BrewingRecipe;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Brewing engine & JEI recipe collector for Sakura Mixer (繁櫻混合儀).
 * - Adapts all vanilla and modded {@link PotionBrewing} recipes without Blaze Powder fuel.
 * - Supports the special Water Filling recipe: 3x Glass Bottle + 1000 mB Water -> 3x Water Bottle.
 * - Requires all 3 bottle input slots (slots 1, 2, 3) to contain identical items before processing.
 */
public final class SakuraMixerRecipeHelper {

    public static final int REAGENT_SLOT = 0;
    public static final int BOTTLE_SLOT_START = 1;
    public static final int BOTTLE_SLOT_COUNT = 3;

    public static final int WATER_FILL_AMOUNT_MB = 1000;
    public static final double WATER_FILL_ENERGY = 400.0;
    public static final int WATER_FILL_TICKS = 40;

    public static final double BREWING_ENERGY = 1000.0;
    public static final int BREWING_TICKS = 100;

    private SakuraMixerRecipeHelper() {
    }

    public static boolean isBottleInput(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            return true;
        }
        return level != null && level.potionBrewing().isInput(stack);
    }

    public static boolean isReagentInput(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return level != null && level.potionBrewing().isIngredient(stack);
    }

    public static Optional<MachineDynamicMatch> matchMixer(
            Level level,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (level == null || inputItems.getSlots() < 4) {
            return Optional.empty();
        }

        ItemStack b1 = inputItems.getStackInSlot(1);
        ItemStack b2 = inputItems.getStackInSlot(2);
        ItemStack b3 = inputItems.getStackInSlot(3);

        // Must have all 3 bottle slots occupied by identical items
        if (b1.isEmpty() || b2.isEmpty() || b3.isEmpty()) {
            return Optional.empty();
        }
        if (!ItemStack.isSameItemSameComponents(b1, b2) || !ItemStack.isSameItemSameComponents(b1, b3)) {
            return Optional.empty();
        }

        int minBottles = Math.min(b1.getCount(), Math.min(b2.getCount(), b3.getCount()));

        // 1. Special Water Filling Recipe: 3x Glass Bottle + 1000 mB Water -> 3x Water Bottle
        if (b1.is(Items.GLASS_BOTTLE)
                && !inputFluidTank.isEmpty()
                && inputFluidTank.getFluid().getFluid() == Fluids.WATER
                && inputFluidTank.getFluidAmount() >= WATER_FILL_AMOUNT_MB) {
            int fluidBatches = inputFluidTank.getFluidAmount() / WATER_FILL_AMOUNT_MB;
            int maxBatch = Math.min(maxParallel, Math.min(minBottles, fluidBatches));
            ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> outputs = List.of(
                        waterBottle.copyWithCount(b),
                        waterBottle.copyWithCount(b),
                        waterBottle.copyWithCount(b)
                );
                if (sink.canFit(outputs, Optional.empty())) {
                    final int finalBatch = b;
                    final ItemStack outTemplate = waterBottle.copy();
                    return Optional.of(new MachineDynamicMatch(
                            WATER_FILL_ENERGY,
                            WATER_FILL_TICKS,
                            finalBatch,
                            () -> {
                                inputItems.extractItem(1, finalBatch, false);
                                inputItems.extractItem(2, finalBatch, false);
                                inputItems.extractItem(3, finalBatch, false);
                                inputFluidTank.drain(WATER_FILL_AMOUNT_MB * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(List.of(
                                        outTemplate.copyWithCount(finalBatch),
                                        outTemplate.copyWithCount(finalBatch),
                                        outTemplate.copyWithCount(finalBatch)
                                ), Optional.empty());
                            }
                    ));
                }
            }
            return Optional.empty();
        }

        // 2. Vanilla & Modded PotionBrewing recipes
        ItemStack reagent = inputItems.getStackInSlot(REAGENT_SLOT);
        if (reagent.isEmpty()) {
            return Optional.empty();
        }

        PotionBrewing brewing = level.potionBrewing();
        // NOTE: In MC 1.21.1, hasMix(bottle, reagent) and mix(reagent, bottle) have swapped parameter orders!
        if (!brewing.hasMix(b1, reagent)) {
            return Optional.empty();
        }
        ItemStack outSingle = brewing.mix(reagent, b1.copyWithCount(1));
        if (outSingle.isEmpty() || ItemStack.isSameItemSameComponents(outSingle, b1)) {
            return Optional.empty();
        }

        int maxBatch = Math.min(maxParallel, Math.min(reagent.getCount(), minBottles));
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> outputs = List.of(
                    outSingle.copyWithCount(b),
                    outSingle.copyWithCount(b),
                    outSingle.copyWithCount(b)
            );
            if (sink.canFit(outputs, Optional.empty())) {
                final int finalBatch = b;
                final ItemStack outTemplate = outSingle.copy();
                return Optional.of(new MachineDynamicMatch(
                        BREWING_ENERGY,
                        BREWING_TICKS,
                        finalBatch,
                        () -> {
                            inputItems.extractItem(REAGENT_SLOT, finalBatch, false);
                            inputItems.extractItem(1, finalBatch, false);
                            inputItems.extractItem(2, finalBatch, false);
                            inputItems.extractItem(3, finalBatch, false);
                            sink.deliver(List.of(
                                    outTemplate.copyWithCount(finalBatch),
                                    outTemplate.copyWithCount(finalBatch),
                                    outTemplate.copyWithCount(finalBatch)
                            ), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    /**
     * Collects all Sakura Mixer JEI recipes:
     * 1. Special Water Filling recipe (3x Glass Bottle + 1000 mB Water -> 3x Water Bottle)
     * 2. All vanilla potion mixes, container mixes, and NeoForge IBrewingRecipe entries.
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> recipes = new ArrayList<>();
        if (level == null) {
            return recipes;
        }

        ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);

        // 1. Special Water Filling recipe (slot 0 = empty, slots 1..3 = Glass Bottle, tank = 1000mB Water)
        SizedIngredient glassBottle = SizedIngredient.of(Items.GLASS_BOTTLE, 1);
        recipes.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_MIXER,
                SakuraMachineMode.BREWING,
                Ingredient.EMPTY,
                Optional.empty(),
                List.of(
                        new SizedIngredient(Ingredient.EMPTY, 1),
                        glassBottle,
                        glassBottle,
                        glassBottle
                ),
                Optional.of(SizedFluidIngredient.of(Fluids.WATER, WATER_FILL_AMOUNT_MB)),
                List.of(waterBottle.copy(), waterBottle.copy(), waterBottle.copy()),
                Optional.empty(),
                WATER_FILL_ENERGY,
                WATER_FILL_TICKS,
                null,
                null
        ));

        PotionBrewing brewing = level.potionBrewing();
        Set<String> seenKeys = new HashSet<>();

        // 2. Vanilla & modded PotionBrewing mixes (potionMixes + containerMixes via reflection)
        try {
            List<Ingredient> containers = readField(brewing, "containers");
            List<?> potionMixes = readField(brewing, "potionMixes");
            List<?> containerMixes = readField(brewing, "containerMixes");

            List<Item> containerItems = new ArrayList<>();
            if (containers != null) {
                for (Ingredient c : containers) {
                    for (ItemStack st : c.getItems()) {
                        if (!st.isEmpty() && !containerItems.contains(st.getItem())) {
                            containerItems.add(st.getItem());
                        }
                    }
                }
            }
            if (containerItems.isEmpty()) {
                containerItems.add(Items.POTION);
                containerItems.add(Items.SPLASH_POTION);
                containerItems.add(Items.LINGERING_POTION);
            }

            // Collect reachable potions (starting with Water + any mix outputs)
            Set<Holder<Potion>> knownPotions = new HashSet<>();
            knownPotions.add(Potions.WATER);
            if (potionMixes != null) {
                for (Object mixObj : potionMixes) {
                    Holder<Potion> from = invokeRecordAccessor(mixObj, "from");
                    Ingredient ingredient = invokeRecordAccessor(mixObj, "ingredient");
                    Holder<Potion> to = invokeRecordAccessor(mixObj, "to");
                    if (from == null || ingredient == null || ingredient.isEmpty() || to == null) {
                        continue;
                    }
                    knownPotions.add(from);
                    knownPotions.add(to);
                    for (Item container : containerItems) {
                        ItemStack inBottle = PotionContents.createItemStack(container, from);
                        ItemStack outBottle = PotionContents.createItemStack(container, to);
                        addBrewingJeiRecipe(recipes, seenKeys, ingredient, inBottle, outBottle);
                    }
                }
            }

            if (containerMixes != null) {
                for (Object mixObj : containerMixes) {
                    Holder<Item> fromItem = invokeRecordAccessor(mixObj, "from");
                    Ingredient ingredient = invokeRecordAccessor(mixObj, "ingredient");
                    Holder<Item> toItem = invokeRecordAccessor(mixObj, "to");
                    if (fromItem == null || ingredient == null || ingredient.isEmpty() || toItem == null) {
                        continue;
                    }
                    for (Holder<Potion> potion : knownPotions) {
                        ItemStack inBottle = PotionContents.createItemStack(fromItem.value(), potion);
                        ItemStack outBottle = PotionContents.createItemStack(toItem.value(), potion);
                        addBrewingJeiRecipe(recipes, seenKeys, ingredient, inBottle, outBottle);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 3. NeoForge IBrewingRecipe entries (e.g. modded BrewingRecipe instances)
        try {
            for (IBrewingRecipe custom : brewing.getRecipes()) {
                if (custom instanceof BrewingRecipe br) {
                    Ingredient input = br.getInput();
                    Ingredient ingredient = br.getIngredient();
                    ItemStack output = br.getOutput();
                    if (input.isEmpty() || ingredient.isEmpty() || output.isEmpty()) {
                        continue;
                    }
                    for (ItemStack inStack : input.getItems()) {
                        if (!inStack.isEmpty()) {
                            addBrewingJeiRecipe(recipes, seenKeys, ingredient, inStack.copyWithCount(1), output.copyWithCount(1));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return recipes;
    }

    private static void addBrewingJeiRecipe(
            List<SakuraJeiRecipe> recipes,
            Set<String> seenKeys,
            Ingredient reagent,
            ItemStack inBottle,
            ItemStack outBottle
    ) {
        if (reagent.isEmpty() || inBottle.isEmpty() || outBottle.isEmpty()) {
            return;
        }
        String key = stackKey(reagent) + "|" + stackKey(inBottle) + "|" + stackKey(outBottle);
        if (!seenKeys.add(key)) {
            return;
        }
        SizedIngredient bottleIng = new SizedIngredient(Ingredient.of(inBottle), 1);
        recipes.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_MIXER,
                SakuraMachineMode.BREWING,
                Ingredient.EMPTY,
                Optional.empty(),
                List.of(
                        new SizedIngredient(reagent, 1),
                        bottleIng,
                        bottleIng,
                        bottleIng
                ),
                Optional.empty(),
                List.of(outBottle.copy(), outBottle.copy(), outBottle.copy()),
                Optional.empty(),
                BREWING_ENERGY,
                BREWING_TICKS,
                null,
                null
        ));
    }

    private static String stackKey(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String comps = stack.getComponents().toString();
        return id + comps;
    }

    private static String stackKey(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return "empty";
        }
        StringBuilder sb = new StringBuilder();
        for (ItemStack st : items) {
            sb.append(BuiltInRegistries.ITEM.getKey(st.getItem())).append(',');
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static <T> T readField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    @SuppressWarnings("unchecked")
    private static <T> T invokeRecordAccessor(Object recordObj, String methodName) throws Exception {
        Method m = recordObj.getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        return (T) m.invoke(recordObj);
    }
}
