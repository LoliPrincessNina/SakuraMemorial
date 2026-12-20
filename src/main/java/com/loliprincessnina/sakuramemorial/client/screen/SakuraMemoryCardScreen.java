package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.item.SakuraMemoryCardData;
import com.loliprincessnina.sakuramemorial.item.SakuraMemoryCardItem;
import com.loliprincessnina.sakuramemorial.network.UpdateMemoryCardConfigPayload;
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
 * Configuration GUI for {@link SakuraMemoryCardItem}, opened via {@code Shift + Right-Click} air.
 * Features:
 * - 6 selectable sync checkboxes (IO Config, Whitelist, Redstone Mode, Auto-Balance, Upgrade Slots, Module Slot)
 * - Chain paste toggle switch
 * - Real-time synchronized Slider + Numeric EditBox for BFS chain limit (1..1024)
 */
public class SakuraMemoryCardScreen extends Screen {

    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 272;

    private final InteractionHand hand;
    private final SakuraMemoryCardData initialData;

    private boolean syncIo;
    private boolean syncWhitelist;
    private boolean syncRedstone;
    private boolean syncAutoBalance;
    private boolean syncUpgrades;
    private boolean syncModule;
    private boolean fuzzyMode;
    private boolean chainEnabled;
    private int chainLimit;

    private int panelLeft;
    private int panelTop;

    private Button pasteModeButton;
    private ChainLimitSlider limitSlider;
    private EditBox limitInput;
    private boolean syncingControls = false;

