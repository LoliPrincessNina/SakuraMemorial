package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.loliprincessnina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import com.loliprincessnina.sakuramemorial.network.AdjustDrivePriorityPayload;
import com.loliprincessnina.sakuramemorial.network.SetDrivePriorityPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * AE2-styled screen for the 40-slot Sakura Memorial Drive (10x4 grid).
 * Uses the unified AE2 left-side tab wing (Help '?' + collapsible Priority panel with
 * +1/+10/+100/+1000 top row, manual numeric input box in middle, and -1/-10/-100/-1000 bottom row).
 */
public class SakuraMemorialDriveScreen extends AbstractContainerScreen<SakuraMemorialDriveMenu> {

    private static final int AE_TEXT_COLOR = 0x413F54;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "textures/gui/sakura_memorial_drive.png"
    );

    public static final int PRIORITY_PANEL_W = 136;
    public static final int PRIORITY_PANEL_H = 68;
    private static final int BTN_W = 30;
    private static final int BTN_H = 14;
    private static final int BTN_GAP = 2;
    private static final int[] STEPS = {1, 10, 100, 1000};

    private EditBox priorityBox;
    private boolean priorityPanelOpen = false;
    private int lastSyncedPriority = Integer.MIN_VALUE;

    public SakuraMemorialDriveScreen(SakuraMemorialDriveMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = SakuraMemorialDriveMenu.GUI_WIDTH;
        this.imageHeight = SakuraMemorialDriveMenu.GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = SakuraMemorialDriveMenu.PLAYER_INV_X;
        this.inventoryLabelY = SakuraMemorialDriveMenu.PLAYER_INV_Y - 10;
    }

    public boolean isPriorityPanelOpen() {
        return priorityPanelOpen;
    }

    public int getPriorityPanelOffsetY() {
        return SakuraMachineScreen.LEFT_WING_H + 2;
    }

    private int getHelpTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int getHelpTabY() {
        return topPos + SakuraMachineScreen.HELP_TAB_Y;
    }

    private int getPriorityTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int getPriorityTabY() {
        return topPos + SakuraMachineScreen.IO_TAB_Y;
    }

    private int getPriorityPanelX() {
        return leftPos - PRIORITY_PANEL_W;
    }

    private int getPriorityPanelY() {
        return topPos + getPriorityPanelOffsetY();
    }

    @Override
    protected void init() {
        super.init();
        int boxX = getPriorityPanelX() + 5;
        int boxY = getPriorityPanelY() + 27;
        this.priorityBox = new EditBox(this.font, boxX, boxY, PRIORITY_PANEL_W - 10, 14,
                Component.translatable("gui.sakuramemorial.priority"));
        this.priorityBox.setMaxLength(11);
        this.priorityBox.setFilter(s -> s.isEmpty() || s.equals("-") || s.matches("-?\\d+"));
        this.priorityBox.setValue(Integer.toString(menu.getPriority()));
        this.priorityBox.setResponder(this::onPriorityTextChanged);
        this.priorityBox.setVisible(priorityPanelOpen);
        this.priorityBox.active = priorityPanelOpen;
        this.lastSyncedPriority = menu.getPriority();
        addRenderableWidget(this.priorityBox);
    }

    private void togglePriorityPanel() {
        this.priorityPanelOpen = !this.priorityPanelOpen;
        if (this.priorityBox != null) {
            this.priorityBox.setVisible(this.priorityPanelOpen);
            this.priorityBox.active = this.priorityPanelOpen;
            if (!this.priorityPanelOpen) {
                this.priorityBox.setFocused(false);
            } else {
                this.priorityBox.setValue(Integer.toString(menu.getPriority()));
            }
        }
    }

    private void onPriorityTextChanged(String text) {
        if (text.isEmpty() || text.equals("-")) {
            return;
        }
        try {
            int parsed = Integer.parseInt(text);
            if (parsed != lastSyncedPriority) {
                lastSyncedPriority = parsed;
                PacketDistributor.sendToServer(new SetDrivePriorityPayload(menu.containerId, parsed));
            }
        } catch (NumberFormatException ignored) {
        }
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
                priorityBox.setFocused(false);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                onPriorityTextChanged(priorityBox.getValue());
                priorityBox.setFocused(false);
                return true;
            }
            if (priorityBox.keyPressed(keyCode, scanCode, modifiers) || priorityBox.canConsumeInput()) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

        // Online/Offline LED indicator on top-right
        int ledColor = menu.isOnline() ? 0xFF7BE8FF : 0xFF696D88;
        guiGraphics.fill(leftPos + 158, topPos + 7, leftPos + 166, topPos + 11, ledColor);

        // Unified AE2 left-side wing with Help (?) + Priority toggle buttons
        SakuraMachineScreen.drawLeftTabWing(guiGraphics, leftPos, topPos);
        if (GuideMeBridge.isLoaded()) {
            int hx = getHelpTabX();
            int hy = getHelpTabY();
            boolean hovered = isInside(mouseX, mouseY, hx, hy, SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H);
            SakuraMachineScreen.drawAeSquareButton(guiGraphics, hx, hy, SakuraMachineScreen.HELP_TAB_W, hovered, false);
            SakuraMachineScreen.drawHelpIcon(guiGraphics, hx, hy);
        }
        drawPriorityTab(guiGraphics, mouseX, mouseY);

        if (priorityPanelOpen) {
            renderPriorityPanel(guiGraphics, mouseX, mouseY);
        }
    }

    private void drawPriorityTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getPriorityTabX();
        int ty = getPriorityTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        SakuraMachineScreen.drawAeSquareButton(guiGraphics, tx, ty, SakuraMachineScreen.IO_TAB_W, hovered, priorityPanelOpen);

        // 4 small squares (2x2 grid of 3x3 white squares with 1px dark drop shadow)
        int[][] squares = {
                {4, 4}, {10, 4},
                {4, 10}, {10, 10}
        };
        for (int[] sq : squares) {
            int sx = tx + sq[0];
            int sy = ty + sq[1];
            guiGraphics.fill(sx + 1, sy + 1, sx + 4, sy + 4, 0xFF624252);
            guiGraphics.fill(sx, sy, sx + 3, sy + 3, 0xFFFFFFFF);
        }
    }

    private void renderPriorityPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int px = getPriorityPanelX();
        int py = getPriorityPanelY();

        // Sakura Pink (#FFD9E7) panel background attached seamlessly to left edge of Drive GUI
        guiGraphics.fill(px + 1, py, px + PRIORITY_PANEL_W + 1, py + PRIORITY_PANEL_H, 0xFF624252);
        guiGraphics.fill(px, py + 1, px + 1, py + PRIORITY_PANEL_H - 1, 0xFF624252);
        guiGraphics.fill(px + 1, py + 1, px + PRIORITY_PANEL_W + 1, py + PRIORITY_PANEL_H - 1, 0xFFFFD9E7);
        guiGraphics.fill(px + 1, py + 1, px + PRIORITY_PANEL_W + 1, py + 2, 0xFFFFF2F7);
        guiGraphics.fill(px + 1, py + 1, px + 2, py + PRIORITY_PANEL_H - 2, 0xFFFFF2F7);
        guiGraphics.fill(px + 2, py + PRIORITY_PANEL_H - 2, px + PRIORITY_PANEL_W, py + PRIORITY_PANEL_H - 1, 0xFFCE98AE);

        int startX = px + 5;
        int topRowY = py + 8;
        int bottomRowY = py + 46;

        // Top row: +1, +10, +100, +1000
        for (int i = 0; i < STEPS.length; i++) {
            int bx = startX + i * (BTN_W + BTN_GAP);
            drawPriorityStepButton(guiGraphics, bx, topRowY, "+" + STEPS[i], mouseX, mouseY);
        }
        // Bottom row: -1, -10, -100, -1000
        for (int i = 0; i < STEPS.length; i++) {
            int bx = startX + i * (BTN_W + BTN_GAP);
            drawPriorityStepButton(guiGraphics, bx, bottomRowY, "-" + STEPS[i], mouseX, mouseY);
        }
    }

    private void drawPriorityStepButton(GuiGraphics guiGraphics, int x, int y, String label, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, BTN_W, BTN_H);
        guiGraphics.fill(x, y, x + BTN_W, y + BTN_H, 0xFF624252);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, hovered ? 0xFFF2CEDD : 0xFFE5B8CA);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 2, y + 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + BTN_H - 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 2, y + BTN_H - 2, x + BTN_W - 1, y + BTN_H - 1, 0xFFB87F97);
        guiGraphics.fill(x + BTN_W - 2, y + 2, x + BTN_W - 1, y + BTN_H - 1, 0xFFB87F97);

        float scale = label.length() >= 5 ? 0.78F : 0.88F;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1.0F);
        int textW = font.width(label);
        int tx = Math.round((x + (BTN_W - textW * scale) / 2.0F) / scale);
        int ty = Math.round((y + (BTN_H - font.lineHeight * scale) / 2.0F) / scale);
        guiGraphics.drawString(font, label, tx, ty, 0xFFFFFFFF, true);
        guiGraphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (GuideMeBridge.isLoaded()
                    && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H)) {
                if (this.minecraft != null && this.minecraft.player != null) {
                    GuideMeBridge.openMachinePage(this.minecraft.player, "sakura_memorial_drive");
                }
                return true;
            }
            if (isInside(mouseX, mouseY, getPriorityTabX(), getPriorityTabY(), SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
                togglePriorityPanel();
                return true;
            }
            if (priorityPanelOpen) {
                int startX = getPriorityPanelX() + 5;
                int topRowY = getPriorityPanelY() + 8;
                int bottomRowY = getPriorityPanelY() + 46;
                for (int i = 0; i < STEPS.length; i++) {
                    int bx = startX + i * (BTN_W + BTN_GAP);
                    if (isInside(mouseX, mouseY, bx, topRowY, BTN_W, BTN_H)) {
                        PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, STEPS[i]));
                        return true;
                    }
                    if (isInside(mouseX, mouseY, bx, bottomRowY, BTN_W, BTN_H)) {
                        PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, -STEPS[i]));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, AE_TEXT_COLOR, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, AE_TEXT_COLOR, false);

        String countText = menu.getInstalledCellCount() + "/40";
        guiGraphics.drawString(this.font, countText, 128, 7, AE_TEXT_COLOR, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outside = super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
        boolean insideLeftWing = isInside(mouseX, mouseY,
                guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, SakuraMachineScreen.LEFT_WING_H);
        boolean insidePriorityPanel = priorityPanelOpen && isInside(mouseX, mouseY,
                guiLeft - PRIORITY_PANEL_W, guiTop + getPriorityPanelOffsetY(),
                PRIORITY_PANEL_W, PRIORITY_PANEL_H);
        return outside && !insideLeftWing && !insidePriorityPanel;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        if (GuideMeBridge.isLoaded()
                && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (isInside(mouseX, mouseY, getPriorityTabX(), getPriorityTabY(), SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            guiGraphics.renderTooltip(font,
                    Component.translatable("gui.sakuramemorial.priority")
                            .append(": " + menu.getPriority()),
                    mouseX, mouseY);
            return;
        }
        if (isInside(mouseX, mouseY, leftPos + 158, topPos + 7, 8, 4)) {
            guiGraphics.renderTooltip(font,
                    Component.translatable(menu.isOnline()
                            ? "gui.sakuramemorial.grid_online"
                            : "gui.sakuramemorial.grid_offline"),
                    mouseX, mouseY);
        }
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
