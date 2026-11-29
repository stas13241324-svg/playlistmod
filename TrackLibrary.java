package com.example.playlistmod.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

/** Scans <gameDir>/musicmod/tracks for .ogg files (+ optional same-named .lrc). */
public final class TrackLibrary {
    private static final Logger LOG = LogUtils.getLogger();
    private static final List<Track> TRACKS = new ArrayList<>();
    private static boolean scanned = false;

    public static Path dir() {
        return FMLPaths.GAMEDIR.get().resolve("musicmod").resolve("tracks");
    }

    public static synchronized List<Track> all() {
        if (!scanned) rescan();
        return List.copyOf(TRACKS);
    }

    public static synchronized Track byHash(String hash) {
        if (!scanned) rescan();
        for (Track t : TRACKS) if (t.hash().equals(hash)) return t;
        return null;
    }

    public static synchronized void rescan() {
        scanned = true;
        TRACKS.clear();
        Path dir = dir();
        try {
            Files.createDirectories(dir);
            try (Stream<Path> s = Files.list(dir)) {
                s.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ogg"))
                        .sorted()
                        .forEach(p -> {
                            try {
                                String name = p.getFileName().toString();
                                String base = name.substring(0, name.length() - 4);
                                Path lrc = dir.resolve(base + ".lrc");
                                TRACKS.add(new Track(hash(p), base, p, Files.exists(lrc) ? lrc : null));
                            } catch (IOException e) {
                                LOG.warn("Could not read track {}", p, e);
                            }
                        });
            }
        } catch (IOException e) {
            LOG.warn("Could not scan {}", dir, e);
        }
        LOG.info("Playlist: found {} track(s) in {}", TRACKS.size(), dir);
    }

    /** Friends need byte-identical files: hash = SHA-1(first 1 MiB + file size). */
    private static String hash(Path p) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            try (InputStream in = Files.newInputStream(p)) {
                md.update(in.readNBytes(1 << 20));
            }
            md.update(Long.toString(Files.size(p)).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(md.digest()).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private TrackLibrary() {}
}
