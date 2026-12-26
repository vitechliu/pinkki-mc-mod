package io.github.vitech.pinkkicore.neoforge.advancement;

import net.minecraft.core.registries.Registries;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.item.AccessoryItem;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class PinkkiTriggers {
    private static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> TYPES =
        net.neoforged.neoforge.registries.DeferredRegister.create(Registries.TRIGGER_TYPE, ModInfo.ID);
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
        var trigger = new PlayerTrigger();
        TYPES.register(name, () -> trigger);
        return trigger;
    }

    public static void register(net.neoforged.bus.api.IEventBus bus) { TYPES.register(bus); }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().getItem() instanceof AccessoryItem) {
            CRAFTED_ACCESSORY.trigger(player);
        }
    }
}
