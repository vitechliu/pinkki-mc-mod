package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.Anger;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
abstract class DamageMixin {
    @Inject(method = "onLivingDamage", at = @At("RETURN"), cancellable = true)
    private static void pinkkicore$finalDamage(LivingEntity victim, DamageSource source, float initial,
                                                CallbackInfoReturnable<Float> result) {
        result.setReturnValue(Anger.damage(victim, source, result.getReturnValueF()));
    }
}
