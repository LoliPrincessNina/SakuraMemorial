package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.OmniToolChainShape;
import com.sakurarina.sakuramemorial.network.UpdateCosmiliteOmniToolConfigPayload;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Dedicated Cosmilite-Astral themed configuration GUI for {@link CosmiliteOmniToolItem} ({@code 476×280}).
 * Uses structured card wells for Sub-Tools, a dedicated wrapped Priority Order banner (zero button overlap!),
 * Built-in Enchantment Mode, Mining Speed, and Chain Mining shape &amp; limit.
 */
public class CosmiliteOmniToolScreen extends Screen {

    private static final int PANEL_WIDTH = 476;
    private static final int PANEL_HEIGHT = 342;
    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.ASTRAL;

    private final InteractionHand hand;
    private final ItemStack headerIcon = new ItemStack(ModItems.COSMILITE_OMNI_TOOL.get());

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
    private boolean builderMode;
    private boolean angelCore;
    private boolean cancelFlightInertia;
    private boolean phaseMode;
    private boolean lockFlight;
    private int lightningMode;

    private int panelLeft;
    private int panelTop;

    private MiningSpeedSlider speedSlider;
    private EditBox speedInput;
    private Button silkTouchButton;
    private FortuneLevelSlider fortuneSlider;
    private Button chainShapeButton;
    private Button rightClickModeButton;
    private Button lightningModeButton;
    private ChainLimitSlider chainLimitSlider;
    private EditBox chainLimitInput;
    private Button confirmBtn;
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
        this.chainLimit = Mth.clamp(initial.chainLimit(), CosmiliteOmniToolData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
        this.chainShape = initial.chainShape();
        this.builderMode = initial.builderMode();
        this.angelCore = initial.angelCore();
        this.cancelFlightInertia = initial.cancelFlightInertia();
        this.phaseMode = initial.phaseMode();
        this.lockFlight = initial.lockFlight();
        this.lightningMode = CosmiliteOmniToolItem.getEffectiveLightningMode(initial);
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        // ==================== Left Column Card 1: 8 Sub-Tool Toggles ====================
        int leftCol1X = panelLeft + 16;
        int leftCol2X = panelLeft + 124;
        int rowStartY = panelTop + 44;
        int rowStep = 20;

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.pickaxe"), this.font
                ).pos(leftCol1X, rowStartY).selected(pickaxe)
                .onValueChange((box, selected) -> this.pickaxe = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.axe"), this.font
                ).pos(leftCol1X, rowStartY + rowStep).selected(axe)
                .onValueChange((box, selected) -> this.axe = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.shovel"), this.font
                ).pos(leftCol1X, rowStartY + rowStep * 2).selected(shovel)
                .onValueChange((box, selected) -> this.shovel = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.hoe"), this.font
                ).pos(leftCol1X, rowStartY + rowStep * 3).selected(hoe)
                .onValueChange((box, selected) -> this.hoe = selected).build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.shears"), this.font
                ).pos(leftCol2X, rowStartY).selected(shears)
                .onValueChange((box, selected) -> this.shears = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.brush"), this.font
                ).pos(leftCol2X, rowStartY + rowStep).selected(brush)
                .onValueChange((box, selected) -> this.brush = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.wrench"), this.font
                ).pos(leftCol2X, rowStartY + rowStep * 2).selected(wrench)
                .onValueChange((box, selected) -> this.wrench = selected).build());
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.flint_and_steel"), this.font
                ).pos(leftCol2X, rowStartY + rowStep * 3).selected(flintAndSteel)
                .onValueChange((box, selected) -> this.flintAndSteel = selected).build());

        // ==================== Left Column Card 2: Built-in Enchantment Mode ====================
        int enchantY = panelTop + 190;
        this.silkTouchButton = Button.builder(
                buildSilkTouchLabel(),
                b -> toggleSilkTouch()
        ).bounds(leftCol1X, enchantY, 96, 19).build();
        this.addRenderableWidget(this.silkTouchButton);

        this.fortuneSlider = new FortuneLevelSlider(leftCol1X + 100, enchantY, 112, 19, this.fortuneLevel);
        this.addRenderableWidget(this.fortuneSlider);

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.toggle.auto_smelt"), this.font
                ).pos(leftCol1X, panelTop + 214).selected(autoSmelt)
                .onValueChange((box, selected) -> this.autoSmelt = selected).build());

        // ==================== Right Column Card 1: Mining Speed ====================
        int rightX = panelLeft + 248;
        int speedY = panelTop + 46;
        this.speedSlider = new MiningSpeedSlider(rightX, speedY, 152, 20, miningSpeed);
        this.addRenderableWidget(this.speedSlider);

        this.speedInput = new EditBox(
                this.font, rightX + 156, speedY, 56, 20,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.speed")
        );
        this.speedInput.setMaxLength(16);
        this.speedInput.setFilter(SakuraNumberParser::isNumericExprFilter);
        this.speedInput.setValue(CosmiliteOmniToolItem.formatSpeed(miningSpeed));
        this.speedInput.setResponder(this::onSpeedInputChanged);
        this.addRenderableWidget(this.speedInput);

        // ==================== Right Column Card 2: Chain Mining ====================
        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_toggle"), this.font
                ).pos(rightX, panelTop + 102).selected(chainEnabled)
                .onValueChange((box, selected) -> this.chainEnabled = selected).build());

        this.chainShapeButton = Button.builder(
                buildChainShapeLabel(),
                b -> cycleChainShape(!Screen.hasShiftDown())
        ).bounds(rightX, panelTop + 126, 212, 20).build();
        this.addRenderableWidget(this.chainShapeButton);

        int chainLimitY = panelTop + 168;
        this.chainLimitSlider = new ChainLimitSlider(rightX, chainLimitY, 152, 20, chainLimit);
        this.addRenderableWidget(this.chainLimitSlider);

        this.chainLimitInput = new EditBox(
                this.font, rightX + 156, chainLimitY, 56, 20,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_limit")
        );
        this.chainLimitInput.setMaxLength(16);
        this.chainLimitInput.setFilter(SakuraNumberParser::isNumericExprFilter);
        this.chainLimitInput.setValue(Integer.toString(chainLimit));
        this.chainLimitInput.setResponder(this::onChainLimitInputChanged);
        this.addRenderableWidget(this.chainLimitInput);

        // ==================== Bottom Extra Card: Right-Click Mode, Angel Core, Lightning, Flight Inertia, Phase, Lock Flight ====================
        int extraRow1Y = panelTop + 260;
        int extraRow2Y = panelTop + 284;
        this.rightClickModeButton = Button.builder(
                buildRightClickModeLabel(),
                b -> {
                    this.builderMode = !this.builderMode;
                    b.setMessage(buildRightClickModeLabel());
                }
        ).bounds(panelLeft + 16, extraRow1Y, 178, 20).build();
        this.addRenderableWidget(this.rightClickModeButton);

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.angel_core"), this.font
                ).pos(panelLeft + 202, extraRow1Y + 1).selected(angelCore)
                .onValueChange((box, selected) -> this.angelCore = selected).build());

        this.lightningModeButton = Button.builder(
                buildLightningModeLabel(),
                b -> cycleLightningMode(!Screen.hasShiftDown())
        ).bounds(panelLeft + 300, extraRow1Y, 160, 20).build();
        this.addRenderableWidget(this.lightningModeButton);

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.cancel_flight_inertia"), this.font
                ).pos(panelLeft + 16, extraRow2Y).selected(cancelFlightInertia)
                .onValueChange((box, selected) -> this.cancelFlightInertia = selected).build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.phase_mode"), this.font
                ).pos(panelLeft + 168, extraRow2Y).selected(phaseMode)
                .onValueChange((box, selected) -> this.phaseMode = selected).build());

        this.addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.lock_flight"), this.font
                ).pos(panelLeft + 320, extraRow2Y).selected(lockFlight)
                .onValueChange((box, selected) -> this.lockFlight = selected).build());

        // ==================== Bottom Footer: Confirm & Cancel ====================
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

    private Component buildRightClickModeLabel() {
        return Component.translatable(this.builderMode
                ? "gui.sakuramemorial.cosmilite_omni_tool.right_click.builder"
                : "gui.sakuramemorial.cosmilite_omni_tool.right_click.blink");
    }

    private Component buildLightningModeLabel() {
        return switch (this.lightningMode) {
            case CosmiliteOmniToolData.LIGHTNING_NORMAL ->
                    Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.lightning.normal");
            case CosmiliteOmniToolData.LIGHTNING_NATURAL ->
                    Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.lightning.natural");
            default -> Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.lightning.off");
        };
    }

    private void cycleLightningMode(boolean forward) {
        int count = net.neoforged.fml.ModList.get().isLoaded("ae2lt") ? 3 : 2;
        this.lightningMode = (this.lightningMode + (forward ? 1 : count - 1)) % count;
        if (this.lightningModeButton != null) {
            this.lightningModeButton.setMessage(buildLightningModeLabel());
        }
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

    private void onSpeedSliderChanged(float newSpeed) {
        if (syncingSpeed) return;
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
        if (syncingSpeed) return;
        if (rawText == null || rawText.isEmpty() || ".".equals(rawText)) {
            syncingSpeed = true;
            try {
                this.miningSpeed = CosmiliteOmniToolData.MIN_MINING_SPEED;
                if (this.speedSlider != null) this.speedSlider.syncFromSpeed(this.miningSpeed);
            } finally {
                syncingSpeed = false;
            }
            return;
        }
        var parsedOpt = SakuraNumberParser.parseBigDecimal(rawText);
        if (parsedOpt.isEmpty()) return;
        syncingSpeed = true;
        try {
            float clamped = SakuraNumberParser.parseFloatClamped(
                    rawText, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED, this.miningSpeed);
            this.miningSpeed = clamped;
            if (this.speedSlider != null) {
                this.speedSlider.syncFromSpeed(clamped);
            }
        } finally {
            syncingSpeed = false;
        }
    }

    private void onChainLimitSliderChanged(int newLimit) {
        if (syncingChainLimit) return;
        syncingChainLimit = true;
        try {
            int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            this.chainLimit = Mth.clamp(newLimit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, maxLimit);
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
        if (syncingChainLimit) return;
        if (rawText == null || rawText.isEmpty()) {
            syncingChainLimit = true;
            try {
                this.chainLimit = CosmiliteOmniToolData.MIN_CHAIN_LIMIT;
                if (this.chainLimitSlider != null) this.chainLimitSlider.syncFromLimit(this.chainLimit);
            } finally {
                syncingChainLimit = false;
            }
            return;
        }
        var parsedOpt = SakuraNumberParser.parseLong(rawText, false);
        if (parsedOpt.isEmpty()) return;
        syncingChainLimit = true;
        try {
            int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            int clamped = (int) Math.max(CosmiliteOmniToolData.MIN_CHAIN_LIMIT, Math.min(maxLimit, parsedOpt.getAsLong()));
            this.chainLimit = clamped;
            if (this.chainLimitSlider != null) {
                this.chainLimitSlider.syncFromLimit(clamped);
            }
        } finally {
            syncingChainLimit = false;
        }
    }

    private void confirmAndClose() {
        int maxLimit = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
        CosmiliteOmniToolData payloadData = new CosmiliteOmniToolData(
                this.pickaxe, this.axe, this.shovel, this.hoe,
                this.shears, this.brush, this.wrench, this.flintAndSteel,
                Mth.clamp(this.miningSpeed, CosmiliteOmniToolData.MIN_MINING_SPEED, CosmiliteOmniToolData.MAX_MINING_SPEED),
                this.silkTouch,
                this.silkTouch ? 0 : Mth.clamp(this.fortuneLevel, 0, CosmiliteOmniToolData.MAX_FORTUNE_LEVEL),
                this.autoSmelt,
                this.chainEnabled,
                Mth.clamp(this.chainLimit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, maxLimit),
                this.chainShape,
                this.builderMode,
                this.angelCore,
                this.cancelFlightInertia,
                this.phaseMode,
                this.lockFlight,
                this.lightningMode
        );
        PacketDistributor.sendToServer(new UpdateCosmiliteOmniToolConfigPayload(
                this.hand == InteractionHand.MAIN_HAND, payloadData
        ));
        onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && ModuleConfigScreen.isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/tools/cosmilite_omni_tool.md");
            }
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && this.chainShapeButton != null
                && this.chainShapeButton.isMouseOver(mouseX, mouseY)) {
            cycleChainShape(false);
            this.chainShapeButton.playDownSound(this.minecraft.getSoundManager());
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && this.lightningModeButton != null
                && this.lightningModeButton.isMouseOver(mouseX, mouseY)) {
            cycleLightningMode(false);
            this.lightningModeButton.playDownSound(this.minecraft.getSoundManager());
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
                && (getFocused() == null || getFocused() == confirmBtn
                    || getFocused() == speedInput || getFocused() == chainLimitInput)) {
            confirmAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        // Bespoke Cosmilite-Astral beveled panel + GuideME help wing
        MultiblockGuiDraw.drawThemedPanel(g, panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, THEME);
        ModuleConfigScreen.drawThemedToolHelpWing(g, panelLeft, panelTop, mouseX, mouseY, THEME);

        // Header icon + title + filigree divider
        g.renderFakeItem(headerIcon, panelLeft + 10, panelTop + 6);
        g.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2 + 6, panelTop + 10, THEME.textDark());
        MultiblockGuiDraw.drawHeaderDivider(g, panelLeft, panelTop + 25, PANEL_WIDTH, THEME);

        // ---- Left Column Card 1: Sub-Tools + Dedicated Wrapped Priority Banner ----
        int leftCardX = panelLeft + 10;
        int leftCardW = 224;
        MultiblockGuiDraw.drawScreenWell(g, leftCardX, panelTop + 30, leftCardW, 138, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.subtools_label").getString(),
                leftCardX + 6, panelTop + 34, 0.80f, 0xFFF5DE9A, true);

        // Dedicated Priority sub-box inside Left Card 1 (multi-line wrapped cleanly, ZERO button overlap!)
        int prioBoxY = panelTop + 126;
        g.fill(leftCardX + 5, prioBoxY, leftCardX + leftCardW - 5, prioBoxY + 37, 0xFF3E2D5A);
        g.fill(leftCardX + 6, prioBoxY + 1, leftCardX + leftCardW - 6, prioBoxY + 36, 0xFF1D152E);
        g.fill(leftCardX + 6, prioBoxY + 1, leftCardX + 8, prioBoxY + 36, THEME.cornerMain());
        Component prioComp = Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.priority_hint");
        float prioScale = 0.72f;
        int maxWrapPx = Math.round((leftCardW - 20) / prioScale);
        List<FormattedCharSequence> prioLines = font.split(prioComp, maxWrapPx);
        g.pose().pushPose();
        g.pose().scale(prioScale, prioScale, 1.0f);
        for (int i = 0; i < Math.min(3, prioLines.size()); i++) {
            g.drawString(font, prioLines.get(i),
                    Math.round((leftCardX + 12) / prioScale),
                    Math.round((prioBoxY + 4 + i * 10) / prioScale),
                    0xFFD8CBE8, false);
        }
        g.pose().popPose();

        // ---- Left Column Card 2: Built-in Enchantment Mode ----
        MultiblockGuiDraw.drawScreenWell(g, leftCardX, panelTop + 172, leftCardW, 68, THEME);
        String enchTitle = MultiblockGuiDraw.truncPx(font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.enchant_mode_label").getString(),
                Math.round((leftCardW - 12) / 0.78f));
        MultiblockGuiDraw.drawScaled(g, font, enchTitle, leftCardX + 6, panelTop + 177, 0.78f, 0xFFF5DE9A, true);

        // ---- Right Column Card 1: Mining Speed ----
        int rightCardX = panelLeft + 242;
        int rightCardW = PANEL_WIDTH - 252;
        MultiblockGuiDraw.drawScreenWell(g, rightCardX, panelTop + 30, rightCardW, 44, THEME);
        String speedTitle = MultiblockGuiDraw.truncPx(font,
                Component.translatable(
                        "gui.sakuramemorial.cosmilite_omni_tool.speed_label",
                        CosmiliteOmniToolItem.formatSpeed(CosmiliteOmniToolData.MIN_MINING_SPEED),
                        CosmiliteOmniToolItem.formatSpeed(CosmiliteOmniToolData.MAX_MINING_SPEED)
                ).getString(),
                Math.round((rightCardW - 12) / 0.78f));
        MultiblockGuiDraw.drawScaled(g, font, speedTitle, rightCardX + 6, panelTop + 34, 0.78f, 0xFF8CE8FF, true);

        // ---- Right Column Card 2: Chain Mining ----
        MultiblockGuiDraw.drawScreenWell(g, rightCardX, panelTop + 80, rightCardW, 160, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_section_label").getString(),
                rightCardX + 6, panelTop + 85, 0.80f, 0xFF8CE8FF, true);

        // ---- Bottom Full-Width Card: Extra Abilities ----
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 244, PANEL_WIDTH - 20, 64, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.extra_section_label").getString(),
                panelLeft + 16, panelTop + 248, 0.78f, 0xFFF5DE9A, true);

        String limitTitle = MultiblockGuiDraw.truncPx(font,
                Component.translatable(
                        "gui.sakuramemorial.cosmilite_omni_tool.chain_limit_label",
                        CosmiliteOmniToolData.MIN_CHAIN_LIMIT,
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit()
                ).getString(),
                Math.round((rightCardW - 12) / 0.78f));
        MultiblockGuiDraw.drawScaled(g, font, limitTitle, rightCardX + 6, panelTop + 155, 0.78f, 0xFFE6D6FA, true);

        // Wrapped Ctrl hint inside Card 2
        Component ctrlComp = Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_ctrl_hint");
        List<FormattedCharSequence> ctrlLines = font.split(ctrlComp, Math.round((rightCardW - 14) / 0.74f));
        g.pose().pushPose();
        g.pose().scale(0.74f, 0.74f, 1.0f);
        for (int i = 0; i < Math.min(3, ctrlLines.size()); i++) {
            g.drawString(font, ctrlLines.get(i),
                    Math.round((rightCardX + 7) / 0.74f),
                    Math.round((panelTop + 196 + i * 10) / 0.74f),
                    0xFFB9A8CC, false);
        }
        g.pose().popPose();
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
            int min = CosmiliteOmniToolData.MIN_CHAIN_LIMIT;
            int max = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
            if (max <= min) return 0.0;
            int clamped = Mth.clamp(limit, min, max);
            return (clamped - min) / (double) (max - min);
        }

        private int ratioToLimit() {
            int min = CosmiliteOmniToolData.MIN_CHAIN_LIMIT;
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
            this.setMessage(Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_value", ratioToLimit()));
        }

        @Override
        protected void applyValue() {
            onChainLimitSliderChanged(ratioToLimit());
        }
    }
}
