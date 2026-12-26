package io.github.vitech.pinkkicore.neoforge.zone;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

public class ZoneTrance extends MobEffect {
    ZoneTrance() {
        super(MobEffectCategory.HARMFUL, 0xe1e2f4);
    }
    static final String YAW = "pinkkicore.zone_yaw";
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide || entity instanceof ZoneBoss boss && !boss.human())
            return true;
        var data = entity.getPersistentData();
        boolean start =
            !data.contains(YAW) || data.getLong("pinkkicore.zone_last_tick") + 1 < entity.level().getGameTime();
        if (start)
            data.putFloat(YAW, entity.getRandom().nextFloat() * 360);
        data.putLong("pinkkicore.zone_last_tick", entity.level().getGameTime());
        float yaw = data.getFloat(YAW);
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        entity.setXRot(45);
        var motion = Vec3.directionFromRotation(0, yaw).scale(0.075);
        entity.setDeltaMovement(motion.x, entity.getDeltaMovement().y, motion.z);
        if (entity instanceof net.minecraft.server.level.ServerPlayer p && start) {
            p.connection.teleport(p.getX(), p.getY(), p.getZ(), yaw, 45);
        }
        return true;
    }
}
