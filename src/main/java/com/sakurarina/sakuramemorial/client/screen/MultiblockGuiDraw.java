package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.mixin.SlotPositionAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;

/**
 * Shared high-craft rendering primitives for all Sakura Memorial GUIs.
 * Provides eye-comfortable toned beveled panels, themed left wings, glossy progress/energy meters,
 * sculpted theme-aware buttons, crisp pixel-art sidebar icons from {@code sidebar_icons.png},
 * recessed slots, pill badges, scrollbars, and dynamic slot positioning.
 */
public final class MultiblockGuiDraw {

    public static final ResourceLocation TEX_ASTRAL_CORE = tex("astral_spire_core");
    public static final ResourceLocation TEX_ASTRAL_DOWNLOAD = tex("astral_spire_download");
    public static final ResourceLocation TEX_PANTHEON_CORE = tex("permafrost_pantheon_core");
    public static final ResourceLocation TEX_WONDERLAND_CORE = tex("sakura_wonderland_core");
    public static final ResourceLocation TEX_PLANISPHERE_CORE = tex("somnium_planisphere_core");
    public static final ResourceLocation TEX_MNEMOSYNE_CORE = tex("mnemosyne_core");
    public static final ResourceLocation TEX_MNEMOSYNE_IO = tex("mnemosyne_io_port");
    public static final ResourceLocation TEX_MNEMOSYNE_LECTERN = tex("mnemosyne_lectern");
    public static final ResourceLocation TEX_LECTERN_ICONS = tex("mnemosyne_lectern_icons");
    public static final ResourceLocation TEX_SIDEBAR_ICONS = tex("sidebar_icons");

    public static final int ICON_ATLAS_W = 256;
    public static final int ICON_ATLAS_H = 64;
    public static final int HIDDEN_SLOT_POS = -10000;

    // ==================== Unified Sidebar Icon Atlas Coordinates (col, row) ====================
    // Row 0: Length (0..3), VFX (4..5), Reserve (6..7), Catalysis (8..9), Clear (10..11), Download (12..13), Priority (14), IO (15)
    public static final int IC_LEN_SHORT_C = 0, IC_LEN_SHORT_R = 0;
    public static final int IC_LEN_MEDIUM_C = 1, IC_LEN_MEDIUM_R = 0;
    public static final int IC_LEN_TALL_C = 2, IC_LEN_TALL_R = 0;
    public static final int IC_LEN_FULL_C = 3, IC_LEN_FULL_R = 0;
    public static final int IC_VFX_ON_C = 4, IC_VFX_ON_R = 0;
    public static final int IC_VFX_OFF_C = 5, IC_VFX_OFF_R = 0;
    public static final int IC_RESERVE_ON_C = 6, IC_RESERVE_ON_R = 0;
    public static final int IC_RESERVE_OFF_C = 7, IC_RESERVE_OFF_R = 0;
    public static final int IC_CATALYSIS_ON_C = 8, IC_CATALYSIS_ON_R = 0;
    public static final int IC_CATALYSIS_OFF_C = 9, IC_CATALYSIS_OFF_R = 0;
    public static final int IC_CLEAR_ON_C = 10, IC_CLEAR_ON_R = 0;
    public static final int IC_CLEAR_OFF_C = 11, IC_CLEAR_OFF_R = 0;
    public static final int IC_DOWNLOAD_ON_C = 12, IC_DOWNLOAD_ON_R = 0;
    public static final int IC_DOWNLOAD_OFF_C = 13, IC_DOWNLOAD_OFF_R = 0;
    public static final int IC_PRIORITY_C = 14, IC_PRIORITY_R = 0;
    public static final int IC_IO_CONFIG_C = 15, IC_IO_CONFIG_R = 0;

