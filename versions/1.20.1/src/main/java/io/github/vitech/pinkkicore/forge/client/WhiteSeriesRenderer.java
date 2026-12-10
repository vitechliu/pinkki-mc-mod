package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.entity.LittleWhiteRat;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class WhiteSeriesRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    public WhiteSeriesRenderer(EntityRendererProvider.Context context, String id) {
        super(context, new DefaultedEntityGeoModel<>(new ResourceLocation(ModInfo.ID, id)));
    }

    @Override public Color getRenderColor(T entity, float partialTick, int packedLight) {
        float brightness = entity instanceof LittleWhiteRat ? entity.getHealth() / entity.getMaxHealth() : 1;
        return Color.ofRGBA(brightness, brightness, brightness, 1F);
    }
}
