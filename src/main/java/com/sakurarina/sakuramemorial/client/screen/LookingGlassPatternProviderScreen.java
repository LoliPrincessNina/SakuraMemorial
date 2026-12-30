package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity.LockMode;
import com.sakurarina.sakuramemorial.menu.LookingGlassPatternProviderMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class LookingGlassPatternProviderScreen extends AbstractContainerScreen<LookingGlassPatternProviderMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int[][] PRIO_BTNS = {
            {8, 66, 26, 16, LookingGlassPatternProviderMenu.BTN_PRIO_M10},
            {36, 66, 22, 16, LookingGlassPatternProviderMenu.BTN_PRIO_M1},
            {118, 66, 22, 16, LookingGlassPatternProviderMenu.BTN_PRIO_P1},
            {142, 66, 26, 16, LookingGlassPatternProviderMenu.BTN_PRIO_P10}
    };
    private static final String[] PRIO_LABELS = {"-10", "-1", "+1", "+10"};

    public LookingGlassPatternProviderScreen(LookingGlassPatternProviderMenu menu, Inventory inv, Component title) {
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
        MultiblockGuiDraw.drawLeftWing(g, x, y, 78, THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 16, this.imageWidth, THEME);
        MultiblockGuiDraw.drawScreenWell(g, x + 8, y + 22, 160, 38, THEME);
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 7, y + 97, THEME);

        // Online/Offline LED
        boolean active = menu.isOnline() && menu.isBound() && menu.isMasterValid();
        int ledCol = !menu.isBound() ? 0xFFA0A0B0 : (active ? 0xFF60F0C0 : 0xFFFF6878);
        g.fill(x + 160, y + 6, x + 167, y + 13, 0xFF281822);
        g.fill(x + 161, y + 7, x + 166, y + 12, ledCol);

        // Left wing 18x18 icon buttons
        int wx = wingX();
        LockMode lm = LockMode.byOrdinal(menu.getLockModeOrd());
        boolean hUnbind = inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18);
        boolean hBlk = inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18);
        boolean hLock = inside(mouseX, mouseY, wx, wingBtnY(2), 18, 18);

        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(0), 18, hUnbind, menu.isBound(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(0),
                menu.isBound() ? MultiblockGuiDraw.IC_CLEAR_ON_C : MultiblockGuiDraw.IC_CLEAR_OFF_C,
                menu.isBound() ? MultiblockGuiDraw.IC_CLEAR_ON_R : MultiblockGuiDraw.IC_CLEAR_OFF_R);

        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(1), 18, hBlk, menu.isBlocking(), THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(1),
                menu.isBlocking() ? MultiblockGuiDraw.IC_BLOCKING_ON_C : MultiblockGuiDraw.IC_BLOCKING_OFF_C,
                menu.isBlocking() ? MultiblockGuiDraw.IC_BLOCKING_ON_R : MultiblockGuiDraw.IC_BLOCKING_OFF_R);

        int[] lockIc = switch (lm) {
            case UNTIL_RETURNED -> new int[]{MultiblockGuiDraw.IC_LOCK_RETURN_C, MultiblockGuiDraw.IC_LOCK_RETURN_R};
            case UNTIL_REDSTONE_HIGH -> new int[]{MultiblockGuiDraw.IC_LOCK_RS_HIGH_C, MultiblockGuiDraw.IC_LOCK_RS_HIGH_R};
            case UNTIL_REDSTONE_LOW -> new int[]{MultiblockGuiDraw.IC_LOCK_RS_LOW_C, MultiblockGuiDraw.IC_LOCK_RS_LOW_R};
            default -> new int[]{MultiblockGuiDraw.IC_LOCK_OFF_C, MultiblockGuiDraw.IC_LOCK_OFF_R};
        };
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wingBtnY(2), 18, hLock, lm != LockMode.NONE, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wingBtnY(2), lockIc[0], lockIc[1]);

        // Sculpted priority adjustment buttons
        for (int i = 0; i < PRIO_BTNS.length; i++) {
            int[] b = PRIO_BTNS[i];
            boolean hov = inside(mouseX, mouseY, x + b[0], y + b[1], b[2], b[3]);
            MultiblockGuiDraw.drawDarkButton(g, font, x + b[0], y + b[1], b[2], b[3],
                    PRIO_LABELS[i], hov, false, THEME.accent(), 0xFFF8E8F4);
        }
        // Center priority readout well
        MultiblockGuiDraw.drawScreenWell(g, x + 60, y + 66, 56, 16, THEME);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 5, THEME.textDark(), false);
        Component status;
        int col;
        if (!menu.isBound()) {
            status = Component.translatable("gui.sakuramemorial.mirror.unbound");
            col = 0xFFD0C4D4;
        } else if (!menu.isOnline() || !menu.isMasterValid()) {
            status = Component.translatable("gui.sakuramemorial.mirror.offline");
            col = 0xFFFF7A8A;
        } else {
            status = Component.translatable("gui.sakuramemorial.mirror.active", menu.getMirroredCount());
            col = 0xFF7AF0DC;
        }
        g.drawString(font, status, 14, 28, col, false);
        Component blkText = Component.translatable(menu.isBlocking()
                ? "gui.sakuramemorial.wonderland.blocking_on"
                : "gui.sakuramemorial.wonderland.blocking_off");
        Component lockText = Component.translatable(lockKey(LockMode.byOrdinal(menu.getLockModeOrd())));
        g.drawString(font, blkText, 14, 40, 0xFFE6C8DA, false);
        g.drawString(font, lockText, 14, 49, 0xFFD8B0CC, false);
        g.drawCenteredString(font, Component.translatable("gui.sakuramemorial.wonderland.prio", menu.getPriority()),
                88, 70, 0xFFFFE09A);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int wx = wingX();
            if (inside(mouseX, mouseY, wx, wingBtnY(0), 18, 18)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_UNBIND);
                return true;
            }
            if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_BLOCKING);
                return true;
            }
            if (inside(mouseX, mouseY, wx, wingBtnY(2), 18, 18)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_LOCK);
                return true;
            }
            for (int[] b : PRIO_BTNS) {
                if (inside(mouseX, mouseY, leftPos + b[0], topPos + b[1], b[2], b[3])) {
                    sendBtn(b[4]);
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
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.unbind").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.mirror.unbind.desc").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, wingBtnY(1), 18, 18)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.blocking").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(menu.isBlocking()
                            ? "gui.sakuramemorial.wonderland.blocking_on"
                            : "gui.sakuramemorial.wonderland.blocking_off").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, wingBtnY(2), 18, 18)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.lock").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(lockKey(LockMode.byOrdinal(menu.getLockModeOrd()))).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private static String lockKey(LockMode lm) {
        return switch (lm) {
            case UNTIL_RETURNED -> "gui.sakuramemorial.wonderland.lock_return";
            case UNTIL_REDSTONE_HIGH -> "gui.sakuramemorial.wonderland.lock_rs_high";
            case UNTIL_REDSTONE_LOW -> "gui.sakuramemorial.wonderland.lock_rs_low";
            default -> "gui.sakuramemorial.wonderland.lock_off";
        };
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
