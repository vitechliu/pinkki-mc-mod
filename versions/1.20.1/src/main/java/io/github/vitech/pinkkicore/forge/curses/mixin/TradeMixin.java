package io.github.vitech.pinkkicore.forge.curses.mixin;

import io.github.vitech.pinkkicore.forge.curses.Curse;
import io.github.vitech.pinkkicore.forge.curses.CurseProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Villager.class, WanderingTrader.class})
abstract class TradeMixin {
    @Inject(method = {"mobInteract", "m_6071_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void pinkkicore$vanillaTrade(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> ci) {
        var merchant = (AbstractVillager)(Object)this;
        if (!(player instanceof ServerPlayer) || merchant.isBaby() || merchant.isTrading() || !merchant.isAlive()
            || player.getItemInHand(hand).is(Items.VILLAGER_SPAWN_EGG)) return;
        if (merchant.getType() == EntityType.VILLAGER) {
            if (merchant.isSleeping() || player.isSecondaryUseActive()) return;
        } else if (merchant.getType() != EntityType.WANDERING_TRADER) return;
        if (CurseProgress.cursed(player, Curse.MALICE)) {
            player.displayClientMessage(Component.translatable("message.pinkkicore.wu_trade"), true);
            ci.setReturnValue(InteractionResult.CONSUME);
        }
    }
}
