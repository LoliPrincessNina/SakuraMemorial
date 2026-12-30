package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.OmniToolChainShape;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jetbrains.annotations.Nullable;

/**
 * Renders a compact HUD badge to the right of the crosshair (inspired by Create's Engineer's Goggles)
 * displaying the active chain mining shape and block count whenever holding {@link CosmiliteOmniToolItem}
 * with chain mode enabled or while holding {@code Ctrl}.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class CosmiliteOmniToolHudOverlay {

    private static final ResourceLocation HUD_LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "cosmilite_omni_tool_chain_hud");

    private static boolean createReflectChecked = false;
    @Nullable
    private static Class<?> createGoggleInfoClass = null;
    @Nullable
    private static Class<?> createHoverInfoClass = null;

    private CosmiliteOmniToolHudOverlay() {
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, HUD_LAYER_ID, CosmiliteOmniToolHudOverlay::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof CosmiliteOmniToolItem)) {
            return;
        }

        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(held);
        boolean ctrlForced = Screen.hasControlDown();
        if (!data.chainEnabled() && !ctrlForced) {
            return;
        }

        OmniToolChainShape shape = data.chainShape();
        int previewCount = CosmiliteOmniToolPreviewRenderer.getLastRenderedTargetCount();
        int displayLimit = computeEffectiveDisplayLimit(shape, data.chainLimit());

        Component text;
        if (previewCount > 0) {
            text = Component.translatable(
                    ctrlForced && !data.chainEnabled()
                            ? "hud.sakuramemorial.cosmilite_omni_tool.chain_active_ctrl"
                            : "hud.sakuramemorial.cosmilite_omni_tool.chain_active",
                    shape.getDisplayName(),
                    previewCount,
                    displayLimit
            );
        } else {
            text = Component.translatable(
                    ctrlForced && !data.chainEnabled()
                            ? "hud.sakuramemorial.cosmilite_omni_tool.chain_idle_ctrl"
                            : "hud.sakuramemorial.cosmilite_omni_tool.chain_idle",
                    shape.getDisplayName(),
                    displayLimit
            );
        }

        Font font = mc.font;
        int textWidth = font.width(text);
        int padX = 6;
        int padY = 3;
        int boxW = textWidth + padX * 2;
        int boxH = font.lineHeight + padY * 2;

        // Anchor relative to center crosshair using ClientConfig offsets (Create Engineer's Goggles style)
        int x = graphics.guiWidth() / 2
                + com.sakurarina.sakuramemorial.config.SakuraClientConfig.getOmniToolHudOffsetX();
        int y = graphics.guiHeight() / 2 - boxH / 2
                + com.sakurarina.sakuramemorial.config.SakuraClientConfig.getOmniToolHudOffsetY();

        // Shift down slightly when looking at a Create goggles-capable block to avoid HUD overlap
        if (isLookingAtCreateGoggleTarget(mc)) {
            y += 28;
        }

        // Clamp BOTH X and Y strictly within screen bounds
        x = net.minecraft.util.Mth.clamp(x, 4, Math.max(4, graphics.guiWidth() - boxW - 4));
        y = net.minecraft.util.Mth.clamp(y, 4, Math.max(4, graphics.guiHeight() - boxH - 4));

        graphics.fill(x, y, x + boxW, y + boxH, 0xB81C1822);
        graphics.renderOutline(x, y, boxW, boxH, ctrlForced && !data.chainEnabled() ? 0xFF4DEEEA : 0xFFD68BB5);
        graphics.drawString(font, text, x + padX, y + padY + 1, 0xFFFFE6F4, true);
    }

    private static boolean isLookingAtCreateGoggleTarget(Minecraft mc) {
        if (!ModList.get().isLoaded("create")) {
            return false;
        }
        Level level = mc.level;
        HitResult hit = mc.hitResult;
        if (level == null || !(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(blockHit.getBlockPos());
        if (be == null) {
            return false;
        }
        if (!createReflectChecked) {
            createReflectChecked = true;
            createGoggleInfoClass = tryLoadClass("com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation");
            createHoverInfoClass = tryLoadClass("com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation");
        }
        return (createGoggleInfoClass != null && createGoggleInfoClass.isInstance(be))
                || (createHoverInfoClass != null && createHoverInfoClass.isInstance(be));
    }

    @Nullable
    private static Class<?> tryLoadClass(String name) {
        try {
            return Class.forName(name, false, CosmiliteOmniToolHudOverlay.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int computeEffectiveDisplayLimit(OmniToolChainShape shape, int configuredLimit) {
        int maxChain = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
        int clamped = net.minecraft.util.Mth.clamp(configuredLimit, CosmiliteOmniToolData.MIN_CHAIN_LIMIT, maxChain);
        return switch (shape) {
            case TUNNEL_1X2 -> Math.min(maxChain, Math.min(512, Math.max(1, (clamped + 1) / 2)) * 2);
            case TUNNEL_3X3 -> Math.min(maxChain, Math.min(100, Math.max(1, (clamped + 8) / 9)) * 9);
            case STAIRCASE_UP, STAIRCASE_DOWN -> Math.min(maxChain, Math.min(300, Math.max(1, (clamped + 2) / 3)) * 3);
            case HORIZONTAL_PLANE, VERTICAL_PLANE -> {
                int eff = Math.min(clamped, shape.getMaxBlocks());
                int w = Math.max(1, (int) Math.floor(Math.sqrt(eff)));
                int h = Math.max(1, eff / w);
                yield Math.min(maxChain, w * h);
            }
            case CUBE_9X9X9 -> Math.min(729, maxChain);
            case SHAPELESS -> clamped;
        };
    }
}
