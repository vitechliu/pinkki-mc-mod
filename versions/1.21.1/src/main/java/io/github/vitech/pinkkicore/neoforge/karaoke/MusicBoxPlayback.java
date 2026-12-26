package io.github.vitech.pinkkicore.neoforge.karaoke;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A dimension's live performances. Each level's entries belong to its game thread. */
public final class MusicBoxPlayback {
    public static final int DURATION_MS = 94_734;
    public static final int AUDIBLE_RADIUS = 16;
    public static final int EXCLUSION_RADIUS = 10;
    private static final Map<Level, MusicBoxPlayback> LEVELS = Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<BlockPos, Song> active = new HashMap<>();

    public record Song(BlockPos pos, UUID session, long startedMs) {
        public long elapsed(long now) {
            return Math.max(0L, now - startedMs);
        }
    }

    public static MusicBoxPlayback of(Level level) {
        return LEVELS.computeIfAbsent(level, unused -> new MusicBoxPlayback());
    }

    @Nullable
    Song at(BlockPos pos, long now) {
        Song song = active.get(pos);
        if (song != null && song.elapsed(now) >= DURATION_MS) {
            active.remove(pos);
            return null;
        }
        return song;
    }

    void start(Song song) {
        active.put(song.pos(), song);
    }

    void remove(BlockPos pos) {
        active.remove(pos);
    }

    public void receive(BlockPos pos, CompoundTag tag, long now) {
        if (!tag.getBoolean("Playing") || !tag.hasUUID("Session")) {
            remove(pos);
            return;
        }
        UUID session = tag.getUUID("Session");
        var current = at(pos, now);
        if (current == null || !session.equals(current.session())) {
            start(new Song(pos, session, now - tag.getLong("Elapsed")));
        }
    }

    @Nullable
    public Song nearest(Vec3 listener, int radius, @Nullable Song previous, long now) {
        double bestDistance = radius * radius;
        Song best = null;
        var entries = active.values().iterator();
        while (entries.hasNext()) {
            Song song = entries.next();
            if (song.elapsed(now) >= DURATION_MS) {
                entries.remove();
                continue;
            }
            double distance = song.pos().distToCenterSqr(listener);
            if (distance > bestDistance) continue;
            if (distance == bestDistance && best != null && song != previous
                    && (best == previous || best.pos().compareTo(song.pos()) < 0)) continue;
            best = song;
            bestDistance = distance;
        }
        return best;
    }
}
