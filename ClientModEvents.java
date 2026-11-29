package com.example.playlistmod.client;

import com.example.playlistmod.PlaylistMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = PlaylistMod.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(Keys.OPEN);
        event.register(Keys.NEXT);
        event.register(Keys.SUBTITLES);
    }

    private ClientModEvents() {}
}
