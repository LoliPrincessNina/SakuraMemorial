package com.loliprincessnina.sakuramemorial.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Chain-mining geometric shapes exclusive to {@link CosmiliteOmniToolItem}.
 */
public enum OmniToolChainShape implements StringRepresentable {
    SHAPELESS("shapeless", 1024),
    TUNNEL_1X2("tunnel_1x2", 1024),
    TUNNEL_3X3("tunnel_3x3", 900),
    STAIRCASE_UP("staircase_up", 900),
    STAIRCASE_DOWN("staircase_down", 900),
    HORIZONTAL_PLANE("horizontal_plane", 1024),
    VERTICAL_PLANE("vertical_plane", 1024),
    CUBE_9X9X9("cube_9x9x9", 729);

    public static final Codec<OmniToolChainShape> CODEC = StringRepresentable.fromEnum(OmniToolChainShape::values);
    public static final StreamCodec<ByteBuf, OmniToolChainShape> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
            OmniToolChainShape::byOrdinal,
            OmniToolChainShape::ordinal
    );

    private final String serializedName;
    private final int maxBlocks;

    OmniToolChainShape(String serializedName, int maxBlocks) {
        this.serializedName = serializedName;
        this.maxBlocks = maxBlocks;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public int getMaxBlocks() {
        return maxBlocks;
    }

    public Component getDisplayName() {
        return Component.translatable("gui.sakuramemorial.cosmilite_omni_tool.shape." + serializedName);
    }

    public OmniToolChainShape next() {
        OmniToolChainShape[] all = values();
        return all[(this.ordinal() + 1) % all.length];
    }

    public OmniToolChainShape previous() {
        OmniToolChainShape[] all = values();
        return all[(this.ordinal() - 1 + all.length) % all.length];
    }

    public static OmniToolChainShape byOrdinal(int ordinal) {
        OmniToolChainShape[] all = values();
        if (ordinal < 0 || ordinal >= all.length) {
            return SHAPELESS;
        }
        return all[ordinal];
    }
}
