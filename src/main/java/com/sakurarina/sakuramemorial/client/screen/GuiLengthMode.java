package com.sakurarina.sakuramemorial.client.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * AE2-style 4-stage GUI length mode ({@link #SHORT}, {@link #MEDIUM}, {@link #TALL}, {@link #FULL})
 * shared across all Sakura Memorial GUIs and persisted in {@code config/sakuramemorial-gui-length.txt}.
 * <p>
 * The toggle button sits directly beneath the GuideME {@code ?} help button in the left sidebar wing:
 * left-click cycles forward ({@code SHORT → MEDIUM → TALL → FULL}), right-click cycles backward.
 */
public enum GuiLengthMode {
    SHORT("short", MultiblockGuiDraw.IC_LEN_SHORT_C, MultiblockGuiDraw.IC_LEN_SHORT_R),
    MEDIUM("medium", MultiblockGuiDraw.IC_LEN_MEDIUM_C, MultiblockGuiDraw.IC_LEN_MEDIUM_R),
    TALL("tall", MultiblockGuiDraw.IC_LEN_TALL_C, MultiblockGuiDraw.IC_LEN_TALL_R),
    FULL("full", MultiblockGuiDraw.IC_LEN_FULL_C, MultiblockGuiDraw.IC_LEN_FULL_R);

    public static final int TAB_Y = 26;
    private static final int VIEWPORT_MARGIN = 18;
    private static final String CONFIG_FILE = "sakuramemorial-gui-length.txt";

    private static GuiLengthMode current = null;

    private final String langSuffix;
    private final int iconCol;
    private final int iconRow;

    GuiLengthMode(String langSuffix, int iconCol, int iconRow) {
        this.langSuffix = langSuffix;
        this.iconCol = iconCol;
        this.iconRow = iconRow;
    }

    public static GuiLengthMode get() {
        if (current == null) {
            current = load();
        }
        return current;
    }

    public static GuiLengthMode cycle(boolean backwards) {
        GuiLengthMode[] vals = values();
        int idx = get().ordinal();
        int next = backwards ? (idx + vals.length - 1) % vals.length : (idx + 1) % vals.length;
        current = vals[next];
        save(current);
        return current;
    }

    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.gui_length." + langSuffix);
    }

    public int getIconCol() {
        return iconCol;
    }

    public int getIconRow() {
        return iconRow;
    }

    /**
     * Computes visible row count for scrollable/paged GUIs across all 4 modes,
     * automatically clamping to the available viewport height so panels never clip off-screen.
     */
    public int computeRows(
            int minRows,
            int shortRows,
            int mediumRows,
            int tallRows,
            int maxRows,
            int viewportHeight,
            int chromeHeight,
            int rowHeight
    ) {
        int fitMax = Math.max(minRows, (viewportHeight - VIEWPORT_MARGIN - chromeHeight) / Math.max(1, rowHeight));
        int upper = Math.max(minRows, Math.min(maxRows, fitMax));
        int desired = switch (this) {
            case SHORT -> shortRows;
            case MEDIUM -> mediumRows;
            case TALL -> tallRows;
            case FULL -> upper;
        };
        return Mth.clamp(desired, minRows, upper);
    }

    /**
     * Computes vertical breathing offset for fixed-layout GUIs (legacy callers; fixed GUIs should avoid stretching).
     */
    public int computeMachineExtraHeight(int baseHeight, int viewportHeight) {
        int maxExtra = Math.max(0, viewportHeight - VIEWPORT_MARGIN - baseHeight);
        int desired = switch (this) {
            case SHORT -> 0;
            case MEDIUM -> 0;
            case TALL -> 20;
            case FULL -> Math.min(48, maxExtra);
        };
        return Mth.clamp(desired, 0, maxExtra);
    }

    /** Draws the 18×18 length-mode button at {@code (bx, by)} using the unified pixel-art icon atlas. */
    public static void drawButton(GuiGraphics g, int bx, int by, boolean hovered, MultiblockGuiDraw.Theme theme) {
        MultiblockGuiDraw.drawThemedSquareButton(g, bx, by, SakuraMachineScreen.TAB_SIZE, hovered, false, theme);
        GuiLengthMode mode = get();
        MultiblockGuiDraw.drawSidebarIcon(g, bx, by, mode.iconCol, mode.iconRow);
    }

    /** Draws the 18×18 length-mode button using SakuraMachineScreen's AE2 square button frame. */
    public static void drawAeButton(GuiGraphics g, int bx, int by, boolean hovered) {
        SakuraMachineScreen.drawAeSquareButton(g, bx, by, SakuraMachineScreen.TAB_SIZE, hovered, false);
        GuiLengthMode mode = get();
        MultiblockGuiDraw.drawSidebarIcon(g, bx, by, mode.iconCol, mode.iconRow);
    }

    public static boolean isHit(double mx, double my, int bx, int by) {
        return MultiblockGuiDraw.isInside(mx, my, bx, by, SakuraMachineScreen.TAB_SIZE, SakuraMachineScreen.TAB_SIZE);
    }

    public static void renderTooltip(GuiGraphics g, Font font, int mouseX, int mouseY) {
        GuiLengthMode mode = get();
        g.renderComponentTooltip(font, List.of(
                Component.translatable("gui.sakuramemorial.gui_length.title", mode.getDisplayName())
                        .withStyle(ChatFormatting.WHITE),
                Component.translatable("gui.sakuramemorial.gui_length.hint")
                        .withStyle(ChatFormatting.GRAY)
        ), mouseX, mouseY);
    }

    private static Path configPath() {
        return FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);
    }

    private static GuiLengthMode load() {
        try {
            Path p = configPath();
            if (Files.isRegularFile(p)) {
                String raw = Files.readString(p, StandardCharsets.UTF_8).trim().toUpperCase();
                for (GuiLengthMode m : values()) {
                    if (m.name().equals(raw)) {
                        return m;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return MEDIUM;
    }

    private static void save(GuiLengthMode mode) {
        try {
            Path p = configPath();
            Files.createDirectories(p.getParent());
            Files.writeString(p, mode.name() + "\n", StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}
