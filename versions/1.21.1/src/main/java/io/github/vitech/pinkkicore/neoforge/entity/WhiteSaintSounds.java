package io.github.vitech.pinkkicore.neoforge.entity;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

final class WhiteSaintSounds {
    private static final DeferredRegister<SoundEvent> EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, ModInfo.ID);
    static final Supplier<SoundEvent> LOCK = cue("lock");
    static final Supplier<SoundEvent> TRANSFORM = cue("transform");
    static final Supplier<SoundEvent> PULSE = cue("pulse");
    static final Supplier<SoundEvent> CURSE = cue("curse");
    static final Supplier<SoundEvent> LAUNCH = cue("launch");
    static final Supplier<SoundEvent> BURST = cue("burst");
    static final Supplier<SoundEvent> CONTACT = cue("contact");
    static final Supplier<SoundEvent> HOVER = cue("hover");
    static final Supplier<SoundEvent> RUSH = cue("rush");
    static final Supplier<SoundEvent> FRENZY = cue("frenzy");

    private WhiteSaintSounds() {}

    private static Supplier<SoundEvent> cue(String name) {
        String path = "white_saint." + name;
        return EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModInfo.ID, path)));
    }

    static void register(IEventBus bus) { EVENTS.register(bus); }

    static void play(Entity source, Vec3 origin, Supplier<SoundEvent> cue, float volume, float pitch) {
        if (!source.isSilent()) {
            source.level().playSound(null, origin.x, origin.y, origin.z, cue.get(), SoundSource.HOSTILE, volume, pitch);
        }
    }
}
