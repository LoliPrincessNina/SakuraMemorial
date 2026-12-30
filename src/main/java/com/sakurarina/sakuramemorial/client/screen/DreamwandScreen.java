package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.item.DreamwandAnimationMode;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.item.DreamwandData;
import com.sakurarina.sakuramemorial.item.DreamwandItem;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.network.UpdateDreamwandConfigPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

/**
 * Dedicated Sakura-Dream themed configuration GUI for {@link DreamwandItem} ({@code 316×264}).
 * Cleanly fits Build/Dismantle mode, all 5 multiblocks + NONE, 4-mode animation selector + speed
 * slider/input ({@code 20..1200 ticks}), and Preview Anchor card with zero overlap.
 */
public class DreamwandScreen extends Screen {

    private static final int PANEL_WIDTH = 316;
    private static final int PANEL_HEIGHT = 264;
    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.WONDERLAND;

    private final InteractionHand hand;
    private final boolean initialHasPreview;
    private final BlockPos initialPreviewPos;
    private final ItemStack headerIcon = new ItemStack(ModItems.DREAMWAND.get());

    private DreamwandBlueprint selectedBlueprint;
    private boolean dismantleMode;
    private boolean clearPreview;
    private DreamwandAnimationMode selectedAnimMode;
    private int selectedAnimTicks;

    private int panelLeft;
    private int panelTop;

    private Button buildModeBtn;
    private Button dismantleModeBtn;
    private Button[] bpButtons;
    private Button animModeBtn;
    private AnimDurationSlider animDurationSlider;
    private EditBox animTicksInput;
    private boolean syncingAnimControls = false;
    private Button clearPreviewBtn;
    private Button confirmBtn;
    private Button cancelBtn;

    public DreamwandScreen(InteractionHand hand, DreamwandData data) {
        super(Component.translatable("gui.sakuramemorial.dreamwand.title"));
        this.hand = hand;
        DreamwandData initial = data != null ? data : DreamwandData.DEFAULT;
        this.selectedBlueprint = initial.blueprint();
        this.dismantleMode = initial.dismantleMode();
        this.initialHasPreview = initial.hasBoundPreview();
        this.initialPreviewPos = initial.hasBoundPreview() ? initial.boundPos().get().pos() : null;
        this.clearPreview = false;
        this.selectedAnimMode = initial.animationMode();
        this.selectedAnimTicks = Mth.clamp(initial.animationTicks(),
                DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        int innerX = panelLeft + 14;
        int innerW = PANEL_WIDTH - 28;
        int halfW = (innerW - 6) / 2;

        // Card 1: Tool Mode (Build / Dismantle)
        this.buildModeBtn = Button.builder(Component.empty(), b -> {
            this.dismantleMode = false;
            refreshButtonLabels();
        }).bounds(innerX, panelTop + 38, halfW, 17).build();
        this.addRenderableWidget(this.buildModeBtn);

        this.dismantleModeBtn = Button.builder(Component.empty(), b -> {
            this.dismantleMode = true;
            refreshButtonLabels();
        }).bounds(innerX + halfW + 6, panelTop + 38, halfW, 17).build();
        this.addRenderableWidget(this.dismantleModeBtn);

        // Card 2: Blueprint selector (NONE full-width + 5 multiblocks in 2-col grid; odd last item full-width!)
        DreamwandBlueprint[] all = DreamwandBlueprint.values();
        this.bpButtons = new Button[all.length];

        this.bpButtons[0] = Button.builder(Component.empty(), b -> {
            this.selectedBlueprint = DreamwandBlueprint.NONE;
            this.clearPreview = true;
            refreshButtonLabels();
        }).bounds(innerX, panelTop + 74, innerW, 16).build();
        this.addRenderableWidget(this.bpButtons[0]);

        int multiblockCount = all.length - 1;
        for (int i = 1; i < all.length; i++) {
            final DreamwandBlueprint bp = all[i];
            int idx = i - 1;
            int col = idx % 2;
            int row = idx / 2;
            boolean lastOddFullWidth = (i == all.length - 1) && (multiblockCount % 2 == 1);
            int bx = lastOddFullWidth ? innerX : (innerX + col * (halfW + 6));
            int bw = lastOddFullWidth ? innerW : halfW;
            int by = panelTop + 92 + row * 18;
            this.bpButtons[i] = Button.builder(Component.empty(), b -> {
                this.selectedBlueprint = bp;
                refreshButtonLabels();
            }).bounds(bx, by, bw, 16).build();
            this.addRenderableWidget(this.bpButtons[i]);
        }

        // Card 3: Animation Mode (cycle button) + Speed Slider + Ticks EditBox (20..1200)
        this.animModeBtn = Button.builder(Component.empty(), b -> {
            this.selectedAnimMode = this.selectedAnimMode.next();
            refreshButtonLabels();
        }).bounds(innerX, panelTop + 169, 98, 18).build();
        this.addRenderableWidget(this.animModeBtn);

        this.animDurationSlider = new AnimDurationSlider(innerX + 102, panelTop + 169, 132, 18, selectedAnimTicks);
        this.addRenderableWidget(this.animDurationSlider);

        this.animTicksInput = new EditBox(
                this.font, innerX + 238, panelTop + 169, 50, 18,
                Component.translatable("gui.sakuramemorial.dreamwand.anim_ticks_label")
        );
        this.animTicksInput.setMaxLength(4);
        this.animTicksInput.setFilter(s -> s == null || s.isEmpty() || s.chars().allMatch(Character::isDigit));
        this.animTicksInput.setValue(Integer.toString(selectedAnimTicks));
        this.animTicksInput.setResponder(this::onAnimTicksInputChanged);
        this.addRenderableWidget(this.animTicksInput);

        // Card 4: Preview Anchor + Clear Preview button
        this.clearPreviewBtn = Button.builder(
                Component.translatable("gui.sakuramemorial.dreamwand.clear_preview"),
                b -> {
                    this.clearPreview = true;
                    refreshButtonLabels();
                }
        ).bounds(panelLeft + PANEL_WIDTH - 14 - 92, panelTop + 198, 92, 17).build();
        this.addRenderableWidget(this.clearPreviewBtn);

        // Footer: Confirm / Cancel
        int btnY = panelTop + 239;
        this.confirmBtn = Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.confirm"),
                b -> confirmAndClose()
        ).bounds(innerX, btnY, halfW, 19).build();
        this.addRenderableWidget(this.confirmBtn);

        this.cancelBtn = Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.cancel"),
                b -> onClose()
        ).bounds(innerX + halfW + 6, btnY, halfW, 19).build();
        this.addRenderableWidget(this.cancelBtn);

