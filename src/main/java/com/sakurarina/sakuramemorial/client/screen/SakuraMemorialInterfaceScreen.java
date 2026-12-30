package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialInterfaceMenu;
import com.sakurarina.sakuramemorial.network.SakuraInterfacePayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Vanilla AE2-referenced screen for the expanded 36-slot (9×4) Sakura Memorial Interface:
 * <ul>
 *   <li>AE2-faithful paired Config/Storage layout: each Config slot carries AE2's downward arrow
 *       sitting directly atop its matching Storage slot, with AE2 {@link Icon#COG} above filled Config slots.</li>
 *   <li>Supports 4 dynamic GUI lengths ({@link GuiLengthMode}: {@code SHORT}=1 row / 4 pages,
 *       {@code MEDIUM}=2 rows / exact 2 pages, {@code TALL}=3 rows / 2 pages, {@code FULL}=all 4 rows on 1 page).</li>
 *   <li>Calm toned sakura-silver palette aligned with vanilla AE2 ({@link MultiblockGuiDraw.Theme#AE2_SAKURA})
 *       and redrawn pixel-art sidebar icons.</li>
 * </ul>
 */
public class SakuraMemorialInterfaceScreen extends AbstractContainerScreen<SakuraMemorialInterfaceMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.AE2_SAKURA;
    private static final int BORDER_DARK = THEME.borderDark();
    private static final int PANEL_HI = THEME.panelHi();
    private static final int PANEL_SH = THEME.panelSh();
    private static final int SLOT_DARK = 0xFF72687A;
    private static final int SLOT_LIGHT = 0xFFE6DFE6;
    private static final int SLOT_BG_CONFIG = 0xFFB0A3B2;
    private static final int SLOT_BG_STORAGE = 0xFFA4A6B4;
    private static final int SLOT_BG_PLAYER = 0xFFA4A6B4;
    private static final int TEXT_COLOR = THEME.textDark();
    private static final int ONLINE_COLOR = 0xFF39D98A;
    private static final int OFFLINE_COLOR = 0xFFE6506B;

    private static final int BTN_SIZE = 18;
    private static final int PAGE_BTN_W = 12;
    private static final int PAGE_BTN_H = 11;
    private static final int PAGE_LABEL_W = 24;
    private static final int PAGE_CTRL_Y = 16;
    private static final int PAGE_CTRL_X = SakuraMemorialInterfaceMenu.GUI_WIDTH - 8 - (PAGE_BTN_W * 2 + PAGE_LABEL_W);

    private static final int POPUP_W = 246;
    private static final int POPUP_H = 110;
    private static final long[] STEP_VALUES = {1L, 10L, 16L, 32L, 64L, 100L, 1000L};
    private static final String[] STEP_ITEM_LABELS = {"1", "10", "16", "32", "64", "100", "1000"};
    private static final String[] STEP_FLUID_LABELS = {"1B", "10B", "16B", "32B", "64B", "100B", "1000B"};

    // 5 buttons: Help (?) -> GUI Length -> CPU Priority Return -> Auto-Return Excess -> Priority
    public static final int LEFT_WING_H = 6 + 5 * 22;
    public static final int PRIORITY_PANEL_W = 136;
    public static final int PRIORITY_PANEL_H = 68;
    private static final int PRIO_BTN_W = 30;
    private static final int PRIO_BTN_H = 14;
    private static final int PRIO_BTN_GAP = 2;
    private static final int[] PRIORITY_STEPS = {1, 10, 100, 1000};

    private int page = 0;
    private int visiblePairRows = SakuraMemorialInterfaceMenu.DEFAULT_VISIBLE_ROWS;
    private int totalPages = SakuraMemorialInterfaceMenu.PAGE_COUNT;
    private int playerInvY = SakuraMemorialInterfaceMenu.PLAYER_INV_Y;

    // Inline Set Stock Amount modal popup
    private boolean amountPopupOpen = false;
    private int editingSlot = -1;
    private EditBox amountBox;

    // Collapsible Priority panel
    private boolean priorityPanelOpen = false;
    private EditBox priorityBox;
    private int lastSyncedPriority = Integer.MIN_VALUE;

    public SakuraMemorialInterfaceScreen(
            SakuraMemorialInterfaceMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = SakuraMemorialInterfaceMenu.GUI_WIDTH;
        this.imageHeight = SakuraMemorialInterfaceMenu.GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = SakuraMemorialInterfaceMenu.PLAYER_INV_X;
        this.inventoryLabelY = this.playerInvY - 10;
    }

    public int getPage() {
        return page;
    }

    public boolean isAmountPopupOpen() {
        return amountPopupOpen;
    }

    public boolean isPriorityPanelOpen() {
        return priorityPanelOpen;
    }

    public int getLeftWingHeight() {
        return 6 + (GuideMeBridge.isLoaded() ? 5 : 4) * 22;
    }

    private boolean priorityPanelAvoidsWing() {
        return getLeftWingHeight() + 2 + PRIORITY_PANEL_H > imageHeight;
    }

    public int getPriorityPanelOffsetY() {
        int desired = getLeftWingHeight() + 2;
        if (desired + PRIORITY_PANEL_H <= imageHeight) {
            return desired;
        }
        return Math.max(4, imageHeight - PRIORITY_PANEL_H - 4);
    }

    private int getPriorityPanelX() {
        if (priorityPanelAvoidsWing()) {
            return leftPos - SakuraMachineScreen.LEFT_WING_W - PRIORITY_PANEL_W - 2;
        }
        return leftPos - PRIORITY_PANEL_W;
    }

    private int getPriorityPanelY() {
        return topPos + getPriorityPanelOffsetY();
    }

    public Rect2i getPriorityPanelRect() {
        return new Rect2i(getPriorityPanelX(), getPriorityPanelY(), PRIORITY_PANEL_W, PRIORITY_PANEL_H);
    }

    public int getVisibleConfigSlotCount() {
        int perPage = visiblePairRows * SakuraMemorialInterfaceMenu.COLS;
        int start = page * perPage;
        return Math.max(0, Math.min(perPage, SakuraMemorialInterfaceMenu.SLOT_COUNT - start));
    }

    public int getGlobalConfigSlot(int visIdx) {
        return page * (visiblePairRows * SakuraMemorialInterfaceMenu.COLS) + visIdx;
    }

    public Rect2i getVisibleConfigSlotRect(int visIdx) {
        int row = visIdx / SakuraMemorialInterfaceMenu.COLS;
        int col = visIdx % SakuraMemorialInterfaceMenu.COLS;
        return new Rect2i(
                leftPos + SakuraMemorialInterfaceMenu.GRID_X + col * 18,
                topPos + rowConfigY(row),
                16,
                16
        );
    }

    private static int rowBaseY(int row) {
        return SakuraMemorialInterfaceMenu.ROW_START_Y + row * SakuraMemorialInterfaceMenu.ROW_PITCH;
    }

    private static int rowCogY(int row) {
        return rowBaseY(row) + SakuraMemorialInterfaceMenu.COG_OFFSET_Y;
    }

    private static int rowConfigY(int row) {
        return rowBaseY(row) + SakuraMemorialInterfaceMenu.CONFIG_OFFSET_Y;
    }

    private static int rowStorageY(int row) {
        return rowBaseY(row) + SakuraMemorialInterfaceMenu.STORAGE_OFFSET_Y;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    /** Maps logical button slot (0=Help, 1=Length, 2=CPU Prio, 3=AutoReturn, 4=Priority) to compact Y. */
    private int tabY(int logicalIdx) {
        int visualIdx = GuideMeBridge.isLoaded() ? logicalIdx : (logicalIdx - 1);
        return topPos + 4 + Math.max(0, visualIdx) * 22;
    }

    private void unfocusPriorityBox() {
        if (priorityBox != null) {
            priorityBox.setFocused(false);
        }
        if (getFocused() == priorityBox) {
            setFocused(null);
        }
    }

    private int popupX() {
        int raw = leftPos + (imageWidth - POPUP_W) / 2;
        return Mth.clamp(raw, 4, Math.max(4, this.width - POPUP_W - 4));
    }

    private int popupY() {
        int raw = topPos + Math.max(20, (imageHeight - POPUP_H) / 2 - 14);
        return Mth.clamp(raw, 4, Math.max(4, this.height - POPUP_H - 4));
    }

    private void applyLengthLayout() {
        int chromeH = SakuraMemorialInterfaceMenu.ROW_START_Y + 98; // top chrome + player inv & margins
        this.visiblePairRows = GuiLengthMode.get().computeRows(
                1, 1, 2, 3, SakuraMemorialInterfaceMenu.TOTAL_PAIR_ROWS,
                this.height, chromeH, SakuraMemorialInterfaceMenu.ROW_PITCH
        );
        int pairsPerPage = this.visiblePairRows * SakuraMemorialInterfaceMenu.COLS;
        this.totalPages = (SakuraMemorialInterfaceMenu.SLOT_COUNT + pairsPerPage - 1) / pairsPerPage;
        this.page = Mth.clamp(this.page, 0, Math.max(0, this.totalPages - 1));

        this.playerInvY = SakuraMemorialInterfaceMenu.ROW_START_Y
                + this.visiblePairRows * SakuraMemorialInterfaceMenu.ROW_PITCH + 18;
        this.imageHeight = this.playerInvY + 82;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.inventoryLabelY = this.playerInvY - 10;

        // Reposition player inventory (0..26) and hotbar (27..35)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                MultiblockGuiDraw.setSlotPos(
                        menu.slots.get(row * 9 + col),
                        SakuraMemorialInterfaceMenu.PLAYER_INV_X + col * 18,
                        this.playerInvY + row * 18
                );
            }
        }
        for (int col = 0; col < 9; col++) {
            MultiblockGuiDraw.setSlotPos(
                    menu.slots.get(27 + col),
                    SakuraMemorialInterfaceMenu.PLAYER_INV_X + col * 18,
                    this.playerInvY + 58
            );
        }

        if (amountBox != null) {
            amountBox.setPosition(popupX() + 5, popupY() + 42);
        }
        if (priorityBox != null) {
            priorityBox.setPosition(getPriorityPanelX() + 5, getPriorityPanelY() + 27);
        }
    }

    @Override
    protected void init() {
        super.init();
        applyLengthLayout();

        int px = popupX();
        int py = popupY();
        String prev = amountBox != null ? amountBox.getValue() : "";
        amountBox = new EditBox(font, px + 5, py + 42, 182, 14,
                Component.translatable("gui.sakuramemorial.interface.set_amount"));
        amountBox.setMaxLength(28);
        amountBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        amountBox.setValue(prev);
        amountBox.setFocused(amountPopupOpen);
        amountBox.setVisible(amountPopupOpen);

        int ppx = getPriorityPanelX();
        int ppy = getPriorityPanelY();
        priorityBox = new EditBox(font, ppx + 5, ppy + 27, PRIORITY_PANEL_W - 10, 14,
                Component.translatable("gui.sakuramemorial.priority"));
        priorityBox.setMaxLength(20);
        priorityBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        priorityBox.setValue(Integer.toString(menu.getPriority()));
        priorityBox.setResponder(this::onPriorityTextChanged);
        priorityBox.setVisible(priorityPanelOpen);
        priorityBox.active = priorityPanelOpen;
        lastSyncedPriority = menu.getPriority();
        addRenderableWidget(priorityBox);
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
                PacketDistributor.sendToServer(new SakuraInterfacePayloads.SetInterfacePriorityPayload(
                        menu.containerId, parsed));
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

    private void openAmountPopup(int globalSlot) {
        GenericStack gs = menu.getConfigSlot(globalSlot);
        if (gs == null || gs.what() == null) {
            return;
        }
        unfocusPriorityBox();
        editingSlot = globalSlot;
        amountPopupOpen = true;
        amountBox.setPosition(popupX() + 5, popupY() + 42);
        amountBox.setValue(Long.toString(Math.max(1L, gs.amount())));
        amountBox.setVisible(true);
        amountBox.setFocused(true);
        amountBox.moveCursorToEnd(false);
        amountBox.setHighlightPos(0);
    }

    private void closeAmountPopup() {
        amountPopupOpen = false;
        editingSlot = -1;
        if (amountBox != null) {
            amountBox.setFocused(false);
            amountBox.setVisible(false);
        }
    }

    private void confirmAmountPopup() {
        if (!amountPopupOpen || editingSlot < 0) {
            closeAmountPopup();
            return;
        }
        GenericStack cur = menu.getConfigSlot(editingSlot);
        if (cur != null && cur.what() != null) {
            boolean isFluid = cur.what().getAmountPerUnit() >= 1000;
            long parsed = parseAmount(amountBox.getValue(), isFluid);
            PacketDistributor.sendToServer(new SakuraInterfacePayloads.SetInterfaceConfigPayload(
                    menu.containerId,
                    editingSlot,
                    parsed <= 0L ? null : new GenericStack(cur.what(), parsed)
            ));
        }
        closeAmountPopup();
    }

    private static long parseAmount(String raw, boolean fluidMode) {
        return SakuraNumberParser.parseLongClamped(
                raw, 0L, SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT, 0L, fluidMode);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // AE2-harmonized calm Sakura-Silver beveled frame (smoothly blending sakura header into AE2 silver body)
        MultiblockGuiDraw.drawThemedPanel(g, x, y, imageWidth, imageHeight, THEME);
        // Subtle AE2-style neutral inventory zone wash below the interface grid
        int invWashY = y + playerInvY - 14;
        g.fill(x + 3, invWashY, x + imageWidth - 3, y + imageHeight - 3, 0xFFC5C6CE);
        g.fill(x + 7, invWashY, x + imageWidth - 7, invWashY + 1, 0xFF9E94A0);
        g.fill(x + 7, invWashY + 1, x + imageWidth - 7, invWashY + 2, 0xFFE3DFE6);

        // Online/Offline LED indicator (top-right, green/red)
        int ledColor = menu.isOnline() ? ONLINE_COLOR : OFFLINE_COLOR;
        g.fill(x + imageWidth - 18, y + 6, x + imageWidth - 8, y + 12, BORDER_DARK);
        g.fill(x + imageWidth - 17, y + 7, x + imageWidth - 9, y + 11, ledColor);

        // Page navigation controls: [<] 1/2 [>] (or compact 9×4 badge when FULL fits all 36 slots on 1 page)
        int prevX = x + PAGE_CTRL_X;
        int nextX = prevX + PAGE_BTN_W + PAGE_LABEL_W;
        int py = y + PAGE_CTRL_Y;
        if (totalPages > 1) {
            boolean prevHov = !amountPopupOpen && isInside(mouseX, mouseY, prevX, py, PAGE_BTN_W, PAGE_BTN_H);
            boolean nextHov = !amountPopupOpen && isInside(mouseX, mouseY, nextX, py, PAGE_BTN_W, PAGE_BTN_H);
            drawMiniButton(g, prevX, py, PAGE_BTN_W, PAGE_BTN_H, prevHov, page > 0);
            drawMiniButton(g, nextX, py, PAGE_BTN_W, PAGE_BTN_H, nextHov, page < totalPages - 1);
            drawArrowLeft(g, prevX + 4, py + 3, page > 0 ? TEXT_COLOR : 0xFF8B7F8E);
            drawArrowRight(g, nextX + 4, py + 3, page < totalPages - 1 ? TEXT_COLOR : 0xFF8B7F8E);
            String pageStr = (page + 1) + "/" + totalPages;
            int pw = font.width(pageStr);
            g.drawString(font, pageStr, prevX + PAGE_BTN_W + (PAGE_LABEL_W - pw) / 2, py + 2, TEXT_COLOR, false);
        } else {
            String fullStr = "9×4";
            MultiblockGuiDraw.drawScaled(g, font, fullStr, x + imageWidth - 26, py + 2, 0.85F, 0xFF6B4F66, false);
        }

        // Visible paired rows: AE2-faithful [Cog] -> [Config w/ down-arrow] directly above [Storage]
        int visCount = getVisibleConfigSlotCount();
        for (int visIdx = 0; visIdx < visCount; visIdx++) {
            int row = visIdx / SakuraMemorialInterfaceMenu.COLS;
            int col = visIdx % SakuraMemorialInterfaceMenu.COLS;
            int slot = getGlobalConfigSlot(visIdx);
            int cx = x + SakuraMemorialInterfaceMenu.GRID_X + col * 18;
            int cogY = y + rowCogY(row);
            int cfgY = y + rowConfigY(row);
            int stY = y + rowStorageY(row);

            GenericStack cfg = menu.getConfigSlot(slot);
            GenericStack st = menu.getStorageSlot(slot);

            // AE2-style outer crisp frame around the paired Config+Storage column
            if (col == 0) {
                int rowCols = Math.min(SakuraMemorialInterfaceMenu.COLS, visCount - row * SakuraMemorialInterfaceMenu.COLS);
                int stripW = rowCols * 18 + 2;
                g.fill(cx - 2, cfgY - 2, cx - 2 + stripW, stY + 18, 0xFF8C7E8F);
                g.fill(cx - 1, cfgY - 1, cx - 1 + stripW - 2, stY + 17, 0xFFE5DDE5);
            }

            // Set Stock Amount Cog button above filled Config slot (AE2 style)
            if (cfg != null && cfg.what() != null) {
                boolean cogHov = !amountPopupOpen && isInside(mouseX, mouseY, cx, cogY - 1, 16, 11);
                Icon cogIcon = cogHov ? Icon.COG : Icon.COG_DISABLED;
                g.pose().pushPose();
                g.pose().translate(cx + 3, cogY, 0.0F);
                g.pose().scale(0.625F, 0.625F, 1.0F);
                cogIcon.getBlitter().dest(0, 0).blit(g);
                g.pose().popPose();
            }

            // Config slot + AE2 signature white downward arrow
            drawSlot(g, cx - 1, cfgY - 1, SLOT_BG_CONFIG);
            if (cfg == null) {
                drawAe2DownArrow(g, cx + 5, cfgY + 9, false);
            }
            drawGenericStack(g, cfg, cx, cfgY);
            if (cfg != null) {
                // Tiny crisp indicator tick along bottom seam when stocked
                g.fill(cx + 6, cfgY + 15, cx + 10, cfgY + 16, 0xFFF2D6E6);
                g.fill(cx + 7, cfgY + 16, cx + 9, cfgY + 17, 0xFFD96EA4);
            }
            if (!amountPopupOpen && isInside(mouseX, mouseY, cx, cfgY, 16, 16)) {
                g.fill(cx, cfgY, cx + 16, cfgY + 16, 0x55FFFFFF);
            }

            // Storage slot directly touching Config slot (exact vanilla AE2 Interface layout)
            drawSlot(g, cx - 1, stY - 1, SLOT_BG_STORAGE);
            drawGenericStack(g, st, cx, stY);
            if (!amountPopupOpen && isInside(mouseX, mouseY, cx, stY, 16, 16)) {
                g.fill(cx, stY, cx + 16, stY + 16, 0x55FFFFFF);
            }
        }

        // Player inventory slots (AE2 neutral #A4A6B4)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(g, x + SakuraMemorialInterfaceMenu.PLAYER_INV_X + col * 18 - 1,
                        y + playerInvY + row * 18 - 1, SLOT_BG_PLAYER);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(g, x + SakuraMemorialInterfaceMenu.PLAYER_INV_X + col * 18 - 1,
                    y + playerInvY + 58 - 1, SLOT_BG_PLAYER);
        }

        // Unified left tab wing: [optional Help (?)] -> GUI Length -> CPU Priority -> Auto-Return Excess -> Priority
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getLeftWingHeight(), THEME);

        if (GuideMeBridge.isLoaded()) {
            boolean helpHov = !amountPopupOpen && isInside(mouseX, mouseY, tabX(), tabY(0), BTN_SIZE, BTN_SIZE);
            MultiblockGuiDraw.drawThemedSquareButton(g, tabX(), tabY(0), BTN_SIZE, helpHov, false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, tabX(), tabY(0));
        }

        // 1: GUI Length Mode (placed directly below GuideME ?)
        boolean lenHov = !amountPopupOpen && GuiLengthMode.isHit(mouseX, mouseY, tabX(), tabY(1));
        GuiLengthMode.drawButton(g, tabX(), tabY(1), lenHov, THEME);

        // 2: CPU Priority Return (redrawn pixel-art icon)
        drawAtlasButton(g, 2,
                menu.isCpuPriorityReturn() ? MultiblockGuiDraw.IC_CPU_PRIO_ON_C : MultiblockGuiDraw.IC_CPU_PRIO_OFF_C,
                menu.isCpuPriorityReturn() ? MultiblockGuiDraw.IC_CPU_PRIO_ON_R : MultiblockGuiDraw.IC_CPU_PRIO_OFF_R,
                menu.isCpuPriorityReturn(), mouseX, mouseY);

        // 3: Auto-Return Excess (redrawn pixel-art icon)
        drawAtlasButton(g, 3,
                menu.isAutoReturnExcess() ? MultiblockGuiDraw.IC_AUTO_RETURN_ON_C : MultiblockGuiDraw.IC_AUTO_RETURN_OFF_C,
                menu.isAutoReturnExcess() ? MultiblockGuiDraw.IC_AUTO_RETURN_ON_R : MultiblockGuiDraw.IC_AUTO_RETURN_OFF_R,
                menu.isAutoReturnExcess(), mouseX, mouseY);

        // 4: Priority Panel (redrawn pixel-art icon)
        drawAtlasButton(g, 4, MultiblockGuiDraw.IC_PRIORITY_C, MultiblockGuiDraw.IC_PRIORITY_R,
                priorityPanelOpen, mouseX, mouseY);

        if (priorityPanelOpen) {
            renderPriorityPanel(g, mouseX, mouseY);
        }
    }

    /** Crisp 7×6 AE2-style white downward chevron with subtle drop shadow inside Config slot. */
    private static void drawAe2DownArrow(GuiGraphics g, int ax, int ay, boolean subtle) {
        int sh = 0xFF5D5366;
        int fg = subtle ? 0xCCF2EBF5 : 0xFFF7F4FA;
        // Shadow (1px down-right)
        g.fill(ax + 3, ay + 1, ax + 5, ay + 4, sh);
        g.fill(ax + 1, ay + 3, ax + 7, ay + 4, sh);
        g.fill(ax + 2, ay + 4, ax + 6, ay + 5, sh);
        g.fill(ax + 3, ay + 5, ax + 5, ay + 6, sh);
        // White arrow
        g.fill(ax + 2, ay, ax + 4, ay + 3, fg);
        g.fill(ax, ay + 2, ax + 6, ay + 3, fg);
        g.fill(ax + 1, ay + 3, ax + 5, ay + 4, fg);
        g.fill(ax + 2, ay + 4, ax + 4, ay + 5, fg);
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
        boolean hovered = !amountPopupOpen && isInside(mouseX, mouseY, x, y, PRIO_BTN_W, PRIO_BTN_H);
        g.fill(x, y, x + PRIO_BTN_W, y + PRIO_BTN_H, BORDER_DARK);
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, hovered ? 0xFFD9B6C8 : 0xFFC6A4B5);
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 2, y + 2, PANEL_HI);
        g.fill(x + 1, y + 1, x + 2, y + PRIO_BTN_H - 2, PANEL_HI);
        g.fill(x + 2, y + PRIO_BTN_H - 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, PANEL_SH);
        g.fill(x + PRIO_BTN_W - 2, y + 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, PANEL_SH);
        float scale = label.length() >= 5 ? 0.78F : 0.88F;
        MultiblockGuiDraw.drawCenteredScaled(g, font, label, x, y, PRIO_BTN_W, PRIO_BTN_H, scale, 0xFFFFFFFF, true);
    }

    private void drawMiniButton(GuiGraphics g, int x, int y, int w, int h, boolean hovered, boolean enabled) {
        int bg = !enabled ? 0xFFBFB1BA : (hovered ? 0xFFE3C2D3 : 0xFFD4BAC8);
        g.fill(x, y, x + w, y + h, BORDER_DARK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        if (enabled) {
            g.fill(x + 1, y + 1, x + w - 2, y + 2, PANEL_HI);
        }
    }

    private static void drawArrowLeft(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 2, y, x + 3, y + 5, color);
        g.fill(x + 1, y + 1, x + 2, y + 4, color);
        g.fill(x, y + 2, x + 1, y + 3, color);
    }

    private static void drawArrowRight(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y, x + 1, y + 5, color);
        g.fill(x + 1, y + 1, x + 2, y + 4, color);
        g.fill(x + 2, y + 2, x + 3, y + 3, color);
    }

    private void drawSlot(GuiGraphics g, int sx, int sy, int bgColor) {
        g.fill(sx, sy, sx + 18, sy + 18, SLOT_LIGHT);
        g.fill(sx, sy, sx + 17, sy + 17, SLOT_DARK);
        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, bgColor);
    }

    private void drawGenericStack(GuiGraphics g, GenericStack gs, int sx, int sy) {
        if (gs == null || gs.what() == null || gs.amount() <= 0L) {
            return;
        }
        AEKeyRendering.drawInGui(minecraft, g, sx, sy, gs.what());
        String label = formatCompact(gs.amount());
        g.pose().pushPose();
        g.pose().translate(sx + 16, sy + 16, 200);
        g.pose().scale(0.5f, 0.5f, 1.0f);
        int w = font.width(label);
        g.drawString(font, label, -w, -font.lineHeight + 1, 0xFFFFFF, true);
        g.pose().popPose();
    }

    private void drawAtlasButton(GuiGraphics g, int index, int col, int row, boolean active, int mouseX, int mouseY) {
        int bx = tabX();
        int by = tabY(index);
        boolean hovered = !amountPopupOpen && isInside(mouseX, mouseY, bx, by, BTN_SIZE, BTN_SIZE);
        MultiblockGuiDraw.drawThemedSquareButton(g, bx, by, BTN_SIZE, hovered, active, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, bx, by, col, row);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleWidth = imageWidth - titleLabelX - 24;
        String titleStr = font.plainSubstrByWidth(title.getString(), maxTitleWidth);
        g.drawString(font, titleStr, titleLabelX, titleLabelY, TEXT_COLOR, false);
        String sub = Component.translatable("gui.sakuramemorial.interface.config").getString()
                + " / " + Component.translatable("gui.sakuramemorial.interface.storage").getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, sub, 130),
                SakuraMemorialInterfaceMenu.GRID_X, 18, 0.82F, 0xFF55475C, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT_COLOR, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (amountPopupOpen) {
            renderAmountPopup(g, mouseX, mouseY, partialTick);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
        renderSlotTooltips(g, mouseX, mouseY);
        renderButtonTooltips(g, mouseX, mouseY);
    }

    private void renderAmountPopup(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        GenericStack cur = editingSlot >= 0 ? menu.getConfigSlot(editingSlot) : null;
        if (cur == null || cur.what() == null) {
            closeAmountPopup();
            return;
        }
        int px = popupX();
        int py = popupY();

        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 300.0F);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0x661C0F16);
        MultiblockGuiDraw.drawThemedPanel(g, px, py, POPUP_W, POPUP_H, THEME);

        AEKeyRendering.drawInGui(minecraft, g, px + 5, py + 4, cur.what());
        String nameStr = font.plainSubstrByWidth(cur.what().getDisplayName().getString(), POPUP_W - 28);
        g.drawString(font, nameStr, px + 24, py + 8, TEXT_COLOR, false);

        boolean isFluid = cur.what().getAmountPerUnit() >= 1000;
        String[] stepLabels = isFluid ? STEP_FLUID_LABELS : STEP_ITEM_LABELS;
        int sw = 32;
        int sGap = 2;
        int sx = px + 5;
        int posY = py + 25;
        for (int i = 0; i < stepLabels.length; i++) {
            int bx = sx + i * (sw + sGap);
            drawMiniButton(g, bx, posY, sw, 13, isInside(mouseX, mouseY, bx, posY, sw, 13), true);
            MultiblockGuiDraw.drawCenteredScaled(g, font, "+" + stepLabels[i], bx, posY, sw, 13, 0.74F, TEXT_COLOR, false);
        }

        amountBox.setPosition(px + 5, py + 42);
        amountBox.render(g, mouseX, mouseY, partialTick);
        drawMiniButton(g, px + 190, py + 42, 24, 14, isInside(mouseX, mouseY, px + 190, py + 42, 24, 14), true);
        MultiblockGuiDraw.drawCenteredScaled(g, font, "×2", px + 190, py + 42, 24, 14, 0.78F, TEXT_COLOR, false);
        drawMiniButton(g, px + 216, py + 42, 25, 14, isInside(mouseX, mouseY, px + 216, py + 42, 25, 14), true);
        MultiblockGuiDraw.drawCenteredScaled(g, font, "÷2", px + 216, py + 42, 25, 14, 0.78F, TEXT_COLOR, false);

        String raw = amountBox.getValue().trim();
        var parsedOpt = SakuraNumberParser.parseLong(raw, isFluid);
        String preview;
        int prevColor;
        if (raw.isEmpty() || parsedOpt.isEmpty() || parsedOpt.getAsLong() < 0L) {
            preview = Component.translatable("gui.sakuramemorial.number.invalid").getString();
            prevColor = 0xFFD93B4E;
        } else {
            long val = Math.min(parsedOpt.getAsLong(), SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT);
            preview = "= " + (val == 0L
                    ? Component.translatable("gui.sakuramemorial.interface.clear").getString()
                    : String.format(Locale.ROOT, "%,d", val) + (isFluid ? " mB" : ""));
            prevColor = 0xFF1F6E43;
        }
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, preview, Math.round((POPUP_W - 14) / 0.68F)),
                px + 6, py + 58, 0.68F, prevColor, false);

        int negY = py + 69;
        for (int i = 0; i < stepLabels.length; i++) {
            int bx = sx + i * (sw + sGap);
            drawMiniButton(g, bx, negY, sw, 13, isInside(mouseX, mouseY, bx, negY, sw, 13), true);
            MultiblockGuiDraw.drawCenteredScaled(g, font, "-" + stepLabels[i], bx, negY, sw, 13, 0.74F, TEXT_COLOR, false);
        }

        int bw = 76;
        int by = py + 89;
        int bxClear = px + 5;
        int bxCancel = bxClear + bw + 4;
        int bxOk = bxCancel + bw + 4;
        drawMiniButton(g, bxClear, by, bw, 15, isInside(mouseX, mouseY, bxClear, by, bw, 15), true);
        drawMiniButton(g, bxCancel, by, bw, 15, isInside(mouseX, mouseY, bxCancel, by, bw, 15), true);
        drawMiniButton(g, bxOk, by, bw, 15, isInside(mouseX, mouseY, bxOk, by, bw, 15), true);

        drawCenteredText(g, Component.translatable("gui.sakuramemorial.interface.clear").getString(), bxClear, by + 4, bw);
        drawCenteredText(g, Component.translatable("gui.sakuramemorial.interface.cancel").getString(), bxCancel, by + 4, bw);
        drawCenteredText(g, Component.translatable("gui.sakuramemorial.interface.confirm").getString(), bxOk, by + 4, bw);
        g.pose().popPose();
    }

    private void drawCenteredText(GuiGraphics g, String text, int x, int y, int width) {
        int tw = font.width(text);
        g.drawString(font, text, x + (width - tw) / 2, y, TEXT_COLOR, false);
    }

    private void renderSlotTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int cogIdx = findVisibleCogAt(mouseX, mouseY);
        if (cogIdx >= 0) {
            int slot = getGlobalConfigSlot(cogIdx);
            if (menu.getConfigSlot(slot) != null) {
                g.renderTooltip(font,
                        List.of(Component.translatable("gui.sakuramemorial.interface.set_amount")),
                        Optional.empty(), mouseX, mouseY);
                return;
            }
        }

        int cfgIdx = findVisibleSlotAt(mouseX, mouseY, true);
        if (cfgIdx >= 0) {
            int slot = getGlobalConfigSlot(cfgIdx);
            GenericStack gs = menu.getConfigSlot(slot);
            if (gs != null && gs.what() != null) {
                List<Component> lines = new ArrayList<>();
                lines.add(gs.what().getDisplayName());
                lines.add(Component.translatable("gui.sakuramemorial.interface.target_amount",
                        String.format(Locale.ROOT, "%,d", gs.amount())).withStyle(ChatFormatting.LIGHT_PURPLE));
                lines.add(Component.translatable("gui.sakuramemorial.interface.config_hint")
                        .withStyle(ChatFormatting.GRAY));
                g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
            } else {
                g.renderTooltip(font,
                        List.of(Component.translatable("gui.sakuramemorial.interface.config_empty_hint")
                                .withStyle(ChatFormatting.GRAY)),
                        Optional.empty(), mouseX, mouseY);
            }
            return;
        }

        int stIdx = findVisibleSlotAt(mouseX, mouseY, false);
        if (stIdx >= 0) {
            int slot = getGlobalConfigSlot(stIdx);
            GenericStack gs = menu.getStorageSlot(slot);
            if (gs != null && gs.what() != null) {
                List<Component> lines = new ArrayList<>();
                lines.add(gs.what().getDisplayName());
                lines.add(Component.translatable("gui.sakuramemorial.interface.stored_amount",
                        String.format(Locale.ROOT, "%,d", gs.amount())).withStyle(ChatFormatting.AQUA));
                g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    private void renderButtonTooltips(GuiGraphics g, int mouseX, int mouseY) {
        // Online/Offline LED tooltip
        if (isInside(mouseX, mouseY, leftPos + imageWidth - 18, topPos + 6, 10, 6)) {
            g.renderTooltip(font,
                    Component.translatable(menu.isOnline()
                            ? "gui.sakuramemorial.grid_online"
                            : "gui.sakuramemorial.grid_offline"),
                    mouseX, mouseY);
            return;
        }
        if (GuiLengthMode.isHit(mouseX, mouseY, tabX(), tabY(1))) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
            return;
        }
        int startIdx = GuideMeBridge.isLoaded() ? 0 : 1;
        for (int i = startIdx; i < 5; i++) {
            if (i == 1) continue;
            if (isInside(mouseX, mouseY, tabX(), tabY(i), BTN_SIZE, BTN_SIZE)) {
                Component line = switch (i) {
                    case 0 -> Component.translatable("gui.sakuramemorial.open_guide");
                    case 2 -> Component.translatable(menu.isCpuPriorityReturn()
                            ? "gui.sakuramemorial.interface.cpu_priority_on"
                            : "gui.sakuramemorial.interface.cpu_priority_off");
                    case 3 -> Component.translatable(menu.isAutoReturnExcess()
                            ? "gui.sakuramemorial.interface.auto_return_on"
                            : "gui.sakuramemorial.interface.auto_return_off");
                    case 4 -> Component.translatable("gui.sakuramemorial.priority").append(": " + menu.getPriority());
                    default -> Component.empty();
                };
                g.renderTooltip(font, List.of(line), Optional.empty(), mouseX, mouseY);
                return;
            }
        }
    }

    private int findVisibleCogAt(double mouseX, double mouseY) {
        int visCount = getVisibleConfigSlotCount();
        for (int visIdx = 0; visIdx < visCount; visIdx++) {
            int row = visIdx / SakuraMemorialInterfaceMenu.COLS;
            int col = visIdx % SakuraMemorialInterfaceMenu.COLS;
            int cx = leftPos + SakuraMemorialInterfaceMenu.GRID_X + col * 18;
            int cy = topPos + rowCogY(row) - 1;
            if (mouseX >= cx && mouseX < cx + 16 && mouseY >= cy && mouseY < cy + 11) {
                return visIdx;
            }
        }
        return -1;
    }

    private int findVisibleSlotAt(double mouseX, double mouseY, boolean isConfig) {
        int visCount = getVisibleConfigSlotCount();
        for (int visIdx = 0; visIdx < visCount; visIdx++) {
            int row = visIdx / SakuraMemorialInterfaceMenu.COLS;
            int col = visIdx % SakuraMemorialInterfaceMenu.COLS;
            int sx = leftPos + SakuraMemorialInterfaceMenu.GRID_X + col * 18;
            int sy = topPos + (isConfig ? rowConfigY(row) : rowStorageY(row));
            if (mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16) {
                return visIdx;
            }
        }
        return -1;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getLeftWingHeight())) {
            return false;
        }
        if (priorityPanelOpen && isInside(mouseX, mouseY, getPriorityPanelX(), getPriorityPanelY(),
                PRIORITY_PANEL_W, PRIORITY_PANEL_H)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (amountPopupOpen) {
            return handlePopupClick(mouseX, mouseY, button);
        }

        // GUI Length toggle button (left-click forward, right-click backward)
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tabX(), tabY(1))) {
            unfocusPriorityBox();
            GuiLengthMode.cycle(button == 1);
            applyLengthLayout();
            return true;
        }

        if (button == 0) {
            if (GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, tabX(), tabY(0), BTN_SIZE, BTN_SIZE)) {
                unfocusPriorityBox();
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openMachinePage(minecraft.player, "sakura_memorial_interface");
                }
                return true;
            }
            for (int i = 2; i < 4; i++) {
                if (isInside(mouseX, mouseY, tabX(), tabY(i), BTN_SIZE, BTN_SIZE)) {
                    unfocusPriorityBox();
                    if (minecraft != null && minecraft.gameMode != null) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i - 2);
                    }
                    return true;
                }
            }
            if (isInside(mouseX, mouseY, tabX(), tabY(4), BTN_SIZE, BTN_SIZE)) {
                togglePriorityPanel();
                return true;
            }
            if (priorityPanelOpen) {
                int px = getPriorityPanelX();
                int py = getPriorityPanelY();
                int startX = px + 5;
                int topRowY = py + 8;
                int bottomRowY = py + 46;
                for (int i = 0; i < PRIORITY_STEPS.length; i++) {
                    int bx = startX + i * (PRIO_BTN_W + PRIO_BTN_GAP);
                    if (isInside(mouseX, mouseY, bx, topRowY, PRIO_BTN_W, PRIO_BTN_H)) {
                        unfocusPriorityBox();
                        PacketDistributor.sendToServer(new SakuraInterfacePayloads.AdjustInterfacePriorityPayload(
                                menu.containerId, PRIORITY_STEPS[i]));
                        return true;
                    }
                    if (isInside(mouseX, mouseY, bx, bottomRowY, PRIO_BTN_W, PRIO_BTN_H)) {
                        unfocusPriorityBox();
                        PacketDistributor.sendToServer(new SakuraInterfacePayloads.AdjustInterfacePriorityPayload(
                                menu.containerId, -PRIORITY_STEPS[i]));
                        return true;
                    }
                }
                if (priorityBox != null && !priorityBox.isMouseOver(mouseX, mouseY)) {
                    unfocusPriorityBox();
                }
            }

            if (totalPages > 1) {
                int prevX = leftPos + PAGE_CTRL_X;
                int nextX = prevX + PAGE_BTN_W + PAGE_LABEL_W;
                int py = topPos + PAGE_CTRL_Y;
                if (isInside(mouseX, mouseY, prevX, py, PAGE_BTN_W, PAGE_BTN_H)) {
                    if (page > 0) page--;
                    return true;
                }
                if (isInside(mouseX, mouseY, nextX, py, PAGE_BTN_W, PAGE_BTN_H)) {
                    if (page < totalPages - 1) page++;
                    return true;
                }
            }

            int cogIdx = findVisibleCogAt(mouseX, mouseY);
            if (cogIdx >= 0) {
                int slot = getGlobalConfigSlot(cogIdx);
                if (menu.getConfigSlot(slot) != null) {
                    openAmountPopup(slot);
                    return true;
                }
            }
        }

        int cfgIdx = findVisibleSlotAt(mouseX, mouseY, true);
        if (cfgIdx >= 0) {
            int slot = getGlobalConfigSlot(cfgIdx);
            if (button == 2) {
                if (menu.getConfigSlot(slot) != null) {
                    openAmountPopup(slot);
                }
                return true;
            }
            if (button == 0 || button == 1) {
                PacketDistributor.sendToServer(new SakuraInterfacePayloads.InterfaceSlotClickPayload(
                        menu.containerId, slot, true, button, hasShiftDown()));
                return true;
            }
        }

        int stIdx = findVisibleSlotAt(mouseX, mouseY, false);
        if (stIdx >= 0 && (button == 0 || button == 1)) {
            int slot = getGlobalConfigSlot(stIdx);
            PacketDistributor.sendToServer(new SakuraInterfacePayloads.InterfaceSlotClickPayload(
                    menu.containerId, slot, false, button, hasShiftDown()));
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handlePopupClick(double mouseX, double mouseY, int button) {
        int px = popupX();
        int py = popupY();
        if (!isInside(mouseX, mouseY, px, py, POPUP_W, POPUP_H)) {
            closeAmountPopup();
            return true;
        }
        if (amountBox.mouseClicked(mouseX, mouseY, button)) {
            amountBox.setFocused(true);
            return true;
        }
        if (button != 0) {
            return true;
        }

        GenericStack cur = editingSlot >= 0 ? menu.getConfigSlot(editingSlot) : null;
        boolean isFluid = cur != null && cur.what() != null && cur.what().getAmountPerUnit() >= 1000;
        long unitMul = isFluid ? 1000L : 1L;
        int sw = 32;
        int sGap = 2;
        int sx = px + 5;
        int posY = py + 25;
        int negY = py + 69;
        for (int i = 0; i < STEP_VALUES.length; i++) {
            int bx = sx + i * (sw + sGap);
            if (isInside(mouseX, mouseY, bx, posY, sw, 13)) {
                long curVal = Math.max(0L, parseAmount(amountBox.getValue(), isFluid));
                amountBox.setValue(Long.toString(Math.max(1L, addClamped(curVal, STEP_VALUES[i] * unitMul))));
                return true;
            }
            if (isInside(mouseX, mouseY, bx, negY, sw, 13)) {
                long curVal = Math.max(0L, parseAmount(amountBox.getValue(), isFluid));
                amountBox.setValue(Long.toString(Math.max(1L, curVal - STEP_VALUES[i] * unitMul)));
                return true;
            }
        }
        if (isInside(mouseX, mouseY, px + 190, py + 42, 24, 14)) {
            long curVal = Math.max(0L, parseAmount(amountBox.getValue(), isFluid));
            long nextVal = curVal <= 0L ? unitMul
                    : (curVal > SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT / 2L
                    ? SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT : curVal * 2L);
            amountBox.setValue(Long.toString(nextVal));
            return true;
        }
        if (isInside(mouseX, mouseY, px + 216, py + 42, 25, 14)) {
            long curVal = Math.max(0L, parseAmount(amountBox.getValue(), isFluid));
            amountBox.setValue(Long.toString(Math.max(1L, curVal / 2L)));
            return true;
        }

        int bw = 76;
        int by = py + 89;
        int bxClear = px + 5;
        int bxCancel = bxClear + bw + 4;
        int bxOk = bxCancel + bw + 4;
        if (isInside(mouseX, mouseY, bxClear, by, bw, 15)) {
            amountBox.setValue("0");
            confirmAmountPopup();
            return true;
        }
        if (isInside(mouseX, mouseY, bxCancel, by, bw, 15)) {
            closeAmountPopup();
            return true;
        }
        if (isInside(mouseX, mouseY, bxOk, by, bw, 15)) {
            confirmAmountPopup();
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (amountPopupOpen) {
            if (amountBox != null) {
                amountBox.mouseDragged(mouseX, mouseY, button, dragX, dragY);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (amountPopupOpen) {
            if (amountBox != null) {
                amountBox.mouseReleased(mouseX, mouseY, button);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (amountPopupOpen) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                closeAmountPopup();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                confirmAmountPopup();
                return true;
            }
            amountBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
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
    public boolean charTyped(char codePoint, int modifiers) {
        if (amountPopupOpen) {
            return amountBox.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (amountPopupOpen || scrollY == 0.0) {
            return amountPopupOpen || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int cfgIdx = findVisibleSlotAt(mouseX, mouseY, true);
        if (cfgIdx >= 0) {
            int slot = getGlobalConfigSlot(cfgIdx);
            GenericStack cur = menu.getConfigSlot(slot);
            if (cur != null && cur.what() != null) {
                long step = hasShiftDown() ? 64L : (hasControlDown() ? 1000L : 1L);
                long delta = scrollY > 0.0 ? step : -step;
                long next = Math.max(0L, Math.min(SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT,
                        addClamped(cur.amount(), delta)));
                PacketDistributor.sendToServer(new SakuraInterfacePayloads.SetInterfaceConfigPayload(
                        menu.containerId, slot, next <= 0L ? null : new GenericStack(cur.what(), next)));
                return true;
            }
        }
        if (totalPages > 1 && isInside(mouseX, mouseY, leftPos, topPos, imageWidth, playerInvY - 8)) {
            int dir = scrollY > 0.0 ? -1 : 1;
            int nextPage = Mth.clamp(page + dir, 0, totalPages - 1);
            if (nextPage != page) {
                page = nextPage;
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private static long addClamped(long a, long delta) {
        long max = SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT;
        if (delta > 0L && a > max - delta) {
            return max;
        }
        if (delta < 0L && a + delta < 0L) {
            return 0L;
        }
        return a + delta;
    }

    private static String formatCompact(long amount) {
        if (amount < 1_000L) {
            return Long.toString(amount);
        }
        if (amount < 1_000_000L) {
            return trimZero(amount / 1_000.0) + "K";
        }
        if (amount < 1_000_000_000L) {
            return trimZero(amount / 1_000_000.0) + "M";
        }
        if (amount < 1_000_000_000_000L) {
            return trimZero(amount / 1_000_000_000.0) + "G";
        }
        if (amount < 1_000_000_000_000_000L) {
            return trimZero(amount / 1_000_000_000_000.0) + "T";
        }
        if (amount < 1_000_000_000_000_000_000L) {
            return trimZero(amount / 1_000_000_000_000_000.0) + "P";
        }
        return trimZero(amount / 1_000_000_000_000_000_000.0) + "E";
    }

    private static String trimZero(double v) {
        String s = String.format(Locale.ROOT, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
