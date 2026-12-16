package com.loliprincessnina.sakuramemorial.ae2.key;

import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Registers custom AEKeyType and default generic slot capacities.
 */
public final class ModAEKeyTypes {

    private static final long DEFAULT_SLOT_CAPACITY = 64000L;

    private ModAEKeyTypes() {
    }

    public static void register(RegisterEvent event) {
        if (event.getRegistryKey().equals(AEKeyType.REGISTRY_KEY)) {
            AEKeyTypes.register(SakuraMemorialKeyType.INSTANCE);
        }
    }

    public static void registerSlotCapacities() {
        GenericSlotCapacities.register(SakuraMemorialKeyType.INSTANCE, DEFAULT_SLOT_CAPACITY);
    }
}
