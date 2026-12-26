package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class ThrownGlassShard extends ThrowableItemProjectile {
    private int flightTicks;

    public ThrownGlassShard(EntityType<? extends ThrownGlassShard> type, Level level) {
        super(type, level);
    }

    public ThrownGlassShard(Level level, LivingEntity owner, double angle) {
        super(ModEntities.GLASS_SHARD.get(), owner, level);
        setPos(owner.getX(), owner.getY(0.5), owner.getZ());
        setDeltaMovement(Math.cos(angle), 0, Math.sin(angle));
    }

    @Override protected Item getDefaultItem() { return ModItems.GLASS_SHARDS.get(); }
    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }

    @Override protected double getDefaultGravity() { return 0; }

    @Override
    public void tick() {
        // Restore one block of travel per tick after vanilla air or water drag.
        var motion = getDeltaMovement();
        setDeltaMovement(motion.multiply(1, 0, 1).normalize());
        super.tick();
        if (++flightTicks >= 5) discard();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity != getOwner() && entity instanceof LivingEntity && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level() instanceof ServerLevel && hit.getEntity() instanceof LivingEntity target
                && target.hurt(damageSources().thrown(this, getOwner()), 6)) {
            target.addEffect(new MobEffectInstance(GuabaPotions.GUABA, 100), getOwner());
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server) {
            var pos = hit.getLocation();
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()),
                pos.x, pos.y, pos.z, 5, 0.08, 0.08, 0.08, 0.04);
            discard();
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FlightTicks", flightTicks);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        flightTicks = tag.getInt("FlightTicks");
    }
}
