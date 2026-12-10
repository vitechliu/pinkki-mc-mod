package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.LittleWhiteRat;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.entity.WhiteCannonball;
import io.github.vitech.pinkkicore.forge.entity.WhiteSaintEmperor;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static pinkkicore.test.AccessoryProbe.check;

final class WhiteSaintChecks {
    private static Cow target(ServerLevel level, Vec3 position) {
        var cow = EntityType.COW.create(level);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        cow.setHealth(200);
        cow.moveTo(position);
        level.addFreshEntity(cow);
        return cow;
    }

    static void run(ServerLevel level) {
        BlockPos floor = new BlockPos(128, 225, 128);
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        var center = Vec3.atBottomCenterOf(floor.above());
        var area = new AABB(floor).inflate(6);
        var player = AccessoryProbe.player(level);
        player.moveTo(center.add(7, 0, 0));
        var menu = new net.minecraft.world.inventory.CraftingMenu(1, player.getInventory(),
            net.minecraft.world.inventory.ContainerLevelAccess.create(level, floor));
        var pink = io.github.vitech.pinkkicore.forge.ore.PinkOreContent.INGOT.get();
        for (int i = 0; i < 9; i++) {
            var ingredient = i == 4 ? net.minecraft.world.item.Items.WHITE_WOOL : i % 2 == 0 ? ModItems.GUABA.get() : pink;
            menu.getSlot(i + 1).set(new ItemStack(ingredient));
        }
        check(menu.getSlot(0).getItem().is(ModItems.GUABA_SOURCE.get()), "source crafting grid");
        var stack = new ItemStack(ModItems.GUABA_SOURCE.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var use = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(center, Direction.UP, floor, false));
        stack.useOn(use);
        stack.useOn(use);
        var rats = level.getEntitiesOfClass(LittleWhiteRat.class, area);
        check(stack.getCount() == 1 && rats.size() == 1, "summon and blocked second use");
        var rat = rats.get(0);
        check(rat.getHealth() == 100 && rat.hasCustomName() && rat.isCustomNameVisible(), "rat health/name");
        var witness = target(level, center.add(0.5, 0, 0));
        for (int stage = 1; stage <= 4; stage++) {
            check(rat.hurt(level.damageSources().generic(), 200), "hit " + stage);
            check(rat.getHealth() == 100 - stage * 25 && rat.isAlive(), "threshold " + stage);
            var tag = rat.saveWithoutId(new CompoundTag());
            check(tag.getInt("SpokenStage") == stage && tag.getInt("LockTicks") == 100, "stage and duration");
            if (stage == 4) {
                // Restore the actual entity NBT during the final lock in the same dimension.
                var restored = ModEntities.LITTLE_WHITE_RAT.get().create(level);
                rat.discard();
                restored.load(tag);
                restored.setUUID(java.util.UUID.randomUUID());
                level.addFreshEntity(restored);
                rat = restored;
            }
            for (int tick = 0; tick < 99; tick++) rat.tick();
            check(!rat.isRemoved() && !rat.hurt(level.damageSources().generic(), 200), "lock tick 99");
            check(rat.position().distanceTo(center) < 0.01, "stationary");
            rat.tick();
        }
        var bosses = level.getEntitiesOfClass(WhiteSaintEmperor.class, area);
        check(rat.isRemoved() && bosses.size() == 1 && level.getBlockState(floor).is(Blocks.STONE), "single transformation");
        check(witness.getHealth() < 182 && witness.getHealth() >= 180, "transformation damage near center");
        witness.discard();
        var boss = bosses.get(0);
        check(boss.getHealth() == 1000 && boss.hasCustomName() && boss.isCustomNameVisible(), "emperor health/name");
        var near = target(level, center.add(8, 0, 0));
        var far = target(level, center.add(21, 0, 0));
        WhiteCannonball ball = null;
        for (int tick = 1; tick <= 800; tick++) {
            boss.moveTo(center);
            boss.aiStep();
            if (tick == 1) check(boss.getX() > center.x && boss.getY() > center.y, "pursuit and hover");
            if (tick == 60) check(near.getHealth() == 190 && far.getHealth() == 200, "20 block pulse");
            if (tick == 120) {
                var shots = level.getEntitiesOfClass(WhiteCannonball.class, area);
                check(shots.size() == 1, "odd round shot");
                ball = shots.get(0);
            }
            if (tick == 200) {
                check(boss.isFrenzied() && boss.getTarget() == null && !boss.hurt(level.damageSources().generic(), 50), "frenzy immunity");
                check(boss.position().subtract(center).horizontalDistance() > 0.75, "high speed frenzy motion");
                check(ball != null && !ball.isRemoved(), "shot survived frenzy");
                var block = floor.above().offset(0, 0, 15);
                level.setBlockAndUpdate(block, Blocks.GLASS.defaultBlockState());
                var impact = Vec3.atCenterOf(block).add(0, 0, -0.5);
                var inner = target(level, impact.add(0.5, 0, 0));
                var edge = target(level, impact.add(2.5, 0, 0));
                var outside = target(level, impact.add(4, 0, 0));
                ball.setPos(impact.add(0, 0, -0.6));
                ball.setDeltaMovement(0, 0, 1);
                ball.tick();
                check(ball.isRemoved() && level.getBlockState(block).is(Blocks.GLASS), "terrain-safe impact");
                check(inner.getHealth() < edge.getHealth() && edge.getHealth() < 200 && outside.getHealth() == 200, "blast falloff");
                for (var effect : new net.minecraft.world.effect.MobEffect[]{MobEffects.POISON, MobEffects.WITHER}) {
                    var applied = inner.getEffect(effect);
                    check(applied != null && applied.getDuration() == 200 && applied.getAmplifier() == 1 && !outside.hasEffect(effect), "blast effects");
                }
            }
            if (tick == 400) check(!boss.isFrenzied(), "return to normal");
            if (tick >= 520 && tick <= 550 && tick % 10 == 0) {
                var sequence = new net.minecraft.world.effect.MobEffect[]{MobEffects.HUNGER, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.BLINDNESS};
                int i = (tick - 520) / 10;
                var effect = near.getEffect(sequence[i]);
                check(effect != null && effect.getAmplifier() == 1 && effect.getDuration() == 600, "curse " + i);
                if (i < 3) check(!near.hasEffect(sequence[i+1]), "early curse");
            }
        }
        check(!boss.isFrenzied() && level.getEntitiesOfClass(WhiteCannonball.class, area).isEmpty(), "two rounds");
        var first = target(level, center);
        var second = target(level, center);
        boss.moveTo(center);
        boss.aiStep();
        check(first.getHealth() == 190 && second.getHealth() == 190, "independent normal contact");
        var clock = level.getServer().getWorldData().overworldData();
        long now = level.getGameTime();
        clock.setGameTime(now + 19);
        first.invulnerableTime = second.invulnerableTime = 0;
        boss.moveTo(center);
        boss.aiStep();
        check(first.getHealth() == 190 && second.getHealth() == 190, "contact tick 19");
        clock.setGameTime(now + 20);
        boss.moveTo(center);
        boss.aiStep();
        check(first.getHealth() == 180 && second.getHealth() == 180, "contact tick 20");
        var tag = boss.saveWithoutId(new CompoundTag());
        tag.putInt("CombatCycle", 199);
        boss.readAdditionalSaveData(tag);
        clock.setGameTime(now + 40);
        first.invulnerableTime = second.invulnerableTime = 0;
        boss.moveTo(center);
        boss.aiStep();
        check(first.getHealth() == 160 && second.getHealth() == 160, "frenzy contact");
        tag.putInt("CombatCycle", 0);
        boss.readAdditionalSaveData(tag);
        boss.hurt(level.damageSources().playerAttack(player), 2000);
        int souls = level.getEntitiesOfClass(ItemEntity.class, area).stream().map(ItemEntity::getItem)
            .filter(s -> s.is(ModItems.GUABA_SOUL.get())).mapToInt(ItemStack::getCount).sum();
        check(souls >= 5 && souls <= 11 && AdvancementChecks.done(player, "adventure/white_saint_emperor"), "loot and advancement");
        System.out.println("ACCESSORY white saint: summon, four locks, reload at zero, two rounds, blast, collision, loot and kill advancement PASS");
    }
}
