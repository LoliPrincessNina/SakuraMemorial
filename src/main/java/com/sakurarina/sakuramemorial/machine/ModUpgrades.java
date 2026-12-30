package com.sakurarina.sakuramemorial.machine;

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
        registerForAstralSpire();
        registerForChronoWatchAccelerator();
    }

    private static void registerForChronoWatchAccelerator() {
        var block = com.sakurarina.sakuramemorial.block.ModBlocks.CHRONO_WATCH_ACCELERATOR.get();
        String tooltipGroup = "block.sakuramemorial.chrono_watch_accelerator";
        for (ResourceLocation upgradeId : MachineUpgradeStats.getAllUpgradeIds()) {
            Optional<Item> upgradeItem = BuiltInRegistries.ITEM.getOptional(upgradeId);
            upgradeItem.ifPresent(item -> {
                if (MachineUpgradeStats.isCapacityCard(item)
                        || MachineUpgradeStats.isAccelerationCard(item)
                        || MachineUpgradeStats.isEnergyCard(item)) {
                    Upgrades.add(item, block, 4, tooltipGroup);
                }
            });
        }
    }

    private static void registerForAstralSpire() {
        var controller = com.sakurarina.sakuramemorial.block.ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
        String tooltipGroup = "block.sakuramemorial.astral_convergence_spire_core";
        for (ResourceLocation upgradeId : MachineUpgradeStats.getAllUpgradeIds()) {
            Optional<Item> upgradeItem = BuiltInRegistries.ITEM.getOptional(upgradeId);
            upgradeItem.ifPresent(item -> {
                if (MachineUpgradeStats.isEnergyCard(item)) {
                    return; // Energy Cards are strictly forbidden on Astral Convergence Spire Controller
                }
                if (item == com.sakurarina.sakuramemorial.item.ModItems.AE_OUTPUT_CARD.get()
                        && !com.sakurarina.sakuramemorial.compat.appflux.AppFluxBridge.isLoaded()) {
                    return; // AE Output Card only supported when Applied Flux is loaded
                }
                Upgrades.add(item, controller, 4, tooltipGroup);
            });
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
