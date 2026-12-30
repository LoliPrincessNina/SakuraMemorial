package com.sakurarina.sakuramemorial.client.screen;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.BooleanSupplier;

/**
 * Custom Bumblezone-style dimension transition loading screen for entering and waking from
 * <b>Alice in Wonderland</b> ({@code sakuramemorial:alice_in_wonderland}).
 * Features a twilight sky gradient, animated Looking-Glass zoom frames, drifting card-suit &amp;
 * sakura motifs, a sweeping golden pocket watch crest, and whimsical Carroll-inspired quotes.
 */
public class WonderlandReceivingLevelScreen extends ReceivingLevelScreen {

    private static final String[] SUITS = {"\u2665", "\u2660", "\u2666", "\u2663"};
    private static final int[] SUIT_COLORS = {0xFFFF4D79, 0xFFE8DCFF, 0xFFFF90B3, 0xFFD0C4FF};
    private static final String[] MOTIFS = {"\u2665", "\u2660", "\u2666", "\u2663", "\u2726"};

    private final boolean entering;
    private final int quoteIdx;

    public WonderlandReceivingLevelScreen(BooleanSupplier levelReceived, ReceivingLevelScreen.Reason reason, boolean entering) {
        super(levelReceived, reason);
        this.entering = entering;
        this.quoteIdx = Math.floorMod((int) (Util.getMillis() / 1000L), 4);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Suppress vanilla dirt / Nether portal overlay completely
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = this.width;
        int h = this.height;
        int cx = w / 2;
        int cy = h / 2;
        long ms = Util.getMillis();

        // 1. Dreamy twilight sky gradient
        if (this.entering) {
            g.fillGradient(0, 0, w, h, 0xFF140826, 0xFF4C1B4E);
        } else {
            g.fillGradient(0, 0, w, h, 0xFF1C1538, 0xFF723E74);
        }

        // 2. Animated perspective Looking-Glass tunnel (6 concentric zooming frames)
        float cycle = (ms % 2400L) / 2400.0F;
        for (int i = 0; i < 6; i++) {
            float t = (cycle + i / 6.0F) % 1.0F;
            float depth = this.entering ? t : (1.0F - t);
            float scale = 0.14F + depth * depth * 1.15F;
            int rw = Math.max(12, Math.round(w * 0.56F * scale));
            int rh = Math.max(8, Math.round(h * 0.56F * scale));
            int x0 = cx - rw;
            int y0 = cy - rh;
            int x1 = cx + rw;
            int y1 = cy + rh;
            int alpha = Mth.clamp(Math.round((1.0F - Math.abs(depth - 0.55F) * 1.6F) * 72.0F), 10, 68);
            int rgb = (i % 2 == 0) ? 0xFFF6EE : 0xFF4D88;
            int col = (alpha << 24) | rgb;
            g.fill(x0, y0, x1, y0 + 2, col);
            g.fill(x0, y1 - 2, x1, y1, col);
            g.fill(x0, y0, x0 + 2, y1, col);
            g.fill(x1 - 2, y0, x1, y1, col);
        }

        // 3. Drifting card-suit & sakura sparkle motifs
        float drift = (ms % 12000L) / 12000.0F;
        for (int i = 0; i < 24; i++) {
            float seedX = ((i * 73 + 19) % 100) / 100.0F;
            float seedY = ((i * 41 + 7) % 100) / 100.0F;
            float speed = 0.65F + (i % 4) * 0.22F;
            float prog = this.entering
                    ? (seedY + drift * speed) % 1.0F
                    : (1.0F + seedY - (drift * speed) % 1.0F) % 1.0F;
            int px = Math.round(seedX * w + Mth.sin((ms * 0.0018F) + i) * 14.0F);
            int py = Math.round(prog * (h + 24)) - 12;
            String glyph = MOTIFS[i % MOTIFS.length];
            int color = switch (i % 5) {
                case 0 -> 0xBBFF4D79;
                case 1 -> 0xAAE8DCFF;
                case 2 -> 0xBBFF90B3;
                case 3 -> 0xAAD0C4FF;
                default -> 0xCCF2C649;
            };
            g.drawString(this.font, glyph, px, py, color, false);
        }

        // 4. Animated Golden Pocket-Watch Crest centered above plaque
        drawPocketWatch(g, cx, cy - 42, ms);

        // 5. Royal Velvet & Gold Title Plaque
        int pw = Math.min(320, w - 32);
        int ph = 48;
        int px0 = cx - pw / 2;
        int py0 = cy - 4;
        g.fill(px0 - 3, py0 - 3, px0 + pw + 3, py0 + ph + 3, 0xFF1A0A14);
        g.fill(px0 - 2, py0 - 2, px0 + pw + 2, py0 + ph + 2, 0xFFD9AE3B);
        g.fill(px0 - 1, py0 - 1, px0 + pw + 1, py0 + ph + 1, 0xFFFFF6EE);
        g.fill(px0, py0, px0 + pw, py0 + ph, 0xEE220C1A);

        Component title = Component.translatable(
                this.entering
                        ? "screen.sakuramemorial.wonderland.entering_title"
                        : "screen.sakuramemorial.wonderland.leaving_title");
        Component quote = Component.translatable("screen.sakuramemorial.wonderland.quote_" + (this.quoteIdx + 1));

        g.drawCenteredString(this.font, title, cx, py0 + 11, 0xFFF2C649);
        g.drawCenteredString(this.font, quote, cx, py0 + 28, 0xFFFFE6F0);

        // 6. Sequential Four-Suit Progress Indicator
        int activeSuit = (int) ((ms / 350L) % 4L);
        int suitY = py0 + ph + 14;
        for (int s = 0; s < 4; s++) {
            int sx = cx - 30 + s * 20;
            boolean active = (s == activeSuit);
            int col = active ? SUIT_COLORS[s] : 0x66886688;
            g.drawCenteredString(this.font, SUITS[s], sx, suitY + (active ? -2 : 0), col);
        }
    }

