package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.menu.AstralSpireDownloadMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireDownloadConfig;
import com.sakurarina.sakuramemorial.network.OpenAstralSpireDownloadGuiPayload;
import com.sakurarina.sakuramemorial.network.SetAstralSpireDownloadFilterPayload;
import com.sakurarina.sakuramemorial.network.UpdateAstralSpireDownloadConfigPayload;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Redrawn 2-tab Starlight Lavender-Violet configuration screen for the Astral Convergence Spire
 * <b>Download Unit</b> ({@code 276×248}).
 * Separates Coolants (T1–T3) and Fuels (Solid / Fluid / Chemical + Ghost Whitelists) into two
 * clean, spacious, clearly labeled tabs that fit comfortably on every GUI scale with cohesive Astral slots.
 */
public class AstralSpireDownloadScreen extends AbstractContainerScreen<AstralSpireDownloadMenu> {

    private static final int AE_TEXT_COLOR = 0x2D1E42;
    public static final int WING_H = 28; // Help (?) only when GuideME loaded

    public boolean isFuelTabActive() {
        return activeTab == TAB_FUEL;
    }

    public net.minecraft.client.renderer.Rect2i getGhostSlotRect(int category, int idx) {
        if (category == SetAstralSpireDownloadFilterPayload.CAT_SOLID) {
            return new net.minecraft.client.renderer.Rect2i(leftPos + SOLID_SLOTS_X + idx * 18, topPos + FUEL_SOLID_Y + 7, 18, 18);
        }
        if (category == SetAstralSpireDownloadFilterPayload.CAT_FLUID) {
            return new net.minecraft.client.renderer.Rect2i(leftPos + FLUID_SLOTS_X + idx * 20, topPos + FUEL_FLUID_Y + 7, 18, 18);
        }
        return new net.minecraft.client.renderer.Rect2i(leftPos + CHEM_SLOTS_X + idx * 20, topPos + FUEL_CHEM_Y + 7, 18, 18);
    }

    private static final int TAB_COOLANT = 0;
    private static final int TAB_FUEL = 1;

    private static final int APPLY_X = 184, APPLY_Y = 3, APPLY_W = 40, APPLY_H = 12;
    private static final int BACK_X = 228, BACK_Y = 3, BACK_W = 40, BACK_H = 12;

    private static final int TAB0_X = 8, TAB0_Y = 21, TAB0_W = 126, TAB_H = 15;
    private static final int TAB1_X = 138, TAB1_Y = 21, TAB1_W = 130;

    // Tab 0 (Coolant) sub-cards inside (8..268, 38..154)
    private static final int COOL_T3_Y = 53;
    private static final int COOL_T2_Y = 73;
    private static final int COOL_T1_Y = 93;
    private static final int COOL_TIMING_Y = 117;

    // Tab 1 (Fuel) sub-cards inside (8..268, 38..154)
    private static final int FUEL_SOLID_Y = 51;
    private static final int FUEL_FLUID_Y = 85;
    private static final int FUEL_CHEM_Y = 119;
    private static final int FUEL_CARD_H = 32;

    private static final int SOLID_SLOTS_X = 150;
    private static final int FLUID_SLOTS_X = 150;
    private static final int CHEM_SLOTS_X = 150;

    private int activeTab = TAB_COOLANT;
    private boolean initializedFromSync = false;
    private int lastAppliedSyncVersion = -1;
    private int openCoolantDropdownTier = 0; // 0 = closed, 1..3 = open tier dropdown
    private int localEditGraceTicks = 0;

    private boolean coolT1En, coolT2En, coolT3En;
    private ResourceLocation coolT1Fluid, coolT2Fluid, coolT3Fluid;
    private boolean solidEn, fluidEn, chemEn;

    private EditBox coolT3TargetBox, coolT2TargetBox, coolT1TargetBox, coolIntBox, coolBatchBox;
    private EditBox solidTargetBox, solidIntBox, solidBatchBox;
    private EditBox fluidTargetBox, fluidIntBox, fluidBatchBox;
    private EditBox chemTargetBox, chemIntBox, chemBatchBox;

