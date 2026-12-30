package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.client.gui.Icon;
import appeng.crafting.pattern.EncodedPatternItem;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandPatternUnitMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Calm dusty-rose 54-slot inventory screen for <b>Sakura Wonderland Pattern Unit</b>
 * with AE2-style 4-length scrolling ({@link GuiLengthMode}), interactive scrollbar,
 * above-icon illegal-pattern indicators, hover explanation tooltips, and Quick Clear Illegal wing action.
 */
public class SakuraWonderlandPatternUnitScreen extends AbstractContainerScreen<SakuraWonderlandPatternUnitMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;
    private static final int GUI_W = 184;
    public static final int WING_H = 72;

    private int visibleRows = 4;
    private int scrollRow = 0;
    private int playerInvY = 104;
    private boolean draggingScrollbar = false;

    public SakuraWonderlandPatternUnitScreen(
            SakuraWonderlandPatternUnitMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_W;
        this.imageHeight = SakuraWonderlandPatternUnitMenu.GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = SakuraWonderlandPatternUnitMenu.PLAYER_INV_Y - 10;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int helpTabY() {
        return topPos + 4;
    }

    private int lenTabY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    private int clearTabY() {
        return lenTabY() + 22;
    }

    public int getWingHeight() {
        return (clearTabY() - topPos) + SakuraMachineScreen.TAB_SIZE + 6;
    }

    private int scrollbarX() {
        return leftPos + SakuraWonderlandPatternUnitMenu.SLOT_START_X + 9 * 18 + 4;
    }

    private int scrollbarY() {
        return topPos + SakuraWonderlandPatternUnitMenu.SLOT_START_Y - 1;
    }

    private int scrollbarH() {
        return visibleRows * 18;
    }

    private void applyLengthLayout() {
        int totalRows = SakuraWonderlandPatternUnitMenu.UNIT_ROWS;
        this.visibleRows = GuiLengthMode.get().computeRows(
                2, 3, 4, 5, totalRows,
                this.height, SakuraWonderlandPatternUnitMenu.SLOT_START_Y + 98, 18
        );
        int maxScroll = Math.max(0, totalRows - this.visibleRows);
        this.scrollRow = Mth.clamp(this.scrollRow, 0, maxScroll);

        this.playerInvY = SakuraWonderlandPatternUnitMenu.SLOT_START_Y + this.visibleRows * 18 + 14;
        this.imageHeight = this.playerInvY + 82;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.inventoryLabelY = this.playerInvY - 10;
        repositionSlots();
    }

    private void repositionSlots() {
        int totalRows = SakuraWonderlandPatternUnitMenu.UNIT_ROWS;
        for (int row = 0; row < totalRows; row++) {
            int vr = row - scrollRow;
            boolean vis = vr >= 0 && vr < visibleRows;
            for (int col = 0; col < 9; col++) {
                Slot slot = menu.slots.get(row * 9 + col);
                if (vis) {
                    MultiblockGuiDraw.setSlotPos(slot,
                            SakuraWonderlandPatternUnitMenu.SLOT_START_X + col * 18,
                            SakuraWonderlandPatternUnitMenu.SLOT_START_Y + vr * 18);
                } else {
                    MultiblockGuiDraw.hideSlot(slot);
                }
            }
        }
        int base = totalRows * 9;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                MultiblockGuiDraw.setSlotPos(menu.slots.get(base + row * 9 + col),
                        SakuraWonderlandPatternUnitMenu.SLOT_START_X + col * 18,
                        this.playerInvY + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            MultiblockGuiDraw.setSlotPos(menu.slots.get(base + 27 + col),
                    SakuraWonderlandPatternUnitMenu.SLOT_START_X + col * 18,
                    this.playerInvY + 58);
        }
    }

    @Override
    protected void init() {
        super.init();
        applyLengthLayout();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, THEME);

        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), THEME);
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded()) {
            int hy = helpTabY();
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, hy, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, hy, sz, sz), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, tx, hy);
        }
        int ly = lenTabY();
        GuiLengthMode.drawButton(g, tx, ly, GuiLengthMode.isHit(mouseX, mouseY, tx, ly), THEME);

        int cy = clearTabY();
        boolean hasIllegal = menu.hasAnyIllegalPattern();
        boolean clearHov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, cy, sz, sz);
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, cy, sz, hasIllegal && clearHov, hasIllegal, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, tx, cy,
                hasIllegal ? MultiblockGuiDraw.IC_CLEAR_ON_C : MultiblockGuiDraw.IC_CLEAR_OFF_C,
                hasIllegal ? MultiblockGuiDraw.IC_CLEAR_ON_R : MultiblockGuiDraw.IC_CLEAR_OFF_R);

        for (int vr = 0; vr < visibleRows; vr++) {
            int realRow = scrollRow + vr;
            for (int col = 0; col < 9; col++) {
                int sx = leftPos + SakuraWonderlandPatternUnitMenu.SLOT_START_X + col * 18;
                int sy = topPos + SakuraWonderlandPatternUnitMenu.SLOT_START_Y + vr * 18;
                MultiblockGuiDraw.drawSlotRecess(g, sx - 1, sy - 1, THEME);
                int idx = realRow * 9 + col;
                if (menu.isPatternSlotIllegal(idx)) {
                    g.fill(sx, sy, sx + 16, sy + 16, 0x66FF2238);
                }
                if (menu.getSlot(idx).getItem().isEmpty()) {
                    Icon.BACKGROUND_BLANK_PATTERN.getBlitter().dest(sx, sy).opacity(0.65F).blit(g);
                }
            }
        }

        int barX = scrollbarX();
        int barY = scrollbarY();
        int barH = scrollbarH();
        if (visibleRows < SakuraWonderlandPatternUnitMenu.UNIT_ROWS) {
            MultiblockGuiDraw.drawScrollbar(g, barX, barY, barH, SakuraWonderlandPatternUnitMenu.UNIT_ROWS,
                    visibleRows, scrollRow, 0xFF8C6275, 0xFFE68BB8, 0xFFC25E92);
        } else {
            g.fill(barX, barY, barX + 4, barY + barH, 0x448C6275);
        }

        MultiblockGuiDraw.drawPlayerInventorySlots(g,
                leftPos + SakuraWonderlandPatternUnitMenu.SLOT_START_X - 1,
                topPos + playerInvY - 1, THEME);
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        if (slot.x <= MultiblockGuiDraw.HIDDEN_SLOT_POS / 2) {
            return;
        }
        boolean renderedCustom = false;
        if (slot instanceof SakuraWonderlandPatternUnitMenu.WonderlandPatternSlot && !hasShiftDown()) {
            ItemStack real = slot.getItem();
            if (!real.isEmpty() && real.getItem() instanceof EncodedPatternItem<?> encodedPattern) {
                ItemStack out = encodedPattern.getOutput(real);
                if (!out.isEmpty()) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                    guiGraphics.renderItem(out, slot.x, slot.y, slot.x + slot.y * this.imageWidth);
                    guiGraphics.renderItemDecorations(this.font, out, slot.x, slot.y, null);
                    guiGraphics.pose().popPose();
                    renderedCustom = true;
                } else if (minecraft != null && minecraft.level != null) {
                    IPatternDetails decoded = PatternDetailsHelper.decodePattern(real, minecraft.level);
                    if (decoded != null && decoded.getPrimaryOutput() != null && decoded.getPrimaryOutput().what() != null) {
                        guiGraphics.pose().pushPose();
                        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                        AEKeyRendering.drawInGui(minecraft, guiGraphics, slot.x, slot.y, decoded.getPrimaryOutput().what());
                        guiGraphics.pose().popPose();
                        renderedCustom = true;
                    }
                }
            }
        }
        if (!renderedCustom) {
            super.renderSlot(guiGraphics, slot);
        }

        // Draw crisp red frame & warning badge ABOVE the rendered pattern icon so opaque textures never hide illegal state
        if (slot instanceof SakuraWonderlandPatternUnitMenu.WonderlandPatternSlot wps
                && menu.isPatternSlotIllegal(wps.getPatternIndex())) {
            int sx = slot.x;
            int sy = slot.y;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 260.0F);
            guiGraphics.fill(sx, sy, sx + 16, sy + 1, 0xFFFF3344);
            guiGraphics.fill(sx, sy + 15, sx + 16, sy + 16, 0xFFFF3344);
            guiGraphics.fill(sx, sy + 1, sx + 1, sy + 15, 0xFFFF3344);
            guiGraphics.fill(sx + 15, sy + 1, sx + 16, sy + 15, 0xFFFF3344);
            // Corner warning badge
            guiGraphics.fill(sx + 10, sy + 1, sx + 15, sy + 7, 0xEED8182C);
            guiGraphics.fill(sx + 12, sy + 2, sx + 13, sy + 4, 0xFFFFFFFF);
            guiGraphics.fill(sx + 12, sy + 5, sx + 13, sy + 6, 0xFFFFFFFF);
            guiGraphics.pose().popPose();
        }
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (this.hoveredSlot instanceof SakuraWonderlandPatternUnitMenu.WonderlandPatternSlot wps
                && menu.isPatternSlotIllegal(wps.getPatternIndex())) {
            List<Component> enriched = new ArrayList<>(lines);
            enriched.add(Component.translatable("gui.sakuramemorial.wonderland.pattern_status.illegal")
                    .withStyle(ChatFormatting.RED));
            return enriched;
        }
        return lines;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight())) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    private void updateScrollFromMouse(double mouseY) {
        int next = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                mouseY, scrollbarY(), scrollbarH(),
                SakuraWonderlandPatternUnitMenu.UNIT_ROWS, visibleRows);
        if (next != scrollRow) {
            scrollRow = next;
            repositionSlots();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        int ly = lenTabY();
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, ly)) {
            GuiLengthMode.cycle(button == 1);
            applyLengthLayout();
            return true;
        }
        if (button == 0) {
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, helpTabY(), sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/sakura_wonderland.md");
                }
                return true;
            }
            if (menu.hasAnyIllegalPattern() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, clearTabY(), sz, sz)) {
                if (minecraft != null && minecraft.gameMode != null) {
                    minecraft.gameMode.handleInventoryButtonClick(
                            menu.containerId, SakuraWonderlandPatternUnitMenu.BUTTON_CLEAR_ILLEGAL);
                }
                return true;
            }
            if (visibleRows < SakuraWonderlandPatternUnitMenu.UNIT_ROWS
                    && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, scrollbarX(), scrollbarY(), scrollbarH())) {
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
        int maxScroll = Math.max(0, SakuraWonderlandPatternUnitMenu.UNIT_ROWS - visibleRows);
        if (maxScroll > 0 && scrollY != 0.0) {
            int gx = leftPos + SakuraWonderlandPatternUnitMenu.SLOT_START_X;
            int gy = topPos + SakuraWonderlandPatternUnitMenu.SLOT_START_Y;
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, gx - 2, gy - 2, 9 * 18 + 14, visibleRows * 18 + 4)) {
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

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String titleStr = MultiblockGuiDraw.truncPx(font, title.getString(), imageWidth - 16);
        g.drawString(font, titleStr, titleLabelX, titleLabelY, THEME.textDark(), false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, THEME.textDark(), false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, helpTabY(), sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (GuiLengthMode.isHit(mouseX, mouseY, tx, lenTabY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, clearTabY(), sz, sz)) {
            int cnt = menu.getIllegalPatternCount();
            List<Component> tip = new ArrayList<>();
            tip.add(Component.translatable("gui.sakuramemorial.wonderland.clear_illegal_unit")
                    .withStyle(cnt > 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
            tip.add(Component.translatable(cnt > 0
                            ? "gui.sakuramemorial.wonderland.clear_illegal_unit.tip"
                            : "gui.sakuramemorial.wonderland.clear_illegal_unit.none", cnt)
                    .withStyle(ChatFormatting.GRAY));
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
