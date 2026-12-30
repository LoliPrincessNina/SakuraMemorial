package com.sakurarina.sakuramemorial.event;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge;
import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Runtime automation hooks for the standalone <b>Wireless Mnemosyne Terminal</b>:
 * <ul>
 *   <li><b>Magnet Card</b>: Mode 1 = pull nearby drops straight into ME network (fallback to inventory);
 *       Mode 2 = pull nearby drops to player inventory.</li>
 *   <li><b>Auto-Stow</b>: Inserts picked-up items straight into linked ME network when enabled.</li>
 *   <li><b>Auto-Restock</b>: Refills placed blocks / consumed items directly from linked ME network.</li>
 *   <li><b>ME PickBlock</b>: Pulls requested block stack from linked ME network on middle-click.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class MnemosyneWirelessEvents {

    private static final double MAGNET_RADIUS = 8.0;

    private MnemosyneWirelessEvents() {
    }

    public static ItemStack findWirelessTerminal(Player player) {
        if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL == null) {
            return ItemStack.EMPTY;
        }
        var targetItem = ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get();
        // Check hands & inventory
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (!st.isEmpty() && st.is(targetItem)) {
                return st;
            }
        }
        // Check Curios slots if Curios is loaded
        if (CuriosBridge.isLoaded()) {
            ItemStack found = findInCurios(player, targetItem);
            if (!found.isEmpty()) {
                return found;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack findInCurios(Player player, net.minecraft.world.item.Item targetItem) {
        try {
            Class<?> apiCls = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            var getInv = apiCls.getMethod("getCuriosInventory", net.minecraft.world.entity.LivingEntity.class);
            var opt = (java.util.Optional<?>) getInv.invoke(null, player);
            if (opt.isPresent()) {
                Object handler = opt.get();
                var findFirst = handler.getClass().getMethod("findFirstCurio", net.minecraft.world.item.Item.class);
                var foundOpt = (java.util.Optional<?>) findFirst.invoke(handler, targetItem);
                if (foundOpt.isPresent()) {
                    Object slotRes = foundOpt.get();
                    var stackM = slotRes.getClass().getMethod("stack");
                    Object st = stackM.invoke(slotRes);
                    if (st instanceof ItemStack is && !is.isEmpty()) {
                        return is;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static IGrid resolveActiveGrid(ServerPlayer sp, ItemStack term) {
        if (!(sp.level() instanceof ServerLevel sl)) {
            return null;
        }
        return Ae2WtLibBridge.resolveGridForStack(sl, sp, term);
    }

    /**
     * Resolves the MEStorage to route drops/XP into when the player carries a Wireless Mnemosyne Terminal
     * with ME pickup enabled. When Magnet Mode is 2 (inventory-first), returns {@code null} so inventory wins.
     */
    @Nullable
    public static MEStorage resolveLootMeStorage(ServerPlayer sp) {
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty()) {
            return null;
        }
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null) {
            return null;
        }
        int magMode = state.magnetMode();
        if (magMode == 2) {
            // Mode 2 = prioritize player inventory
            return null;
        }
        boolean mePickupEnabled = (magMode == 1 && Ae2WtLibBridge.hasMagnetCard(term)) || state.stow();
        if (!mePickupEnabled) {
            return null;
        }
        IGrid grid = resolveActiveGrid(sp, term);
        return grid != null ? grid.getStorageService().getInventory() : null;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.isSpectator() || sp.tickCount % 5 != 0) {
            return;
        }
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty() || !Ae2WtLibBridge.hasMagnetCard(term)) {
            return;
        }
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null || state.magnetMode() <= 0) {
            return;
        }
        int mode = state.magnetMode(); // 1 = ME (fallback inv), 2 = Inv only
        AABB box = sp.getBoundingBox().inflate(MAGNET_RADIUS);
        List<ItemEntity> drops = sp.level().getEntitiesOfClass(ItemEntity.class, box,
                ie -> ie.isAlive() && !ie.getItem().isEmpty() && !ie.hasPickUpDelay());
        if (drops.isEmpty()) {
            return;
        }
        IGrid grid = (mode == 1) ? resolveActiveGrid(sp, term) : null;
        MEStorage me = grid != null ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(sp);

        for (ItemEntity ie : drops) {
            ItemStack item = ie.getItem();
            if (me != null) {
                AEItemKey key = AEItemKey.of(item);
                if (key != null) {
                    long inserted = me.insert(key, item.getCount(), Actionable.MODULATE, src);
                    if (inserted >= item.getCount()) {
                        ie.discard();
                        continue;
                    } else if (inserted > 0L) {
                        item.shrink((int) inserted);
                    }
                }
            }
            // Pull remaining to player
            ie.setPos(sp.getX(), sp.getY() + 0.25, sp.getZ());
        }
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp)) {
            return;
        }
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty()) {
            return;
        }
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null || !state.stow()) {
            return;
        }
        ItemStack stack = event.getItemEntity().getItem();
        if (stack.isEmpty()) {
            return;
        }
        IGrid grid = resolveActiveGrid(sp, term);
        if (grid == null) {
            return;
        }
        AEItemKey key = AEItemKey.of(stack);
        if (key == null) {
            return;
        }
        long put = grid.getStorageService().getInventory().insert(
                key, stack.getCount(), Actionable.MODULATE, IActionSource.ofPlayer(sp));
        if (put > 0L) {
            stack.shrink((int) put);
            if (stack.isEmpty()) {
                event.getItemEntity().discard();
                event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.getAbilities().instabuild) {
            return;
        }
        ItemStack main = sp.getMainHandItem();
        ItemStack off = sp.getOffhandItem();
        if (!main.isEmpty() && main.is(event.getPlacedBlock().getBlock().asItem())) {
            tryRestockStack(sp, main, InteractionHand.MAIN_HAND);
        } else if (!off.isEmpty() && off.is(event.getPlacedBlock().getBlock().asItem())) {
            tryRestockStack(sp, off, InteractionHand.OFF_HAND);
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.getAbilities().instabuild) {
            return;
        }
        ItemStack used = event.getItem();
        ItemStack result = event.getResultStack();
        if (used.isEmpty()) return;
        if (result.isEmpty() || (ItemStack.isSameItemSameComponents(used, result) && result.getCount() < result.getMaxStackSize())) {
            tryRestockTarget(sp, used, result, event::setResultStack);
        }
    }

    private static void tryRestockStack(ServerPlayer sp, ItemStack held, InteractionHand hand) {
        if (held.isEmpty() || held.getMaxStackSize() <= 1 || held.getCount() >= held.getMaxStackSize()) {
            return;
        }
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty()) return;
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null || !state.restock()) return;
        IGrid grid = resolveActiveGrid(sp, term);
        if (grid == null) return;

        AEItemKey key = AEItemKey.of(held);
        if (key == null) return;
        int want = held.getMaxStackSize() - held.getCount();
        long taken = grid.getStorageService().getInventory().extract(
                key, want, Actionable.MODULATE, IActionSource.ofPlayer(sp));
        if (taken > 0L) {
            held.grow((int) taken);
            sp.setItemInHand(hand, held);
        }
    }

    private static void tryRestockTarget(
            ServerPlayer sp, ItemStack template, ItemStack current, java.util.function.Consumer<ItemStack> setter
    ) {
        if (template.getMaxStackSize() <= 1) return;
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty()) return;
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null || !state.restock()) return;
        IGrid grid = resolveActiveGrid(sp, term);
        if (grid == null) return;

        AEItemKey key = AEItemKey.of(template);
        if (key == null) return;
        int curCount = current.isEmpty() ? 0 : current.getCount();
        int want = template.getMaxStackSize() - curCount;
        if (want <= 0) return;
        long taken = grid.getStorageService().getInventory().extract(
                key, want, Actionable.MODULATE, IActionSource.ofPlayer(sp));
        if (taken > 0L) {
            if (current.isEmpty()) {
                setter.accept(key.toStack((int) taken));
            } else {
                current.grow((int) taken);
            }
        }
    }

    /**
     * Server-side handler for Wireless ME PickBlock: pulls up to 1 stack of {@code wanted} from the
     * player's linked Wireless Mnemosyne Terminal into the selected hotbar slot.
     */
    public static void handlePickBlock(ServerPlayer sp, ItemStack wanted) {
        if (wanted.isEmpty() || sp.getAbilities().instabuild) {
            return;
        }
        ItemStack term = findWirelessTerminal(sp);
        if (term.isEmpty()) return;
        var state = term.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
        if (state == null || !state.pickBlock()) return;
        IGrid grid = resolveActiveGrid(sp, term);
        if (grid == null) return;

        AEItemKey key = AEItemKey.of(wanted);
        if (key == null) return;
        int want = Math.min(wanted.getMaxStackSize(), 64);
        long taken = grid.getStorageService().getInventory().extract(
                key, want, Actionable.MODULATE, IActionSource.ofPlayer(sp));
        if (taken <= 0L) {
            return;
        }
        ItemStack pulled = key.toStack((int) taken);
        int selected = sp.getInventory().selected;
        ItemStack existing = sp.getInventory().getItem(selected);
        if (existing.isEmpty()) {
            sp.getInventory().setItem(selected, pulled);
        } else {
            int freeSlot = sp.getInventory().getFreeSlot();
            if (freeSlot >= 0) {
                sp.getInventory().setItem(freeSlot, existing);
                sp.getInventory().setItem(selected, pulled);
            } else {
                // Return to ME if player inventory is completely full
                grid.getStorageService().getInventory().insert(key, taken, Actionable.MODULATE, IActionSource.ofPlayer(sp));
            }
        }
    }
}
