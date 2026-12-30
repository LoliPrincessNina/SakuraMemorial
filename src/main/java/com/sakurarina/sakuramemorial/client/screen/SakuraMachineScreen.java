package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.block.SakuraMachineBlock;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.machine.MachineUpgradeStats;
import com.sakurarina.sakuramemorial.machine.RedstoneControlMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.machine.SideIoMode;
import com.sakurarina.sakuramemorial.util.ModTags;
import com.sakurarina.sakuramemorial.menu.SakuraMachineMenu;
import com.sakurarina.sakuramemorial.network.ClearMachineTankPayload;
import com.sakurarina.sakuramemorial.network.ConfigureMachineIoPayload;
import com.sakurarina.sakuramemorial.network.InteractMachineTankPayload;
import com.sakurarina.sakuramemorial.network.MachineAeExportPayload;
import com.sakurarina.sakuramemorial.network.SetMachineWhitelistPayload;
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
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * AE2-styled screen for all 8 Sakura Memorial machines.
 * Renders:
 * - Main machine panel with Function Slot above the energy bar
 * - Attached 1 + 4 vertical upgrade sidebar on the right
 * - Right-side IO Configuration toggle button & collapsible 6-side IO panel
 * (with neighbor block icons)
 * - Manual AE Export buttons (input / output) when AE Output Card is installed
 * - Clear Tank (X) buttons directly underneath each fluid and chemical tank
 * - Dynamic-capacity fluid tanks and always-drawn chemical tank slots on Sakura
 * Phasor (tank logic conditional on Mekanism)
 * - Smooth arrow progress bar and exact-count tooltips on input/output slots
 */
public class SakuraMachineScreen extends AbstractContainerScreen<SakuraMachineMenu> {

    private static final int AE_TEXT_COLOR = 0x3A3142;

    public static final int TAB_SIZE = 18;
    public static final int LEFT_WING_W = 24;
    public static final int LEFT_WING_H = 72; // For SakuraMemorialDriveScreen (3 tabs: Help, Length, Priority)

    public static final int HELP_TAB_Y = 4;
    public static final int HELP_TAB_W = 18;
    public static final int HELP_TAB_H = 18;

    public static final int LENGTH_TAB_Y = 26;

    public static final int IO_TAB_Y = 48; // For SakuraMemorialDriveScreen Priority tab (below Length)
    public static final int IO_TAB_W = 18;
    public static final int IO_TAB_H = 18;

    // Machine 4-tab sidebar order: [optional Help (?)] -> Redstone Mode -> IO
    // Config -> Whitelist
    public static final int MACHINE_WING_H_WITH_HELP = 94;
    public static final int MACHINE_WING_H_NO_HELP = 72;

    public static final int IO_PANEL_W = 78;
    public static final int IO_PANEL_H = 98;
    private static final int IO_SLOT_SIZE = 20;
    private static final int IO_SLOT_STEP = 22;

    public static final int WHITELIST_PANEL_W = 84;
    public static final int WHITELIST_PANEL_H = 102;
    private static final int WHITELIST_PAD = 6;
    private static final int WHITELIST_SLOT_STEP = 18;
    private static final int WHITELIST_MATCH_BTN_W = 72;
    private static final int WHITELIST_MATCH_BTN_H = 14;

    private static final int AUTO_BALANCE_BTN_SIZE = 14;
    private static final long CLEAR_CONFIRM_WINDOW_MS = 3000L;

    private static final int EXPORT_BTN_W = 14;
    private static final int EXPORT_BTN_H = 11;
    private static final int CLEAR_BTN_SIZE = 10;

    private final SakuraMachineType machineType;
    private final ResourceLocation texture;
    private boolean ioConfigOpen = false;
    private boolean whitelistOpen = false;
    private int pendingClearTankKind = -1;
    private long pendingClearExpireMs = 0L;

    private enum RelativeSide {
        TOP(1, 0, "top"),
        LEFT(0, 1, "left"),
        FRONT(1, 1, "front"),
        RIGHT(2, 1, "right"),
        BACK(0, 2, "back"),
        BOTTOM(1, 2, "bottom");

        final int col;
        final int row;
        final String key;

        RelativeSide(int col, int row, String key) {
            this.col = col;
            this.row = row;
            this.key = key;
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
     * even when Mekanism is not installed (tank logic itself remains disabled
     * without Mekanism).
     */
    private boolean hasChemicalSlots() {
        return machineType.hasChemicalSlots();
    }

    public boolean isIoConfigOpen() {
        return ioConfigOpen;
    }

    public boolean isWhitelistOpen() {
        return whitelistOpen;
    }

    public int getTopLeftWingHeight() {
        return GuideMeBridge.isLoaded() ? MACHINE_WING_H_WITH_HELP : MACHINE_WING_H_NO_HELP;
    }

    public int getIoPanelOffsetY() {
        return Math.max(4, Math.min(getTopLeftWingHeight() + 2, imageHeight - IO_PANEL_H));
    }

    public int getWhitelistPanelOffsetY() {
        return Math.max(4, Math.min(getTopLeftWingHeight() + 2, imageHeight - WHITELIST_PANEL_H));
    }

    private int getHelpTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getHelpTabY() {
        return topPos + HELP_TAB_Y;
    }

    private int getRedstoneTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getRedstoneTabY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    private int getIoTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getIoTabY() {
        return getRedstoneTabY() + 22;
    }

    private int getWhitelistTabX() {
        return leftPos - LEFT_WING_W + 4;
    }

    private int getWhitelistTabY() {
        return getIoTabY() + 22;
    }

    private int getIoPanelX() {
        return leftPos - IO_PANEL_W;
    }

    private int getIoPanelY() {
        return topPos + getIoPanelOffsetY();
    }

    private int getWhitelistPanelX() {
        return leftPos - WHITELIST_PANEL_W;
    }

    private int getWhitelistPanelY() {
        return topPos + getWhitelistPanelOffsetY();
    }

    public int getWhitelistSlotX(int slotIndex) {
        return getWhitelistPanelX() + WHITELIST_PAD + (slotIndex % 4) * WHITELIST_SLOT_STEP;
    }

    public int getWhitelistSlotY(int slotIndex) {
        return getWhitelistPanelY() + WHITELIST_PAD + (slotIndex / 4) * WHITELIST_SLOT_STEP;
    }

    private int getWhitelistMatchBtnX() {
        return getWhitelistPanelX() + WHITELIST_PAD;
    }

    private int getWhitelistMatchBtnY() {
        return getWhitelistPanelY() + WHITELIST_PAD + 4 * WHITELIST_SLOT_STEP + 4;
    }

    public void setWhitelistSlotFromClient(int slotIndex, ItemStack stack) {
        if (slotIndex < 0
                || slotIndex >= com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity.WHITELIST_SLOTS) {
            return;
        }
        ItemStack ghost = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack.copyWithCount(1);
        PacketDistributor.sendToServer(new SetMachineWhitelistPayload(menu.containerId, slotIndex, ghost));
    }

    private int getAutoBalanceBtnX() {
        return leftPos + machineType.getProgressX() + 2;
    }

    private int getAutoBalanceBtnY() {
        return topPos + machineType.getProgressY() + 20;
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

    private int getChemInClearY() {
        return topPos + machineType.getChemicalInY() + SakuraMachineType.TANK_OUTER_HEIGHT + 2;
    }

    private int getChemOutClearY() {
        return topPos + machineType.getChemicalOutY() + SakuraMachineType.TANK_OUTER_HEIGHT + 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int fullWidth = machineType.getGuiWidth() + SakuraMachineType.UPGRADE_PANEL_WIDTH;
        guiGraphics.blit(texture, leftPos, topPos, 0, 0, fullWidth, imageHeight,
                machineType.getGuiTextureWidth(), machineType.getGuiTextureHeight());

        renderDedicatedEmptySlotOutline(guiGraphics);

        renderEnergyBar(guiGraphics);
        renderProgressBar(guiGraphics);

        int fluidCapacity = menu.getBlockEntity().getEffectiveFluidCapacity();
        if (machineType.hasFluidInput()) {
            renderFluidTank(
                    guiGraphics,
                    leftPos + machineType.getFluidInX() + 1,
                    topPos + machineType.getFluidInY() + 1,
                    menu.getBlockEntity().getInputFluidTank().getFluid(),
                    fluidCapacity);
            drawClearButton(guiGraphics, getFluidInClearX(), getFluidInClearY(), 0, mouseX, mouseY);
            if (machineType.hasSecondaryInputFluidTank()) {
                renderFluidTank(
                        guiGraphics,
                        leftPos + machineType.getFluidIn2X() + 1,
                        topPos + machineType.getFluidInY() + 1,
                        menu.getBlockEntity().getInputFluidTank2().getFluid(),
                        fluidCapacity);
                drawClearButton(guiGraphics, getFluidIn2ClearX(), getFluidInClearY(), 4, mouseX, mouseY);
            }
        }
        if (machineType.hasFluidOutput()) {
            renderFluidTank(
                    guiGraphics,
                    leftPos + machineType.getFluidOutX() + 1,
                    topPos + machineType.getFluidOutY() + 1,
                    menu.getBlockEntity().getOutputFluidTank().getFluid(),
                    fluidCapacity);
            drawClearButton(guiGraphics, getFluidOutClearX(), getFluidOutClearY(), 1, mouseX, mouseY);
            if (machineType.hasDualFluidTanks()) {
                renderFluidTank(
                        guiGraphics,
                        leftPos + machineType.getFluidOut2X() + 1,
                        topPos + machineType.getFluidOutY() + 1,
                        menu.getBlockEntity().getOutputFluidTank2().getFluid(),
                        fluidCapacity);
                drawClearButton(guiGraphics, getFluidOut2ClearX(), getFluidOutClearY(), 5, mouseX, mouseY);
            }
        }

        if (machineType.hasGenericKeySlots()) {
            renderGenericKeyGrid(guiGraphics, leftPos + machineType.getGenericKeyInX(),
                    topPos + machineType.getGenericKeyInY(),
                    menu.getBlockEntity().getInputGenericKeys());
            renderGenericKeyGrid(guiGraphics, leftPos + machineType.getGenericKeyOutX(),
                    topPos + machineType.getGenericKeyOutY(),
                    menu.getBlockEntity().getOutputGenericKeys());
        }

        if (hasChemicalSlots()) {
            IPhasorChemicalHandler chem = menu.getBlockEntity().getChemicalHandler();
            if (machineType.getChemicalInX() >= 0) {
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalInX() + 1,
                        topPos + machineType.getChemicalInY() + 1,
                        chem,
                        IPhasorChemicalHandler.INPUT_TANK);
                drawClearButton(guiGraphics, getChemInClearX(), getChemInClearY(), 2, mouseX, mouseY);
            }
            if (machineType.getChemicalOutX() >= 0) {
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalOutX() + 1,
                        topPos + machineType.getChemicalOutY() + 1,
                        chem,
                        IPhasorChemicalHandler.OUTPUT_TANK);
                drawClearButton(guiGraphics, getChemOutClearX(), getChemOutClearY(), 3, mouseX, mouseY);
            }
            if (machineType.hasDualChemicalTanks()) {
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalIn2X() + 1,
                        topPos + machineType.getChemicalInY() + 1,
                        chem,
                        IPhasorChemicalHandler.INPUT_TANK_2);
                renderSingleChemicalTank(
                        guiGraphics,
                        leftPos + machineType.getChemicalOut2X() + 1,
                        topPos + machineType.getChemicalOutY() + 1,
                        chem,
                        IPhasorChemicalHandler.OUTPUT_TANK_2);
                drawClearButton(guiGraphics, getChemIn2ClearX(), getChemInClearY(), 6, mouseX, mouseY);
                drawClearButton(guiGraphics, getChemOut2ClearX(), getChemOutClearY(), 7, mouseX, mouseY);
            }
        }

