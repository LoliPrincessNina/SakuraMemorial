package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.item.MemorialStaffData;
import com.sakurarina.sakuramemorial.item.MemorialStaffItem;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.network.UpdateMemorialStaffConfigPayload;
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
 * Dedicated Somnium-Gold themed configuration GUI for {@link MemorialStaffItem} ({@code 296×168}).
 */
public class MemorialStaffScreen extends Screen {

    private static final int PANEL_WIDTH = 296;
    private static final int PANEL_HEIGHT = 168;
    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.SOMNIUM;

    private final InteractionHand hand;
    private final ItemStack headerIcon = new ItemStack(ModItems.MEMORIAL_STAFF.get());
    private boolean chainEnabled;
    private int chainLimit;

    private int panelLeft;
    private int panelTop;

    private ChainLimitSlider limitSlider;
    private EditBox limitInput;
    private Button confirmBtn;
    private boolean syncingControls = false;

    public MemorialStaffScreen(InteractionHand hand, MemorialStaffData data) {
        super(Component.translatable("gui.sakuramemorial.memorial_staff.title"));
        this.hand = hand;
        MemorialStaffData initial = data != null ? data : MemorialStaffData.DEFAULT;
        this.chainEnabled = initial.chainEnabled();
        this.chainLimit = Mth.clamp(initial.chainLimit(), MemorialStaffData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        int contentX = panelLeft + 16;

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.memorial_staff.chain_toggle"), this.font
                ).pos(contentX, panelTop + 38).selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected).build());

        this.limitSlider = new ChainLimitSlider(contentX, panelTop + 94, 198, 20, chainLimit);
        this.addRenderableWidget(this.limitSlider);

        this.limitInput = new EditBox(
                this.font, contentX + 204, panelTop + 94, 60, 20,
                Component.translatable("gui.sakuramemorial.memorial_staff.chain_limit")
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
            this.chainLimit = Mth.clamp(newLimit, MemorialStaffData.MIN_CHAIN_LIMIT, maxLimit);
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
                this.chainLimit = MemorialStaffData.MIN_CHAIN_LIMIT;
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
            int clamped = (int) Math.max(MemorialStaffData.MIN_CHAIN_LIMIT, Math.min(maxLimit, parsedOpt.getAsLong()));
            this.chainLimit = clamped;
            if (this.limitSlider != null) {
                this.limitSlider.syncFromLimit(clamped);
            }
        } finally {
            syncingControls = false;
        }
    }

    private void confirmAndClose() {
        int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
        int finalLimit = Mth.clamp(this.chainLimit, MemorialStaffData.MIN_CHAIN_LIMIT, maxLimit);
        PacketDistributor.sendToServer(new UpdateMemorialStaffConfigPayload(
                this.hand == InteractionHand.MAIN_HAND, this.chainEnabled, finalLimit
        ));
        onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && ModuleConfigScreen.isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/tools/memorial_staff.md");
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

        // Dedicated Chain Harvest card well
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 31, PANEL_WIDTH - 20, 96, THEME);

        String hint = MultiblockGuiDraw.truncPx(font,
                Component.translatable("gui.sakuramemorial.memorial_staff.chain_hint").getString(),
                Math.round((PANEL_WIDTH - 34) / 0.76f));
        MultiblockGuiDraw.drawScaled(g, font, hint, panelLeft + 16, panelTop + 62, 0.76f, 0xFFC5B4D8, false);

        String limitLbl = MultiblockGuiDraw.truncPx(font,
                Component.translatable(
                        "gui.sakuramemorial.memorial_staff.chain_limit_label",
                        MemorialStaffData.MIN_CHAIN_LIMIT,
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit()
                ).getString(),
                Math.round((PANEL_WIDTH - 34) / 0.80f));
        MultiblockGuiDraw.drawScaled(g, font, limitLbl, panelLeft + 16, panelTop + 80, 0.80f, 0xFFF2DE9E, true);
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
            int min = MemorialStaffData.MIN_CHAIN_LIMIT;
            int max = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            if (max <= min) return 0.0;
            int clamped = Mth.clamp(limit, min, max);
            return (clamped - min) / (double) (max - min);
        }

        private int ratioToLimit() {
            int min = MemorialStaffData.MIN_CHAIN_LIMIT;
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
            this.setMessage(Component.translatable("gui.sakuramemorial.memorial_staff.chain_limit_value", ratioToLimit()));
        }

        @Override
        protected void applyValue() {
            onSliderChanged(ratioToLimit());
        }
    }
}
