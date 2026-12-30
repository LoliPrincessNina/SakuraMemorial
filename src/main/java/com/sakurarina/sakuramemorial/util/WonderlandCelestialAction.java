package com.sakurarina.sakuramemorial.util;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Shared celestial Time &amp; Weather presets and differentiated 4-suit block costs
 * used by both {@code ChronoWeatherStaffItem} and {@code FourSuitCelestialAnchorBlockEntity}.
 */
public enum WonderlandCelestialAction {
    TIME_DAWN(true, 0L, 2, 0, 1, 0, 16_000.0, 4, 0, 3, 0, 48.0, "time_dawn"),
    TIME_NOON(true, 6000L, 5, 0, 0, 0, 24_000.0, 8, 0, 4, 0, 64.0, "time_noon"),
    TIME_DUSK(true, 12000L, 1, 0, 4, 0, 20_000.0, 2, 0, 8, 0, 48.0, "time_dusk"),
    TIME_MIDNIGHT(true, 18000L, 0, 5, 0, 0, 24_000.0, 0, 8, 4, 0, 64.0, "time_midnight"),
    WEATHER_CLEAR(false, -1L, 3, 0, 1, 0, 20_000.0, 6, 0, 3, 0, 48.0, "weather_clear"),
    WEATHER_RAIN(false, -1L, 0, 0, 0, 6, 36_000.0, 0, 0, 4, 10, 96.0, "weather_rain"),
    WEATHER_THUNDER(false, -1L, 0, 8, 0, 6, 80_000.0, 0, 16, 4, 12, 256.0, "weather_thunder");

    public final boolean isTime;
    public final long targetTick;
    public final int hearts;
    public final int spades;
    public final int diamonds;
    public final int clubs;
    public final double switchAe;
    public final int lockHearts;
    public final int lockSpades;
    public final int lockDiamonds;
    public final int lockClubs;
    public final double lockUpkeepAePerTick;
    public final String translationKey;

    WonderlandCelestialAction(
            boolean isTime,
            long targetTick,
            int hearts, int spades, int diamonds, int clubs,
            double switchAe,
            int lockHearts, int lockSpades, int lockDiamonds, int lockClubs,
            double lockUpkeepAePerTick,
            String id
    ) {
        this.isTime = isTime;
        this.targetTick = targetTick;
        this.hearts = hearts;
        this.spades = spades;
        this.diamonds = diamonds;
        this.clubs = clubs;
        this.switchAe = switchAe;
        this.lockHearts = lockHearts;
        this.lockSpades = lockSpades;
        this.lockDiamonds = lockDiamonds;
        this.lockClubs = lockClubs;
        this.lockUpkeepAePerTick = lockUpkeepAePerTick;
        this.translationKey = "gui.sakuramemorial.celestial." + id;
    }

    public static WonderlandCelestialAction byTimeIndex(int idx) {
        return switch (Math.floorMod(idx, 4)) {
            case 0 -> TIME_DAWN;
            case 1 -> TIME_NOON;
            case 2 -> TIME_DUSK;
            default -> TIME_MIDNIGHT;
        };
    }

    public static WonderlandCelestialAction byWeatherIndex(int idx) {
        return switch (Math.floorMod(idx, 3)) {
            case 0 -> WEATHER_CLEAR;
            case 1 -> WEATHER_RAIN;
            default -> WEATHER_THUNDER;
        };
    }

    public static WonderlandCelestialAction byOrdinal(int ord) {
        WonderlandCelestialAction[] vals = values();
        return vals[Math.floorMod(ord, vals.length)];
    }

    public int timeIndex() {
        return switch (this) {
            case TIME_DAWN -> 0;
            case TIME_NOON -> 1;
            case TIME_DUSK -> 2;
            case TIME_MIDNIGHT -> 3;
            default -> 0;
        };
    }

    public int weatherIndex() {
        return switch (this) {
            case WEATHER_CLEAR -> 0;
            case WEATHER_RAIN -> 1;
            case WEATHER_THUNDER -> 2;
            default -> 0;
        };
    }

    public static Item getSuitItem(int suitIndex) {
        return switch (suitIndex) {
            case 0 -> ModBlocks.CARD_SUIT_HEART_BLOCK.asItem();
            case 1 -> ModBlocks.CARD_SUIT_SPADE_BLOCK.asItem();
            case 2 -> ModBlocks.CARD_SUIT_DIAMOND_BLOCK.asItem();
            default -> ModBlocks.CARD_SUIT_CLUB_BLOCK.asItem();
        };
    }

