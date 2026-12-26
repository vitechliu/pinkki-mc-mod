package io.github.vitech.pinkkicore.neoforge.sunseed;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.minecraft.core.registries.Registries;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration;
import io.github.vitech.pinkkicore.neoforge.dream.DreamEquipment;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class SunEvents {
    private static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK, Sunseed.id("sunavalon_ground"));

    @SubscribeEvent public static void strip(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() != ItemAbilities.AXE_STRIP) return;
        for (Sunseed.Tree tree : new Sunseed.Tree[]{Sunseed.GUABA, Sunseed.MOTHER}) {
            if (event.getState().is(tree.log().get())) event.setFinalState(tree.stripped().get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, event.getState().getValue(RotatedPillarBlock.AXIS)));
        }
    }
    @SubscribeEvent public static void awaken(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(Sunseed.SOUL.get())) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(Sunseed.GUABA.sapling().get()) || !event.getEntity().mayBuild()) return;
        if (!level.isClientSide && level.setBlockAndUpdate(pos, Sunseed.MOTHER.sapling().get().defaultBlockState())
                && !event.getEntity().getAbilities().instabuild) event.getItemStack().shrink(1);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
    @SubscribeEvent public static void spawn(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel world)
                || world.dimension() != Level.OVERWORLD || world.getGameTime() % 200 != 0
                || !world.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        var random = world.random;
        if (random.nextInt(1200) != 0) return;
        var players = world.players().stream().filter(p -> !p.isSpectator() && withinRange(p.getBlockX(), p.getBlockZ())).toList();
        if (players.isEmpty()) return;
        ServerPlayer player = players.get(random.nextInt(players.size()));
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = player.getBlockX() + random.nextInt(129) - 64;
            int z = player.getBlockZ() + random.nextInt(129) - 64;
            if (!withinRange(x,z) || !world.hasChunk(x >> 4, z >> 4)) continue;
            var pos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!world.getWorldBorder().isWithinBounds(pos) || !world.getFluidState(pos).isEmpty()
                || !world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), net.minecraft.core.Direction.UP)
                || !world.noCollision(Sunseed.SPECTER.get().getDimensions().makeBoundingBox(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5))) continue;
            if (Sunseed.SPECTER.get().spawn(world, pos, MobSpawnType.EVENT) != null) return;
        }
    }
    private static boolean withinRange(int x, int z) { return (long)x*x + (long)z*z <= 1000000L; }

    @SubscribeEvent public static void hurt(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !DreamEquipment.hasSunavalon(player)) return;
        if (player.level().getBlockState(player.getOnPos()).is(GROUND)
                || (ModList.get().isLoaded("curios") && CuriosIntegration.wearingPinkki(player, Sunseed.GREAVES.get()))) {
            event.setNewDamage(event.getNewDamage() * 0.4f);
        }
    }
}
