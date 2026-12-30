package com.sakurarina.sakuramemorial.client.screen;

import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.client.gui.Icon;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.core.localization.Tooltips;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared Quantum Link Chamber screen for all 4 multiblock Link Units.
 * Fixed compact height with GuideME (?) left wing shown only when GuideME is installed.
 */
public class MultiblockLinkScreen extends AbstractContainerScreen<MultiblockLinkMenu> {

    public static final int WING_H = 28;

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? WING_H : 0;
    }

    public MultiblockLinkScreen(MultiblockLinkMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = MultiblockLinkMenu.GUI_WIDTH;
        this.imageHeight = MultiblockLinkMenu.GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = MultiblockLinkMenu.PLAYER_INV_Y - 11;
    }

    private MultiblockGuiDraw.Theme resolveTheme() {
        return switch (menu.getTheme()) {
            case ASTRAL_SPIRE -> MultiblockGuiDraw.Theme.ASTRAL;
            case PERMAFROST_PANTHEON -> MultiblockGuiDraw.Theme.PERMAFROST;
            case SAKURA_WONDERLAND -> MultiblockGuiDraw.Theme.WONDERLAND;
            case SOMNIUM_PLANISPHERE -> MultiblockGuiDraw.Theme.SOMNIUM;
        };
    }

    private String resolveGuidePage() {
        return switch (menu.getTheme()) {
            case ASTRAL_SPIRE -> "sakuramemorial/multiblocks/astral_convergence_spire.md";
            case PERMAFROST_PANTHEON -> "sakuramemorial/multiblocks/permafrost_pantheon.md";
            case SAKURA_WONDERLAND -> "sakuramemorial/multiblocks/sakura_wonderland.md";
            case SOMNIUM_PLANISPHERE -> "sakuramemorial/multiblocks/somnium_planisphere.md";
        };
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = resolveTheme();
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);

        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, WING_H, theme);
            int tx = tabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + 4, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + 4);
        }

        // Single centered Quantum Entangled Singularity slot
        int sx = leftPos + MultiblockLinkMenu.SINGULARITY_SLOT_X;
        int sy = topPos + MultiblockLinkMenu.SINGULARITY_SLOT_Y;
        MultiblockGuiDraw.drawSlotRecess(g, sx - 1, sy - 1, theme);
        if (menu.getSlot(0).getItem().isEmpty()) {
            Icon.BACKGROUND_SINGULARITY.getBlitter().dest(sx, sy).opacity(0.8F).blit(g);
        }

        // Player inventory (3×9) + Hotbar (1×9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                MultiblockGuiDraw.drawSlotRecess(g,
                        leftPos + MultiblockLinkMenu.PLAYER_INV_X + col * 18 - 1,
                        topPos + MultiblockLinkMenu.PLAYER_INV_Y + row * 18 - 1,
                        theme);
            }
        }
        for (int col = 0; col < 9; col++) {
            MultiblockGuiDraw.drawSlotRecess(g,
                    leftPos + MultiblockLinkMenu.PLAYER_INV_X + col * 18 - 1,
                    topPos + MultiblockLinkMenu.HOTBAR_Y - 1,
                    theme);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        var theme = resolveTheme();
        g.drawString(font, title, titleLabelX, titleLabelY, theme.textDark(), false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, theme.textDark(), false);

        MultiblockQuantumLinkManager.Status status = menu.getLinkStatus();
        String statusKey = switch (status) {
            case UNFORMED -> "gui.sakuramemorial.link_unit.status.unformed";
            case NO_SINGULARITY -> "gui.sakuramemorial.link_unit.status.empty";
            case INVALID_SINGULARITY -> "gui.sakuramemorial.link_unit.status.invalid";
            case WAITING -> "gui.sakuramemorial.link_unit.status.waiting";
            case LINKED -> "gui.sakuramemorial.link_unit.status.linked";
            case CONFLICT -> "gui.sakuramemorial.link_unit.status.conflict";
        };
        int statusColor = switch (status) {
            case LINKED -> 0xFF28844A;
            case WAITING -> 0xFF9C6D14;
            case INVALID_SINGULARITY, CONFLICT -> 0xFFB82E3E;
            default -> theme.textDark();
        };

        Component statusText = Component.translatable(statusKey);
        int textX = (imageWidth - font.width(statusText)) / 2;
        g.drawString(font, statusText, textX, 60, statusColor, false);

        Component powerText = Component.translatable("gui.sakuramemorial.link_unit.power");
        int px = (imageWidth - font.width(powerText)) / 2;
        g.drawString(font, powerText, px, 21, theme.textDark(), false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY,
                guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop, SakuraMachineScreen.LEFT_WING_W, WING_H)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && GuideMeBridge.isLoaded()
                && MultiblockGuiDraw.isInside(mouseX, mouseY, tabX(), topPos + 4, SakuraMachineScreen.TAB_SIZE, SakuraMachineScreen.TAB_SIZE)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, resolveGuidePage());
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> tooltip = super.getTooltipFromContainerItem(stack);
        if (AEItems.QUANTUM_ENTANGLED_SINGULARITY.is(stack)
                && !QuantumBridgeBlockEntity.isValidEntangledSingularity(stack)) {
            tooltip = new ArrayList<>(tooltip);
            tooltip.add(Tooltips.of(GuiText.InvalidSingularity, Tooltips.RED));
        }
        return tooltip;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (GuideMeBridge.isLoaded()
                && MultiblockGuiDraw.isInside(mouseX, mouseY, tabX(), topPos + 4, SakuraMachineScreen.TAB_SIZE, SakuraMachineScreen.TAB_SIZE)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
