package io.github.vitech.pinkkicore.forge.garrison;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class CovenantEffects {
    private static final String HEAL_TICKS = "PinkkiConvergenceTicks";

    private CovenantEffects() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onHurt(LivingHurtEvent event) {
        float damage = event.getAmount();
        if (damage <= 0) return;
        var source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer player) {
            var terminal = GarrisonTerminal.equipped(player);
            boolean ranged = source.is(DamageTypeTags.IS_PROJECTILE);
            boolean melee = source.getDirectEntity() == player && source.is(DamageTypes.PLAYER_ATTACK);
            if (melee || ranged) {
                var attack = ranged ? Covenant.PRECISION : Covenant.ASSAULT;
                double bonus = Covenant.boost(attack.activeLayers(terminal), Covenant.MASTERY.layers(terminal));
                damage *= 1 + bonus + 0.2 * Covenant.DEFENSE.activeLayers(terminal);
            }
            if (triggers(player, Covenant.MIRACLE.layers(terminal))) damage *= 2;
        }
        if (event.getEntity() instanceof ServerPlayer victim
            && Covenant.DEFENSE.activeLayers(GarrisonTerminal.equipped(victim)) > 0) damage *= 0.8F;
        event.setAmount(damage);
    }

    private static final String DEFIANCE_UNTIL = "PinkkiDefianceUntil";

    public static boolean preventDeath(ServerPlayer player, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        var data = player.getPersistentData();
        long now = player.level().getGameTime();
        if (now < data.getLong(DEFIANCE_UNTIL)
            || !triggers(player, Covenant.DEFIANCE.activeLayers(GarrisonTerminal.equipped(player)))) return false;
        player.setHealth(1);
        data.putLong(DEFIANCE_UNTIL, now + 200);
        return true;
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
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
        int layers = Covenant.CONVERGENCE.activeLayers(GarrisonTerminal.equipped(player));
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
