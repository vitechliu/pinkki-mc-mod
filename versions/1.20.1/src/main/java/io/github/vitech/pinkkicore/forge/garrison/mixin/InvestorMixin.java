package io.github.vitech.pinkkicore.forge.garrison.mixin;

import io.github.vitech.pinkkicore.forge.garrison.Covenant;
import io.github.vitech.pinkkicore.forge.garrison.GarrisonTerminal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
abstract class InvestorMixin {
    // Vanilla clears special prices when this customer stops trading.
    @Inject(method = {"updateSpecialPrices", "m_35540_"}, at = @At("TAIL"), remap = false)
    private void pinkkicore$discount(Player player, CallbackInfo ci) {
        int percent = Math.min(100, Covenant.INVESTOR.layers(GarrisonTerminal.equipped(player)));
        if (percent == 0) return;
        for (var offer : ((Villager)(Object)this).getOffers()) {
            int cost = offer.getCostA().getCount();
            int target = Math.max(1, cost - cost * percent / 100);
            if (target == cost) continue;
            // The displayed price may already be capped at the stack limit.
            int base = offer.getBaseCostA().getCount();
            int demand = Math.max(0, net.minecraft.util.Mth.floor(base * offer.getDemand() * offer.getPriceMultiplier()));
            offer.setSpecialPriceDiff(target - base - demand);
        }
    }
}
