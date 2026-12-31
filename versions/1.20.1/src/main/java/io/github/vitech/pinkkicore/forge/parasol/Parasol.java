package io.github.vitech.pinkkicore.forge.parasol;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.compat.curios.ParasolSlot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class Parasol {
    private static final String READY = "pinkkicore:rikka_ready";
    private static final String PROTECTED = "pinkkicore:rikka_protected";

    private Parasol() {}

    public static ItemStack equipped(Player player) {
        return ModList.get().isLoaded("curios") ? ParasolSlot.equipped(player) : ItemStack.EMPTY;
    }

    public static int tier(Player player) {
        return equipped(player).getItem() instanceof ParasolItem item ? item.tier : 0;
    }

    public static ItemStack flightStack(Player player, ItemStack chest) {
        var stack = equipped(player);
        return stack.getItem() instanceof ParasolItem item && item.tier >= 2 && !player.getAbilities().flying
            && !player.isSpectator() && !player.isPassenger() && player.isAlive() ? stack : chest;
    }

    public static boolean floating(Player player) {
        return ParasolState.of(player).holdingJump && player.isAlive() && !player.onGround()
            && !player.isFallFlying() && !player.getAbilities().flying && !player.isSpectator()
            && !player.isPassenger() && !player.isInWaterOrBubble() && !player.isInLava()
            && !player.onClimbable() && !player.hasEffect(MobEffects.LEVITATION) && tier(player) == 1;
    }

    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var player = event.player;
        if (player instanceof ServerPlayer server && ParasolState.of(player).holdingJump
                && (!player.isAlive() || tier(player) != 1)) ParasolNetwork.input(server, false);
        if (!floating(player)) return;
        // Cap only downward speed. Never install/remove an effect or alter the upward jump impulse.
        var speed = player.getDeltaMovement();
        if (speed.y < -.125) player.setDeltaMovement(speed.x, -.125, speed.z);
        player.resetFallDistance();
    }

    public static float amplify(ServerPlayer player, DamageSource source, float amount) {
        var direct = source.getDirectEntity();
        if (direct instanceof LivingEntity living && living != player
            || direct instanceof Projectile shot && shot.getOwner() instanceof LivingEntity owner && owner != player)
            return amount;
        return amount * switch (tier(player)) {
            case 1 -> 1.05f;
            case 2 -> 1.10f;
            case 3 -> 1.20f;
            default -> 1f;
        };
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void protect(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var source = event.getSource();
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.GENERIC_KILL)) return;
        // Independent of invulnerableTime and the bypasses_cooldown tag used by AlloySlash.
        if (player.level().getGameTime() < player.getPersistentData().getLong(PROTECTED)
            || (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.FLY_INTO_WALL)) && tier(player) >= 2)
            event.setCanceled(true);
    }

    public static void bloom(ServerPlayer player) {
        if (!player.isAlive() || tier(player) != 3) return;
        var root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        var saved = root.getCompound(Player.PERSISTED_NBT_TAG);
        long now = player.level().getGameTime();
        if (now < saved.getLong(READY)) return;
        saved.putLong(READY, now + 400);
        root.putLong(PROTECTED, now + 20);
        ParasolState.of(player).grant(player);
        ParasolNetwork.bloom(player);
    }

    static int bloomTicks(ServerPlayer player) {
        var root = player.getPersistentData();
        if (!root.contains(PROTECTED)) return 0;
        // The canopy remains visible ten ticks longer than the damage shield.
        return (int)Math.max(0, Math.min(30, root.getLong(PROTECTED) + 10 - player.level().getGameTime()));
    }

    static void grantBuffs(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 2));
    }
}
