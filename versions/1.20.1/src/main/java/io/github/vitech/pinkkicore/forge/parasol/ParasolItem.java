package io.github.vitech.pinkkicore.forge.parasol;

import io.github.vitech.pinkkicore.forge.item.AccessoryItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

public final class ParasolItem extends AccessoryItem {
    public final int tier;

    public ParasolItem(int tier) {
        super(tier == 1 ? "rikka_parasol" : "rikka_parasol_" + tier);
        this.tier = tier;
    }

    @Override public boolean canElytraFly(ItemStack stack, LivingEntity wearer) {
        return tier >= 2 && wearer instanceof Player player && Parasol.equipped(player) == stack;
    }

    @Override public boolean elytraFlightTick(ItemStack stack, LivingEntity wearer, int ticks) {
        if (!wearer.level().isClientSide && (ticks + 1) % 10 == 0) wearer.gameEvent(GameEvent.ELYTRA_GLIDE);
        return true;
    }
}
