package com.sakurarina.sakuramemorial.worldgen.processor;

import com.sakurarina.sakuramemorial.block.BuddingSakuraCrystalBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.worldgen.ModLootTables;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.sakurarina.sakuramemorial.worldgen.StructureLootUtil;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom {@link StructureProcessor} for the Overworld Sakura Memorial Hall:
 * <ul>
 *   <li>Marks all Sakura/Astral storage blocks as {@code from_structure = true}.</li>
 *   <li>Initializes the central Astral Pedestal with a rotating single-use Memorial Staff.</li>
 *   <li>Rolls random budding crystal slots (25% each: Flawed / Chipped / Damaged / Crystal Block)
 *       and grows random crystal buds/clusters (20% each: Air / Small / Medium / Large / Cluster)
 *       on exposed faces of every resulting budding crystal block.</li>
 *   <li>Attaches the vanilla {@code sakuramemorial:chests/sakura_memorial_hall} loot table
 *       (lazy generation on first open) to the archive chest.</li>
 * </ul>
 */
public final class SakuraMemorialHallProcessor extends StructureProcessor {

    public static final SakuraMemorialHallProcessor INSTANCE = new SakuraMemorialHallProcessor();
    public static final MapCodec<SakuraMemorialHallProcessor> CODEC = MapCodec.unit(INSTANCE);

    private static final long SALT = 0x5A4B_0101_2026L;

    private SakuraMemorialHallProcessor() {
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.SAKURA_MEMORIAL_HALL_PROCESSOR.get();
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

        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos);
        Map<BlockPos, Integer> localPosToIndex = new HashMap<>(result.size() * 2);
        List<BlockPos> buddingLocalPositions = new ArrayList<>();

        // Pass 1: anti-cheese tag, pedestal NBT, chest loot, and rolling random budding crystal slots
        for (int i = 0; i < result.size(); i++) {
            StructureTemplate.StructureBlockInfo info = result.get(i);
            BlockPos localPos = i < originalBlockInfos.size() ? originalBlockInfos.get(i).pos() : null;
            if (localPos != null) {
                localPosToIndex.put(localPos, i);
            }

            BlockState state = StructureProtectedBlock.markFromStructure(info.state());
            CompoundTag nbt = info.nbt();

            if (state.is(ModBlocks.ASTRAL_PEDESTAL.get())) {
                nbt = StructureLootUtil.createAstralPedestalNbt(
                        StructureLootUtil.createSingleUseMemorialStaff(),
                        true,
                        registries
                );
            } else if (state.is(Blocks.CHEST)) {
                nbt = StructureLootUtil.createLootTableChestNbt(
                        nbt,
                        ModLootTables.SAKURA_MEMORIAL_HALL_CHEST,
                        rand.nextLong()
                );
            } else if (state.is(ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get())) {
                // Template uses FLAWED_BUDDING_SAKURA_CRYSTAL as the marker for random budding slots
                int roll = rand.nextInt(4);
                state = switch (roll) {
                    case 0 -> ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState();
                    case 1 -> ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState();
                    case 2 -> ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState();
                    default -> ModBlocks.SAKURA_CRYSTAL_BLOCK.get().defaultBlockState();
                };
            }

            if (state != info.state() || nbt != info.nbt()) {
                result.set(i, new StructureTemplate.StructureBlockInfo(info.pos(), state, nbt));
            }

            if (localPos != null && state.getBlock() instanceof BuddingSakuraCrystalBlock) {
                buddingLocalPositions.add(localPos);
            }
        }

        // Pass 2: for every budding crystal block, inspect exposed template-local air faces and roll growth
        for (BlockPos buddingLocal : buddingLocalPositions) {
            for (Direction dir : Direction.values()) {
                BlockPos adjLocal = buddingLocal.relative(dir);
                Integer adjIdx = localPosToIndex.get(adjLocal);
                if (adjIdx == null) {
                    continue;
                }
                StructureTemplate.StructureBlockInfo adjInfo = result.get(adjIdx);
                if (!adjInfo.state().isAir()) {
                    continue;
                }

                // 20% equal chance for each of the 5 growth states: Air / Small / Medium / Large / Cluster
                int growthRoll = rand.nextInt(5);
                if (growthRoll == 0) {
                    continue;
                }
                BlockState budState = switch (growthRoll) {
                    case 1 -> ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get().defaultBlockState();
                    case 2 -> ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get().defaultBlockState();
                    case 3 -> ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get().defaultBlockState();
                    default -> ModBlocks.SAKURA_CRYSTAL_CLUSTER.get().defaultBlockState();
                };
                budState = budState.setValue(AmethystClusterBlock.FACING, dir);
                result.set(adjIdx, new StructureTemplate.StructureBlockInfo(adjInfo.pos(), budState, null));
            }
        }

        return result;
    }
}
