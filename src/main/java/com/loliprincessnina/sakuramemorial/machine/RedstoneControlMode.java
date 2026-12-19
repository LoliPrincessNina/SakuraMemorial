package com.loliprincessnina.sakuramemorial.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/**
 * Redstone control modes for all Sakura Memorial machines.
 */
public enum RedstoneControlMode implements StringRepresentable {
    IGNORE(0, "ignore", ChatFormatting.GRAY),
    HIGH(1, "high", ChatFormatting.RED),
    LOW(2, "low", ChatFormatting.GOLD),
    PULSE(3, "pulse", ChatFormatting.LIGHT_PURPLE);

    private static final RedstoneControlMode[] VALUES = values();

    private final int id;
    private final String serializedName;
    private final ChatFormatting color;

    RedstoneControlMode(int id, String serializedName, ChatFormatting color) {
        this.id = id;
        this.serializedName = serializedName;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public RedstoneControlMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public RedstoneControlMode previous() {
        return VALUES[(ordinal() - 1 + VALUES.length) % VALUES.length];
    }

    public static RedstoneControlMode byId(int id) {
        if (id < 0 || id >= VALUES.length) {
            return IGNORE;
        }
        return VALUES[id];
    }

    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.redstone." + serializedName).withStyle(color);
    }
}
