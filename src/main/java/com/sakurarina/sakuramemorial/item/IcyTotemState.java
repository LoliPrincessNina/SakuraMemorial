package com.sakurarina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

/**
 * Synchronized one-time Totem of Undying state for the player's currently summoned Icy,
 * stored on Cryo-Soul for live tooltip display ({@code Unsummoned} / {@code Active} / {@code Used}).
 */
public enum IcyTotemState implements StringRepresentable {
    UNSUMMONED(0, "unsummoned"),
    ACTIVE(1, "active"),
    USED(2, "used");

    public static final Codec<IcyTotemState> CODEC = StringRepresentable.fromEnum(IcyTotemState::values);
    private static final IntFunction<IcyTotemState> BY_ID = ByIdMap.continuous(
            IcyTotemState::getId,
            values(),
            ByIdMap.OutOfBoundsStrategy.ZERO
    );
    public static final StreamCodec<ByteBuf, IcyTotemState> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, IcyTotemState::getId);

    private final int id;
    private final String serializedName;

    IcyTotemState(int id, String serializedName) {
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
