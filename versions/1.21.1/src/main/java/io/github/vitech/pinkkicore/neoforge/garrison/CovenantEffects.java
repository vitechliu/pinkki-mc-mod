package io.github.vitech.pinkkicore.neoforge.garrison;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class CovenantEffects {
    private static final String HEAL_TICKS = "PinkkiConvergenceTicks";

    private CovenantEffects() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0) return;
        var terminal = GarrisonTerminal.equipped(player);
        if (terminal.isEmpty()) return;
        float damage = event.getAmount();
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            damage *= 1 + Covenant.PRECISION.layers(terminal) / 1000F;
        }
        if (triggers(player, Covenant.MIRACLE.layers(terminal))) damage *= 2;
        event.setAmount(damage);
    }

    private static boolean triggers(ServerPlayer player, int layers) {
        return layers > 0 && player.getRandom().nextInt(1000) < layers;
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        var victim = event.getEntity();
        if (!victim.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        if (triggers(player, Covenant.FORESIGHT.layers(GarrisonTerminal.equipped(player)))) {
            event.getDrops().add(new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                new ItemStack(PinkOreContent.INGOT.get())));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int layers = Covenant.CONVERGENCE.layers(GarrisonTerminal.equipped(player));
        var data = player.getPersistentData();
        if (layers == 0 || !player.isAlive()) {
            data.remove(HEAL_TICKS);
            return;
        }
        int ticks = data.getInt(HEAL_TICKS) + 1;
        if (ticks >= 200) {
            player.heal(layers / 10F);
            ticks = 0;
        }
        data.putInt(HEAL_TICKS, ticks);
    }
}
