package io.github.vitech.pinkkicore.forge.entity;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction8;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public final class JiaochouCat extends NamedPathfinderMob {
    private UUID quarry;
    private long nextDistanceCheck;
    private static final double CAT_SPRINT = 1.33;
    private static final Direction8[] LANDING_DIRECTIONS = Direction8.values();
    private static final int[] LANDING_HEIGHTS = {0, 1, -1, 2, -2};

    public JiaochouCat(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10)
            .add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, CAT_SPRINT, true));
    }

    public void begin(LivingEntity target, long count) {
        quarry = target.getUUID();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(10 + 0.2 * count);
        setHealth(getMaxHealth());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2 + 0.1 * count);
        double base = DefaultAttributes.getSupplier(EntityType.CAT).getBaseValue(Attributes.MOVEMENT_SPEED);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(base * Math.min(3, 1 + 0.1 * count));
        nextDistanceCheck = level().getGameTime() + 400;
        setTarget(target);
    }

    @Override public void setTarget(LivingEntity target) {
        if (target == null || target.getUUID().equals(quarry)) super.setTarget(target);
    }

    public UUID quarry() { return quarry; }

    // Keep the cat in its home dimension even when standing inside a portal.
    @Override public boolean canChangeDimensions() { return false; }

    public boolean moveNear(LivingEntity target) {
        BlockPos origin = target.blockPosition();
        int rotation = random.nextInt(8);
        for (int radius = 1; radius <= 3; radius++) {
            for (int side = 0; side < 8; side++) {
                var direction = LANDING_DIRECTIONS[(rotation + side) % 8];
                for (int height : LANDING_HEIGHTS) {
                    BlockPos pos = origin.offset(direction.getStepX() * radius, height, direction.getStepZ() * radius);
                    if (!level().hasChunkAt(pos) || !level().getWorldBorder().isWithinBounds(pos)
                        || WalkNodeEvaluator.getBlockPathTypeStatic(level(), pos.mutable()) != BlockPathTypes.WALKABLE) continue;
                    double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
                    var box = getDimensions(getPose()).makeBoundingBox(x, pos.getY(), z);
                    if (target.distanceToSqr(x, pos.getY(), z) <= 25 && level().noCollision(this, box)
                        && !level().containsAnyLiquid(box)) {
                        moveTo(x, pos.getY(), z, getYRot(), 0);
                        getNavigation().stop();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override protected void tickDeath() {
        if (deathTime == 19 && level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(0.5), getZ(), 1, 0, 0, 0, 0);
        }
        super.tickDeath();
    }

    @Override public void tick() {
        if (quarry != null && level() instanceof ServerLevel level && isAlive()) {
            CatPursuits hunts = CatPursuits.get(level);
            if (!hunts.active(getUUID())) {
                discard();
                return;
            }
            hunts.moved(this);
            Entity target = level.getEntity(quarry);
            if (target instanceof LivingEntity living && living.isAlive() && !living.isRemoved()
                    && !io.github.vitech.pinkkicore.forge.zone.ZoneCombat.protectedFromTargeting(living)) {
                if (!isSprinting()) setSprinting(true);
                if (getTarget() != living) setTarget(living);
                if (level.getGameTime() >= nextDistanceCheck) {
                    nextDistanceCheck = level.getGameTime() + 400;
                    if (distanceToSqr(living) > 25) moveNear(living);
                }
            } else if (getTarget() != null) {
                setSprinting(false);
                setTarget(null);
                getNavigation().stop();
            }
        }
        super.tick();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (quarry != null) tag.putUUID("Quarry", quarry);
        tag.putLong("NextDistanceCheck", nextDistanceCheck);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        quarry = tag.hasUUID("Quarry") ? tag.getUUID("Quarry") : null;
        nextDistanceCheck = tag.getLong("NextDistanceCheck");
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.CAT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.CAT_DEATH; }
}
