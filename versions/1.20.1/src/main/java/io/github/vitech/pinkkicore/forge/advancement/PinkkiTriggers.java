package io.github.vitech.pinkkicore.forge.advancement;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.item.AccessoryItem;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class PinkkiTriggers {
    public static final PlayerTrigger RING_DESTROYED = action("ring_destroyed");
    public static final PlayerTrigger PLAYED_ARCADE = action("played_arcade");
    public static final PlayerTrigger SUMMONED_BIG_ZHANG = action("summoned_big_zhang");
    public static final PlayerTrigger SUMMONED_ZONE_OUROBOROS = action("summoned_zone_ouroboros");
    public static final PlayerTrigger HATCHED_DRAGON = action("hatched_dragon");
    public static final PlayerTrigger YUE_TIAN_HAN = action("yue_tian_han");
    public static final PlayerTrigger JIAOCHOU_CAT = action("jiaochou_cat");
    public static final PlayerTrigger ENTERED_SILENCE = action("entered_silence");
    public static final PlayerTrigger THREW_GUABA_ZA_FISH = action("threw_guaba_za_fish");
    private static final PlayerTrigger CRAFTED_ACCESSORY = action("crafted_accessory");

    private PinkkiTriggers() {}

    private static PlayerTrigger action(String name) {
        return new PlayerTrigger(new ResourceLocation(ModInfo.ID, name));
    }

    public static void register() {
        CriteriaTriggers.register(RING_DESTROYED);
        CriteriaTriggers.register(PLAYED_ARCADE);
        CriteriaTriggers.register(SUMMONED_BIG_ZHANG);
        CriteriaTriggers.register(SUMMONED_ZONE_OUROBOROS);
        CriteriaTriggers.register(HATCHED_DRAGON);
        CriteriaTriggers.register(YUE_TIAN_HAN);
        CriteriaTriggers.register(JIAOCHOU_CAT);
        CriteriaTriggers.register(ENTERED_SILENCE);
        CriteriaTriggers.register(THREW_GUABA_ZA_FISH);
        CriteriaTriggers.register(CRAFTED_ACCESSORY);
    }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().getItem() instanceof AccessoryItem) {
            CRAFTED_ACCESSORY.trigger(player);
        }
    }
}
