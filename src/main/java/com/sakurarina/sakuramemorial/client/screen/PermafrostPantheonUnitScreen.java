package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.client.gui.Icon;
import appeng.crafting.pattern.EncodedPatternItem;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonUnitMenu;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonRecipeResolver;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Calm frosted-glacier inventory screen for Permafrost Pantheon inventory units
 * (Pattern / Module 54-slot units and Item I/O 27-slot units) with AE2-style 4-length
 * scrolling ({@link GuiLengthMode}) and left GuideME (?) + Length sidebar wing.
 */
public class PermafrostPantheonUnitScreen extends AbstractContainerScreen<PermafrostPantheonUnitMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.PERMAFROST;
    private static final int GUI_W = 184;
    public static final int WING_H = 50;

    private int visibleRows = 4;
    private int scrollRow = 0;
    private int playerInvY = 104;
    private boolean draggingScrollbar = false;

    private boolean isScrollableUnit() {
        return menu.getUnitRows() > 3;
    }

    private int tabLenY() {
        return GuideMeBridge.isLoaded() ? 26 : 4;
    }

    public int getWingHeight() {
        int count = (GuideMeBridge.isLoaded() ? 1 : 0) + (isScrollableUnit() ? 1 : 0);
        return count == 0 ? 0 : (6 + count * 22);
    }

    public PermafrostPantheonUnitScreen(
            PermafrostPantheonUnitMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_W;
        this.imageHeight = menu.getGuiHeight();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = menu.getPlayerInvY() - 10;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private void applyLengthLayout() {
        int totalRows = menu.getUnitRows();
        if (isScrollableUnit()) {
            this.visibleRows = GuiLengthMode.get().computeRows(
                    2, 3, 4, 5, totalRows,
                    this.height, PermafrostPantheonUnitMenu.SLOT_START_Y + 98, 18
            );
        } else {
            this.visibleRows = totalRows;
        }
        int maxScroll = Math.max(0, totalRows - this.visibleRows);
        this.scrollRow = Mth.clamp(this.scrollRow, 0, maxScroll);

        this.playerInvY = PermafrostPantheonUnitMenu.SLOT_START_Y + this.visibleRows * 18 + 14;
        this.imageHeight = this.playerInvY + 82;
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.inventoryLabelY = this.playerInvY - 10;
        repositionSlots();
    }

    private void repositionSlots() {
        int totalRows = menu.getUnitRows();
        for (int row = 0; row < totalRows; row++) {
            int vr = row - scrollRow;
            boolean vis = vr >= 0 && vr < visibleRows;
            for (int col = 0; col < 9; col++) {
                Slot slot = menu.slots.get(row * 9 + col);
                if (vis) {
                    MultiblockGuiDraw.setSlotPos(slot,
                            PermafrostPantheonUnitMenu.SLOT_START_X + col * 18,
                            PermafrostPantheonUnitMenu.SLOT_START_Y + vr * 18);
                } else {
                    MultiblockGuiDraw.hideSlot(slot);
                }
            }
        }
        int base = totalRows * 9;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                MultiblockGuiDraw.setSlotPos(menu.slots.get(base + row * 9 + col),
                        PermafrostPantheonUnitMenu.SLOT_START_X + col * 18,
                        this.playerInvY + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            MultiblockGuiDraw.setSlotPos(menu.slots.get(base + 27 + col),
                    PermafrostPantheonUnitMenu.SLOT_START_X + col * 18,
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

        // Left sidebar wing: Help (?) [if loaded] + GUI Length [only on 54-slot scrollable units]
        int wh = getWingHeight();
        if (wh > 0) {
            MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, wh, THEME);
            int tx = tabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            if (GuideMeBridge.isLoaded()) {
                MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + 4, sz,
                        MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz), false, THEME);
                SakuraMachineScreen.drawHelpIcon(g, tx, topPos + 4);
            }
            if (isScrollableUnit()) {
                int ly = topPos + tabLenY();
                GuiLengthMode.drawButton(g, tx, ly, GuiLengthMode.isHit(mouseX, mouseY, tx, ly), THEME);
            }
        }

        PermafrostPantheonUnitKind kind = menu.getUnitKind();
        for (int vr = 0; vr < visibleRows; vr++) {
            int realRow = scrollRow + vr;
            for (int col = 0; col < 9; col++) {
                int sx = leftPos + PermafrostPantheonUnitMenu.SLOT_START_X + col * 18;
                int sy = topPos + PermafrostPantheonUnitMenu.SLOT_START_Y + vr * 18;
                MultiblockGuiDraw.drawSlotRecess(g, sx - 1, sy - 1, THEME);
                int idx = realRow * 9 + col;
                ItemStack slotStack = menu.getSlot(idx).getItem();
                if (kind == PermafrostPantheonUnitKind.PATTERN && !slotStack.isEmpty()) {
                    PermafrostPantheonRecipeResolver.PatternStatus st = menu.getPatternSlotStatus(idx);
                    int highlight = switch (st) {
                        case INVALID -> 0x88FF3344;          // Red: illegal / unsupported pattern
                        case MISSING_MODULE -> 0x88FFD033;   // Yellow: missing required module
                        case MISSING_CATALYST -> 0x88FF8822; // Orange: missing non-consumed catalyst
                        case VALID -> 0;
                    };
                    if (highlight != 0) {
                        g.fill(sx, sy, sx + 16, sy + 16, highlight);
                    }
                }
                if (slotStack.isEmpty()) {
                    if (kind == PermafrostPantheonUnitKind.PATTERN) {
                        Icon.BACKGROUND_BLANK_PATTERN.getBlitter().dest(sx, sy).opacity(0.65F).blit(g);
                    } else if (kind == PermafrostPantheonUnitKind.MODULE) {
                        drawModuleSlotOutline(g, sx, sy);
                    } else if (kind == PermafrostPantheonUnitKind.CATALYST) {
                        drawCatalystSlotOutline(g, sx, sy);
                    }
                }
            }
        }

        // Subtle scrollbar track on scrollable units
        int barX = leftPos + PermafrostPantheonUnitMenu.SLOT_START_X + 9 * 18 + 4;
        int barY = topPos + PermafrostPantheonUnitMenu.SLOT_START_Y - 1;
        int barH = visibleRows * 18;
        if (visibleRows < menu.getUnitRows()) {
            MultiblockGuiDraw.drawScrollbar(g, barX, barY, barH, menu.getUnitRows(), visibleRows, scrollRow,
                    0xFF6B8FB5, 0xFF7CEBFF, 0xFF3E9EE8);
        } else if (isScrollableUnit()) {
            g.fill(barX, barY, barX + 4, barY + barH, 0x336B8FB5);
        }

        MultiblockGuiDraw.drawPlayerInventorySlots(g,
                leftPos + PermafrostPantheonUnitMenu.SLOT_START_X - 1,
                topPos + playerInvY - 1, THEME);
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        if (slot.x <= MultiblockGuiDraw.HIDDEN_SLOT_POS / 2) {
            return;
        }
        boolean renderedCustom = false;
        if (menu.getUnitKind() == PermafrostPantheonUnitKind.PATTERN
                && slot instanceof PermafrostPantheonUnitMenu.PantheonUnitSlot pSlot
                && pSlot.isPatternSlot()
                && !hasShiftDown()) {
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
                    IPatternDetails details = PatternDetailsHelper.decodePattern(real, minecraft.level);
                    if (details != null && details.getPrimaryOutput() != null && details.getPrimaryOutput().what() != null) {
                        guiGraphics.pose().pushPose();
                        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
                        AEKeyRendering.drawInGui(minecraft, guiGraphics, slot.x, slot.y, details.getPrimaryOutput().what());
                        guiGraphics.pose().popPose();
                        renderedCustom = true;
                    }
                }
            }
        }
        if (!renderedCustom) {
            super.renderSlot(guiGraphics, slot);
        }
        // Crisp warning border & corner indicator ABOVE icon so opaque blocks never obscure status
        if (menu.getUnitKind() == PermafrostPantheonUnitKind.PATTERN
                && slot instanceof PermafrostPantheonUnitMenu.PantheonUnitSlot pSlot
                && pSlot.isPatternSlot()
                && slot.hasItem()) {
            var st = menu.getPatternSlotStatus(pSlot.getSlotIndex());
            if (st != PermafrostPantheonRecipeResolver.PatternStatus.VALID) {
                int col = switch (st) {
                    case INVALID -> 0xFFFF3344;
                    case MISSING_MODULE -> 0xFFFFD033;
                    case MISSING_CATALYST -> 0xFFFF8822;
                    default -> 0;
                };
                if (col != 0) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0.0F, 0.0F, 260.0F);
                    guiGraphics.renderOutline(slot.x, slot.y, 16, 16, col);
                    guiGraphics.fill(slot.x + 12, slot.y, slot.x + 16, slot.y + 4, col);
                    guiGraphics.pose().popPose();
                }
            }
        }
    }

    private void scrollFromMouseY(double mouseY) {
        int maxScroll = Math.max(0, menu.getUnitRows() - visibleRows);
        if (maxScroll <= 0) return;
        int barY = topPos + PermafrostPantheonUnitMenu.SLOT_START_Y - 1;
        int barH = Math.max(1, visibleRows * 18);
        double frac = Mth.clamp((mouseY - barY) / (double) barH, 0.0, 1.0);
        int next = Mth.clamp((int) Math.round(frac * maxScroll), 0, maxScroll);
        if (next != scrollRow) {
            scrollRow = next;
            repositionSlots();
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        int wh = getWingHeight();
        if (wh > 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, wh)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (isScrollableUnit() && (button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, topPos + tabLenY())) {
            GuiLengthMode.cycle(button == 1);
            applyLengthLayout();
            return true;
        }
        if (button == 0 && GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/permafrost_pantheon.md");
            }
            return true;
        }
        int barX = leftPos + PermafrostPantheonUnitMenu.SLOT_START_X + 9 * 18 + 3;
        int barY = topPos + PermafrostPantheonUnitMenu.SLOT_START_Y - 1;
        if (button == 0 && visibleRows < menu.getUnitRows()
                && MultiblockGuiDraw.isInside(mouseX, mouseY, barX, barY, 7, visibleRows * 18)) {
            draggingScrollbar = true;
            scrollFromMouseY(mouseY);
            return true;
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
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, menu.getUnitRows() - visibleRows);
        if (maxScroll > 0 && scrollY != 0.0) {
            int gx = leftPos + PermafrostPantheonUnitMenu.SLOT_START_X;
            int gy = topPos + PermafrostPantheonUnitMenu.SLOT_START_Y;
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
        int maxTitleW = imageWidth - 16;
        String raw = title.getString();
        if (font.width(raw) <= maxTitleW) {
            g.drawString(font, title, titleLabelX, titleLabelY, THEME.textDark(), false);
        } else {
            float sc = Math.max(0.70F, (float) maxTitleW / Math.max(1, font.width(raw)));
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, raw, Math.round(maxTitleW / sc)),
                    titleLabelX, titleLabelY + 1, sc, THEME.textDark(), false);
        }
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, THEME.textDark(), false);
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
        if (isScrollableUnit() && GuiLengthMode.isHit(mouseX, mouseY, tx, topPos + tabLenY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected java.util.List<Component> getTooltipFromContainerItem(ItemStack stack) {
        java.util.List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (menu.getUnitKind() == PermafrostPantheonUnitKind.PATTERN
                && this.hoveredSlot instanceof PermafrostPantheonUnitMenu.PantheonUnitSlot pSlot
                && pSlot.isPatternSlot()) {
            PermafrostPantheonRecipeResolver.PatternStatus status = menu.getPatternSlotStatus(pSlot.getSlotIndex());
            if (status != PermafrostPantheonRecipeResolver.PatternStatus.VALID) {
                java.util.List<Component> out = new java.util.ArrayList<>(lines);
                switch (status) {
                    case INVALID -> out.add(Component.translatable("gui.sakuramemorial.pantheon.pattern_status.invalid")
                            .withStyle(ChatFormatting.RED));
                    case MISSING_MODULE -> out.add(Component.translatable("gui.sakuramemorial.pantheon.pattern_status.missing_module")
                            .withStyle(ChatFormatting.YELLOW));
                    case MISSING_CATALYST -> out.add(Component.translatable("gui.sakuramemorial.pantheon.pattern_status.missing_catalyst")
                            .withStyle(ChatFormatting.GOLD));
                    default -> {
                    }
                }
                return out;
            }
        }
        return lines;
    }

    private static void drawModuleSlotOutline(GuiGraphics g, int sx, int sy) {
        int rim = 0x883F6380;
        int pin = 0x88B88C3D;
        g.fill(sx + 3, sy + 2, sx + 13, sy + 3, rim);
        g.fill(sx + 2, sy + 3, sx + 3, sy + 12, rim);
        g.fill(sx + 13, sy + 3, sx + 14, sy + 12, rim);
        g.fill(sx + 3, sy + 12, sx + 13, sy + 13, rim);
        g.fill(sx + 5, sy + 5, sx + 11, sy + 6, 0x553F6380);
        g.fill(sx + 5, sy + 9, sx + 11, sy + 10, 0x553F6380);
        g.fill(sx + 5, sy + 6, sx + 6, sy + 9, 0x553F6380);
        g.fill(sx + 10, sy + 6, sx + 11, sy + 9, 0x553F6380);
        g.fill(sx + 4, sy + 13, sx + 5, sy + 15, pin);
        g.fill(sx + 6, sy + 13, sx + 7, sy + 15, pin);
        g.fill(sx + 9, sy + 13, sx + 10, sy + 15, pin);
        g.fill(sx + 11, sy + 13, sx + 12, sy + 15, pin);
    }

    private static void drawCatalystSlotOutline(GuiGraphics g, int sx, int sy) {
        int rim = 0x88D98A38;
        int core = 0x55FFBE5C;
        g.fill(sx + 7, sy + 2, sx + 9, sy + 4, rim);
        g.fill(sx + 5, sy + 4, sx + 7, sy + 6, rim);
        g.fill(sx + 9, sy + 4, sx + 11, sy + 6, rim);
        g.fill(sx + 3, sy + 6, sx + 5, sy + 10, rim);
        g.fill(sx + 11, sy + 6, sx + 13, sy + 10, rim);
        g.fill(sx + 5, sy + 10, sx + 7, sy + 12, rim);
        g.fill(sx + 9, sy + 10, sx + 11, sy + 12, rim);
        g.fill(sx + 7, sy + 12, sx + 9, sy + 14, rim);
        g.fill(sx + 6, sy + 6, sx + 10, sy + 10, core);
    }
}
