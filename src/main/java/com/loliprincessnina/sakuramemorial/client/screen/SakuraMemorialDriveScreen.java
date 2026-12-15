package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.loliprincessnina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import com.loliprincessnina.sakuramemorial.network.AdjustDrivePriorityPayload;
import com.loliprincessnina.sakuramemorial.network.SetDrivePriorityPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * AE2-styled screen for the 40-slot Sakura Memorial Drive (10x4 grid)
 * with AE2-style numeric priority input box and quick +/- adjust buttons.
 */
public class SakuraMemorialDriveScreen extends AbstractContainerScreen<SakuraMemorialDriveMenu> {

    private static final int AE_TEXT_COLOR = 0x413F54;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "textures/gui/sakura_memorial_drive.png"
    );

    private EditBox priorityBox;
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

    @Override
    protected void init() {
        super.init();
        int boxX = leftPos + 84;
        int boxY = topPos + 114;
        this.priorityBox = new EditBox(this.font, boxX, boxY, 54, 12, Component.translatable("gui.sakuramemorial.priority"));
        this.priorityBox.setMaxLength(10);
        this.priorityBox.setFilter(s -> s.isEmpty() || s.equals("-") || s.matches("-?\\d+"));
        this.priorityBox.setValue(Integer.toString(menu.getPriority()));
        this.priorityBox.setResponder(this::onPriorityTextChanged);
        this.lastSyncedPriority = menu.getPriority();
        addRenderableWidget(this.priorityBox);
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
        if (priorityBox != null && priorityBox.isFocused()) {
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

        // Quick Priority - / + buttons next to priority input box
        drawMiniButton(guiGraphics, leftPos + 142, topPos + 115, "-", mouseX, mouseY);
        drawMiniButton(guiGraphics, leftPos + 156, topPos + 115, "+", mouseX, mouseY);

        // GuideME Help (?) tab on right side
        if (GuideMeBridge.isLoaded()) {
            int hx = leftPos + imageWidth;
            int hy = topPos + 6;
            boolean hovered = isInside(mouseX, mouseY, hx, hy, 18, 18);
            guiGraphics.fill(hx, hy, hx + 18, hy + 18, 0xFF413F54);
            guiGraphics.fill(hx, hy + 1, hx + 17, hy + 17, hovered ? 0xFFB8E6FF : 0xFFCBCCD4);
            guiGraphics.fill(hx, hy + 1, hx + 17, hy + 2, 0xFFF2F2F2);
            int lx = hx + (18 - font.width("?")) / 2;
            guiGraphics.drawString(font, "?", lx, hy + 5, AE_TEXT_COLOR, false);
        }
    }

    private void drawMiniButton(GuiGraphics guiGraphics, int x, int y, String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX < x + 12 && mouseY >= y && mouseY < y + 10;
        guiGraphics.fill(x, y, x + 12, y + 10, 0xFF413F54);
        guiGraphics.fill(x + 1, y + 1, x + 11, y + 9, hovered ? 0xFFE2E4EC : 0xFFCBCCD4);
        int tx = x + (12 - font.width(label)) / 2;
        guiGraphics.drawString(font, label, tx, y + 1, AE_TEXT_COLOR, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, leftPos + imageWidth, topPos + 6, 18, 18)) {
                if (this.minecraft != null && this.minecraft.player != null) {
                    GuideMeBridge.openMachinePage(this.minecraft.player, "sakura_memorial_drive");
                }
                return true;
            }
            int step = Screen.hasControlDown() ? 100 : (Screen.hasShiftDown() ? 10 : 1);
            if (isInside(mouseX, mouseY, leftPos + 142, topPos + 115, 12, 10)) {
                PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, -step));
                return true;
            }
            if (isInside(mouseX, mouseY, leftPos + 156, topPos + 115, 12, 10)) {
                PacketDistributor.sendToServer(new AdjustDrivePriorityPayload(menu.containerId, step));
                return true;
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
        guiGraphics.drawString(this.font, Component.translatable("gui.sakuramemorial.priority"), 10, 116, AE_TEXT_COLOR, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outside = super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
        boolean insideHelp = GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, guiLeft + imageWidth, guiTop + 6, 18, 18);
        return outside && !insideHelp;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        if (GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, leftPos + imageWidth, topPos + 6, 18, 18)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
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