    public SakuraMemoryCardScreen(InteractionHand hand, SakuraMemoryCardData data) {
        super(Component.translatable("gui.sakuramemorial.memory_card.title"));
        this.hand = hand;
        this.initialData = data != null ? data : SakuraMemoryCardData.DEFAULT;
        this.syncIo = this.initialData.syncIo();
        this.syncWhitelist = this.initialData.syncWhitelist();
        this.syncRedstone = this.initialData.syncRedstone();
        this.syncAutoBalance = this.initialData.syncAutoBalance();
        this.syncUpgrades = this.initialData.syncUpgrades();
        this.syncModule = this.initialData.syncModule();
        this.fuzzyMode = this.initialData.fuzzyMode();
        this.chainEnabled = this.initialData.chainEnabled();
        this.chainLimit = this.initialData.chainLimit();
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        int col1X = panelLeft + 14;
        int col2X = panelLeft + 148;

        // 6 Sync Checkboxes (3x2 grid)
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_io"),
                        this.font
                ).pos(col1X, panelTop + 54)
                .selected(syncIo)
                .onValueChange((box, selected) -> this.syncIo = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_whitelist"),
                        this.font
                ).pos(col2X, panelTop + 54)
                .selected(syncWhitelist)
                .onValueChange((box, selected) -> this.syncWhitelist = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_redstone"),
                        this.font
                ).pos(col1X, panelTop + 78)
                .selected(syncRedstone)
                .onValueChange((box, selected) -> this.syncRedstone = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_auto_balance"),
                        this.font
                ).pos(col2X, panelTop + 78)
                .selected(syncAutoBalance)
                .onValueChange((box, selected) -> this.syncAutoBalance = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_upgrades"),
                        this.font
                ).pos(col1X, panelTop + 102)
                .selected(syncUpgrades)
                .onValueChange((box, selected) -> this.syncUpgrades = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_module"),
                        this.font
                ).pos(col2X, panelTop + 102)
                .selected(syncModule)
                .onValueChange((box, selected) -> this.syncModule = selected)
                .build());

        // Paste Mode toggle button (Exact / Fuzzy)
        this.pasteModeButton = Button.builder(
                buildPasteModeLabel(),
                b -> {
                    this.fuzzyMode = !this.fuzzyMode;
                    b.setMessage(buildPasteModeLabel());
                }
        ).bounds(col1X, panelTop + 138, PANEL_WIDTH - 28, 20).build();
        this.addRenderableWidget(this.pasteModeButton);

        // Chain Paste Toggle Checkbox
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.chain_toggle"),
                        this.font
                ).pos(col1X, panelTop + 166)
                .selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected)
                .build());

        // Chain Limit Slider (1..1024) + Numeric EditBox (real-time bidirectional sync)
        this.limitSlider = new ChainLimitSlider(
                col1X,
                panelTop + 214,
                186,
                20,
                chainLimit
        );
        this.addRenderableWidget(this.limitSlider);

        this.limitInput = new EditBox(
                this.font,
                panelLeft + 206,
                panelTop + 214,
                60,
                20,
                Component.translatable("gui.sakuramemorial.memory_card.chain_limit")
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
            this.chainLimit = Mth.clamp(newLimit, SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);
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
        if (syncingControls) {
            return;
        }
        if (rawText == null || rawText.isEmpty()) {
            return;
        }
        syncingControls = true;
        try {
            int parsed;
            try {
                parsed = Integer.parseInt(rawText);
            } catch (NumberFormatException e) {
                parsed = SakuraMemoryCardData.MAX_CHAIN_LIMIT;
            }
            int clamped = Mth.clamp(parsed, SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);
            this.chainLimit = clamped;
            if (parsed > SakuraMemoryCardData.MAX_CHAIN_LIMIT && this.limitInput != null) {
                this.limitInput.setValue(Integer.toString(clamped));
            }
            if (this.limitSlider != null) {
                this.limitSlider.syncFromLimit(clamped);
            }
        } finally {
            syncingControls = false;
        }
    }

    private Component buildPasteModeLabel() {
        return Component.translatable(this.fuzzyMode
                ? "gui.sakuramemorial.memory_card.paste_mode_fuzzy"
                : "gui.sakuramemorial.memory_card.paste_mode_exact");
    }

    private void confirmAndClose() {
        int finalLimit = Mth.clamp(this.chainLimit, SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);
        PacketDistributor.sendToServer(new UpdateMemoryCardConfigPayload(
                this.hand == InteractionHand.MAIN_HAND,
                this.syncIo,
                this.syncWhitelist,
                this.syncRedstone,
                this.syncAutoBalance,
                this.syncUpgrades,
                this.syncModule,
                this.fuzzyMode,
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

        // Panel background & sakura border (drawn AFTER blur so panel & text stay crisp)
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE81C1822);
        graphics.renderOutline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFFD68BB5);

        // Title
        graphics.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2, panelTop + 8, 0xFFFFD6EC);

        // Stored config source status
        Component statusText = initialData.hasConfig()
                ? Component.translatable(
                        "tooltip.sakuramemorial.memory_card.stored",
                        SakuraMemoryCardItem.resolveSourceMachineName(initialData.sourceMachineId())
                )
                : Component.translatable("tooltip.sakuramemorial.memory_card.empty");
        graphics.drawCenteredString(
                this.font,
                statusText,
                panelLeft + PANEL_WIDTH / 2,
                panelTop + 23,
                initialData.hasConfig() ? 0xFFE6A8FF : 0xFF999999
        );

        // Section 1 header: Sync Items
        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.memory_card.section_sync"),
                panelLeft + 14,
                panelTop + 40,
                0xFFFFD6EC,
                false
        );

        // Divider
        graphics.fill(panelLeft + 12, panelTop + 130, panelLeft + PANEL_WIDTH - 12, panelTop + 131, 0x80D68BB5);

        // Ctrl+Right-Click hint
        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.memory_card.chain_hint"),
                panelLeft + 14,
                panelTop + 189,
                0xFFA89EB0,
                false
        );

        // Chain limit label
        graphics.drawString(
                this.font,
                Component.translatable(
                        "gui.sakuramemorial.memory_card.chain_limit_label",
                        SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                        SakuraMemoryCardData.MAX_CHAIN_LIMIT
                ),
                panelLeft + 14,
                panelTop + 202,
                0xFFFFD6EC,
                false
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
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
            int clamped = Mth.clamp(limit, SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);
            return (clamped - SakuraMemoryCardData.MIN_CHAIN_LIMIT)
                    / (double) (SakuraMemoryCardData.MAX_CHAIN_LIMIT - SakuraMemoryCardData.MIN_CHAIN_LIMIT);
        }

        private int ratioToLimit() {
            double raw = SakuraMemoryCardData.MIN_CHAIN_LIMIT
                    + this.value * (SakuraMemoryCardData.MAX_CHAIN_LIMIT - SakuraMemoryCardData.MIN_CHAIN_LIMIT);
            return Mth.clamp((int) Math.round(raw), SakuraMemoryCardData.MIN_CHAIN_LIMIT, SakuraMemoryCardData.MAX_CHAIN_LIMIT);
        }

        void syncFromLimit(int limit) {
            this.value = limitToRatio(limit);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable("gui.sakuramemorial.memory_card.chain_limit_value", ratioToLimit()));
        }

        @Override
        protected void applyValue() {
            onSliderChanged(ratioToLimit());
        }
    }
}
