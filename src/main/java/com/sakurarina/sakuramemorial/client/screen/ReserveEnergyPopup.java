package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.math.BigInteger;
import java.util.function.Consumer;

/**
 * Shared expandable popup panel attached to the left sidebar of multiblock controllers
 * for configuring ME Reserved Energy via manual text input OR quick preset buttons (0..8E).
 */
public final class ReserveEnergyPopup {

    public static final int PANEL_W = 112;
    public static final int PANEL_H = 74;

    public static final String[] PRESET_LABELS = {"0", "1M", "1G", "1T", "1P", "1E", "8E"};
    public static final BigInteger[] PRESET_VALUES = {
            BigInteger.ZERO,
            BigInteger.valueOf(1_000_000L),
            BigInteger.valueOf(1_000_000_000L),
            BigInteger.valueOf(1_000_000_000_000L),
            BigInteger.valueOf(1_000_000_000_000_000L),
            BigInteger.valueOf(1_000_000_000_000_000_000L),
            BigInteger.valueOf(8_000_000_000_000_000_000L)
    };

    private final int borderDark;
    private final int panelBg;
    private final int panelHi;
    private final int panelSh;
    private final int textDark;
    private final int accent;
    private final Consumer<BigInteger> onApply;

    private boolean open = false;
    private int panelX;
    private int panelY;
    private EditBox inputBox;

    public ReserveEnergyPopup(
            int borderDark, int panelBg, int panelHi, int panelSh,
            int textDark, int accent, Consumer<BigInteger> onApply
    ) {
        this.borderDark = borderDark;
        this.panelBg = panelBg;
        this.panelHi = panelHi;
        this.panelSh = panelSh;
        this.textDark = textDark;
        this.accent = accent;
        this.onApply = onApply;
    }

    public EditBox createEditBox(Font font, int x, int y, BigInteger currentValue) {
        this.panelX = x;
        this.panelY = y;
        this.inputBox = new EditBox(font, x + 6, y + 15, PANEL_W - 36, 13,
                Component.translatable("gui.sakuramemorial.reserve.input"));
        this.inputBox.setMaxLength(32);
        this.inputBox.setValue(currentValue.toString());
        this.inputBox.setVisible(this.open);
        this.inputBox.setFocused(this.open);
        return this.inputBox;
    }

    public void position(int x, int y) {
        this.panelX = x;
        this.panelY = y;
        if (this.inputBox != null) {
            this.inputBox.setPosition(x + 6, y + 15);
        }
    }

    /**
     * Positions the popup cleanly inside viewport bounds, flipping right or clamping if the left edge would clip.
     */
    public void positionClamped(int preferredLeftX, int preferredY, int screenWidth, int screenHeight, int fallbackRightX) {
        int x = preferredLeftX;
        if (x < 4) {
            if (fallbackRightX + PANEL_W <= screenWidth - 4) {
                x = fallbackRightX;
            } else {
                x = Math.max(4, Math.min(preferredLeftX, screenWidth - PANEL_W - 4));
            }
        }
        int y = Math.max(4, Math.min(preferredY, Math.max(4, screenHeight - PANEL_H - 4)));
        position(x, y);
    }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.client.renderer.Rect2i getBoundsRect() {
        return open ? new net.minecraft.client.renderer.Rect2i(panelX, panelY, PANEL_W, PANEL_H) : null;
    }

    public boolean isOpen() {
        return open;
    }

    public void toggle(BigInteger currentValue) {
        open = !open;
        if (inputBox != null) {
            inputBox.setVisible(open);
            inputBox.setFocused(open);
            if (open) {
                inputBox.setValue(currentValue.toString());
                inputBox.moveCursorToEnd(false);
            }
        }
    }

    public void close() {
        open = false;
        if (inputBox != null) {
            inputBox.setVisible(false);
            inputBox.setFocused(false);
        }
    }

    public boolean contains(double mx, double my) {
        return open && mx >= panelX && mx < panelX + PANEL_W && my >= panelY && my < panelY + PANEL_H;
    }

    public boolean isInputFocused() {
        return open && inputBox != null && inputBox.isFocused();
    }

