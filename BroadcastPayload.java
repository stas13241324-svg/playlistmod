package com.example.playlistmod.net;

import com.example.playlistmod.PlaylistMod;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> clients: "player X is playing track H, already offsetMs in". */
public record BroadcastPayload(UUID source, boolean playing, String hash, String title, long offsetMs)
        implements CustomPacketPayload {
    public static final Type<BroadcastPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PlaylistMod.ID, "broadcast"));

    public static final StreamCodec<ByteBuf, BroadcastPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, BroadcastPayload::source,
            ByteBufCodecs.BOOL, BroadcastPayload::playing,
            ByteBufCodecs.stringUtf8(64), BroadcastPayload::hash,
            ByteBufCodecs.stringUtf8(200), BroadcastPayload::title,
            ByteBufCodecs.VAR_LONG, BroadcastPayload::offsetMs,
            BroadcastPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
