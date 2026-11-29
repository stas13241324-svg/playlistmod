package com.example.playlistmod;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SUBTITLES = B
            .comment("Show lyrics around players who are playing music")
            .define("subtitles", true);
    public static final ModConfigSpec.DoubleValue SUBTITLE_RADIUS = B
            .comment("Radius (blocks) of the circle on which lyrics float around a player")
            .defineInRange("subtitleRadius", 2.4, 1.0, 6.0);
    public static final ModConfigSpec.IntValue HEAR_DISTANCE = B
            .comment("Distance (blocks) at which another player's music can be heard")
            .defineInRange("hearDistance", 24, 8, 64);
    public static final ModConfigSpec.BooleanValue SHUFFLE = B
            .comment("Shuffle the playlist")
            .define("shuffle", false);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {}
}