    public int[] switchSuitCounts() {
        return new int[]{hearts, spades, diamonds, clubs};
    }

    public int[] lockSuitCounts() {
        return new int[]{lockHearts, lockSpades, lockDiamonds, lockClubs};
    }

    public String formatCost(boolean forLock) {
        int[] c = forLock ? lockSuitCounts() : switchSuitCounts();
        StringBuilder sb = new StringBuilder();
        String[] syms = {"♥", "♠", "♦", "♣"};
        for (int i = 0; i < 4; i++) {
            if (c[i] > 0) {
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(syms[i]).append(c[i]);
            }
        }
        return sb.toString();
    }

    public void applyToLevel(ServerLevel level, boolean broadcastNow) {
        if (this.isTime) {
            if (!level.dimensionType().hasFixedTime()) {
                long dayBase = (level.getDayTime() / 24000L) * 24000L;
                level.setDayTime(dayBase + this.targetTick);
                if (broadcastNow) {
                    ClientboundSetTimePacket pkt = new ClientboundSetTimePacket(
                            level.getGameTime(),
                            level.getDayTime(),
                            level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
                    );
                    for (ServerPlayer sp : level.players()) {
                        sp.connection.send(pkt);
                    }
                }
            }
        } else {
            switch (this) {
                case WEATHER_CLEAR -> level.setWeatherParameters(12000, 0, false, false);
                case WEATHER_RAIN -> level.setWeatherParameters(0, 12000, true, false);
                case WEATHER_THUNDER -> level.setWeatherParameters(0, 12000, true, true);
                default -> {
                }
            }
        }
    }

    // ==================== Atomic Suit Consumption ====================

    public static boolean tryConsumeFromPlayerAndGrid(
            Inventory inv,
            @Nullable IGrid grid,
            IActionSource source,
            int[] required
    ) {
        MEStorage me = grid != null ? grid.getStorageService().getInventory() : null;
        // 1. Pre-check availability
        for (int s = 0; s < 4; s++) {
            int need = required[s];
            if (need <= 0) continue;
            Item item = getSuitItem(s);
            int inInv = countInInventory(inv, item);
            int rem = need - inInv;
            if (rem > 0) {
                if (me == null) {
                    return false;
                }
                long canExtract = me.extract(AEItemKey.of(item), rem, Actionable.SIMULATE, source);
                if (canExtract < rem) {
                    return false;
                }
            }
        }
        // 2. Deduct atomically
        for (int s = 0; s < 4; s++) {
            int need = required[s];
            if (need <= 0) continue;
            Item item = getSuitItem(s);
            int tookInv = takeFromInventory(inv, item, need);
            int rem = need - tookInv;
            if (rem > 0 && me != null) {
                me.extract(AEItemKey.of(item), rem, Actionable.MODULATE, source);
            }
        }
        return true;
    }

    public static boolean tryConsumeFromHandlerAndGrid(
            IItemHandler handler,
            @Nullable IGrid grid,
            IActionSource source,
            int[] required
    ) {
        MEStorage me = grid != null ? grid.getStorageService().getInventory() : null;
        // 1. Pre-check
        for (int s = 0; s < 4; s++) {
            int need = required[s];
            if (need <= 0) continue;
            Item item = getSuitItem(s);
            int inSlot = handler.getStackInSlot(s).is(item) ? handler.getStackInSlot(s).getCount() : 0;
            int rem = need - inSlot;
            if (rem > 0) {
                if (me == null) {
                    return false;
                }
                long canExtract = me.extract(AEItemKey.of(item), rem, Actionable.SIMULATE, source);
                if (canExtract < rem) {
                    return false;
                }
            }
        }
        // 2. Deduct
        for (int s = 0; s < 4; s++) {
            int need = required[s];
            if (need <= 0) continue;
            Item item = getSuitItem(s);
            ItemStack extracted = handler.extractItem(s, need, false);
            int rem = need - extracted.getCount();
            if (rem > 0 && me != null) {
                me.extract(AEItemKey.of(item), rem, Actionable.MODULATE, source);
            }
        }
        return true;
    }

    private static int countInInventory(Inventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                total += st.getCount();
            }
        }
        return total;
    }

    private static int takeFromInventory(Inventory inv, Item item, int amount) {
        int taken = 0;
        for (int i = 0; i < inv.getContainerSize() && taken < amount; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                int take = Math.min(amount - taken, st.getCount());
                st.shrink(take);
                taken += take;
            }
        }
        return taken;
    }
}
