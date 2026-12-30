package io.github.vitech.pinkkicore.forge.curses;

import net.minecraft.world.effect.MobEffectInstance;

/** Applied to effect instances, including hidden layers. Never infer ownership from level or visibility. */
public interface RingLayer {
    boolean pinkkicore$isRing();
    void pinkkicore$setRing(boolean value);

    static boolean owned(MobEffectInstance effect) {
        return effect instanceof RingLayer layer && layer.pinkkicore$isRing();
    }
}
