package com.example.playlistmod.client;

import java.io.IOException;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

/** Wraps an AudioStream and discards the first N milliseconds (to join a track already in progress). */
public final class SkipAudioStream implements AudioStream {
    private final AudioStream in;
    private long toSkip;

    public SkipAudioStream(AudioStream in, long skipMs) {
        this.in = in;
        AudioFormat f = in.getFormat();
        this.toSkip = (long) (f.getFrameRate() * skipMs / 1000.0) * f.getFrameSize();
    }

    @Override
    public AudioFormat getFormat() { return in.getFormat(); }

    @Override
    public ByteBuffer read(int size) throws IOException {
        while (toSkip > 0) {
            ByteBuffer b = in.read(65536);
            if (b.remaining() == 0) return b; // track is shorter than the offset
            toSkip -= b.remaining();
        }
        return in.read(size);
    }

    @Override
    public void close() throws IOException { in.close(); }
}
