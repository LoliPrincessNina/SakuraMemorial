package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandCoreMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.network.ControlSakuraWonderlandPayload;
import com.sakurarina.sakuramemorial.network.SyncSakuraWonderlandGuiPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;
import java.util.List;
import java.util.Locale;

/**
 * Redrawn Blossom Sakura-Pink management GUI for the <b>Sakura Wonderland Core</b> ({@code 296×262}).
 * Backed by {@code textures/gui/multiblock/sakura_wonderland_core.png} with 3 dedicated non-overlapping
 * tier pills, glossy energy &amp; byproduct progress bars, an isolated Quick-Deposit Pattern Shrine, and
 * hover tooltips on active assembly jobs.
 */
public class SakuraWonderlandCoreScreen extends AbstractContainerScreen<SakuraWonderlandCoreMenu> {

    private static final int TEXT_DARK = 0xFF362130;
    private static final int ROW_EVEN = 0xFF331F2E;
    private static final int ROW_ODD = 0xFF2A1826;

    private static final int BODY_X = 8;
    private static final int BODY_W = 280;

    private static final int STATUS_Y = 19;
    private static final int MID_Y = 64;
    private static final int MID_LEFT_W = 228;
    private static final int ENERGY_BAR_X = BODY_X + 6;
    private static final int ENERGY_BAR_Y = MID_Y + 4;
    private static final int ENERGY_BAR_W = MID_LEFT_W - 12; // 216
    private static final int ENERGY_BAR_H = 13;

    private static final int LIST_Y = 120;
    private static final int LIST_TOP_Y = LIST_Y + 14;
    private static final int ROW_H = 18;

    // Unified left sidebar order: ? [if loaded] -> GUI Length -> VFX -> Custom 3D Model -> Reserve -> Catalysis -> Clear Illegal -> Pattern Transfer
    private static final int TAB_HELP_Y = 4;
    public static final int WING_H = 182;

    private int tabLenY() { return GuideMeBridge.isLoaded() ? 26 : 4; }
    private int tabVfxY() { return tabLenY() + 22; }
    private int tabModelY() { return tabVfxY() + 22; }
    private int tabReserveY() { return tabModelY() + 22; }
    private int tabCatY() { return tabReserveY() + 22; }
    private int tabClearY() { return tabCatY() + 22; }
    private int tabTransferY() { return tabClearY() + 22; }
    public int getWingHeight() { return GuideMeBridge.isLoaded() ? 182 : 160; }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.client.renderer.Rect2i getReservePopupRect() {
        if (transferPopupOpen) {
            return new net.minecraft.client.renderer.Rect2i(transferPopupX, transferPopupY, TRANSFER_PANEL_W, TRANSFER_PANEL_H);
        }
        return reservePopup != null ? reservePopup.getBoundsRect() : null;
    }

    private static final int TRANSFER_PANEL_W = 152;
    private static final int TRANSFER_PANEL_H = 82;
    private boolean transferPopupOpen = false;
    private int transferPopupX;
    private int transferPopupY;
    private net.minecraft.client.gui.components.EditBox transferWhitelistBox;
    private net.minecraft.client.gui.components.EditBox transferRateBox;

    private ReserveEnergyPopup reservePopup;
    private int scrollOffset = 0;
    private int visibleRows = 2;
    private int listH = 54;
    private int playerInvY = SakuraWonderlandCoreMenu.PLAYER_INV_Y;
    private boolean draggingScrollbar = false;

    public SakuraWonderlandCoreScreen(
            SakuraWonderlandCoreMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = SakuraWonderlandCoreMenu.GUI_WIDTH;
        this.imageHeight = SakuraWonderlandCoreMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 6;
        this.inventoryLabelX = SakuraWonderlandCoreMenu.PLAYER_INV_X;
        this.inventoryLabelY = SakuraWonderlandCoreMenu.PLAYER_INV_Y - 10;
    }

