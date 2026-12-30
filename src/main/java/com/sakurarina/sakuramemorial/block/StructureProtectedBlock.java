package com.sakurarina.sakuramemorial.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Storage block variant supporting the hidden {@code from_structure} anti-cheese state property.
 * <ul>
 *   <li>Player-placed blocks default to {@code from_structure = false} and drop normally.</li>
 *   <li>Worldgen structures set {@code from_structure = true}; its loot table drops nothing
 *       (even under Silk Touch or explosions) and wrench/omni-tool dismantling is blocked.</li>
 * </ul>
 */
public class StructureProtectedBlock extends Block {

    public static final BooleanProperty FROM_STRUCTURE = BooleanProperty.create("from_structure");

    public StructureProtectedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FROM_STRUCTURE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FROM_STRUCTURE);
    }

    public static boolean isFromStructure(BlockState state) {
        return state != null && state.hasProperty(FROM_STRUCTURE) && state.getValue(FROM_STRUCTURE);
    }

    public static BlockState markFromStructure(BlockState state) {
        if (state != null && state.hasProperty(FROM_STRUCTURE) && !state.getValue(FROM_STRUCTURE)) {
            return state.setValue(FROM_STRUCTURE, true);
        }
        return state;
    }
}
