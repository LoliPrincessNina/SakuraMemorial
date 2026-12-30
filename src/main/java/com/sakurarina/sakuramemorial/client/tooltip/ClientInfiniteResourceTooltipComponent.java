package com.sakurarina.sakuramemorial.client.tooltip;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.item.tooltip.InfiniteResourceTooltipComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Client renderer for {@link InfiniteResourceTooltipComponent}, drawing AEKey icons in rows
 * using AE2's standard {@link AEKeyRendering#drawInGui} helper.
 */
public class ClientInfiniteResourceTooltipComponent implements ClientTooltipComponent {

    private static final int SLOT_SIZE = 17;
    private static final int ELLIPSIS_WIDTH = 10;

    private final List<AEKey> keys;
    private final int columns;
    private final boolean hasMore;

    public ClientInfiniteResourceTooltipComponent(InfiniteResourceTooltipComponent component) {
        this.keys = component.keys();
        this.columns = Math.max(1, component.columns());
        this.hasMore = component.hasMore();
    }

    @Override
    public int getHeight() {
        if (keys.isEmpty()) {
            return 0;
        }
        int rows = (keys.size() + columns - 1) / columns;
        return rows * SLOT_SIZE + 2;
    }

    @Override
    public int getWidth(Font font) {
        if (keys.isEmpty()) {
            return 0;
        }
        int colsUsed = Math.min(keys.size(), columns);
        return colsUsed * SLOT_SIZE + (hasMore ? ELLIPSIS_WIDTH : 0);
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        if (keys.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < keys.size(); i++) {
            int col = i % columns;
            int row = i / columns;
            AEKeyRendering.drawInGui(mc, guiGraphics, x + col * SLOT_SIZE, y + row * SLOT_SIZE, keys.get(i));
        }
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        if (!hasMore || keys.isEmpty()) {
            return;
        }
        int colsUsed = Math.min(keys.size(), columns);
        font.drawInBatch("…", x + colsUsed * SLOT_SIZE + 2, y + 4, 0xAAAAAA, false,
                matrix, bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
    }
}
