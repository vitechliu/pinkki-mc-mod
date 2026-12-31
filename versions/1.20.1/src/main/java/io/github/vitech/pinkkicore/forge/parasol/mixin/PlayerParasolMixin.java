package io.github.vitech.pinkkicore.forge.parasol.mixin;

import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import io.github.vitech.pinkkicore.forge.parasol.ParasolState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerParasolMixin implements ParasolState.Holder {
    @Unique private final ParasolState pinkkicore$state = new ParasolState();
    @Override public ParasolState pinkkicore$parasol() { return pinkkicore$state; }

    @ModifyVariable(method = {"tryToStartFallFlying", "m_36319_"}, at = @At("STORE"), ordinal = 0, remap = false)
    private ItemStack pinkkicore$launch(ItemStack chest) {
        return Parasol.flightStack((Player)(Object)this, chest);
    }

    // Only the positive, post-absorption damage branch writes health. Never save the lethal hit.
    @Inject(method = {"actuallyHurt", "m_6475_"}, remap = false, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V", shift = At.Shift.AFTER),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_21153_(F)V", shift = At.Shift.AFTER)
    })
    private void pinkkicore$bloom(DamageSource source, float amount, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayer player) Parasol.bloom(player);
    }
}
