package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.AstralSpireEnergyCellBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.item.AstralSpireEnergyCellBlockItem;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Block for the 14 Astral Convergence Spire energy cells (Sakura ~ Genesis AE &amp; FE).
 * Preserves stored energy via 1.21.1 {@code DataComponents} on break/place (T1–T6) and syncs
 * {@link #ONLINE} seamlessly with the Spire controller across back and side functional walls.
 */
public class AstralSpireEnergyCellBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<AstralSpireEnergyCellBlock> CODEC = simpleCodec(props ->
            new AstralSpireEnergyCellBlock(AstralSpireCellTier.AE_SAKURA, props));

    private final AstralSpireCellTier tier;

    public AstralSpireEnergyCellBlock(AstralSpireCellTier tier) {
        this(tier, BlockBehaviour.Properties.of()
                .strength(15.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.COLOR_PURPLE)
                .lightLevel(state -> state.getValue(ONLINE) ? 12 : 0));
    }

    public AstralSpireEnergyCellBlock(AstralSpireCellTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any().setValue(ONLINE, false));
    }

    public AstralSpireCellTier getTier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ONLINE);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
            if (!tier.isGenesis()) {
                long stored = AstralSpireEnergyCellBlockItem.getStoredEnergy(stack, tier);
                if (stored > 0L) {
                    cell.setStoredEnergy(stored);
                }
            }
            cell.notifyNearbyControllers();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
            if (cell.tryOpenLinkedControllerGui(player)) {
                return InteractionResult.CONSUME;
            }
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack drop = new ItemStack(this);
        if (!tier.isGenesis()) {
            BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (be instanceof AstralSpireEnergyCellBlockEntity cell) {
                long stored = cell.getStoredEnergy();
                if (stored > 0L) {
                    AstralSpireEnergyCellBlockItem.setStoredEnergy(drop, stored, tier);
                }
            }
        }
        return List.of(drop);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof AstralSpireEnergyCellBlockEntity cell) {
            cell.notifyControllerOnRemoval();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AstralSpireEnergyCellBlockEntity(ModBlockEntities.getSpireEnergyCellType(tier), pos, state, tier);
    }
}
