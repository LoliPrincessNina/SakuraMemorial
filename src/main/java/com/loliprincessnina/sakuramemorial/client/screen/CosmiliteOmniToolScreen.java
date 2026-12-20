package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolData;
import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.loliprincessnina.sakuramemorial.item.OmniToolChainShape;
import com.loliprincessnina.sakuramemorial.network.UpdateCosmiliteOmniToolConfigPayload;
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
 * Configuration GUI for {@link CosmiliteOmniToolItem}, opened via Shift + Right-Click air.
 * Features a compact 2-column layout:
 * - Left column: 8 sub-tool toggles + built-in Silk Touch / Fortune (0..10) + Auto-Smelt
 * - Right column: Mining speed (1.0..128.0) + Chain mining toggle, 8 geometric shapes, and limit (1..1024)
 */
public class CosmiliteOmniToolScreen extends Screen {

    private static final int PANEL_WIDTH = 446;
    private static final int PANEL_HEIGHT = 252;

    private final InteractionHand hand;
    private boolean pickaxe;
    private boolean axe;
    private boolean shovel;
    private boolean hoe;
    private boolean shears;
    private boolean brush;
    private boolean wrench;
    private boolean flintAndSteel;
    private float miningSpeed;
    private boolean silkTouch;
    private int fortuneLevel;
    private boolean autoSmelt;
    private boolean chainEnabled;
    private int chainLimit;
    private OmniToolChainShape chainShape;

    private int panelLeft;
    private int panelTop;

    private MiningSpeedSlider speedSlider;
    private EditBox speedInput;
    private Button silkTouchButton;
    private FortuneLevelSlider fortuneSlider;
    private Button chainShapeButton;
    private ChainLimitSlider chainLimitSlider;
    private EditBox chainLimitInput;
    private boolean syncingSpeed = false;
    private boolean syncingChainLimit = false;

