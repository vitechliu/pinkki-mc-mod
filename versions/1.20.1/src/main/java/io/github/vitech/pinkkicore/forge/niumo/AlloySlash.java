package io.github.vitech.pinkkicore.forge.niumo;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate;
import io.github.vitech.pinkkicore.forge.item.NiumatoItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class AlloySlash {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
        new ResourceLocation(ModInfo.ID, "niumo_flurry"));
    private static final AttributeModifier SLOW = new AttributeModifier(
        UUID.fromString("40df6db8-33bc-44fc-a4a5-a5b4dd2d2cb1"), "Niumo charge", -0.6,
        AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final Map<Player, Set<LivingEntity>> CHARGING = new HashMap<>();
    private static final List<AlloySlash> ACTIVE = new ArrayList<>();
    private static LivingEntity striking;
    private static final int PULSES = 20;
    private static final String SWING = "PinkkiNiumoSwing";
    private final Sector sector;
    private final UUID swing = UUID.randomUUID();
    private ItemStack blade;
    private final InteractionHand hand;
    private final Set<UUID> afflicted = new HashSet<>();
    private int age;
    private double dealt;
    private int paid;

    private record Sector(ServerLevel level, Player owner, Vec3 origin, Vec3 forward, DamageSource source) {
        static Sector capture(ServerLevel level, Player owner) {
            var origin = owner.getEyePosition();
            var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE);
            return new Sector(level, owner, origin, Vec3.directionFromRotation(0, owner.getYRot()),
                new SlashDamage(type, owner, origin));
        }

        List<LivingEntity> targets() {
            return level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(8), this::contains);
        }

        private boolean contains(LivingEntity target) {
            if (target == owner || !target.isAlive() || target.isSpectator() || !target.isAttackable()
                || target.isInvulnerableTo(source) || target instanceof Player p && (p.isCreative() || !owner.canHarmPlayer(p)))
                return false;
            var delta = target.position().subtract(origin);
            if (delta.horizontalDistanceSqr() > 64 || forward.dot(delta) < delta.horizontalDistance() * 0.5) return false;
            var box = target.getBoundingBox();
            var aim = new Vec3(target.getX(), Math.max(box.minY, Math.min(origin.y, box.maxY)), target.getZ());
            return origin.distanceToSqr(aim) <= 64 && level.clip(new ClipContext(origin, aim,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS;
        }

        // A single directional particle packet per frame. The client builds the complete arc.
        void draw(int frame) {
            level.sendParticles(NiumoCreate.ARC.get(), origin.x, origin.y, origin.z, 0,
                forward.x, frame, forward.z, 1);
        }
    }

    public static void charge(ServerLevel level, Player player, int remaining) {
        var sector = Sector.capture(level, player);
        var current = new HashSet<>(sector.targets());
        var old = CHARGING.put(player, current);
        if (old != null) for (var target : old) if (!current.contains(target)) clearSlow(target);
        for (var target : current) {
            var speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && !speed.hasModifier(SLOW)) speed.addTransientModifier(SLOW);
        }
        if (remaining % 4 == 0) sector.draw(-remaining);
    }

    private static void clearSlow(LivingEntity target) {
        if (CHARGING.values().stream().anyMatch(set -> set.contains(target))) return;
        var speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SLOW);
    }

    public static void cancel(Player player) {
        var old = CHARGING.remove(player);
        if (old != null) old.forEach(AlloySlash::clearSlow);
    }

    public static void release(ServerLevel level, Player player, ItemStack blade) {
        cancel(player);
        ACTIVE.add(new AlloySlash(Sector.capture(level, player), blade, player.getUsedItemHand()));
    }

    private AlloySlash(Sector sector, ItemStack blade, InteractionHand hand) {
        this.sector = sector;
        this.blade = blade;
        blade.getOrCreateTag().putUUID(SWING, swing);
        this.hand = hand;
    }

    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Player player) cancel(player);
    }

    @SubscribeEvent public static void unload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (var slash : List.copyOf(ACTIVE)) if (slash.sector.level == level) slash.finish();
        for (var owner : List.copyOf(CHARGING.keySet())) if (owner.level() == level) cancel(owner);
    }

    @SubscribeEvent public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        for (var slash : List.copyOf(ACTIVE)) {
            if (slash.sector.level != level) continue;
            if (++slash.age % 2 == 0) slash.pulse();
            if (slash.age >= 2 * PULSES) slash.finish();
        }
    }

    private boolean marked(ItemStack stack) {
        var tag = stack.getTag();
        return !stack.isEmpty() && tag != null && tag.hasUUID(SWING) && swing.equals(tag.getUUID(SWING));
    }

    // Number-key swaps often keep the object, but inventory clicks and tossing can split/copy it.
    private ItemStack resolveBlade() {
        var owner = sector.owner;
        var inventory = owner.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (marked(stack)) return stack;
        }
        if (marked(owner.containerMenu.getCarried())) return owner.containerMenu.getCarried();
        for (var slot : owner.containerMenu.slots) if (marked(slot.getItem())) return slot.getItem();
        if (!marked(blade)) {
            for (var item : sector.level.getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(12)))
                if (marked(item.getItem())) return item.getItem();
        }
        return blade;
    }

    private void finish() {
        ACTIVE.remove(this);
        var original = resolveBlade();
        if (marked(original)) original.removeTagKey(SWING);
    }

    private void pulse() {
        NiumoSounds.play(sector.level, sector.origin, SoundSource.PLAYERS);
        sector.draw(age / 2);
        for (var target : sector.targets()) {
            float health = target.getHealth();
            float absorption = target.getAbsorptionAmount();
            int cooldown = target.invulnerableTime;
            float last = target.lastHurt;
            try {
                striking = target;
                float amount = target.getMaxHealth() * 0.03F;
                // Vanilla routes a direct hit through the reduced body multiplier. Use the
                // full-damage part once per dragon, still respecting its phase and hurt hooks.
                boolean hit = target instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon
                    ? dragon.hurt(dragon.head, sector.source, amount) : target.hurt(sector.source, amount);
                if (!hit) continue;
            } finally {
                striking = null;
                target.invulnerableTime = cooldown;
                target.lastHurt = last;
            }
            double damage = Math.max(0, health - target.getHealth()) + Math.max(0, absorption - target.getAbsorptionAmount());
            if (damage <= 0) continue;
            dealt += damage;
            if (afflicted.add(target.getUUID())) LingeringNiumo.hit(target);
        }
        // Charge the original stack incrementally, rounding the running total only once.
        int cost = (int) Math.ceil(dealt - 1e-4);
        if (cost > paid) {
            blade = resolveBlade();
            if (marked(blade)) {
                NiumatoItem.spendDurability(blade, sector.owner, hand, cost - paid);
                paid = cost;
            }
        }
    }

    @SubscribeEvent public static void knockback(LivingKnockBackEvent event) {
        // The flurry must not push its own stationary targets out of the sector.
        if (event.getEntity() == striking) event.setCanceled(true);
    }
}
