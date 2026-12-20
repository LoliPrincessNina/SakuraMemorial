package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.item.MemorialStaffData;
import com.loliprincessnina.sakuramemorial.item.MemorialStaffItem;
import com.loliprincessnina.sakuramemorial.network.UpdateMemorialStaffConfigPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Configuration GUI for {@link MemorialStaffItem}, opened via Right-Click or Shift + Right-Click air.
 * Features:
 * - Chain harvest toggle checkbox (default OFF; holding Ctrl always forces chain harvesting)
 * - Real-time synchronized Slider + Numeric EditBox for BFS chain limit (1..1024, default 64)
 */
public class MemorialStaffScreen extends Screen {

    private static final int PANEL_WIDTH = 276;
    private static final int PANEL_HEIGHT = 152;

    private final InteractionHand hand;
    private boolean chainEnabled;
    private int chainLimit;

    private int panelLeft;
    private int panelTop;

    private ChainLimitSlider limitSlider;
    private EditBox limitInput;
    private boolean syncingControls = false;

    public MemorialStaffScreen(InteractionHand hand, MemorialStaffData data) {
        super(Component.translatable("gui.sakuramemorial.memorial_staff.title"));
        this.hand = hand;
        MemorialStaffData initial = data != null ? data : MemorialStaffData.DEFAULT;
        this.chainEnabled = initial.chainEnabled();
        this.chainLimit = initial.chainLimit();
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        int contentX = panelLeft + 14;

        // Chain Harvest Toggle Checkbox
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memorial_staff.chain_toggle"),
                        this.font
                ).pos(contentX, panelTop + 34)
                .selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected)
                .build());

        // Chain Limit Slider (1..1024) + Numeric EditBox (real-time bidirectional sync)
        this.limitSlider = new ChainLimitSlider(
                contentX,
                panelTop + 82,
                182,
                20,
                chainLimit
        );
        this.addRenderableWidget(this.limitSlider);

        this.limitInput = new EditBox(
                this.font,
                panelLeft + 202,
                panelTop + 82,
                60,
                20,
                Component.translatable("gui.sakuramemorial.memorial_staff.chain_limit")
        );
        this.limitInput.setMaxLength(4);
        this.limitInput.setFilter(text -> text.isEmpty() || text.chars().allMatch(Character::isDigit));
        this.limitInput.setValue(Integer.toString(chainLimit));
        this.limitInput.setResponder(this::onLimitInputChanged);
        this.addRenderableWidget(this.limitInput);

        // Confirm & Cancel buttons
        int btnY = panelTop + PANEL_HEIGHT - 28;
        int btnW = (PANEL_WIDTH - 28) / 2;
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.confirm"),
                b -> confirmAndClose()
        ).bounds(panelLeft + 10, btnY, btnW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.cancel"),
                b -> onClose()
        ).bounds(panelLeft + 18 + btnW, btnY, btnW, 20).build());
    }

    private void onSliderChanged(int newLimit) {
        if (syncingControls) {
            return;
        }
        syncingControls = true;
        try {
            this.chainLimit = Mth.clamp(newLimit, MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT);
            if (this.limitInput != null) {
                String text = Integer.toString(this.chainLimit);
                if (!text.equals(this.limitInput.getValue())) {
                    this.limitInput.setValue(text);
                }
            }
        } finally {
            syncingControls = false;
        }
    }

    private void onLimitInputChanged(String rawText) {
        if (syncingControls || rawText == null || rawText.isEmpty()) {
            return;
        }
        syncingControls = true;
        try {
            int parsed;
            try {
                parsed = Integer.parseInt(rawText);
            } catch (NumberFormatException e) {
                parsed = MemorialStaffData.MAX_CHAIN_LIMIT;
            }
            int clamped = Mth.clamp(parsed, MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT);
            this.chainLimit = clamped;
            if (parsed > MemorialStaffData.MAX_CHAIN_LIMIT && this.limitInput != null) {
                this.limitInput.setValue(Integer.toString(clamped));
            }
            if (this.limitSlider != null) {
                this.limitSlider.syncFromLimit(clamped);
            }
        } finally {
            syncingControls = false;
        }
    }

    private void confirmAndClose() {
        int finalLimit = Mth.clamp(this.chainLimit, MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT);
        PacketDistributor.sendToServer(new UpdateMemorialStaffConfigPayload(
                this.hand == InteractionHand.MAIN_HAND,
                this.chainEnabled,
                finalLimit
        ));
        onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            confirmAndClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE81C1822);
        graphics.renderOutline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFFD68BB5);

        graphics.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2, panelTop + 10, 0xFFFFD6EC);

        graphics.fill(panelLeft + 12, panelTop + 26, panelLeft + PANEL_WIDTH - 12, panelTop + 27, 0x80D68BB5);

        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.memorial_staff.chain_hint"),
                panelLeft + 14,
                panelTop + 57,
                0xFFA89EB0,
                false
        );

        graphics.drawString(
                this.font,
                Component.translatable(
                        "gui.sakuramemorial.memorial_staff.chain_limit_label",
                        MemorialStaffData.MIN_CHAIN_LIMIT,
                        MemorialStaffData.MAX_CHAIN_LIMIT
                ),
                panelLeft + 14,
                panelTop + 70,
                0xFFFFD6EC,
                false
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private final class ChainLimitSlider extends AbstractSliderButton {

        ChainLimitSlider(int x, int y, int width, int height, int initialLimit) {
            super(x, y, width, height, Component.empty(), limitToRatio(initialLimit));
            updateMessage();
        }

        private static double limitToRatio(int limit) {
            int clamped = Mth.clamp(limit, MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT);
            return (clamped - MemorialStaffData.MIN_CHAIN_LIMIT)
                    / (double) (MemorialStaffData.MAX_CHAIN_LIMIT - MemorialStaffData.MIN_CHAIN_LIMIT);
        }

        private int ratioToLimit() {
            double raw = MemorialStaffData.MIN_CHAIN_LIMIT
                    + this.value * (MemorialStaffData.MAX_CHAIN_LIMIT - MemorialStaffData.MIN_CHAIN_LIMIT);
            return Mth.clamp((int) Math.round(raw), MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT);
        }

        void syncFromLimit(int limit) {
            this.value = limitToRatio(limit);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable("gui.sakuramemorial.memorial_staff.chain_limit_value", ratioToLimit()));
        }

        @Override
        protected void applyValue() {
            onSliderChanged(ratioToLimit());
        }
    }
}
