package com.loliprincessnina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

/**
 * Synchronized state of the player's summoned Icy companion stored on {@link CryoSaberItem}
 * for live tooltip feedback (including the unloaded-chunk lonely easter egg).
 */
public enum IcySummonState implements StringRepresentable {
    NONE(0, "none"),
    ACTIVE(1, "active"),
    UNLOADED(2, "unloaded");

    public static final Codec<IcySummonState> CODEC = StringRepresentable.fromEnum(IcySummonState::values);
    private static final IntFunction<IcySummonState> BY_ID = ByIdMap.continuous(
            IcySummonState::getId,
            values(),
            ByIdMap.OutOfBoundsStrategy.ZERO
    );
    public static final StreamCodec<ByteBuf, IcySummonState> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, IcySummonState::getId);

    private final int id;
    private final String serializedName;

    IcySummonState(int id, String serializedName) {
        this.id = id;
        this.serializedName = serializedName;
    }

    public int getId() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
