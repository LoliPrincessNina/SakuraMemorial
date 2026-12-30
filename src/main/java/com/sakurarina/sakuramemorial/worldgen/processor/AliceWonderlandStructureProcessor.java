package com.sakurarina.sakuramemorial.worldgen.processor;

import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.sakurarina.sakuramemorial.worldgen.StructureLootUtil;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Parameterized {@link StructureProcessor} shared by all four Alice in Wonderland landmarks.
 * Marks protected storage blocks with {@code from_structure = true} and lazily attaches
 * the landmark's chest {@link LootTable}.
 */
public final class AliceWonderlandStructureProcessor extends StructureProcessor {

    public static final MapCodec<AliceWonderlandStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceKey.codec(Registries.LOOT_TABLE)
                            .fieldOf("chest_loot")
                            .forGetter(p -> p.chestLoot)
            ).apply(instance, AliceWonderlandStructureProcessor::new));

    private static final long SALT = 0xA11CE_2026_0001L;

    private final ResourceKey<LootTable> chestLoot;

    public AliceWonderlandStructureProcessor(ResourceKey<LootTable> chestLoot) {
        this.chestLoot = chestLoot;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.ALICE_WONDERLAND_PROCESSOR.get();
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
        RandomSource rand = StructureLootUtil.deterministicRandom(serverLevel, offset, SALT ^ chestLoot.location().hashCode());
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos);
        List<BlockPos> keyholeDoors = new ArrayList<>();
        for (StructureTemplate.StructureBlockInfo info : result) {
            if (info.state().isAir()) {
                continue;
            }
            if (info.state().is(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_KEYHOLE_DOOR.get())) {
                keyholeDoors.add(info.pos());
            }
        }
        for (int i = 0; i < result.size(); i++) {
            StructureTemplate.StructureBlockInfo info = result.get(i);
            if (info.state().isAir()) {
                continue;
            }
            BlockState state = StructureProtectedBlock.markFromStructure(info.state());
            if (state.is(com.sakurarina.sakuramemorial.block.ModBlocks.CHESS_PROMOTION_PEDESTAL.get())) {
                state = state.setValue(com.sakurarina.sakuramemorial.block.ChessPromotionPedestalBlock.TRIAL_ACTIVE, true);
            }
            CompoundTag nbt = info.nbt();
            if (state.is(Blocks.CHEST)) {
                boolean nearKeyhole = false;
                for (BlockPos doorPos : keyholeDoors) {
                    int dist = Math.abs(info.pos().getX() - doorPos.getX())
                            + Math.abs(info.pos().getY() - doorPos.getY())
                            + Math.abs(info.pos().getZ() - doorPos.getZ());
                    if (dist <= 8) {
                        nearKeyhole = true;
                        break;
                    }
                }
                ResourceKey<LootTable> loot = this.chestLoot;
                if (nearKeyhole) {
                    String path = this.chestLoot.location().getPath();
                    if (path.contains("white_rabbit_house")) {
                        loot = com.sakurarina.sakuramemorial.worldgen.ModLootTables.WHITE_RABBIT_KEYHOLE_VAULT_CHEST;
                    } else if (path.contains("queen_croquet_palace")) {
                        loot = com.sakurarina.sakuramemorial.worldgen.ModLootTables.QUEEN_KEYHOLE_VAULT_CHEST;
                    } else {
                        loot = com.sakurarina.sakuramemorial.worldgen.ModLootTables.WONDERLAND_KEYHOLE_VAULT_CHEST;
                    }
                }
                nbt = StructureLootUtil.createLootTableChestNbt(nbt, loot, rand.nextLong());
            }
            if (state != info.state() || nbt != info.nbt()) {
                result.set(i, new StructureTemplate.StructureBlockInfo(info.pos(), state, nbt));
            }
        }
        return result;
    }
}
