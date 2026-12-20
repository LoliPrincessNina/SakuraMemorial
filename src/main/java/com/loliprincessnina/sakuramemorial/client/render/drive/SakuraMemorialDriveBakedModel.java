package com.loliprincessnina.sakuramemorial.client.render.drive;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dynamic 4-sided baked model for {@code sakura_memorial_drive}.
 * Renders up to 40 inserted AE2 / Sakura / modded storage cells dynamically across all 4
 * horizontal sides (10 slots per face: 0..9 front, 10..19 right, 20..29 back, 30..39 left).
 */
public final class SakuraMemorialDriveBakedModel extends BakedModelWrapper<BakedModel> {

    private static final ChunkRenderTypeSet RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.cutout());

    /** Recessed depth of cell front plane from outer block boundary (in 1/16 block units). */
    public static final float CELL_FRONT_Z = 0.25f / 16.0f;
    /** Depth of each cell bay cavity (0.25..1.0 -> 0.75/16), strictly disjoint across all 4 sides. */
    private static final float CELL_BAY_DEPTH = 0.75f / 16.0f;
    private static final float AE2_CELL_DEPTH = 2.0f / 16.0f;
    private static final float DEPTH_SCALE = CELL_BAY_DEPTH / AE2_CELL_DEPTH;

    private final int[] faceRotY = new int[4];
    private final Direction[] faceWorldDirs = new Direction[4];
    private final Map<Item, BakedModel>[] cellModelsByFace;
    private final BakedModel[] defaultCellByFace;

    public SakuraMemorialDriveBakedModel(
            int baseRotY,
            BakedModel baseModel,
            Map<Item, BakedModel>[] cellModelsByFace,
            BakedModel[] defaultCellByFace
    ) {
        super(baseModel);
        this.cellModelsByFace = cellModelsByFace;
        this.defaultCellByFace = defaultCellByFace;
        for (int face = 0; face < 4; face++) {
            int rotY = (baseRotY + face * 90) % 360;
            this.faceRotY[face] = rotY;
            this.faceWorldDirs[face] = directionForRotY(rotY);
        }
    }

    public static Direction directionForRotY(int rotY) {
        return switch (Math.floorMod(rotY, 360)) {
            case 90 -> Direction.EAST;
            case 180 -> Direction.SOUTH;
            case 270 -> Direction.WEST;
            default -> Direction.NORTH;
        };
    }

    public static int rotYForFacing(Direction facing) {
        return switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    public static float getSlotOriginX(int col) {
        return (9 - col * 8) / 16.0f;
    }

    public static float getSlotOriginY(int row) {
        return (13 - row * 3) / 16.0f;
    }

    @Override
    public boolean useAmbientOcclusion() {
        // Recessed interior bay walls should not pick up ambient occlusion from neighboring blocks.
        return false;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return RENDER_TYPES;
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        List<BakedQuad> baseQuads = originalModel.getQuads(state, side, rand, extraData, renderType);
        Item[] cells = extraData.get(SakuraDriveModelData.CELLS);
        if (cells == null || cells.length == 0) {
            return baseQuads;
        }

        if (side != null) {
            if (side.getAxis().isVertical()) {
                return baseQuads;
            }
            int faceIndex = findFaceIndex(side);
            if (faceIndex < 0) {
                return baseQuads;
            }
            List<BakedQuad> result = new ArrayList<>(baseQuads);
            appendFaceCells(result, faceIndex, side, state, rand, renderType, cells);
            return result;
        }

        // side == null: also emit unculled quads if any custom third-party cell model omits cullface
        List<BakedQuad> result = new ArrayList<>(baseQuads);
        for (int face = 0; face < 4; face++) {
            appendFaceCells(result, face, null, state, rand, renderType, cells);
        }
        return result;
    }

    private int findFaceIndex(Direction worldSide) {
        for (int i = 0; i < 4; i++) {
            if (faceWorldDirs[i] == worldSide) {
                return i;
            }
        }
        return -1;
    }

    private void appendFaceCells(
            List<BakedQuad> out,
            int faceIndex,
            @Nullable Direction querySide,
            @Nullable BlockState state,
            RandomSource rand,
            @Nullable RenderType renderType,
            Item[] cells
    ) {
        int rotY = faceRotY[faceIndex];
        int slotOffset = faceIndex * 10;

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 2; col++) {
                int slot = slotOffset + row * 2 + col;
                if (slot >= cells.length) {
                    continue;
                }
                Item cellItem = cells[slot];
                if (cellItem == null) {
                    continue;
                }

                BakedModel cellModel = getCellModel(faceIndex, cellItem);
                if (cellModel == null) {
                    continue;
                }

                List<BakedQuad> cellQuads = cellModel.getQuads(state, querySide, rand, ModelData.EMPTY, renderType);
                if (cellQuads.isEmpty()) {
                    continue;
                }

                float slotX = getSlotOriginX(col);
                float slotY = getSlotOriginY(row);
                for (BakedQuad quad : cellQuads) {
                    out.add(transformQuadForSlot(quad, rotY, slotX, slotY));
                }
            }
        }
    }

    @Nullable
    private BakedModel getCellModel(int faceIndex, Item cellItem) {
        BakedModel model = cellModelsByFace[faceIndex].get(cellItem);
        return model != null ? model : defaultCellByFace[faceIndex];
    }

    /**
     * Maps a pre-rotated cell quad from its local [0..6/16, 0..2/16, 0..2/16] origin into the
     * target bay slot (col, row) on the face at {@code rotY}, compressing cell depth cleanly
     * into [0.25/16 .. 1.0/16] so adjacent perpendicular bays never intersect.
     */
    private static BakedQuad transformQuadForSlot(BakedQuad quad, int rotY, float slotX, float slotY) {
        int[] vertices = quad.getVertices().clone();
        for (int v = 0; v < 4; v++) {
            int base = v * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
            float vx = Float.intBitsToFloat(vertices[base]);
            float vy = Float.intBitsToFloat(vertices[base + 1]);
            float vz = Float.intBitsToFloat(vertices[base + 2]);

            // 1. Undo rotY around (0.5, 0.5, 0.5) to recover canonical NORTH-space cell coordinates
            float dx = vx - 0.5f;
            float dz = vz - 0.5f;
            float lx;
            float lz;
            switch (rotY) {
                case 90 -> {
                    lx = dz + 0.5f;
                    lz = -dx + 0.5f;
                }
                case 180 -> {
                    lx = -dx + 0.5f;
                    lz = -dz + 0.5f;
                }
                case 270 -> {
                    lx = -dz + 0.5f;
                    lz = dx + 0.5f;
                }
                default -> {
                    lx = vx;
                    lz = vz;
                }
            }

            // 2. Compress depth into bay thickness [0 .. 0.75/16] and place at slot origin
            float compressedZ = Math.max(0.0f, Math.min(AE2_CELL_DEPTH, lz)) * DEPTH_SCALE;
            float sx = lx + slotX;
            float sy = vy + slotY;
            float sz = compressedZ + CELL_FRONT_Z;

            // 3. Re-apply rotY around (0.5, 0.5, 0.5) into world face orientation
            float rdx = sx - 0.5f;
            float rdz = sz - 0.5f;
            float wx;
            float wz;
            switch (rotY) {
                case 90 -> {
                    wx = -rdz + 0.5f;
                    wz = rdx + 0.5f;
                }
                case 180 -> {
                    wx = -rdx + 0.5f;
                    wz = -rdz + 0.5f;
                }
                case 270 -> {
                    wx = rdz + 0.5f;
                    wz = -rdx + 0.5f;
                }
                default -> {
                    wx = sx;
                    wz = sz;
                }
            }

            vertices[base] = Float.floatToRawIntBits(wx);
            vertices[base + 1] = Float.floatToRawIntBits(sy);
            vertices[base + 2] = Float.floatToRawIntBits(wz);
        }

        return new BakedQuad(
                vertices,
                quad.getTintIndex(),
                quad.getDirection(),
                quad.getSprite(),
                quad.isShade(),
                quad.hasAmbientOcclusion()
        );
    }
}
