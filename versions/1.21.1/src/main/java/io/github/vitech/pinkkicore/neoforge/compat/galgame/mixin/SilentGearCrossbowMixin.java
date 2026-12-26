package io.github.vitech.pinkkicore.neoforge.compat.galgame.mixin;

import io.github.vitech.pinkkicore.neoforge.compat.galgame.GalgameProjectiles;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.silentchaos512.gear.item.gear.GearCrossbowItem", remap = false)
public abstract class SilentGearCrossbowMixin {
    @Inject(method = "createProjectile", at = @At("RETURN"), require = 1, remap = false)
    private void pinkkicore$recordShot(Level level, LivingEntity shooter, ItemStack crossbow, ItemStack ammo,
            boolean critical, CallbackInfoReturnable<Projectile> result) {
        GalgameProjectiles.record(result.getReturnValue(), shooter, crossbow);
    }
}
