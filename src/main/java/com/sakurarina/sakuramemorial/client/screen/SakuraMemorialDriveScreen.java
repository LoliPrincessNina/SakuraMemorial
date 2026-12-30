package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.storage.cells.CellState;
import appeng.client.gui.Icon;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import com.sakurarina.sakuramemorial.network.AdjustDrivePriorityPayload;
import com.sakurarina.sakuramemorial.network.SetDrivePriorityPayload;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * AE2-styled screen for the fixed-height 40-slot Sakura Memorial Drive (10×4 storage cell grid).
 * Features per-cell fill-state LEDs, subtle empty storage cell outlines, a live cell-state summary
 * tooltip on the installed counter, full 32-bit priority controls, and a compact GuideME-aware wing.
 */
public class SakuraMemorialDriveScreen extends AbstractContainerScreen<SakuraMemorialDriveMenu> {

    private static final int AE_TEXT_COLOR = 0x3A3142;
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

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? 50 : 28;
    }

    public int getPriorityPanelOffsetY() {
        return getWingHeight() + 2;
    }

    public Rect2i getPriorityPanelRect() {
        return new Rect2i(getPriorityPanelX(), getPriorityPanelY(), PRIORITY_PANEL_W, PRIORITY_PANEL_H);
    }

    private int getHelpTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int getHelpTabY() {
        return topPos + 4;
    }

    private int getPriorityTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int getPriorityTabY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    private int getPriorityPanelX() {
        return leftPos - PRIORITY_PANEL_W;
    }

    private int getPriorityPanelY() {
        return topPos + getPriorityPanelOffsetY();
    }

    private void unfocusPriorityBox() {
        if (this.priorityBox != null) {
            this.priorityBox.setFocused(false);
        }
        if (getFocused() == this.priorityBox) {
            setFocused(null);
        }
    }

    @Override
    protected void init() {
        super.init();
        int boxX = getPriorityPanelX() + 5;
        int boxY = getPriorityPanelY() + 27;
        this.priorityBox = new EditBox(this.font, boxX, boxY, PRIORITY_PANEL_W - 10, 14,
                Component.translatable("gui.sakuramemorial.priority"));
        this.priorityBox.setMaxLength(20);
        this.priorityBox.setFilter(SakuraNumberParser::isNumericExprFilter);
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
                unfocusPriorityBox();
            } else {
                this.priorityBox.setPosition(getPriorityPanelX() + 5, getPriorityPanelY() + 27);
                this.priorityBox.setValue(Integer.toString(menu.getPriority()));
                this.lastSyncedPriority = menu.getPriority();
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
                PacketDistributor.sendToServer(new SetDrivePriorityPayload(menu.containerId, parsed));
            }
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

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

        // Authentic vanilla AE2 storage-cell silhouette inside empty drive slots
        for (int i = 0; i < SakuraMemorialDriveBlockEntity.CELL_COUNT; i++) {
            Slot slot = menu.slots.get(i);
            if (!slot.hasItem()) {
                Icon.BACKGROUND_STORAGE_CELL.getBlitter()
                        .dest(leftPos + slot.x, topPos + slot.y)
                        .blit(guiGraphics);
            }
        }

        // Online/Offline LED indicator on top-right
        int ledColor = menu.isOnline() ? 0xFF7BE8FF : 0xFF696D88;
        guiGraphics.fill(leftPos + 158, topPos + 7, leftPos + 166, topPos + 11, ledColor);

        // Compact AE2 left-side wing: [optional Help (?)] -> Priority
        SakuraMachineScreen.drawLeftTabWing(guiGraphics, leftPos, topPos, getWingHeight());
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

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        super.renderSlot(guiGraphics, slot);
        if (slot.index < SakuraMemorialDriveBlockEntity.CELL_COUNT && slot.hasItem()) {
            CellState state = menu.getBlockEntity().getCellStatus(slot.index);
            int led = cellStateLedColor(state, menu.isOnline());
            if (led != 0) {
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0.0F, 0.0F, 250.0F);
                int lx = slot.x + 12;
                int ly = slot.y + 1;
                guiGraphics.fill(lx - 1, ly - 1, lx + 4, ly + 4, 0xCC241C2B);
                guiGraphics.fill(lx, ly, lx + 3, ly + 3, led);
                guiGraphics.pose().popPose();
            }
        }
    }

    private static int cellStateLedColor(CellState state, boolean online) {
        if (state == null || state == CellState.ABSENT) {
            return 0;
        }
        if (!online) {
            return 0xFF6B6F84;
        }
        return switch (state) {
            case EMPTY -> 0xFF39D98A;
            case NOT_EMPTY -> 0xFF47B8FF;
            case TYPES_FULL -> 0xFFFFB240;
            case FULL -> 0xFFFF4D6A;
            default -> 0;
        };
    }

    private void drawPriorityTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getPriorityTabX();
        int ty = getPriorityTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        SakuraMachineScreen.drawAeSquareButton(guiGraphics, tx, ty, SakuraMachineScreen.IO_TAB_W, hovered, priorityPanelOpen);
        MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty, MultiblockGuiDraw.IC_PRIORITY_C, MultiblockGuiDraw.IC_PRIORITY_R);
    }

    private void renderPriorityPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int px = getPriorityPanelX();
        int py = getPriorityPanelY();

        guiGraphics.fill(px + 1, py, px + PRIORITY_PANEL_W + 1, py + PRIORITY_PANEL_H, 0xFF563547);
        guiGraphics.fill(px, py + 1, px + 1, py + PRIORITY_PANEL_H - 1, 0xFF563547);
        guiGraphics.fill(px + 1, py + 1, px + PRIORITY_PANEL_W + 1, py + PRIORITY_PANEL_H - 1, 0xFFDEC0CE);
        guiGraphics.fill(px + 1, py + 1, px + PRIORITY_PANEL_W + 1, py + 2, 0xFFEDDCE4);
        guiGraphics.fill(px + 1, py + 1, px + 2, py + PRIORITY_PANEL_H - 2, 0xFFEDDCE4);
        guiGraphics.fill(px + 2, py + PRIORITY_PANEL_H - 2, px + PRIORITY_PANEL_W, py + PRIORITY_PANEL_H - 1, 0xFF9B7184);

        int startX = px + 5;
        int topRowY = py + 8;
        int bottomRowY = py + 46;

        for (int i = 0; i < STEPS.length; i++) {
            int bx = startX + i * (BTN_W + BTN_GAP);
            drawPriorityStepButton(guiGraphics, bx, topRowY, "+" + STEPS[i], mouseX, mouseY);
        }
        for (int i = 0; i < STEPS.length; i++) {
            int bx = startX + i * (BTN_W + BTN_GAP);
            drawPriorityStepButton(guiGraphics, bx, bottomRowY, "-" + STEPS[i], mouseX, mouseY);
        }
    }

    private void drawPriorityStepButton(GuiGraphics guiGraphics, int x, int y, String label, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, BTN_W, BTN_H);
        guiGraphics.fill(x, y, x + BTN_W, y + BTN_H, 0xFF563547);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, hovered ? 0xFFD9B6C8 : 0xFFC7A4B5);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 2, y + 2, 0xFFEADAE2);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + BTN_H - 2, 0xFFEADAE2);
        guiGraphics.fill(x + 2, y + BTN_H - 2, x + BTN_W - 1, y + BTN_H - 1, 0xFF966B7F);
        guiGraphics.fill(x + BTN_W - 2, y + 2, x + BTN_W - 1, y + BTN_H - 1, 0xFF966B7F);

        float scale = label.length() >= 5 ? 0.78F : 0.88F;
        MultiblockGuiDraw.drawCenteredScaled(guiGraphics, font, label, x, y, BTN_W, BTN_H, scale, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (GuideMeBridge.isLoaded()
                    && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H)) {
                unfocusPriorityBox();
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
                        unfocusPriorityBox();
                        PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, STEPS[i]));
                        return true;
                    }
                    if (isInside(mouseX, mouseY, bx, bottomRowY, BTN_W, BTN_H)) {
                        unfocusPriorityBox();
                        PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, -STEPS[i]));
                        return true;
                    }
                }
                if (priorityBox != null && !priorityBox.isMouseOver(mouseX, mouseY)) {
                    unfocusPriorityBox();
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        String titleStr = MultiblockGuiDraw.truncPx(this.font, this.title.getString(), 124 - this.titleLabelX);
        guiGraphics.drawString(this.font, titleStr, this.titleLabelX, this.titleLabelY, AE_TEXT_COLOR, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, AE_TEXT_COLOR, false);

        String countText = menu.getInstalledCellCount() + "/40";
        guiGraphics.drawString(this.font, countText, 128, 7, AE_TEXT_COLOR, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outside = super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
        boolean insideLeftWing = isInside(mouseX, mouseY,
                guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight());
        boolean insidePriorityPanel = priorityPanelOpen && isInside(mouseX, mouseY,
                getPriorityPanelX(), getPriorityPanelY(),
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
            return;
        }
        if (isInside(mouseX, mouseY, leftPos + 126, topPos + 5, 30, 10)) {
            int empty = 0, active = 0, typesFull = 0, full = 0;
            for (int i = 0; i < SakuraMemorialDriveBlockEntity.CELL_COUNT; i++) {
                if (!menu.slots.get(i).hasItem()) continue;
                switch (menu.getBlockEntity().getCellStatus(i)) {
                    case EMPTY -> empty++;
                    case NOT_EMPTY -> active++;
                    case TYPES_FULL -> typesFull++;
                    case FULL -> full++;
                    default -> {}
                }
            }
            List<Component> tip = new ArrayList<>();
            tip.add(Component.translatable("gui.sakuramemorial.drive.summary.title", menu.getInstalledCellCount())
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            tip.add(Component.translatable("gui.sakuramemorial.drive.summary.empty", empty).withStyle(ChatFormatting.GREEN));
            tip.add(Component.translatable("gui.sakuramemorial.drive.summary.active", active).withStyle(ChatFormatting.AQUA));
            tip.add(Component.translatable("gui.sakuramemorial.drive.summary.types_full", typesFull).withStyle(ChatFormatting.GOLD));
            tip.add(Component.translatable("gui.sakuramemorial.drive.summary.full", full).withStyle(ChatFormatting.RED));
            guiGraphics.renderComponentTooltip(font, tip, mouseX, mouseY);
        }
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
