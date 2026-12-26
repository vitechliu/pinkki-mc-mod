package io.github.vitech.pinkkicore.neoforge.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class NamedPathfinderMob extends PathfinderMob {
    protected NamedPathfinderMob(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        MobNames.restore(this, tag);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        MobNames.saveVisibility(this, tag);
    }
}
