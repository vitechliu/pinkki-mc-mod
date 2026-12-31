package io.github.vitech.pinkkicore.forge.curses;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.niumo.NiumoCombat;
import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

/** Server thread only. Charges are transient, independent of the weapon or projectile at launch. */
public final class Anger {
    private static final TagKey<DamageType> PERCENT = TagKey.create(Registries.DAMAGE_TYPE,
        new ResourceLocation(ModInfo.ID, "percentage_health"));
    private static final Map<ServerPlayer, Charge> CHARGES = new WeakHashMap<>();
    private static final class Charge {
        int stacks;
        long expires;
        Object swing;
        WeakReference<Object> spentOn = new WeakReference<>(null);
        long spentAt;
        float bonus;
        final Set<Integer> victims = new HashSet<>();
    }
    private Anger() {}

    static void clear(ServerPlayer player) { CHARGES.remove(player); }

    public static void swing(Player player, boolean start) {
        if (player instanceof ServerPlayer server) {
            var state = CHARGES.get(server);
            if (state != null) state.swing = start ? new Object() : null;
        }
    }

    private static boolean attack(DamageSource source) {
        return !(source.getDirectEntity() instanceof AreaEffectCloud)
            && !source.is(DamageTypes.ON_FIRE) && !source.is(DamageTypes.IN_FIRE)
            && !source.is(DamageTypes.LAVA) && !source.is(DamageTypes.HOT_FLOOR)
            && !source.is(DamageTypes.FALL) && !source.is(DamageTypes.DROWN)
            && !source.is(DamageTypes.STARVE) && !source.is(DamageTypes.FREEZE)
            && !source.is(DamageTypes.WITHER) && !source.is(DamageTypes.THORNS)
            && !source.is(DamageTypes.GENERIC_KILL);
    }

    /** Called once after Forge has resolved armor, absorption, cancellation and other damage modifiers. */
    public static float damage(LivingEntity victim, DamageSource source, float amount) {
        if (!(amount > 0) || !(victim.level() instanceof ServerLevel level) || !attack(source)) return amount;
        var attacker = NiumoCombat.attacker(level, source);
        if (attacker == null || attacker == victim) return amount;
        long now = level.getGameTime();
        if (victim instanceof ServerPlayer player && (attacker instanceof Player || attacker instanceof Enemy
                || attacker.getType().getCategory() == MobCategory.MONSTER) && CurseProgress.wearing(player)) {
            int flags = CurseProgress.flags(player);
            if (!Curse.TERROR.lifted(flags) && player.getRandom().nextFloat() < .1f)
                RingEffects.darkness(player);
            if (!Curse.ANGER.lifted(flags)) {
                if (player.getRandom().nextBoolean()) RingEffects.ignite(player);
            } else {
                var charge = CHARGES.computeIfAbsent(player, ignored -> new Charge());
                charge.stacks = now >= charge.expires ? 1 : Math.min(5, charge.stacks + 1);
                charge.expires = now + 100;
            }
        }
        if (!(attacker instanceof ServerPlayer player) || source.is(PERCENT)) return amount;
        // Both the normal health path and Zone's independent pool pass here exactly once.
        if (!(victim instanceof Player)) amount = Parasol.amplify(player, source, amount);
        var charge = CHARGES.get(player);
        if (charge == null || !CurseProgress.rewarded(player, Curse.ANGER)) return amount;
        // Vanilla creates fresh playerAttack sources per swept target. Piercing and explosions have
        // their own identities. A second hit on one victim never reuses this attack's bonus.
        Object attack = source.getDirectEntity() instanceof Projectile shot ? shot
            : charge.swing != null && source.is(DamageTypes.PLAYER_ATTACK) ? charge.swing : source;
        if (now != charge.spentAt || charge.spentOn.get() != attack) {
            if (now >= charge.expires || charge.stacks == 0) return amount;
            charge.bonus = charge.stacks * .1f;
            charge.stacks = 0;
            charge.spentOn = new WeakReference<>(attack);
            charge.spentAt = now;
            charge.victims.clear();
        }
        return charge.victims.add(victim.getId()) ? amount * (1 + charge.bonus) : amount;
    }
}
