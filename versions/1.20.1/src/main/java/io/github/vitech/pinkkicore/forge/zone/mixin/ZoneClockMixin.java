package io.github.vitech.pinkkicore.forge.zone.mixin;

import io.github.vitech.pinkkicore.forge.zone.Zone;
import io.github.vitech.pinkkicore.forge.zone.ZoneFight;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep this dimension's sky independent of the shared overworld clock. Vanilla syncs it to clients. */
@Mixin(Level.class)
abstract class ZoneClockMixin {
    @Inject(method = {"getDayTime()J", "m_46468_()J"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void pinkkicore$encounterTime(CallbackInfoReturnable<Long> ci) {
        if ((Object) this instanceof ServerLevel level && level.dimension() == Zone.LEVEL)
            ci.setReturnValue(ZoneFight.isDark(level) ? 18000L : 6000L);
    }
}
