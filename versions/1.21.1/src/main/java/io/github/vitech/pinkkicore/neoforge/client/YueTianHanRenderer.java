package io.github.vitech.pinkkicore.neoforge.client;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public final class YueTianHanRenderer extends ZombieRenderer {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "textures/entity/yue_tian_han.png");

    public YueTianHanRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie zombie) {
        return SKIN;
    }
}
