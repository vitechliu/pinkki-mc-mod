package io.github.vitech.pinkkicore.neoforge.client.karaoke;

import io.github.vitech.pinkkicore.neoforge.karaoke.MusicBoxBlock;
import io.github.vitech.pinkkicore.neoforge.karaoke.MusicBoxPlayback.Song;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.sounds.SoundSource;

final class MusicBoxSound extends AbstractSoundInstance {
    private final Song song;
    private final SongAudio audio;
    private volatile boolean cancelled;

    MusicBoxSound(Song song, SongAudio audio) {
        super(MusicBoxBlock.SONG.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.song = song;
        this.audio = audio;
        var center = song.pos().getCenter();
        x = center.x;
        y = center.y;
        z = center.z;
    }

    void cancel() {
        cancelled = true;
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
        return CompletableFuture.completedFuture(audio.stream(() -> song.elapsed(Util.getMillis()), () -> cancelled));
    }
}
