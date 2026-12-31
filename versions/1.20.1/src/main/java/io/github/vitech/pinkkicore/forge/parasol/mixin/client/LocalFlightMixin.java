package io.github.vitech.pinkkicore.forge.parasol.mixin.client;

import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LocalPlayer.class)
abstract class LocalFlightMixin {
    // LocalPlayer checks the stack before it calls tryToStartFallFlying and sends the vanilla packet.
    @ModifyVariable(method = {"aiStep", "m_8107_"}, at = @At("STORE"), ordinal = 0, remap = false)
    private ItemStack pinkkicore$jump(ItemStack chest) {
        return Parasol.flightStack((LocalPlayer)(Object)this, chest);
    }
}
