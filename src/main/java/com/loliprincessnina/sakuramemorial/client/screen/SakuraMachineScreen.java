package com.loliprincessnina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.machine.SideIoMode;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import com.loliprincessnina.sakuramemorial.network.ClearMachineTankPayload;
import com.loliprincessnina.sakuramemorial.network.ConfigureMachineIoPayload;
import com.loliprincessnina.sakuramemorial.network.InteractMachineTankPayload;
import com.loliprincessnina.sakuramemorial.network.MachineAeExportPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * AE2-styled screen for all 8 Sakura Memorial machines.
 * Renders:
 * - Main machine panel with Function Slot above the energy bar
 * - Attached 1 + 4 vertical upgrade sidebar on the right
 * - Right-side IO Configuration toggle button & collapsible 6-side IO panel (with neighbor block icons)
 * - Manual AE Export buttons (input / output) when AE Output Card is installed
 * - Clear Tank (X) buttons directly underneath each fluid and chemical tank
 * - Dynamic-capacity fluid tanks and always-drawn chemical tank slots on Sakura Phasor (tank logic conditional on Mekanism)
 * - Smooth arrow progress bar and exact-count tooltips on input/output slots
 */
public class SakuraMachineScreen extends AbstractContainerScreen<SakuraMachineMenu> {

    private static final int AE_TEXT_COLOR = 0x413F54;

    public static final int LEFT_WING_W = 24;
    public static final int LEFT_WING_H = 50;

    public static final int HELP_TAB_Y = 4;
    public static final int HELP_TAB_W = 18;
    public static final int HELP_TAB_H = 18;

    public static final int IO_TAB_Y = 26;
    public static final int IO_TAB_W = 18;
    public static final int IO_TAB_H = 18;

    public static final int IO_PANEL_W = 78;
    public static final int IO_PANEL_H = 98;
    private static final int IO_SLOT_SIZE = 20;
    private static final int IO_SLOT_STEP = 22;

    private static final int EXPORT_BTN_W = 14;
    private static final int EXPORT_BTN_H = 11;
    private static final int CLEAR_BTN_SIZE = 10;

    private final SakuraMachineType machineType;
    private final ResourceLocation texture;
    private boolean ioConfigOpen = false;

    private enum RelativeSide {
        TOP(1, 0, "top", "T"),
        LEFT(0, 1, "left", "L"),
        FRONT(1, 1, "front", "F"),
        RIGHT(2, 1, "right", "R"),
        BACK(0, 2, "back", "B"),
        BOTTOM(1, 2, "bottom", "D");

        final int col;
        final int row;
        final String key;
        final String shortLabel;

        RelativeSide(int col, int row, String key, String shortLabel) {
            this.col = col;
            this.row = row;
            this.key = key;
            this.shortLabel = shortLabel;
        }

        Direction toWorldDirection(Direction facing) {
            return switch (this) {
                case TOP -> Direction.UP;
                case BOTTOM -> Direction.DOWN;
                case FRONT -> facing;
                case BACK -> facing.getOpposite();
                case LEFT -> facing.getClockWise();
                case RIGHT -> facing.getCounterClockWise();
            };
        }
    }

    public SakuraMachineScreen(SakuraMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.machineType = menu.getMachineType();
        this.texture = machineType.getGuiTexture();
        this.imageWidth = machineType.getGuiWidth();
        this.imageHeight = machineType.getGuiHeight();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = machineType.getPlayerInvX();
        this.inventoryLabelY = machineType.getPlayerInvY() - 10;
    }

    /**
     * Sakura Phasor always draws its dual chemical tank slots inside the main GUI,
     * even when Mekanism is not installed (tank logic itself remains disabled without Mekanism).
     */
    private boolean hasChemicalSlots() {
        return machineType.hasChemicalSlots();
    }

    public boolean isIoConfigOpen() {
        return ioConfigOpen;
    }

    public int getIoPanelOffsetY() {
        return LEFT_WING_H + 2;
    }

    private int getIoTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getIoTabY() {
        return topPos + IO_TAB_Y;
    }

    private int getHelpTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getHelpTabY() {
        return topPos + HELP_TAB_Y;
    }

    private int getIoPanelX() {
        return leftPos - IO_PANEL_W;
    }

    private int getIoPanelY() {
        return topPos + getIoPanelOffsetY();
    }

    private int getAutoInBtnX() {
        return getIoPanelX() + 4;
    }

    private int getAutoOutBtnX() {
        return getIoPanelX() + 40;
    }

    private int getAutoBtnY() {
        return getIoPanelY() + 4;
    }

    private int getIoGridStartX() {
        return getIoPanelX() + 7;
    }

    private int getIoGridStartY() {
        return getIoPanelY() + 22;
    }

    private int getResetIoBtnX() {
        return getIoGridStartX() + 2 * IO_SLOT_STEP;
    }

    private int getResetIoBtnY() {
        return getIoGridStartY() + 2 * IO_SLOT_STEP;
    }

    private Direction getMachineFacing() {
        BlockState state = menu.getBlockEntity().getBlockState();
        if (state.hasProperty(SakuraMachineBlock.FACING)) {
            return state.getValue(SakuraMachineBlock.FACING);
        }
        return Direction.NORTH;
    }

    private int getExportPriorityBtnX() {
        return leftPos + machineType.getGuiWidth() - 50;
    }

    private int getExportInputBtnX() {
        return leftPos + machineType.getGuiWidth() - 34;
    }

    private int getExportOutputBtnX() {
        return leftPos + machineType.getGuiWidth() - 18;
    }

    private int getExportBtnY() {
        return topPos + 5;
    }

    private int getClearOffsetX() {
        return (machineType.getTankOuterWidth() - CLEAR_BTN_SIZE) / 2;
    }

    private int getFluidInClearX() {
        return leftPos + machineType.getFluidInX() + getClearOffsetX();
    }

    private int getFluidIn2ClearX() {
        return leftPos + machineType.getFluidIn2X() + getClearOffsetX();
    }

    private int getFluidInClearY() {
        return topPos + machineType.getFluidInY() + SakuraMachineType.TANK_OUTER_HEIGHT + 2;
    }

    private int getFluidOutClearX() {
        return leftPos + machineType.getFluidOutX() + getClearOffsetX();
    }

    private int getFluidOut2ClearX() {
        return leftPos + machineType.getFluidOut2X() + getClearOffsetX();
    }

    private int getFluidOutClearY() {
        return topPos + machineType.getFluidOutY() + SakuraMachineType.TANK_OUTER_HEIGHT + 2;
    }

    private int getChemInClearX() {
        return leftPos + machineType.getChemicalInX() + getClearOffsetX();
    }

    private int getChemIn2ClearX() {
        return leftPos + machineType.getChemicalIn2X() + getClearOffsetX();
    }

    private int getChemOutClearX() {
        return leftPos + machineType.getChemicalOutX() + getClearOffsetX();
    }

    private int getChemOut2ClearX() {
        return leftPos + machineType.getChemicalOut2X() + getClearOffsetX();
    }

