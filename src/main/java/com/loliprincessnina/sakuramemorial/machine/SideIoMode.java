package com.loliprincessnina.sakuramemorial.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Per-side IO configuration mode for all non-drive Sakura Memorial machines.
 * - NONE   (Gray):   Blocks all external input and output (default).
 * - INPUT  (Blue):   Allows input only.
 * - OUTPUT (Orange): Allows output only.
 * - BOTH   (Purple): Allows both input and output.
 */
public enum SideIoMode {
    NONE(0, "none", 0xFF7D829B, 0x337D829B, ChatFormatting.GRAY),
    INPUT(1, "input", 0xFF3B82F6, 0x443B82F6, ChatFormatting.BLUE),
    OUTPUT(2, "output", 0xFFF97316, 0x44F97316, ChatFormatting.GOLD),
    BOTH(3, "both", 0xFFA855F7, 0x44A855F7, ChatFormatting.LIGHT_PURPLE);

    private static final SideIoMode[] BY_ID = values();

    private final int id;
    private final String serializedName;
    private final int borderColor;
    private final int overlayColor;
    private final ChatFormatting chatFormatting;

    SideIoMode(int id, String serializedName, int borderColor, int overlayColor, ChatFormatting chatFormatting) {
        this.id = id;
        this.serializedName = serializedName;
        this.borderColor = borderColor;
        this.overlayColor = overlayColor;
        this.chatFormatting = chatFormatting;
    }

    public int getId() {
        return id;
    }

    public String getSerializedName() {
        return serializedName;
    }

    public boolean canInput() {
        return this == INPUT || this == BOTH;
    }

    public boolean canOutput() {
        return this == OUTPUT || this == BOTH;
    }

    public SideIoMode next() {
        return BY_ID[(ordinal() + 1) % BY_ID.length];
    }

    public SideIoMode previous() {
        return BY_ID[(ordinal() - 1 + BY_ID.length) % BY_ID.length];
    }

    public int getBorderColor() {
        return borderColor;
    }

    public int getOverlayColor() {
        return overlayColor;
    }

    public ChatFormatting getChatFormatting() {
        return chatFormatting;
    }

    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.io.mode." + serializedName)
                .withStyle(chatFormatting);
    }

    public static SideIoMode byId(int id) {
        if (id < 0 || id >= BY_ID.length) {
            return NONE;
        }
        return BY_ID[id];
    }
}
