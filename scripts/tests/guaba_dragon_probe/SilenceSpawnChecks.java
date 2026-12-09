package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.SilenceMoGan;
import io.github.vitech.pinkkicore.forge.silence.SilenceMoGanSpawns;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;

/** Place known piece bounds into a loaded test chunk, then exercise the production level tick repeatedly. */
final class SilenceSpawnChecks {
    static void run(ServerLevel level, ServerPlayer explorer) {
        var settings = level.getServer().getWorldData().overworldData();
        long originalTime = level.getGameTime();
        var spawning = level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
        boolean originalRule = spawning.get();
        var origin = explorer.blockPosition();
        var chunk = level.getChunkAt(origin);
        var region = new AABB(origin).inflate(45);
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var tick = new TickEvent.LevelTickEvent(LogicalSide.SERVER, TickEvent.Phase.END, level, () -> true);
        try {
            spawning.set(true, level.getServer());
            level.random.setSeed(461101L);
            for (var key : List.of(BuiltinStructures.ANCIENT_CITY, BuiltinStructures.STRONGHOLD, BuiltinStructures.FORTRESS)) {
                var structure = registry.getOrThrow(key);
                var piece = new OceanMonumentPieces.MonumentBuilding(RandomSource.create(42), 0, 0, Direction.SOUTH);
                BlockPos center = piece.getBoundingBox().getCenter();
                piece.move(origin.getX()-center.getX(), origin.getY()-center.getY(), origin.getZ()-center.getZ());
                var start = new StructureStart(structure, chunk.getPos(), 0, new PiecesContainer(List.of(piece)));
                chunk.setStartForStructure(structure, start);
                chunk.addReferenceForStructure(structure, ChunkPos.asLong(chunk.getPos().x, chunk.getPos().z));
                int encounters = 0;
                for (int visit = 0; visit < 500; visit++) {
                    for (int minute = 1; minute <= 10; minute++) {
                        settings.setGameTime((visit * 10L + minute) * 1200);
                        SilenceMoGanSpawns.onLevelTick(tick);
                    }
                    var found = level.getEntitiesOfClass(SilenceMoGan.class, region, Entity::isAlive);
                    for (var spawned : found) {
                        if (!piece.getBoundingBox().isInside(spawned.blockPosition()) || !level.noCollision(spawned, spawned.getBoundingBox())) {
                            throw new AssertionError("unsafe spawn outside a valid piece");
                        }
                        spawned.discard();
                    }
                    if (!found.isEmpty()) encounters++;
                }
                if (encounters < 74 || encounters > 130) throw new AssertionError(key + " spawn rate " + encounters + "/500");
                System.out.println("GUABA_DRAGON silence structure " + key.location() + ": " + encounters + "/500 ten-minute windows");
                chunk.setStartForStructure(structure, StructureStart.INVALID_START);
            }
        } finally {
            settings.setGameTime(originalTime);
            spawning.set(originalRule, level.getServer());
        }
    }
}
