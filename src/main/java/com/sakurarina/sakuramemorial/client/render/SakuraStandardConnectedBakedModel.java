package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Native NeoForge {@link IDynamicBakedModel} implementing 5-tile Compact Connected Textures (CTM)
 * for opaque full-cube blocks (base blocks, deepslate-style tiles, cracked tiles, and chiseled blocks).
 * <p>
 * Splits each visible face into 4 quadrants and samples from:
 * <ul>
 *   <li>Tile 0 ({@code block/<name>}): full 4-sided borders</li>
 *   <li>Tile 1 ({@code block/ctm/<name>_full}): seamless borderless interior</li>
 *   <li>Tile 2 ({@code block/ctm/<name>_h}): top &amp; bottom borders only</li>
 *   <li>Tile 3 ({@code block/ctm/<name>_v}): left &amp; right borders only</li>
 *   <li>Tile 4 ({@code block/ctm/<name>_corners}): 4 inner L-corner pips only</li>
 * </ul>
 */
public final class SakuraStandardConnectedBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {

    private static final ModelProperty<int[]> FACE_MASKS = new ModelProperty<>();
    private static final ChunkRenderTypeSet SOLID_RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.solid());

    private static final int BIT_UP = 1;
    private static final int BIT_DOWN = 1 << 1;
    private static final int BIT_LEFT = 1 << 2;
    private static final int BIT_RIGHT = 1 << 3;
    private static final int BIT_UP_LEFT = 1 << 4;
    private static final int BIT_UP_RIGHT = 1 << 5;
    private static final int BIT_DOWN_LEFT = 1 << 6;
    private static final int BIT_DOWN_RIGHT = 1 << 7;

    private final ResourceLocation baseLoc;
    private final ResourceLocation fullLoc;
    private final ResourceLocation horizLoc;
    private final ResourceLocation vertLoc;
    private final ResourceLocation cornersLoc;
    private final Set<Block> compatibleBlocks;
    private final Map<Integer, List<BakedQuad>> quadCache = new ConcurrentHashMap<>();

    public SakuraStandardConnectedBakedModel(BakedModel originalModel, String textureName) {
        this(originalModel, textureName, Set.of());
    }

    public SakuraStandardConnectedBakedModel(BakedModel originalModel, String textureName, Set<Block> compatibleBlocks) {
        super(originalModel);
        this.baseLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/" + textureName);
        this.fullLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + textureName + "_full");
        this.horizLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + textureName + "_h");
        this.vertLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + textureName + "_v");
        this.cornersLoc = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "block/ctm/" + textureName + "_corners");
        this.compatibleBlocks = Set.copyOf(compatibleBlocks);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return SOLID_RENDER_TYPES;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        int[] masks = new int[6];
        Block self = state.getBlock();
        for (Direction side : Direction.values()) {
            Direction right = rightDir(side);
            Direction left = right.getOpposite();
            Direction down = downDir(side);
            Direction up = down.getOpposite();

            int mask = 0;
            if (connects(level, pos.relative(up), side, self)) mask |= BIT_UP;
            if (connects(level, pos.relative(down), side, self)) mask |= BIT_DOWN;
            if (connects(level, pos.relative(left), side, self)) mask |= BIT_LEFT;
            if (connects(level, pos.relative(right), side, self)) mask |= BIT_RIGHT;
            if (connects(level, pos.relative(up).relative(left), side, self)) mask |= BIT_UP_LEFT;
            if (connects(level, pos.relative(up).relative(right), side, self)) mask |= BIT_UP_RIGHT;
            if (connects(level, pos.relative(down).relative(left), side, self)) mask |= BIT_DOWN_LEFT;
            if (connects(level, pos.relative(down).relative(right), side, self)) mask |= BIT_DOWN_RIGHT;
            masks[side.ordinal()] = mask;
        }
        return modelData.derive().with(FACE_MASKS, masks).build();
    }

    private boolean matchesGroup(BlockState state, Block self) {
        return state.is(self) || compatibleBlocks.contains(state.getBlock());
    }

    private boolean connects(BlockAndTintGetter level, BlockPos neighborPos, Direction side, Block self) {
        return matchesGroup(level.getBlockState(neighborPos), self)
                && !matchesGroup(level.getBlockState(neighborPos.relative(side)), self);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        if (state == null || side == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        int[] masks = extraData.get(FACE_MASKS);
        if (masks == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        int mask = masks[side.ordinal()];
        if (mask == 0) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        int cacheKey = (side.ordinal() << 8) | mask;
        return quadCache.computeIfAbsent(cacheKey, k -> buildConnectedFaceQuads(side, mask));
    }

    private List<BakedQuad> buildConnectedFaceQuads(Direction side, int mask) {
        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite sBase = atlas.apply(baseLoc);
        TextureAtlasSprite sFull = atlas.apply(fullLoc);
        TextureAtlasSprite sHoriz = atlas.apply(horizLoc);
        TextureAtlasSprite sVert = atlas.apply(vertLoc);
        TextureAtlasSprite sCorners = atlas.apply(cornersLoc);

        boolean up = (mask & BIT_UP) != 0;
        boolean down = (mask & BIT_DOWN) != 0;
        boolean left = (mask & BIT_LEFT) != 0;
        boolean right = (mask & BIT_RIGHT) != 0;
        boolean upLeft = (mask & BIT_UP_LEFT) != 0;
        boolean upRight = (mask & BIT_UP_RIGHT) != 0;
        boolean downLeft = (mask & BIT_DOWN_LEFT) != 0;
        boolean downRight = (mask & BIT_DOWN_RIGHT) != 0;

        List<BakedQuad> quads = new ArrayList<>(4);
        // Top-Left quadrant [0..0.5, 0..0.5]
        addQuadrant(quads, side, selectTile(up, left, upLeft, sBase, sFull, sHoriz, sVert, sCorners),
                0.0f, 0.0f, 0.5f, 0.5f);
        // Top-Right quadrant [0.5..1, 0..0.5]
        addQuadrant(quads, side, selectTile(up, right, upRight, sBase, sFull, sHoriz, sVert, sCorners),
                0.5f, 0.0f, 1.0f, 0.5f);
        // Bottom-Left quadrant [0..0.5, 0.5..1]
        addQuadrant(quads, side, selectTile(down, left, downLeft, sBase, sFull, sHoriz, sVert, sCorners),
                0.0f, 0.5f, 0.5f, 1.0f);
        // Bottom-Right quadrant [0.5..1, 0.5..1]
        addQuadrant(quads, side, selectTile(down, right, downRight, sBase, sFull, sHoriz, sVert, sCorners),
                0.5f, 0.5f, 1.0f, 1.0f);

        return List.copyOf(quads);
    }

    private static TextureAtlasSprite selectTile(
            boolean connV,
            boolean connH,
            boolean connDiag,
            TextureAtlasSprite sBase,
            TextureAtlasSprite sFull,
            TextureAtlasSprite sHoriz,
            TextureAtlasSprite sVert,
            TextureAtlasSprite sCorners
    ) {
        if (!connV && !connH) {
            return sBase;
        }
        if (!connV) {
            return sHoriz;
        }
        if (!connH) {
            return sVert;
        }
        return connDiag ? sFull : sCorners;
    }

    private static void addQuadrant(
            List<BakedQuad> out,
            Direction side,
            TextureAtlasSprite sprite,
            float u0, float v0, float u1, float v1
    ) {
        Direction r = rightDir(side);
        Direction d = downDir(side);
        float ox = originX(side);
        float oy = originY(side);
        float oz = originZ(side);

        float rx = r.getStepX(), ry = r.getStepY(), rz = r.getStepZ();
        float dx = d.getStepX(), dy = d.getStepY(), dz = d.getStepZ();
        float nx = side.getStepX(), ny = side.getStepY(), nz = side.getStepZ();

        float su0 = sprite.getU(u0);
        float su1 = sprite.getU(u1);
        float sv0 = sprite.getV(v0);
        float sv1 = sprite.getV(v1);

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(side);
        baker.setTintIndex(-1);
        baker.setShade(true);
        baker.setHasAmbientOcclusion(true);

        putVertex(baker, ox + u0 * rx + v0 * dx, oy + u0 * ry + v0 * dy, oz + u0 * rz + v0 * dz, su0, sv0, nx, ny, nz);
        putVertex(baker, ox + u0 * rx + v1 * dx, oy + u0 * ry + v1 * dy, oz + u0 * rz + v1 * dz, su0, sv1, nx, ny, nz);
        putVertex(baker, ox + u1 * rx + v1 * dx, oy + u1 * ry + v1 * dy, oz + u1 * rz + v1 * dz, su1, sv1, nx, ny, nz);
        putVertex(baker, ox + u1 * rx + v0 * dx, oy + u1 * ry + v0 * dy, oz + u1 * rz + v0 * dz, su1, sv0, nx, ny, nz);

        out.add(baker.bakeQuad());
    }

    private static void putVertex(
            QuadBakingVertexConsumer baker,
            float x, float y, float z,
            float u, float v,
            float nx, float ny, float nz
    ) {
        baker.addVertex(x, y, z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0)
                .setNormal(nx, ny, nz);
    }

    private static Direction rightDir(Direction side) {
        return switch (side) {
            case NORTH -> Direction.WEST;
            case SOUTH -> Direction.EAST;
            case WEST -> Direction.SOUTH;
            case EAST -> Direction.NORTH;
            case UP, DOWN -> Direction.EAST;
        };
    }

    private static Direction downDir(Direction side) {
        return switch (side) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            default -> Direction.DOWN;
        };
    }

    private static float originX(Direction side) {
        return switch (side) {
            case NORTH, EAST -> 1.0f;
            default -> 0.0f;
        };
    }

    private static float originY(Direction side) {
        return side == Direction.DOWN ? 0.0f : 1.0f;
    }

    private static float originZ(Direction side) {
        return switch (side) {
            case SOUTH, EAST, DOWN -> 1.0f;
            default -> 0.0f;
        };
    }
}
