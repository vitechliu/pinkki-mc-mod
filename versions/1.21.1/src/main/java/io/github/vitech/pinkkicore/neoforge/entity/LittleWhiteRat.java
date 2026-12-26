package io.github.vitech.pinkkicore.neoforge.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class LittleWhiteRat extends NamedPathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(LittleWhiteRat.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int lockTicks;
    private boolean takingDamage;

    public LittleWhiteRat(EntityType<? extends LittleWhiteRat> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STAGE, 0);
    }

    @Override public void move(MoverType type, Vec3 motion) {}
    @Override public boolean isPushable() { return false; }
    @Override public void travel(Vec3 input) { setDeltaMovement(Vec3.ZERO); }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (lockTicks > 0 || entityData.get(STAGE) == 4) return false;
        takingDamage = true;
        try {
            return super.hurt(source, amount);
        } finally {
            takingDamage = false;
        }
    }

    @Override public void setHealth(float health) {
        // Clamp the final health change after armor, absorption and Forge damage modifiers.
        if (lockTicks > 0) return;
        if (takingDamage && level() instanceof ServerLevel server) {
            int stage = entityData.get(STAGE);
            float threshold = 75 - stage * 25;
            if (stage < 4 && health <= threshold) {
                entityData.set(STAGE, stage + 1);
                lockTicks = 100;
                health = threshold;
                WhiteSaintSounds.play(this, position(), WhiteSaintSounds.LOCK, 0.95F, 1.12F - stage * 0.12F);
                var line = Component.translatable("chat.pinkkicore.little_white_rat." + (stage + 1));
                for (var player : server.players()) {
                    if (distanceToSqr(player) <= 64 * 64) player.sendSystemMessage(line);
                }
            }
        }
        super.setHealth(health);
    }

    // The fourth line is spoken at real zero health. Keep this entity alive until replacement.
    @Override public boolean isDeadOrDying() { return entityData.get(STAGE) != 4 && super.isDeadOrDying(); }
    @Override public boolean isAlive() { return super.isAlive() || (!isRemoved() && entityData.get(STAGE) == 4); }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (lockTicks > 0) lockTicks--;
        if (lockTicks != 0 || entityData.get(STAGE) != 4) return;
        var emperor = ModEntities.WHITE_SAINT_EMPEROR.get().create(server);
        if (emperor == null) return;
        emperor.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        if (!server.addFreshEntity(emperor)) return;
        WhiteBlast.explode(server, position(), this, this, emperor, 5, 20, false);
        discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SpokenStage", entityData.get(STAGE));
        tag.putInt("LockTicks", lockTicks);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        lockTicks = 0;
        super.readAdditionalSaveData(tag);
        entityData.set(STAGE, Mth.clamp(tag.getInt("SpokenStage"), 0, 4));
        lockTicks = Mth.clamp(tag.getInt("LockTicks"), 0, 100);
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
