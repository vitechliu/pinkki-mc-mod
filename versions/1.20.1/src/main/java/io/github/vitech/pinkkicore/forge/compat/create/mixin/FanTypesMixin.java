package io.github.vitech.pinkkicore.forge.compat.create.mixin;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoFan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes", remap = false)
abstract class FanTypesMixin {
    // Create's own bootstrap selects the correct registry (0.5.1 map or 6.0 built-in registry).
    @Shadow private static <T extends FanProcessingType> T register(String name, T type) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
    private static void pinkkicore$addNiumo(CallbackInfo callback) {
        register("pinkkicore_niumo", new NiumoFan());
    }
}
