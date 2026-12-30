package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier;
import com.sakurarina.sakuramemorial.event.MemorialRiuriArmorEvents;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Memorial Riuri Armor Set (幻忆琉璃套装) — Endgame AE-powered invisible crystalline armor.
 * <ul>
 *   <li>Per-piece AE Capacity: equal to Supreme Sakura Memorial Energy Cell (419,430,400,000 AE)</li>
 *   <li>Completely transparent when worn (empty armor material layers)</li>
 *   <li>Unpowered: plain Netherite defense/toughness, all enchantments disabled (DataComponents preserved)</li>
 *   <li>Powered (partial set): enchantments active, cherry blossom particles scale with powered pieces</li>
 *   <li>Powered (full 4-piece set): creative flight, elemental/environmental immunities (0 AE),
 *       AE damage absorption (16k AE direct / 256k AE magic &amp; sonic boom, split across 4 pieces),
 *       and Phantom of the Past fatal damage totem fallback (Bypass/Void excluded)</li>
 * </ul>
 */
public class MemorialRiuriArmorItem extends ArmorItem implements IAEItemPowerStorage, IDynamicNameItem {

    public static final long MAX_POWER_LONG = SakuraEnergyCellTier.MEMORIAL.getMaxPowerLong();
    public static final double MAX_POWER = (double) MAX_POWER_LONG;
    private static final double CHARGE_RATE = MAX_POWER / 100.0;

    public static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof MemorialRiuriArmorItem;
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

    public MemorialRiuriArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterials.MEMORIAL_RIURI, type,
                new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    // ==================== Neon Dynamic Name ====================

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return CosmiliteOmniToolItem.buildStaticNeonName(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return CosmiliteOmniToolItem.buildDynamicNeonName(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    // ==================== Indestructible / Unpowered Enchantment Suppression ====================

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        // AE-powered armor never takes durability damage
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        if (!isPowered(stack)) {
            return 0;
        }
        return super.getEnchantmentLevel(stack, enchantment);
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        if (!isPowered(stack)) {
            return ItemEnchantments.EMPTY;
        }
        return super.getAllEnchantments(stack, lookup);
    }

    // ==================== Set & Power Helpers ====================

    public static boolean isPowered(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof MemorialRiuriArmorItem item)) {
            return false;
        }
        return item.getAECurrentPower(stack) > 0.0;
    }

    public static int countPoweredWornPieces(@Nullable LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int count = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack piece = entity.getItemBySlot(slot);
            if (piece.getItem() instanceof MemorialRiuriArmorItem armor
                    && armor.getEquipmentSlot() == slot
                    && isPowered(piece)) {
                count++;
            }
        }
        return count;
    }

    public static boolean isFullSetActive(@Nullable LivingEntity entity) {
        return countPoweredWornPieces(entity) == 4;
    }

    /**
     * Extracts {@code totalRequired} AE evenly across all 4 worn Memorial Riuri armor pieces.
     * If any piece lacks its share, the shortfall is automatically redistributed among the
     * remaining powered pieces. If total energy is insufficient, all 4 pieces are drained to 0.
     *
     * @return the actual total AE extracted across all 4 pieces
     */
    public static double extractDistributedPower(Player player, double totalRequired) {
        if (totalRequired <= 0.0) {
            return 0.0;
        }
        ItemStack[] pieces = new ItemStack[4];
        MemorialRiuriArmorItem[] items = new MemorialRiuriArmorItem[4];
        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.getItem() instanceof MemorialRiuriArmorItem armor) {
                pieces[i] = stack;
                items[i] = armor;
            }
        }

        double remaining = totalRequired;
        double totalExtracted = 0.0;

        for (int pass = 0; pass < 4 && remaining > 1e-6; pass++) {
            int availableCount = 0;
            for (int i = 0; i < 4; i++) {
                if (items[i] != null && items[i].getAECurrentPower(pieces[i]) > 1e-6) {
                    availableCount++;
                }
            }
            if (availableCount == 0) {
                break;
            }
            double share = remaining / availableCount;
            double passExtracted = 0.0;
            for (int i = 0; i < 4; i++) {
                if (items[i] != null && items[i].getAECurrentPower(pieces[i]) > 1e-6) {
                    double pulled = items[i].extractAEPower(pieces[i], share, Actionable.MODULATE);
                    passExtracted += pulled;
                    remaining -= pulled;
                    totalExtracted += pulled;
                }
            }
            if (passExtracted <= 1e-6) {
                break;
            }
        }
        return totalExtracted;
    }

    // ==================== Wireless Auto-Refill ====================

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int pulseInterval = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getWirelessRefillIntervalTicks();
        if (serverLevel.getGameTime() % pulseInterval != 0) {
            return;
        }
        // Seal wireless AE armor recharging inside active prohibition Queen's Castles
        if (entity != null && com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData
                .isInActiveProhibitionCastle(serverLevel, entity.blockPosition())) {
            return;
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
        return 0xFF8CC4;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        long curAe = Math.round(getAECurrentPower(stack));
        long maxAe = Math.round(getAEMaxPower(stack));

        // 1. AE Energy readout
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memorial_riuri_armor.energy",
                fmt.format(curAe), fmt.format(maxAe)
        ).withStyle(ChatFormatting.LIGHT_PURPLE));

        // 2. Unpowered warning
        if (!isPowered(stack)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_riuri_armor.unpowered")
                    .withStyle(ChatFormatting.RED));
        }

        // 3. Dream's Blessing (full-set status) & Phantom of the Past (totem fallback cooldown)
        boolean fullSetActive = false;
        long totemRemaining = 0L;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            fullSetActive = ClientBridge.isLocalPlayerFullSetActive();
            totemRemaining = ClientBridge.getLocalTotemRemainingTicks();
        }

        Component blessingStatus = Component.translatable(fullSetActive
                ? "tooltip.sakuramemorial.memorial_riuri_armor.status_active"
                : "tooltip.sakuramemorial.memorial_riuri_armor.status_inactive")
                .withStyle(fullSetActive ? ChatFormatting.GREEN : ChatFormatting.RED);
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_riuri_armor.dreams_blessing")
                .withStyle(ChatFormatting.AQUA)
                .append(blessingStatus));

        Component phantomStatus;
        if (!fullSetActive) {
            phantomStatus = Component.translatable("tooltip.sakuramemorial.memorial_riuri_armor.status_inactive")
                    .withStyle(ChatFormatting.RED);
        } else if (totemRemaining <= 0L) {
            phantomStatus = Component.translatable("tooltip.sakuramemorial.memorial_riuri_armor.phantom_ready")
                    .withStyle(ChatFormatting.GREEN);
        } else {
            long seconds = (totemRemaining + 19L) / 20L;
            phantomStatus = Component.translatable(
                    "tooltip.sakuramemorial.memorial_riuri_armor.phantom_cooldown",
                    totemRemaining, seconds
            ).withStyle(ChatFormatting.RED);
        }
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_riuri_armor.phantom_of_the_past")
                .withStyle(ChatFormatting.AQUA)
                .append(phantomStatus));

        // 4. Wireless Access Point link status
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
    }

    private static final class ClientBridge {
        private static boolean isLocalPlayerFullSetActive() {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            return MemorialRiuriArmorItem.isFullSetActive(player);
        }

        private static long getLocalTotemRemainingTicks() {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            return level == null ? 0L : MemorialRiuriArmorEvents.getClientTotemRemainingTicks(level.getGameTime());
        }
    }
}
