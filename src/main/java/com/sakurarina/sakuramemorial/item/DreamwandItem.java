package com.sakurarina.sakuramemorial.item;

import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import com.sakurarina.sakuramemorial.multiblock.DreamwandBuildManager;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * <b>Dreamwand</b> (幻夢法杖): zero-energy multiblock blueprint preview &amp; automated construction wand.
 * <ul>
 *   <li>No AE energy buffer, no energy consumption.</li>
 *   <li>Stack size 1; links to ME networks via AE2 Wireless Access Points (both slot &amp; sneak+right-click).</li>
 *   <li>Sneak + Right-Click priority:
 *     <ol>
 *       <li>Wireless Access Point → bind ME network</li>
 *       <li>One of the 4 endgame multiblock controllers → start bottom-to-top auto-build (256 blocks/tick)</li>
 *       <li>Air or normal block → cycle blueprint mode (5 states) with Action Bar notice</li>
 *     </ol>
 *   </li>
 *   <li>Normal Right-Click:
 *     <ul>
 *       <li>Unbound &amp; blueprint != NONE → lock preview at {@code clickedPos.above()} facing player</li>
 *       <li>Bound → unbind and clear holographic preview</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public class DreamwandItem extends Item {

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof DreamwandItem;
        }

        @Override
        public void link(ItemStack itemStack, GlobalPos pos) {
            WirelessLinkHelper.onLink(itemStack, pos);
        }

        @Override
        public void unlink(ItemStack itemStack) {
            WirelessLinkHelper.onUnlink(itemStack);
        }
    };

    public DreamwandItem() {
        super(SakuraNameStyle.DREAMWAND.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.DREAMWAND.apply(super.getName(stack));
    }

    public static DreamwandData getData(ItemStack stack) {
        DreamwandData data = stack.get(ModDataComponents.DREAMWAND_DATA.get());
        return data != null ? data : DreamwandData.DEFAULT;
    }

    public static void setData(ItemStack stack, DreamwandData data) {
        stack.set(ModDataComponents.DREAMWAND_DATA.get(), data != null ? data : DreamwandData.DEFAULT);
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() % 20L != 0L) {
            return;
        }
        WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState state = level.getBlockState(clickedPos);

        if (player.isShiftKeyDown()) {
            // Priority 1: Wireless Access Point -> bind ME network
            BlockEntity be = level.getBlockEntity(clickedPos);
            if (be instanceof IWirelessAccessPoint) {
                if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                    GlobalPos gp = GlobalPos.of(level.dimension(), clickedPos);
                    WirelessLinkHelper.onLink(stack, gp);
                    WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.dreamwand.linked",
                                            clickedPos.getX(), clickedPos.getY(), clickedPos.getZ())
                                    .withStyle(ChatFormatting.GREEN),
                            true
                    );
                    level.playSound(null, clickedPos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_CAST.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Priority 2: Placed controller of one of the 4 endgame multiblocks -> start Build or Dismantle
            DreamwandBlueprint controllerBp = DreamwandBlueprint.fromControllerState(state);
            if (controllerBp != null) {
                if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
                    Direction facing = DreamwandBlueprint.getControllerFacing(state);
                    if (getData(stack).dismantleMode()) {
                        DreamwandBuildManager.startDismantle(serverLevel, sp, stack, controllerBp, clickedPos, facing);
                    } else {
                        DreamwandBuildManager.startBuild(serverLevel, sp, stack, controllerBp, clickedPos, facing);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Priority 3: Air or normal block while sneaking -> open Dreamwand configuration GUI
            if (level.isClientSide) {
                ClientScreenOpener.openDreamwandScreen(context.getHand(), getData(stack));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Normal Right-Click on a block: unbind if bound, otherwise lock preview
        DreamwandData data = getData(stack);
        if (data.hasBoundPreview()) {
            if (!level.isClientSide) {
                unbindPreview(stack, player, level, clickedPos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!data.dismantleMode()) {
            DreamwandBlueprint controllerBp = DreamwandBlueprint.fromControllerState(state);
            if (controllerBp != null) {
                if (!level.isClientSide) {
                    Direction facing = DreamwandBlueprint.getControllerFacing(state);
                    GlobalPos gp = GlobalPos.of(level.dimension(), clickedPos);
                    setData(stack, data.withBlueprintAndPreview(controllerBp, gp, facing));
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.dreamwand.preview_locked_controller",
                                            controllerBp.displayName(),
                                            clickedPos.getX(), clickedPos.getY(), clickedPos.getZ())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            true
                    );
                    level.playSound(null, clickedPos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_CAST.get(), SoundSource.PLAYERS, 0.85F, 1.08F);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (data.blueprint() != DreamwandBlueprint.NONE) {
                if (!level.isClientSide) {
                    BlockPos anchor = clickedPos.above();
                    Direction facing = player.getDirection().getOpposite();
                    GlobalPos gp = GlobalPos.of(level.dimension(), anchor);
                    setData(stack, data.withBoundPreview(gp, facing));
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.dreamwand.preview_locked",
                                            data.blueprint().displayName(),
                                            anchor.getX(), anchor.getY(), anchor.getZ())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            true
                    );
                    level.playSound(null, anchor,
                        com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_CAST.get(), SoundSource.PLAYERS, 0.85F, 0.95F);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                ClientScreenOpener.openDreamwandScreen(hand, getData(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        DreamwandData data = getData(stack);
        if (data.hasBoundPreview()) {
            if (!level.isClientSide) {
                unbindPreview(stack, player, level, player.blockPosition());
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        return InteractionResultHolder.pass(stack);
    }

    private static void unbindPreview(ItemStack stack, Player player, Level level, BlockPos soundPos) {
        setData(stack, getData(stack).clearBoundPreview());
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.dreamwand.preview_cleared")
                        .withStyle(ChatFormatting.YELLOW),
                true
        );
        level.playSound(null, soundPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.65F, 0.85F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        DreamwandData data = getData(stack);

        tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.tool_mode",
                        Component.translatable(data.dismantleMode()
                                ? "tooltip.sakuramemorial.dreamwand.tool_mode.dismantle"
                                : "tooltip.sakuramemorial.dreamwand.tool_mode.build")
                                .withStyle(data.dismantleMode() ? ChatFormatting.GOLD : ChatFormatting.GREEN))
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.mode",
                        data.blueprint().displayName().copy().withStyle(
                                data.blueprint() == DreamwandBlueprint.NONE ? ChatFormatting.GRAY : ChatFormatting.LIGHT_PURPLE))
                .withStyle(ChatFormatting.GRAY));

        if (data.animationMode() == DreamwandAnimationMode.INSTANT) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.anim_status_instant")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            ChatFormatting animColor = switch (data.animationMode()) {
                case MINIMAL -> ChatFormatting.AQUA;
                case SAKURA_RING -> ChatFormatting.LIGHT_PURPLE;
                case STAR_STREAM -> ChatFormatting.GOLD;
                default -> ChatFormatting.GRAY;
            };
            String secs = String.format(Locale.ROOT, "%.1f", data.animationTicks() / 20.0);
            tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.anim_status_timed",
                            data.animationMode().displayName().copy().withStyle(animColor),
                            data.animationTicks(),
                            secs)
                    .withStyle(ChatFormatting.GRAY));
        }

        if (data.hasBoundPreview()) {
            BlockPos pos = data.boundPos().get().pos();
            tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.preview_pos",
                            pos.getX(), pos.getY(), pos.getZ())
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.preview_none")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        GlobalPos linked = getLinkedPosition(stack);
        if (linked != null) {
            boolean online = WirelessLinkHelper.isNetworkOnline(stack);
            tooltip.add(Component.translatable(
                    online ? "tooltip.sakuramemorial.dreamwand.network_online"
                            : "tooltip.sakuramemorial.dreamwand.network_offline",
                    linked.pos().getX(), linked.pos().getY(), linked.pos().getZ()
            ).withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.network_unlinked")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.hint_sneak")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.dreamwand.hint_right_click")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
