package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.block.entity.CheshirePhaseConnectorBlockEntity;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * Dedicated binding tool exclusively for pairing Cheshire Phase Connectors
 * (same dimension, configurable max distance 16..128 blocks, default 32).
 */
public class CheshirePhaseLinkerItem extends Item {

    public CheshirePhaseLinkerItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.UNCOMMON));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        BlockPos pos = ctx.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof CheshirePhaseConnectorBlockEntity connector)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            GlobalPos source = stack.get(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
            if (source == null) {
                if (player.isShiftKeyDown() && connector.getPartnerPos() != null) {
                    connector.unlinkBoth();
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.cheshire_unlinked")
                                    .withStyle(ChatFormatting.GRAY),
                            true);
                } else {
                    stack.set(ModDataComponents.CHESHIRE_LINK_SOURCE.get(), GlobalPos.of(level.dimension(), pos));
                    level.playSound(null, pos,
                            com.sakurarina.sakuramemorial.sound.ModSounds.CHESHIRE_PHASE.get(), SoundSource.PLAYERS,
                            0.85F, 0.95F);
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.cheshire_recorded",
                                    pos.getX(), pos.getY(), pos.getZ())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            true);
                }
            } else {
                if (!source.dimension().equals(level.dimension())) {
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.cheshire_wrong_dim")
                                    .withStyle(ChatFormatting.RED),
                            true);
                } else if (source.pos().equals(pos)) {
                    stack.remove(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.cheshire_cleared")
                                    .withStyle(ChatFormatting.GRAY),
                            true);
                } else {
                    int maxRange = SakuraServerConfig.getCheshirePhaseMaxRange();
                    double dist = Math.sqrt(source.pos().distSqr(pos));
                    if (dist > maxRange) {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.cheshire_out_of_range",
                                        String.format("%.1f", dist), maxRange)
                                        .withStyle(ChatFormatting.RED),
                                true);
                    } else if (!level.isLoaded(source.pos())
                            || !(level
                                    .getBlockEntity(source.pos()) instanceof CheshirePhaseConnectorBlockEntity other)) {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.cheshire_source_missing")
                                        .withStyle(ChatFormatting.RED),
                                true);
                        stack.remove(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
                    } else {
                        other.linkWith(connector);
                        stack.remove(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
                        level.playSound(null, pos,
                                com.sakurarina.sakuramemorial.sound.ModSounds.CHESHIRE_PHASE.get(), SoundSource.PLAYERS,
                                0.95F, 1.05F);
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.cheshire_linked",
                                        String.format("%.1f", dist), maxRange)
                                        .withStyle(ChatFormatting.AQUA),
                                true);
                    }
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.has(ModDataComponents.CHESHIRE_LINK_SOURCE.get())) {
            if (!level.isClientSide) {
                stack.remove(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.cheshire_cleared")
                                .withStyle(ChatFormatting.GRAY),
                        true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.cheshire_phase_linker",
                SakuraServerConfig.getCheshirePhaseMaxRange()).withStyle(ChatFormatting.GRAY));
        GlobalPos src = stack.get(ModDataComponents.CHESHIRE_LINK_SOURCE.get());
        if (src != null) {
            BlockPos p = src.pos();
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cheshire_phase_linker.source",
                    p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
