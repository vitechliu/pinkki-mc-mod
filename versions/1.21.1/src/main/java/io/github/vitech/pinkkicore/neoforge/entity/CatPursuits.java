package io.github.vitech.pinkkicore.neoforge.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/** Per-dimension membership survives unloaded cats, logout and server restarts. */
final class CatPursuits extends SavedData {
    private record Hunt(UUID target, ChunkPos chunk) {}
    private final Map<UUID, Hunt> hunts = new HashMap<>();
    private static final TicketType<ChunkPos> RECALL = TicketType.create("pinkkicore_cat_recall",
        Comparator.comparingLong(ChunkPos::toLong), 100);

    static CatPursuits get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(CatPursuits::new, (tag, registries) -> CatPursuits.load(tag)), "pinkkicore_cat_pursuits");
    }

    boolean active(UUID cat) { return hunts.containsKey(cat); }

    void track(JiaochouCat cat) {
        hunts.put(cat.getUUID(), new Hunt(cat.quarry(), cat.chunkPosition()));
        setDirty();
    }

    void moved(JiaochouCat cat) {
        Hunt hunt = hunts.get(cat.getUUID());
        if (hunt != null && !hunt.chunk.equals(cat.chunkPosition())) track(cat);
    }

    void forget(UUID cat) {
        if (hunts.remove(cat) != null) setDirty();
    }

    void end(ServerLevel level, UUID target) {
        var iter = hunts.entrySet().iterator();
        while (iter.hasNext()) {
            var entry = iter.next();
            if (!entry.getValue().target.equals(target)) continue;
            var cat = level.getEntity(entry.getKey());
            iter.remove();
            setDirty();
            if (cat instanceof JiaochouCat) cat.discard();
        }
    }

    void wakeDistantCats(ServerLevel level) {
        hunts.forEach((cat, hunt) -> {
            if (level.getEntity(hunt.target) != null && !level.isPositionEntityTicking(hunt.chunk.getMiddleBlockPosition(0))) {
                level.getChunkSource().addRegionTicket(RECALL, hunt.chunk, 2, hunt.chunk);
            }
        });
    }

    private static CatPursuits load(CompoundTag tag) {
        var data = new CatPursuits();
        for (var value : tag.getList("Hunts", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag)value;
            data.hunts.put(row.getUUID("Cat"), new Hunt(row.getUUID("Target"), new ChunkPos(row.getLong("Chunk"))));
        }
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        var rows = new ListTag();
        hunts.forEach((cat, hunt) -> {
            var row = new CompoundTag();
            row.putUUID("Cat", cat);
            row.putUUID("Target", hunt.target);
            row.putLong("Chunk", hunt.chunk.toLong());
            rows.add(row);
        });
        tag.put("Hunts", rows);
        return tag;
    }
}