    // Row 1: Redstone (0..3), Whitelist (4..5), CPU Mode (6..8), New Order (9), Cancel All (10..11), Blocking (12..13), Lock (14..15)
    public static final int IC_REDSTONE_IGNORE_C = 0, IC_REDSTONE_IGNORE_R = 1;
    public static final int IC_REDSTONE_HIGH_C = 1, IC_REDSTONE_HIGH_R = 1;
    public static final int IC_REDSTONE_LOW_C = 2, IC_REDSTONE_LOW_R = 1;
    public static final int IC_REDSTONE_PULSE_C = 3, IC_REDSTONE_PULSE_R = 1;
    public static final int IC_WHITELIST_C = 4, IC_WHITELIST_R = 1;
    public static final int IC_WHITELIST_ACTIVE_C = 5, IC_WHITELIST_ACTIVE_R = 1;
    public static final int IC_MODE_ANY_C = 6, IC_MODE_ANY_R = 1;
    public static final int IC_MODE_PLAYER_C = 7, IC_MODE_PLAYER_R = 1;
    public static final int IC_MODE_MACHINE_C = 8, IC_MODE_MACHINE_R = 1;
    public static final int IC_NEW_ORDER_C = 9, IC_NEW_ORDER_R = 1;
    public static final int IC_CANCEL_ON_C = 10, IC_CANCEL_ON_R = 1;
    public static final int IC_CANCEL_OFF_C = 11, IC_CANCEL_OFF_R = 1;
    public static final int IC_BLOCKING_ON_C = 12, IC_BLOCKING_ON_R = 1;
    public static final int IC_BLOCKING_OFF_C = 13, IC_BLOCKING_OFF_R = 1;
    public static final int IC_LOCK_OFF_C = 14, IC_LOCK_OFF_R = 1;
    public static final int IC_LOCK_RETURN_C = 15, IC_LOCK_RETURN_R = 1;

