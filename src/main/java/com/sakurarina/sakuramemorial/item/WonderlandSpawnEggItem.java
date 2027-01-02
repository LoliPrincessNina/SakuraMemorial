package com.sakurarina.sakuramemorial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Reusable custom spawn egg for Alice in Wonderland mobs.
 */
public class WonderlandSpawnEggItem<T extends Mob> extends Item {

    private final Supplier<EntityType<T>> entityTypeSupplier;
    private final SakuraNameStyle nameStyle;
    private final String tooltipKey;
    private final SoundEvent spawnSound;

    public WonderlandSpawnEggItem(
            Supplier<EntityType<T>> entityTypeSupplier,
            SakuraNameStyle nameStyle,
            String tooltipKey,
            SoundEvent spawnSound
    ) {
        super(nameStyle.applyTo(new Properties().stacksTo(16)));
        this.entityTypeSupplier = entityTypeSupplier;
        this.nameStyle = nameStyle;
        this.tooltipKey = tooltipKey;
        this.spawnSound = spawnSound;
    }

    @Override
    public Component getName(ItemStack stack) {
        return this.nameStyle.apply(super.getName(stack));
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

        if (spawnMob(serverLevel, stack, context.getPlayer(), spawnPos,
                !clickedPos.equals(spawnPos) && face == Direction.UP)) {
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
        if (spawnMob(serverLevel, stack, player, pos, false)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    public boolean spawnMob(
            ServerLevel level, ItemStack stack, @Nullable Player player, BlockPos pos, boolean alignAbove
    ) {
        T mob = this.entityTypeSupplier.get().spawn(
                level, stack, player, pos, MobSpawnType.SPAWN_EGG, true, alignAbove);
        if (mob != null) {
            mob.setPersistenceRequired();
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.25F);
            if (this.spawnSound != null) {
                level.playSound(null, pos, this.spawnSound, SoundSource.NEUTRAL, 0.8F, 1.05F);
            }
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (this.tooltipKey != null && !this.tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
