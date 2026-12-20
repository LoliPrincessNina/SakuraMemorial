package com.loliprincessnina.sakuramemorial.block;

import com.loliprincessnina.sakuramemorial.block.entity.ModBlockEntities;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraEnergyCellBlockEntity;
import com.loliprincessnina.sakuramemorial.item.SakuraEnergyCellBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * GUI-less AE2 ME network energy storage cell mirroring AE2's Dense Energy Cell,
 * with 5 fullness visual stages (0..4) and stored-AE NBT preservation on drop/place.
 */
public class SakuraEnergyCellBlock extends Block implements EntityBlock {

    public static final int MAX_FULLNESS = 4;
    public static final IntegerProperty FULLNESS = IntegerProperty.create("fullness", 0, MAX_FULLNESS);
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");

    private final SakuraEnergyCellTier tier;

    public SakuraEnergyCellBlock(SakuraEnergyCellTier tier) {
        super(BlockBehaviour.Properties.of()
                .strength(5.0F, 12.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .mapColor(MapColor.COLOR_PINK)
                .lightLevel(state -> state.getValue(ONLINE) ? state.getValue(FULLNESS) * 2 : 0));
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FULLNESS, 0)
                .setValue(ONLINE, false));
    }

    public SakuraEnergyCellTier getTier() {
        return tier;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FULLNESS, ONLINE);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraEnergyCellBlockEntity cell) {
            if (placer instanceof Player player) {
                cell.getMainNode().setOwningPlayer(player);
            }
            double stored = SakuraEnergyCellBlockItem.getStoredEnergy(stack);
            if (stored > 0.0) {
                cell.setStoredPower(stored);
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack drop = new ItemStack(this);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof SakuraEnergyCellBlockEntity cell) {
            double stored = cell.getAECurrentPower();
            if (stored > 0.0) {
                SakuraEnergyCellBlockItem.setStoredEnergy(drop, stored, tier.getMaxPower());
            }
        }
        return List.of(drop);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SakuraEnergyCellBlockEntity(ModBlockEntities.getEnergyCellType(tier), pos, state, tier);
    }
}
