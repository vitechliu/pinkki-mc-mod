package io.github.vitech.pinkkicore.neoforge.lucky;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.Vec3;

enum LuckyOutcome {
    REWARD(50), GUABA(66), FISH(78), RIVALS(88), FLIGHT(96), BLAST(99), LIGHTNING(100);

    private final int upperBound;
    private static final ResourceLocation REWARD_TABLE = ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "gameplay/" + GuabaLuckyBlock.ID);

    LuckyOutcome(int upperBound) { this.upperBound = upperBound; }

    static LuckyOutcome draw(int roll) {
        if (roll >= 0) {
            for (var outcome : values()) if (roll < outcome.upperBound) return outcome;
        }
        throw new IllegalArgumentException("Lucky block roll outside 0..99: " + roll);
    }

    void open(ServerLevel level, BlockPos pos, Player player) {
        Vec3 center = Vec3.atCenterOf(pos);
        switch (this) {
            case REWARD -> {
                var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, center)
                    .withParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.CHEST);
                var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, REWARD_TABLE));
                for (ItemStack stack : table.getRandomItems(params)) Block.popResource(level, pos, stack);
            }
            case GUABA -> player.addEffect(new MobEffectInstance(GuabaPotions.GUABA, 300));
            case FISH -> fishFirework(level, center);
            case RIVALS -> {
                summon(level, ModEntities.BINGWA.get(), pos, Direction.WEST);
                summon(level, ModEntities.GUABA_YINGRONG.get(), pos, Direction.EAST);
            }
            case FLIGHT -> {
                var motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, 1.15, motion.z);
                player.hurtMarked = true;
                player.fallDistance = 0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160));
            }
            case BLAST, LIGHTNING -> LuckyHazards.arm(level, pos, this);
        }
    }

    private static void summon(ServerLevel level, EntityType<? extends Mob> type, BlockPos pos, Direction side) {
        // Prefer opposite sides, then nearby free space if the block was dug against a wall.
        var mob = type.create(level);
        if (mob == null) return;
        for (var candidate : BlockPos.withinManhattan(pos.relative(side), 2, 2, 2)) {
            mob.moveTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5,
                side == Direction.WEST ? -90F : 90F, 0);
            if (!level.noCollision(mob) || !level.getWorldBorder().isWithinBounds(candidate)) continue;
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(candidate), MobSpawnType.TRIGGERED, null);
            level.addFreshEntityWithPassengers(mob);
            return;
        }
    }

    private static void fishFirework(ServerLevel level, Vec3 center) {
        for (int i = 0; i < 4; i++) {
            double angle = i * Math.PI / 2;
            level.sendParticles(GuabaLuckyBlock.FISH.get(), center.x, center.y, center.z, 0,
                Math.cos(angle) * 0.09, 0.32, Math.sin(angle) * 0.09, 1);
        }
        level.playSound(null, BlockPos.containing(center), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 0.6F, 1.4F);
    }
}
