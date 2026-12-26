package io.github.vitech.pinkkicore.neoforge.lucky;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class LuckyHazards extends SavedData {
    private static final String KEY = "pinkkicore_guaba_lucky_hazards";
    private record Pending(BlockPos pos, long due, boolean lightning) {}
    private final List<Pending> pending = new ArrayList<>();

    private static LuckyHazards load(CompoundTag root) {
        var data = new LuckyHazards();
        for (var entry : root.getList("Pending", Tag.TAG_COMPOUND)) {
            var tag = (CompoundTag) entry;
            data.pending.add(new Pending(BlockPos.of(tag.getLong("Pos")), tag.getLong("Due"), tag.getBoolean("Lightning")));
        }
        return data;
    }

    @Override public CompoundTag save(CompoundTag root, net.minecraft.core.HolderLookup.Provider registries) {
        var list = new ListTag();
        for (var event : pending) {
            var tag = new CompoundTag();
            tag.putLong("Pos", event.pos.asLong());
            tag.putLong("Due", event.due);
            tag.putBoolean("Lightning", event.lightning);
            list.add(tag);
        }
        root.put("Pending", list);
        return root;
    }

    static void arm(ServerLevel level, BlockPos pos, LuckyOutcome outcome) {
        boolean lightning = outcome == LuckyOutcome.LIGHTNING;
        var data = level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(LuckyHazards::new, (tag, registries) -> LuckyHazards.load(tag)), KEY);
        data.pending.add(new Pending(pos.immutable(), level.getGameTime() + (lightning ? 40 : 60), lightning));
        data.setDirty();
        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(lightning ? ParticleTypes.FLASH : ParticleTypes.LARGE_SMOKE, center.x, center.y, center.z,
            lightning ? 1 : 18, 0.18, 0.25, 0.18, 0.02);
        level.playSound(null, pos, lightning ? SoundEvents.TRIDENT_THUNDER.value() : SoundEvents.TNT_PRIMED,
            SoundSource.BLOCKS, 0.8F, lightning ? 1.6F : 1F);
    }

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var data = level.getDataStorage().get(new SavedData.Factory<>(LuckyHazards::new, (tag, registries) -> LuckyHazards.load(tag)), KEY);
        if (data == null || data.pending.isEmpty()) return;
        long now = level.getGameTime();
        var due = new ArrayList<Pending>();
        data.pending.removeIf(pending -> {
            if (pending.due > now || !level.isPositionEntityTicking(pending.pos)) return false;
            due.add(pending);
            return true;
        });
        if (due.isEmpty()) return;
        data.setDirty();
        for (var pending : due) {
            Vec3 center = Vec3.atCenterOf(pending.pos);
            if (pending.lightning) {
                var bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(Vec3.atBottomCenterOf(pending.pos));
                    level.addFreshEntity(bolt);
                }
            } else {
                level.explode(null, center.x, center.y, center.z, 2.5F, Level.ExplosionInteraction.TNT);
            }
        }
    }
}
