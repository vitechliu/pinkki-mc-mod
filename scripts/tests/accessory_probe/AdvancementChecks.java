package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.entity.PetGuabaDragonEntity;
import io.github.vitech.pinkkicore.forge.entity.ZhangEntity;
import io.github.vitech.pinkkicore.forge.galgame.GalgameBlocks;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import static pinkkicore.test.AccessoryProbe.check;
import static pinkkicore.test.AccessoryProbe.player;

final class AdvancementChecks {
    static boolean done(ServerPlayer player, String path) {
        var id = new ResourceLocation("pinkkicore", path);
        var node = player.server.getAdvancements().getAdvancement(id);
        check(node != null, "missing advancement " + id);
        return player.getAdvancements().getOrStartProgress(node).isDone();
    }

    static void run(ServerLevel level) {
        var collector = player(level);
        collector.initInventoryMenu();
        // Start at the final node. Drive the real inventory menu listener in reverse stage order.
        for (String id : List.of("demon_soul", "galgame_soul", "niumo_table", "sword_in_stone",
                "guaba_nether_dream", "guaba_cloud_dream", "thunder_guaba", "pink_ingot", "guaba")) {
            check(!done(collector, "adventure/" + id), "prerequisite was auto-awarded: " + id);
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("pinkkicore", id));
            collector.getInventory().setItem(0, new ItemStack(item));
            collector.inventoryMenu.broadcastChanges();
            check(done(collector, "adventure/" + id), "missing inventory trigger: " + id);
        }
        var actor = player(level);
        actor.initInventoryMenu();
        check(!done(actor, "adventure/demon_soul"), "progress leaked to second player");
        craft(actor, ClickType.PICKUP);
        craft(player(level), ClickType.QUICK_MOVE);

        var floor = new BlockPos(304, 250, 8);
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        actor.moveTo(300, 251, 8, 0, 0);
        var hit = new BlockHitResult(Vec3.atCenterOf(floor.above()), Direction.UP, floor, false);
        actor.addEffect(new MobEffectInstance(GuabaPotions.GALGAME.get(), 100));
        check(!done(actor, "special/played_arcade"), "effect alone counted as arcade use");
        GalgameBlocks.GALGAME_ARCADE.get().defaultBlockState().use(level, actor, InteractionHand.MAIN_HAND, hit);
        check(done(actor, "special/played_arcade"), "arcade upgrade did not count");

        for (var egg : List.of(ModItems.GUABA_DRAGON_EGG, ModItems.PINK_GUABA_DRAGON_EGG,
                ModItems.THUNDER_GUABA_DRAGON_EGG, ModItems.CLOUD_GUABA_DRAGON_EGG, ModItems.NETHER_GUABA_DRAGON_EGG)) {
            var owner = player(level);
            owner.moveTo(300, 251, 8, 0, 0);
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(egg.get()));
            var context = new UseOnContext(owner, InteractionHand.MAIN_HAND, hit);
            level.setBlockAndUpdate(floor.above(), Blocks.STONE.defaultBlockState());
            egg.get().useOn(context);
            check(!done(owner, "special/hatched_dragon"), "obstructed egg awarded");
            level.removeBlock(floor.above(), false);
            egg.get().useOn(context);
            check(done(owner, "special/hatched_dragon"), "egg did not award: " + egg.getId());
            var pets = level.getEntitiesOfClass(PetGuabaDragonEntity.class, new AABB(floor).inflate(4));
            check(pets.size() == 1 && owner.getUUID().equals(pets.get(0).getOwnerUUID()), "pet owner");
            pets.get(0).discard();
        }
        var pos = floor.above();
        var sword = GalgameBlocks.SWORD_IN_STONE.get().defaultBlockState();
        actor.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (boolean big : List.of(false, true)) {
            long seed = 0;
            while ((RandomSource.create(seed).nextInt(20) == 0) != big) seed++;
            level.setBlockAndUpdate(pos, sword);
            level.random.setSeed(seed);
            sword.use(level, actor, InteractionHand.MAIN_HAND, hit.withPosition(pos));
            var spawned = level.getEntitiesOfClass(ZhangEntity.class, new AABB(pos).inflate(2));
            check(spawned.size() == 1 && spawned.get(0).isBig() == big, "Zhang fixture");
            check(done(actor, "special/summoned_big_zhang") == big, "wrong Zhang advancement");
            spawned.get(0).discard();
        }
        for (var type : List.of(ModEntities.BULLMAN, ModEntities.BINGWA)) {
            var mob = type.get().create(level);
            mob.moveTo(Vec3.atCenterOf(pos));
            level.addFreshEntity(mob);
            mob.hurt(level.damageSources().playerAttack(actor), 1000);
            check(done(actor, "special/" + type.getId().getPath()), "player kill: " + type.getId());
        }
        check(!done(actor, "adventure/guaba") && !done(actor, "special/hatched_dragon"), "independent progress leaked");
        System.out.println("ACCESSORY advancements: reverse-order materials, crafting, kills, arcade, Zhang and five dragon eggs PASS");
    }

    private static void craft(ServerPlayer crafter, ClickType click) {
        var level = crafter.serverLevel();
        crafter.getInventory().add(new ItemStack(ModItems.PINK_BLESSING.get()));
        crafter.inventoryMenu.broadcastChanges();
        check(!done(crafter, "special/crafted_accessory"), "gift counted as crafting");
        var menu = new CraftingMenu(1, crafter.getInventory(), ContainerLevelAccess.create(level, BlockPos.ZERO));
        for (int slot : new int[]{2, 4, 6, 8}) menu.getSlot(slot).set(new ItemStack(PinkOreContent.INGOT.get()));
        check(menu.getSlot(0).getItem().is(ModItems.PINK_BLESSING.get()), "missing crafting preview");
        check(!done(crafter, "special/crafted_accessory"), "preview counted as crafting");
        menu.clicked(0, 0, click, crafter);
        check(done(crafter, "special/crafted_accessory"), "taking result failed: " + click);
    }
}
