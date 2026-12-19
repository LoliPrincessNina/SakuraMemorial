package com.loliprincessnina.sakuramemorial.machine;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

/**
 * Supported processing modes across all Sakura Memorial machines.
 * Recipes may optionally require a specific mode, or leave it unset to match any mode.
 */
public enum SakuraMachineMode implements StringRepresentable {
    // Sakura Phasor modes
    SOLID_TO_FLUID("solid_to_fluid"),
    FLUID_TO_SOLID("fluid_to_solid"),
    VAPORIZATION("vaporization"),
    CONDENSATION("condensation"),
    SUBLIMATION("sublimation"),
    DEPOSITION("deposition"),

    // Sakura Calciner modes (vanilla furnace types)
    SMELTING("smelting"),
    BLASTING("blasting"),
    SMOKING("smoking"),
    CAMPFIRE("campfire"),

    // Sakura Germinator modes
    CRYSTAL_GROWTH("crystal_growth"),
    PLANT_GROWTH("plant_growth"),

    // Sakura Collapsor mode
    CONDENSE("condense"),

    // Sakura Synthesizer modes
    INSCRIBE("inscribe"),
    SMITHING("smithing"),

    // Sakura Disintegrator modes
    CRUSHING("crushing"),
    DECOMPOSE("decompose"),

    // Sakura Polymerizer mode
    POLYMERIZE("polymerize"),

    // Sakura Refluentor modes
    AE_CHARGER("ae_charger"),
    POWAH_ENERGIZING("powah_energizing"),
    FLUID_INFUSION("fluid_infusion"),
    DYEING("dyeing"),
    ENLIGHTENING("enlightening"),
    ATOMIC_RECONSTRUCTOR("atomic_reconstructor"),
    EMPOWERER("empowerer"),
    WORLD_TRANSFORM("world_transform"),
    GRAVITY_TRANSFORM("gravity_transform"),
    LIGHTNING_TRANSFORM("lightning_transform"),
    DATA_CONVERSION("data_conversion"),
    CRYSTAL_FIXER("crystal_fixer"),

    // Sakura Mixer mode
    BREWING("brewing"),

    // Sakura Fabricator mode (Draconic Evolution)
    FUSION_CRAFTING("fusion_crafting"),

    // Sakura Bottling Station mode
    BOTTLING("bottling"),

    // Sakura Vacuum Station mode
    VACUUM("vacuum"),

    // Sakura Forger mode
    FORGING("forging"),

    // Sakura Dreamweaver mode
    DREAMWEAVING("dreamweaving"),

    // Sakura Tideveil mode
    FISHING("fishing"),

    // Sakura Harmonizer mode
    HARMONIZING("harmonizing"),

    // Sakura Emporium mode
    TRADING("trading"),

    // Sakura Starbreaker mode
    STARBREAKING("starbreaking");

    public static final Codec<SakuraMachineMode> CODEC = StringRepresentable.fromEnum(SakuraMachineMode::values);
    public static final IntFunction<SakuraMachineMode> BY_ID = ByIdMap.continuous(
            SakuraMachineMode::ordinal,
            values(),
            ByIdMap.OutOfBoundsStrategy.CLAMP
    );
    public static final StreamCodec<ByteBuf, SakuraMachineMode> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, SakuraMachineMode::ordinal);

    private final String serializedName;

    SakuraMachineMode(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public String getTranslationKey() {
        return "gui.sakuramemorial.mode." + serializedName;
    }

    public Component getDisplayName() {
        return Component.translatable(getTranslationKey());
    }
}
