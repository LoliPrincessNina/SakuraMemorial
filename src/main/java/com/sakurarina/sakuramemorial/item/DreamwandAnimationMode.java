package com.sakurarina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * Four animation modes supported by the Dreamwand (幻夢法杖) for both Build and Dismantle:
 * <ol start="0">
 *   <li>{@link #INSTANT} — 瞬築 (legacy high-speed 256 blocks/tick)</li>
 *   <li>{@link #MINIMAL} — 極簡 (clean layer pop + soft glow particles)</li>
 *   <li>{@link #SAKURA_RING} — 星櫻 (default: dual octagonal magic-circle scan ring + guide beam)</li>
 *   <li>{@link #STAR_STREAM} — 飛築 (curved starlight Bezier streams flying in/out of the controller)</li>
 * </ol>
 */
public enum DreamwandAnimationMode implements StringRepresentable {
    INSTANT("instant"),
    MINIMAL("minimal"),
    SAKURA_RING("sakura_ring"),
    STAR_STREAM("star_stream");

    public static final Codec<DreamwandAnimationMode> CODEC =
            StringRepresentable.fromEnum(DreamwandAnimationMode::values);
    private static final DreamwandAnimationMode[] VALUES = values();

    private final String serializedName;
    private final String translationKey;

    DreamwandAnimationMode(String serializedName) {
        this.serializedName = serializedName.toLowerCase(Locale.ROOT);
        this.translationKey = "tooltip.sakuramemorial.dreamwand.anim." + this.serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public String translationKey() {
        return translationKey;
    }

    public Component displayName() {
        return Component.translatable(translationKey);
    }

    public DreamwandAnimationMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public static DreamwandAnimationMode byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            return SAKURA_RING;
        }
        return VALUES[ordinal];
    }
}
