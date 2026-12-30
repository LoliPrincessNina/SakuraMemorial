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
import net.minecraft.world.level.block.IronBarsBlock;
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

/**
 * Native NeoForge {@link IDynamicBakedModel} providing Connected Textures (CTM) for
 * {@code sakura_riuri_pane} and {@code sakura_memorial_riuri_pane}, directly reusing the
 * parent Riuri block's sprite (including the 8-frame shimmer animation on Memorial Riuri).
 */
public final class SakuraRiuriPaneConnectedBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {

    private static final ModelProperty<PaneNeighbors> PANE_DATA = new ModelProperty<>();
    private static final ChunkRenderTypeSet RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.translucent());

    private static final float P0 = 7.0f / 16.0f;
    private static final float P1 = 9.0f / 16.0f;
    /** Border thickness: 1/16 block (2px on 32x32). */
    private static final float B = 1.0f / 16.0f;
    /** Corner ornament region: 2/16 block (4px on 32x32). */
    private static final float C = 2.0f / 16.0f;

    private record PaneNeighbors(
            boolean up,
            boolean down,
            boolean selfNorth,
            boolean selfSouth,
            boolean selfWest,
            boolean selfEast,
            boolean upNorth,
            boolean upSouth,
            boolean downNorth,
            boolean downSouth,
            boolean upWest,
            boolean upEast,
            boolean downWest,
            boolean downEast
    ) {
    }

    public SakuraRiuriPaneConnectedBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return RENDER_TYPES;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        Block self = state.getBlock();
        PaneNeighbors data = new PaneNeighbors(
                level.getBlockState(pos.above()).is(self),
                level.getBlockState(pos.below()).is(self),
                level.getBlockState(pos.north()).is(self),
                level.getBlockState(pos.south()).is(self),
                level.getBlockState(pos.west()).is(self),
                level.getBlockState(pos.east()).is(self),
                level.getBlockState(pos.above().north()).is(self),
                level.getBlockState(pos.above().south()).is(self),
                level.getBlockState(pos.below().north()).is(self),
                level.getBlockState(pos.below().south()).is(self),
                level.getBlockState(pos.above().west()).is(self),
                level.getBlockState(pos.above().east()).is(self),
                level.getBlockState(pos.below().west()).is(self),
                level.getBlockState(pos.below().east()).is(self)
        );
        return modelData.derive().with(PANE_DATA, data).build();
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        if (state == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        // Emit all pane quads in the uncullable pass (side == null) because pane faces sit at 7/16..9/16
        if (side != null) {
            return List.of();
        }
        boolean north = state.getValue(IronBarsBlock.NORTH);
        boolean south = state.getValue(IronBarsBlock.SOUTH);
        boolean west = state.getValue(IronBarsBlock.WEST);
        boolean east = state.getValue(IronBarsBlock.EAST);

        PaneNeighbors nb = extraData.get(PANE_DATA);
        if (nb == null) {
            nb = new PaneNeighbors(false, false, false, false, false, false,
                    false, false, false, false, false, false, false, false);
        }

        TextureAtlasSprite sprite = originalModel.getParticleIcon(ModelData.EMPTY);
        List<BakedQuad> quads = new ArrayList<>(24);

        boolean hasEW = west || east;
        boolean hasNS = north || south;

        if (!hasEW && !hasNS) {
            // Standalone center post [7/16..9/16, 0..1, 7/16..9/16]
            buildPostQuads(quads, sprite, nb.up(), nb.down());
            return List.copyOf(quads);
        }

        if (hasEW && !hasNS) {
            // Flat E-W pane sheet spanning [xMin..xMax, 0..1, P0..P1]
            float xMin = west ? 0.0f : P0;
            float xMax = east ? 1.0f : P1;
            boolean cLeftOnSouth = west && nb.selfWest();
            boolean cRightOnSouth = east && nb.selfEast();
            // SOUTH face (+Z at P1): left = WEST (xMin), right = EAST (xMax)
            buildPlaneCtmFace(quads, sprite, Direction.SOUTH, P1, xMin, xMax,
                    nb.up(), nb.down(), cLeftOnSouth, cRightOnSouth,
                    nb.upWest(), nb.upEast(), nb.downWest(), nb.downEast());
            // NORTH face (-Z at P0): left = EAST (1 - xMax), right = WEST (1 - xMin)
            buildPlaneCtmFace(quads, sprite, Direction.NORTH, P0, 1.0f - xMax, 1.0f - xMin,
                    nb.up(), nb.down(), cRightOnSouth, cLeftOnSouth,
                    nb.upEast(), nb.upWest(), nb.downEast(), nb.downWest());
            // Exposed thin rim edges
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, xMin, 1.0f, P0, xMax, 1.0f, P1);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, xMin, 0.0f, P0, xMax, 0.0f, P1);
            if (!cLeftOnSouth) addBoxFace(quads, sprite, Direction.WEST, xMin, 0.0f, P0, xMin, 1.0f, P1);
            if (!cRightOnSouth) addBoxFace(quads, sprite, Direction.EAST, xMax, 0.0f, P0, xMax, 1.0f, P1);
            return List.copyOf(quads);
        }

        if (hasNS && !hasEW) {
            // Flat N-S pane sheet spanning [P0..P1, 0..1, zMin..zMax]
            float zMin = north ? 0.0f : P0;
            float zMax = south ? 1.0f : P1;
            boolean cNorth = north && nb.selfNorth();
            boolean cSouth = south && nb.selfSouth();
            // WEST face (-X at P0): left = NORTH (zMin), right = SOUTH (zMax)
            buildPlaneCtmFace(quads, sprite, Direction.WEST, P0, zMin, zMax,
                    nb.up(), nb.down(), cNorth, cSouth,
                    nb.upNorth(), nb.upSouth(), nb.downNorth(), nb.downSouth());
            // EAST face (+X at P1): left = SOUTH (1 - zMax), right = NORTH (1 - zMin)
            buildPlaneCtmFace(quads, sprite, Direction.EAST, P1, 1.0f - zMax, 1.0f - zMin,
                    nb.up(), nb.down(), cSouth, cNorth,
                    nb.upSouth(), nb.upNorth(), nb.downSouth(), nb.downNorth());
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, P0, 1.0f, zMin, P1, 1.0f, zMax);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, P0, 0.0f, zMin, P1, 0.0f, zMax);
            if (!cNorth) addBoxFace(quads, sprite, Direction.NORTH, P0, 0.0f, zMin, P1, 1.0f, zMin);
            if (!cSouth) addBoxFace(quads, sprite, Direction.SOUTH, P0, 0.0f, zMax, P1, 1.0f, zMax);
            return List.copyOf(quads);
        }

        // L / T / + Corner or Junction: render non-overlapping center post + active arms cleanly
        if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, P0, 1.0f, P0, P1, 1.0f, P1);
        if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, P0, 0.0f, P0, P1, 0.0f, P1);
        if (!north) addBoxFace(quads, sprite, Direction.NORTH, P0, 0.0f, P0, P1, 1.0f, P0);
        if (!south) addBoxFace(quads, sprite, Direction.SOUTH, P0, 0.0f, P1, P1, 1.0f, P1);
        if (!west) addBoxFace(quads, sprite, Direction.WEST, P0, 0.0f, P0, P0, 1.0f, P1);
        if (!east) addBoxFace(quads, sprite, Direction.EAST, P1, 0.0f, P0, P1, 1.0f, P1);

        if (west) {
            boolean cW = nb.selfWest();
            buildPlaneCtmFace(quads, sprite, Direction.SOUTH, P1, 0.0f, P0,
                    nb.up(), nb.down(), cW, true, nb.upWest(), nb.up(), nb.downWest(), nb.down());
            buildPlaneCtmFace(quads, sprite, Direction.NORTH, P0, 1.0f - P0, 1.0f,
                    nb.up(), nb.down(), true, cW, nb.up(), nb.upWest(), nb.down(), nb.downWest());
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, 0.0f, 1.0f, P0, P0, 1.0f, P1);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, 0.0f, 0.0f, P0, P0, 0.0f, P1);
            if (!cW) addBoxFace(quads, sprite, Direction.WEST, 0.0f, 0.0f, P0, 0.0f, 1.0f, P1);
        }
        if (east) {
            boolean cE = nb.selfEast();
            buildPlaneCtmFace(quads, sprite, Direction.SOUTH, P1, P1, 1.0f,
                    nb.up(), nb.down(), true, cE, nb.up(), nb.upEast(), nb.down(), nb.downEast());
            buildPlaneCtmFace(quads, sprite, Direction.NORTH, P0, 0.0f, 1.0f - P1,
                    nb.up(), nb.down(), cE, true, nb.upEast(), nb.up(), nb.downEast(), nb.down());
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, P1, 1.0f, P0, 1.0f, 1.0f, P1);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, P1, 0.0f, P0, 1.0f, 0.0f, P1);
            if (!cE) addBoxFace(quads, sprite, Direction.EAST, 1.0f, 0.0f, P0, 1.0f, 1.0f, P1);
        }
        if (north) {
            boolean cN = nb.selfNorth();
            buildPlaneCtmFace(quads, sprite, Direction.WEST, P0, 0.0f, P0,
                    nb.up(), nb.down(), cN, true, nb.upNorth(), nb.up(), nb.downNorth(), nb.down());
            buildPlaneCtmFace(quads, sprite, Direction.EAST, P1, 1.0f - P0, 1.0f,
                    nb.up(), nb.down(), true, cN, nb.up(), nb.upNorth(), nb.down(), nb.downNorth());
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, P0, 1.0f, 0.0f, P1, 1.0f, P0);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, P0, 0.0f, 0.0f, P1, 0.0f, P0);
            if (!cN) addBoxFace(quads, sprite, Direction.NORTH, P0, 0.0f, 0.0f, P1, 1.0f, 0.0f);
        }
        if (south) {
            boolean cS = nb.selfSouth();
            buildPlaneCtmFace(quads, sprite, Direction.WEST, P0, P1, 1.0f,
                    nb.up(), nb.down(), true, cS, nb.up(), nb.upSouth(), nb.down(), nb.downSouth());
            buildPlaneCtmFace(quads, sprite, Direction.EAST, P1, 0.0f, 1.0f - P1,
                    nb.up(), nb.down(), cS, true, nb.upSouth(), nb.up(), nb.downSouth(), nb.down());
            if (!nb.up()) addBoxFace(quads, sprite, Direction.UP, P0, 1.0f, P1, P1, 1.0f, 1.0f);
            if (!nb.down()) addBoxFace(quads, sprite, Direction.DOWN, P0, 0.0f, P1, P1, 0.0f, 1.0f);
            if (!cS) addBoxFace(quads, sprite, Direction.SOUTH, P0, 0.0f, 1.0f, P1, 1.0f, 1.0f);
        }

        return List.copyOf(quads);
    }

    private static void buildPostQuads(List<BakedQuad> quads, TextureAtlasSprite sprite, boolean up, boolean down) {
        if (!up) addBoxFace(quads, sprite, Direction.UP, P0, 1.0f, P0, P1, 1.0f, P1);
        if (!down) addBoxFace(quads, sprite, Direction.DOWN, P0, 0.0f, P0, P1, 0.0f, P1);
        addBoxFace(quads, sprite, Direction.NORTH, P0, 0.0f, P0, P1, 1.0f, P0);
        addBoxFace(quads, sprite, Direction.SOUTH, P0, 0.0f, P1, P1, 1.0f, P1);
        addBoxFace(quads, sprite, Direction.WEST, P0, 0.0f, P0, P0, 1.0f, P1);
        addBoxFace(quads, sprite, Direction.EAST, P1, 0.0f, P0, P1, 1.0f, P1);
    }

    private static void buildPlaneCtmFace(
            List<BakedQuad> quads,
            TextureAtlasSprite sprite,
            Direction face,
            float planeCoord,
            float uMin, float uMax,
            boolean up, boolean down, boolean left, boolean right,
            boolean upLeft, boolean upRight, boolean downLeft, boolean downRight
    ) {
        float span = uMax - uMin;
        if (span <= 0.001f) {
            return;
        }
        float cL = Math.min(C, span * 0.5f);
        float cR = Math.min(C, span * 0.5f);
        float bL = Math.min(B, span);
        float bR = Math.min(B, span);

        // Top border
        if (!up) {
            if (uMin + cL < uMax - cR) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin + cL, 0f, uMax - cR, B, C, 0f, 1f - C, B);
            }
            if (left) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 0f, uMin + cL, B, C, 0f, C + cL, B);
            }
            if (right) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - cR, 0f, uMax, B, C, 0f, C + cR, B);
            }
        }
        // Bottom border
        if (!down) {
            if (uMin + cL < uMax - cR) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin + cL, 1f - B, uMax - cR, 1f, C, 1f - B, 1f - C, 1f);
            }
            if (left) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 1f - B, uMin + cL, 1f, C, 1f - B, C + cL, 1f);
            }
            if (right) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - cR, 1f - B, uMax, 1f, C, 1f - B, C + cR, 1f);
            }
        }
        // Left border
        if (!left) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, C, uMin + bL, 1f - C, 0f, C, B, 1f - C);
            if (up) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 0f, uMin + bL, C, 0f, C, B, C + C);
            }
            if (down) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 1f - C, uMin + bL, 1f, 0f, C, B, C + C);
            }
        }
        // Right border
        if (!right) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - bR, C, uMax, 1f - C, 1f - B, C, 1f, 1f - C);
            if (up) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - bR, 0f, uMax, C, 1f - B, C, 1f, C + C);
            }
            if (down) {
                addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - bR, 1f - C, uMax, 1f, 1f - B, C, 1f, C + C);
            }
        }

        // Outer decorative corners & inner L-corners
        if (!up && !left) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 0f, uMin + cL, C, 0f, 0f, cL, C);
        } else if (up && left && !upLeft) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 0f, uMin + bL, B, 0f, 0f, B, B);
        }

        if (!up && !right) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - cR, 0f, uMax, C, 1f - cR, 0f, 1f, C);
        } else if (up && right && !upRight) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - bR, 0f, uMax, B, 1f - B, 0f, 1f, B);
        }

        if (!down && !left) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 1f - C, uMin + cL, 1f, 0f, 1f - C, cL, 1f);
        } else if (down && left && !downLeft) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMin, 1f - B, uMin + bL, 1f, 0f, 1f - B, B, 1f);
        }

        if (!down && !right) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - cR, 1f - C, uMax, 1f, 1f - cR, 1f - C, 1f, 1f);
        } else if (down && right && !downRight) {
            addPlaneSubQuad(quads, face, planeCoord, sprite, uMax - bR, 1f - B, uMax, 1f, 1f - B, 1f - B, 1f, 1f);
        }
    }

    private static void addPlaneSubQuad(
            List<BakedQuad> out,
            Direction face,
            float planeCoord,
            TextureAtlasSprite sprite,
            float u0, float v0, float u1, float v1,
            float texU0, float texV0, float texU1, float texV1
    ) {
        float su0 = sprite.getU(texU0);
        float su1 = sprite.getU(texU1);
        float sv0 = sprite.getV(texV0);
        float sv1 = sprite.getV(texV1);

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(face);
        baker.setTintIndex(-1);
        baker.setShade(true);

        float nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();
        float yTop = 1.0f - v0;
        float yBot = 1.0f - v1;

        switch (face) {
            case SOUTH -> {
                putVertex(baker, u0, yTop, planeCoord, su0, sv0, nx, ny, nz);
                putVertex(baker, u0, yBot, planeCoord, su0, sv1, nx, ny, nz);
                putVertex(baker, u1, yBot, planeCoord, su1, sv1, nx, ny, nz);
                putVertex(baker, u1, yTop, planeCoord, su1, sv0, nx, ny, nz);
            }
            case NORTH -> {
                float x0 = 1.0f - u0;
                float x1 = 1.0f - u1;
                putVertex(baker, x0, yTop, planeCoord, su0, sv0, nx, ny, nz);
                putVertex(baker, x0, yBot, planeCoord, su0, sv1, nx, ny, nz);
                putVertex(baker, x1, yBot, planeCoord, su1, sv1, nx, ny, nz);
                putVertex(baker, x1, yTop, planeCoord, su1, sv0, nx, ny, nz);
            }
            case WEST -> {
                putVertex(baker, planeCoord, yTop, u0, su0, sv0, nx, ny, nz);
                putVertex(baker, planeCoord, yBot, u0, su0, sv1, nx, ny, nz);
                putVertex(baker, planeCoord, yBot, u1, su1, sv1, nx, ny, nz);
                putVertex(baker, planeCoord, yTop, u1, su1, sv0, nx, ny, nz);
            }
            case EAST -> {
                float z0 = 1.0f - u0;
                float z1 = 1.0f - u1;
                putVertex(baker, planeCoord, yTop, z0, su0, sv0, nx, ny, nz);
                putVertex(baker, planeCoord, yBot, z0, su0, sv1, nx, ny, nz);
                putVertex(baker, planeCoord, yBot, z1, su1, sv1, nx, ny, nz);
                putVertex(baker, planeCoord, yTop, z1, su1, sv0, nx, ny, nz);
            }
            default -> {
                return;
            }
        }
        out.add(baker.bakeQuad());
    }

    /** Emits a thin 2/16-wide rim strip face using the frame border region of the Riuri texture. */
    private static void addBoxFace(
            List<BakedQuad> out,
            TextureAtlasSprite sprite,
            Direction face,
            float x0, float y0, float z0,
            float x1, float y1, float z1
    ) {
        float su0 = sprite.getU(0.0f);
        float su1 = sprite.getU(B);
        float sv0 = sprite.getV(C);
        float sv1 = sprite.getV(1.0f - C);

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(face);
        baker.setTintIndex(-1);
        baker.setShade(true);

        float nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();
        switch (face) {
            case UP -> {
                putVertex(baker, x0, y1, z0, su0, sv0, nx, ny, nz);
                putVertex(baker, x0, y1, z1, su0, sv1, nx, ny, nz);
                putVertex(baker, x1, y1, z1, su1, sv1, nx, ny, nz);
                putVertex(baker, x1, y1, z0, su1, sv0, nx, ny, nz);
            }
            case DOWN -> {
                putVertex(baker, x0, y0, z1, su0, sv0, nx, ny, nz);
                putVertex(baker, x0, y0, z0, su0, sv1, nx, ny, nz);
                putVertex(baker, x1, y0, z0, su1, sv1, nx, ny, nz);
                putVertex(baker, x1, y0, z1, su1, sv0, nx, ny, nz);
            }
            case NORTH -> {
                putVertex(baker, x1, y1, z0, su0, sv0, nx, ny, nz);
                putVertex(baker, x1, y0, z0, su0, sv1, nx, ny, nz);
                putVertex(baker, x0, y0, z0, su1, sv1, nx, ny, nz);
                putVertex(baker, x0, y1, z0, su1, sv0, nx, ny, nz);
            }
            case SOUTH -> {
                putVertex(baker, x0, y1, z1, su0, sv0, nx, ny, nz);
                putVertex(baker, x0, y0, z1, su0, sv1, nx, ny, nz);
                putVertex(baker, x1, y0, z1, su1, sv1, nx, ny, nz);
                putVertex(baker, x1, y1, z1, su1, sv0, nx, ny, nz);
            }
            case WEST -> {
                putVertex(baker, x0, y1, z0, su0, sv0, nx, ny, nz);
                putVertex(baker, x0, y0, z0, su0, sv1, nx, ny, nz);
                putVertex(baker, x0, y0, z1, su1, sv1, nx, ny, nz);
                putVertex(baker, x0, y1, z1, su1, sv0, nx, ny, nz);
            }
            case EAST -> {
                putVertex(baker, x1, y1, z1, su0, sv0, nx, ny, nz);
                putVertex(baker, x1, y0, z1, su0, sv1, nx, ny, nz);
                putVertex(baker, x1, y0, z0, su1, sv1, nx, ny, nz);
                putVertex(baker, x1, y1, z0, su1, sv0, nx, ny, nz);
            }
        }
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
}
