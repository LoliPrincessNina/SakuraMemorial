package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.block.entity.AstralPedestalBlockEntity;
import com.sakurarina.sakuramemorial.compat.mekanism.AstralPedestalMekanismCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.Nullable;

/**
 * Custom BlockEntityRenderer for {@link AstralPedestalBlockEntity} following strict 3-tier priority:
 * <ol>
 *   <li><b>Fluid Container</b> ({@link Capabilities.FluidHandler#ITEM}): hides container item and renders
 *       a floating 0.45-block glowing fluid micro-cube tinted with the contained fluid's texture & color.</li>
 *   <li><b>Mekanism Chemical Container</b> (soft-compat via {@link AstralPedestalMekanismCompat} when
 *       {@code mekanism} is loaded): hides tank item and renders a floating 0.45-block glowing chemical
 *       micro-cube using {@code chemical.getIcon()} and {@code chemical.getTint()}.</li>
 *   <li><b>Regular Item / Empty Container</b>: renders floating item above the tray, respecting the
 *       pedestal's sneak-toggled rotation state.</li>
 * </ol>
 */
public class AstralPedestalRenderer implements BlockEntityRenderer<AstralPedestalBlockEntity> {

    /** Half-extent of a 0.45-block miniature cube (0.45 / 2 = 0.225). */
    private static final float CUBE_HALF = 0.225F;
    private static final float DISPLAY_BASE_Y = 1.24F;

    private final ItemRenderer itemRenderer;

    public AstralPedestalRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            AstralPedestalBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack stack = be.getDisplayedItem();
        if (stack.isEmpty()) {
            return;
        }
        Level level = be.getLevel();
        double timeTicks = (level != null ? level.getGameTime() : 0L) + partialTick;
        float angle = be.updateAndGetClientAngle(timeTicks);
        float bob = be.getClientBobOffset();

        // Weapons & tools with internal fluid tanks (e.g. Cryo Saber holding Glacial Aether)
        // must render as their actual item model instead of a fluid micro-cube.
        boolean suppressContainerCube = stack.getItem() instanceof com.sakurarina.sakuramemorial.item.CryoSaberItem
                || stack.getItem() instanceof net.minecraft.world.item.TieredItem;

        // Priority 1: Non-empty Fluid Container
        FluidVisual fluidVisual = suppressContainerCube ? null : resolveContainedFluid(stack);
        if (fluidVisual != null) {
            renderGlowingMicroCube(poseStack, bufferSource, fluidVisual.sprite(), fluidVisual.argbColor(), angle, bob);
            return;
        }

        // Priority 2: Non-empty Mekanism Chemical Container (soft-compat)
        if (!suppressContainerCube && ModList.get().isLoaded("mekanism")) {
            AstralPedestalMekanismCompat.ChemicalVisual chemVisual =
                    AstralPedestalMekanismCompat.resolveContainedChemical(stack);
            if (chemVisual != null) {
                TextureAtlasSprite sprite = Minecraft.getInstance()
                        .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(chemVisual.icon());
                int argb = FastColor.ARGB32.opaque(chemVisual.tint());
                renderGlowingMicroCube(poseStack, bufferSource, sprite, argb, angle, bob);
                return;
            }
        }

