package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.network.ConfigurePermafrostPantheonPowerPayload;
import com.sakurarina.sakuramemorial.network.SyncPermafrostPantheonGuiPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.math.BigInteger;
import java.util.List;

/**
 * Redrawn Frosted Glacier-Crystal telemetry GUI for the <b>Permafrost Pantheon Core</b> ({@code 296×236}).
 * Backed by {@code textures/gui/multiblock/permafrost_pantheon_core.png} with 3 dedicated non-overlapping
 * Speed/Parallel/Thread pillar cards, glossy glacier energy gauge, and 5-row task monitor with hover tooltips.
 */
public class PermafrostPantheonControllerScreen extends AbstractContainerScreen<PermafrostPantheonControllerMenu> {

    private static final int TEXT_DARK = 0xFF162C47;
    private static final int ROW_EVEN = 0xFF132742;
    private static final int ROW_ODD = 0xFF0F2036;

    private static final int BODY_X = 8;
    private static final int BODY_W = 280;

    private static final int STATUS_Y = 20;
    private static final int ENERGY_Y = 80;
    private static final int ENERGY_BAR_X = BODY_X + 6;
    private static final int ENERGY_BAR_Y = ENERGY_Y + 16;
    private static final int ENERGY_BAR_W = BODY_W - 12;
    private static final int ENERGY_BAR_H = 13;

    private static final int ROW_H = 17;

    private static boolean isByproductEnabled() {
        return com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductDevotionAmount() > 0L;
    }

    private static int energyWellH() {
        return isByproductEnabled() ? 46 : 34;
    }

    private static int listY() {
        return ENERGY_Y + energyWellH() + 4;
    }

    private static int listTopY() {
        return listY() + 16;
    }

    // Unified left sidebar order: ? [if loaded] -> GUI Length -> VFX -> Custom 3D Model -> Reserve Energy
    private static final int TAB_HELP_Y = 4;
    public static final int WING_H = 116;

    private int tabLenY() { return GuideMeBridge.isLoaded() ? 26 : 4; }
    private int tabVfxY() { return tabLenY() + 22; }
    private int tabModelY() { return tabVfxY() + 22; }
    private int tabReserveY() { return tabModelY() + 22; }
    public int getWingHeight() { return GuideMeBridge.isLoaded() ? 116 : 94; }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.client.renderer.Rect2i getReservePopupRect() {
        return reservePopup != null ? reservePopup.getBoundsRect() : null;
    }

    public net.minecraft.client.renderer.Rect2i getJeiClickArea() {
        return new net.minecraft.client.renderer.Rect2i(BODY_X + 4, listY() + 2, 130, 12);
    }

    private ReserveEnergyPopup reservePopup;
    private int scrollOffset = 0;
    private int visibleRows = 5;
    private int listH = 110;
    private boolean draggingScrollbar = false;

    public PermafrostPantheonControllerScreen(
            PermafrostPantheonControllerMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = PermafrostPantheonControllerMenu.GUI_WIDTH;
        this.imageHeight = PermafrostPantheonControllerMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 6;
    }

