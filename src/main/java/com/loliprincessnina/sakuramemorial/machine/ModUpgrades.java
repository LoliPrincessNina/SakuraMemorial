package com.loliprincessnina.sakuramemorial.machine;

import appeng.api.upgrades.Upgrades;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Optional;

/**
 * Registers AE2 upgrade card compatibility for each Sakura machine individually.
 * Because each machine resolves its own {@link SakuraMachineType#getAllowedUpgradeIds()},
 * future upgrade cards (e.g. energy or capacity cards) can be enabled per-machine cleanly.
 */
public final class ModUpgrades {
    private ModUpgrades() {
    }

    public static void register() {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            registerForMachine(machineType);
        }
    }

    private static void registerForMachine(SakuraMachineType machineType) {
        String tooltipGroup = "block.sakuramemorial." + machineType.getId();
        for (ResourceLocation upgradeId : machineType.getAllowedUpgradeIds()) {
            Optional<Item> upgradeItem = BuiltInRegistries.ITEM.getOptional(upgradeId);
            upgradeItem.ifPresent(item -> Upgrades.add(
                    item,
                    machineType.getBlock(),
                    SakuraMachineType.UPGRADE_SLOTS,
                    tooltipGroup
            ));
        }
    }
}
