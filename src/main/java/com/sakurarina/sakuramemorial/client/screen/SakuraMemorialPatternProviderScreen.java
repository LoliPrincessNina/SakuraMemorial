package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.crafting.pattern.EncodedPatternItem;
import net.minecraft.ChatFormatting;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialPatternProviderMenu;
import com.sakurarina.sakuramemorial.network.PatternProviderPriorityPayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Optional;

/**
 * Vanilla AE2-referenced 54-slot (9×6) screen for the Sakura Memorial Pattern Provider:
 * <ul>
 *   <li>4 dynamic GUI lengths ({@link GuiLengthMode}) with interactive clickable/draggable scrollbar.</li>
 *   <li>Renders each encoded pattern's crafted output icon directly (including non-item fluid/chemical/special outputs).</li>
 *   <li>Full left wing: [optional Help (?)] → GUI Length → Blocking → Lock Mode → Push Direction → Show/Hide Terminal → Priority → (Unlock).</li>
 *   <li>Full 32-bit Priority pop-out panel with zero overlap against the wing or viewport edge.</li>
 * </ul>
 */
public class SakuraMemorialPatternProviderScreen extends AbstractContainerScreen<SakuraMemorialPatternProviderMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.AE2_SAKURA;
    private static final int BORDER_DARK = THEME.borderDark();
    private static final int PANEL_HI = THEME.panelHi();
    private static final int PANEL_SH = THEME.panelSh();
    private static final int SLOT_DARK = 0xFF72687A;
    private static final int SLOT_LIGHT = 0xFFE6DFE6;
    private static final int SLOT_BG_PATTERN = 0xFFAEA1B0;
    private static final int SLOT_BG_RETURN = 0xFF9EA8BC;
    private static final int SLOT_BG_PLAYER = 0xFFA4A6B4;
    private static final int TEXT_COLOR = THEME.textDark();
    private static final int ONLINE_COLOR = 0xFF39D98A;
    private static final int OFFLINE_COLOR = 0xFFE6506B;

    private static final int BTN_SIZE = 18;
    private static final int GUI_W = 184;

    public static final int PRIORITY_PANEL_W = 136;
    public static final int PRIORITY_PANEL_H = 68;
    private static final int PRIO_BTN_W = 30;
    private static final int PRIO_BTN_H = 14;
    private static final int PRIO_BTN_GAP = 2;
    private static final int[] PRIORITY_STEPS = {1, 10, 100, 1000};

    private int visibleRows = 4;
    private int scrollRow = 0;
    private int returnRowY = 106;
    private int playerInvY = 138;
    private boolean draggingScrollbar = false;

    // Collapsible 32-bit Priority panel
    private boolean priorityPanelOpen = false;
    private EditBox priorityBox;
    private int lastSyncedPriority = Integer.MIN_VALUE;

    public SakuraMemorialPatternProviderScreen(
            SakuraMemorialPatternProviderMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_W;
        this.imageHeight = SakuraMemorialPatternProviderMenu.GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = SakuraMemorialPatternProviderMenu.PLAYER_INV_X;
        this.inventoryLabelY = this.playerInvY - 10;
    }

    public boolean isPriorityPanelOpen() {
        return priorityPanelOpen;
    }

    /** Logical indices: 0=Help, 1=Length, 2=Blocking, 3=Lock, 4=PushDir, 5=Terminal, 6=Priority, 7=Unlock (when locked). */
    public int getLeftWingHeight() {
        int baseButtons = menu.isLocked() ? 7 : 6;
        int buttonCount = GuideMeBridge.isLoaded() ? baseButtons + 1 : baseButtons;
        return 6 + buttonCount * 22;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int tabY(int logicalIdx) {
        int visualIdx = GuideMeBridge.isLoaded() ? logicalIdx : (logicalIdx - 1);
        return topPos + 4 + Math.max(0, visualIdx) * 22;
    }

    private boolean priorityPanelAvoidsWing() {
        return getLeftWingHeight() + 2 + PRIORITY_PANEL_H > imageHeight;
    }

    private int getPriorityPanelX() {
        if (priorityPanelAvoidsWing()) {
            return leftPos - SakuraMachineScreen.LEFT_WING_W - PRIORITY_PANEL_W - 2;
        }
        return leftPos - PRIORITY_PANEL_W;
    }

    private int getPriorityPanelY() {
        int desired = getLeftWingHeight() + 2;
        int offset = (desired + PRIORITY_PANEL_H <= imageHeight)
                ? desired
                : Math.max(4, imageHeight - PRIORITY_PANEL_H - 4);
        return topPos + offset;
    }

    public Rect2i getPriorityPanelRect() {
        return new Rect2i(getPriorityPanelX(), getPriorityPanelY(), PRIORITY_PANEL_W, PRIORITY_PANEL_H);
    }

    private int scrollbarX() {
        return leftPos + SakuraMemorialPatternProviderMenu.GRID_X + 9 * 18 + 4;
    }

    private int scrollbarY() {
        return topPos + SakuraMemorialPatternProviderMenu.GRID_Y - 1;
    }

    private int scrollbarH() {
        return visibleRows * 18;
    }

    private void unfocusPriorityBox() {
        if (priorityBox != null) {
            priorityBox.setFocused(false);
        }
        if (getFocused() == priorityBox) {
            setFocused(null);
        }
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
                PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.SetPriorityPayload(
                        menu.containerId, parsed));
            }
        }
    }

    private void applyLengthLayout() {
        int chromeH = SakuraMemorialPatternProviderMenu.GRID_Y + 130;
        this.visibleRows = GuiLengthMode.get().computeRows(
                2, 3, 4, 5, SakuraMemorialPatternProviderMenu.GRID_ROWS,
                this.height, chromeH, 18
        );
        int maxScroll = Math.max(0, SakuraMemorialPatternProviderMenu.GRID_ROWS - this.visibleRows);
        this.scrollRow = Mth.clamp(this.scrollRow, 0, maxScroll);

        this.returnRowY = SakuraMemorialPatternProviderMenu.GRID_Y + this.visibleRows * 18 + 14;
        this.playerInvY = this.returnRowY + 18 + 14;
        this.imageHeight = this.playerInvY + 82;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.inventoryLabelY = this.playerInvY - 10;

        repositionSlots();
        if (priorityBox != null) {
            priorityBox.setPosition(getPriorityPanelX() + 5, getPriorityPanelY() + 27);
        }
    }

    private void repositionSlots() {
        for (int row = 0; row < SakuraMemorialPatternProviderMenu.GRID_ROWS; row++) {
            int visRow = row - scrollRow;
            boolean visible = visRow >= 0 && visRow < visibleRows;
            for (int col = 0; col < SakuraMemorialPatternProviderMenu.GRID_COLS; col++) {
                Slot slot = menu.slots.get(row * SakuraMemorialPatternProviderMenu.GRID_COLS + col);
                if (visible) {
                    MultiblockGuiDraw.setSlotPos(
                            slot,
                            SakuraMemorialPatternProviderMenu.GRID_X + col * 18,
                            SakuraMemorialPatternProviderMenu.GRID_Y + visRow * 18
                    );
                } else {
                    MultiblockGuiDraw.hideSlot(slot);
                }
            }
        }
        // 9 Return Inventory slots directly below the pattern grid
        for (int col = 0; col < SakuraMemorialPatternProviderMenu.RETURN_SLOTS; col++) {
            MultiblockGuiDraw.setSlotPos(
                    menu.slots.get(SakuraMemorialPatternProviderMenu.RETURN_START + col),
                    SakuraMemorialPatternProviderMenu.GRID_X + col * 18,
                    this.returnRowY
            );
        }
        int base = SakuraMemorialPatternProviderMenu.PLAYER_START;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                MultiblockGuiDraw.setSlotPos(
                        menu.slots.get(base + row * 9 + col),
                        SakuraMemorialPatternProviderMenu.PLAYER_INV_X + col * 18,
                        this.playerInvY + row * 18
                );
            }
        }
        for (int col = 0; col < 9; col++) {
            MultiblockGuiDraw.setSlotPos(
                    menu.slots.get(base + 27 + col),
                    SakuraMemorialPatternProviderMenu.PLAYER_INV_X + col * 18,
                    this.playerInvY + 58
            );
        }
    }

    @Override
    protected void init() {
        super.init();
        applyLengthLayout();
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
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // AE2-harmonized calm Sakura-Silver panel
        MultiblockGuiDraw.drawThemedPanel(g, x, y, imageWidth, imageHeight, THEME);
        int invWashY = y + playerInvY - 12;
        g.fill(x + 3, invWashY, x + imageWidth - 3, y + imageHeight - 3, 0xFFC5C6CE);
        g.fill(x + 7, invWashY, x + imageWidth - 7, invWashY + 1, 0xFF9E94A0);
        g.fill(x + 7, invWashY + 1, x + imageWidth - 7, invWashY + 2, 0xFFE3DFE6);

        // Online/Offline LED indicator (top-right, green/red)
        int ledColor = menu.isOnline() ? ONLINE_COLOR : OFFLINE_COLOR;
        g.fill(x + imageWidth - 18, y + 6, x + imageWidth - 8, y + 12, BORDER_DARK);
        g.fill(x + imageWidth - 17, y + 7, x + imageWidth - 9, y + 11, ledColor);

        // AE2-style subtle recessed grid frame around visible pattern slots
        int gx = x + SakuraMemorialPatternProviderMenu.GRID_X;
        int gy = y + SakuraMemorialPatternProviderMenu.GRID_Y;
        g.fill(gx - 2, gy - 2, gx + 9 * 18 + 1, gy + visibleRows * 18 + 1, 0xFF8C7E8F);

        for (int vr = 0; vr < visibleRows; vr++) {
            int realRow = scrollRow + vr;
            for (int col = 0; col < SakuraMemorialPatternProviderMenu.GRID_COLS; col++) {
                int slotIdx = realRow * SakuraMemorialPatternProviderMenu.GRID_COLS + col;
                int sx = gx + col * 18;
                int sy = gy + vr * 18;
                drawSlotRecess(g, sx - 1, sy - 1, SLOT_BG_PATTERN);
                if (menu.getSlot(slotIdx).getItem().isEmpty()) {
                    Icon.BACKGROUND_BLANK_PATTERN.getBlitter().dest(sx, sy).opacity(0.65F).blit(g);
                }
            }
        }

        // Right scrollbar track when pattern rows are scrolled
        int barX = scrollbarX();
        int barY = scrollbarY();
        int barH = scrollbarH();
        if (visibleRows < SakuraMemorialPatternProviderMenu.GRID_ROWS) {
            MultiblockGuiDraw.drawScrollbar(
                    g, barX, barY, barH,
                    SakuraMemorialPatternProviderMenu.GRID_ROWS, visibleRows, scrollRow,
                    0xFF8F8294, 0xFFE68BB8, 0xFFC25E92
            );
        } else {
            g.fill(barX, barY, barX + 4, barY + barH, 0x448F8294);
        }

        // 9-slot Vanilla-AE2-style Return Inventory row directly below patterns
        int ry = y + returnRowY;
        g.fill(gx - 2, ry - 2, gx + 9 * 18 + 1, ry + 18 + 1, 0xFF7B879C);
        for (int col = 0; col < SakuraMemorialPatternProviderMenu.RETURN_SLOTS; col++) {
            drawSlotRecess(g, gx + col * 18 - 1, ry - 1, SLOT_BG_RETURN);
        }

        // Player inventory slots (AE2 neutral #A4A6B4)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotRecess(g,
                        x + SakuraMemorialPatternProviderMenu.PLAYER_INV_X + col * 18 - 1,
                        y + playerInvY + row * 18 - 1,
                        SLOT_BG_PLAYER);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotRecess(g,
                    x + SakuraMemorialPatternProviderMenu.PLAYER_INV_X + col * 18 - 1,
                    y + playerInvY + 58 - 1,
                    SLOT_BG_PLAYER);
        }

        // Unified left tab wing
        int wingH = getLeftWingHeight();
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, wingH, THEME);

        if (GuideMeBridge.isLoaded()) {
            int hx = tabX();
            int hy = tabY(0);
            MultiblockGuiDraw.drawThemedSquareButton(g, hx, hy, BTN_SIZE, isInside(mouseX, mouseY, hx, hy, BTN_SIZE, BTN_SIZE), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, hx, hy);
        }

        // 1: GUI Length Mode
        GuiLengthMode.drawButton(g, tabX(), tabY(1), GuiLengthMode.isHit(mouseX, mouseY, tabX(), tabY(1)), THEME);

        // 2: Blocking Mode
        drawAtlasButton(g, 2,
                menu.isBlockingMode() ? MultiblockGuiDraw.IC_BLOCKING_ON_C : MultiblockGuiDraw.IC_BLOCKING_OFF_C,
                menu.isBlockingMode() ? MultiblockGuiDraw.IC_BLOCKING_ON_R : MultiblockGuiDraw.IC_BLOCKING_OFF_R,
                menu.isBlockingMode(), mouseX, mouseY);

        // 3: Lock Mode
        int lockCol, lockRow;
        switch (menu.getLockMode()) {
            case UNTIL_RETURNED -> { lockCol = MultiblockGuiDraw.IC_LOCK_RETURN_C; lockRow = MultiblockGuiDraw.IC_LOCK_RETURN_R; }
            case UNTIL_REDSTONE_HIGH -> { lockCol = MultiblockGuiDraw.IC_LOCK_RS_HIGH_C; lockRow = MultiblockGuiDraw.IC_LOCK_RS_HIGH_R; }
            case UNTIL_REDSTONE_LOW -> { lockCol = MultiblockGuiDraw.IC_LOCK_RS_LOW_C; lockRow = MultiblockGuiDraw.IC_LOCK_RS_LOW_R; }
            default -> { lockCol = MultiblockGuiDraw.IC_LOCK_OFF_C; lockRow = MultiblockGuiDraw.IC_LOCK_OFF_R; }
        }
        drawAtlasButton(g, 3, lockCol, lockRow,
                menu.getLockMode() != SakuraMemorialPatternProviderBlockEntity.LockMode.NONE,
                mouseX, mouseY);

        // 4: Push Direction (Facing Only vs All Sides)
        drawPushDirectionButton(g, tabX(), tabY(4), menu.isFacingOnly(), mouseX, mouseY);

        // 5: Show/Hide in Pattern Access Terminal
        drawAtlasButton(g, 5,
                menu.isHideInTerminal() ? MultiblockGuiDraw.IC_TERM_HIDE_C : MultiblockGuiDraw.IC_TERM_SHOW_C,
                menu.isHideInTerminal() ? MultiblockGuiDraw.IC_TERM_HIDE_R : MultiblockGuiDraw.IC_TERM_SHOW_R,
                menu.isHideInTerminal(), mouseX, mouseY);

        // 6: Priority panel toggle
        drawAtlasButton(g, 6, MultiblockGuiDraw.IC_PRIORITY_C, MultiblockGuiDraw.IC_PRIORITY_R,
                priorityPanelOpen, mouseX, mouseY);

        // 7: Clear Lock (conditional)
        if (menu.isLocked()) {
            drawAtlasButton(g, 7, MultiblockGuiDraw.IC_UNLOCK_C, MultiblockGuiDraw.IC_UNLOCK_R, true, mouseX, mouseY);
        }

        if (priorityPanelOpen) {
            renderPriorityPanel(g, mouseX, mouseY);
        }
    }

    private void drawPushDirectionButton(GuiGraphics g, int bx, int by, boolean facingOnly, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, bx, by, BTN_SIZE, BTN_SIZE);
        MultiblockGuiDraw.drawThemedSquareButton(g, bx, by, BTN_SIZE, hovered, facingOnly, THEME);
        int fg = 0xFFFFFFFF;
        int sh = 0xFF4A3D4D;
        if (facingOnly) {
            // Single bold right-pointing directional arrow
            int[][] pts = {
                    {4, 8}, {5, 8}, {6, 8}, {7, 8}, {8, 8}, {9, 8}, {10, 8}, {11, 8}, {12, 8},
                    {4, 9}, {5, 9}, {6, 9}, {7, 9}, {8, 9}, {9, 9}, {10, 9}, {11, 9}, {12, 9},
                    {10, 6}, {11, 7}, {13, 8}, {13, 9}, {11, 10}, {10, 11},
                    {9, 5}, {10, 7}, {10, 10}, {9, 12}
            };
            for (int[] p : pts) g.fill(bx + p[0] + 1, by + p[1] + 1, bx + p[0] + 2, by + p[1] + 2, sh);
            for (int[] p : pts) g.fill(bx + p[0], by + p[1], bx + p[0] + 1, by + p[1] + 1, fg);
        } else {
            // 4-way omnidirectional push cross
            int[][] pts = {
                    {8, 4}, {9, 4}, {7, 5}, {8, 5}, {9, 5}, {10, 5},
                    {8, 6}, {9, 6}, {8, 7}, {9, 7},
                    {4, 8}, {5, 8}, {6, 8}, {7, 8}, {8, 8}, {9, 8}, {10, 8}, {11, 8}, {12, 8}, {13, 8},
                    {4, 9}, {5, 9}, {6, 9}, {7, 9}, {8, 9}, {9, 9}, {10, 9}, {11, 9}, {12, 9}, {13, 9},
                    {5, 7}, {5, 10}, {12, 7}, {12, 10},
                    {8, 10}, {9, 10}, {8, 11}, {9, 11},
                    {7, 12}, {8, 12}, {9, 12}, {10, 12}, {8, 13}, {9, 13}
            };
            for (int[] p : pts) g.fill(bx + p[0] + 1, by + p[1] + 1, bx + p[0] + 2, by + p[1] + 2, sh);
            for (int[] p : pts) g.fill(bx + p[0], by + p[1], bx + p[0] + 1, by + p[1] + 1, fg);
        }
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
        boolean hovered = isInside(mouseX, mouseY, x, y, PRIO_BTN_W, PRIO_BTN_H);
        g.fill(x, y, x + PRIO_BTN_W, y + PRIO_BTN_H, BORDER_DARK);
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, hovered ? 0xFFD9B6C8 : 0xFFC6A4B5);
        g.fill(x + 1, y + 1, x + PRIO_BTN_W - 2, y + 2, PANEL_HI);
        g.fill(x + 1, y + 1, x + 2, y + PRIO_BTN_H - 2, PANEL_HI);
        g.fill(x + 2, y + PRIO_BTN_H - 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, PANEL_SH);
        g.fill(x + PRIO_BTN_W - 2, y + 2, x + PRIO_BTN_W - 1, y + PRIO_BTN_H - 1, PANEL_SH);
        float scale = label.length() >= 5 ? 0.78F : 0.88F;
        MultiblockGuiDraw.drawCenteredScaled(g, font, label, x, y, PRIO_BTN_W, PRIO_BTN_H, scale, 0xFFFFFFFF, true);
    }

    private static void drawSlotRecess(GuiGraphics g, int x, int y, int bg) {
        g.fill(x, y, x + 18, y + 18, SLOT_LIGHT);
        g.fill(x, y, x + 17, y + 17, SLOT_DARK);
        g.fill(x + 1, y + 1, x + 17, y + 17, bg);
    }

    private void drawAtlasButton(GuiGraphics g, int index, int col, int row, boolean active, int mouseX, int mouseY) {
        int bx = tabX();
        int by = tabY(index);
        boolean hovered = isInside(mouseX, mouseY, bx, by, BTN_SIZE, BTN_SIZE);
        MultiblockGuiDraw.drawThemedSquareButton(g, bx, by, BTN_SIZE, hovered, active, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, bx, by, col, row);
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        if (slot.x <= MultiblockGuiDraw.HIDDEN_SLOT_POS / 2) {
            return;
        }
        if (slot.index < SakuraMemorialPatternProviderMenu.PATTERN_SLOTS && !hasShiftDown()) {
            ItemStack real = slot.getItem();
            if (!real.isEmpty() && real.getItem() instanceof EncodedPatternItem<?> encodedPattern) {
                ItemStack out = encodedPattern.getOutput(real);
                if (!out.isEmpty()) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                    guiGraphics.renderItem(out, slot.x, slot.y, slot.x + slot.y * this.imageWidth);
                    guiGraphics.renderItemDecorations(this.font, out, slot.x, slot.y, null);
                    guiGraphics.pose().popPose();
                    return;
                } else if (minecraft != null && minecraft.level != null) {
                    IPatternDetails decoded = PatternDetailsHelper.decodePattern(real, minecraft.level);
                    if (decoded != null && decoded.getPrimaryOutput() != null && decoded.getPrimaryOutput().what() != null) {
                        guiGraphics.pose().pushPose();
                        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                        AEKeyRendering.drawInGui(minecraft, guiGraphics, slot.x, slot.y, decoded.getPrimaryOutput().what());
                        guiGraphics.pose().popPose();
                        return;
                    }
                }
            }
        }
        // GenericStack Return Inventory slots (54..62): render items, fluids, chemicals, and custom AEKeys cleanly
        if (slot.index >= SakuraMemorialPatternProviderMenu.RETURN_START
                && slot.index < SakuraMemorialPatternProviderMenu.PLAYER_START) {
            ItemStack raw = slot.getItem();
            if (!raw.isEmpty()) {
                GenericStack gs = GenericStack.unwrapItemStack(raw);
                if (gs != null && gs.what() != null && minecraft != null) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                    AEKeyRendering.drawInGui(minecraft, guiGraphics, slot.x, slot.y, gs.what());
                    if (gs.amount() > 1L) {
                        String amt = gs.what().formatAmount(gs.amount(), AmountFormat.SLOT);
                        int w = Math.round(font.width(amt) * 0.58F);
                        MultiblockGuiDraw.drawScaled(guiGraphics, font, amt, slot.x + 16 - w, slot.y + 10, 0.58F, 0xFFFFFFFF, true);
                    }
                    guiGraphics.pose().popPose();
                    return;
                }
            }
            return;
        }
        super.renderSlot(guiGraphics, slot);
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int x, int y) {
        if (hoveredSlot != null
                && hoveredSlot.index >= SakuraMemorialPatternProviderMenu.RETURN_START
                && hoveredSlot.index < SakuraMemorialPatternProviderMenu.PLAYER_START
                && menu.getCarried().isEmpty()) {
            ItemStack raw = hoveredSlot.getItem();
            if (!raw.isEmpty()) {
                GenericStack gs = GenericStack.unwrapItemStack(raw);
                if (gs != null && gs.what() != null) {
                    List<Component> lines = List.of(
                            gs.what().getDisplayName(),
                            Component.literal(gs.what().formatAmount(gs.amount(), AmountFormat.FULL))
                                    .withStyle(ChatFormatting.AQUA)
                    );
                    g.renderTooltip(font, lines, Optional.empty(), x, y);
                    return;
                }
            }
        }
        super.renderTooltip(g, x, y);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleWidth = imageWidth - titleLabelX - 24;
        String titleStr = MultiblockGuiDraw.truncPx(font, title.getString(), maxTitleWidth);
        g.drawString(font, titleStr, titleLabelX, titleLabelY, TEXT_COLOR, false);
        g.drawString(font, Component.translatable("gui.ae2.ReturnInventory"),
                SakuraMemorialPatternProviderMenu.GRID_X, returnRowY - 10, TEXT_COLOR, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT_COLOR, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        renderButtonTooltips(g, mouseX, mouseY);
    }

    private void renderButtonTooltips(GuiGraphics g, int mouseX, int mouseY) {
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
        int endIdx = menu.isLocked() ? 8 : 7;
        for (int i = startIdx; i < endIdx; i++) {
            if (i == 1) continue;
            if (isInside(mouseX, mouseY, tabX(), tabY(i), BTN_SIZE, BTN_SIZE)) {
                Component line = switch (i) {
                    case 0 -> Component.translatable("gui.sakuramemorial.open_guide");
                    case 2 -> Component.translatable(menu.isBlockingMode()
                            ? "gui.sakuramemorial.pattern_provider.blocking_on"
                            : "gui.sakuramemorial.pattern_provider.blocking_off");
                    case 3 -> Component.translatable("gui.sakuramemorial.pattern_provider.lock_"
                            + menu.getLockMode().name().toLowerCase());
                    case 4 -> Component.translatable(menu.isFacingOnly()
                            ? "gui.sakuramemorial.pattern_provider.dir_facing"
                            : "gui.sakuramemorial.pattern_provider.dir_all");
                    case 5 -> Component.translatable(menu.isHideInTerminal()
                            ? "gui.sakuramemorial.pattern_provider.terminal_hidden"
                            : "gui.sakuramemorial.pattern_provider.terminal_visible");
                    case 6 -> Component.translatable("gui.sakuramemorial.priority").append(": " + menu.getPriority());
                    case 7 -> Component.translatable("gui.sakuramemorial.pattern_provider.unlock");
                    default -> Component.empty();
                };
                g.renderTooltip(font, List.of(line), Optional.empty(), mouseX, mouseY);
                return;
            }
        }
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

    private void updateScrollFromMouse(double mouseY) {
        int next = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                mouseY, scrollbarY(), scrollbarH(),
                SakuraMemorialPatternProviderMenu.GRID_ROWS, visibleRows);
        if (next != scrollRow) {
            scrollRow = next;
            repositionSlots();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
                    GuideMeBridge.openMachinePage(minecraft.player, "sakura_memorial_pattern_provider");
                }
                return true;
            }
            if (isInside(mouseX, mouseY, tabX(), tabY(6), BTN_SIZE, BTN_SIZE)) {
                togglePriorityPanel();
                return true;
            }
            int endIdx = menu.isLocked() ? 8 : 7;
            for (int i = 2; i < endIdx; i++) {
                if (i == 6) continue;
                if (isInside(mouseX, mouseY, tabX(), tabY(i), BTN_SIZE, BTN_SIZE)) {
                    unfocusPriorityBox();
                    int menuBtn = switch (i) {
                        case 2 -> 0; // blocking
                        case 3 -> 1; // lock
                        case 4 -> 2; // facingOnly push direction
                        case 5 -> 4; // hide in terminal
                        case 7 -> 3; // clear lock
                        default -> -1;
                    };
                    if (menuBtn >= 0 && minecraft != null && minecraft.gameMode != null) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menuBtn);
                    }
                    return true;
                }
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
                        PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.AdjustPriorityPayload(
                                menu.containerId, PRIORITY_STEPS[i]));
                        return true;
                    }
                    if (isInside(mouseX, mouseY, bx, bottomRowY, PRIO_BTN_W, PRIO_BTN_H)) {
                        unfocusPriorityBox();
                        PacketDistributor.sendToServer(new PatternProviderPriorityPayloads.AdjustPriorityPayload(
                                menu.containerId, -PRIORITY_STEPS[i]));
                        return true;
                    }
                }
                if (priorityBox != null && !priorityBox.isMouseOver(mouseX, mouseY)) {
                    unfocusPriorityBox();
                }
            }
            if (visibleRows < SakuraMemorialPatternProviderMenu.GRID_ROWS
                    && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, scrollbarX(), scrollbarY(), scrollbarH())) {
                unfocusPriorityBox();
                draggingScrollbar = true;
                updateScrollFromMouse(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScrollbar && button == 0) {
            updateScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingScrollbar && button == 0) {
            draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, SakuraMemorialPatternProviderMenu.GRID_ROWS - visibleRows);
        if (maxScroll > 0 && scrollY != 0.0) {
            int gx = leftPos + SakuraMemorialPatternProviderMenu.GRID_X;
            int gy = topPos + SakuraMemorialPatternProviderMenu.GRID_Y;
            if (isInside(mouseX, mouseY, gx - 2, gy - 2, 9 * 18 + 14, visibleRows * 18 + 4)) {
                int next = Mth.clamp(scrollRow + (scrollY > 0.0 ? -1 : 1), 0, maxScroll);
                if (next != scrollRow) {
                    scrollRow = next;
                    repositionSlots();
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
