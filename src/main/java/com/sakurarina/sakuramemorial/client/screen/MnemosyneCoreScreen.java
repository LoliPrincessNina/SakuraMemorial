package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.MnemosyneCoreMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;
import java.util.List;

/**
 * Redrawn Luminous Ivory Marble, Sky-Blue &amp; Sakura-Gold telemetry GUI for the
 * <b>Mnemosyne Athenaeum Core</b> ({@code 296×236}).
 * Backed by {@code textures/gui/multiblock/mnemosyne_core.png} with a real ME network energy bar,
 * 5 visual capacity progress gauges for installed modules, properly aligned sidebar wing, and full tooltips.
 */
public class MnemosyneCoreScreen extends AbstractContainerScreen<MnemosyneCoreMenu> {

    static final int BORDER = 0xFF46628F;
    static final int PANEL_BG = 0xFFC6D5E8;
    static final int PANEL_HI = 0xFFDCE7F5;
    static final int PANEL_SH = 0xFF819EC4;
    static final int TEXT_DARK = 0xFF213452;
    static final int ACCENT_PINK = 0xFFD66BA8;
    static final int ACCENT_BLUE = 0xFF4CA3D6;
    static final int ACCENT_LAV = 0xFF9173D4;

    private static final int TAB_HELP_Y = 4;
    public static final int WING_H = 94;

    private int tabVfxY() {
        return GuideMeBridge.isLoaded() ? 26 : 4;
    }

    private int tabModelY() {
        return tabVfxY() + 22;
    }

