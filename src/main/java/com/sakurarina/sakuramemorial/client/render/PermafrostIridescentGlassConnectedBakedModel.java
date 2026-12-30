package com.sakurarina.sakuramemorial.client.render;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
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
import java.util.concurrent.ConcurrentHashMap;

/**
 * Seamless translucent Connected Textures (CTM) baked model for {@code permafrost_pantheon_iridescent_glass}.
 * Preserves both the animated flowing iridescent stained-glass center pane AND seamless ice-crystal borders/corners,
 * while culling internal faces between adjacent iridescent glass blocks.
 */
public final class PermafrostIridescentGlassConnectedBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {

    private static final ModelProperty<int[]> FACE_MASKS = new ModelProperty<>();
    private static final ChunkRenderTypeSet RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.translucent());

    private static final int BIT_UP = 1;
    private static final int BIT_DOWN = 1 << 1;
    private static final int BIT_LEFT = 1 << 2;
    private static final int BIT_RIGHT = 1 << 3;
    private static final int BIT_UP_LEFT = 1 << 4;
    private static final int BIT_UP_RIGHT = 1 << 5;
    private static final int BIT_DOWN_LEFT = 1 << 6;
    private static final int BIT_DOWN_RIGHT = 1 << 7;

    /** Border thickness: 1px on a 32x32 texture = 1/32 block. */
    private static final float B = 1.0f / 32.0f;
    /** Decorative corner region: 2px on a 32x32 texture = 2/32 block. */
    private static final float C = 2.0f / 32.0f;

    private final Map<Integer, List<BakedQuad>> quadCache = new ConcurrentHashMap<>();

    public PermafrostIridescentGlassConnectedBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return RENDER_TYPES;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        int[] masks = new int[6];
        Block self = state.getBlock();
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).is(self)) {
                masks[side.ordinal()] = -1;
                continue;
            }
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

    private static boolean connects(BlockAndTintGetter level, BlockPos neighborPos, Direction side, Block self) {
        return level.getBlockState(neighborPos).is(self)
                && !level.getBlockState(neighborPos.relative(side)).is(self);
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
        if (mask < 0) {
            return List.of();
        }
        if (mask == 0) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        int cacheKey = (side.ordinal() << 8) | mask;
        return quadCache.computeIfAbsent(cacheKey, k -> buildConnectedFaceQuads(side, mask));
    }

    private List<BakedQuad> buildConnectedFaceQuads(Direction side, int mask) {
        TextureAtlasSprite sprite = originalModel.getParticleIcon(ModelData.EMPTY);
        List<BakedQuad> quads = new ArrayList<>(12);

        boolean up = (mask & BIT_UP) != 0;
        boolean down = (mask & BIT_DOWN) != 0;
        boolean left = (mask & BIT_LEFT) != 0;
        boolean right = (mask & BIT_RIGHT) != 0;
        boolean upLeft = (mask & BIT_UP_LEFT) != 0;
        boolean upRight = (mask & BIT_UP_RIGHT) != 0;
        boolean downLeft = (mask & BIT_DOWN_LEFT) != 0;
        boolean downRight = (mask & BIT_DOWN_RIGHT) != 0;

        // 0. Non-overlapping continuous translucent center pane (tiled seamlessly from interior [C, 1-C])
        // Split strictly into center + 4 edge strips + 4 corner patches so NO two quads share the same pixel (zero Z-fighting/double-alpha!).
        addSubQuad(quads, side, sprite, C, C, 1f - C, 1f - C, C, C, 1f - C, 1f - C);

        // Edge fill strips (when connected -> seamless interior; when disconnected -> crisp frame!)
        if (up) {
            addSubQuad(quads, side, sprite, C, 0f, 1f - C, C, C, C, 1f - C, C + B);
        } else {
            addSubQuad(quads, side, sprite, C, 0f, 1f - C, B, C, 0f, 1f - C, B);
            addSubQuad(quads, side, sprite, C, B, 1f - C, C, C, C, 1f - C, C + B);
        }
        if (down) {
            addSubQuad(quads, side, sprite, C, 1f - C, 1f - C, 1f, C, 1f - C - B, 1f - C, 1f - C);
        } else {
            addSubQuad(quads, side, sprite, C, 1f - B, 1f - C, 1f, C, 1f - B, 1f - C, 1f);
            addSubQuad(quads, side, sprite, C, 1f - C, 1f - C, 1f - B, C, 1f - C - B, 1f - C, 1f - C);
        }
        if (left) {
            addSubQuad(quads, side, sprite, 0f, C, C, 1f - C, C, C, C + B, 1f - C);
        } else {
            addSubQuad(quads, side, sprite, 0f, C, B, 1f - C, 0f, C, B, 1f - C);
            addSubQuad(quads, side, sprite, B, C, C, 1f - C, C, C, C + B, 1f - C);
        }
        if (right) {
            addSubQuad(quads, side, sprite, 1f - C, C, 1f, 1f - C, 1f - C - B, C, 1f - C, 1f - C);
        } else {
            addSubQuad(quads, side, sprite, 1f - B, C, 1f, 1f - C, 1f - B, C, 1f, 1f - C);
            addSubQuad(quads, side, sprite, 1f - C, C, 1f - B, 1f - C, 1f - C - B, C, 1f - C, 1f - C);
        }

        // 4 corner patches (exact [C×C] squares, zero overlap!)
        if (!up && !left) {
            addSubQuad(quads, side, sprite, 0f, 0f, C, C, 0f, 0f, C, C);
        } else if (up && left && !upLeft) {
            addSubQuad(quads, side, sprite, 0f, 0f, B, B, 0f, 0f, B, B);
            addSubQuad(quads, side, sprite, B, 0f, C, B, C, C, C + B, C + B);
            addSubQuad(quads, side, sprite, 0f, B, C, C, C, C, C + B, C + B);
        } else if (!up) {
            addSubQuad(quads, side, sprite, 0f, 0f, C, B, C, 0f, C + C, B);
            addSubQuad(quads, side, sprite, 0f, B, C, C, C, C, C + B, C + B);
        } else if (!left) {
            addSubQuad(quads, side, sprite, 0f, 0f, B, C, 0f, C, B, C + C);
            addSubQuad(quads, side, sprite, B, 0f, C, C, C, C, C + B, C + B);
        } else {
            addSubQuad(quads, side, sprite, 0f, 0f, C, C, C, C, C + B, C + B);
        }

        if (!up && !right) {
            addSubQuad(quads, side, sprite, 1f - C, 0f, 1f, C, 1f - C, 0f, 1f, C);
        } else if (up && right && !upRight) {
            addSubQuad(quads, side, sprite, 1f - B, 0f, 1f, B, 1f - B, 0f, 1f, B);
            addSubQuad(quads, side, sprite, 1f - C, 0f, 1f - B, B, C, C, C + B, C + B);
            addSubQuad(quads, side, sprite, 1f - C, B, 1f, C, C, C, C + B, C + B);
        } else if (!up) {
            addSubQuad(quads, side, sprite, 1f - C, 0f, 1f, B, C, 0f, C + C, B);
            addSubQuad(quads, side, sprite, 1f - C, B, 1f, C, C, C, C + B, C + B);
        } else if (!right) {
            addSubQuad(quads, side, sprite, 1f - B, 0f, 1f, C, 1f - B, C, 1f, C + C);
            addSubQuad(quads, side, sprite, 1f - C, 0f, 1f - B, C, C, C, C + B, C + B);
        } else {
            addSubQuad(quads, side, sprite, 1f - C, 0f, 1f, C, C, C, C + B, C + B);
        }

        if (!down && !left) {
            addSubQuad(quads, side, sprite, 0f, 1f - C, C, 1f, 0f, 1f - C, C, 1f);
        } else if (down && left && !downLeft) {
            addSubQuad(quads, side, sprite, 0f, 1f - B, B, 1f, 0f, 1f - B, B, 1f);
            addSubQuad(quads, side, sprite, B, 1f - B, C, 1f, C, C, C + B, C + B);
            addSubQuad(quads, side, sprite, 0f, 1f - C, C, 1f - B, C, C, C + B, C + B);
        } else if (!down) {
            addSubQuad(quads, side, sprite, 0f, 1f - B, C, 1f, C, 1f - B, C + C, 1f);
            addSubQuad(quads, side, sprite, 0f, 1f - C, C, 1f - B, C, C, C + B, C + B);
        } else if (!left) {
            addSubQuad(quads, side, sprite, 0f, 1f - C, B, 1f, 0f, C, B, C + C);
            addSubQuad(quads, side, sprite, B, 1f - C, C, 1f, C, C, C + B, C + B);
        } else {
            addSubQuad(quads, side, sprite, 0f, 1f - C, C, 1f, C, C, C + B, C + B);
        }

        if (!down && !right) {
            addSubQuad(quads, side, sprite, 1f - C, 1f - C, 1f, 1f, 1f - C, 1f - C, 1f, 1f);
        } else if (down && right && !downRight) {
            addSubQuad(quads, side, sprite, 1f - B, 1f - B, 1f, 1f, 1f - B, 1f - B, 1f, 1f);
            addSubQuad(quads, side, sprite, 1f - C, 1f - B, 1f - B, 1f, C, C, C + B, C + B);
            addSubQuad(quads, side, sprite, 1f - C, 1f - C, 1f, 1f - B, C, C, C + B, C + B);
        } else if (!down) {
            addSubQuad(quads, side, sprite, 1f - C, 1f - B, 1f, 1f, C, 1f - B, C + C, 1f);
            addSubQuad(quads, side, sprite, 1f - C, 1f - C, 1f, 1f - B, C, C, C + B, C + B);
        } else if (!right) {
            addSubQuad(quads, side, sprite, 1f - B, 1f - C, 1f, 1f, 1f - B, C, 1f, C + C);
            addSubQuad(quads, side, sprite, 1f - C, 1f - C, 1f - B, 1f, C, C, C + B, C + B);
        } else {
            addSubQuad(quads, side, sprite, 1f - C, 1f - C, 1f, 1f, C, C, C + B, C + B);
        }

        return List.copyOf(quads);
    }

    private static void addSubQuad(
            List<BakedQuad> out,
            Direction side,
            TextureAtlasSprite sprite,
            float u0, float v0, float u1, float v1,
            float texU0, float texV0, float texU1, float texV1
    ) {
        Direction r = rightDir(side);
        Direction d = downDir(side);
        float ox = originX(side);
        float oy = originY(side);
        float oz = originZ(side);

        float rx = r.getStepX(), ry = r.getStepY(), rz = r.getStepZ();
        float dx = d.getStepX(), dy = d.getStepY(), dz = d.getStepZ();
        float nx = side.getStepX(), ny = side.getStepY(), nz = side.getStepZ();

        float su0 = sprite.getU(texU0);
        float su1 = sprite.getU(texU1);
        float sv0 = sprite.getV(texV0);
        float sv1 = sprite.getV(texV1);

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(side);
        baker.setTintIndex(-1);
        baker.setShade(true);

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
        return (side == Direction.NORTH || side == Direction.EAST) ? 1.0f : 0.0f;
    }

    private static float originY(Direction side) {
        return side == Direction.DOWN ? 0.0f : 1.0f;
    }

    private static float originZ(Direction side) {
        return (side == Direction.SOUTH || side == Direction.EAST || side == Direction.DOWN) ? 1.0f : 0.0f;
    }
}
