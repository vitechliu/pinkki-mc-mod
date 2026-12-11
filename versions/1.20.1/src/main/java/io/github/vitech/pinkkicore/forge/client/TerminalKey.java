package io.github.vitech.pinkkicore.forge.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.garrison.GarrisonContent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class TerminalKey {
    static final KeyMapping OPEN = new KeyMapping("key.pinkkicore.garrison_terminal",
        InputConstants.UNKNOWN.getValue(), "key.categories.inventory");

    private TerminalKey() {}

    @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var client = Minecraft.getInstance();
        while (OPEN.consumeClick()) {
            if (client.screen == null && client.player != null) GarrisonContent.requestOpen();
        }
    }
}
