package io.github.vitech.pinkkicore.neoforge.client.karaoke;

import net.minecraft.client.sounds.JOrbisAudioStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

/** One decoded mono clip per resource load. Each listener stream owns a cursor, never the shared buffer. */
record SongAudio(AudioFormat format, ByteBuffer samples) {
    static SongAudio decode(InputStream input) throws IOException {
        try (var ogg = new JOrbisAudioStream(input)) {
            return new SongAudio(ogg.getFormat(), ogg.readAll().asReadOnlyBuffer());
        }
    }

    AudioStream stream(LongSupplier elapsedMs, BooleanSupplier cancelled) {
        return new AudioStream() {
            private final ByteBuffer cursor = samples.duplicate();
            private boolean positioned;

            @Override
            public AudioFormat getFormat() {
                return format;
            }

            @Override
            public ByteBuffer read(int bytes) {
                if (cancelled.getAsBoolean()) return null;
                if (!positioned) {
                    long frame = Math.max(0L, elapsedMs.getAsLong()) * (long) format.getSampleRate() / 1000;
                    cursor.position((int) Math.min(cursor.limit(), frame * format.getFrameSize()));
                    positioned = true;
                }
                if (!cursor.hasRemaining()) return null;
                int length = Math.min(bytes, cursor.remaining());
                var chunk = cursor.slice(cursor.position(), length);
                cursor.position(cursor.position() + length);
                return chunk;
            }

            @Override
            public void close() {
                cursor.position(cursor.limit());
            }
        };
    }
}
