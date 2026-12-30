package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.network.ControlSomniumPlanispherePayload;
import com.sakurarina.sakuramemorial.network.SyncSomniumPlanisphereGuiPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Redrawn responsive {@code 427×226} Riuri Pearl-Pink &amp; Astral Twilight-Violet telemetry &amp;
 * live sub-CPU status GUI for the <b>Somnium Planisphere Core</b>.
 * Features responsive width clamping so the left sidebar wing never clips on small viewports,
 * clickable overview rows, 2-click Cancel All confirmation, interactive draggable scrollbars,
 * full AEKey icon unwrapping, and rich localized hover tooltips.
 */
public class SomniumPlanisphereControllerScreen extends AbstractContainerScreen<SomniumPlanisphereControllerMenu> {

    private static final int TEXT_DARK = 0xFF311942;
    private static final int ROW_EVEN = 0xFF25163F;
    private static final int ROW_ODD = 0xFF1E1233;
    private static final int ROW_SELECTED = 0xFF452770;

    // Left CPU selector column
    private static final int RAIL_X = 8;
    private static final int RAIL_Y = 18;
    private static final int RAIL_W = 116;
    private static final int CPU_ROW_H = 24;

    // Right status & telemetry workspace
    private static final int MAIN_X = 128;
    private static final int STATUS_Y = 18;
    private static final int POOL_Y = 66;
    private static final int ITEM_ROW_H = 17;

    private static boolean isByproductEnabled() {
        return com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductCosmicAmount() > 0L;
    }

    private static int poolWellH() {
        return isByproductEnabled() ? 46 : 34;
    }

    private static int tableY() {
        return POOL_Y + poolWellH() + 4;
    }

    public static final int WING_H = 138;
    private static final long CANCEL_ARM_MS = 3500L;

    private int mainW = 291;
    private int cpuScroll = 0;
    private int itemScroll = 0;
    private int itemVisible = 5;
    private int tableH = 110;
    private int railH = 200;
    private int cpuVisible = 6;
    private boolean draggingCpuBar = false;
    private boolean draggingItemBar = false;
    private long cancelAllArmedUntilMs = 0L;

