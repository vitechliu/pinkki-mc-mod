package io.github.vitech.pinkkicore.forge.zone.mixin;

import io.github.vitech.pinkkicore.forge.zone.Zone;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class ZoneLookMixin {
    @Inject(method = {"turn(DD)V", "m_19884_(DD)V"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void pinkkicore$lockTranceLook(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this instanceof Player player && player.hasEffect(Zone.TRANCE.get()))
            ci.cancel();
    }
}
