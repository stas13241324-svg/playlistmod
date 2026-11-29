package com.example.playlistmod.client;

import com.example.playlistmod.net.BroadcastPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientHandler {
    public static void handle(BroadcastPayload payload, IPayloadContext ctx) {
        RemotePlayback.onBroadcast(payload);
    }

    private ClientHandler() {}
}
