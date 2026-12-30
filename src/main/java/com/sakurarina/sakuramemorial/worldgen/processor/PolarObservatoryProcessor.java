package com.sakurarina.sakuramemorial.worldgen.processor;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.worldgen.ModLootTables;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.sakurarina.sakuramemorial.worldgen.StructureLootUtil;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom {@link StructureProcessor} for the Overworld Polar Observatory:
 * <ul>
 *   <li>Initializes the Astral Pedestal with a rotating Glacial Aether Bucket (renders as miniature fluid block).</li>
 *   <li>Randomly fills the AE2 Sky Stone Tank with 0 / 1,000 / 2,000 / 3,000 / 4,000 mB (20% each) Glacial Aether.</li>
 *   <li>Attaches the vanilla {@code sakuramemorial:chests/polar_observatory} loot table
 *       (lazy generation on first open) to the monitoring corner chest.</li>
 * </ul>
 */
public final class PolarObservatoryProcessor extends StructureProcessor {

    public static final PolarObservatoryProcessor INSTANCE = new PolarObservatoryProcessor();
    public static final MapCodec<PolarObservatoryProcessor> CODEC = MapCodec.unit(INSTANCE);

    private static final long SALT = 0x5A4B_0202_2026L;
    private static final ResourceLocation SKY_STONE_TANK_ID = ResourceLocation.parse("ae2:sky_stone_tank");

    private PolarObservatoryProcessor() {
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.POLAR_OBSERVATORY_PROCESSOR.get();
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

        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos.size());
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            BlockState state = StructureProtectedBlock.markFromStructure(info.state());
            CompoundTag nbt = info.nbt();

            if (state.is(ModBlocks.ASTRAL_PEDESTAL.get())) {
                nbt = StructureLootUtil.createAstralPedestalNbt(
                        new ItemStack(ModFluids.GLACIAL_AETHER.bucket().get(), 1),
                        true,
                        registries
                );
            } else if (SKY_STONE_TANK_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
                int buckets = rand.nextInt(5); // 20% each: 0, 1, 2, 3, 4 buckets (0..4,000 mB)
                nbt = StructureLootUtil.createSkyStoneTankNbt(
                        ModFluids.GLACIAL_AETHER.source().get(),
                        buckets * 1000,
                        registries
                );
            } else if (state.is(Blocks.CHEST)) {
                nbt = StructureLootUtil.createLootTableChestNbt(
                        nbt,
                        ModLootTables.POLAR_OBSERVATORY_CHEST,
                        rand.nextLong()
                );
            }

            result.add(new StructureTemplate.StructureBlockInfo(info.pos(), state, nbt));
        }
        return result;
    }
}
