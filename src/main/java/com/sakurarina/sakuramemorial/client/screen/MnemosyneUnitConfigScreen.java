package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.crafting.pattern.EncodedPatternItem;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.menu.MnemosyneUnitConfigMenu;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Adaptive Luminous Ivory &amp; Sky-Blue configuration screen for all functional
 * <b>Mnemosyne Athenaeum</b> units (Channel, Cabin, Tiered/Unstackable/Bulk/Overflow/Omniverse/Everything Storage,
 * Request, and Quantum Crafter) with full AEKey rendering, per-slot threshold/batch/keepStock editing,
 * Partition-from-Contents, Clear Filters, and JEI ghost drops.
 */
public class MnemosyneUnitConfigScreen extends AbstractContainerScreen<MnemosyneUnitConfigMenu> {

    public static final int WING_H = 28;

    public int getWingHeight() {
        return GuideMeBridge.isLoaded() ? WING_H : 0;
    } // Help (?) only when GuideME loaded
    private EditBox inputA;
    private EditBox inputB;
    private int selectedSlot = 0;
    private int selectedInputIdx = 0;

    public MnemosyneUnitConfigScreen(MnemosyneUnitConfigMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = MnemosyneUnitConfigMenu.GUI_WIDTH;
        this.imageHeight = menu.getGuiHeight();
        this.titleLabelX = 10;
        this.titleLabelY = 6;
        this.inventoryLabelX = MnemosyneUnitConfigMenu.PLAYER_INV_X;
        this.inventoryLabelY = menu.getPlayerInvY() - 10;
    }

    private int tabX() {
        return leftPos - SakuraMachineScreen.LEFT_WING_W + 4;
    }

    private int controlRowY() {
        return menu.getKind() == MnemosyneUnitKind.STORAGE_OVERFLOW ? 142 : 124;
    }

    @Override
    protected void init() {
        super.init();
        MnemosyneUnitKind kind = menu.getKind();

        if (kind == MnemosyneUnitKind.CHANNEL) {
            inputA = new EditBox(font, leftPos + 20, topPos + 52, 62, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.freq_id"));
            inputA.setMaxLength(16);
            inputA.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputA.setValue(Integer.toString(menu.getData0()));
            addRenderableWidget(inputA);

            inputB = new EditBox(font, leftPos + 90, topPos + 52, 154, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.label"));
            inputB.setMaxLength(32);
            inputB.setValue(menu.getUnit() != null ? menu.getUnit().getChannelName() : "");
            addRenderableWidget(inputB);
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            inputA = new EditBox(font, leftPos + 195, topPos + 44, 52, 14,
                    Component.translatable("gui.sakuramemorial.mnemosyne.overflow_ratio"));
            inputA.setMaxLength(16);
            inputA.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputA.setValue(Integer.toString(Math.max(1, menu.getData3())));
            addRenderableWidget(inputA);

            inputB = new EditBox(font, leftPos + 92, topPos + 143, 86, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.threshold"));
            inputB.setMaxLength(28);
            inputB.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputB.setValue("0");
            addRenderableWidget(inputB);
        } else if (kind == MnemosyneUnitKind.REQUEST) {
            inputA = new EditBox(font, leftPos + 22, topPos + 100, 68, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.threshold"));
            inputA.setMaxLength(28);
            inputA.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputA.setValue("64");
            addRenderableWidget(inputA);

            inputB = new EditBox(font, leftPos + 98, topPos + 100, 68, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.batch"));
            inputB.setMaxLength(28);
            inputB.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputB.setValue("64");
            addRenderableWidget(inputB);
            syncSelectedInputsFromServer();
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            inputA = new EditBox(font, leftPos + 22, topPos + 97, 94, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.keep_stock"));
            inputA.setMaxLength(28);
            inputA.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputA.setValue("0");
            addRenderableWidget(inputA);

            inputB = new EditBox(font, leftPos + 22, topPos + 157, 114, 15,
                    Component.translatable("gui.sakuramemorial.mnemosyne.input_reserve"));
            inputB.setMaxLength(28);
            inputB.setFilter(SakuraNumberParser::isNumericExprFilter);
            inputB.setValue("0");
            addRenderableWidget(inputB);
            syncSelectedInputsFromServer();
        }
    }

    private void syncSelectedInputsFromServer() {
        var detail = menu.getSlotDetail(selectedSlot);
        if (detail == null) return;
        MnemosyneUnitKind kind = menu.getKind();
        if (kind == MnemosyneUnitKind.REQUEST) {
            if (inputA != null && !inputA.isFocused()) inputA.setValue(Long.toString(detail.valueA()));
            if (inputB != null && !inputB.isFocused()) inputB.setValue(Long.toString(detail.valueB()));
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            if (inputA != null && !inputA.isFocused()) inputA.setValue(Long.toString(detail.valueA()));
            var reserves = detail.inputReserves();
            if (selectedInputIdx >= reserves.size()) selectedInputIdx = 0;
            if (inputB != null && !inputB.isFocused()) {
                long curRes = (!reserves.isEmpty() && selectedInputIdx < reserves.size())
                        ? reserves.get(selectedInputIdx).reserve() : 0L;
                inputB.setValue(Long.toString(curRes));
            }
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            if (inputB != null && !inputB.isFocused()) inputB.setValue(Long.toString(detail.valueA()));
        }
    }

    private void selectSlot(int idx) {
        selectedSlot = idx;
        var detail = menu.getSlotDetail(idx);
        MnemosyneUnitKind kind = menu.getKind();
        if (kind == MnemosyneUnitKind.REQUEST) {
            if (inputA != null) inputA.setValue(detail != null ? Long.toString(detail.valueA()) : "64");
            if (inputB != null) inputB.setValue(detail != null ? Long.toString(detail.valueB()) : "64");
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            selectedInputIdx = 0;
            if (inputA != null) inputA.setValue(detail != null ? Long.toString(detail.valueA()) : "0");
            long curRes = (detail != null && !detail.inputReserves().isEmpty())
                    ? detail.inputReserves().getFirst().reserve() : 0L;
            if (inputB != null) inputB.setValue(Long.toString(curRes));
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            if (inputB != null) inputB.setValue(detail != null ? Long.toString(detail.valueA()) : "0");
        }
    }

    private void applyChannelConfig() {
        int freq = parseIntSafe(inputA != null ? inputA.getValue() : "0", 0);
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_SET_CHANNEL_FREQ, freq, ""));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_SET_CHANNEL_NAME, 0,
                inputB != null ? inputB.getValue().trim() : ""));
    }

    private void applyOverflowRatio() {
        int ratio = Math.max(1, parseIntSafe(inputA != null ? inputA.getValue() : "256", 256));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_SET_OVERFLOW_RATIO, ratio, ""));
    }

