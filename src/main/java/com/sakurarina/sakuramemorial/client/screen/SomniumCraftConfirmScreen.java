package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SomniumCraftConfirmMenu;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.network.SomniumCraftingPayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Redrawn adaptive {@code 356×286} <b>Somnium Planisphere Confirm-Order GUI</b>.
 * Preserves search &amp; quantity drafts across resizes, supports debounced live search,
 * interactive clickable/draggable scrollbars, full AEKey target/row icon rendering,
 * disabled-state tooltips, and compact GuideME-aware left sidebar wing.
 */
public class SomniumCraftConfirmScreen extends AbstractContainerScreen<SomniumCraftConfirmMenu> {

    private static final int TEXT_DARK = 0xFF311942;
    private static final int ROW_EVEN = 0xFF25163F;
    private static final int ROW_ODD = 0xFF1E1233;
    private static final int ROW_MISSING = 0xFF471A30;

    private static final int REPORT_X = 8;
    private static final int REPORT_Y = 36;
    private static final int REPORT_W = 232;
    private static final int REPORT_ROW_H = 20;
    private static final int REPORT_COLS = 2;
    private static final int REPORT_CELL_W = 107;
    private static final int REPORT_CELL_GAP = 4;

    private static final int CYCLE_X = 244;
    private static final int CYCLE_Y = 36;
    private static final int CYCLE_W = 104;
    private static final int CYCLE_CARD_H = 44;

    private static final int SEARCH_Y = 19;
    private static final int AMOUNT_WELL_H = 48;
    private static final long[] QTY_STEPS = {1L, 10L, 16L, 32L, 64L, 100L, 1000L};
    private static final String[] QTY_ITEM_LABELS = {"1", "10", "16", "32", "64", "100", "1000"};
    private static final String[] QTY_FLUID_LABELS = {"1B", "10B", "16B", "32B", "64B", "100B", "1000B"};
    public static final int WING_H = 50;

    private EditBox amountBox;
    private EditBox searchBox;
    private String savedAmountDraft = "";
    private String savedSearchDraft = "";
    private String lastSentSearch = "";
    private int searchDebounceTicks = 0;

    private boolean pickerMode = false;
    private int reportVisibleRows = 7;
    private int reportH = 164;
    private int cycleVisibleCards = 3;
    private int reportScroll = 0;
    private int cycleScroll = 0;
    private long lastSyncedAmt = -1L;
    private boolean draggingReportBar = false;
    private boolean draggingCycleBar = false;

    private int getTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int tabHelpY() {
        return topPos + 4;
    }

    private int tabLenY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    public int getWingHeight() {
        return (tabLenY() - topPos) + SakuraMachineScreen.TAB_SIZE + 6;
    }

    private int getReportH() {
        return reportH;
    }

    private int getReportVisibleRows() {
        return reportVisibleRows;
    }

    private int getCycleVisibleCards() {
        return cycleVisibleCards;
    }

    private int getAmountRowY() {
        return REPORT_Y + getReportH() + 4;
    }

    private int getTelemetryY() {
        return getAmountRowY() + AMOUNT_WELL_H + 4;
    }

    private int getButtonRowY() {
        return getTelemetryY() + 31;
    }

    private int reportBarX() {
        return leftPos + REPORT_X + REPORT_W - 8;
    }

    private int reportBarY() {
        return topPos + REPORT_Y + 16;
    }

    private int reportBarH() {
        return getReportVisibleRows() * (REPORT_ROW_H + 1) - 1;
    }

    private int cycleBarX() {
        return leftPos + CYCLE_X + CYCLE_W - 6;
    }

    private int cycleBarY() {
        return topPos + CYCLE_Y + 6;
    }

    private int cycleBarH() {
        return getReportH() - 12;
    }

    private void syncLayoutDimensions() {
        this.reportVisibleRows = GuiLengthMode.get().computeRows(4, 5, 7, 10, 15, this.height, 168, REPORT_ROW_H + 1);
        this.reportH = 18 + this.reportVisibleRows * (REPORT_ROW_H + 1);
        this.cycleVisibleCards = Math.max(2, (this.reportH - 10) / (CYCLE_CARD_H + 3));
        this.imageHeight = getButtonRowY() + 27;
        this.leftPos = Math.max(SakuraMachineScreen.LEFT_WING_W + 4, (this.width - this.imageWidth) / 2);
        this.topPos = Math.max(4, (this.height - this.imageHeight) / 2);
        if (amountBox != null) {
            amountBox.setPosition(leftPos + 50, topPos + getAmountRowY() + 3);
        }
        if (searchBox != null) {
            searchBox.setPosition(leftPos + REPORT_X, topPos + SEARCH_Y);
        }
    }

    public SomniumCraftConfirmScreen(
            SomniumCraftConfirmMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = SomniumCraftConfirmMenu.GUI_WIDTH;
        this.imageHeight = SomniumCraftConfirmMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 5;
    }

    @Override
    protected void init() {
        if (amountBox != null) {
            savedAmountDraft = amountBox.getValue();
        }
        if (searchBox != null) {
            savedSearchDraft = searchBox.getValue();
        }
        super.init();

        amountBox = new EditBox(font, leftPos + 50, topPos + getAmountRowY() + 3, 94, 14,
                Component.translatable("gui.sakuramemorial.somnium.box.amount"));
        amountBox.setMaxLength(28);
        amountBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        amountBox.setValue(savedAmountDraft.isEmpty() ? "1" : savedAmountDraft);
        amountBox.setResponder(v -> savedAmountDraft = v);
        addRenderableWidget(amountBox);

        searchBox = new EditBox(font, leftPos + REPORT_X, topPos + SEARCH_Y, 134, 14,
                Component.translatable("gui.sakuramemorial.somnium.box.search"));
        searchBox.setMaxLength(64);
        searchBox.setHint(Component.translatable("gui.sakuramemorial.planisphere.confirm.search_hint"));
        searchBox.setValue(savedSearchDraft);
        searchBox.setResponder(text -> {
            savedSearchDraft = text;
            searchDebounceTicks = 5;
            if (!text.isEmpty()) {
                pickerMode = true;
                reportScroll = 0;
            }
        });
        addRenderableWidget(searchBox);
        syncLayoutDimensions();
    }

