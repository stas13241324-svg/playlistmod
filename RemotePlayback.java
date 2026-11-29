package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import com.example.playlistmod.net.BroadcastPayload;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Other players' music. The track starts on your side only when you come close to them
 * (with the correct offset) and stops when you walk away.
 */
public final class RemotePlayback {
    public record View(UUID id, Track track, long elapsedMs) {}

    private static final class Remote {
        final UUID id;
        final long startedAtMs;
        Track track;
        TrackSoundInstance inst;
        int ticks;
        long offsetAtStartMs;
        boolean finished;

        Remote(UUID id, long startedAtMs) {
            this.id = id;
            this.startedAtMs = startedAtMs;
        }

        void stopSound() {
            if (inst != null) {
                Minecraft.getInstance().getSoundManager().stop(inst);
                inst = null;
            }
        }
    }

    private static final Map<UUID, Remote> REMOTES = new HashMap<>();

    public static void onBroadcast(BroadcastPayload p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (p.source().equals(mc.player.getUUID())) return;

        Remote old = REMOTES.remove(p.source());
        if (old != null) old.stopSound();
        if (!p.playing()) return;

        Remote r = new Remote(p.source(), System.currentTimeMillis() - p.offsetMs());
        r.track = TrackLibrary.byHash(p.hash());
        REMOTES.put(p.source(), r);
        if (r.track == null) {
            mc.player.displayClientMessage(Component.literal(
                    "[Playlist] У тебя нет трека «" + p.title()
                            + "». Положи точно такой же .ogg в musicmod/tracks и обнови список."), false);
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            clear();
            return;
        }
        double startDist = Config.HEAR_DISTANCE.get() + 4;
        double stopDist = Config.HEAR_DISTANCE.get() + 12;

        for (Remote r : REMOTES.values()) {
            if (r.track == null || r.finished) continue;
            Player dj = mc.level.getPlayerByUUID(r.id);
            double d = dj == null ? Double.MAX_VALUE : dj.distanceTo(mc.player);

            if (r.inst == null) {
                if (d <= startDist) {
                    long off = System.currentTimeMillis() - r.startedAtMs;
                    r.offsetAtStartMs = off;
                    r.ticks = 0;
                    r.inst = new TrackSoundInstance(r.track, r.id, off, false);
                    mc.getSoundManager().play(r.inst);
                }
            } else if (d > stopDist) {
                r.stopSound();
            } else if (!mc.isPaused()) {
                r.ticks++;
                if (r.ticks > 80 && !mc.getSoundManager().isActive(r.inst)) {
                    r.finished = true; // track ended; wait for the next broadcast
                    r.inst = null;
                }
            }
        }
    }

    /** Remote players whose music is currently playing on your side (for subtitles). */
    public static List<View> views(float partial) {
        List<View> out = new ArrayList<>();
        for (Remote r : REMOTES.values()) {
            if (r.inst != null && r.track != null) {
                out.add(new View(r.id, r.track, r.offsetAtStartMs + (long) ((r.ticks + partial) * 50.0)));
            }
        }
        return out;
    }

    public static void clear() {
        for (Remote r : REMOTES.values()) r.stopSound();
        REMOTES.clear();
    }

    private RemotePlayback() {}
}
