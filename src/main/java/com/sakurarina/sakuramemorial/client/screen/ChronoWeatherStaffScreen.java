package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.network.WonderlandAe2ActionPayload;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChronoWeatherStaffScreen extends Screen {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int PANEL_W = 224;
    private static final int PANEL_H = 148;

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
    private static final ItemStack[] TIME_ICONS = {
            new ItemStack(Items.SUNFLOWER),
            new ItemStack(Items.CLOCK),
            new ItemStack(Items.GLOWSTONE_DUST),
            new ItemStack(Items.ENDER_PEARL)
    };
    private static final ItemStack[] WEATHER_ICONS = {
            new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.WATER_BUCKET),
            new ItemStack(Items.LIGHTNING_ROD)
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
        MultiblockGuiDraw.drawThemedPanel(g, x, y, PANEL_W, PANEL_H, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 18, PANEL_W, THEME);
        MultiblockGuiDraw.drawScreenWell(g, x + 10, y + 26, PANEL_W - 20, 96, THEME);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // super.render calls renderBackground ONCE in 1.21.1 (no double-blur exception!)
        super.render(g, mouseX, mouseY, partialTick);

        int x = leftPos();
        int y = topPos();
        boolean fixedTime = isFixedTime();

        g.drawCenteredString(font, title, x + PANEL_W / 2, y + 6, 0xFFFFE8F4);
        g.drawString(font, Component.translatable("gui.sakuramemorial.celestial.time_section"),
                x + 18, y + 32, 0xFFFFD8EC, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.celestial.weather_section"),
                x + 18, y + 76, 0xFFC8E8FF, false);

        List<Component> tooltip = null;
        for (int i = 0; i < TIMES.length; i++) {
            int bx = x + 18 + i * 48;
            int by = y + 44;
            boolean hov = inside(mouseX, mouseY, bx, by, 44, 24);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 44, 24, "", hov, false,
                    fixedTime ? 0xFF705864 : THEME.accent(), 0xFFFFF0F4);
            g.renderFakeItem(TIME_ICONS[i], bx + 14, by + 4);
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
            int bx = x + 18 + i * 64;
            int by = y + 88;
            boolean hov = inside(mouseX, mouseY, bx, by, 60, 24);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 60, 24, "", hov, false, THEME.accent(), 0xFFFFF0F4);
            g.renderFakeItem(WEATHER_ICONS[i], bx + 22, by + 4);
            if (hov) {
                tooltip = List.of(
                        Component.translatable(WEATHERS[i].translationKey).withStyle(ChatFormatting.AQUA),
                        Component.literal(WEATHERS[i].formatCost(false)).withStyle(ChatFormatting.GRAY)
                );
            }
        }

        Component footer = fixedTime
                ? Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                : Component.translatable("gui.sakuramemorial.celestial.hint");
        g.drawCenteredString(font, footer, x + PANEL_W / 2, y + 130, fixedTime ? 0xFFFFD860 : 0xFF4A2C3C);

        if (tooltip != null) {
            g.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = leftPos();
            int y = topPos();
            for (int i = 0; i < TIMES.length; i++) {
                if (inside(mouseX, mouseY, x + 18 + i * 48, y + 44, 44, 24)) {
                    triggerAction(TIMES[i]);
                    return true;
                }
            }
            for (int i = 0; i < WEATHERS.length; i++) {
                if (inside(mouseX, mouseY, x + 18 + i * 64, y + 88, 60, 24)) {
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
