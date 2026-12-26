package io.github.vitech.pinkkicore.neoforge.niumo;

import net.minecraft.core.registries.Registries;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = ModInfo.ID)
public final class NiumoSounds {
    public static final ResourceLocation RANDOM_ID = ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "niumo_random");

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ModInfo.ID);
    private static final Supplier<SoundEvent> RANDOM = SOUNDS.register(RANDOM_ID.getPath(),
        () -> SoundEvent.createVariableRangeEvent(RANDOM_ID));

    private NiumoSounds() {}

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }

    public static void play(ServerLevel level, Vec3 position, SoundSource source) {
        level.playSound(null, position.x, position.y, position.z, RANDOM.get(), source, 1.0F, 1.0F);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPotionThrown(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)
            || !(event.getEntity() instanceof ThrownPotion potion) || !(potion.getOwner() instanceof Player)) return;
        var item = potion.getItem();
        if (item.is(Items.SPLASH_POTION) && item.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(GuabaPotions.NIUMO_SPLASH::equals).isPresent()) {
            play(level, potion.position(), SoundSource.PLAYERS);
        }
    }
}
