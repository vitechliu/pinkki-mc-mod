package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.Curse;
import io.github.vitech.pinkkicore.forge.curses.CurseProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Raids.class)
abstract class RaidsMixin {
    @Inject(method = {"createOrExtendRaid", "m_37963_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void pinkkicore$skipInitiator(ServerPlayer player, CallbackInfoReturnable<Raid> callback) {
        if (CurseProgress.rewarded(player, Curse.HATRED)) callback.setReturnValue(null);
    }
}
