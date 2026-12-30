package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.network.WonderlandAe2ActionPayload;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChronoWeatherStaffScreen extends Screen {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int PANEL_W = 236;
    private static final int PANEL_H = 166;
    private static final int BTN_SIZE = 18;

    private static final WonderlandCelestialAction[] TIMES = {
            WonderlandCelestialAction.TIME_DAWN,
            WonderlandCelestialAction.TIME_NOON,
            WonderlandCelestialAction.TIME_DUSK,
            WonderlandCelestialAction.TIME_MIDNIGHT
    };
    private static final WonderlandCelestialAction[] WEATHERS = {
            WonderlandCelestialAction.WEATHER_CLEAR,
            WonderlandCelestialAction.WEATHER_RAIN,
            WonderlandCelestialAction.WEATHER_THUNDER
    };

    private final InteractionHand hand;

    public ChronoWeatherStaffScreen(InteractionHand hand) {
        super(Component.translatable("item.sakuramemorial.chrono_weather_staff"));
        this.hand = hand;
    }

    private int leftPos() {
        return (this.width - PANEL_W) / 2;
    }

    private int topPos() {
        return (this.height - PANEL_H) / 2;
    }

    private int helpTabX() {
        return leftPos() - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int helpTabY() {
        return topPos() + 4;
    }

    private boolean isFixedTime() {
        return this.minecraft != null && this.minecraft.level != null
                && this.minecraft.level.dimensionType().hasFixedTime();
    }

    private void triggerAction(WonderlandCelestialAction act) {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
        PacketDistributor.sendToServer(new WonderlandAe2ActionPayload(hand == InteractionHand.OFF_HAND, act.ordinal()));
        this.onClose();
    }

    /**
     * Fix 1.21.1 blur ordering: call {@code super.renderBackground} FIRST so background blur
     * sits behind the themed panel rather than obscuring it.
     */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        int x = leftPos();
        int y = topPos();
        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawLeftWing(g, x, y, 28, THEME);
        }
        MultiblockGuiDraw.drawThemedPanel(g, x, y, PANEL_W, PANEL_H, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 18, PANEL_W, THEME);
        MultiblockGuiDraw.drawScreenWell(g, x + 10, y + 26, PANEL_W - 20, 94, THEME);
        MultiblockGuiDraw.drawScreenWell(g, x + 10, y + 126, PANEL_W - 20, 30, THEME);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        int x = leftPos();
        int y = topPos();
        boolean fixedTime = isFixedTime();

        if (GuideMeBridge.isLoaded()) {
            int hx = helpTabX();
            int hy = helpTabY();
            MultiblockGuiDraw.drawThemedSquareButton(g, hx, hy, BTN_SIZE, inside(mouseX, mouseY, hx, hy, BTN_SIZE, BTN_SIZE), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, hx, hy);
        }

        String headerTitle = MultiblockGuiDraw.truncPx(font, title.getString(), PANEL_W - 20);
        g.drawCenteredString(font, headerTitle, x + PANEL_W / 2, y + 6, 0xFFFFE8F4);
        g.drawString(font, Component.translatable("gui.sakuramemorial.celestial.time_section"),
                x + 18, y + 32, 0xFFFFD8EC, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.celestial.weather_section"),
                x + 18, y + 74, 0xFFC8E8FF, false);

        List<Component> tooltip = null;
        if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, helpTabX(), helpTabY(), BTN_SIZE, BTN_SIZE)) {
            tooltip = List.of(Component.translatable("gui.sakuramemorial.open_guide"));
        } else if (font.width(title.getString()) > PANEL_W - 20
                && inside(mouseX, mouseY, x + 10, y + 5, PANEL_W - 20, font.lineHeight)) {
            tooltip = List.of(title);
        }

        for (int i = 0; i < TIMES.length; i++) {
            int bx = x + 18 + i * 52;
            int by = y + 44;
            boolean hov = inside(mouseX, mouseY, bx, by, 44, 24);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 44, 24, "", hov, false,
                    fixedTime ? 0xFF705864 : THEME.accent(), 0xFFFFF0F4);
            FourSuitCelestialAnchorScreen.drawCelestialIcon(g, bx + 14, by + 4, i, 0);
            if (fixedTime) {
                g.fill(bx + 1, by + 1, bx + 43, by + 23, 0x70201018);
            }
            if (hov) {
                tooltip = new ArrayList<>();
                tooltip.add(Component.translatable(TIMES[i].translationKey).withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltip.add(Component.literal(TIMES[i].formatCost(false)).withStyle(ChatFormatting.GRAY));
                if (fixedTime) {
                    tooltip.add(Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                            .withStyle(ChatFormatting.YELLOW));
                }
            }
        }

        for (int i = 0; i < WEATHERS.length; i++) {
            int bx = x + 18 + i * 70;
            int by = y + 86;
            boolean hov = inside(mouseX, mouseY, bx, by, 60, 24);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 60, 24, "", hov, false, THEME.accent(), 0xFFFFF0F4);
            FourSuitCelestialAnchorScreen.drawCelestialIcon(g, bx + 22, by + 4, 4 + i, 0);
            if (hov) {
                tooltip = List.of(
                        Component.translatable(WEATHERS[i].translationKey).withStyle(ChatFormatting.AQUA),
                        Component.literal(WEATHERS[i].formatCost(false)).withStyle(ChatFormatting.GRAY)
                );
            }
        }

        // Wrapped footer notice strictly confined inside the dark footer well (x+10..x+PANEL_W-10)
        Component footer = fixedTime
                ? Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                : Component.translatable("gui.sakuramemorial.celestial.hint");
        int footerCol = fixedTime ? 0xFFFFD860 : 0xFFE6C8DA;
        int maxTextW = PANEL_W - 32;
        List<FormattedCharSequence> lines = font.split(footer, maxTextW);
        if (lines.size() <= 2) {
            int lineH = 10;
            int startY = y + 126 + (30 - lines.size() * lineH) / 2 + 1;
            for (int i = 0; i < lines.size(); i++) {
                int lw = font.width(lines.get(i));
                g.drawString(font, lines.get(i), x + (PANEL_W - lw) / 2, startY + i * lineH, footerCol, false);
            }
        } else {
            float scale = 0.85F;
            List<FormattedCharSequence> scaledLines = font.split(footer, Math.round(maxTextW / scale));
            int show = Math.min(2, scaledLines.size());
            int lineH = Math.round(10 * scale);
            int startY = y + 126 + (30 - show * lineH) / 2 + 1;
            g.pose().pushPose();
            g.pose().scale(scale, scale, 1.0F);
            for (int i = 0; i < show; i++) {
                int lw = font.width(scaledLines.get(i));
                int dx = Math.round((x + PANEL_W / 2.0F) / scale) - lw / 2;
                int dy = Math.round((startY + i * lineH) / scale);
                g.drawString(font, scaledLines.get(i), dx, dy, footerCol, false);
            }
            g.pose().popPose();
        }

        if (tooltip != null) {
            g.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, helpTabX(), helpTabY(), BTN_SIZE, BTN_SIZE)) {
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    if (this.minecraft.player != null) {
                        GuideMeBridge.openPage(this.minecraft.player, "sakuramemorial/alice_in_wonderland/ae2_devices.md");
                    }
                }
                return true;
            }
            int x = leftPos();
            int y = topPos();
            for (int i = 0; i < TIMES.length; i++) {
                if (inside(mouseX, mouseY, x + 18 + i * 52, y + 44, 44, 24)) {
                    triggerAction(TIMES[i]);
                    return true;
                }
            }
            for (int i = 0; i < WEATHERS.length; i++) {
                if (inside(mouseX, mouseY, x + 18 + i * 70, y + 86, 60, 24)) {
                    triggerAction(WEATHERS[i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
