package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.util.ModTags;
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
        List<ItemStack> itemOutputs,
        Optional<FluidStack> fluidOutput,
        double energy,
        int time
) implements Recipe<SakuraMachineRecipeInput> {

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
            ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(SakuraMachineRecipe::itemOutputs),
            FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(SakuraMachineRecipe::fluidOutput),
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
                ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(SakuraMachineRecipe::itemOutputs),
                FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(SakuraMachineRecipe::fluidOutput),
                Codec.DOUBLE.optionalFieldOf("energy", 16000.0).forGetter(SakuraMachineRecipe::energy),
                Codec.INT.optionalFieldOf("time", 200).forGetter(SakuraMachineRecipe::time)
        ).apply(instance, (mold, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput, energy, time) ->
                new SakuraMachineRecipe(fixedMachine, mold, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput, energy, time)));
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> SIZED_INGREDIENTS_STREAM_CODEC =
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> ITEM_STACKS_STREAM_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, SakuraMachineRecipe> STREAM_CODEC =
            StreamCodec.of(SakuraMachineRecipe::encode, SakuraMachineRecipe::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SakuraMachineRecipe recipe) {
        SakuraMachineType.STREAM_CODEC.encode(buf, recipe.machine);
        ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).encode(buf, recipe.mold);
        ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, recipe.catalyst);
        SIZED_INGREDIENTS_STREAM_CODEC.encode(buf, recipe.itemInputs);
        ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buf, recipe.fluidInput);
        ITEM_STACKS_STREAM_CODEC.encode(buf, recipe.itemOutputs);
        ByteBufCodecs.optional(FluidStack.STREAM_CODEC).encode(buf, recipe.fluidOutput);
        buf.writeDouble(recipe.energy);
        buf.writeVarInt(recipe.time);
    }

    private static SakuraMachineRecipe decode(RegistryFriendlyByteBuf buf) {
        SakuraMachineType machine = SakuraMachineType.STREAM_CODEC.decode(buf);
        Optional<ResourceLocation> mold = ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).decode(buf);
        Optional<Ingredient> catalyst = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
        List<SizedIngredient> itemInputs = SIZED_INGREDIENTS_STREAM_CODEC.decode(buf);
        Optional<SizedFluidIngredient> fluidInput = ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf);
        List<ItemStack> itemOutputs = ITEM_STACKS_STREAM_CODEC.decode(buf);
        Optional<FluidStack> fluidOutput = ByteBufCodecs.optional(FluidStack.STREAM_CODEC).decode(buf);
        double energy = buf.readDouble();
        int time = buf.readVarInt();
        return new SakuraMachineRecipe(machine, mold, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput, energy, time);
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
        if (this.fluidInput.isPresent() && !this.fluidInput.get().test(input.fluidInput())) {
            return false;
        }
        return matchItemInputs(input.itemInputs()) != null;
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
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            ItemStack st = available.get(i);
            remaining[i] = ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[available.size()];

        for (SizedIngredient req : this.itemInputs) {
            int needed = req.count();
            for (int i = 0; i < available.size() && needed > 0; i++) {
                ItemStack stack = available.get(i);
                if (remaining[i] > 0 && !stack.isEmpty() && req.ingredient().test(stack)) {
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
