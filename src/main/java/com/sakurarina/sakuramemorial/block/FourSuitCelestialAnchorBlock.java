package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.FourSuitCelestialAnchorBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Four-Suit Celestial Anchor — ME-connected device that consumes one-time differentiated
 * 4-suit blocks (♥♠♦♣) to change or lock this dimension's time and weather.
 * While locked, only continuous AE/t upkeep is consumed (no repeated block drain).
 */
public class FourSuitCelestialAnchorBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");
    public static final MapCodec<FourSuitCelestialAnchorBlock> CODEC =
            simpleCodec(FourSuitCelestialAnchorBlock::new);

    public FourSuitCelestialAnchorBlock() {
        this(Properties.of()
                .strength(4.5f, 12.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .mapColor(MapColor.COLOR_RED)
                .lightLevel(s -> s.getValue(ONLINE) && s.getValue(LOCKED) ? 13 : (s.getValue(ONLINE) ? 6 : 0)));
    }

    public FourSuitCelestialAnchorBlock(Properties props) {
        super(props);
        registerDefaultState(this.stateDefinition.any()
                .setValue(ONLINE, false)
                .setValue(LOCKED, false));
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
        builder.add(ONLINE, LOCKED);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof FourSuitCelestialAnchorBlockEntity be) {
            be.getMainNode().setOwningPlayer(player);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        boolean wrenchActive = !stack.isEmpty() && stack.is(SakuraMemorialPatternProviderBlock.WRENCH_TAG)
                && (!(stack.getItem() instanceof CosmiliteOmniToolItem) || CosmiliteOmniToolItem.getData(stack).wrench());
        if (wrenchActive && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(this));
                level.removeBlock(pos, false);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof FourSuitCelestialAnchorBlockEntity be) {
            sp.openMenu(be, buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof FourSuitCelestialAnchorBlockEntity be) {
            be.dropContents();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FourSuitCelestialAnchorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ModBlockEntities.FOUR_SUIT_CELESTIAL_ANCHOR.get(),
                FourSuitCelestialAnchorBlockEntity::serverTick);
    }
}
