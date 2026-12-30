package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-to-client synchronization payload driving Dreamwand build/dismantle animations
 * in lockstep with actual ME storage extraction/insertion and world block mutations.
 */
public record SyncDreamwandAnimationPayload(
        BlockPos controllerPos,
        Direction facing,
        byte status,
        byte animModeOrdinal,
        boolean dismantle,
        byte blueprintOrdinal,
        float progress,
        float scanY,
        int flightTicks,
        long[] primaryPositions,
        int[] primaryColors,
        long[] launchedPositions,
        int[] launchedColors
) implements CustomPacketPayload {

    public static final byte STATUS_UPDATE = 0;
    public static final byte STATUS_FINISHED = 1;
    public static final byte STATUS_ABORTED = 2;
    public static final int MAX_SAMPLES = 48;

    public static final Type<SyncDreamwandAnimationPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_dreamwand_animation"));

    public static final StreamCodec<FriendlyByteBuf, SyncDreamwandAnimationPayload> STREAM_CODEC =
            StreamCodec.of(SyncDreamwandAnimationPayload::encode, SyncDreamwandAnimationPayload::decode);

    private static void encode(FriendlyByteBuf buf, SyncDreamwandAnimationPayload p) {
        buf.writeBlockPos(p.controllerPos);
        buf.writeByte(p.facing.get2DDataValue() & 0xFF);
        buf.writeByte(p.status);
        buf.writeByte(p.animModeOrdinal);
        buf.writeBoolean(p.dismantle);
        buf.writeByte(p.blueprintOrdinal);
        buf.writeFloat(p.progress);
        buf.writeFloat(p.scanY);
        buf.writeVarInt(p.flightTicks);
        writeSamples(buf, p.primaryPositions, p.primaryColors);
        writeSamples(buf, p.launchedPositions, p.launchedColors);
    }

    private static void writeSamples(FriendlyByteBuf buf, long[] positions, int[] colors) {
        int len = Math.min(MAX_SAMPLES, Math.min(positions.length, colors.length));
        buf.writeVarInt(len);
        for (int i = 0; i < len; i++) {
            buf.writeLong(positions[i]);
            buf.writeInt(colors[i]);
        }
    }

    private static SyncDreamwandAnimationPayload decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        Direction facing = Direction.from2DDataValue(buf.readByte() & 0x03);
        byte status = buf.readByte();
        byte animMode = buf.readByte();
        boolean dismantle = buf.readBoolean();
        byte bpOrd = buf.readByte();
        float progress = buf.readFloat();
        float scanY = buf.readFloat();
        int flightTicks = buf.readVarInt();

        int pLen = Math.min(MAX_SAMPLES, Math.max(0, buf.readVarInt()));
        long[] pPos = new long[pLen];
        int[] pCol = new int[pLen];
        for (int i = 0; i < pLen; i++) {
            pPos[i] = buf.readLong();
            pCol[i] = buf.readInt();
        }

        int lLen = Math.min(MAX_SAMPLES, Math.max(0, buf.readVarInt()));
        long[] lPos = new long[lLen];
        int[] lCol = new int[lLen];
        for (int i = 0; i < lLen; i++) {
            lPos[i] = buf.readLong();
            lCol[i] = buf.readInt();
        }

        return new SyncDreamwandAnimationPayload(
                pos, facing, status, animMode, dismantle, bpOrd,
                progress, scanY, flightTicks, pPos, pCol, lPos, lCol
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncDreamwandAnimationPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientScreenOpener.handleDreamwandAnimation(payload));
    }
}
