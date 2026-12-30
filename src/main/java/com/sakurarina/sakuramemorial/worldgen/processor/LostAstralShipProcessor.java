package com.sakurarina.sakuramemorial.worldgen.processor;

import appeng.api.orientation.IOrientationStrategy;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.worldgen.ModLootTables;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.sakurarina.sakuramemorial.worldgen.StructureLootUtil;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Custom {@link StructureProcessor} for the Nether Lost Astral Ship (41 x 17 x 19 star-cruiser wreck):
 * <ul>
 *   <li>Marks all Astral/Sakura protected storage blocks (including {@code enlightened_astral_block})
 *       as {@code from_structure = true}.</li>
 *   <li>Applies dramatic crash damage: ~42% Astral Tiles -&gt; Cracked Astral Tiles replacement PLUS
 *       clustered outer-hull air breaches &amp; ragged surface erosion strictly outside protected functional/walkway zones.</li>
 *   <li>Initializes the bridge Astral Pedestal with a rotating AE2 ME Annihilation Plane.</li>
 *   <li>Attaches the vanilla {@code sakuramemorial:chests/lost_astral_ship} loot table (lazy generation)
 *       strictly to the single {@code minecraft:chest} (leaving all trapped chests &amp; barrels strictly empty).</li>
 * </ul>
 */
public final class LostAstralShipProcessor extends StructureProcessor {

    public static final LostAstralShipProcessor INSTANCE = new LostAstralShipProcessor();
    public static final MapCodec<LostAstralShipProcessor> CODEC = MapCodec.unit(INSTANCE);

    private static final long SALT = 0x5A4B_0303_2026L;
    private static final ResourceLocation CHARGER_ID = ResourceLocation.parse("ae2:charger");

