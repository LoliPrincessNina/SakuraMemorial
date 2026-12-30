package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Interactive Queen's Rose flower block: right-clicking with Red Dye or Sakura Dye
 * paints White Rose → Half-Painted Rose → Red Heart Rose!
 */
public class WonderlandRoseBlock extends FlowerBlock {

    @Nullable
    private final Supplier<? extends Block> nextPaintedStage;

    public WonderlandRoseBlock(
            Holder<MobEffect> effect,
            float durationSeconds,
            Properties properties,
            @Nullable Supplier<? extends Block> nextPaintedStage
    ) {
        super(effect, durationSeconds, properties);
        this.nextPaintedStage = nextPaintedStage;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (this.nextPaintedStage != null && (stack.is(Items.RED_DYE) || stack.is(ModItems.SAKURA_DYE.get()))) {
            if (!level.isClientSide) {
                BlockState next = this.nextPaintedStage.get().defaultBlockState();
                level.setBlock(pos, next, Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.1F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                            pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5,
                            8, 0.25, 0.2, 0.25, 0.03);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
