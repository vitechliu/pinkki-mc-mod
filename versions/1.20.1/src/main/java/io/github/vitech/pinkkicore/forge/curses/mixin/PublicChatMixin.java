package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.CurseProgress;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class PublicChatMixin {
    @ModifyVariable(method = {"broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;)V",
        "m_243086_(Lnet/minecraft/network/chat/PlayerChatMessage;)V"}, at = @At("HEAD"), argsOnly = true, remap = false)
    private PlayerChatMessage pinkkicore$publicChat(PlayerChatMessage input) {
        return CurseProgress.publicChat(((ServerGamePacketListenerImpl)(Object)this).player, input);
    }
}
