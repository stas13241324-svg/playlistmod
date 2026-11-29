package com.example.playlistmod.net;

import com.example.playlistmod.client.ClientHandler;
import com.example.playlistmod.server.ServerPlayback;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NetworkSetup {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToServer(PlaybackStatePayload.TYPE, PlaybackStatePayload.CODEC, (payload, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                ServerPlayback.update(sp, payload);
            }
        });
        r.playToClient(BroadcastPayload.TYPE, BroadcastPayload.CODEC, ClientHandler::handle);
    }

    private NetworkSetup() {}
}
