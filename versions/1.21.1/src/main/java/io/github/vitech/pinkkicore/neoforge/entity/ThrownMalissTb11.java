package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class ThrownMalissTb11 extends ThrowableItemProjectile {
    public ThrownMalissTb11(EntityType<? extends ThrownMalissTb11> type, Level level) {
        super(type, level);
    }

    public ThrownMalissTb11(Level level, LivingEntity owner) {
        super(ModEntities.MALISS_TB_11.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MALISS_TB_11.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        var target = hit.getEntity();
        if (target instanceof ZhangEntity) {
            var source = new DamageSource(damageSources().genericKill().typeHolder(), this, getOwner());
            target.hurt(source, Float.MAX_VALUE);
        } else {
            target.hurt(damageSources().thrown(this, getOwner()), 4F);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (level().isClientSide) return;
        super.onHit(hit);
        discard();
    }
}
