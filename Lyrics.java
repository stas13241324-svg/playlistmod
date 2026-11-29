package com.example.playlistmod.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;

/** Minimal .lrc parser: lines like "[01:23.45]text" (several time tags per line allowed). */
public final class Lyrics {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Pattern TAG = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]");

    public record Line(long timeMs, String text) {}

    private final List<Line> lines;

    private Lyrics(List<Line> lines) { this.lines = lines; }

    public static Lyrics load(Path path) {
        List<Line> out = new ArrayList<>();
        try {
            for (String raw : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                raw = raw.replace("\uFEFF", "");
                Matcher m = TAG.matcher(raw);
                List<Long> times = new ArrayList<>();
                int end = 0;
                while (m.find() && m.start() == end) {
                    long min = Long.parseLong(m.group(1));
                    long sec = Long.parseLong(m.group(2));
                    long ms = 0;
                    String f = m.group(3);
                    if (f != null) {
                        ms = Long.parseLong(f);
                        if (f.length() == 1) ms *= 100;
                        else if (f.length() == 2) ms *= 10;
                    }
                    times.add(min * 60_000 + sec * 1000 + ms);
                    end = m.end();
                }
                if (times.isEmpty()) continue; // metadata tags like [ar:...] or plain text
                String text = raw.substring(end).trim();
                for (long t : times) out.add(new Line(t, text));
            }
        } catch (IOException e) {
            LOG.warn("Could not read lyrics {}", path, e);
            return null;
        }
        out.sort(Comparator.comparingLong(Line::timeMs));
        return new Lyrics(out);
    }

    public boolean isEmpty() { return lines.isEmpty(); }
    public int size() { return lines.size(); }
    public String text(int i) { return lines.get(i).text(); }

    /** Index of the last line whose time <= ms, or -1. */
    public int indexAt(long ms) {
        int lo = 0, hi = lines.size() - 1, ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (lines.get(mid).timeMs() <= ms) { ans = mid; lo = mid + 1; } else hi = mid - 1;
        }
        return ans;
    }
}
