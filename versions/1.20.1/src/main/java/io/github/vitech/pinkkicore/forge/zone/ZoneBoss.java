package io.github.vitech.pinkkicore.forge.zone;

import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.*;
import io.github.vitech.pinkkicore.forge.entity.NamedPathfinderMob;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.*;

public class ZoneBoss extends NamedPathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> PHASE =
        SynchedEntityData.defineId(ZoneBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> POSE =
        SynchedEntityData.defineId(ZoneBoss.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar = new ServerBossEvent(
        getType().getDescription(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private final Set<UUID> attackers = new HashSet<>(), stripped = new HashSet<>(), adds = new HashSet<>();
    private float pool = 2000;
    private int action, elapsed, locked = 40, flee;
    private boolean shattering;
    private Vec3 aim = Vec3.ZERO;
    public ZoneBoss(EntityType<? extends ZoneBoss> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setMaxUpStep(1.2f);
        if (human()) {
            entityData.set(PHASE, 4);
            pool = 1000;
            locked = 0;
        }
    }
    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1000)
            .add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.FOLLOW_RANGE, 64)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }
    public boolean human() {
        return getType() == Zone.SPACE.get();
    }
    public int phase() {
        return entityData.get(PHASE);
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PHASE, 1);
        entityData.define(POSE, "idle");
    }
    private float maxPool() {
        return phase() == 3 ? 4000 : phase() == 4 ? 1000 : 2000;
    }
    private void pose(String name) {
        entityData.set(POSE, name);
    }
    private void pulse(ServerLevel level, ParticleOptions particle, int count, SoundEvent sound, float pitch) {
        level.sendParticles(particle, getX(), getY() + getBbHeight() * 0.65, getZ(), count, getBbWidth() / 2, 1,
            getBbWidth() / 2, 0.14);
        level.playSound(null, blockPosition(), sound, SoundSource.HOSTILE, 2.4f, pitch);
    }
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return (human() || effect.getEffect() != Zone.TRANCE.get()) && super.canBeAffected(effect);
    }
    // Called after armor and other Forge damage modifiers; the independently persisted pool is authoritative.
    boolean damagePool(DamageSource source, float damage) {
        if (!(level() instanceof ServerLevel level) || locked > 0 || damage <= 0 || pool <= 0)
            return false;
        if (ZoneFight.get(level).paused())
            return false;
        var attacker = source.getEntity();
        int before = stripped.size();
        if (attacker instanceof Player p) {
            attackers.add(p.getUUID());
            if (phase() == 2)
                stripped.add(p.getUUID());
        }
        if (phase() == 2)
            damage *= Math.min(1f, 0.1f + 0.1f * before);
        // This pool consumes damage inside LivingDamageEvent before the ordinary health path.
        damage = io.github.vitech.pinkkicore.forge.curses.Anger.damage(this, source, damage);
        pool = Math.max(0, pool - damage);
        if (human() && attacker != null) {
            flee = 85;
            aim = position().subtract(attacker.position()).multiply(1, 0, 1).normalize();
        }
        if (pool > 0) {
            updateHealth();
            return true;
        }
        if (human()) {
            clearAdds();
            ZoneFight.get(level).end();
            setHealth(0);
            die(source);
            return true;
        }
        if (phase() == 3) {
            shattering = true;
            locked = 60;
            pose("shift");
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            pulse(level, ParticleTypes.REVERSE_PORTAL, 100, Zone.SHIFT.get(), 1);
            return true;
        }
        entityData.set(PHASE, phase() + 1);
        pool = maxPool();
        action = elapsed = 0;
        locked = 60;
        pose("shift");
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        updateHealth();
        ZoneFight.get(level).track(this);
        pulse(level, ParticleTypes.REVERSE_PORTAL, 160, Zone.SHIFT.get(), 1);
        return true;
    }
    private void revealSpaceChan(ServerLevel level) {
        var next = Zone.SPACE.get().create(level);
        if (next == null) {
            locked = 1;
            return;
        }
        var floor = blockPosition();
        while (floor.getY() > level.getMinBuildHeight() && level.getBlockState(floor.below()).isAir())
            floor = floor.below();
        next.moveTo(getX(), floor.getY(), getZ(), getYRot(), 0);
        next.locked = 40;
        next.adds.addAll(adds);
        next.attackers.addAll(attackers);
        if (!level.addFreshEntity(next)) {
            locked = 1;
            return;
        }
        pulse(level, ParticleTypes.EXPLOSION_EMITTER, 3, Zone.SHATTER.get(), 1);
        ZoneFight.get(level).track(next);
        discard();
    }
    private void updateHealth() {
        float fraction = pool / maxPool();
        bar.setProgress(fraction);
        setHealth(Math.max(0.01f, getMaxHealth() * fraction));
    }
    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        bar.addPlayer(p);
    }
    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }
    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive())
            return;
        var state = ZoneFight.get(level);
        if (!state.owns(getUUID())) {
            discard();
            return;
        }
        updateHealth();
        if (getY() < level.getMinBuildHeight() - 10)
            teleportTo(getX(), ZoneTravel.GROUND + 2, getZ());
        if (state.paused()) {
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (shattering) {
            if (--locked <= 0)
                revealSpaceChan(level);
            else if (locked % 4 == 0)
                level.sendParticles(ParticleTypes.EXPLOSION, getX(), getEyeY(), getZ(), 3, 2, 1, 2, 0.1);
            return;
        }
        if (locked > 0) {
            locked--;
            pose("shift");
            if (locked % 5 == 0)
                level.sendParticles(ParticleTypes.END_ROD, getX(), getEyeY(), getZ(), 12, 1, 1, 1, 0.1);
            return;
        }
        if (human()) {
            if (flee > 0) {
                flee--;
                getMoveControl().setWantedPosition(getX() + aim.x * 5, getY(), getZ() + aim.z * 5, 1.6);
                pose("run");
            } else
                pose("idle");
            return;
        }
        var target = level.players()
                         .stream()
                         .filter(p
                             -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                                 && !ZoneCombat.wearing(p, Zone.OWNER.get()) && distanceToSqr(p) <= 4096)
                         .min(Comparator.comparingDouble(this::distanceToSqr))
                         .orElse(null);
        if (target != null)
            getLookControl().setLookAt(target, 28, 30);
        boolean rush = action == 0 && (phase() == 1 && elapsed >= 25 && elapsed < 40 || phase() == 2 && elapsed < 300);
        if (tickCount % 10 == 0)
            contact(level, rush);
        if (phase() == 1)
            hunt(level, target);
        else if (phase() == 2)
            crawl(level, target);
        else
            myth(level, target);
    }
    private void contact(ServerLevel level, boolean rush) {
        for (var p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.2),
                 v -> v.isAlive() && !v.isSpectator() && !v.isCreative())) {
            float hearts = rush ? (phase() == 1 ? 35 : 25) : 20;
            if (p.hurt(damageSources().mobAttack(this), hearts * 2) && rush)
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 1200, 1), this);
        }
    }
    private void hunt(ServerLevel level, ServerPlayer target) {
        if (target == null) {
            elapsed = 0;
            pose("idle");
            return;
        }
        if (elapsed == 0)
            playSound(Zone.COIL.get(), 1.7f, 1);
        if (elapsed == 25)
            playSound(Zone.LUNGE.get(), 2.0f, 1);
        if (elapsed < 25) {
            pose("coil");
            aim = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        } else if (elapsed < 40) {
            pose("lunge");
            setDeltaMovement(aim.x * 1.65, getDeltaMovement().y, aim.z * 1.65);
        } else
            pose("idle");
        if (++elapsed >= 75)
            elapsed = 0;
    }
    private void crawl(ServerLevel level, ServerPlayer target) {
        if (action == 0) {
            pose("crawl");
            if (target != null && elapsed % 8 == 0)
                getNavigation().moveTo(target, 1.15);
            if (++elapsed >= 300) {
                getNavigation().stop();
                advance();
            }
        } else if (action == 1)
            summonCycle(level);
        else
            healCycle(level);
    }
    private void summonCycle(ServerLevel level) {
        elapsed++;
        pose(elapsed < 200 ? "cast" : "release");
        if (elapsed == 178)
            playSound(Zone.WHIRL.get(), 1.8f, 1);
        if (elapsed == 200) {
            pulse(level, ParticleTypes.PORTAL, 90, Zone.CAST.get(), 1);
            for (int i = 0; i < 3 * Math.max(1, attackers.size()); i++) {
                var dragon = ModEntities.GUABA_DRAGON.get().create(level);
                if (dragon == null)
                    continue;
                double theta = random.nextDouble() * Math.PI * 2;
                dragon.moveTo(getX() + Math.cos(theta) * 6, getY() + 1, getZ() + Math.sin(theta) * 6,
                    random.nextFloat() * 360, 0);
                for (var attribute : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) {
                    var instance = dragon.getAttribute(attribute);
                    instance.setBaseValue(instance.getBaseValue() * 10);
                }
                dragon.setPersistenceRequired();
                dragon.setHealth(dragon.getMaxHealth());
                dragon.getPersistentData().putUUID("ZoneSummoner", ZoneFight.get(level).encounterId());
                if (level.addFreshEntity(dragon))
                    adds.add(dragon.getUUID());
            }
        }
        if (elapsed >= 400)
            advance();
    }
    private void healCycle(ServerLevel level) {
        pose("mend");
        if (++elapsed >= 40) {
            pool += (maxPool() - pool) * 0.1f;
            updateHealth();
            pulse(level, ParticleTypes.HAPPY_VILLAGER, 30, Zone.MEND.get(), 1);
            action = elapsed = 0;
        }
    }
    private void myth(ServerLevel level, ServerPlayer target) {
        if (action == 0) {
            pose("myth");
            if (target != null && (elapsed == 20 || elapsed == 42 || elapsed == 64))
                ZoneBolt.fire(level, this, target);
            if (++elapsed >= 80)
                advance();
        } else if (action == 1) {
            pose("howl");
            if (elapsed++ == 20) {
                pulse(level, ParticleTypes.SONIC_BOOM, 8, Zone.HOWL.get(), 1);
                for (var p : level.players())
                    if (!p.isCreative() && !p.isSpectator() && distanceToSqr(p) <= 225) {
                        p.hurt(damageSources().mobAttack(this), 40);
                        p.addEffect(new MobEffectInstance(Zone.TRANCE.get(), 100), this);
                    }
            }
            if (elapsed >= 60)
                advance();
        } else if (action == 2)
            summonCycle(level);
        else
            healCycle(level);
    }
    private void advance() {
        elapsed = 0;
        action++;
    }
    void clearAdds() {
        if (level() instanceof ServerLevel s)
            for (UUID id : adds)
                if (s.getEntity(id) instanceof Mob mob)
                    mob.discard();
        adds.clear();
    }
    private static void writeIds(CompoundTag tag, String key, Set<UUID> ids) {
        var list = new ListTag();
        for (var id : ids) list.add(net.minecraft.nbt.NbtUtils.createUUID(id));
        tag.put(key, list);
    }
    private static void readIds(CompoundTag tag, String key, Set<UUID> ids) {
        ids.clear();
        for (var entry : tag.getList(key, Tag.TAG_INT_ARRAY)) ids.add(net.minecraft.nbt.NbtUtils.loadUUID(entry));
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ZonePhase", phase());
        tag.putFloat("ZoneHealth", pool);
        tag.putInt("Elapsed", elapsed);
        tag.putInt("Action", action);
        tag.putBoolean("Shattering", shattering);
        tag.putInt("Lock", locked);
        tag.putDouble("AimX", aim.x);
        tag.putDouble("AimZ", aim.z);
        writeIds(tag, "Attackers", attackers);
        writeIds(tag, "BrokenScales", stripped);
        writeIds(tag, "Summons", adds);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("ZonePhase"))
            return;
        entityData.set(PHASE, tag.getInt("ZonePhase"));
        pool = tag.getFloat("ZoneHealth");
        shattering = tag.getBoolean("Shattering");
        elapsed = tag.getInt("Elapsed");
        action = tag.getInt("Action");
        locked = tag.getInt("Lock");
        aim = new Vec3(tag.getDouble("AimX"), 0, tag.getDouble("AimZ"));
        readIds(tag, "Attackers", attackers);
        readIds(tag, "BrokenScales", stripped);
        readIds(tag, "Summons", adds);
        updateHealth();
    }
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<ZoneBoss>(
            this, "body", 4, s -> s.setAndContinue(RawAnimation.begin().thenLoop(entityData.get(POSE)))));
    }
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
