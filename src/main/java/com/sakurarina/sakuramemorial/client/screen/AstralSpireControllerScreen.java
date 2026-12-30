package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireUnitBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.machine.RedstoneControlMode;
import com.sakurarina.sakuramemorial.menu.AstralSpireControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.network.CycleAstralSpireRedstonePayload;
import com.sakurarina.sakuramemorial.network.OpenAstralSpireDownloadGuiPayload;
import com.sakurarina.sakuramemorial.network.ToggleAstralSpireVfxPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Redrawn Starlight Lavender-Violet &amp; Cosmic Indigo GUI for the <b>Astral Convergence Spire Controller</b>.
 * Backed by custom pixel-art texture {@code textures/gui/multiblock/astral_spire_core.png} with
 * high-contrast glossy gauges, non-overlapping status/module pills, framed coolant trio, and 4×4 fuel bay.
 */
public class AstralSpireControllerScreen extends AbstractContainerScreen<AstralSpireControllerMenu> {

    private static final int AE_TEXT_COLOR = 0x2D1E42;
    public static final int WING_H = 94; // 4 tabs: Help (?) [if loaded] -> VFX -> Redstone -> Download

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? 116 : 94;
    }

    public net.minecraft.client.renderer.Rect2i getJeiClickArea() {
        return new net.minecraft.client.renderer.Rect2i(BURN_BAR_X, BURN_BAR_Y, BURN_BAR_W, BURN_BAR_H);
    }

    private static final int DASH_X = 8;
    private static final int DASH_Y = 20;
    private static final int DASH_W = 182;

    private static final int AE_BAR_X = DASH_X + 6;
    private static final int AE_BAR_Y = DASH_Y + 19;
    private static final int ENERGY_BAR_W = DASH_W - 12; // 170
    private static final int ENERGY_BAR_H = 14;

    private static final int FE_BAR_X = DASH_X + 6;
    private static final int FE_BAR_Y = DASH_Y + 36;

    private static final int GEN_ROW_Y = DASH_Y + 53;

    private static final int BURN_BAR_X = DASH_X + 6;
    private static final int BURN_BAR_Y = DASH_Y + 67;
    private static final int BURN_BAR_W = DASH_W - 12;
    private static final int BURN_BAR_H = 11;

    private static final int COOLANT_TITLE_Y = DASH_Y + 81;
    private static final int COOLANT_BAR_Y = DASH_Y + 90;
    private static final int COOLANT_BAR_W = 54;
    private static final int COOLANT_BAR_H = 10;

    public AstralSpireControllerScreen(AstralSpireControllerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = AstralSpireControllerMenu.GUI_WIDTH;
        this.imageHeight = AstralSpireControllerMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 6;
        this.inventoryLabelX = AstralSpireControllerMenu.PLAYER_INV_X;
        this.inventoryLabelY = AstralSpireControllerMenu.PLAYER_INV_Y - 11;
    }

    // Unified left sidebar order: Help (?) [if loaded] -> VFX -> Custom 3D Model -> Redstone Mode -> Download Unit
    private int getHelpTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }
    private int getHelpTabY() { return topPos + 4; }

    private int getVfxTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }
    private int getVfxTabY() { return topPos + (GuideMeBridge.isLoaded() ? 26 : 4); }

    private int getModelTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }
    private int getModelTabY() { return getVfxTabY() + 22; }

    private int getRedstoneTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }
    private int getRedstoneTabY() { return getModelTabY() + 22; }

    private int getDownloadTabX() { return leftPos - SakuraMachineScreen.LEFT_WING_W + 4; }
    private int getDownloadTabY() { return getRedstoneTabY() + 22; }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        MultiblockGuiDraw.blitBackground(g, MultiblockGuiDraw.TEX_ASTRAL_CORE, leftPos, topPos, imageWidth, imageHeight);

        // Cohesive Astral Lavender left sidebar wing (no blank hole when GuideME absent)
        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), MultiblockGuiDraw.Theme.ASTRAL);
        if (GuideMeBridge.isLoaded()) {
            int hx = getHelpTabX();
            int hy = getHelpTabY();
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, hx, hy, SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H);
            MultiblockGuiDraw.drawThemedSquareButton(g, hx, hy, SakuraMachineScreen.HELP_TAB_W, hov, false, MultiblockGuiDraw.Theme.ASTRAL);
            SakuraMachineScreen.drawHelpIcon(g, hx, hy);
        }
        drawVfxTab(g, mouseX, mouseY);
        drawModelTab(g, mouseX, mouseY);
        drawRedstoneTab(g, mouseX, mouseY);
        drawDownloadTab(g, mouseX, mouseY);

        renderTelemetryDashboard(g);
    }

    private void renderTelemetryDashboard(GuiGraphics g) {
        int dx = leftPos + DASH_X;
        int dy = topPos + DASH_Y;

        boolean formed = menu.isFormed();
        boolean online = menu.isOnline();

        // Top status pill + online pill (dynamically bounded against netW)
        String netTxt = Component.translatable(online
                ? "gui.sakuramemorial.spire.net.online"
                : "gui.sakuramemorial.spire.net.offline").getString();
        int netW = Math.round(font.width(netTxt) * 0.72F) + 12;

        String formTxt = Component.translatable(formed
                ? "gui.sakuramemorial.spire.status.formed"
                : "gui.sakuramemorial.spire.status.unformed").getString();
        int maxFormPx = Math.max(40, Math.round((DASH_W - 26 - netW) / 0.72F));
        MultiblockGuiDraw.drawStatusPill(g, font, dx + 5, dy + 4, 12,
                MultiblockGuiDraw.truncPx(font, formTxt, maxFormPx),
                formed ? 0xFF3E8C68 : 0xFF8C3E50,
                formed ? 0xFF153027 : 0xFF33141E,
                formed ? 0xFF66FFA6 : 0xFFFF6B7A,
                formed ? 0xFF9EFFC8 : 0xFFFFA8B6, 0.72F);

        MultiblockGuiDraw.drawStatusPill(g, font, dx + DASH_W - 5 - netW, dy + 4, 12, netTxt,
                online ? 0xFF3E849C : 0xFF564F66,
                online ? 0xFF142A36 : 0xFF211C2E,
                online ? 0xFF62F0FF : 0xFF7D7890,
                online ? 0xFFB8F8FF : 0xFFAFA8C0, 0.72F);

        if (!formed) {
            String msg = menu.getFailureMessage().isEmpty()
                    ? Component.translatable("gui.sakuramemorial.spire.unformed_hint").getString()
                    : menu.getFailureMessage();
            g.drawWordWrap(font, Component.literal(msg), dx + 7, dy + 24, DASH_W - 14, 0xFFFFA6B4);
            return;
        }

        // AE Energy Bar
        double aeRatio = menu.isAeInfinite() ? 1.0 : AstralSpireEnergyFormat.ratio(menu.getAeStored(), menu.getAeMax());
        String aeLabel = menu.isAeInfinite()
                ? Component.translatable("gui.sakuramemorial.spire.bar.ae_infinite").getString()
                : ("AE: " + AstralSpireCellTier.formatEnergy(menu.getAeStored())
                        + " / " + AstralSpireCellTier.formatEnergy(menu.getAeMax()));
        MultiblockGuiDraw.drawGlossyBar(g, font, leftPos + AE_BAR_X, topPos + AE_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H,
                aeRatio, 0xFF5C4682, 0xFF120D1F, 0xFF4CC9F0, 0xFFD964A8, aeLabel, 0.74F);

        // FE Energy Bar
        double feRatio = menu.isFeInfinite() ? 1.0 : AstralSpireEnergyFormat.ratio(menu.getFeStored(), menu.getFeMax());
        String feLabel = menu.isFeInfinite()
                ? Component.translatable("gui.sakuramemorial.spire.bar.fe_infinite").getString()
                : (menu.getFeMax().signum() > 0
                        ? ("FE: " + AstralSpireCellTier.formatEnergy(menu.getFeStored())
                                + " / " + AstralSpireCellTier.formatEnergy(menu.getFeMax()))
                        : Component.translatable("gui.sakuramemorial.spire.no_fe_cells").getString());
        MultiblockGuiDraw.drawGlossyBar(g, font, leftPos + FE_BAR_X, topPos + FE_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H,
                feRatio, 0xFF6B4652, 0xFF150E1C, 0xFFFFC154, 0xFFE64C5C, feLabel, 0.74F);

        // Generation telemetry + non-overlapping module pills (DL / UP / Coolant Multiplier)
        int genY = topPos + GEN_ROW_Y;
        boolean coolantDisabled = menu.isGenesisCoolantDisabled();
        String multText = coolantDisabled
                ? Component.translatable("gui.sakuramemorial.state.off").getString()
                : menu.getActiveCoolantTier().multiplierLabel();
        int multColor = coolantDisabled
                ? 0xFFFFF2A6
                : switch (menu.getActiveCoolantTier()) {
                    case T3_STELLAR_PERMAFROST -> 0xFF78E4FF;
                    case T2_GLACIAL_AETHER -> 0xFF66FFF0;
                    case T1_WATER -> 0xFF7AB2FF;
                    case NONE -> 0xFFA49DB8;
                };

        int rightCursor = dx + DASH_W - 6;
        int multW = Math.max(22, Math.round(font.width(multText) * 0.72F) + 6);
        rightCursor -= multW;
        drawMiniBadge(g, rightCursor, genY, multW, 11, multText, multColor, 0xFF211A36);

        if (menu.hasUploadUnit() && menu.isOnline()) {
            String upTxt = Component.translatable("gui.sakuramemorial.spire.badge.upload").getString();
            int upW = Math.max(16, Math.round(font.width(upTxt) * 0.72F) + 6);
            rightCursor -= (upW + 2);
            drawMiniBadge(g, rightCursor, genY, upW, 11, upTxt, 0xFF72FF9C, 0xFF163024);
        }
        if (menu.hasDownloadUnit()) {
            String dlTxt = Component.translatable("gui.sakuramemorial.spire.badge.download").getString();
            int dlW = Math.max(16, Math.round(font.width(dlTxt) * 0.72F) + 6);
            rightCursor -= (dlW + 2);
            drawMiniBadge(g, rightCursor, genY, dlW, 11, dlTxt, 0xFF72E4FF, 0xFF15293A);
        }

        boolean bothInfinite = menu.isAeInfinite() && (menu.getFeMax().signum() == 0 || menu.isFeInfinite());
        String genText = bothInfinite
                ? Component.translatable("gui.sakuramemorial.spire.gen_genesis").getString()
                : ("⚡ " + AstralSpireCellTier.formatEnergy(menu.getTotalGenAe()) + " AE/t");
        int genColor = menu.getVisualState() == AstralSpireControllerBlockEntity.VisualState.FULL
                ? 0xFFFFEE75
                : (menu.getTotalGenAe().signum() > 0 ? 0xFFFFA8DC : 0xFFA29CB8);
        int maxGenPx = Math.max(40, Math.round((rightCursor - (dx + 8)) / 0.78F));
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, genText, maxGenPx),
                dx + 6, genY + 2, 0.78F, genColor, true);

        // Burn Reactor Progress Bar
        double burnRatio = bothInfinite ? 1.0
                : (menu.getBurnMax() > 0 && menu.getBurnRemaining() > 0
                        ? (double) menu.getBurnRemaining() / menu.getBurnMax() : 0.0);
        String burnTxt = bothInfinite
                ? Component.translatable("gui.sakuramemorial.spire.genesis_mode").getString()
                : (menu.getBurnMax() > 0 && menu.getBurnRemaining() > 0
                        ? String.format(Locale.ROOT, "%.1fs", menu.getBurnRemaining() / 20.0)
                        : Component.translatable("gui.sakuramemorial.spire.passive_only").getString());
        MultiblockGuiDraw.drawGlossyBar(g, font, leftPos + BURN_BAR_X, topPos + BURN_BAR_Y, BURN_BAR_W, BURN_BAR_H,
                burnRatio, 0xFF564373, 0xFF120D1D,
                bothInfinite ? 0xFFFFEA8A : 0xFFFFD54F,
                bothInfinite ? 0xFFFF88CC : 0xFFFF6D26,
                burnTxt, 0.70F);

        // Coolant active header + Voltaic Surge byproduct mini-bar on the right half
        Component coolTitle = coolantDisabled
                ? Component.translatable("gui.sakuramemorial.spire.coolant.disabled_genesis")
                : Component.translatable(menu.getActiveCoolantTier().translationKey());
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, coolTitle.getString(), Math.round(78 / 0.72F)),
                dx + 6, topPos + COOLANT_TITLE_Y, 0.72F, multColor, false);

        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductVoltaicAmount();
        if (bpAmt > 0L) {
            long bpThresh = Math.max(1_000L, menu.getByproductAeThreshold());
            double bpRatio = Math.min(1.0, AstralSpireEnergyFormat.ratio(
                    menu.getByproductAeAccum(), java.math.BigInteger.valueOf(bpThresh)));
            String bpTxt = "⚡ " + AstralSpireEnergyFormat.format(menu.getByproductAeAccum())
                    + "/" + AstralSpireEnergyFormat.formatLong(bpThresh);
            MultiblockGuiDraw.drawGlossyBar(g, font, dx + 88, topPos + COOLANT_TITLE_Y - 1, 88, 9,
                    bpRatio, 0xFF3E6A8C, 0xFF0E1624, 0xFF55E6FF, 0xFF1F7CB8, bpTxt, 0.60F);
        }

        int cY = topPos + COOLANT_BAR_Y;
        drawMiniCoolantBar(g, dx + 6, cY, menu.getCoolantT3Mb(), 0xFFB8F6FF, 0xFF3E9EE8, "T3");
        drawMiniCoolantBar(g, dx + 64, cY, menu.getCoolantT2Mb(), 0xFF80F8FF, 0xFF009DB8, "T2");
        drawMiniCoolantBar(g, dx + 122, cY, menu.getCoolantT1Mb(), 0xFF82B8FF, 0xFF2962E6, "T1");
    }

    private void drawMiniBadge(GuiGraphics g, int x, int y, int w, int h, String txt, int accent, int bg) {
        g.fill(x, y, x + w, y + h, accent);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        MultiblockGuiDraw.drawCenteredScaled(g, font, txt, x, y, w, h, 0.70F, accent, true);
    }

    private void drawMiniCoolantBar(GuiGraphics g, int x, int y, int amountMb, int cTop, int cBot, String tag) {
        double ratio = Math.max(0.0, Math.min(1.0, amountMb / (double) AstralSpireUnitBlockEntity.TANK_CAPACITY_MB));
        String lbl = tag + " " + Math.round(ratio * 100.0) + "%";
        MultiblockGuiDraw.drawGlossyBar(g, font, x, y, COOLANT_BAR_W, COOLANT_BAR_H,
                ratio, 0xFF4B3C66, 0xFF110D1B, cTop, cBot, lbl, 0.66F);
    }

    private void drawRedstoneTab(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getRedstoneTabX();
        int ty = getRedstoneTabY();
        RedstoneControlMode mode = menu.getRedstoneMode();
        boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, ty, SakuraMachineScreen.IO_TAB_W, hov, mode != RedstoneControlMode.IGNORE, MultiblockGuiDraw.Theme.ASTRAL);
        SakuraMachineScreen.drawRedstoneIcon(g, tx, ty, mode);
    }

    private void drawVfxTab(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getVfxTabX();
        int ty = getVfxTabY();
        boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        boolean on = menu.isShowVfx();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, ty, SakuraMachineScreen.IO_TAB_W, hov, on, MultiblockGuiDraw.Theme.ASTRAL);
        ReserveEnergyPopup.drawVfxIcon(g, tx, ty, on, 0xFF7CEEFF);
    }

    private void drawModelTab(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getModelTabX();
        int ty = getModelTabY();
        boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        boolean on = menu.isShowCustomModel();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, ty, SakuraMachineScreen.IO_TAB_W, hov, on, MultiblockGuiDraw.Theme.ASTRAL);
        ReserveEnergyPopup.drawCustomModelIcon(g, tx, ty, on, 0xFFFF8CD4);
    }

    private void drawDownloadTab(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getDownloadTabX();
        int ty = getDownloadTabY();
        boolean enabled = menu.hasDownloadUnit();
        boolean hov = enabled && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, ty, SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H);
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, ty, SakuraMachineScreen.IO_TAB_W, hov, enabled, MultiblockGuiDraw.Theme.ASTRAL);
        ReserveEnergyPopup.drawDownloadIcon(g, tx, ty, enabled);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, AE_TEXT_COLOR, false);
        // Slightly scaled inventory label cleanly nestled below the divider at y=128..129
        MultiblockGuiDraw.drawScaled(g, font, playerInventoryTitle.getString(),
                inventoryLabelX, AstralSpireControllerMenu.PLAYER_INV_Y - 7, 0.72F, AE_TEXT_COLOR, false);
        // Centered header inside the dark Fuel Bay plaque (x=195..267, y=21..33)
        String fuelHeader = Component.translatable("gui.sakuramemorial.spire.fuel_slots").getString();
        MultiblockGuiDraw.drawCenteredScaled(g, font, fuelHeader, 195, 21, 72, 12, 0.72F, 0xFFF2E6FF, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && GuideMeBridge.isLoaded()
                && MultiblockGuiDraw.isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(),
                SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/astral_convergence_spire.md");
            }
            return true;
        }
        if ((button == 0 || button == 1)
                && MultiblockGuiDraw.isInside(mouseX, mouseY, getRedstoneTabX(), getRedstoneTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            PacketDistributor.sendToServer(new CycleAstralSpireRedstonePayload(menu.containerId, button == 1));
            return true;
        }
        if (button == 0
                && MultiblockGuiDraw.isInside(mouseX, mouseY, getVfxTabX(), getVfxTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            PacketDistributor.sendToServer(new ToggleAstralSpireVfxPayload(menu.containerId));
            return true;
        }
        if (button == 0
                && MultiblockGuiDraw.isInside(mouseX, mouseY, getModelTabX(), getModelTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            PacketDistributor.sendToServer(
                    new com.sakurarina.sakuramemorial.network.ToggleMultiblockCustomModelPayload(menu.containerId));
            return true;
        }
        if (button == 0 && menu.hasDownloadUnit()
                && MultiblockGuiDraw.isInside(mouseX, mouseY, getDownloadTabX(), getDownloadTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            PacketDistributor.sendToServer(new OpenAstralSpireDownloadGuiPayload(menu.containerId, false));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outside = super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
        boolean insideLeft = MultiblockGuiDraw.isInside(mouseX, mouseY,
                guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight());
        return outside && !insideLeft;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        renderCustomTooltips(g, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics g, int mouseX, int mouseY) {
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, getHelpTabX(), getHelpTabY(),
                SakuraMachineScreen.HELP_TAB_W, SakuraMachineScreen.HELP_TAB_H)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, getRedstoneTabX(), getRedstoneTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.redstone.title",
                            menu.getRedstoneMode().getDisplayName()),
                    Component.translatable("gui.sakuramemorial.redstone.hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, getVfxTabX(), getVfxTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowVfx()
                            ? "gui.sakuramemorial.multiblock.vfx.on"
                            : "gui.sakuramemorial.multiblock.vfx.off")
                            .withStyle(menu.isShowVfx() ? ChatFormatting.AQUA : ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.multiblock.vfx.tip").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, getModelTabX(), getModelTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowCustomModel()
                            ? "gui.sakuramemorial.multiblock.custom_model.on"
                            : "gui.sakuramemorial.multiblock.custom_model.off")
                            .withStyle(menu.isShowCustomModel() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.multiblock.custom_model.hint").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, getDownloadTabX(), getDownloadTabY(),
                SakuraMachineScreen.IO_TAB_W, SakuraMachineScreen.IO_TAB_H)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.spire.download.tab")
                            .withStyle(menu.hasDownloadUnit() ? ChatFormatting.AQUA : ChatFormatting.GRAY),
                    Component.translatable(menu.hasDownloadUnit()
                            ? "gui.sakuramemorial.spire.download.tab_ready"
                            : "gui.sakuramemorial.spire.download.tab_missing")
                            .withStyle(menu.hasDownloadUnit() ? ChatFormatting.GREEN : ChatFormatting.RED)
            ), mouseX, mouseY);
            return;
        }

        if (!menu.isFormed()) {
            return;
        }

        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + AE_BAR_X, topPos + AE_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H)) {
            List<Component> tip = menu.isAeInfinite()
                    ? List.of(
                            Component.translatable("tooltip.sakuramemorial.spire_cell.infinite", "AE")
                                    .withStyle(ChatFormatting.AQUA),
                            Component.translatable("tooltip.sakuramemorial.spire_cell.genesis_note")
                                    .withStyle(ChatFormatting.YELLOW)
                    )
                    : List.of(
                            Component.translatable("gui.sakuramemorial.spire.tooltip.ae_total",
                                    AstralSpireCellTier.formatEnergy(menu.getAeStored()),
                                    AstralSpireCellTier.formatEnergy(menu.getAeMax()),
                                    AstralSpireEnergyFormat.formatPercent(menu.getAeStored(), menu.getAeMax()))
                                    .withStyle(ChatFormatting.AQUA),
                            Component.literal(menu.getAeStored() + " / " + menu.getAeMax() + " AE").withStyle(ChatFormatting.DARK_GRAY)
                    );
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
            return;
        }

        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + FE_BAR_X, topPos + FE_BAR_Y, ENERGY_BAR_W, ENERGY_BAR_H)) {
            List<Component> tip = menu.isFeInfinite()
                    ? List.of(
                            Component.translatable("tooltip.sakuramemorial.spire_cell.infinite", "FE")
                                    .withStyle(ChatFormatting.GOLD),
                            Component.translatable("tooltip.sakuramemorial.spire_cell.genesis_note")
                                    .withStyle(ChatFormatting.YELLOW)
                    )
                    : List.of(
                            Component.translatable("gui.sakuramemorial.spire.tooltip.fe_total",
                                    AstralSpireCellTier.formatEnergy(menu.getFeStored()),
                                    AstralSpireCellTier.formatEnergy(menu.getFeMax()),
                                    AstralSpireEnergyFormat.formatPercent(menu.getFeStored(), menu.getFeMax()))
                                    .withStyle(ChatFormatting.GOLD),
                            Component.literal(menu.getFeStored() + " / " + menu.getFeMax() + " FE").withStyle(ChatFormatting.DARK_GRAY)
                    );
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
            return;
        }

        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + DASH_X + 4, topPos + GEN_ROW_Y, DASH_W - 8, 13)) {
            List<Component> tip = new ArrayList<>();
            tip.add(Component.translatable("gui.sakuramemorial.spire.tooltip.gen_total",
                    AstralSpireCellTier.formatEnergy(menu.getTotalGenAe())).withStyle(ChatFormatting.LIGHT_PURPLE));
            tip.add(Component.translatable("gui.sakuramemorial.spire.tooltip.gen_passive",
                    AstralSpireEnergyFormat.formatLong(menu.getPassiveAe()),
                    Component.translatable(menu.getDimKey()),
                    menu.getDimMultText()).withStyle(ChatFormatting.AQUA));
            tip.add(Component.translatable("gui.sakuramemorial.spire.tooltip.gen_fuel",
                    AstralSpireEnergyFormat.formatLong(menu.getFuelAe())).withStyle(ChatFormatting.GOLD));
            if (menu.isGenesisCoolantDisabled()) {
                tip.add(Component.translatable("gui.sakuramemorial.spire.coolant.disabled_genesis")
                        .withStyle(ChatFormatting.YELLOW));
            } else {
                tip.add(Component.translatable("gui.sakuramemorial.spire.tooltip.gen_coolant",
                        Component.translatable(menu.getActiveCoolantTier().translationKey()),
                        menu.getActiveCoolantTier().multiplierLabel()).withStyle(ChatFormatting.GREEN));
            }
            if (menu.hasUploadUnit()) {
                tip.add(Component.translatable("gui.sakuramemorial.spire.upload.active")
                        .withStyle(ChatFormatting.GREEN));
            }
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
            return;
        }

        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + BURN_BAR_X, topPos + BURN_BAR_Y, BURN_BAR_W, BURN_BAR_H)) {
            List<Component> bTip = new ArrayList<>();
            bTip.add(Component.translatable("gui.sakuramemorial.spire.fuel_slots").withStyle(ChatFormatting.GOLD));
            if (menu.getBurnMax() > 0 && menu.getBurnRemaining() > 0) {
                bTip.add(Component.translatable("gui.sakuramemorial.jade.remaining_time",
                        String.format(Locale.ROOT, "%.1fs (%d t)", menu.getBurnRemaining() / 20.0, menu.getBurnRemaining()))
                        .withStyle(ChatFormatting.AQUA));
            } else {
                bTip.add(Component.translatable("gui.sakuramemorial.spire.passive_only").withStyle(ChatFormatting.GRAY));
            }
            bTip.add(Component.translatable("gui.sakuramemorial.show_recipes").withStyle(ChatFormatting.YELLOW));
            g.renderComponentTooltip(font, bTip, mouseX, mouseY);
            return;
        }

        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductVoltaicAmount();
        if (bpAmt > 0L && MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + DASH_X + 88, topPos + COOLANT_TITLE_Y - 1, 88, 9)) {
            long bpThresh = Math.max(1_000L, menu.getByproductAeThreshold());
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.spire.jade.byproduct",
                            AstralSpireEnergyFormat.format(menu.getByproductAeAccum()),
                            AstralSpireEnergyFormat.formatLong(bpThresh),
                            AstralSpireEnergyFormat.formatLong(bpAmt))
                            .withStyle(ChatFormatting.AQUA)
            ), mouseX, mouseY);
            return;
        }

        int cY = topPos + COOLANT_BAR_Y;
        int dx = leftPos + DASH_X;
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, dx + 6, cY, COOLANT_BAR_W, COOLANT_BAR_H)) {
            renderCoolantTierTooltip(g, 3, "gui.sakuramemorial.spire.coolant.t3", menu.getCoolantT3Mb(), ChatFormatting.AQUA, mouseX, mouseY);
        } else if (MultiblockGuiDraw.isInside(mouseX, mouseY, dx + 64, cY, COOLANT_BAR_W, COOLANT_BAR_H)) {
            renderCoolantTierTooltip(g, 2, "gui.sakuramemorial.spire.coolant.t2", menu.getCoolantT2Mb(), ChatFormatting.AQUA, mouseX, mouseY);
        } else if (MultiblockGuiDraw.isInside(mouseX, mouseY, dx + 122, cY, COOLANT_BAR_W, COOLANT_BAR_H)) {
            renderCoolantTierTooltip(g, 1, "gui.sakuramemorial.spire.coolant.t1", menu.getCoolantT1Mb(), ChatFormatting.BLUE, mouseX, mouseY);
        }
    }

    private void renderCoolantTierTooltip(
            GuiGraphics g, int tierRank, String titleKey, int mb, ChatFormatting color, int mouseX, int mouseY
    ) {
        var specs = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.getCoolantsForTier(tierRank);
        String rateNote = "";
        if (!specs.isEmpty()) {
            var s = specs.getFirst();
            String interval = s.intervalTicks() == 20 ? "s" : (s.intervalTicks() == 1 ? "t" : (s.intervalTicks() + "t"));
            rateNote = String.format(Locale.ROOT, " (%d mB/%s, %s)", s.mbPerInterval(), interval, s.multiplierLabel());
        }
        g.renderComponentTooltip(font, List.of(
                Component.translatable(titleKey).withStyle(color),
                Component.literal(String.format(Locale.ROOT, "%,d / %,d mB%s",
                        mb, AstralSpireUnitBlockEntity.TANK_CAPACITY_MB, rateNote)).withStyle(ChatFormatting.GRAY)
        ), mouseX, mouseY);
    }
}
