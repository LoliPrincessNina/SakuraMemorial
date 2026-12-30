package com.sakurarina.sakuramemorial.worldgen.processor;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.item.ModItems;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom {@link StructureProcessor} for the End Tree of Miracles:
 * <ul>
 *   <li>Marks all Sakura/Astral storage blocks as {@code from_structure = true}.</li>
 *   <li>Initializes the workshop Astral Pedestal with a rotating Sakura Memorial Alloy.</li>
 *   <li>Populates all AE2 {@code cable_bus} nodes with Pink ME Smart Cables linking the workshop machines.</li>
 *   <li>Randomizes Pink Petals counts and facings around the moss meadow for organic lushness.</li>
 *   <li>Attaches the vanilla {@code sakuramemorial:chests/tree_of_miracles} loot table
 *       (lazy generation on first open) to the workshop chest.</li>
 * </ul>
 */
public final class TreeOfMiraclesProcessor extends StructureProcessor {

    public static final TreeOfMiraclesProcessor INSTANCE = new TreeOfMiraclesProcessor();
    public static final MapCodec<TreeOfMiraclesProcessor> CODEC = MapCodec.unit(INSTANCE);

    private static final long SALT = 0x5A4B_0404_2026L;
    private static final ResourceLocation CABLE_BUS_ID = ResourceLocation.parse("ae2:cable_bus");
    private static final Direction[] HORIZONTALS = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private TreeOfMiraclesProcessor() {
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.TREE_OF_MIRACLES_PROCESSOR.get();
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
                        new ItemStack(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1),
                        true,
                        registries
                );
            } else if (CABLE_BUS_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
                nbt = StructureLootUtil.createPinkSmartCableNbt();
            } else if (state.is(Blocks.PINK_PETALS)) {
                state = state
                        .setValue(PinkPetalsBlock.AMOUNT, 1 + rand.nextInt(4))
                        .setValue(PinkPetalsBlock.FACING, HORIZONTALS[rand.nextInt(HORIZONTALS.length)]);
            } else if (state.is(Blocks.CHEST)) {
                nbt = StructureLootUtil.createLootTableChestNbt(
                        nbt,
                        ModLootTables.TREE_OF_MIRACLES_CHEST,
                        rand.nextLong()
                );
            }

            result.add(new StructureTemplate.StructureBlockInfo(info.pos(), state, nbt));
        }
        return result;
    }
}
