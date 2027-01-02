package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.AECapabilities;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMemorialPatternProviderBlockEntity>> SAKURA_MEMORIAL_PATTERN_PROVIDER =
            BLOCK_ENTITIES.register("sakura_memorial_pattern_provider", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new SakuraMemorialPatternProviderBlockEntity(ModBlockEntities.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), pos, state),
                    ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMemorialInterfaceBlockEntity>> SAKURA_MEMORIAL_INTERFACE =
            BLOCK_ENTITIES.register("sakura_memorial_interface", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new SakuraMemorialInterfaceBlockEntity(ModBlockEntities.SAKURA_MEMORIAL_INTERFACE.get(), pos, state),
                    ModBlocks.SAKURA_MEMORIAL_INTERFACE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralPedestalBlockEntity>> ASTRAL_PEDESTAL =
            BLOCK_ENTITIES.register("astral_pedestal", () -> BlockEntityType.Builder.of(
                    AstralPedestalBlockEntity::new,
                    ModBlocks.ASTRAL_PEDESTAL.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraMonolithBlockEntity>> SAKURA_MONOLITH =
            BLOCK_ENTITIES.register("sakura_monolith", () -> BlockEntityType.Builder.of(
                    SakuraMonolithBlockEntity::new,
                    ModBlocks.SAKURA_MONOLITH.get(),
                    ModBlocks.FROST_MONOLITH.get(),
                    ModBlocks.STARDUST_MONOLITH.get()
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

    // ==================== Astral Convergence Spire Multiblock BlockEntities ====================

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralSpireControllerBlockEntity>> ASTRAL_SPIRE_CONTROLLER =
            BLOCK_ENTITIES.register("astral_convergence_spire_core", () -> BlockEntityType.Builder.of(
                    AstralSpireControllerBlockEntity::new,
                    ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()
            ).build(null));

    private static final Map<com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralSpireUnitBlockEntity>>> SPIRE_UNIT_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.class);

    static {
        for (var kind : com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.values()) {
            if (!kind.isRegistered()) {
                continue;
            }
            DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralSpireUnitBlockEntity>> holder =
                    BLOCK_ENTITIES.register(kind.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AstralSpireUnitBlockEntity(getSpireUnitType(kind), pos, state, kind),
                            kind.getBlockOrNull()
                    ).build(null));
            SPIRE_UNIT_BE_TYPES.put(kind, holder);
        }
    }

    private static final Map<com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralSpireEnergyCellBlockEntity>>> SPIRE_CELL_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.class);

    static {
        for (var tier : com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.values()) {
            DeferredHolder<BlockEntityType<?>, BlockEntityType<AstralSpireEnergyCellBlockEntity>> holder =
                    BLOCK_ENTITIES.register(tier.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AstralSpireEnergyCellBlockEntity(getSpireEnergyCellType(tier), pos, state, tier),
                            tier.getBlock()
                    ).build(null));
            SPIRE_CELL_BE_TYPES.put(tier, holder);
        }
    }

    public static BlockEntityType<SakuraMachineBlockEntity> getType(SakuraMachineType machineType) {
        return MACHINE_BE_TYPES.get(machineType).get();
    }

    public static BlockEntityType<SakuraEnergyCellBlockEntity> getEnergyCellType(SakuraEnergyCellTier tier) {
        return ENERGY_CELL_BE_TYPES.get(tier).get();
    }

    public static BlockEntityType<AstralSpireUnitBlockEntity> getSpireUnitType(
            com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind kind
    ) {
        return SPIRE_UNIT_BE_TYPES.get(kind).get();
    }

    public static BlockEntityType<AstralSpireEnergyCellBlockEntity> getSpireEnergyCellType(
            com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier tier
    ) {
        return SPIRE_CELL_BE_TYPES.get(tier).get();
    }

    // ==================== Permafrost Pantheon Multiblock BlockEntities ====================

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PermafrostPantheonControllerBlockEntity>> PERMAFROST_PANTHEON_CONTROLLER =
            BLOCK_ENTITIES.register("permafrost_pantheon_core", () -> BlockEntityType.Builder.of(
                    PermafrostPantheonControllerBlockEntity::new,
                    ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()
            ).build(null));

    private static final Map<com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<PermafrostPantheonUnitBlockEntity>>> PANTHEON_UNIT_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.class);

    static {
        for (var kind : com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.values()) {
            if (!kind.isRegistered()) {
                continue;
            }
            DeferredHolder<BlockEntityType<?>, BlockEntityType<PermafrostPantheonUnitBlockEntity>> holder =
                    BLOCK_ENTITIES.register(kind.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new PermafrostPantheonUnitBlockEntity(getPantheonUnitType(kind), pos, state, kind),
                            kind.getBlockOrNull()
                    ).build(null));
            PANTHEON_UNIT_BE_TYPES.put(kind, holder);
        }
    }

    public static BlockEntityType<PermafrostPantheonUnitBlockEntity> getPantheonUnitType(
            com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind kind
    ) {
        return PANTHEON_UNIT_BE_TYPES.get(kind).get();
    }

    // ==================== Somnium Planisphere Multiblock BlockEntities ====================

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SomniumPlanisphereControllerBlockEntity>> SOMNIUM_PLANISPHERE_CONTROLLER =
            BLOCK_ENTITIES.register("somnium_planisphere_core", () -> BlockEntityType.Builder.of(
                    SomniumPlanisphereControllerBlockEntity::new,
                    ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()
            ).build(null));

    private static final Map<com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<SomniumPlanisphereUnitBlockEntity>>> PLANISPHERE_UNIT_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.class);

    static {
        for (var kind : com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.values()) {
            if (!kind.isRegistered()) {
                continue;
            }
            DeferredHolder<BlockEntityType<?>, BlockEntityType<SomniumPlanisphereUnitBlockEntity>> holder =
                    BLOCK_ENTITIES.register(kind.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SomniumPlanisphereUnitBlockEntity(getPlanisphereUnitType(kind), pos, state, kind),
                            kind.getBlockOrNull()
                    ).build(null));
            PLANISPHERE_UNIT_BE_TYPES.put(kind, holder);
        }
    }

    public static BlockEntityType<SomniumPlanisphereUnitBlockEntity> getPlanisphereUnitType(
            com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind kind
    ) {
        return PLANISPHERE_UNIT_BE_TYPES.get(kind).get();
    }

    // ==================== Sakura Wonderland Multiblock BlockEntities ====================

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraWonderlandCoreBlockEntity>> SAKURA_WONDERLAND_CORE =
            BLOCK_ENTITIES.register("sakura_wonderland_core", () -> BlockEntityType.Builder.of(
                    SakuraWonderlandCoreBlockEntity::new,
                    ModBlocks.SAKURA_WONDERLAND_CORE.get()
            ).build(null));

    private static final Map<com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraWonderlandUnitBlockEntity>>> WONDERLAND_UNIT_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.class);

    static {
        for (var kind : com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.values()) {
            if (!kind.isRegistered()) {
                continue;
            }
            DeferredHolder<BlockEntityType<?>, BlockEntityType<SakuraWonderlandUnitBlockEntity>> holder =
                    BLOCK_ENTITIES.register(kind.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SakuraWonderlandUnitBlockEntity(getWonderlandUnitType(kind), pos, state, kind),
                            kind.getBlockOrNull()
                    ).build(null));
            WONDERLAND_UNIT_BE_TYPES.put(kind, holder);
        }
    }

    public static BlockEntityType<SakuraWonderlandUnitBlockEntity> getWonderlandUnitType(
            com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind kind
    ) {
        return WONDERLAND_UNIT_BE_TYPES.get(kind).get();
    }

    // ==================== Mnemosyne Athenaeum (幻憶秘閣) ====================
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MnemosyneAthenaeumCoreBlockEntity>> MNEMOSYNE_ATHENAEUM_CORE =
            BLOCK_ENTITIES.register("mnemosyne_athenaeum_core", () -> BlockEntityType.Builder.of(
                    MnemosyneAthenaeumCoreBlockEntity::new,
                    ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MnemosyneNodeBlockEntity>> MNEMOSYNE_NODE =
            BLOCK_ENTITIES.register("mnemosyne_node", () -> BlockEntityType.Builder.of(
                    MnemosyneNodeBlockEntity::new,
                    ModBlocks.MNEMOSYNE_NODE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TwinStarQuantumBridgeBlockEntity>> TWIN_STAR_QUANTUM_BRIDGE =
            BLOCK_ENTITIES.register("twin_star_quantum_bridge", () -> BlockEntityType.Builder.of(
                    TwinStarQuantumBridgeBlockEntity::new,
                    ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MnemosyneWirelessAccessUnitBlockEntity>> MNEMOSYNE_WIRELESS_ACCESS_UNIT =
            BLOCK_ENTITIES.register("mnemosyne_athenaeum_wireless_unit", () -> BlockEntityType.Builder.of(
                    MnemosyneWirelessAccessUnitBlockEntity::new,
                    com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.WIRELESS.getBlock()
            ).build(null));

    // Phase 6: Wonderland x AE2 BlockEntities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LookingGlassPatternProviderBlockEntity>> LOOKING_GLASS_PATTERN_PROVIDER =
            BLOCK_ENTITIES.register("looking_glass_pattern_provider", () -> BlockEntityType.Builder.of(
                    LookingGlassPatternProviderBlockEntity::new,
                    ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CheshirePhaseConnectorBlockEntity>> CHESHIRE_PHASE_CONNECTOR =
            BLOCK_ENTITIES.register("cheshire_phase_connector", () -> BlockEntityType.Builder.of(
                    CheshirePhaseConnectorBlockEntity::new,
                    ModBlocks.CHESHIRE_PHASE_CONNECTOR.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChronoWatchAcceleratorBlockEntity>> CHRONO_WATCH_ACCELERATOR =
            BLOCK_ENTITIES.register("chrono_watch_accelerator", () -> BlockEntityType.Builder.of(
                    ChronoWatchAcceleratorBlockEntity::new,
                    ModBlocks.CHRONO_WATCH_ACCELERATOR.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FourSuitCelestialAnchorBlockEntity>> FOUR_SUIT_CELESTIAL_ANCHOR =
            BLOCK_ENTITIES.register("four_suit_celestial_anchor", () -> BlockEntityType.Builder.of(
                    FourSuitCelestialAnchorBlockEntity::new,
                    ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AuthorFumoBlockEntity>> AUTHOR_FUMO =
            BLOCK_ENTITIES.register("author_fumo", () -> BlockEntityType.Builder.of(
                    AuthorFumoBlockEntity::new,
                    ModBlocks.AUTHOR_FUMO.get(),
                    ModBlocks.RIURI_FUMO.get(),
                    ModBlocks.SHIORI_FUMO.get(),
                    ModBlocks.VIVIAN_FUMO.get(),
                    ModBlocks.FROSTELLA_FUMO.get(),
                    ModBlocks.AYA_FUMO.get(),
                    ModBlocks.ANN_FUMO.get(),
                    ModBlocks.FREYNIA_FUMO.get(),
                    ModBlocks.SHADOW_MISTRESS_FUMO.get(),
                    ModBlocks.YINXIN_FUMO.get(),
                    ModBlocks.ARTEMIS_FUMO.get(),
                    ModBlocks.FLAMING_SPIRIT_FUMO.get(),
                    ModBlocks.MERCENARY_F_FUMO.get(),
                    ModBlocks.GINA_FUMO.get(),
                    ModBlocks.ZHIMENG_FUMO.get(),
                    ModBlocks.EDITH_FUMO.get(),
                    ModBlocks.ICY_FUMO.get()
            ).build(null));

    private static final Map<com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<MnemosyneAthenaeumUnitBlockEntity>>> MNEMOSYNE_UNIT_BE_TYPES =
            new EnumMap<>(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.class);

    static {
        for (var kind : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.values()) {
            if (!kind.isRegistered() || kind == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.WIRELESS) {
                continue;
            }
            DeferredHolder<BlockEntityType<?>, BlockEntityType<MnemosyneAthenaeumUnitBlockEntity>> holder =
                    BLOCK_ENTITIES.register(kind.getId(), () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MnemosyneAthenaeumUnitBlockEntity(getMnemosyneUnitType(kind), pos, state, kind),
                            kind.getBlockOrNull()
                    ).build(null));
            MNEMOSYNE_UNIT_BE_TYPES.put(kind, holder);
        }
    }

    public static BlockEntityType<MnemosyneAthenaeumUnitBlockEntity> getMnemosyneUnitType(
            com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind kind
    ) {
        return MNEMOSYNE_UNIT_BE_TYPES.get(kind).get();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            BlockEntityType<SakuraMachineBlockEntity> type = getType(machineType);
            event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, type, (be, side) -> be);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, SakuraMachineBlockEntity::getExternalItemHandler);
            if (machineType.hasFluidInput() || machineType.hasFluidOutput() || machineType.hasGenericKeySlots()) {
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, SakuraMachineBlockEntity::getExternalFluidHandler);
            }
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, SakuraMachineBlockEntity::getEnergyStorage);
            if (machineType.hasChemicalSlots()) {
                PhasorChemicalBridge.registerCapabilities(event, type);
            }
            if (machineType.hasGenericKeySlots()) {
                event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, type, SakuraMachineBlockEntity::getExternalGenericKeyHandler);
                event.registerBlockEntity(AECapabilities.ME_STORAGE, type, SakuraMachineBlockEntity::getExternalMeStorage);
            }
        }

        BlockEntityType<SakuraMemorialDriveBlockEntity> driveType = SAKURA_MEMORIAL_DRIVE.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, driveType, (be, side) -> be);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, driveType, SakuraMemorialDriveBlockEntity::getExternalItemHandler);

        BlockEntityType<SakuraMemorialPatternProviderBlockEntity> ppType = SAKURA_MEMORIAL_PATTERN_PROVIDER.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ppType, (be, side) -> be);
        event.registerBlockEntity(AECapabilities.ME_STORAGE, ppType, (be, side) -> be.getReturnMeStorage());
        event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, ppType, (be, side) -> be.getReturnInv());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ppType, (be, side) -> be.getReturnItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ppType, (be, side) -> be.getReturnFluidHandler());

        BlockEntityType<SakuraMemorialInterfaceBlockEntity> ifaceType = SAKURA_MEMORIAL_INTERFACE.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ifaceType, (be, side) -> be);
        event.registerBlockEntity(AECapabilities.ME_STORAGE, ifaceType, (be, side) -> be.getMeStorage());
        event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, ifaceType, (be, side) -> be.getGenericInv());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ifaceType, (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ifaceType, (be, side) -> be.getFluidHandler());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASTRAL_PEDESTAL.get(), (be, side) -> be.getItemHandler());

        for (SakuraEnergyCellTier tier : SakuraEnergyCellTier.values()) {
            BlockEntityType<SakuraEnergyCellBlockEntity> cellType = getEnergyCellType(tier);
            event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, cellType, (be, side) -> be);
        }

        // Astral Convergence Spire capabilities (networking exclusively via Link Unit)
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASTRAL_SPIRE_CONTROLLER.get(), (be, side) -> be.getInputItems());

        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.COOLANT),
                AstralSpireUnitBlockEntity::getExternalFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.COOLANT),
                AstralSpireUnitBlockEntity::getExternalItemHandler);
        PhasorChemicalBridge.registerUnitCapability(
                event,
                getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.COOLANT),
                AstralSpireUnitBlockEntity::getChemicalHandler
        );
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.SOLID_FUEL),
                AstralSpireUnitBlockEntity::getExternalItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.FLUID_FUEL),
                AstralSpireUnitBlockEntity::getExternalFluidHandler);
        if (com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.CHEMICAL_FUEL.isRegistered()) {
            PhasorChemicalBridge.registerUnitCapability(
                    event,
                    getSpireUnitType(com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.CHEMICAL_FUEL),
                    AstralSpireUnitBlockEntity::getChemicalHandler
            );
        }

        for (var spireTier : com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.values()) {
            if (spireTier.isFe()) {
                event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,
                        getSpireEnergyCellType(spireTier),
                        AstralSpireEnergyCellBlockEntity::getFeEnergyStorage);
            }
        }

        // Permafrost Pantheon, Somnium Planisphere, and Sakura Wonderland network exclusively via Link Units.

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                getPantheonUnitType(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.ITEM_INPUT),
                PermafrostPantheonUnitBlockEntity::getExternalItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                getPantheonUnitType(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.ITEM_OUTPUT),
                PermafrostPantheonUnitBlockEntity::getExternalItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                getPantheonUnitType(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.FLUID_INPUT),
                PermafrostPantheonUnitBlockEntity::getExternalFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                getPantheonUnitType(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.FLUID_OUTPUT),
                PermafrostPantheonUnitBlockEntity::getExternalFluidHandler);

        // Mnemosyne Athenaeum capabilities
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                MNEMOSYNE_ATHENAEUM_CORE.get(), (be, side) -> be);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                MNEMOSYNE_NODE.get(), (be, side) -> be);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                MNEMOSYNE_WIRELESS_ACCESS_UNIT.get(), (be, side) -> be);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                getMnemosyneUnitType(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.IO_PORT),
                (be, side) -> be.getIoDiskInventory());

        // Phase 6: Wonderland x AE2 capabilities
        BlockEntityType<LookingGlassPatternProviderBlockEntity> lgpp = LOOKING_GLASS_PATTERN_PROVIDER.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, lgpp, (be, side) -> be);
        event.registerBlockEntity(AECapabilities.ME_STORAGE, lgpp, (be, side) -> be.getReturnMeStorage());
        event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, lgpp, (be, side) -> be.getReturnInv());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, lgpp, (be, side) -> be.getReturnItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, lgpp, (be, side) -> be.getReturnFluidHandler());

        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                CHESHIRE_PHASE_CONNECTOR.get(), (be, side) -> be);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                CHRONO_WATCH_ACCELERATOR.get(), (be, side) -> be);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
                FOUR_SUIT_CELESTIAL_ANCHOR.get(), (be, side) -> be);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                FOUR_SUIT_CELESTIAL_ANCHOR.get(), (be, side) -> be.getSuitInventory());

        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> stack.getItem() instanceof appeng.api.implementations.items.IAEItemPowerStorage storage
                        ? new AeItemFeEnergyWrapper(stack, storage)
                        : null,
                com.sakurarina.sakuramemorial.item.ModItems.CHRONO_WEATHER_STAFF.get()
        );

        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new com.sakurarina.sakuramemorial.item.CryoSaberItem.FluidHandler(stack),
                com.sakurarina.sakuramemorial.item.ModItems.CRYO_SABER.get()
        );

        // Register NeoForge FE EnergyStorage capability for Wireless Mnemosyne Terminal (AE2 ItemWT / IAEItemPowerStorage)
        // so external FE chargers (Flux Networks, Powah, Mekanism, etc.) can charge it in addition to AE2 Charger.
        if (com.sakurarina.sakuramemorial.item.ModItems.WIRELESS_MNEMOSYNE_TERMINAL != null) {
            event.registerItem(
                    Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> stack.getItem() instanceof appeng.api.implementations.items.IAEItemPowerStorage storage
                            ? new AeItemFeEnergyWrapper(stack, storage)
                            : null,
                    com.sakurarina.sakuramemorial.item.ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get()
            );
        }

        // NeoForge only auto-registers FluidBucketWrapper for exact BucketItem.class,
        // so subclasses like SakuraNameStyle.StyledBucketItem must be registered explicitly.
        for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
            event.registerItem(
                    Capabilities.FluidHandler.ITEM,
                    (stack, ctx) -> new FluidBucketWrapper(stack),
                    entry.bucket().get()
            );
        }
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

    /**
     * Exposes an AE2 {@link appeng.api.implementations.items.IAEItemPowerStorage} item as a standard NeoForge FE
     * {@link net.neoforged.neoforge.energy.IEnergyStorage} (1 AE = 2 FE).
     */
    private static final class AeItemFeEnergyWrapper implements net.neoforged.neoforge.energy.IEnergyStorage {
        private final net.minecraft.world.item.ItemStack stack;
        private final appeng.api.implementations.items.IAEItemPowerStorage storage;

        AeItemFeEnergyWrapper(net.minecraft.world.item.ItemStack stack, appeng.api.implementations.items.IAEItemPowerStorage storage) {
            this.stack = stack;
            this.storage = storage;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (maxReceive <= 0 || !canReceive()) {
                return 0;
            }
            double aeWanted = maxReceive * 0.5;
            double aeLeftover = storage.injectAEPower(
                    stack, aeWanted,
                    simulate ? appeng.api.config.Actionable.SIMULATE : appeng.api.config.Actionable.MODULATE);
            double aeAccepted = Math.max(0.0, aeWanted - aeLeftover);
            return (int) Math.min(maxReceive, Math.round(aeAccepted * 2.0));
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            double fe = storage.getAECurrentPower(stack) * 2.0;
            return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, Math.round(fe)));
        }

        @Override
        public int getMaxEnergyStored() {
            double fe = storage.getAEMaxPower(stack) * 2.0;
            return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, Math.round(fe)));
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            var flow = storage.getPowerFlow(stack);
            return flow == appeng.api.config.AccessRestriction.WRITE
                    || flow == appeng.api.config.AccessRestriction.READ_WRITE;
        }
    }
}
