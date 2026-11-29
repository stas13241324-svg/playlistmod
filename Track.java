package com.example.playlistmod.client;

import java.nio.file.Path;

public final class Track {
    private final String hash;
    private final String title;
    private final Path path;
    private final Path lrcPath;
    private Lyrics lyrics;
    private boolean lyricsLoaded;

    public Track(String hash, String title, Path path, Path lrcPath) {
        this.hash = hash;
        this.title = title.length() > 200 ? title.substring(0, 200) : title;
        this.path = path;
        this.lrcPath = lrcPath;
    }

    public String hash() { return hash; }
    public String title() { return title; }
    public Path path() { return path; }

    /** Lyrics from a .lrc file next to the track, or null. */
    public synchronized Lyrics lyrics() {
        if (!lyricsLoaded) {
            lyricsLoaded = true;
            if (lrcPath != null) lyrics = Lyrics.load(lrcPath);
        }
        return lyrics;
    }
}