    private void unfocusBoxes() {
        boolean amtWasFocused = amountBox != null && amountBox.isFocused();
        if (amountBox != null) amountBox.setFocused(false);
        if (searchBox != null) searchBox.setFocused(false);
        if (getFocused() == amountBox || getFocused() == searchBox) {
            setFocused(null);
        }
        if (amtWasFocused) {
            commitAmountIfChanged();
        }
    }

    private void commitAmountIfChanged() {
        java.math.BigInteger parsedBig = parseAmountBig();
        String parsedStr = parsedBig.toString();
        if (!parsedStr.equals(lastSyncedAmtStr)) {
            lastSyncedAmtStr = parsedStr;
            lastSyncedAmt = clampToLong(parsedBig);
            PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                    menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_AMOUNT, 0,
                    lastSyncedAmt, "", parsedStr));
        }
    }

    private void sendSearchNow() {
        String q = searchBox != null ? searchBox.getValue() : "";
        lastSentSearch = q;
        searchDebounceTicks = 0;
        PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_SEARCH, 0, 1L, q));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (searchDebounceTicks > 0) {
            searchDebounceTicks--;
            if (searchDebounceTicks == 0 && searchBox != null && !searchBox.getValue().equals(lastSentSearch)) {
                sendSearchNow();
            }
        }
        var s = menu.getSnapshot();
        if (s != null) {
            if (!s.hasTarget()) {
                pickerMode = true;
            }
            String syncedBig = (s.requestedAmountBig() != null && !s.requestedAmountBig().isEmpty())
                    ? s.requestedAmountBig() : Long.toString(s.requestedAmount());
            if (!syncedBig.equals(lastSyncedAmtStr) && amountBox != null && !amountBox.isFocused()) {
                lastSyncedAmtStr = syncedBig;
                lastSyncedAmt = s.requestedAmount();
                savedAmountDraft = syncedBig.length() > 16 ? fmtBigStr(syncedBig, s.requestedAmount()) : syncedBig;
                amountBox.setValue(savedAmountDraft);
            }
        }
    }

    private void drawIcon(GuiGraphics g, ItemStack stack, int x, int y) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null && minecraft != null) {
            AEKeyRendering.drawInGui(minecraft, g, x, y, unwrapped.what());
        } else {
            g.renderFakeItem(stack, x, y);
        }
    }

    private boolean isShowingPicker(SomniumCraftingPayloads.SyncOrderPayload s) {
        return pickerMode || s == null || !s.hasTarget();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.SOMNIUM;
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);
        MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 15, imageWidth, theme);

        // Left sidebar wing: optional Help (?) + GUI Length
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), theme);
        int tx = getTabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded()) {
            int hy = tabHelpY();
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, hy, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, hy, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, hy);
        }
        int ly = tabLenY();
        GuiLengthMode.drawButton(g, tx, ly, GuiLengthMode.isHit(mouseX, mouseY, tx, ly), theme);

        var s = menu.getSnapshot();
        boolean hasTarget = s != null && s.hasTarget();
        boolean showPicker = isShowingPicker(s);

        // Top mode switch button (disabled cleanly when no target exists yet)
        int togPickX = leftPos + 146;
        int togPickY = topPos + SEARCH_Y;
        boolean canToggleView = hasTarget;
        MultiblockGuiDraw.drawDarkButton(g, font, togPickX, togPickY, 94, 14,
                Component.translatable(showPicker
                        ? "gui.sakuramemorial.planisphere.confirm.view_plan"
                        : "gui.sakuramemorial.planisphere.confirm.pick_item").getString(),
                canToggleView && MultiblockGuiDraw.isInside(mouseX, mouseY, togPickX, togPickY, 94, 14),
                canToggleView && pickerMode,
                canToggleView ? 0xFFB87CFF : 0xFF5D4878,
                canToggleView ? 0xFFF2DEFF : 0xFF8A7A9A);

        String cycHdr = Component.translatable("gui.sakuramemorial.planisphere.confirm.cycles_title",
                s != null ? s.cycleRows().size() : 0).getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, cycHdr, Math.round(102 / 0.76F)),
                leftPos + CYCLE_X + 2, topPos + SEARCH_Y + 3, 0.76F, TEXT_DARK, false);

        // Main left viewport (Report or Picker)
        int rh = getReportH();
        MultiblockGuiDraw.drawScreenWell(g, leftPos + REPORT_X, topPos + REPORT_Y, REPORT_W, rh, theme);
        g.fillGradient(leftPos + REPORT_X + 1, topPos + REPORT_Y + 2,
                leftPos + REPORT_X + REPORT_W - 1, topPos + REPORT_Y + 14, 0xFF2E1B4E, 0xFF22133A);
        if (showPicker) {
            renderPicker(g, s, mouseX, mouseY);
        } else {
            renderReport(g, s, mouseX, mouseY);
        }

        // Right cycle panel
        MultiblockGuiDraw.drawScreenWell(g, leftPos + CYCLE_X, topPos + CYCLE_Y, CYCLE_W, rh, theme);
        renderCycles(g, s, mouseX, mouseY);

        // Dedicated Amount row + +/- step bar (48px tall)
        int amountRowY = getAmountRowY();
        int amtTop = topPos + amountRowY;
        boolean targetFluid = isTargetFluid(s);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + 8, amtTop, 340, AMOUNT_WELL_H, theme);
        String qtyLabel = Component.translatable("gui.sakuramemorial.planisphere.confirm.qty_label").getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, qtyLabel, Math.round(35 / 0.76F)),
                leftPos + 13, amtTop + 6, 0.76F, 0xFFFFD8F0, true);
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 147, amtTop + 3, 21, 14, "×2",
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 147, amtTop + 3, 21, 14), false, 0xFF72A8E8, 0xFFD8F0FF);
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 170, amtTop + 3, 21, 14, "÷2",
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 170, amtTop + 3, 21, 14), false, 0xFFD87AA8, 0xFFFFD8EC);
        if (hasTarget) {
            drawIcon(g, s.targetIcon(), leftPos + 195, amtTop + 2);
            String tgt = MultiblockGuiDraw.truncPx(font,
                    s.targetName() + " ×" + fmtBigStr(s.deliveredAmountBig(), s.deliveredAmount()),
                    Math.round(130 / 0.74F));
            MultiblockGuiDraw.drawScaled(g, font, tgt, leftPos + 214, amtTop + 6, 0.74F, 0xFFFFEAF9, false);
        } else {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.planisphere.confirm.no_plan").getString(),
                    leftPos + 196, amtTop + 6, 0.72F, 0xFFA48BB8, false);
        }

        // Step buttons: +1..+1000 (top row) and -1..-1000 (bottom row)
        String[] qLabels = targetFluid ? QTY_FLUID_LABELS : QTY_ITEM_LABELS;
        int qbw = 45;
        int qGap = 2;
        int qx0 = leftPos + 14;
        int posRowY = amtTop + 20;
        int negRowY = amtTop + 34;
        for (int i = 0; i < qLabels.length; i++) {
            int bx = qx0 + i * (qbw + qGap);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, posRowY, qbw, 12, "+" + qLabels[i],
                    MultiblockGuiDraw.isInside(mouseX, mouseY, bx, posRowY, qbw, 12), false, 0xFF68B5F0, 0xFFD8F4FF);
            MultiblockGuiDraw.drawDarkButton(g, font, bx, negRowY, qbw, 12, "-" + qLabels[i],
                    MultiblockGuiDraw.isInside(mouseX, mouseY, bx, negRowY, qbw, 12), false, 0xFFE078A8, 0xFFFFD8EC);
        }

        // Telemetry strip
        int infoY = topPos + getTelemetryY();
        MultiblockGuiDraw.drawScreenWell(g, leftPos + 8, infoY, 340, 26, theme);
        if (s != null) {
            SomniumPlanisphereTier tier = SomniumPlanisphereTier.byRank(s.parallelTierRank());
            String parTxt = SomniumPlanisphereTier.formatTierParallel(tier);
            String byteTxt = s.genesisStorage()
                    ? "∞"
                    : (s.infiniteStorage()
                            ? String.format(Locale.ROOT, "%,d B", Long.MAX_VALUE)
                            : SomniumPlanisphereTier.formatBytes(s.availBytes(), false));
            String cpuLine = Component.translatable("gui.sakuramemorial.planisphere.confirm.cpu_line",
                    parTxt, byteTxt).getString();
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, cpuLine, Math.round(326 / 0.70F)),
                    leftPos + 14, infoY + 15, 0.70F, 0xFFD9C2FF, false);

            String planLine = Component.translatable("gui.sakuramemorial.planisphere.confirm.bytes_line",
                    formatPlanBytesStr(s.planBytesBig(), s.planBytes())).getString();
            int planMaxW = s.statusMessage().isEmpty() ? 326 : 150;
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, planLine, Math.round(planMaxW / 0.74F)),
                    leftPos + 14, infoY + 4, 0.74F,
                    s.cyclicPlan() ? 0xFFFFDE72 : 0xFF9EFFC6, true);
            if (!s.statusMessage().isEmpty()) {
                String st = MultiblockGuiDraw.truncPx(font, s.statusMessage(), Math.round(170 / 0.68F));
                MultiblockGuiDraw.drawScaled(g, font, st, leftPos + 170, infoY + 4, 0.68F, 0xFFFF829A, true);
            }
        }

        // Bottom sculpted action buttons
        int by = topPos + getButtonRowY();
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 8, by, 54, 20,
                Component.translatable("gui.sakuramemorial.planisphere.confirm.back").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 8, by, 54, 20), false, 0xFF9C72BA, 0xFFFFD8EC);
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 66, by, 54, 20,
                Component.translatable("gui.sakuramemorial.planisphere.confirm.replan").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 66, by, 54, 20), false, 0xFF72A8E8, 0xFFD8F0FF);

        boolean cycOn = s != null && s.allowCycles();
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 124, by, 102, 20,
                Component.translatable(cycOn
                        ? "gui.sakuramemorial.planisphere.confirm.cycle_on"
                        : "gui.sakuramemorial.planisphere.confirm.cycle_off").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 124, by, 102, 20),
                cycOn, cycOn ? 0xFFE6C056 : 0xFF7B5B96, cycOn ? 0xFFFFEA8A : 0xFFC2B2D0);

        boolean jeiLoaded = ModList.get().isLoaded("jei");
        boolean canBookmark = jeiLoaded && hasTarget && !s.targetIcon().isEmpty();
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 230, by, 44, 20,
                Component.translatable("gui.sakuramemorial.somnium.btn.jei").getString(),
                canBookmark && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 230, by, 44, 20),
                canBookmark, canBookmark ? 0xFFFFC857 : 0xFF6B4C86, canBookmark ? 0xFFFFEA88 : 0xFF8A7A9A);

        boolean canStart = hasTarget && !s.simulation();
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + 280, by, 68, 20,
                Component.translatable("gui.sakuramemorial.planisphere.confirm.start").getString(),
                canStart && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 280, by, 68, 20),
                canStart, canStart ? 0xFF5AE896 : 0xFF6B4C86, canStart ? 0xFFA6FFD0 : 0xFF8A7A9A);
    }

    private void renderPicker(GuiGraphics g, SomniumCraftingPayloads.SyncOrderPayload s, int mouseX, int mouseY) {
        int x = leftPos + REPORT_X;
        int y = topPos + REPORT_Y;
        String hdr = Component.translatable("gui.sakuramemorial.planisphere.confirm.picker_hint").getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, hdr, Math.round(220 / 0.72F)),
                x + 6, y + 4, 0.72F, 0xFFFFCCEE, true);
        if (s == null || s.craftables().isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.planisphere.confirm.no_craftables").getString(),
                    x + 8, y + 36, 0.76F, 0xFFA48BB8, false);
            return;
        }
        int visRows = getReportVisibleRows();
        var list = s.craftables();
        int maxScroll = Math.max(0, list.size() - visRows);
        reportScroll = Mth.clamp(reportScroll, 0, maxScroll);
        int top = y + 16;
        for (int row = 0; row < visRows; row++) {
            int idx = reportScroll + row;
            if (idx >= list.size()) break;
            var item = list.get(idx);
            int ry = top + row * (REPORT_ROW_H + 1);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, REPORT_W - 14, REPORT_ROW_H);
            g.fill(x + 4, ry, x + REPORT_W - 10, ry + REPORT_ROW_H,
                    hov ? 0xFF3E2468 : (row % 2 == 0 ? ROW_EVEN : ROW_ODD));
            if (item.key() != null && minecraft != null) {
                AEKeyRendering.drawInGui(minecraft, g, x + 6, ry + 2, item.key());
            } else {
                drawIcon(g, item.icon(), x + 6, ry + 2);
            }
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, item.name(), Math.round(188 / 0.74F)),
                    x + 26, ry + 6, 0.74F, 0xFFFFF4FC, false);
        }
        MultiblockGuiDraw.drawScrollbar(g, reportBarX(), reportBarY(), reportBarH(),
                list.size(), visRows, reportScroll, 0xFF120A20, 0xFFFFA8E2, 0xFFB068E8);
    }

    private void renderReport(GuiGraphics g, SomniumCraftingPayloads.SyncOrderPayload s, int mouseX, int mouseY) {
        int x = leftPos + REPORT_X;
        int y = topPos + REPORT_Y;
        String hdr = Component.translatable("gui.sakuramemorial.planisphere.confirm.report_hdr",
                s.reportRows().size()).getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, hdr, Math.round(220 / 0.72F)),
                x + 6, y + 4, 0.72F, 0xFFFFCCEE, true);

        var rows = s.reportRows();
        if (rows.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.planisphere.confirm.no_plan").getString(),
                    x + 8, y + 36, 0.76F, 0xFFA48BB8, false);
            return;
        }
        int visRows = getReportVisibleRows();
        int totalGridRows = (rows.size() + REPORT_COLS - 1) / REPORT_COLS;
        int maxScroll = Math.max(0, totalGridRows - visRows);
        reportScroll = Mth.clamp(reportScroll, 0, maxScroll);
        int top = y + 16;
        for (int row = 0; row < visRows; row++) {
            int gridRow = reportScroll + row;
            int ry = top + row * (REPORT_ROW_H + 1);
            for (int col = 0; col < REPORT_COLS; col++) {
                int idx = gridRow * REPORT_COLS + col;
                if (idx >= rows.size()) break;
                var r = rows.get(idx);
                int cx = x + 4 + col * (REPORT_CELL_W + REPORT_CELL_GAP);
                boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, cx, ry, REPORT_CELL_W, REPORT_ROW_H);
                int bg = r.missing() > 0L ? (hov ? 0xFF5E223D : ROW_MISSING)
                        : (hov ? 0xFF3A2262 : ((row + col) % 2 == 0 ? ROW_EVEN : ROW_ODD));
                g.fill(cx, ry, cx + REPORT_CELL_W, ry + REPORT_ROW_H, bg);
                g.fill(cx, ry, cx + 2, ry + REPORT_ROW_H,
                        r.missing() > 0L ? 0xFFFF5E7E : (r.craft() > 0L ? 0xFF72E4FF : 0xFF8CFFBE));
                if (r.key() != null && minecraft != null) {
                    AEKeyRendering.drawInGui(minecraft, g, cx + 3, ry + 2, r.key());
                } else {
                    drawIcon(g, r.icon(), cx + 3, ry + 2);
                }
                MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, r.name(), Math.round(82 / 0.68F)),
                        cx + 21, ry + 2, 0.68F, 0xFFFFF4FC, false);

                String stat = r.missing() > 0L ? ("! " + fmtBigStr(r.missingBig(), r.missing()))
                        : (r.craft() > 0L ? ("⚙ " + fmtBigStr(r.craftBig(), r.craft())) : ("✔ " + fmtBigStr(r.storedBig(), r.stored())));
                MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, stat, Math.round(82 / 0.62F)),
                        cx + 21, ry + 11, 0.62F,
                        r.missing() > 0L ? 0xFFFF829C : (r.craft() > 0L ? 0xFF98E8FF : 0xFFC6FFBA), false);
            }
        }
        MultiblockGuiDraw.drawScrollbar(g, reportBarX(), reportBarY(), reportBarH(),
                totalGridRows, visRows, reportScroll, 0xFF120A20, 0xFFFFA8E2, 0xFFB068E8);
    }

    private void renderCycles(GuiGraphics g, SomniumCraftingPayloads.SyncOrderPayload s, int mouseX, int mouseY) {
        int x = leftPos + CYCLE_X;
        int y = topPos + CYCLE_Y;
        if (s == null || s.cycleRows().isEmpty()) {
            String msg = Component.translatable(s != null && s.allowCycles()
                    ? "gui.sakuramemorial.planisphere.confirm.no_cycles"
                    : "gui.sakuramemorial.planisphere.confirm.cycles_disabled").getString();
            g.drawWordWrap(font, Component.literal(msg), x + 6, y + 18, CYCLE_W - 12, 0xFFA48BB8);
            return;
        }
        var list = s.cycleRows();
        int visible = getCycleVisibleCards();
        int maxScroll = Math.max(0, list.size() - visible);
        cycleScroll = Mth.clamp(cycleScroll, 0, maxScroll);
        for (int i = 0; i < visible; i++) {
            int idx = cycleScroll + i;
            if (idx >= list.size()) break;
            var c = list.get(idx);
            int cy = y + 6 + i * (CYCLE_CARD_H + 3);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, cy, CYCLE_W - 12, CYCLE_CARD_H);
            g.fill(x + 4, cy, x + CYCLE_W - 8, cy + CYCLE_CARD_H, hov ? 0xFF3A235E : 0xFF2B1947);
            g.fill(x + 4, cy, x + CYCLE_W - 8, cy + 2, c.zeroDelta() ? 0xFF7CEBFF : 0xFFFFD86B);
            if (c.anchorKey() != null && minecraft != null) {
                AEKeyRendering.drawInGui(minecraft, g, x + 6, cy + 4, c.anchorKey());
            } else {
                drawIcon(g, c.anchorIcon(), x + 6, cy + 4);
            }
            String modeLbl = (c.zeroDelta() ? "Δ=0" : ("Δ+" + fmt(c.netDelta()))) + " ×" + fmt(c.loopCount());
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, modeLbl, Math.round(66 / 0.64F)),
                    x + 24, cy + 5, 0.64F, c.zeroDelta() ? 0xFF8CF6FF : 0xFFFFE680, true);
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font,
                    Component.translatable("gui.sakuramemorial.somnium.seed", fmt(c.seedRequired())).getString(),
                    Math.round(66 / 0.60F)),
                    x + 24, cy + 13, 0.60F, 0xFFFFC8EC, false);
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, c.chainSummary(), Math.round(86 / 0.58F)),
                    x + 6, cy + 25, 0.58F, 0xFFE6D4FF, false);
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.somnium.steps", c.stepCount()).getString(),
                    x + 6, cy + 34, 0.58F, 0xFFB8A2D4, false);
        }
        MultiblockGuiDraw.drawScrollbar(g, cycleBarX(), cycleBarY(), cycleBarH(),
                list.size(), visible, cycleScroll, 0xFF120A20, 0xFFFFD86B, 0xFFB068E8);
    }

    private int activeReportTotalRows(SomniumCraftingPayloads.SyncOrderPayload s) {
        if (s == null) return 0;
        return isShowingPicker(s)
                ? s.craftables().size()
                : ((s.reportRows().size() + REPORT_COLS - 1) / REPORT_COLS);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight())) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = getTabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        int ly = tabLenY();
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, ly)) {
            unfocusBoxes();
            GuiLengthMode.cycle(button == 1);
            reportScroll = 0;
            cycleScroll = 0;
            syncLayoutDimensions();
            return true;
        }
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabHelpY(), sz, sz)) {
                unfocusBoxes();
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/somnium_planisphere.md");
                }
                return true;
            }
            var s = menu.getSnapshot();
            // Scrollbars
            int totalRep = activeReportTotalRows(s);
            if (totalRep > getReportVisibleRows()
                    && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, reportBarX(), reportBarY(), reportBarH())) {
                unfocusBoxes();
                draggingReportBar = true;
                reportScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, reportBarY(), reportBarH(), totalRep, getReportVisibleRows());
                return true;
            }
            if (s != null && s.cycleRows().size() > getCycleVisibleCards()
                    && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, cycleBarX(), cycleBarY(), cycleBarH())) {
                unfocusBoxes();
                draggingCycleBar = true;
                cycleScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, cycleBarY(), cycleBarH(), s.cycleRows().size(), getCycleVisibleCards());
                return true;
            }

            if (s != null && s.hasTarget() && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 146, topPos + SEARCH_Y, 94, 14)) {
                unfocusBoxes();
                pickerMode = !pickerMode;
                reportScroll = 0;
                return true;
            }
            if (isShowingPicker(s) && s != null && !s.craftables().isEmpty()) {
                int x = leftPos + REPORT_X;
                int top = topPos + REPORT_Y + 16;
                int visRows = getReportVisibleRows();
                for (int row = 0; row < visRows; row++) {
                    int idx = reportScroll + row;
                    if (idx >= s.craftables().size()) break;
                    int ry = top + row * (REPORT_ROW_H + 1);
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, REPORT_W - 14, REPORT_ROW_H)) {
                        unfocusBoxes();
                        java.math.BigInteger amtBig = parseAmountBig();
                        PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                                menu.containerId,
                                SomniumCraftingPayloads.ControlOrderPayload.ACTION_SELECT_CRAFTABLE,
                                s.craftables().get(idx).index(),
                                clampToLong(amtBig),
                                "",
                                amtBig.toString()
                        ));
                        pickerMode = false;
                        reportScroll = 0;
                        return true;
                    }
                }
            }
            // Amount row +/- step buttons and ×2 / ÷2
            int amtTop = topPos + getAmountRowY();
            boolean targetFluid = isTargetFluid(s);
            long unitMul = targetFluid ? 1000L : 1L;
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 147, amtTop + 3, 21, 14)) {
                java.math.BigInteger cur = parseAmountBig();
                applyStepAmountBig(cur.multiply(java.math.BigInteger.TWO).max(java.math.BigInteger.valueOf(unitMul)));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 170, amtTop + 3, 21, 14)) {
                java.math.BigInteger cur = parseAmountBig();
                applyStepAmountBig(cur.divide(java.math.BigInteger.TWO).max(java.math.BigInteger.ONE));
                return true;
            }
            int qbw = 45;
            int qGap = 2;
            int qx0 = leftPos + 14;
            int posRowY = amtTop + 20;
            int negRowY = amtTop + 34;
            for (int i = 0; i < QTY_STEPS.length; i++) {
                int bx = qx0 + i * (qbw + qGap);
                java.math.BigInteger delta = java.math.BigInteger.valueOf(QTY_STEPS[i] * unitMul);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, bx, posRowY, qbw, 12)) {
                    applyStepAmountBig(parseAmountBig().add(delta));
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, bx, negRowY, qbw, 12)) {
                    applyStepAmountBig(parseAmountBig().subtract(delta).max(java.math.BigInteger.ONE));
                    return true;
                }
            }

            int by = topPos + getButtonRowY();
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 8, by, 54, 20)) {
                unfocusBoxes();
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_BACK_TO_STATUS, 0, 1L, ""));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 66, by, 54, 20)) {
                unfocusBoxes();
                sendSearchNow();
                java.math.BigInteger amtBig = parseAmountBig();
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_AMOUNT, 0,
                        clampToLong(amtBig), "", amtBig.toString()));
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_REPLAN, 0,
                        clampToLong(amtBig), "", amtBig.toString()));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 124, by, 102, 20)) {
                unfocusBoxes();
                java.math.BigInteger amtBig = parseAmountBig();
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_TOGGLE_CYCLES, 0,
                        clampToLong(amtBig), "", amtBig.toString()));
                return true;
            }
            if (ModList.get().isLoaded("jei") && s != null && s.hasTarget()
                    && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 230, by, 44, 20)) {
                unfocusBoxes();
                bookmarkMissingOrTargetToJei(s);
                return true;
            }
            if (s != null && s.hasTarget() && !s.simulation()
                    && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 280, by, 68, 20)) {
                unfocusBoxes();
                java.math.BigInteger amtBig = parseAmountBig();
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_START_JOB, 0,
                        clampToLong(amtBig), "", amtBig.toString()));
                return true;
            }
            // Click outside EditBoxes unfocuses them cleanly
            boolean inAmt = amountBox != null && amountBox.isMouseOver(mouseX, mouseY);
            boolean inSearch = searchBox != null && searchBox.isMouseOver(mouseX, mouseY);
            if (!inAmt && !inSearch) {
                unfocusBoxes();
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            var s = menu.getSnapshot();
            if (draggingReportBar) {
                reportScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, reportBarY(), reportBarH(), activeReportTotalRows(s), getReportVisibleRows());
                return true;
            }
            if (draggingCycleBar && s != null) {
                cycleScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, cycleBarY(), cycleBarH(), s.cycleRows().size(), getCycleVisibleCards());
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingReportBar || draggingCycleBar)) {
            draggingReportBar = false;
            draggingCycleBar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            if (searchBox != null && searchBox.isFocused()) {
                pickerMode = true;
                reportScroll = 0;
                sendSearchNow();
                return true;
            }
            if (amountBox != null && amountBox.isFocused()) {
                java.math.BigInteger amtBig = parseAmountBig();
                lastSyncedAmtStr = amtBig.toString();
                lastSyncedAmt = clampToLong(amtBig);
                PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                        menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_AMOUNT, 0,
                        lastSyncedAmt, "", lastSyncedAmtStr));
                return true;
            }
        }
        if ((searchBox != null && searchBox.isFocused()) || (amountBox != null && amountBox.isFocused())) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                unfocusBoxes();
                return true;
            }
            if (searchBox != null && searchBox.isFocused() && searchBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            if (amountBox != null && amountBox.isFocused() && amountBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        var s = menu.getSnapshot();
        if (s != null && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + REPORT_X, topPos + REPORT_Y, REPORT_W, getReportH())) {
            int visRows = getReportVisibleRows();
            int count = activeReportTotalRows(s);
            int max = Math.max(0, count - visRows);
            if (max > 0) {
                reportScroll = Mth.clamp(reportScroll - (scrollY > 0 ? 1 : -1), 0, max);
                return true;
            }
        }
        if (s != null && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + CYCLE_X, topPos + CYCLE_Y, CYCLE_W, getReportH())) {
            int max = Math.max(0, s.cycleRows().size() - getCycleVisibleCards());
            if (max > 0) {
                cycleScroll = Mth.clamp(cycleScroll - (scrollY > 0 ? 1 : -1), 0, max);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void bookmarkMissingOrTargetToJei(SomniumCraftingPayloads.SyncOrderPayload s) {
        if (minecraft == null || minecraft.player == null || !ModList.get().isLoaded("jei")) {
            return;
        }
        List<appeng.api.stacks.AEKey> missingKeys = new ArrayList<>();
        for (var r : s.reportRows()) {
            if (r.missing() > 0L) {
                appeng.api.stacks.AEKey k = r.key() != null ? r.key() : extractKeyFromIcon(r.icon());
                if (k != null) {
                    missingKeys.add(k);
                }
            }
        }
        if (missingKeys.isEmpty()) {
            appeng.api.stacks.AEKey targetKey = extractKeyFromIcon(s.targetIcon());
            if (targetKey != null) {
                bookmarkKeyToJei(targetKey);
            } else {
                bookmarkToJei(s.targetIcon());
            }
            return;
        }
        int added = 0;
        try {
            Class<?> pluginCls = Class.forName("com.sakurarina.sakuramemorial.compat.jei.SakuraMemorialJeiPlugin");
            var method = pluginCls.getMethod("addBookmark", appeng.api.stacks.AEKey.class);
            for (appeng.api.stacks.AEKey key : missingKeys) {
                if (Boolean.TRUE.equals(method.invoke(null, key))) {
                    added++;
                }
            }
        } catch (Throwable ignored) {
        }
        minecraft.player.displayClientMessage(
                Component.translatable(added > 0
                        ? "gui.sakuramemorial.planisphere.confirm.bookmarked"
                        : "gui.sakuramemorial.planisphere.confirm.bookmark_failed"),
                true
        );
    }

    private void bookmarkKeyToJei(appeng.api.stacks.AEKey key) {
        if (key == null || minecraft == null || minecraft.player == null || !ModList.get().isLoaded("jei")) {
            return;
        }
        try {
            Class<?> pluginCls = Class.forName("com.sakurarina.sakuramemorial.compat.jei.SakuraMemorialJeiPlugin");
            var method = pluginCls.getMethod("addBookmark", appeng.api.stacks.AEKey.class);
            boolean ok = Boolean.TRUE.equals(method.invoke(null, key));
            minecraft.player.displayClientMessage(
                    Component.translatable(ok
                            ? "gui.sakuramemorial.planisphere.confirm.bookmarked"
                            : "gui.sakuramemorial.planisphere.confirm.bookmark_failed"),
                    true
            );
        } catch (Throwable ignored) {
        }
    }

    public record HoveredAeKey(appeng.api.stacks.AEKey key, net.minecraft.client.renderer.Rect2i area) {
    }

    @org.jetbrains.annotations.Nullable
    public static appeng.api.stacks.AEKey extractKeyFromIcon(@org.jetbrains.annotations.Nullable ItemStack icon) {
        if (icon == null || icon.isEmpty()) {
            return null;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(icon);
        if (unwrapped != null && unwrapped.what() != null) {
            return unwrapped.what();
        }
        return appeng.api.stacks.AEItemKey.of(icon);
    }

    @org.jetbrains.annotations.Nullable
    public HoveredAeKey getHoveredIngredient(double mouseX, double mouseY) {
        var s = menu.getSnapshot();
        if (s == null) {
            return null;
        }
        // Target icon in Amount bar
        int amtTop = topPos + getAmountRowY();
        if (s.hasTarget() && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 195, amtTop + 2, 16, 16)) {
            var k = extractKeyFromIcon(s.targetIcon());
            if (k != null) {
                return new HoveredAeKey(k, new net.minecraft.client.renderer.Rect2i(leftPos + 195, amtTop + 2, 16, 16));
            }
        }
        int rx = leftPos + REPORT_X;
        int top = topPos + REPORT_Y + 16;
        int visRows = getReportVisibleRows();
        if (isShowingPicker(s)) {
            var list = s.craftables();
            for (int row = 0; row < visRows; row++) {
                int idx = reportScroll + row;
                if (idx >= list.size()) break;
                int ry = top + row * (REPORT_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 4, ry, REPORT_W - 14, REPORT_ROW_H)) {
                    var item = list.get(idx);
                    var k = item.key() != null ? item.key() : extractKeyFromIcon(item.icon());
                    if (k != null) {
                        return new HoveredAeKey(k, new net.minecraft.client.renderer.Rect2i(rx + 4, ry, REPORT_W - 14, REPORT_ROW_H));
                    }
                    return null;
                }
            }
        } else if (!s.reportRows().isEmpty()) {
            var rows = s.reportRows();
            for (int row = 0; row < visRows; row++) {
                int gridRow = reportScroll + row;
                int ry = top + row * (REPORT_ROW_H + 1);
                for (int col = 0; col < REPORT_COLS; col++) {
                    int idx = gridRow * REPORT_COLS + col;
                    if (idx >= rows.size()) break;
                    int cx = rx + 4 + col * (REPORT_CELL_W + REPORT_CELL_GAP);
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, cx, ry, REPORT_CELL_W, REPORT_ROW_H)) {
                        var r = rows.get(idx);
                        var k = r.key() != null ? r.key() : extractKeyFromIcon(r.icon());
                        if (k != null) {
                            return new HoveredAeKey(k, new net.minecraft.client.renderer.Rect2i(cx, ry, REPORT_CELL_W, REPORT_ROW_H));
                        }
                        return null;
                    }
                }
            }
        }
        if (!s.cycleRows().isEmpty()) {
            int cx = leftPos + CYCLE_X;
            int cyBase = topPos + CYCLE_Y;
            int visible = getCycleVisibleCards();
            for (int i = 0; i < visible; i++) {
                int idx = cycleScroll + i;
                if (idx >= s.cycleRows().size()) break;
                int cy = cyBase + 6 + i * (CYCLE_CARD_H + 3);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, cx + 4, cy, CYCLE_W - 12, CYCLE_CARD_H)) {
                    var c = s.cycleRows().get(idx);
                    var k = c.anchorKey() != null ? c.anchorKey() : extractKeyFromIcon(c.anchorIcon());
                    if (k != null) {
                        return new HoveredAeKey(k, new net.minecraft.client.renderer.Rect2i(cx + 4, cy, CYCLE_W - 12, CYCLE_CARD_H));
                    }
                    return null;
                }
            }
        }
        return null;
    }

    private void bookmarkToJei(ItemStack stack) {
        if (stack == null || stack.isEmpty() || minecraft == null || minecraft.player == null) {
            return;
        }
        if (!ModList.get().isLoaded("jei")) {
            return;
        }
        try {
            Class<?> pluginCls = Class.forName("com.sakurarina.sakuramemorial.compat.jei.SakuraMemorialJeiPlugin");
            var method = pluginCls.getMethod("addBookmark", ItemStack.class);
            boolean ok = Boolean.TRUE.equals(method.invoke(null, stack));
            minecraft.player.displayClientMessage(
                    Component.translatable(ok
                            ? "gui.sakuramemorial.planisphere.confirm.bookmarked"
                            : "gui.sakuramemorial.planisphere.confirm.bookmark_failed"),
                    true
            );
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String titleStr = MultiblockGuiDraw.truncPx(font, title.getString(), imageWidth - 18);
        g.drawString(font, titleStr, titleLabelX, titleLabelY, TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderCustomTooltips(g, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getTabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabHelpY(), sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (GuiLengthMode.isHit(mouseX, mouseY, tx, tabLenY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
            return;
        }
        var s = menu.getSnapshot();
        if (s == null) return;

        // Bottom button tooltips (JEI & disabled Start)
        int by = topPos + getButtonRowY();
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 230, by, 44, 20)) {
            if (!ModList.get().isLoaded("jei")) {
                g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.confirm.jei_missing")
                        .withStyle(ChatFormatting.GRAY), mouseX, mouseY);
            } else {
                g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.confirm.jei_tip")
                        .withStyle(ChatFormatting.GOLD), mouseX, mouseY);
            }
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 280, by, 68, 20) && (!s.hasTarget() || s.simulation())) {
            g.renderTooltip(font, Component.translatable(!s.hasTarget()
                    ? "gui.sakuramemorial.planisphere.confirm.start_disabled_no_target"
                    : "gui.sakuramemorial.planisphere.confirm.start_disabled_missing")
                    .withStyle(ChatFormatting.RED), mouseX, mouseY);
            return;
        }

        // Full status message tooltip when non-empty
        int infoY = topPos + getTelemetryY();
        if (!s.statusMessage().isEmpty() && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 168, infoY + 2, 178, 12)) {
            g.renderTooltip(font, Component.literal(s.statusMessage()).withStyle(ChatFormatting.RED), mouseX, mouseY);
            return;
        }

        int rx = leftPos + REPORT_X;
        int top = topPos + REPORT_Y + 16;
        int visRows = getReportVisibleRows();

        if (isShowingPicker(s)) {
            var list = s.craftables();
            for (int row = 0; row < visRows; row++) {
                int idx = reportScroll + row;
                if (idx >= list.size()) break;
                int ry = top + row * (REPORT_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 4, ry, REPORT_W - 14, REPORT_ROW_H)) {
                    var item = list.get(idx);
                    g.renderComponentTooltip(font, List.of(
                            Component.literal(item.name()).withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.click_select")
                                    .withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                    return;
                }
            }
        } else if (!s.reportRows().isEmpty()) {
            var rows = s.reportRows();
            for (int row = 0; row < visRows; row++) {
                int gridRow = reportScroll + row;
                int ry = top + row * (REPORT_ROW_H + 1);
                for (int col = 0; col < REPORT_COLS; col++) {
                    int idx = gridRow * REPORT_COLS + col;
                    if (idx >= rows.size()) break;
                    int cx = rx + 4 + col * (REPORT_CELL_W + REPORT_CELL_GAP);
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, cx, ry, REPORT_CELL_W, REPORT_ROW_H)) {
                        var r = rows.get(idx);
                        List<Component> tip = new ArrayList<>();
                        tip.add(Component.literal(r.name()).withStyle(ChatFormatting.LIGHT_PURPLE));
                        if (r.missing() > 0L) {
                            tip.add(Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.missing",
                                    fmtBigStr(r.missingBig(), r.missing())).withStyle(ChatFormatting.RED));
                        }
                        if (r.craft() > 0L) {
                            tip.add(Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.to_craft",
                                    fmtBigStr(r.craftBig(), r.craft())).withStyle(ChatFormatting.AQUA));
                        }
                        if (r.stored() > 0L) {
                            tip.add(Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.stored",
                                    fmtBigStr(r.storedBig(), r.stored())).withStyle(ChatFormatting.GREEN));
                        }
                        g.renderComponentTooltip(font, tip, mouseX, mouseY);
                        return;
                    }
                }
            }
        }

        // Cycle cards hover tooltips
        if (!s.cycleRows().isEmpty()) {
            int cx = leftPos + CYCLE_X;
            int cyBase = topPos + CYCLE_Y;
            int visible = getCycleVisibleCards();
            for (int i = 0; i < visible; i++) {
                int idx = cycleScroll + i;
                if (idx >= s.cycleRows().size()) break;
                int cy = cyBase + 6 + i * (CYCLE_CARD_H + 3);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, cx + 4, cy, CYCLE_W - 12, CYCLE_CARD_H)) {
                    var c = s.cycleRows().get(idx);
                    String deltaStr = c.zeroDelta() ? "Δ=0" : ("Δ+" + fmt(c.netDelta()));
                    g.renderComponentTooltip(font, List.of(
                            Component.literal("⟳ " + c.anchorName()).withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.cycle_loops",
                                    deltaStr, fmt(c.loopCount())).withStyle(ChatFormatting.AQUA),
                            Component.translatable("gui.sakuramemorial.planisphere.confirm.tip.cycle_seed_steps",
                                    fmt(c.seedRequired()), c.stepCount()).withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.literal(c.chainSummary()).withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    private boolean isTargetFluid(SomniumCraftingPayloads.SyncOrderPayload s) {
        if (s == null || !s.hasTarget() || s.targetIcon().isEmpty()) {
            return false;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(s.targetIcon());
        return unwrapped != null && unwrapped.what() != null && unwrapped.what().getAmountPerUnit() >= 1000;
    }

    private String lastSyncedAmtStr = "";

    private void applyStepAmountBig(java.math.BigInteger nextVal) {
        java.math.BigInteger clamped = nextVal.max(java.math.BigInteger.ONE);
        String rawStr = clamped.toString();
        savedAmountDraft = rawStr.length() > 16 ? fmtBigStr(rawStr, clampToLong(clamped)) : rawStr;
        lastSyncedAmtStr = rawStr;
        lastSyncedAmt = clampToLong(clamped);
        if (amountBox != null) {
            amountBox.setValue(savedAmountDraft);
            amountBox.setFocused(false);
        }
        PacketDistributor.sendToServer(new SomniumCraftingPayloads.ControlOrderPayload(
                menu.containerId, SomniumCraftingPayloads.ControlOrderPayload.ACTION_SET_AMOUNT, 0,
                lastSyncedAmt, "", rawStr));
    }

    private java.math.BigInteger parseAmountBig() {
        String raw = amountBox != null ? amountBox.getValue() : "1";
        var opt = SakuraNumberParser.parseBigDecimal(raw, isTargetFluid(menu.getSnapshot()));
        if (opt.isEmpty()) {
            return java.math.BigInteger.ONE;
        }
        java.math.BigInteger bi = opt.get().setScale(0, java.math.RoundingMode.DOWN).toBigInteger();
        return bi.signum() > 0 ? bi : java.math.BigInteger.ONE;
    }

    private static long clampToLong(java.math.BigInteger bi) {
        if (bi == null || bi.signum() <= 0) return 1L;
        if (bi.compareTo(java.math.BigInteger.valueOf(Long.MAX_VALUE)) >= 0) return Long.MAX_VALUE;
        return bi.longValueExact();
    }

    private static String fmtBigStr(String rawBig, long fallback) {
        if (InfiniteSupplyHelper.isInfiniteAmount(fallback)) {
            return "∞";
        }
        if (rawBig != null && !rawBig.isEmpty()) {
            if (rawBig.indexOf('e') >= 0 || rawBig.indexOf('E') >= 0) {
                return rawBig;
            }
            try {
                java.math.BigInteger bi = new java.math.BigInteger(rawBig);
                if (bi.equals(java.math.BigInteger.valueOf(InfiniteSupplyHelper.INFINITE_SENTINEL))) {
                    return "∞";
                }
                return SomniumPlanisphereTier.formatBigAmount(bi);
            } catch (NumberFormatException ignored) {
            }
        }
        return fmt(fallback);
    }

    private static String formatPlanBytesStr(String rawBig, long fallback) {
        if (rawBig != null && !rawBig.isEmpty()) {
            if (rawBig.indexOf('e') >= 0 || rawBig.indexOf('E') >= 0) {
                return rawBig;
            }
            try {
                return SomniumPlanisphereTier.formatPlanBytes(new java.math.BigInteger(rawBig));
            } catch (NumberFormatException ignored) {
            }
        }
        return SomniumPlanisphereTier.formatBytes(fallback, false);
    }

    private static String fmt(long v) {
        if (InfiniteSupplyHelper.isInfiniteAmount(v)) {
            return "∞";
        }
        return String.format(Locale.ROOT, "%,d", v);
    }
}
