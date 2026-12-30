package com.sakurarina.sakuramemorial.recipe;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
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
import java.util.Locale;
import java.util.Optional;

/**
 * Exclusive recipe type ({@code sakuramemorial:permafrost_pantheon}) crafted directly inside the
 * endgame <b>Permafrost Pantheon</b> multiblock.
 * <p>
 * Supports optional strict structure requirements ({@link Requirement}) for Genesis Codex and Creative Cell.
 */
public record PermafrostPantheonRecipe(
        List<SizedIngredient> itemInputs,
        Optional<SizedFluidIngredient> fluidInput,
        List<SizedFluidIngredient> fluidInputs,
        List<GenericStack> genericKeyInputs,
        Optional<ChemicalStackSpec> chemicalInput,
        List<ChemicalStackSpec> chemicalInputs,
        List<ItemStack> itemOutputs,
        Optional<FluidStack> fluidOutput,
        List<GenericStack> genericKeyOutputs,
        Optional<ChemicalStackSpec> chemicalOutput,
        List<ChemicalStackSpec> chemicalOutputs,
        double energy,
        int order,
        Requirement requirement,
        PermafrostPantheonTier minTier
) implements Recipe<PermafrostPantheonRecipeInput> {

    public enum Requirement implements StringRepresentable {
        NONE("none"),
        /** Full Pantheon: Speed/Parallel/Thread ALL Fathomless or Genesis; zero Blank units; 288 side slots ALL Pattern/Module/Catalyst; zero I/O units. */
        FATHOMLESS_STRICT("fathomless_strict"),
        /** Genesis Full Pantheon: Speed/Parallel/Thread ALL Genesis; zero Blank units; 288 side slots ALL Pattern/Module/Catalyst; zero I/O units. */
        GENESIS_STRICT("genesis_strict");

        public static final Codec<Requirement> CODEC = StringRepresentable.fromEnum(Requirement::values);
        private static final Requirement[] VALUES = values();

        private final String serializedName;

        Requirement(String serializedName) {
            this.serializedName = serializedName.toLowerCase(Locale.ROOT);
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }

        public static Requirement byOrdinal(int ord) {
            if (ord < 0 || ord >= VALUES.length) {
                return NONE;
            }
            return VALUES[ord];
        }
    }

    public PermafrostPantheonRecipe(
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<SizedFluidIngredient> fluidInputs,
            List<GenericStack> genericKeyInputs,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            List<GenericStack> genericKeyOutputs,
            double energy,
            int order,
            Requirement requirement,
            PermafrostPantheonTier minTier
    ) {
        this(itemInputs, fluidInput, fluidInputs, genericKeyInputs, Optional.empty(), List.of(),
                itemOutputs, fluidOutput, genericKeyOutputs, Optional.empty(), List.of(),
                energy, order, requirement, minTier);
    }

    public PermafrostPantheonRecipe(
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            double energy,
            int order
    ) {
        this(itemInputs, fluidInput, List.of(), List.of(), Optional.empty(), List.of(),
                itemOutputs, fluidOutput, List.of(), Optional.empty(), List.of(),
                energy, order, Requirement.NONE, PermafrostPantheonTier.NONE);
    }

    public PermafrostPantheonRecipe(
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<SizedFluidIngredient> fluidInputs,
            List<GenericStack> genericKeyInputs,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            List<GenericStack> genericKeyOutputs,
            double energy,
            int order
    ) {
        this(itemInputs, fluidInput, fluidInputs, genericKeyInputs, Optional.empty(), List.of(),
                itemOutputs, fluidOutput, genericKeyOutputs, Optional.empty(), List.of(),
                energy, order, Requirement.NONE, PermafrostPantheonTier.NONE);
    }

    public PermafrostPantheonRecipe(
            List<SizedIngredient> itemInputs,
            Optional<SizedFluidIngredient> fluidInput,
            List<SizedFluidIngredient> fluidInputs,
            List<GenericStack> genericKeyInputs,
            List<ItemStack> itemOutputs,
            Optional<FluidStack> fluidOutput,
            List<GenericStack> genericKeyOutputs,
            double energy,
            int order,
            Requirement requirement
    ) {
        this(itemInputs, fluidInput, fluidInputs, genericKeyInputs, Optional.empty(), List.of(),
                itemOutputs, fluidOutput, genericKeyOutputs, Optional.empty(), List.of(),
                energy, order, requirement, PermafrostPantheonTier.NONE);
    }

    private static final Codec<PermafrostPantheonTier> TIER_CODEC =
            Codec.STRING.xmap(PermafrostPantheonTier::bySuffix, PermafrostPantheonTier::suffix);

    public static final MapCodec<PermafrostPantheonRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf().optionalFieldOf("item_inputs", List.of()).forGetter(PermafrostPantheonRecipe::itemInputs),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid_input").forGetter(PermafrostPantheonRecipe::fluidInput),
            SizedFluidIngredient.FLAT_CODEC.listOf().optionalFieldOf("fluid_inputs", List.of()).forGetter(PermafrostPantheonRecipe::fluidInputs),
            GenericStack.CODEC.listOf().optionalFieldOf("generic_key_inputs", List.of()).forGetter(PermafrostPantheonRecipe::genericKeyInputs),
            ChemicalStackSpec.CODEC.optionalFieldOf("chemical_input").forGetter(PermafrostPantheonRecipe::chemicalInput),
            ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_inputs", List.of()).forGetter(PermafrostPantheonRecipe::chemicalInputs),
            ItemStack.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(PermafrostPantheonRecipe::itemOutputs),
            FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter(PermafrostPantheonRecipe::fluidOutput),
            GenericStack.CODEC.listOf().optionalFieldOf("generic_key_outputs", List.of()).forGetter(PermafrostPantheonRecipe::genericKeyOutputs),
            ChemicalStackSpec.CODEC.optionalFieldOf("chemical_output").forGetter(PermafrostPantheonRecipe::chemicalOutput),
            ChemicalStackSpec.CODEC.listOf().optionalFieldOf("chemical_outputs", List.of()).forGetter(PermafrostPantheonRecipe::chemicalOutputs),
            Codec.DOUBLE.optionalFieldOf("energy", 1_000_000.0).forGetter(PermafrostPantheonRecipe::energy),
            Codec.INT.optionalFieldOf("order", 100).forGetter(PermafrostPantheonRecipe::order),
            Requirement.CODEC.optionalFieldOf("requirement", Requirement.NONE).forGetter(PermafrostPantheonRecipe::requirement),
            TIER_CODEC.optionalFieldOf("min_tier", PermafrostPantheonTier.NONE).forGetter(PermafrostPantheonRecipe::minTier)
    ).apply(instance, PermafrostPantheonRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> SIZED_ING_LIST =
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedFluidIngredient>> SIZED_FLUID_LIST =
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> STACK_LIST =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<GenericStack>> GENERIC_LIST =
            GenericStack.STREAM_CODEC.apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ChemicalStackSpec>> CHEMICAL_LIST =
            ChemicalStackSpec.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, PermafrostPantheonRecipe> STREAM_CODEC =
            StreamCodec.of(PermafrostPantheonRecipe::encode, PermafrostPantheonRecipe::decode);

    private static void encode(RegistryFriendlyByteBuf buf, PermafrostPantheonRecipe recipe) {
        SIZED_ING_LIST.encode(buf, recipe.itemInputs);
        ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buf, recipe.fluidInput);
        SIZED_FLUID_LIST.encode(buf, recipe.fluidInputs);
        GENERIC_LIST.encode(buf, recipe.genericKeyInputs);
        ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).encode(buf, recipe.chemicalInput);
        CHEMICAL_LIST.encode(buf, recipe.chemicalInputs);
        STACK_LIST.encode(buf, recipe.itemOutputs);
        ByteBufCodecs.optional(FluidStack.STREAM_CODEC).encode(buf, recipe.fluidOutput);
        GENERIC_LIST.encode(buf, recipe.genericKeyOutputs);
        ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).encode(buf, recipe.chemicalOutput);
        CHEMICAL_LIST.encode(buf, recipe.chemicalOutputs);
        buf.writeDouble(recipe.energy);
        buf.writeVarInt(recipe.order);
        buf.writeVarInt(recipe.requirement.ordinal());
        buf.writeVarInt(recipe.minTier.rank());
    }

    private static PermafrostPantheonRecipe decode(RegistryFriendlyByteBuf buf) {
        List<SizedIngredient> itemInputs = SIZED_ING_LIST.decode(buf);
        Optional<SizedFluidIngredient> fluidInput = ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf);
        List<SizedFluidIngredient> fluidInputs = SIZED_FLUID_LIST.decode(buf);
        List<GenericStack> keyInputs = GENERIC_LIST.decode(buf);
        Optional<ChemicalStackSpec> chemIn = ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).decode(buf);
        List<ChemicalStackSpec> chemIns = CHEMICAL_LIST.decode(buf);
        List<ItemStack> itemOutputs = STACK_LIST.decode(buf);
        Optional<FluidStack> fluidOutput = ByteBufCodecs.optional(FluidStack.STREAM_CODEC).decode(buf);
        List<GenericStack> keyOutputs = GENERIC_LIST.decode(buf);
        Optional<ChemicalStackSpec> chemOut = ByteBufCodecs.optional(ChemicalStackSpec.STREAM_CODEC).decode(buf);
        List<ChemicalStackSpec> chemOuts = CHEMICAL_LIST.decode(buf);
        double energy = buf.readDouble();
        int order = buf.readVarInt();
        Requirement requirement = Requirement.byOrdinal(buf.readVarInt());
        PermafrostPantheonTier minTier = PermafrostPantheonTier.byRank(buf.readVarInt());
        return new PermafrostPantheonRecipe(itemInputs, fluidInput, fluidInputs, keyInputs, chemIn, chemIns,
                itemOutputs, fluidOutput, keyOutputs, chemOut, chemOuts, energy, order, requirement, minTier);
    }

    public List<ChemicalStackSpec> allChemicalInputs() {
        boolean hasSingle = chemicalInput.isPresent() && !chemicalInput.get().isEmpty();
        boolean hasExtra = chemicalInputs != null && !chemicalInputs.isEmpty();
        if (!hasSingle && !hasExtra) {
            return List.of();
        }
        List<ChemicalStackSpec> combined = new ArrayList<>();
        if (hasSingle) {
            combined.add(chemicalInput.get());
        }
        if (hasExtra) {
            for (ChemicalStackSpec spec : chemicalInputs) {
                if (spec != null && !spec.isEmpty()) {
                    combined.add(spec);
                }
            }
        }
        return combined;
    }

    public List<ChemicalStackSpec> allChemicalOutputs() {
        boolean hasSingle = chemicalOutput.isPresent() && !chemicalOutput.get().isEmpty();
        boolean hasExtra = chemicalOutputs != null && !chemicalOutputs.isEmpty();
        if (!hasSingle && !hasExtra) {
            return List.of();
        }
        List<ChemicalStackSpec> combined = new ArrayList<>();
        if (hasSingle) {
            combined.add(chemicalOutput.get());
        }
        if (hasExtra) {
            for (ChemicalStackSpec spec : chemicalOutputs) {
                if (spec != null && !spec.isEmpty()) {
                    combined.add(spec);
                }
            }
        }
        return combined;
    }

    public List<SizedFluidIngredient> allFluidInputs() {
        if (fluidInputs.isEmpty()) {
            return fluidInput.map(List::of).orElse(List.of());
        }
        List<SizedFluidIngredient> combined = new ArrayList<>(fluidInputs.size() + 1);
        fluidInput.ifPresent(combined::add);
        combined.addAll(fluidInputs);
        return combined;
    }

    public int[] matchMultiFluidInputs(List<FluidStack> available) {
        List<SizedFluidIngredient> reqs = allFluidInputs();
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            FluidStack fs = available.get(i);
            remaining[i] = fs.isEmpty() ? 0 : fs.getAmount();
        }
        int[] consumed = new int[available.size()];
        for (SizedFluidIngredient req : reqs) {
            int needed = req.amount();
            for (int i = 0; i < available.size() && needed > 0; i++) {
                FluidStack fs = available.get(i);
                if (remaining[i] > 0 && !fs.isEmpty() && req.ingredient().test(fs)) {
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
    public boolean matches(PermafrostPantheonRecipeInput input, Level level) {
        if (requirement != Requirement.NONE) {
            return false;
        }
        if (!genericKeyInputs.isEmpty() || !genericKeyOutputs.isEmpty()
                || !allChemicalInputs().isEmpty() || !allChemicalOutputs().isEmpty()) {
            return false;
        }
        List<SizedFluidIngredient> reqFluids = allFluidInputs();
        if (reqFluids.size() > 1) {
            return false;
        }
        if (reqFluids.size() == 1 && !reqFluids.getFirst().test(input.fluidInput())) {
            return false;
        }
        return matchItemInputs(input.itemInputs()) != null;
    }

    public int[] matchItemInputs(List<ItemStack> available) {
        int[] remaining = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            ItemStack st = available.get(i);
            remaining[i] = (st.isEmpty() || ModItems.isPlaceholder(st)) ? 0 : st.getCount();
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

    public List<ItemStack> copyItemOutputs() {
        List<ItemStack> copies = new ArrayList<>(itemOutputs.size());
        for (ItemStack s : itemOutputs) {
            if (!s.isEmpty()) {
                copies.add(s.copy());
            }
        }
        return copies;
    }

    @Override
    public ItemStack assemble(PermafrostPantheonRecipeInput input, HolderLookup.Provider registries) {
        return itemOutputs.isEmpty() ? ItemStack.EMPTY : itemOutputs.getFirst().copy();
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
        for (SizedIngredient si : itemInputs) {
            list.add(si.ingredient());
        }
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PERMAFROST_PANTHEON_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PERMAFROST_PANTHEON_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<PermafrostPantheonRecipe> {
        @Override
        public MapCodec<PermafrostPantheonRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PermafrostPantheonRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
