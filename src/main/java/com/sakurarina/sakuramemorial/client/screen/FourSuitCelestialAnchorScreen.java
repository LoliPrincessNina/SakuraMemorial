package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.menu.FourSuitCelestialAnchorMenu;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FourSuitCelestialAnchorScreen extends AbstractContainerScreen<FourSuitCelestialAnchorMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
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

    private static final ItemStack[] SUIT_ICONS = {
            new ItemStack(ModBlocks.CARD_SUIT_HEART_BLOCK.get()),
            new ItemStack(ModBlocks.CARD_SUIT_SPADE_BLOCK.get()),
            new ItemStack(ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get()),
            new ItemStack(ModBlocks.CARD_SUIT_CLUB_BLOCK.get())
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

    public FourSuitCelestialAnchorScreen(FourSuitCelestialAnchorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 208;
        this.inventoryLabelY = 114;
    }

    private void sendBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private int wingX() {
        return this.leftPos - SakuraMachineScreen.LEFT_WING_W + 3;
    }

    private int wingBtnY(int index) {
        return this.topPos + 10 + index * 22;
    }

    private boolean isFixedTime() {
        return this.minecraft != null && this.minecraft.level != null
                && this.minecraft.level.dimensionType().hasFixedTime();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        MultiblockGuiDraw.drawLeftWing(g, x, y, 56, THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 14, this.imageWidth, THEME);

        // Online/Offline LED
        int ledCol = menu.isOnline() ? 0xFF60F0C0 : 0xFFFF6878;
        g.fill(x + 160, y + 5, x + 167, y + 12, 0xFF281822);
        g.fill(x + 161, y + 6, x + 166, y + 11, ledCol);

        // Suit recessed slots (matching menu at 52 + i * 18, 18) with tiny suit badges beside/above
        String[] syms = {"♥", "♠", "♦", "♣"};
        int[] cols = {0xFFFF5878, 0xFFC0C8F0, 0xFFFFC048, 0xFF5CE098};
        for (int i = 0; i < 4; i++) {
            MultiblockGuiDraw.drawSlotRecess(g, x + 51 + i * 18, y + 17, THEME);
            g.drawCenteredString(font, syms[i], x + 60 + i * 18, y + 36, cols[i]);
            if (menu.slots.get(i).getItem().isEmpty()) {
                g.renderFakeItem(SUIT_ICONS[i], x + 52 + i * 18, y + 18);
                g.fill(x + 52 + i * 18, y + 18, x + 68 + i * 18, y + 34, 0x90C29EAE);
            }
        }

        // Time buttons (4 sculpted icon+label buttons across Y=48..68)
        boolean fixedTime = isFixedTime();
        for (int i = 0; i < TIMES.length; i++) {
            int bx = x + 8 + i * 40;
            int by = y + 48;
            boolean hov = inside(mouseX, mouseY, bx, by, 38, 20);
            boolean sel = menu.getSelectedTimeIdx() == i;
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 38, 20, "", hov, sel,
                    fixedTime ? 0xFF705864 : THEME.accent(), 0xFFFFF0F4);
            g.renderFakeItem(TIME_ICONS[i], bx + 11, by + 2);
            if (fixedTime) {
                g.fill(bx + 1, by + 1, bx + 37, by + 19, 0x60201018);
            }
        }

        // Weather buttons (3 sculpted icon+label buttons across Y=72..92)
        for (int i = 0; i < WEATHERS.length; i++) {
            int bx = x + 8 + i * 54;
            int by = y + 72;
            boolean hov = inside(mouseX, mouseY, bx, by, 52, 20);
            boolean sel = menu.getSelectedWeatherIdx() == i;
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 52, 20, "", hov, sel, THEME.accent(), 0xFFFFF0F4);
            g.renderFakeItem(WEATHER_ICONS[i], bx + 18, by + 2);
        }

        // Telemetry status bar
        MultiblockGuiDraw.drawScreenWell(g, x + 8, y + 96, 160, 14, THEME);

        // Player inventory recessed slots
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 7, y + 125, THEME);

        // Left wing 18x18 lock icon buttons
        int wx = wingX();
        boolean hTL = inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18);
        boolean hWL = inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18);
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(0), 18, hTL, menu.isTimeLocked(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(0),
                menu.isTimeLocked() ? MultiblockGuiDraw.IC_LOCK_RETURN_C : MultiblockGuiDraw.IC_UNLOCK_C,
                menu.isTimeLocked() ? MultiblockGuiDraw.IC_LOCK_RETURN_R : MultiblockGuiDraw.IC_UNLOCK_R);
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(1), 18, hWL, menu.isWeatherLocked(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(1),
                menu.isWeatherLocked() ? MultiblockGuiDraw.IC_LOCK_RS_HIGH_C : MultiblockGuiDraw.IC_UNLOCK_C,
                menu.isWeatherLocked() ? MultiblockGuiDraw.IC_LOCK_RS_HIGH_R : MultiblockGuiDraw.IC_UNLOCK_R);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 4, THEME.textDark(), false);
        Component status = Component.translatable(menu.isOnline()
                ? "gui.sakuramemorial.wonderland.status_online"
                : "gui.sakuramemorial.wonderland.status_offline");
        g.drawString(font, status, 12, 99, menu.isOnline() ? 0xFF7AF0DC : 0xFFFF7A8A, false);
        Component lockInfo = Component.translatable("gui.sakuramemorial.celestial.lock_status",
                menu.isTimeLocked() ? "ON" : "OFF",
                menu.isWeatherLocked() ? "ON" : "OFF");
        g.drawString(font, lockInfo, 62, 99, 0xFFFFE09A, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int wx = wingX();
            if (inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18)) {
                sendBtn(FourSuitCelestialAnchorMenu.BTN_LOCK_TIME);
                return true;
            }
            if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
                sendBtn(FourSuitCelestialAnchorMenu.BTN_LOCK_WEATHER);
                return true;
            }
            for (int i = 0; i < TIMES.length; i++) {
                if (inside(mouseX, mouseY, leftPos + 8 + i * 40, topPos + 48, 38, 20)) {
                    sendBtn(TIMES[i].ordinal());
                    return true;
                }
            }
            for (int i = 0; i < WEATHERS.length; i++) {
                if (inside(mouseX, mouseY, leftPos + 8 + i * 54, topPos + 72, 52, 20)) {
                    sendBtn(WEATHERS[i].ordinal());
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int wx = wingX();
        if (inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18)) {
            WonderlandCelestialAction act = WonderlandCelestialAction.byTimeIndex(menu.getSelectedTimeIdx());
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.sakuramemorial.celestial.lock_time").withStyle(ChatFormatting.GOLD));
            lines.add(Component.literal(act.formatCost(true)).withStyle(ChatFormatting.GRAY));
            if (isFixedTime()) {
                lines.add(Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                        .withStyle(ChatFormatting.YELLOW));
            }
            g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
            return;
        }
        if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
            WonderlandCelestialAction act = WonderlandCelestialAction.byWeatherIndex(menu.getSelectedWeatherIdx());
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.celestial.lock_weather").withStyle(ChatFormatting.GOLD),
                    Component.literal(act.formatCost(true)).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
            return;
        }
        for (int i = 0; i < TIMES.length; i++) {
            if (inside(mouseX, mouseY, leftPos + 8 + i * 40, topPos + 48, 38, 20)) {
                List<Component> lines = new ArrayList<>();
                lines.add(Component.translatable(TIMES[i].translationKey).withStyle(ChatFormatting.LIGHT_PURPLE));
                lines.add(Component.literal(TIMES[i].formatCost(false)).withStyle(ChatFormatting.GRAY));
                if (isFixedTime()) {
                    lines.add(Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                            .withStyle(ChatFormatting.YELLOW));
                }
                g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
                return;
            }
        }
        for (int i = 0; i < WEATHERS.length; i++) {
            if (inside(mouseX, mouseY, leftPos + 8 + i * 54, topPos + 72, 52, 20)) {
                g.renderTooltip(font, List.of(
                        Component.translatable(WEATHERS[i].translationKey).withStyle(ChatFormatting.AQUA),
                        Component.literal(WEATHERS[i].formatCost(false)).withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
                return;
            }
        }
        renderTooltip(g, mouseX, mouseY);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
