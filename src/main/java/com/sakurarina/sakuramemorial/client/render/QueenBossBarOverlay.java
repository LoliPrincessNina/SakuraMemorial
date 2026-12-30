package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Bespoke non-vanilla Royal Velvet, Ivory &amp; Gold Crown boss health bar for the Queen of Hearts.
 * Includes a delayed damage trail, P1/P2/P3 phase dividers (65% &amp; 30%), P3 shield indicator,
 * corner four-suit studs, and exact {@code HP / 2,500} readout.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class QueenBossBarOverlay {

    private static final String BOSSBAR_KEY = "bossbar.sakuramemorial.queen_of_hearts";
    private static final NumberFormat INT_FMT = NumberFormat.getIntegerInstance(Locale.ROOT);

    private static float smoothedTrail = 1.0F;
    private static long lastFrameMs = 0L;

    private QueenBossBarOverlay() {
    }

    @SubscribeEvent
    public static void onBossEventProgress(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Component name = event.getBossEvent().getName();
        if (!(name.getContents() instanceof TranslatableContents tc) || !BOSSBAR_KEY.equals(tc.getKey())) {
            return;
        }
        event.setCanceled(true);
        event.setIncrement(42);

        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;

        int screenW = g.guiWidth();
        int barW = Math.min(264, screenW - 40);
        int barH = 12;
        int x = (screenW - barW) / 2;
        int y = event.getY() + 18;

        float progress = Mth.clamp(event.getBossEvent().getProgress(), 0.0F, 1.0F);
        long now = System.currentTimeMillis();
        float dt = lastFrameMs == 0L ? 0.016F : Math.min(0.1F, (now - lastFrameMs) / 1000.0F);
        lastFrameMs = now;

        if (progress > smoothedTrail) {
            smoothedTrail = progress;
        } else {
            smoothedTrail = Mth.lerp(Math.min(1.0F, dt * 2.8F), smoothedTrail, progress);
        }

        boolean shieldActive = false;
        int phase = progress > 0.65F ? 1 : (progress > 0.30F ? 2 : 3);
        if (mc.level != null && mc.player != null) {
            List<QueenOfHeartsEntity> near = mc.level.getEntitiesOfClass(
                    QueenOfHeartsEntity.class, mc.player.getBoundingBox().inflate(140.0D));
            if (!near.isEmpty()) {
                QueenOfHeartsEntity q = near.get(0);
                shieldActive = q.isShieldActive();
                phase = q.getPhase();
                progress = Mth.clamp(q.getRoyalHealth() / QueenOfHeartsEntity.ROYAL_MAX_HP, 0.0F, 1.0F);
            }
        }

        float pulse = (float) (0.5 + 0.5 * Math.sin(now * 0.008));

        // 1. Outer royal gold & dark velvet frame
        g.fill(x - 4, y - 4, x + barW + 4, y + barH + 4, 0xFF1A0A14);
        g.fill(x - 3, y - 3, x + barW + 3, y + barH + 3, shieldActive ? 0xFFFFE57F : 0xFFD9AE3B);
        g.fill(x - 2, y - 2, x + barW + 2, y + barH + 2, 0xFFFFF6EE);
        g.fill(x - 1, y - 1, x + barW + 1, y + barH + 1, 0xFF331122);

        // 2. Empty royal velvet track
        g.fill(x, y, x + barW, y + barH, 0xFF210B18);
        // Subtle checkered velvet texture along track
        for (int sx = 0; sx < barW; sx += 12) {
            int segEnd = Math.min(barW, sx + 6);
            g.fill(x + sx, y, x + segEnd, y + barH / 2, 0x22FFFFFF);
            g.fill(x + Math.min(barW, sx + 6), y + barH / 2, Math.min(x + barW, x + sx + 12), y + barH, 0x18FFFFFF);
        }

        // 3. Delayed damage trail (rose-ivory)
        int trailW = Math.round(barW * smoothedTrail);
        if (trailW > 0) {
            g.fill(x, y, x + trailW, y + barH, 0xDDFFD6E3);
        }

        // 4. Main crimson HP fill (with gradient + Phase 3 pulse / Shield gold glint)
        int fillW = Math.round(barW * progress);
        if (fillW > 0) {
            int topColor;
            int botColor;
            if (shieldActive) {
                topColor = 0xFFFFD866;
                botColor = 0xFFB01536;
            } else if (phase == 3) {
                int r = Mth.clamp(Math.round(190 + 55 * pulse), 0, 255);
                topColor = 0xFF000000 | (r << 16) | (0x18 << 8) | 0x45;
                botColor = 0xFF6E0820;
            } else if (phase == 2) {
                topColor = 0xFFE62650;
                botColor = 0xFF820C28;
            } else {
                topColor = 0xFFDE2850;
                botColor = 0xFF941130;
            }
            g.fillGradient(x, y, x + fillW, y + barH, topColor, botColor);
            // Glossy top bevel
            g.fill(x, y + 1, x + fillW, y + 3, 0x44FFFFFF);
        }

        // 5. Phase divider ticks at 65% and 30%
        int tick65 = x + Math.round(barW * 0.65F);
        int tick30 = x + Math.round(barW * 0.30F);
        g.fill(tick65 - 1, y - 2, tick65 + 1, y + barH + 2, 0xFFF2C649);
        g.fill(tick30 - 1, y - 2, tick30 + 1, y + barH + 2, 0xFFF2C649);

        // 6. Corner Four-Suit ruby/ivory/gold studs
        drawCornerGem(g, x - 6, y + barH / 2, 0xFFFF2457);
        drawCornerGem(g, x + barW + 6, y + barH / 2, 0xFFFF2457);

        // 7. Mini golden crown crest centered atop the frame
        int cx = screenW / 2;
        int cy = y - 5;
        g.fill(cx - 10, cy - 2, cx + 10, cy + 2, 0xFFF2C649);
        g.fill(cx - 10, cy - 5, cx - 7, cy - 2, 0xFFFFF0A6);
        g.fill(cx - 2, cy - 7, cx + 2, cy - 2, 0xFFFFF0A6);
        g.fill(cx + 7, cy - 5, cx + 10, cy - 2, 0xFFFFF0A6);
        g.fill(cx - 1, cy - 4, cx + 1, cy, 0xFFFF2457);

        // 8. Title above bar & exact HP readout centered on bar
        String phaseTag = shieldActive ? " [SHIELD 75%]" : (phase == 3 ? " [III]" : (phase == 2 ? " [II]" : " [I]"));
        String suitL = "\u2665 ";
        String suitR = " \u2660";
        Component title = Component.literal(suitL)
                .withColor(0xFF3366)
                .append(name.copy().withColor(0xFFF6EE))
                .append(Component.literal(phaseTag).withColor(shieldActive ? 0xFFE57F : 0xF2C649))
                .append(Component.literal(suitR).withColor(0xE0D4FF));
        int tw = font.width(title);
        g.drawString(font, title, cx - tw / 2, y - 16, 0xFFFFFF, true);

        int hpNow = Math.round(progress * QueenOfHeartsEntity.ROYAL_MAX_HP);
        String hpText = INT_FMT.format(hpNow) + " / " + INT_FMT.format(Math.round(QueenOfHeartsEntity.ROYAL_MAX_HP));
        int hw = font.width(hpText);
        g.drawString(font, hpText, cx - hw / 2, y + 2, 0xFFFFF6EE, true);
    }

    private static void drawCornerGem(GuiGraphics g, int cx, int cy, int col) {
        g.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFFF2C649);
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF1A0A14);
        g.fill(cx - 1, cy - 1, cx + 1, cy + 1, col);
    }
}
