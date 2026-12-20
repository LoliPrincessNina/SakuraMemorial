package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.util.ChainMiningHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Immutable DataComponent payload stored on {@link CosmiliteOmniToolItem}
 * for sub-tool toggles, configurable mining speed, mutually exclusive built-in Silk Touch / Fortune (0..10),
 * Auto-Smelt toggle, and chain mining settings (enabled, limit 1..1024, geometric shape).
 * <p>
 * Default toggles: all 8 sub-tools (Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Wrench, Flint &amp; Steel) ON.
 * Default mining speed: 8.0F (Diamond tier).
 * Default built-in mining modes: Silk Touch OFF, Fortune 0, Auto-Smelt OFF.
 * Default chain mining: OFF, limit 64, shape SHAPELESS.
 */
public record CosmiliteOmniToolData(
        boolean pickaxe,
        boolean axe,
        boolean shovel,
        boolean hoe,
        boolean shears,
        boolean brush,
        boolean wrench,
        boolean flintAndSteel,
        float miningSpeed,
        boolean silkTouch,
        int fortuneLevel,
        boolean autoSmelt,
        boolean chainEnabled,
        int chainLimit,
        OmniToolChainShape chainShape
) {

    public static final float MIN_MINING_SPEED = 1.0F;
    public static final float MAX_MINING_SPEED = 128.0F;
    public static final float DEFAULT_MINING_SPEED = 8.0F;
    public static final int MAX_FORTUNE_LEVEL = 10;

    public static final int MIN_CHAIN_LIMIT = ChainMiningHelper.MIN_CHAIN_LIMIT;
    public static final int MAX_CHAIN_LIMIT = ChainMiningHelper.MAX_CHAIN_LIMIT;
    public static final int DEFAULT_CHAIN_LIMIT = ChainMiningHelper.DEFAULT_CHAIN_LIMIT;

    public static final CosmiliteOmniToolData DEFAULT = new CosmiliteOmniToolData(
            true, true, true, true, true, true, true, true,
            DEFAULT_MINING_SPEED, false, 0, false,
            false, DEFAULT_CHAIN_LIMIT, OmniToolChainShape.SHAPELESS
    );

    public CosmiliteOmniToolData {
        if (!Float.isFinite(miningSpeed)) {
            miningSpeed = DEFAULT_MINING_SPEED;
        }
        miningSpeed = Mth.clamp(miningSpeed, MIN_MINING_SPEED, MAX_MINING_SPEED);
        fortuneLevel = Mth.clamp(fortuneLevel, 0, MAX_FORTUNE_LEVEL);
        if (silkTouch) {
            fortuneLevel = 0;
        }
        chainLimit = Mth.clamp(chainLimit, MIN_CHAIN_LIMIT, MAX_CHAIN_LIMIT);
        chainShape = chainShape != null ? chainShape : OmniToolChainShape.SHAPELESS;
    }

    public boolean hasAnyMiningToolEnabled() {
        return pickaxe || axe || shovel || hoe || shears;
    }

    /**
     * Computes effective mining AE energy cost with independent multiplicative factors:
     * {@code 500 * (1 + 0.5 * fortuneLevel) * (silkTouch ? 2 : 1) * (autoSmelt ? 4 : 1)}.
     */
    public double getMiningEnergyCost() {
        double cost = CosmiliteOmniToolItem.STANDARD_ENERGY_COST;
        if (fortuneLevel > 0) {
            cost *= (1.0 + 0.5 * fortuneLevel);
        }
        if (silkTouch) {
            cost *= 2.0;
        }
        if (autoSmelt) {
            cost *= 4.0;
        }
        return Math.ceil(cost);
    }

    public int toFlagsBitmask() {
        int mask = 0;
        if (pickaxe) mask |= 1 << 0;
        if (axe) mask |= 1 << 1;
        if (shovel) mask |= 1 << 2;
        if (hoe) mask |= 1 << 3;
        if (shears) mask |= 1 << 4;
        if (brush) mask |= 1 << 5;
        if (flintAndSteel) mask |= 1 << 6;
        if (wrench) mask |= 1 << 7;
        return mask;
    }

    public static CosmiliteOmniToolData fromFlagsAndSpeed(
            int mask,
            float miningSpeed,
            boolean silkTouch,
            int fortuneLevel,
            boolean autoSmelt,
            boolean chainEnabled,
            int chainLimit,
            OmniToolChainShape chainShape
    ) {
        return new CosmiliteOmniToolData(
                (mask & (1 << 0)) != 0,
                (mask & (1 << 1)) != 0,
                (mask & (1 << 2)) != 0,
                (mask & (1 << 3)) != 0,
                (mask & (1 << 4)) != 0,
                (mask & (1 << 5)) != 0,
                (mask & (1 << 7)) != 0,
                (mask & (1 << 6)) != 0,
                miningSpeed,
                silkTouch,
                fortuneLevel,
                autoSmelt,
                chainEnabled,
                chainLimit,
                chainShape
        );
    }

    public static final Codec<CosmiliteOmniToolData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("pickaxe", true).forGetter(CosmiliteOmniToolData::pickaxe),
            Codec.BOOL.optionalFieldOf("axe", true).forGetter(CosmiliteOmniToolData::axe),
            Codec.BOOL.optionalFieldOf("shovel", true).forGetter(CosmiliteOmniToolData::shovel),
            Codec.BOOL.optionalFieldOf("hoe", true).forGetter(CosmiliteOmniToolData::hoe),
            Codec.BOOL.optionalFieldOf("shears", true).forGetter(CosmiliteOmniToolData::shears),
            Codec.BOOL.optionalFieldOf("brush", true).forGetter(CosmiliteOmniToolData::brush),
            Codec.BOOL.optionalFieldOf("wrench", true).forGetter(CosmiliteOmniToolData::wrench),
            Codec.BOOL.optionalFieldOf("flint_and_steel", true).forGetter(CosmiliteOmniToolData::flintAndSteel),
            Codec.FLOAT.optionalFieldOf("mining_speed", DEFAULT_MINING_SPEED).forGetter(CosmiliteOmniToolData::miningSpeed),
            Codec.BOOL.optionalFieldOf("silk_touch", false).forGetter(CosmiliteOmniToolData::silkTouch),
            Codec.INT.optionalFieldOf("fortune_level", 0).forGetter(CosmiliteOmniToolData::fortuneLevel),
            Codec.BOOL.optionalFieldOf("auto_smelt", false).forGetter(CosmiliteOmniToolData::autoSmelt),
            Codec.BOOL.optionalFieldOf("chain_enabled", false).forGetter(CosmiliteOmniToolData::chainEnabled),
            Codec.INT.optionalFieldOf("chain_limit", DEFAULT_CHAIN_LIMIT).forGetter(CosmiliteOmniToolData::chainLimit),
            OmniToolChainShape.CODEC.optionalFieldOf("chain_shape", OmniToolChainShape.SHAPELESS).forGetter(CosmiliteOmniToolData::chainShape)
    ).apply(instance, CosmiliteOmniToolData::new));

    public static final StreamCodec<ByteBuf, CosmiliteOmniToolData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CosmiliteOmniToolData decode(ByteBuf buf) {
            int mask = buf.readByte() & 0xFF;
            float speed = buf.readFloat();
            boolean silk = buf.readBoolean();
            int fortune = buf.readByte() & 0xFF;
            boolean autoSmelt = buf.readBoolean();
            boolean chainEnabled = buf.readBoolean();
            int chainLimit = ByteBufCodecs.VAR_INT.decode(buf);
            OmniToolChainShape shape = OmniToolChainShape.STREAM_CODEC.decode(buf);
            return fromFlagsAndSpeed(mask, speed, silk, fortune, autoSmelt, chainEnabled, chainLimit, shape);
        }

        @Override
        public void encode(ByteBuf buf, CosmiliteOmniToolData data) {
            buf.writeByte(data.toFlagsBitmask());
            buf.writeFloat(data.miningSpeed());
            buf.writeBoolean(data.silkTouch());
            buf.writeByte(data.fortuneLevel());
            buf.writeBoolean(data.autoSmelt());
            buf.writeBoolean(data.chainEnabled());
            ByteBufCodecs.VAR_INT.encode(buf, data.chainLimit());
            OmniToolChainShape.STREAM_CODEC.encode(buf, data.chainShape());
        }
    };
}
