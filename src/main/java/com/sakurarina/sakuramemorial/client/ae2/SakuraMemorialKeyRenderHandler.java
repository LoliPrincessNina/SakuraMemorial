package com.sakurarina.sakuramemorial.client.ae2;

import appeng.api.client.AEKeyRenderHandler;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Client-side AE2 render handler for {@link SakuraMemorialKey} in GUIs and on block faces
 * (e.g. Storage Monitors, Terminals, Filter Slots, Pattern Encoders).
 */
public final class SakuraMemorialKeyRenderHandler implements AEKeyRenderHandler<SakuraMemorialKey> {

    public static final SakuraMemorialKeyRenderHandler INSTANCE = new SakuraMemorialKeyRenderHandler();

    private SakuraMemorialKeyRenderHandler() {
    }

    private static TextureAtlasSprite spriteFor(SakuraMemorialKey key) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(key.aspect().spriteId());
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphics guiGraphics, int x, int y, SakuraMemorialKey stack) {
        TextureAtlasSprite sprite = spriteFor(stack);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(x, y, 0, 16, 16, sprite);
        RenderSystem.disableBlend();
    }

    @Override
    public void drawOnBlockFace(
            PoseStack poseStack,
            MultiBufferSource buffers,
            SakuraMemorialKey what,
            float scale,
            int combinedLight,
            Level level
    ) {
        TextureAtlasSprite sprite = spriteFor(what);
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.01F);

        VertexConsumer consumer = buffers.getBuffer(RenderType.translucent());
        Matrix4f matrix = poseStack.last().pose();
        float half = scale * 0.5F;

        consumer.addVertex(matrix, -half, half, 0.0F)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU0(), sprite.getV0())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, -half, -half, 0.0F)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU0(), sprite.getV1())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, half, -half, 0.0F)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU1(), sprite.getV1())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, half, half, 0.0F)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU1(), sprite.getV0())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0.0F, 0.0F, 1.0F);

        poseStack.popPose();
    }

    @Override
    public Component getDisplayName(SakuraMemorialKey stack) {
        return stack.getDisplayName();
    }

    @Override
    public List<Component> getTooltip(SakuraMemorialKey stack) {
        List<Component> lines = new java.util.ArrayList<>();
        lines.add(stack.getDisplayName());
        var font = Minecraft.getInstance().font;
        Component desc = Component.translatable(stack.aspect().tooltipKey()).withStyle(ChatFormatting.GRAY);
        for (var seq : font.split(desc, 190)) {
            StringBuilder sb = new StringBuilder();
            seq.accept((i, style, cp) -> {
                sb.appendCodePoint(cp);
                return true;
            });
            lines.add(Component.literal(sb.toString()).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
