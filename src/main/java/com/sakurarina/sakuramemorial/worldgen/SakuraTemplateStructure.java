package com.sakurarina.sakuramemorial.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Dimension-aware modular template {@link Structure} supporting Overworld surface landmarks,
 * Nether interior cavern/lava-shore wrecks, and End outer island monuments — including
 * vertical stacking ({@code upper_template} + {@code upper_y_offset}) and multi-directional
 * modular attachments ({@code attached_pieces}) such as the 8-direction umbrella canopy wings
 * of the 75-block-tall Tree of Miracles.
 */
public final class SakuraTemplateStructure extends Structure {

    public record AttachedPiece(ResourceLocation template, int offsetX, int offsetY, int offsetZ) {
        public static final Codec<AttachedPiece> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("template").forGetter(AttachedPiece::template),
                Codec.INT.fieldOf("offset_x").forGetter(AttachedPiece::offsetX),
                Codec.INT.fieldOf("offset_y").forGetter(AttachedPiece::offsetY),
                Codec.INT.fieldOf("offset_z").forGetter(AttachedPiece::offsetZ)
        ).apply(instance, AttachedPiece::new));
    }

    public enum PlacementMode implements StringRepresentable {
        OVERWORLD_SURFACE("overworld_surface"),
        NETHER_SHELF("nether_shelf"),
        END_ISLAND("end_island");

        public static final Codec<PlacementMode> CODEC = StringRepresentable.fromEnum(PlacementMode::values);

        private final String name;

        PlacementMode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<SakuraTemplateStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("template").forGetter(s -> s.template),
            ResourceLocation.CODEC.optionalFieldOf("upper_template").forGetter(s -> s.upperTemplate),
            Codec.INT.optionalFieldOf("upper_y_offset", 0).forGetter(s -> s.upperYOffset),
            AttachedPiece.CODEC.listOf().optionalFieldOf("attached_pieces", List.of()).forGetter(s -> s.attachedPieces),
            PlacementMode.CODEC.fieldOf("placement_mode").forGetter(s -> s.placementMode),
            Codec.INT.optionalFieldOf("ground_level_delta", 3).forGetter(s -> s.groundLevelDelta),
            StructureProcessorType.LIST_CODEC.fieldOf("processors").forGetter(s -> s.processors)
    ).apply(instance, SakuraTemplateStructure::new));

    private final ResourceLocation template;
    private final Optional<ResourceLocation> upperTemplate;
    private final int upperYOffset;
    private final List<AttachedPiece> attachedPieces;
    private final PlacementMode placementMode;
    private final int groundLevelDelta;
    private final Holder<StructureProcessorList> processors;

    public SakuraTemplateStructure(
            StructureSettings settings,
            ResourceLocation template,
            PlacementMode placementMode,
            int groundLevelDelta,
            Holder<StructureProcessorList> processors
    ) {
        this(settings, template, Optional.empty(), 0, List.of(), placementMode, groundLevelDelta, processors);
    }

    public SakuraTemplateStructure(
            StructureSettings settings,
            ResourceLocation template,
            Optional<ResourceLocation> upperTemplate,
            int upperYOffset,
            List<AttachedPiece> attachedPieces,
            PlacementMode placementMode,
            int groundLevelDelta,
            Holder<StructureProcessorList> processors
    ) {
        super(settings);
        this.template = template;
        this.upperTemplate = upperTemplate;
        this.upperYOffset = upperYOffset;
        this.attachedPieces = List.copyOf(attachedPieces);
        this.placementMode = placementMode;
        this.groundLevelDelta = groundLevelDelta;
        this.processors = processors;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!com.sakurarina.sakuramemorial.config.SakuraCommonConfig.isStructureAllowed(this.template)) {
            return Optional.empty();
        }
        Rotation rotation = Rotation.getRandom(context.random());
        StructureTemplate structureTemplate = context.structureTemplateManager().getOrCreate(template);
        Vec3i rawSize = structureTemplate.getSize();
        int sizeX = Math.max(1, rawSize.getX());
        int sizeZ = Math.max(1, rawSize.getZ());
        int sizeY = Math.max(1, rawSize.getY());

        int totalHeight = sizeY;
        if (upperTemplate.isPresent()) {
            Vec3i upperSize = context.structureTemplateManager().getOrCreate(upperTemplate.get()).getSize();
            totalHeight = Math.max(totalHeight, upperYOffset + Math.max(1, upperSize.getY()));
        }
        for (AttachedPiece ap : attachedPieces) {
            Vec3i apSize = context.structureTemplateManager().getOrCreate(ap.template()).getSize();
            totalHeight = Math.max(totalHeight, ap.offsetY() + Math.max(1, apSize.getY()));
        }

        ChunkPos chunkPos = context.chunkPos();
        BlockPos rawCornerA = StructureTemplate.transform(BlockPos.ZERO, Mirror.NONE, rotation, BlockPos.ZERO);
        BlockPos rawCornerB = StructureTemplate.transform(new BlockPos(sizeX - 1, 0, sizeZ - 1), Mirror.NONE, rotation, BlockPos.ZERO);
        int rawCenterX = (rawCornerA.getX() + rawCornerB.getX()) / 2;
        int rawCenterZ = (rawCornerA.getZ() + rawCornerB.getZ()) / 2;
        int originX = chunkPos.getMiddleBlockX() - rawCenterX;
        int originZ = chunkPos.getMiddleBlockZ() - rawCenterZ;

        // Compute world footprint bounds accounting for StructureTemplate rotation around (0,0,0)
        BlockPos cornerA = rawCornerA.offset(originX, 0, originZ);
        BlockPos cornerB = rawCornerB.offset(originX, 0, originZ);
        int minX = Math.min(cornerA.getX(), cornerB.getX());
        int maxX = Math.max(cornerA.getX(), cornerB.getX());
        int minZ = Math.min(cornerA.getZ(), cornerB.getZ());
        int maxZ = Math.max(cornerA.getZ(), cornerB.getZ());
        int centerX = (minX + maxX) / 2;
        int centerZ = (minZ + maxZ) / 2;

        // Fast O(1) biome pre-check before running expensive 3D density/heightmap scans during /locate
        int probeY = switch (placementMode) {
            case NETHER_SHELF, END_ISLAND -> 64;
            case OVERWORLD_SURFACE -> context.chunkGenerator().getSeaLevel();
        };
        if (!context.validBiome().test(context.chunkGenerator().getBiomeSource().getNoiseBiome(
                net.minecraft.core.QuartPos.fromBlock(centerX),
                net.minecraft.core.QuartPos.fromBlock(probeY),
                net.minecraft.core.QuartPos.fromBlock(centerZ),
                context.randomState().sampler()))) {
            return Optional.empty();
        }

        Optional<Integer> targetSurfaceY = switch (placementMode) {
            case OVERWORLD_SURFACE -> findOverworldSurfaceY(context, minX, maxX, minZ, maxZ, centerX, centerZ);
            case NETHER_SHELF -> findNetherShelfY(context, minX, maxX, minZ, maxZ, centerX, centerZ, totalHeight);
            case END_ISLAND -> findEndIslandSurfaceY(context, centerX, centerZ);
        };

        if (targetSurfaceY.isEmpty()) {
            return Optional.empty();
        }

        int placeY = targetSurfaceY.get() - groundLevelDelta;
        if (placeY < context.heightAccessor().getMinBuildHeight() + 2
                || placeY + totalHeight > context.heightAccessor().getMaxBuildHeight() - 4) {
            return Optional.empty();
        }

        BlockPos startPos = new BlockPos(originX, placeY, originZ);
        ResourceLocation processorListId = processors.unwrapKey()
                .map(ResourceKey::location)
                .orElse(ModWorldgen.id("empty"));

        return Optional.of(new GenerationStub(startPos, builder -> {
            builder.addPiece(new SakuraTemplateStructurePiece(
                    context.structureTemplateManager(),
                    template,
                    startPos,
                    rotation,
                    groundLevelDelta,
                    placementMode,
                    processorListId,
                    processors.value(),
                    false
            ));
            upperTemplate.ifPresent(upperId -> builder.addPiece(new SakuraTemplateStructurePiece(
                    context.structureTemplateManager(),
                    upperId,
                    startPos.above(upperYOffset),
                    rotation,
                    0,
                    placementMode,
                    processorListId,
                    processors.value(),
                    true
            )));
            for (AttachedPiece ap : attachedPieces) {
                BlockPos rotatedOffset = StructureTemplate.transform(
                        new BlockPos(ap.offsetX(), ap.offsetY(), ap.offsetZ()),
                        Mirror.NONE,
                        rotation,
                        BlockPos.ZERO
                );
                builder.addPiece(new SakuraTemplateStructurePiece(
                        context.structureTemplateManager(),
                        ap.template(),
                        startPos.offset(rotatedOffset),
                        rotation,
                        0,
                        placementMode,
                        processorListId,
                        processors.value(),
                        true
                ));
            }
        }));
    }

    private Optional<Integer> findOverworldSurfaceY(
            GenerationContext context,
            int minX, int maxX, int minZ, int maxZ,
            int centerX, int centerZ
    ) {
        int spanX = Math.max(4, maxX - minX);
        int spanZ = Math.max(4, maxZ - minZ);
        int midPadX = spanX / 4;
        int midPadZ = spanZ / 4;

        int[][] corePts = {
                {centerX, centerZ},
                {minX + midPadX, minZ + midPadZ},
                {maxX - midPadX, minZ + midPadZ},
                {minX + midPadX, maxZ - midPadZ},
                {maxX - midPadX, maxZ - midPadZ}
        };

        int[] heights = new int[corePts.length];
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int i = 0; i < corePts.length; i++) {
            int[] pt = corePts[i];
            int surface = context.chunkGenerator().getFirstOccupiedHeight(
                    pt[0], pt[1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int oceanFloor = context.chunkGenerator().getFirstOccupiedHeight(
                    pt[0], pt[1], Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            if (surface > oceanFloor + 1) {
                return Optional.empty();
            }
            if (surface < context.chunkGenerator().getSeaLevel() - 1) {
                return Optional.empty();
            }
            heights[i] = surface;
            minY = Math.min(minY, surface);
            maxY = Math.max(maxY, surface);
        }

        boolean largeFootprint = Math.max(spanX, spanZ) >= 100;
        int maxAllowedDelta = largeFootprint ? 22 : 14;
        if (maxY - minY > maxAllowedDelta) {
            return Optional.empty();
        }
        Arrays.sort(heights);
        return Optional.of(heights[largeFootprint ? 2 : 1] + 1);
    }

    private Optional<Integer> findNetherShelfY(
            GenerationContext context,
            int minX, int maxX, int minZ, int maxZ,
            int centerX, int centerZ,
            int structureHeight
    ) {
        int requiredHeadroom = Math.min(13, Math.max(8, structureHeight - groundLevelDelta));
        NoiseColumn centerCol = context.chunkGenerator().getBaseColumn(
                centerX, centerZ, context.heightAccessor(), context.randomState());

        int bestSolidY = -1;
        int bestLavaShoreY = -1;

        for (int y = 32; y <= 92; y++) {
            BlockState below = centerCol.getBlock(y - 1);
            BlockState at = centerCol.getBlock(y);
            boolean solidFloor = !below.isAir() && below.getFluidState().isEmpty();
            boolean lavaFloor = !below.getFluidState().isEmpty();
            if (!solidFloor && !lavaFloor) {
                continue;
            }
            if (!at.isAir()) {
                continue;
            }

            boolean hasHeadroom = true;
            for (int dy = 0; dy < requiredHeadroom; dy++) {
                BlockState above = centerCol.getBlock(y + dy);
                if (!above.isAir()) {
                    hasHeadroom = false;
                    break;
                }
            }
            if (!hasHeadroom) {
                continue;
            }

            if (solidFloor) {
                int openMid = countOpenNetherHullPoints(context, minX, maxX, minZ, maxZ, y);
                if (openMid >= 2) {
                    bestSolidY = y;
                    break;
                }
            } else if (lavaFloor && y <= 35 && bestLavaShoreY < 0) {
                if (countSolidNetherHullPoints(context, minX, maxX, minZ, maxZ, y) >= 1) {
                    bestLavaShoreY = y;
                }
            }
        }

        if (bestSolidY > 0) {
            return Optional.of(bestSolidY);
        }
        if (bestLavaShoreY > 0) {
            return Optional.of(bestLavaShoreY);
        }
        return Optional.empty();
    }

    private int countOpenNetherHullPoints(GenerationContext context, int minX, int maxX, int minZ, int maxZ, int y) {
        int padX = Math.max(2, (maxX - minX) / 4);
        int padZ = Math.max(2, (maxZ - minZ) / 4);
        int[][] pts = {
                {minX + padX, minZ + padZ},
                {maxX - padX, minZ + padZ},
                {minX + padX, maxZ - padZ},
                {maxX - padX, maxZ - padZ}
        };
        int open = 0;
        for (int[] pt : pts) {
            NoiseColumn col = context.chunkGenerator().getBaseColumn(
                    pt[0], pt[1], context.heightAccessor(), context.randomState());
            if (col.getBlock(y + 2).isAir() && col.getBlock(y + 5).isAir()) {
                open++;
            }
        }
        return open;
    }

    private int countSolidNetherHullPoints(GenerationContext context, int minX, int maxX, int minZ, int maxZ, int y) {
        int padX = Math.max(2, (maxX - minX) / 4);
        int padZ = Math.max(2, (maxZ - minZ) / 4);
        int[][] pts = {
                {minX + padX, minZ + padZ},
                {maxX - padX, minZ + padZ},
                {minX + padX, maxZ - padZ},
                {maxX - padX, maxZ - padZ}
        };
        int solid = 0;
        for (int[] pt : pts) {
            NoiseColumn col = context.chunkGenerator().getBaseColumn(
                    pt[0], pt[1], context.heightAccessor(), context.randomState());
            BlockState below = col.getBlock(y - 1);
            if (!below.isAir() && below.getFluidState().isEmpty() && col.getBlock(y + 2).isAir()) {
                solid++;
            }
        }
        return solid;
    }

    private Optional<Integer> findEndIslandSurfaceY(
            GenerationContext context,
            int centerX, int centerZ
    ) {
        int r = 10;
        int d = 7;
        int[][] samplePts = {
                {centerX, centerZ},
                {centerX + r, centerZ},
                {centerX - r, centerZ},
                {centerX, centerZ + r},
                {centerX, centerZ - r},
                {centerX + d, centerZ + d},
                {centerX - d, centerZ + d},
                {centerX + d, centerZ - d},
                {centerX - d, centerZ - d}
        };

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int[] pt : samplePts) {
            int y = context.chunkGenerator().getFirstOccupiedHeight(
                    pt[0], pt[1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (y < 52) {
                return Optional.empty();
            }
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }

        if (maxY - minY > 9) {
            return Optional.empty();
        }
        return Optional.of(minY + 1);
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.SAKURA_TEMPLATE.get();
    }
}
