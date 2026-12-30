package com.sakurarina.sakuramemorial.compat.curios;

import com.sakurarina.sakuramemorial.item.IcyTotemState;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Soft-dependency isolation bridge for Curios API.
 * <p>
 * This class NEVER directly imports or references any {@code top.theillusivec4.curios.*}
 * classes, guaranteeing safe loading and zero crashes when Curios is not installed.
 */
public final class CuriosBridge {

    public static final String MOD_ID = "curios";
    public static final String CRYO_SOUL_SLOT_ID = "cryo_soul";
    public static final String MNEMOSYNE_TERMINAL_SLOT_ID = "mnemosyne_terminal";
    public static final String POCKET_WATCH_SLOT_ID = "pocket_watch";
    public static final double CRYO_SOUL_MAX_POWER = 8_192_000.0;
    public static final double DOUBLE_BOLT_ENERGY_COST = 5_000.0;
    public static final double TOTEM_ENERGY_COST = 2_048_000.0;

    private CuriosBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static Item createCryoSoulItem() {
        return CuriosCompat.createCryoSoulItem();
    }

    public static void registerCurioPredicates() {
        if (isLoaded()) {
            CuriosCompat.registerCurioPredicates();
        }
    }

    public static void registerGridLinkable() {
        if (isLoaded() && ModItems.CRYO_SOUL != null) {
            CuriosCompat.registerGridLinkable();
        }
    }

    public static void registerClientItemProperties() {
        if (isLoaded() && ModItems.CRYO_SOUL != null) {
            CuriosCompat.registerClientItemProperties();
        }
    }

    public static void registerClientRenderers() {
        if (isLoaded()) {
            CuriosClientCompat.registerRenderers();
        }
    }

    public static boolean disableOmniToolPhaseInCurios(@Nullable ServerPlayer player) {
        if (!isLoaded() || player == null) {
            return false;
        }
        return CuriosCompat.disableOmniToolPhaseInCurios(player);
    }

    public static boolean hasPoweredCryoSoul(@Nullable LivingEntity owner) {
        if (!isLoaded() || owner == null || ModItems.CRYO_SOUL == null) {
            return false;
        }
        return CuriosCompat.hasPoweredCryoSoul(owner);
    }

    public static boolean hasCryoSoulEnergy(@Nullable LivingEntity owner, double requiredAe) {
        if (!isLoaded() || owner == null || ModItems.CRYO_SOUL == null) {
            return false;
        }
        return CuriosCompat.hasCryoSoulEnergy(owner, requiredAe);
    }

    public static boolean consumeCryoSoulEnergy(@Nullable LivingEntity owner, double costAe) {
        if (!isLoaded() || owner == null || ModItems.CRYO_SOUL == null) {
            return false;
        }
        return CuriosCompat.consumeCryoSoulEnergy(owner, costAe);
    }

    public static void syncTotemStateForPlayer(@Nullable ServerPlayer player, IcyTotemState state) {
        if (!isLoaded() || player == null || ModItems.CRYO_SOUL == null) {
            return;
        }
        CuriosCompat.syncTotemStateForPlayer(player, state);
    }

    /**
     * Scans all Curios slots (main and cosmetic) for the Queen's Castle contraband rule.
     * <ul>
     *   <li>If a removable non-whitelisted curio (or nested contraband) is found, returns that ItemStack
     *       so the caller can kick the player outside the Castle.</li>
     *   <li>If an unremovable non-whitelisted curio (e.g., Ring of the Seven Curses) is found,
     *       allows the player inside while suppressing its positive &amp; Apotheosis attribute modifiers.</li>
     * </ul>
     */
    public static net.minecraft.world.item.ItemStack inspectAndSuppressCastleCurios(
            @Nullable ServerPlayer player,
            java.util.function.Predicate<net.minecraft.world.item.ItemStack> isPureStack
    ) {
        if (!isLoaded() || player == null) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }
        return CuriosCompat.inspectAndSuppressCastleCurios(player, isPureStack);
    }

    public static boolean hasEquippedCurio(@Nullable LivingEntity owner, @Nullable Item targetItem) {
        if (!isLoaded() || owner == null || targetItem == null) {
            return false;
        }
        return CuriosCompat.hasEquippedCurio(owner, targetItem);
    }

    public static double trickleChargeCryoSoul(@Nullable LivingEntity owner, double maxAe) {
        if (!isLoaded() || owner == null || maxAe <= 0.0D) {
            return 0.0D;
        }
        return CuriosCompat.trickleChargeCryoSoul(owner, maxAe);
    }
}
