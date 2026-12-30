package com.sakurarina.sakuramemorial.worldgen;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;

/**
 * {@link TemplateStructurePiece} implementation with NeoForge {@link PieceBeardifierModifier}
 * support (for exact {@code groundLevelDelta} with {@code beard_thin} smoothing),
 * multi-segment vertical stacking support ({@code isUpperSegment} disables terrain bearding
 * and subterranean under-fill for upper segments), and dimension-specific foundation supports.
 */
public final class SakuraTemplateStructurePiece extends TemplateStructurePiece implements PieceBeardifierModifier {

    private final Rotation rotation;
    private final int groundLevelDelta;
    private final SakuraTemplateStructure.PlacementMode placementMode;
    private final ResourceLocation processorListId;
    private final boolean isUpperSegment;
    private int spawnedResidentsMask = 0;

    public SakuraTemplateStructurePiece(
            StructureTemplateManager templateManager,
            ResourceLocation templateId,
            BlockPos pos,
            Rotation rotation,
            int groundLevelDelta,
            SakuraTemplateStructure.PlacementMode placementMode,
            ResourceLocation processorListId,
            StructureProcessorList processorList,
            boolean isUpperSegment
    ) {
        super(
                ModWorldgen.SAKURA_TEMPLATE_PIECE.get(),
                isUpperSegment ? 1 : 0,
                templateManager,
                templateId,
                templateId.toString(),
                makeSettings(rotation, processorList),
                pos
        );
        this.rotation = rotation;
        this.groundLevelDelta = groundLevelDelta;
        this.placementMode = placementMode;
        this.processorListId = processorListId;
        this.isUpperSegment = isUpperSegment;
    }

