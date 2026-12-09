package io.github.vitech.pinkkicore.forge.silence;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.forge.entity.GuabaDragonVariant;
import io.github.vitech.pinkkicore.forge.entity.PetGuabaDragonEntity;
import io.github.vitech.pinkkicore.forge.entity.SilenceMoGan;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class SilenceField {
    public static final int EDGE = 15;
    public static final int MUTED = 5;

    private SilenceField() {}

    private static boolean isSource(Entity entity) {
        return entity.isAlive() && (entity instanceof SilenceMoGan ||
            entity instanceof PetGuabaDragonEntity pet && pet.getVariant() == GuabaDragonVariant.SILENCE);
    }

    public static double nearestSquared(Entity listener, int radius) {
        double nearest = Double.POSITIVE_INFINITY;
        for (Entity source : listener.level().getEntities(listener, listener.getBoundingBox().inflate(radius), SilenceField::isSource)) {
            nearest = Math.min(nearest, listener.distanceToSqr(source));
        }
        return nearest;
    }

    public static float volume(Entity listener) {
        double distance = Math.sqrt(nearestSquared(listener, EDGE));
        return (float) Mth.clamp((distance - MUTED) / (EDGE - MUTED), 0, 1);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player &&
                nearestSquared(player, EDGE) < EDGE * EDGE) {
            PinkkiTriggers.ENTERED_SILENCE.trigger(player);
        }
    }
}
