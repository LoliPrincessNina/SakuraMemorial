package com.sakurarina.sakuramemorial.client.screen;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.network.PatternUploadPayloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Adds Sakura Wonderland and Permafrost Pantheon one-click pattern upload buttons onto AE2's
 * {@link PatternEncodingTermScreen} (and {@code ae2wtlib}'s {@code WETScreen}, which extends it).
 * Buttons sit vertically below NEO ECO AE's upload button ({@code imageHeight - 173}) at
 * {@code -151} (Wonderland) and {@code -129} (Pantheon).
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class PatternEncodingTermUploadHook {

    private static final int BTN_SIZE = 18;
    private static final int WONDERLAND_Y_OFFSET = 151;
    private static final int PANTHEON_Y_OFFSET = 129;

    private static PatternEncodingTermScreen<?> trackedScreen;
    private static UploadTargetButton wonderlandButton;
    private static UploadTargetButton pantheonButton;

    private PatternEncodingTermUploadHook() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PatternEncodingTermScreen<?> screen)) {
            return;
        }
        PatternUploadPayloads.ClientUploadStatus.reset();
        PacketDistributor.sendToServer(PatternUploadPayloads.RequestUploadStatusPayload.INSTANCE);

        int bx = screen.getGuiLeft() + screen.getXSize();
        int baseY = screen.getGuiTop() + screen.getYSize();

        UploadTargetButton wlBtn = new UploadTargetButton(
                screen, bx, baseY - WONDERLAND_Y_OFFSET, WONDERLAND_Y_OFFSET, false,
                new ItemStack(ModBlocks.SAKURA_WONDERLAND_CORE.get()),
                "gui.sakuramemorial.encoding.upload_wonderland",
                "gui.sakuramemorial.encoding.upload_wonderland_no_unit"
        );
        UploadTargetButton ppBtn = new UploadTargetButton(
                screen, bx, baseY - PANTHEON_Y_OFFSET, PANTHEON_Y_OFFSET, true,
                new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()),
                "gui.sakuramemorial.encoding.upload_pantheon",
                "gui.sakuramemorial.encoding.upload_pantheon_no_unit"
        );
        trackedScreen = screen;
        wonderlandButton = wlBtn;
        pantheonButton = ppBtn;
        event.addListener(wlBtn);
        event.addListener(ppBtn);
    }

    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        // AbstractWidget.render() skips renderWidget() when visible == false,
        // so sync visibility, enabled state, position, and tooltip before rendering.
        if (event.getScreen() != trackedScreen || trackedScreen == null) {
            return;
        }
        if (wonderlandButton != null) {
            wonderlandButton.syncState();
        }
        if (pantheonButton != null) {
            pantheonButton.syncState();
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen() == trackedScreen) {
            trackedScreen = null;
            wonderlandButton = null;
            pantheonButton = null;
        }
    }

    private static final class UploadTargetButton extends AbstractButton {
        private final PatternEncodingTermScreen<?> screen;
        private final int yOffsetFromBottom;
        private final boolean isPantheon;
        private final ItemStack coreIcon;
        private final Component enabledTooltip;
        private final Component disabledTooltip;
        private Boolean lastTooltipState = null;

        UploadTargetButton(
                PatternEncodingTermScreen<?> screen,
                int x,
                int y,
                int yOffsetFromBottom,
                boolean isPantheon,
                ItemStack coreIcon,
                String enabledKey,
                String disabledKey
        ) {
            super(x, y, BTN_SIZE, BTN_SIZE, Component.translatable(enabledKey));
            this.screen = screen;
            this.yOffsetFromBottom = yOffsetFromBottom;
            this.isPantheon = isPantheon;
            this.coreIcon = coreIcon;
            this.enabledTooltip = Component.translatable(enabledKey);
            this.disabledTooltip = Component.translatable(disabledKey);
            this.visible = false;
            this.active = false;
        }

        private void syncState() {
            boolean present = isPantheon
                    ? PatternUploadPayloads.ClientUploadStatus.pantheonPresent
                    : PatternUploadPayloads.ClientUploadStatus.wonderlandPresent;
            boolean hasUpload = isPantheon
                    ? PatternUploadPayloads.ClientUploadStatus.pantheonHasUpload
                    : PatternUploadPayloads.ClientUploadStatus.wonderlandHasUpload;
            this.visible = present;
            this.active = present && hasUpload;
            setPosition(
                    screen.getGuiLeft() + screen.getXSize(),
                    screen.getGuiTop() + screen.getYSize() - yOffsetFromBottom
            );
            if (lastTooltipState == null || lastTooltipState != hasUpload) {
                lastTooltipState = hasUpload;
                setTooltip(Tooltip.create(hasUpload ? enabledTooltip : disabledTooltip));
            }
        }

        @Override
        public void onPress() {
            if (this.active) {
                PacketDistributor.sendToServer(new PatternUploadPayloads.UploadEncodedPatternPayload(isPantheon));
            }
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            syncState();
            if (!this.visible) {
                return;
            }
            int x = getX();
            int y = getY();
            boolean hovered = this.isHoveredOrFocused();

            // Clean AE2-style beveled square button
            int border = this.active ? (hovered ? 0xFFFFFFFF : 0xFF3E3E4A) : 0xFF55555C;
            int bg;
            if (!this.active) {
                bg = 0xFF7A7A80;
            } else if (hovered) {
                bg = isPantheon ? 0xFF9EC9EE : 0xFFF2B6CF;
            } else {
                bg = 0xFFC6C6CE;
            }
            int hi = this.active ? 0xFFF0F0F5 : 0xFF98989E;
            int sh = this.active ? 0xFF6B6B76 : 0xFF5A5A60;

            g.fill(x, y, x + BTN_SIZE, y + BTN_SIZE, border);
            g.fill(x + 1, y + 1, x + BTN_SIZE - 1, y + BTN_SIZE - 1, bg);
            g.fill(x + 1, y + 1, x + BTN_SIZE - 2, y + 2, hi);
            g.fill(x + 1, y + 1, x + 2, y + BTN_SIZE - 2, hi);
            g.fill(x + 2, y + BTN_SIZE - 2, x + BTN_SIZE - 1, y + BTN_SIZE - 1, sh);
            g.fill(x + BTN_SIZE - 2, y + 2, x + BTN_SIZE - 1, y + BTN_SIZE - 1, sh);

            // Render Core block icon slightly scaled inside top-left
            var pose = g.pose();
            pose.pushPose();
            pose.translate(x + 1.5F, y + 1.5F, 0.0F);
            pose.scale(0.875F, 0.875F, 1.0F);
            g.renderItem(coreIcon, 0, 0);
            pose.popPose();

            // Overlay crisp pixel upload arrow badge at bottom-right
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 260.0F);
            if (!this.active) {
                g.fill(x + 1, y + 1, x + BTN_SIZE - 1, y + BTN_SIZE - 1, 0x88383840);
            }
            int arrowOutline = this.active ? 0xFF1A1F2B : 0xFF424248;
            int arrowFill = this.active ? (isPantheon ? 0xFF8BE2FF : 0xFFFF9EC7) : 0xFFB0B0B8;
            int ax = x + 10;
            int ay = y + 10;
            // Subtle dark backing for high readability over 3D block icons
            g.fill(ax - 1, ay, ax + 6, ay + 6, 0xAA181820);
            // Arrow tip (y=ay..ay+2)
            g.fill(ax + 2, ay, ax + 3, ay + 1, arrowFill);
            g.fill(ax + 1, ay + 1, ax + 4, ay + 2, arrowFill);
            g.fill(ax, ay + 2, ax + 5, ay + 3, arrowFill);
            // Arrow stem (y=ay+3..ay+5)
            g.fill(ax + 1, ay + 3, ax + 2, ay + 5, arrowOutline);
            g.fill(ax + 2, ay + 3, ax + 3, ay + 5, arrowFill);
            g.fill(ax + 3, ay + 3, ax + 4, ay + 5, arrowOutline);
            // Base bar
            g.fill(ax, ay + 5, ax + 5, ay + 6, arrowFill);
            pose.popPose();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