    private void applyOverflowThreshold() {
        long th = Math.max(0L, parseLongSafe(inputB != null ? inputB.getValue() : "0", 0L));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_SET_OVERFLOW_THRESHOLD, selectedSlot, Long.toString(th)));
    }

    private void applyRequestSlot(boolean toggleEnabled) {
        var detail = menu.getSlotDetail(selectedSlot);
        boolean en = detail == null || detail.enabled();
        if (toggleEnabled) en = !en;
        long th = Math.max(0L, parseLongSafe(inputA != null ? inputA.getValue() : "64", 64L));
        long batch = Math.max(1L, parseLongSafe(inputB != null ? inputB.getValue() : "64", 64L));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_CONFIG_REQUEST_SLOT,
                selectedSlot, (en ? "1" : "0") + "," + th + "," + batch));
    }

    private void applyQuantumSlot(boolean toggleEnabled) {
        var detail = menu.getSlotDetail(selectedSlot);
        boolean en = detail == null || detail.enabled();
        if (toggleEnabled) en = !en;
        long keep = Math.max(0L, parseLongSafe(inputA != null ? inputA.getValue() : "0", 0L));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_CONFIG_QUANTUM_SLOT,
                selectedSlot, (en ? "1" : "0") + "," + keep));
    }

    private void applyQuantumInputReserve(long reserve) {
        var detail = menu.getSlotDetail(selectedSlot);
        if (detail == null || detail.inputReserves().isEmpty() || selectedInputIdx >= detail.inputReserves().size()) {
            return;
        }
        long clamped = Math.max(0L, reserve);
        if (inputB != null) inputB.setValue(Long.toString(clamped));
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_CONFIG_QUANTUM_INPUT_RESERVE,
                selectedSlot, selectedInputIdx + "," + clamped));
    }

    private void sendPriority(int val) {
        PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_SET_PRIORITY, val, ""));
    }

    private static int parseIntSafe(String raw, int fallback) {
        return SakuraNumberParser.parseIntClamped(raw, Integer.MIN_VALUE, Integer.MAX_VALUE, fallback);
    }

    private static long parseLongSafe(String raw, long fallback) {
        return SakuraNumberParser.parseLongClamped(raw, 0L, Long.MAX_VALUE, fallback);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var theme = MultiblockGuiDraw.Theme.MNEMOSYNE;
        MultiblockGuiDraw.drawThemedPanel(g, leftPos, topPos, imageWidth, imageHeight, theme);
        MultiblockGuiDraw.drawHeaderDivider(g, leftPos, topPos + 18, imageWidth, theme);

        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawLeftWing(g, leftPos, topPos, WING_H, theme);
            int tx = tabX();
            int sz = SakuraMachineScreen.TAB_SIZE;
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, topPos + 4, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, topPos + 4, sz, sz), false, theme);
            SakuraMachineScreen.drawHelpIcon(g, tx, topPos + 4);
        }

        MnemosyneUnitKind kind = menu.getKind();

        if (kind == MnemosyneUnitKind.CHANNEL) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 26, 240, 112, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_PINK);
            MultiblockGuiDraw.drawScaled(g, font, Component.translatable("gui.sakuramemorial.mnemosyne.freq_id").getString(),
                    leftPos + 20, topPos + 38, 0.76F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawScaled(g, font, Component.translatable("gui.sakuramemorial.mnemosyne.label").getString(),
                    leftPos + 90, topPos + 38, 0.76F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 20, topPos + 78, 224, 20,
                    Component.translatable("gui.sakuramemorial.apply").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 20, topPos + 78, 224, 20),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.link_power_info").getString(),
                    leftPos + 20, topPos + 108, 0.74F, 0xFF4B6FA8, false);
        } else if (kind == MnemosyneUnitKind.CABIN) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 26, 240, 112, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_LAV);
            var st = MultiblockQuantumLinkManager.Status.byId(menu.getData0());
            boolean linked = st == MultiblockQuantumLinkManager.Status.LINKED;
            String stTxt = Component.translatable("gui.sakuramemorial.mnemosyne.cabin_status",
                    Component.translatable("gui.sakuramemorial.mnemosyne.link_state." + st.name().toLowerCase(java.util.Locale.ROOT)).getString()).getString();
            int sw = MultiblockGuiDraw.statusPillWidth(font, stTxt, 1.0F);
            MultiblockGuiDraw.drawStatusPill(g, font, leftPos + (imageWidth - sw) / 2, topPos + 78, 14, stTxt,
                    linked ? 0xFF3CC88C : MnemosyneCoreScreen.ACCENT_PINK,
                    linked ? 0xFF1A4B3C : 0xFF5A2A48,
                    linked ? 0xFF72FFB4 : 0xFFFF98C8, 0xFFFFFFFF, 1.0F);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.cabin_power_info").getString(),
                    leftPos + 12, topPos + 104, 240, 12, 0.72F, 0xFF5A7299, false);
        } else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 23, 174, 114, 0xFF9FBCE3, 0);
            MultiblockGuiDraw.drawLightCard(g, leftPos + 190, topPos + 23, 62, 114, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_PINK);
            MultiblockGuiDraw.drawCenteredScaled(g, font, "N : 1", leftPos + 192, topPos + 30, 58, 10, 0.76F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 195, topPos + 63, 52, 16,
                    Component.translatable("gui.sakuramemorial.mnemosyne.btn_ok").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 195, topPos + 63, 52, 16),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
            MultiblockGuiDraw.drawCenteredScaled(g, font, "▼", leftPos + 192, topPos + 82, 58, 10, 0.80F, MnemosyneCoreScreen.ACCENT_PINK, false);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.lbl_out").getString(),
                    leftPos + 192, topPos + 94, 58, 9, 0.68F, 0xFF5C7EB0, false);

            // Per-slot threshold strip (y=141..161)
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.slot_keep", selectedSlot + 1).getString(),
                    leftPos + 14, topPos + 146, 0.72F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 182, topPos + 142, 34, 17,
                    Component.translatable("gui.sakuramemorial.mnemosyne.btn_set").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 182, topPos + 142, 34, 17),
                    false, MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 219, topPos + 142, 33, 17,
                    Component.translatable("gui.sakuramemorial.mnemosyne.btn_clr").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 219, topPos + 142, 33, 17),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
        } else if (kind == MnemosyneUnitKind.STORAGE_EVERYTHING) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 26, 240, 114, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_LAV);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.everything_title").getString(),
                    leftPos + 12, topPos + 54, 240, 14, 0.84F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.everything_desc1").getString(),
                    leftPos + 12, topPos + 76, 240, 12, 0.70F, 0xFF4B6FA8, false);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.everything_desc2").getString(),
                    leftPos + 12, topPos + 94, 240, 12, 0.70F, 0xFF7560A6, false);
        } else if (kind.isInfiniteUnit()) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 24, 240, 120, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_BLUE);
            List<appeng.api.stacks.AEKey> infKeys = resolveInfiniteDisplayKeys();
            String sub = Component.translatable("gui.sakuramemorial.mnemosyne.infinite_header", infKeys.size()).getString();
            MultiblockGuiDraw.drawScaled(g, font, sub, leftPos + 20, topPos + 30, 0.74F, MnemosyneCoreScreen.TEXT_DARK, false);
            if (infKeys.isEmpty()) {
                MultiblockGuiDraw.drawCenteredScaled(g, font,
                        Component.translatable("tooltip.sakuramemorial.mnemosyne.infinite_custom_empty").getString(),
                        leftPos + 18, topPos + 64, 228, 14, 0.76F, 0xFF5A7299, false);
                MultiblockGuiDraw.drawCenteredScaled(g, font,
                        Component.translatable("tooltip.sakuramemorial.infinite_cell.custom_kjs_hint").getString(),
                        leftPos + 18, topPos + 84, 228, 12, 0.68F, 0xFF4B6FA8, false);
            } else {
                int cols = 11;
                int startX = leftPos + 22;
                int startY = topPos + 45;
                int maxDraw = Math.min(infKeys.size(), 44);
                for (int i = 0; i < maxDraw; i++) {
                    int r = i / cols;
                    int c = i % cols;
                    int sx = startX + c * 20;
                    int sy = startY + r * 20;
                    MultiblockGuiDraw.drawSlotRecess(g, sx - 1, sy - 1, theme);
                    if (minecraft != null) {
                        AEKeyRendering.drawInGui(minecraft, g, sx, sy, infKeys.get(i));
                    }
                    MultiblockGuiDraw.drawScaled(g, font, "∞", sx + 10, sy + 10, 0.58F, 0xFF7CEEFF, true);
                }
            }
        } else if (kind == MnemosyneUnitKind.STORAGE_OMNIVERSE) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 26, 240, 88, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_LAV);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.omniverse_title").getString(),
                    leftPos + 12, topPos + 52, 240, 14, 0.80F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.omniverse_desc").getString(),
                    leftPos + 12, topPos + 74, 240, 12, 0.72F, 0xFF4B6FA8, false);
        } else if (kind.isStorageUnit()) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 24, 240, 92, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_BLUE);
            if (kind == MnemosyneUnitKind.STORAGE_BULK) {
                boolean comp = menu.getData2() != 0;
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 64, topPos + 74, 136, 18,
                        Component.translatable(comp
                                ? "gui.sakuramemorial.mnemosyne.bulk_compressed"
                                : "gui.sakuramemorial.mnemosyne.bulk_normal").getString(),
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 64, topPos + 74, 136, 18),
                        comp, MnemosyneCoreScreen.ACCENT_LAV, MnemosyneCoreScreen.TEXT_DARK);
                MultiblockGuiDraw.drawCenteredScaled(g, font,
                        Component.translatable("gui.sakuramemorial.mnemosyne.bulk_desc").getString(),
                        leftPos + 16, topPos + 98, 232, 10, 0.64F, 0xFF5A7299, false);
            } else {
                // Partition-from-contents + Clear Filters buttons
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 52, topPos + 91, 78, 16,
                        Component.translatable("gui.sakuramemorial.mnemosyne.btn_partition").getString(),
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 52, topPos + 91, 78, 16),
                        false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 136, topPos + 91, 78, 16,
                        Component.translatable("gui.sakuramemorial.mnemosyne.btn_clear").getString(),
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 136, topPos + 91, 78, 16),
                        false, MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);
            }
        } else if (kind == MnemosyneUnitKind.REQUEST) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 24, 240, 122, 0xFF9FBCE3, 0xFFE6B84C);
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.request_hint").getString(),
                    leftPos + 20, topPos + 29, 0.70F, MnemosyneCoreScreen.TEXT_DARK, false);

            var detail = menu.getSlotDetail(selectedSlot);
            boolean en = detail == null || detail.enabled();
            var status = detail != null
                    ? MnemosyneAthenaeumUnitBlockEntity.RequestStatus.byId(detail.statusId())
                    : MnemosyneAthenaeumUnitBlockEntity.RequestStatus.IDLE;

            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.request_threshold", selectedSlot + 1).getString(),
                    leftPos + 22, topPos + 89, 0.68F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.request_batch").getString(),
                    leftPos + 98, topPos + 89, 0.68F, MnemosyneCoreScreen.TEXT_DARK, false);

            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 172, topPos + 99, 34, 17,
                    Component.translatable(en
                            ? "gui.sakuramemorial.mnemosyne.toggle_on"
                            : "gui.sakuramemorial.mnemosyne.toggle_off").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 172, topPos + 99, 34, 17),
                    en, en ? 0xFF3CC88C : MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 209, topPos + 99, 36, 17,
                    Component.translatable("gui.sakuramemorial.mnemosyne.btn_save").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 209, topPos + 99, 36, 17),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);

            int stColor = switch (status) {
                case CRAFTING, EXPORT -> 0xFF3CC88C;
                case PLAN -> MnemosyneCoreScreen.ACCENT_BLUE;
                case MISSING -> MnemosyneCoreScreen.ACCENT_PINK;
                default -> 0xFF7D9BC2;
            };
            String stLabel = Component.translatable(
                    "gui.sakuramemorial.mnemosyne.req_status." + status.name().toLowerCase(java.util.Locale.ROOT)).getString();
            MultiblockGuiDraw.drawStatusPill(g, font, leftPos + 22, topPos + 123, 14,
                    Component.translatable("gui.sakuramemorial.mnemosyne.request_slot_status", selectedSlot + 1, stLabel).getString(),
                    stColor, 0xFF283A56, stColor, 0xFFFFFFFF, 0.68F);
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            MultiblockGuiDraw.drawLightCard(g, leftPos + 12, topPos + 24, 240, 154, 0xFF9FBCE3, MnemosyneCoreScreen.ACCENT_LAV);
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.quantum_hint").getString(),
                    leftPos + 20, topPos + 29, 0.70F, MnemosyneCoreScreen.TEXT_DARK, false);

            var detail = menu.getSlotDetail(selectedSlot);
            boolean en = detail == null || detail.enabled();
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.quantum_output_stock", selectedSlot + 1).getString(),
                    leftPos + 22, topPos + 86, 0.68F, MnemosyneCoreScreen.TEXT_DARK, false);

            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 122, topPos + 96, 56, 17,
                    Component.translatable(en
                            ? "gui.sakuramemorial.mnemosyne.active"
                            : "gui.sakuramemorial.mnemosyne.paused").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 122, topPos + 96, 56, 17),
                    en, en ? 0xFF3CC88C : MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 182, topPos + 96, 62, 17,
                    Component.translatable("gui.sakuramemorial.apply").getString(),
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 182, topPos + 96, 62, 17),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);

            // Divider between Output Stock and Material Reserve
            g.fill(leftPos + 20, topPos + 117, leftPos + 244, topPos + 118, 0xFF9FBCE3);

            var reserves = detail != null ? detail.inputReserves() : List.<MnemosyneUnitConfigMenu.InputReserve>of();
            if (selectedInputIdx >= reserves.size()) selectedInputIdx = 0;

            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.quantum_input_reserve").getString(),
                    leftPos + 22, topPos + 121, 0.68F, MnemosyneCoreScreen.TEXT_DARK, false);

            if (inputB != null) {
                inputB.visible = !reserves.isEmpty();
                if (!inputB.visible && inputB.isFocused()) inputB.setFocused(false);
            }

            if (reserves.isEmpty()) {
                MultiblockGuiDraw.drawScaled(g, font,
                        Component.translatable("gui.sakuramemorial.mnemosyne.quantum_no_pattern").getString(),
                        leftPos + 22, topPos + 140, 0.66F, 0xFF5A7299, false);
            } else {
                int maxDraw = Math.min(reserves.size(), 10);
                for (int i = 0; i < maxDraw; i++) {
                    int rx = leftPos + 22 + i * 22;
                    int ry = topPos + 133;
                    MultiblockGuiDraw.drawSlotRecess(g, rx, ry, theme);
                    if (i == selectedInputIdx) {
                        g.fill(rx, ry, rx + 18, ry + 1, MnemosyneCoreScreen.ACCENT_PINK);
                        g.fill(rx, ry + 17, rx + 18, ry + 18, MnemosyneCoreScreen.ACCENT_PINK);
                        g.fill(rx, ry, rx + 1, ry + 18, MnemosyneCoreScreen.ACCENT_PINK);
                        g.fill(rx + 17, ry, rx + 18, ry + 18, MnemosyneCoreScreen.ACCENT_PINK);
                    }
                    ItemStack disp = reserves.get(i).displayStack();
                    renderGenericStackAt(g, disp, rx + 1, ry + 1);
                    if (reserves.get(i).reserve() > 0L) {
                        g.fill(rx + 13, ry + 1, rx + 17, ry + 5, 0xFF3CC88C);
                    }
                }
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 142, topPos + 156, 60, 17,
                        Component.translatable("gui.sakuramemorial.apply").getString(),
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 142, topPos + 156, 60, 17),
                        false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 206, topPos + 156, 38, 17, "0",
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 206, topPos + 156, 38, 17),
                        false, MnemosyneCoreScreen.ACCENT_PINK, MnemosyneCoreScreen.TEXT_DARK);
            }
        }

        // Priority + Whitelist/Blacklist bar for applicable storage units
        if (kind.isStorageUnit() && !kind.isInfiniteUnit()
                && kind != MnemosyneUnitKind.STORAGE_EVERYTHING && kind != MnemosyneUnitKind.STORAGE_OVERFLOW) {
            int cy = topPos + controlRowY();
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 14, cy, 32, 17, "-10",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 14, cy, 32, 17),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);
            g.fill(leftPos + 48, cy, leftPos + 102, cy + 17, 0xFF7897C2);
            g.fill(leftPos + 49, cy + 1, leftPos + 101, cy + 16, 0xFFD6E3F2);
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.priority_short", menu.getData0()).getString(),
                    leftPos + 48, cy, 54, 17,
                    0.74F, MnemosyneCoreScreen.TEXT_DARK, false);
            MultiblockGuiDraw.drawLightButton(g, font, leftPos + 104, cy, 32, 17, "+10",
                    MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 104, cy, 32, 17),
                    false, MnemosyneCoreScreen.ACCENT_BLUE, MnemosyneCoreScreen.TEXT_DARK);

            if (kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED
                    || kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
                boolean blacklist = menu.getData1() != 0;
                MultiblockGuiDraw.drawLightButton(g, font, leftPos + 142, cy, 108, 17,
                        Component.translatable(blacklist
                                ? "gui.sakuramemorial.mnemosyne.blacklist"
                                : "gui.sakuramemorial.mnemosyne.whitelist").getString(),
                        MultiblockGuiDraw.isInside(mouseX, mouseY, leftPos + 142, cy, 108, 17),
                        blacklist, blacklist ? MnemosyneCoreScreen.ACCENT_PINK : MnemosyneCoreScreen.ACCENT_BLUE,
                        MnemosyneCoreScreen.TEXT_DARK);
            }
        }

        // Divider above Player Inventory (placed cleanly above inventoryLabelY)
        int divY = topPos + menu.getPlayerInvY() - 14;
        g.fill(leftPos + 14, divY, leftPos + imageWidth - 14, divY + 1, theme.panelSh());
        g.fill(leftPos + 14, divY + 1, leftPos + imageWidth - 14, divY + 2, theme.panelHi());

        int cfgCount = menu.getConfigSlotCount();
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            int sx = leftPos + slot.x - 1;
            int sy = topPos + slot.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, MultiblockGuiDraw.Theme.MNEMOSYNE);
            if (i < cfgCount) {
                // Selected slot highlight for Overflow / Request / Quantum Crafter
                if ((kind == MnemosyneUnitKind.REQUEST || kind == MnemosyneUnitKind.QUANTUM_CRAFTER
                        || (kind == MnemosyneUnitKind.STORAGE_OVERFLOW && i < 54)) && i == selectedSlot) {
                    g.fill(sx, sy, sx + 18, sy + 1, MnemosyneCoreScreen.ACCENT_PINK);
                    g.fill(sx, sy + 17, sx + 18, sy + 18, MnemosyneCoreScreen.ACCENT_PINK);
                    g.fill(sx, sy, sx + 1, sy + 18, MnemosyneCoreScreen.ACCENT_PINK);
                    g.fill(sx + 17, sy, sx + 18, sy + 18, MnemosyneCoreScreen.ACCENT_PINK);
                }
                if (i == 0 && kind == MnemosyneUnitKind.CABIN && slot.getItem().isEmpty()) {
                    Icon.BACKGROUND_SINGULARITY.getBlitter().dest(sx + 1, sy + 1).opacity(0.75F).blit(g);
                } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER && slot.getItem().isEmpty()) {
                    Icon.BACKGROUND_BLANK_PATTERN.getBlitter().dest(sx + 1, sy + 1).opacity(0.55F).blit(g);
                }
            }
        }
    }

    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        ItemStack stack = slot.getItem();
        if (menu.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER
                && slot.index < menu.getConfigSlotCount()
                && !stack.isEmpty()) {
            renderPatternOrOutput(g, stack, slot.x, slot.y);
            var detail = menu.getSlotDetail(slot.index);
            boolean en = detail == null || detail.enabled();
            g.pose().pushPose();
            g.pose().translate(0, 0, 250);
            g.fill(slot.x + 12, slot.y, slot.x + 16, slot.y + 4, en ? 0xFF3ED472 : 0xFF8899AA);
            g.pose().popPose();
            return;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null && !(unwrapped.what() instanceof appeng.api.stacks.AEItemKey)) {
            if (minecraft != null) {
                AEKeyRendering.drawInGui(minecraft, g, slot.x, slot.y, unwrapped.what());
            }
            return;
        }
        super.renderSlot(g, slot);
    }

    private void renderPatternOrOutput(GuiGraphics g, ItemStack pat, int x, int y) {
        if (!hasShiftDown() && pat.getItem() instanceof EncodedPatternItem<?> encodedPattern) {
            ItemStack out = encodedPattern.getOutput(pat);
            if (!out.isEmpty()) {
                g.renderFakeItem(out, x, y);
                g.renderItemDecorations(font, out, x, y);
                return;
            }
            if (minecraft != null && minecraft.level != null) {
                IPatternDetails details = PatternDetailsHelper.decodePattern(pat, minecraft.level);
                if (details != null && details.getPrimaryOutput() != null && details.getPrimaryOutput().what() != null) {
                    GenericStack primary = details.getPrimaryOutput();
                    AEKeyRendering.drawInGui(minecraft, g, x, y, primary.what());
                    if (primary.amount() > 1L) {
                        String amt = primary.what().formatAmount(primary.amount(), AmountFormat.SLOT);
                        MultiblockGuiDraw.drawScaled(g, font, amt,
                                x + 16 - Math.round(font.width(amt) * 0.55f), y + 10, 0.55f, 0xFFFFFFFF, true);
                    }
                    return;
                }
            }
        }
        g.renderFakeItem(pat, x, y);
        g.renderItemDecorations(font, pat, x, y);
    }

    private void renderGenericStackAt(GuiGraphics g, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null && !(unwrapped.what() instanceof appeng.api.stacks.AEItemKey)) {
            if (minecraft != null) {
                AEKeyRendering.drawInGui(minecraft, g, x, y, unwrapped.what());
            }
            return;
        }
        g.renderFakeItem(stack, x, y);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int maxTitleW = imageWidth - 20;
        if (menu.getKind().isStorageUnit() && !menu.getKind().isInfiniteUnit()
                && menu.getKind() != MnemosyneUnitKind.STORAGE_EVERYTHING) {
            String types = Component.translatable("gui.sakuramemorial.mnemosyne.types_stored", menu.getData4()).getString();
            int tw = font.width(types);
            g.drawString(font, types, imageWidth - 10 - tw, 6, 0xFF4B6FA8, false);
            maxTitleW = Math.max(60, imageWidth - 24 - tw);
        }
        String clipped = MultiblockGuiDraw.truncPx(font, title.getString(), maxTitleW);
        g.drawString(font, clipped, titleLabelX, titleLabelY, MnemosyneCoreScreen.TEXT_DARK, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MnemosyneCoreScreen.TEXT_DARK, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (MultiblockGuiDraw.isInside(mouseX, mouseY, guiLeft - SakuraMachineScreen.LEFT_WING_W, guiTop,
                SakuraMachineScreen.LEFT_WING_W, WING_H)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int tx = tabX();
        int sz = SakuraMachineScreen.TAB_SIZE;
        MnemosyneUnitKind kind = menu.getKind();
        // Select slot on click for Request / Quantum / Overflow (without blocking normal item placement)
        int cfgCount = menu.getConfigSlotCount();
        for (int i = 0; i < cfgCount; i++) {
            Slot s = menu.slots.get(i);
            if (MultiblockGuiDraw.isInside(mx, my, leftPos + s.x - 1, topPos + s.y - 1, 18, 18)) {
                if (kind == MnemosyneUnitKind.REQUEST || kind == MnemosyneUnitKind.QUANTUM_CRAFTER
                        || (kind == MnemosyneUnitKind.STORAGE_OVERFLOW && i < 54)) {
                    selectSlot(i);
                    if (button == 1 && menu.getCarried().isEmpty()) {
                        return true; // Right-click empty hand just selects slot cleanly
                    }
                }
                break;
            }
        }

        if (button == 0) {
            if (GuideMeBridge.isLoaded() && MultiblockGuiDraw.isInside(mx, my, tx, topPos + 4, sz, sz)) {
                if (minecraft != null && minecraft.player != null) {
                    GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/mnemosyne_athenaeum.md");
                }
                return true;
            }
            if (kind == MnemosyneUnitKind.CHANNEL
                    && MultiblockGuiDraw.isInside(mx, my, leftPos + 20, topPos + 78, 224, 20)) {
                applyChannelConfig();
                return true;
            }
            if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 195, topPos + 63, 52, 16)) {
                    applyOverflowRatio();
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 182, topPos + 142, 34, 17)) {
                    applyOverflowThreshold();
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 219, topPos + 142, 33, 17)) {
                    PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                            menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_CLEAR_FILTERS, 0, ""));
                    return true;
                }
            }
            if (kind == MnemosyneUnitKind.STORAGE_BULK
                    && MultiblockGuiDraw.isInside(mx, my, leftPos + 64, topPos + 74, 136, 18)) {
                PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                        menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_TOGGLE_BULK_VIEW, 0, ""));
                return true;
            }
            if (kind == MnemosyneUnitKind.REQUEST) {
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 172, topPos + 99, 34, 17)) {
                    applyRequestSlot(true);
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 209, topPos + 99, 36, 17)) {
                    applyRequestSlot(false);
                    return true;
                }
            }
            if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 122, topPos + 96, 56, 17)) {
                    applyQuantumSlot(true);
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 182, topPos + 96, 62, 17)) {
                    applyQuantumSlot(false);
                    return true;
                }
                var detail = menu.getSlotDetail(selectedSlot);
                var reserves = detail != null ? detail.inputReserves() : List.<MnemosyneUnitConfigMenu.InputReserve>of();
                int maxDraw = Math.min(reserves.size(), 10);
                for (int i = 0; i < maxDraw; i++) {
                    int rx = leftPos + 22 + i * 22;
                    int ry = topPos + 133;
                    if (MultiblockGuiDraw.isInside(mx, my, rx, ry, 18, 18)) {
                        selectedInputIdx = i;
                        if (inputB != null) {
                            inputB.setValue(Long.toString(reserves.get(i).reserve()));
                        }
                        return true;
                    }
                }
                if (!reserves.isEmpty()) {
                    if (MultiblockGuiDraw.isInside(mx, my, leftPos + 142, topPos + 156, 60, 17)) {
                        long res = Math.max(0L, parseLongSafe(inputB != null ? inputB.getValue() : "0", 0L));
                        applyQuantumInputReserve(res);
                        return true;
                    }
                    if (MultiblockGuiDraw.isInside(mx, my, leftPos + 206, topPos + 156, 38, 17)) {
                        applyQuantumInputReserve(0L);
                        return true;
                    }
                }
            }
            if (kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED
                    || kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 52, topPos + 91, 78, 16)) {
                    PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                            menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_PARTITION_CONTENTS, 0, ""));
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 136, topPos + 91, 78, 16)) {
                    PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                            menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_CLEAR_FILTERS, 0, ""));
                    return true;
                }
            }
            if (kind.isStorageUnit() && !kind.isInfiniteUnit()
                    && kind != MnemosyneUnitKind.STORAGE_EVERYTHING && kind != MnemosyneUnitKind.STORAGE_OVERFLOW) {
                int cy = topPos + controlRowY();
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 14, cy, 32, 17)) {
                    sendPriority(menu.getData0() - (hasShiftDown() ? 100 : 10));
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, leftPos + 104, cy, 32, 17)) {
                    sendPriority(menu.getData0() + (hasShiftDown() ? 100 : 10));
                    return true;
                }
                if ((kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED
                        || kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE)
                        && MultiblockGuiDraw.isInside(mx, my, leftPos + 142, cy, 108, 17)) {
                    PacketDistributor.sendToServer(new MnemosynePayloads.ConfigureUnit(
                            menu.getPos(), MnemosynePayloads.ConfigureUnit.ACTION_TOGGLE_BLACKLIST, 0, ""));
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((inputA != null && inputA.isFocused()) || (inputB != null && inputB.isFocused())) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                MnemosyneUnitKind kind = menu.getKind();
                if (kind == MnemosyneUnitKind.CHANNEL) applyChannelConfig();
                else if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
                    if (inputA != null && inputA.isFocused()) applyOverflowRatio();
                    else applyOverflowThreshold();
                } else if (kind == MnemosyneUnitKind.REQUEST) applyRequestSlot(false);
                else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                    if (inputB != null && inputB.isFocused()) {
                        long res = Math.max(0L, parseLongSafe(inputB.getValue(), 0L));
                        applyQuantumInputReserve(res);
                    } else {
                        applyQuantumSlot(false);
                    }
                }
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                if (inputA != null) inputA.setFocused(false);
                if (inputB != null) inputB.setFocused(false);
                return true;
            }
            if (inputA != null && inputA.isFocused()) inputA.keyPressed(keyCode, scanCode, modifiers);
            if (inputB != null && inputB.isFocused()) inputB.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
        if (menu.getKind().isInfiniteUnit()) {
            List<appeng.api.stacks.AEKey> infKeys = resolveInfiniteDisplayKeys();
            int cols = 11;
            int startX = leftPos + 22;
            int startY = topPos + 45;
            int maxDraw = Math.min(infKeys.size(), 44);
            for (int i = 0; i < maxDraw; i++) {
                int sx = startX + (i % cols) * 20;
                int sy = startY + (i / cols) * 20;
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, sx - 1, sy - 1, 18, 18)) {
                    g.renderComponentTooltip(font, List.of(
                            infKeys.get(i).getDisplayName(),
                            Component.literal("∞").withStyle(ChatFormatting.AQUA)
                    ), mouseX, mouseY);
                    return;
                }
            }
        }
        if (menu.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            var detail = menu.getSlotDetail(selectedSlot);
            var reserves = detail != null ? detail.inputReserves() : List.<MnemosyneUnitConfigMenu.InputReserve>of();
            int maxDraw = Math.min(reserves.size(), 10);
            for (int i = 0; i < maxDraw; i++) {
                int rx = leftPos + 22 + i * 22;
                int ry = topPos + 133;
                if (MultiblockGuiDraw.isInside(mouseX, mouseY, rx, ry, 18, 18)) {
                    var r = reserves.get(i);
                    GenericStack gs = GenericStack.unwrapItemStack(r.displayStack());
                    Component name = (gs != null && gs.what() != null)
                            ? gs.what().getDisplayName()
                            : r.displayStack().getHoverName();
                    g.renderComponentTooltip(font, List.of(
                            name,
                            Component.translatable("gui.sakuramemorial.mnemosyne.quantum_input_reserve_tip", r.reserve())
                                    .withStyle(ChatFormatting.AQUA)
                    ), mouseX, mouseY);
                    return;
                }
            }
        }
        // Rich hover tooltips for GenericStack + per-slot threshold/request/quantum details
        if (hoveredSlot != null && hoveredSlot.index < menu.getConfigSlotCount() && hoveredSlot.hasItem()) {
            ItemStack st = hoveredSlot.getItem();
            GenericStack gs = GenericStack.unwrapItemStack(st);
            var detail = menu.getSlotDetail(hoveredSlot.index);
            MnemosyneUnitKind kind = menu.getKind();
            if (gs != null && gs.what() != null && !(gs.what() instanceof appeng.api.stacks.AEItemKey)) {
                List<Component> lines = new java.util.ArrayList<>();
                lines.add(gs.what().getDisplayName());
                appendDetailTooltip(lines, kind, detail);
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            } else if (detail != null && (kind == MnemosyneUnitKind.STORAGE_OVERFLOW
                    || kind == MnemosyneUnitKind.REQUEST || kind == MnemosyneUnitKind.QUANTUM_CRAFTER)) {
                List<Component> lines = new java.util.ArrayList<>(getTooltipFromContainerItem(st));
                appendDetailTooltip(lines, kind, detail);
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
        renderTooltip(g, mouseX, mouseY);
    }

    private List<appeng.api.stacks.AEKey> resolveInfiniteDisplayKeys() {
        MnemosyneUnitKind kind = menu.getKind();
        if (!kind.isInfiniteUnit()) {
            return List.of();
        }
        if (kind == MnemosyneUnitKind.INFINITE_CUSTOM) {
            var unit = menu.getUnit();
            return unit != null ? unit.getCustomInfiniteSpec().resolveKeys() : List.of();
        }
        return com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType
                .resolveGroupKeys(kind.getInfiniteThemeGroup());
    }

    private static void appendDetailTooltip(
            List<Component> lines, MnemosyneUnitKind kind, MnemosyneUnitConfigMenu.SlotDetail detail
    ) {
        if (detail == null) return;
        if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            lines.add(Component.translatable("gui.sakuramemorial.mnemosyne.tip.keep_threshold", detail.valueA())
                    .withStyle(ChatFormatting.AQUA));
        } else if (kind == MnemosyneUnitKind.REQUEST) {
            var st = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.byId(detail.statusId());
            lines.add(Component.translatable("gui.sakuramemorial.mnemosyne.tip.req_params", detail.valueA(), detail.valueB())
                    .withStyle(ChatFormatting.AQUA));
            Component stComp = Component.translatable(
                    "gui.sakuramemorial.mnemosyne.req_status." + st.name().toLowerCase(java.util.Locale.ROOT));
            lines.add(Component.translatable(
                    detail.enabled() ? "gui.sakuramemorial.mnemosyne.tip.enabled_status" : "gui.sakuramemorial.mnemosyne.tip.disabled_status",
                    stComp).withStyle(detail.enabled() ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else if (kind == MnemosyneUnitKind.QUANTUM_CRAFTER) {
            Component stockComp = detail.valueA() <= 0
                    ? Component.translatable("gui.sakuramemorial.mnemosyne.continuous")
                    : Component.literal(String.valueOf(detail.valueA()));
            lines.add(Component.translatable("gui.sakuramemorial.mnemosyne.tip.keep_stock", stockComp)
                    .withStyle(ChatFormatting.AQUA));
            long reservedInputs = detail.inputReserves().stream().filter(r -> r.reserve() > 0L).count();
            if (reservedInputs > 0) {
                lines.add(Component.translatable("gui.sakuramemorial.mnemosyne.quantum_reserves_count", reservedInputs)
                        .withStyle(ChatFormatting.YELLOW));
            }
            lines.add(Component.translatable(detail.enabled()
                            ? "gui.sakuramemorial.mnemosyne.active"
                            : "gui.sakuramemorial.mnemosyne.paused")
                    .withStyle(detail.enabled() ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
    }
}
