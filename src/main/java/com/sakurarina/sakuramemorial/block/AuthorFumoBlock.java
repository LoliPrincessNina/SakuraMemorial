package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.AuthorFumoBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Interactive sitting 3D Author Fumo plushie inspired by AE2LT/ECOP Fumos.
 * Right-click toggles smooth spinning + bounce; sneak + right-click bounces
 * only.
 */
public class AuthorFumoBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final MapCodec<AuthorFumoBlock> CODEC = simpleCodec(AuthorFumoBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 13.8, 13.0);

    @Nullable
    private final ResourceLocation fixedSkinTexture;
    private final boolean hasWitchHat;

    public AuthorFumoBlock() {
        this((ResourceLocation) null, false);
    }

    public AuthorFumoBlock(@Nullable ResourceLocation fixedSkinTexture) {
        this(fixedSkinTexture, false);
    }

    public AuthorFumoBlock(@Nullable ResourceLocation fixedSkinTexture, boolean hasWitchHat) {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PINK)
                .strength(0.75F, 6.0F)
                .sound(SoundType.WOOL)
                .noOcclusion(), fixedSkinTexture, hasWitchHat);
    }

    public AuthorFumoBlock(Properties properties) {
        this(properties, null, false);
    }

    public AuthorFumoBlock(Properties properties, @Nullable ResourceLocation fixedSkinTexture, boolean hasWitchHat) {
        super(properties);
        this.fixedSkinTexture = fixedSkinTexture;
        this.hasWitchHat = hasWitchHat;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Nullable
    public ResourceLocation getFixedSkinTexture() {
        return this.fixedSkinTexture;
    }

    public boolean hasWitchHat() {
        return this.hasWitchHat;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public static Component resolveRawFumoName() {
        if (AuthorFumoProfile.isConfigured()) {
            return Component.translatable(
                    "block.sakuramemorial.author_fumo.named",
                    AuthorFumoProfile.AUTHOR_MINECRAFT_ID.trim());
        }
        return Component.translatable("block.sakuramemorial.author_fumo");
    }

    @Override
    public MutableComponent getName() {
        if (this.fixedSkinTexture == null && AuthorFumoProfile.isConfigured()) {
            return Component.translatable(
                    "block.sakuramemorial.author_fumo.named",
                    AuthorFumoProfile.AUTHOR_MINECRAFT_ID.trim());
        }
        return super.getName();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof AuthorFumoBlockEntity be) {
            if (level.isClientSide) {
                be.triggerBounce();
            } else if (level instanceof ServerLevel sl) {
                if (!player.isShiftKeyDown()) {
                    be.toggleSpinning();
                }
                sl.playSound(null, pos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.AUTHOR_FUMO_PAT.get(), SoundSource.BLOCKS, 0.95F,
                        1.0F);
                sl.sendParticles(ParticleTypes.HEART,
                        pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.03);
                sl.blockEvent(pos, this, 1, 0);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (id == 1 && level.isClientSide && level.getBlockEntity(pos) instanceof AuthorFumoBlockEntity be) {
            be.triggerBounce();
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuthorFumoBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.AUTHOR_FUMO.get(), AuthorFumoBlockEntity::clientTick);
    }
}
