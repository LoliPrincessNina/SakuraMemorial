package com.sakurarina.sakuramemorial.item;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.parts.SelectedPart;
import appeng.helpers.patternprovider.PatternContainer;
import com.sakurarina.sakuramemorial.block.entity.LookingGlassPatternProviderBlockEntity;
import com.sakurarina.sakuramemorial.item.ModDataComponents.LookingGlassBindData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Dedicated binding tool exclusively for Looking-Glass Pattern Providers.
 * <ul>
 *   <li>Shift + Right-Click any master Pattern Provider (Sakura, AE2 block/part, ExtendedAE, etc.) to record it.</li>
 *   <li>Right-Click a Looking-Glass Pattern Provider to mirror the recorded master.</li>
 *   <li>Shift + Right-Click air to clear the recorded target.</li>
 * </ul>
 */
public class LookingGlassBindingMirrorItem extends Item {

    public LookingGlassBindingMirrorItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.UNCOMMON));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_BARRIER.apply(super.getName(stack));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos pos = ctx.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);

        // 1. Clicking a Looking-Glass Pattern Provider -> bind or unbind
        if (be instanceof LookingGlassPatternProviderBlockEntity mirror) {
            if (!level.isClientSide) {
                LookingGlassBindData data = stack.get(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get());
                if (data != null) {
                    mirror.bindMaster(data.pos(), data.partSideIndex(), data.targetName());
                    level.playSound(null, pos,
                            com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.9F, 1.05F);
                    player.displayClientMessage(
                            Component.translatable(mirror.isMasterValid()
                                            ? "message.sakuramemorial.wonderland.mirror_bound_online"
                                            : "message.sakuramemorial.wonderland.mirror_bound_pending",
                                    data.pos().pos().getX(), data.pos().pos().getY(), data.pos().pos().getZ(),
                                    mirror.getMirroredCount())
                                    .withStyle(mirror.isMasterValid() ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                            true);
                } else if (player.isShiftKeyDown()) {
                    mirror.unbindMaster();
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.mirror_unbound")
                                    .withStyle(ChatFormatting.GRAY),
                            true);
                } else {
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.mirror_no_target")
                                    .withStyle(ChatFormatting.YELLOW),
                            true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 2. Shift + Right-Click any master PatternContainer (full block OR AE2 cable part)
        if (player.isShiftKeyDown() && be != null) {
            int partSide = -1;
            PatternContainer pc = null;
            String targetName = level.getBlockState(pos).getBlock().getName().getString();
            if (be instanceof IPartHost partHost) {
                SelectedPart sel = partHost.selectPartWorld(ctx.getClickLocation());
                if (sel != null && sel.part instanceof PatternContainer partPc && sel.side != null) {
                    pc = partPc;
                    partSide = sel.side.get3DDataValue();
                    targetName = sel.part.getPartItem().asItem().getDescription().getString();
                } else {
                    for (Direction dir : Direction.values()) {
                        IPart p = partHost.getPart(dir);
                        if (p instanceof PatternContainer partPc) {
                            pc = partPc;
                            partSide = dir.get3DDataValue();
                            targetName = p.getPartItem().asItem().getDescription().getString();
                            break;
                        }
                    }
                }
            } else if (be instanceof PatternContainer blockPc) {
                pc = blockPc;
            }
            if (pc != null) {
                if (!level.isClientSide) {
                    stack.set(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get(),
                            new LookingGlassBindData(GlobalPos.of(level.dimension(), pos), partSide, targetName));
                    level.playSound(null, pos,
                            com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 0.96F);
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.mirror_recorded",
                                    targetName, pos.getX(), pos.getY(), pos.getZ())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.has(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get())) {
            if (!level.isClientSide) {
                stack.remove(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get());
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.mirror_cleared")
                                .withStyle(ChatFormatting.GRAY),
                        true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.looking_glass_binding_mirror").withStyle(ChatFormatting.GRAY));
        LookingGlassBindData data = stack.get(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get());
        if (data != null) {
            BlockPos p = data.pos().pos();
            tooltip.add(Component.translatable("tooltip.sakuramemorial.looking_glass_binding_mirror.target",
                    data.targetName(), p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.AQUA));
        }
    }
}
