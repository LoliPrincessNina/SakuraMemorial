package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.MnemosyneNodeMenu;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class MnemosyneNodeScreen extends AbstractContainerScreen<MnemosyneNodeMenu> {

    public static final int WING_H = 28;

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? WING_H : 0;
    }
    private EditBox freqBox;
    private EditBox labelBox;

    public MnemosyneNodeScreen(MnemosyneNodeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = MnemosyneNodeMenu.GUI_WIDTH;
        this.imageHeight = MnemosyneNodeMenu.GUI_HEIGHT;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    @Override
    protected void init() {
        super.init();
        freqBox = new EditBox(font, leftPos + 14, topPos + 38, 68, 16,
                Component.translatable("gui.sakuramemorial.mnemosyne.freq_id"));
        freqBox.setMaxLength(16);
        freqBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        freqBox.setValue(Integer.toString(menu.getFreqId()));
        addRenderableWidget(freqBox);

        labelBox = new EditBox(font, leftPos + 90, topPos + 38, 108, 16,
                Component.translatable("gui.sakuramemorial.mnemosyne.label"));
        labelBox.setMaxLength(32);
        labelBox.setValue(menu.getCustomLabel());
        addRenderableWidget(labelBox);
    }

    private void applyConfig() {
        int freq = SakuraNumberParser.parseIntClamped(freqBox.getValue(), 0, Integer.MAX_VALUE, 0);
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureNode(
                menu.getPos(), freq, labelBox.getValue().trim()
        ));
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.MNEMOSYNE;
        MnemosyneCoreScreen.drawBrightPanel(g, leftPos, topPos, imageWidth, imageHeight);
        MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 18, imageWidth, theme);

        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, WING_H, theme);
            int tx = tabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + 4, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + 4);
        }

        g.drawString(font, Component.translatable("gui.sakuramemorial.mnemosyne.freq_id"),
                leftPos + 14, topPos + 26, MnemosyneCoreScreen.TEXT_DARK, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.mnemosyne.label"),
                leftPos + 90, topPos + 26, MnemosyneCoreScreen.TEXT_DARK, false);

        MnemosyneCoreScreen.drawCard(g, leftPos + 14, topPos + 60, 184, 30,
                menu.isOnline() ? 0xFF4CD69A : MnemosyneCoreScreen.ACCENT_PINK);
        g.drawString(font, Component.translatable("gui.sakuramemorial.mnemosyne.node_pool",
                menu.getPoolUsed(), menu.getPoolCap(), menu.getLocalUsed()),
                leftPos + 22, topPos + 66, MnemosyneCoreScreen.TEXT_DARK, false);
        String fn = menu.getFreqName();
        Component statusText;
        if (menu.isOnline()) {
            statusText = fn.isEmpty() ? Component.translatable("gui.sakuramemorial.mnemosyne.status.online") : Component.literal(fn);
        } else if (!menu.hasWirelessLink()) {
            statusText = Component.translatable("gui.sakuramemorial.mnemosyne.node_unlinked");
        } else {
            statusText = Component.translatable("gui.sakuramemorial.mnemosyne.status.offline");
        }
        g.drawString(font, statusText, leftPos + 22, topPos + 77,
                menu.isOnline() ? 0xFF28805D : 0xFFB83E78, false);

        int btnY = topPos + 96;
        MultiblockGuiDraw.drawLightButton(g, font, leftPos + 14, btnY, 184, 20,
                Component.translatable("gui.sakuramemorial.apply").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 14, btnY, 184, 20),
                false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 12, 8, MnemosyneCoreScreen.TEXT_DARK, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY,
                guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop, SakuraMachineScreen.LEFT_WING_W, WING_H)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int tx = tabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/mnemosyne_athenaeum.md");
                }
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 14, topPos + 96, 184, 20)) {
                applyConfig();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((freqBox != null && freqBox.isFocused()) || (labelBox != null && labelBox.isFocused())) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                applyConfig();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                freqBox.setFocused(false);
                labelBox.setFocused(false);
                return true;
            }
            if (freqBox.isFocused()) freqBox.keyPressed(keyCode, scanCode, modifiers);
            if (labelBox.isFocused()) labelBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