    private int getChemClearY() {
        return topPos + machineType.getChemicalInY() + SakuraMachineType.TANK_OUTER_HEIGHT + 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int fullWidth = machineType.getGuiWidth() + SakuraMachineType.UPGRADE_PANEL_WIDTH;
        guiGraphics.blit(texture, leftPos, topPos, 0, 0, fullWidth, imageHeight,
                machineType.getGuiTextureWidth(), machineType.getGuiTextureHeight());

        renderEnergyBar(guiGraphics);
        renderProgressBar(guiGraphics);

        int fluidCapacity = menu.getBlockEntity().getEffectiveFluidCapacity();
        if (machineType.hasFluidInput()) {
            renderFluidTank(
                    guiGraphics,
                    leftPos + machineType.getFluidInX() + 1,
                    topPos + machineType.getFluidInY() + 1,
                    menu.getBlockEntity().getInputFluidTank().getFluid(),
                    fluidCapacity
            );
            drawClearButton(guiGraphics, getFluidInClearX(), getFluidInClearY(), mouseX, mouseY);
            if (machineType.hasDualFluidTanks()) {
                renderFluidTank(
                        guiGraphics,
                        leftPos + machineType.getFluidIn2X() + 1,
                        topPos + machineType.getFluidInY() + 1,
                        menu.getBlockEntity().getInputFluidTank2().getFluid(),
                        fluidCapacity
                );
                drawClearButton(guiGraphics, getFluidIn2ClearX(), getFluidInClearY(), mouseX, mouseY);
            }
        }
        if (machineType.hasFluidOutput()) {
            renderFluidTank(
                    guiGraphics,
                    leftPos + machineType.getFluidOutX() + 1,
                    topPos + machineType.getFluidOutY() + 1,
                    menu.getBlockEntity().getOutputFluidTank().getFluid(),
                    fluidCapacity
            );
            drawClearButton(guiGraphics, getFluidOutClearX(), getFluidOutClearY(), mouseX, mouseY);
            if (machineType.hasDualFluidTanks()) {
                renderFluidTank(
                        guiGraphics,
                        leftPos + machineType.getFluidOut2X() + 1,
                        topPos + machineType.getFluidOutY() + 1,
                        menu.getBlockEntity().getOutputFluidTank2().getFluid(),
                        fluidCapacity
                );
                drawClearButton(guiGraphics, getFluidOut2ClearX(), getFluidOutClearY(), mouseX, mouseY);
            }
        }

        if (machineType.hasGenericKeySlots()) {
            renderGenericKeyGrid(guiGraphics, leftPos + machineType.getGenericKeyInX(), topPos + machineType.getGenericKeyInY(),
                    menu.getBlockEntity().getInputGenericKeys());
            renderGenericKeyGrid(guiGraphics, leftPos + machineType.getGenericKeyOutX(), topPos + machineType.getGenericKeyOutY(),
                    menu.getBlockEntity().getOutputGenericKeys());
        }

        if (hasChemicalSlots()) {
            IPhasorChemicalHandler chem = menu.getBlockEntity().getChemicalHandler();
            renderSingleChemicalTank(
                    guiGraphics,
                    leftPos + machineType.getChemicalInX() + 1,
                    topPos + machineType.getChemicalInY() + 1,
                    chem,
                    IPhasorChemicalHandler.INPUT_TANK
            );
            drawClearButton(guiGraphics, getChemInClearX(), getChemClearY(), mouseX, mouseY);
            if (machineType.getChemicalOutX() >= 0) {
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalOutX() + 1,
                        topPos + machineType.getChemicalOutY() + 1,
                        chem,
                        IPhasorChemicalHandler.OUTPUT_TANK
                );
                drawClearButton(guiGraphics, getChemOutClearX(), getChemClearY(), mouseX, mouseY);
            }
            if (machineType.hasDualChemicalTanks()) {
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalIn2X() + 1,
                        topPos + machineType.getChemicalInY() + 1,
                        chem,
                        IPhasorChemicalHandler.INPUT_TANK_2
                );
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalOut2X() + 1,
                        topPos + machineType.getChemicalOutY() + 1,
                        chem,
                        IPhasorChemicalHandler.OUTPUT_TANK_2
                );
                drawClearButton(guiGraphics, getChemIn2ClearX(), getChemClearY(), mouseX, mouseY);
                drawClearButton(guiGraphics, getChemOut2ClearX(), getChemClearY(), mouseX, mouseY);
            }
        }

        drawLeftTabWing(guiGraphics);
        drawIoToggleTab(guiGraphics, mouseX, mouseY);
        if (GuideMeBridge.isLoaded()) {
            drawHelpTab(guiGraphics, mouseX, mouseY);
        }
        if (ioConfigOpen) {
            renderIoConfigPanel(guiGraphics, mouseX, mouseY);
        }

        if (menu.hasAeOutputCard()) {
            drawExportPriorityButton(guiGraphics, getExportPriorityBtnX(), getExportBtnY(),
                    menu.getBlockEntity().isAeExportFirst(), mouseX, mouseY);
            drawExportButton(guiGraphics, getExportInputBtnX(), getExportBtnY(), false, mouseX, mouseY);
            drawExportButton(guiGraphics, getExportOutputBtnX(), getExportBtnY(), true, mouseX, mouseY);
        }

        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            renderGeneratorStatus(guiGraphics);
        }
    }

    private void renderGeneratorStatus(GuiGraphics guiGraphics) {
        long totalAe = menu.getGeneratorAePerTick();
        String powerStr;
        int color;
        if (totalAe <= 0L) {
            powerStr = "0 AE/t";
            color = 0xFF777788;
        } else if (totalAe > 100L) {
            powerStr = "100 + " + MachineUpgradeStats.formatCompactNumber(totalAe - 100L) + " AE/t";
            color = 0xFF9C27B0;
        } else {
            powerStr = "100 AE/t";
            color = AE_TEXT_COLOR;
        }
        int rightPad = menu.hasAeOutputCard() ? 56 : 8;
        int tx = leftPos + machineType.getGuiWidth() - font.width(powerStr) - rightPad;
        int ty = topPos + 6;
        guiGraphics.drawString(font, powerStr, tx, ty, color, false);

        // Burn flame progress indicator to the left of the power readout
        int fx = tx - 12;
        int fy = ty;
        int maxProg = menu.getMaxProgress();
        int prog = menu.getProgress();
        guiGraphics.fill(fx, fy, fx + 9, fy + 9, 0xFF413F54);
        guiGraphics.fill(fx + 1, fy + 1, fx + 8, fy + 8, 0xFF2B2438);
        if (maxProg > 0 && prog > 0) {
            int fillH = Math.max(1, Math.min(7, (int) Math.round((prog / (double) maxProg) * 7.0)));
            guiGraphics.fillGradient(fx + 1, fy + 8 - fillH, fx + 8, fy + 8, 0xFFFFD54F, 0xFFFF5252);
        } else {
            // Subtle passive sakura spark
            guiGraphics.fill(fx + 3, fy + 5, fx + 6, fy + 8, 0xFFFF88C2);
        }
    }

    /**
     * Draws a seamless AE2-style left-side tab wing flush with topPos (matching the right upgrade panel),
     * protruding left of leftPos to house the Help (?) and IO/Priority square buttons.
     */
    public static void drawLeftTabWing(GuiGraphics guiGraphics, int leftPos, int topPos) {
        int wx = leftPos - LEFT_WING_W;
        int wy = topPos;
        int ww = LEFT_WING_W;
        int wh = LEFT_WING_H;

        // Outer border (rounded top-left & bottom-left corners) & Sakura Pink (#FFD9E7) panel fill
        guiGraphics.fill(wx + 1, wy, wx + ww + 2, wy + 1, 0xFF624252);
        guiGraphics.fill(wx + 1, wy + wh - 1, wx + ww + 1, wy + wh, 0xFF624252);
        guiGraphics.fill(wx, wy + 1, wx + 1, wy + wh - 1, 0xFF624252);
        guiGraphics.fill(wx + 1, wy + 1, wx + ww + 2, wy + wh - 1, 0xFFFFD9E7);
        // Top & left highlight
        guiGraphics.fill(wx + 1, wy + 1, wx + ww + 2, wy + 2, 0xFFFFF2F7);
        guiGraphics.fill(wx + 1, wy + 1, wx + 2, wy + wh - 2, 0xFFFFF2F7);
        // Bottom shadow
        guiGraphics.fill(wx + 2, wy + wh - 2, wx + ww + 1, wy + wh - 1, 0xFFCE98AE);
        // Inner corner junction with main panel's left edge
        guiGraphics.fill(wx + ww, wy + wh - 1, wx + ww + 1, wy + wh, 0xFF624252);
    }

    private void drawLeftTabWing(GuiGraphics guiGraphics) {
        drawLeftTabWing(guiGraphics, leftPos, topPos);
    }

    public static void drawAeSquareButton(GuiGraphics guiGraphics, int bx, int by, int size, boolean hovered, boolean active) {
        // Outer dark Sakura border
        guiGraphics.fill(bx, by, bx + size, by + size, 0xFF624252);
        // Inner raised Sakura Pink bevel
        int fillColor = active
                ? (hovered ? 0xFFE6B6DC : 0xFFD8A0CC)
                : (hovered ? 0xFFF2CEDD : 0xFFE5B8CA);
        guiGraphics.fill(bx + 1, by + 1, bx + size - 1, by + size - 1, fillColor);
        guiGraphics.fill(bx + 1, by + 1, bx + size - 2, by + 2, 0xFFFFF0F6);
        guiGraphics.fill(bx + 1, by + 1, bx + 2, by + size - 2, 0xFFFFF0F6);
        guiGraphics.fill(bx + 2, by + size - 2, bx + size - 1, by + size - 1, 0xFFB87F97);
        guiGraphics.fill(bx + size - 2, by + 2, bx + size - 1, by + size - 1, 0xFFB87F97);
    }

    public static void drawHelpIcon(GuiGraphics guiGraphics, int tx, int ty) {
        int[][] qPixels = {
                {6, 4}, {7, 4}, {8, 4}, {9, 4}, {10, 4},
                {5, 5}, {6, 5}, {10, 5}, {11, 5},
                {10, 6}, {11, 6},
                {9, 7}, {10, 7},
                {8, 8}, {9, 8},
                {8, 9}, {9, 9},
                {8, 11}, {9, 11},
                {8, 12}, {9, 12}
        };
        for (int[] p : qPixels) {
            guiGraphics.fill(tx + p[0] + 1, ty + p[1] + 1, tx + p[0] + 2, ty + p[1] + 2, 0xFF413F54);
        }
        for (int[] p : qPixels) {
            guiGraphics.fill(tx + p[0], ty + p[1], tx + p[0] + 1, ty + p[1] + 1, 0xFFFFFFFF);
        }
    }

    private void drawIoToggleTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getIoTabX();
        int ty = getIoTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, IO_TAB_W, IO_TAB_H);
        drawAeSquareButton(guiGraphics, tx, ty, IO_TAB_W, hovered, ioConfigOpen);

        // Crisp AE2-style 6-face cross grid icon (matching Crystal Pulverizer reference)
        int[][] cells = {
                {7, 3},          // Top
                {4, 6}, {7, 6}, {10, 6}, // Left, Front, Right
                {4, 9}, {7, 9}           // Back, Bottom
        };
        for (int[] c : cells) {
            int cx = tx + c[0];
            int cy = ty + c[1];
            guiGraphics.fill(cx + 1, cy + 1, cx + 3, cy + 3, 0xFF413F54); // drop shadow
            guiGraphics.fill(cx, cy, cx + 2, cy + 2, 0xFFFFFFFF);
        }

        // Small Auto-In / Auto-Out status accent pixels along bottom inside button
        if (menu.getBlockEntity().isAutoInput()) {
            guiGraphics.fill(tx + 3, ty + IO_TAB_H - 4, tx + 7, ty + IO_TAB_H - 2, SideIoMode.INPUT.getBorderColor());
        }
        if (menu.getBlockEntity().isAutoOutput()) {
            guiGraphics.fill(tx + 11, ty + IO_TAB_H - 4, tx + 15, ty + IO_TAB_H - 2, SideIoMode.OUTPUT.getBorderColor());
        }
    }

    private void drawHelpTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getHelpTabX();
        int ty = getHelpTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, HELP_TAB_W, HELP_TAB_H);
        drawAeSquareButton(guiGraphics, tx, ty, HELP_TAB_W, hovered, false);
        drawHelpIcon(guiGraphics, tx, ty);
    }

    private void renderIoConfigPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int px = getIoPanelX();
        int py = getIoPanelY();

        // Sakura Pink (#FFD9E7) IO panel background
        guiGraphics.fill(px, py, px + IO_PANEL_W, py + IO_PANEL_H, 0xFF624252);
        guiGraphics.fill(px + 1, py + 1, px + IO_PANEL_W, py + IO_PANEL_H - 1, 0xFFFFD9E7);
        guiGraphics.fill(px + 1, py + 1, px + IO_PANEL_W, py + 2, 0xFFFFF2F7);
        guiGraphics.fill(px + 1, py + 1, px + 2, py + IO_PANEL_H - 1, 0xFFFFF2F7);

        // Auto Input & Auto Output toggle buttons (pixel-art arrow + tray icons, no text)
        var be = menu.getBlockEntity();
        drawAutoToggleButton(guiGraphics, getAutoInBtnX(), getAutoBtnY(), 34, 14, false,
                be.isAutoInput(), SideIoMode.INPUT.getBorderColor(), mouseX, mouseY);
        drawAutoToggleButton(guiGraphics, getAutoOutBtnX(), getAutoBtnY(), 34, 14, true,
                be.isAutoOutput(), SideIoMode.OUTPUT.getBorderColor(), mouseX, mouseY);

        // 6-side slots displaying adjacent world blocks & mode border colors
        Direction facing = getMachineFacing();
        Level level = be.getLevel();
        BlockPos origin = be.getBlockPos();
        int gridX = getIoGridStartX();
        int gridY = getIoGridStartY();

        for (RelativeSide rel : RelativeSide.values()) {
            Direction worldDir = rel.toWorldDirection(facing);
            SideIoMode mode = be.getSideMode(worldDir);
            int sx = gridX + rel.col * IO_SLOT_STEP;
            int sy = gridY + rel.row * IO_SLOT_STEP;
            boolean hovered = isInside(mouseX, mouseY, sx, sy, IO_SLOT_SIZE, IO_SLOT_SIZE);

            // 2px mode-colored frame
            guiGraphics.fill(sx, sy, sx + IO_SLOT_SIZE, sy + IO_SLOT_SIZE, mode.getBorderColor());
            guiGraphics.fill(sx + 2, sy + 2, sx + IO_SLOT_SIZE - 2, sy + IO_SLOT_SIZE - 2, 0xFF565A6E);
            guiGraphics.fill(sx + 2, sy + 2, sx + IO_SLOT_SIZE - 2, sy + IO_SLOT_SIZE - 2, mode.getOverlayColor());

            // Render neighbor block icon at that direction
            if (level != null) {
                ItemStack neighborIcon = getNeighborBlockIcon(level, origin.relative(worldDir));
                if (!neighborIcon.isEmpty()) {
                    guiGraphics.renderItem(neighborIcon, sx + 2, sy + 2);
                }
            }

            // Corner relative direction tag (T/D/F/B/L/R)
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 210.0F);
            float scale = 0.55F;
            guiGraphics.pose().scale(scale, scale, 1.0F);
            guiGraphics.drawString(font, rel.shortLabel,
                    Math.round((sx + 2) / scale), Math.round((sy + 2) / scale), 0xFFFFFF, true);
            guiGraphics.pose().popPose();

            if (hovered) {
                guiGraphics.fill(sx + 2, sy + 2, sx + IO_SLOT_SIZE - 2, sy + IO_SLOT_SIZE - 2, 0x44FFFFFF);
            }
        }

        // Reset button in bottom-right cell of 3x3 grid (pixel-art circular reset arrow, no text)
        int rx = getResetIoBtnX();
        int ry = getResetIoBtnY();
        boolean resetHovered = isInside(mouseX, mouseY, rx, ry, IO_SLOT_SIZE, IO_SLOT_SIZE);
        guiGraphics.fill(rx, ry, rx + IO_SLOT_SIZE, ry + IO_SLOT_SIZE, 0xFF624252);
        guiGraphics.fill(rx + 1, ry + 1, rx + IO_SLOT_SIZE - 1, ry + IO_SLOT_SIZE - 1,
                resetHovered ? 0xFFF5A9BC : 0xFFE8BCCE);
        guiGraphics.fill(rx + 1, ry + 1, rx + IO_SLOT_SIZE - 2, ry + 2, 0xFFFFF0F6);
        guiGraphics.fill(rx + 1, ry + 1, rx + 2, ry + IO_SLOT_SIZE - 2, 0xFFFFF0F6);
        guiGraphics.fill(rx + 2, ry + IO_SLOT_SIZE - 2, rx + IO_SLOT_SIZE - 1, ry + IO_SLOT_SIZE - 1, 0xFFB87F97);
        guiGraphics.fill(rx + IO_SLOT_SIZE - 2, ry + 2, rx + IO_SLOT_SIZE - 1, ry + IO_SLOT_SIZE - 1, 0xFFB87F97);

        // Crisp 10x10 pixel-art circular reset arrow centered inside 20x20 button
        int[][] resetIcon = {
                // Arrowhead top-left
                {5, 6}, {6, 5}, {6, 6}, {6, 7}, {7, 4}, {7, 5}, {7, 6}, {7, 7}, {7, 8},
                // Top arc
                {8, 5}, {9, 5}, {10, 5}, {11, 5}, {12, 6},
                // Right arc
                {13, 7}, {13, 8}, {13, 9}, {13, 10}, {13, 11}, {13, 12},
                // Bottom arc
                {12, 13}, {11, 14}, {10, 14}, {9, 14}, {8, 14}, {7, 13},
                // Left lower tail
                {6, 12}, {6, 11}
        };
        int rShadow = resetHovered ? 0xFF8C1D36 : 0xFF624252;
        for (int[] p : resetIcon) {
            guiGraphics.fill(rx + p[0] + 1, ry + p[1] + 1, rx + p[0] + 2, ry + p[1] + 2, rShadow);
        }
        for (int[] p : resetIcon) {
            guiGraphics.fill(rx + p[0], ry + p[1], rx + p[0] + 1, ry + p[1] + 1, 0xFFFFFFFF);
        }

        // Color legend strip along bottom edge (Blue / Orange / Purple / Gray)
        int ly = py + IO_PANEL_H - 7;
        SideIoMode[] legendOrder = new SideIoMode[]{SideIoMode.INPUT, SideIoMode.OUTPUT, SideIoMode.BOTH, SideIoMode.NONE};
        for (int i = 0; i < legendOrder.length; i++) {
            int lx = px + 13 + i * 14;
            guiGraphics.fill(lx, ly, lx + 10, ly + 4, 0xFF624252);
            guiGraphics.fill(lx + 1, ly + 1, lx + 9, ly + 3, legendOrder[i].getBorderColor());
        }
    }

    private void drawAutoToggleButton(
            GuiGraphics guiGraphics, int x, int y, int w, int h,
            boolean isOutput, boolean active, int activeColor, int mouseX, int mouseY
    ) {
        boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
        guiGraphics.fill(x, y, x + w, y + h, 0xFF624252);
        int bg = active ? activeColor : (hovered ? 0xFFF2CEDD : 0xFFE5B8CA);
        guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        if (hovered && active) {
            guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x28FFFFFF);
        }
        // Raised AE2 bevel
        guiGraphics.fill(x + 1, y + 1, x + w - 2, y + 2, active ? 0x55FFFFFF : 0xFFFFF0F6);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + h - 2, active ? 0x55FFFFFF : 0xFFFFF0F6);
        guiGraphics.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, active ? 0x44000000 : 0xFFB87F97);
        guiGraphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, active ? 0x44000000 : 0xFFB87F97);

        // Centered pixel-art icon: Input = downward arrow into tray; Output = upward arrow out of tray
        int cx = x + w / 2;
        int[][] arrow = isOutput
                ? new int[][]{
                        {0, 2}, {-1, 3}, {0, 3}, {1, 3}, {-2, 4}, {0, 4}, {2, 4}, {0, 5}, {0, 6}, {0, 7}
                }
                : new int[][]{
                        {0, 2}, {0, 3}, {0, 4}, {0, 5}, {-2, 5}, {2, 5}, {-1, 6}, {0, 6}, {1, 6}, {0, 7}
                };
        int shadow = active ? 0x66000000 : 0xFF624252;
        for (int[] p : arrow) {
            guiGraphics.fill(cx + p[0] + 1, y + p[1] + 1, cx + p[0] + 2, y + p[1] + 2, shadow);
        }
        for (int[] p : arrow) {
            guiGraphics.fill(cx + p[0], y + p[1], cx + p[0] + 1, y + p[1] + 1, 0xFFFFFFFF);
        }

        // Bottom tray bar (colored with Input Blue / Output Orange when OFF, crisp white when ON)
        int trayCol = active ? 0xFFFFFFFF : activeColor;
        guiGraphics.fill(cx - 5, y + 8, cx - 4, y + 11, trayCol);
        guiGraphics.fill(cx + 5, y + 8, cx + 6, y + 11, trayCol);
        guiGraphics.fill(cx - 5, y + 10, cx + 6, y + 11, trayCol);
    }

    private static ItemStack getNeighborBlockIcon(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return ItemStack.EMPTY;
        }
        Item blockItem = state.getBlock().asItem();
        if (blockItem != Items.AIR) {
            return new ItemStack(blockItem);
        }
        Fluid fluid = state.getFluidState().getType();
        if (fluid != Fluids.EMPTY) {
            Item bucket = fluid.getBucket();
            if (bucket != Items.AIR) {
                return new ItemStack(bucket);
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Draws a crisp pixel-art AE Export Priority toggle button (distinguished strictly by icon shape, not color):
     * - AE Network First: ME Crystal Diamond Hub icon
     * - Machine IO First: Container Box + Outward Arrow (□→) icon
     */
    private void drawExportPriorityButton(GuiGraphics guiGraphics, int x, int y, boolean aeFirst, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, EXPORT_BTN_W, EXPORT_BTN_H);
        int w = EXPORT_BTN_W;
        int h = EXPORT_BTN_H;
        guiGraphics.fill(x, y, x + w, y + h, 0xFF624252);
        guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, hovered ? 0xFFC8E9F5 : 0xFFADD8E6);
        guiGraphics.fill(x + 1, y + 1, x + w - 2, y + 2, 0xFFE8F7FC);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + h - 2, 0xFFE8F7FC);
        guiGraphics.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, 0xFF7CA8BC);
        guiGraphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, 0xFF7CA8BC);

        int[][] icon = aeFirst
                ? new int[][]{
                        // ME Network Crystal / Diamond Hub
                        {6, 2}, {7, 2},
                        {5, 3}, {8, 3},
                        {4, 4}, {9, 4},
                        {3, 5}, {6, 5}, {7, 5}, {10, 5},
                        {4, 6}, {9, 6},
                        {5, 7}, {8, 7},
                        {6, 8}, {7, 8}
                }
                : new int[][]{
                        // Machine Box (left) + Outward Arrow (right): □→
                        {2, 3}, {3, 3}, {4, 3}, {5, 3}, {6, 3},
                        {2, 4}, {6, 4},
                        {2, 5}, {6, 5},
                        {2, 6}, {6, 6},
                        {2, 7}, {3, 7}, {4, 7}, {5, 7}, {6, 7},
                        {9, 3},
                        {8, 5}, {9, 5}, {10, 5}, {11, 5},
                        {10, 4}, {10, 6},
                        {9, 7}
                };
        for (int[] p : icon) {
            int sx = x + p[0] + 1;
            int sy = y + p[1] + 1;
            if (sx < x + w - 1 && sy < y + h - 1) {
                guiGraphics.fill(sx, sy, sx + 1, sy + 1, 0xFF567D90);
            }
        }
        for (int[] p : icon) {
            guiGraphics.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, 0xFFFFFFFF);
        }
    }

    /**
     * Draws a crisp pixel-art AE export button (no text):
     * pastel #ADD8E6 raised bevel + upward arrow + color-coded tray (Blue = Input, Orange = Output).
     */
    private void drawExportButton(GuiGraphics guiGraphics, int x, int y, boolean isOutput, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, EXPORT_BTN_W, EXPORT_BTN_H);
        int w = EXPORT_BTN_W;
        int h = EXPORT_BTN_H;
        // Raised AE2 mini-button in pastel #ADD8E6
        guiGraphics.fill(x, y, x + w, y + h, 0xFF624252);
        guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, hovered ? 0xFFC8E9F5 : 0xFFADD8E6);
        guiGraphics.fill(x + 1, y + 1, x + w - 2, y + 2, 0xFFE8F7FC);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + h - 2, 0xFFE8F7FC);
        guiGraphics.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, 0xFF7CA8BC);
        guiGraphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, 0xFF7CA8BC);

        // Upward export arrow (centered at x+6..x+7, y+2..y+6) with 1px dark drop shadow
        int[][] arrow = {
                {6, 2}, {7, 2},
                {5, 3}, {6, 3}, {7, 3}, {8, 3},
                {4, 4}, {6, 4}, {7, 4}, {9, 4},
                {6, 5}, {7, 5},
                {6, 6}, {7, 6}
        };
        for (int[] p : arrow) {
            guiGraphics.fill(x + p[0] + 1, y + p[1] + 1, x + p[0] + 2, y + p[1] + 2, 0xFF567D90);
        }
        for (int[] p : arrow) {
            guiGraphics.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, 0xFFFFFFFF);
        }

        // Color-coded tray at bottom (Blue = Input, Orange = Output, matching Side IO palette)
        int trayColor = isOutput ? SideIoMode.OUTPUT.getBorderColor() : SideIoMode.INPUT.getBorderColor();
        guiGraphics.fill(x + 3, y + 7, x + 4, y + 9, trayColor);
        guiGraphics.fill(x + 10, y + 7, x + 11, y + 9, trayColor);
        guiGraphics.fill(x + 3, y + 8, x + 11, y + 9, trayColor);
    }

    /**
     * Draws a crisp pixel-art Clear Tank button (no text):
     * Sakura Pink raised bevel + symmetrical 6x6 cross icon with drop shadow.
     */
    private void drawClearButton(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, CLEAR_BTN_SIZE, CLEAR_BTN_SIZE);
        int s = CLEAR_BTN_SIZE;
        guiGraphics.fill(x, y, x + s, y + s, 0xFF624252);
        guiGraphics.fill(x + 1, y + 1, x + s - 1, y + s - 1, hovered ? 0xFFF5A9BC : 0xFFE8BCCE);
        guiGraphics.fill(x + 1, y + 1, x + s - 2, y + 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + s - 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 2, y + s - 2, x + s - 1, y + s - 1, 0xFFB87F97);
        guiGraphics.fill(x + s - 2, y + 2, x + s - 1, y + s - 1, 0xFFB87F97);

        // Symmetrical 6x6 pixel-art cross (x+2..x+7, y+2..y+7) with drop shadow
        int shadowColor = hovered ? 0xFF8C1D36 : 0xFF624252;
        int iconColor = hovered ? 0xFFFFF5F8 : 0xFFFFFFFF;
        int[][] cross = {
                {2, 2}, {3, 3}, {4, 4}, {5, 5}, {6, 6}, {7, 7},
                {7, 2}, {6, 3}, {5, 4}, {4, 5}, {3, 6}, {2, 7}
        };
        for (int[] p : cross) {
            int sx = x + p[0] + 1;
            int sy = y + p[1] + 1;
            if (sx < x + s - 1 && sy < y + s - 1) {
                guiGraphics.fill(sx, sy, sx + 1, sy + 1, shadowColor);
            }
        }
        for (int[] p : cross) {
            guiGraphics.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, iconColor);
        }
    }

    private void renderEnergyBar(GuiGraphics guiGraphics) {
        int x = leftPos + machineType.getEnergyBarX() + 1;
        int y = topPos + machineType.getEnergyBarY() + 1;
        int w = 6;
        int h = machineType.getEnergyBarHeight() - 2;

        long stored = menu.getStoredEnergy();
        long max = menu.getMaxEnergy();
        if (stored <= 0L || max <= 0L) {
            return;
        }
        int fillHeight = Math.max(1, Math.min(h, (int) Math.round((stored / (double) max) * h)));
        int fillTop = y + (h - fillHeight);
        guiGraphics.fillGradient(x, fillTop, x + w, y + h, 0xFFFF88C2, 0xFF7B5CD6);
    }

    private void renderProgressBar(GuiGraphics guiGraphics) {
        int x = leftPos + machineType.getProgressX();
        int y = topPos + machineType.getProgressY();
        int progress = menu.getProgress();
        int max = menu.getMaxProgress();
        float ratio = (max > 0 && progress > 0) ? Math.min(1.0F, progress / (float) max) : 0.0F;
        drawProgressArrow(guiGraphics, x + 1, y + 2, ratio);
    }

    /**
     * Draws a 16x14 right-pointing progress arrow that fills smoothly from left to right.
     */
    public static void drawProgressArrow(GuiGraphics guiGraphics, int x, int y, float ratio) {
        int totalW = 16;
        int filledW = Math.round(totalW * Math.max(0.0F, Math.min(1.0F, ratio)));

        for (int dx = 0; dx < totalW; dx++) {
            int top;
            int bottom;
            if (dx < 9) {
                top = 4;
                bottom = 10;
            } else {
                int step = dx - 9;
                top = step;
                bottom = 14 - step;
            }
            if (bottom <= top) {
                continue;
            }
            guiGraphics.fill(x + dx, y + top, x + dx + 1, y + bottom, 0xFF7D829B);
            if (dx < filledW) {
                int color = interpolateColor(0xFFACE9FF, 0xFFFF7EB6, dx / (float) Math.max(1, totalW - 1));
                guiGraphics.fill(x + dx, y + top, x + dx + 1, y + bottom, color);
            }
        }
    }

    private static int interpolateColor(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void renderFluidTank(GuiGraphics guiGraphics, int x, int y, FluidStack fluid, int capacity) {
        int w = machineType.getTankOuterWidth() - 2;
        int h = SakuraMachineType.TANK_INNER_HEIGHT;
        if (!fluid.isEmpty() && capacity > 0) {
            IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
            ResourceLocation stillTex = ext.getStillTexture(fluid);
            if (stillTex != null) {
                TextureAtlasSprite sprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(stillTex);
                int tint = ext.getTintColor(fluid);
                float a = ((tint >> 24) & 0xFF) / 255.0F;
                float r = ((tint >> 16) & 0xFF) / 255.0F;
                float g = ((tint >> 8) & 0xFF) / 255.0F;
                float b = (tint & 0xFF) / 255.0F;
                if (a <= 0.01F) {
                    a = 1.0F;
                }

                int fillH = Math.max(1, Math.min(h, (int) Math.round((fluid.getAmount() / (double) capacity) * h)));
                int startY = y + h - fillH;

                RenderSystem.setShaderColor(r, g, b, a);
                int drawn = 0;
                while (drawn < fillH) {
                    int segH = Math.min(16, fillH - drawn);
                    guiGraphics.blit(x, startY + drawn, 0, w, segH, sprite);
                    drawn += segH;
                }
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }

        for (int tickY = y + 11; tickY < y + h; tickY += 12) {
            int lineW = (tickY == y + 35) ? Math.min(w - 1, 7) : Math.min(w - 2, 4);
            guiGraphics.fill(x, tickY, x + lineW, tickY + 1, 0xCC413F54);
        }
    }

    private void renderSingleChemicalTank(GuiGraphics guiGraphics, int x, int y, IPhasorChemicalHandler chem, int tank) {
        int w = machineType.getTankOuterWidth() - 2;
        int h = SakuraMachineType.TANK_INNER_HEIGHT;
        if (chem == null) {
            guiGraphics.fill(x, y, x + w, y + h, 0xFF6B7082);
        } else {
            long amount = chem.getChemicalAmount(tank);
            long capacity = chem.getTankCapacity(tank);
            if (amount > 0L && capacity > 0L && !chem.isTankEmpty(tank)) {
                int fillH = Math.max(1, Math.min(h, (int) Math.round((amount / (double) capacity) * h)));
                int tint = chem.getChemicalTint(tank);
                int color = 0xFF000000 | (tint & 0xFFFFFF);
                int topColor = 0xFF000000 | brighten(tint & 0xFFFFFF);
                guiGraphics.fillGradient(x, y + h - fillH, x + w, y + h, topColor, color);
            }
        }

        for (int tickY = y + 11; tickY < y + h; tickY += 12) {
            int lineW = (tickY == y + 35) ? Math.min(w - 1, 7) : Math.min(w - 2, 4);
            guiGraphics.fill(x, tickY, x + lineW, tickY + 1, 0xCC413F54);
        }
    }

    private static int brighten(int rgb) {
        int r = Math.min(255, ((rgb >> 16) & 0xFF) + 36);
        int g = Math.min(255, ((rgb >> 8) & 0xFF) + 36);
        int b = Math.min(255, (rgb & 0xFF) + 36);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Right-attached IO Config tab toggle
        if (button == 0 && isInside(mouseX, mouseY, getIoTabX(), getIoTabY(), IO_TAB_W, IO_TAB_H)) {
            this.ioConfigOpen = !this.ioConfigOpen;
            return true;
        }
        // Right-attached GuideME Help (?) tab
        if (button == 0 && GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), HELP_TAB_W, HELP_TAB_H)) {
            if (this.minecraft != null && this.minecraft.player != null) {
                GuideMeBridge.openMachinePage(this.minecraft.player, machineType.getId());
            }
            return true;
        }

        // Direct Fluid / Chemical tank interaction when holding a container item on cursor
        // Left-click = insert (input tanks only), Right-click = extract; normal = 1000 mB, Shift = max possible
        if ((button == 0 || button == 1) && !menu.getCarried().isEmpty()) {
            int clickedTank = findTankAt(mouseX, mouseY);
            if (clickedTank >= 0) {
                PacketDistributor.sendToServer(new InteractMachineTankPayload(
                        menu.containerId, clickedTank, button == 1, hasShiftDown()));
                return true;
            }
        }

        // Open 6-side IO Config Panel clicks
        if (ioConfigOpen && (button == 0 || button == 1)) {
            if (button == 0) {
                if (isInside(mouseX, mouseY, getAutoInBtnX(), getAutoBtnY(), 34, 14)) {
                    PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                            menu.containerId, ConfigureMachineIoPayload.ACTION_TOGGLE_AUTO_INPUT, 0));
                    return true;
                }
                if (isInside(mouseX, mouseY, getAutoOutBtnX(), getAutoBtnY(), 34, 14)) {
                    PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                            menu.containerId, ConfigureMachineIoPayload.ACTION_TOGGLE_AUTO_OUTPUT, 0));
                    return true;
                }
                if (isInside(mouseX, mouseY, getResetIoBtnX(), getResetIoBtnY(), IO_SLOT_SIZE, IO_SLOT_SIZE)) {
                    PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                            menu.containerId, ConfigureMachineIoPayload.ACTION_RESET_ALL, 0));
                    return true;
                }
            }
            Direction facing = getMachineFacing();
            int gridX = getIoGridStartX();
            int gridY = getIoGridStartY();
            for (RelativeSide rel : RelativeSide.values()) {
                int sx = gridX + rel.col * IO_SLOT_STEP;
                int sy = gridY + rel.row * IO_SLOT_STEP;
                if (isInside(mouseX, mouseY, sx, sy, IO_SLOT_SIZE, IO_SLOT_SIZE)) {
                    Direction worldDir = rel.toWorldDirection(facing);
                    int action = (button == 0)
                            ? ConfigureMachineIoPayload.ACTION_CYCLE_SIDE_NEXT
                            : ConfigureMachineIoPayload.ACTION_CYCLE_SIDE_PREV;
                    PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                            menu.containerId, action, worldDir.get3DDataValue()));
                    return true;
                }
            }
        }

        if (button == 0) {
            if (menu.hasAeOutputCard()) {
                if (isInside(mouseX, mouseY, getExportPriorityBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                    PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                            menu.containerId, ConfigureMachineIoPayload.ACTION_TOGGLE_AE_EXPORT_PRIORITY, 0));
                    return true;
                }
                if (isInside(mouseX, mouseY, getExportInputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                    PacketDistributor.sendToServer(new MachineAeExportPayload(menu.containerId, true));
                    return true;
                }
                if (isInside(mouseX, mouseY, getExportOutputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                    PacketDistributor.sendToServer(new MachineAeExportPayload(menu.containerId, false));
                    return true;
                }
            }
            if (machineType.hasFluidInput() && isInside(mouseX, mouseY, getFluidInClearX(), getFluidInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 0));
                return true;
            }
            if (machineType.hasDualFluidTanks() && isInside(mouseX, mouseY, getFluidIn2ClearX(), getFluidInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 4));
                return true;
            }
            if (machineType.hasFluidOutput() && isInside(mouseX, mouseY, getFluidOutClearX(), getFluidOutClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 1));
                return true;
            }
            if (machineType.hasDualFluidTanks() && isInside(mouseX, mouseY, getFluidOut2ClearX(), getFluidOutClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 5));
                return true;
            }
            if (hasChemicalSlots() && menu.getBlockEntity().getChemicalHandler() != null) {
                if (isInside(mouseX, mouseY, getChemInClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                    PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 2));
                    return true;
                }
                if (machineType.getChemicalOutX() >= 0
                        && isInside(mouseX, mouseY, getChemOutClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                    PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 3));
                    return true;
                }
                if (machineType.hasDualChemicalTanks()) {
                    if (isInside(mouseX, mouseY, getChemIn2ClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                        PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 6));
                        return true;
                    }
                    if (isInside(mouseX, mouseY, getChemOut2ClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                        PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, 7));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int findTankAt(double mouseX, double mouseY) {
        int tankOuterW = machineType.getTankOuterWidth();
        int tankOuterH = SakuraMachineType.TANK_OUTER_HEIGHT;
        if (machineType.hasFluidInput()) {
            if (isInside(mouseX, mouseY, leftPos + machineType.getFluidInX(), topPos + machineType.getFluidInY(), tankOuterW, tankOuterH)) {
                return 0;
            }
            if (machineType.hasDualFluidTanks()
                    && isInside(mouseX, mouseY, leftPos + machineType.getFluidIn2X(), topPos + machineType.getFluidInY(), tankOuterW, tankOuterH)) {
                return 4;
            }
        }
        if (machineType.hasFluidOutput()) {
            if (isInside(mouseX, mouseY, leftPos + machineType.getFluidOutX(), topPos + machineType.getFluidOutY(), tankOuterW, tankOuterH)) {
                return 1;
            }
            if (machineType.hasDualFluidTanks()
                    && isInside(mouseX, mouseY, leftPos + machineType.getFluidOut2X(), topPos + machineType.getFluidOutY(), tankOuterW, tankOuterH)) {
                return 5;
            }
        }
        if (hasChemicalSlots() && menu.getBlockEntity().getChemicalHandler() != null) {
            if (isInside(mouseX, mouseY, leftPos + machineType.getChemicalInX(), topPos + machineType.getChemicalInY(), tankOuterW, tankOuterH)) {
                return 2;
            }
            if (machineType.getChemicalOutX() >= 0
                    && isInside(mouseX, mouseY, leftPos + machineType.getChemicalOutX(), topPos + machineType.getChemicalOutY(), tankOuterW, tankOuterH)) {
                return 3;
            }
            if (machineType.hasDualChemicalTanks()) {
                if (isInside(mouseX, mouseY, leftPos + machineType.getChemicalIn2X(), topPos + machineType.getChemicalInY(), tankOuterW, tankOuterH)) {
                    return 6;
                }
                if (isInside(mouseX, mouseY, leftPos + machineType.getChemicalOut2X(), topPos + machineType.getChemicalOutY(), tankOuterW, tankOuterH)) {
                    return 7;
                }
            }
        }
        if (machineType.hasGenericKeySlots()) {
            int inX = leftPos + machineType.getGenericKeyInX();
            int inY = topPos + machineType.getGenericKeyInY();
            for (int i = 0; i < DistinctGenericKeyInv.SLOT_COUNT; i++) {
                int sx = inX + (i % 2) * 18;
                int sy = inY + (i / 2) * 18;
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    return 100 + i;
                }
            }
            int outX = leftPos + machineType.getGenericKeyOutX();
            int outY = topPos + machineType.getGenericKeyOutY();
            for (int i = 0; i < DistinctGenericKeyInv.SLOT_COUNT; i++) {
                int sx = outX + (i % 2) * 18;
                int sy = outY + (i / 2) * 18;
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    return 108 + i;
                }
            }
        }
        return -1;
    }

    private void renderGenericKeyGrid(GuiGraphics guiGraphics, int startX, int startY, @org.jetbrains.annotations.Nullable DistinctGenericKeyInv inv) {
        if (inv == null) {
            return;
        }
        for (int i = 0; i < inv.size(); i++) {
            GenericStack stack = inv.getStack(i);
            if (stack == null || stack.amount() <= 0L) {
                continue;
            }
            int sx = startX + (i % 2) * 18 + 1;
            int sy = startY + (i / 2) * 18 + 1;
            AEKeyRendering.drawInGui(minecraft, guiGraphics, sx, sy, stack.what());
            String label = stack.what().formatAmount(stack.amount(), AmountFormat.SLOT);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
            float scale = 0.5F;
            guiGraphics.pose().scale(scale, scale, 1.0F);
            int textW = font.width(label);
            int tx = Math.round((sx + 16) / scale) - textW;
            int ty = Math.round((sy + 16) / scale) - font.lineHeight;
            guiGraphics.drawString(font, label, tx, ty, 0xFFFFFF, true);
            guiGraphics.pose().popPose();
        }
    }

    private boolean renderGenericKeyGridTooltip(
            GuiGraphics guiGraphics,
            int startX,
            int startY,
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv inv,
            String headerKey,
            int mouseX,
            int mouseY
    ) {
        if (inv == null) {
            return false;
        }
        for (int i = 0; i < inv.size(); i++) {
            int sx = startX + (i % 2) * 18;
            int sy = startY + (i / 2) * 18;
            if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                GenericStack stack = inv.getStack(i);
                List<Component> lines = new ArrayList<>();
                lines.add(Component.translatable(headerKey).withStyle(ChatFormatting.GOLD));
                if (stack != null && stack.amount() > 0L) {
                    lines.add(stack.what().getDisplayName().copy().withStyle(ChatFormatting.WHITE));
                    lines.add(Component.literal(stack.what().formatAmount(stack.amount(), AmountFormat.FULL))
                            .withStyle(ChatFormatting.AQUA));
                } else {
                    lines.add(Component.translatable("gui.sakuramemorial.ae_key_empty").withStyle(ChatFormatting.GRAY));
                }
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        ItemStack stack = slot.getItem();
        if (!stack.isEmpty() && stack.getCount() > 99) {
            guiGraphics.renderItem(stack, slot.x, slot.y, slot.x + slot.y * this.imageWidth);
            String compact = MachineUpgradeStats.formatCompactNumber(stack.getCount());
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
            float scale = 0.65F;
            guiGraphics.pose().scale(scale, scale, 1.0F);
            int drawX = Math.round((slot.x + 16) / scale) - font.width(compact);
            int drawY = Math.round((slot.y + 16) / scale) - font.lineHeight + 1;
            guiGraphics.drawString(font, compact, drawX, drawY, 0xFFFFFF, true);
            guiGraphics.pose().popPose();
            return;
        }
        super.renderSlot(guiGraphics, slot);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outsideMain = super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
        boolean insideUpgrades = isInside(
                mouseX, mouseY,
                guiLeft + machineType.getGuiWidth(), guiTop,
                SakuraMachineType.UPGRADE_PANEL_WIDTH, SakuraMachineType.UPGRADE_PANEL_HEIGHT
        );
        boolean insideLeftWing = isInside(
                mouseX, mouseY,
                guiLeft - LEFT_WING_W, guiTop,
                LEFT_WING_W, LEFT_WING_H
        );
        boolean insideIoPanel = ioConfigOpen && isInside(
                mouseX, mouseY,
                guiLeft - IO_PANEL_W, guiTop + getIoPanelOffsetY(),
                IO_PANEL_W, IO_PANEL_H
        );
        return outsideMain && !insideUpgrades && !insideLeftWing && !insideIoPanel;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, AE_TEXT_COLOR, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, AE_TEXT_COLOR, false);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem() && menu.isInputOrOutputSlot(this.hoveredSlot)) {
            String exact = String.format(java.util.Locale.ROOT, "%,d", stack.getCount());
            lines.add(Component.translatable("gui.sakuramemorial.exact_count", exact)
                    .withStyle(ChatFormatting.YELLOW));
        }
        return lines;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderCustomTooltips(guiGraphics, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Empty Function Slot & Upgrade Slot Tooltips (only when slot is empty & cursor holds nothing)
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.getCarried().isEmpty()) {
            int slotIdx = this.hoveredSlot.index;
            if (slotIdx == menu.getFunctionSlotIndex() && machineType.getFunctionSlotX() >= 0) {
                renderEmptyFunctionSlotTooltip(guiGraphics, mouseX, mouseY);
                return;
            }
            if (slotIdx >= menu.getUpgradeStartIndex() && slotIdx < menu.getUpgradeEndIndex()) {
                int relSlot = slotIdx - menu.getUpgradeStartIndex();
                renderEmptyUpgradeSlotTooltip(guiGraphics, relSlot, mouseX, mouseY);
                return;
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR
                    && slotIdx >= menu.getInputStartIndex() && slotIdx < menu.getInputEndIndex()) {
                List<Component> lines = List.of(
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.title").withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.desc").withStyle(ChatFormatting.AQUA),
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.no_bucket").withStyle(ChatFormatting.RED)
                );
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }

        // IO Config toggle tab tooltip
        if (isInside(mouseX, mouseY, getIoTabX(), getIoTabY(), IO_TAB_W, IO_TAB_H)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.title"), mouseX, mouseY);
            return;
        }
        // GuideME Help (?) tab tooltip
        if (GuideMeBridge.isLoaded() && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), HELP_TAB_W, HELP_TAB_H)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }

        // Open 6-side IO Config panel tooltips
        if (ioConfigOpen) {
            var be = menu.getBlockEntity();
            if (isInside(mouseX, mouseY, getAutoInBtnX(), getAutoBtnY(), 34, 14)) {
                Component state = Component.translatable(be.isAutoInput() ? "gui.sakuramemorial.io.on" : "gui.sakuramemorial.io.off")
                        .withStyle(be.isAutoInput() ? ChatFormatting.BLUE : ChatFormatting.GRAY);
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.auto_input", state), mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getAutoOutBtnX(), getAutoBtnY(), 34, 14)) {
                Component state = Component.translatable(be.isAutoOutput() ? "gui.sakuramemorial.io.on" : "gui.sakuramemorial.io.off")
                        .withStyle(be.isAutoOutput() ? ChatFormatting.GOLD : ChatFormatting.GRAY);
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.auto_output", state), mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getResetIoBtnX(), getResetIoBtnY(), IO_SLOT_SIZE, IO_SLOT_SIZE)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.reset"), mouseX, mouseY);
                return;
            }
            Direction facing = getMachineFacing();
            Level level = be.getLevel();
            BlockPos origin = be.getBlockPos();
            int gridX = getIoGridStartX();
            int gridY = getIoGridStartY();
            for (RelativeSide rel : RelativeSide.values()) {
                int sx = gridX + rel.col * IO_SLOT_STEP;
                int sy = gridY + rel.row * IO_SLOT_STEP;
                if (isInside(mouseX, mouseY, sx, sy, IO_SLOT_SIZE, IO_SLOT_SIZE)) {
                    Direction worldDir = rel.toWorldDirection(facing);
                    SideIoMode mode = be.getSideMode(worldDir);
                    List<Component> lines = new ArrayList<>();
                    lines.add(Component.translatable(
                            "gui.sakuramemorial.io.side_header",
                            Component.translatable("gui.sakuramemorial.io.side." + rel.key),
                            Component.translatable("gui.sakuramemorial.io.dir." + worldDir.getSerializedName())
                    ).withStyle(ChatFormatting.WHITE));
                    lines.add(Component.translatable("gui.sakuramemorial.io.mode_line", mode.getDisplayName())
                            .withStyle(ChatFormatting.GRAY));
                    if (level != null) {
                        BlockState neighborState = level.getBlockState(origin.relative(worldDir));
                        Component blockName = neighborState.getBlock().getName();
                        lines.add(Component.translatable("gui.sakuramemorial.io.neighbor", blockName)
                                .withStyle(ChatFormatting.AQUA));
                    }
                    lines.add(Component.translatable("gui.sakuramemorial.io.click_hint")
                            .withStyle(ChatFormatting.DARK_GRAY));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                }
            }
        }

        // Manual AE Export & Priority button tooltips
        if (menu.hasAeOutputCard()) {
            if (isInside(mouseX, mouseY, getExportPriorityBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                boolean aeFirst = menu.getBlockEntity().isAeExportFirst();
                List<Component> lines = List.of(
                        Component.translatable(aeFirst
                                ? "gui.sakuramemorial.ae_export_priority.ae_first"
                                : "gui.sakuramemorial.ae_export_priority.io_first")
                                .withStyle(ChatFormatting.WHITE),
                        Component.translatable("gui.sakuramemorial.ae_export_priority.hint")
                                .withStyle(ChatFormatting.GRAY)
                );
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getExportInputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.export_input_ae"), mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getExportOutputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.export_output_ae"), mouseX, mouseY);
                return;
            }
        }

        // Clear tank (X) button tooltips
        if ((machineType.hasFluidInput() && isInside(mouseX, mouseY, getFluidInClearX(), getFluidInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE))
                || (machineType.hasFluidOutput() && isInside(mouseX, mouseY, getFluidOutClearX(), getFluidOutClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE))
                || (hasChemicalSlots() && menu.getBlockEntity().getChemicalHandler() != null
                && (isInside(mouseX, mouseY, getChemInClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)
                || isInside(mouseX, mouseY, getChemOutClearX(), getChemClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)))) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.clear_tank"), mouseX, mouseY);
            return;
        }

        // Energy bar tooltip
        if (isInside(mouseX, mouseY,
                leftPos + machineType.getEnergyBarX(),
                topPos + machineType.getEnergyBarY(),
                8, machineType.getEnergyBarHeight())) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.sakuramemorial.energy",
                    MachineUpgradeStats.formatCompactNumber(menu.getStoredEnergy()),
                    MachineUpgradeStats.formatCompactNumber(menu.getMaxEnergy())));
            lines.add(Component.translatable(menu.isGridPowered()
                    ? "gui.sakuramemorial.grid_online"
                    : "gui.sakuramemorial.grid_offline")
                    .withStyle(menu.isGridPowered() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            SakuraMachineMode mode = menu.getActiveMode();
            if (mode != null) {
                lines.add(Component.translatable("gui.sakuramemorial.current_mode", mode.getDisplayName())
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }

        // Progress bar tooltip (when JEI is loaded, progress is merged into JEI's clickable area tooltip to avoid overlap)
        if (!net.neoforged.fml.ModList.get().isLoaded("jei") && isInside(mouseX, mouseY,
                leftPos + machineType.getProgressX(),
                topPos + machineType.getProgressY(),
                18, 18)) {
            int max = menu.getMaxProgress();
            int prog = menu.getProgress();
            if (max > 0 && prog > 0) {
                int pct = Math.min(100, (prog * 100) / max);
                guiGraphics.renderTooltip(font, Component.literal(pct + "%"), mouseX, mouseY);
            }
            return;
        }

        // Fluid tank tooltips
        int tankOuterW = machineType.getTankOuterWidth();
        int tankOuterH = SakuraMachineType.TANK_OUTER_HEIGHT;
        int fluidCapacity = menu.getBlockEntity().getEffectiveFluidCapacity();
        if (machineType.hasFluidInput() && isInside(mouseX, mouseY,
                leftPos + machineType.getFluidInX(),
                topPos + machineType.getFluidInY(),
                tankOuterW, tankOuterH)) {
            renderFluidTooltip(guiGraphics, menu.getBlockEntity().getInputFluidTank().getFluid(),
                    fluidCapacity, "gui.sakuramemorial.fluid_input", mouseX, mouseY);
            return;
        }
        if (machineType.hasDualFluidTanks() && isInside(mouseX, mouseY,
                leftPos + machineType.getFluidIn2X(),
                topPos + machineType.getFluidInY(),
                tankOuterW, tankOuterH)) {
            renderFluidTooltip(guiGraphics, menu.getBlockEntity().getInputFluidTank2().getFluid(),
                    fluidCapacity, "gui.sakuramemorial.fluid_input", mouseX, mouseY);
            return;
        }
        if (machineType.hasFluidOutput() && isInside(mouseX, mouseY,
                leftPos + machineType.getFluidOutX(),
                topPos + machineType.getFluidOutY(),
                tankOuterW, tankOuterH)) {
            renderFluidTooltip(guiGraphics, menu.getBlockEntity().getOutputFluidTank().getFluid(),
                    fluidCapacity, "gui.sakuramemorial.fluid_output", mouseX, mouseY);
            return;
        }
        if (machineType.hasDualFluidTanks() && isInside(mouseX, mouseY,
                leftPos + machineType.getFluidOut2X(),
                topPos + machineType.getFluidOutY(),
                tankOuterW, tankOuterH)) {
            renderFluidTooltip(guiGraphics, menu.getBlockEntity().getOutputFluidTank2().getFluid(),
                    fluidCapacity, "gui.sakuramemorial.fluid_output", mouseX, mouseY);
            return;
        }

        // Dreamweaver 2x4 generic AEKey slot tooltips
        if (machineType.hasGenericKeySlots()) {
            if (renderGenericKeyGridTooltip(guiGraphics, leftPos + machineType.getGenericKeyInX(),
                    topPos + machineType.getGenericKeyInY(), menu.getBlockEntity().getInputGenericKeys(),
                    "gui.sakuramemorial.ae_key_input", mouseX, mouseY)) {
                return;
            }
            if (renderGenericKeyGridTooltip(guiGraphics, leftPos + machineType.getGenericKeyOutX(),
                    topPos + machineType.getGenericKeyOutY(), menu.getBlockEntity().getOutputGenericKeys(),
                    "gui.sakuramemorial.ae_key_output", mouseX, mouseY)) {
                return;
            }
        }

        // Chemical tank tooltips (always drawn inside Sakura Phasor; shows "Requires Mekanism" when Mekanism is absent)
        if (hasChemicalSlots()) {
            IPhasorChemicalHandler chem = menu.getBlockEntity().getChemicalHandler();
            if (isInside(mouseX, mouseY,
                    leftPos + machineType.getChemicalInX(),
                    topPos + machineType.getChemicalInY(),
                    tankOuterW, tankOuterH)) {
                renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.INPUT_TANK,
                        "gui.sakuramemorial.chemical_input", mouseX, mouseY);
                return;
            }
            if (machineType.getChemicalOutX() >= 0 && isInside(mouseX, mouseY,
                    leftPos + machineType.getChemicalOutX(),
                    topPos + machineType.getChemicalOutY(),
                    tankOuterW, tankOuterH)) {
                renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.OUTPUT_TANK,
                        "gui.sakuramemorial.chemical_output", mouseX, mouseY);
                return;
            }
            if (machineType.hasDualChemicalTanks()) {
                if (isInside(mouseX, mouseY,
                        leftPos + machineType.getChemicalIn2X(),
                        topPos + machineType.getChemicalInY(),
                        tankOuterW, tankOuterH)) {
                    renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.INPUT_TANK_2,
                            "gui.sakuramemorial.chemical_input", mouseX, mouseY);
                    return;
                }
                if (isInside(mouseX, mouseY,
                        leftPos + machineType.getChemicalOutX(),
                        topPos + machineType.getChemicalOutY(),
                        tankOuterW, tankOuterH)) {
                    renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.OUTPUT_TANK,
                            "gui.sakuramemorial.chemical_output", mouseX, mouseY);
                    return;
                }
                if (isInside(mouseX, mouseY,
                        leftPos + machineType.getChemicalOut2X(),
                        topPos + machineType.getChemicalOutY(),
                        tankOuterW, tankOuterH)) {
                    renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.OUTPUT_TANK_2,
                            "gui.sakuramemorial.chemical_output", mouseX, mouseY);
                }
            }
        }
    }

    private void renderEmptyFunctionSlotTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.sakuramemorial.slot.function.title").withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("gui.sakuramemorial.slot.function.accepts").withStyle(ChatFormatting.GRAY));

        boolean acceptsMolds = false;
        boolean acceptsPresses = false;
        List<Component> moduleNames = new ArrayList<>();

        for (var deferredItem : ModItems.ALL_ITEMS) {
            ItemStack st = new ItemStack(deferredItem.get());
            if (!machineType.isFunctionItemAllowed(st)) {
                continue;
            }
            if (st.is(ModTags.Items.MOLDS)) {
                acceptsMolds = true;
            } else if (st.is(ModTags.Items.PRESSES)) {
                acceptsPresses = true;
            } else {
                moduleNames.add(deferredItem.get().getDescription());
            }
        }

        if (acceptsPresses) {
            lines.add(Component.literal("• ")
                    .append(Component.translatable("gui.sakuramemorial.slot.function.presses"))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (acceptsMolds) {
            lines.add(Component.literal("• ")
                    .append(Component.translatable("gui.sakuramemorial.slot.function.molds"))
                    .withStyle(ChatFormatting.AQUA));
        }

        int maxShown = 10;
        for (int i = 0; i < Math.min(moduleNames.size(), maxShown); i++) {
            lines.add(Component.literal("• ").append(moduleNames.get(i)).withStyle(ChatFormatting.AQUA));
        }
        if (moduleNames.size() > maxShown) {
            lines.add(Component.translatable("gui.sakuramemorial.slot.function.more", moduleNames.size() - maxShown)
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        if (machineType == SakuraMachineType.SAKURA_REFLUENTOR) {
            lines.add(Component.literal("• ")
                    .append(Component.translatable("gui.sakuramemorial.slot.function.world_triggers"))
                    .withStyle(ChatFormatting.AQUA));
        }

        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void renderEmptyUpgradeSlotTooltip(GuiGraphics guiGraphics, int relSlot, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        if (relSlot == MachineUpgradeStats.AE_OUTPUT_SLOT) {
            lines.add(Component.translatable("gui.sakuramemorial.slot.ae_output.title").withStyle(ChatFormatting.GOLD));
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.AE_OUTPUT_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        ModItems.AE_OUTPUT_CARD.get().getDescription().copy().withStyle(ChatFormatting.AQUA),
                        1
                ).withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("gui.sakuramemorial.jade.none").withStyle(ChatFormatting.GRAY));
            }
        } else {
            int maxGeneral = MachineUpgradeStats.TOTAL_UPGRADE_SLOTS - MachineUpgradeStats.GENERAL_UPGRADE_START;
            lines.add(Component.translatable("gui.sakuramemorial.slot.upgrade.title").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("gui.sakuramemorial.slot.upgrade.accepts").withStyle(ChatFormatting.GRAY));

            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.ACCELERATION_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.acceleration").withStyle(ChatFormatting.AQUA),
                        maxGeneral
                ).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.PARALLEL_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.parallel").withStyle(ChatFormatting.AQUA),
                        maxGeneral
                ).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.ENERGY_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.energy").withStyle(ChatFormatting.AQUA),
                        maxGeneral
                ).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.CAPACITY_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.capacity").withStyle(ChatFormatting.AQUA),
                        maxGeneral
                ).withStyle(ChatFormatting.GRAY));
            }
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void renderFluidTooltip(GuiGraphics guiGraphics, FluidStack fluid, int capacity, String headerKey, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(headerKey).withStyle(ChatFormatting.GRAY));
        if (fluid.isEmpty()) {
            lines.add(Component.translatable("gui.sakuramemorial.fluid_empty",
                    MachineUpgradeStats.formatCompactNumber(capacity)));
        } else {
            lines.add(fluid.getHoverName());
            lines.add(Component.literal(MachineUpgradeStats.formatCompactNumber(fluid.getAmount())
                    + " / " + MachineUpgradeStats.formatCompactNumber(capacity) + " mB")
                    .withStyle(ChatFormatting.AQUA));
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void renderChemicalTooltip(GuiGraphics guiGraphics, IPhasorChemicalHandler chem, int tank, String headerKey, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(headerKey).withStyle(ChatFormatting.GRAY));
        if (chem == null) {
            lines.add(Component.translatable("gui.sakuramemorial.requires_mekanism").withStyle(ChatFormatting.RED));
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
        long capacity = chem.getTankCapacity(tank);
        if (chem.isTankEmpty(tank)) {
            lines.add(Component.translatable("gui.sakuramemorial.fluid_empty",
                    MachineUpgradeStats.formatCompactNumber(capacity)));
        } else {
            Component name = chem.getChemicalDisplayName(tank);
            if (name != null) {
                lines.add(name);
            }
            lines.add(Component.literal(MachineUpgradeStats.formatCompactNumber(chem.getChemicalAmount(tank))
                    + " / " + MachineUpgradeStats.formatCompactNumber(capacity) + " mB")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
