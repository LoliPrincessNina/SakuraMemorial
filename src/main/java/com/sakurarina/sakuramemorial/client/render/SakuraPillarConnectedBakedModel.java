package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Native NeoForge {@link IDynamicBakedModel} providing axial Connected Textures (CTM) for all
 * {@link RotatedPillarBlock} decorative pillars along X, Y, or Z axes while preserving cut end-caps.
 */
public final class SakuraPillarConnectedBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {

    private static final ModelProperty<Integer> AXIAL_MASK = new ModelProperty<>();
    private static final ChunkRenderTypeSet SOLID_RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.solid());

    private static final int BIT_POS = 1;
    private static final int BIT_NEG = 2;

    private final ResourceLocation baseSideLoc;
    private final ResourceLocation topSideLoc;
    private final ResourceLocation midSideLoc;
    private final ResourceLocation botSideLoc;
    private final Map<Integer, List<BakedQuad>> quadCache = new ConcurrentHashMap<>();

    public SakuraPillarConnectedBakedModel(BakedModel originalModel, String pillarName) {
        super(originalModel);
        this.baseSideLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/" + pillarName + "_side");
        this.topSideLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + pillarName + "_side_top");
        this.midSideLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + pillarName + "_side_middle");
        this.botSideLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + pillarName + "_side_bottom");
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return SOLID_RENDER_TYPES;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        if (!state.hasProperty(RotatedPillarBlock.AXIS)) {
            return modelData;
        }
        Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
        Block self = state.getBlock();
        Direction posDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        Direction negDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE);

        int mask = 0;
        if (sameAxisPillar(level.getBlockState(pos.relative(posDir)), self, axis)) {
            mask |= BIT_POS;
        }
        if (sameAxisPillar(level.getBlockState(pos.relative(negDir)), self, axis)) {
            mask |= BIT_NEG;
        }
        return modelData.derive().with(AXIAL_MASK, mask).build();
    }

    private static boolean sameAxisPillar(BlockState neighbor, Block self, Direction.Axis axis) {
        return neighbor.is(self)
                && neighbor.hasProperty(RotatedPillarBlock.AXIS)
                && neighbor.getValue(RotatedPillarBlock.AXIS) == axis;
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        if (state == null || side == null || !state.hasProperty(RotatedPillarBlock.AXIS)) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
        if (side.getAxis() == axis) {
            // End-cap faces always keep their cut cross-section texture
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        Integer maskObj = extraData.get(AXIAL_MASK);
        if (maskObj == null || maskObj == 0) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        int mask = maskObj;
        int cacheKey = (axis.ordinal() << 6) | (side.ordinal() << 2) | mask;
        return quadCache.computeIfAbsent(cacheKey,
                k -> remapSideQuads(originalModel.getQuads(state, side, rand, ModelData.EMPTY, renderType), axis, mask));
    }

    private List<BakedQuad> remapSideQuads(List<BakedQuad> baseQuads, Direction.Axis axis, int mask) {
        if (baseQuads.isEmpty()) {
            return baseQuads;
        }
        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite sBase = atlas.apply(baseSideLoc);
        TextureAtlasSprite sTop = atlas.apply(topSideLoc);
        TextureAtlasSprite sMid = atlas.apply(midSideLoc);
        TextureAtlasSprite sBot = atlas.apply(botSideLoc);

        boolean connPos = (mask & BIT_POS) != 0;
        boolean connNeg = (mask & BIT_NEG) != 0;

        float baseU0 = sBase.getU0();
        float baseUSpan = sBase.getU1() - baseU0;
        float baseV0 = sBase.getV0();
        float baseVSpan = sBase.getV1() - baseV0;
        if (Math.abs(baseUSpan) < 1e-6f || Math.abs(baseVSpan) < 1e-6f) {
            return baseQuads;
        }

        List<BakedQuad> remapped = new ArrayList<>(baseQuads.size());
        for (BakedQuad quad : baseQuads) {
            int[] srcVerts = quad.getVertices();
            // Determine whether sprite top (V -> baseV0) corresponds to +axis (coord ~ 1) or -axis (coord ~ 0)
            boolean v0IsPositiveEnd = isSpriteTopAtPositiveAxisEnd(srcVerts, axis, baseV0, baseVSpan);
            boolean connSpriteTop = v0IsPositiveEnd ? connPos : connNeg;
            boolean connSpriteBot = v0IsPositiveEnd ? connNeg : connPos;

            TextureAtlasSprite target;
            if (connSpriteTop && connSpriteBot) {
                target = sMid;
            } else if (!connSpriteTop && connSpriteBot) {
                target = sTop;
            } else if (connSpriteTop) {
                target = sBot;
            } else {
                remapped.add(quad);
                continue;
            }

            int[] dstVerts = Arrays.copyOf(srcVerts, srcVerts.length);
            int stride = dstVerts.length / 4;
            for (int v = 0; v < 4; v++) {
                int baseIdx = v * stride;
                float u = Float.intBitsToFloat(dstVerts[baseIdx + 4]);
                float vv = Float.intBitsToFloat(dstVerts[baseIdx + 5]);
                float normU = Mth.clamp((u - baseU0) / baseUSpan, 0.0f, 1.0f);
                float normV = Mth.clamp((vv - baseV0) / baseVSpan, 0.0f, 1.0f);
                dstVerts[baseIdx + 4] = Float.floatToRawIntBits(Mth.lerp(normU, target.getU0(), target.getU1()));
                dstVerts[baseIdx + 5] = Float.floatToRawIntBits(Mth.lerp(normV, target.getV0(), target.getV1()));
            }
            remapped.add(new BakedQuad(
                    dstVerts,
                    quad.getTintIndex(),
                    quad.getDirection(),
                    target,
                    quad.isShade(),
                    quad.hasAmbientOcclusion()
            ));
        }
        return List.copyOf(remapped);
    }

    private static boolean isSpriteTopAtPositiveAxisEnd(int[] verts, Direction.Axis axis, float baseV0, float baseVSpan) {
        int stride = verts.length / 4;
        int axisOffset = switch (axis) {
            case X -> 0;
            case Y -> 1;
            case Z -> 2;
        };
        for (int v = 0; v < 4; v++) {
            int idx = v * stride;
            float vv = Float.intBitsToFloat(verts[idx + 5]);
            float normV = (vv - baseV0) / baseVSpan;
            if (normV < 0.25f) {
                float axisCoord = Float.intBitsToFloat(verts[idx + axisOffset]);
                return axisCoord > 0.5f;
            }
        }
        return true;
    }
}
