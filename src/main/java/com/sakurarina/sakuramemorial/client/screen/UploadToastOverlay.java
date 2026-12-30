package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.network.UploadToastPayload;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Interactive top-right floating Toast overlay for pattern upload &amp;
 * Pantheon auto-pull notifications.
 * <ul>
 * <li>Renders above terminal GUIs ({@link ScreenEvent.Render.Post}) and HUD
 * ({@link RenderGuiEvent.Post}).</li>
 * <li>All status badges, line icons, pin icon, and close [x] button are drawn
 * purely via {@link GuiGraphics} pixels.</li>
 * <li>Clicking a Toast card pins it so it stays open indefinitely; clicking the
 * top-right [x] button closes it manually.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class UploadToastOverlay {

    private static final int MAX_VISIBLE_TOASTS = 5;
    private static final int TOAST_WIDTH = 248;
    private static final int MARGIN_RIGHT = 8;
    private static final int MARGIN_TOP = 8;
    private static final int TOAST_GAP = 5;
    private static final int CLOSE_BTN_SIZE = 11;
    private static final int SLIDE_MS = 180;

    private static final List<ActiveToast> ACTIVE_TOASTS = new ArrayList<>();

    private static final class ActiveToast {
        final UploadToastPayload payload;
        final ItemStack targetIcon;
        final long createdMs;
        final int durationMs;
        boolean pinned = false;
        // Cached hitboxes from last render pass
        int lastX, lastY, lastW, lastH;
        int closeX, closeY;

        ActiveToast(UploadToastPayload payload) {
            this.payload = payload;
            this.targetIcon = resolveTargetIcon(payload.targetType());
            this.createdMs = Util.getMillis();
            this.durationMs = Math.max(1500, payload.durationMs());
        }
    }

    private UploadToastOverlay() {
    }

    public static void pushToast(UploadToastPayload payload) {
        ACTIVE_TOASTS.add(0, new ActiveToast(payload));
        while (ACTIVE_TOASTS.size() > MAX_VISIBLE_TOASTS) {
            // Prefer removing oldest unpinned toast first
            int removeIdx = -1;
            for (int i = ACTIVE_TOASTS.size() - 1; i >= 0; i--) {
                if (!ACTIVE_TOASTS.get(i).pinned) {
                    removeIdx = i;
                    break;
                }
            }
            if (removeIdx < 0) {
                removeIdx = ACTIVE_TOASTS.size() - 1;
            }
            ACTIVE_TOASTS.remove(removeIdx);
        }
    }

    private static ItemStack resolveTargetIcon(int targetType) {
        return switch (targetType) {
            case UploadToastPayload.TARGET_WONDERLAND -> new ItemStack(ModBlocks.SAKURA_WONDERLAND_CORE.get());
            case UploadToastPayload.TARGET_QUANTUM -> new ItemStack(
                    com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.QUANTUM_CRAFTER.getBlock());
            default -> new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get());
        };
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || ACTIVE_TOASTS.isEmpty()) {
            return;
        }
        renderToasts(event.getGuiGraphics(), mc.getWindow().getGuiScaledWidth(), -1, -1);
    }

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (ACTIVE_TOASTS.isEmpty()) {
            return;
        }
        renderToasts(event.getGuiGraphics(), event.getScreen().width, event.getMouseX(), event.getMouseY());
    }

    @SubscribeEvent
    public static void onScreenMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || ACTIVE_TOASTS.isEmpty()) {
            return;
        }
        double mx = event.getMouseX();
        double my = event.getMouseY();
        Iterator<ActiveToast> it = ACTIVE_TOASTS.iterator();
        while (it.hasNext()) {
            ActiveToast t = it.next();
            if (mx >= t.lastX && mx <= t.lastX + t.lastW && my >= t.lastY && my <= t.lastY + t.lastH) {
                if (mx >= t.closeX && mx <= t.closeX + CLOSE_BTN_SIZE
                        && my >= t.closeY && my <= t.closeY + CLOSE_BTN_SIZE) {
                    it.remove();
                } else {
                    t.pinned = !t.pinned;
                }
                event.setCanceled(true);
                return;
            }
        }
    }

    private static void renderToasts(GuiGraphics g, int screenWidth, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        long now = Util.getMillis();

        // Prune expired unpinned toasts
        ACTIVE_TOASTS.removeIf(t -> !t.pinned && (now - t.createdMs) >= t.durationMs);
        if (ACTIVE_TOASTS.isEmpty()) {
            return;
        }

        var pose = g.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 900.0F);

        int yCursor = MARGIN_TOP;
        for (ActiveToast t : ACTIVE_TOASTS) {
            long elapsed = now - t.createdMs;
            float slideIn = Math.min(1.0F, elapsed / (float) SLIDE_MS);
            float ease = 1.0F - (1.0F - slideIn) * (1.0F - slideIn);

            int textStartXOffset = 28;
            int rightReserve = CLOSE_BTN_SIZE + (t.pinned ? 14 : 6);
            int titleWrapW = TOAST_WIDTH - textStartXOffset - rightReserve;
            int bodyWrapW = TOAST_WIDTH - textStartXOffset - 10;

            List<FormattedCharSequence> titleLines = font.split(t.payload.title(), Math.max(80, titleWrapW));
            List<WrappedBodyLine> bodyLines = new ArrayList<>();
            for (UploadToastPayload.ToastLine line : t.payload.lines()) {
                int iconIndent = line.iconType() != UploadToastPayload.ICON_NONE ? 10 : 0;
                List<FormattedCharSequence> split = font.split(line.text(), Math.max(80, bodyWrapW - iconIndent));
                for (int i = 0; i < split.size(); i++) {
                    bodyLines.add(new WrappedBodyLine(i == 0 ? line.iconType() : UploadToastPayload.ICON_NONE,
                            iconIndent, split.get(i)));
                }
            }

            int contentHeight = Math.max(20,
                    titleLines.size() * 10 + bodyLines.size() * 10 + (bodyLines.isEmpty() ? 0 : 2));
            int h = contentHeight + 10; // top/bottom padding + progress bar
            int targetX = screenWidth - TOAST_WIDTH - MARGIN_RIGHT;
            int x = (int) (targetX + (1.0F - ease) * (TOAST_WIDTH + MARGIN_RIGHT + 12));
            int y = yCursor;

            t.lastX = x;
            t.lastY = y;
            t.lastW = TOAST_WIDTH;
            t.lastH = h;
            t.closeX = x + TOAST_WIDTH - CLOSE_BTN_SIZE - 4;
            t.closeY = y + 4;

            boolean cardHovered = mouseX >= x && mouseX <= x + TOAST_WIDTH && mouseY >= y && mouseY <= y + h;
            boolean closeHovered = mouseX >= t.closeX && mouseX <= t.closeX + CLOSE_BTN_SIZE
                    && mouseY >= t.closeY && mouseY <= t.closeY + CLOSE_BTN_SIZE;

            int accent = resolveAccentColor(t.payload.badgeType());
            int borderColor = t.pinned ? 0xFFFFD866 : (cardHovered ? 0xFFE6ECFF : (0xCC000000 | (accent & 0x00FFFFFF)));
            int bgColor = t.pinned ? 0xEE181A28 : 0xE6141622;

            // Card background & crisp 1px border + left accent bar
            g.fill(x, y, x + TOAST_WIDTH, y + h, borderColor);
            g.fill(x + 1, y + 1, x + TOAST_WIDTH - 1, y + h - 1, bgColor);
            g.fill(x + 1, y + 1, x + 3, y + h - 1, accent);

            // Target 3D block icon on the left
            int iconX = x + 7;
            int iconY = y + 6;
            g.renderItem(t.targetIcon, iconX, iconY);

            // Pixel-drawn status badge at bottom-right of the 3D icon
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 220.0F);
            drawStatusBadge(g, iconX + 9, iconY + 9, t.payload.badgeType());
            pose.popPose();

            // Title lines
            int tx = x + textStartXOffset;
            int ty = y + 5;
            for (FormattedCharSequence seq : titleLines) {
                g.drawString(font, seq, tx, ty, 0xFFF4F6FA, true);
                ty += 10;
            }
            if (!bodyLines.isEmpty()) {
                ty += 2;
            }

            // Detail lines with pixel-drawn per-line icons
            for (WrappedBodyLine bl : bodyLines) {
                if (bl.iconType != UploadToastPayload.ICON_NONE) {
                    drawLineIcon(g, tx, ty + 1, bl.iconType);
                }
                g.drawString(font, bl.seq, tx + bl.indent, ty, 0xFFD4D9E6, false);
                ty += 10;
            }

            // Pin indicator (pure pixel pushpin) when pinned
            if (t.pinned) {
                drawPinIcon(g, t.closeX - 10, t.closeY + 2);
            }

            // Pure pixel [x] close button
            drawCloseButton(g, t.closeX, t.closeY, closeHovered);

            // Bottom countdown progress bar (or solid gold bar when pinned)
            int barY = y + h - 3;
            int barMaxW = TOAST_WIDTH - 4;
            if (t.pinned) {
                g.fill(x + 2, barY, x + 2 + barMaxW, barY + 2, 0xFFFFD866);
            } else {
                float rem = Math.max(0.0F, 1.0F - (elapsed / (float) t.durationMs));
                int barW = Math.round(barMaxW * rem);
                g.fill(x + 2, barY, x + 2 + barMaxW, barY + 2, 0x552A2E3F);
                if (barW > 0) {
                    g.fill(x + 2, barY, x + 2 + barW, barY + 2, accent);
                }
            }

            yCursor += h + TOAST_GAP;
        }

        pose.popPose();
    }

    private record WrappedBodyLine(int iconType, int indent, FormattedCharSequence seq) {
    }

    private static int resolveAccentColor(int badgeType) {
        return switch (badgeType) {
            case UploadToastPayload.BADGE_WARNING -> 0xFFFFC845;
            case UploadToastPayload.BADGE_ERROR -> 0xFFFF5A66;
            case UploadToastPayload.BADGE_AUTO_PULL -> 0xFF55E0FF;
            default -> 0xFF5CE68A;
        };
    }

    /**
     * Draws a 7×7 pixel status badge (check, warning triangle, red X, or cyan
     * arrow).
     */
    private static void drawStatusBadge(GuiGraphics g, int x, int y, int badgeType) {
        g.fill(x - 1, y - 1, x + 8, y + 8, 0xDD10121A);
        switch (badgeType) {
            case UploadToastPayload.BADGE_ERROR -> {
                int c = 0xFFFF5A66;
                for (int i = 0; i < 7; i++) {
                    g.fill(x + i, y + i, x + i + 1, y + i + 1, c);
                    g.fill(x + 6 - i, y + i, x + 7 - i, y + i + 1, c);
                }
            }
            case UploadToastPayload.BADGE_WARNING -> {
                int c = 0xFFFFC845;
                g.fill(x + 3, y, x + 4, y + 1, c);
                g.fill(x + 2, y + 1, x + 5, y + 3, c);
                g.fill(x + 1, y + 3, x + 6, y + 5, c);
                g.fill(x, y + 5, x + 7, y + 7, c);
                // Dark exclamation mark inside
                g.fill(x + 3, y + 2, x + 4, y + 5, 0xFF1A1610);
                g.fill(x + 3, y + 6, x + 4, y + 7, 0xFF1A1610);
            }
            case UploadToastPayload.BADGE_AUTO_PULL -> {
                int c = 0xFF55E0FF;
                g.fill(x + 3, y, x + 4, y + 1, c);
                g.fill(x + 2, y + 1, x + 5, y + 2, c);
                g.fill(x + 1, y + 2, x + 6, y + 3, c);
                g.fill(x + 3, y + 3, x + 4, y + 6, c);
                g.fill(x + 1, y + 6, x + 6, y + 7, c);
            }
            default -> {
                int c = 0xFF5CE68A;
                g.fill(x, y + 3, x + 1, y + 4, c);
                g.fill(x + 1, y + 4, x + 2, y + 5, c);
                g.fill(x + 2, y + 5, x + 3, y + 6, c);
                g.fill(x + 3, y + 4, x + 4, y + 5, c);
                g.fill(x + 4, y + 3, x + 5, y + 4, c);
                g.fill(x + 5, y + 2, x + 6, y + 3, c);
                g.fill(x + 6, y + 1, x + 7, y + 2, c);
            }
        }
    }

    /** Draws a 7×7 pixel icon at the start of a detail line. */
    private static void drawLineIcon(GuiGraphics g, int x, int y, int iconType) {
        switch (iconType) {
            case UploadToastPayload.ICON_AUTO_PULL -> {
                int c = 0xFF55E0FF;
                g.fill(x + 3, y, x + 4, y + 1, c);
                g.fill(x + 2, y + 1, x + 5, y + 2, c);
                g.fill(x + 1, y + 2, x + 6, y + 3, c);
                g.fill(x + 3, y + 3, x + 4, y + 6, c);
                g.fill(x + 1, y + 6, x + 6, y + 7, c);
            }
            case UploadToastPayload.ICON_MISSING_MODULE -> {
                int c = 0xFFFFD84D;
                g.fill(x + 3, y, x + 4, y + 1, c);
                g.fill(x + 2, y + 1, x + 5, y + 3, c);
                g.fill(x + 1, y + 3, x + 6, y + 5, c);
                g.fill(x, y + 5, x + 7, y + 7, c);
                g.fill(x + 3, y + 2, x + 4, y + 5, 0xFF1A1610);
                g.fill(x + 3, y + 6, x + 4, y + 7, 0xFF1A1610);
            }
            case UploadToastPayload.ICON_MISSING_CATALYST -> {
                int c = 0xFFFF9B3D;
                g.fill(x + 3, y, x + 4, y + 1, c);
                g.fill(x + 2, y + 1, x + 5, y + 2, c);
                g.fill(x + 1, y + 2, x + 6, y + 5, c);
                g.fill(x + 2, y + 5, x + 5, y + 6, c);
                g.fill(x + 3, y + 6, x + 4, y + 7, c);
                g.fill(x + 3, y + 3, x + 4, y + 4, 0xFFFFE6B8);
            }
            case UploadToastPayload.ICON_CRAFT_ORDER -> {
                int c = 0xFFD08BFF;
                g.fill(x + 2, y, x + 5, y + 1, c);
                g.fill(x + 2, y + 6, x + 5, y + 7, c);
                g.fill(x, y + 2, x + 1, y + 5, c);
                g.fill(x + 6, y + 2, x + 7, y + 5, c);
                g.fill(x + 1, y + 1, x + 6, y + 6, c);
                g.fill(x + 2, y + 2, x + 5, y + 5, 0xFF181A28);
            }
            case UploadToastPayload.ICON_ERROR -> {
                int c = 0xFFFF5A66;
                for (int i = 0; i < 7; i++) {
                    g.fill(x + i, y + i, x + i + 1, y + i + 1, c);
                    g.fill(x + 6 - i, y + i, x + 7 - i, y + i + 1, c);
                }
            }
            default -> {
            }
        }
    }

    /** Draws a 7×7 pixel pushpin icon indicating the Toast is pinned. */
    private static void drawPinIcon(GuiGraphics g, int x, int y) {
        int gold = 0xFFFFD866;
        int tip = 0xFFD0D6E4;
        g.fill(x + 1, y, x + 6, y + 1, gold);
        g.fill(x + 2, y + 1, x + 5, y + 3, gold);
        g.fill(x + 1, y + 3, x + 6, y + 4, gold);
        g.fill(x + 3, y + 4, x + 4, y + 7, tip);
    }

    /** Draws an 11×11 pixel close [x] button with hover highlight. */
    private static void drawCloseButton(GuiGraphics g, int x, int y, boolean hovered) {
        int bg = hovered ? 0xCC9E2634 : 0x662A2E3F;
        int border = hovered ? 0xFFFF6B7A : 0x88525870;
        int cross = hovered ? 0xFFFFFFFF : 0xFFB8C0D4;
        g.fill(x, y, x + CLOSE_BTN_SIZE, y + CLOSE_BTN_SIZE, border);
        g.fill(x + 1, y + 1, x + CLOSE_BTN_SIZE - 1, y + CLOSE_BTN_SIZE - 1, bg);
        for (int i = 0; i < 5; i++) {
            g.fill(x + 3 + i, y + 3 + i, x + 4 + i, y + 4 + i, cross);
            g.fill(x + 7 - i, y + 3 + i, x + 8 - i, y + 4 + i, cross);
        }
    }
}