    private int getTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private void applyLengthLayout() {
        int ly = listY();
        this.visibleRows = GuiLengthMode.get().computeRows(3, 3, 5, 8, 14, this.height, ly + 24, ROW_H + 1);
        this.listH = 20 + this.visibleRows * (ROW_H + 1);
        this.imageHeight = ly + this.listH + 8;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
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
        applyLengthLayout();
        if (reservePopup == null) {
            var t = MultiblockGuiDraw.Theme.PERMAFROST;
            reservePopup = new ReserveEnergyPopup(
                    t.borderDark(), t.panelBgBot(), t.panelHi(), t.panelSh(), TEXT_DARK, t.accent(),
                    val -> PacketDistributor.sendToServer(new ConfigurePermafrostPantheonPowerPayload(
                            menu.containerId,
                            ConfigurePermafrostPantheonPowerPayload.ACTION_SET_MIN_RESERVED_AE,
                            val.toString()
                    ))
            );
        }
        int px = leftPos - SakuraMachineScreen.LEFT_WING_W - ReserveEnergyPopup.PANEL_W - 2;
        int py = topPos + tabReserveY();
        addRenderableWidget(reservePopup.createEditBox(font, px, py, menu.getMinReservedAe()));
        reservePopup.positionClamped(px, py, this.width, this.height, leftPos + imageWidth + 2);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.PERMAFROST;
        int ly = listY();
        int lTop = listTopY();
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);
        MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 16, imageWidth, theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + STATUS_Y, BODY_W, 56, theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + ENERGY_Y, BODY_W, energyWellH(), theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + BODY_X, topPos + ly, BODY_W, listH, theme);
        g.fill(leftPos + 280, topPos + lTop, leftPos + 285, topPos + ly + listH - 4, 0xFF070F1A);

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
        ReserveEnergyPopup.drawVfxIcon(g, tx, vfxY, menu.isShowVfx(), 0xFF28B8E8);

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

        renderStatusAndTiers(g);
        renderEnergySection(g);
        renderTaskListSection(g, mouseX, mouseY);
        if (reservePopup != null) {
            reservePopup.render(g, font, mouseX, mouseY, menu.getMinReservedAe());
        }
    }

    private void renderStatusAndTiers(GuiGraphics g) {
        int x = leftPos + BODY_X;
        int y = topPos + STATUS_Y;

        boolean formed = menu.isFormed();
        boolean online = menu.isOnline();

        String netStr = Component.translatable(online
                ? "gui.sakuramemorial.spire.net.online"
                : "gui.sakuramemorial.spire.net.offline").getString();
        int netW = Math.round(font.width(netStr) * 0.72F) + 12;

        String formStr = Component.translatable(formed
                ? "gui.sakuramemorial.pantheon.status.formed"
                : "gui.sakuramemorial.pantheon.status.unformed").getString();
        int maxFormPx = Math.max(48, Math.round((BODY_W - 26 - netW) / 0.72F));
        MultiblockGuiDraw.drawStatusPill(g, font, x + 5, y + 3, 12,
                MultiblockGuiDraw.truncPx(font, formStr, maxFormPx),
                formed ? 0xFF3E9470 : 0xFF943E52,
                formed ? 0xFF102E26 : 0xFF33141E,
                formed ? 0xFF72FFB4 : 0xFFFF7A8A,
                formed ? 0xFFA6FFD0 : 0xFFFFB2BC, 0.72F);

        MultiblockGuiDraw.drawStatusPill(g, font, x + BODY_W - 5 - netW, y + 3, 12, netStr,
                online ? 0xFF3E84AD : 0xFF4F5D73,
                online ? 0xFF10263B : 0xFF192230,
                online ? 0xFF72F2FF : 0xFF6B7B94,
                online ? 0xFFB8FAFF : 0xFF9FB2C9, 0.72F);

        if (!formed) {
            String msg = menu.getFailureMessage().isEmpty()
                    ? Component.translatable("gui.sakuramemorial.pantheon.unformed_hint").getString()
                    : menu.getFailureMessage();
            var lines = font.split(Component.literal(msg), Math.round((BODY_W - 14) / 0.78F));
            g.pose().pushPose();
            g.pose().scale(0.78F, 0.78F, 1.0F);
            for (int i = 0; i < Math.min(3, lines.size()); i++) {
                g.drawString(font, lines.get(i), Math.round((x + 7) / 0.78F), Math.round((y + 20 + i * 10) / 0.78F), 0xFFFFA6B4, false);
            }
            g.pose().popPose();
            return;
        }

        // 3 Dedicated Non-Overlapping Tier Pillar Cards (Speed / Parallel / Threads)
        PermafrostPantheonTier spd = menu.getSpeedTier();
        PermafrostPantheonTier par = menu.getParallelTier();
        PermafrostPantheonTier thr = menu.getThreadTier();

        drawTierPillarCard(g, x + 5, y + 18, 88, 24,
                Component.translatable("jei.sakuramemorial.multiblocks.lbl.speed").getString()
                        + ": " + Component.translatable(spd.translationKey()).getString(),
                spd.formatSpeedDisplay(), tierColor(spd));

        drawTierPillarCard(g, x + 96, y + 18, 88, 24,
                Component.translatable("jei.sakuramemorial.multiblocks.lbl.parallel").getString()
                        + ": " + Component.translatable(par.translationKey()).getString(),
                par.formatParallelDisplay(), tierColor(par));

        drawTierPillarCard(g, x + 187, y + 18, 88, 24,
                Component.translatable("jei.sakuramemorial.multiblocks.lbl.thread").getString()
                        + ": " + Component.translatable(thr.translationKey()).getString(),
                menu.getActiveThreadCount() + " / " + menu.getMaxThreadsStr(), tierColor(thr));

        PermafrostPantheonTier overall = menu.getOverallTier();
        String tierBadge = menu.isFullGenesis()
                ? Component.translatable("gui.sakuramemorial.pantheon.gui.tier_full_genesis",
                        Component.translatable(overall.translationKey())).getString()
                : (menu.isFullFathomless()
                        ? Component.translatable("gui.sakuramemorial.pantheon.gui.tier_full_fathomless",
                                Component.translatable(overall.translationKey())).getString()
                        : Component.translatable("gui.sakuramemorial.pantheon.gui.tier_overall",
                                Component.translatable(overall.translationKey())).getString());
        int badgeColor = menu.isFullGenesis() ? 0xFFFFDC66 : (menu.isFullFathomless() ? 0xFFEEA8FF : 0xFFA6ECFF);
        int badgeW = Math.round(font.width(tierBadge) * 0.70F);
        MultiblockGuiDraw.drawScaled(g, font, tierBadge, x + BODY_W - 6 - badgeW, y + 45, 0.70F, badgeColor, true);

        String unitsStr = Component.translatable("gui.sakuramemorial.pantheon.stat.units",
                menu.getPatternUnitCount(), menu.getTotalPatternSlots(),
                menu.getModuleUnitCount()).getString();
        int maxUnitsPx = Math.max(40, BODY_W - 18 - badgeW);
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, unitsStr, Math.round(maxUnitsPx / 0.72F)),
                x + 6, y + 45, 0.72F, 0xFFC2E8FF, false);
    }

    private void drawTierPillarCard(GuiGraphics g, int x, int y, int w, int h, String label, String value, int accent) {
        g.fill(x, y, x + w, y + h, 0xFF284D75);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF152D4A, 0xFF0F2138);
        g.fill(x + 1, y + 1, x + 3, y + h - 1, accent);
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, label, Math.round((w - 8) / 0.66F)),
                x + 6, y + 3, 0.66F, 0xFFAECAE6, false);
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, value, Math.round((w - 8) / 0.76F)),
                x + 6, y + 13, 0.76F, accent, true);
    }

    private void renderEnergySection(GuiGraphics g) {
        int x = leftPos + BODY_X;
        int y = topPos + ENERGY_Y;

        String reserveLabel = Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_label",
                AstralSpireEnergyFormat.format(menu.getMinReservedAe())).getString();
        String clippedRes = MultiblockGuiDraw.truncPx(font, reserveLabel, Math.round(135 / 0.72F));
        int rlw = Math.round(font.width(clippedRes) * 0.72F);
        MultiblockGuiDraw.drawScaled(g, font, clippedRes, x + BODY_W - 6 - rlw, y + 4, 0.72F, 0xFFFFEA88, false);

        String header = Component.translatable("gui.sakuramemorial.pantheon.energy.network_header").getString();
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, header, Math.max(40, Math.round((BODY_W - 18 - rlw) / 0.76F))),
                x + 6, y + 4, 0.76F, 0xFFA6ECFF, true);

        int bx = leftPos + ENERGY_BAR_X;
        int by = topPos + ENERGY_BAR_Y;
        BigInteger stored = menu.getNetworkEnergyStored();
        BigInteger max = menu.getNetworkEnergyMax();
        if (max.signum() > 0) {
            double ratio = AstralSpireEnergyFormat.ratio(stored, max);
            String txt = AstralSpireEnergyFormat.format(stored)
                    + " / " + AstralSpireEnergyFormat.format(max) + " AE ("
                    + AstralSpireEnergyFormat.formatPercent(stored, max) + ")";
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                    ratio, 0xFF335D8C, 0xFF0A1424, 0xFF8CF6FF, 0xFF2478E0, txt, 0.74F);
            if (menu.getMinReservedAe().signum() > 0) {
                MultiblockGuiDraw.drawReserveMarker(g, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                        AstralSpireEnergyFormat.ratio(menu.getMinReservedAe(), max));
            }
        } else {
            String noNet = Component.translatable("gui.sakuramemorial.pantheon.energy.no_network").getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, ENERGY_BAR_W, ENERGY_BAR_H,
                    0.0, 0xFF335D8C, 0xFF0A1424, 0xFF8CF6FF, 0xFF2478E0, noNet, 0.74F);
        }

        // Mortal Devotion byproduct progress bar (y=112..122, cleanly inside energyWellH=46)
        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductDevotionAmount();
        if (bpAmt > 0L) {
            int bpInt = Math.max(1, menu.getByproductCraftInterval());
            double bpRatio = Math.min(1.0, AstralSpireEnergyFormat.ratio(
                    menu.getByproductCraftAccum(), BigInteger.valueOf(bpInt)));
            String bpTxt = Component.translatable("gui.sakuramemorial.pantheon.jade.byproduct",
                    AstralSpireEnergyFormat.format(menu.getByproductCraftAccum()),
                    bpInt,
                    AstralSpireEnergyFormat.formatLong(bpAmt)).getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by + ENERGY_BAR_H + 3, ENERGY_BAR_W, 10,
                    bpRatio, 0xFF7D6234, 0xFF1A140A, 0xFFFFD86B, 0xFFB87E24, bpTxt, 0.64F);
        }
    }

    private void renderTaskListSection(GuiGraphics g, int mouseX, int mouseY) {
        int x = leftPos + BODY_X;
        int y = topPos + listY();

        List<SyncPermafrostPantheonGuiPayload.TaskEntry> tasks = menu.getActiveTasks();
        String titleStr = Component.translatable("gui.sakuramemorial.pantheon.tasks.header",
                menu.getActiveThreadCount(), menu.getMaxThreadsStr()).getString();
        MultiblockGuiDraw.drawScaled(g, font, titleStr, x + 6, y + 4, 0.78F, 0xFFA6ECFF, true);

        int listTop = topPos + listTopY();
        if (tasks.isEmpty()) {
            Component idle = Component.translatable("gui.sakuramemorial.pantheon.tasks.idle");
            g.pose().pushPose();
            g.pose().scale(0.78F, 0.78F, 1.0F);
            g.drawWordWrap(font, idle, Math.round((x + 12) / 0.78F), Math.round((listTop + 26) / 0.78F),
                    Math.round((BODY_W - 24) / 0.78F), 0xFF7B98B8);
            g.pose().popPose();
            return;
        }

        int maxScroll = Math.max(0, tasks.size() - visibleRows);
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);

        for (int row = 0; row < visibleRows; row++) {
            int idx = scrollOffset + row;
            if (idx >= tasks.size()) break;
            SyncPermafrostPantheonGuiPayload.TaskEntry task = tasks.get(idx);
            int ry = listTop + row * (ROW_H + 1);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, BODY_W - 14, ROW_H);
            g.fill(x + 4, ry, x + BODY_W - 10, ry + ROW_H, hov ? 0xFF1B365C : (row % 2 == 0 ? ROW_EVEN : ROW_ODD));

            float frac = task.totalTicks() > 0 ? Mth.clamp((float) task.progressTicks() / task.totalTicks(), 0.0F, 1.0F) : 1.0F;
            int barW = Math.round((BODY_W - 14) * frac);
            int barColor = task.waitingOutput() ? 0xFFFF5A6E : (task.waitingPower() ? 0xFFFFC24D : 0xFF56D4FF);
            if (barW > 0) {
                g.fill(x + 4, ry + ROW_H - 2, x + 4 + barW, ry + ROW_H, barColor);
            }

            if (!task.displayIcon().isEmpty()) {
                appeng.api.stacks.GenericStack unwrapped = appeng.api.stacks.GenericStack.unwrapItemStack(task.displayIcon());
                if (unwrapped != null && unwrapped.what() != null && minecraft != null) {
                    appeng.api.client.AEKeyRendering.drawInGui(minecraft, g, x + 6, ry, unwrapped.what());
                } else {
                    g.renderFakeItem(task.displayIcon(), x + 6, ry);
                }
            }

            String statusTxt;
            int statusColor;
            if (task.waitingOutput()) {
                statusTxt = Component.translatable(task.fromPattern()
                        ? "gui.sakuramemorial.pantheon.tasks.blocked_ae"
                        : "gui.sakuramemorial.pantheon.tasks.blocked_io").getString();
                statusColor = 0xFFFF828C;
            } else if (task.waitingPower()) {
                statusTxt = Component.translatable("gui.sakuramemorial.pantheon.tasks.waiting_power").getString();
                statusColor = 0xFFFFD866;
            } else {
                String srcTag = task.fromPattern() ? "[AE]" : "[I/O]";
                statusTxt = srcTag + " " + Math.round(frac * 100.0F) + "%";
                statusColor = 0xFF9EE8FF;
            }
            int stW = Math.round(font.width(statusTxt) * 0.72F);
            MultiblockGuiDraw.drawScaled(g, font, statusTxt, x + BODY_W - 14 - stW, ry + 5, 0.72F, statusColor, true);

            String label = task.displayName() + " ×" + task.parallelCountStr();
            int maxNamePx = Math.max(40, Math.round(((x + BODY_W - 20 - stW) - (x + 25)) / 0.74F));
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, label, maxNamePx),
                    x + 25, ry + 4, 0.74F, 0xFFEAF7FF, false);
        }

        MultiblockGuiDraw.drawScrollbar(g, leftPos + 280, listTop, visibleRows * (ROW_H + 1) - 1,
                tasks.size(), visibleRows, scrollOffset, 0xFF070F1A, 0xFF8CF6FF, 0xFF3E9EE8);
    }

    private void scrollFromMouseY(double mouseY) {
        int maxScroll = Math.max(0, menu.getActiveTasks().size() - visibleRows);
        if (maxScroll <= 0) { scrollOffset = 0; return; }
        int barH = Math.max(1, visibleRows * (ROW_H + 1) - 1);
        double frac = Mth.clamp((mouseY - (topPos + listTopY())) / (double) barH, 0.0, 1.0);
        scrollOffset = Mth.clamp((int) Math.round(frac * maxScroll), 0, maxScroll);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/permafrost_pantheon.md");
                }
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabVfxY(), sz, sz)) {
                PacketDistributor.sendToServer(new ConfigurePermafrostPantheonPowerPayload(
                        menu.containerId, ConfigurePermafrostPantheonPowerPayload.ACTION_TOGGLE_VFX, ""));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabModelY(), sz, sz)) {
                PacketDistributor.sendToServer(
                        new com.sakurarina.sakuramemorial.network.ToggleMultiblockCustomModelPayload(menu.containerId));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + tabReserveY(), sz, sz) && reservePopup != null) {
                reservePopup.toggle(menu.getMinReservedAe());
                return true;
            }
            if (menu.getActiveTasks().size() > visibleRows
                    && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 278, topPos + listTopY(), 8, visibleRows * (ROW_H + 1))) {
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
        if (reservePopup != null && reservePopup.contains(mouseX, mouseY)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, menu.getActiveTasks().size() - visibleRows);
        if (maxScroll > 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BODY_X, topPos + listY(), BODY_W, listH)) {
            scrollOffset = Mth.clamp(scrollOffset - (scrollY > 0 ? 1 : -1), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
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
                            .withStyle(menu.isShowVfx() ? ChatFormatting.AQUA : ChatFormatting.GRAY),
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
        // Tier Pillar Cards tooltips
        if (menu.isFormed()) {
            int sx = leftPos + BODY_X;
            int sy = topPos + STATUS_Y + 18;
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, sx + 5, sy, 88, 24)) {
                var spd = menu.getSpeedTier();
                g.renderComponentTooltip(font, List.of(
                        Component.translatable("jei.sakuramemorial.multiblocks.lbl.speed").withStyle(ChatFormatting.AQUA),
                        Component.translatable(spd.translationKey()).append(" — " + spd.formatSpeedDisplay()).withStyle(ChatFormatting.WHITE)
                ), mouseX, mouseY);
                return;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, sx + 96, sy, 88, 24)) {
                var par = menu.getParallelTier();
                g.renderComponentTooltip(font, List.of(
                        Component.translatable("jei.sakuramemorial.multiblocks.lbl.parallel").withStyle(ChatFormatting.AQUA),
                        Component.translatable(par.translationKey()).append(" — " + par.formatParallelDisplay()).withStyle(ChatFormatting.WHITE)
                ), mouseX, mouseY);
                return;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, sx + 187, sy, 88, 24)) {
                var thr = menu.getThreadTier();
                g.renderComponentTooltip(font, List.of(
                        Component.translatable("jei.sakuramemorial.multiblocks.lbl.thread").withStyle(ChatFormatting.AQUA),
                        Component.translatable(thr.translationKey())
                                .append(" — " + menu.getActiveThreadCount() + " / " + menu.getMaxThreadsStr()).withStyle(ChatFormatting.WHITE)
                ), mouseX, mouseY);
                return;
            }
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.pantheon.energy.bar_tip",
                            AstralSpireEnergyFormat.format(menu.getNetworkEnergyStored()),
                            AstralSpireEnergyFormat.format(menu.getNetworkEnergyMax())).withStyle(ChatFormatting.AQUA),
                    Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_tip",
                            AstralSpireEnergyFormat.format(menu.getMinReservedAe())).withStyle(ChatFormatting.YELLOW),
                    Component.literal(menu.getNetworkEnergyStored() + " / " + menu.getNetworkEnergyMax() + " AE")
                            .withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }

        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductDevotionAmount();
        if (bpAmt > 0L && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y + ENERGY_BAR_H + 3, ENERGY_BAR_W, 10)) {
            int bpInt = Math.max(1, menu.getByproductCraftInterval());
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.pantheon.jade.byproduct",
                            AstralSpireEnergyFormat.format(menu.getByproductCraftAccum()),
                            bpInt,
                            AstralSpireEnergyFormat.formatLong(bpAmt))
                            .withStyle(ChatFormatting.GOLD)
            ), mouseX, mouseY);
            return;
        }

        // Task row hover tooltip (enriched with source & status)
        var tasks = menu.getActiveTasks();
        int x = leftPos + BODY_X;
        int listTop = topPos + listTopY();
        for (int row = 0; row < visibleRows; row++) {
            int idx = scrollOffset + row;
            if (idx >= tasks.size()) break;
            int ry = listTop + row * (ROW_H + 1);
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, BODY_W - 14, ROW_H)) {
                var t = tasks.get(idx);
                java.util.List<Component> lines = new java.util.ArrayList<>();
                lines.add(Component.literal(t.displayName()).withStyle(ChatFormatting.AQUA));
                lines.add(Component.literal((t.fromPattern() ? "[AE] " : "[I/O] ") + "×" + t.parallelCountStr()
                        + "  (" + t.progressTicks() + " / " + t.totalTicks() + " t)").withStyle(ChatFormatting.GRAY));
                if (t.waitingOutput()) {
                    lines.add(Component.translatable(t.fromPattern()
                            ? "gui.sakuramemorial.pantheon.tasks.blocked_ae"
                            : "gui.sakuramemorial.pantheon.tasks.blocked_io").withStyle(ChatFormatting.RED));
                } else if (t.waitingPower()) {
                    lines.add(Component.translatable("gui.sakuramemorial.pantheon.tasks.waiting_power").withStyle(ChatFormatting.GOLD));
                }
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
    }

    private static int tierColor(PermafrostPantheonTier tier) {
        return switch (tier) {
            case SAKURA -> 0xFFFF9AD0;
            case GLACIAL -> 0xFF7CEBFF;
            case ASTRAL -> 0xFFFFE066;
            case MEMORIAL -> 0xFFDA8CFF;
            case MIRACLE -> 0xFF94FFF0;
            case FATHOMLESS -> 0xFFC8A6FF;
            case GENESIS -> 0xFFFFEA8A;
            default -> 0xFFB8CCE0;
        };
    }
}
