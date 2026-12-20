package com.loliprincessnina.sakuramemorial.block.entity;

import appeng.api.AECapabilities;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier;
import com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SakuraMemorial.MOD_ID);

    private static final Map<SakuraMachineType, DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMachineBlockEntity>>> MACHINE_BE_TYPES =
            new EnumMap<>(SakuraMachineType.class);

    static {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMachineBlockEntity>> holder =
                    BLOCK_ENTITIES.register(machineType.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SakuraMachineBlockEntity(getType(machineType), pos, state, machineType),
                            machineType.getBlock()
                    ).build(null));
            MACHINE_BE_TYPES.put(machineType, holder);
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMemorialDriveBlockEntity>> SAKURA_MEMORIAL_DRIVE =
            BLOCK_ENTITIES.register("sakura_memorial_drive", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new SakuraMemorialDriveBlockEntity(ModBlockEntities.SAKURA_MEMORIAL_DRIVE.get(), pos, state),
                    ModBlocks.SAKURA_MEMORIAL_DRIVE.get()
            ).build(null));

    private static final Map<SakuraEnergyCellTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraEnergyCellBlockEntity>>> ENERGY_CELL_BE_TYPES =
            new EnumMap<>(SakuraEnergyCellTier.class);

    static {
        for (SakuraEnergyCellTier tier : SakuraEnergyCellTier.values()) {
            DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraEnergyCellBlockEntity>> holder =
                    BLOCK_ENTITIES.register(tier.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SakuraEnergyCellBlockEntity(getEnergyCellType(tier), pos, state, tier),
                            tier.getBlock()
                    ).build(null));
            ENERGY_CELL_BE_TYPES.put(tier, holder);
        }
    }

    public static BlockEntityType<SakuraMachineBlockEntity> getType(SakuraMachineType machineType) {
        return MACHINE_BE_TYPES.get(machineType).get();
    }

    public static BlockEntityType<SakuraEnergyCellBlockEntity> getEnergyCellType(SakuraEnergyCellTier tier) {
        return ENERGY_CELL_BE_TYPES.get(tier).get();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            BlockEntityType<SakuraMachineBlockEntity> type = getType(machineType);
            event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, type, (be, side) -> be);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, SakuraMachineBlockEntity::getExternalItemHandler);
            if (machineType.hasFluidInput() || machineType.hasFluidOutput() || machineType.hasGenericKeySlots()) {
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, SakuraMachineBlockEntity::getExternalFluidHandler);
            }
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (be, side) -> be.getEnergyStorage());
            if (machineType.hasChemicalSlots()) {
                PhasorChemicalBridge.registerCapabilities(event, type);
            }
            if (machineType.hasGenericKeySlots()) {
                event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, type, SakuraMachineBlockEntity::getExternalGenericKeyHandler);
            }
        }

        BlockEntityType<SakuraMemorialDriveBlockEntity> driveType = SAKURA_MEMORIAL_DRIVE.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, driveType, (be, side) -> be);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, driveType, SakuraMemorialDriveBlockEntity::getExternalItemHandler);

        for (SakuraEnergyCellTier tier : SakuraEnergyCellTier.values()) {
            BlockEntityType<SakuraEnergyCellBlockEntity> cellType = getEnergyCellType(tier);
            event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, cellType, (be, side) -> be);
        }

        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new com.loliprincessnina.sakuramemorial.item.CryoSaberItem.FluidHandler(stack),
                com.loliprincessnina.sakuramemorial.item.ModItems.CRYO_SABER.get()
        );
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
