package io.github.vitech.pinkkicore.forge.niumo;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class LingeringNiumo extends MobEffect {
    public LingeringNiumo() { super(MobEffectCategory.HARMFUL, 0x992322); }

    public static void hit(LivingEntity target) {
        if (target.level().isClientSide || NiumoEffect.immune(target)) return;
        NiumoEffect.apply(target);
        if (target.isAlive()) target.addEffect(new MobEffectInstance(GuabaPotions.LINGERING_NIUMO.get(), 60));
    }

    // Forge fires this before effects tick. Never mutate the effect map inside its iterator.
    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent event) {
        var target = event.getEntity();
        if (target.level().isClientSide) return;
        var effect = target.getEffect(GuabaPotions.LINGERING_NIUMO.get());
        if (effect == null) return;
        if (effect.getDuration() % 20 != 1) return;
        if (NiumoEffect.immune(target)) target.removeEffect(effect.getEffect());
        else NiumoEffect.apply(target);
    }
}
