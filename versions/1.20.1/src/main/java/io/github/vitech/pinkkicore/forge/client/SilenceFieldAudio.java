package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.silence.SilenceField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class SilenceFieldAudio {
    private static SoundEngine engine;
    private static boolean attenuated;

    private SilenceFieldAudio() {}

    static void onEngineLoad(SoundEngine loaded) {
        engine = loaded;
        attenuated = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || engine == null) return;
        Minecraft game = Minecraft.getInstance();
        float factor = game.player == null ? 1 : SilenceField.volume(game.player);
        if (attenuated || factor < 1) {
            // Adjust the live listener. SoundManager's master slider also stops all tracks at zero.
            engine.updateCategoryVolume(SoundSource.MASTER, game.options.getSoundSourceVolume(SoundSource.MASTER) * factor);
        }
        attenuated = factor < 1;
    }
}
