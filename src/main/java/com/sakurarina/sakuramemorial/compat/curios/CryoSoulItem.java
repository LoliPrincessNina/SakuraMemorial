package com.sakurarina.sakuramemorial.compat.curios;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import com.sakurarina.sakuramemorial.item.IDynamicNameItem;
import com.sakurarina.sakuramemorial.item.IcyTotemState;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import com.sakurarina.sakuramemorial.worlddata.IcySavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cryo-Soul (仙劍冰魂) — Curios soft-dependency companion accessory for Icy.
 * <ul>
 *   <li>AE Capacity: 8,192,000 AE with AE2 Wireless Access Point auto-refill</li>
 *   <li>Only takes effect when equipped in the dedicated {@code cryo_soul} Curios slot</li>
 *   <li>Uniqueness enforced via {@link #canEquip}, plus strict lowest-index priority in {@link CuriosCompat}</li>
 *   <li>Powered (&gt; 0 AE): Icy is immune to all owner friendly fire (0 AE)</li>
 *   <li>&ge; 5,000 AE: Icy fires a second Ice Bolt 6 ticks (0.3s) later (5,000 AE per follow-up bolt)</li>
 *   <li>&ge; 2,048,000 AE (25%): One-time Totem of Undying for Icy with 3s (60 ticks) invulnerability</li>
 * </ul>
 */
public class CryoSoulItem extends Item implements ICurioItem, IAEItemPowerStorage, IDynamicNameItem {

    public static final double MAX_POWER = CuriosBridge.CRYO_SOUL_MAX_POWER;
    private static final double CHARGE_RATE = 128_000.0;

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof CryoSoulItem;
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

    public CryoSoulItem() {
        super(SakuraNameStyle.CRYO_SABER.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    // ==================== Dynamic Glacial Gradient Name ====================

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.CRYO_SABER.apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.CRYO_SABER.applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    // ==================== State Helpers ====================

    public static boolean isPowered(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof CryoSoulItem item
                && item.getAECurrentPower(stack) > 1e-6;
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    public static IcyTotemState getIcyTotemState(ItemStack stack) {
        IcyTotemState state = stack.get(ModDataComponents.ICY_TOTEM_STATE.get());
        return state != null ? state : IcyTotemState.UNSUMMONED;
    }

    public static void setIcyTotemState(ItemStack stack, IcyTotemState state) {
        if (getIcyTotemState(stack) != state) {
            stack.set(ModDataComponents.ICY_TOTEM_STATE.get(), state);
        }
    }

    // ==================== Curios Integration ====================

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity == null) {
            return true;
        }
        // Regular uniqueness check: prevent equipping more than one Cryo-Soul on the same entity
        var optHandler = CuriosApi.getCuriosInventory(entity);
        if (optHandler.isEmpty()) {
            return true;
        }
        for (Map.Entry<String, ICurioStacksHandler> entry : optHandler.get().getCurios().entrySet()) {
            String id = entry.getKey();
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                if (id.equals(slotContext.identifier()) && i == slotContext.index()) {
                    continue;
                }
                ItemStack existing = stacks.getStackInSlot(i);
                if (!existing.isEmpty() && existing.getItem() instanceof CryoSoulItem) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity != null) {
            tickWirelessAndState(stack, entity.level(), entity);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        tickWirelessAndState(stack, level, entity);
    }

    private void tickWirelessAndState(ItemStack stack, Level level, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int pulseInterval = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getWirelessRefillIntervalTicks();
        if (serverLevel.getGameTime() % pulseInterval != 0) {
            return;
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverLevel.getServer();
            IcyTotemState state = IcySavedData.get(server).resolvePlayerIcyTotemState(server, serverPlayer.getUUID());
            setIcyTotemState(stack, state);
        }

        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
        if (grid == null) {
            return;
        }

        double currentPower = getAECurrentPower(stack);
        if (currentPower >= MAX_POWER - 1e-6) {
            return;
        }

        double refillAe = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .computeWirelessAeRefillPerPulse(MAX_POWER);
        double needed = Math.min(MAX_POWER - currentPower, refillAe);
        double extracted = grid.getEnergyService().extractAEPower(needed, Actionable.MODULATE, PowerMultiplier.CONFIG);
        if (extracted > 0.0) {
            injectAEPower(stack, extracted, Actionable.MODULATE);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    // ==================== IAEItemPowerStorage ====================

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double max = getAEMaxPower(stack);
        double accepted = Math.min(amount, max - current);
        if (accepted > 0 && mode == Actionable.MODULATE) {
            setAECurrentPower(stack, current + accepted);
        }
        return amount - accepted;
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double extracted = Math.min(amount, current);
        if (extracted > 0 && mode == Actionable.MODULATE) {
            double next = current - extracted;
            setAECurrentPower(stack, next < 1e-6 ? 0.0 : next);
        }
        return extracted;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return MAX_POWER;
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        Double val = stack.get(ModDataComponents.STORED_ENERGY.get());
        return val != null ? Mth.clamp(val, 0.0, MAX_POWER) : 0.0;
    }

    private static void setAECurrentPower(ItemStack stack, double power) {
        stack.set(ModDataComponents.STORED_ENERGY.get(), Mth.clamp(power, 0.0, MAX_POWER));
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack stack) {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double getChargeRate(ItemStack stack) {
        return CHARGE_RATE;
    }

    // ==================== Energy Bar & Tooltip ====================

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        double ratio = getAECurrentPower(stack) / getAEMaxPower(stack);
        return Mth.clamp((int) Math.round(ratio * 13.0), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF8CC4; // Sakura pink AE energy bar
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        long curAe = Math.round(getAECurrentPower(stack));
        long maxAe = Math.round(getAEMaxPower(stack));

        // 1. Quote / flavor text
        tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_soul.quote")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));

        // 2. AE Energy readout
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cryo_soul.energy",
                fmt.format(curAe), fmt.format(maxAe)
        ).withStyle(ChatFormatting.LIGHT_PURPLE));

        // 3. Status readout
        if (isPowered(stack)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_soul.state_active")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_soul.state_unpowered")
                    .withStyle(ChatFormatting.RED));
        }

        // 4. Wireless Access Point link info
        GlobalPos linked = getLinkedPosition(stack);
        if (linked != null) {
            BlockPos p = linked.pos();
            String dim = linked.dimension().location().toString();
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.memory_card.wireless_linked",
                    p.getX(), p.getY(), p.getZ(), dim
            ).withStyle(WirelessLinkHelper.isNetworkOnline(stack) ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.wireless_unlinked")
                    .withStyle(ChatFormatting.GRAY));
        }

        // 5. Living Icy Totem status (Unsummoned / Active / Used)
        IcyTotemState totemState = getIcyTotemState(stack);
        Component statusComp = switch (totemState) {
            case UNSUMMONED -> Component.translatable("tooltip.sakuramemorial.cryo_soul.totem_unsummoned")
                    .withStyle(ChatFormatting.GRAY);
            case ACTIVE -> Component.translatable("tooltip.sakuramemorial.cryo_soul.totem_active")
                    .withStyle(ChatFormatting.GREEN);
            case USED -> Component.translatable("tooltip.sakuramemorial.cryo_soul.totem_used")
                    .withStyle(ChatFormatting.RED);
        };
        tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_soul.icy_totem", statusComp)
                .withStyle(ChatFormatting.AQUA));
    }
}
