package com.example.playlistmod.server;

import com.example.playlistmod.PlaylistMod;
import com.example.playlistmod.net.BroadcastPayload;
import com.example.playlistmod.net.PlaybackStatePayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Remembers who is playing what and relays it to everyone (clients decide by distance if they can hear it). */
@EventBusSubscriber(modid = PlaylistMod.ID)
public final class ServerPlayback {
    private record Now(String hash, String title, long startedAtMs) {}

    private static final Map<UUID, Now> NOW = new ConcurrentHashMap<>();

    public static void update(ServerPlayer sp, PlaybackStatePayload p) {
        if (p.playing()) {
            NOW.put(sp.getUUID(), new Now(p.hash(), p.title(), System.currentTimeMillis()));
        } else {
            NOW.remove(sp.getUUID());
        }
        PacketDistributor.sendToAllPlayers(new BroadcastPayload(sp.getUUID(), p.playing(), p.hash(), p.title(), 0L));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer joiner)) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Now> e : NOW.entrySet()) {
            Now n = e.getValue();
            PacketDistributor.sendToPlayer(joiner,
                    new BroadcastPayload(e.getKey(), true, n.hash(), n.title(), now - n.startedAtMs()));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (NOW.remove(sp.getUUID()) != null) {
            PacketDistributor.sendToAllPlayers(new BroadcastPayload(sp.getUUID(), false, "", "", 0L));
        }
    }

    private ServerPlayback() {}
}