    public void render(GuiGraphics g, Font font, int mouseX, int mouseY, BigInteger currentValue) {
        if (!open) {
            return;
        }
        int x = panelX;
        int y = panelY;
        g.fill(x + 2, y, x + PANEL_W - 2, y + PANEL_H, borderDark);
        g.fill(x, y + 2, x + PANEL_W, y + PANEL_H - 2, borderDark);
        g.fill(x + 1, y + 1, x + PANEL_W - 1, y + PANEL_H - 1, borderDark);
        g.fillGradient(x + 1, y + 1, x + PANEL_W - 1, y + PANEL_H - 1, panelHi, panelBg);
        g.fill(x + 1, y + 1, x + 2, y + 2, borderDark);
        g.fill(x + PANEL_W - 2, y + 1, x + PANEL_W - 1, y + 2, borderDark);
        g.fill(x + 1, y + PANEL_H - 2, x + 2, y + PANEL_H - 1, borderDark);
        g.fill(x + PANEL_W - 2, y + PANEL_H - 2, x + PANEL_W - 1, y + PANEL_H - 1, borderDark);
        g.fill(x + 2, y + 1, x + PANEL_W - 2, y + 2, panelHi);
        g.fill(x + 1, y + 2, x + 2, y + PANEL_H - 2, panelHi);
        g.fill(x + 2, y + PANEL_H - 2, x + PANEL_W - 2, y + PANEL_H - 1, panelSh);
        g.fill(x + PANEL_W - 2, y + 2, x + PANEL_W - 1, y + PANEL_H - 2, panelSh);
        // Header divider accent
        g.fill(x + 5, y + 12, x + PANEL_W - 5, y + 13, panelSh);

        String title = Component.translatable("gui.sakuramemorial.reserve.title").getString();
        g.pose().pushPose();
        g.pose().scale(0.75F, 0.75F, 1.0F);
        g.drawString(font, title, Math.round((x + 6) / 0.75F), Math.round((y + 5) / 0.75F), textDark, false);
        g.pose().popPose();

        // Apply button (OK) right of EditBox
        int okX = x + PANEL_W - 28;
        int okY = y + 15;
        int okW = 22;
        int okH = 13;
        boolean hovOk = mouseX >= okX && mouseX < okX + okW && mouseY >= okY && mouseY < okY + okH;
        g.fill(okX, okY, okX + okW, okY + okH, borderDark);
        g.fill(okX + 1, okY + 1, okX + okW - 1, okY + okH - 1, hovOk ? accent : panelSh);
        String ok = Component.translatable("gui.sakuramemorial.ok").getString();
        g.pose().pushPose();
        g.pose().scale(0.75F, 0.75F, 1.0F);
        g.drawString(font, ok,
                Math.round((okX + (okW - font.width(ok) * 0.75F) / 2.0F) / 0.75F),
                Math.round((okY + 4) / 0.75F), textDark, false);
        g.pose().popPose();

        // Quick preset buttons (2 rows: 4 + 3)
        int btnW = 23;
        int btnH = 13;
        int gap = 2;
        for (int i = 0; i < PRESET_LABELS.length; i++) {
            int row = i < 4 ? 0 : 1;
            int col = i < 4 ? i : (i - 4);
            int bx = x + 6 + col * (btnW + gap);
            int by = y + 34 + row * (btnH + 3);
            boolean hov = mouseX >= bx && mouseX < bx + btnW && mouseY >= by && mouseY < by + btnH;
            boolean active = PRESET_VALUES[i].equals(currentValue);
            g.fill(bx, by, bx + btnW, by + btnH, active ? accent : borderDark);
            g.fill(bx + 1, by + 1, bx + btnW - 1, by + btnH - 1, active ? 0xFF33264A : (hov ? panelHi : panelSh));
            String lbl = PRESET_LABELS[i];
            int tw = Math.round(font.width(lbl) * 0.72F);
            g.pose().pushPose();
            g.pose().scale(0.72F, 0.72F, 1.0F);
            g.drawString(font, lbl,
                    Math.round((bx + (btnW - tw) / 2.0F) / 0.72F),
                    Math.round((by + 4) / 0.72F), active ? 0xFFFFFFFF : textDark, false);
            g.pose().popPose();
        }

        // Current formatted value footer
        String cur = AstralSpireEnergyFormat.format(currentValue) + " AE";
        g.pose().pushPose();
        g.pose().scale(0.68F, 0.68F, 1.0F);
        g.drawString(font, cur, Math.round((x + 6) / 0.68F), Math.round((y + 65) / 0.68F), textDark, false);
        g.pose().popPose();
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!open || button != 0) {
            return false;
        }
        // Let clicks on the EditBox itself flow through to Screen.mouseClicked so caret/focus works!
        if (inputBox != null && inputBox.isMouseOver(mouseX, mouseY)) {
            return false;
        }
        int x = panelX;
        int y = panelY;
        int okX = x + PANEL_W - 28;
        int okY = y + 15;
        if (mouseX >= okX && mouseX < okX + 22 && mouseY >= okY && mouseY < okY + 13) {
            applyFromInput();
            return true;
        }
        int btnW = 23;
        int btnH = 13;
        int gap = 2;
        for (int i = 0; i < PRESET_LABELS.length; i++) {
            int row = i < 4 ? 0 : 1;
            int col = i < 4 ? i : (i - 4);
            int bx = x + 6 + col * (btnW + gap);
            int by = y + 34 + row * (btnH + 3);
            if (mouseX >= bx && mouseX < bx + btnW && mouseY >= by && mouseY < by + btnH) {
                BigInteger val = PRESET_VALUES[i];
                if (inputBox != null) {
                    inputBox.setValue(val.toString());
                }
                onApply.accept(val);
                return true;
            }
        }
        return contains(mouseX, mouseY);
    }

    public boolean keyPressed(int keyCode) {
        return keyPressed(keyCode, 0, 0);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!open) {
            return false;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            applyFromInput();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (isInputFocused() && inputBox != null) {
            inputBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return false;
    }

    private void applyFromInput() {
        if (inputBox == null) {
            return;
        }
        String raw = inputBox.getValue().trim();
        BigInteger parsed = parseFlexible(raw);
        if (parsed != null && parsed.signum() >= 0) {
            inputBox.setValue(parsed.toString());
            onApply.accept(parsed);
        }
    }

    private static BigInteger parseFlexible(String raw) {
        if (raw == null || raw.isEmpty()) {
            return BigInteger.ZERO;
        }
        var parsed = SakuraNumberParser.parseBigInteger(raw);
        if (parsed.isPresent()) {
            return parsed.get();
        }
        return AstralSpireEnergyFormat.parseSafe(raw);
    }

    // ==================== Unified Pixel-Art Sidebar Icons (sidebar_icons.png) ====================

    public static void drawVfxIcon(GuiGraphics g, int tx, int ty, boolean on, int accentColor) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                on ? MultiblockGuiDraw.IC_VFX_ON_C : MultiblockGuiDraw.IC_VFX_OFF_C,
                on ? MultiblockGuiDraw.IC_VFX_ON_R : MultiblockGuiDraw.IC_VFX_OFF_R);
    }

    public static void drawEnergyIcon(GuiGraphics g, int tx, int ty, boolean active) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                active ? MultiblockGuiDraw.IC_RESERVE_ON_C : MultiblockGuiDraw.IC_RESERVE_OFF_C,
                active ? MultiblockGuiDraw.IC_RESERVE_ON_R : MultiblockGuiDraw.IC_RESERVE_OFF_R);
    }

    public static void drawCatalysisIcon(GuiGraphics g, int tx, int ty, boolean on) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                on ? MultiblockGuiDraw.IC_CATALYSIS_ON_C : MultiblockGuiDraw.IC_CATALYSIS_OFF_C,
                on ? MultiblockGuiDraw.IC_CATALYSIS_ON_R : MultiblockGuiDraw.IC_CATALYSIS_OFF_R);
    }

    public static void drawClearIcon(GuiGraphics g, int tx, int ty, boolean hasIllegal) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                hasIllegal ? MultiblockGuiDraw.IC_CLEAR_ON_C : MultiblockGuiDraw.IC_CLEAR_OFF_C,
                hasIllegal ? MultiblockGuiDraw.IC_CLEAR_ON_R : MultiblockGuiDraw.IC_CLEAR_OFF_R);
    }

    public static void drawModeIcon(GuiGraphics g, int tx, int ty, appeng.api.config.CpuSelectionMode mode) {
        switch (mode) {
            case PLAYER_ONLY -> MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                    MultiblockGuiDraw.IC_MODE_PLAYER_C, MultiblockGuiDraw.IC_MODE_PLAYER_R);
            case MACHINE_ONLY -> MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                    MultiblockGuiDraw.IC_MODE_MACHINE_C, MultiblockGuiDraw.IC_MODE_MACHINE_R);
            default -> MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                    MultiblockGuiDraw.IC_MODE_ANY_C, MultiblockGuiDraw.IC_MODE_ANY_R);
        }
    }

    public static void drawOrderIcon(GuiGraphics g, int tx, int ty) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                MultiblockGuiDraw.IC_NEW_ORDER_C, MultiblockGuiDraw.IC_NEW_ORDER_R);
    }

    public static void drawCancelAllIcon(GuiGraphics g, int tx, int ty, boolean enabled) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                enabled ? MultiblockGuiDraw.IC_CANCEL_ON_C : MultiblockGuiDraw.IC_CANCEL_OFF_C,
                enabled ? MultiblockGuiDraw.IC_CANCEL_ON_R : MultiblockGuiDraw.IC_CANCEL_OFF_R);
    }

    public static void drawDownloadIcon(GuiGraphics g, int tx, int ty, boolean enabled) {
        MultiblockGuiDraw.drawSidebarIcon(g, tx, ty,
                enabled ? MultiblockGuiDraw.IC_DOWNLOAD_ON_C : MultiblockGuiDraw.IC_DOWNLOAD_OFF_C,
                enabled ? MultiblockGuiDraw.IC_DOWNLOAD_ON_R : MultiblockGuiDraw.IC_DOWNLOAD_OFF_R);
    }

    /**
     * Draws a crisp 18x18 pixel icon toggling between Custom 3D Exterior Model (radiant faceted crystal spire)
     * and Original Blocks (hollow wireframe cube).
     */
    public static void drawCustomModelIcon(GuiGraphics g, int tx, int ty, boolean customOn, int accent) {
        if (customOn) {
            int cx = tx + 9;
            int cy = ty + 9;
            // Faceted crystal/spire silhouette in accent + pale gold highlight
            g.fill(cx - 1, cy - 5, cx + 1, cy + 5, accent);
            g.fill(cx - 2, cy - 3, cx + 2, cy + 3, accent);
            g.fill(cx - 3, cy - 1, cx + 3, cy + 1, accent);
            g.fill(cx - 1, cy - 3, cx + 1, cy + 1, 0xFFFFF4D6);
            // Tiny golden halo corners
            g.fill(cx - 4, cy - 4, cx - 3, cy - 3, 0xFFFFD97D);
            g.fill(cx + 3, cy - 4, cx + 4, cy - 3, 0xFFFFD97D);
            g.fill(cx - 4, cy + 3, cx - 3, cy + 4, 0xFFFFD97D);
            g.fill(cx + 3, cy + 3, cx + 4, cy + 4, 0xFFFFD97D);
        } else {
            // Simple hollow block wireframe icon (original blocks mode)
            int x0 = tx + 5, y0 = ty + 5, x1 = tx + 13, y1 = ty + 13;
            int col = 0xFF9AA4B2;
            g.fill(x0, y0, x1, y0 + 1, col);
            g.fill(x0, y1 - 1, x1, y1, col);
            g.fill(x0, y0, x0 + 1, y1, col);
            g.fill(x1 - 1, y0, x1, y1, col);
            g.fill(x0 + 2, y0 + 2, x1 - 2, y1 - 2, 0x559AA4B2);
        }
    }

    /** Draw a tiny colored sidebar icon button (18×18). */
    public static void drawSidebarIcon(GuiGraphics g, Font font, int x, int y, String glyph, int color, boolean active) {
        if (active) {
            g.fill(x + 1, y + 1, x + 17, y + 17, 0x33FFFFFF);
        }
        int gw = font.width(glyph);
        g.drawString(font, glyph, x + (18 - gw) / 2, y + 5, color, false);
    }
}
