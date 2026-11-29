package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import com.example.playlistmod.PlaylistMod;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.OggAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Plays an .ogg file straight from disk (no resource pack needed) by overriding getStream().
 * local = your own music (non-positional); otherwise it follows the player who is playing it.
 */
public class TrackSoundInstance extends AbstractTickableSoundInstance {
    private static final ResourceLocation LOC =
            ResourceLocation.fromNamespaceAndPath(PlaylistMod.ID, "playlist_track");

    private final Track track;
    private final UUID sourceId;
    private final long offsetMs;
    private final boolean local;

    public TrackSoundInstance(Track track, UUID sourceId, long offsetMs, boolean local) {
        super(SoundEvent.createVariableRangeEvent(LOC), SoundSource.RECORDS, RandomSource.create());
        this.track = track;
        this.sourceId = sourceId;
        this.offsetMs = offsetMs;
        this.local = local;
        this.looping = false;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.relative = local;
        this.attenuation = local ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
        if (!local) follow();
    }

    private void follow() {
        Level level = Minecraft.getInstance().level;
        Player p = level == null ? null : level.getPlayerByUUID(sourceId);
        if (p == null) {
            stop();
            return;
        }
        this.x = p.getX();
        this.y = p.getEyeY();
        this.z = p.getZ();
    }

    @Override
    public void tick() {
        if (!local) follow();
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = new WeighedSoundEvents(this.location, null);
        this.sound = new Sound(this.location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1,
                Sound.Type.FILE, true, false, Config.HEAR_DISTANCE.get());
        events.addSound(this.sound);
        return events;
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary lib, Sound s, boolean looping) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                AudioStream stream = new OggAudioStream(new BufferedInputStream(Files.newInputStream(track.path())));
                return offsetMs > 0 ? new SkipAudioStream(stream, offsetMs) : stream;
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }, Util.backgroundExecutor());
    }
}