    private LostAstralShipProcessor() {
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.LOST_ASTRAL_SHIP_PROCESSOR.get();
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            ServerLevelAccessor serverLevel,
            BlockPos offset,
            BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
            List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
            StructurePlaceSettings settings
    ) {
        RandomSource rand = StructureLootUtil.deterministicRandom(serverLevel, offset, SALT);
        HolderLookup.Provider registries = serverLevel.registryAccess();

        // Pick 3 deterministic crash-impact gash centers per ship seed (on upper/side exterior hull)
        int[][] craters = new int[3][4]; // {x, y, z, radiusSq}
        craters[0] = new int[]{
                StructureLootUtil.nextIntInclusive(rand, 8, 16),
                StructureLootUtil.nextIntInclusive(rand, 7, 11),
                rand.nextBoolean() ? 3 : 15,
                StructureLootUtil.nextIntInclusive(rand, 9, 15)
        };
        craters[1] = new int[]{
                StructureLootUtil.nextIntInclusive(rand, 18, 28),
                StructureLootUtil.nextIntInclusive(rand, 8, 12),
                rand.nextBoolean() ? 2 : 16,
                StructureLootUtil.nextIntInclusive(rand, 11, 18)
        };
        craters[2] = new int[]{
                StructureLootUtil.nextIntInclusive(rand, 25, 34),
                StructureLootUtil.nextIntInclusive(rand, 10, 14),
                StructureLootUtil.nextIntInclusive(rand, 6, 12),
                StructureLootUtil.nextIntInclusive(rand, 9, 15)
        };

        // Pass 1: mark every template-local coordinate near functional blocks, doors, or lamp redstone as non-breachable
        Set<BlockPos> protectedLocal = new HashSet<>();
        for (int i = 0; i < processedBlockInfos.size(); i++) {
            BlockState st = processedBlockInfos.get(i).state();
            if (isFunctionalOrProtectedAnchor(st)) {
                BlockPos lp = i < originalBlockInfos.size() ? originalBlockInfos.get(i).pos() : null;
                if (lp != null) {
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                protectedLocal.add(lp.offset(dx, dy, dz));
                            }
                        }
                    }
                }
            }
        }

        // Pass 2: apply anti-cheese tags, heavy battle damage (air breaches + 42% cracked tiles), pedestal & chest loot
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos.size());
        for (int i = 0; i < processedBlockInfos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = processedBlockInfos.get(i);
            BlockPos localPos = i < originalBlockInfos.size() ? originalBlockInfos.get(i).pos() : null;
            BlockState state = StructureProtectedBlock.markFromStructure(info.state());
            CompoundTag nbt = info.nbt();

            // AE2's AEBaseBlock does not override Block#rotate/mirror, so explicitly rotate ae2:charger
            // relative to its backing North wall (local Z=2 -> inward aisle facing = SOUTH) under structure Rotation/Mirror!
            if (CHARGER_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
                Direction inwardFacing = settings.getRotation().rotate(settings.getMirror().mirror(Direction.SOUTH));
                state = IOrientationStrategy.get(state).setOrientation(state, inwardFacing, Direction.UP);
            }

            if (localPos != null && isErodibleHullBlock(state) && !protectedLocal.contains(localPos)
                    && shouldBreachToAir(localPos, craters, rand)) {
                result.add(new StructureTemplate.StructureBlockInfo(info.pos(), Blocks.AIR.defaultBlockState(), null));
                continue;
            }

            if (state.is(ModBlocks.ASTRAL_TILES.get()) && rand.nextFloat() < 0.42F) {
                state = ModBlocks.CRACKED_ASTRAL_TILES.get().defaultBlockState();
            } else if (state.is(ModBlocks.ASTRAL_PEDESTAL.get())) {
                nbt = StructureLootUtil.createAstralPedestalNbt(
                        StructureLootUtil.resolveStack("ae2:annihilation_plane", 1),
                        true,
                        registries
                );
            } else if (state.is(Blocks.CHEST)) {
                // Strictly only minecraft:chest receives the LootTable (trapped_chest & barrel remain completely empty)
                nbt = StructureLootUtil.createLootTableChestNbt(
                        nbt,
                        ModLootTables.LOST_ASTRAL_SHIP_CHEST,
                        rand.nextLong()
                );
            }

            result.add(new StructureTemplate.StructureBlockInfo(info.pos(), state, nbt));
        }
        return result;
    }

    private static boolean isFunctionalOrProtectedAnchor(BlockState state) {
        if (state.is(ModBlocks.ASTRAL_DOOR.get())
                || state.is(ModBlocks.ASTRAL_PEDESTAL.get())
                || state.is(ModBlocks.STARDUST_MONOLITH.get())
                || state.is(ModBlocks.GLACIAL_PRISM_LAMP.get())
                || state.is(Blocks.REDSTONE_BLOCK)
                || state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.LEVER)
                || state.is(Blocks.STONE_BUTTON)
                || state.is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
                || state.is(ModBlocks.ASTRAL_TRAPDOOR.get())
                || state.is(ModBlocks.SAKURA_TRAPDOOR.get())) {
            return true;
        }
        return CHARGER_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private static boolean isErodibleHullBlock(BlockState state) {
        return state.is(ModBlocks.ASTRAL_TILES.get())
                || state.is(ModBlocks.CRACKED_ASTRAL_TILES.get())
                || state.is(ModBlocks.ASTRAL_BLOCK.get())
                || state.is(ModBlocks.ASTRAL_SLAB.get())
                || state.is(ModBlocks.ASTRAL_STAIRS.get())
                || state.is(ModBlocks.ASTRAL_PILLAR.get())
                || state.is(ModBlocks.CHISELED_ASTRAL_BLOCK.get())
                || state.is(ModBlocks.SAKURA_MEMORIAL_RIURI.get());
    }

    private static boolean shouldBreachToAir(BlockPos localPos, int[][] craters, RandomSource rand) {
        int lx = localPos.getX();
        int ly = localPos.getY();
        int lz = localPos.getZ();

        // Never erode the lower keel, main walkable floor deck, passenger seats (Y <= 4), or forward panoramic glass
        if (ly <= 4 || (lx <= 5 && ly <= 6)) {
            return false;
        }
        // Keep internal corridor divider ribs (X=13, X=25) structurally intact except high ceiling tears
        if ((lx == 13 || lx == 25) && ly <= 8) {
            return false;
        }

        // 1. Check crash impact gash craters (high localized breach probability for dramatic torn-open holes!)
        for (int[] c : craters) {
            int dx = lx - c[0];
            int dy = ly - c[1];
            int dz = lz - c[2];
            int distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= c[3]) {
                float p = (distSq <= c[3] / 2) ? 0.72F : 0.42F;
                if (rand.nextFloat() < p) {
                    return true;
                }
            }
        }

        // 2. General exterior battle-damage flaking on upper hull, shattered canopy, dorsal plating, and wing strakes
        boolean isOuterShell = (ly >= 9) || (lz <= 3 || lz >= 15) || (lx >= 34 && ly >= 6);
        if (!isOuterShell) {
            return false;
        }

        // Higher flaking on upper dorsal armor & outer fins, moderate raggedness on side hull plates
        float baseChance = (ly >= 11 || lz <= 1 || lz >= 17) ? 0.24F : 0.14F;
        return rand.nextFloat() < baseChance;
    }
}
