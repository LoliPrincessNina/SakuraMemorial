package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity.LockMode;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.LookingGlassPatternProviderMenu;
import com.sakurarina.sakuramemorial.network.PatternProviderPriorityPayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Optional;

public class LookingGlassPatternProviderScreen extends AbstractContainerScreen<LookingGlassPatternProviderMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.AE2_SAKURA;
    private static final int BTN_SIZE = 18;
    private static final int LED_X_OFFSET = 18;
    private static final int LED_Y_OFFSET = 6;
    private static final int LED_W = 10;
    private static final int LED_H = 6;

    public static final int PRIORITY_PANEL_W = 136;
    public static final int PRIORITY_PANEL_H = 68;
    private static final int PRIO_BTN_W = 30;
    private static final int PRIO_BTN_H = 14;
    private static final int PRIO_BTN_GAP = 2;
    private static final int[] PRIORITY_STEPS = {1, 10, 100, 1000};

    private boolean priorityPanelOpen = false;
    private EditBox priorityBox;
    private int lastSyncedPriority = Integer.MIN_VALUE;

    public LookingGlassPatternProviderScreen(LookingGlassPatternProviderMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 184;
        this.imageHeight = 190;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 12;
        this.inventoryLabelY = 96;
    }

    public boolean isPriorityPanelOpen() {
        return priorityPanelOpen;
    }

    public int getWingHeight() {
        int buttonCount = GuideMeBridge.isLoaded() ? 6 : 5;
        return 6 + buttonCount * 22;
    }

    private int tabX() {
        return this.leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int tabY(int logicalIdx) {
        int visualIdx = GuideMeBridge.isLoaded() ? logicalIdx : (logicalIdx - 1);
        return this.topPos + 4 + Math.max(0, visualIdx) * 22;
    }

    private int getPriorityPanelX() {
        if (getWingHeight() + 2 + PRIORITY_PANEL_H > imageHeight) {
            return leftPos - SakuraMachineScreen.LEFT_WING_W - PRIORITY_PANEL_W - 2;
        }
        return leftPos - PRIORITY_PANEL_W;
    }

    private int getPriorityPanelY() {
        int desired = getWingHeight() + 2;
        int offset = (desired + PRIORITY_PANEL_H <= imageHeight)
                ? desired
                : Math.max(4, imageHeight - PRIORITY_PANEL_H - 4);
        return topPos + offset;
    }

    public Rect2i getPriorityPanelRect() {
        return new Rect2i(getPriorityPanelX(), getPriorityPanelY(), PRIORITY_PANEL_W, PRIORITY_PANEL_H);
    }

    private void unfocusPriorityBox() {
        if (priorityBox != null) {
            priorityBox.setFocused(false);
        }
        if (getFocused() == priorityBox) {
            setFocused(null);
        }
    }

    private void togglePriorityPanel() {
        priorityPanelOpen = !priorityPanelOpen;
        if (priorityBox != null) {
            priorityBox.setVisible(priorityPanelOpen);
            priorityBox.active = priorityPanelOpen;
            if (!priorityPanelOpen) {
                unfocusPriorityBox();
            } else {
                priorityBox.setPosition(getPriorityPanelX() + 5, getPriorityPanelY() + 27);
                priorityBox.setValue(Integer.toString(menu.getPriority()));
                lastSyncedPriority = menu.getPriority();
            }
        }
    }

    private void onPriorityTextChanged(String text) {
        if (text.isEmpty() || text.equals("-")) {
            return;
        }
        var opt = SakuraNumberParser.parseLong(text, false);
        if (opt.isPresent()) {
            int parsed = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, opt.getAsLong()));
            if (parsed != lastSyncedPriority) {
                lastSyncedPriority = parsed;
                PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.SetPriorityPayload(
                        menu.containerId, parsed));
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        this.priorityBox = new EditBox(this.font, getPriorityPanelX() + 5, getPriorityPanelY() + 27,
                PRIORITY_PANEL_W - 10, 14, Component.translatable("gui.sakuramemorial.priority"));
        this.priorityBox.setMaxLength(20);
        this.priorityBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        this.priorityBox.setValue(Integer.toString(menu.getPriority()));
        this.priorityBox.setResponder(this::onPriorityTextChanged);
        this.priorityBox.setVisible(priorityPanelOpen);
        this.priorityBox.active = priorityPanelOpen;
        this.lastSyncedPriority = menu.getPriority();
        addRenderableWidget(this.priorityBox);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        int current = menu.getPriority();
        if (current != lastSyncedPriority && (priorityBox == null || !priorityBox.isFocused())) {
            lastSyncedPriority = current;
            if (priorityBox != null) {
                priorityBox.setValue(Integer.toString(current));
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (priorityPanelOpen && priorityBox != null && priorityBox.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                unfocusPriorityBox();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                onPriorityTextChanged(priorityBox.getValue());
                unfocusPriorityBox();
                return true;
            }
            if (priorityBox.keyPressed(keyCode, scanCode, modifiers) || priorityBox.canConsumeInput()) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void sendBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private void playClick() {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        MultiblockGuiDraw.drawLeftWing(g, x, y, getWingHeight(), THEME);
        MultiblockGuiDraw.drawThemedPanel(g, x, y, this.imageWidth, this.imageHeight, THEME);
        MultiblockGuiDraw.drawHeaderDivider(g, x, y + 16, this.imageWidth, THEME);
        MultiblockGuiDraw.drawScreenWell(g, x + 11, y + 20, 162, 70, THEME);
        MultiblockGuiDraw.drawPlayerInventorySlots(g, x + 11, y + 107, THEME);

        // Framed 10x6 AE2-Sakura status LED
        boolean active = menu.isOnline() && menu.isBound() && menu.isMasterValid();
        int ledCol = !menu.isBound() ? 0xFFA0A0B0 : (active ? 0xFF39D98A : 0xFFE6506B);
        int lx = x + imageWidth - LED_X_OFFSET;
        int ly = y + LED_Y_OFFSET;
        g.fill(lx, ly, lx + LED_W, ly + LED_H, THEME.borderDark());
        g.fill(lx + 1, ly + 1, lx + LED_W - 1, ly + LED_H - 1, ledCol);

        // Left wing 18x18 icon buttons
        int wx = tabX();
        if (GuideMeBridge.isLoaded()) {
            int hy = tabY(0);
            MultiblockGuiDraw.drawThemedSquareButton(g, wx, hy, BTN_SIZE, inside(mouseX, mouseY, wx, hy, BTN_SIZE, BTN_SIZE), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, wx, hy);
        }

        LockMode lm = LockMode.byOrdinal(menu.getLockModeOrd());
        drawWingIcon(g, 1,
                menu.isBound() ? MultiblockGuiDraw.IC_CLEAR_ON_C : MultiblockGuiDraw.IC_CLEAR_OFF_C,
                menu.isBound() ? MultiblockGuiDraw.IC_CLEAR_ON_R : MultiblockGuiDraw.IC_CLEAR_OFF_R,
                menu.isBound(), mouseX, mouseY);
        drawWingIcon(g, 2,
                menu.isFollowMasterSettings() ? MultiblockGuiDraw.IC_AUTO_RETURN_ON_C : MultiblockGuiDraw.IC_AUTO_RETURN_OFF_C,
                menu.isFollowMasterSettings() ? MultiblockGuiDraw.IC_AUTO_RETURN_ON_R : MultiblockGuiDraw.IC_AUTO_RETURN_OFF_R,
                menu.isFollowMasterSettings(), mouseX, mouseY);
        drawWingIcon(g, 3,
                menu.isBlocking() ? MultiblockGuiDraw.IC_BLOCKING_ON_C : MultiblockGuiDraw.IC_BLOCKING_OFF_C,
                menu.isBlocking() ? MultiblockGuiDraw.IC_BLOCKING_ON_R : MultiblockGuiDraw.IC_BLOCKING_OFF_R,
                menu.isBlocking(), mouseX, mouseY);

        int[] lockIc = switch (lm) {
            case UNTIL_RETURNED -> new int[]{MultiblockGuiDraw.IC_LOCK_RETURN_C, MultiblockGuiDraw.IC_LOCK_RETURN_R};
            case UNTIL_REDSTONE_HIGH -> new int[]{MultiblockGuiDraw.IC_LOCK_RS_HIGH_C, MultiblockGuiDraw.IC_LOCK_RS_HIGH_R};
            case UNTIL_REDSTONE_LOW -> new int[]{MultiblockGuiDraw.IC_LOCK_RS_LOW_C, MultiblockGuiDraw.IC_LOCK_RS_LOW_R};
            default -> new int[]{MultiblockGuiDraw.IC_LOCK_OFF_C, MultiblockGuiDraw.IC_LOCK_OFF_R};
        };
        drawWingIcon(g, 4, lockIc[0], lockIc[1], lm != LockMode.NONE, mouseX, mouseY);
        drawWingIcon(g, 5, MultiblockGuiDraw.IC_PRIORITY_C, MultiblockGuiDraw.IC_PRIORITY_R, priorityPanelOpen, mouseX, mouseY);

        if (priorityPanelOpen) {
            renderPriorityPanel(g, mouseX, mouseY);
        }
    }

    private void drawWingIcon(GuiGraphics g, int logicalIdx, int col, int row, boolean active, int mouseX, int mouseY) {
        int wx = tabX();
        int wy = tabY(logicalIdx);
        MultiblockGuiDraw.drawThemedSquareButton(g, wx, wy, BTN_SIZE, inside(mouseX, mouseY, wx, wy, BTN_SIZE, BTN_SIZE), active, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, wx, wy, col, row);
    }

    private void renderPriorityPanel(GuiGraphics g, int mouseX, int mouseY) {
        int px = getPriorityPanelX();
        int py = getPriorityPanelY();
        MultiblockGuiDraw.drawThemedPanel(g, px, py, PRIORITY_PANEL_W, PRIORITY_PANEL_H, THEME);
        if (priorityBox != null) {
            priorityBox.setPosition(px + 5, py + 27);
        }
        int startX = px + 5;
        int topRowY = py + 8;
        int bottomRowY = py + 46;
        for (int i = 0; i < PRIORITY_STEPS.length; i++) {
            int bx = startX + i * (PRIO_BTN_W + PRIO_BTN_GAP);
            drawPriorityStepButton(g, bx, topRowY, "+" + PRIORITY_STEPS[i], mouseX, mouseY);
            drawPriorityStepButton(g, bx, bottomRowY, "-" + PRIORITY_STEPS[i], mouseX, mouseY);
        }
    }

    private void drawPriorityStepButton(GuiGraphics g, int x, int y, String label, int mouseX, int mouseY) {
        boolean hovered = inside(mouseX, mouseY, x, y, PRIO_BTN_W, PRIO_BTN_H);
        g.fill(x, y, x + PRIO_BTN_W, y + PRIO_BTN_H, THEME.borderDark());
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, hovered ? 0xFFD9B6C8 : 0xFFC6A4B5);
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 2, y + 2, THEME.panelHi());
        g.fill(x + 1, y + 1, x + 2, y + PRIO_BTN_H - 2, THEME.panelHi());
        g.fill(x + 2, y + PRIO_BTN_H - 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, THEME.panelSh());
        g.fill(x + PRIO_BTN_W - 2, y + 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, THEME.panelSh());
        float scale = label.length() >= 5 ? 0.78F : 0.88F;
        MultiblockGuiDraw.drawCenteredScaled(g, font, label, x, y, PRIO_BTN_W, PRIO_BTN_H, scale, 0xFFFFFFFF, true);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleW = imageWidth - titleLabelX - 24;
        String truncated = MultiblockGuiDraw.truncPx(font, title.getString(), maxTitleW);
        g.drawString(font, truncated, titleLabelX, titleLabelY, THEME.textDark(), false);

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
        g.drawString(font, MultiblockGuiDraw.truncPx(font, status.getString(), 152), 16, 25, col, false);

        // Master target name & coordinates (synced via BlockEntity update packet)
        String masterInfo;
        var be = menu.getBlockEntity();
        if (menu.isBound() && be != null && be.getMasterPos() != null) {
            var p = be.getMasterPos().pos();
            String name = be.getMasterCachedName().isEmpty() ? "Master" : be.getMasterCachedName();
            masterInfo = Component.translatable("gui.sakuramemorial.mirror.master_info",
                    name, p.getX(), p.getY(), p.getZ()).getString();
        } else {
            masterInfo = Component.translatable("gui.sakuramemorial.mirror.master_none").getString();
        }
        g.drawString(font, MultiblockGuiDraw.truncPx(font, masterInfo, 152), 16, 37, 0xFF9EE8FF, false);

        String syncSuffix = menu.isFollowMasterSettings()
                ? " " + Component.translatable("gui.sakuramemorial.mirror.follow_tag").getString()
                : "";
        Component blkText = Component.translatable(menu.isBlocking()
                ? "gui.sakuramemorial.wonderland.blocking_on"
                : "gui.sakuramemorial.wonderland.blocking_off");
        Component lockText = Component.translatable(lockKey(LockMode.byOrdinal(menu.getLockModeOrd())));
        Component prioText = Component.translatable("gui.sakuramemorial.wonderland.prio", menu.getPriority());

        g.drawString(font, MultiblockGuiDraw.truncPx(font, blkText.getString() + syncSuffix, 152), 16, 49, 0xFFE6C8DA, false);
        g.drawString(font, MultiblockGuiDraw.truncPx(font, lockText.getString(), 152), 16, 61, 0xFFD8B0CC, false);
        g.drawString(font, MultiblockGuiDraw.truncPx(font, prioText.getString() + syncSuffix, 152), 16, 73, 0xFFFFE09A, false);

        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (priorityPanelOpen) {
                int px = getPriorityPanelX();
                int py = getPriorityPanelY();
                int startX = px + 5;
                int topRowY = py + 8;
                int bottomRowY = py + 46;
                for (int i = 0; i < PRIORITY_STEPS.length; i++) {
                    int bx = startX + i * (PRIO_BTN_W + PRIO_BTN_GAP);
                    if (inside(mouseX, mouseY, bx, topRowY, PRIO_BTN_W, PRIO_BTN_H)) {
                        playClick();
                        PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.AdjustPriorityPayload(
                                menu.containerId, PRIORITY_STEPS[i]));
                        return true;
                    }
                    if (inside(mouseX, mouseY, bx, bottomRowY, PRIO_BTN_W, PRIO_BTN_H)) {
                        playClick();
                        PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.AdjustPriorityPayload(
                                menu.containerId, -PRIORITY_STEPS[i]));
                        return true;
                    }
                }
                if (inside(mouseX, mouseY, px, py, PRIORITY_PANEL_W, PRIORITY_PANEL_H)) {
                    return super.mouseClicked(mouseX, mouseY, button);
                }
                unfocusPriorityBox();
            }

            int wx = tabX();
            if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, wx, tabY(0), BTN_SIZE, BTN_SIZE)) {
                playClick();
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/alice_in_wonderland/ae2_devices.md");
                }
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_UNBIND);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_FOLLOW_MASTER);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(3), BTN_SIZE, BTN_SIZE)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_BLOCKING);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(4), BTN_SIZE, BTN_SIZE)) {
                sendBtn(LookingGlassPatternProviderMenu.BTN_LOCK);
                return true;
            }
            if (inside(mouseX, mouseY, wx, tabY(5), BTN_SIZE, BTN_SIZE)) {
                playClick();
                togglePriorityPanel();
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
            g.renderTooltip(font, Component.translatable(
                    (menu.isOnline() && menu.isBound() && menu.isMasterValid())
                            ? "gui.sakuramemorial.grid_online"
                            : "gui.sakuramemorial.grid_offline"), mouseX, mouseY);
            return;
        }
        int wx = tabX();
        if (GuideMeBridge.isLoaded() && inside(mouseX, mouseY, wx, tabY(0), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(1), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.unbind").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.mirror.unbind.desc").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(2), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.follow_master").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(menu.isFollowMasterSettings()
                            ? "gui.sakuramemorial.mirror.follow_master.on"
                            : "gui.sakuramemorial.mirror.follow_master.off").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(3), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.blocking").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(menu.isBlocking()
                            ? "gui.sakuramemorial.wonderland.blocking_on"
                            : "gui.sakuramemorial.wonderland.blocking_off").withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(4), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mirror.lock").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable(lockKey(LockMode.byOrdinal(menu.getLockModeOrd()))).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, wx, tabY(5), BTN_SIZE, BTN_SIZE)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.priority")
                    .append(": " + menu.getPriority()), mouseX, mouseY);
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
