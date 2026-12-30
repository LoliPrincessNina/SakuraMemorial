package com.sakurarina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

import java.util.Optional;

/**
 * Immutable DataComponent payload stored on a Dreamwand item stack:
 * <ul>
 *   <li>Selected blueprint mode (0–5)</li>
 *   <li>Optional locked holographic preview anchor (dimension + controller BlockPos)</li>
 *   <li>Optional locked horizontal facing matching the multiblock controller</li>
 *   <li>Active tool mode: Build ({@code false}, default) or Dismantle ({@code true})</li>
 *   <li>Build/Dismantle animation mode ({@link DreamwandAnimationMode#SAKURA_RING} default)</li>
 *   <li>Build/Dismantle animation duration in ticks ({@code 20..1200}, default {@code 160})</li>
 * </ul>
 */
public record DreamwandData(
        DreamwandBlueprint blueprint,
        Optional<GlobalPos> boundPos,
        Optional<Direction> boundFacing,
        boolean dismantleMode,
        DreamwandAnimationMode animationMode,
        int animationTicks
) {
    public static final int MIN_ANIMATION_TICKS = 20;
    public static final int MAX_ANIMATION_TICKS = 1200;
    public static final int DEFAULT_ANIMATION_TICKS = 160;

    public static final DreamwandData DEFAULT = new DreamwandData(
            DreamwandBlueprint.NONE,
            Optional.empty(),
            Optional.empty(),
            false,
            DreamwandAnimationMode.SAKURA_RING,
            DEFAULT_ANIMATION_TICKS
    );

    public DreamwandData {
        if (blueprint == null) {
            blueprint = DreamwandBlueprint.NONE;
        }
        if (boundPos == null) {
            boundPos = Optional.empty();
        }
        if (boundFacing == null) {
            boundFacing = Optional.empty();
        }
        if (animationMode == null) {
            animationMode = DreamwandAnimationMode.SAKURA_RING;
        }
        animationTicks = Mth.clamp(animationTicks, MIN_ANIMATION_TICKS, MAX_ANIMATION_TICKS);
    }

    public static final Codec<DreamwandData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    DreamwandBlueprint.CODEC.optionalFieldOf("blueprint", DreamwandBlueprint.NONE)
                            .forGetter(DreamwandData::blueprint),
                    GlobalPos.CODEC.optionalFieldOf("bound_pos")
                            .forGetter(DreamwandData::boundPos),
                    Direction.CODEC.optionalFieldOf("bound_facing")
                            .forGetter(DreamwandData::boundFacing),
                    Codec.BOOL.optionalFieldOf("dismantle_mode", false)
                            .forGetter(DreamwandData::dismantleMode),
                    DreamwandAnimationMode.CODEC.optionalFieldOf("animation_mode", DreamwandAnimationMode.SAKURA_RING)
                            .forGetter(DreamwandData::animationMode),
                    Codec.INT.optionalFieldOf("animation_ticks", DEFAULT_ANIMATION_TICKS)
                            .forGetter(DreamwandData::animationTicks)
            ).apply(instance, DreamwandData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, DreamwandData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT.map(DreamwandBlueprint::byOrdinal, DreamwandBlueprint::ordinal),
                    DreamwandData::blueprint,
                    ByteBufCodecs.optional(GlobalPos.STREAM_CODEC),
                    DreamwandData::boundPos,
                    ByteBufCodecs.optional(Direction.STREAM_CODEC),
                    DreamwandData::boundFacing,
                    ByteBufCodecs.BOOL,
                    DreamwandData::dismantleMode,
                    ByteBufCodecs.VAR_INT.map(DreamwandAnimationMode::byOrdinal, DreamwandAnimationMode::ordinal),
                    DreamwandData::animationMode,
                    ByteBufCodecs.VAR_INT,
                    DreamwandData::animationTicks,
                    DreamwandData::new
            );

    public boolean hasBoundPreview() {
        return blueprint != DreamwandBlueprint.NONE && boundPos.isPresent() && boundFacing.isPresent();
    }

    public DreamwandData withBlueprint(DreamwandBlueprint next) {
        if (next == DreamwandBlueprint.NONE) {
            return new DreamwandData(next, Optional.empty(), Optional.empty(),
                    this.dismantleMode, this.animationMode, this.animationTicks);
        }
        return new DreamwandData(next, this.boundPos, this.boundFacing,
                this.dismantleMode, this.animationMode, this.animationTicks);
    }

    public DreamwandData withBoundPreview(GlobalPos pos, Direction facing) {
        Direction horiz = facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
        return new DreamwandData(this.blueprint, Optional.of(pos), Optional.of(horiz),
                this.dismantleMode, this.animationMode, this.animationTicks);
    }

    public DreamwandData withBlueprintAndPreview(DreamwandBlueprint next, GlobalPos pos, Direction facing) {
        Direction horiz = facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
        return new DreamwandData(next, Optional.of(pos), Optional.of(horiz),
                this.dismantleMode, this.animationMode, this.animationTicks);
    }

    public DreamwandData withDismantleMode(boolean dismantle) {
        return new DreamwandData(this.blueprint, this.boundPos, this.boundFacing,
                dismantle, this.animationMode, this.animationTicks);
    }

    public DreamwandData withAnimation(DreamwandAnimationMode mode, int ticks) {
        return new DreamwandData(this.blueprint, this.boundPos, this.boundFacing,
                this.dismantleMode, mode, Mth.clamp(ticks, MIN_ANIMATION_TICKS, MAX_ANIMATION_TICKS));
    }

    public DreamwandData clearBoundPreview() {
        return new DreamwandData(this.blueprint, Optional.empty(), Optional.empty(),
                this.dismantleMode, this.animationMode, this.animationTicks);
    }
}
