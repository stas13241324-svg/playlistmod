package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import com.example.playlistmod.net.PlaybackStatePayload;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;

/** Your own playback: queue = all tracks in the folder, repeats the whole list. */
public final class PlaylistPlayer {
    private static TrackSoundInstance current;
    private static Track currentTrack;
    private static boolean running;
    private static int index = -1;
    private static int grace;       // ticks to wait before deciding that a track has ended
    private static int playedTicks; // ticks of actual playback (not counting game pause)

    public static boolean isRunning() { return running; }
    public static Track currentTrack() { return currentTrack; }
    public static int currentIndex() { return index; }

    public static long elapsedMs(float partial) {
        return (long) ((playedTicks + partial) * 50.0);
    }

    public static void play(int i) {
        List<Track> all = TrackLibrary.all();
        if (all.isEmpty()) return;
        i = Math.floorMod(i, all.size());
        start(i, all.get(i));
    }

    public static void next() {
        List<Track> all = TrackLibrary.all();
        if (all.isEmpty()) return;
        int n = index + 1;
        if (Config.SHUFFLE.get() && all.size() > 1) {
            do { n = ThreadLocalRandom.current().nextInt(all.size()); } while (n == index);
        }
        play(n);
    }

    public static void previous() { play(index - 1); }

    public static void stop() {
        if (running && currentTrack != null) send(false, currentTrack);
        stopSound();
        running = false;
        currentTrack = null;
    }

    /** Called when leaving the world: no network traffic. */
    public static void reset() {
        current = null;
        currentTrack = null;
        running = false;
        index = -1;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!running || current == null || mc.isPaused()) return;
        playedTicks++;
        if (grace > 0) { grace--; return; }
        if (!mc.getSoundManager().isActive(current)) next(); // track finished (or failed to load)
    }

    private static void start(int i, Track t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        stopSound();
        index = i;
        currentTrack = t;
        running = true;
        grace = 80;
        playedTicks = 0;
        current = new TrackSoundInstance(t, mc.player.getUUID(), 0L, true);
        mc.getSoundManager().play(current);
        send(true, t);
    }

    private static void stopSound() {
        if (current != null) {
            Minecraft.getInstance().getSoundManager().stop(current);
            current = null;
        }
    }

    private static void send(boolean playing, Track t) {
        try {
            PacketDistributor.sendToServer(new PlaybackStatePayload(playing, t.hash(), t.title()));
        } catch (Exception ignored) {
            // server without the mod: just play locally
        }
    }

    private PlaylistPlayer() {}
}
