package io.github.vitech.pinkkicore.forge.zone;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.compat.curios.CuriosIntegration;
import io.github.vitech.pinkkicore.forge.dream.DreamEquipment;
import io.github.vitech.pinkkicore.forge.entity.MobFactions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class ZoneCombat {
    private static final UUID HEALTH = UUID.fromString("2b96fed6-65c1-4972-bf02-3302ceee1701");
    private static final UUID ATTACK = UUID.fromString("9fef184a-f0e2-4c95-b27f-b34b173efa33");
    private static final String SHOT = "pinkkicore.zone_shooter";
    public static void recordShot(Projectile p, LivingEntity owner) {
        p.getPersistentData().putUUID(SHOT, owner.getUUID());
    }
    public static boolean wearing(LivingEntity living, Item item) {
        return ModList.get().isLoaded("curios") && CuriosIntegration.wearingPinkki(living, item);
    }
    public static boolean protectedFromTargeting(LivingEntity target) {
        return target instanceof net.minecraft.world.entity.player.Player && wearing(target, Zone.OWNER.get());
    }
    @SubscribeEvent
    public static void choose(LivingChangeTargetEvent e) {
        if (e.getNewTarget() instanceof net.minecraft.world.entity.player.Player p && e.getEntity() instanceof Mob m
            && MobFactions.isPinkkiCoreMob(m) && wearing(p, Zone.OWNER.get()))
            e.setNewTarget(null);
    }
    @SubscribeEvent
    public static void track(LivingEvent.LivingTickEvent e) {
        if (e.getEntity().level().isClientSide || !(e.getEntity() instanceof Mob m))
            return;
        if (m.getTarget() instanceof net.minecraft.world.entity.player.Player p && MobFactions.isPinkkiCoreMob(m)
            && wearing(p, Zone.OWNER.get()))
            m.setTarget(null);
    }
    private static void attribute(
        AttributeInstance attribute, UUID id, String name, double value, AttributeModifier.Operation op) {
        if (attribute == null)
            return;
        if (value == 0) {
            if (attribute.getModifier(id) != null)
                attribute.removeModifier(id);
        } else if (attribute.getModifier(id) == null)
            attribute.addTransientModifier(new AttributeModifier(id, name, value, op));
    }
    @SubscribeEvent
    public static void equipment(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.START || !(e.player instanceof ServerPlayer p))
            return;
        attribute(p.getAttribute(Attributes.MAX_HEALTH), HEALTH, "zone.vip_health", wearing(p, Zone.VIP.get()) ? 10 : 0,
            AttributeModifier.Operation.ADDITION);
        attribute(p.getAttribute(Attributes.ATTACK_DAMAGE), ATTACK, "zone.admin_attack",
            wearing(p, Zone.ADMIN.get()) ? 0.2 : 0, AttributeModifier.Operation.MULTIPLY_TOTAL);
        if (p.getHealth() > p.getMaxHealth())
            p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (e.getSource().getEntity() instanceof Mob m && MobFactions.isPinkkiCoreMob(m)
            && wearing(e.getEntity(), Zone.VIP.get()))
            e.setAmount(e.getAmount() * 0.5f);
        if (e.getEntity() instanceof Mob m && MobFactions.isPinkkiCoreMob(m)
            && e.getSource().getEntity() instanceof LivingEntity a && wearing(a, Zone.ADMIN.get()))
            e.setAmount(e.getAmount() * 1.2f);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent e) {
        var victim = e.getEntity();
        if (victim.level().isClientSide || e.getAmount() <= 0)
            return;
        var source = e.getSource();
        LivingEntity attacker = source.getEntity() instanceof LivingEntity a ? a : null;
        boolean offensive = false;
        if (source.getDirectEntity() instanceof Projectile shot && shot.getPersistentData().hasUUID(SHOT)) {
            var owner = shot.getPersistentData().getUUID(SHOT);
            if (attacker == null && victim.level() instanceof net.minecraft.server.level.ServerLevel level
                && level.getEntity(owner) instanceof LivingEntity a)
                attacker = a;
            offensive = attacker == null || owner.equals(attacker.getUUID());
        } else if (attacker != null && source.getDirectEntity() == attacker
            && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)))
            offensive = DreamEquipment.zoneWeapon(attacker.getMainHandItem());
        if (victim instanceof ZoneBoss boss) {
            float amount = e.getAmount();
            e.setAmount(0);
            if (!boss.damagePool(source, amount)) return;
        }
        if (offensive && victim != attacker)
            victim.addEffect(new MobEffectInstance(Zone.TRANCE.get(), 200), attacker);
        if (attacker != null && attacker != victim && DreamEquipment.zoneArmor(victim))
            attacker.addEffect(new MobEffectInstance(Zone.TRANCE.get(), 200), victim);
    }
    private ZoneCombat() {}
}
