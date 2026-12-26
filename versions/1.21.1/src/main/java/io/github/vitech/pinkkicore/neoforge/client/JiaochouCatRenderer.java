package io.github.vitech.pinkkicore.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.vitech.pinkkicore.neoforge.entity.JiaochouCat;
import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class JiaochouCatRenderer extends MobRenderer<JiaochouCat, OcelotModel<JiaochouCat>> {
    private static final ResourceLocation TABBY = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/cat/red.png");

    public JiaochouCatRenderer(EntityRendererProvider.Context context) {
        super(context, new OcelotModel<>(context.bakeLayer(ModelLayers.CAT)), 0.4F);
    }

    @Override protected void scale(JiaochouCat cat, PoseStack pose, float partialTick) {
        float swell = 0.8F;
        if (cat.deathTime > 0) {
            float progress = Math.min(1, (cat.deathTime + partialTick) / 20F);
            swell += 0.24F * progress * progress;
        }
        pose.scale(swell, swell, swell);
    }

    @Override protected float getFlipDegrees(JiaochouCat cat) { return 0; }

    @Override protected float getWhiteOverlayProgress(JiaochouCat cat, float partialTick) {
        return cat.deathTime > 0 && cat.deathTime / 3 % 2 == 1 ? 0.8F : 0;
    }

    @Override public ResourceLocation getTextureLocation(JiaochouCat cat) { return TABBY; }
}
