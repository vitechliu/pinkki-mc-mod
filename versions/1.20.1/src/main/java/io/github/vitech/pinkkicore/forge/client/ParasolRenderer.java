package io.github.vitech.pinkkicore.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import io.github.vitech.pinkkicore.forge.parasol.ParasolState;
import io.github.vitech.pinkkicore.forge.parasol.ParasolNetwork;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class ParasolRenderer {
    private static final Map<Player, Integer> BLOOMS = new WeakHashMap<>();
    private static final ResourceLocation[] STEM = parts("stem");
    private static final ResourceLocation[] PETAL = parts("petal");

    // The offline viewer and Blockbench exporter read the same tick, scale, yaw, fold, width keys.
    private static final float[][] BLOOM = {
        {0, 0.04f, 0, 41, 0.25f},
        {5, 0.65f, 20, 41, 0.25f},
        {10, 1.13f, 60, -4, 1},
        {13, 1, 85, 0, 1},
        {23, 1, 175, 0, 1},
        {26, 0.9f, 200, 0, 1},
        {30, 0, 230, 0, 1}
    };

    private ParasolRenderer() {}

    private static ResourceLocation[] parts(String part) {
        var ids = new ResourceLocation[3];
        for (int i = 0; i < 3; i++) ids[i] = new ResourceLocation(ModInfo.ID, "parasol/" + part + "_" + (i + 1));
        return ids;
    }

    static void models(ModelEvent.RegisterAdditional event) {
        for (var id : STEM) event.register(id);
        for (var id : PETAL) event.register(id);
    }

    @SubscribeEvent public static void input(MovementInputUpdateEvent event) {
        var player = event.getEntity();
        ParasolNetwork.jump(player, event.getInput().jumping && Parasol.tier(player) == 1);
    }

    static void visual(ParasolNetwork.Visual visual) {
        var client = Minecraft.getInstance();
        if (client.level == null || !(client.level.getEntity(visual.entity()) instanceof Player player)) return;
        if (player != client.player) ParasolState.of(player).holdingJump = visual.held();
        if (visual.bloomTicks() > 0) BLOOMS.put(player, player.tickCount + visual.bloomTicks());
    }

    @SubscribeEvent public static void particles(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.player.level().isClientSide) return;
        var player = event.player;
        var end = BLOOMS.get(player);
        if (end == null) return;
        int age = 30 + player.tickCount - end;
        if (age >= 30 || !player.isAlive()) {
            BLOOMS.remove(player);
            return;
        }
        var camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null || player.distanceToSqr(camera) > 32 * 32) return;
        // Once per tick, never per rendered frame. At most 36 particles per activation.
        int count = age == 10 ? 12 : age == 24 ? 12 : age < 6 ? 2 : 0;
        for (int i = 0; i < count; i++) {
            double angle = (age * .23 + i / (double)count) * Math.PI * 2;
            double x = Math.cos(angle), z = Math.sin(angle);
            double radius = age < 6 ? .74 - age * .09 : .92;
            double speed = age < 6 ? -.06 : age == 10 ? .025 : .07;
            var particle = age == 10 ? ParticleTypes.SOUL_FIRE_FLAME
                : i % 2 == 0 ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.END_ROD;
            player.level().addParticle(particle, player.getX() + radius * x, player.getY() + player.getBbHeight() + .81,
                player.getZ() + radius * z, x * speed, .04, z * speed);
        }
    }

    @SubscribeEvent public static void render(RenderPlayerEvent.Post event) {
        var player = event.getEntity();
        var client = Minecraft.getInstance();
        if (player == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()
                || !player.isAlive() || player.isSpectator() || player.isInvisibleTo(client.player)) return;
        var end = BLOOMS.get(player);
        float time = end == null ? 30 : 30 + player.tickCount - end + event.getPartialTick();
        boolean bloom = time >= 0 && time < 30;
        int tier = player.isFallFlying() ? Parasol.tier(player) : 0;
        boolean glide = tier >= 2;
        if (!bloom && !glide && (!Parasol.floating(player) || player.getY() > player.yo)) return;
        int index = bloom ? 2 : glide ? tier - 1 : 0;
        float scale = 1, yaw = 0, fold = 0, width = 1;
        if (bloom) {
            int next = 1;
            while (time > BLOOM[next][0]) next++;
            float[] a = BLOOM[next - 1], b = BLOOM[next];
            float t = (time - a[0]) / (b[0] - a[0]);
            yaw = Mth.lerp(t, a[2], b[2]);
            if (!glide) {
                scale = Mth.lerp(t, a[1], b[1]);
                fold = Mth.lerp(t, a[3], b[3]);
                width = Mth.lerp(t, a[4], b[4]);
            } else {
                // The glider is already open. Spin and illuminate that one canopy.
                scale = 1 + .12f * Mth.sin(time * Mth.PI / 30);
            }
        }
        if (scale < .01f) return;
        int light = bloom ? LightTexture.FULL_BRIGHT : event.getPackedLight();
        var pose = event.getPoseStack();
        pose.pushPose();
        // Keep the long grip beside the head. Rotate the bloom about its own shaft.
        pose.translate(0, player.getBbHeight() + 1.13, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-player.yBodyRot));
        pose.mulPose(Axis.ZP.rotationDegrees(-18));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.scale(scale, scale, scale);
        pose.translate(0, -.75, 0);
        draw(event, pose, STEM[index], light);
        for (int i = 0; i < 6; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(60 * i));
            pose.translate(0, .75, 0);
            pose.mulPose(Axis.XP.rotationDegrees(fold));
            pose.scale(width, 1, 1);
            // Stagger alternating panels slightly so overlapping edges never share a plane.
            pose.translate(0, -.75 + (i % 2) * .0025, 0);
            draw(event, pose, PETAL[index], light);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void draw(RenderPlayerEvent.Post event, PoseStack pose, ResourceLocation part, int light) {
        var client = Minecraft.getInstance();
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(),
            event.getMultiBufferSource().getBuffer(Sheets.translucentItemSheet()), null,
            client.getModelManager().getModel(part), 1, 1, 1, light, OverlayTexture.NO_OVERLAY);
    }
}
