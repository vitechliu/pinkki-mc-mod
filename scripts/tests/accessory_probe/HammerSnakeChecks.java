package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.HammerSnake;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import static pinkkicore.test.AccessoryProbe.check;

final class HammerSnakeChecks {
    static void run(ServerLevel level) {
        var actor = AccessoryProbe.player(level);
        // Let the server player finish vanilla spawn protection.
        for (int tick = 0; tick < 65; tick++) actor.tick();
        var floor = new BlockPos(48, 250, 8);
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        actor.moveTo(48, 251, 9, 0, 0);
        var egg = new ItemStack(ModItems.HAMMER_SNAKE_SPAWN_EGG.get());
        actor.setItemInHand(InteractionHand.MAIN_HAND, egg);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(floor.above()), Direction.UP, floor, false);
        check(egg.useOn(new UseOnContext(actor, InteractionHand.MAIN_HAND, hit)).consumesAction(), "use snake egg");
        var snakes = level.getEntitiesOfClass(HammerSnake.class, new AABB(floor).inflate(2));
        check(snakes.size() == 1, "snake egg placement");
        var snake = snakes.get(0);
        var saved = snake.saveWithoutId(new CompoundTag());
        saved.remove("CustomName");
        snake.load(saved);
        check(snake.getType().getDescription().equals(snake.getCustomName()) && snake.isCustomNameVisible(), "snake old name");
        snake.setCustomName(Component.literal("Mochi"));
        snake.setCustomNameVisible(false);
        snake.load(snake.saveWithoutId(new CompoundTag()));
        check("Mochi".equals(snake.getCustomName().getString()) && !snake.isCustomNameVisible(), "snake renamed");

        snake.setTarget(actor);
        var goal = snake.goalSelector.getAvailableGoals().stream().map(wrapper -> wrapper.getGoal())
            .filter(MeleeAttackGoal.class::isInstance).findFirst().orElseThrow();
        var before = actor.getHealth();
        for (int tick = 0; tick <= 5; tick++) {
            goal.tick();
            if (tick < 5) check(actor.getHealth() == before && !actor.hasEffect(MobEffects.POISON), "early bite");
            snake.tickCount++;
        }
        var poison = actor.getEffect(MobEffects.POISON);
        check(actor.getHealth() < before && poison != null && poison.getAmplifier() == 0 && poison.getDuration() == 160, "bite impact");
        actor.removeEffect(MobEffects.POISON);
        for (int tick = 6; tick <= 25; tick++) {
            if (tick == 22) actor.moveTo(48, 251, 14, 0, 0);
            goal.tick();
            snake.tickCount++;
        }
        check(!actor.hasEffect(MobEffects.POISON), "escaped bite");
        goal.stop();
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, snake)
            .withParameter(LootContextParams.ORIGIN, snake.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().genericKill())
            .create(LootContextParamSets.ENTITY);
        var table = level.getServer().getLootData().getLootTable(snake.getType().getDefaultLootTable());
        int drops = 0;
        for (int i = 1; i <= 2000; i++) {
            var items = table.getRandomItems(params, 1009L * i);
            if (items.isEmpty()) continue;
            check(items.size() == 1 && items.get(0).is(ModItems.SNAKE_SKIN.get()) && items.get(0).getCount() == 1, "snake loot");
            drops++;
        }
        check(drops > 900 && drops < 1100, "snake drop rate " + drops);
        check(!AdvancementChecks.done(actor, "special/hammer_snake"), "early snake advancement");
        snake.hurt(level.damageSources().playerAttack(actor), 1000);
        check(AdvancementChecks.done(actor, "special/hammer_snake"), "snake kill advancement");
        System.out.println("ACCESSORY hammer snake: windup, poison 160 ticks I, escape, names, kill advancement; "
            + drops + "/2000 single skins PASS");
    }
}
