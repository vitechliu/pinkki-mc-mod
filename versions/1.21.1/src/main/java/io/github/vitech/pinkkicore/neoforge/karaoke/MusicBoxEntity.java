package io.github.vitech.pinkkicore.neoforge.karaoke;

import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Chunk tracking supplies an elapsed-time snapshot both on first sight and on changes. */
public final class MusicBoxEntity extends BlockEntity {
    public MusicBoxEntity(BlockPos pos, BlockState state) {
        super(MusicBoxBlock.ENTITY.get(), pos, state);
    }

    void toggle() {
        long now = Util.getMillis();
        var tracks = MusicBoxPlayback.of(level);
        if (tracks.at(worldPosition, now) != null) {
            tracks.remove(worldPosition);
        } else {
            if (tracks.nearest(worldPosition.getCenter(), MusicBoxPlayback.EXCLUSION_RADIUS, null, now) != null) return;
            tracks.start(new MusicBoxPlayback.Song(worldPosition, UUID.randomUUID(), now));
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        long now = Util.getMillis();
        var song = MusicBoxPlayback.of(level).at(worldPosition, now);
        tag.putBoolean("Playing", song != null);
        if (song != null) {
            tag.putUUID("Session", song.session());
            tag.putLong("Elapsed", song.elapsed(now));
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, net.minecraft.core.HolderLookup.Provider registries) {
        if (packet.getTag() != null) handleUpdateTag(packet.getTag(), registries);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        if (level == null) return;
        MusicBoxPlayback.of(level).receive(worldPosition, tag, Util.getMillis());
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) MusicBoxPlayback.of(level).remove(worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        if (level != null) MusicBoxPlayback.of(level).remove(worldPosition);
    }
}