    private int tabReserveY() {
        return tabModelY() + 22;
    }

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? 94 : 72;
    }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.client.renderer.Rect2i getReservePopupRect() {
        return reservePopup != null ? reservePopup.getBoundsRect() : null;
    }

    private static final int ENERGY_BAR_X = 18;
    private static final int ENERGY_BAR_Y = 85;
    private static final int ENERGY_BAR_W = 260;
    private static final int ENERGY_BAR_H = 13;

    private ReserveEnergyPopup reservePopup;

    public MnemosyneCoreScreen(MnemosyneCoreMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = MnemosyneCoreMenu.GUI_WIDTH;
        this.imageHeight = MnemosyneCoreMenu.GUI_HEIGHT;
        this.titleLabelX = 10;
        this.titleLabelY = 6;
    }

    static void drawBrightPanel(GuiGraphics g, int x, int y, int w, int h) {
        MultiblockGuiDraw.drawThemedPanel(g, x, y, w, h, MultiblockGuiDraw.Theme.MNEMOSYNE);
    }

    static void drawCard(GuiGraphics g, int x, int y, int w, int h, int accentBar) {
        MultiblockGuiDraw.drawLightCard(g, x, y, w, h, 0xFF7897C2, accentBar);
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private void positionReservePopup() {
        if (reservePopup != null) {
            reservePopup.positionClamped(
                    leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2,
                    topPos + tabReserveY(),
                    this.width, this.height,
                    leftPos + imageWidth + 2
            );
        }
    }

    @Override
    protected void init() {
        super.init();
        if (reservePopup == null) {
            reservePopup = new ReserveEnergyPopup(
                    BORDER, PANEL_BG, PANEL_HI, PANEL_SH, TEXT_DARK, ACCENT_BLUE,
                    val -> PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureCore(
                            menu.getCorePos(),
                            MnemosynePayloads.ConfigureCore.ACTION_SET_RESERVE,
                            val.toString()
                    ))
            );
        }
        int px = leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2;
        addRenderableWidget(reservePopup.createEditBox(font, px, topPos + tabReserveY(), menu.getMinReservedAe()));
        positionReservePopup();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.MNEMOSYNE;
        MultiblockGuiDraw.blitBackground(g, MultiblockGuiDraw.TEX_MNEMOSYNE_CORE, leftPos, topPos, imageWidth, imageHeight);

        // Compact left sidebar wing: Help (?) [if loaded] -> VFX -> Reserve
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), theme);
        int tx = tabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + TAB_HELP_Y, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + TAB_HELP_Y);
        }
        int vfxY = topPos + tabVfxY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, vfxY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, vfxY, sz, sz), menu.isShowVfx(), theme);
        ReserveEnergyPopup.drawVfxIcon(g, tx, vfxY, menu.isShowVfx(), ACCENT_PINK);

        int modelY = topPos + tabModelY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, modelY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, modelY, sz, sz), menu.isShowCustomModel(), theme);
        ReserveEnergyPopup.drawCustomModelIcon(g, tx, modelY, menu.isShowCustomModel(), ACCENT_PINK);

        int resY = topPos + tabReserveY();
        boolean resOpen = reservePopup != null && reservePopup.isOpen();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, resY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, resY, sz, sz),
                resOpen || menu.getMinReservedAe().signum() > 0, theme);
        ReserveEnergyPopup.drawEnergyIcon(g, tx, resY, menu.getMinReservedAe().signum() > 0 || resOpen);

        // 1. Dynamic Status Card Accent Stripe & Non-overlapping Badges
        int statusAccent = menu.isFormed() ? (menu.isOnline() ? 0xFF3CC88C : ACCENT_BLUE) : ACCENT_PINK;
        g.fill(leftPos + 11, topPos + 24, leftPos + 14, topPos + 62, statusAccent);

        String onTxt = Component.translatable("gui.sakuramemorial.state.on").getString();
        String offTxt = Component.translatable("gui.sakuramemorial.state.off").getString();
        String apothTxt = Component.translatable("gui.sakuramemorial.mnemosyne.apothic_state",
                menu.hasApothic() ? onTxt : offTxt).getString();
        int aw = Math.round(font.width(apothTxt) * 0.64F) + 10;
        String ancTxt = Component.translatable("gui.sakuramemorial.mnemosyne.anchor_state",
                menu.hasAnchor() ? onTxt : offTxt).getString();
        int anw = Math.round(font.width(ancTxt) * 0.64F) + 10;
        int rightBadgesLeft = 281 - aw - anw - 4;
        int maxStatusTextPx = Math.max(48, rightBadgesLeft - 18 - 14);

        Component st = menu.isFormed()
                ? (menu.isOnline()
                        ? Component.translatable("gui.sakuramemorial.mnemosyne.status.online")
                        : Component.translatable("gui.sakuramemorial.mnemosyne.status.no_power"))
                : Component.translatable("gui.sakuramemorial.mnemosyne.status.unformed");
        MultiblockGuiDraw.drawStatusPill(g, font, leftPos + 18, topPos + 28, 13,
                MultiblockGuiDraw.truncPx(font, st.getString(), Math.round(maxStatusTextPx / 0.72F)),
                statusAccent, menu.isOnline() ? 0xFF1A4B3C : 0xFF33476A,
                menu.isOnline() ? 0xFF72FFB4 : (menu.isFormed() ? 0xFF7CEBFF : 0xFFFF88B8),
                0xFFFFFFFF, 0.72F);

        MultiblockGuiDraw.drawStatusPill(g, font, leftPos + 281 - aw, topPos + 28, 13, apothTxt,
                menu.hasApothic() ? ACCENT_LAV : 0xFF9EB5D6,
                menu.hasApothic() ? 0xFF47307A : 0xFF6B7F9E,
                menu.hasApothic() ? 0xFFDAB8FF : 0xFFCBD8EB, 0xFFFFFFFF, 0.64F);

        MultiblockGuiDraw.drawStatusPill(g, font, leftPos + rightBadgesLeft, topPos + 28, 13, ancTxt,
                menu.hasAnchor() ? ACCENT_BLUE : 0xFF9EB5D6,
                menu.hasAnchor() ? 0xFF1F4E75 : 0xFF6B7F9E,
                menu.hasAnchor() ? 0xFF88ECFF : 0xFFCBD8EB, 0xFFFFFFFF, 0.64F);

        String fail = menu.getFailureReason();
        if (!menu.isFormed() && !fail.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    MultiblockGuiDraw.truncPx(font, fail, Math.round(260 / 0.72F)),
                    leftPos + 18, topPos + 47, 0.72F, 0xFFC23E78, false);
        } else {
            String summary = Component.translatable("gui.sakuramemorial.mnemosyne.energy_reserve",
                    AstralSpireEnergyFormat.format(menu.getMinReservedAe()),
                    String.format("%.0f", menu.getPowerAe())).getString();
            MultiblockGuiDraw.drawScaled(g, font,
                    MultiblockGuiDraw.truncPx(font, summary, Math.round(260 / 0.72F)),
                    leftPos + 18, topPos + 47, 0.72F, 0xFF476999, false);
        }

        // 2. Network Energy Card with Glossy Fill Gauge
        String energyHdr = Component.translatable("gui.sakuramemorial.mnemosyne.energy_stored",
                AstralSpireEnergyFormat.format(menu.getStoredAe())).getString();
        MultiblockGuiDraw.drawScaled(g, font, energyHdr, leftPos + 18, topPos + 73, 0.76F, TEXT_DARK, false);

        String pwrBadge = String.format("⚡ %.0f AE/t", menu.getPowerAe());
        int pw = Math.round(font.width(pwrBadge) * 0.72F);
        MultiblockGuiDraw.drawScaled(g, font, pwrBadge, leftPos + 278 - pw, topPos + 73, 0.72F, 0xFF4B75B0, false);

        BigInteger stored = menu.getStoredAe();
        BigInteger max = menu.getMaxAe();
        double eRatio = max.signum() > 0 ? AstralSpireEnergyFormat.ratio(stored, max) : (stored.signum() > 0 ? 1.0 : 0.0);
        String barTxt = max.signum() > 0
                ? (AstralSpireEnergyFormat.format(stored) + " / " + AstralSpireEnergyFormat.format(max)
                        + " AE (" + AstralSpireEnergyFormat.formatPercent(stored, max) + ")")
                : (AstralSpireEnergyFormat.format(stored) + " AE");
        MultiblockGuiDraw.drawGlossyBar(g, font, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H,
                eRatio, 0xFF6A94C9, 0xFF283B5C, 0xFF66D8FF, 0xFFE979BA, barTxt, 0.72F);
        if (max.signum() > 0 && menu.getMinReservedAe().signum() > 0) {
            MultiblockGuiDraw.drawReserveMarker(g, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H,
                    AstralSpireEnergyFormat.ratio(menu.getMinReservedAe(), max));
        }

        String resLine = Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_label",
                AstralSpireEnergyFormat.format(menu.getMinReservedAe())).getString();
        MultiblockGuiDraw.drawScaled(g, font, resLine, leftPos + 18, topPos + 102, 0.68F, 0xFF7560A6, false);

        // 3. Bottom Athenaeum Modules Ledger: 5 Visual Capacity Mini-Gauges (2-column grid)
        int colL = leftPos + 18;
        int colR = leftPos + 152;
        int colW = 126;

        drawModuleGauge(g, colL, topPos + 125, colW,
                Component.translatable("gui.sakuramemorial.mnemosyne.stat_storage",
                        menu.getStorageCount(), 128).getString(),
                menu.getStorageCount() / 128.0, 0xFF68C8FF, 0xFF428CE0);

        drawModuleGauge(g, colR, topPos + 125, colW,
                Component.translatable("gui.sakuramemorial.mnemosyne.stat_channels",
                        menu.getChannelCount(), 128, menu.getTotalChannelCap()).getString(),
                menu.getChannelCount() / 128.0, 0xFFFF96D0, 0xFFD95EA8);

        drawModuleGauge(g, colL, topPos + 152, colW,
                Component.translatable("gui.sakuramemorial.mnemosyne.stat_cabins",
                        menu.getCabinActiveCount(), 48).getString(),
                menu.getCabinActiveCount() / 48.0, 0xFFC29BFF, 0xFF8C62E0);

        String reqLbl = Component.translatable("gui.sakuramemorial.mnemosyne.tab.request").getString()
                + ": " + menu.getRequestCount() + " / 16";
        drawModuleGauge(g, colR, topPos + 152, colW, reqLbl,
                menu.getRequestCount() / 16.0, 0xFFFFD872, 0xFFE6A23C);

        String qLbl = Component.translatable("gui.sakuramemorial.mnemosyne.tab.quantum").getString()
                + ": " + menu.getQuantumCount() + " / 16";
        drawModuleGauge(g, colL, topPos + 179, 260, qLbl,
                menu.getQuantumCount() / 16.0, 0xFF72F2D4, 0xFF38B89C);

        // Wireless bind hint footer
        String hint = Component.translatable("gui.sakuramemorial.mnemosyne.bind_hint").getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, hint, Math.round(260 / 0.70F)),
                leftPos + 18, topPos + 213, 0.70F, 0xFF5D488F, false);
    }

    private void drawModuleGauge(GuiGraphics g, int x, int y, int w, String label, double ratio, int fillTop, int fillBot) {
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, label, Math.round(w / 0.70F)),
                x, y, 0.70F, TEXT_DARK, false);
        MultiblockGuiDraw.drawGlossyBar(g, font, x, y + 9, w, 9, ratio,
                0xFF9CB8DF, 0xFFDCE7F7, fillTop, fillBot, "", 0.65F);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (reservePopup != null) {
            reservePopup.render(g, font, mouseX, mouseY, menu.getMinReservedAe());
        }
        renderCustomTooltips(g, mouseX, mouseY);
        renderTooltip(g, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int tx = tabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabVfxY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowVfx()
                            ? "gui.sakuramemorial.multiblock.vfx.on"
                            : "gui.sakuramemorial.multiblock.vfx.off")
                            .withStyle(menu.isShowVfx() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.multiblock.vfx.tip").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabModelY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowCustomModel()
                            ? "gui.sakuramemorial.multiblock.custom_model.on"
                            : "gui.sakuramemorial.multiblock.custom_model.off")
                            .withStyle(menu.isShowCustomModel() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.multiblock.custom_model.hint").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabReserveY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_label",
                            AstralSpireEnergyFormat.format(menu.getMinReservedAe())).withStyle(ChatFormatting.YELLOW),
                    Component.translatable("gui.sakuramemorial.reserve.hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.mnemosyne.energy_stored",
                            AstralSpireEnergyFormat.format(menu.getStoredAe())).withStyle(ChatFormatting.AQUA),
                    Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_tip",
                            AstralSpireEnergyFormat.format(menu.getMinReservedAe())).withStyle(ChatFormatting.YELLOW),
                    Component.literal(menu.getStoredAe() + " / " + menu.getMaxAe() + " AE").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
        }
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
        if (button == 0) {
            int tx = tabX();
            int sz = SakuraMachineScreen.HELP_TAB_W;
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mx, my, tx, topPos + TAB_HELP_Y, sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/mnemosyne_athenaeum.md");
                }
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, tx, topPos + tabVfxY(), sz, sz)) {
                PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureCore(
                        menu.getCorePos(), MnemosynePayloads.ConfigureCore.ACTION_TOGGLE_VFX, ""));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, tx, topPos + tabModelY(), sz, sz)) {
                PacketDistributor.sendToServer(
                        new com.sakurarina.sakuramemorial.network.ToggleMultiblockCustomModelPayload(menu.containerId));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, tx, topPos + tabReserveY(), sz, sz) && reservePopup != null) {
                reservePopup.toggle(menu.getMinReservedAe());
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
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
