package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SakuraMemorial.MOD_ID);

    private static final Map<SakuraMachineType, DeferredHolder<MenuType<?>, MenuType<SakuraMachineMenu>>> MACHINE_MENUS =
            new EnumMap<>(SakuraMachineType.class);

    static {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            DeferredHolder<MenuType<?>, MenuType<SakuraMachineMenu>> holder =
                    MENUS.register(machineType.getId(), () -> IMenuTypeExtension.create(SakuraMachineMenu::new));
            MACHINE_MENUS.put(machineType, holder);
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<SakuraMemorialDriveMenu>> SAKURA_MEMORIAL_DRIVE =
            MENUS.register("sakura_memorial_drive", () -> IMenuTypeExtension.create(SakuraMemorialDriveMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SakuraMemorialPatternProviderMenu>> SAKURA_MEMORIAL_PATTERN_PROVIDER =
            MENUS.register("sakura_memorial_pattern_provider", () -> IMenuTypeExtension.create(SakuraMemorialPatternProviderMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SakuraMemorialInterfaceMenu>> SAKURA_MEMORIAL_INTERFACE =
            MENUS.register("sakura_memorial_interface", () -> IMenuTypeExtension.create(SakuraMemorialInterfaceMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AstralSpireControllerMenu>> ASTRAL_SPIRE_CONTROLLER =
            MENUS.register("astral_convergence_spire_core", () -> IMenuTypeExtension.create(AstralSpireControllerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AstralSpireDownloadMenu>> ASTRAL_SPIRE_DOWNLOAD =
            MENUS.register("astral_convergence_spire_download", () -> IMenuTypeExtension.create(AstralSpireDownloadMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PermafrostPantheonControllerMenu>> PERMAFROST_PANTHEON_CONTROLLER =
            MENUS.register("permafrost_pantheon_core", () -> IMenuTypeExtension.create(PermafrostPantheonControllerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PermafrostPantheonUnitMenu>> PERMAFROST_PANTHEON_UNIT =
            MENUS.register("permafrost_pantheon_unit", () -> IMenuTypeExtension.create(PermafrostPantheonUnitMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SomniumPlanisphereControllerMenu>> SOMNIUM_PLANISPHERE_CONTROLLER =
            MENUS.register("somnium_planisphere_core", () -> IMenuTypeExtension.create(SomniumPlanisphereControllerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SomniumCraftConfirmMenu>> SOMNIUM_CRAFT_CONFIRM =
            MENUS.register("somnium_craft_confirm", () -> IMenuTypeExtension.create(SomniumCraftConfirmMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SomniumIgnoreComponentUnitMenu>> SOMNIUM_IGNORE_COMPONENT_UNIT =
            MENUS.register("somnium_ignore_component_unit", () -> IMenuTypeExtension.create(SomniumIgnoreComponentUnitMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SakuraWonderlandCoreMenu>> SAKURA_WONDERLAND_CORE =
            MENUS.register("sakura_wonderland_core", () -> IMenuTypeExtension.create(SakuraWonderlandCoreMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SakuraWonderlandPatternUnitMenu>> SAKURA_WONDERLAND_PATTERN_UNIT =
            MENUS.register("sakura_wonderland_pattern_unit", () -> IMenuTypeExtension.create(SakuraWonderlandPatternUnitMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MultiblockLinkMenu>> MULTIBLOCK_LINK_UNIT =
            MENUS.register("multiblock_link_unit", () -> IMenuTypeExtension.create(MultiblockLinkMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MnemosyneCoreMenu>> MNEMOSYNE_CORE =
            MENUS.register("mnemosyne_athenaeum_core", () -> IMenuTypeExtension.create(MnemosyneCoreMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MnemosyneNodeMenu>> MNEMOSYNE_NODE =
            MENUS.register("mnemosyne_node", () -> IMenuTypeExtension.create(MnemosyneNodeMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MnemosyneIoPortMenu>> MNEMOSYNE_IO_PORT =
            MENUS.register("mnemosyne_athenaeum_io_port", () -> IMenuTypeExtension.create(MnemosyneIoPortMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MnemosyneUnitConfigMenu>> MNEMOSYNE_UNIT_CONFIG =
            MENUS.register("mnemosyne_athenaeum_unit_config", () -> IMenuTypeExtension.create(MnemosyneUnitConfigMenu::new));

    // Phase 6: Wonderland x AE2 Menus
    public static final DeferredHolder<MenuType<?>, MenuType<LookingGlassPatternProviderMenu>> LOOKING_GLASS_PATTERN_PROVIDER =
            MENUS.register("looking_glass_pattern_provider", () -> IMenuTypeExtension.create(LookingGlassPatternProviderMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ChronoWatchAcceleratorMenu>> CHRONO_WATCH_ACCELERATOR =
            MENUS.register("chrono_watch_accelerator", () -> IMenuTypeExtension.create(ChronoWatchAcceleratorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FourSuitCelestialAnchorMenu>> FOUR_SUIT_CELESTIAL_ANCHOR =
            MENUS.register("four_suit_celestial_anchor", () -> IMenuTypeExtension.create(FourSuitCelestialAnchorMenu::new));

    // Pre-instantiated via AE2 MenuTypeBuilder so AE2WTLib's AddTerminalEvent (fired during RegisterEvent(ITEM),
    // before MENU) AND AE2 MenuOpener / SwitchGuisPacket / CraftingStatusMenu / CraftAmountMenu all share the
    // exact same native ITerminalHost MenuType instance!
    public static final MenuType<MnemosyneLecternMenu> MNEMOSYNE_LECTERN_TYPE =
            appeng.menu.implementations.MenuTypeBuilder
                    .create(MnemosyneLecternMenu::new, appeng.api.storage.ITerminalHost.class)
                    .buildUnregistered(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            SakuraMemorial.MOD_ID, "mnemosyne_athenaeum_lectern"));

    public static final DeferredHolder<MenuType<?>, MenuType<MnemosyneLecternMenu>> MNEMOSYNE_LECTERN =
            MENUS.register("mnemosyne_athenaeum_lectern", () -> MNEMOSYNE_LECTERN_TYPE);

    public static MenuType<SakuraMachineMenu> getType(SakuraMachineType machineType) {
        return MACHINE_MENUS.get(machineType).get();
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