    public SakuraTemplateStructurePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(
                ModWorldgen.SAKURA_TEMPLATE_PIECE.get(),
                tag,
                context.structureTemplateManager(),
                loc -> makeSettings(
                        Rotation.valueOf(tag.getString("Rot")),
                        resolveProcessors(context, ResourceLocation.parse(tag.getString("ProcList")))
                )
        );
        this.rotation = Rotation.valueOf(tag.getString("Rot"));
        this.groundLevelDelta = tag.getInt("GroundDelta");
        this.placementMode = parseMode(tag.getString("PlaceMode"));
        this.processorListId = ResourceLocation.parse(tag.getString("ProcList"));
        this.isUpperSegment = tag.getBoolean("IsUpper");
        this.spawnedResidentsMask = tag.getInt("SpawnMask");
    }

    private static SakuraTemplateStructure.PlacementMode parseMode(String raw) {
        for (SakuraTemplateStructure.PlacementMode m : SakuraTemplateStructure.PlacementMode.values()) {
            if (m.getSerializedName().equals(raw)) {
                return m;
            }
        }
        return SakuraTemplateStructure.PlacementMode.OVERWORLD_SURFACE;
    }

    private static StructureProcessorList resolveProcessors(
            StructurePieceSerializationContext context,
            ResourceLocation id
    ) {
        return context.registryAccess()
                .lookup(Registries.PROCESSOR_LIST)
                .flatMap(reg -> reg.get(ResourceKey.create(Registries.PROCESSOR_LIST, id)))
                .map(net.minecraft.core.Holder::value)
                .orElse(new StructureProcessorList(java.util.List.of()));
    }

    private static StructurePlaceSettings makeSettings(Rotation rotation, StructureProcessorList processorList) {
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(true)
                .setKnownShape(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        if (processorList != null) {
            for (StructureProcessor proc : processorList.list()) {
                settings.addProcessor(proc);
            }
        }
        return settings;
    }

    @Override
    protected ResourceLocation makeTemplateLocation() {
        return ResourceLocation.parse(this.templateName);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Rot", this.rotation.name());
        tag.putInt("GroundDelta", this.groundLevelDelta);
        tag.putString("PlaceMode", this.placementMode.getSerializedName());
        tag.putString("ProcList", this.processorListId.toString());
        tag.putBoolean("IsUpper", this.isUpperSegment);
        tag.putInt("SpawnMask", this.spawnedResidentsMask);
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        // All block & container customization is handled cleanly by custom StructureProcessors
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox box,
            ChunkPos chunkPos,
            BlockPos pos
    ) {
        super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
        if (!this.isUpperSegment) {
            fillFoundationSupports(level, random, box);
            registerWonderlandKeyholeVault(level);
            spawnWonderlandResidents(level, box);
        }
    }

    private record ResidentSlot(BlockPos localPos, int kind, int suit) {
        // kind: 0=WhiteRabbit, 1=MadHatter, 2=MarchHare, 3=BlueCaterpillar, 4=CheshireCat, 5=CardSoldier
    }

    private java.util.List<ResidentSlot> getWonderlandResidents() {
        if (this.templateName.endsWith("white_rabbit_house")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(12, 2, 23), 0, 0)
            );
        }
        if (this.templateName.endsWith("mad_tea_party_pavilion")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(6, 3, 9), 1, 0),
                    new ResidentSlot(new BlockPos(13, 3, 7), 2, 0),
                    new ResidentSlot(new BlockPos(16, 3, 11), 10, 0)
            );
        }
        if (this.templateName.endsWith("caterpillar_mushroom_sanctuary")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(11, 13, 11), 3, 0),
                    new ResidentSlot(new BlockPos(16, 14, 10), 4, 0)
            );
        }
        if (this.templateName.endsWith("queen_croquet_palace")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(64, 3, 18), 5, 0),
                    new ResidentSlot(new BlockPos(72, 3, 18), 5, 1),
                    new ResidentSlot(new BlockPos(64, 3, 46), 5, 2),
                    new ResidentSlot(new BlockPos(72, 3, 46), 5, 3),
                    new ResidentSlot(new BlockPos(63, 5, 78), 5, 0),
                    new ResidentSlot(new BlockPos(73, 5, 78), 5, 1),
                    new ResidentSlot(new BlockPos(56, 5, 112), 5, 2),
                    new ResidentSlot(new BlockPos(80, 5, 112), 5, 3),
                    new ResidentSlot(new BlockPos(68, 8, 134), 6, 0)
            );
        }
        if (this.templateName.endsWith("jabberwock_tumtum_lair")) {
            return java.util.List.of(new ResidentSlot(new BlockPos(15, 3, 20), 7, 0));
        }
        if (this.templateName.endsWith("looking_glass_chess_board")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(8, 3, 22), 8, 0),
                    new ResidentSlot(new BlockPos(14, 3, 22), 8, 1),
                    new ResidentSlot(new BlockPos(20, 3, 22), 8, 2),
                    new ResidentSlot(new BlockPos(7, 3, 29), 14, 0),
                    new ResidentSlot(new BlockPos(21, 3, 29), 15, 0)
            );
        }
        if (this.templateName.endsWith("humpty_high_wall")) {
            return java.util.List.of(new ResidentSlot(new BlockPos(14, 12, 9), 9, 0));
        }
        if (this.templateName.endsWith("pool_of_tears")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(5, 5, 14), 11, 0),
                    new ResidentSlot(new BlockPos(23, 5, 14), 11, 0)
            );
        }
        if (this.templateName.endsWith("lobster_quadrille_cove")) {
            return java.util.List.of(
                    new ResidentSlot(new BlockPos(12, 4, 10), 12, 0),
                    new ResidentSlot(new BlockPos(18, 4, 10), 13, 0)
            );
        }
        return java.util.List.of();
    }

    private void registerWonderlandKeyholeVault(WorldGenLevel level) {
        net.minecraft.server.level.ServerLevel serverLevel = level.getLevel();
        var vaultData = com.sakurarina.sakuramemorial.worlddata.WonderlandKeyholeVaultSavedData.get(serverLevel);
        if (this.templateName.endsWith("white_rabbit_house")) {
            BlockPos min = transformLocal(new BlockPos(18, 1, 9));
            BlockPos max = transformLocal(new BlockPos(25, 6, 14));
            vaultData.registerVaultIfAbsent(
                    BoundingBox.fromCorners(min, max),
                    transformLocal(new BlockPos(18, 2, 13)),
                    transformLocal(new BlockPos(23, 2, 12)),
                    transformLocal(new BlockPos(17, 2, 13))
            );
        } else if (this.templateName.endsWith("queen_croquet_palace")) {
            BlockPos min = transformLocal(new BlockPos(32, 5, 131));
            BlockPos max = transformLocal(new BlockPos(38, 15, 139));
            vaultData.registerVaultIfAbsent(
                    BoundingBox.fromCorners(min, max),
                    transformLocal(new BlockPos(38, 5, 135)),
                    transformLocal(new BlockPos(33, 5, 135)),
                    transformLocal(new BlockPos(39, 5, 135))
            );
        }
    }

    private BlockPos transformLocal(BlockPos local) {
        return net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
                .transform(local, Mirror.NONE, this.rotation, BlockPos.ZERO)
                .offset(this.templatePosition);
    }

    private void spawnWonderlandResidents(WorldGenLevel level, BoundingBox box) {
        net.minecraft.server.level.ServerLevel serverLevel = level.getLevel();
        java.util.UUID castleId = null;
        if (this.templateName.endsWith("queen_croquet_palace")) {
            var castle = com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData
                    .get(serverLevel)
                    .getOrRegisterCastle(this.templatePosition, this.rotation, this.boundingBox);
            castleId = castle.castleId;
        }
        java.util.List<ResidentSlot> slots = getWonderlandResidents();
        if (slots.isEmpty()) {
            return;
        }
        for (int i = 0; i < slots.size(); i++) {
            int bit = 1 << i;
            if ((this.spawnedResidentsMask & bit) != 0) {
                continue;
            }
            ResidentSlot slot = slots.get(i);
            BlockPos worldPos = net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
                    .transform(slot.localPos(), Mirror.NONE, this.rotation, BlockPos.ZERO)
                    .offset(this.templatePosition);
            if (!box.isInside(worldPos)) {
                continue;
            }
            this.spawnedResidentsMask |= bit;
            net.minecraft.world.entity.Mob mob = switch (slot.kind()) {
                case 0 -> com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_RABBIT.get().create(serverLevel);
                case 1 -> com.sakurarina.sakuramemorial.entity.ModEntities.MAD_HATTER.get().create(serverLevel);
                case 2 -> com.sakurarina.sakuramemorial.entity.ModEntities.MARCH_HARE.get().create(serverLevel);
                case 3 -> com.sakurarina.sakuramemorial.entity.ModEntities.BLUE_CATERPILLAR.get().create(serverLevel);
                case 4 -> com.sakurarina.sakuramemorial.entity.ModEntities.CHESHIRE_CAT.get().create(serverLevel);
                case 5 -> {
                    var cs = com.sakurarina.sakuramemorial.entity.ModEntities.CARD_SOLDIER.get().create(serverLevel);
                    if (cs != null) {
                        cs.setSuit(slot.suit());
                    }
                    yield cs;
                }
                case 6 -> {
                    var queen = com.sakurarina.sakuramemorial.entity.ModEntities.QUEEN_OF_HEARTS.get().create(serverLevel);
                    if (queen != null && castleId != null) {
                        queen.bindToCastle(castleId);
                        var sd = com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData.get(serverLevel);
                        var rec = sd.getCastleById(castleId);
                        if (rec != null) {
                            rec.activeQueenId = queen.getUUID();
                            sd.setDirty();
                        }
                    }
                    yield queen;
                }
                case 7 -> com.sakurarina.sakuramemorial.entity.ModEntities.JABBERWOCK.get().create(serverLevel);
                case 8 -> {
                    var cp = com.sakurarina.sakuramemorial.entity.ModEntities.CHESS_PIECE.get().create(serverLevel);
                    if (cp != null) {
                        cp.setRole(slot.suit());
                        cp.setBlackSide(true);
                    }
                    yield cp;
                }
                case 9 -> com.sakurarina.sakuramemorial.entity.ModEntities.HUMPTY_DUMPTY.get().create(serverLevel);
                case 10 -> com.sakurarina.sakuramemorial.entity.ModEntities.DORMOUSE.get().create(serverLevel);
                case 11 -> com.sakurarina.sakuramemorial.entity.ModEntities.DODO.get().create(serverLevel);
                case 12 -> com.sakurarina.sakuramemorial.entity.ModEntities.MOCK_TURTLE.get().create(serverLevel);
                case 13 -> com.sakurarina.sakuramemorial.entity.ModEntities.GRYPHON.get().create(serverLevel);
                case 14 -> com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_QUEEN.get().create(serverLevel);
                case 15 -> com.sakurarina.sakuramemorial.entity.ModEntities.RED_QUEEN.get().create(serverLevel);
                default -> null;
            };
            if (mob != null) {
                mob.moveTo(worldPos.getX() + 0.5, worldPos.getY(), worldPos.getZ() + 0.5, 0.0F, 0.0F);
                mob.setPersistenceRequired();
                BlockPos homePos = (slot.kind() == 0 && this.templateName.endsWith("white_rabbit_house"))
                        ? transformLocal(new BlockPos(12, 2, 13))
                        : worldPos;
                int homeRadius = (slot.kind() == 0 && this.templateName.endsWith("white_rabbit_house"))
                        ? 12
                        : getResidentHomeRadius(slot.kind());
                com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.bindHome(
                        mob, homePos, homeRadius);
                level.addFreshEntityWithPassengers(mob);
            }
        }
    }

    private static int getResidentHomeRadius(int kind) {
        return switch (kind) {
            case 9 -> 2;   // Humpty Dumpty on narrow wall coping
            case 3 -> 4;   // Blue Caterpillar on mushroom cap
            case 4 -> 6;   // Cheshire Cat on sanctuary perch
            case 0 -> 8;   // White Rabbit at cottage
            case 1, 2, 10 -> 8; // Mad Hatter, March Hare, Dormouse at tea party pavilion
            case 12, 13 -> 9;   // Mock Turtle, Gryphon at lobster cove
            case 11 -> 10;      // Dodo at Pool of Tears
            case 8, 14, 15 -> 11; // Chess pieces, White Queen, Red Queen at chessboard
            case 7 -> 12;       // Jabberwock at Tumtum lair
            case 5 -> 14;       // Card Soldiers at Queen's castle
            case 6 -> 36;       // Queen of Hearts in cathedral arena
            default -> 12;
        };
    }

    /**
     * Extends natural support columns beneath the lowest solid footprint blocks of the structure
     * when spawning on steep mountain ridges, Nether lava shores, or End island rims.
     */
    private void fillFoundationSupports(WorldGenLevel level, RandomSource random, BoundingBox box) {
        int baseY = this.boundingBox.minY();
        int minX = Math.max(this.boundingBox.minX(), box.minX());
        int maxX = Math.min(this.boundingBox.maxX(), box.maxX());
        int minZ = Math.max(this.boundingBox.minZ(), box.minZ());
        int maxZ = Math.min(this.boundingBox.maxZ(), box.maxZ());

        int maxDepth = switch (this.placementMode) {
            case NETHER_SHELF -> 18;
            case END_ISLAND -> 14;
            case OVERWORLD_SURFACE -> this.templateName.endsWith("queen_croquet_palace") ? 26 : 14;
        };

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                // Find lowest solid structural block within the bottom 4 layers (handles curved ship hull & tree roots)
                int lowestSolidY = Integer.MIN_VALUE;
                int scanTop = Math.min(this.boundingBox.maxY(), baseY + 3);
                for (int y = baseY; y <= scanTop; y++) {
                    cursor.set(x, y, z);
                    BlockState st = level.getBlockState(cursor);
                    if (!st.isAir() && st.getFluidState().isEmpty() && st.isSolidRender(level, cursor)) {
                        lowestSolidY = y;
                        break;
                    }
                }
                if (lowestSolidY == Integer.MIN_VALUE) {
                    continue;
                }

                for (int depth = 1; depth <= maxDepth; depth++) {
                    int fillY = lowestSolidY - depth;
                    if (fillY <= level.getMinBuildHeight()) {
                        break;
                    }
                    cursor.set(x, fillY, z);
                    BlockState existing = level.getBlockState(cursor);
                    if (!existing.isAir() && existing.getFluidState().isEmpty() && existing.isSolidRender(level, cursor)) {
                        break;
                    }
                    BlockState filler = chooseSupportFiller(x, fillY, z);
                    level.setBlock(cursor, filler, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private BlockState chooseSupportFiller(int x, int y, int z) {
        return switch (this.placementMode) {
            case NETHER_SHELF -> ((x * 31 + z * 17 + y) & 3) == 0
                    ? Blocks.BASALT.defaultBlockState()
                    : Blocks.NETHERRACK.defaultBlockState();
            case END_ISLAND -> Blocks.END_STONE.defaultBlockState();
            case OVERWORLD_SURFACE -> levelFillerForOverworld();
        };
    }

    private BlockState levelFillerForOverworld() {
        if (this.templateName.endsWith("polar_observatory")) {
            return Blocks.QUARTZ_BRICKS.defaultBlockState();
        }
        if (this.templateName.endsWith("white_rabbit_house")
                || this.templateName.endsWith("mad_tea_party_pavilion")
                || this.templateName.endsWith("queen_croquet_palace")
                || this.templateName.endsWith("looking_glass_chess_board")
                || this.templateName.endsWith("humpty_high_wall")) {
            return ModBlocks.WONDERLAND_STONE_BRICKS.get().defaultBlockState();
        }
        if (this.templateName.endsWith("caterpillar_mushroom_sanctuary")
                || this.templateName.endsWith("jabberwock_tumtum_lair")
                || this.templateName.endsWith("pool_of_tears")
                || this.templateName.endsWith("lobster_quadrille_cove")) {
            return ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        }
        return ModBlocks.SAKURA_TILES.get().defaultBlockState();
    }

    // ==================== PieceBeardifierModifier ====================

    @Override
    public BoundingBox getBeardifierBox() {
        return this.boundingBox;
    }

    @Override
    public TerrainAdjustment getTerrainAdjustment() {
        if (this.isUpperSegment || this.placementMode == SakuraTemplateStructure.PlacementMode.NETHER_SHELF) {
            return TerrainAdjustment.NONE;
        }
        return TerrainAdjustment.BEARD_THIN;
    }

    @Override
    public int getGroundLevelDelta() {
        return this.groundLevelDelta;
    }
}
