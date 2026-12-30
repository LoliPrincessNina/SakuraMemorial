package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.FourSuitCelestialAnchorMenu;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FourSuitCelestialAnchorScreen extends AbstractContainerScreen<FourSuitCelestialAnchorMenu> {

    public static final ResourceLocation CELESTIAL_ICONS = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "textures/gui/wonderland_celestial_icons.png");
    public static final int ICON_ATLAS_W = 128;
    public static final int ICON_ATLAS_H = 32;

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int BTN_SIZE = 18;
    private static final int LED_X_OFFSET = 18;
    private static final int LED_Y_OFFSET = 5;
    private static final int LED_W = 10;
    private static final int LED_H = 6;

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

    public FourSuitCelestialAnchorScreen(FourSuitCelestialAnchorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 184;
        this.imageHeight = 222;
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelX = 12;
        this.inventoryLabelY = 128;
    }

    public static void drawCelestialIcon(GuiGraphics g, int x, int y, int col, int row) {
        g.blit(CELESTIAL_ICONS, x, y, col * 16, row * 16, 16, 16, ICON_ATLAS_W, ICON_ATLAS_H);
    }

    public int getWingHeight() {
        int buttonCount = GuideMeBridge.isLoaded() ? 3 : 2;
        return 6 + buttonCount * 22;
    }

    private void sendBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private int tabX() {
        return this.leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int tabY(int logicalIdx) {
        int visualIdx = GuideMeBridge.isLoaded() ? logicalIdx : (logicalIdx - 1);
        return this.topPos + 4 + Math.max(0, visualIdx) * 22;
    }

    private boolean isFixedTime() {
        return this.minecraft != null && this.minecraft.level != null
                && this.minecraft.level.dimensionType().hasFixedTime();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        MultiblockGuiDraw.drawLeftWing(g, x, y, getWingHeight(), THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 15, this.imageWidth, THEME);

        // Framed 10x6 status LED
        int ledCol = menu.isOnline() ? 0xFF39D98A : 0xFFE6506B;
        int lx = x + imageWidth - LED_X_OFFSET;
        int ly = y + LED_Y_OFFSET;
        g.fill(lx, ly, lx + LED_W, ly + LED_H, THEME.borderDark());
        g.fill(lx + 1, ly + 1, lx + LED_W - 1, ly + LED_H - 1, ledCol);

        // Suit recessed slots (matching menu at 56 + i * 18, 19) with suit glyphs beneath
        String[] syms = {"♥", "♠", "♦", "♣"};
        int[] cols = {0xFFFF5878, 0xFFC0C8F0, 0xFFFFC048, 0xFF5CE098};
        for (int i = 0; i < 4; i++) {
            MultiblockGuiDraw.drawSlotRecess(g, x + 55 + i * 18, y + 18, THEME);
            g.drawCenteredString(font, syms[i], x + 64 + i * 18, y + 37, cols[i]);
            if (menu.slots.get(i).getItem().isEmpty()) {
                g.renderFakeItem(SUIT_ICONS[i], x + 56 + i * 18, y + 19);
                g.fill(x + 56 + i * 18, y + 19, x + 72 + i * 18, y + 35, 0x90C29EAE);
            }
        }

        // Time buttons (4 custom pixel-art icon buttons across Y=50..70)
        boolean fixedTime = isFixedTime();
        for (int i = 0; i < TIMES.length; i++) {
            int bx = x + 11 + i * 41;
            int by = y + 50;
            boolean hov = inside(mouseX, mouseY, bx, by, 39, 20);
            boolean sel = menu.getSelectedTimeIdx() == i;
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 39, 20, "", hov, sel,
                    fixedTime ? 0xFF705864 : THEME.accent(), 0xFFFFF0F4);
            drawCelestialIcon(g, bx + 11, by + 2, i, 0);
            if (fixedTime) {
                g.fill(bx + 1, by + 1, bx + 38, by + 19, 0x60201018);
            }
        }

        // Weather buttons (3 custom pixel-art icon buttons across Y=73..93)
        for (int i = 0; i < WEATHERS.length; i++) {
            int bx = x + 11 + i * 55;
            int by = y + 73;
            boolean hov = inside(mouseX, mouseY, bx, by, 52, 20);
            boolean sel = menu.getSelectedWeatherIdx() == i;
            MultiblockGuiDraw.drawDarkButton(g, font, bx, by, 52, 20, "", hov, sel, THEME.accent(), 0xFFFFF0F4);
            drawCelestialIcon(g, bx + 18, by + 2, 4 + i, 0);
        }

        // Spacious 2-line telemetry status well
        MultiblockGuiDraw.drawScreenWell(g, x + 11, y + 97, 162, 26, THEME);

        // Player inventory recessed slots
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 11, y + 139, THEME);

        // Left wing 18x18 buttons: [optional Help ?], Time Lock, Weather Lock (distinct custom icons!)
        int wx = tabX();
        if (GuideMeBridge.isLoaded()) {
            int hy = tabY(0);
            MultiblockGuiDraw.drawThemedSquareButton(g, wx, hy, BTN_SIZE, inside(mouseX, mouseY, wx, hy, BTN_SIZE, BTN_SIZE), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, wx, hy);
        }
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, tabY(1), BTN_SIZE, inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE), menu.isTimeLocked(), THEME);
        drawCelestialIcon(g, wx + 1, tabY(1) + 1, menu.isTimeLocked() ? 0 : 1, 1);

        MultiblockGuiDraw.drawThemedSquareButton(g, wx, tabY(2), BTN_SIZE, inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE), menu.isWeatherLocked(), THEME);
        drawCelestialIcon(g, wx + 1, tabY(2) + 1, menu.isWeatherLocked() ? 2 : 3, 1);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleW = imageWidth - titleLabelX - 24;
        String truncated = MultiblockGuiDraw.truncPx(font, title.getString(), maxTitleW);
        g.drawString(font, truncated, titleLabelX, titleLabelY, THEME.textDark(), false);

        Component status = Component.translatable(menu.isOnline()
                ? "gui.sakuramemorial.wonderland.status_online"
                : "gui.sakuramemorial.wonderland.status_offline");
        g.drawString(font, status, 16, 101, menu.isOnline() ? 0xFF7AF0DC : 0xFFFF7A8A, false);

        String lockInfo = Component.translatable("gui.sakuramemorial.celestial.lock_status",
                menu.isTimeLocked() ? "ON" : "OFF",
                menu.isWeatherLocked() ? "ON" : "OFF").getString();
        g.drawString(font, MultiblockGuiDraw.truncPx(font, lockInfo, 152), 16, 112, 0xFFFFE09A, false);

        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int wx = tabX();
            if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, wx, tabY(0), BTN_SIZE, BTN_SIZE)) {
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    if (this.minecraft.player != null) {
                        GuideMeBridge.openPage(this.minecraft.player, "sakuramemorial/alice_in_wonderland/ae2_devices.md");
                    }
                }
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE)) {
                sendBtn(FourSuitCelestialAnchorMenu.BTN_LOCK_TIME);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
                sendBtn(FourSuitCelestialAnchorMenu.BTN_LOCK_WEATHER);
                return true;
            }
            for (int i = 0; i < TIMES.length; i++) {
                if (inside(mouseX, mouseY, leftPos + 11 + i * 41, topPos + 50, 39, 20)) {
                    sendBtn(TIMES[i].ordinal());
                    return true;
                }
            }
            for (int i = 0; i < WEATHERS.length; i++) {
                if (inside(mouseX, mouseY, leftPos + 11 + i * 55, topPos + 73, 52, 20)) {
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
        int maxTitleW = imageWidth - titleLabelX - 24;
        if (font.width(title.getString()) > maxTitleW
                && inside(mouseX, mouseY, leftPos + titleLabelX, topPos + titleLabelY, maxTitleW, font.lineHeight)) {
            g.renderTooltip(font, title, mouseX, mouseY);
            return;
        }
        if (inside(mouseX, mouseY, leftPos + imageWidth - LED_X_OFFSET, topPos + LED_Y_OFFSET, LED_W, LED_H)) {
            g.renderTooltip(font, Component.translatable(menu.isOnline()
                    ? "gui.sakuramemorial.grid_online"
                    : "gui.sakuramemorial.grid_offline"), mouseX, mouseY);
            return;
        }
        int wx = tabX();
        if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, wx, tabY(0), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE)) {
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
        if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
            WonderlandCelestialAction act = WonderlandCelestialAction.byWeatherIndex(menu.getSelectedWeatherIdx());
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.celestial.lock_weather").withStyle(ChatFormatting.GOLD),
                    Component.literal(act.formatCost(true)).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
            return;
        }
        for (int i = 0; i < TIMES.length; i++) {
            if (inside(mouseX, mouseY, leftPos + 11 + i * 41, topPos + 50, 39, 20)) {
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
            if (inside(mouseX, mouseY, leftPos + 11 + i * 55, topPos + 73, 52, 20)) {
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
