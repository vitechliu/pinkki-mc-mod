package io.github.vitech.pinkkicore.neoforge.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public final class WhiteCannonball extends ThrowableItemProjectile {
    public WhiteCannonball(EntityType<? extends WhiteCannonball> type, Level level) { super(type, level); }

    public WhiteCannonball(WhiteSaintEmperor owner, LivingEntity target) {
        super(ModEntities.WHITE_CANNONBALL.get(), owner, owner.level());
        var center = owner.getBoundingBox().getCenter();
        setPos(center);
        var aim = target.getBoundingBox().getCenter().subtract(center);
        shoot(aim.x, aim.y, aim.z, 1.2F, 0);
    }

    @Override protected Item getDefaultItem() { return Items.SNOWBALL; }
    @Override public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }

    @Override protected double getDefaultGravity() { return 0; }
    @Override protected boolean canHitEntity(Entity entity) { return entity != getOwner() && super.canHitEntity(entity); }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide) level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
        if (!level().isClientSide && tickCount >= 160) discard();
    }

    @Override protected void onHit(HitResult hit) {
        if (level() instanceof ServerLevel server) {
            WhiteBlast.explode(server, hit.getLocation(), this, getOwner(), null, 3, 10, true);
            discard();
        }
    }
}
