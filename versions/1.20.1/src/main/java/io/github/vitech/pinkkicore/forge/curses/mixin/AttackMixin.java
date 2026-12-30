package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.Anger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class AttackMixin {
    @Inject(method = {"attack(Lnet/minecraft/world/entity/Entity;)V", "m_5706_(Lnet/minecraft/world/entity/Entity;)V"},
        at = @At("HEAD"), remap = false)
    private void pinkkicore$beginSwing(Entity target, CallbackInfo ci) { Anger.swing((Player)(Object)this, true); }

    @Inject(method = {"attack(Lnet/minecraft/world/entity/Entity;)V", "m_5706_(Lnet/minecraft/world/entity/Entity;)V"},
        at = @At("RETURN"), remap = false)
    private void pinkkicore$endSwing(Entity target, CallbackInfo ci) { Anger.swing((Player)(Object)this, false); }
}
