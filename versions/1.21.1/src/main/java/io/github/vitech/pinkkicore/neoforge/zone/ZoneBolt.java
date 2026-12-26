package io.github.vitech.pinkkicore.neoforge.zone;

import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import java.util.UUID;

public final class ZoneBolt extends Entity {
    private UUID shooter, target;
    public ZoneBolt(EntityType<? extends ZoneBolt> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }
    static void fire(ServerLevel level, ZoneBoss boss, ServerPlayer player) {
        var bolt = Zone.BOLT.get().create(level);
        if (bolt == null)
            return;
        bolt.shooter = boss.getUUID();
        bolt.target = player.getUUID();
        bolt.setPos(boss.getEyePosition().add(boss.getLookAngle().multiply(3, 0, 3)));
        bolt.setDeltaMovement(player.getEyePosition().subtract(bolt.position()).normalize().scale(1.15));
        level.addFreshEntity(bolt);
        level.playSound(null, boss.blockPosition(), Zone.BOLT_LAUNCH.get(), SoundSource.HOSTILE, 2, 1);
    }
    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level))
            return;
        var fight = ZoneFight.get(level);
        if (shooter == null || !fight.owns(shooter) || fight.paused() || tickCount > 80) {
            discard();
            return;
        }
        Vec3 velocity = getDeltaMovement();
        if (target != null && level.getEntity(target) instanceof Player p && !ZoneCombat.wearing(p, Zone.OWNER.get())) {
            var aim = p.getEyePosition().subtract(position()).normalize();
            velocity = velocity.normalize().scale(0.93).add(aim.scale(0.07)).normalize().scale(1.8);
        }
        var from = position();
        var to = from.add(velocity);
        var wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (wall.getType() != HitResult.Type.MISS)
            to = wall.getLocation();
        Vec3 impact = null;
        double nearest = Double.MAX_VALUE;
        for (var p : level.getEntitiesOfClass(
                 Player.class, new AABB(from, to).inflate(1), v -> !v.isSpectator() && !v.isCreative())) {
            var box = p.getBoundingBox().inflate(0.25);
            var hit = box.contains(from) ? java.util.Optional.of(from) : box.clip(from, to);
            if (hit.isPresent() && from.distanceToSqr(hit.get()) < nearest) {
                impact = hit.get();
                nearest = from.distanceToSqr(impact);
            }
        }
        setDeltaMovement(velocity);
        setPos(impact == null ? to : impact);
        level.sendParticles(
            new DustParticleOptions(new Vector3f(1, 0.13f, 0.62f), 2), getX(), getY(), getZ(), 12, 0.15, 0.15, 0.15, 0);
        if (impact != null || wall.getType() != HitResult.Type.MISS) {
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 5, 1, 1, 1, 0);
            level.playSound(null, blockPosition(), Zone.BOLT_IMPACT.get(), SoundSource.HOSTILE, 1.2f, 1);
            for (var p : level.players())
                if (p.isAlive() && !p.isSpectator() && !p.isCreative() && distanceToSqr(p) <= 16) {
                    var attacker = level.getEntity(shooter);
                    var source = attacker instanceof LivingEntity living ? damageSources().mobAttack(living)
                                                                         : damageSources().magic();
                    p.getCombatTracker().recordDamage(source, 10);
                    p.setHealth(Math.max(0, p.getHealth() - 10));
                    if (p.getHealth() <= 0)
                        p.die(source);
                    else
                        p.hurtMarked = true;
                }
            discard();
        }
    }
    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        if (t.hasUUID("Shooter"))
            shooter = t.getUUID("Shooter");
        if (t.hasUUID("Target"))
            target = t.getUUID("Target");
    }
    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        if (shooter != null)
            t.putUUID("Shooter", shooter);
        if (target != null)
            t.putUUID("Target", target);
    }
}
