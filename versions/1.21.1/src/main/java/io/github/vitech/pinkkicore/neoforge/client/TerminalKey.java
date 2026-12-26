package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.garrison.GarrisonContent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class TerminalKey {
    static final KeyMapping OPEN = new KeyMapping("key.pinkkicore.garrison_terminal",
        InputConstants.UNKNOWN.getValue(), "key.categories.inventory");

    private TerminalKey() {}

    @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event) {

        var client = Minecraft.getInstance();
        while (OPEN.consumeClick()) {
            if (client.screen == null && client.player != null) GarrisonContent.requestOpen();
        }
    }
}
