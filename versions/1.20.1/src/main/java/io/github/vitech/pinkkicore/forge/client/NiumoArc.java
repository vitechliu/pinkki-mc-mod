package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Reconstruct the telegraph and individual cuts locally, independent of the victim count. */
@Mod.EventBusSubscriber(modid = ModInfo.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NiumoArc {
    private static final DustParticleOptions EMBER = dust(0x930e24, 0.78F);
    private static final DustParticleOptions EDGE = dust(0xff2535, 1.05F);
    private static final DustParticleOptions FLASH = dust(0xffc095, 1.18F);

    private static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(Vec3.fromRGB24(rgb).toVector3f(), size);
    }

    @SubscribeEvent public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpecial(NiumoCreate.ARC.get(), (type, level, x, y, z, dx, frame, dz) -> {
            draw(level, new Vec3(x, y, z), new Vec3(dx, 0, dz), (int)frame);
            return null;
        });
    }

    private static void draw(ClientLevel level, Vec3 eye, Vec3 forward, int frame) {
        var side = new Vec3(-forward.z, 0, forward.x);
        if (frame < 0) {
            var grip = eye.add(forward.scale(0.72)).add(0, -0.38, 0);
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4 + frame * 0.11;
                var offset = side.scale(Math.cos(angle)).add(0, Math.sin(angle), 0);
                var pos = grip.add(offset);
                level.addParticle(EMBER, pos.x, pos.y, pos.z, -offset.x, -offset.y, -offset.z);
            }
            for (int i = -10; i <= 10; i++) {
                var ray = forward.yRot((float)(i * Math.PI / 30));
                point(level, eye.add(ray.scale(8)).add(0, -1.45, 0), EDGE);
                if (Math.abs(i) == 10) for (int r = 2; r < 8; r++) point(level, eye.add(ray.scale(r)).add(0, -1.45, 0), EMBER);
            }
            if (frame >= -12) {
                var face = eye.add(forward.scale(2.4)).add(0, 0.55, 0);
                for (int sign : new int[]{-1, 1}) {
                    for (int i = 0; i < 5; i++) point(level, face.add(side.scale(sign * (0.18 + i * 0.065))).add(0, i * 0.028, 0), EDGE);
                    for (int i = 0; i < 9; i++) point(level, face.add(side.scale(sign * (0.52 + i * 0.075))).add(0, 0.28 + i*i*0.012, 0), EMBER);
                }
            }
            return;
        }
        boolean finish = frame == 20;
        int steps = finish ? 64 : 32;
        double radius = finish ? 7.8 : 3.4 + (frame * 7 % 11) * 0.39;
        for (int i = 0; i <= steps; i++) {
            double t = 2.0 * i / steps - 1;
            var ray = forward.yRot((float)(t * Math.PI / 3));
            double rise = finish ? 0.25 * t * t : t * (frame % 2 == 0 ? 1.25 : -1.25);
            var pos = eye.add(ray.scale(radius)).add(0, rise - 0.55, 0);
            point(level, pos, finish ? FLASH : EDGE);
            if (finish || i % 2 == 0) point(level, pos.subtract(ray.scale(0.22)), finish ? EDGE : EMBER);
        }
    }

    private static void point(ClientLevel level, Vec3 pos, DustParticleOptions dust) {
        level.addParticle(dust, pos.x, pos.y, pos.z, 0, 0, 0);
    }
}