    public AstralSpireDownloadScreen(AstralSpireDownloadMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = AstralSpireDownloadMenu.GUI_WIDTH;
        this.imageHeight = AstralSpireDownloadMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 5;
        this.inventoryLabelX = AstralSpireDownloadMenu.PLAYER_INV_X;
        this.inventoryLabelY = AstralSpireDownloadMenu.PLAYER_INV_Y - 9;
    }

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? WING_H : 0;
    }

    private int getTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }

    @Override
    protected void init() {
        super.init();
        // Preserve draft values across window resizes!
        String dCoolT3 = boxVal(coolT3TargetBox, "256000");
        String dCoolT2 = boxVal(coolT2TargetBox, "256000");
        String dCoolT1 = boxVal(coolT1TargetBox, "256000");
        String dCoolInt = boxVal(coolIntBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS));
        String dCoolBat = boxVal(coolBatchBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_COOLANT_BATCH_MB));
        String dSolTgt = boxVal(solidTargetBox, "64");
        String dSolInt = boxVal(solidIntBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS));
        String dSolBat = boxVal(solidBatchBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_SOLID_BATCH_ITEMS));
        String dFldTgt = boxVal(fluidTargetBox, "16000");
        String dFldInt = boxVal(fluidIntBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS));
        String dFldBat = boxVal(fluidBatchBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_FLUID_BATCH_MB));
        String dChmTgt = boxVal(chemTargetBox, "16000");
        String dChmInt = boxVal(chemIntBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS));
        String dChmBat = boxVal(chemBatchBox, Integer.toString(AstralSpireDownloadConfig.DEFAULT_CHEMICAL_BATCH_MB));

        clearWidgets();

        // Tab 0: Coolant boxes
        coolT3TargetBox = addNumericBox(leftPos + 178, topPos + COOL_T3_Y + 3, 64, dCoolT3);
        coolT2TargetBox = addNumericBox(leftPos + 178, topPos + COOL_T2_Y + 3, 64, dCoolT2);
        coolT1TargetBox = addNumericBox(leftPos + 178, topPos + COOL_T1_Y + 3, 64, dCoolT1);
        coolIntBox = addNumericBox(leftPos + 64, topPos + COOL_TIMING_Y + 11, 44, dCoolInt);
        coolBatchBox = addNumericBox(leftPos + 178, topPos + COOL_TIMING_Y + 11, 64, dCoolBat);

        // Tab 1: Fuel boxes (Solid / Fluid / Chemical)
        solidTargetBox = addNumericBox(leftPos + 76, topPos + FUEL_SOLID_Y + 3, 52, dSolTgt);
        solidIntBox = addNumericBox(leftPos + 38, topPos + FUEL_SOLID_Y + 18, 32, dSolInt);
        solidBatchBox = addNumericBox(leftPos + 96, topPos + FUEL_SOLID_Y + 18, 44, dSolBat);

        fluidTargetBox = addNumericBox(leftPos + 76, topPos + FUEL_FLUID_Y + 3, 52, dFldTgt);
        fluidIntBox = addNumericBox(leftPos + 38, topPos + FUEL_FLUID_Y + 18, 32, dFldInt);
        fluidBatchBox = addNumericBox(leftPos + 96, topPos + FUEL_FLUID_Y + 18, 44, dFldBat);

        chemTargetBox = addNumericBox(leftPos + 76, topPos + FUEL_CHEM_Y + 3, 52, dChmTgt);
        chemIntBox = addNumericBox(leftPos + 38, topPos + FUEL_CHEM_Y + 18, 32, dChmInt);
        chemBatchBox = addNumericBox(leftPos + 96, topPos + FUEL_CHEM_Y + 18, 44, dChmBat);

        syncDraftFromMenuIfNeeded();
        updateTabWidgetVisibility();
    }

    private static String boxVal(EditBox box, String fallback) {
        return box != null ? box.getValue() : fallback;
    }

    private EditBox addNumericBox(int x, int y, int w, String initialValue) {
        EditBox box = new EditBox(font, x, y, w, 11, Component.empty());
        box.setMaxLength(18);
        box.setFilter(SakuraNumberParser::isNumericExprFilter);
        box.setValue(initialValue);
        box.setBordered(true);
        addRenderableWidget(box);
        return box;
    }

    private static void syncBoxIfUnfocused(EditBox box, int val) {
        if (box != null && !box.isFocused()) {
            box.setValue(Integer.toString(val));
        }
    }

    private void unfocusAllBoxes() {
        for (var child : children()) {
            if (child instanceof EditBox b && b.isFocused()) {
                b.setFocused(false);
            }
        }
    }

    private void updateTabWidgetVisibility() {
        boolean isCool = (activeTab == TAB_COOLANT);
        setBoxActive(coolT3TargetBox, isCool);
        setBoxActive(coolT2TargetBox, isCool);
        setBoxActive(coolT1TargetBox, isCool);
        setBoxActive(coolIntBox, isCool);
        setBoxActive(coolBatchBox, isCool);

        setBoxActive(solidTargetBox, !isCool);
        setBoxActive(solidIntBox, !isCool);
        setBoxActive(solidBatchBox, !isCool);
        setBoxActive(fluidTargetBox, !isCool);
        setBoxActive(fluidIntBox, !isCool);
        setBoxActive(fluidBatchBox, !isCool);
        setBoxActive(chemTargetBox, !isCool);
        setBoxActive(chemIntBox, !isCool);
        setBoxActive(chemBatchBox, !isCool);
    }

    private static void setBoxActive(EditBox box, boolean show) {
        if (box != null) {
            box.setVisible(show);
            box.active = show;
            if (!show) {
                box.setFocused(false);
            }
        }
    }

    private void syncDraftFromMenuIfNeeded() {
        int ver = menu.getSyncVersion();
        if (ver == 0) {
            return;
        }
        if (initializedFromSync && localEditGraceTicks > 0) {
            lastAppliedSyncVersion = ver;
            return;
        }
        if (!initializedFromSync || lastAppliedSyncVersion != ver) {
            AstralSpireDownloadConfig cfg = menu.getConfig();
            coolT1En = cfg.isCoolantEnabled(1);
            coolT2En = cfg.isCoolantEnabled(2);
            coolT3En = cfg.isCoolantEnabled(3);
            coolT1Fluid = cfg.getSelectedCoolant(1);
            coolT2Fluid = cfg.getSelectedCoolant(2);
            coolT3Fluid = cfg.getSelectedCoolant(3);
            solidEn = cfg.isSolidFuelEnabled();
            fluidEn = cfg.isFluidFuelEnabled();
            chemEn = cfg.isChemicalFuelEnabled();

            syncBoxIfUnfocused(coolT3TargetBox, cfg.getCoolantTargetMb(3));
            syncBoxIfUnfocused(coolT2TargetBox, cfg.getCoolantTargetMb(2));
            syncBoxIfUnfocused(coolT1TargetBox, cfg.getCoolantTargetMb(1));
            syncBoxIfUnfocused(coolIntBox, cfg.getCoolantIntervalTicks());
            syncBoxIfUnfocused(coolBatchBox, cfg.getCoolantBatchMb());

            syncBoxIfUnfocused(solidTargetBox, cfg.getSolidFuelTargetCount());
            syncBoxIfUnfocused(solidIntBox, cfg.getSolidFuelIntervalTicks());
            syncBoxIfUnfocused(solidBatchBox, cfg.getSolidFuelBatchCount());

            syncBoxIfUnfocused(fluidTargetBox, cfg.getFluidFuelTargetMb());
            syncBoxIfUnfocused(fluidIntBox, cfg.getFluidFuelIntervalTicks());
            syncBoxIfUnfocused(fluidBatchBox, cfg.getFluidFuelBatchMb());

            syncBoxIfUnfocused(chemTargetBox, cfg.getChemicalFuelTargetMb());
            syncBoxIfUnfocused(chemIntBox, cfg.getChemicalFuelIntervalTicks());
            syncBoxIfUnfocused(chemBatchBox, cfg.getChemicalFuelBatchMb());

            initializedFromSync = true;
            lastAppliedSyncVersion = ver;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (localEditGraceTicks > 0) {
            localEditGraceTicks--;
        }
        syncDraftFromMenuIfNeeded();
    }

    private void sendConfigToServer() {
        localEditGraceTicks = 15;
        PacketDistributor.sendToServer(new UpdateAstralSpireDownloadConfigPayload(
                menu.containerId,
                coolT1En, parseBox(coolT1TargetBox, 256000), coolT1Fluid,
                coolT2En, parseBox(coolT2TargetBox, 256000), coolT2Fluid,
                coolT3En, parseBox(coolT3TargetBox, 256000), coolT3Fluid,
                parseBox(coolIntBox, AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS),
                parseBox(coolBatchBox, AstralSpireDownloadConfig.DEFAULT_COOLANT_BATCH_MB),
                solidEn, parseBox(solidTargetBox, 64),
                parseBox(solidIntBox, AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS),
                parseBox(solidBatchBox, AstralSpireDownloadConfig.DEFAULT_SOLID_BATCH_ITEMS),
                fluidEn, parseBox(fluidTargetBox, 16000),
                parseBox(fluidIntBox, AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS),
                parseBox(fluidBatchBox, AstralSpireDownloadConfig.DEFAULT_FLUID_BATCH_MB),
                chemEn, parseBox(chemTargetBox, 16000),
                parseBox(chemIntBox, AstralSpireDownloadConfig.DEFAULT_INTERVAL_TICKS),
                parseBox(chemBatchBox, AstralSpireDownloadConfig.DEFAULT_CHEMICAL_BATCH_MB)
        ));
    }

    private static int parseBox(EditBox box, int fallback) {
        if (box == null || box.getValue().isEmpty()) {
            return fallback;
        }
        return SakuraNumberParser.parseIntClamped(box.getValue(), 0, Integer.MAX_VALUE, fallback);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        MultiblockGuiDraw.blitBackground(g, MultiblockGuiDraw.TEX_ASTRAL_DOWNLOAD, leftPos, topPos, imageWidth, imageHeight);

        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, WING_H, MultiblockGuiDraw.Theme.ASTRAL);
            int tx = getTabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz);
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + 4, sz, hov, false, MultiblockGuiDraw.Theme.ASTRAL);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + 4);
        }

        // Header Apply & Back sculpted buttons
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + APPLY_X, topPos + APPLY_Y, APPLY_W, APPLY_H,
                Component.translatable("gui.sakuramemorial.spire.download.apply").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + APPLY_X, topPos + APPLY_Y, APPLY_W, APPLY_H),
                true, 0xFF5AE896, 0xFFB8FFD4);
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + BACK_X, topPos + BACK_Y, BACK_W, BACK_H,
                Component.translatable("gui.sakuramemorial.spire.download.back").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BACK_X, topPos + BACK_Y, BACK_W, BACK_H),
                false, 0xFF9C84BA, 0xFFEAE2F8);

        // 2 Category Tabs cleanly perched above the dark workspace
        String coolTabLbl = "❄ " + Component.translatable("gui.sakuramemorial.spire.download.sec_coolant").getString();
        String fuelTabLbl = "⚡ " + Component.translatable("gui.sakuramemorial.spire.download.solid").getString()
                + " / " + Component.translatable("gui.sakuramemorial.spire.download.fluid").getString()
                + " / " + Component.translatable("gui.sakuramemorial.spire.download.chem").getString();

        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + TAB0_X, topPos + TAB0_Y, TAB0_W, TAB_H,
                MultiblockGuiDraw.truncPx(font, coolTabLbl, Math.round((TAB0_W - 8) / 0.72F)),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + TAB0_X, topPos + TAB0_Y, TAB0_W, TAB_H),
                activeTab == TAB_COOLANT, 0xFF6EE4FF, activeTab == TAB_COOLANT ? 0xFFB8F8FF : 0xFFC8BEDB);
        MultiblockGuiDraw.drawDarkButton(g, font, leftPos + TAB1_X, topPos + TAB1_Y, TAB1_W, TAB_H,
                MultiblockGuiDraw.truncPx(font, fuelTabLbl, Math.round((TAB1_W - 8) / 0.72F)),
                MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + TAB1_X, topPos + TAB1_Y, TAB1_W, TAB_H),
                activeTab == TAB_FUEL, 0xFFFFB266, activeTab == TAB_FUEL ? 0xFFFFE4B5 : 0xFFC8BEDB);

        if (activeTab == TAB_COOLANT) {
            renderCoolantTab(g, mouseX, mouseY);
        } else {
            renderFuelTab(g);
        }
    }

    private void renderCoolantTab(GuiGraphics g, int mouseX, int mouseY) {
        String header = Component.translatable(menu.isGenesisCoolantDisabled()
                ? "gui.sakuramemorial.spire.coolant.disabled_genesis"
                : "gui.sakuramemorial.spire.download.sec_coolant").getString();
        MultiblockGuiDraw.drawScaled(g, font, header, leftPos + 14, topPos + 42, 0.74F,
                menu.isGenesisCoolantDisabled() ? 0xFFFFEE88 : 0xFF9AEBFF, true);

        drawCoolantRow(g, COOL_T3_Y, 3, "T3", coolT3En, coolT3Fluid, 0xFF78E4FF, mouseX, mouseY);
        drawCoolantRow(g, COOL_T2_Y, 2, "T2", coolT2En, coolT2Fluid, 0xFF66FFF0, mouseX, mouseY);
        drawCoolantRow(g, COOL_T1_Y, 1, "T1", coolT1En, coolT1Fluid, 0xFF72A8FF, mouseX, mouseY);

        // Bottom shared interval & batch card
        int cy = topPos + COOL_TIMING_Y;
        drawSubCard(g, leftPos + 14, cy, 248, 30, 0xFF564375);
        MultiblockGuiDraw.drawScaled(g, font, Component.translatable("gui.sakuramemorial.spire.download.interval").getString(),
                leftPos + 20, cy + 13, 0.74F, 0xFFE2D8F5, false);
        MultiblockGuiDraw.drawScaled(g, font, "t", leftPos + 111, cy + 13, 0.72F, 0xFFAFA4C8, false);

        MultiblockGuiDraw.drawScaled(g, font, Component.translatable("gui.sakuramemorial.spire.download.batch").getString(),
                leftPos + 134, cy + 13, 0.74F, 0xFFE2D8F5, false);
        MultiblockGuiDraw.drawScaled(g, font, "mB", leftPos + 245, cy + 13, 0.72F, 0xFFAFA4C8, false);
    }

    private void drawCoolantRow(GuiGraphics g, int relY, int tierRank, String tag, boolean on,
                                ResourceLocation selectedId, int accent, int mouseX, int mouseY) {
        int y = topPos + relY;
        var tierSpecs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(tierRank);
        boolean hasEntries = !tierSpecs.isEmpty();
        boolean effectiveOn = on && hasEntries;
        drawSubCard(g, leftPos + 14, y, 248, 17, effectiveOn ? accent : 0xFF473A60);
        drawToggleChip(g, leftPos + 18, y + 3, 32, 11, tag, effectiveOn, accent);

        int selX = leftPos + 52;
        int selW = 113;
        boolean canSelect = tierSpecs.size() > 1;
        boolean hovSel = canSelect && MultiblockGuiDraw.isInside(mouseX, mouseY, selX, y + 2, selW, 13);
        if (canSelect) {
            g.fill(selX, y + 2, selX + selW, y + 15, hovSel ? accent : 0xFF4C3F68);
            g.fill(selX + 1, y + 3, selX + selW - 1, y + 14, hovSel ? 0xFF2E2448 : 0xFF1A142D);
        }

        int textStartX = selX + 3;
        String displayName;
        boolean selectedIsSolid = false;
        if (hasEntries) {
            com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.CoolantSpec chosen = null;
            if (selectedId != null) {
                for (var sp : tierSpecs) {
                    if (sp.id().equals(selectedId)) {
                        chosen = sp;
                        break;
                    }
                }
            }
            var rep = chosen != null ? chosen : tierSpecs.getFirst();
            selectedIsSolid = (chosen != null && chosen.isSolid());
            String coolantName;
            if (rep.isSolid() && rep.item() != null) {
                g.pose().pushPose();
                g.pose().translate(selX + 2, y + 2.5F, 0.0F);
                g.pose().scale(0.75F, 0.75F, 1.0F);
                g.renderItem(new ItemStack(rep.item()), 0, 0);
                g.pose().popPose();
                textStartX = selX + 16;
                coolantName = new ItemStack(rep.item()).getHoverName().getString();
            } else if (rep.isChemical()) {
                int tint = PhasorChemicalBridge.getChemicalTintById(rep.id());
                int sheen = 0xFFFFFFFF;
                g.pose().pushPose();
                g.pose().translate(selX + 2, y + 2.5F, 0.0F);
                g.pose().scale(0.75F, 0.75F, 1.0F);
                drawDropletBadge(g, 1, 1, tint, sheen);
                g.pose().popPose();
                textStartX = selX + 16;
                Component cname = PhasorChemicalBridge.getChemicalDisplayNameById(rep.id());
                coolantName = cname != null ? cname.getString() : rep.id().toString();
            } else {
                Item bucket = rep.fluid() != null ? rep.fluid().getBucket() : Items.AIR;
                if (bucket != Items.AIR) {
                    g.pose().pushPose();
                    g.pose().translate(selX + 2, y + 2.5F, 0.0F);
                    g.pose().scale(0.75F, 0.75F, 1.0F);
                    g.renderItem(new ItemStack(bucket), 0, 0);
                    g.pose().popPose();
                    textStartX = selX + 16;
                }
                coolantName = rep.fluid() != null
                        ? rep.fluid().getFluidType().getDescription().getString()
                        : rep.id().toString();
            }
            if (chosen != null || !canSelect) {
                displayName = coolantName + " " + rep.multiplierLabel();
            } else {
                displayName = coolantName + " (+" + (tierSpecs.size() - 1) + ") " + rep.multiplierLabel();
            }
        } else {
            displayName = Component.translatable("gui.sakuramemorial.spire.coolant.none").getString();
        }
        int rightEdge = canSelect ? (selX + selW - 8) : (leftPos + 165);
        int maxTextPx = Math.max(36, rightEdge - textStartX);
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, displayName, Math.round(maxTextPx / 0.68F)),
                textStartX, y + 5, 0.68F, effectiveOn ? 0xFFF2EEFF : 0xFF9890AC, false);
        if (canSelect) {
            MultiblockGuiDraw.drawScaled(g, font, "▾", selX + selW - 7, y + 5, 0.70F, hovSel ? accent : 0xFFAFA4C8, false);
        }
        MultiblockGuiDraw.drawScaled(g, font, "≤", leftPos + 168, y + 5, 0.76F, 0xFFCFC4E6, false);
        MultiblockGuiDraw.drawScaled(g, font, selectedIsSolid ? "×" : "mB", leftPos + 245, y + 5, 0.72F, 0xFFAFA4C8, false);
    }

    private ResourceLocation cycleSelectedCoolant(int tierRank, ResourceLocation current, boolean reverse) {
        var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(tierRank);
        if (specs.size() <= 1) {
            return null;
        }
        // Cycle: [null (Auto), spec0, spec1, ...]
        int curIdx = -1;
        if (current != null) {
            for (int i = 0; i < specs.size(); i++) {
                if (specs.get(i).fluidId().equals(current)) {
                    curIdx = i;
                    break;
                }
            }
        }
        int total = specs.size() + 1;
        int nextPos = ((curIdx + 1) + (reverse ? total - 1 : 1)) % total;
        return nextPos == 0 ? null : specs.get(nextPos - 1).fluidId();
    }

    private void renderFuelTab(GuiGraphics g) {
        // Explicit column header strip
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.spire.download.whitelist").getString(),
                leftPos + 150, topPos + 42, 0.68F, 0xFFC8BBE0, false);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.spire.download.header_cols").getString(),
                leftPos + 16, topPos + 42, 0.68F, 0xFFC8BBE0, false);

        // 1. Solid Fuel Card
        drawFuelCardShell(g, FUEL_SOLID_Y, Component.translatable("gui.sakuramemorial.spire.download.solid").getString(),
                solidEn, 0xFFFFB74D, "×");
        for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
            int sx = leftPos + SOLID_SLOTS_X + i * 18;
            int sy = topPos + FUEL_SOLID_Y + 7;
            drawGhostSlot(g, sx, sy, 0xFF7B6299);
            ItemStack filter = menu.getConfig().getSolidFilter(i);
            if (!filter.isEmpty()) {
                g.renderItem(filter, sx + 1, sy + 1);
            }
        }

        // 2. Fluid Fuel Card
        drawFuelCardShell(g, FUEL_FLUID_Y, Component.translatable("gui.sakuramemorial.spire.download.fluid").getString(),
                fluidEn, 0xFF62C8FF, "mB");
        for (int i = 0; i < AstralSpireDownloadConfig.FLUID_FILTER_SLOTS; i++) {
            int sx = leftPos + FLUID_SLOTS_X + i * 20;
            int sy = topPos + FUEL_FLUID_Y + 7;
            drawGhostSlot(g, sx, sy, 0xFF4D7DA8);
            ResourceLocation fid = menu.getConfig().getFluidFilter(i);
            if (fid != null) {
                Fluid fluid = BuiltInRegistries.FLUID.get(fid);
                if (fluid != Fluids.EMPTY) {
                    Item bucket = fluid.getBucket();
                    if (bucket != Items.AIR) {
                        g.renderItem(new ItemStack(bucket), sx + 1, sy + 1);
                    } else {
                        drawDropletBadge(g, sx + 2, sy + 2, 0xFF52B8FF, 0xFFB8ECFF);
                    }
                }
            }
        }
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, Component.translatable("gui.sakuramemorial.spire.download.fluid_hint").getString(), Math.round(48 / 0.62F)),
                leftPos + 212, topPos + FUEL_FLUID_Y + 12, 0.62F, 0xFF9FB8D4, false);

        // 3. Chemical Fuel Card
        boolean chemReady = menu.isMekLoaded() && menu.isAppMekLoaded();
        drawFuelCardShell(g, FUEL_CHEM_Y, Component.translatable("gui.sakuramemorial.spire.download.chem").getString(),
                chemEn && chemReady, 0xFFD88CFF, "mB");
        for (int i = 0; i < AstralSpireDownloadConfig.CHEMICAL_FILTER_SLOTS; i++) {
            int sx = leftPos + CHEM_SLOTS_X + i * 20;
            int sy = topPos + FUEL_CHEM_Y + 7;
            drawGhostSlot(g, sx, sy, 0xFF7D549E);
            ResourceLocation cid = menu.getConfig().getChemicalFilter(i);
            if (cid != null) {
                drawDropletBadge(g, sx + 2, sy + 2, 0xFFB86CFF, 0xFFF2D4FF);
            }
        }
        String chemHint = Component.translatable(chemReady
                ? "gui.sakuramemorial.spire.download.chem_hint"
                : "gui.sakuramemorial.spire.download.chem_missing").getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, chemHint, Math.round(48 / 0.62F)),
                leftPos + 212, topPos + FUEL_CHEM_Y + 12, 0.62F, chemReady ? 0xFFC2A8D8 : 0xFFFF8894, false);
    }

    private void drawFuelCardShell(GuiGraphics g, int relY, String label, boolean on, int accent, String unit) {
        int y = topPos + relY;
        drawSubCard(g, leftPos + 14, y, 248, FUEL_CARD_H, on ? accent : 0xFF473A60);
        drawToggleChip(g, leftPos + 18, y + 3, 48, 11, label, on, accent);
        MultiblockGuiDraw.drawScaled(g, font, "≤", leftPos + 68, y + 5, 0.74F, 0xFFD5CBE8, false);
        MultiblockGuiDraw.drawScaled(g, font, unit, leftPos + 131, y + 5, 0.68F, 0xFFAFA4C8, false);

        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.spire.download.col_interval").getString(),
                leftPos + 18, y + 20, 0.68F, 0xFFADA2C4, false);
        MultiblockGuiDraw.drawScaled(g, font, "t", leftPos + 72, y + 20, 0.68F, 0xFFADA2C4, false);
        MultiblockGuiDraw.drawScaled(g, font, "×", leftPos + 86, y + 20, 0.68F, 0xFFADA2C4, false);
    }

    private static void drawSubCard(GuiGraphics g, int x, int y, int w, int h, int border) {
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF231B38, 0xFF1A142B);
    }

    private void drawToggleChip(GuiGraphics g, int x, int y, int w, int h, String label, boolean on, int accent) {
        g.fill(x, y, x + w, y + h, on ? accent : 0xFF4D4163);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, on ? 0xFF2B2244 : 0xFF161124);
        g.fill(x + 2, y + 2, x + 5, y + h - 2, on ? accent : 0xFF5D5370);
        MultiblockGuiDraw.drawCenteredScaled(g, font, label, x + 5, y, w - 6, h, 0.70F,
                on ? 0xFFFFFFFF : 0xFF9C94B0, true);
    }

    private static void drawGhostSlot(GuiGraphics g, int x, int y, int border) {
        g.fill(x, y, x + 18, y + 18, border);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF120E1E);
    }

    private static void drawDropletBadge(GuiGraphics g, int x, int y, int main, int sheen) {
        g.fill(x + 5, y + 1, x + 9, y + 3, main);
        g.fill(x + 3, y + 3, x + 11, y + 6, main);
        g.fill(x + 2, y + 6, x + 12, y + 11, main);
        g.fill(x + 4, y + 11, x + 10, y + 13, main);
        g.fill(x + 4, y + 5, x + 6, y + 9, sheen);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String clippedTitle = MultiblockGuiDraw.truncPx(font, title.getString(), 170);
        g.drawString(font, clippedTitle, titleLabelX, titleLabelY, AE_TEXT_COLOR, false);
        MultiblockGuiDraw.drawScaled(g, font, playerInventoryTitle.getString(),
                inventoryLabelX, AstralSpireDownloadMenu.PLAYER_INV_Y - 7, 0.72F, AE_TEXT_COLOR, false);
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
        int tx = getTabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (button == 0 && GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz)) {
            unfocusAllBoxes();
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/astral_convergence_spire.md");
            }
            return true;
        }
        if (button == 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BACK_X, topPos + BACK_Y, BACK_W, BACK_H)) {
            openCoolantDropdownTier = 0;
            unfocusAllBoxes();
            PacketDistributor.sendToServer(new OpenAstralSpireDownloadGuiPayload(menu.containerId, true));
            return true;
        }
        if (button == 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + APPLY_X, topPos + APPLY_Y, APPLY_W, APPLY_H)) {
            openCoolantDropdownTier = 0;
            unfocusAllBoxes();
            sendConfigToServer();
            return true;
        }

        // Open coolant dropdown menu intercepts clicks first
        if (activeTab == TAB_COOLANT && openCoolantDropdownTier != 0) {
            if (handleCoolantDropdownClick(mouseX, mouseY, button)) {
                return true;
            }
            openCoolantDropdownTier = 0;
        }

        // Tab switch
        if (button == 0) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + TAB0_X, topPos + TAB0_Y, TAB0_W, TAB_H)) {
                openCoolantDropdownTier = 0;
                unfocusAllBoxes();
                activeTab = TAB_COOLANT;
                updateTabWidgetVisibility();
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + TAB1_X, topPos + TAB1_Y, TAB1_W, TAB_H)) {
                openCoolantDropdownTier = 0;
                unfocusAllBoxes();
                activeTab = TAB_FUEL;
                updateTabWidgetVisibility();
                return true;
            }
        }

        if (activeTab == TAB_COOLANT && (button == 0 || button == 1)) {
            boolean reverse = (button == 1);
            if (button == 0) {
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + COOL_T3_Y + 3, 32, 11)) {
                    unfocusAllBoxes(); coolT3En = !coolT3En; sendConfigToServer(); return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + COOL_T2_Y + 3, 32, 11)) {
                    unfocusAllBoxes(); coolT2En = !coolT2En; sendConfigToServer(); return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + COOL_T1_Y + 3, 32, 11)) {
                    unfocusAllBoxes(); coolT1En = !coolT1En; sendConfigToServer(); return true;
                }
            }
            int[] rowYs = {COOL_T3_Y, COOL_T2_Y, COOL_T1_Y};
            int[] tiers = {3, 2, 1};
            for (int i = 0; i < 3; i++) {
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 52, topPos + rowYs[i] + 2, 113, 13)) {
                    unfocusAllBoxes();
                    int tier = tiers[i];
                    var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(tier);
                    if (specs.size() <= 1) {
                        return true;
                    }
                    if (button == 0) {
                        openCoolantDropdownTier = (openCoolantDropdownTier == tier) ? 0 : tier;
                    } else {
                        setSelectedCoolantForTier(tier, cycleSelectedCoolant(tier, getSelectedCoolantForTier(tier), reverse));
                        sendConfigToServer();
                    }
                    return true;
                }
            }
        } else if (activeTab == TAB_FUEL) {
            if (button == 0) {
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + FUEL_SOLID_Y + 3, 48, 11)) {
                    unfocusAllBoxes(); solidEn = !solidEn; sendConfigToServer(); return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + FUEL_FLUID_Y + 3, 48, 11)) {
                    unfocusAllBoxes(); fluidEn = !fluidEn; sendConfigToServer(); return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 18, topPos + FUEL_CHEM_Y + 3, 48, 11)) {
                    unfocusAllBoxes(); chemEn = !chemEn; sendConfigToServer(); return true;
                }
            }
            if (button == 0 || button == 1) {
                boolean clear = (button == 1);
                for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + SOLID_SLOTS_X + i * 18, topPos + FUEL_SOLID_Y + 7, 18, 18)) {
                        unfocusAllBoxes();
                        PacketDistributor.sendToServer(new SetAstralSpireDownloadFilterPayload(
                                menu.containerId, SetAstralSpireDownloadFilterPayload.CAT_SOLID, i, clear));
                        return true;
                    }
                }
                for (int i = 0; i < AstralSpireDownloadConfig.FLUID_FILTER_SLOTS; i++) {
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + FLUID_SLOTS_X + i * 20, topPos + FUEL_FLUID_Y + 7, 18, 18)) {
                        unfocusAllBoxes();
                        PacketDistributor.sendToServer(new SetAstralSpireDownloadFilterPayload(
                                menu.containerId, SetAstralSpireDownloadFilterPayload.CAT_FLUID, i, clear));
                        return true;
                    }
                }
                for (int i = 0; i < AstralSpireDownloadConfig.CHEMICAL_FILTER_SLOTS; i++) {
                    if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + CHEM_SLOTS_X + i * 20, topPos + FUEL_CHEM_Y + 7, 18, 18)) {
                        unfocusAllBoxes();
                        PacketDistributor.sendToServer(new SetAstralSpireDownloadFilterPayload(
                                menu.containerId, SetAstralSpireDownloadFilterPayload.CAT_CHEMICAL, i, clear));
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) { // Enter
            sendConfigToServer();
            return true;
        }
        for (var child : children()) {
            if (child instanceof EditBox box && box.isFocused()) {
                if (box.keyPressed(keyCode, scanCode, modifiers) || keyCode != 256) {
                    return true;
                }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (activeTab == TAB_COOLANT && openCoolantDropdownTier != 0) {
            renderCoolantDropdownPopup(g, mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
        int tx = getTabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (activeTab == TAB_COOLANT) {
            renderCoolantTooltips(g, mouseX, mouseY);
        } else if (activeTab == TAB_FUEL) {
            renderFilterTooltips(g, mouseX, mouseY);
        }
    }

    private ResourceLocation getSelectedCoolantForTier(int tier) {
        return switch (tier) {
            case 3 -> coolT3Fluid;
            case 2 -> coolT2Fluid;
            case 1 -> coolT1Fluid;
            default -> null;
        };
    }

    private void setSelectedCoolantForTier(int tier, ResourceLocation id) {
        switch (tier) {
            case 3 -> coolT3Fluid = id;
            case 2 -> coolT2Fluid = id;
            case 1 -> coolT1Fluid = id;
            default -> {}
        }
    }

    private int getCoolantRowRelY(int tier) {
        return switch (tier) {
            case 3 -> COOL_T3_Y;
            case 2 -> COOL_T2_Y;
            default -> COOL_T1_Y;
        };
    }

    private boolean handleCoolantDropdownClick(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(openCoolantDropdownTier);
        if (specs.size() <= 1) {
            return false;
        }
        int rowH = 14;
        int optCount = specs.size() + 1;
        int popX = leftPos + 52;
        int popW = 136;
        int popY = topPos + getCoolantRowRelY(openCoolantDropdownTier) + 15;
        int popH = optCount * rowH + 2;
        if (!MultiblockGuiDraw.isInside(mouseX, mouseY, popX, popY, popW, popH)) {
            return false;
        }
        int idx = (int) ((mouseY - (popY + 1)) / rowH);
        if (idx >= 0 && idx < optCount) {
            ResourceLocation chosen = (idx == 0) ? null : specs.get(idx - 1).id();
            setSelectedCoolantForTier(openCoolantDropdownTier, chosen);
            openCoolantDropdownTier = 0;
            sendConfigToServer();
            return true;
        }
        return false;
    }

    private void renderCoolantDropdownPopup(GuiGraphics g, int mouseX, int mouseY) {
        var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(openCoolantDropdownTier);
        if (specs.size() <= 1) {
            openCoolantDropdownTier = 0;
            return;
        }
        int rowH = 14;
        int optCount = specs.size() + 1;
        int popX = leftPos + 52;
        int popW = 136;
        int popY = topPos + getCoolantRowRelY(openCoolantDropdownTier) + 15;
        int popH = optCount * rowH + 2;
        ResourceLocation curSel = getSelectedCoolantForTier(openCoolantDropdownTier);

        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 320.0F);
        g.fill(popX - 1, popY - 1, popX + popW + 1, popY + popH + 1, 0xFF78E4FF);
        g.fill(popX, popY, popX + popW, popY + popH, 0xF5151026);

        for (int i = 0; i < optCount; i++) {
            int ry = popY + 1 + i * rowH;
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, popX + 1, ry, popW - 2, rowH);
            boolean isSel = (i == 0) ? (curSel == null) : specs.get(i - 1).id().equals(curSel);
            if (hov) {
                g.fill(popX + 1, ry, popX + popW - 1, ry + rowH, 0xFF392B5C);
            } else if (isSel) {
                g.fill(popX + 1, ry, popX + popW - 1, ry + rowH, 0xFF271E42);
            }

            if (i == 0) {
                String lbl = (isSel ? "▶ " : "  ")
                        + Component.translatable("gui.sakuramemorial.spire.download.auto_tier",
                                openCoolantDropdownTier).getString();
                MultiblockGuiDraw.drawScaled(g, font, lbl, popX + 4, ry + 4, 0.70F,
                        isSel ? 0xFF72FFAA : 0xFFE6DCFA, false);
            } else {
                var sp = specs.get(i - 1);
                int tx = popX + 4;
                if (sp.isChemical()) {
                    int tint = PhasorChemicalBridge.getChemicalTintById(sp.id());
                    g.pose().pushPose();
                    g.pose().translate(popX + 3, ry + 1.5F, 0.0F);
                    g.pose().scale(0.75F, 0.75F, 1.0F);
                    drawDropletBadge(g, 1, 1, tint, 0xFFFFFFFF);
                    g.pose().popPose();
                    tx = popX + 17;
                } else {
                    Item bucket = sp.fluid() != null ? sp.fluid().getBucket() : Items.AIR;
                    if (bucket != Items.AIR) {
                        g.pose().pushPose();
                        g.pose().translate(popX + 3, ry + 1.0F, 0.0F);
                        g.pose().scale(0.75F, 0.75F, 1.0F);
                        g.renderItem(new ItemStack(bucket), 0, 0);
                        g.pose().popPose();
                        tx = popX + 17;
                    }
                }
                String spName;
                if (sp.isChemical()) {
                    Component cname = PhasorChemicalBridge.getChemicalDisplayNameById(sp.id());
                    spName = cname != null ? cname.getString() : sp.id().toString();
                } else {
                    spName = sp.fluid() != null
                            ? sp.fluid().getFluidType().getDescription().getString()
                            : sp.id().toString();
                }
                String rowText = (isSel ? "▶ " : "") + spName + " " + sp.multiplierLabel();
                int maxPx = Math.max(40, (popX + popW - 4) - tx);
                MultiblockGuiDraw.drawScaled(g, font,
                        MultiblockGuiDraw.truncPx(font, rowText, Math.round(maxPx / 0.68F)),
                        tx, ry + 4, 0.68F,
                        isSel ? 0xFF72FFAA : (sp.isChemical() ? 0xFFE2B8FF : 0xFFF2EEFF), false);
            }
        }
        g.pose().popPose();
    }

    private void renderCoolantTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int[] ys = {COOL_T3_Y, COOL_T2_Y, COOL_T1_Y};
        int[] tiers = {3, 2, 1};
        ResourceLocation[] sels = {coolT3Fluid, coolT2Fluid, coolT1Fluid};
        for (int i = 0; i < 3; i++) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 52, topPos + ys[i] + 2, 113, 13)) {
                var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(tiers[i]);
                if (specs.isEmpty()) return;
                List<Component> tip = new java.util.ArrayList<>();
                ResourceLocation sel = sels[i];
                tip.add(Component.literal("T" + tiers[i]
                        + (sel == null ? Component.translatable("gui.sakuramemorial.spire.download.auto_suffix").getString() : ""))
                        .withStyle(ChatFormatting.AQUA));
                for (var sp : specs) {
                    boolean isSel = sp.id().equals(sel);
                    String prefix = isSel ? "▶ " : "• ";
                    String spName;
                    if (sp.isSolid() && sp.item() != null) {
                        spName = new ItemStack(sp.item()).getHoverName().getString();
                    } else if (sp.isChemical()) {
                        Component cname = PhasorChemicalBridge.getChemicalDisplayNameById(sp.id());
                        spName = (cname != null ? cname.getString() : sp.id().toString());
                    } else {
                        spName = sp.fluid() != null
                                ? sp.fluid().getFluidType().getDescription().getString()
                                : sp.id().toString();
                    }
                    tip.add(Component.literal(prefix + spName + " " + sp.multiplierLabel())
                            .withStyle(isSel ? ChatFormatting.GREEN : (sp.isChemical() ? ChatFormatting.LIGHT_PURPLE : (sp.isSolid() ? ChatFormatting.WHITE : ChatFormatting.GRAY))));
                }
                boolean hasChemInTier = specs.stream().anyMatch(com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.CoolantSpec::isChemical);
                if (hasChemInTier && !menu.isAppMekLoaded()) {
                    tip.add(Component.translatable("gui.sakuramemorial.spire.download.chem_missing")
                            .withStyle(ChatFormatting.RED));
                }
                if (specs.size() > 1) {
                    tip.add(Component.translatable("gui.sakuramemorial.spire.download.cycle_coolant")
                            .withStyle(ChatFormatting.YELLOW));
                }
                g.renderComponentTooltip(font, tip, mouseX, mouseY);
                return;
            }
        }
    }

    private void renderFilterTooltips(GuiGraphics g, int mouseX, int mouseY) {
        for (int i = 0; i < AstralSpireDownloadConfig.SOLID_FILTER_SLOTS; i++) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + SOLID_SLOTS_X + i * 18, topPos + FUEL_SOLID_Y + 7, 18, 18)) {
                ItemStack st = menu.getConfig().getSolidFilter(i);
                if (!st.isEmpty()) {
                    g.renderComponentTooltip(font, List.of(
                            st.getHoverName(),
                            Component.translatable("gui.sakuramemorial.spire.download.filter_clear").withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                } else {
                    g.renderTooltip(font, Component.translatable("gui.sakuramemorial.spire.download.filter_solid_empty"), mouseX, mouseY);
                }
                return;
            }
        }
        for (int i = 0; i < AstralSpireDownloadConfig.FLUID_FILTER_SLOTS; i++) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + FLUID_SLOTS_X + i * 20, topPos + FUEL_FLUID_Y + 7, 18, 18)) {
                ResourceLocation fid = menu.getConfig().getFluidFilter(i);
                if (fid != null) {
                    Fluid f = BuiltInRegistries.FLUID.get(fid);
                    Component name = f != Fluids.EMPTY ? f.getFluidType().getDescription() : Component.literal(fid.toString());
                    g.renderComponentTooltip(font, List.of(
                            name,
                            Component.translatable("gui.sakuramemorial.spire.download.filter_clear").withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                } else {
                    g.renderTooltip(font, Component.translatable("gui.sakuramemorial.spire.download.filter_fluid_empty"), mouseX, mouseY);
                }
                return;
            }
        }
        for (int i = 0; i < AstralSpireDownloadConfig.CHEMICAL_FILTER_SLOTS; i++) {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + CHEM_SLOTS_X + i * 20, topPos + FUEL_CHEM_Y + 7, 18, 18)) {
                ResourceLocation cid = menu.getConfig().getChemicalFilter(i);
                if (cid != null) {
                    Component cname = PhasorChemicalBridge.getChemicalDisplayNameById(cid);
                    g.renderComponentTooltip(font, List.of(
                            cname != null ? cname : Component.literal(cid.toString()),
                            Component.translatable("gui.sakuramemorial.spire.download.filter_clear").withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                } else {
                    g.renderTooltip(font, Component.translatable("gui.sakuramemorial.spire.download.filter_chem_empty"), mouseX, mouseY);
                }
                return;
            }
        }
    }
}
