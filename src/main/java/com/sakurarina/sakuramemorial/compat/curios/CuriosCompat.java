package com.sakurarina.sakuramemorial.compat.curios;

import appeng.api.config.Actionable;
import appeng.api.features.GridLinkables;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.IcyTotemState;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Optional;

/**
 * Isolated Curios API implementation. MUST ONLY be touched via {@link CuriosBridge}
 * when {@code curios} is confirmed loaded.
 */
final class CuriosCompat {

    private CuriosCompat() {
    }

    static Item createCryoSoulItem() {
        return new CryoSoulItem();
    }

    static void registerCurioPredicates() {
        CuriosApi.registerCurioPredicate(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "strict_tag"),
                slotResult -> {
                    String id = slotResult.slotContext().identifier();
                    var strictTag = net.minecraft.tags.ItemTags.create(
                            ResourceLocation.fromNamespaceAndPath(CuriosBridge.MOD_ID, id));
                    return slotResult.stack().is(strictTag);
                }
        );
    }

    static void registerGridLinkable() {
        if (ModItems.CRYO_SOUL != null) {
            GridLinkables.register(ModItems.CRYO_SOUL.get(), CryoSoulItem.LINKABLE_HANDLER);
        }
    }

    static void registerClientItemProperties() {
        if (ModItems.CRYO_SOUL != null) {
            net.minecraft.client.renderer.item.ItemProperties.register(
                    ModItems.CRYO_SOUL.get(),
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "offline"),
                    (stack, level, entity, seed) -> CryoSoulItem.isPowered(stack) ? 0.0F : 1.0F
            );
        }
    }

    /**
     * Resolves the ONLY active Cryo-Soul for {@code owner} under strict slot and lowest-index rules:
     * <ol>
     *   <li>Only inspects the dedicated {@code cryo_soul} slot handler (items in any other slot,
     *       including generic {@code curio} slots, are completely ignored).</li>
     *   <li>Scans from index {@code 0} upward and immediately returns the FIRST (lowest-index)
     *       {@link CryoSoulItem} found. Higher-index duplicates are NEVER checked, even if the
     *       lowest-index Cryo-Soul has 0 AE.</li>
     * </ol>
     */
    static ItemStack getActiveCryoSoul(LivingEntity owner) {
        Optional<ICuriosItemHandler> optHandler = CuriosApi.getCuriosInventory(owner);
        if (optHandler.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Optional<ICurioStacksHandler> optSlot = optHandler.get().getStacksHandler(CuriosBridge.CRYO_SOUL_SLOT_ID);
        if (optSlot.isEmpty()) {
            return ItemStack.EMPTY;
        }
        IDynamicStackHandler stacks = optSlot.get().getStacks();
        int slots = stacks.getSlots();
        for (int i = 0; i < slots; i++) {
            ItemStack stack = stacks.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof CryoSoulItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    static boolean hasPoweredCryoSoul(LivingEntity owner) {
        ItemStack active = getActiveCryoSoul(owner);
        return !active.isEmpty() && CryoSoulItem.isPowered(active);
    }

    static boolean hasCryoSoulEnergy(LivingEntity owner, double requiredAe) {
        ItemStack active = getActiveCryoSoul(owner);
        if (active.isEmpty() || !(active.getItem() instanceof CryoSoulItem item)) {
            return false;
        }
        return item.getAECurrentPower(active) >= requiredAe;
    }

    static boolean consumeCryoSoulEnergy(LivingEntity owner, double costAe) {
        ItemStack active = getActiveCryoSoul(owner);
        if (active.isEmpty() || !(active.getItem() instanceof CryoSoulItem item)) {
            return false;
        }
        if (item.getAECurrentPower(active) < costAe) {
            return false;
        }
        double extracted = item.extractAEPower(active, costAe, Actionable.MODULATE);
        return extracted >= costAe - 1e-6;
    }

    static void syncTotemStateForPlayer(ServerPlayer player, IcyTotemState state) {
        int invSize = player.getInventory().getContainerSize();
        for (int i = 0; i < invSize; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof CryoSoulItem) {
                CryoSoulItem.setIcyTotemState(stack, state);
            }
        }
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (ICurioStacksHandler slotHandler : handler.getCurios().values()) {
                IDynamicStackHandler stacks = slotHandler.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty() && stack.getItem() instanceof CryoSoulItem) {
                        CryoSoulItem.setIcyTotemState(stack, state);
                    }
                }
            }
        });
    }

    static ItemStack inspectAndSuppressCastleCurios(
            ServerPlayer player,
            java.util.function.Predicate<ItemStack> isPureStack
    ) {
        Optional<ICuriosItemHandler> optHandler = CuriosApi.getCuriosInventory(player);
        if (optHandler.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ICuriosItemHandler handler = optHandler.get();
        for (var entry : handler.getCurios().entrySet()) {
            String slotId = entry.getKey();
            ICurioStacksHandler slotHandler = entry.getValue();
            IDynamicStackHandler mainStacks = slotHandler.getStacks();
            for (int i = 0; i < mainStacks.getSlots(); i++) {
                ItemStack stack = mainStacks.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (!isPureStack.test(stack)) {
                    var slotCtx = new top.theillusivec4.curios.api.SlotContext(slotId, player, i, false, true);
                    boolean removable = CuriosApi.getCurio(stack).map(c -> c.canUnequip(slotCtx)).orElse(true)
                            && !net.minecraft.world.item.enchantment.EnchantmentHelper.has(
                                    stack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
                    if (removable) {
                        return stack;
                    }
                    // Unremovable cursed curio (e.g., Ring of the Seven Curses): allow entry, strip positive bonuses
                    suppressPositiveModifiersForCurio(player, stack, slotCtx);
                }
            }
            IDynamicStackHandler cosmeticStacks = slotHandler.getCosmeticStacks();
            for (int i = 0; i < cosmeticStacks.getSlots(); i++) {
                ItemStack stack = cosmeticStacks.getStackInSlot(i);
                if (!stack.isEmpty() && !isPureStack.test(stack)) {
                    var slotCtx = new top.theillusivec4.curios.api.SlotContext(slotId, player, i, true, true);
                    boolean removable = CuriosApi.getCurio(stack).map(c -> c.canUnequip(slotCtx)).orElse(true);
                    if (removable) {
                        return stack;
                    }
                    suppressPositiveModifiersForCurio(player, stack, slotCtx);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void suppressPositiveModifiersForCurio(
            ServerPlayer player,
            ItemStack stack,
            top.theillusivec4.curios.api.SlotContext slotCtx
    ) {
        ResourceLocation slotModId = ResourceLocation.fromNamespaceAndPath(
                "curios", slotCtx.identifier() + "_" + slotCtx.index());
        CuriosApi.getCurio(stack).ifPresent(curio -> {
            var mods = curio.getAttributeModifiers(slotCtx, slotModId);
            if (mods == null) {
                return;
            }
            for (var e : mods.entries()) {
                var attrInst = player.getAttribute(e.getKey());
                if (attrInst != null && e.getValue().amount() > 0.0D) {
                    attrInst.removeModifier(e.getValue().id());
                }
            }
        });
        stripApotheosisPlayerModifiers(player);
    }

    private static void stripApotheosisPlayerModifiers(ServerPlayer player) {
        for (var inst : player.getAttributes().getSyncableAttributes()) {
            java.util.List<ResourceLocation> toRemove = new java.util.ArrayList<>();
            for (var mod : inst.getModifiers()) {
                String ns = mod.id().getNamespace();
                if (ns.contains("apoth")) {
                    if (mod.amount() > 0.0D) {
                        toRemove.add(mod.id());
                    }
                }
            }
            for (ResourceLocation id : toRemove) {
                inst.removeModifier(id);
            }
        }
    }

    static boolean hasEquippedCurio(LivingEntity owner, Item targetItem) {
        Optional<ICuriosItemHandler> optHandler = CuriosApi.getCuriosInventory(owner);
        if (optHandler.isEmpty()) {
            return false;
        }
        for (ICurioStacksHandler slotHandler : optHandler.get().getCurios().values()) {
            IDynamicStackHandler stacks = slotHandler.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(targetItem)) {
                    return true;
                }
            }
        }
        return false;
    }

    static double trickleChargeCryoSoul(LivingEntity owner, double maxAe) {
        double used = 0.0D;
        ItemStack active = getActiveCryoSoul(owner);
        if (!active.isEmpty() && active.getItem() instanceof CryoSoulItem item) {
            double cur = item.getAECurrentPower(active);
            double max = item.getAEMaxPower(active);
            if (cur < max - 0.5D) {
                double toInject = Math.min(maxAe, max - cur);
                double leftover = item.injectAEPower(active, toInject, Actionable.MODULATE);
                used += Math.max(0.0D, toInject - leftover);
            }
        }
        double remaining = maxAe - used;
        if (remaining > 1.0D) {
            Optional<ICuriosItemHandler> optHandler = CuriosApi.getCuriosInventory(owner);
            if (optHandler.isPresent()) {
                for (var entry : optHandler.get().getCurios().entrySet()) {
                    if (CuriosBridge.CRYO_SOUL_SLOT_ID.equals(entry.getKey())) {
                        continue;
                    }
                    IDynamicStackHandler stacks = entry.getValue().getStacks();
                    for (int i = 0; i < stacks.getSlots() && remaining > 1.0D; i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty()
                                && stack.getItem() instanceof appeng.api.implementations.items.IAEItemPowerStorage storage) {
                            double cur = storage.getAECurrentPower(stack);
                            double max = storage.getAEMaxPower(stack);
                            if (cur < max - 0.5D) {
                                double toInject = Math.min(remaining, max - cur);
                                double leftover = storage.injectAEPower(stack, toInject, Actionable.MODULATE);
                                double injected = Math.max(0.0D, toInject - leftover);
                                used += injected;
                                remaining -= injected;
                            }
                        }
                    }
                    if (remaining <= 1.0D) {
                        break;
                    }
                }
            }
        }
        return used;
    }

    static boolean disableOmniToolPhaseInCurios(ServerPlayer player) {
        Optional<ICuriosItemHandler> optHandler = CuriosApi.getCuriosInventory(player);
        if (optHandler.isEmpty()) {
            return false;
        }
        boolean changed = false;
        for (ICurioStacksHandler slotHandler : optHandler.get().getCurios().values()) {
            IDynamicStackHandler stacks = slotHandler.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                changed |= com.sakurarina.sakuramemorial.event.CosmiliteOmniToolExtraEvents
                        .disablePhaseOnStack(stacks.getStackInSlot(i));
            }
            IDynamicStackHandler cosmetics = slotHandler.getCosmeticStacks();
            for (int i = 0; i < cosmetics.getSlots(); i++) {
                changed |= com.sakurarina.sakuramemorial.event.CosmiliteOmniToolExtraEvents
                        .disablePhaseOnStack(cosmetics.getStackInSlot(i));
            }
        }
        return changed;
    }
}
