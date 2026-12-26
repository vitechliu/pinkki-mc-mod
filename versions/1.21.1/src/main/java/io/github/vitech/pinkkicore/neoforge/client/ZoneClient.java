package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.zone.Zone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ZoneClient {
    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(Zone.id("zone"),
            new DimensionSpecialEffects(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, false, false) {
                @Override
                public Vec3 getBrightnessDependentFogColor(Vec3 color, float light) {
                    return color.scale(0.065 + 0.935 * light);
                }
                @Override
                public boolean isFoggyAt(int x, int z) {
                    return false;
                }
            });
    }
    @SubscribeEvent
    public static void render(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Zone.FRAME.get(), PaintingRenderer::new);
        e.registerEntityRenderer(Zone.SNAKE.get(),
            ctx -> new GeoEntityRenderer<>(ctx, new DefaultedEntityGeoModel<>(Zone.SNAKE.getId())).withScale(1.65f));
        e.registerEntityRenderer(
            Zone.SPACE.get(), ctx -> new GeoEntityRenderer<>(ctx, new DefaultedEntityGeoModel<>(Zone.SPACE.getId())));
        e.registerEntityRenderer(Zone.BOLT.get(), NoopRenderer::new);
    }
    @EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
    public static final class Trance {
        @SubscribeEvent
        public static void input(MovementInputUpdateEvent event) {
            if (!event.getEntity().hasEffect(Zone.TRANCE))
                return;
            var input = event.getInput();
            input.leftImpulse = 0;
            input.forwardImpulse = 0.25f;
            input.jumping = false;
            input.shiftKeyDown = false;
            event.getEntity().setSprinting(false);
            event.getEntity().setXRot(45);
        }
        @SubscribeEvent
        public static void overlay(RenderGuiLayerEvent.Post event) {
            if (!event.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS))
                return;
            var player = Minecraft.getInstance().player;
            if (player == null)
                return;
            var effect = player.getEffect(Zone.TRANCE);
            if (effect == null)
                return;
            var graphics = event.getGuiGraphics();
            int w = graphics.guiWidth(), h = graphics.guiHeight();
            int rings = Math.max(4, Math.min(w, h) / 6);
            int peak = 65 + Math.min(3, effect.getAmplifier()) * 43;
            for (int i = 0; i < rings; i++) {
                int color = ((peak * (rings - i) / rings) << 24) | 0xffffff;
                graphics.fill(i, i, w - i, i + 1, color);
                graphics.fill(i, h - i - 1, w - i, h - i, color);
                graphics.fill(i, i + 1, i + 1, h - i - 1, color);
                graphics.fill(w - i - 1, i + 1, w - i, h - i - 1, color);
            }
        }
    }
}
