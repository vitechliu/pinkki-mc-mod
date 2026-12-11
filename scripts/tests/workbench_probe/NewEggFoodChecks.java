package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.ThrownNewEgg;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

final class NewEggFoodChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void run(ServerLevel level, FakePlayer player) {
        var pos = new BlockPos(5, 182, 5);
        var start = Vec3.atCenterOf(pos);
        var area = new AABB(pos).inflate(6);
        var wall = pos.south(2);
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        player.moveTo(start);
        var vanilla = new ThrownEgg(level, player);
        level.addFreshEntity(vanilla);
        hit(vanilla, start);
        check(level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "ordinary egg dropped a reward");
        level.getEntitiesOfClass(Chicken.class, area).forEach(Chicken::discard);

        var stack = new ItemStack(ModItems.NEW_EGG.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(level, player, InteractionHand.MAIN_HAND);
        var eggs = level.getEntitiesOfClass(ThrownNewEgg.class, area);
        check(stack.getMaxStackSize() == 16 && stack.getCount() == 1 && eggs.size() == 1, "throw and cost");
        check(eggs.get(0).getOwner() == player && eggs.get(0).getItem().is(ModItems.NEW_EGG.get()), "owner and icon");
        hit(eggs.get(0), start);
        checkDrop(level, area);

        level.getEntitiesOfClass(Chicken.class, area).forEach(Chicken::discard);
        var counts = new java.util.HashSet<Integer>();
        int hatched = 0;
        for (int i = 0; i < 256; i++) {
            var egg = io.github.vitech.pinkkicore.forge.entity.ModEntities.NEW_EGG.get().create(level);
            egg.setPos(start);
            level.addFreshEntity(egg);
            hit(egg, start);
            counts.add(checkDrop(level, area));
            var chicks = level.getEntitiesOfClass(Chicken.class, area);
            check(chicks.size() == 0 || chicks.size() == 1 || chicks.size() == 4, "hatch size");
            for (Chicken chick : chicks) {
                check(chick.isBaby(), "egg hatched adult");
                chick.discard();
                hatched++;
            }
        }
        check(counts.size() == 3 && hatched > 0, "missing Guaba quantity or chicks");
        var dp = pos.west(2);
        level.setBlockAndUpdate(dp, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        var dispenser = (DispenserBlockEntity) level.getBlockEntity(dp);
        dispenser.setItem(0, new ItemStack(ModItems.NEW_EGG.get(), 2));
        Blocks.DISPENSER.tick(level.getBlockState(dp), level, dp, level.random);
        eggs = level.getEntitiesOfClass(ThrownNewEgg.class, area);
        check(eggs.size() == 1 && dispenser.getItem(0).getCount() == 1, "dispenser must launch new egg");
        level.removeBlock(wall, false);
        var cow = EntityType.COW.create(level);
        cow.moveTo(start.add(0, -0.5, 2));
        level.addFreshEntity(cow);
        float health = cow.getHealth();
        hit(eggs.get(0), start);
        checkDrop(level, area);
        check(cow.getHealth() == health, "egg entity hit did damage");
        level.removeBlock(dp, false);
        cow.discard();

        var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        for (int slot : new int[]{0, 3}) {
            grid.setItem(slot, new ItemStack(ModItems.XINGKE_SAUCE.get()));
            grid.setItem(3 - slot, new ItemStack(Items.BREAD));
            var result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .orElseThrow().assemble(grid, level.registryAccess());
            check(result.is(ModItems.XINGKE_SAUCE_BREAD.get()) && result.getCount() == 1, "shapeless sauce bread");
        }
        var food = player.getFoodData();
        food.setFoodLevel(10);
        food.setSaturation(0);
        var bread = new ItemStack(ModItems.XINGKE_SAUCE_BREAD.get());
        bread.finishUsingItem(level, player);
        check(food.getFoodLevel() == 14 && food.getSaturationLevel() == 8 && bread.isEmpty(), "food restoration");
        System.out.println("WORKBENCH New egg: hand/dispenser, wall/mob impacts, vanilla egg control, "
            + "256 impacts yielded all three quantities and " + hatched + " chicks, shapeless bread both orders, +4 hunger/+8 saturation PASS");
    }

    private static void hit(ThrownEgg egg, Vec3 start) {
        egg.setPos(start);
        egg.setDeltaMovement(0, 0, 3);
        egg.tick();
        check(egg.isRemoved(), "egg did not break");
    }

    private static int checkDrop(ServerLevel level, AABB area) {
        var drops = level.getEntitiesOfClass(ItemEntity.class, area);
        check(drops.size() == 1, "expected one stack of Guaba");
        var stack = drops.get(0).getItem();
        check(stack.is(ModItems.GUABA.get()) && stack.getCount() >= 3 && stack.getCount() <= 5, "impact reward");
        drops.get(0).discard();
        return stack.getCount();
    }
}
