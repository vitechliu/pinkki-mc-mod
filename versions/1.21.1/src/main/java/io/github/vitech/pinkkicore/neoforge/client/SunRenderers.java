package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.sunseed.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid=ModInfo.ID, bus=EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class SunRenderers {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Sunseed.SPECTER.get(), context -> new HumanoidNpcRenderer<>(context, "specter"));
        event.registerBlockEntityRenderer(Sunseed.STAND.get(), context -> SunRenderers::render);
    }
    private static void render(RitualStand stand, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (stand.displayed().isEmpty() || stand.getLevel() == null) return;
        float time = (stand.getLevel().getGameTime() % 3600) + partial;
        pose.pushPose();
        pose.translate(0.5, 1.25 + 0.035*Math.sin(time * 0.08), 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 2));
        pose.scale(0.55f,0.55f,0.55f);
        Minecraft.getInstance().getItemRenderer().renderStatic(stand.displayed(), ItemDisplayContext.FIXED, light, overlay,
            pose, buffers, stand.getLevel(), 0);
        pose.popPose();
    }
}
