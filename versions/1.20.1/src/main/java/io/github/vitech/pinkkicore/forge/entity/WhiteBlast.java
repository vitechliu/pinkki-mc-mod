package io.github.vitech.pinkkicore.forge.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class WhiteBlast {
    private WhiteBlast() {}

    static void explode(ServerLevel level, Vec3 center, Entity direct, Entity owner,
                        Entity exempt, int radius, float peakDamage, boolean afflict) {
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2, 1);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        var area = new AABB(center, center).inflate(radius);
        var damage = level.damageSources().explosion(direct, owner);
        for (var target : level.getEntitiesOfClass(LivingEntity.class, area,
                mob -> mob != owner && mob != exempt && WhiteSaintEmperor.isVictim(mob))) {
            double distance = Math.sqrt(target.getBoundingBox().distanceToSqr(center));
            if (distance >= radius) continue;
            target.hurt(damage, peakDamage * (float)(1 - distance / radius));
            if (afflict && target.isAlive()) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1), owner);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1), owner);
            }
        }
    }
}
