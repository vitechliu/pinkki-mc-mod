package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ThrownNewEgg extends ThrownEgg {
    public ThrownNewEgg(EntityType<? extends ThrownNewEgg> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.NEW_EGG.get();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide) return;

        Vec3 pos = hit.getLocation();
        if (hit instanceof BlockHitResult block) {
            pos = pos.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.3));
        }
        var guaba = new ItemStack(ModItems.GUABA.get(), 3 + random.nextInt(3));
        var drop = new ItemEntity(level(), pos.x, pos.y, pos.z, guaba);
        drop.setDefaultPickUpDelay();
        level().addFreshEntity(drop);
    }
}