        drawLeftTabWing(guiGraphics);
        if (GuideMeBridge.isLoaded()) {
            drawHelpTab(guiGraphics, mouseX, mouseY);
        }
        drawRedstoneTab(guiGraphics, mouseX, mouseY);
        drawIoToggleTab(guiGraphics, mouseX, mouseY);
        drawWhitelistToggleTab(guiGraphics, mouseX, mouseY);
        if (ioConfigOpen) {
            renderIoConfigPanel(guiGraphics, mouseX, mouseY);
        } else if (whitelistOpen) {
            renderWhitelistPanel(guiGraphics, mouseX, mouseY);
        }

        if (machineType.supportsAutoBalance()) {
            drawAutoBalanceButton(guiGraphics, getAutoBalanceBtnX(), getAutoBalanceBtnY(),
                    menu.getBlockEntity().isAutoBalance(), mouseX, mouseY);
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

    private static final String[] PICKAXE_OUTLINE_MASK = {
            "................",
            "................",
            "....#######.....",
            "...#.......##...",
            "...####..#...#..",
            ".......#.#...#..",
            "......#.#.#...#.",
            ".....#.#..#...#.",
            "....#.#...#...#.",
            "...#.#....#..#..",
            "..#.#......##...",
            ".#.#............",
            ".##.............",
            "................",
            "................",
            "................"
    };

    private static final String[] FISHING_ROD_OUTLINE_MASK = {
            "................",
            "................",
            ".........###....",
            "........#...#...",
            ".......#.#..#...",
            "......#.#...#...",
            ".....#.#....#...",
            "....#.#.....#...",
            "...#.#......#...",
            "..#.#.......#...",
            ".#.#......#.#...",
            ".##.......#.#...",
            "...........#....",
            "................",
            "................",
            "................"
    };

    private static final String[] MODULE_OUTLINE_MASK = {
            "................",
            "..############..",
            ".#............#.",
            ".#.##########.#.",
            ".##+........+##.",
            "..#+........+#..",
            ".##+........+##.",
            "..#+........+#..",
            ".##+........+##.",
            ".#.+........+.#.",
            ".#.##########.#.",
            ".#............#.",
            ".#.#.#.##.#.#.#.",
            ".#.#.#.##.#.#.#.",
            "..############..",
            "................"
    };

    private static final String[] UPGRADE_CARD_OUTLINE_MASK = {
            "..##########....",
            ".#..........#...",
            ".#.+++++++..##..",
            ".#.+.......#++#.",
            ".#.+.......#..#.",
            ".#.+.......#++#.",
            ".#.+.......#..#.",
            ".#.+.......#++#.",
            ".#.+.......#..#.",
            ".#.+++++++.##.#.",
            ".#..........##..",
            ".#..+..+....#...",
            ".#..#..#....#...",
            ".#..#..#....#...",
            "..##########....",
            "................"
    };

    /**
     * Renders placeholder outline contours inside empty special slots (Module Slot,
     * 5 Upgrade Card Slots,
     * Sakura Starbreaker Tool Slot, and Sakura Tideveil Fishing Rod Slot), and
     * hides each contour as soon
     * as an item is placed in that slot.
     */
    private void renderDedicatedEmptySlotOutline(GuiGraphics guiGraphics) {
        final int yellowOutlineColor = 0x787A5C18;
        final int blueOutlinePrimary = 0xFF7098AA;
        final int blueOutlineSecondary = 0xFF90BCD0;

        // 1. Top-left dedicated slot (Starbreaker tool / Tideveil rod / standard Module
        // cartridge)
        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            if (menu.getBlockEntity().getFunctionSlot().getStackInSlot(0).isEmpty()) {
                drawPixelOutlineMask(
                        guiGraphics,
                        leftPos + machineType.getFunctionSlotX() + 1,
                        topPos + machineType.getFunctionSlotY() + 1,
                        PICKAXE_OUTLINE_MASK,
                        yellowOutlineColor,
                        yellowOutlineColor);
            }
        } else if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
            if (menu.getBlockEntity().getCatalystItems().getStackInSlot(0).isEmpty()) {
                drawPixelOutlineMask(
                        guiGraphics,
                        leftPos + machineType.getCatalystX() + 1,
                        topPos + machineType.getCatalystY() + 1,
                        FISHING_ROD_OUTLINE_MASK,
                        yellowOutlineColor,
                        yellowOutlineColor);
            }
        } else if (machineType.hasFunctionSlot()) {
            if (menu.getBlockEntity().getFunctionSlot().getStackInSlot(0).isEmpty()) {
                drawPixelOutlineMask(
                        guiGraphics,
                        leftPos + machineType.getFunctionSlotX() + 1,
                        topPos + machineType.getFunctionSlotY() + 1,
                        MODULE_OUTLINE_MASK,
                        blueOutlinePrimary,
                        blueOutlineSecondary);
            }
        }

        // 2. Right-side 5 Upgrade Card slots
        int upgX = leftPos + machineType.getUpgradeSlotX() + 1;
        var upgradeHandler = menu.getBlockEntity().getUpgradeItems();
        for (int i = 0; i < SakuraMachineType.UPGRADE_SLOTS && i < upgradeHandler.getSlots(); i++) {
            if (upgradeHandler.getStackInSlot(i).isEmpty()) {
                drawPixelOutlineMask(
                        guiGraphics,
                        upgX,
                        topPos + machineType.getUpgradeSlotY(i) + 1,
                        UPGRADE_CARD_OUTLINE_MASK,
                        blueOutlinePrimary,
                        blueOutlineSecondary);
            }
        }
    }

    private static void drawPixelOutlineMask(
            GuiGraphics guiGraphics,
            int originX,
            int originY,
            String[] mask,
            int primaryColor,
            int secondaryColor) {
        for (int row = 0; row < mask.length; row++) {
            String line = mask[row];
            for (int col = 0; col < line.length(); col++) {
                char ch = line.charAt(col);
                if (ch == '#') {
                    guiGraphics.fill(originX + col, originY + row, originX + col + 1, originY + row + 1, primaryColor);
                } else if (ch == '+') {
                    guiGraphics.fill(originX + col, originY + row, originX + col + 1, originY + row + 1,
                            secondaryColor);
                }
            }
        }
    }

