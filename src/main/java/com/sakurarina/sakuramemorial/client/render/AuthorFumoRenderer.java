package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.AuthorFumoBlock;
import com.sakurarina.sakuramemorial.block.AuthorFumoProfile;
import com.sakurarina.sakuramemorial.block.entity.AuthorFumoBlockEntity;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Renders the sitting 3D chibi Author Fumo plushie using either the live Mojang player skin
 * configured in {@link AuthorFumoProfile#AUTHOR_MINECRAFT_ID} or the built-in pastel-sakura
 * fallback skin ({@code textures/entity/author_fumo_fallback.png}).
 */
public class AuthorFumoRenderer implements BlockEntityRenderer<AuthorFumoBlockEntity> {

    public static final ResourceLocation FALLBACK_SKIN =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/author_fumo_fallback.png");
    public static final ResourceLocation VIVIAN_WITCH_HAT_TEX =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/vivian_witch_hat.png");

    private static final AtomicBoolean FETCH_STARTED = new AtomicBoolean(false);
    @Nullable
    private static volatile GameProfile cachedProfile = null;
    @Nullable
    private static volatile ModelPart wideRoot = null;
    @Nullable
    private static volatile ModelPart slimRoot = null;
    @Nullable
    private static volatile ModelPart witchHatRoot = null;
    @Nullable
    private static volatile BlockEntityWithoutLevelRenderer itemRenderer = null;

    public AuthorFumoRenderer(BlockEntityRendererProvider.Context ctx) {
        ensureModels();
    }

    public static BlockEntityWithoutLevelRenderer getItemRenderer() {
        BlockEntityWithoutLevelRenderer local = itemRenderer;
        if (local == null) {
            Minecraft mc = Minecraft.getInstance();
            local = new BlockEntityWithoutLevelRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels()) {
                @Override
                public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack poseStack,
                                         MultiBufferSource buffer, int packedLight, int packedOverlay) {
                    ResourceLocation fixedSkin = null;
                    boolean witchHat = false;
                    if (stack.getItem() instanceof net.minecraft.world.item.BlockItem bi
                            && bi.getBlock() instanceof AuthorFumoBlock fb) {
                        fixedSkin = fb.getFixedSkinTexture();
                        witchHat = fb.hasWitchHat();
                    }
                    renderFumo(poseStack, buffer, packedLight, packedOverlay, 0.0F, 0.0F, fixedSkin, witchHat);
                }
            };
            itemRenderer = local;
        }
        return local;
    }

    private static void ensureModels() {
        if (wideRoot == null) {
            wideRoot = createFumoMesh(false).bakeRoot();
        }
        if (slimRoot == null) {
            slimRoot = createFumoMesh(true).bakeRoot();
        }
        if (witchHatRoot == null) {
            witchHatRoot = createWitchHatMesh().bakeRoot();
        }
    }

    private static LayerDefinition createWitchHatMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Wide brim seated atop the chibi head (model Y is down; head top is at y=-8)
        PartDefinition brim = root.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7.5F, -8.8F, -7.5F, 15.0F, 1.3F, 15.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.05F, 0.0F, 0.04F));
        // Band & lower crown
        brim.addOrReplaceChild("crown_base",
                CubeListBuilder.create().texOffs(0, 14).addBox(-4.6F, -12.6F, -4.6F, 9.2F, 4.0F, 9.2F),
                PartPose.ZERO);
        // Silver front buckle + red/blue flower accent on hat band
        brim.addOrReplaceChild("buckle",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.4F, -10.8F, -5.0F, 2.8F, 2.2F, 0.6F),
                PartPose.ZERO);
        brim.addOrReplaceChild("flower",
                CubeListBuilder.create().texOffs(56, 0).addBox(1.8F, -11.4F, -4.9F, 2.2F, 2.2F, 0.7F),
                PartPose.ZERO);
        // Tilted mid & upper pointed cone
        PartDefinition mid = brim.addOrReplaceChild("cone_mid",
                CubeListBuilder.create().texOffs(0, 20).addBox(-3.3F, -3.8F, -3.3F, 6.6F, 4.0F, 6.6F),
                PartPose.offsetAndRotation(0.2F, -12.3F, 0.3F, -0.14F, 0.0F, 0.10F));
        mid.addOrReplaceChild("cone_tip",
                CubeListBuilder.create().texOffs(26, 22).addBox(-1.7F, -3.6F, -1.7F, 3.4F, 3.8F, 3.4F),
                PartPose.offsetAndRotation(0.3F, -3.4F, 0.5F, -0.26F, 0.0F, 0.14F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition createFumoMesh(boolean slim) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        int armW = slim ? 3 : 4;

        // Sitting doll torso centered near origin (model space Y down, flipped during render)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .texOffs(16, 32).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.offset(0.0F, 0.0F, 1.5F));

        // Large chibi Fumo head (1.55x larger proportion)
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.45F)),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        // Outward huggable arms
        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(-armW, -1.0F, -2.0F, armW, 12.0F, 4.0F)
                        .texOffs(40, 32).addBox(-armW, -1.0F, -2.0F, armW, 12.0F, 4.0F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(-4.0F, -10.5F, 0.0F, -0.32F, 0.0F, 0.38F));

        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 48).addBox(0.0F, -1.0F, -2.0F, armW, 12.0F, 4.0F)
                        .texOffs(48, 48).addBox(0.0F, -1.0F, -2.0F, armW, 12.0F, 4.0F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(4.0F, -10.5F, 0.0F, -0.32F, 0.0F, -0.38F));

        // Forward-splayed sitting legs (classic Fumo seated pose)
        body.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(-2.2F, -1.5F, -0.8F, -1.42F, 0.28F, 0.0F));

        body.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(2.2F, -1.5F, -0.8F, -1.42F, -0.28F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void ensureSkinLookupStarted() {
        if (!AuthorFumoProfile.isConfigured() || !FETCH_STARTED.compareAndSet(false, true)) {
            return;
        }
        String name = AuthorFumoProfile.AUTHOR_MINECRAFT_ID.trim();
        SkullBlockEntity.fetchGameProfile(name).thenAccept(opt -> opt.ifPresent(p -> cachedProfile = p));
    }

    @Override
    public void render(AuthorFumoBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Direction facing = be.getBlockState().hasProperty(AuthorFumoBlock.FACING)
                ? be.getBlockState().getValue(AuthorFumoBlock.FACING)
                : Direction.NORTH;
        float baseYaw = switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        float spinDeg = be.isSpinning() ? be.getRenderYRot(partialTick) : 0.0F;
        float bouncePhase = be.getBouncePhase(partialTick);
        ResourceLocation fixedSkin = null;
        boolean witchHat = false;
        if (be.getBlockState().getBlock() instanceof AuthorFumoBlock fb) {
            fixedSkin = fb.getFixedSkinTexture();
            witchHat = fb.hasWitchHat();
        }
        renderFumo(poseStack, buffer, packedLight, packedOverlay, baseYaw + spinDeg, bouncePhase, fixedSkin, witchHat);
    }

    public static void renderFumo(PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, int packedOverlay,
                                  float yRotDeg, float bouncePhase) {
        renderFumo(poseStack, buffer, packedLight, packedOverlay, yRotDeg, bouncePhase, null, false);
    }

    public static void renderFumo(PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, int packedOverlay,
                                  float yRotDeg, float bouncePhase,
                                  @Nullable ResourceLocation fixedSkinTexture,
                                  boolean hasWitchHat) {
        ensureModels();

        ResourceLocation skinTex = FALLBACK_SKIN;
        boolean slim = true;
        if (fixedSkinTexture != null) {
            skinTex = fixedSkinTexture;
        } else {
            ensureSkinLookupStarted();
            GameProfile profile = cachedProfile;
            if (profile != null) {
                PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
                if (skin != null && skin.texture() != null) {
                    skinTex = skin.texture();
                    slim = skin.model() == PlayerSkin.Model.SLIM;
                }
            }
        }

        ModelPart root = slim ? slimRoot : wideRoot;
        ModelPart head = root.getChild("body").getChild("head");
        // Subtle adorable chibi head scale
        head.xScale = 1.55F;
        head.yScale = 1.55F;
        head.zScale = 1.55F;

        float bounceSin = Mth.sin(bouncePhase * Mth.PI);
        float scaleY = 1.0F + bounceSin * 0.16F;
        float scaleXZ = 1.0F - bounceSin * 0.08F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.08D + bounceSin * 0.06D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yRotDeg));
        poseStack.scale(0.55F * scaleXZ, -0.55F * scaleY, -0.55F * scaleXZ);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(skinTex));
        root.render(poseStack, vc, packedLight, packedOverlay);

        if (hasWitchHat && witchHatRoot != null) {
            poseStack.pushPose();
            // Match body offset (0, 0, 1.5/16) and head offset (0, -12/16, 0) + 1.55x chibi head scale
            poseStack.translate(0.0D, -12.0D / 16.0D, 1.5D / 16.0D);
            poseStack.scale(1.55F, 1.55F, 1.55F);
            VertexConsumer hatVc = buffer.getBuffer(RenderType.entityCutoutNoCull(VIVIAN_WITCH_HAT_TEX));
            witchHatRoot.render(poseStack, hatVc, packedLight, packedOverlay);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
