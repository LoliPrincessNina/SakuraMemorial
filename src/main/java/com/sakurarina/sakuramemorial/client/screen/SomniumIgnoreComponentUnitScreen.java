package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SomniumIgnoreComponentUnitMenu;
import com.sakurarina.sakuramemorial.network.SetSomniumIgnoreFilterPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 54-slot (6x9) ghost item whitelist screen for the Somnium Planisphere Component-Ignore Unit.
 * Uses the unified Somnium Planisphere theme and left sidebar wing (GuideME help + Clear All).
 */
public class SomniumIgnoreComponentUnitScreen extends AbstractContainerScreen<SomniumIgnoreComponentUnitMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.ASTRAL;

    public SomniumIgnoreComponentUnitScreen(
            SomniumIgnoreComponentUnitMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, Component.translatable("gui.sakuramemorial.planisphere.ignore_unit.title"));
        this.imageWidth = SomniumIgnoreComponentUnitMenu.GUI_WIDTH;
        this.imageHeight = SomniumIgnoreComponentUnitMenu.GUI_HEIGHT;
        this.inventoryLabelY = SomniumIgnoreComponentUnitMenu.PLAYER_INV_Y - 11;
    }

    public Rect2i getGhostSlotRect(int slotIndex) {
        int col = slotIndex % 9;
        int row = slotIndex / 9;
        int sx = leftPos + SomniumIgnoreComponentUnitMenu.FILTER_X + col * 18;
        int sy = topPos + SomniumIgnoreComponentUnitMenu.FILTER_Y + row * 18;
        return new Rect2i(sx, sy, 18, 18);
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int helpTabY() {
        return topPos + 4;
    }

    private int clearTabY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    public int getWingHeight() {
        return (clearTabY() - topPos) + SakuraMachineScreen.TAB_SIZE + 6;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, THEME);

        // Left sidebar wing (GuideME ? + Clear All)
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), THEME);
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded()) {
            int hy = helpTabY();
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, hy, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, hy, sz, sz), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, tx, hy);
        }
        int cy = clearTabY();
        boolean hasAny = menu.getActiveFilterCount() > 0;
        boolean clearHov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, cy, sz, sz);
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, cy, sz, hasAny && clearHov, hasAny, THEME);
        MultiblockGuiDraw.drawSidebarIcon(g, tx, cy,
                hasAny ? MultiblockGuiDraw.IC_CLEAR_ON_C : MultiblockGuiDraw.IC_CLEAR_OFF_C,
                hasAny ? MultiblockGuiDraw.IC_CLEAR_ON_R : MultiblockGuiDraw.IC_CLEAR_OFF_R);

        // 6x9 Ghost Whitelist Grid
        for (int i = 0; i < SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS; i++) {
            int col = i % 9;
            int row = i / 9;
            int sx = leftPos + SomniumIgnoreComponentUnitMenu.FILTER_X + col * 18;
            int sy = topPos + SomniumIgnoreComponentUnitMenu.FILTER_Y + row * 18;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            boolean hovered = mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18;
            if (hovered) {
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x38E699D8);
            }

            ItemStack stack = menu.getSyncedSlotStack(i);
            if (!stack.isEmpty()) {
                g.renderItem(stack, sx + 1, sy + 1);
            }
        }

        // Player Inventory slots backdrop
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int sx = leftPos + SomniumIgnoreComponentUnitMenu.PLAYER_INV_X + col * 18;
                int sy = topPos + SomniumIgnoreComponentUnitMenu.PLAYER_INV_Y + row * 18;
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            }
        }
        for (int col = 0; col < 9; col++) {
            int sx = leftPos + SomniumIgnoreComponentUnitMenu.PLAYER_INV_X + col * 18;
            int sy = topPos + SomniumIgnoreComponentUnitMenu.PLAYER_INV_Y + 58;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String countStr = menu.getActiveFilterCount() + "/" + SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS;
        int cw = font.width(countStr);
        int maxTitleW = Math.max(40, imageWidth - cw - 20);
        String titleStr = MultiblockGuiDraw.truncPx(font, this.title.getString(), maxTitleW);
        g.drawString(font, titleStr, 8, 7, 0xFF3E2656, false);
        g.drawString(font, countStr, imageWidth - cw - 8, 7, 0xFF5A3B7A, false);

        g.drawString(font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xFF3E2656, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);

        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, helpTabY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.guide_help").withStyle(ChatFormatting.LIGHT_PURPLE)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, clearTabY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.planisphere.ignore_unit.clear")
                            .withStyle(ChatFormatting.RED)
            ), mouseX, mouseY);
            return;
        }

        for (int i = 0; i < SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS; i++) {
            Rect2i rect = getGhostSlotRect(i);
            if (mouseX >= rect.getX() && mouseX < rect.getX() + rect.getWidth()
                    && mouseY >= rect.getY() && mouseY < rect.getY() + rect.getHeight()) {
                ItemStack stack = menu.getSyncedSlotStack(i);
                List<Component> lines = new ArrayList<>();
                if (!stack.isEmpty()) {
                    lines.add(stack.getHoverName());
                    var id = menu.getSyncedSlotId(i);
                    if (id != null) {
                        lines.add(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_GRAY));
                    }
                    lines.add(Component.translatable("gui.sakuramemorial.planisphere.ignore_unit.slot_clear_hint")
                            .withStyle(ChatFormatting.GRAY));
                } else {
                    lines.add(Component.translatable("gui.sakuramemorial.planisphere.ignore_unit.slot_empty_hint")
                            .withStyle(ChatFormatting.GRAY));
                    lines.add(Component.translatable("gui.sakuramemorial.planisphere.ignore_unit.exclude_modules_hint")
                            .withStyle(ChatFormatting.DARK_PURPLE));
                }
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (button == 0 && GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, helpTabY(), sz, sz)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/somnium_planisphere.md");
            }
            return true;
        }
        if (button == 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, clearTabY(), sz, sz)) {
            PacketDistributor.sendToServer(new SetSomniumIgnoreFilterPayload(menu.containerId, -1, false, true, null));
            return true;
        }

        for (int i = 0; i < SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS; i++) {
            Rect2i rect = getGhostSlotRect(i);
            if (mouseX >= rect.getX() && mouseX < rect.getX() + rect.getWidth()
                    && mouseY >= rect.getY() && mouseY < rect.getY() + rect.getHeight()) {
                boolean clear = (button == 1);
                PacketDistributor.sendToServer(new SetSomniumIgnoreFilterPayload(menu.containerId, i, clear, false, null));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