    // Row 2: Lock Redstone High/Low (0..1), Terminal Show/Hide (2..3), Unlock (4), CPU Priority (5..6), Auto Return (7..8), Auto Balance (9..10), IO Active (11)
    public static final int IC_LOCK_RS_HIGH_C = 0, IC_LOCK_RS_HIGH_R = 2;
    public static final int IC_LOCK_RS_LOW_C = 1, IC_LOCK_RS_LOW_R = 2;
    public static final int IC_TERM_SHOW_C = 2, IC_TERM_SHOW_R = 2;
    public static final int IC_TERM_HIDE_C = 3, IC_TERM_HIDE_R = 2;
    public static final int IC_UNLOCK_C = 4, IC_UNLOCK_R = 2;
    public static final int IC_CPU_PRIO_ON_C = 5, IC_CPU_PRIO_ON_R = 2;
    public static final int IC_CPU_PRIO_OFF_C = 6, IC_CPU_PRIO_OFF_R = 2;
    public static final int IC_AUTO_RETURN_ON_C = 7, IC_AUTO_RETURN_ON_R = 2;
    public static final int IC_AUTO_RETURN_OFF_C = 8, IC_AUTO_RETURN_OFF_R = 2;
    public static final int IC_AUTO_BAL_ON_C = 9, IC_AUTO_BAL_ON_R = 2;
    public static final int IC_AUTO_BAL_OFF_C = 10, IC_AUTO_BAL_OFF_R = 2;
    public static final int IC_IO_ACTIVE_C = 11, IC_IO_ACTIVE_R = 2;

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/gui/multiblock/" + name + ".png");
    }

    private MultiblockGuiDraw() {
    }

    public record Theme(
            int borderDark,
            int panelBgTop,
            int panelBgBot,
            int panelHi,
            int panelSh,
            int cornerMain,
            int cornerBright,
            int screenBorder,
            int screenRimTop,
            int screenBgTop,
            int screenBgBot,
            int slotDark,
            int slotLight,
            int slotBg,
            int textDark,
            int accent
    ) {
        // Calm, toned-down palettes harmonized with vanilla AE2 (~75-82% luminance, zero eye glare)
        public static final Theme ASTRAL = new Theme(
                0xFF43305C, 0xFFCCC0DC, 0xFFAFA0C4, 0xFFDFD6EB, 0xFF8A76A6,
                0xFFC99E48, 0xFFF0DC96,
                0xFF4D376B, 0xFF7858A8, 0xFF151024, 0xFF1E1734,
                0xFF5F4880, 0xFFDFD6EB, 0xFFAD9CC4,
                0xFF2D1E42, 0xFF9669D9
        );
        public static final Theme PERMAFROST = new Theme(
                0xFF274769, 0xFFBDD4E6, 0xFF9BBBD4, 0xFFD5E6F2, 0xFF739AC0,
                0xFF56C4EB, 0xFFD0F2FC,
                0xFF315B85, 0xFF56A4D4, 0xFF0C1829, 0xFF13243D,
                0xFF4A6E94, 0xFFD9E9F5, 0xFFA4C1DA,
                0xFF162C47, 0xFF3B99DB
        );
        public static final Theme WONDERLAND = new Theme(
                0xFF563547, 0xFFDEC0CE, 0xFFC29EAE, 0xFFEDDCE4, 0xFF9B7184,
                0xFFE670A8, 0xFFF5DAE8,
                0xFF784860, 0xFFC46E98, 0xFF22131F, 0xFF2D192A,
                0xFF734B5E, 0xFFEADAE2, 0xFFBD99AA,
                0xFF362130, 0xFFCC6499
        );
        public static final Theme SOMNIUM = new Theme(
                0xFF492A61, 0xFFD1BFD6, 0xFFB39BC0, 0xFFE3D6E8, 0xFF8F71A1,
                0xFFD4AC4E, 0xFFF2E09E,
                0xFF6B3F8C, 0xFFA972D4, 0xFF160D26, 0xFF201338,
                0xFF6C4B7D, 0xFFE6DAE8, 0xFFBBA3C6,
                0xFF311942, 0xFFA35FD9
        );
        public static final Theme MNEMOSYNE = new Theme(
                0xFF46628F, 0xFFC6D5E8, 0xFFA8BEDA, 0xFFDCE7F5, 0xFF819EC4,
                0xFFCCA34B, 0xFFF0DF9C,
                0xFF7897C2, 0xFFE6EFFA, 0xFFD6E3F2, 0xFFC4D6EB,
                0xFF5D7DA8, 0xFFE0EBF7, 0xFFB0C4DE,
                0xFF213452, 0xFF4CA3D6
        );
        /** AE2-harmonized calm sakura-silver palette for Interface, Pattern Provider, Drive, and Machines. */
        public static final Theme AE2_SAKURA = new Theme(
                0xFF4A3D4D, 0xFFD8C2CE, 0xFFC4C2CC, 0xFFE8DBE2, 0xFF958896,
                0xFFD97AA6, 0xFFF2DCE8,
                0xFF625064, 0xFF997C92, 0xFF241C2B, 0xFF2E2438,
                0xFF756878, 0xFFE7DFE6, 0xFFA4A6B4,
                0xFF3A3142, 0xFFC9689A
        );
    }

    /** Repositions a container slot dynamically (supports moving scrolled-out slots off-screen). */
    public static void setSlotPos(Slot slot, int x, int y) {
        if (slot instanceof SlotPositionAccessor acc) {
            acc.sakuramemorial$setX(x);
            acc.sakuramemorial$setY(y);
        }
    }

    /** Hides a slot off-screen when scrolled out of the active viewport. */
    public static void hideSlot(Slot slot) {
        setSlotPos(slot, HIDDEN_SLOT_POS, HIDDEN_SLOT_POS);
    }

    /** Blits a crisp 16×16 pixel-art functional icon centered inside an 18×18 sidebar button at {@code (tx, ty)}. */
    public static void drawSidebarIcon(GuiGraphics g, int tx, int ty, int col, int row) {
        g.blit(TEX_SIDEBAR_ICONS, tx + 1, ty + 1, col * 16, row * 16, 16, 16, ICON_ATLAS_W, ICON_ATLAS_H);
    }

    /** Blits a full exact-dimension PNG background texture cleanly. */
    public static void blitBackground(GuiGraphics g, ResourceLocation texture, int x, int y, int w, int h) {
        g.blit(texture, x, y, 0, 0, w, h, w, h);
    }

    /** Draws a rich beveled gradient panel with corner filigree for dynamically sized screens/popups. */
    public static void drawThemedPanel(GuiGraphics g, int x, int y, int w, int h, Theme t) {
        g.fill(x + 2, y, x + w - 2, y + h, t.borderDark());
        g.fill(x, y + 2, x + w, y + h - 2, t.borderDark());
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, t.borderDark());
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, t.panelBgTop(), t.panelBgBot());
        // Corner notches
        g.fill(x + 1, y + 1, x + 2, y + 2, t.borderDark());
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, t.borderDark());
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, t.borderDark());
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, t.borderDark());
        // Bevel highlight & shadow
        g.fill(x + 2, y + 1, x + w - 2, y + 2, t.panelHi());
        g.fill(x + 1, y + 2, x + 2, y + h - 2, t.panelHi());
        g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, t.panelSh());
        g.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, t.panelSh());
        // Filigree corners
        drawCornerTick(g, x + 3, y + 3, 1, 1, t.cornerMain(), t.cornerBright());
        drawCornerTick(g, x + w - 4, y + 3, -1, 1, t.cornerMain(), t.cornerBright());
        drawCornerTick(g, x + 3, y + h - 4, 1, -1, t.cornerMain(), t.cornerBright());
        drawCornerTick(g, x + w - 4, y + h - 4, -1, -1, t.cornerMain(), t.cornerBright());
    }

    /** Draws a subtle embossed horizontal divider with center diamond accent. */
    public static void drawHeaderDivider(GuiGraphics g, int x, int y, int w, Theme t) {
        g.fill(x + 7, y, x + w - 7, y + 1, t.panelSh());
        g.fill(x + 7, y + 1, x + w - 7, y + 2, t.panelHi());
        int mx = x + w / 2;
        g.fill(mx, y - 1, mx + 1, y, t.panelHi());
        g.fill(mx - 1, y, mx + 2, y + 1, t.panelHi());
        g.fill(mx, y + 1, mx + 1, y + 2, t.panelSh());
    }

    private static void drawCornerTick(GuiGraphics g, int cx, int cy, int dx, int dy, int main, int bright) {
        g.fill(cx, cy, cx + 1, cy + 1, bright);
        g.fill(cx + dx, cy, cx + dx + 1, cy + 1, main);
        g.fill(cx + dx * 2, cy, cx + dx * 2 + 1, cy + 1, main);
        g.fill(cx, cy + dy, cx + 1, cy + dy + 1, main);
        g.fill(cx, cy + dy * 2, cx + 1, cy + dy * 2 + 1, main);
    }

    /** Draws a seamlessly attached left sidebar wing matching the theme. */
    public static void drawLeftWing(GuiGraphics g, int guiLeft, int guiTop, int h, Theme t) {
        int w = SakuraMachineScreen.LEFT_WING_W;
        int x = guiLeft - w;
        g.fill(x + 1, guiTop, guiLeft + 1, guiTop + 1, t.borderDark());
        g.fill(x + 1, guiTop + h - 1, guiLeft + 1, guiTop + h, t.borderDark());
        g.fill(x, guiTop + 1, x + 1, guiTop + h - 1, t.borderDark());
        g.fillGradient(x + 1, guiTop + 1, guiLeft + 1, guiTop + h - 1, t.panelBgTop(), t.panelBgBot());
        g.fill(x + 1, guiTop + 1, guiLeft, guiTop + 2, t.panelHi());
        g.fill(x + 1, guiTop + 1, x + 2, guiTop + h - 2, t.panelHi());
        g.fill(x + 1, guiTop + h - 2, guiLeft, guiTop + h - 1, t.panelSh());
    }

    /** Draws an AE2-calibrated 18×18 square sidebar button with calm theme contrast. */
    public static void drawThemedSquareButton(GuiGraphics g, int x, int y, int size, boolean hovered, boolean active, Theme t) {
        int border = hovered ? t.accent() : t.borderDark();
        int top = active ? blend(t.accent(), t.panelBgTop(), 0.35F) : (hovered ? t.panelHi() : t.panelBgTop());
        int bot = active ? blend(t.accent(), t.panelSh(), 0.45F) : (hovered ? t.panelBgTop() : t.panelSh());
        g.fill(x, y, x + size, y + size, border);
        g.fillGradient(x + 1, y + 1, x + size - 1, y + size - 1, top, bot);
        g.fill(x + 1, y + 1, x + size - 2, y + 2, active ? t.panelSh() : t.panelHi());
        g.fill(x + 1, y + 1, x + 2, y + size - 2, active ? t.panelSh() : t.panelHi());
        g.fill(x + 1, y + size - 2, x + size - 1, y + size - 1, active ? t.panelHi() : t.panelSh());
        g.fill(x + size - 2, y + 1, x + size - 1, y + size - 1, active ? t.panelHi() : t.panelSh());
    }

    /** Draws a framed dark telemetry viewport box with luminous top rim. */
    public static void drawScreenWell(GuiGraphics g, int x, int y, int w, int h, Theme t) {
        g.fill(x, y, x + w, y + h, t.screenBorder());
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, t.screenBgTop(), t.screenBgBot());
        g.fill(x + 1, y + 1, x + w - 1, y + 2, t.screenRimTop());
    }

    /** Draws a calm, eye-comfortable light card with an optional colored left stripe (Mnemosyne style). */
    public static void drawLightCard(GuiGraphics g, int x, int y, int w, int h, int border, int accentBar) {
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFD6E3F2, 0xFFC4D6EB);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFE6EFFA);
        if (accentBar != 0) {
            g.fill(x + 1, y + 1, x + 4, y + h - 1, accentBar);
        }
    }

    /** Draws an AE2-style 18×18 recessed inventory slot. */
    public static void drawSlotRecess(GuiGraphics g, int x, int y, Theme t) {
        g.fill(x, y, x + 18, y + 18, t.slotLight());
        g.fill(x, y, x + 17, y + 17, t.slotDark());
        g.fill(x + 1, y + 1, x + 17, y + 17, t.slotBg());
    }

    /** Draws an AE2-style 18×18 recessed inventory slot with explicit slot fill color. */
    public static void drawSlotRecess(GuiGraphics g, int x, int y, int dark, int light, int fill) {
        g.fill(x, y, x + 18, y + 18, light);
        g.fill(x, y, x + 17, y + 17, dark);
        g.fill(x + 1, y + 1, x + 17, y + 17, fill);
    }

    /** Draws a standard 3×9 + 1×9 player inventory grid using theme slots. */
    public static void drawPlayerInventorySlots(GuiGraphics g, int startX, int startY, Theme t) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                drawSlotRecess(g, startX + c * 18, startY + r * 18, t);
            }
        }
        for (int c = 0; c < 9; c++) {
            drawSlotRecess(g, startX + c * 18, startY + 58, t);
        }
    }

    /** Returns true if the string contains any CJK / full-width ideograph or punctuation character. */
    public static boolean containsCjk(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '\u2E80' && c <= '\u9FFF')
                    || (c >= '\uAC00' && c <= '\uD7AF')
                    || (c >= '\uF900' && c <= '\uFAFF')
                    || (c >= '\uFF00' && c <= '\uFFEF')
                    || (c >= '\u3000' && c <= '\u303F')) {
                return true;
            }
        }
        return false;
    }

    /**
     * Normalizes GUI text scale to prevent fractional nearest-neighbor downscaling (0.60F–0.90F)
     * that breaks bitmap font strokes (especially CJK Unifont). Preserves intentional AE2-style
     * micro-scales (&lt; 0.60F) for non-CJK slot quantity overlays.
     */
    public static float crispScale(String text, float requestedScale) {
        if (requestedScale >= 0.60F || containsCjk(text)) {
            return 1.0F;
        }
        return requestedScale;
    }

    /** Returns the actual rendered pixel width of {@code text} under {@link #crispScale}. */
    public static int textWidth(Font font, String text, float requestedScale) {
        return Math.round(font.width(text) * crispScale(text, requestedScale));
    }

    /** Returns the total pill width rendered by {@link #drawStatusPill} for right-alignment math. */
    public static int statusPillWidth(Font font, String label, float requestedScale) {
        return textWidth(font, label, requestedScale) + 12;
    }

    /** Draws a sculpted dark-mode button with crisp bevel, hover lift, and active accent. */
    public static void drawDarkButton(
            GuiGraphics g, Font font, int x, int y, int w, int h,
            String label, boolean hovered, boolean active, int accentBorder, int textColor
    ) {
        int border = active ? accentBorder : (hovered ? lighten(accentBorder, 24) : 0xFF5D4878);
        int bgTop = active ? (hovered ? 0xFF4B3073 : 0xFF3B245C) : (hovered ? 0xFF33234E : 0xFF231838);
        int bgBot = active ? (hovered ? 0xFF352054 : 0xFF281842) : (hovered ? 0xFF241838 : 0xFF181026);
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, bgTop, bgBot);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, hovered ? 0x55FFFFFF : 0x28FFFFFF);
        drawCenteredScaled(g, font, label, x, y, w, h, 1.0F, textColor, true);
    }

    /** Draws a sculpted calm light-mode button (for Mnemosyne sky-slate UI). */
    public static void drawLightButton(
            GuiGraphics g, Font font, int x, int y, int w, int h,
            String label, boolean hovered, boolean active, int accentColor, int textColor
    ) {
        int border = active ? accentColor : (hovered ? 0xFF4A6FA3 : 0xFF7291BC);
        int bgTop = active ? 0xFFEBD0E0 : (hovered ? 0xFFE3EEF9 : 0xFFD4E2F2);
        int bgBot = active ? 0xFFD8B5CA : (hovered ? 0xFFCBDCF0 : 0xFFBACFE8);
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, bgTop, bgBot);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFEAF2FA);
        if (active) {
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, accentColor);
        }
        drawCenteredScaled(g, font, label, x, y, w, h, 1.0F, textColor, false);
    }

    /** Draws a crisp status pill badge with left indicator dot/bar. */
    public static void drawStatusPill(
            GuiGraphics g, Font font, int x, int y, int h,
            String label, int border, int bg, int dotColor, int textColor, float scale
    ) {
        float eff = crispScale(label, scale);
        int tw = Math.round(font.width(label) * eff);
        int w = tw + 12;
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        g.fill(x + 3, y + (h - 3) / 2, x + 6, y + (h - 3) / 2 + 3, dotColor);
        int glyphH = Math.round(8 * eff);
        int ty = y + Math.max(1, (h - glyphH) / 2);
        drawScaled(g, font, label, x + 8, ty, eff, textColor, true);
    }

    /** Draws a high-contrast glossy progress/energy bar with subtle sheen and drop-shadowed label. */
    public static void drawGlossyBar(
            GuiGraphics g, Font font, int x, int y, int w, int h,
            double ratio, int border, int emptyBg, int fillTop, int fillBot,
            String label, float textScale
    ) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, emptyBg);
        int innerW = w - 2;
        int fillW = (int) Math.round(Mth.clamp(ratio, 0.0, 1.0) * innerW);
        if (fillW > 0) {
            g.fillGradient(x + 1, y + 1, x + 1 + fillW, y + h - 1, fillTop, fillBot);
            g.fill(x + 1, y + 1, x + 1 + fillW, y + 2, 0x55FFFFFF);
        }
        if (label != null && !label.isEmpty()) {
            float eff = crispScale(label, textScale);
            String clipped = truncPx(font, label, Math.max(8, Math.round((w - 8) / eff)));
            int glyphH = Math.round(8 * eff);
            int ty = y + Math.max(1, (h - glyphH) / 2);
            drawScaled(g, font, clipped, x + 4, ty, eff, 0xFFFFFFFF, true);
        }
    }

    /** Draws a glossy mini vertical/horizontal fill gauge with a reserve threshold tick. */
    public static void drawReserveMarker(GuiGraphics g, int barX, int barY, int barW, int barH, double reserveRatio) {
        if (reserveRatio <= 0.0) {
            return;
        }
        int markX = barX + 1 + (int) Math.round(Mth.clamp(reserveRatio, 0.0, 1.0) * (barW - 3));
        g.fill(markX, barY, markX + 1, barY + barH, 0xFFFFF08A);
        g.fill(markX - 1, barY - 1, markX + 2, barY, 0xFFFFD84D);
    }

    /** Draws a sleek scrollbar with rounded-cap look. */
    public static void drawScrollbar(
            GuiGraphics g, int x, int y, int h, int total, int visible, int offset,
            int trackBg, int thumbTop, int thumbBot
    ) {
        int max = Math.max(0, total - visible);
        if (max <= 0) {
            return;
        }
        g.fill(x, y, x + 4, y + h, trackBg);
        int th = Math.max(12, Math.round(h * ((float) visible / total)));
        int ty = y + Math.round((h - th) * ((float) offset / max));
        g.fillGradient(x, ty, x + 4, ty + th, thumbTop, thumbBot);
        g.fill(x, ty, x + 4, ty + 1, 0x66FFFFFF);
    }

    /** Returns true if the cursor is over the interactive scrollbar hit-zone (padded by 2px horizontally). */
    public static boolean isScrollbarHit(double mx, double my, int x, int y, int h) {
        return isInside(mx, my, x - 2, y, 8, h);
    }

    /** Maps a vertical mouse coordinate on a scrollbar track to a clamped scroll offset. */
    public static int scrollbarOffsetFromMouseY(double mouseY, int trackY, int trackH, int total, int visible) {
        int max = Math.max(0, total - visible);
        if (max <= 0) {
            return 0;
        }
        int th = Math.max(12, Math.round(trackH * ((float) visible / Math.max(1, total))));
        int travel = Math.max(1, trackH - th);
        double frac = (mouseY - trackY - th * 0.5) / travel;
        return Mth.clamp((int) Math.round(frac * max), 0, max);
    }

    public static void drawScaled(GuiGraphics g, Font font, String text, int x, int y, float scale, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float eff = crispScale(text, scale);
        if (eff >= 0.99F) {
            g.drawString(font, text, x, y, color, shadow);
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(eff, eff, 1.0F);
        g.drawString(font, text, 0, 0, color, shadow);
        g.pose().popPose();
    }

    public static void drawCenteredScaled(
            GuiGraphics g, Font font, String text, int x, int y, int w, int h,
            float maxScale, int color, boolean shadow
    ) {
        if (text == null || text.isEmpty()) {
            return;
        }
        int innerW = Math.max(4, w - 2);
        int rawW = Math.max(1, font.width(text));
        if (rawW <= innerW) {
            int dy = y + Math.max(1, (h - 8) / 2);
            g.drawString(font, text, x + (w - rawW) / 2, dy, color, shadow);
            return;
        }
        // Never sub-pixel blur CJK text; clip cleanly at crisp 1.0F
        if (containsCjk(text)) {
            String clipped = truncPx(font, text, Math.max(4, w - 4));
            int cw = font.width(clipped);
            int dy = y + Math.max(1, (h - 8) / 2);
            g.drawString(font, clipped, x + (w - cw) / 2, dy, color, shadow);
            return;
        }
        // Narrow ASCII labels (e.g. "+1000" inside a 30px button): fit cleanly without ellipsis
        float scale = Math.min(1.0F, (w - 2.0F) / rawW);
        int tw = Math.round(rawW * scale);
        int th = Math.round(8 * scale);
        int dx = x + (w - tw) / 2;
        int dy = y + Math.max(1, (h - th) / 2);
        g.pose().pushPose();
        g.pose().translate(dx, dy, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, text, 0, 0, color, shadow);
        g.pose().popPose();
    }

    public static String truncPx(Font font, String text, int maxWidthPx) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (font.width(text) <= maxWidthPx) {
            return text;
        }
        int ellW = font.width("…");
        return font.plainSubstrByWidth(text, Math.max(4, maxWidthPx - ellW)) + "…";
    }

    public static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static int lighten(int argb, int delta) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >>> 16) & 0xFF) + delta);
        int g = Math.min(255, ((argb >>> 8) & 0xFF) + delta);
        int b = Math.min(255, (argb & 0xFF) + delta);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int blend(int c1, int c2, float t) {
        int a = 0xFF;
        int r = Math.round(((c1 >>> 16) & 0xFF) * t + ((c2 >>> 16) & 0xFF) * (1.0F - t));
        int g = Math.round(((c1 >>> 8) & 0xFF) * t + ((c2 >>> 8) & 0xFF) * (1.0F - t));
        int b = Math.round((c1 & 0xFF) * t + (c2 & 0xFF) * (1.0F - t));
        return (a << 24) | (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(g, 0, 255) << 8) | Mth.clamp(b, 0, 255);
    }
}
