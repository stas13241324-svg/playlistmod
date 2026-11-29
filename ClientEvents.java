package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import com.example.playlistmod.PlaylistMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = PlaylistMod.ID, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        while (Keys.OPEN.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new PlaylistScreen());
        }
        while (Keys.NEXT.consumeClick()) {
            PlaylistPlayer.next();
        }
        while (Keys.SUBTITLES.consumeClick()) {
            boolean now = !Config.SUBTITLES.get();
            Config.SUBTITLES.set(now);
            Config.SUBTITLES.save();
            mc.player.displayClientMessage(Component.literal("Субтитры: " + (now ? "вкл" : "выкл")), true);
        }

        PlaylistPlayer.tick();
        RemotePlayback.tick();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PlaylistPlayer.reset();
        RemotePlayback.clear();
    }

    private ClientEvents() {}
}
