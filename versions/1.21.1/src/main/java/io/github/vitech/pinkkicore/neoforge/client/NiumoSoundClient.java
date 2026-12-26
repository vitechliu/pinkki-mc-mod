package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.niumo.NiumoSounds;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class NiumoSoundClient {
    private NiumoSoundClient() {}

    @SubscribeEvent
    public static void skipEmptyBank(PlaySoundEvent event) {
        var sound = event.getSound();
        if (sound != null && NiumoSounds.RANDOM_ID.equals(sound.getLocation())) {
            var bank = Minecraft.getInstance().getSoundManager().getSoundEvent(sound.getLocation());
            if (bank == null || bank.getWeight() == 0) event.setSound(null);
        }
    }
}
