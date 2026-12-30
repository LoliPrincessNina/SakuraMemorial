package com.sakurarina.sakuramemorial.client.screen;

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

    public ChronoWatchAcceleratorScreen(ChronoWatchAcceleratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 180;
        this.inventoryLabelY = 86;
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

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        MultiblockGuiDraw.drawLeftWing(g, x, y, 56, THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 16, this.imageWidth, THEME);

        // Online/Offline LED
        int ledCol = menu.isOnline() ? 0xFF60F0C0 : 0xFFFF6878;
        g.fill(x + 160, y + 6, x + 167, y + 13, 0xFF281822);
        g.fill(x + 161, y + 7, x + 166, y + 12, ledCol);

        // Upgrade card recessed slots (4 slots matching Menu at 52 + i * 18, 22)
        for (int i = 0; i < 4; i++) {
            MultiblockGuiDraw.drawSlotRecess(g, x + 51 + i * 18, y + 21, THEME);
        }
        // Dark telemetry readout well
        MultiblockGuiDraw.drawScreenWell(g, x + 8, y + 44, 160, 36, THEME);
        // Player inventory recessed slots
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 7, y + 97, THEME);

        // Left wing 18x18 icon buttons
        int wx = wingX();
        int rsMode = menu.getRedstoneMode();
        boolean hRs = inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18);
        boolean hVfx = inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18);

        int[] rsIc = switch (rsMode) {
            case 1 -> new int[]{MultiblockGuiDraw.IC_REDSTONE_HIGH_C, MultiblockGuiDraw.IC_REDSTONE_HIGH_R};
            case 2 -> new int[]{MultiblockGuiDraw.IC_REDSTONE_LOW_C, MultiblockGuiDraw.IC_REDSTONE_LOW_R};
            default -> new int[]{MultiblockGuiDraw.IC_REDSTONE_IGNORE_C, MultiblockGuiDraw.IC_REDSTONE_IGNORE_R};
        };
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(0), 18, hRs, rsMode != 0, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(0), rsIc[0], rsIc[1]);

        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(1), 18, hVfx, menu.isShowParticles(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(1),
                menu.isShowParticles() ? MultiblockGuiDraw.IC_VFX_ON_C : MultiblockGuiDraw.IC_VFX_OFF_C,
                menu.isShowParticles() ? MultiblockGuiDraw.IC_VFX_ON_R : MultiblockGuiDraw.IC_VFX_OFF_R);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 5, THEME.textDark(), false);
        int side = menu.getRadius() * 2 + 1;
        Component status = Component.translatable(menu.isOnline()
                ? "gui.sakuramemorial.wonderland.status_online"
                : "gui.sakuramemorial.wonderland.status_offline");
        g.drawString(font, status, 14, 50, menu.isOnline() ? 0xFF7AF0DC : 0xFFFF7A8A, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.chrono.range_stat", side, side, side),
                82, 50, 0xFFFFE09A, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.chrono.speed_stat",
                        menu.getIntervalTicks(), menu.getStagesPerPulse(), menu.getDiscountPct()),
                14, 63, 0xFFE6D0EA, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int wx = wingX();
            if (inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18)) {
                sendBtn(ChronoWatchAcceleratorMenu.BTN_REDSTONE);
                return true;
            }
            if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
                sendBtn(ChronoWatchAcceleratorMenu.BTN_PARTICLES);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int wx = wingX();
        if (inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.chrono.redstone").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(rsKey(menu.getRedstoneMode())).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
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
