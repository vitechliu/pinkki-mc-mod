package io.github.vitech.pinkkicore.neoforge.silence;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.minecraft.core.registries.Registries;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class SilenceMoGanSpawns {
    private static final double MINUTE_CHANCE = 1 - Math.pow(0.8, 1.0 / 10);

    private SilenceMoGanSpawns() {}

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.getGameTime() % 1200 != 0 || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || !level.getServer().isSpawningAnimals()) return;

        var rolled = new HashSet<StructureStart>();
        for (var player : level.players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            BlockPos origin = player.blockPosition();
            for (var key : List.of(BuiltinStructures.ANCIENT_CITY, BuiltinStructures.STRONGHOLD, BuiltinStructures.FORTRESS)) {
                StructureStart start = level.structureManager().getStructureWithPieceAt(origin, level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(key));
                if (start.isValid() && rolled.add(start) && level.random.nextDouble() < MINUTE_CHANCE) {
                    trySpawn(level, origin, start);
                }
            }
        }
    }

    private static void trySpawn(ServerLevel level, BlockPos origin, StructureStart start) {
        var mob = ModEntities.SILENCE_MO_GAN.get().create(level);
        if (mob == null) return;
        for (int trial = 0; trial < 64; trial++) {
            int dx = level.random.nextInt(33) - 16;
            int dz = level.random.nextInt(33) - 16;
            var column = origin.offset(dx, 0, dz);
            if (!level.hasChunkAt(column)) continue;
            for (int dy = 5; dy >= -5; dy--) {
                var pos = column.above(dy);
                if (!level.structureManager().structureHasPieceAt(pos, start)
                        || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
                mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360, 0);
                var box = mob.getBoundingBox();
                if (!level.getWorldBorder().isWithinBounds(box) || !mob.checkSpawnObstruction(level)
                        || !level.noCollision(mob, box) || level.hasNearbyAlivePlayer(mob.getX(), mob.getY(), mob.getZ(), 3)) continue;
                EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
                level.addFreshEntity(mob);
                return;
            }
        }
    }
}
