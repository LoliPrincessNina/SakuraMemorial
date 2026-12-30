package com.sakurarina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

import java.util.Objects;

/**
 * Immutable DataComponent payload stored on {@link SakuraMemoryCardItem}.
 */
public record SakuraMemoryCardData(
        boolean syncIo,
        boolean syncWhitelist,
        boolean syncRedstone,
        boolean syncAutoBalance,
        boolean syncUpgrades,
        boolean syncModule,
        boolean fuzzyMode,
        boolean chainEnabled,
        int chainLimit,
        boolean hasConfig,
        String sourceMachineId,
        CompoundTag configTag
) {

    public static final int MIN_CHAIN_LIMIT = 1;
    public static final int HARD_MAX_CHAIN_LIMIT = 4096;
    public static final int MAX_CHAIN_LIMIT = 1024;
    public static final int DEFAULT_CHAIN_LIMIT = 64;

    public static final SakuraMemoryCardData DEFAULT = new SakuraMemoryCardData(
            true,
            true,
            true,
            true,
            true,
            true,
            false,
            false,
            DEFAULT_CHAIN_LIMIT,
            false,
            "",
            new CompoundTag()
    );

    public SakuraMemoryCardData {
        chainLimit = Mth.clamp(chainLimit, MIN_CHAIN_LIMIT, HARD_MAX_CHAIN_LIMIT);
        sourceMachineId = sourceMachineId == null ? "" : sourceMachineId;
        configTag = configTag == null ? new CompoundTag() : configTag.copy();
    }

    @Override
    public CompoundTag configTag() {
        return configTag.copy();
    }

    public boolean hasAnySyncOption() {
        return syncIo || syncWhitelist || syncRedstone || syncAutoBalance || syncUpgrades || syncModule;
    }

    public SakuraMemoryCardData withSettings(
            boolean syncIo,
            boolean syncWhitelist,
            boolean syncRedstone,
            boolean syncAutoBalance,
            boolean syncUpgrades,
            boolean syncModule,
            boolean fuzzyMode,
            boolean chainEnabled,
            int chainLimit
    ) {
        return new SakuraMemoryCardData(
                syncIo,
                syncWhitelist,
                syncRedstone,
                syncAutoBalance,
                syncUpgrades,
                syncModule,
                fuzzyMode,
                chainEnabled,
                Mth.clamp(chainLimit, MIN_CHAIN_LIMIT, HARD_MAX_CHAIN_LIMIT),
                this.hasConfig,
                this.sourceMachineId,
                this.configTag
        );
    }

    public SakuraMemoryCardData withSavedConfig(String machineId, CompoundTag newConfig) {
        return new SakuraMemoryCardData(
                this.syncIo,
                this.syncWhitelist,
                this.syncRedstone,
                this.syncAutoBalance,
                this.syncUpgrades,
                this.syncModule,
                this.fuzzyMode,
                this.chainEnabled,
                this.chainLimit,
                true,
                machineId == null ? "" : machineId,
                newConfig == null ? new CompoundTag() : newConfig.copy()
        );
    }

    public static final Codec<SakuraMemoryCardData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("sync_io", true).forGetter(SakuraMemoryCardData::syncIo),
            Codec.BOOL.optionalFieldOf("sync_whitelist", true).forGetter(SakuraMemoryCardData::syncWhitelist),
            Codec.BOOL.optionalFieldOf("sync_redstone", true).forGetter(SakuraMemoryCardData::syncRedstone),
            Codec.BOOL.optionalFieldOf("sync_auto_balance", true).forGetter(SakuraMemoryCardData::syncAutoBalance),
            Codec.BOOL.optionalFieldOf("sync_upgrades", false).forGetter(SakuraMemoryCardData::syncUpgrades),
            Codec.BOOL.optionalFieldOf("sync_module", false).forGetter(SakuraMemoryCardData::syncModule),
            Codec.BOOL.optionalFieldOf("fuzzy_mode", false).forGetter(SakuraMemoryCardData::fuzzyMode),
            Codec.BOOL.optionalFieldOf("chain_enabled", false).forGetter(SakuraMemoryCardData::chainEnabled),
            Codec.INT.optionalFieldOf("chain_limit", DEFAULT_CHAIN_LIMIT).forGetter(SakuraMemoryCardData::chainLimit),
            Codec.BOOL.optionalFieldOf("has_config", false).forGetter(SakuraMemoryCardData::hasConfig),
            Codec.STRING.optionalFieldOf("source_machine", "").forGetter(SakuraMemoryCardData::sourceMachineId),
            CompoundTag.CODEC.optionalFieldOf("config_tag", new CompoundTag()).forGetter(SakuraMemoryCardData::configTag)
    ).apply(instance, SakuraMemoryCardData::new));

    public static final StreamCodec<ByteBuf, SakuraMemoryCardData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SakuraMemoryCardData decode(ByteBuf buf) {
            boolean syncIo = ByteBufCodecs.BOOL.decode(buf);
            boolean syncWhitelist = ByteBufCodecs.BOOL.decode(buf);
            boolean syncRedstone = ByteBufCodecs.BOOL.decode(buf);
            boolean syncAutoBalance = ByteBufCodecs.BOOL.decode(buf);
            boolean syncUpgrades = ByteBufCodecs.BOOL.decode(buf);
            boolean syncModule = ByteBufCodecs.BOOL.decode(buf);
            boolean fuzzyMode = ByteBufCodecs.BOOL.decode(buf);
            boolean chainEnabled = ByteBufCodecs.BOOL.decode(buf);
            int chainLimit = ByteBufCodecs.VAR_INT.decode(buf);
            boolean hasConfig = ByteBufCodecs.BOOL.decode(buf);
            String sourceMachine = ByteBufCodecs.STRING_UTF8.decode(buf);
            CompoundTag configTag = ByteBufCodecs.COMPOUND_TAG.decode(buf);
            return new SakuraMemoryCardData(
                    syncIo, syncWhitelist, syncRedstone, syncAutoBalance,
                    syncUpgrades, syncModule, fuzzyMode,
                    chainEnabled, chainLimit, hasConfig, sourceMachine, configTag
            );
        }

        @Override
        public void encode(ByteBuf buf, SakuraMemoryCardData value) {
            ByteBufCodecs.BOOL.encode(buf, value.syncIo);
            ByteBufCodecs.BOOL.encode(buf, value.syncWhitelist);
            ByteBufCodecs.BOOL.encode(buf, value.syncRedstone);
            ByteBufCodecs.BOOL.encode(buf, value.syncAutoBalance);
            ByteBufCodecs.BOOL.encode(buf, value.syncUpgrades);
            ByteBufCodecs.BOOL.encode(buf, value.syncModule);
            ByteBufCodecs.BOOL.encode(buf, value.fuzzyMode);
            ByteBufCodecs.BOOL.encode(buf, value.chainEnabled);
            ByteBufCodecs.VAR_INT.encode(buf, value.chainLimit);
            ByteBufCodecs.BOOL.encode(buf, value.hasConfig);
            ByteBufCodecs.STRING_UTF8.encode(buf, value.sourceMachineId);
            ByteBufCodecs.COMPOUND_TAG.encode(buf, value.configTag);
        }
    };

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SakuraMemoryCardData that)) return false;
        return syncIo == that.syncIo
                && syncWhitelist == that.syncWhitelist
                && syncRedstone == that.syncRedstone
                && syncAutoBalance == that.syncAutoBalance
                && syncUpgrades == that.syncUpgrades
                && syncModule == that.syncModule
                && fuzzyMode == that.fuzzyMode
                && chainEnabled == that.chainEnabled
                && chainLimit == that.chainLimit
                && hasConfig == that.hasConfig
                && Objects.equals(sourceMachineId, that.sourceMachineId)
                && Objects.equals(configTag, that.configTag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                syncIo, syncWhitelist, syncRedstone, syncAutoBalance,
                syncUpgrades, syncModule, fuzzyMode,
                chainEnabled, chainLimit, hasConfig, sourceMachineId, configTag
        );
    }
}
