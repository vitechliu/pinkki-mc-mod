package io.github.vitech.pinkkicore.neoforge.silence;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.neoforge.entity.GuabaDragonVariant;
import io.github.vitech.pinkkicore.neoforge.entity.PetGuabaDragonEntity;
import io.github.vitech.pinkkicore.neoforge.entity.SilenceMoGan;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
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
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player &&
                nearestSquared(player, EDGE) < EDGE * EDGE) {
            PinkkiTriggers.ENTERED_SILENCE.trigger(player);
        }
    }
}
