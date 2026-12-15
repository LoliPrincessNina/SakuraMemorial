package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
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
 * Unified, fully customizable machine recipe for all 8 Sakura Memorial AE2 machines.
 * Supports arbitrary item inputs, optional unconsumed catalyst/template item,
 * optional fluid input, multiple item outputs, optional fluid output,
 * required machine mode, required AE energy, and processing time.
 */
public record SakuraMachineRecipe(
        SakuraMachineType machine,
        Optional<SakuraMachineMode> mode,
        Optional<Ingredient> catalyst,
        List<SizedIngredient> itemInputs,
        Optional<SizedFluidIngredient> fluidInput,
        List<ItemStack> itemOutputs,
        Optional<FluidStack> fluidOutput,
        double energy,
        int time
) implements Recipe<SakuraMachineRecipeInput> {

    public static final MapCodec<SakuraMachineRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SakuraMachineType.CODEC.fieldOf("machine").forGetter(SakuraMachineRecipe::machine),
            SakuraMachineMode.CODEC.optionalFieldOf("mode").forGetter(SakuraMachineRecipe::mode),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst").forGetter(SakuraMachineRecipe::catalyst),
            SizedIngredient.FLAT_CODEC.listOf().optionalFieldOf("item_inputs", List.of()).forGetter(SakuraMachineRecipe::itemInputs),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid_input").forGetter(SakuraMachineRecipe::fluidInput),
            ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(SakuraMachineRecipe::itemOutputs),
            FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(SakuraMachineRecipe::fluidOutput),
            Codec.DOUBLE.optionalFieldOf("energy", 1000.0).forGetter(SakuraMachineRecipe::energy),
            Codec.INT.optionalFieldOf("time", 100).forGetter(SakuraMachineRecipe::time)
    ).apply(instance, SakuraMachineRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> SIZED_INGREDIENTS_STREAM_CODEC =
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> ITEM_STACKS_STREAM_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, SakuraMachineRecipe> STREAM_CODEC =
            StreamCodec.of(SakuraMachineRecipe::encode, SakuraMachineRecipe::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SakuraMachineRecipe recipe) {
        SakuraMachineType.STREAM_CODEC.encode(buf, recipe.machine);
        ByteBufCodecs.optional(SakuraMachineMode.STREAM_CODEC).encode(buf, recipe.mode);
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
        Optional<SakuraMachineMode> mode = ByteBufCodecs.optional(SakuraMachineMode.STREAM_CODEC).decode(buf);
        Optional<Ingredient> catalyst = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
        List<SizedIngredient> itemInputs = SIZED_INGREDIENTS_STREAM_CODEC.decode(buf);
        Optional<SizedFluidIngredient> fluidInput = ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf);
        List<ItemStack> itemOutputs = ITEM_STACKS_STREAM_CODEC.decode(buf);
        Optional<FluidStack> fluidOutput = ByteBufCodecs.optional(FluidStack.STREAM_CODEC).decode(buf);
        double energy = buf.readDouble();
        int time = buf.readVarInt();
        return new SakuraMachineRecipe(machine, mode, catalyst, itemInputs, fluidInput, itemOutputs, fluidOutput, energy, time);
    }

    @Override
    public boolean matches(SakuraMachineRecipeInput input, Level level) {
        if (input.machineType() != this.machine) {
            return false;
        }
        if (this.mode.isPresent() && this.mode.get() != input.mode()) {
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

    private static boolean matchesCatalyst(Ingredient required, ItemStack provided) {
        if (required.test(provided)) {
            return true;
        }
        // Cosmilite Press acts as a universal substitute for any press catalyst
        if (!provided.isEmpty() && provided.is(ModItems.COSMILITE_PRESS.get())) {
            for (ItemStack candidate : required.getItems()) {
                if (isAnyPress(candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isAnyPress(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModTags.Items.PRESSES)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return "ae2".equals(id.getNamespace()) && id.getPath().endsWith("_press");
    }

    /**
     * Finds per-slot consumption counts across the input slots in an order-independent way.
     * Returns null if any required {@link SizedIngredient} cannot be satisfied.
     */
    public int[] matchItemInputs(List<ItemStack> available) {
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            remaining[i] = available.get(i).getCount();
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
