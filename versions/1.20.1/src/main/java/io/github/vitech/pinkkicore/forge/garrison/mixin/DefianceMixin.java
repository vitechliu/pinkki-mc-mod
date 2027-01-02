package io.github.vitech.pinkkicore.forge.garrison.mixin;

import io.github.vitech.pinkkicore.forge.garrison.CovenantEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class DefianceMixin {
    @Inject(method = {"checkTotemDeathProtection", "m_21262_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void pinkkicore$defiance(DamageSource source, CallbackInfoReturnable<Boolean> result) {
        if ((Object)this instanceof ServerPlayer player && CovenantEffects.preventDeath(player, source)) {
            result.setReturnValue(true);
        }
    }
}
