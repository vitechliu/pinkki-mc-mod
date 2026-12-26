package io.github.vitech.pinkkicore.neoforge.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class WhiteSaintEmperor extends NamedPathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Boolean> FRENZY = SynchedEntityData.defineId(WhiteSaintEmperor.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation TWIST = RawAnimation.begin().thenLoop("twist");
    private static final RawAnimation THRASH = RawAnimation.begin().thenLoop("thrash");
    private static final net.minecraft.core.Holder<MobEffect>[] CURSES = new net.minecraft.core.Holder[] {MobEffects.HUNGER, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.BLINDNESS};
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Map<UUID, Long> nextContact = new HashMap<>();
    private Vec3 heading = Vec3.ZERO;
    private UUID curseTarget;
    private int cycle;
    private long nextContactSound;

    public WhiteSaintEmperor(EntityType<? extends WhiteSaintEmperor> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1000).add(Attributes.FOLLOW_RANGE, 32)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FRENZY, false);
    }

    public boolean isFrenzied() { return entityData.get(FRENZY); }
    @Override public boolean hurt(DamageSource source, float amount) {
        return !isFrenzied() && super.hurt(source, amount);
    }

    static boolean isVictim(LivingEntity target) {
        return target.isAlive() && !target.isSpectator() && !(target instanceof Player player && player.isCreative());
    }

    private LivingEntity nearestTarget(ServerLevel server) {
        LivingEntity nearest = null;
        double best = 32 * 32;
        for (var mob : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(32), WhiteSaintEmperor::isVictim)) {
            double distance = distanceToSqr(mob);
            if (mob != this && distance <= best && !io.github.vitech.pinkkicore.neoforge.zone.ZoneCombat.protectedFromTargeting(mob)) {
                best = distance;
                nearest = mob;
            }
        }
        return nearest;
    }

    @Override public void aiStep() {
        if (!isDeadOrDying() && level() instanceof ServerLevel server) {
            cycle = (cycle + 1) % 800;
            int phase = cycle % 400;
            entityData.set(FRENZY, phase >= 200);
            if (isFrenzied()) {
                setTarget(null);
                if (phase % 8 == 0 || horizontalCollision || heading.lengthSqr() == 0) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    heading = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                }
            } else {
                if (getTarget() == null || !isVictim(getTarget()) || phase % 10 == 0)
                    setTarget(nearestTarget(server));
                heading = getTarget() == null ? Vec3.ZERO : getTarget().position().subtract(position()).multiply(1, 0, 1).normalize();
                attack(server, phase);
            }
            hover();
            if (phase == 200) {
                WhiteSaintSounds.play(this, position(), WhiteSaintSounds.FRENZY, 1.1F, 1);
            }
        }
        Vec3 beforeMove = position();
        super.aiStep();
        if (isDeadOrDying()) return;
        if (level() instanceof ServerLevel server) {
            int phase = cycle % 400;
            if (position().subtract(beforeMove).horizontalDistanceSqr() > 0.01) {
                if (isFrenzied() && phase % 16 == 0) {
                    WhiteSaintSounds.play(this, position(), WhiteSaintSounds.RUSH, 0.65F, 0.95F + phase % 3 * 0.07F);
                } else if (!isFrenzied() && phase % 36 == 12) {
                    WhiteSaintSounds.play(this, position(), WhiteSaintSounds.HOVER, 0.42F, 0.96F + phase % 5 * 0.02F);
                }
            }
            long now = server.getGameTime();
            nextContact.values().removeIf(expiry -> expiry <= now);
            boolean contact = false;
            for (var target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox(), WhiteSaintEmperor::isVictim)) {
                if (target == this || nextContact.containsKey(target.getUUID())) continue;
                if (target.hurt(damageSources().mobAttack(this), isFrenzied() ? 20 : 10)) {
                    nextContact.put(target.getUUID(), now + 20);
                    contact = true;
                }
            }
            if (contact && now >= nextContactSound) {
                WhiteSaintSounds.play(this, position(), WhiteSaintSounds.CONTACT, 0.85F, isFrenzied() ? 0.82F : 1.08F);
                nextContactSound = now + 5;
            }
        } else {
            for (int i = 0; i < (isFrenzied() ? 12 : 4); i++)
                level().addParticle(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.POOF,
                    getRandomX(0.7), getRandomY(), getRandomZ(0.7), random.nextGaussian() * 0.1,
                    random.nextGaussian() * 0.14, random.nextGaussian() * 0.1);
        }
    }

    private void hover() {
        Vec3 feet = position().add(0, 0.1, 0);
        var ground = level().clip(new ClipContext(feet, feet.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        double height = ground.getLocation().y + 0.65 + 0.2 * Math.sin(cycle * 0.15);
        double lift = Mth.clamp(height - getY(), -0.3, 0.3);
        double speed = isFrenzied() ? 1.05 : 0.27;
        setDeltaMovement(heading.x * speed, horizontalCollision ? 0.42 : lift, heading.z * speed);
    }

    private void attack(ServerLevel server, int phase) {
        if (phase == 60) {
            WhiteSaintSounds.play(this, position(), WhiteSaintSounds.PULSE, 1.4F, 1);
            for (var victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(20), WhiteSaintEmperor::isVictim)) {
                if (victim != this && distanceToSqr(victim) <= 400) victim.hurt(damageSources().mobAttack(this), 10);
            }
        }
        if (phase == 120 && getTarget() != null) {
            if (cycle < 400) {
                if (server.addFreshEntity(new WhiteCannonball(this, getTarget())))
                    WhiteSaintSounds.play(this, position(), WhiteSaintSounds.LAUNCH, 1.1F, 1);
            } else {
                curseTarget = getTarget().getUUID();
            }
        }
        if (curseTarget != null && phase >= 120 && phase <= 150 && phase % 10 == 0) {
            if (server.getEntity(curseTarget) instanceof LivingEntity victim && isVictim(victim) && !io.github.vitech.pinkkicore.neoforge.zone.ZoneCombat.protectedFromTargeting(victim)) {
                int step = (phase - 120) / 10;
                victim.addEffect(new MobEffectInstance(CURSES[step], 600, 1), this);
                WhiteSaintSounds.play(this, victim.position(), WhiteSaintSounds.CURSE, 0.82F, 1.16F - step * 0.12F);
            }
            if (phase == 150) curseTarget = null;
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CombatCycle", cycle);
        if (curseTarget != null) tag.putUUID("CurseTarget", curseTarget);
        ListTag cooldowns = new ListTag();
        nextContact.forEach((id, expiry) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Target", id);
            entry.putLong("Until", expiry);
            cooldowns.add(entry);
        });
        tag.put("ContactCooldowns", cooldowns);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        cycle = Math.floorMod(tag.getInt("CombatCycle"), 800);
        entityData.set(FRENZY, cycle % 400 >= 200);
        curseTarget = tag.hasUUID("CurseTarget") ? tag.getUUID("CurseTarget") : null;
        nextContact.clear();
        for (Tag data : tag.getList("ContactCooldowns", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag)data;
            if (entry.hasUUID("Target")) nextContact.put(entry.getUUID("Target"), entry.getLong("Until"));
        }
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<WhiteSaintEmperor>(this, "strands", 0,
            state -> state.setAndContinue(isFrenzied() ? THRASH : TWIST)));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