    public SomniumPlanisphereControllerScreen(
            SomniumPlanisphereControllerMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);
        this.imageWidth = SomniumPlanisphereControllerMenu.GUI_WIDTH;
        this.imageHeight = SomniumPlanisphereControllerMenu.GUI_HEIGHT;
        this.titleLabelX = 9;
        this.titleLabelY = 5;
    }

    private int getTabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int tabHelpY() {
        return topPos + 4;
    }

    private int tabLenY() {
        return GuideMeBridge.isLoaded() ? topPos + 26 : topPos + 4;
    }

    private int tabVfxY() {
        return tabLenY() + 22;
    }

    private int tabModelY() {
        return tabVfxY() + 22;
    }

    private int tabModeY() {
        return tabModelY() + 22;
    }

    private int tabOrderY() {
        return tabModeY() + 22;
    }

    private int tabCancelY() {
        return tabOrderY() + 22;
    }

    public int getWingHeight() {
        return (tabCancelY() - topPos) + SakuraMachineScreen.HELP_TAB_W + 6;
    }

    private boolean isCancelAllArmed() {
        return menu.getActiveSubCpuCount() > 0 && System.currentTimeMillis() <= cancelAllArmedUntilMs;
    }

    private int cpuBarX() {
        return leftPos + RAIL_X + RAIL_W - 6;
    }

    private int cpuBarY() {
        return topPos + RAIL_Y + 15 + CPU_ROW_H + 3;
    }

    private int cpuBarH() {
        return cpuVisible * (CPU_ROW_H + 2) - 2;
    }

    private int itemBarX() {
        return leftPos + MAIN_X + mainW - 8;
    }

    private int itemBarY() {
        return topPos + tableY() + 18;
    }

    private int itemBarH() {
        return itemVisible * (ITEM_ROW_H + 1) - 1;
    }

    private void applyLengthLayout() {
        int maxAllowedW = Math.max(320, this.width - SakuraMachineScreen.LEFT_WING_W - 16);
        this.imageWidth = Math.min(SomniumPlanisphereControllerMenu.GUI_WIDTH, maxAllowedW);
        this.mainW = this.imageWidth - MAIN_X - 8;

        int ty = tableY();
        this.itemVisible = GuiLengthMode.get().computeRows(3, 3, 5, 8, 14, this.height, ty + 28, ITEM_ROW_H + 1);
        this.tableH = 20 + this.itemVisible * (ITEM_ROW_H + 1);
        this.imageHeight = ty + this.tableH + 8;
        this.railH = this.imageHeight - RAIL_Y - 8;
        this.cpuVisible = Math.max(3, (this.railH - 44) / (CPU_ROW_H + 2));

        int centeredLeft = (this.width - this.imageWidth) / 2;
        this.leftPos = Math.max(SakuraMachineScreen.LEFT_WING_W + 4, centeredLeft);
        this.topPos = Math.max(4, (this.height - this.imageHeight) / 2);
    }

    @Override
    protected void init() {
        super.init();
        applyLengthLayout();
    }

    private void drawIcon(GuiGraphics g, ItemStack stack, int x, int y) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null && minecraft != null) {
            AEKeyRendering.drawInGui(minecraft, g, x, y, unwrapped.what());
        } else {
            g.renderFakeItem(stack, x, y);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.SOMNIUM;
        int ty = tableY();
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);
        MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 15, imageWidth, theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + RAIL_X, topPos + RAIL_Y, RAIL_W, railH, theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + MAIN_X, topPos + STATUS_Y, mainW, 44, theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + MAIN_X, topPos + POOL_Y, mainW, poolWellH(), theme);
        MultiblockGuiDraw.drawScreenWell(g, leftPos + MAIN_X, topPos + ty, mainW, tableH, theme);
        g.fillGradient(leftPos + MAIN_X + 1, topPos + ty + 2, leftPos + MAIN_X + mainW - 1, topPos + ty + 15, 0xFF2B184A, 0xFF201238);
        g.fill(leftPos + MAIN_X + 1, topPos + ty + 15, leftPos + MAIN_X + mainW - 1, topPos + ty + 16, 0xFF543278);

        MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, getWingHeight(), theme);
        int tx = getTabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;

        if (GuideMeBridge.isLoaded()) {
            int hy = tabHelpY();
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, hy, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, hy, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, hy);
        }
        int ly = tabLenY();
        GuiLengthMode.drawButton(g, tx, ly, GuiLengthMode.isHit(mouseX, mouseY, tx, ly), theme);

        int vy = tabVfxY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, vy, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, vy, sz, sz), menu.isShowVfx(), theme);
        ReserveEnergyPopup.drawVfxIcon(g, tx, vy, menu.isShowVfx(), 0xFFB04CFF);

        int mdy = tabModelY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, mdy, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, mdy, sz, sz), menu.isShowCustomModel(), theme);
        ReserveEnergyPopup.drawCustomModelIcon(g, tx, mdy, menu.isShowCustomModel(), 0xFFFF8CD4);

        int my = tabModeY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, my, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, my, sz, sz), false, theme);
        ReserveEnergyPopup.drawModeIcon(g, tx, my, menu.getSelectionMode());

        int oy = tabOrderY();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, oy, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, oy, sz, sz), false, theme);
        ReserveEnergyPopup.drawOrderIcon(g, tx, oy);

        int cy = tabCancelY();
        boolean hasActive = menu.getActiveSubCpuCount() > 0;
        boolean armed = isCancelAllArmed();
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, cy, sz,
                hasActive && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, cy, sz, sz), hasActive, theme);
        ReserveEnergyPopup.drawCancelAllIcon(g, tx, cy, hasActive);
        if (armed) {
            g.fill(tx, cy, tx + sz, cy + 1, 0xFFFF4466);
            g.fill(tx, cy + sz - 1, tx + sz, cy + sz, 0xFFFF4466);
            g.fill(tx, cy + 1, tx + 1, cy + sz - 1, 0xFFFF4466);
            g.fill(tx + sz - 1, cy + 1, tx + sz, cy + sz - 1, 0xFFFF4466);
        }

        renderCpuRail(g, mouseX, mouseY);
        renderStatusHeader(g);
        renderPoolAndActionBar(g);
        renderRightTable(g, mouseX, mouseY);
    }

    private void renderCpuRail(GuiGraphics g, int mouseX, int mouseY) {
        int x = leftPos + RAIL_X;
        int y = topPos + RAIL_Y;

        String railHdr = Component.translatable("gui.sakuramemorial.planisphere.rail.title",
                menu.getActiveSubCpuCount()).getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, railHdr, Math.round(106 / 0.72F)),
                x + 5, y + 4, 0.72F, 0xFFFFC8EC, true);

        // Main CPU selector entry
        UUID selId = menu.getSelectedSubId();
        boolean mainSel = selId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID);
        int my = y + 15;
        boolean hovMain = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 3, my, RAIL_W - 6, CPU_ROW_H);
        g.fill(x + 3, my, x + RAIL_W - 3, my + CPU_ROW_H, mainSel ? ROW_SELECTED : (hovMain ? 0xFF341E56 : ROW_EVEN));
        g.fill(x + 3, my, x + 5, my + CPU_ROW_H, mainSel ? 0xFFFF98DC : 0xFF6B3E8C);
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, Component.translatable("gui.sakuramemorial.planisphere.rail.main").getString(), Math.round(100 / 0.72F)),
                x + 8, my + 3, 0.72F, 0xFFFFF4FC, true);
        String mainPar = SomniumPlanisphereTier.formatTierParallel(menu.getParallelTier());
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, "|| " + mainPar, Math.round(100 / 0.62F)),
                x + 8, my + 13, 0.62F, tierColor(menu.getParallelTier()), false);

        // Split sub-CPUs
        var list = menu.getSubCpus();
        int top = my + CPU_ROW_H + 3;
        int maxScroll = Math.max(0, list.size() - cpuVisible);
        cpuScroll = Mth.clamp(cpuScroll, 0, maxScroll);

        if (list.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    MultiblockGuiDraw.truncPx(font,
                            Component.translatable("gui.sakuramemorial.planisphere.rail.empty").getString(),
                            Math.round((RAIL_W - 14) / 0.68F)),
                    x + 7, top + 20, 0.68F, 0xFF9C84B4, false);
            return;
        }
        for (int row = 0; row < cpuVisible; row++) {
            int idx = cpuScroll + row;
            if (idx >= list.size()) break;
            var e = list.get(idx);
            int ry = top + row * (CPU_ROW_H + 2);
            boolean sel = selId.equals(e.subId());
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 3, ry, RAIL_W - 11, CPU_ROW_H);
            g.fill(x + 3, ry, x + RAIL_W - 8, ry + CPU_ROW_H,
                    sel ? ROW_SELECTED : (hov ? 0xFF341E56 : (row % 2 == 0 ? ROW_EVEN : ROW_ODD)));
            if (sel) {
                g.fill(x + 3, ry, x + 5, ry + CPU_ROW_H, e.cyclic() ? 0xFFFFE066 : 0xFF7CEBFF);
            }
            int barW = Math.round((RAIL_W - 11) * Mth.clamp(e.progress(), 0.0F, 1.0F));
            if (barW > 0) {
                g.fill(x + 3, ry + CPU_ROW_H - 2, x + 3 + barW, ry + CPU_ROW_H,
                        e.cantStoreItems() ? 0xFFFF5A7A : (e.suspended() ? 0xFFFFCC66 : (e.cyclic() ? 0xFFFFE066 : 0xFFFF98DC)));
            }
            drawIcon(g, e.displayIcon(), x + 5, ry + 3);
            String nm = (e.cyclic() ? "⟳ " : "") + e.displayName();
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, nm, Math.round(80 / 0.66F)),
                    x + 23, ry + 3, 0.66F, 0xFFFFF4FC, false);
            MultiblockGuiDraw.drawScaled(g, font, Math.round(e.progress() * 100.0F) + "%" + (e.suspended() ? " ❚❚" : ""),
                    x + 23, ry + 13, 0.62F, e.suspended() ? 0xFFFFDC7A : 0xFFDAB8FF, false);
        }

        MultiblockGuiDraw.drawScrollbar(g, cpuBarX(), cpuBarY(), cpuBarH(),
                list.size(), cpuVisible, cpuScroll, 0xFF120A20, 0xFFFFA8E2, 0xFFB068E8);
    }

    private void renderStatusHeader(GuiGraphics g) {
        int x = leftPos + MAIN_X;
        int y = topPos + STATUS_Y;

        boolean formed = menu.isFormed();
        boolean online = menu.isOnline();
        String netTxt = Component.translatable(online
                ? "gui.sakuramemorial.spire.net.online"
                : "gui.sakuramemorial.spire.net.offline").getString();
        int netW = Math.round(font.width(netTxt) * 0.72F) + 12;

        String rawFormTxt = Component.translatable(formed
                ? "gui.sakuramemorial.planisphere.status.formed"
                : "gui.sakuramemorial.planisphere.status.unformed").getString();
        int maxFormTextW = Math.max(30, Math.round((mainW - netW - 26) / 0.72F));
        String formTxt = MultiblockGuiDraw.truncPx(font, rawFormTxt, maxFormTextW);
        MultiblockGuiDraw.drawStatusPill(g, font, x + 5, y + 3, 12, formTxt,
                formed ? 0xFF3E9470 : 0xFFA64660,
                formed ? 0xFF143026 : 0xFF381422,
                formed ? 0xFF8CFFBE : 0xFFFF7A92,
                formed ? 0xFFB8FFD8 : 0xFFFFB2C2, 0.72F);

        MultiblockGuiDraw.drawStatusPill(g, font, x + mainW - 5 - netW, y + 3, 12, netTxt,
                online ? 0xFFB866B8 : 0xFF5D4E6E,
                online ? 0xFF32183E : 0xFF21172B,
                online ? 0xFFFFA8E2 : 0xFF867596,
                online ? 0xFFFFDCF6 : 0xFFB5A4C4, 0.72F);

        if (!formed) {
            String msg = menu.getFailureMessage().isEmpty()
                    ? Component.translatable("gui.sakuramemorial.planisphere.unformed_hint").getString()
                    : menu.getFailureMessage();
            List<FormattedCharSequence> lines = font.split(
                    Component.literal(msg).withStyle(ChatFormatting.RED), mainW - 14);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                g.drawString(font, lines.get(i), x + 7, y + 18 + i * 10, 0xFFFF9EB0, false);
            }
            return;
        }

        SomniumPlanisphereTier par = menu.getParallelTier();
        String parStr = Component.translatable("gui.sakuramemorial.planisphere.stat.parallel",
                Component.translatable(par.translationKey()),
                SomniumPlanisphereTier.formatTierParallel(par)).getString();
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, parStr, Math.round((mainW - 12) / 0.74F)),
                x + 6, y + 18, 0.74F, tierColor(par), true);

        long powerLong = Math.round(menu.getPowerUsageAePerTick());
        String powerStr = Component.translatable("gui.sakuramemorial.planisphere.stat.power",
                String.format(Locale.ROOT, "%,d", powerLong)).getString();
        String powerClip = MultiblockGuiDraw.truncPx(font, powerStr, Math.round((mainW / 2.0F - 8) / 0.72F));
        int pw = Math.round(font.width(powerClip) * 0.72F);

        String thrMax = menu.hasUnlimitedThreads() ? "∞" : String.valueOf(SomniumPlanisphereControllerBlockEntity.BASE_MAX_THREADS);
        String thrStr = Component.translatable("gui.sakuramemorial.planisphere.stat.threads",
                menu.getActiveSubCpuCount(), thrMax).getString();
        String thrClip = MultiblockGuiDraw.truncPx(font, thrStr, Math.max(24, Math.round((mainW - pw - 18) / 0.72F)));
        MultiblockGuiDraw.drawScaled(g, font, thrClip, x + 6, y + 30, 0.72F,
                menu.hasUnlimitedThreads() ? 0xFFFFE48A : 0xFFE6C8FF, false);
        MultiblockGuiDraw.drawScaled(g, font, powerClip, x + mainW - 6 - pw, y + 30, 0.72F,
                menu.getActiveSubCpuCount() > 0 ? 0xFFFFCE72 : 0xFFB8E8FF, false);
    }

    private void renderPoolAndActionBar(GuiGraphics g) {
        int x = leftPos + MAIN_X;
        int y = topPos + POOL_Y;

        int bx = x + 6;
        int by = y + 5;
        int bw = mainW - 12;

        if (menu.isGenesisStorage()) {
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, bw, 13, 1.0,
                    0xFFD4A856, 0xFF140B22, 0xFFFFE680, 0xFF72D8FF,
                    Component.translatable("gui.sakuramemorial.planisphere.storage.genesis").getString(), 0.72F);
        } else if (menu.isInfiniteStorage()) {
            String infTxt = Component.translatable("gui.sakuramemorial.planisphere.storage.infinite_long",
                    String.format(Locale.ROOT, "%,d", Long.MAX_VALUE)).getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, bw, 13, 1.0,
                    0xFF9E6CE6, 0xFF140B22, 0xFF9C72FF, 0xFFE678C4, infTxt, 0.70F);
        } else if (menu.getTotalStorageBytesBig().signum() > 0) {
            double availFrac = menu.getAvailableStorageBytesBig().doubleValue() / menu.getTotalStorageBytesBig().doubleValue();
            String txt = Component.translatable("gui.sakuramemorial.planisphere.storage.available",
                    SomniumPlanisphereTier.formatBytes(menu.getAvailableStorageBytesBig()),
                    SomniumPlanisphereTier.formatBytes(menu.getTotalStorageBytesBig())).getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, bw, 13, availFrac,
                    0xFF7B4CA0, 0xFF140B22, 0xFFFF9AD8, 0xFFB862E8, txt, 0.72F);
        } else {
            MultiblockGuiDraw.drawGlossyBar(g, font, bx, by, bw, 13, 0.0,
                    0xFF6B3E8C, 0xFF140B22, 0xFFFF9AD8, 0xFFB862E8,
                    Component.translatable("gui.sakuramemorial.planisphere.storage.none").getString(), 0.72F);
        }

        String unitTxt = Component.translatable("gui.sakuramemorial.planisphere.stat.storage_units",
                menu.getStorageUnitCount(),
                Component.translatable(menu.getHighestStorageTier().translationKey())).getString();
        String unitClip = MultiblockGuiDraw.truncPx(font, unitTxt, Math.round((mainW * 0.52F - 8) / 0.72F));
        int uw = Math.round(font.width(unitClip) * 0.72F);

        String modeKey = switch (menu.getSelectionMode()) {
            case PLAYER_ONLY -> "gui.sakuramemorial.planisphere.mode.player";
            case MACHINE_ONLY -> "gui.sakuramemorial.planisphere.mode.machine";
            default -> "gui.sakuramemorial.planisphere.mode.any";
        };
        String modeTxt = Component.translatable("gui.sakuramemorial.planisphere.mode.label",
                Component.translatable(modeKey)).getString();
        String modeClip = MultiblockGuiDraw.truncPx(font, modeTxt, Math.max(24, Math.round((mainW - uw - 18) / 0.72F)));
        MultiblockGuiDraw.drawScaled(g, font, modeClip, x + 6, y + 23, 0.72F, 0xFFDAB8FF, false);
        MultiblockGuiDraw.drawScaled(g, font, unitClip, x + mainW - 6 - uw, y + 23, 0.72F, tierColor(menu.getHighestStorageTier()), false);

        // Cosmic Reverie byproduct progress bar (y+32..y+42, cleanly inside poolWellH=46)
        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductCosmicAmount();
        if (bpAmt > 0L) {
            int bpInt = Math.max(1, menu.getByproductDispatchInterval());
            double bpRatio = Math.min(1.0, com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.ratio(
                    menu.getByproductDispatchAccum(), java.math.BigInteger.valueOf(bpInt)));
            String bpTxt = Component.translatable("gui.sakuramemorial.planisphere.jade.byproduct",
                    com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.format(menu.getByproductDispatchAccum()),
                    bpInt,
                    com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.formatLong(bpAmt)).getString();
            MultiblockGuiDraw.drawGlossyBar(g, font, x + 6, y + 32, mainW - 12, 10,
                    bpRatio, 0xFF6B4EA0, 0xFF140B22, 0xFFA982FF, 0xFF5A33A8, bpTxt, 0.62F);
        }
    }

    private void renderRightTable(GuiGraphics g, int mouseX, int mouseY) {
        int x = leftPos + MAIN_X;
        int y = topPos + tableY();

        UUID selId = menu.getSelectedSubId();
        boolean mainSel = selId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID);

        if (mainSel) {
            renderOverviewRows(g, x, y, mouseX, mouseY);
        } else {
            renderSubCpuItemStatus(g, x, y, selId, mouseX, mouseY);
        }
    }

    private void renderOverviewRows(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        var list = menu.getSubCpus();
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font,
                        Component.translatable("gui.sakuramemorial.planisphere.subcpus.header", menu.getActiveSubCpuCount()).getString(),
                        Math.round((mainW - 12) / 0.76F)),
                x + 6, y + 4, 0.76F, 0xFFFFCCEE, true);

        int top = y + 18;
        if (list.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.planisphere.subcpus.idle").getString(),
                    x + 10, top + 28, 0.76F, 0xFFA48BB8, false);
            return;
        }
        int maxScroll = Math.max(0, list.size() - itemVisible);
        itemScroll = Mth.clamp(itemScroll, 0, maxScroll);
        int nameMaxPx = Math.max(48, mainW - 79);
        for (int row = 0; row < itemVisible; row++) {
            int idx = itemScroll + row;
            if (idx >= list.size()) break;
            var e = list.get(idx);
            int ry = top + row * (ITEM_ROW_H + 1);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, mainW - 14, ITEM_ROW_H);
            g.fill(x + 4, ry, x + mainW - 10, ry + ITEM_ROW_H, hov ? 0xFF331D56 : (row % 2 == 0 ? ROW_EVEN : ROW_ODD));
            int barW = Math.round((mainW - 14) * Mth.clamp(e.progress(), 0.0F, 1.0F));
            if (barW > 0) {
                g.fill(x + 4, ry + ITEM_ROW_H - 2, x + 4 + barW, ry + ITEM_ROW_H,
                        e.cantStoreItems() ? 0xFFFF5A7A : (e.cyclic() ? 0xFFFFE066 : 0xFFFF98DC));
            }
            drawIcon(g, e.displayIcon(), x + 6, ry);
            String nm = (e.cyclic() ? "[⟳] " : "") + e.displayName() + " ×" + fmtSubTarget(e);
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, nm, Math.round(nameMaxPx / 0.70F)),
                    x + 25, ry + 2, 0.70F, 0xFFFFF4FC, false);
            String subLine = fmtSubBytes(e)
                    + " · " + Math.round(e.progress() * 100.0F) + "%"
                    + (e.suspended() ? " ❚❚" : "");
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, subLine, Math.round(nameMaxPx / 0.60F)),
                    x + 25, ry + 10, 0.60F, e.suspended() ? 0xFFFFDC7A : 0xFFDAB8FF, false);

            int pX = x + mainW - 48;
            int cX = x + mainW - 29;
            MultiblockGuiDraw.drawDarkButton(g, font, pX, ry + 2, 16, 13, e.suspended() ? "▶" : "❚❚",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, pX, ry + 2, 16, 13), e.suspended(), 0xFFB888E8, 0xFFFFEA98);
            MultiblockGuiDraw.drawDarkButton(g, font, cX, ry + 2, 16, 13, "×",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, cX, ry + 2, 16, 13), false, 0xFFE66A8A, 0xFFFFD8E4);
        }
        MultiblockGuiDraw.drawScrollbar(g, itemBarX(), itemBarY(), itemBarH(),
                list.size(), itemVisible, itemScroll, 0xFF120A20, 0xFFFFA8E2, 0xFFB068E8);
    }

    private void renderSubCpuItemStatus(GuiGraphics g, int x, int y, UUID selId, int mouseX, int mouseY) {
        SyncSomniumPlanisphereGuiPayload.SubCpuEntry active = null;
        for (var e : menu.getSubCpus()) {
            if (e.subId().equals(selId)) {
                active = e;
                break;
            }
        }
        String hdr = active != null
                ? ((active.cyclic() ? "⟳ " : "") + active.displayName() + "  (" + Math.round(active.progress() * 100.0F) + "%)")
                : "";
        MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, hdr, Math.round((mainW - 72) / 0.72F)),
                x + 6, y + 4, 0.72F, active != null && active.cyclic() ? 0xFFFFE680 : 0xFFFFCCEE, true);

        if (active != null) {
            MultiblockGuiDraw.drawDarkButton(g, font, x + mainW - 58, y + 2, 26, 11, active.suspended() ? "▶" : "❚❚",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, x + mainW - 58, y + 2, 26, 11),
                    active.suspended(), 0xFFB888E8, 0xFFFFEA98);
            MultiblockGuiDraw.drawDarkButton(g, font, x + mainW - 29, y + 2, 23, 11, "×",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, x + mainW - 29, y + 2, 23, 11),
                    false, 0xFFE66A8A, 0xFFFFD8E4);
        }

        var items = menu.getSelectedStatusItems();
        int top = y + 18;
        if (items.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.planisphere.draining").getString(),
                    x + 10, top + 28, 0.74F, 0xFFA48BB8, false);
            return;
        }
        int maxScroll = Math.max(0, items.size() - itemVisible);
        itemScroll = Mth.clamp(itemScroll, 0, maxScroll);
        int nameColPx = Math.max(52, Math.round((mainW - 44) * 0.44F));
        int statColPx = Math.max(60, mainW - 44 - nameColPx);
        for (int row = 0; row < itemVisible; row++) {
            int idx = itemScroll + row;
            if (idx >= items.size()) break;
            var it = items.get(idx);
            int ry = top + row * (ITEM_ROW_H + 1);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, x + 4, ry, mainW - 14, ITEM_ROW_H);
            int baseBg = it.active() > 0L ? 0xFF28204C : (it.pending() > 0L ? 0xFF341E44 : (row % 2 == 0 ? ROW_EVEN : ROW_ODD));
            g.fill(x + 4, ry, x + mainW - 10, ry + ITEM_ROW_H, hov ? 0xFF3D2566 : baseBg);
            drawIcon(g, it.displayIcon(), x + 6, ry);
            MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, it.displayName(), Math.round(nameColPx / 0.70F)),
                    x + 25, ry + 5, 0.70F, 0xFFFFF4FC, false);

            StringBuilder st = new StringBuilder();
            if (it.active() > 0L) st.append("⚙ ").append(fmtBigStatus(it.activeBig(), it.active())).append("  ");
            if (it.pending() > 0L) st.append("⏳ ").append(fmtBigStatus(it.pendingBig(), it.pending())).append("  ");
            if (it.stored() > 0L) st.append("✔ ").append(fmtBigStatus(it.storedBig(), it.stored()));
            String statStr = MultiblockGuiDraw.truncPx(font, st.toString().trim(), Math.round(statColPx / 0.66F));
            int sw = Math.round(font.width(statStr) * 0.66F);
            MultiblockGuiDraw.drawScaled(g, font, statStr, x + mainW - 14 - sw, ry + 5, 0.66F,
                    it.active() > 0L ? 0xFF8CF6FF : (it.pending() > 0L ? 0xFFFFDC7A : 0xFFC6FFBA), true);
        }
        MultiblockGuiDraw.drawScrollbar(g, itemBarX(), itemBarY(), itemBarH(),
                items.size(), itemVisible, itemScroll, 0xFF120A20, 0xFFFFA8E2, 0xFFB068E8);
    }

    private int activeTableCount() {
        return menu.getSelectedSubId().equals(ControlSomniumPlanispherePayload.EMPTY_UUID)
                ? menu.getSubCpus().size()
                : menu.getSelectedStatusItems().size();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = getTabX();
        int ly = tabLenY();
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, ly)) {
            GuiLengthMode.cycle(button == 1);
            applyLengthLayout();
            return true;
        }
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabHelpY(), sz, sz)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/somnium_planisphere.md");
            }
            return true;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabVfxY(), sz, sz)) {
            sendAction(ControlSomniumPlanispherePayload.ACTION_TOGGLE_VFX, ControlSomniumPlanispherePayload.EMPTY_UUID);
            return true;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabModelY(), sz, sz)) {
            PacketDistributor.sendToServer(
                    new com.sakurarina.sakuramemorial.network.ToggleMultiblockCustomModelPayload(menu.containerId));
            return true;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabModeY(), sz, sz)) {
            sendAction(ControlSomniumPlanispherePayload.ACTION_CYCLE_SELECTION_MODE, ControlSomniumPlanispherePayload.EMPTY_UUID);
            return true;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabOrderY(), sz, sz)) {
            sendAction(ControlSomniumPlanispherePayload.ACTION_OPEN_ORDER_CONSOLE, ControlSomniumPlanispherePayload.EMPTY_UUID);
            return true;
        }
        if (menu.getActiveSubCpuCount() > 0 && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabCancelY(), sz, sz)) {
            if (isCancelAllArmed()) {
                cancelAllArmedUntilMs = 0L;
                sendAction(ControlSomniumPlanispherePayload.ACTION_CANCEL_ALL, ControlSomniumPlanispherePayload.EMPTY_UUID);
            } else {
                cancelAllArmedUntilMs = System.currentTimeMillis() + CANCEL_ARM_MS;
            }
            return true;
        }

        // Scrollbar clicks
        if (menu.getSubCpus().size() > cpuVisible
                && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, cpuBarX(), cpuBarY(), cpuBarH())) {
            draggingCpuBar = true;
            cpuScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                    mouseY, cpuBarY(), cpuBarH(), menu.getSubCpus().size(), cpuVisible);
            return true;
        }
        int tblCnt = activeTableCount();
        if (tblCnt > itemVisible
                && MultiblockGuiDraw.isScrollbarHit(mouseX, mouseY, itemBarX(), itemBarY(), itemBarH())) {
            draggingItemBar = true;
            itemScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                    mouseY, itemBarY(), itemBarH(), tblCnt, itemVisible);
            return true;
        }

        // Left rail Main CPU click
        int rx = leftPos + RAIL_X;
        int my = topPos + RAIL_Y + 15;
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 3, my, RAIL_W - 6, CPU_ROW_H)) {
            itemScroll = 0;
            sendAction(ControlSomniumPlanispherePayload.ACTION_SELECT_SUB, ControlSomniumPlanispherePayload.EMPTY_UUID);
            return true;
        }
        // Left rail Sub-CPU click
        int railTop = my + CPU_ROW_H + 3;
        var list = menu.getSubCpus();
        for (int row = 0; row < cpuVisible; row++) {
            int idx = cpuScroll + row;
            if (idx >= list.size()) break;
            int ry = railTop + row * (CPU_ROW_H + 2);
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 3, ry, RAIL_W - 11, CPU_ROW_H)) {
                itemScroll = 0;
                sendAction(ControlSomniumPlanispherePayload.ACTION_SELECT_SUB, list.get(idx).subId());
                return true;
            }
        }

        // Right table button & row clicks
        int mx = leftPos + MAIN_X;
        UUID selId = menu.getSelectedSubId();
        int ty = topPos + tableY();
        if (selId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID)) {
            int top = ty + 18;
            for (int row = 0; row < itemVisible; row++) {
                int idx = itemScroll + row;
                if (idx >= list.size()) break;
                var e = list.get(idx);
                int ry = top + row * (ITEM_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 48, ry + 2, 16, 13)) {
                    sendAction(ControlSomniumPlanispherePayload.ACTION_TOGGLE_SUSPEND_SUB, e.subId());
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 29, ry + 2, 16, 13)) {
                    sendAction(ControlSomniumPlanispherePayload.ACTION_CANCEL_SUB, e.subId());
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 4, ry, mainW - 54, ITEM_ROW_H)) {
                    itemScroll = 0;
                    sendAction(ControlSomniumPlanispherePayload.ACTION_SELECT_SUB, e.subId());
                    return true;
                }
            }
        } else {
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 58, ty + 2, 26, 11)) {
                sendAction(ControlSomniumPlanispherePayload.ACTION_TOGGLE_SUSPEND_SUB, selId);
                return true;
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 29, ty + 2, 23, 11)) {
                sendAction(ControlSomniumPlanispherePayload.ACTION_CANCEL_SUB, selId);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            if (draggingCpuBar) {
                cpuScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, cpuBarY(), cpuBarH(), menu.getSubCpus().size(), cpuVisible);
                return true;
            }
            if (draggingItemBar) {
                itemScroll = MultiblockGuiDraw.scrollbarOffsetFromMouseY(
                        mouseY, itemBarY(), itemBarH(), activeTableCount(), itemVisible);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingCpuBar || draggingItemBar)) {
            draggingCpuBar = false;
            draggingItemBar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void sendAction(int action, UUID target) {
        PacketDistributor.sendToServer(new ControlSomniumPlanispherePayload(menu.containerId, action, target));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int delta = scrollY > 0 ? -1 : 1;
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + RAIL_X, topPos + RAIL_Y, RAIL_W, railH)) {
            int max = Math.max(0, menu.getSubCpus().size() - cpuVisible);
            if (max > 0) {
                cpuScroll = Mth.clamp(cpuScroll + delta, 0, max);
                return true;
            }
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + MAIN_X, topPos + tableY(), mainW, tableH)) {
            int max = Math.max(0, activeTableCount() - itemVisible);
            if (max > 0) {
                itemScroll = Mth.clamp(itemScroll + delta, 0, max);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, getWingHeight())) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String titleStr = MultiblockGuiDraw.truncPx(font, title.getString(), imageWidth - 18);
        g.drawString(font, titleStr, titleLabelX, titleLabelY, TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderCustomTooltips(g, mouseX, mouseY);
    }

    private void renderCustomTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int tx = getTabX();
        int sz = SakuraMachineScreen.HELP_TAB_W;
        if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabHelpY(), sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
            return;
        }
        if (GuiLengthMode.isHit(mouseX, mouseY, tx, tabLenY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabVfxY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowVfx()
                            ? "gui.sakuramemorial.multiblock.vfx.on"
                            : "gui.sakuramemorial.multiblock.vfx.off").withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("gui.sakuramemorial.multiblock.vfx.tip").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabModelY(), sz, sz)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isShowCustomModel()
                            ? "gui.sakuramemorial.multiblock.custom_model.on"
                            : "gui.sakuramemorial.multiblock.custom_model.off")
                            .withStyle(menu.isShowCustomModel() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY),
                    Component.translatable("gui.sakuramemorial.multiblock.custom_model.hint").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabModeY(), sz, sz)) {
            String modeKey = switch (menu.getSelectionMode()) {
                case PLAYER_ONLY -> "gui.sakuramemorial.planisphere.mode.player";
                case MACHINE_ONLY -> "gui.sakuramemorial.planisphere.mode.machine";
                default -> "gui.sakuramemorial.planisphere.mode.any";
            };
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.mode.label",
                    Component.translatable(modeKey)), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabOrderY(), sz, sz)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.open_order"), mouseX, mouseY);
            return;
        }
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, tx, tabCancelY(), sz, sz)) {
            if (isCancelAllArmed()) {
                g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.cancel_all_confirm")
                        .withStyle(ChatFormatting.RED), mouseX, mouseY);
            } else {
                g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.cancel_all"), mouseX, mouseY);
            }
            return;
        }

        // Compute pool bar tooltip
        int mx = leftPos + MAIN_X;
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 6, topPos + POOL_Y + 5, mainW - 12, 13)) {
            List<Component> tip = new ArrayList<>();
            tip.add(Component.translatable("gui.sakuramemorial.planisphere.storage.header").withStyle(ChatFormatting.LIGHT_PURPLE));
            if (menu.isGenesisStorage()) {
                tip.add(Component.translatable("gui.sakuramemorial.planisphere.storage.genesis").withStyle(ChatFormatting.GOLD));
            } else if (menu.isInfiniteStorage()) {
                tip.add(Component.translatable("gui.sakuramemorial.planisphere.storage.infinite_long",
                        String.format(Locale.ROOT, "%,d", Long.MAX_VALUE)).withStyle(ChatFormatting.AQUA));
            } else {
                tip.add(Component.literal(menu.getAvailableStorageBytesBig() + " / " + menu.getTotalStorageBytesBig() + " B").withStyle(ChatFormatting.GRAY));
            }
            g.renderComponentTooltip(font, tip, mouseX, mouseY);
            return;
        }

        // Cosmic Reverie byproduct bar tooltip
        long bpAmt = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductCosmicAmount();
        if (bpAmt > 0L && MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 6, topPos + POOL_Y + 32, mainW - 12, 10)) {
            int bpInt = Math.max(1, menu.getByproductDispatchInterval());
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.sakuramemorial.planisphere.jade.byproduct",
                            com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.format(menu.getByproductDispatchAccum()),
                            bpInt,
                            com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.formatLong(bpAmt))
                            .withStyle(ChatFormatting.LIGHT_PURPLE)
            ), mouseX, mouseY);
            return;
        }

        // Left rail sub-CPU hover tooltip
        int rx = leftPos + RAIL_X;
        int railTop = topPos + RAIL_Y + 15 + CPU_ROW_H + 3;
        var list = menu.getSubCpus();
        for (int row = 0; row < cpuVisible; row++) {
            int idx = cpuScroll + row;
            if (idx >= list.size()) break;
            int ry = railTop + row * (CPU_ROW_H + 2);
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 3, ry, RAIL_W - 11, CPU_ROW_H)) {
                renderSubCpuTooltip(g, list.get(idx), false, mouseX, mouseY);
                return;
            }
        }

        // Right table row & action button tooltips
        int ty = topPos + tableY();
        int top = ty + 18;
        UUID selId = menu.getSelectedSubId();
        if (selId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID)) {
            for (int row = 0; row < itemVisible; row++) {
                int idx = itemScroll + row;
                if (idx >= list.size()) break;
                var e = list.get(idx);
                int ry = top + row * (ITEM_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 48, ry + 2, 16, 13)) {
                    g.renderTooltip(font, Component.translatable(e.suspended()
                            ? "gui.sakuramemorial.planisphere.tip.resume"
                            : "gui.sakuramemorial.planisphere.tip.pause"), mouseX, mouseY);
                    return;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 29, ry + 2, 16, 13)) {
                    g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.tip.cancel_job")
                            .withStyle(ChatFormatting.RED), mouseX, mouseY);
                    return;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 4, ry, mainW - 54, ITEM_ROW_H)) {
                    renderSubCpuTooltip(g, e, true, mouseX, mouseY);
                    return;
                }
            }
        } else {
            SyncSomniumPlanisphereGuiPayload.SubCpuEntry active = null;
            for (var e : list) {
                if (e.subId().equals(selId)) {
                    active = e;
                    break;
                }
            }
            if (active != null) {
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 58, ty + 2, 26, 11)) {
                    g.renderTooltip(font, Component.translatable(active.suspended()
                            ? "gui.sakuramemorial.planisphere.tip.resume"
                            : "gui.sakuramemorial.planisphere.tip.pause"), mouseX, mouseY);
                    return;
                }
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + mainW - 29, ty + 2, 23, 11)) {
                    g.renderTooltip(font, Component.translatable("gui.sakuramemorial.planisphere.tip.cancel_job")
                            .withStyle(ChatFormatting.RED), mouseX, mouseY);
                    return;
                }
            }
            var items = menu.getSelectedStatusItems();
            for (int row = 0; row < itemVisible; row++) {
                int idx = itemScroll + row;
                if (idx >= items.size()) break;
                int ry = top + row * (ITEM_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 4, ry, mainW - 14, ITEM_ROW_H)) {
                    var it = items.get(idx);
                    List<Component> tip = new ArrayList<>();
                    tip.add(Component.literal(it.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
                    if (it.active() > 0L) {
                        tip.add(Component.translatable("gui.sakuramemorial.planisphere.tip.crafting",
                                        fmtBigStatus(it.activeBig(), it.active()))
                                .withStyle(ChatFormatting.AQUA));
                    }
                    if (it.pending() > 0L) {
                        tip.add(Component.translatable("gui.sakuramemorial.planisphere.tip.scheduled",
                                        fmtBigStatus(it.pendingBig(), it.pending()))
                                .withStyle(ChatFormatting.YELLOW));
                    }
                    if (it.stored() > 0L) {
                        tip.add(Component.translatable("gui.sakuramemorial.planisphere.tip.stored",
                                        fmtBigStatus(it.storedBig(), it.stored()))
                                .withStyle(ChatFormatting.GREEN));
                    }
                    g.renderComponentTooltip(font, tip, mouseX, mouseY);
                    return;
                }
            }
        }
    }

    @org.jetbrains.annotations.Nullable
    public SomniumCraftConfirmScreen.HoveredAeKey getHoveredIngredient(double mouseX, double mouseY) {
        // Left rail sub-CPUs
        int rx = leftPos + RAIL_X;
        int railTop = topPos + RAIL_Y + 15 + CPU_ROW_H + 3;
        var list = menu.getSubCpus();
        for (int row = 0; row < cpuVisible; row++) {
            int idx = cpuScroll + row;
            if (idx >= list.size()) break;
            int ry = railTop + row * (CPU_ROW_H + 2);
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx + 3, ry, RAIL_W - 11, CPU_ROW_H)) {
                var k = SomniumCraftConfirmScreen.extractKeyFromIcon(list.get(idx).displayIcon());
                if (k != null) {
                    return new SomniumCraftConfirmScreen.HoveredAeKey(
                            k, new net.minecraft.client.renderer.Rect2i(rx + 3, ry, RAIL_W - 11, CPU_ROW_H));
                }
                return null;
            }
        }

        // Right table
        int mx = leftPos + MAIN_X;
        int ty = topPos + tableY();
        int top = ty + 18;
        UUID selId = menu.getSelectedSubId();
        if (selId.equals(ControlSomniumPlanispherePayload.EMPTY_UUID)) {
            for (int row = 0; row < itemVisible; row++) {
                int idx = itemScroll + row;
                if (idx >= list.size()) break;
                int ry = top + row * (ITEM_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 4, ry, mainW - 54, ITEM_ROW_H)) {
                    var k = SomniumCraftConfirmScreen.extractKeyFromIcon(list.get(idx).displayIcon());
                    if (k != null) {
                        return new SomniumCraftConfirmScreen.HoveredAeKey(
                                k, new net.minecraft.client.renderer.Rect2i(mx + 4, ry, mainW - 54, ITEM_ROW_H));
                    }
                    return null;
                }
            }
        } else {
            var items = menu.getSelectedStatusItems();
            for (int row = 0; row < itemVisible; row++) {
                int idx = itemScroll + row;
                if (idx >= items.size()) break;
                int ry = top + row * (ITEM_ROW_H + 1);
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, mx + 4, ry, mainW - 14, ITEM_ROW_H)) {
                    var k = SomniumCraftConfirmScreen.extractKeyFromIcon(items.get(idx).displayIcon());
                    if (k != null) {
                        return new SomniumCraftConfirmScreen.HoveredAeKey(
                                k, new net.minecraft.client.renderer.Rect2i(mx + 4, ry, mainW - 14, ITEM_ROW_H));
                    }
                    return null;
                }
            }
        }
        return null;
    }

    private static String fmtBigStatus(String bigStr, long fallback) {
        if (bigStr != null && !bigStr.isEmpty()) {
            if (bigStr.indexOf('e') >= 0 || bigStr.indexOf('E') >= 0) {
                return bigStr;
            }
            try {
                java.math.BigInteger bi = new java.math.BigInteger(bigStr);
                if (bi.compareTo(com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.LONG_MAX_BIG) > 0) {
                    return SomniumPlanisphereTier.formatBigAmount(bi);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return fmt(fallback);
    }

    private void renderSubCpuTooltip(
            GuiGraphics g,
            SyncSomniumPlanisphereGuiPayload.SubCpuEntry e,
            boolean showClickHint,
            int mouseX,
            int mouseY
    ) {
        List<Component> tip = new ArrayList<>();
        tip.add(Component.literal((e.cyclic() ? "⟳ " : "") + e.displayName() + " ×" + fmtSubTarget(e))
                .withStyle(e.cyclic() ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
        tip.add(Component.literal(fmtSubBytes(e)
                + " · " + Math.round(e.progress() * 100.0F) + "%").withStyle(ChatFormatting.GRAY));
        if (e.suspended()) {
            tip.add(Component.translatable("gui.sakuramemorial.planisphere.tip.suspended").withStyle(ChatFormatting.YELLOW));
        }
        if (e.cantStoreItems()) {
            tip.add(Component.translatable("gui.sakuramemorial.wonderland.me_full").withStyle(ChatFormatting.RED));
        }
        if (showClickHint) {
            tip.add(Component.translatable("gui.sakuramemorial.planisphere.tip.click_inspect").withStyle(ChatFormatting.DARK_GRAY));
        }
        g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private static String fmtSubTarget(SyncSomniumPlanisphereGuiPayload.SubCpuEntry e) {
        if (e.targetAmountBig() != null && !e.targetAmountBig().isEmpty()) {
            try {
                return SomniumPlanisphereTier.formatBigAmount(new java.math.BigInteger(e.targetAmountBig()));
            } catch (NumberFormatException ignored) {
            }
        }
        return fmt(e.targetAmount());
    }

    private static String fmtSubBytes(SyncSomniumPlanisphereGuiPayload.SubCpuEntry e) {
        if (e.allocatedBytesBig() != null && !e.allocatedBytesBig().isEmpty()) {
            try {
                return SomniumPlanisphereTier.formatPlanBytes(new java.math.BigInteger(e.allocatedBytesBig()));
            } catch (NumberFormatException ignored) {
            }
        }
        return SomniumPlanisphereTier.formatBytes(e.allocatedBytes(), false);
    }

    private static String fmt(long v) {
        return String.format(Locale.ROOT, "%,d", v);
    }

    private static int tierColor(SomniumPlanisphereTier tier) {
        return switch (tier) {
            case SAKURA -> 0xFFFF9AD0;
            case GLACIAL -> 0xFF7CEBFF;
            case ASTRAL -> 0xFFFFE066;
            case MEMORIAL -> 0xFFDA8CFF;
            case MIRACLE -> 0xFF94FFF0;
            case FATHOMLESS -> 0xFFC8A6FF;
            case GENESIS -> 0xFFFFEA8A;
            default -> 0xFFD4C0E0;
        };
    }
}
