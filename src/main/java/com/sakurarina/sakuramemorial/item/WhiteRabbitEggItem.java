package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.entity.WhiteRabbitEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * Summons the Alice in Wonderland {@link WhiteRabbitEntity}.
 * Crafted in the Sakura Forger from 1× Egg + 1× Golden Carrot + 1× Clock.
 */
public class WhiteRabbitEggItem extends Item {

    public WhiteRabbitEggItem() {
        super(SakuraNameStyle.WONDERLAND_CORE.applyTo(new Properties().stacksTo(16)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockState clickedState = level.getBlockState(clickedPos);
        BlockPos spawnPos = clickedState.getCollisionShape(level, clickedPos).isEmpty()
                ? clickedPos
                : clickedPos.relative(face);

        if (spawnRabbit(serverLevel, stack, context.getPlayer(), spawnPos,
                clickedPos.equals(spawnPos) ? false : face == Direction.UP)) {
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, spawnPos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        BlockPos pos = hit.getBlockPos();
        if (!(level.getBlockState(pos).getBlock() instanceof LiquidBlock)) {
            return InteractionResultHolder.pass(stack);
        }
        if (spawnRabbit(serverLevel, stack, player, pos, false)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    public static boolean spawnRabbit(
            ServerLevel level, ItemStack stack, Player player, BlockPos pos, boolean alignAbove
    ) {
        WhiteRabbitEntity rabbit = ModEntities.WHITE_RABBIT.get().spawn(
                level, stack, player, pos, MobSpawnType.SPAWN_EGG, true, alignAbove);
        if (rabbit != null) {
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.35F);
            level.playSound(null, pos, SoundEvents.RABBIT_AMBIENT, SoundSource.NEUTRAL, 0.8F, 1.15F);
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.white_rabbit_egg")
                .withStyle(ChatFormatting.GRAY));
    }
}