        refreshButtonLabels();
    }

    private void onAnimSliderChanged(int ticks) {
        if (syncingAnimControls) return;
        syncingAnimControls = true;
        try {
            this.selectedAnimTicks = Mth.clamp(ticks,
                    DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
            if (this.animTicksInput != null) {
                String text = Integer.toString(this.selectedAnimTicks);
                if (!text.equals(this.animTicksInput.getValue())) {
                    this.animTicksInput.setValue(text);
                }
            }
        } finally {
            syncingAnimControls = false;
        }
    }

    private void onAnimTicksInputChanged(String rawText) {
        if (syncingAnimControls) return;
        if (rawText == null || rawText.isEmpty()) {
            return;
        }
        try {
            int parsed = Integer.parseInt(rawText);
            int clamped = Mth.clamp(parsed, DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
            syncingAnimControls = true;
            try {
                this.selectedAnimTicks = clamped;
                if (this.animDurationSlider != null) {
                    this.animDurationSlider.syncFromTicks(clamped);
                }
            } finally {
                syncingAnimControls = false;
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void refreshButtonLabels() {
        Component buildLabel = Component.translatable("tooltip.sakuramemorial.dreamwand.tool_mode.build");
        Component dismantleLabel = Component.translatable("tooltip.sakuramemorial.dreamwand.tool_mode.dismantle");

        buildModeBtn.setMessage(Component.literal((!dismantleMode ? "▶ " : "") + buildLabel.getString())
                .withStyle(!dismantleMode ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        dismantleModeBtn.setMessage(Component.literal((dismantleMode ? "▶ " : "") + dismantleLabel.getString())
                .withStyle(dismantleMode ? ChatFormatting.GOLD : ChatFormatting.GRAY));

        DreamwandBlueprint[] all = DreamwandBlueprint.values();
        for (int i = 0; i < all.length; i++) {
            DreamwandBlueprint bp = all[i];
            boolean sel = (bp == selectedBlueprint);
            bpButtons[i].setMessage(Component.literal((sel ? "★ " : "") + bp.displayName().getString())
                    .withStyle(sel ? (bp == DreamwandBlueprint.NONE ? ChatFormatting.WHITE : ChatFormatting.AQUA)
                            : ChatFormatting.GRAY));
        }

        ChatFormatting animColor = switch (selectedAnimMode) {
            case INSTANT -> ChatFormatting.WHITE;
            case MINIMAL -> ChatFormatting.AQUA;
            case SAKURA_RING -> ChatFormatting.LIGHT_PURPLE;
            case STAR_STREAM -> ChatFormatting.GOLD;
        };
        animModeBtn.setMessage(selectedAnimMode.displayName().copy().withStyle(animColor));

        boolean timed = selectedAnimMode != DreamwandAnimationMode.INSTANT;
        animDurationSlider.active = timed;
        animTicksInput.setEditable(timed);
        animTicksInput.active = timed;

        clearPreviewBtn.active = initialHasPreview && !clearPreview;
    }

    private void confirmAndClose() {
        int finalTicks = Mth.clamp(this.selectedAnimTicks,
                DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
        PacketDistributor.sendToServer(new UpdateDreamwandConfigPayload(
                this.hand == InteractionHand.MAIN_HAND,
                this.selectedBlueprint.ordinal(),
                this.dismantleMode,
                this.clearPreview,
                this.selectedAnimMode.ordinal(),
                finalTicks
        ));
        onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && ModuleConfigScreen.isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/multiblocks/dreamwand.md");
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
                && (getFocused() == null || getFocused() == confirmBtn || getFocused() == animTicksInput)) {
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

        // Header with Dreamwand icon + title
        g.renderFakeItem(headerIcon, panelLeft + 10, panelTop + 5);
        g.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2 + 6, panelTop + 9, THEME.textDark());
        MultiblockGuiDraw.drawHeaderDivider(g, panelLeft, panelTop + 23, PANEL_WIDTH, THEME);

        // Card 1: Operation Mode
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 27, PANEL_WIDTH - 20, 32, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.dreamwand.mode_label").getString(),
                panelLeft + 15, panelTop + 30, 0.75f, 0xFFFFD6EC, true);

        // Card 2: Blueprint Selection (NONE + 5 multiblocks across 4 compact rows)
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 62, PANEL_WIDTH - 20, 90, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.dreamwand.blueprint_label").getString(),
                panelLeft + 15, panelTop + 65, 0.75f, 0xFFFFD6EC, true);

        // Card 3: Animation Mode & Speed (20..1200 ticks)
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 155, PANEL_WIDTH - 20, 36, THEME);
        MultiblockGuiDraw.drawScaled(g, font,
                Component.translatable("gui.sakuramemorial.dreamwand.anim_label").getString(),
                panelLeft + 15, panelTop + 158, 0.75f, 0xFFFFD6EC, true);

        // Card 4: Preview Anchor + Dismantle Hint
        MultiblockGuiDraw.drawScreenWell(g, panelLeft + 10, panelTop + 194, PANEL_WIDTH - 20, 40, THEME);
        Component previewInfo;
        int previewColor;
        if (initialHasPreview && !clearPreview && initialPreviewPos != null) {
            previewInfo = Component.translatable("gui.sakuramemorial.dreamwand.preview_locked_short",
                    initialPreviewPos.getX(), initialPreviewPos.getY(), initialPreviewPos.getZ());
            previewColor = 0xFF88EEFF;
        } else {
            previewInfo = Component.translatable("tooltip.sakuramemorial.dreamwand.preview_none");
            previewColor = 0xFFC2B4CC;
        }
        String clippedPreview = MultiblockGuiDraw.truncPx(font, previewInfo.getString(), Math.round(186 / 0.78f));
        MultiblockGuiDraw.drawScaled(g, font, clippedPreview, panelLeft + 15, panelTop + 201, 0.78f, previewColor, true);

        String hint = MultiblockGuiDraw.truncPx(font,
                Component.translatable("gui.sakuramemorial.dreamwand.dismantle_hint").getString(),
                Math.round((PANEL_WIDTH - 30) / 0.70f));
        MultiblockGuiDraw.drawScaled(g, font, hint, panelLeft + 15, panelTop + 221, 0.70f, 0xFFC9B6D1, false);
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

    private final class AnimDurationSlider extends AbstractSliderButton {

        AnimDurationSlider(int x, int y, int width, int height, int ticks) {
            super(x, y, width, height, Component.empty(), ticksToNormalized(ticks));
            updateMessage();
        }

        private static double ticksToNormalized(int ticks) {
            int clamped = Mth.clamp(ticks, DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
            return (clamped - DreamwandData.MIN_ANIMATION_TICKS)
                    / (double) (DreamwandData.MAX_ANIMATION_TICKS - DreamwandData.MIN_ANIMATION_TICKS);
        }

        private int normalizedToTicks() {
            int raw = (int) Math.round(DreamwandData.MIN_ANIMATION_TICKS
                    + this.value * (DreamwandData.MAX_ANIMATION_TICKS - DreamwandData.MIN_ANIMATION_TICKS));
            return Mth.clamp(raw, DreamwandData.MIN_ANIMATION_TICKS, DreamwandData.MAX_ANIMATION_TICKS);
        }

        void syncFromTicks(int ticks) {
            this.value = ticksToNormalized(ticks);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int t = normalizedToTicks();
            String secs = String.format(Locale.ROOT, "%.1f", t / 20.0);
            this.setMessage(Component.literal(t + "t (" + secs + "s)"));
        }

        @Override
        protected void applyValue() {
            DreamwandScreen.this.onAnimSliderChanged(normalizedToTicks());
        }
    }
}
