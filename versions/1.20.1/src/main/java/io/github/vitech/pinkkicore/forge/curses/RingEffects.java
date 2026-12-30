package io.github.vitech.pinkkicore.forge.curses;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.Foods;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class RingEffects {
    private static final String NEXT_APPLE = "pinkkicore:wu_apple_ready";
    private static final String ACTIVE = "pinkkicore:wu_active";
    private static final String BURN_END = "pinkkicore:wu_burn_end";
    private static final String PRIOR_FIRE = "pinkkicore:wu_prior_fire";
    private RingEffects() {}

    static void darkness(ServerPlayer player) {
        strip(player, MobEffects.DARKNESS);
        grant(player, new MobEffectInstance(MobEffects.DARKNESS, 100));
    }

    static void ignite(ServerPlayer player) {
        var data = player.getPersistentData();
        long now = player.level().getGameTime();
        int previous = player.getRemainingFireTicks();
        player.setSecondsOnFire(5);
        if (player.getRemainingFireTicks() <= previous) return;
        if (previous <= 0 || Math.abs(data.getLong(BURN_END) - now - previous) > 1)
            data.putLong(PRIOR_FIRE, now + Math.max(0, previous));
        data.putLong(BURN_END, now + player.getRemainingFireTicks());
    }

    private static void endBurn(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.contains(BURN_END)) return;
        long now = player.level().getGameTime();
        // Fire has no owner in vanilla. Only shorten our own countdown, never a later or longer fire.
        if (player.getRemainingFireTicks() > 0 && Math.abs(data.getLong(BURN_END) - now - player.getRemainingFireTicks()) <= 1)
            player.setRemainingFireTicks((int)Math.max(0, data.getLong(PRIOR_FIRE) - now));
        data.remove(BURN_END);
        data.remove(PRIOR_FIRE);
    }

    @SubscribeEvent public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.isAlive())
            tick(player);
    }

    static void tick(ServerPlayer player) {
        if (!CurseProgress.wearing(player)) {
            if (player.getPersistentData().getBoolean(ACTIVE)) remove(player);
            return;
        }
        player.getPersistentData().putBoolean(ACTIVE, true);
        int flags = CurseProgress.flags(player);
        if (Curse.ANGER.lifted(flags)) endBurn(player);
        if (Curse.TERROR.lifted(flags)) strip(player, MobEffects.DARKNESS);
        if (Curse.MALICE.lifted(flags)) sustain(player, MobEffects.HERO_OF_THE_VILLAGE, 2);
        if (Curse.TERROR.lifted(flags) && CurseProgress.nightEnabled(flags)) sustain(player, MobEffects.NIGHT_VISION, 0);
        else strip(player, MobEffects.NIGHT_VISION);

        if (Curse.DESPAIR.lifted(flags) && player.getHealth() < player.getMaxHealth() * .5f) {
            var saved = CurseProgress.saved(player);
            long now = player.level().getGameTime();
            if (now < saved.getLong(NEXT_APPLE)) return;
            saved.putLong(NEXT_APPLE, now + 400);
            for (var pair : Foods.ENCHANTED_GOLDEN_APPLE.getEffects()) {
                var effect = new MobEffectInstance(pair.getFirst());
                strip(player, effect.getEffect());
                grant(player, effect);
            }
        }
    }

    private static void sustain(ServerPlayer player, MobEffect type, int amplifier) {
        var existing = player.getEffect(type);
        if (existing == null || existing.getAmplifier() < amplifier
            || existing.getAmplifier() == amplifier && !existing.isInfiniteDuration())
            grant(player, new MobEffectInstance(type, MobEffectInstance.INFINITE_DURATION, amplifier, true, false, true));
    }

    private static void grant(ServerPlayer player, MobEffectInstance reward) {
        var current = player.getEffect(reward.getEffect());
        ((RingLayer) reward).pinkkicore$setRing(true);
        if (current != null && (current.getAmplifier() > reward.getAmplifier()
            || current.getAmplifier() == reward.getAmplifier() &&
                (current.isInfiniteDuration() || !reward.isInfiniteDuration() && current.getDuration() >= reward.getDuration()))) {
            // Let vanilla put a longer, weaker apple reward underneath a short external buff.
            current.update(reward);
            return;
        }
        reward.hiddenEffect = current;
        player.forceAddEffect(reward, player);
    }

    private static MobEffectInstance withoutRing(MobEffectInstance layer) {
        if (layer == null) return null;
        layer.hiddenEffect = withoutRing(layer.hiddenEffect);
        return RingLayer.owned(layer) || layer.getDuration() == 0 ? layer.hiddenEffect : layer;
    }

    private static void strip(ServerPlayer player, MobEffect type) {
        var current = player.getEffect(type);
        if (current == null) return;
        var restored = withoutRing(current);
        if (current != restored && player.removeEffect(type) && restored != null)
            player.forceAddEffect(restored, player);
    }

    public static void remove(ServerPlayer player) {
        endBurn(player);
        strip(player, MobEffects.DARKNESS);
        strip(player, MobEffects.HERO_OF_THE_VILLAGE);
        strip(player, MobEffects.NIGHT_VISION);
        for (var pair : Foods.ENCHANTED_GOLDEN_APPLE.getEffects()) strip(player, pair.getFirst().getEffect());
        Anger.clear(player);
        player.getPersistentData().remove(ACTIVE);
    }
}
