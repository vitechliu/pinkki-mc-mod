package io.github.vitech.pinkkicore.neoforge.galgame;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.compat.galgame.GalgameProjectiles;
import io.github.vitech.pinkkicore.neoforge.dream.DreamEquipment;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class GalgameEquipment {
    private GalgameEquipment() {}

    public static void refreshArmor(Player player) {
        var active = player.getEffect(GuabaPotions.GALGAME);
        if (active == null || (!active.isInfiniteDuration()
            && active.getDuration() <= GalgameEffect.EQUIPMENT_TIME / 2)) {
            GalgameEffect.grant(player, GalgameEffect.EQUIPMENT_TIME, 0);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || event.getNewDamage() <= 0) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        LivingEntity user;
        if (direct instanceof Projectile projectile) {
            user = GalgameProjectiles.markedShooter(level, projectile);
        } else if (direct instanceof LivingEntity attacker && GalgameEffect.isDirectMelee(event.getSource())
            && DreamEquipment.qualifiesAsGalgameWeapon(attacker.getMainHandItem())) {
            user = attacker;
        } else {
            return;
        }
        if (user != null && user.isAlive() && !user.isSpectator() && user != event.getEntity()) {
            GalgameEffect.grant(user, GalgameEffect.EQUIPMENT_TIME, 0);
        }
    }
}