    public CosmiliteOmniToolScreen(InteractionHand hand, CosmiliteOmniToolData data) {
        super(Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.title"));
        this.hand = hand;
        CosmiliteOmniToolData initial = data != null ? data : CosmiliteOmniToolData.DEFAULT;
        this.pickaxe = initial.pickaxe();
        this.axe = initial.axe();
        this.shovel = initial.shovel();
        this.hoe = initial.hoe();
        this.shears = initial.shears();
        this.brush = initial.brush();
        this.wrench = initial.wrench();
        this.flintAndSteel = initial.flintAndSteel();
        this.miningSpeed = initial.miningSpeed();
        this.silkTouch = initial.silkTouch();
        this.fortuneLevel = initial.fortuneLevel();
        this.autoSmelt = initial.autoSmelt();
        this.chainEnabled = initial.chainEnabled();
        this.chainLimit = initial.chainLimit();
        this.chainShape = initial.chainShape();
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        // ==================== Left Column: Sub-tools & Built-in Enchants ====================
        int leftCol1X = panelLeft + 14;
        int leftCol2X = panelLeft + 118;
        int rowStartY = panelTop + 44;
        int rowStep = 21;

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.pickaxe"),
                        this.font
                ).pos(leftCol1X, rowStartY)
                .selected(pickaxe)
                .onValueChange((box, selected) -> this.pickaxe = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.axe"),
                        this.font
                ).pos(leftCol1X, rowStartY + rowStep)
                .selected(axe)
                .onValueChange((box, selected) -> this.axe = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.shovel"),
                        this.font
                ).pos(leftCol1X, rowStartY + rowStep * 2)
                .selected(shovel)
                .onValueChange((box, selected) -> this.shovel = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.hoe"),
                        this.font
                ).pos(leftCol1X, rowStartY + rowStep * 3)
                .selected(hoe)
                .onValueChange((box, selected) -> this.hoe = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.shears"),
                        this.font
                ).pos(leftCol2X, rowStartY)
                .selected(shears)
                .onValueChange((box, selected) -> this.shears = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.brush"),
                        this.font
                ).pos(leftCol2X, rowStartY + rowStep)
                .selected(brush)
                .onValueChange((box, selected) -> this.brush = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.wrench"),
                        this.font
                ).pos(leftCol2X, rowStartY + rowStep * 2)
                .selected(wrench)
                .onValueChange((box, selected) -> this.wrench = selected)
                .build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.flint_and_steel"),
                        this.font
                ).pos(leftCol2X, rowStartY + rowStep * 3)
                .selected(flintAndSteel)
                .onValueChange((box, selected) -> this.flintAndSteel = selected)
                .build());

        // Built-in Enchantment Mode: Silk Touch + Fortune (0..10) + Auto-Smelt
        int enchantY = panelTop + 166;
        this.silkTouchButton = Button.builder(
                buildSilkTouchLabel(),
                b -> toggleSilkTouch()
        ).bounds(leftCol1X, enchantY, 92, 20).build();
        this.addRenderableWidget(this.silkTouchButton);

        this.fortuneSlider = new FortuneLevelSlider(leftCol1X + 96, enchantY, 104, 20, this.fortuneLevel);
        this.addRenderableWidget(this.fortuneSlider);

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.auto_smelt"),
                        this.font
                ).pos(leftCol1X, panelTop + 192)
                .selected(autoSmelt)
                .onValueChange((box, selected) -> this.autoSmelt = selected)
                .build());

        // ==================== Right Column: Mining Speed & Chain Mining ====================
        int rightX = panelLeft + 232;

        // Mining Speed Slider (1.0 .. 128.0) + Numeric EditBox
        int speedY = panelTop + 44;
        this.speedSlider = new MiningSpeedSlider(rightX, speedY, 144, 20, miningSpeed);
        this.addRenderableWidget(this.speedSlider);

        this.speedInput = new EditBox(
                this.font,
                rightX + 150,
                speedY,
                50,
                20,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.speed")
        );
        this.speedInput.setMaxLength(5);
        this.speedInput.setFilter(CosmiliteOmniToolScreen::isValidSpeedInput);
        this.speedInput.setValue(CosmiliteOmniToolItem.formatSpeed(miningSpeed));
        this.speedInput.setResponder(this::onSpeedInputChanged);
        this.addRenderableWidget(this.speedInput);

        // Chain Mining Toggle
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_toggle"),
                        this.font
                ).pos(rightX, panelTop + 94)
                .selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected)
                .build());

        // Chain Shape Cycle Button (Shift-click cycles backwards)
        this.chainShapeButton = Button.builder(
                buildChainShapeLabel(),
                b -> cycleChainShape(!Screen.hasShiftDown())
        ).bounds(rightX, panelTop + 120, 200, 20).build();
        this.addRenderableWidget(this.chainShapeButton);

        // Chain Limit Slider (1..1024) + Numeric EditBox
        int chainLimitY = panelTop + 166;
        this.chainLimitSlider = new ChainLimitSlider(rightX, chainLimitY, 144, 20, chainLimit);
        this.addRenderableWidget(this.chainLimitSlider);

        this.chainLimitInput = new EditBox(
                this.font,
                rightX + 150,
                chainLimitY,
                50,
                20,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_limit")
        );
        this.chainLimitInput.setMaxLength(4);
        this.chainLimitInput.setFilter(text -> text.isEmpty() || text.chars().allMatch(Character::isDigit));
        this.chainLimitInput.setValue(Integer.toString(chainLimit));
        this.chainLimitInput.setResponder(this::onChainLimitInputChanged);
        this.addRenderableWidget(this.chainLimitInput);

        // ==================== Bottom: Confirm & Cancel ====================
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

    private Component buildSilkTouchLabel() {
        return Component.translatable(this.silkTouch
                ? "gui.sakuramemorial.cosmilite_omni_tool.silk_touch_on"
                : "gui.sakuramemorial.cosmilite_omni_tool.silk_touch_off");
    }

    private Component buildChainShapeLabel() {
        return Component.translatable(
                "gui.sakuramemorial.cosmilite_omni_tool.chain_shape_button",
                this.chainShape.getDisplayName()
        );
    }

    private void cycleChainShape(boolean forward) {
        this.chainShape = forward ? this.chainShape.next() : this.chainShape.previous();
        if (this.chainShapeButton != null) {
            this.chainShapeButton.setMessage(buildChainShapeLabel());
        }
    }

    private void toggleSilkTouch() {
        this.silkTouch = !this.silkTouch;
        if (this.silkTouch && this.fortuneLevel > 0) {
            this.fortuneLevel = 0;
            if (this.fortuneSlider != null) {
                this.fortuneSlider.syncFromLevel(0);
            }
        }
        if (this.silkTouchButton != null) {
            this.silkTouchButton.setMessage(buildSilkTouchLabel());
        }
    }

    private void onFortuneSliderChanged(int newLevel) {
        this.fortuneLevel = Mth.clamp(newLevel, 0, CosmiliteOmniToolData.MAX_FORTUNE_LEVEL);
        if (this.fortuneLevel > 0 && this.silkTouch) {
            this.silkTouch = false;
            if (this.silkTouchButton != null) {
                this.silkTouchButton.setMessage(buildSilkTouchLabel());
            }
        }
    }

    private static boolean isValidSpeedInput(String text) {
        if (text == null || text.isEmpty()) {
            return true;
        }
        boolean seenDot = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.') {
                if (seenDot) {
                    return false;
                }
                seenDot = true;
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private void onSpeedSliderChanged(float newSpeed) {
        if (syncingSpeed) {
            return;
        }
        syncingSpeed = true;
        try {
            this.miningSpeed = Mth.clamp(newSpeed, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED);
            if (this.speedInput != null) {
                String text = CosmiliteOmniToolItem.formatSpeed(this.miningSpeed);
                if (!text.equals(this.speedInput.getValue())) {
                    this.speedInput.setValue(text);
                }
            }
        } finally {
            syncingSpeed = false;
        }
    }

    private void onSpeedInputChanged(String rawText) {
        if (syncingSpeed || rawText == null || rawText.isEmpty() || ".".equals(rawText)) {
            return;
        }
        syncingSpeed = true;
        try {
            float parsed;
            try {
                parsed = Float.parseFloat(rawText);
            } catch (NumberFormatException e) {
                parsed = CosmiliteOmniToolData.DEFAULT_MINING_SPEED;
            }
            float clamped = Mth.clamp(parsed, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED);
            this.miningSpeed = clamped;
            if (parsed > CosmiliteOmniToolData.MAX_MINING_SPEED && this.speedInput != null) {
                this.speedInput.setValue(CosmiliteOmniToolItem.formatSpeed(clamped));
            }
            if (this.speedSlider != null) {
                this.speedSlider.syncFromSpeed(clamped);
            }
        } finally {
            syncingSpeed = false;
        }
    }

    private void onChainLimitSliderChanged(int newLimit) {
        if (syncingChainLimit) {
            return;
        }
        syncingChainLimit = true;
        try {
            this.chainLimit = Mth.clamp(newLimit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, CosmiliteOmniToolData.MAX_CHAIN_LIMIT);
            if (this.chainLimitInput != null) {
                String text = Integer.toString(this.chainLimit);
                if (!text.equals(this.chainLimitInput.getValue())) {
                    this.chainLimitInput.setValue(text);
                }
            }
        } finally {
            syncingChainLimit = false;
        }
    }

    private void onChainLimitInputChanged(String rawText) {
        if (syncingChainLimit || rawText == null || rawText.isEmpty()) {
            return;
        }
        syncingChainLimit = true;
        try {
            int parsed;
            try {
                parsed = Integer.parseInt(rawText);
            } catch (NumberFormatException e) {
                parsed = CosmiliteOmniToolData.MAX_CHAIN_LIMIT;
            }
            int clamped = Mth.clamp(parsed, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, CosmiliteOmniToolData.MAX_CHAIN_LIMIT);
            this.chainLimit = clamped;
            if (parsed > CosmiliteOmniToolData.MAX_CHAIN_LIMIT && this.chainLimitInput != null) {
                this.chainLimitInput.setValue(Integer.toString(clamped));
            }
            if (this.chainLimitSlider != null) {
                this.chainLimitSlider.syncFromLimit(clamped);
            }
        } finally {
            syncingChainLimit = false;
        }
    }

    private void confirmAndClose() {
        CosmiliteOmniToolData payloadData = new CosmiliteOmniToolData(
                this.pickaxe,
                this.axe,
                this.shovel,
                this.hoe,
                this.shears,
                this.brush,
                this.wrench,
                this.flintAndSteel,
                Mth.clamp(this.miningSpeed, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED),
                this.silkTouch,
                this.silkTouch ? 0 : Mth.clamp(this.fortuneLevel, 0, CosmiliteOmniToolData.MAX_FORTUNE_LEVEL),
                this.autoSmelt,
                this.chainEnabled,
                Mth.clamp(this.chainLimit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, CosmiliteOmniToolData.MAX_CHAIN_LIMIT),
                this.chainShape
        );
        PacketDistributor.sendToServer(new UpdateCosmiliteOmniToolConfigPayload(
                this.hand == InteractionHand.MAIN_HAND,
                payloadData
        ));
        onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && this.chainShapeButton != null
                && this.chainShapeButton.isMouseOver(mouseX, mouseY)) {
            cycleChainShape(false);
            this.chainShapeButton.playDownSound(this.minecraft.getSoundManager());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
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

        // Header divider
        graphics.fill(panelLeft + 12, panelTop + 25, panelLeft + PANEL_WIDTH - 12, panelTop + 26, 0x80D68BB5);

        // Vertical column divider
        int dividerX = panelLeft + 223;
        graphics.fill(dividerX, panelTop + 30, dividerX + 1, panelTop + PANEL_HEIGHT - 36, 0x60D68BB5);

        // Left column labels
        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.subtools_label"),
                panelLeft + 14,
                panelTop + 32,
                0xFFFFD6EC,
                false
        );

        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.priority_hint"),
                panelLeft + 14,
                panelTop + 132,
                0xFFA89EB0,
                false
        );

        graphics.fill(panelLeft + 12, panelTop + 146, dividerX - 6, panelTop + 147, 0x60D68BB5);

        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.enchant_mode_label"),
                panelLeft + 14,
                panelTop + 153,
                0xFFFFD6EC,
                false
        );

        // Right column labels
        int rightX = panelLeft + 232;
        graphics.drawString(
                this.font,
                Component.translatable(
                        "gui.sakuramemorial.cosmilite_omni_tool.speed_label",
                        CosmiliteOmniToolItem.formatSpeed(CosmiliteOmniToolData.MIN_MINING_SPEED),
                        CosmiliteOmniToolItem.formatSpeed(CosmiliteOmniToolData.MAX_MINING_SPEED)
                ),
                rightX,
                panelTop + 32,
                0xFFFFD6EC,
                false
        );

        graphics.fill(rightX, panelTop + 73, panelLeft + PANEL_WIDTH - 12, panelTop + 74, 0x60D68BB5);

        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_section_label"),
                rightX,
                panelTop + 81,
                0xFFFFD6EC,
                false
        );

        graphics.drawString(
                this.font,
                Component.translatable(
                        "gui.sakuramemorial.cosmilite_omni_tool.chain_limit_label",
                        CosmiliteOmniToolData.MIN_CHAIN_LIMIT,
                        CosmiliteOmniToolData.MAX_CHAIN_LIMIT
                ),
                rightX,
                panelTop + 153,
                0xFFFFD6EC,
                false
        );

        graphics.drawString(
                this.font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_ctrl_hint"),
                rightX,
                panelTop + 195,
                0xFFA89EB0,
                false
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private final class MiningSpeedSlider extends AbstractSliderButton {

        MiningSpeedSlider(int x, int y, int width, int height, float initialSpeed) {
            super(x, y, width, height, Component.empty(), speedToRatio(initialSpeed));
            updateMessage();
        }

        private static double speedToRatio(float speed) {
            float clamped = Mth.clamp(speed, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED);
            return (clamped - CosmiliteOmniToolData.MIN_MINING_SPEED)
                    / (double) (CosmiliteOmniToolData.MAX_MINING_SPEED - CosmiliteOmniToolData.MIN_MINING_SPEED);
        }

        private float ratioToSpeed() {
            double raw = CosmiliteOmniToolData.MIN_MINING_SPEED
                    + this.value * (CosmiliteOmniToolData.MAX_MINING_SPEED - CosmiliteOmniToolData.MIN_MINING_SPEED);
            float snapped = Math.round(raw * 2.0) / 2.0F;
            return Mth.clamp(snapped, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED);
        }

        void syncFromSpeed(float speed) {
            this.value = speedToRatio(speed);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable(
                    "gui.sakuramemorial.cosmilite_omni_tool.speed_value",
                    CosmiliteOmniToolItem.formatSpeed(ratioToSpeed())
            ));
        }

        @Override
        protected void applyValue() {
            onSpeedSliderChanged(ratioToSpeed());
        }
    }

    private final class FortuneLevelSlider extends AbstractSliderButton {

        FortuneLevelSlider(int x, int y, int width, int height, int initialLevel) {
            super(x, y, width, height, Component.empty(), levelToRatio(initialLevel));
            updateMessage();
        }

        private static double levelToRatio(int level) {
            int clamped = Mth.clamp(level, 0, CosmiliteOmniToolData.MAX_FORTUNE_LEVEL);
            return clamped / (double) CosmiliteOmniToolData.MAX_FORTUNE_LEVEL;
        }

        private int ratioToLevel() {
            return Mth.clamp((int) Math.round(this.value * CosmiliteOmniToolData.MAX_FORTUNE_LEVEL),
                    0, CosmiliteOmniToolData.MAX_FORTUNE_LEVEL);
        }

        void syncFromLevel(int level) {
            this.value = levelToRatio(level);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int level = ratioToLevel();
            if (level <= 0) {
                this.setMessage(Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.fortune_off"));
            } else {
                this.setMessage(Component.translatable(
                        "gui.sakuramemorial.cosmilite_omni_tool.fortune_level",
                        CosmiliteOmniToolItem.toRomanNumeral(level)
                ));
            }
        }

        @Override
        protected void applyValue() {
            onFortuneSliderChanged(ratioToLevel());
        }
    }

    private final class ChainLimitSlider extends AbstractSliderButton {

        ChainLimitSlider(int x, int y, int width, int height, int initialLimit) {
            super(x, y, width, height, Component.empty(), limitToRatio(initialLimit));
            updateMessage();
        }

        private static double limitToRatio(int limit) {
            int clamped = Mth.clamp(limit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, CosmiliteOmniToolData.MAX_CHAIN_LIMIT);
            return (clamped - CosmiliteOmniToolData.MIN_CHAIN_LIMIT)
                    / (double) (CosmiliteOmniToolData.MAX_CHAIN_LIMIT - CosmiliteOmniToolData.MIN_CHAIN_LIMIT);
        }

        private int ratioToLimit() {
            double raw = CosmiliteOmniToolData.MIN_CHAIN_LIMIT
                    + this.value * (CosmiliteOmniToolData.MAX_CHAIN_LIMIT - CosmiliteOmniToolData.MIN_CHAIN_LIMIT);
            return Mth.clamp((int) Math.round(raw), CosmiliteOmniToolData.MIN_CHAIN_LIMIT, CosmiliteOmniToolData.MAX_CHAIN_LIMIT);
        }

        void syncFromLimit(int limit) {
            this.value = limitToRatio(limit);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_value", ratioToLimit()));
        }

        @Override
        protected void applyValue() {
            onChainLimitSliderChanged(ratioToLimit());
        }
    }
}
