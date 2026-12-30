package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.MnemosyneIoPortMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.math.BigInteger;
import java.util.List;

/**
 * Redrawn Luminous Ivory Marble &amp; Sky-Blue GUI for the <b>Mnemosyne IO Port</b> ({@code 232×212}).
 * Backed by {@code textures/gui/multiblock/mnemosyne_io_port.png} with crisp recessed frames for both
 * disk slots and all 36 player inventory slots, animated directional chevrons, sculpted controls,
 * attached left sidebar wing, and keyboard input guards.
 */
public class MnemosyneIoPortScreen extends AbstractContainerScreen<MnemosyneIoPortMenu> {

    private static final int DIR_BTN_X = 72;
    private static final int DIR_BTN_Y = 34;
    private static final int DIR_BTN_W = 88;
    private static final int DIR_BTN_H = 19;

    private static final int APPLY_BTN_X = 172;
    private static final int APPLY_BTN_Y = 85;
    private static final int APPLY_BTN_W = 44;
    private static final int APPLY_BTN_H = 16;

    private static final int TAB_HELP_Y = 4;
    public static final int WING_H = 50;

    private int tabReserveY() {
        return GuideMeBridge.isLoaded() ? 26 : 4;
    }

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? 50 : 28;
    }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.client.renderer.Rect2i getReservePopupRect() {
        return reservePopup != null ? reservePopup.getBoundsRect() : null;
    }

    private EditBox rateBox;
    private ReserveEnergyPopup reservePopup;
    private boolean initializedRate = false;

    public MnemosyneIoPortScreen(MnemosyneIoPortMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = MnemosyneIoPortMenu.GUI_WIDTH;
        this.imageHeight = MnemosyneIoPortMenu.GUI_HEIGHT;
        this.titleLabelX = 10;
        this.titleLabelY = 6;
        this.inventoryLabelX = MnemosyneIoPortMenu.PLAYER_INV_X;
        this.inventoryLabelY = MnemosyneIoPortMenu.PLAYER_INV_Y - 10;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    @Override
    protected void init() {
        super.init();
        rateBox = new EditBox(font, leftPos + 18, topPos + 86, 148, 14,
                Component.translatable("gui.sakuramemorial.mnemosyne.io_rate"));
        rateBox.setMaxLength(48);
        rateBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        rateBox.setValue(formatRateForBox(menu.getRatePerTickBig()));
        addRenderableWidget(rateBox);

        if (reservePopup == null) {
            reservePopup = new ReserveEnergyPopup(
                    MnemosyneCoreScreen.BORDER, MnemosyneCoreScreen.PANEL_BG, MnemosyneCoreScreen.PANEL_HI,
                    MnemosyneCoreScreen.PANEL_SH, MnemosyneCoreScreen.TEXT_DARK, MnemosyneCoreScreen.ACCENT_BLUE,
                    val -> PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureIoPort(
                            menu.getPos(), MnemosynePayloads.ConfigureIoPort.ACTION_SET_RESERVE, val.toString()
                    ))
            );
        }
        int px = leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2;
        addRenderableWidget(reservePopup.createEditBox(font, px, topPos + tabReserveY(), parseReserve()));
        reservePopup.positionClamped(px, topPos + tabReserveY(), this.width, this.height, leftPos + imageWidth + 2);
        initializedRate = false;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!initializedRate && rateBox != null && !rateBox.isFocused() && menu.getRatePerTickBig().signum() > 0) {
            rateBox.setValue(formatRateForBox(menu.getRatePerTickBig()));
            initializedRate = true;
        }
    }

    private static String formatRateForBox(BigInteger val) {
        String s = val.toString();
        return s.length() > 16
                ? com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier.formatBigAmount(val)
                : s;
    }

    private BigInteger parseReserve() {
        try {
            return new BigInteger(menu.getReserveAe());
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }

    private void sendRate() {
        if (rateBox == null) return;
        var parsedOpt = SakuraNumberParser.parseBigDecimal(rateBox.getValue(), false);
        BigInteger parsed = parsedOpt.isPresent()
                ? parsedOpt.get().setScale(0, java.math.RoundingMode.DOWN).toBigInteger().max(BigInteger.ONE)
                : menu.getRatePerTickBig().max(BigInteger.ONE);
        rateBox.setValue(formatRateForBox(parsed));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureIoPort(
                menu.getPos(), MnemosynePayloads.ConfigureIoPort.ACTION_SET_RATE, parsed.toString()
        ));
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.MNEMOSYNE;
        MultiblockGuiDraw.blitBackground(g, MultiblockGuiDraw.TEX_MNEMOSYNE_IO, leftPos, topPos, imageWidth, imageHeight);

        // Compact Mnemosyne left sidebar wing: Help (?) [if loaded] -> Reserve Energy
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), theme);
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + TAB_HELP_Y, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + TAB_HELP_Y);
        }

        int ty = topPos + tabReserveY();
        boolean resActive = !"0".equals(menu.getReserveAe()) || (reservePopup != null && reservePopup.isOpen());
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, ty, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, sz, sz), resActive, theme);
        ReserveEnergyPopup.drawEnergyIcon(g, tx, ty, resActive);

        // Transfer Chamber: Sculpted Direction Toggle + animated directional flow dots
        boolean diskToMe = menu.isDiskToMe();
        String dirLbl = Component.translatable(diskToMe
                ? "gui.sakuramemorial.mnemosyne.io_port.disk_to_me"
                : "gui.sakuramemorial.mnemosyne.io_port.me_to_disk").getString();
        MultiblockGuiDraw.drawLightButton(g, font, leftPos + DIR_BTN_X, topPos + DIR_BTN_Y, DIR_BTN_W, DIR_BTN_H,
                dirLbl, MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + DIR_BTN_X, topPos + DIR_BTN_Y, DIR_BTN_W, DIR_BTN_H),
                !diskToMe, diskToMe ? MnemosyneCoreScreen.ACCENT_BLUE : MnemosyneCoreScreen.ACCENT_PINK,
                MnemosyneCoreScreen.TEXT_DARK);

        // Subtle animated flow chevron dots flanking the toggle
        int phase = (int) ((System.currentTimeMillis() / 220L) % 3L);
        int dotCol = diskToMe ? 0xFF56B4E9 : 0xFFE979BA;
        for (int i = 0; i < 3; i++) {
            int lit = diskToMe ? i : (2 - i);
            int c = (lit == phase) ? dotCol : 0xFFC0D4F0;
            g.fill(leftPos + 59 + i * 4, topPos + 42, leftPos + 61 + i * 4, topPos + 45, c);
            g.fill(leftPos + 163 + i * 4, topPos + 42, leftPos + 165 + i * 4, topPos + 45, c);
        }

        // Disk slot sub-captions
        MultiblockGuiDraw.drawCenteredScaled(g, font,
                Component.translatable("gui.sakuramemorial.mnemosyne.lbl_in").getString(),
                leftPos + 35, topPos + 56, 20, 8, 0.65F, 0xFF5C7EB0, false);
        MultiblockGuiDraw.drawCenteredScaled(g, font,
                Component.translatable("gui.sakuramemorial.mnemosyne.lbl_out").getString(),
                leftPos + 177, topPos + 56, 20, 8, 0.65F, 0xFF5C7EB0, false);

        // Rate Card labels + Apply button + live throttle status
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.mnemosyne.io_rate_label").getString(),
                leftPos + 18, topPos + 76, 0.72F, MnemosyneCoreScreen.TEXT_DARK, false);

        MultiblockGuiDraw.drawLightButton(g, font, leftPos + APPLY_BTN_X, topPos + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H,
                Component.translatable("gui.sakuramemorial.apply").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + APPLY_BTN_X, topPos + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H),
                false, MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);

        String effStr = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier
                .formatBigAmount(menu.getEffectiveRateBig());
        String throttleText = menu.isThrottled()
                ? Component.translatable("gui.sakuramemorial.mnemosyne.io_throttled", effStr).getString()
                : Component.translatable("gui.sakuramemorial.mnemosyne.io_ok", effStr).getString();
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, throttleText, Math.round(198 / 0.72F)),
                leftPos + 18, topPos + 104, 0.72F,
                menu.isThrottled() ? 0xFFC23E78 : 0xFF288462, false);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, MnemosyneCoreScreen.TEXT_DARK, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MnemosyneCoreScreen.TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (reservePopup != null) {
            reservePopup.render(g, font, mouseX, mouseY, parseReserve());
        }
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        int ty = topPos + tabReserveY();
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_label",
                            AstralSpireEnergyFormat.format(parseReserve())).withStyle(ChatFormatting.YELLOW),
                    Component.translatable("gui.sakuramemorial.reserve.hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight())) {
            return false;
        }
        if (reservePopup != null && reservePopup.contains(mouseX, mouseY)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (reservePopup != null && reservePopup.mouseClicked(mx, my, button)) {
            return true;
        }
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mx, my, tx, topPos + TAB_HELP_Y, sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/mnemosyne_athenaeum.md");
                }
                return true;
            }
            int ty = topPos + tabReserveY();
            if (MultiblockGuiDraw.isInside(mx, my, tx, ty, sz, sz) && reservePopup != null) {
                reservePopup.toggle(parseReserve());
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, leftPos + DIR_BTN_X, topPos + DIR_BTN_Y, DIR_BTN_W, DIR_BTN_H)) {
                PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureIoPort(
                        menu.getPos(), MnemosynePayloads.ConfigureIoPort.ACTION_TOGGLE_DIR, ""));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, leftPos + APPLY_BTN_X, topPos + APPLY_BTN_Y, APPLY_BTN_W, APPLY_BTN_H)) {
                sendRate();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (reservePopup != null && reservePopup.isOpen() && reservePopup.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (rateBox != null && rateBox.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                sendRate();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                rateBox.setFocused(false);
                return true;
            }
            rateBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