    private String buildGeneratorPowerText() {
        long totalAe = menu.getGeneratorAePerTick();
        int multTenths = menu.getGeneratorCoolantMultiplierTenths();
        double mult = Math.max(1.0, multTenths / 10.0);
        long passiveAe = Math.round(
                (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getGeneratorPassiveAePerTick()
                        * mult);
        String multSuffix = multTenths > 10
                ? (multTenths % 10 == 0
                        ? " (x" + (multTenths / 10) + ")"
                        : String.format(java.util.Locale.ROOT, " (x%.1f)", mult))
                : "";
        if (totalAe <= 0L) {
            return "0 AE/t";
        } else if (totalAe > passiveAe) {
            return MachineUpgradeStats.formatCompactNumber(passiveAe)
                    + " + " + MachineUpgradeStats.formatCompactNumber(totalAe - passiveAe)
                    + " AE/t" + multSuffix;
        }
        return MachineUpgradeStats.formatCompactNumber(totalAe) + " AE/t" + multSuffix;
    }

    private void renderGeneratorStatus(GuiGraphics guiGraphics) {
        long totalAe = menu.getGeneratorAePerTick();
        int multTenths = menu.getGeneratorCoolantMultiplierTenths();
        double mult = Math.max(1.0, multTenths / 10.0);
        long passiveAe = Math.round(
                (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getGeneratorPassiveAePerTick()
                        * mult);
        String powerStr = buildGeneratorPowerText();
        int color;
        if (totalAe <= 0L) {
            color = 0xFF777788;
        } else if (totalAe > passiveAe) {
            color = multTenths > 10 ? 0xFF0097A7 : 0xFF9C27B0;
        } else {
            color = multTenths > 10 ? 0xFF0097A7 : AE_TEXT_COLOR;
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
     * Draws a seamless AE2-style left-side tab wing flush with topPos (matching the
     * right upgrade panel),
     * protruding left of leftPos to house the Help (?) and IO/Priority square
     * buttons.
     */
    public static void drawLeftTabWing(GuiGraphics guiGraphics, int leftPos, int topPos) {
        drawLeftTabWing(guiGraphics, leftPos, topPos, LEFT_WING_H);
    }

    public static void drawLeftTabWing(GuiGraphics guiGraphics, int leftPos, int topPos, int wingHeight) {
        int wx = leftPos - LEFT_WING_W;
        int wy = topPos;
        int ww = LEFT_WING_W;
        int wh = wingHeight;

        // Outer border & calm toned Sakura panel fill matching toned sakura_*.png GUIs
        guiGraphics.fill(wx + 1, wy, wx + ww + 2, wy + 1, 0xFF563547);
        guiGraphics.fill(wx + 1, wy + wh - 1, wx + ww + 1, wy + wh, 0xFF563547);
        guiGraphics.fill(wx, wy + 1, wx + 1, wy + wh - 1, 0xFF563547);
        guiGraphics.fill(wx + 1, wy + 1, wx + ww + 2, wy + wh - 1, 0xFFDEC0CE);
        // Top & left highlight
        guiGraphics.fill(wx + 1, wy + 1, wx + ww + 2, wy + 2, 0xFFEDDCE4);
        guiGraphics.fill(wx + 1, wy + 1, wx + 2, wy + wh - 2, 0xFFEDDCE4);
        // Bottom shadow
        guiGraphics.fill(wx + 2, wy + wh - 2, wx + ww + 1, wy + wh - 1, 0xFF9B7184);
        // Inner corner junction with main panel's left edge
        guiGraphics.fill(wx + ww, wy + wh - 1, wx + ww + 1, wy + wh, 0xFF563547);
    }

    private void drawLeftTabWing(GuiGraphics guiGraphics) {
        drawLeftTabWing(guiGraphics, leftPos, topPos, getTopLeftWingHeight());
    }

    public static void drawAeSquareButton(GuiGraphics guiGraphics, int bx, int by, int size, boolean hovered,
            boolean active) {
        // Outer dark Sakura border
        guiGraphics.fill(bx, by, bx + size, by + size, hovered ? 0xFFB85C8A : 0xFF563547);
        // Inner raised calm Sakura bevel
        int fillColor = active
                ? (hovered ? 0xFFC999BE : 0xFFB984AF)
                : (hovered ? 0xFFD8B8C7 : 0xFFC7A4B5);
        guiGraphics.fill(bx + 1, by + 1, bx + size - 1, by + size - 1, fillColor);
        guiGraphics.fill(bx + 1, by + 1, bx + size - 2, by + 2, active ? 0xFF9B7184 : 0xFFEADAE2);
        guiGraphics.fill(bx + 1, by + 1, bx + 2, by + size - 2, active ? 0xFF9B7184 : 0xFFEADAE2);
        guiGraphics.fill(bx + 2, by + size - 2, bx + size - 1, by + size - 1, active ? 0xFFEADAE2 : 0xFF966B7F);
        guiGraphics.fill(bx + size - 2, by + 2, bx + size - 1, by + size - 1, active ? 0xFFEADAE2 : 0xFF966B7F);
    }

    public static void drawHelpIcon(GuiGraphics guiGraphics, int tx, int ty) {
        int[][] qPixels = {
                { 6, 4 }, { 7, 4 }, { 8, 4 }, { 9, 4 }, { 10, 4 },
                { 5, 5 }, { 6, 5 }, { 10, 5 }, { 11, 5 },
                { 10, 6 }, { 11, 6 },
                { 9, 7 }, { 10, 7 },
                { 8, 8 }, { 9, 8 },
                { 8, 9 }, { 9, 9 },
                { 8, 11 }, { 9, 11 },
                { 8, 12 }, { 9, 12 }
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
        MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                ioConfigOpen ? MultiblockGuiDraw.IC_IO_ACTIVE_C : MultiblockGuiDraw.IC_IO_CONFIG_C,
                ioConfigOpen ? MultiblockGuiDraw.IC_IO_ACTIVE_R : MultiblockGuiDraw.IC_IO_CONFIG_R);

        // Subtle Auto-In / Auto-Out corner status pips
        if (menu.getBlockEntity().isAutoInput()) {
            guiGraphics.fill(tx + 2, ty + IO_TAB_H - 3, tx + 5, ty + IO_TAB_H - 1, SideIoMode.INPUT.getBorderColor());
        }
        if (menu.getBlockEntity().isAutoOutput()) {
            guiGraphics.fill(tx + 13, ty + IO_TAB_H - 3, tx + 16, ty + IO_TAB_H - 1,
                    SideIoMode.OUTPUT.getBorderColor());
        }
    }

    private void drawHelpTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getHelpTabX();
        int ty = getHelpTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, HELP_TAB_W, HELP_TAB_H);
        drawAeSquareButton(guiGraphics, tx, ty, HELP_TAB_W, hovered, false);
        drawHelpIcon(guiGraphics, tx, ty);
    }

    private void drawRedstoneTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getRedstoneTabX();
        int ty = getRedstoneTabY();
        RedstoneControlMode mode = menu.getBlockEntity().getRedstoneMode();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, IO_TAB_W, IO_TAB_H);
        drawAeSquareButton(guiGraphics, tx, ty, IO_TAB_W, hovered, mode != RedstoneControlMode.IGNORE);
        drawRedstoneIcon(guiGraphics, tx, ty, mode);
    }

