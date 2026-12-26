package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.neoforge.item.GuabaFishDrops;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class ThrownGuabaZaFish extends ThrowableItemProjectile {
    private static final int[] COLORS = {0xFC528E, 0xFFAA43, 0xFFE74B, 0x61E890, 0x48CAEE, 0xAC78EE};

    public ThrownGuabaZaFish(EntityType<? extends ThrownGuabaZaFish> type, Level level) {
        super(type, level);
    }

    public ThrownGuabaZaFish(Level level, LivingEntity owner) {
        super(ModEntities.GUABA_ZA_FISH.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GUABA_ZA_FISH.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        var target = hit.getEntity();
        target.hurt(damageSources().thrown(this, getOwner()), target instanceof Blaze ? 3F : 0F);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        Vec3 pos = hit.getLocation();
        if (hit instanceof BlockHitResult block) {
            // Keep dropped items outside the face struck, including ceilings.
            pos = pos.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.2));
        }
        for (int i = 0, count = 1 + random.nextInt(3); i < count; i++) {
            server.addFreshEntity(new ItemEntity(server, pos.x, pos.y, pos.z, GuabaFishDrops.roll(random)));
        }
        for (int color : COLORS) {
            var rgb = Vec3.fromRGB24(color);
            var dust = new DustParticleOptions(new Vector3f((float) rgb.x, (float) rgb.y, (float) rgb.z), 1F);
            server.sendParticles(dust, pos.x, pos.y, pos.z, 4, 0.18, 0.18, 0.18, 0.02);
        }
        discard();
    }
}