    private int getTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private void applyLengthLayout() {
        this.visibleRows = GuiLengthMode.get().computeRows(1, 1, 2, 4, 8, this.height, 224, ROW_H + 1);
        this.listH = 16 + this.visibleRows * (ROW_H + 1);
        this.playerInvY = LIST_Y + this.listH + 11;
        this.imageHeight = this.playerInvY + 77;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.inventoryLabelY = this.playerInvY - 10;

        // Reposition player inventory slots (indices 1..36; index 0 is the deposit slot)
        int invStart = menu.slots.size() - 36;
        if (invStart >= 0) {
            int invX = SakuraWonderlandCoreMenu.PLAYER_INV_X;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    MultiblockGuiDraw.setSlotPos(menu.slots.get(invStart + r * 9 + c), invX + c * 18, this.playerInvY + r * 18);
                }
            }
            for (int c = 0; c < 9; c++) {
                MultiblockGuiDraw.setSlotPos(menu.slots.get(invStart + 27 + c), invX + c * 18, this.playerInvY + 58);
            }
        }
        if (reservePopup != null) {
            reservePopup.positionClamped(
                    leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2,
                    topPos + tabReserveY(),
                    this.width, this.height,
                    leftPos + imageWidth + 2
            );
        }
        repositionTransferPopup();
    }

    private void repositionTransferPopup() {
        int prefX = leftPos - SakuraMachineScreen.LEFT_WING_W - TRANSFER_PANEL_W - 2;
        if (prefX < 4) {
            prefX = Math.min(this.width - TRANSFER_PANEL_W - 4, leftPos + imageWidth + 2);
        }
        transferPopupX = Mth.clamp(prefX, 4, Math.max(4, this.width - TRANSFER_PANEL_W - 4));
        transferPopupY = Mth.clamp(topPos + tabTransferY() - 24, 4, Math.max(4, this.height - TRANSFER_PANEL_H - 4));
        if (transferWhitelistBox != null) {
            transferWhitelistBox.setX(transferPopupX + 6);
            transferWhitelistBox.setY(transferPopupY + 20);
        }
        if (transferRateBox != null) {
            transferRateBox.setX(transferPopupX + 86);
            transferRateBox.setY(transferPopupY + 39);
        }
    }

    private void setTransferPopupOpen(boolean open) {
        this.transferPopupOpen = open;
        if (open) {
            if (reservePopup != null && reservePopup.isOpen()) {
                reservePopup.toggle(menu.getMinReservedAe());
            }
            repositionTransferPopup();
            if (transferWhitelistBox != null) {
                transferWhitelistBox.setValue(menu.getTransferModWhitelist());
                transferWhitelistBox.setVisible(true);
                transferWhitelistBox.setEditable(true);
                transferWhitelistBox.setFocused(true);
            }
            if (transferRateBox != null) {
                transferRateBox.setValue(String.valueOf(menu.getTransferPatternsPerTick()));
                transferRateBox.setVisible(true);
                transferRateBox.setEditable(true);
                transferRateBox.setFocused(false);
            }
        } else {
            if (transferWhitelistBox != null) {
                transferWhitelistBox.setFocused(false);
                transferWhitelistBox.setVisible(false);
            }
            if (transferRateBox != null) {
                transferRateBox.setFocused(false);
                transferRateBox.setVisible(false);
            }
        }
    }

    private String buildTransferPayloadValue() {
        String rateStr = transferRateBox != null ? transferRateBox.getValue().trim() : String.valueOf(menu.getTransferPatternsPerTick());
        int rate = menu.getTransferPatternsPerTick();
        try {
            rate = Math.max(1, Math.min(
                    com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity.MAX_TRANSFER_PER_TICK,
                    Integer.parseInt(rateStr)));
        } catch (NumberFormatException ignored) {
        }
        String wl = transferWhitelistBox != null ? transferWhitelistBox.getValue() : menu.getTransferModWhitelist();
        return rate + "|" + wl;
    }

    @Override
    protected void init() {
        super.init();
        applyLengthLayout();
        if (reservePopup == null) {
            var t = MultiblockGuiDraw.Theme.WONDERLAND;
            reservePopup = new ReserveEnergyPopup(
                    t.borderDark(), t.panelBgBot(), t.panelHi(), t.panelSh(), TEXT_DARK, t.accent(),
                    val -> PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                            menu.containerId,
                            ControlSakuraWonderlandPayload.ACTION_SET_MIN_RESERVED_AE,
                            val.toString()
                    ))
            );
        }
        int px = leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2;
        int py = topPos + tabReserveY();
        addRenderableWidget(reservePopup.createEditBox(font, px, py, menu.getMinReservedAe()));
        reservePopup.positionClamped(px, py, this.width, this.height, leftPos + imageWidth + 2);

        repositionTransferPopup();
        transferWhitelistBox = new net.minecraft.client.gui.components.EditBox(
                font, transferPopupX + 6, transferPopupY + 20, TRANSFER_PANEL_W - 12, 14,
                Component.translatable("gui.sakuramemorial.wonderland.transfer.title"));
        transferWhitelistBox.setMaxLength(256);
        transferWhitelistBox.setValue(menu.getTransferModWhitelist());
        transferWhitelistBox.setVisible(transferPopupOpen);
        addRenderableWidget(transferWhitelistBox);

        transferRateBox = new net.minecraft.client.gui.components.EditBox(
                font, transferPopupX + 86, transferPopupY + 39, TRANSFER_PANEL_W - 92, 14,
                Component.translatable("gui.sakuramemorial.wonderland.transfer.rate_label"));
        transferRateBox.setMaxLength(5);
        transferRateBox.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        transferRateBox.setValue(String.valueOf(menu.getTransferPatternsPerTick()));
        transferRateBox.setVisible(transferPopupOpen);
        addRenderableWidget(transferRateBox);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.WONDERLAND;
        if (visibleRows == 2) {
            MultiblockGuiDraw.blitBackground(g, MultiblockGuiDraw.TEX_WONDERLAND_CORE, leftPos, topPos, imageWidth, imageHeight);
        } else {
            MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);
            MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 16, imageWidth, theme);
            MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + STATUS_Y, BODY_W, 41, theme);
            MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + MID_Y, MID_LEFT_W, 52, theme);
            // Quick-Deposit Pattern Shrine card
            g.fill(leftPos + 240, topPos + MID_Y, leftPos + 288, topPos + MID_Y + 52, 0xFF7A4B63);
            g.fillGradient(leftPos + 241, topPos + MID_Y + 1, leftPos + 287, topPos + MID_Y + 51, 0xFFD6B4C4, 0xFFC29CAD);
            g.fillGradient(leftPos + 241, topPos + MID_Y + 1, leftPos + 287, topPos + MID_Y + 13, 0xFF6B3C55, 0xFF4F2A3F);
            MultiblockGuiDraw.drawSlotRecess(g, leftPos + 255, topPos + 85, theme);
            // Dynamic tasks well
            MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + LIST_Y, BODY_W, listH, theme);
            g.fill(leftPos + 280, topPos + LIST_TOP_Y, leftPos + 285, topPos + LIST_Y + listH - 4, 0xFF170C15);
            // Divider placed cleanly above inventoryLabelY (no bisecting!)
            int divY = topPos + LIST_Y + listH + 2;
            g.fill(leftPos + 14, divY, leftPos + 282, divY + 1, theme.panelSh());
            g.fill(leftPos + 14, divY + 1, leftPos + 282, divY + 2, theme.panelHi());
            MultiblockGuiDraw.drawPlayerInventorySlots(g, leftPos + SakuraWonderlandCoreMenu.PLAYER_INV_X - 1, topPos + playerInvY - 1, theme);
        }

        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), theme);
        int tx = getTabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;

        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + TAB_HELP_Y, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + TAB_HELP_Y);
        }
        int lenY = topPos + tabLenY();
        GuiLengthMode.drawButton(g, tx, lenY, GuiLengthMode.isHit(mouseX, mouseY, tx, lenY), theme);

        int vfxY = topPos + tabVfxY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, vfxY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, vfxY, sz, sz), menu.isShowVfx(), theme);
        ReserveEnergyPopup.drawVfxIcon(g, tx, vfxY, menu.isShowVfx(), 0xFFFF66B8);

        int modelY = topPos + tabModelY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, modelY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, modelY, sz, sz), menu.isShowCustomModel(), theme);
        ReserveEnergyPopup.drawCustomModelIcon(g, tx, modelY, menu.isShowCustomModel(), 0xFFFF8CD4);

        int resY = topPos + tabReserveY();
        boolean resOpen = reservePopup != null && reservePopup.isOpen();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, resY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, resY, sz, sz),
                resOpen || menu.getMinReservedAe().signum() > 0, theme);
        ReserveEnergyPopup.drawEnergyIcon(g, tx, resY, menu.getMinReservedAe().signum() > 0 || resOpen);

        int catY = topPos + tabCatY();
        boolean catDisabled = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L;
        boolean catActiveBtn = !catDisabled && menu.isCatalysisEnabled();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, catY, sz,
                !catDisabled && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, catY, sz, sz), catActiveBtn, theme);
        ReserveEnergyPopup.drawCatalysisIcon(g, tx, catY, catActiveBtn);

        int clrY = topPos + tabClearY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, clrY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, clrY, sz, sz), menu.getIllegalPatternCount() > 0, theme);
        ReserveEnergyPopup.drawClearIcon(g, tx, clrY, menu.getIllegalPatternCount() > 0);

        int trY = topPos + tabTransferY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, trY, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, trY, sz, sz), transferPopupOpen, theme);
        // Simple inward arrow icon for Pattern Transfer
        int trCol = transferPopupOpen ? 0xFFFF77C8 : 0xFF4A253C;
        g.fill(tx + 5, trY + 8, tx + 11, trY + 10, trCol);
        g.fill(tx + 9, trY + 6, tx + 11, trY + 12, trCol);
        g.fill(tx + 11, trY + 7, tx + 12, trY + 11, trCol);
        g.fill(tx + 12, trY + 8, tx + 13, trY + 10, trCol);
        g.fill(tx + 13, trY + 5, tx + 14, trY + 13, trCol);

        renderStatusSection(g);
        renderMiddleBand(g);
        renderTaskList(g, mouseX, mouseY);
        if (reservePopup != null) {
            reservePopup.render(g, font, mouseX, mouseY, menu.getMinReservedAe());
        }
        if (transferPopupOpen) {
            renderTransferPopup(g, mouseX, mouseY);
        }
    }

    private void renderTransferPopup(GuiGraphics g, int mouseX, int mouseY) {
        var t = MultiblockGuiDraw.Theme.WONDERLAND;
        int px = transferPopupX;
        int py = transferPopupY;
        g.fill(px, py, px + TRANSFER_PANEL_W, py + TRANSFER_PANEL_H, t.borderDark());
        g.fill(px + 1, py + 1, px + TRANSFER_PANEL_W - 1, py + TRANSFER_PANEL_H - 1, t.panelBgBot());
        g.fill(px + 1, py + 1, px + TRANSFER_PANEL_W - 1, py + 2, t.panelHi());
        g.fill(px + 1, py + TRANSFER_PANEL_H - 2, px + TRANSFER_PANEL_W - 1, py + TRANSFER_PANEL_H - 1, t.panelSh());
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.wonderland.transfer.title").getString(),
                px + 6, py + 6, 0.76F, TEXT_DARK, false);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.wonderland.transfer.rate_label").getString(),
                px + 6, py + 43, 0.72F, TEXT_DARK, false);
        int bx = px + 6;
        int by = py + 61;
        int bw = TRANSFER_PANEL_W - 12;
        int bh = 15;
        boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, bx, by, bw, bh);
        MultiblockGuiDraw.drawLightButton(g, font, bx, by, bw, bh,
                Component.translatable("gui.sakuramemorial.wonderland.transfer.btn").getString(),
                hov, false, t.accent(), TEXT_DARK);
    }

    private void renderStatusSection(GuiGraphics g) {
        int x = leftPos + BODY_X;
        int y = topPos + STATUS_Y;

        boolean formed = menu.isFormed();
        boolean online = menu.isOnline();
        String formTxt = Component.translatable(formed
                ? "gui.sakuramemorial.wonderland.status.formed"
                : "gui.sakuramemorial.wonderland.status.unformed").getString();
        MultiblockGuiDraw.drawStatusPill(g, font, x + 5, y + 3, 11, formTxt,
                formed ? 0xFF569E5E : 0xFFA64660,
                formed ? 0xFF1A3320 : 0xFF381622,
                formed ? 0xFFB8FF78 : 0xFFFF88A4,
                formed ? 0xFFD6FFB0 : 0xFFFFB8C8, 0.70F);

        String netTxt = Component.translatable(online
                ? "gui.sakuramemorial.spire.net.online"
                : "gui.sakuramemorial.spire.net.offline").getString();
        int netW = Math.round(font.width(netTxt) * 0.70F) + 12;
        MultiblockGuiDraw.drawStatusPill(g, font, x + BODY_W - 5 - netW, y + 3, 11, netTxt,
                online ? 0xFFB05A8A : 0xFF695866,
                online ? 0xFF381A2C : 0xFF261C24,
                online ? 0xFFFFA8DC : 0xFF8C7E8A,
                online ? 0xFFFFD8F0 : 0xFFB5A8B2, 0.70F);

        if (!formed) {
            String msg = menu.getFailureMessage().isEmpty()
                    ? Component.translatable("gui.sakuramemorial.wonderland.unformed_hint").getString()
                    : menu.getFailureMessage();
            var lines = font.split(Component.literal(msg), Math.round((BODY_W - 14) / 0.74F));
            g.pose().pushPose();
            g.pose().scale(0.74F, 0.74F, 1.0F);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                g.drawString(font, lines.get(i), Math.round((x + 7) / 0.74F), Math.round((y + 17 + i * 9) / 0.74F), 0xFFFFA6BC, false);
            }
            g.pose().popPose();
            return;
        }

        // Patterns count dynamically bounded between form pill and net pill
        int formW = Math.round(font.width(formTxt) * 0.70F) + 12;
        int patLeft = x + 5 + formW + 4;
        int patAvail = Math.max(36, (x + BODY_W - 5 - netW - 4) - patLeft);
        String patStr = Component.translatable("gui.sakuramemorial.wonderland.stat.patterns",
                menu.getValidPatternCount(), menu.getTotalPatternCapacity(), menu.getPatternUnitCount()).getString();
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, patStr, Math.round(patAvail / 0.68F)),
                patLeft, y + 5, 0.68F, 0xFFE4FFBA, false);

        // 3 Non-Overlapping Tier Pills + Upload Badge
        boolean catActive = menu.isCatalysisActive();
        SakuraWonderlandTier spd = menu.getSpeedTier();
        SakuraWonderlandTier par = menu.getParallelTier();
        SakuraWonderlandTier thr = menu.getThreadTier();
        SakuraWonderlandTier effSpd = catActive ? spd.catalyzed() : spd;
        SakuraWonderlandTier effPar = catActive ? par.catalyzed() : par;
        SakuraWonderlandTier effThr = catActive ? thr.catalyzed() : thr;

        String spdVal = effSpd.formatSpeedDisplay() + (spd == SakuraWonderlandTier.FATHOMLESS ? "★" : "");
        String spdStr = Component.translatable("gui.sakuramemorial.wonderland.stat.speed",
                Component.translatable(effSpd.translationKey()), spdVal).getString();
        String parStr = Component.translatable("gui.sakuramemorial.wonderland.stat.parallel",
                effPar.formatParallelDisplay()).getString();
        String thrStr = Component.translatable("gui.sakuramemorial.wonderland.stat.thread",
                menu.getActiveThreadCount(), effThr.formatThreadsDisplay()).getString();

        int py = y + 18;
        drawTierPill(g, x + 5, py, 94, 18, spdStr, catActive && spd.canCatalyze() ? 0xFF88F2FF : tierColor(spd));
        drawTierPill(g, x + 102, py, 64, 18, parStr, catActive && par.canCatalyze() ? 0xFF88F2FF : tierColor(par));
        drawTierPill(g, x + 169, py, 56, 18, thrStr, catActive && thr.canCatalyze() ? 0xFF88F2FF : tierColor(thr));

        String uploadBadge = Component.translatable(menu.hasUploadUnit()
                ? "gui.sakuramemorial.wonderland.upload.on"
                : "gui.sakuramemorial.wonderland.upload.off").getString();
        drawTierPill(g, x + 228, py, 47, 18, uploadBadge, menu.hasUploadUnit() ? 0xFFFFB2E0 : 0xFF8C7E88);
    }

    private void drawTierPill(GuiGraphics g, int x, int y, int w, int h, String txt, int accent) {
        g.fill(x, y, x + w, y + h, 0xFF6E435B);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF331D2E, 0xFF271523);
        g.fill(x + 1, y + 1, x + 3, y + h - 1, accent);
        MultiblockGuiDraw.drawCenteredScaled(g, font,
                MultiblockGuiDraw.truncPx(font, txt, Math.round((w - 8) / 0.68F)),
                x + 3, y, w - 4, h, 0.68F, accent, true);
    }

    private void renderMiddleBand(GuiGraphics g) {
        int x = leftPos + BODY_X;
        int y = topPos + MID_Y;

        // 1. Network Energy Glossy Bar
        int bx = leftPos + ENERGY_BAR_X;
        int by = topPos + ENERGY_BAR_Y;
        BigInteger stored = menu.getNetworkEnergyStored();
        BigInteger max = menu.getNetworkEnergyMax();
        if (max.signum() > 0) {
            double ratio = AstralSpireEnergyFormat.ratio(stored, max);
            String txt = "AE " + AstralSpireEnergyFormat.format(stored) + " / " + AstralSpireEnergyFormat.format(max)
                    + (menu.getMinReservedAe().signum() > 0
                    ? ("  (≥" + AstralSpireEnergyFormat.format(menu.getMinReservedAe()) + ")") : "");
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                    ratio, 0xFF8F5977, 0xFF1A0F18, 0xFFFFA8DC, 0xFFC2528E, txt, 0.70F);
            if (menu.getMinReservedAe().signum() > 0) {
                MultiblockGuiDraw.drawReserveMarker(g, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                        AstralSpireEnergyFormat.ratio(menu.getMinReservedAe(), max));
            }
        } else {
            String noNet = Component.translatable("gui.sakuramemorial.pantheon.energy.no_network").getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                    0.0, 0xFF8F5977, 0xFF1A0F18, 0xFFFFA8DC, 0xFFC2528E, noNet, 0.70F);
        }

        // 2. Catalysis + Illegal Patterns status pills
        boolean catDisabled = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L;
        boolean catOn = !catDisabled && menu.isCatalysisEnabled();
        String catState = Component.translatable(catDisabled
                ? "gui.sakuramemorial.wonderland.catalysis.disabled"
                : (catOn
                ? "gui.sakuramemorial.wonderland.catalysis.on"
                : "gui.sakuramemorial.wonderland.catalysis.off")).getString();
        MultiblockGuiDraw.drawStatusPill(g, font, x + 6, y + 20, 12,
                MultiblockGuiDraw.truncPx(font, catState, Math.round(98 / 0.68F)),
                catOn ? 0xFF4CA8C8 : (catDisabled ? 0xFF44363F : 0xFF5D4655),
                catOn ? 0xFF162D3B : (catDisabled ? 0xFF1E141B : 0xFF281A24),
                catOn ? 0xFF88F2FF : (catDisabled ? 0xFF6E5E68 : 0xFF8A7A85),
                catOn ? 0xFFBFF8FF : (catDisabled ? 0xFF968590 : 0xFFC4B2BE), 0.68F);

        String illegalTxt = Component.translatable("gui.sakuramemorial.wonderland.clear_illegal",
                menu.getIllegalPatternCount()).getString();
        int illColor = menu.getIllegalPatternCount() > 0 ? 0xFFFF7A94 : 0xFFD4C2D0;
        MultiblockGuiDraw.drawStatusPill(g, font, x + 116, y + 20, 12,
                MultiblockGuiDraw.truncPx(font, illegalTxt, Math.round(98 / 0.68F)),
                menu.getIllegalPatternCount() > 0 ? 0xFFCC4A66 : 0xFF5D4655,
                menu.getIllegalPatternCount() > 0 ? 0xFF3B1520 : 0xFF281A24,
                illColor, illColor, 0.68F);

        // 3. Sakura Memorial Byproduct Progress Bar (hidden when configured amount <= 0)
        long bypAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductSakuraAmount();
        if (bypAmt > 0L) {
            int bypInterval = Math.max(1,
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductCraftInterval());
            double bypRatio = Math.min(1.0, (double) menu.getCraftAccumulator() / bypInterval);
            String byproductTxt = Component.translatable("gui.sakuramemorial.wonderland.jade.byproduct",
                    menu.getCraftAccumulator(),
                    bypInterval,
                    AstralSpireEnergyFormat.formatLong(bypAmt)).getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, x + 6, y + 35, ENERGY_BAR_W, 12,
                    bypRatio, 0xFF7D4B68, 0xFF1A0F18, 0xFFFFB2DE, 0xFF9C4B86, byproductTxt, 0.68F);
        }

        // 4. Quick-Deposit Pattern Shrine header & "+" prompt inside empty slot
        String depLbl = Component.translatable("gui.sakuramemorial.wonderland.deposit_short").getString();
        MultiblockGuiDraw.drawCenteredScaled(g, font, depLbl, leftPos + 241, topPos + 65, 46, 12, 0.72F, 0xFFFFE6F4, true);
        if (menu.getSlot(0).getItem().isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font, "+",
                    leftPos + SakuraWonderlandCoreMenu.DEPOSIT_SLOT_X + 5,
                    topPos + SakuraWonderlandCoreMenu.DEPOSIT_SLOT_Y + 4, 0.90F, 0xFF8B5D75, false);
        }
    }

    private void renderTaskList(GuiGraphics g, int mouseX, int mouseY) {
        int x = leftPos + BODY_X;
        int y = topPos + LIST_Y;

        List<SyncSakuraWonderlandGuiPayload.TaskEntry> tasks = menu.getActiveTasks();
        String header = Component.translatable("gui.sakuramemorial.wonderland.tasks.header",
                menu.getActiveThreadCount()).getString();
        MultiblockGuiDraw.drawScaled(g, font, header, x + 6, y + 3, 0.74F, 0xFFD8FF9E, true);
        if (menu.isTransferInProgress()) {
            int done = menu.getTransferDone();
            int total = Math.max(1, menu.getTransferTotal());
            String pct = String.format(Locale.ROOT, "%.2f", Math.min(100.0, done * 100.0 / total));
            String prog = Component.translatable("gui.sakuramemorial.wonderland.transfer.progress",
                    done, total, pct).getString();
            int pw = Math.round(font.width(prog) * 0.68F);
            MultiblockGuiDraw.drawScaled(g, font, prog, x + BODY_W - 6 - pw, y + 3, 0.68F, 0xFFFFB2E0, true);
        }

        int listTop = topPos + LIST_TOP_Y;
        if (tasks.isEmpty()) {
            Component idle = Component.translatable("gui.sakuramemorial.wonderland.tasks.idle");
            g.pose().pushPose();
            g.pose().scale(0.74F, 0.74F, 1.0F);
            g.drawWordWrap(font, idle, Math.round((x + 10) / 0.74F), Math.round((listTop + 10) / 0.74F),
                    Math.round((BODY_W - 20) / 0.74F), 0xFFB8A2B2);
            g.pose().popPose();
            return;
        }

        int maxScroll = Math.max(0, tasks.size() - visibleRows);
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);

        for (int row = 0; row < visibleRows; row++) {
            int idx = scrollOffset + row;
            if (idx >= tasks.size()) break;
            SyncSakuraWonderlandGuiPayload.TaskEntry task = tasks.get(idx);
            int ry = listTop + row * (ROW_H + 1);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, BODY_W - 14, ROW_H);
            g.fill(x + 4, ry, x + BODY_W - 10, ry + ROW_H, hov ? 0xFF42273C : (row % 2 == 0 ? ROW_EVEN : ROW_ODD));

            float frac = task.totalTicks() > 0
                    ? Mth.clamp((float) task.progressTicks() / task.totalTicks(), 0.0F, 1.0F) : 1.0F;
            int barW = Math.round((BODY_W - 14) * frac);
            int barColor = task.waitingOutput() ? 0xFFFF6688 : (task.catalyzed() ? 0xFF7CEEFF : 0xFFB8FF78);
            if (barW > 0) g.fill(x + 4, ry + ROW_H - 2, x + 4 + barW, ry + ROW_H, barColor);

            if (!task.displayIcon().isEmpty()) {
                appeng.api.stacks.GenericStack unwrapped = appeng.api.stacks.GenericStack.unwrapItemStack(task.displayIcon());
                if (unwrapped != null && unwrapped.what() != null && minecraft != null) {
                    appeng.api.client.AEKeyRendering.drawInGui(minecraft, g, x + 6, ry + 1, unwrapped.what());
                } else {
                    g.renderFakeItem(task.displayIcon(), x + 6, ry + 1);
                }
            }

            String rightTxt = task.waitingOutput()
                    ? Component.translatable("gui.sakuramemorial.pantheon.tasks.blocked_ae").getString()
                    : ((task.catalyzed() ? "❄ " : "") + Math.round(frac * 100.0F) + "%");
            int rw = Math.round(font.width(rightTxt) * 0.72F);
            MultiblockGuiDraw.drawScaled(g, font, rightTxt, x + BODY_W - 14 - rw, ry + 5, 0.72F,
                    task.waitingOutput() ? 0xFFFF7A94 : (task.catalyzed() ? 0xFF88F2FF : 0xFFD2FF9A), true);

            String label = task.displayName() + " ×" + task.parallelCountStr();
            int maxPx = Math.max(40, Math.round(((x + BODY_W - 20 - rw) - (x + 25)) / 0.74F));
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, label, maxPx),
                    x + 25, ry + 5, 0.74F, 0xFFFFF8FC, false);
        }

        MultiblockGuiDraw.drawScrollbar(g, leftPos + 280, listTop, visibleRows * (ROW_H + 1) - 1,
                tasks.size(), visibleRows, scrollOffset, 0xFF170C15, 0xFFFFA8DC, 0xFFD96EA4);
    }

    private void scrollFromMouseY(double mouseY) {
        int maxScroll = Math.max(0, menu.getActiveTasks().size() - visibleRows);
        if (maxScroll <= 0) { scrollOffset = 0; return; }
        int barH = Math.max(1, visibleRows * (ROW_H + 1) - 1);
        double frac = Mth.clamp((mouseY - (topPos + LIST_TOP_Y)) / (double) barH, 0.0, 1.0);
        scrollOffset = Mth.clamp((int) Math.round(frac * maxScroll), 0, maxScroll);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (transferPopupOpen) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, transferPopupX, transferPopupY, TRANSFER_PANEL_W, TRANSFER_PANEL_H)) {
                if (button == 0 && MultiblockGuiDraw.isInside(mouseX, mouseY,
                        transferPopupX + 6, transferPopupY + 61, TRANSFER_PANEL_W - 12, 15)) {
                    PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                            menu.containerId, ControlSakuraWonderlandPayload.ACTION_TRANSFER_PATTERNS,
                            buildTransferPayloadValue()));
                    setTransferPopupOpen(false);
                    return true;
                }
                return super.mouseClicked(mouseX, mouseY, button);
            } else if (!MultiblockGuiDraw.isInside(mouseX, mouseY, getTabX(), topPos + tabTransferY(),
                    SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_W)) {
                setTransferPopupOpen(false);
            }
        }
        if (reservePopup != null && reservePopup.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int tx = getTabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, topPos + tabLenY())) {
            GuiLengthMode.cycle(button == 1);
            applyLengthLayout();
            return true;
        }
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/sakura_wonderland.md");
                }
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabVfxY(), sz, sz)) {
                PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                        menu.containerId, ControlSakuraWonderlandPayload.ACTION_TOGGLE_VFX));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabModelY(), sz, sz)) {
                PacketDistributor.sendToServer(
                        new com.sakurarina.sakuramemorial.network.ToggleMultiblockCustomModelPayload(menu.containerId));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabReserveY(), sz, sz) && reservePopup != null) {
                setTransferPopupOpen(false);
                reservePopup.toggle(menu.getMinReservedAe());
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabTransferY(), sz, sz)) {
                setTransferPopupOpen(!transferPopupOpen);
                return true;
            }
            // Allow clicking EITHER sidebar icon OR middle-band Catalysis/Illegal pill shortcuts!
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabCatY(), sz, sz)
                    || MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 6, topPos + MID_Y + 20, 106, 12)) {
                if (com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L) {
                    return true;
                }
                PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                        menu.containerId, ControlSakuraWonderlandPayload.ACTION_TOGGLE_CATALYSIS));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabClearY(), sz, sz)
                    || MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 116, topPos + MID_Y + 20, 106, 12)) {
                PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                        menu.containerId, ControlSakuraWonderlandPayload.ACTION_CLEAR_ILLEGAL_PATTERNS));
                return true;
            }
            if (menu.getActiveTasks().size() > visibleRows
                    && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 278, topPos + LIST_TOP_Y, 8, visibleRows * (ROW_H + 1))) {
                draggingScrollbar = true;
                scrollFromMouseY(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScrollbar && button == 0) {
            scrollFromMouseY(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (transferPopupOpen && ((transferWhitelistBox != null && transferWhitelistBox.isFocused())
                || (transferRateBox != null && transferRateBox.isFocused()))) {
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                setTransferPopupOpen(false);
                return true;
            }
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) {
                PacketDistributor.sendToServer(new ControlSakuraWonderlandPayload(
                        menu.containerId, ControlSakuraWonderlandPayload.ACTION_TRANSFER_PATTERNS,
                        buildTransferPayloadValue()));
                setTransferPopupOpen(false);
                return true;
            }
            if (transferWhitelistBox != null && transferWhitelistBox.isFocused()
                    && transferWhitelistBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            if (transferRateBox != null && transferRateBox.isFocused()
                    && transferRateBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            return true;
        }
        if (reservePopup != null && reservePopup.isOpen() && reservePopup.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight())) {
            return false;
        }
        if (transferPopupOpen && MultiblockGuiDraw.isInside(mouseX, mouseY,
                transferPopupX, transferPopupY, TRANSFER_PANEL_W, TRANSFER_PANEL_H)) {
            return false;
        }
        if (reservePopup != null && reservePopup.contains(mouseX, mouseY)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, menu.getActiveTasks().size() - visibleRows);
        if (maxScroll > 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X, topPos + LIST_Y, BODY_W, listH)) {
            scrollOffset = Mth.clamp(scrollOffset - (scrollY > 0 ? 1 : -1), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, TEXT_DARK, false);
        MultiblockGuiDraw.drawScaled(g, font, playerInventoryTitle.getString(),
                inventoryLabelX, playerInvY - 7, 0.72F, TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        renderCustomTooltips(g, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getTabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + TAB_HELP_Y, sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (GuiLengthMode.isHit(mouseX, mouseY, tx, topPos + tabLenY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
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
                    Component.translatable("gui.sakuramemorial.wonderland.reserve_short",
                            AstralSpireEnergyFormat.format(menu.getMinReservedAe())).withStyle(ChatFormatting.YELLOW),
                    Component.translatable("gui.sakuramemorial.reserve.hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabCatY(), sz, sz)
                || MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 6, topPos + MID_Y + 20, 106, 12)) {
            if (com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L) {
                g.renderComponentTooltip(font, List.of(
                        Component.translatable("gui.sakuramemorial.wonderland.catalysis.disabled").withStyle(ChatFormatting.RED),
                        Component.translatable("gui.sakuramemorial.wonderland.catalysis.disabled_tip").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
                return;
            }
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.wonderland.catalysis.tip_1").withStyle(ChatFormatting.AQUA),
                    Component.translatable("gui.sakuramemorial.wonderland.catalysis.tip_2",
                            String.format(Locale.ROOT, "%,d", menu.getWeepingRimeStored())).withStyle(ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.wonderland.catalysis.tip_3").withStyle(ChatFormatting.LIGHT_PURPLE)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabClearY(), sz, sz)
                || MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 116, topPos + MID_Y + 20, 106, 12)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.wonderland.clear_illegal.tip_1").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.wonderland.clear_illegal.tip_2").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabTransferY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.wonderland.transfer.tip_1").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.wonderland.transfer.tip_2").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        // Upload badge tooltip
        if (menu.isFormed() && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 228, topPos + STATUS_Y + 18, 47, 18)) {
            g.renderTooltip(font, Component.translatable(menu.hasUploadUnit()
                    ? "gui.sakuramemorial.wonderland.upload.on"
                    : "gui.sakuramemorial.wonderland.upload.off")
                    .withStyle(menu.hasUploadUnit() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.pantheon.energy.bar_tip",
                            AstralSpireEnergyFormat.format(menu.getNetworkEnergyStored()),
                            AstralSpireEnergyFormat.format(menu.getNetworkEnergyMax())).withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_tip",
                            AstralSpireEnergyFormat.format(menu.getMinReservedAe())).withStyle(ChatFormatting.YELLOW)
            ), mouseX, mouseY);
            return;
        }
        long bypAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductSakuraAmount();
        if (bypAmt > 0L && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X + 6, topPos + MID_Y + 35, ENERGY_BAR_W, 12)) {
            int bypInterval = Math.max(1,
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductCraftInterval());
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.wonderland.jade.byproduct",
                            menu.getCraftAccumulator(),
                            bypInterval,
                            AstralSpireEnergyFormat.formatLong(bypAmt)).withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.wonderland.byproduct.total",
                            String.format(Locale.ROOT, "%,d", menu.getTotalSakuraProduced())).withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY,
                leftPos + SakuraWonderlandCoreMenu.DEPOSIT_SLOT_X - 1,
                topPos + SakuraWonderlandCoreMenu.DEPOSIT_SLOT_Y - 1, 18, 18)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.wonderland.deposit.tip_1").withStyle(ChatFormatting.GREEN),
                    Component.translatable("gui.sakuramemorial.wonderland.deposit.tip_2").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }

        // Hover tooltip on active assembly tasks
        var tasks = menu.getActiveTasks();
        int x = leftPos + BODY_X;
        int listTop = topPos + LIST_TOP_Y;
        for (int row = 0; row < visibleRows; row++) {
            int idx = scrollOffset + row;
            if (idx >= tasks.size()) break;
            int ry = listTop + row * (ROW_H + 1);
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, BODY_W - 14, ROW_H)) {
                var t = tasks.get(idx);
                java.util.List<Component> lines = new java.util.ArrayList<>();
                lines.add(Component.literal(t.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
                lines.add(Component.literal("×" + t.parallelCountStr() + "  (" + t.progressTicks() + " / " + t.totalTicks() + " t)")
                        .withStyle(t.catalyzed() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
                if (t.catalyzed()) {
                    lines.add(Component.translatable("gui.sakuramemorial.wonderland.catalysis.on").withStyle(ChatFormatting.AQUA));
                }
                if (t.waitingOutput()) {
                    lines.add(Component.translatable("gui.sakuramemorial.pantheon.tasks.blocked_ae").withStyle(ChatFormatting.RED));
                }
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
    }

    private static int tierColor(SakuraWonderlandTier tier) {
        return switch (tier) {
            case SAKURA -> 0xFFFFA4DC;
            case GLACIAL -> 0xFF7CEEFF;
            case ASTRAL -> 0xFFFFE470;
            case MEMORIAL -> 0xFFE296FF;
            case MIRACLE -> 0xFFA6FFF2;
            case FATHOMLESS -> 0xFFD4B2FF;
            case GENESIS -> 0xFFFFEA8A;
            default -> 0xFFD6EBC2;
        };
    }
}
