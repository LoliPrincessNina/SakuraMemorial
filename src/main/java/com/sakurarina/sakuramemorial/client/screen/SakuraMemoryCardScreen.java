package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardData;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem;
import com.sakurarina.sakuramemorial.network.UpdateMemoryCardConfigPayload;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Dedicated AE2-Sakura themed configuration GUI for {@link SakuraMemoryCardItem} ({@code 304×284}).
 */
public class SakuraMemoryCardScreen extends Screen {

    private static final int PANEL_WIDTH = 304;
    private static final int PANEL_HEIGHT = 284;
    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.AE2_SAKURA;

    private final InteractionHand hand;
    private final SakuraMemoryCardData initialData;
    private final ItemStack headerIcon = new ItemStack(ModItems.SAKURA_MEMORIAL_CARD.get());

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
    private Button confirmBtn;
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
        this.chainLimit = Mth.clamp(this.initialData.chainLimit(), SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        int col1X = panelLeft + 16;
        int col2X = panelLeft + 158;

        // Card 1: 6 Sync Checkboxes (3×2)
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_io"), this.font
                ).pos(col1X, panelTop + 64).selected(syncIo)
                .onValueChange((box, selected) -> this.syncIo = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_whitelist"), this.font
                ).pos(col2X, panelTop + 64).selected(syncWhitelist)
                .onValueChange((box, selected) -> this.syncWhitelist = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_redstone"), this.font
                ).pos(col1X, panelTop + 86).selected(syncRedstone)
                .onValueChange((box, selected) -> this.syncRedstone = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_auto_balance"), this.font
                ).pos(col2X, panelTop + 86).selected(syncAutoBalance)
                .onValueChange((box, selected) -> this.syncAutoBalance = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_upgrades"), this.font
                ).pos(col1X, panelTop + 108).selected(syncUpgrades)
                .onValueChange((box, selected) -> this.syncUpgrades = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.sync_module"), this.font
                ).pos(col2X, panelTop + 108).selected(syncModule)
                .onValueChange((box, selected) -> this.syncModule = selected).build());

        // Card 2: Paste Mode + Chain Paste
        this.pasteModeButton = Button.builder(
                buildPasteModeLabel(),
                b -> {
                    this.fuzzyMode = !this.fuzzyMode;
                    b.setMessage(buildPasteModeLabel());
                }
        ).bounds(col1X, panelTop + 144, PANEL_WIDTH - 32, 20).build();
        this.addRenderableWidget(this.pasteModeButton);

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memory_card.chain_toggle"), this.font
                ).pos(col1X, panelTop + 170).selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected).build());

        this.limitSlider = new ChainLimitSlider(col1X, panelTop + 220, 206, 20, chainLimit);
        this.addRenderableWidget(this.limitSlider);

        this.limitInput = new EditBox(
                this.font, col1X + 212, panelTop + 220, 60, 20,
                Component.translatable("gui.sakuramemorial.memory_card.chain_limit")
        );
        this.limitInput.setMaxLength(16);
        this.limitInput.setFilter(SakuraNumberParser::isNumericExprFilter);
        this.limitInput.setValue(Integer.toString(chainLimit));
        this.limitInput.setResponder(this::onLimitInputChanged);
        this.addRenderableWidget(this.limitInput);

        int btnY = panelTop + PANEL_HEIGHT - 28;
        int btnW = (PANEL_WIDTH - 28) / 2;
        this.confirmBtn = Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.confirm"),
                b -> confirmAndClose()
        ).bounds(panelLeft + 10, btnY, btnW, 20).build();
        this.addRenderableWidget(this.confirmBtn);

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.cancel"),
                b -> onClose()
        ).bounds(panelLeft + 18 + btnW, btnY, btnW, 20).build());
    }

    private void onSliderChanged(int newLimit) {
        if (syncingControls) return;
        syncingControls = true;
        try {
            int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            this.chainLimit = Mth.clamp(newLimit, SakuraMemoryCardData.MIN_CHAIN_LIMIT, maxLimit);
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
        if (syncingControls) return;
        if (rawText == null || rawText.isEmpty()) {
            syncingControls = true;
            try {
                this.chainLimit = SakuraMemoryCardData.MIN_CHAIN_LIMIT;
                if (this.limitSlider != null) this.limitSlider.syncFromLimit(this.chainLimit);
            } finally {
                syncingControls = false;
            }
            return;
        }
        var parsedOpt = SakuraNumberParser.parseLong(rawText, false);
        if (parsedOpt.isEmpty()) return;
        syncingControls = true;
        try {
            int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            int clamped = (int) Math.max(SakuraMemoryCardData.MIN_CHAIN_LIMIT, Math.min(maxLimit, parsedOpt.getAsLong()));
            this.chainLimit = clamped;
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
        int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
        int finalLimit = Mth.clamp(this.chainLimit, SakuraMemoryCardData.MIN_CHAIN_LIMIT, maxLimit);
        PacketDistributor.sendToServer(new UpdateMemoryCardConfigPayload(
                this.hand == InteractionHand.MAIN_HAND,
                this.syncIo, this.syncWhitelist, this.syncRedstone,
                this.syncAutoBalance, this.syncUpgrades, this.syncModule,
                this.fuzzyMode, this.chainEnabled, finalLimit
        ));
        onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && ModuleConfigScreen.isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/tools/memory_card.md");
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
                && (getFocused() == null || getFocused() == confirmBtn || getFocused() == limitInput)) {
            confirmAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        MultiblockGuiDraw.drawThemedPanel(g, panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, THEME);
        ModuleConfigScreen.drawThemedToolHelpWing(g, panelLeft, panelTop, mouseX, mouseY, THEME);

        g.renderFakeItem(headerIcon, panelLeft + 10, panelTop + 6);
        g.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2 + 6, panelTop + 10, THEME.textDark());
        MultiblockGuiDraw.drawHeaderDivider(g, panelLeft, panelTop + 25, PANEL_WIDTH, THEME);

        // Stored status pill (cleanly truncated to never overflow)
        Component statusComp = initialData.hasConfig()
                ? Component.translatable(
                        "tooltip.sakuramemorial.memory_card.stored",
                        SakuraMemoryCardItem.resolveSourceMachineName(initialData.sourceMachineId())
                )
                : Component.translatable("tooltip.sakuramemorial.memory_card.empty");
        String clippedStatus = MultiblockGuiDraw.truncPx(font, statusComp.getString(), Math.round((PANEL_WIDTH - 36) / 0.80f));
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 29, PANEL_WIDTH - 20, 16, THEME);
        MultiblockGuiDraw.drawCenteredScaled(g, font, clippedStatus, panelLeft + 12, panelTop + 30, PANEL_WIDTH - 24, 14,
                0.80f, initialData.hasConfig() ? 0xFFF0B4FF : 0xFFB0A8B8, true);

        // Card 1: Sync Options
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 49, PANEL_WIDTH - 20, 84, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.memory_card.section_sync").getString(),
                panelLeft + 16, panelTop + 53, 0.80f, 0xFFFFD6EC, true);

        // Card 2: Paste Mode & Chain Paste
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 137, PANEL_WIDTH - 20, 110, THEME);
        String hint = MultiblockGuiDraw.truncPx(font,
                Component.translatable("gui.sakuramemorial.memory_card.chain_hint").getString(),
                Math.round((PANEL_WIDTH - 34) / 0.76f));
        MultiblockGuiDraw.drawScaled(g, font, hint, panelLeft + 16, panelTop + 193, 0.76f, 0xFFC2B2CC, false);

        String limitLbl = MultiblockGuiDraw.truncPx(font,
                Component.translatable(
                        "gui.sakuramemorial.memory_card.chain_limit_label",
                        SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit()
                ).getString(),
                Math.round((PANEL_WIDTH - 34) / 0.78f));
        MultiblockGuiDraw.drawScaled(g, font, limitLbl, panelLeft + 16, panelTop + 207, 0.78f, 0xFFFFD6EC, true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        ModuleConfigScreen.renderToolHelpWingTooltip(graphics, font, panelLeft, panelTop, mouseX, mouseY);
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
            int min = SakuraMemoryCardData.MIN_CHAIN_LIMIT;
            int max = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            if (max <= min) return 0.0;
            int clamped = Mth.clamp(limit, min, max);
            return (clamped - min) / (double) (max - min);
        }

        private int ratioToLimit() {
            int min = SakuraMemoryCardData.MIN_CHAIN_LIMIT;
            int max = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            if (max <= min) return min;
            double raw = min + this.value * (max - min);
            return Mth.clamp((int) Math.round(raw), min, max);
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