    public static void drawRedstoneIcon(GuiGraphics guiGraphics, int tx, int ty, RedstoneControlMode mode) {
        switch (mode) {
            case IGNORE -> MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                    MultiblockGuiDraw.IC_REDSTONE_IGNORE_C, MultiblockGuiDraw.IC_REDSTONE_IGNORE_R);
            case HIGH -> MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                    MultiblockGuiDraw.IC_REDSTONE_HIGH_C, MultiblockGuiDraw.IC_REDSTONE_HIGH_R);
            case LOW -> MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                    MultiblockGuiDraw.IC_REDSTONE_LOW_C, MultiblockGuiDraw.IC_REDSTONE_LOW_R);
            case PULSE -> MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                    MultiblockGuiDraw.IC_REDSTONE_PULSE_C, MultiblockGuiDraw.IC_REDSTONE_PULSE_R);
        }
    }

    private void drawWhitelistToggleTab(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int tx = getWhitelistTabX();
        int ty = getWhitelistTabY();
        boolean hovered = isInside(mouseX, mouseY, tx, ty, IO_TAB_W, IO_TAB_H);
        boolean active = whitelistOpen || menu.getBlockEntity().hasActiveWhitelist();
        drawAeSquareButton(guiGraphics, tx, ty, IO_TAB_W, hovered, whitelistOpen);
        MultiblockGuiDraw.drawSidebarIcon(guiGraphics, tx, ty,
                active ? MultiblockGuiDraw.IC_WHITELIST_ACTIVE_C : MultiblockGuiDraw.IC_WHITELIST_C,
                active ? MultiblockGuiDraw.IC_WHITELIST_ACTIVE_R : MultiblockGuiDraw.IC_WHITELIST_R);
    }

    private void renderWhitelistPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int px = getWhitelistPanelX();
        int py = getWhitelistPanelY();

        // Calm toned Sakura panel matching IO Config panel
        guiGraphics.fill(px, py, px + WHITELIST_PANEL_W, py + WHITELIST_PANEL_H, 0xFF563547);
        guiGraphics.fill(px + 1, py + 1, px + WHITELIST_PANEL_W, py + WHITELIST_PANEL_H - 1, 0xFFDEC0CE);
        guiGraphics.fill(px + 1, py + 1, px + WHITELIST_PANEL_W, py + 2, 0xFFEDDCE4);
        guiGraphics.fill(px + 1, py + 1, px + 2, py + WHITELIST_PANEL_H - 1, 0xFFEDDCE4);

        var be = menu.getBlockEntity();
        for (int i = 0; i < com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity.WHITELIST_SLOTS; i++) {
            int sx = getWhitelistSlotX(i);
            int sy = getWhitelistSlotY(i);
            boolean hovered = isInside(mouseX, mouseY, sx, sy, 18, 18);

            // AE2-style inset slot box
            guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF734B5E);
            guiGraphics.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFEADAE2);
            guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFFC29FB0);

            ItemStack ghost = be.getWhitelistStack(i);
            if (!ghost.isEmpty()) {
                GenericStack unwrapped = GenericStack.unwrapItemStack(ghost);
                if (unwrapped != null) {
                    AEKeyRendering.drawInGui(minecraft, guiGraphics, sx + 1, sy + 1, unwrapped.what());
                } else {
                    guiGraphics.renderItem(ghost, sx + 1, sy + 1);
                }
            }
            if (hovered) {
                guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x44FFFFFF);
            }
        }

        // Global whitelist component-matching toggle button (Match Components / Ignore Components)
        int bx = getWhitelistMatchBtnX();
        int by = getWhitelistMatchBtnY();
        boolean matchComponents = be.isWhitelistMatchComponents();
        boolean btnHovered = isInside(mouseX, mouseY, bx, by, WHITELIST_MATCH_BTN_W, WHITELIST_MATCH_BTN_H);
        int borderCol = matchComponents ? 0xFF3E7A8C : 0xFF8C6A2E;
        int fillCol = btnHovered
                ? (matchComponents ? 0xFFCDE9F0 : 0xFFF2DFB6)
                : (matchComponents ? 0xFFB8DCE6 : 0xFFE6CE9A);
        int textCol = matchComponents ? 0xFF1D4E5E : 0xFF5C4111;
        guiGraphics.fill(bx, by, bx + WHITELIST_MATCH_BTN_W, by + WHITELIST_MATCH_BTN_H, borderCol);
        guiGraphics.fill(bx + 1, by + 1, bx + WHITELIST_MATCH_BTN_W - 1, by + WHITELIST_MATCH_BTN_H - 1, fillCol);
        Component btnLabel = Component.translatable(matchComponents
                ? "gui.sakuramemorial.whitelist.match_components.on"
                : "gui.sakuramemorial.whitelist.match_components.off");
        int tw = font.width(btnLabel);
        int maxTextW = WHITELIST_MATCH_BTN_W - 4;
        if (tw <= maxTextW) {
            guiGraphics.drawString(font, btnLabel, bx + (WHITELIST_MATCH_BTN_W - tw) / 2, by + 3, textCol, false);
        } else {
            float scale = (float) maxTextW / (float) tw;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(bx + WHITELIST_MATCH_BTN_W / 2.0F, by + WHITELIST_MATCH_BTN_H / 2.0F, 0.0F);
            guiGraphics.pose().scale(scale, scale, 1.0F);
            guiGraphics.drawString(font, btnLabel, -tw / 2, -4, textCol, false);
            guiGraphics.pose().popPose();
        }
    }

    /**
     * Redrawn pixel-art Auto-Balance icon button placed beneath the progress bar on
     * Calciner & Mixer.
     */
    private void drawAutoBalanceButton(GuiGraphics guiGraphics, int x, int y, boolean enabled, int mouseX, int mouseY) {
        int s = AUTO_BALANCE_BTN_SIZE;
        boolean hovered = isInside(mouseX, mouseY, x, y, s, s);
        drawAeSquareButton(guiGraphics, x, y, s, hovered, enabled);
        int col = enabled ? MultiblockGuiDraw.IC_AUTO_BAL_ON_C : MultiblockGuiDraw.IC_AUTO_BAL_OFF_C;
        int row = enabled ? MultiblockGuiDraw.IC_AUTO_BAL_ON_R : MultiblockGuiDraw.IC_AUTO_BAL_OFF_R;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x + 1, y + 1, 0.0F);
        guiGraphics.pose().scale(0.75F, 0.75F, 1.0F);
        guiGraphics.blit(MultiblockGuiDraw.TEX_SIDEBAR_ICONS, 0, 0, col * 16, row * 16, 16, 16,
                MultiblockGuiDraw.ICON_ATLAS_W, MultiblockGuiDraw.ICON_ATLAS_H);
        guiGraphics.pose().popPose();
    }

    private void renderIoConfigPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int px = getIoPanelX();
        int py = getIoPanelY();

        // Calm toned Sakura IO panel background
        guiGraphics.fill(px, py, px + IO_PANEL_W, py + IO_PANEL_H, 0xFF563547);
        guiGraphics.fill(px + 1, py + 1, px + IO_PANEL_W, py + IO_PANEL_H - 1, 0xFFDEC0CE);
        guiGraphics.fill(px + 1, py + 1, px + IO_PANEL_W, py + 2, 0xFFEDDCE4);
        guiGraphics.fill(px + 1, py + 1, px + 2, py + IO_PANEL_H - 1, 0xFFEDDCE4);

        // Auto Input & Auto Output toggle buttons (pixel-art arrow + tray icons, no
        // text)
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
            guiGraphics.drawString(font,
                    Component.translatable("gui.sakuramemorial.side.short." + rel.key).getString(),
                    Math.round((sx + 2) / scale), Math.round((sy + 2) / scale), 0xFFFFFF, true);
            guiGraphics.pose().popPose();

            if (hovered) {
                guiGraphics.fill(sx + 2, sy + 2, sx + IO_SLOT_SIZE - 2, sy + IO_SLOT_SIZE - 2, 0x44FFFFFF);
            }
        }

        // Reset button in bottom-right cell of 3x3 grid (pixel-art circular reset
        // arrow, no text)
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
                { 5, 6 }, { 6, 5 }, { 6, 6 }, { 6, 7 }, { 7, 4 }, { 7, 5 }, { 7, 6 }, { 7, 7 }, { 7, 8 },
                // Top arc
                { 8, 5 }, { 9, 5 }, { 10, 5 }, { 11, 5 }, { 12, 6 },
                // Right arc
                { 13, 7 }, { 13, 8 }, { 13, 9 }, { 13, 10 }, { 13, 11 }, { 13, 12 },
                // Bottom arc
                { 12, 13 }, { 11, 14 }, { 10, 14 }, { 9, 14 }, { 8, 14 }, { 7, 13 },
                // Left lower tail
                { 6, 12 }, { 6, 11 }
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
        SideIoMode[] legendOrder = new SideIoMode[] { SideIoMode.INPUT, SideIoMode.OUTPUT, SideIoMode.BOTH,
                SideIoMode.NONE };
        for (int i = 0; i < legendOrder.length; i++) {
            int lx = px + 13 + i * 14;
            guiGraphics.fill(lx, ly, lx + 10, ly + 4, 0xFF624252);
            guiGraphics.fill(lx + 1, ly + 1, lx + 9, ly + 3, legendOrder[i].getBorderColor());
        }
    }

    private void drawAutoToggleButton(
            GuiGraphics guiGraphics, int x, int y, int w, int h,
            boolean isOutput, boolean active, int activeColor, int mouseX, int mouseY) {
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

        // Centered pixel-art icon: Input = downward arrow into tray; Output = upward
        // arrow out of tray
        int cx = x + w / 2;
        int[][] arrow = isOutput
                ? new int[][] {
                        { 0, 2 }, { -1, 3 }, { 0, 3 }, { 1, 3 }, { -2, 4 }, { 0, 4 }, { 2, 4 }, { 0, 5 }, { 0, 6 },
                        { 0, 7 }
                }
                : new int[][] {
                        { 0, 2 }, { 0, 3 }, { 0, 4 }, { 0, 5 }, { -2, 5 }, { 2, 5 }, { -1, 6 }, { 0, 6 }, { 1, 6 },
                        { 0, 7 }
                };
        int shadow = active ? 0x66000000 : 0xFF624252;
        for (int[] p : arrow) {
            guiGraphics.fill(cx + p[0] + 1, y + p[1] + 1, cx + p[0] + 2, y + p[1] + 2, shadow);
        }
        for (int[] p : arrow) {
            guiGraphics.fill(cx + p[0], y + p[1], cx + p[0] + 1, y + p[1] + 1, 0xFFFFFFFF);
        }

        // Bottom tray bar (colored with Input Blue / Output Orange when OFF, crisp
        // white when ON)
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
     * Draws a crisp pixel-art AE Export Priority toggle button (distinguished
     * strictly by icon shape, not color):
     * - AE Network First: ME Crystal Diamond Hub icon
     * - Machine IO First: Container Box + Outward Arrow (□→) icon
     */
    private void drawExportPriorityButton(GuiGraphics guiGraphics, int x, int y, boolean aeFirst, int mouseX,
            int mouseY) {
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
                ? new int[][] {
                        // ME Network Crystal / Diamond Hub
                        { 6, 2 }, { 7, 2 },
                        { 5, 3 }, { 8, 3 },
                        { 4, 4 }, { 9, 4 },
                        { 3, 5 }, { 6, 5 }, { 7, 5 }, { 10, 5 },
                        { 4, 6 }, { 9, 6 },
                        { 5, 7 }, { 8, 7 },
                        { 6, 8 }, { 7, 8 }
                }
                : new int[][] {
                        // Machine Box (left) + Outward Arrow (right): □→
                        { 2, 3 }, { 3, 3 }, { 4, 3 }, { 5, 3 }, { 6, 3 },
                        { 2, 4 }, { 6, 4 },
                        { 2, 5 }, { 6, 5 },
                        { 2, 6 }, { 6, 6 },
                        { 2, 7 }, { 3, 7 }, { 4, 7 }, { 5, 7 }, { 6, 7 },
                        { 9, 3 },
                        { 8, 5 }, { 9, 5 }, { 10, 5 }, { 11, 5 },
                        { 10, 4 }, { 10, 6 },
                        { 9, 7 }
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
     * pastel #ADD8E6 raised bevel + upward arrow + color-coded tray (Blue = Input,
     * Orange = Output).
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

        // Upward export arrow (centered at x+6..x+7, y+2..y+6) with 1px dark drop
        // shadow
        int[][] arrow = {
                { 6, 2 }, { 7, 2 },
                { 5, 3 }, { 6, 3 }, { 7, 3 }, { 8, 3 },
                { 4, 4 }, { 6, 4 }, { 7, 4 }, { 9, 4 },
                { 6, 5 }, { 7, 5 },
                { 6, 6 }, { 7, 6 }
        };
        for (int[] p : arrow) {
            guiGraphics.fill(x + p[0] + 1, y + p[1] + 1, x + p[0] + 2, y + p[1] + 2, 0xFF567D90);
        }
        for (int[] p : arrow) {
            guiGraphics.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, 0xFFFFFFFF);
        }

        // Color-coded tray at bottom (Blue = Input, Orange = Output, matching Side IO
        // palette)
        int trayColor = isOutput ? SideIoMode.OUTPUT.getBorderColor() : SideIoMode.INPUT.getBorderColor();
        guiGraphics.fill(x + 3, y + 7, x + 4, y + 9, trayColor);
        guiGraphics.fill(x + 10, y + 7, x + 11, y + 9, trayColor);
        guiGraphics.fill(x + 3, y + 8, x + 11, y + 9, trayColor);
    }

    private boolean isTankEmptyByKind(int kind) {
        var be = menu.getBlockEntity();
        return switch (kind) {
            case 0 -> be.getInputFluidTank().isEmpty();
            case 1 -> be.getOutputFluidTank().isEmpty();
            case 4 -> be.getInputFluidTank2().isEmpty();
            case 5 -> be.getOutputFluidTank2().isEmpty();
            case 2 -> be.getChemicalHandler() == null
                    || be.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.INPUT_TANK);
            case 3 -> be.getChemicalHandler() == null
                    || be.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.OUTPUT_TANK);
            case 6 -> be.getChemicalHandler() == null
                    || be.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.INPUT_TANK_2);
            case 7 -> be.getChemicalHandler() == null
                    || be.getChemicalHandler().isTankEmpty(IPhasorChemicalHandler.OUTPUT_TANK_2);
            default -> true;
        };
    }

    /**
     * Draws a crisp pixel-art Clear Tank button (no text):
     * Sakura Pink raised bevel + symmetrical 6x6 cross icon with drop shadow,
     * highlighting in crimson when armed for 2-click confirmation.
     */
    private void drawClearButton(GuiGraphics guiGraphics, int x, int y, int tankKind, int mouseX, int mouseY) {
        boolean armed = pendingClearTankKind == tankKind && System.currentTimeMillis() <= pendingClearExpireMs;
        boolean hovered = isInside(mouseX, mouseY, x, y, CLEAR_BTN_SIZE, CLEAR_BTN_SIZE);
        int s = CLEAR_BTN_SIZE;
        guiGraphics.fill(x, y, x + s, y + s, armed ? 0xFFE53935 : 0xFF624252);
        guiGraphics.fill(x + 1, y + 1, x + s - 1, y + s - 1,
                armed ? 0xFFFF8A98 : (hovered ? 0xFFF5A9BC : 0xFFE8BCCE));
        guiGraphics.fill(x + 1, y + 1, x + s - 2, y + 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 1, y + 1, x + 2, y + s - 2, 0xFFFFF0F6);
        guiGraphics.fill(x + 2, y + s - 2, x + s - 1, y + s - 1, armed ? 0xFFB71C1C : 0xFFB87F97);
        guiGraphics.fill(x + s - 2, y + 2, x + s - 1, y + s - 1, armed ? 0xFFB71C1C : 0xFFB87F97);

        // Symmetrical 6x6 pixel-art cross (x+2..x+7, y+2..y+7) with drop shadow
        int shadowColor = (armed || hovered) ? 0xFF8C1D36 : 0xFF624252;
        int iconColor = (armed || hovered) ? 0xFFFFF5F8 : 0xFFFFFFFF;
        int[][] cross = {
                { 2, 2 }, { 3, 3 }, { 4, 4 }, { 5, 5 }, { 6, 6 }, { 7, 7 },
                { 7, 2 }, { 6, 3 }, { 5, 4 }, { 4, 5 }, { 3, 6 }, { 2, 7 }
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
     * Draws a 16x14 right-pointing progress arrow that fills smoothly from left to
     * right.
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

                int fillH = Math.max(2, Math.min(h, (int) Math.round((fluid.getAmount() / (double) capacity) * h)));
                int startY = y + h - fillH;

                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(r, g, b, a);
                int drawn = 0;
                while (drawn < fillH) {
                    int segH = Math.min(16, fillH - drawn);
                    guiGraphics.blit(x, startY + drawn, 0, w, segH, sprite);
                    drawn += segH;
                }
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.disableBlend();
            }
        }

        for (int tickY = y + 11; tickY < y + h; tickY += 12) {
            int lineW = (tickY == y + 35) ? Math.min(w - 1, 7) : Math.min(w - 2, 4);
            guiGraphics.fill(x, tickY, x + lineW, tickY + 1, 0xCC413F54);
        }
    }

    private void renderSingleChemicalTank(GuiGraphics guiGraphics, int x, int y, IPhasorChemicalHandler chem,
            int tank) {
        int w = machineType.getTankOuterWidth() - 2;
        int h = SakuraMachineType.TANK_INNER_HEIGHT;
        guiGraphics.enableScissor(x, y, x + w, y + h);
        try {
            if (chem == null) {
                guiGraphics.fill(x, y, x + w, y + h, 0xFF6B7082);
            } else {
                long amount = chem.getChemicalAmount(tank);
                long capacity = chem.getTankCapacity(tank);
                if (amount > 0L && capacity > 0L && !chem.isTankEmpty(tank)) {
                    int fillH = Math.max(2, Math.min(h, (int) Math.round((amount / (double) capacity) * h)));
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
        } finally {
            guiGraphics.disableScissor();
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
        // Left-attached GuideME Help (?) tab
        if (button == 0 && GuideMeBridge.isLoaded()
                && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), HELP_TAB_W, HELP_TAB_H)) {
            if (this.minecraft != null && this.minecraft.player != null) {
                GuideMeBridge.openMachinePage(this.minecraft.player, machineType.getId());
            }
            return true;
        }
        // Left-attached Redstone Control Mode tab (left-click next, right-click
        // previous)
        if ((button == 0 || button == 1)
                && isInside(mouseX, mouseY, getRedstoneTabX(), getRedstoneTabY(), IO_TAB_W, IO_TAB_H)) {
            int action = (button == 0)
                    ? ConfigureMachineIoPayload.ACTION_CYCLE_REDSTONE_NEXT
                    : ConfigureMachineIoPayload.ACTION_CYCLE_REDSTONE_PREV;
            PacketDistributor.sendToServer(new ConfigureMachineIoPayload(menu.containerId, action, 0));
            return true;
        }
        // Left-attached IO Config tab toggle (mutually exclusive with Whitelist panel)
        if (button == 0 && isInside(mouseX, mouseY, getIoTabX(), getIoTabY(), IO_TAB_W, IO_TAB_H)) {
            this.ioConfigOpen = !this.ioConfigOpen;
            if (this.ioConfigOpen) {
                this.whitelistOpen = false;
            }
            return true;
        }
        // Left-attached 16-slot Whitelist tab toggle (mutually exclusive with IO Config
        // panel)
        if (button == 0 && isInside(mouseX, mouseY, getWhitelistTabX(), getWhitelistTabY(), IO_TAB_W, IO_TAB_H)) {
            this.whitelistOpen = !this.whitelistOpen;
            if (this.whitelistOpen) {
                this.ioConfigOpen = false;
            }
            return true;
        }

        // Auto-Balance icon button directly below progress bar (Calciner & Mixer)
        if (button == 0 && machineType.supportsAutoBalance()
                && isInside(mouseX, mouseY, getAutoBalanceBtnX(), getAutoBalanceBtnY(), AUTO_BALANCE_BTN_SIZE,
                        AUTO_BALANCE_BTN_SIZE)) {
            PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                    menu.containerId, ConfigureMachineIoPayload.ACTION_TOGGLE_AUTO_BALANCE, 0));
            return true;
        }

        // Open 16-slot Whitelist Ghost Panel clicks (left-click set/replace,
        // right-click clear)
        if (whitelistOpen && (button == 0 || button == 1)) {
            if (button == 0 && isInside(mouseX, mouseY, getWhitelistMatchBtnX(), getWhitelistMatchBtnY(),
                    WHITELIST_MATCH_BTN_W, WHITELIST_MATCH_BTN_H)) {
                PacketDistributor.sendToServer(new ConfigureMachineIoPayload(
                        menu.containerId, ConfigureMachineIoPayload.ACTION_TOGGLE_WHITELIST_MATCH_COMPONENTS, 0));
                return true;
            }
            for (int i = 0; i < com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity.WHITELIST_SLOTS; i++) {
                int sx = getWhitelistSlotX(i);
                int sy = getWhitelistSlotY(i);
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    if (button == 1) {
                        setWhitelistSlotFromClient(i, ItemStack.EMPTY);
                    } else {
                        ItemStack carried = menu.getCarried();
                        if (!carried.isEmpty()) {
                            ItemStack toStore = carried.copyWithCount(1);
                            if (hasShiftDown() && GenericStack.unwrapItemStack(carried) == null) {
                                FluidStack contained = FluidUtil.getFluidContained(carried).orElse(FluidStack.EMPTY);
                                if (!contained.isEmpty()) {
                                    AEFluidKey fKey = AEFluidKey.of(contained);
                                    if (fKey != null) {
                                        toStore = GenericStack.wrapInItemStack(fKey, 1L);
                                    }
                                }
                            }
                            setWhitelistSlotFromClient(i, toStore);
                        }
                    }
                    return true;
                }
            }
        }

        // Direct Fluid / Chemical tank interaction when holding a container item on
        // cursor
        // Left-click = insert (input tanks only), Right-click = extract; normal = 1000
        // mB, Shift = max possible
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
            int clearKind = findClearTankButtonAt(mouseX, mouseY);
            if (clearKind >= 0) {
                if (isTankEmptyByKind(clearKind)) {
                    pendingClearTankKind = -1;
                    pendingClearExpireMs = 0L;
                    return true;
                }
                if (hasShiftDown()) {
                    pendingClearTankKind = -1;
                    pendingClearExpireMs = 0L;
                    PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, clearKind));
                } else {
                    long now = System.currentTimeMillis();
                    if (pendingClearTankKind == clearKind && now <= pendingClearExpireMs) {
                        pendingClearTankKind = -1;
                        pendingClearExpireMs = 0L;
                        PacketDistributor.sendToServer(new ClearMachineTankPayload(menu.containerId, clearKind));
                    } else {
                        pendingClearTankKind = clearKind;
                        pendingClearExpireMs = now + CLEAR_CONFIRM_WINDOW_MS;
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int findClearTankButtonAt(double mouseX, double mouseY) {
        if (machineType.hasFluidInput()
                && isInside(mouseX, mouseY, getFluidInClearX(), getFluidInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
            return 0;
        }
        if (machineType.hasSecondaryInputFluidTank()
                && isInside(mouseX, mouseY, getFluidIn2ClearX(), getFluidInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
            return 4;
        }
        if (machineType.hasFluidOutput()
                && isInside(mouseX, mouseY, getFluidOutClearX(), getFluidOutClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
            return 1;
        }
        if (machineType.hasDualFluidTanks() && isInside(mouseX, mouseY, getFluidOut2ClearX(), getFluidOutClearY(),
                CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
            return 5;
        }
        if (hasChemicalSlots() && menu.getBlockEntity().getChemicalHandler() != null) {
            if (machineType.getChemicalInX() >= 0
                    && isInside(mouseX, mouseY, getChemInClearX(), getChemInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                return 2;
            }
            if (machineType.getChemicalOutX() >= 0
                    && isInside(mouseX, mouseY, getChemOutClearX(), getChemOutClearY(), CLEAR_BTN_SIZE,
                            CLEAR_BTN_SIZE)) {
                return 3;
            }
            if (machineType.hasDualChemicalTanks()) {
                if (isInside(mouseX, mouseY, getChemIn2ClearX(), getChemInClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                    return 6;
                }
                if (isInside(mouseX, mouseY, getChemOut2ClearX(), getChemOutClearY(), CLEAR_BTN_SIZE, CLEAR_BTN_SIZE)) {
                    return 7;
                }
            }
        }
        return -1;
    }

    private int findTankAt(double mouseX, double mouseY) {
        int tankOuterW = machineType.getTankOuterWidth();
        int tankOuterH = SakuraMachineType.TANK_OUTER_HEIGHT;
        if (machineType.hasFluidInput()) {
            if (isInside(mouseX, mouseY, leftPos + machineType.getFluidInX(), topPos + machineType.getFluidInY(),
                    tankOuterW, tankOuterH)) {
                return 0;
            }
            if (machineType.hasSecondaryInputFluidTank()
                    && isInside(mouseX, mouseY, leftPos + machineType.getFluidIn2X(),
                            topPos + machineType.getFluidInY(), tankOuterW, tankOuterH)) {
                return 4;
            }
        }
        if (machineType.hasFluidOutput()) {
            if (isInside(mouseX, mouseY, leftPos + machineType.getFluidOutX(), topPos + machineType.getFluidOutY(),
                    tankOuterW, tankOuterH)) {
                return 1;
            }
            if (machineType.hasDualFluidTanks()
                    && isInside(mouseX, mouseY, leftPos + machineType.getFluidOut2X(),
                            topPos + machineType.getFluidOutY(), tankOuterW, tankOuterH)) {
                return 5;
            }
        }
        if (hasChemicalSlots() && menu.getBlockEntity().getChemicalHandler() != null) {
            if (machineType.getChemicalInX() >= 0
                    && isInside(mouseX, mouseY, leftPos + machineType.getChemicalInX(),
                            topPos + machineType.getChemicalInY(), tankOuterW, tankOuterH)) {
                return 2;
            }
            if (machineType.getChemicalOutX() >= 0
                    && isInside(mouseX, mouseY, leftPos + machineType.getChemicalOutX(),
                            topPos + machineType.getChemicalOutY(), tankOuterW, tankOuterH)) {
                return 3;
            }
            if (machineType.hasDualChemicalTanks()) {
                if (isInside(mouseX, mouseY, leftPos + machineType.getChemicalIn2X(),
                        topPos + machineType.getChemicalInY(), tankOuterW, tankOuterH)) {
                    return 6;
                }
                if (isInside(mouseX, mouseY, leftPos + machineType.getChemicalOut2X(),
                        topPos + machineType.getChemicalOutY(), tankOuterW, tankOuterH)) {
                    return 7;
                }
            }
        }
        if (machineType.hasGenericKeySlots()) {
            int inX = leftPos + machineType.getGenericKeyInX();
            int inY = topPos + machineType.getGenericKeyInY();
            for (int i = 0; i < DistinctGenericKeyInv.SLOT_COUNT; i++) {
                int sx = inX + (i % DistinctGenericKeyInv.GRID_COLS) * 18;
                int sy = inY + (i / DistinctGenericKeyInv.GRID_COLS) * 18;
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    return 100 + i;
                }
            }
            int outX = leftPos + machineType.getGenericKeyOutX();
            int outY = topPos + machineType.getGenericKeyOutY();
            for (int i = 0; i < DistinctGenericKeyInv.SLOT_COUNT; i++) {
                int sx = outX + (i % DistinctGenericKeyInv.GRID_COLS) * 18;
                int sy = outY + (i / DistinctGenericKeyInv.GRID_COLS) * 18;
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    return 100 + DistinctGenericKeyInv.SLOT_COUNT + i;
                }
            }
        }
        return -1;
    }

    private static boolean isMbGenericKey(appeng.api.stacks.AEKey key) {
        if (key instanceof appeng.api.stacks.AEFluidKey) {
            return true;
        }
        String clsName = key.getClass().getName();
        return clsName.contains("MekanismKey") || clsName.contains("ChemicalKey");
    }

    private static String formatMbSlotAmount(long amount) {
        if (amount >= 1_000_000L) {
            double kb = amount / 1_000_000.0;
            return (kb == Math.floor(kb)
                    ? String.format(java.util.Locale.ROOT, "%.0fKB", kb)
                    : String.format(java.util.Locale.ROOT, "%.1fKB", kb));
        }
        if (amount >= 1_000L && amount % 100L == 0L) {
            double b = amount / 1_000.0;
            return (b == Math.floor(b)
                    ? String.format(java.util.Locale.ROOT, "%.0fB", b)
                    : String.format(java.util.Locale.ROOT, "%.1fB", b));
        }
        return amount + "mB";
    }

    private void renderGenericKeyGrid(GuiGraphics guiGraphics, int startX, int startY,
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv inv) {
        if (inv == null) {
            return;
        }
        for (int i = 0; i < inv.size(); i++) {
            GenericStack stack = inv.getStack(i);
            if (stack == null || stack.amount() <= 0L) {
                continue;
            }
            int sx = startX + (i % DistinctGenericKeyInv.GRID_COLS) * 18 + 1;
            int sy = startY + (i / DistinctGenericKeyInv.GRID_COLS) * 18 + 1;
            AEKeyRendering.drawInGui(minecraft, guiGraphics, sx, sy, stack.what());
            String label;
            if (isMbGenericKey(stack.what())) {
                label = formatMbSlotAmount(stack.amount());
            } else if (stack.what() instanceof com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey
                    && stack.amount() < 10_000L) {
                label = Long.toString(stack.amount());
            } else {
                label = stack.what().formatAmount(stack.amount(), AmountFormat.SLOT);
            }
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
            int mouseY) {
        if (inv == null) {
            return false;
        }
        for (int i = 0; i < inv.size(); i++) {
            int sx = startX + (i % DistinctGenericKeyInv.GRID_COLS) * 18;
            int sy = startY + (i / DistinctGenericKeyInv.GRID_COLS) * 18;
            if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                GenericStack stack = inv.getStack(i);
                List<Component> lines = new ArrayList<>();
                lines.add(Component.translatable(headerKey).withStyle(ChatFormatting.GOLD));
                if (stack != null && stack.amount() > 0L) {
                    lines.add(stack.what().getDisplayName().copy().withStyle(ChatFormatting.WHITE));
                    String amountText;
                    if (isMbGenericKey(stack.what())) {
                        amountText = String.format(java.util.Locale.ROOT, "%,d mB", stack.amount());
                    } else if (stack.what() instanceof com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey) {
                        amountText = String.format(java.util.Locale.ROOT, "%,d", stack.amount());
                    } else {
                        amountText = stack.what().formatAmount(stack.amount(), AmountFormat.FULL);
                    }
                    lines.add(Component.literal(amountText)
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
                SakuraMachineType.UPGRADE_PANEL_WIDTH, SakuraMachineType.UPGRADE_PANEL_HEIGHT);
        boolean insideLeftWing = isInside(
                mouseX, mouseY,
                guiLeft - LEFT_WING_W, guiTop,
                LEFT_WING_W, getTopLeftWingHeight());
        boolean insideIoPanel = ioConfigOpen && isInside(
                mouseX, mouseY,
                guiLeft - IO_PANEL_W, guiTop + getIoPanelOffsetY(),
                IO_PANEL_W, IO_PANEL_H);
        boolean insideWhitelistPanel = whitelistOpen && isInside(
                mouseX, mouseY,
                guiLeft - WHITELIST_PANEL_W, guiTop + getWhitelistPanelOffsetY(),
                WHITELIST_PANEL_W, WHITELIST_PANEL_H);
        return outsideMain && !insideUpgrades && !insideLeftWing && !insideIoPanel && !insideWhitelistPanel;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int rightReserved = menu.hasAeOutputCard() ? 56 : 10;
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            rightReserved += font.width(buildGeneratorPowerText()) + 16;
        }
        int maxTitleW = Math.max(24, machineType.getGuiWidth() - this.titleLabelX - rightReserved);
        String titleStr = MultiblockGuiDraw.truncPx(this.font, this.title.getString(), maxTitleW);
        guiGraphics.drawString(this.font, titleStr, this.titleLabelX, this.titleLabelY, AE_TEXT_COLOR, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY,
                AE_TEXT_COLOR, false);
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
        // Empty Function Slot & Upgrade Slot Tooltips (only when slot is empty & cursor
        // holds nothing)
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
            if (slotIdx == menu.getBatterySlotIndex() && menu.getBatterySlotIndex() >= 0) {
                List<Component> lines = List.of(
                        Component.translatable("gui.sakuramemorial.slot.battery.title").withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.sakuramemorial.slot.battery.desc").withStyle(ChatFormatting.GRAY));
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
            if (slotIdx >= menu.getCatalystStartIndex() && slotIdx < menu.getCatalystEndIndex()) {
                if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
                    List<Component> lines = List.of(
                            Component.translatable("gui.sakuramemorial.slot.fishing_rod.title")
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.sakuramemorial.slot.fishing_rod.desc")
                                    .withStyle(ChatFormatting.AQUA));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                } else {
                    List<Component> lines = List.of(
                            Component.translatable("gui.sakuramemorial.slot.catalyst.title")
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.sakuramemorial.slot.catalyst.desc")
                                    .withStyle(ChatFormatting.GRAY));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                }
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR
                    && slotIdx >= menu.getInputStartIndex() && slotIdx < menu.getInputEndIndex()) {
                List<Component> lines = List.of(
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.title")
                                .withStyle(ChatFormatting.GOLD),
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.desc")
                                .withStyle(ChatFormatting.AQUA),
                        Component.translatable("gui.sakuramemorial.slot.generator_fuel.no_bucket")
                                .withStyle(ChatFormatting.RED));
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
            if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                    && slotIdx >= menu.getEquipmentStartIndex() && slotIdx < menu.getEquipmentEndIndex()) {
                int relSpecial = slotIdx - menu.getEquipmentStartIndex();
                if (relSpecial == 0) {
                    List<Component> lines = List.of(
                            Component.translatable("gui.sakuramemorial.slot.dreamweaver_multiplication.title")
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.sakuramemorial.slot.dreamweaver_multiplication.desc")
                                    .withStyle(ChatFormatting.AQUA));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                } else if (relSpecial == 1) {
                    List<Component> lines = List.of(
                            Component.translatable("gui.sakuramemorial.slot.dreamweaver_lightning.title")
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("gui.sakuramemorial.slot.dreamweaver_lightning.desc")
                                    .withStyle(ChatFormatting.AQUA));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                }
            }
        }

        // Auto-reset clear confirmation if cursor left button or 3-second window
        // expired
        int hoveredClear = findClearTankButtonAt(mouseX, mouseY);
        if (pendingClearTankKind != -1
                && (hoveredClear != pendingClearTankKind || System.currentTimeMillis() > pendingClearExpireMs)) {
            pendingClearTankKind = -1;
            pendingClearExpireMs = 0L;
        }

        // GuideME Help (?) tab tooltip
        if (GuideMeBridge.isLoaded()
                && isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(), HELP_TAB_W, HELP_TAB_H)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        // Redstone Control Mode tab tooltip
        if (isInside(mouseX, mouseY, getRedstoneTabX(), getRedstoneTabY(), IO_TAB_W, IO_TAB_H)) {
            RedstoneControlMode rsMode = menu.getBlockEntity().getRedstoneMode();
            List<Component> lines = List.of(
                    Component.translatable("gui.sakuramemorial.redstone.title", rsMode.getDisplayName())
                            .withStyle(ChatFormatting.WHITE),
                    Component.translatable("gui.sakuramemorial.redstone.hint").withStyle(ChatFormatting.GRAY));
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
        // IO Config toggle tab tooltip
        if (isInside(mouseX, mouseY, getIoTabX(), getIoTabY(), IO_TAB_W, IO_TAB_H)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.title"), mouseX, mouseY);
            return;
        }
        // Whitelist toggle tab tooltip
        if (isInside(mouseX, mouseY, getWhitelistTabX(), getWhitelistTabY(), IO_TAB_W, IO_TAB_H)) {
            var be = menu.getBlockEntity();
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.sakuramemorial.whitelist.title").withStyle(ChatFormatting.WHITE));
            lines.add(Component.translatable(be.hasActiveWhitelist()
                    ? "gui.sakuramemorial.whitelist.active"
                    : "gui.sakuramemorial.whitelist.inactive")
                    .withStyle(be.hasActiveWhitelist() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            if (be.hasActiveWhitelist()) {
                boolean mc = be.isWhitelistMatchComponents();
                lines.add(Component.translatable(mc
                        ? "gui.sakuramemorial.whitelist.match_components.on"
                        : "gui.sakuramemorial.whitelist.match_components.off")
                        .withStyle(mc ? ChatFormatting.AQUA : ChatFormatting.YELLOW));
            }
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }

        // Auto-Balance pure icon button tooltip (Calciner & Mixer)
        if (machineType.supportsAutoBalance()
                && isInside(mouseX, mouseY, getAutoBalanceBtnX(), getAutoBalanceBtnY(), AUTO_BALANCE_BTN_SIZE,
                        AUTO_BALANCE_BTN_SIZE)) {
            boolean enabled = menu.getBlockEntity().isAutoBalance();
            guiGraphics.renderTooltip(font,
                    Component.translatable(enabled
                            ? "gui.sakuramemorial.auto_balance.on"
                            : "gui.sakuramemorial.auto_balance.off")
                            .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                    mouseX, mouseY);
            return;
        }

        // Open 16-slot Whitelist panel ghost slot tooltips
        if (whitelistOpen) {
            var be = menu.getBlockEntity();
            if (isInside(mouseX, mouseY, getWhitelistMatchBtnX(), getWhitelistMatchBtnY(),
                    WHITELIST_MATCH_BTN_W, WHITELIST_MATCH_BTN_H)) {
                boolean mc = be.isWhitelistMatchComponents();
                List<Component> lines = List.of(
                        Component.translatable(mc
                                ? "gui.sakuramemorial.whitelist.match_components.on"
                                : "gui.sakuramemorial.whitelist.match_components.off")
                                .withStyle(mc ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                        Component.translatable(mc
                                ? "gui.sakuramemorial.whitelist.match_components.desc_on"
                                : "gui.sakuramemorial.whitelist.match_components.desc_off")
                                .withStyle(ChatFormatting.GRAY),
                        Component.translatable("gui.sakuramemorial.whitelist.match_components.forced_hint")
                                .withStyle(ChatFormatting.DARK_GRAY)
                );
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
            for (int i = 0; i < com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity.WHITELIST_SLOTS; i++) {
                int sx = getWhitelistSlotX(i);
                int sy = getWhitelistSlotY(i);
                if (isInside(mouseX, mouseY, sx, sy, 18, 18)) {
                    ItemStack ghost = be.getWhitelistStack(i);
                    List<Component> lines = new ArrayList<>();
                    if (!ghost.isEmpty()) {
                        GenericStack unwrapped = GenericStack.unwrapItemStack(ghost);
                        if (unwrapped != null) {
                            lines.add(unwrapped.what().getDisplayName().copy().withStyle(ChatFormatting.WHITE));
                        } else {
                            lines.add(ghost.getHoverName().copy().withStyle(ChatFormatting.WHITE));
                        }
                    } else {
                        lines.add(Component.translatable("gui.sakuramemorial.whitelist.empty_slot")
                                .withStyle(ChatFormatting.GRAY));
                    }
                    lines.add(Component.translatable("gui.sakuramemorial.whitelist.slot_hint")
                            .withStyle(ChatFormatting.DARK_GRAY));
                    guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    return;
                }
            }
        }

        // Open 6-side IO Config panel tooltips
        if (ioConfigOpen) {
            var be = menu.getBlockEntity();
            if (isInside(mouseX, mouseY, getAutoInBtnX(), getAutoBtnY(), 34, 14)) {
                Component state = Component
                        .translatable(be.isAutoInput() ? "gui.sakuramemorial.io.on" : "gui.sakuramemorial.io.off")
                        .withStyle(be.isAutoInput() ? ChatFormatting.BLUE : ChatFormatting.GRAY);
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.auto_input", state),
                        mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getAutoOutBtnX(), getAutoBtnY(), 34, 14)) {
                Component state = Component
                        .translatable(be.isAutoOutput() ? "gui.sakuramemorial.io.on" : "gui.sakuramemorial.io.off")
                        .withStyle(be.isAutoOutput() ? ChatFormatting.GOLD : ChatFormatting.GRAY);
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.io.auto_output", state),
                        mouseX, mouseY);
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
                            Component.translatable("gui.sakuramemorial.io.dir." + worldDir.getSerializedName()))
                            .withStyle(ChatFormatting.WHITE));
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
                                .withStyle(ChatFormatting.GRAY));
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getExportInputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.export_input_ae"), mouseX,
                        mouseY);
                return;
            }
            if (isInside(mouseX, mouseY, getExportOutputBtnX(), getExportBtnY(), EXPORT_BTN_W, EXPORT_BTN_H)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.sakuramemorial.export_output_ae"), mouseX,
                        mouseY);
                return;
            }
        }

        // Clear tank (X) button tooltips (with 2-step confirmation & Shift+Left-Click
        // hint)
        if (hoveredClear >= 0) {
            if (pendingClearTankKind == hoveredClear && System.currentTimeMillis() <= pendingClearExpireMs) {
                guiGraphics.renderTooltip(font,
                        Component.translatable("gui.sakuramemorial.clear_tank.confirm")
                                .withStyle(ChatFormatting.YELLOW),
                        mouseX, mouseY);
            } else {
                List<Component> lines = List.of(
                        Component.translatable("gui.sakuramemorial.clear_tank").withStyle(ChatFormatting.WHITE),
                        Component.translatable("gui.sakuramemorial.clear_tank.shift_hint")
                                .withStyle(ChatFormatting.DARK_GRAY));
                guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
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
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }

        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            String statusKey = menu.getBlockEntity().getStarbreakerStatusKey();
            if (!statusKey.isEmpty()) {
                int px = leftPos + machineType.getProgressX();
                int py = topPos + machineType.getProgressY();
                // Compact amber warning badge over progress arrow
                guiGraphics.fill(px + 2, py - 10, px + 16, py - 1, 0xCC441A1A);
                guiGraphics.drawString(font, "!", px + 7, py - 9, 0xFFFF6B6B, false);
                if (isInside(mouseX, mouseY, px, py - 10, 18, 28)) {
                    guiGraphics.renderTooltip(font,
                            Component.translatable(statusKey).withStyle(ChatFormatting.RED),
                            mouseX, mouseY);
                    return;
                }
            }
        }

        // Progress bar tooltip (when JEI is loaded, progress is merged into JEI's
        // clickable area tooltip to avoid overlap)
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
            String header = machineType == SakuraMachineType.SAKURA_GENERATOR
                    ? "gui.sakuramemorial.fluid_fuel"
                    : "gui.sakuramemorial.fluid_input";
            renderFluidTooltip(guiGraphics, menu.getBlockEntity().getInputFluidTank().getFluid(),
                    fluidCapacity, header, mouseX, mouseY);
            return;
        }
        if (machineType.hasSecondaryInputFluidTank() && isInside(mouseX, mouseY,
                leftPos + machineType.getFluidIn2X(),
                topPos + machineType.getFluidInY(),
                tankOuterW, tankOuterH)) {
            if (machineType.hasCoolantTank()) {
                renderCoolantTooltip(guiGraphics, menu.getBlockEntity().getInputFluidTank2().getFluid(),
                        fluidCapacity, mouseX, mouseY);
            } else {
                renderFluidTooltip(guiGraphics, menu.getBlockEntity().getInputFluidTank2().getFluid(),
                        fluidCapacity, "gui.sakuramemorial.fluid_input", mouseX, mouseY);
            }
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

        // Chemical tank tooltips (always drawn inside Sakura Phasor; shows "Requires
        // Mekanism" when Mekanism is absent)
        if (hasChemicalSlots()) {
            IPhasorChemicalHandler chem = menu.getBlockEntity().getChemicalHandler();
            if (machineType.getChemicalInX() >= 0 && isInside(mouseX, mouseY,
                    leftPos + machineType.getChemicalInX(),
                    topPos + machineType.getChemicalInY(),
                    tankOuterW, tankOuterH)) {
                renderChemicalTooltip(guiGraphics, chem, IPhasorChemicalHandler.INPUT_TANK,
                        machineType == SakuraMachineType.SAKURA_GENERATOR
                                ? "gui.sakuramemorial.chemical_fuel_tank"
                                : "gui.sakuramemorial.chemical_input",
                        mouseX, mouseY);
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
        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.sakuramemorial.slot.tool.title").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("gui.sakuramemorial.slot.tool.desc").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.sakuramemorial.slot.tool.no_cost").withStyle(ChatFormatting.GREEN));
            guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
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
            if (st.is(ModTags.Items.PRESSES)) {
                acceptsPresses = true;
            } else {
                moduleNames.add(deferredItem.get().getDescription());
            }
        }
        for (var group : com.sakurarina.sakuramemorial.module.ModuleRecipeGroups
                .getBuiltinGroupsForMachine(machineType)) {
            if (!com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.isGroupAllowedInMachine(machineType,
                    group)) {
                continue;
            }
            if (com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.isMoldGroup(group)) {
                acceptsMolds = true;
            } else {
                moduleNames.add(com.sakurarina.sakuramemorial.client.ClientModuleNameResolver
                        .resolveGroupDisplayName(group));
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
                        1).withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("gui.sakuramemorial.jade.none").withStyle(ChatFormatting.GRAY));
            }
        } else {
            int maxGeneral = MachineUpgradeStats.TOTAL_UPGRADE_SLOTS - MachineUpgradeStats.GENERAL_UPGRADE_START;
            lines.add(Component.translatable("gui.sakuramemorial.slot.upgrade.title").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("gui.sakuramemorial.slot.upgrade.accepts").withStyle(ChatFormatting.GRAY));

            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.SAKURA_ACCELERATION_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.acceleration")
                                .withStyle(ChatFormatting.AQUA),
                        maxGeneral).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.SAKURA_PARALLEL_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.parallel")
                                .withStyle(ChatFormatting.AQUA),
                        maxGeneral).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.SAKURA_ENERGY_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.energy")
                                .withStyle(ChatFormatting.AQUA),
                        maxGeneral).withStyle(ChatFormatting.GRAY));
            }
            if (machineType.isUpgradeAllowedForSlot(relSlot, new ItemStack(ModItems.SAKURA_CAPACITY_CARD.get()))) {
                lines.add(Component.translatable(
                        "gui.sakuramemorial.slot.upgrade.entry",
                        Component.translatable("gui.sakuramemorial.slot.upgrade.cat.capacity")
                                .withStyle(ChatFormatting.AQUA),
                        maxGeneral).withStyle(ChatFormatting.GRAY));
            }
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void renderFluidTooltip(GuiGraphics guiGraphics, FluidStack fluid, int capacity, String headerKey,
            int mouseX, int mouseY) {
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

    private void renderCoolantTooltip(GuiGraphics guiGraphics, FluidStack fluid, int capacity, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.sakuramemorial.fluid_coolant").withStyle(ChatFormatting.AQUA));
        if (fluid.isEmpty()) {
            lines.add(Component.translatable("gui.sakuramemorial.fluid_empty",
                    MachineUpgradeStats.formatCompactNumber(capacity)));
            lines.add(Component.translatable("gui.sakuramemorial.fluid_coolant_hint")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(fluid.getHoverName());
            lines.add(Component.literal(MachineUpgradeStats.formatCompactNumber(fluid.getAmount())
                    + " / " + MachineUpgradeStats.formatCompactNumber(capacity) + " mB")
                    .withStyle(ChatFormatting.AQUA));
            double mult = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.getCoolantMultiplier(fluid);
            if (mult > 1.0) {
                String multStr = (mult == Math.floor(mult))
                        ? Integer.toString((int) mult)
                        : String.format(java.util.Locale.ROOT, "%.1f", mult);
                lines.add(Component.translatable("gui.sakuramemorial.fluid_coolant_mult", multStr)
                        .withStyle(ChatFormatting.GREEN));
            }
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private void renderChemicalTooltip(GuiGraphics guiGraphics, IPhasorChemicalHandler chem, int tank, String headerKey,
            int mouseX, int mouseY) {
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
