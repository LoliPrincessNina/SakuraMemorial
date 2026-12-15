package com.loliprincessnina.sakuramemorial.menu;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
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

    public static MenuType<SakuraMachineMenu> getType(SakuraMachineType machineType) {
        return MACHINE_MENUS.get(machineType).get();
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
