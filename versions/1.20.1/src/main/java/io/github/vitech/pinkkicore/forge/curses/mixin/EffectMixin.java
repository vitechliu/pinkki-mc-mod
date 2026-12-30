package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.RingLayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
abstract class EffectMixin implements RingLayer {
    @Unique private boolean pinkkicore$ring;
    @Override public boolean pinkkicore$isRing() { return pinkkicore$ring; }
    @Override public void pinkkicore$setRing(boolean value) { pinkkicore$ring = value; }

    @Inject(method = {"setDetailsFrom", "m_19548_"}, at = @At("RETURN"), remap = false)
    private void pinkkicore$copyLayer(MobEffectInstance other, CallbackInfo ci) {
        pinkkicore$ring = RingLayer.owned(other);
    }

    @Inject(method = {"writeDetailsTo", "m_19567_"}, at = @At("RETURN"), remap = false)
    private void pinkkicore$saveLayer(CompoundTag data, CallbackInfo ci) {
        if (pinkkicore$ring) data.putBoolean("pinkkicore:wu_ring", true);
    }

    @Inject(method = {"loadSpecifiedEffect", "m_19545_"}, at = @At("RETURN"), remap = false)
    private static void pinkkicore$loadLayer(MobEffect type, CompoundTag data, CallbackInfoReturnable<MobEffectInstance> ci) {
        if (data.getBoolean("pinkkicore:wu_ring") && ci.getReturnValue() instanceof RingLayer layer)
            layer.pinkkicore$setRing(true);
    }

    // Vanilla discards shorter equal/weaker potions. They still matter if the ring comes off early.
    @Inject(method = {"update", "m_19558_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void pinkkicore$externalEffect(MobEffectInstance incoming, CallbackInfoReturnable<Boolean> ci) {
        if (!pinkkicore$ring || RingLayer.owned(incoming)) return;
        var current = (MobEffectInstance)(Object)this;
        boolean longer = !current.isInfiniteDuration() &&
            (incoming.isInfiniteDuration() || incoming.getDuration() >= current.getDuration());
        if (incoming.getAmplifier() > current.getAmplifier()
            || incoming.getAmplifier() == current.getAmplifier() && (longer || incoming.isInfiniteDuration())) {
            if (!longer && !incoming.isInfiniteDuration()) {
                var previous = new MobEffectInstance(current);
                previous.hiddenEffect = current.hiddenEffect;
                current.hiddenEffect = previous;
            }
            current.setDetailsFrom(incoming);
            ci.setReturnValue(true);
        } else {
            if (current.hiddenEffect == null) current.hiddenEffect = new MobEffectInstance(incoming);
            else current.hiddenEffect.update(incoming);
            ci.setReturnValue(false);
        }
    }
}
