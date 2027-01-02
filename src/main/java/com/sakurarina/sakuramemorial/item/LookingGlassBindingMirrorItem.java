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
import java.util.Optional;

/**
 * Dedicated binding tool for Looking-Glass Pattern Providers following ExtendedAE Plus / AE2CS conventions:
 * <ul>
 *   <li><b>Shift + Right-Click</b> any master Pattern Provider (Sakura, vanilla AE2 block/part, ExtendedAE, etc.) to select it.</li>
 *   <li><b>Single Mode</b>: Right-Click an unbound Mirror Provider to bind it, or Right-Click an already-bound Mirror Provider to toggle/unbind it.</li>
 *   <li><b>Area Mode</b> (toggle by Right-Clicking air): Right-Click two corners to batch-bind every Mirror Provider inside the box (up to 32×32×32).</li>
 *   <li><b>Shift + Right-Click air</b>: clears the selected master and area corners.</li>
 * </ul>
 */
public class LookingGlassBindingMirrorItem extends Item {

    private static final int MAX_AREA_SPAN = 32;
    private static final int MAX_AREA_VOLUME = 32 * 32 * 32;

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
        LookingGlassBindData data = stack.get(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get());

        // 1. Shift + Right-Click any master PatternContainer (full block OR AE2 cable part) -> record master
        if (player.isShiftKeyDown() && be != null && !(be instanceof LookingGlassPatternProviderBlockEntity)) {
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
                    boolean keepAreaMode = data != null && data.areaMode();
                    stack.set(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get(),
                            new LookingGlassBindData(GlobalPos.of(level.dimension(), pos), partSide, targetName, keepAreaMode, Optional.empty()));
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

        // 2. Area Binding Mode: two-corner batch bind all Mirror Providers in the selected box
        if (data != null && data.areaMode() && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (data.corner1().isEmpty()) {
                    stack.set(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get(),
                            new LookingGlassBindData(data.pos(), data.partSideIndex(), data.targetName(), true, Optional.of(pos)));
                    level.playSound(null, pos,
                            com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.75F, 1.15F);
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.mirror_area_pos1",
                                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA),
                            true);
                } else {
                    BlockPos p1 = data.corner1().get();
                    int minX = Math.min(p1.getX(), pos.getX());
                    int minY = Math.min(p1.getY(), pos.getY());
                    int minZ = Math.min(p1.getZ(), pos.getZ());
                    int maxX = Math.max(p1.getX(), pos.getX());
                    int maxY = Math.max(p1.getY(), pos.getY());
                    int maxZ = Math.max(p1.getZ(), pos.getZ());
                    int dx = maxX - minX + 1;
                    int dy = maxY - minY + 1;
                    int dz = maxZ - minZ + 1;
                    long volume = (long) dx * dy * dz;
                    if (dx > MAX_AREA_SPAN || dy > MAX_AREA_SPAN || dz > MAX_AREA_SPAN || volume > MAX_AREA_VOLUME) {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.mirror_area_too_large", MAX_AREA_SPAN)
                                        .withStyle(ChatFormatting.RED),
                                true);
                    } else {
                        int boundCount = 0;
                        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
                        for (int x = minX; x <= maxX; x++) {
                            for (int y = minY; y <= maxY; y++) {
                                for (int z = minZ; z <= maxZ; z++) {
                                    cursor.set(x, y, z);
                                    if (level.isLoaded(cursor)
                                            && level.getBlockEntity(cursor) instanceof LookingGlassPatternProviderBlockEntity mirror) {
                                        mirror.bindMaster(data.pos(), data.partSideIndex(), data.targetName());
                                        boundCount++;
                                    }
                                }
                            }
                        }
                        stack.set(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get(),
                                new LookingGlassBindData(data.pos(), data.partSideIndex(), data.targetName(), true, Optional.empty()));
                        level.playSound(null, pos,
                                com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.95F, 1.1F);
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.wonderland.mirror_area_bound",
                                        boundCount, data.targetName()).withStyle(boundCount > 0 ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                                true);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 3. Single Mode: Clicking a Looking-Glass Pattern Provider -> bind or toggle-unbind (EAE Plus style)
        if (be instanceof LookingGlassPatternProviderBlockEntity mirror) {
            if (!level.isClientSide) {
                if (data == null) {
                    if (mirror.getMasterPos() != null) {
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
                } else if (player.isShiftKeyDown() || mirror.isBoundTo(data.pos(), data.partSideIndex())) {
                    // Right-clicking an already-bound mirror (or Shift+Right-Clicking) cleanly unbinds it
                    mirror.unbindMaster();
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.mirror_unbound")
                                    .withStyle(ChatFormatting.GRAY),
                            true);
                } else {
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
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        LookingGlassBindData data = stack.get(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get());
        if (player.isShiftKeyDown()) {
            if (data != null) {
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

        // Right-Click air (no Shift): toggle Single <-> Area binding mode (EAE Plus style)
        if (data != null) {
            if (!level.isClientSide) {
                boolean nextArea = !data.areaMode();
                stack.set(ModDataComponents.LOOKING_GLASS_BIND_TARGET.get(),
                        new LookingGlassBindData(data.pos(), data.partSideIndex(), data.targetName(), nextArea, Optional.empty()));
                player.displayClientMessage(
                        Component.translatable(nextArea
                                        ? "message.sakuramemorial.wonderland.mirror_mode_area"
                                        : "message.sakuramemorial.wonderland.mirror_mode_single")
                                .withStyle(nextArea ? ChatFormatting.GOLD : ChatFormatting.AQUA),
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
            tooltip.add(Component.translatable(data.areaMode()
                            ? "tooltip.sakuramemorial.looking_glass_binding_mirror.mode_area"
                            : "tooltip.sakuramemorial.looking_glass_binding_mirror.mode_single")
                    .withStyle(data.areaMode() ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
            if (data.areaMode() && data.corner1().isPresent()) {
                BlockPos c1 = data.corner1().get();
                tooltip.add(Component.translatable("tooltip.sakuramemorial.looking_glass_binding_mirror.corner1",
                        c1.getX(), c1.getY(), c1.getZ()).withStyle(ChatFormatting.YELLOW));
            }
        }
    }
}
