package com.loliprincessnina.sakuramemorial.client.render;

import com.loliprincessnina.sakuramemorial.item.CryoSaberItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

/**
 * Renders both stacked status bars for {@link CryoSaberItem} flush against the bottom edge of the 16x16 slot
 * (width 13px starting at {@code x + 2}) with zero gap between bars so they never obscure the saber hilt:
 * <ul>
 *   <li>Top bar (Light Ice-Blue, Glacial Aether): {@code y + 13} (1px colored fill, flush above energy bar)</li>
 *   <li>Bottom bar (Sakura Pink, AE Energy): {@code y + 14} (1px colored fill + 1px black backing at {@code y + 15})</li>
 * </ul>
 */
public class CryoSaberItemDecorator implements IItemDecorator {

    private static final int BAR_WIDTH = 13;
    private static final int BAR_BG_COLOR = 0xFF000000;
    private static final int FLUID_BAR_COLOR = 0xFF5CEBFF;  // Light ice-blue
    private static final int ENERGY_BAR_COLOR = 0xFFFF8CC4; // Sakura pink

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        if (!(stack.getItem() instanceof CryoSaberItem saber)) {
            return false;
        }

        int fluid = CryoSaberItem.getStoredFluid(stack);
        int fluidWidth = Mth.clamp((int) Math.round(((double) fluid / CryoSaberItem.MAX_FLUID) * BAR_WIDTH), 0, BAR_WIDTH);

        double energyRatio = saber.getAECurrentPower(stack) / saber.getAEMaxPower(stack);
        int energyWidth = Mth.clamp((int) Math.round(energyRatio * BAR_WIDTH), 0, BAR_WIDTH);

        int x = xOffset + 2;
        int fluidY = yOffset + 13;
        int energyY = yOffset + 14;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);

        // Unified black backing from y + 13 to y + 16 (covers both bars + 1px bottom shadow at y + 15)
        guiGraphics.fill(RenderType.guiOverlay(), x, fluidY, x + BAR_WIDTH, energyY + 2, BAR_BG_COLOR);

        // Top bar: Glacial Aether (y + 13)
        if (fluidWidth > 0) {
            guiGraphics.fill(RenderType.guiOverlay(), x, fluidY, x + fluidWidth, fluidY + 1, FLUID_BAR_COLOR);
        }

        // Bottom bar: AE Energy (y + 14)
        if (energyWidth > 0) {
            guiGraphics.fill(RenderType.guiOverlay(), x, energyY, x + energyWidth, energyY + 1, ENERGY_BAR_COLOR);
        }

        guiGraphics.pose().popPose();
        return false;
    }
}
