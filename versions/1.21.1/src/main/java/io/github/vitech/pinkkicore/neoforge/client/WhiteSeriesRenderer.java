package io.github.vitech.pinkkicore.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.entity.WhiteSaintEmperor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.GeoBone;
import io.github.vitech.pinkkicore.neoforge.entity.LittleWhiteRat;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.util.Color;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class WhiteSeriesRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    private static final int[] PALETTE = {
        0xff555e, 0xffa440, 0xffdf55, 0x7feb55, 0x36ded2, 0x589dff, 0xa975ff, 0xfc70bf
    };

    public WhiteSeriesRenderer(EntityRendererProvider.Context context, String id) {
        super(context, new DefaultedEntityGeoModel<>(ResourceLocation.fromNamespaceAndPath(ModInfo.ID, id)));
    }

    @Override public Color getRenderColor(T entity, float partialTick, int packedLight) {
        float brightness = entity instanceof LittleWhiteRat ? entity.getHealth() / entity.getMaxHealth() : 1;
        return Color.ofRGBA(brightness, brightness, brightness, 1F);
    }

    @Override public void renderRecursively(PoseStack pose, T entity, GeoBone bone, RenderType type,
            MultiBufferSource buffers, VertexConsumer vertices, boolean reRender, float partialTick,
            int light, int overlay, int color) {
        if (entity instanceof WhiteSaintEmperor emperor && emperor.isFrenzied() && bone.getName().startsWith("strand_")) {
            int seed = entity.getUUID().hashCode() ^ bone.getName().hashCode();
            long tick = entity.level().getGameTime() + (seed & 15);
            int step = (int)(tick / 12);
            float blend = ((tick % 12) + partialTick) / 12F;
            blend = blend * blend * (3 - 2 * blend);
            int from = strandColor(seed, step);
            int to = strandColor(seed, step + 1);
            float red = channel(from, to, 16, blend);
            float green = channel(from, to, 8, blend);
            float blue = channel(from, to, 0, blend);
            color = net.minecraft.util.FastColor.ARGB32.multiply(color, Color.ofRGBA(red, green, blue, 1F).argbInt());
        }
        super.renderRecursively(pose, entity, bone, type, buffers, vertices, reRender, partialTick,
            light, overlay, color);
    }

    private static int strandColor(int seed, int step) {
        return PALETTE[Mth.murmurHash3Mixer(seed + step * 31) & 7];
    }

    private static float channel(int from, int to, int shift, float blend) {
        return Mth.lerp(blend, (from >> shift) & 255, (to >> shift) & 255) / 255F;
    }
}
