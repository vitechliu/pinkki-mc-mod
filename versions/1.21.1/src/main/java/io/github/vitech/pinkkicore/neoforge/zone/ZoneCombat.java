package io.github.vitech.pinkkicore.neoforge.zone;

import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration;
import io.github.vitech.pinkkicore.neoforge.dream.DreamEquipment;
import io.github.vitech.pinkkicore.neoforge.entity.MobFactions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import java.util.UUID;

@EventBusSubscriber(modid = ModInfo.ID)
public final class ZoneCombat {
    private static final net.minecraft.resources.ResourceLocation HEALTH = net.minecraft.resources.ResourceLocation.parse("pinkkicore:health");
    private static final net.minecraft.resources.ResourceLocation ATTACK = net.minecraft.resources.ResourceLocation.parse("pinkkicore:attack");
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
        if (e.getNewAboutToBeSetTarget() instanceof net.minecraft.world.entity.player.Player p && e.getEntity() instanceof Mob m
            && MobFactions.isPinkkiCoreMob(m) && wearing(p, Zone.OWNER.get()))
            e.setNewAboutToBeSetTarget(null);
    }
    @SubscribeEvent
    public static void track(EntityTickEvent.Post e) {
        if (e.getEntity().level().isClientSide || !(e.getEntity() instanceof Mob m))
            return;
        if (m.getTarget() instanceof net.minecraft.world.entity.player.Player p && MobFactions.isPinkkiCoreMob(m)
            && wearing(p, Zone.OWNER.get()))
            m.setTarget(null);
    }
    private static void attribute(
        AttributeInstance attribute, net.minecraft.resources.ResourceLocation id, String name, double value, AttributeModifier.Operation op) {
        if (attribute == null)
            return;
        if (value == 0) {
            if (attribute.getModifier(id) != null)
                attribute.removeModifier(id);
        } else if (attribute.getModifier(id) == null)
            attribute.addTransientModifier(new AttributeModifier(id, value, op));
    }
    @SubscribeEvent
    public static void equipment(PlayerTickEvent.Pre e) {
        if (!(e.getEntity() instanceof ServerPlayer p))
            return;
        attribute(p.getAttribute(Attributes.MAX_HEALTH), HEALTH, "zone.vip_health", wearing(p, Zone.VIP.get()) ? 10 : 0,
            AttributeModifier.Operation.ADD_VALUE);
        attribute(p.getAttribute(Attributes.ATTACK_DAMAGE), ATTACK, "zone.admin_attack",
            wearing(p, Zone.ADMIN.get()) ? 0.2 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (p.getHealth() > p.getMaxHealth())
            p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent
    public static void hurt(LivingIncomingDamageEvent e) {
        if (e.getSource().getEntity() instanceof Mob m && MobFactions.isPinkkiCoreMob(m)
            && wearing(e.getEntity(), Zone.VIP.get()))
            e.setAmount(e.getAmount() * 0.5f);
        if (e.getEntity() instanceof Mob m && MobFactions.isPinkkiCoreMob(m)
            && e.getSource().getEntity() instanceof LivingEntity a && wearing(a, Zone.ADMIN.get()))
            e.setAmount(e.getAmount() * 1.2f);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent.Pre e) {
        var victim = e.getEntity();
        if (victim.level().isClientSide || e.getNewDamage() <= 0)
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
            float amount = e.getNewDamage();
            e.setNewDamage(0);
            if (!boss.damagePool(source, amount)) return;
        }
        if (offensive && victim != attacker)
            victim.addEffect(new MobEffectInstance(Zone.TRANCE, 200), attacker);
        if (attacker != null && attacker != victim && DreamEquipment.zoneArmor(victim))
            attacker.addEffect(new MobEffectInstance(Zone.TRANCE, 200), victim);
    }
    private ZoneCombat() {}
}
