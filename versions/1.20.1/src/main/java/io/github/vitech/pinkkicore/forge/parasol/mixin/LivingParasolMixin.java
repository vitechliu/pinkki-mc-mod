package io.github.vitech.pinkkicore.forge.parasol.mixin;

import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import io.github.vitech.pinkkicore.forge.parasol.ParasolState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingParasolMixin {
    @Inject(method = {"tickEffects", "m_21217_"}, at = @At("HEAD"), remap = false)
    private void pinkkicore$beginEffects(CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayer player) ParasolState.of(player).beginEffects();
    }

    @Inject(method = {"tickEffects", "m_21217_"}, at = @At("RETURN"), remap = false)
    private void pinkkicore$endEffects(CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayer player) ParasolState.of(player).endEffects(player);
    }

    // Only substitute the stack used by Forge's two flight checks. Leave the real chest slot alone.
    @ModifyVariable(method = {"updateFallFlying", "m_21323_"}, at = @At("STORE"), ordinal = 0, remap = false)
    private ItemStack pinkkicore$glide(ItemStack chest) {
        return (Object)this instanceof Player player ? Parasol.flightStack(player, chest) : chest;
    }
}
