package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.CheshirePhaseConnectorBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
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
 * Cheshire Phase Connector — same-dimension wireless wall-piercing 1-to-1 AE2 dense bridge
 * (configurable max distance 16..128 blocks, default 32).
 */
public class CheshirePhaseConnectorBlock extends BaseEntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    public static final MapCodec<CheshirePhaseConnectorBlock> CODEC =
            simpleCodec(CheshirePhaseConnectorBlock::new);

    public CheshirePhaseConnectorBlock() {
        this(Properties.of()
                .strength(4.0f, 10.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST)
                .mapColor(MapColor.COLOR_PURPLE)
                .lightLevel(s -> s.getValue(ONLINE) && s.getValue(LINKED) ? 10 : (s.getValue(ONLINE) ? 4 : 0)));
    }

    public CheshirePhaseConnectorBlock(Properties props) {
        super(props);
        registerDefaultState(this.stateDefinition.any()
                .setValue(ONLINE, false)
                .setValue(LINKED, false));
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
        builder.add(ONLINE, LINKED);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof CheshirePhaseConnectorBlockEntity be) {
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CheshirePhaseConnectorBlockEntity be) {
            BlockPos partner = be.getPartnerPos();
            int maxRange = SakuraServerConfig.getCheshirePhaseMaxRange();
            if (partner == null) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.cheshire_status_unlinked", maxRange)
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true);
            } else {
                double dist = Math.sqrt(pos.distSqr(partner));
                player.displayClientMessage(
                        Component.translatable(
                                        be.isPhaseLinked()
                                                ? "message.sakuramemorial.wonderland.cheshire_status_linked"
                                                : "message.sakuramemorial.wonderland.cheshire_status_waiting",
                                        partner.getX(), partner.getY(), partner.getZ(),
                                        String.format("%.1f", dist), maxRange)
                                .withStyle(be.isPhaseLinked() ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                        true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (state.getValue(ONLINE) && state.getValue(LINKED) && rand.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.PORTAL,
                    pos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 0.5 + (rand.nextDouble() - 0.5) * 0.6,
                    pos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 0.6,
                    (rand.nextDouble() - 0.5) * 0.1,
                    (rand.nextDouble() - 0.5) * 0.1,
                    (rand.nextDouble() - 0.5) * 0.1);
            if (rand.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
                        0.0, 0.02, 0.0);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CheshirePhaseConnectorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ModBlockEntities.CHESHIRE_PHASE_CONNECTOR.get(),
                CheshirePhaseConnectorBlockEntity::serverTick);
    }
}
