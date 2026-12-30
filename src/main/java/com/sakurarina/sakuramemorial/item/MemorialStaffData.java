package com.sakurarina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Immutable DataComponent payload stored on {@link MemorialStaffItem}
 * for chain harvesting toggle and BFS chain limit (1..1024).
 */
public record MemorialStaffData(
        boolean chainEnabled,
        int chainLimit
) {

    public static final int MIN_CHAIN_LIMIT = 1;
    public static final int HARD_MAX_CHAIN_LIMIT = 4096;
    public static final int MAX_CHAIN_LIMIT = 1024;
    public static final int DEFAULT_CHAIN_LIMIT = 64;

    public static final MemorialStaffData DEFAULT = new MemorialStaffData(false, DEFAULT_CHAIN_LIMIT);

    public MemorialStaffData {
        chainLimit = Mth.clamp(chainLimit, MIN_CHAIN_LIMIT, HARD_MAX_CHAIN_LIMIT);
    }

    public static final Codec<MemorialStaffData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("chain_enabled", false).forGetter(MemorialStaffData::chainEnabled),
            Codec.INT.optionalFieldOf("chain_limit", DEFAULT_CHAIN_LIMIT).forGetter(MemorialStaffData::chainLimit)
    ).apply(instance, MemorialStaffData::new));

    public static final StreamCodec<ByteBuf, MemorialStaffData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            MemorialStaffData::chainEnabled,
            ByteBufCodecs.VAR_INT,
            MemorialStaffData::chainLimit,
            MemorialStaffData::new
    );
}
