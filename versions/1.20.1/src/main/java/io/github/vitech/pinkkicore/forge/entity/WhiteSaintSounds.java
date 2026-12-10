package io.github.vitech.pinkkicore.forge.entity;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

final class WhiteSaintSounds {
    private static final DeferredRegister<SoundEvent> EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ModInfo.ID);
    static final RegistryObject<SoundEvent> LOCK = cue("lock");
    static final RegistryObject<SoundEvent> TRANSFORM = cue("transform");
    static final RegistryObject<SoundEvent> PULSE = cue("pulse");
    static final RegistryObject<SoundEvent> CURSE = cue("curse");
    static final RegistryObject<SoundEvent> LAUNCH = cue("launch");
    static final RegistryObject<SoundEvent> BURST = cue("burst");
    static final RegistryObject<SoundEvent> CONTACT = cue("contact");
    static final RegistryObject<SoundEvent> HOVER = cue("hover");
    static final RegistryObject<SoundEvent> RUSH = cue("rush");
    static final RegistryObject<SoundEvent> FRENZY = cue("frenzy");

    private WhiteSaintSounds() {}

    private static RegistryObject<SoundEvent> cue(String name) {
        String path = "white_saint." + name;
        return EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ModInfo.ID, path)));
    }

    static void register(IEventBus bus) { EVENTS.register(bus); }

    static void play(Entity source, Vec3 origin, RegistryObject<SoundEvent> cue, float volume, float pitch) {
        if (!source.isSilent()) {
            source.level().playSound(null, origin.x, origin.y, origin.z, cue.get(), SoundSource.HOSTILE, volume, pitch);
        }
    }
}
