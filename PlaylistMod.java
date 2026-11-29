package com.example.playlistmod;

import com.example.playlistmod.net.NetworkSetup;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(PlaylistMod.ID)
public class PlaylistMod {
    public static final String ID = "playlistmod";

    public PlaylistMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        modBus.addListener(NetworkSetup::register);
    }
}
