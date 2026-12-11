package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.entity.ThrownMalissTb11;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

final class MalissTb11Checks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError("TB-11: " + message);
    }

    static void run(ServerLevel level, FakePlayer player) {
        var start = new Vec3(8.5, 170, 8.5);
        player.setPos(start);
        var stack = new ItemStack(ModItems.MALISS_TB_11.get(), 4);
        player.setItemInHand(InteractionHand.OFF_HAND, stack);
        var cow = EntityType.COW.create(level);
        cow.setCustomName(Component.literal("张哥"));
        var little = ModEntities.LITTLE_ZHANG.get().create(level);
        var big = ModEntities.BIG_ZHANG.get().create(level);
        big.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 4));
        for (LivingEntity mob : java.util.List.of(cow, little, big)) {
            mob.moveTo(start.add(0, 0, 2));
            level.addFreshEntity(mob);
            float before = mob.getHealth();
            throwAndHit(level, player, stack, start);
            if (mob == cow) {
                check(mob.getHealth() == before - 4 && mob.getLastDamageSource().is(DamageTypes.THROWN), "ordinary hit");
            } else {
                check(mob.isDeadOrDying() && mob.getKillCredit() == player, "Zhang kill and owner");
            }
            mob.discard();
        }
        check(stack.getCount() == 1, "survival cost");
        boolean wasCreative = player.getAbilities().instabuild;
        player.getAbilities().instabuild = true;
        var wall = BlockPos.containing(start).south(2);
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        throwAndHit(level, player, stack, start);
        check(stack.getCount() == 1, "creative cost");
        player.getAbilities().instabuild = wasCreative;
        level.removeBlock(wall, false);
        System.out.println("WORKBENCH TB-11 off-hand throw, survival/creative cost, block impact, "
            + "named cow 4 thrown damage, both Zhang kills and player credit PASS");
    }

    private static void throwAndHit(ServerLevel level, FakePlayer player, ItemStack stack, Vec3 start) {
        check(stack.use(level, player, InteractionHand.OFF_HAND).getResult().consumesAction(), "use");
        var cards = level.getEntitiesOfClass(ThrownMalissTb11.class, new AABB(BlockPos.containing(start)).inflate(4));
        check(cards.size() == 1, "one projectile per use");
        var card = cards.get(0);
        check(card.getItem().is(ModItems.MALISS_TB_11.get()), "projectile item");
        card.setPos(start.add(0, 0.5, 0));
        card.setDeltaMovement(0, 0, 3);
        card.tick();
        check(card.isRemoved(), "impact consumes projectile");
    }
}
