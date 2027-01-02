package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

public final class ModDataComponents {

    public record MnemosyneStorageSummary(int types, String totalAmount) {
        public static final Codec<MnemosyneStorageSummary> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("types").forGetter(MnemosyneStorageSummary::types),
                Codec.STRING.fieldOf("total").forGetter(MnemosyneStorageSummary::totalAmount)
        ).apply(inst, MnemosyneStorageSummary::new));
        public static final StreamCodec<FriendlyByteBuf, MnemosyneStorageSummary> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MnemosyneStorageSummary::types,
                ByteBufCodecs.STRING_UTF8, MnemosyneStorageSummary::totalAmount,
                MnemosyneStorageSummary::new
        );
    }

    public record MnemosyneTerminalState(
            int lastTab,
            boolean restock,
            boolean stow,
            boolean pickBlock,
            int magnetMode,
            String apothicPresets
    ) {
        public static final MnemosyneTerminalState DEFAULT = new MnemosyneTerminalState(0, false, false, false, 0, "");
        public static final Codec<MnemosyneTerminalState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.optionalFieldOf("tab", 0).forGetter(MnemosyneTerminalState::lastTab),
                Codec.BOOL.optionalFieldOf("restock", false).forGetter(MnemosyneTerminalState::restock),
                Codec.BOOL.optionalFieldOf("stow", false).forGetter(MnemosyneTerminalState::stow),
                Codec.BOOL.optionalFieldOf("pick_block", false).forGetter(MnemosyneTerminalState::pickBlock),
                Codec.INT.optionalFieldOf("magnet_mode", 0).forGetter(MnemosyneTerminalState::magnetMode),
                Codec.STRING.optionalFieldOf("apothic_presets", "").forGetter(MnemosyneTerminalState::apothicPresets)
        ).apply(inst, MnemosyneTerminalState::new));
        public static final StreamCodec<FriendlyByteBuf, MnemosyneTerminalState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MnemosyneTerminalState::lastTab,
                ByteBufCodecs.BOOL, MnemosyneTerminalState::restock,
                ByteBufCodecs.BOOL, MnemosyneTerminalState::stow,
                ByteBufCodecs.BOOL, MnemosyneTerminalState::pickBlock,
                ByteBufCodecs.VAR_INT, MnemosyneTerminalState::magnetMode,
                ByteBufCodecs.STRING_UTF8, MnemosyneTerminalState::apothicPresets,
                MnemosyneTerminalState::new
        );
    }

    public record LookingGlassBindData(
            net.minecraft.core.GlobalPos pos,
            int partSideIndex,
            String targetName,
            boolean areaMode,
            java.util.Optional<net.minecraft.core.BlockPos> corner1
    ) {
        public LookingGlassBindData(net.minecraft.core.GlobalPos pos, int partSideIndex, String targetName) {
            this(pos, partSideIndex, targetName, false, java.util.Optional.empty());
        }

        public static final Codec<LookingGlassBindData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                net.minecraft.core.GlobalPos.CODEC.fieldOf("pos").forGetter(LookingGlassBindData::pos),
                Codec.INT.optionalFieldOf("part_side", -1).forGetter(LookingGlassBindData::partSideIndex),
                Codec.STRING.optionalFieldOf("target_name", "").forGetter(LookingGlassBindData::targetName),
                Codec.BOOL.optionalFieldOf("area_mode", false).forGetter(LookingGlassBindData::areaMode),
                net.minecraft.core.BlockPos.CODEC.optionalFieldOf("corner1").forGetter(LookingGlassBindData::corner1)
        ).apply(inst, LookingGlassBindData::new));
        public static final StreamCodec<FriendlyByteBuf, LookingGlassBindData> STREAM_CODEC = StreamCodec.composite(
                net.minecraft.core.GlobalPos.STREAM_CODEC, LookingGlassBindData::pos,
                ByteBufCodecs.VAR_INT, LookingGlassBindData::partSideIndex,
                ByteBufCodecs.STRING_UTF8, LookingGlassBindData::targetName,
                ByteBufCodecs.BOOL, LookingGlassBindData::areaMode,
                ByteBufCodecs.optional(net.minecraft.core.BlockPos.STREAM_CODEC), LookingGlassBindData::corner1,
                LookingGlassBindData::new
        );
    }

    public record EnvironmentCardData(
            String targetId,
            int yLevel,
            boolean topBuildLayer,
            int colorRgb,
            boolean sampled
    ) {
        public static final EnvironmentCardData DEFAULT = new EnvironmentCardData("", 0, false, 0x96A2B4, false);
        public static final Codec<EnvironmentCardData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.optionalFieldOf("target_id", "").forGetter(EnvironmentCardData::targetId),
                Codec.INT.optionalFieldOf("y_level", 0).forGetter(EnvironmentCardData::yLevel),
                Codec.BOOL.optionalFieldOf("top_build_layer", false).forGetter(EnvironmentCardData::topBuildLayer),
                Codec.INT.optionalFieldOf("color_rgb", 0x96A2B4).forGetter(EnvironmentCardData::colorRgb),
                Codec.BOOL.optionalFieldOf("sampled", false).forGetter(EnvironmentCardData::sampled)
        ).apply(inst, EnvironmentCardData::new));
        public static final StreamCodec<FriendlyByteBuf, EnvironmentCardData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, EnvironmentCardData::targetId,
                ByteBufCodecs.VAR_INT, EnvironmentCardData::yLevel,
                ByteBufCodecs.BOOL, EnvironmentCardData::topBuildLayer,
                ByteBufCodecs.VAR_INT, EnvironmentCardData::colorRgb,
                ByteBufCodecs.BOOL, EnvironmentCardData::sampled,
                EnvironmentCardData::new
        );
    }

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

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DreamwandData>> DREAMWAND_DATA =
            DATA_COMPONENTS.registerComponentType("dreamwand_data", builder -> builder
                    .persistent(DreamwandData.CODEC)
                    .networkSynchronized(DreamwandData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CosmiliteOmniToolData>> COSMILITE_OMNI_TOOL_DATA =
            DATA_COMPONENTS.registerComponentType("cosmilite_omni_tool_data", builder -> builder
                    .persistent(CosmiliteOmniToolData.CODEC)
                    .networkSynchronized(CosmiliteOmniToolData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<IcySummonState>> ICY_STATE =
            DATA_COMPONENTS.registerComponentType("icy_state", builder -> builder
                    .persistent(IcySummonState.CODEC)
                    .networkSynchronized(IcySummonState.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<IcyTotemState>> ICY_TOTEM_STATE =
            DATA_COMPONENTS.registerComponentType("icy_totem_state", builder -> builder
                    .persistent(IcyTotemState.CODEC)
                    .networkSynchronized(IcyTotemState.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> WIRELESS_NETWORK_ONLINE =
            DATA_COMPONENTS.registerComponentType("wireless_network_online", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SPIRE_STORED_ENERGY =
            DATA_COMPONENTS.registerComponentType("spire_stored_energy", builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> MNEMOSYNE_STORAGE_ID =
            DATA_COMPONENTS.registerComponentType("mnemosyne_storage_id", builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MnemosyneStorageSummary>> MNEMOSYNE_STORAGE_SUMMARY =
            DATA_COMPONENTS.registerComponentType("mnemosyne_storage_summary", builder -> builder
                    .persistent(MnemosyneStorageSummary.CODEC)
                    .networkSynchronized(MnemosyneStorageSummary.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MnemosyneTerminalState>> MNEMOSYNE_TERMINAL_STATE =
            DATA_COMPONENTS.registerComponentType("mnemosyne_terminal_state", builder -> builder
                    .persistent(MnemosyneTerminalState.CODEC)
                    .networkSynchronized(MnemosyneTerminalState.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.component.CustomData>> MNEMOSYNE_WORK_STATE =
            DATA_COMPONENTS.registerComponentType("mnemosyne_work_state", builder -> builder
                    .persistent(net.minecraft.world.item.component.CustomData.CODEC)
                    .networkSynchronized(ByteBufCodecs.COMPOUND_TAG.map(
                            net.minecraft.world.item.component.CustomData::of,
                            net.minecraft.world.item.component.CustomData::copyTag)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec>> CUSTOM_INFINITE_SPEC =
            DATA_COMPONENTS.registerComponentType("custom_infinite_spec", builder -> builder
                    .persistent(com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec.CODEC)
                    .networkSynchronized(com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<EnvironmentCardData>> ENVIRONMENT_CARD_DATA =
            DATA_COMPONENTS.registerComponentType("environment_card_data", builder -> builder
                    .persistent(EnvironmentCardData.CODEC)
                    .networkSynchronized(EnvironmentCardData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<LookingGlassBindData>> LOOKING_GLASS_BIND_TARGET =
            DATA_COMPONENTS.registerComponentType("looking_glass_bind_target", builder -> builder
                    .persistent(LookingGlassBindData.CODEC)
                    .networkSynchronized(LookingGlassBindData.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.core.GlobalPos>> CHESHIRE_LINK_SOURCE =
            DATA_COMPONENTS.registerComponentType("cheshire_link_source", builder -> builder
                    .persistent(net.minecraft.core.GlobalPos.CODEC)
                    .networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC));

    private ModDataComponents() {
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