    private static void drawPocketWatch(GuiGraphics g, int cx, int cy, long ms) {
        // Watch top crown loop
        g.fill(cx - 4, cy - 23, cx + 4, cy - 18, 0xFFD9AE3B);
        g.fill(cx - 2, cy - 21, cx + 2, cy - 19, 0xFF1A0A14);
        // Octagonal golden outer bezel (radius 18)
        for (int dy = -18; dy <= 18; dy++) {
            int halfW = (int) Math.round(Math.sqrt(Math.max(0, 18.0 * 18.0 - dy * dy)));
            g.fill(cx - halfW, cy + dy, cx + halfW, cy + dy + 1, 0xFFD9AE3B);
        }
        // Ivory watch dial (radius 14)
        for (int dy = -14; dy <= 14; dy++) {
            int halfW = (int) Math.round(Math.sqrt(Math.max(0, 14.0 * 14.0 - dy * dy)));
            g.fill(cx - halfW, cy + dy, cx + halfW, cy + dy + 1, 0xFFFFF6EE);
        }
        // Cardinal hour ticks
        g.fill(cx - 1, cy - 13, cx + 1, cy - 10, 0xFF2B1324);
        g.fill(cx - 1, cy + 10, cx + 1, cy + 13, 0xFFB01536); // Crimson 6 o'clock!
        g.fill(cx - 13, cy - 1, cx - 10, cy + 1, 0xFF2B1324);
        g.fill(cx + 10, cy - 1, cx + 13, cy + 1, 0xFF2B1324);

        // Sweeping minute hand & gentle hour hand centered around 6 o'clock
        float minAngle = (ms % 3200L) / 3200.0F * (float) (Math.PI * 2.0) - (float) (Math.PI * 0.5);
        float hourAngle = (float) (Math.PI * 0.5) + Mth.sin(ms * 0.0015F) * 0.25F;
        drawHand(g, cx, cy, minAngle, 11, 0xFF1A0A14);
        drawHand(g, cx, cy, hourAngle, 7, 0xFFB01536);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFD9AE3B);
    }

    private static void drawHand(GuiGraphics g, int cx, int cy, float angle, int len, int color) {
        for (int r = 0; r <= len; r++) {
            int px = cx + Math.round(Mth.cos(angle) * r);
            int py = cy + Math.round(Mth.sin(angle) * r);
            g.fill(px, py, px + 2, py + 2, color);
        }
    }
}