        // Priority 3: Standard Item / Empty Container
        poseStack.pushPose();
        poseStack.translate(0.5D, DISPLAY_BASE_Y + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));

        BakedModel bakedModel = itemRenderer.getModel(stack, level, null, 0);
        float scale = bakedModel.isGui3d() ? 0.90F : 0.56F;
        poseStack.scale(scale, scale, scale);

        int lightAbove = level != null
                ? LevelRenderer.getLightColor(level, be.getBlockPos().above())
                : packedLight;
        int effectiveLight = LightTexture.pack(
                Math.max(LightTexture.block(lightAbove), 13),
                LightTexture.sky(lightAbove)
        );

        itemRenderer.render(
                stack,
                ItemDisplayContext.FIXED,
                false,
                poseStack,
                bufferSource,
                effectiveLight,
                OverlayTexture.NO_OVERLAY,
                bakedModel
        );
        poseStack.popPose();
    }

    private record FluidVisual(TextureAtlasSprite sprite, int argbColor) {
    }

    @Nullable
    private static FluidVisual resolveContainedFluid(ItemStack stack) {
        ItemStack single = stack.copyWithCount(1);

        // 1. Standard NeoForge FluidUtil lookup (covers tanks, cells, and capability-backed containers)
        FluidStack fluid = FluidUtil.getFluidContained(single).orElse(FluidStack.EMPTY);

        // 2. Multi-tank fallback (in case tank 0 is empty while another tank holds fluid)
        if (fluid.isEmpty()) {
            IFluidHandlerItem handler = single.getCapability(Capabilities.FluidHandler.ITEM);
            if (handler != null) {
                int tanks = handler.getTanks();
                for (int i = 0; i < tanks; i++) {
                    FluidStack candidate = handler.getFluidInTank(i);
                    if (!candidate.isEmpty()) {
                        fluid = candidate;
                        break;
                    }
                }
            }
        }

        // 3. Client-side BucketItem fallback (covers vanilla & custom BucketItem subclasses without explicit item caps)
        if (fluid.isEmpty() && single.getItem() instanceof BucketItem bucket && bucket.content != Fluids.EMPTY) {
            fluid = new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
        }

        if (fluid.isEmpty()) {
            return null;
        }

        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation tex = ext.getStillTexture(fluid);
        if (tex == null) {
            tex = ext.getStillTexture();
        }
        if (tex == null) {
            return null;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(tex);
        int tint = ext.getTintColor(fluid);
        if ((tint >>> 24) == 0) {
            tint = FastColor.ARGB32.opaque(tint);
        }
        return new FluidVisual(sprite, tint);
    }

    private static void renderGlowingMicroCube(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite sprite,
            int argbColor,
            float angleDeg,
            float bobOffset
    ) {
        int a = FastColor.ARGB32.alpha(argbColor);
        if (a <= 0) {
            a = 255;
        }
        int r = FastColor.ARGB32.red(argbColor);
        int g = FastColor.ARGB32.green(argbColor);
        int b = FastColor.ARGB32.blue(argbColor);

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        float h = CUBE_HALF;

        poseStack.pushPose();
        poseStack.translate(0.5D, DISPLAY_BASE_Y + bobOffset, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(angleDeg));

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = bufferSource.getBuffer(Sheets.translucentCullBlockSheet());
        int fullBright = LightTexture.FULL_BRIGHT;

        // UP (+Y)
        putCubeVertex(vc, pose, -h,  h, -h, r, g, b, a, u0, v0, fullBright,  0,  1,  0);
        putCubeVertex(vc, pose, -h,  h,  h, r, g, b, a, u0, v1, fullBright,  0,  1,  0);
        putCubeVertex(vc, pose,  h,  h,  h, r, g, b, a, u1, v1, fullBright,  0,  1,  0);
        putCubeVertex(vc, pose,  h,  h, -h, r, g, b, a, u1, v0, fullBright,  0,  1,  0);

        // DOWN (-Y)
        putCubeVertex(vc, pose, -h, -h,  h, r, g, b, a, u0, v0, fullBright,  0, -1,  0);
        putCubeVertex(vc, pose, -h, -h, -h, r, g, b, a, u0, v1, fullBright,  0, -1,  0);
        putCubeVertex(vc, pose,  h, -h, -h, r, g, b, a, u1, v1, fullBright,  0, -1,  0);
        putCubeVertex(vc, pose,  h, -h,  h, r, g, b, a, u1, v0, fullBright,  0, -1,  0);

        // NORTH (-Z)
        putCubeVertex(vc, pose,  h,  h, -h, r, g, b, a, u0, v0, fullBright,  0,  0, -1);
        putCubeVertex(vc, pose,  h, -h, -h, r, g, b, a, u0, v1, fullBright,  0,  0, -1);
        putCubeVertex(vc, pose, -h, -h, -h, r, g, b, a, u1, v1, fullBright,  0,  0, -1);
        putCubeVertex(vc, pose, -h,  h, -h, r, g, b, a, u1, v0, fullBright,  0,  0, -1);

        // SOUTH (+Z)
        putCubeVertex(vc, pose, -h,  h,  h, r, g, b, a, u0, v0, fullBright,  0,  0,  1);
        putCubeVertex(vc, pose, -h, -h,  h, r, g, b, a, u0, v1, fullBright,  0,  0,  1);
        putCubeVertex(vc, pose,  h, -h,  h, r, g, b, a, u1, v1, fullBright,  0,  0,  1);
        putCubeVertex(vc, pose,  h,  h,  h, r, g, b, a, u1, v0, fullBright,  0,  0,  1);

        // WEST (-X)
        putCubeVertex(vc, pose, -h,  h, -h, r, g, b, a, u0, v0, fullBright, -1,  0,  0);
        putCubeVertex(vc, pose, -h, -h, -h, r, g, b, a, u0, v1, fullBright, -1,  0,  0);
        putCubeVertex(vc, pose, -h, -h,  h, r, g, b, a, u1, v1, fullBright, -1,  0,  0);
        putCubeVertex(vc, pose, -h,  h,  h, r, g, b, a, u1, v0, fullBright, -1,  0,  0);

        // EAST (+X)
        putCubeVertex(vc, pose,  h,  h,  h, r, g, b, a, u0, v0, fullBright,  1,  0,  0);
        putCubeVertex(vc, pose,  h, -h,  h, r, g, b, a, u0, v1, fullBright,  1,  0,  0);
        putCubeVertex(vc, pose,  h, -h, -h, r, g, b, a, u1, v1, fullBright,  1,  0,  0);
        putCubeVertex(vc, pose,  h,  h, -h, r, g, b, a, u1, v0, fullBright,  1,  0,  0);

        poseStack.popPose();
    }

    private static void putCubeVertex(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float x, float y, float z,
            int r, int g, int b, int a,
            float u, float v,
            int light,
            float nx, float ny, float nz
    ) {
        vc.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
