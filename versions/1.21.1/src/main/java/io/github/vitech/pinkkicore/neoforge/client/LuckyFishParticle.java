package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.lucky.GuabaLuckyBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LuckyFishParticle extends TextureSheetParticle {
    private static final int[] COLORS = {0x53ddd1, 0xff7286, 0xffcf55, 0x9cd659};

    private LuckyFishParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        xd = dx;
        yd = dy;
        zd = dz;
        gravity = 0.5F;
        friction = 0.98F;
        hasPhysics = false;
        lifetime = 12;
        quadSize = 0.19F;
        pickSprite(sprites);
    }

    @SubscribeEvent public static void providers(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GuabaLuckyBlock.FISH.get(), sprites ->
            (type, level, x, y, z, dx, dy, dz) -> new LuckyFishParticle(level, x, y, z, dx, dy, dz, sprites));
    }

    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override public void tick() {
        super.tick();
        if (isAlive()) return;
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8;
            var dust = new DustParticleOptions(Vec3.fromRGB24(COLORS[i % COLORS.length]).toVector3f(), 0.9F);
            level.addParticle(dust, x + 0.45 * Math.cos(angle), y, z + 0.45 * Math.sin(angle), 0, 0.02, 0);
        }
        level.playLocalSound(x, y, z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.25F, 1.4F, false);
    }
}
