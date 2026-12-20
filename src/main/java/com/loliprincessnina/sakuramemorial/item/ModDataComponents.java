package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> STORED_ENERGY =
            DATA_COMPONENTS.registerComponentType("stored_energy", builder -> builder
                    .persistent(Codec.DOUBLE)
                    .networkSynchronized(ByteBufCodecs.DOUBLE));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_FLUID =
            DATA_COMPONENTS.registerComponentType("stored_fluid", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> RECIPE_GROUP =
            DATA_COMPONENTS.registerComponentType("recipe_group", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SakuraMemoryCardData>> MEMORY_CARD_DATA =
            DATA_COMPONENTS.registerComponentType("memory_card_data", builder -> builder
                    .persistent(SakuraMemoryCardData.CODEC)
                    .networkSynchronized(SakuraMemoryCardData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MemorialStaffData>> MEMORIAL_STAFF_DATA =
            DATA_COMPONENTS.registerComponentType("memorial_staff_data", builder -> builder
                    .persistent(MemorialStaffData.CODEC)
                    .networkSynchronized(MemorialStaffData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CosmiliteOmniToolData>> COSMILITE_OMNI_TOOL_DATA =
            DATA_COMPONENTS.registerComponentType("cosmilite_omni_tool_data", builder -> builder
                    .persistent(CosmiliteOmniToolData.CODEC)
                    .networkSynchronized(CosmiliteOmniToolData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<IcySummonState>> ICY_STATE =
            DATA_COMPONENTS.registerComponentType("icy_state", builder -> builder
                    .persistent(IcySummonState.CODEC)
                    .networkSynchronized(IcySummonState.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> WIRELESS_NETWORK_ONLINE =
            DATA_COMPONENTS.registerComponentType("wireless_network_online", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    private ModDataComponents() {
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
