package com.example.playlistmod.net;

import com.example.playlistmod.PlaylistMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: "I started / stopped playing this track". */
public record PlaybackStatePayload(boolean playing, String hash, String title) implements CustomPacketPayload {
    public static final Type<PlaybackStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PlaylistMod.ID, "state"));

    public static final StreamCodec<ByteBuf, PlaybackStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PlaybackStatePayload::playing,
            ByteBufCodecs.stringUtf8(64), PlaybackStatePayload::hash,
            ByteBufCodecs.stringUtf8(200), PlaybackStatePayload::title,
            PlaybackStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
