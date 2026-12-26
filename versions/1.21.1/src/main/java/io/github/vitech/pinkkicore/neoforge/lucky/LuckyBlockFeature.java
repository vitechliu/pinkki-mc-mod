package io.github.vitech.pinkkicore.neoforge.lucky;

import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

final class LuckyBlockFeature extends Feature<NoneFeatureConfiguration> {
    LuckyBlockFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        var ground = level.getBlockState(pos.below());
        if (level.getLevel().dimension() != Level.OVERWORLD || !level.isEmptyBlock(pos)
                || pos.getY() < level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ())
                || ground.is(BlockTags.LEAVES) || ground.is(BlockTags.ICE) || !ground.getFluidState().isEmpty()
                || !ground.isFaceSturdy(level, pos.below(), Direction.UP)) return false;
        return level.setBlock(pos, GuabaLuckyBlock.BLOCK.get().defaultBlockState(), 2);
    }
}
