package com.sakurarina.sakuramemorial.recipe;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.util.ModTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Unified, KubeJS-friendly machine recipe for all Sakura Memorial AE2 machines.
 * Specifies:
 * - {@code machine}: target machine ID
 * - {@code mold}: optional full item registry ID ({@code namespace:item_id}) required in the Function Slot
 * - {@code catalyst}: optional unconsumed catalyst item (for machines with a dedicated catalyst slot such as Germinator)
 * - {@code item_inputs}, {@code fluid_input}, {@code item_outputs}, {@code fluid_output}, {@code energy}, {@code time}
 */
public record SakuraMachineRecipe(
        SakuraMachineType machine,
        Optional<ResourceLocation> mold,
        Optional<Ingredient> catalyst,
        List<SizedIngredient> itemInputs,
        Optional<SizedFluidIngredient> fluidInput,
        List<SizedFluidIngredient> extraFluidInputs,
        List<ItemStack> itemOutputs,
        Optional<FluidStack> fluidOutput,
        List<GenericStack> genericKeyInputs,
        List<GenericStack> genericKeyOutputs,
        Optional<ChemicalStackSpec> chemicalInput,
        List<ChemicalStackSpec> extraChemicalInputs,
        Optional<ChemicalStackSpec> chemicalOutput,
        List<ChemicalStackSpec> extraChemicalOutputs,
        double energy,
        int time
) implements Recipe<SakuraMachineRecipeInput> {

    public SakuraMachineRecipe(
            SakuraMachineType machine,
            Optional<ResourceLocation> mold,
            Optional<Ingredient> catalyst,
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<SizedFluidIngredient> extraFluidInputs,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            double energy,
            int time
    ) {
        this(machine, mold, catalyst, itemInputs, fluidInput, extraFluidInputs, itemOutputs, fluidOutput,
                List.of(), List.of(), Optional.empty(), List.of(), Optional.empty(), List.of(), energy, time);
    }

    public SakuraMachineRecipe(
            SakuraMachineType machine,
            Optional<ResourceLocation> mold,
            Optional<Ingredient> catalyst,
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            double energy,
            int time
    ) {
        this(machine, mold, catalyst, itemInputs, fluidInput, List.of(), itemOutputs, fluidOutput,
                List.of(), List.of(), Optional.empty(), List.of(), Optional.empty(), List.of(), energy, time);
    }

    public List<ChemicalStackSpec> allChemicalInputs() {
        boolean hasSingle = chemicalInput.isPresent() && !chemicalInput.get().isEmpty();
        boolean hasExtra = extraChemicalInputs != null && !extraChemicalInputs.isEmpty();
        if (!hasSingle && !hasExtra) {
            return List.of();
        }
        List<ChemicalStackSpec> combined = new ArrayList<>();
        if (hasSingle) {
            combined.add(chemicalInput.get());
        }
        if (hasExtra) {
            for (ChemicalStackSpec spec : extraChemicalInputs) {
                if (spec != null && !spec.isEmpty()) {
                    combined.add(spec);
                }
            }
        }
        return combined;
    }

    public List<ChemicalStackSpec> allChemicalOutputs() {
        boolean hasSingle = chemicalOutput.isPresent() && !chemicalOutput.get().isEmpty();
        boolean hasExtra = extraChemicalOutputs != null && !extraChemicalOutputs.isEmpty();
        if (!hasSingle && !hasExtra) {
            return List.of();
        }
        List<ChemicalStackSpec> combined = new ArrayList<>();
        if (hasSingle) {
            combined.add(chemicalOutput.get());
        }
        if (hasExtra) {
            for (ChemicalStackSpec spec : extraChemicalOutputs) {
                if (spec != null && !spec.isEmpty()) {
                    combined.add(spec);
                }
            }
        }
        return combined;
    }

    public List<SizedFluidIngredient> allFluidInputs() {
        if (fluidInput.isEmpty() && extraFluidInputs.isEmpty()) {
            return List.of();
        }
        if (fluidInput.isPresent() && extraFluidInputs.isEmpty()) {
            return List.of(fluidInput.get());
        }
        if (fluidInput.isEmpty()) {
            return extraFluidInputs;
        }
        List<SizedFluidIngredient> combined = new ArrayList<>(1 + extraFluidInputs.size());
        combined.add(fluidInput.get());
        combined.addAll(extraFluidInputs);
        return combined;
    }

    /**
     * Lenient MapCodec for the "recipe_group" / "module" field: accepts missing key, explicit JSON null,
     * empty string, or any ResourceLocation string (a recipe_group ID, Fluid ID, Chemical ID, or Item ID).
     * Missing/null/blank values automatically fall back to {@code sakuramemorial:blank}.
     * Accepts {@code "recipe_group"}, {@code "module"}, or legacy {@code "mold"} on decode.
     */
    private static final MapCodec<Optional<ResourceLocation>> LENIENT_MODULE_CODEC = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString("recipe_group"));
        }

        @Override
        public <T> DataResult<Optional<ResourceLocation>> decode(DynamicOps<T> ops, MapLike<T> input) {
            T raw = input.get("recipe_group");
            if (raw == null) {
                raw = input.get("module");
            }
            if (raw == null) {
                raw = input.get("mold");
            }
            if (raw == null || raw.equals(ops.empty())) {
                return DataResult.success(Optional.empty());
            }
            DataResult<String> strRes = ops.getStringValue(raw);
            if (strRes.isError()) {
                return DataResult.success(Optional.empty());
            }
            String str = strRes.getOrThrow().trim();
            if (str.isEmpty()) {
                return DataResult.success(Optional.empty());
            }
            ResourceLocation parsed = ResourceLocation.tryParse(str);
            return DataResult.success(Optional.ofNullable(parsed));
        }

        @Override
        public <T> RecordBuilder<T> encode(Optional<ResourceLocation> value, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (value.isPresent()) {
                prefix.add("recipe_group", ops.createString(value.get().toString()));
            }
            return prefix;
        }
    };

    public static final MapCodec<SakuraMachineRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SakuraMachineType.CODEC.fieldOf("machine").forGetter(SakuraMachineRecipe::machine),
            LENIENT_MODULE_CODEC.forGetter(SakuraMachineRecipe::mold),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst").forGetter(SakuraMachineRecipe::catalyst),
            SizedIngredient.FLAT_CODEC.listOf().optionalFieldOf("item_inputs", List.of()).forGetter(SakuraMachineRecipe::itemInputs),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid_input").forGetter(SakuraMachineRecipe::fluidInput),
            SizedFluidIngredient.FLAT_CODEC.listOf().optionalFieldOf("fluid_inputs", List.of()).forGetter(SakuraMachineRecipe::extraFluidInputs),
            ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(SakuraMachineRecipe::itemOutputs),
            FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(SakuraMachineRecipe::fluidOutput),
            GenericStack.CODEC.listOf().optionalFieldOf("generic_key_inputs", List.of()).forGetter(SakuraMachineRecipe::genericKeyInputs),
            GenericStack.CODEC.listOf().optionalFieldOf("generic_key_outputs", List.of()).forGetter(SakuraMachineRecipe::genericKeyOutputs),
            ChemicalStackSpec.CODEC.optionalFieldOf("chemical_input").forGetter(SakuraMachineRecipe::chemicalInput),
            ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_inputs", List.of()).forGetter(SakuraMachineRecipe::extraChemicalInputs),
            ChemicalStackSpec.CODEC.optionalFieldOf("chemical_output").forGetter(SakuraMachineRecipe::chemicalOutput),
            ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_outputs", List.of()).forGetter(SakuraMachineRecipe::extraChemicalOutputs),
            Codec.DOUBLE.optionalFieldOf("energy", 16000.0).forGetter(SakuraMachineRecipe::energy),
            Codec.INT.optionalFieldOf("time", 200).forGetter(SakuraMachineRecipe::time)
    ).apply(instance, SakuraMachineRecipe::new));

    /**
     * Per-machine codec used by machine-specific serializers (e.g. {@code sakuramemorial:sakura_calciner}),
     * primarily for KubeJS {@code event.recipes.sakuramemorial.<machine_name>(...)} integration.
     */
    public static MapCodec<SakuraMachineRecipe> codecForMachine(SakuraMachineType fixedMachine) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                LENIENT_MODULE_CODEC.forGetter(SakuraMachineRecipe::mold),
                Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst").forGetter(SakuraMachineRecipe::catalyst),
                SizedIngredient.FLAT_CODEC.listOf().optionalFieldOf("item_inputs", List.of()).forGetter(SakuraMachineRecipe::itemInputs),
                SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid_input").forGetter(SakuraMachineRecipe::fluidInput),
                SizedFluidIngredient.FLAT_CODEC.listOf().optionalFieldOf("fluid_inputs", List.of()).forGetter(SakuraMachineRecipe::extraFluidInputs),
                ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(SakuraMachineRecipe::itemOutputs),
                FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(SakuraMachineRecipe::fluidOutput),
                GenericStack.CODEC.listOf().optionalFieldOf("generic_key_inputs", List.of()).forGetter(SakuraMachineRecipe::genericKeyInputs),
                GenericStack.CODEC.listOf().optionalFieldOf("generic_key_outputs", List.of()).forGetter(SakuraMachineRecipe::genericKeyOutputs),
                ChemicalStackSpec.CODEC.optionalFieldOf("chemical_input").forGetter(SakuraMachineRecipe::chemicalInput),
                ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_inputs", List.of()).forGetter(SakuraMachineRecipe::extraChemicalInputs),
                ChemicalStackSpec.CODEC.optionalFieldOf("chemical_output").forGetter(SakuraMachineRecipe::chemicalOutput),
                ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_outputs", List.of()).forGetter(SakuraMachineRecipe::extraChemicalOutputs),
                Codec.DOUBLE.optionalFieldOf("energy", 16000.0).forGetter(SakuraMachineRecipe::energy),
                Codec.INT.optionalFieldOf("time", 200).forGetter(SakuraMachineRecipe::time)
        ).apply(instance, (mold, catalyst, itemInputs, fluidInput, extraFluidInputs, itemOutputs, fluidOutput,
                           genericKeyInputs, genericKeyOutputs, chemicalInput, extraChemicalInputs,
                           chemicalOutput, extraChemicalOutputs, energy, time) ->
                new SakuraMachineRecipe(fixedMachine, mold, catalyst, itemInputs, fluidInput, extraFluidInputs,
                        itemOutputs, fluidOutput, genericKeyInputs, genericKeyOutputs,
                        chemicalInput, extraChemicalInputs, chemicalOutput, extraChemicalOutputs, energy, time)));
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> SIZED_INGREDIENTS_STREAM_CODEC =
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedFluidIngredient>> SIZED_FLUID_INGREDIENTS_STREAM_CODEC =
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> ITEM_STACKS_STREAM_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<GenericStack>> GENERIC_STACKS_STREAM_CODEC =
            GenericStack.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ChemicalStackSpec>> CHEMICAL_SPECS_STREAM_CODEC =
            ChemicalStackSpec.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, SakuraMachineRecipe> STREAM_CODEC =
            StreamCodec.of(SakuraMachineRecipe::encode, SakuraMachineRecipe::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SakuraMachineRecipe recipe) {
        SakuraMachineType.STREAM_CODEC.encode(buf, recipe.machine);
        ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).encode(buf, recipe.mold);
        ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, recipe.catalyst);
        SIZED_INGREDIENTS_STREAM_CODEC.encode(buf, recipe.itemInputs);
        ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buf, recipe.fluidInput);
        SIZED_FLUID_INGREDIENTS_STREAM_CODEC.encode(buf, recipe.extraFluidInputs);
        ITEM_STACKS_STREAM_CODEC.encode(buf, recipe.itemOutputs);
        ByteBufCodecs.optional(FluidStack.STREAM_CODEC).encode(buf, recipe.fluidOutput);
        GENERIC_STACKS_STREAM_CODEC.encode(buf, recipe.genericKeyInputs);
        GENERIC_STACKS_STREAM_CODEC.encode(buf, recipe.genericKeyOutputs);
        ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).encode(buf, recipe.chemicalInput);
        CHEMICAL_SPECS_STREAM_CODEC.encode(buf, recipe.extraChemicalInputs);
        ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).encode(buf, recipe.chemicalOutput);
        CHEMICAL_SPECS_STREAM_CODEC.encode(buf, recipe.extraChemicalOutputs);
        buf.writeDouble(recipe.energy);
        buf.writeVarInt(recipe.time);
    }

    private static SakuraMachineRecipe decode(RegistryFriendlyByteBuf buf) {
        SakuraMachineType machine = SakuraMachineType.STREAM_CODEC.decode(buf);
        Optional<ResourceLocation> mold = ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).decode(buf);
        Optional<Ingredient> catalyst = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
        List<SizedIngredient> itemInputs = SIZED_INGREDIENTS_STREAM_CODEC.decode(buf);
        Optional<SizedFluidIngredient> fluidInput = ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf);
        List<SizedFluidIngredient> extraFluidInputs = SIZED_FLUID_INGREDIENTS_STREAM_CODEC.decode(buf);
        List<ItemStack> itemOutputs = ITEM_STACKS_STREAM_CODEC.decode(buf);
        Optional<FluidStack> fluidOutput = ByteBufCodecs.optional(FluidStack.STREAM_CODEC).decode(buf);
        List<GenericStack> genericKeyInputs = GENERIC_STACKS_STREAM_CODEC.decode(buf);
        List<GenericStack> genericKeyOutputs = GENERIC_STACKS_STREAM_CODEC.decode(buf);
        Optional<ChemicalStackSpec> chemicalInput = ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).decode(buf);
        List<ChemicalStackSpec> extraChemicalInputs = CHEMICAL_SPECS_STREAM_CODEC.decode(buf);
        Optional<ChemicalStackSpec> chemicalOutput = ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).decode(buf);
        List<ChemicalStackSpec> extraChemicalOutputs = CHEMICAL_SPECS_STREAM_CODEC.decode(buf);
        double energy = buf.readDouble();
        int time = buf.readVarInt();
        return new SakuraMachineRecipe(machine, mold, catalyst, itemInputs, fluidInput, extraFluidInputs,
                itemOutputs, fluidOutput, genericKeyInputs, genericKeyOutputs,
                chemicalInput, extraChemicalInputs, chemicalOutput, extraChemicalOutputs, energy, time);
    }

    /**
     * Resolves the effective required Function Slot identifier (a {@code recipe_group} ID,
     * Fluid ID, Chemical ID, or regular Item ID).
     * Whenever omitted or blank, falls back to {@code sakuramemorial:blank}.
     */
    public ResourceLocation resolveEffectiveMoldId() {
        if (this.mold.isPresent()) {
            return this.mold.get();
        }
        return ModItems.BLANK_MODULE.getId();
    }

    /**
     * Resolves the display/matching {@link Ingredient} for this recipe's Function Slot requirement.
     */
    public Ingredient resolveFunctionIngredient() {
        ResourceLocation id = resolveEffectiveMoldId();
        if (ModItems.BLANK_MODULE.getId().equals(id)) {
            return Ingredient.of(ModItems.BLANK_MODULE.get());
        }
        // Known recipe_group -> filled module with that recipe_group component
        if (ModuleRecipeGroups.getInfo(id) != null) {
            return ModuleRecipeGroups.ingredientOf(id);
        }
        // Regular registered item (e.g. AE2 press, tiny_tnt)
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != Items.AIR) {
            return Ingredient.of(item);
        }
        // Registered fluid -> its bucket item for JEI/recipe book display if available
        var fluid = BuiltInRegistries.FLUID.get(id);
        if (fluid != null && fluid != net.minecraft.world.level.material.Fluids.EMPTY) {
            Item bucket = fluid.getBucket();
            if (bucket != Items.AIR) {
                return Ingredient.of(bucket);
            }
        }
        // Custom KJS recipe_group -> filled module with that recipe_group component
        return ModuleRecipeGroups.ingredientOf(id);
    }

    @Override
    public boolean matches(SakuraMachineRecipeInput input, Level level) {
        if (input.machineType() != this.machine) {
            return false;
        }
        if (this.machine.hasFunctionSlot() && !matchesMold(resolveEffectiveMoldId(), input.functionItem())) {
            return false;
        }
        if (this.catalyst.isPresent() && !matchesCatalyst(this.catalyst.get(), input.catalyst())) {
            return false;
        }
        List<SizedFluidIngredient> reqFluids = allFluidInputs();
        if (!reqFluids.isEmpty()) {
            if (!input.multiFluidInputs().isEmpty()) {
                if (matchMultiFluidInputs(input.multiFluidInputs()) == null) {
                    return false;
                }
            } else if (reqFluids.size() == 1) {
                if (!reqFluids.getFirst().test(input.fluidInput())) {
                    return false;
                }
            } else {
                return false;
            }
        }
        if (genericKeyInputs != null && !genericKeyInputs.isEmpty()) {
            for (GenericStack reqKey : genericKeyInputs) {
                if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                    continue;
                }
                if (input.getGenericKeyAmount(reqKey.what()) < reqKey.amount()) {
                    return false;
                }
            }
        }
        List<ChemicalStackSpec> reqChems = allChemicalInputs();
        if (!reqChems.isEmpty()) {
            for (ChemicalStackSpec reqChem : reqChems) {
                long avail = input.getChemicalAmount(reqChem.chemicalId());
                if (avail < reqChem.amount() && this.machine.hasGenericKeySlots()) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey != null) {
                        avail = input.getGenericKeyAmount(chemKey);
                    }
                }
                if (avail < reqChem.amount()) {
                    return false;
                }
            }
        }
        return matchItemInputs(input.itemInputs()) != null;
    }

    /**
     * Order-independent matching of all required fluids against a list of available FluidStacks
     * (used by Sakura Dreamweaver's multi-fluid generic AEKey grid).
     * Returns per-slot mB consumption counts, or null if unsatisfied.
     */
    public int[] matchMultiFluidInputs(List<FluidStack> available) {
        List<SizedFluidIngredient> reqFluids = allFluidInputs();
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            FluidStack fs = available.get(i);
            remaining[i] = (fs == null || fs.isEmpty()) ? 0 : fs.getAmount();
        }
        int[] consumed = new int[available.size()];
        for (SizedFluidIngredient req : reqFluids) {
            int needed = req.amount();
            for (int i = 0; i < available.size() && needed > 0; i++) {
                FluidStack fs = available.get(i);
                if (remaining[i] > 0 && fs != null && !fs.isEmpty() && req.ingredient().test(fs)) {
                    int take = Math.min(needed, remaining[i]);
                    remaining[i] -= take;
                    consumed[i] += take;
                    needed -= take;
                }
            }
            if (needed > 0) {
                return null;
            }
        }
        return consumed;
    }

    public static boolean matchesMold(ResourceLocation requiredMoldId, ItemStack providedFunctionItem) {
        return FunctionItemMatcher.matches(requiredMoldId, providedFunctionItem);
    }

    private static boolean matchesCatalyst(Ingredient required, ItemStack provided) {
        if (required.test(provided)) {
            return true;
        }
        if (isUniversalPress(provided)) {
            for (ItemStack candidate : required.getItems()) {
                if (isAnyPress(candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isUniversalPress(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.COSMILITE_PRESS.get())) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return "universal_press".equals(id.getPath());
    }

    public static boolean isAnyPress(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModTags.Items.PRESSES) || isUniversalPress(stack)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath();
        return path.endsWith("_press") || path.contains("inscriber_template");
    }

    /**
     * Finds per-slot consumption counts across the input slots in an order-independent way.
     * Returns null if any required {@link SizedIngredient} cannot be satisfied.
     */
    public int[] matchItemInputs(List<ItemStack> available) {
        return matchItemInputsForBatch(available, 1);
    }

    /**
     * Finds per-slot consumption counts across all input slots for {@code batch} crafts,
     * pooling matching items across multiple slots (handles unstackable items and multi-slot splits).
     * Returns null if any required {@link SizedIngredient} cannot be satisfied for {@code batch}.
     */
    public int[] matchItemInputsForBatch(List<ItemStack> available, int batch) {
        if (batch <= 0) {
            return null;
        }
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            ItemStack st = available.get(i);
            remaining[i] = ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[available.size()];

        for (SizedIngredient req : this.itemInputs) {
            long needed = (long) req.count() * batch;
            if (needed <= 0L) {
                continue;
            }
            for (int i = 0; i < available.size() && needed > 0L; i++) {
                ItemStack stack = available.get(i);
                if (remaining[i] > 0 && !stack.isEmpty() && req.ingredient().test(stack)) {
                    int take = (int) Math.min(needed, remaining[i]);
                    remaining[i] -= take;
                    consumed[i] += take;
                    needed -= take;
                }
            }
            if (needed > 0L) {
                return null;
            }
        }
        return consumed;
    }

    /**
     * Computes the maximum batch count {@code <= maxParallel} satisfiable by pooling matching items
     * across all input slots. Fast-paths non-overlapping ingredients in a single pass and falls back
     * to binary search if overlapping ingredients compete for the same slots.
     */
    public int computeMaxItemBatch(List<ItemStack> available, int maxParallel) {
        if (maxParallel <= 0) {
            return 0;
        }
        if (this.itemInputs.isEmpty()) {
            return maxParallel;
        }
        int hi = maxParallel;
        for (SizedIngredient req : this.itemInputs) {
            int reqCount = req.count();
            if (reqCount <= 0) {
                continue;
            }
            long totalAvail = 0L;
            for (ItemStack st : available) {
                if (!st.isEmpty() && !ModItems.isPlaceholder(st) && req.ingredient().test(st)) {
                    totalAvail += st.getCount();
                }
            }
            long possible = totalAvail / reqCount;
            if (possible <= 0L) {
                return 0;
            }
            hi = (int) Math.min(hi, possible);
        }
        if (hi <= 0) {
            return 0;
        }
        if (matchItemInputsForBatch(available, hi) != null) {
            return hi;
        }
        if (matchItemInputsForBatch(available, 1) == null) {
            return 0;
        }
        int lo = 1;
        int high = hi - 1;
        while (lo < high) {
            int mid = lo + ((high - lo + 1) >>> 1);
            if (matchItemInputsForBatch(available, mid) != null) {
                lo = mid;
            } else {
                high = mid - 1;
            }
        }
        return lo;
    }

    @Override
    public ItemStack assemble(SakuraMachineRecipeInput input, HolderLookup.Provider registries) {
        if (itemOutputs.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return itemOutputs.getFirst().copy();
    }

    public List<ItemStack> copyItemOutputs() {
        List<ItemStack> copies = new ArrayList<>(itemOutputs.size());
        for (ItemStack stack : itemOutputs) {
            if (!stack.isEmpty()) {
                copies.add(stack.copy());
            }
        }
        return copies;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return itemOutputs.isEmpty() ? ItemStack.EMPTY : itemOutputs.getFirst();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        if (this.machine.hasFunctionSlot()) {
            Ingredient fnIng = resolveFunctionIngredient();
            if (!fnIng.isEmpty()) {
                list.add(fnIng);
            }
        }
        catalyst.ifPresent(list::add);
        for (SizedIngredient sized : itemInputs) {
            list.add(sized.ingredient());
        }
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SAKURA_MACHINE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.SAKURA_MACHINE_TYPE.get();
    }
}
