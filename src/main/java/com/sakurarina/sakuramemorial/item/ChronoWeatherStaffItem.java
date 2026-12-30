package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Handheld AE-powered celestial staff that spends AE + differentiated one-time
 * 4-suit blocks (from player inventory or linked wireless ME network) to change time or weather.
 */
public class ChronoWeatherStaffItem extends Item implements IAEItemPowerStorage {

    public static final double MAX_POWER = 3_200_000.0;

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof ChronoWeatherStaffItem;
        }

        @Override
        public void link(ItemStack stack, GlobalPos pos) {
            WirelessLinkHelper.onLink(stack, pos);
        }

        @Override
        public void unlink(ItemStack stack) {
            WirelessLinkHelper.onUnlink(stack);
        }
    };

    public ChronoWeatherStaffItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
    }

    public static boolean isPowered(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0.0) >= 1_000.0;
    }

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) return 0.0;
        double cur = getAECurrentPower(stack);
        double accepted = Math.min(amount, Math.max(0.0, MAX_POWER - cur));
        if (mode == Actionable.MODULATE && accepted > 0.0) {
            stack.set(ModDataComponents.STORED_ENERGY.get(), cur + accepted);
        }
        return amount - accepted;
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) return 0.0;
        double cur = getAECurrentPower(stack);
        double taken = Math.min(amount, cur);
        if (mode == Actionable.MODULATE && taken > 0.0) {
            stack.set(ModDataComponents.STORED_ENERGY.get(), Math.max(0.0, cur - taken));
        }
        return taken;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return MAX_POWER;
    }

    @Override
    public double getChargeRate(ItemStack stack) {
        return 32_000.0;
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_ENERGY.get(), 0.0);
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack stack) {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getAECurrentPower(stack) < MAX_POWER;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.round(13.0 * getAECurrentPower(stack) / MAX_POWER);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x70E8FF;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(level instanceof ServerLevel sl)) return;
        if (sl.getGameTime() % 20L != 0L) return;
        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(sl, stack);
        if (grid != null) {
            double missing = MAX_POWER - getAECurrentPower(stack);
            if (missing > 1.0) {
                double wanted = Math.min(missing, 32_000.0);
                double drawn = grid.getEnergyService().extractAEPower(wanted, Actionable.MODULATE, PowerMultiplier.CONFIG);
                if (drawn > 0.0) {
                    injectAEPower(stack, drawn, Actionable.MODULATE);
                }
            }
        }
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IWirelessAccessPoint) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                WirelessLinkHelper.onLink(stack, GlobalPos.of(level.dimension(), pos));
                WirelessLinkHelper.syncAndResolveLinkedGrid(sl, stack);
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.staff_linked",
                                pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GREEN),
                        true);
                level.playSound(null, pos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            ClientScreenOpener.openChronoWeatherStaffScreen(hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void executeActionFromPacket(ServerPlayer player, InteractionHand hand, int actionOrdinal) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ChronoWeatherStaffItem staff)) {
            return;
        }
        ServerLevel sl = player.serverLevel();
        if (WonderlandCastleSavedData.get(sl).findActiveCastleContaining(player.blockPosition()) != null) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.celestial_blocked_castle")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        WonderlandCelestialAction action = WonderlandCelestialAction.byOrdinal(actionOrdinal);
        if (action.isTime && sl.dimensionType().hasFixedTime()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return;
        }
        if (staff.getAECurrentPower(stack) < action.switchAe) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.celestial_no_ae",
                            (long) action.switchAe).withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(sl, stack);
        boolean paid = WonderlandCelestialAction.tryConsumeFromPlayerAndGrid(
                player.getInventory(), grid, IActionSource.ofPlayer(player), action.switchSuitCounts());
        if (!paid) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.celestial_no_suits",
                            action.formatCost(false)).withStyle(ChatFormatting.YELLOW),
                    true);
            return;
        }
        staff.extractAEPower(stack, action.switchAe, Actionable.MODULATE);
        action.applyToLevel(sl, true);
        sl.playSound(null, player.blockPosition(),
                com.sakurarina.sakuramemorial.sound.ModSounds.CHRONO_WEATHER_CAST.get(), SoundSource.PLAYERS, 0.95F, 1.0F);
        sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.5, player.getZ(), 24, 0.8, 0.8, 0.8, 0.08);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.celestial_applied",
                        Component.translatable(action.translationKey)).withStyle(ChatFormatting.AQUA),
                true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        tooltip.add(Component.translatable("tooltip.sakuramemorial.chrono_weather_staff")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.chrono_weather_staff.energy",
                        fmt.format((long) getAECurrentPower(stack)), fmt.format((long) MAX_POWER))
                .withStyle(isPowered(stack) ? ChatFormatting.AQUA : ChatFormatting.RED));
        GlobalPos linked = stack.get(AEComponents.WIRELESS_LINK_TARGET);
        if (linked != null) {
            boolean online = WirelessLinkHelper.isNetworkOnline(stack);
            tooltip.add(Component.translatable("tooltip.sakuramemorial.chrono_weather_staff.linked",
                            linked.pos().getX(), linked.pos().getY(), linked.pos().getZ())
                    .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        }
    }
}
