package com.loliprincessnina.sakuramemorial.ae2.key;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * The 8 conceptual AEKey variants introduced by AE2: Sakura Memorial.
 */
public enum SakuraAspect implements StringRepresentable {
    SAKURA_MEMORIAL("sakura_memorial", 0xFFB7D5),
    CHRONO_ECHO("chrono_echo", 0xE6C67A),
    ETHEREAL_HAZE("ethereal_haze", 0xC4D8F2),
    WEEPING_RIME("weeping_rime", 0x7CE3FF),
    ABYSSAL_DREAD("abyssal_dread", 0x6A369C),
    VITALITY_PRIMA("vitality_prima", 0x5CE68A),
    BLIGHT_ICHOR("blight_ichor", 0x8BC34A),
    RADIANT_GLEAM("radiant_gleam", 0xFFF2A6),
    GENESIS_QUINTESSENCE("genesis_quintessence", 0xFFE0F7);

    public static final Codec<SakuraAspect> CODEC = StringRepresentable.fromEnum(SakuraAspect::values);
    private static final SakuraAspect[] VALUES = values();

    private final String serializedName;
    private final ResourceLocation id;
    private final ResourceLocation spriteId;
    private final String translationKey;
    private final int color;

    SakuraAspect(String serializedName, int color) {
        this.serializedName = serializedName.toLowerCase(Locale.ROOT);
        this.id = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, this.serializedName);
        this.spriteId = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "item/ae_key/" + this.serializedName);
        this.translationKey = "ae_key." + SakuraMemorial.MOD_ID + "." + this.serializedName;
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public ResourceLocation id() {
        return id;
    }

    public ResourceLocation spriteId() {
        return spriteId;
    }

    public String translationKey() {
        return translationKey;
    }

    public String tooltipKey() {
        return switch (this) {
            case ETHEREAL_HAZE, WEEPING_RIME, BLIGHT_ICHOR -> "tooltip." + SakuraMemorial.MOD_ID + ".ae_key.no_usage";
            default -> "tooltip." + SakuraMemorial.MOD_ID + ".ae_key." + serializedName;
        };
    }

    public int color() {
        return color;
    }

    public static SakuraAspect byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            return SAKURA_MEMORIAL;
        }
        return VALUES[ordinal];
    }
}
