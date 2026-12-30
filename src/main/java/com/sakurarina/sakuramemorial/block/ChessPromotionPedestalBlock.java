package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.entity.ChessPieceEntity;
import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 8th-Rank Chess Promotion Pedestal: defeat the Black Chess guard trio (Knight, Bishop, Rook)
 * to claim the White Queen's royal promotion buffs and Crown Charm!
 */
public class ChessPromotionPedestalBlock extends Block {

    public static final BooleanProperty TRIAL_ACTIVE = BooleanProperty.create("trial_active");
    private static final Map<UUID, Long> CROWN_COOLDOWN = new ConcurrentHashMap<>();

    public ChessPromotionPedestalBlock() {
        super(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.BEDROCK)
                .mapColor(MapColor.QUARTZ)
                .sound(SoundType.STONE)
                .lightLevel(s -> 9));
        this.registerDefaultState(this.stateDefinition.any().setValue(TRIAL_ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIAL_ACTIVE);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (level.isClientSide || !(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        List<ChessPieceEntity> blackGuards = sl.getEntitiesOfClass(
                ChessPieceEntity.class,
                new AABB(pos).inflate(20.0D, 8.0D, 20.0D),
                e -> e.isAlive() && e.isBlackSide());
        if (!blackGuards.isEmpty()) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.promotion_defeat_guards")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResult.SUCCESS;
        }

        if (state.getValue(TRIAL_ACTIVE)) {
            // Trial guards defeated — crown the player!
            sl.setBlock(pos, state.setValue(TRIAL_ACTIVE, false), Block.UPDATE_ALL);
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 12000, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12000, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12000, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.LUCK, 12000, 1));
            long now = sl.getGameTime();
            Long cd = CROWN_COOLDOWN.get(sp.getUUID());
            if (cd == null || now >= cd) {
                CROWN_COOLDOWN.put(sp.getUUID(), now + 6000L);
                ItemStack charm = new ItemStack(ModItems.WHITE_QUEEN_CROWN_CHARM.get());
                if (!sp.getInventory().add(charm)) {
                    sp.drop(charm, false);
                }
            }
            sl.playSound(null, pos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.WHITE_QUEEN_CROWN.get(), SoundSource.PLAYERS, 1.0F, 1.05F);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 42, 0.8, 0.8, 0.8, 0.25);
            sp.sendSystemMessage(
                    Component.translatable("message.sakuramemorial.wonderland.promotion_crowned")
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            return InteractionResult.SUCCESS;
        }

        // Start a fresh promotion trial wave (Knight, Bishop, Rook) with rotation-safe spawning
        sl.setBlock(pos, state.setValue(TRIAL_ACTIVE, true), Block.UPDATE_ALL);
        Direction forward = findArenaForwardDirection(sl, pos);
        Direction right = forward.getClockWise();
        BlockPos[] candidates = {
                pos.relative(forward, 4).relative(right.getOpposite(), 4),
                pos.relative(forward, 5),
                pos.relative(forward, 4).relative(right, 4)
        };
        for (int r = 0; r < 3; r++) {
            BlockPos spawnPos = resolveSafeSpawnPos(sl, candidates[r], pos, forward);
            ChessPieceEntity cp = ModEntities.CHESS_PIECE.get().create(sl);
            if (cp != null) {
                cp.setRole(r);
                cp.setBlackSide(true);
                cp.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0F, 0.0F);
                cp.setTarget(sp);
                sl.addFreshEntity(cp);
                sl.sendParticles(ParticleTypes.ENCHANT,
                        cp.getX(), cp.getY() + 1.0, cp.getZ(), 14, 0.35, 0.5, 0.35, 0.1);
            }
        }
        sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 0.75F);
        sp.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.promotion_trial_start")
                        .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                true);
        return InteractionResult.SUCCESS;
    }

    private static Direction findArenaForwardDirection(ServerLevel sl, BlockPos pos) {
        Direction bestDir = Direction.NORTH;
        int bestScore = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int score = 0;
            for (int d = 2; d <= 8; d++) {
                BlockState floor = sl.getBlockState(pos.below().relative(dir, d));
                if (floor.is(ModBlocks.IVORY_CHESS_TILE.get()) || floor.is(ModBlocks.ONYX_CHESS_TILE.get())) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestDir = dir;
            }
        }
        return bestDir;
    }

    private static BlockPos resolveSafeSpawnPos(ServerLevel sl, BlockPos candidate, BlockPos pedestalPos, Direction forward) {
        if (isTwoBlocksClear(sl, candidate)) {
            return candidate;
        }
        BlockPos fallback = pedestalPos.relative(forward, 2);
        if (isTwoBlocksClear(sl, fallback)) {
            return fallback;
        }
        return pedestalPos.above();
    }

    private static boolean isTwoBlocksClear(ServerLevel sl, BlockPos p) {
        return sl.getBlockState(p).getCollisionShape(sl, p).isEmpty()
                && sl.getBlockState(p.above()).getCollisionShape(sl, p.above()).isEmpty();
    }
}
