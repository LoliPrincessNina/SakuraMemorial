package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.ChronoWatchAcceleratorMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class ChronoWatchAcceleratorScreen extends AbstractContainerScreen<ChronoWatchAcceleratorMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int BTN_SIZE = 18;
    private static final int LED_X_OFFSET = 18;
    private static final int LED_Y_OFFSET = 6;
    private static final int LED_W = 10;
    private static final int LED_H = 6;

    public ChronoWatchAcceleratorScreen(ChronoWatchAcceleratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 184;
        this.imageHeight = 200;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 12;
        this.inventoryLabelY = 106;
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

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        MultiblockGuiDraw.drawLeftWing(g, x, y, getWingHeight(), THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 16, this.imageWidth, THEME);

        // Framed 10x6 status LED
        int ledCol = menu.isOnline() ? 0xFF39D98A : 0xFFE6506B;
        int lx = x + imageWidth - LED_X_OFFSET;
        int ly = y + LED_Y_OFFSET;
        g.fill(lx, ly, lx + LED_W, ly + LED_H, THEME.borderDark());
        g.fill(lx + 1, ly + 1, lx + LED_W - 1, ly + LED_H - 1, ledCol);

        // Upgrade card recessed slots (4 slots matching Menu at 56 + i * 18, 22)
        for (int i = 0; i < 4; i++) {
            MultiblockGuiDraw.drawSlotRecess(g, x + 55 + i * 18, y + 21, THEME);
        }
        // Spacious 4-line telemetry readout well
        MultiblockGuiDraw.drawScreenWell(g, x + 11, y + 44, 162, 56, THEME);
        // Player inventory recessed slots
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 11, y + 117, THEME);

        // Left wing 18x18 icon buttons
        int wx = tabX();
        if (GuideMeBridge.isLoaded()) {
            int hy = tabY(0);
            MultiblockGuiDraw.drawThemedSquareButton(g, wx, hy, BTN_SIZE, inside(mouseX, mouseY, wx, hy, BTN_SIZE, BTN_SIZE), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, wx, hy);
        }

        int rsMode = menu.getRedstoneMode();
        int[] rsIc = switch (rsMode) {
            case 1 -> new int[]{MultiblockGuiDraw.IC_REDSTONE_HIGH_C, MultiblockGuiDraw.IC_REDSTONE_HIGH_R};
            case 2 -> new int[]{MultiblockGuiDraw.IC_REDSTONE_LOW_C, MultiblockGuiDraw.IC_REDSTONE_LOW_R};
            default -> new int[]{MultiblockGuiDraw.IC_REDSTONE_IGNORE_C, MultiblockGuiDraw.IC_REDSTONE_IGNORE_R};
        };
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, tabY(1), BTN_SIZE, inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE), rsMode != 0, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, tabY(1), rsIc[0], rsIc[1]);

        MultiblockGuiDraw.drawThemedSquareButton(g, wx, tabY(2), BTN_SIZE, inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE), menu.isShowParticles(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, tabY(2),
                menu.isShowParticles() ? MultiblockGuiDraw.IC_VFX_ON_C : MultiblockGuiDraw.IC_VFX_OFF_C,
                menu.isShowParticles() ? MultiblockGuiDraw.IC_VFX_ON_R : MultiblockGuiDraw.IC_VFX_OFF_R);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleW = imageWidth - titleLabelX - 24;
        String truncated = MultiblockGuiDraw.truncPx(font, title.getString(), maxTitleW);
        g.drawString(font, truncated, titleLabelX, titleLabelY, THEME.textDark(), false);

        int side = menu.getRadius() * 2 + 1;
        Component status = Component.translatable(menu.isOnline()
                ? "gui.sakuramemorial.wonderland.status_online"
                : "gui.sakuramemorial.wonderland.status_offline");
        g.drawString(font, status, 17, 49, menu.isOnline() ? 0xFF7AF0DC : 0xFFFF7A8A, false);

        String areaStr = Component.translatable("gui.sakuramemorial.chrono.range_stat", side, side, side).getString();
        int areaX = 167 - font.width(areaStr);
        g.drawString(font, areaStr, Math.max(82, areaX), 49, 0xFFFFE09A, false);

        String intervalLine = Component.translatable("gui.sakuramemorial.chrono.interval_line", menu.getIntervalTicks()).getString();
        String stagesLine = Component.translatable("gui.sakuramemorial.chrono.stages_line", menu.getStagesPerPulse()).getString();
        String discountLine = Component.translatable("gui.sakuramemorial.chrono.discount_line", menu.getDiscountPct()).getString();

        g.drawString(font, MultiblockGuiDraw.truncPx(font, intervalLine, 150), 17, 61, 0xFFE6D0EA, false);
        g.drawString(font, MultiblockGuiDraw.truncPx(font, stagesLine, 150), 17, 73, 0xFFB8F5C8, false);
        g.drawString(font, MultiblockGuiDraw.truncPx(font, discountLine, 150), 17, 85, 0xFFC8E4FF, false);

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
                sendBtn(ChronoWatchAcceleratorMenu.BTN_REDSTONE);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
                sendBtn(ChronoWatchAcceleratorMenu.BTN_PARTICLES);
                return true;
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
        } else if (inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.chrono.redstone").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(rsKey(menu.getRedstoneMode())).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.chrono.particles").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(menu.isShowParticles()
                            ? "gui.sakuramemorial.wonderland.vfx_on"
                            : "gui.sakuramemorial.wonderland.vfx_off").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private static String rsKey(int mode) {
        return switch (mode) {
            case 1 -> "gui.sakuramemorial.wonderland.rs_high";
            case 2 -> "gui.sakuramemorial.wonderland.rs_low";
            default -> "gui.sakuramemorial.wonderland.rs_ignore";
        };
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
