package com.sakurarina.sakuramemorial.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * Mekanism-free recipe descriptor for a chemical stack ({@code id} + {@code amount} in mB).
 * <p>
 * Safe to serialize, deserialize, and sync over the network even when Mekanism or Applied
 * Mekanistics are not installed. At runtime, machines and JEI resolve {@link #chemicalId()}
 * through the reflection-guarded {@code PhasorChemicalBridge}.
 * <p>
 * JSON accepts either {@code {"id": "mekanism:hydrogen", "amount": 1000}} or the Mekanism-style
 * alias {@code {"chemical": "mekanism:hydrogen", "amount": 1000}}.
 */
public record ChemicalStackSpec(ResourceLocation chemicalId, long amount) {

    public static final ResourceLocation EMPTY_ID = ResourceLocation.withDefaultNamespace("empty");
    public static final ChemicalStackSpec EMPTY = new ChemicalStackSpec(EMPTY_ID, 0L);

    public ChemicalStackSpec {
        chemicalId = chemicalId == null ? EMPTY_ID : chemicalId;
        amount = Math.max(0L, amount);
    }

    public boolean isEmpty() {
        return amount <= 0L || EMPTY_ID.equals(chemicalId);
    }

    public ChemicalStackSpec copyWithAmount(long newAmount) {
        if (newAmount <= 0L || isEmpty()) {
            return EMPTY;
        }
        return new ChemicalStackSpec(chemicalId, newAmount);
    }

    public static final MapCodec<ChemicalStackSpec> MAP_CODEC = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString("id"), ops.createString("amount"));
        }

        @Override
        public <T> DataResult<ChemicalStackSpec> decode(DynamicOps<T> ops, MapLike<T> input) {
            T rawId = input.get("id");
            if (rawId == null) {
                rawId = input.get("chemical");
            }
            if (rawId == null) {
                return DataResult.error(() -> "Missing required 'id' (or 'chemical') field in ChemicalStackSpec");
            }
            DataResult<ResourceLocation> idRes = ResourceLocation.CODEC.parse(ops, rawId);
            if (idRes.isError()) {
                return idRes.map(id -> EMPTY);
            }
            T rawAmount = input.get("amount");
            long amt = 1000L;
            if (rawAmount != null) {
                DataResult<Number> numRes = ops.getNumberValue(rawAmount);
                if (numRes.isError()) {
                    return DataResult.error(() -> "Invalid 'amount' in ChemicalStackSpec: " + numRes.error().map(DataResult.Error::message).orElse("not a number"));
                }
                amt = numRes.getOrThrow().longValue();
            }
            final long finalAmt = amt;
            if (finalAmt <= 0L) {
                return DataResult.error(() -> "ChemicalStackSpec 'amount' must be > 0, got " + finalAmt);
            }
            return DataResult.success(new ChemicalStackSpec(idRes.getOrThrow(), finalAmt));
        }

        @Override
        public <T> RecordBuilder<T> encode(ChemicalStackSpec value, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (value == null || value.isEmpty()) {
                return prefix;
            }
            prefix.add("id", ResourceLocation.CODEC.encodeStart(ops, value.chemicalId()));
            prefix.add("amount", ops.createLong(value.amount()));
            return prefix;
        }
    };

    public static final Codec<ChemicalStackSpec> CODEC = MAP_CODEC.codec();

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemicalStackSpec> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            ChemicalStackSpec::chemicalId,
            ByteBufCodecs.VAR_LONG,
            ChemicalStackSpec::amount,
            ChemicalStackSpec::new
    );

    @Override
    public String toString() {
        return isEmpty() ? "empty" : (amount + "x " + chemicalId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChemicalStackSpec other)) return false;
        return amount == other.amount && Objects.equals(chemicalId, other.chemicalId);
    }
}
