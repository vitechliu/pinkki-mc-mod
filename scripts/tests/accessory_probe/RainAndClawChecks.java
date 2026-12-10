package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.entity.ThrownGlassShard;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;

import static pinkkicore.test.AccessoryProbe.check;

final class RainAndClawChecks {
    private static final BlockPos ORIGIN = new BlockPos(16, 150, 16);

    static void run(ServerLevel level) {
        var player = AccessoryProbe.player(level);
        player.moveTo(Vec3.atBottomCenterOf(ORIGIN));
        var silk = new ItemStack(Items.IRON_PICKAXE);
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        int checked = 0;
        for (var block : ForgeRegistries.BLOCKS) {
            var state = block.defaultBlockState();
            if (!state.is(Tags.Blocks.GLASS) && !state.is(Tags.Blocks.GLASS_PANES)) continue;
            var broken = Block.getDrops(state, level, ORIGIN, null, player, ItemStack.EMPTY);
            check(broken.size() == 1 && broken.get(0).is(ModItems.GLASS_SHARDS.get())
                && broken.get(0).getCount() == 1, "shattered glass drops " + block + " -> " + broken);
            var intact = Block.getDrops(state, level, ORIGIN, null, player, silk);
            check(intact.size() == 1 && intact.get(0).is(block.asItem()), "silk touch " + block);
            checked++;
        }
        check(checked >= 35, "glass tag coverage " + checked);
        checkBottles(level, player);
        checkRecipes(level, player);
        var chicken = EntityType.CHICKEN.create(level);
        chicken.getRandom().setSeed(412);
        int claws = 0;
        for (int i = 0; i < 1000; i++) {
            var drops = new ArrayList<ItemEntity>();
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(chicken, player.damageSources().playerAttack(player), drops, 3, true));
            check(drops.size() <= 1, "multiple bonus drops");
            if (!drops.isEmpty()) {
                var stack = drops.get(0).getItem();
                check(stack.is(ModItems.CHICKEN_CLAW.get()) && stack.getCount() == 1, "chicken claw count");
                claws++;
            }
        }
        check(claws > 440 && claws < 560, "claw frequency " + claws);
        System.out.println("ACCESSORY rain/claw: glass types=" + checked + ", claws/1000=" + claws
            + ", bottles, recipes and inventory advancement PASS");
    }

    private static void checkBottles(ServerLevel level, ServerPlayer player) {
        var hand = InteractionHand.OFF_HAND;
        var pos = ORIGIN;
        level.setRainLevel(1);
        for (int i = 0; i < 128 && !level.isRainingAt(pos); i++) pos = pos.east(16);
        check(level.isRainingAt(pos), "rainy biome for probe");
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        level.setRainLevel(0);
        player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE, 2));
        player.gameMode.useItem(player, level, player.getItemInHand(hand), hand);
        check(player.getItemInHand(hand).getCount() == 2, "collected under clear sky");
        level.setRainLevel(1);
        level.setBlockAndUpdate(pos.above(3), Blocks.STONE.defaultBlockState());
        player.gameMode.useItem(player, level, player.getItemInHand(hand), hand);
        check(player.getItemInHand(hand).getCount() == 2, "collected under roof");
        level.removeBlock(pos.above(3), false);
        level.setBlockAndUpdate(pos.above().south(2), Blocks.STONE.defaultBlockState());
        player.gameMode.useItem(player, level, player.getItemInHand(hand), hand);
        check(player.getItemInHand(hand).getCount() == 2, "collected against wall");
        level.removeBlock(pos.above().south(2), false);
        player.gameMode.useItem(player, level, player.getItemInHand(hand), hand);
        check(player.getItemInHand(hand).is(Items.GLASS_BOTTLE) && player.getItemInHand(hand).getCount() == 1
            && player.getInventory().contains(new ItemStack(ModItems.RAINWATER.get())), "rain stack exchange");
        player.gameMode.useItem(player, level, player.getItemInHand(hand), hand);
        check(player.getItemInHand(hand).is(ModItems.RAINWATER.get()), "last bottle");
        level.setRainLevel(0);
    }

    private static void checkRecipes(ServerLevel level, ServerPlayer player) {
        var inventory = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        inventory.setItem(3, new ItemStack(ModItems.CHICKEN_CLAW.get()));
        inventory.setItem(0, new ItemStack(Items.MUD));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, inventory, level).orElseThrow();
        var output = recipe.assemble(inventory, level.registryAccess());
        check(output.is(ModItems.ZHAOBA.get()) && output.getCount() == 1, "shapeless claw");
        player.initInventoryMenu();
        check(!AdvancementChecks.done(player, "adventure/zhaoba"), "premature zhaoba advancement");
        player.getInventory().setItem(0, output);
        player.inventoryMenu.broadcastChanges();
        check(AdvancementChecks.done(player, "adventure/zhaoba"), "zhaoba inventory advancement");

        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int slot : List.of(0, 1, 2, 6, 7, 8)) grid.setItem(slot, new ItemStack(ModItems.GUABA.get()));
        grid.setItem(3, new ItemStack(ModItems.GLASS_SHARDS.get()));
        grid.setItem(4, new ItemStack(ModItems.RAINWATER.get()));
        grid.setItem(5, new ItemStack(Items.OAK_LOG));
        var charm = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        check(charm.assemble(grid, level.registryAccess()).is(ModItems.SHATTERED_RAIN.get()), "shaped charm recipe");
        grid.setItem(5, new ItemStack(Items.BIRCH_LOG));
        check(!charm.matches(grid, level), "wrong log accepted");
    }

    static void checkReaction(ServerLevel level) {
        var wearer = AccessoryProbe.player(level);
        wearer.moveTo(Vec3.atBottomCenterOf(ORIGIN));
        var area = new AABB(ORIGIN).inflate(8);
        var slots = CuriosApi.getCuriosInventory(wearer).resolve().orElseThrow()
            .getStacksHandler("pinkki").orElseThrow().getStacks();
        var charm = new ItemStack(ModItems.SHATTERED_RAIN.get());
        check(slots.isItemValid(0, charm), "pinkki slot tag");
        Runnable hit = () -> MinecraftForge.EVENT_BUS.post(new LivingDamageEvent(wearer, wearer.damageSources().fall(), 1));
        hit.run();
        check(level.getEntitiesOfClass(ThrownGlassShard.class, area).isEmpty(), "unequipped reaction");
        slots.setStackInSlot(0, charm);
        slots.setStackInSlot(1, charm.copy());
        hit.run();
        var shards = level.getEntitiesOfClass(ThrownGlassShard.class, area);
        check(shards.size() == 4, "four shards per player, got " + shards.size());
        check(shards.stream().map(ThrownGlassShard::getDeltaMovement).distinct().count() == 4, "distinct random rolls");
        for (var shard : shards) {
            var start = shard.position();
            check(shard.getDeltaMovement().y == 0, "horizontal launch");
            for (int tick = 0; tick < 5; tick++) {
                check(!shard.isRemoved(), "short flight");
                shard.tick();
            }
            check(shard.isRemoved() && Math.abs(shard.position().distanceTo(start) - 5) < 0.0001, "five-block flight");
        }
        for (int tick = 0; tick < 59; tick++) wearer.getCooldowns().tick();
        hit.run();
        check(level.getEntitiesOfClass(ThrownGlassShard.class, area).isEmpty(), "early cooldown");
        wearer.getCooldowns().tick();
        hit.run();
        shards = level.getEntitiesOfClass(ThrownGlassShard.class, area);
        check(shards.size() == 4, "three-second cooldown");
        shards.forEach(ThrownGlassShard::discard);

        var first = EntityType.COW.create(level);
        var second = EntityType.COW.create(level);
        first.moveTo(wearer.getX() + 2, wearer.getY(), wearer.getZ());
        second.moveTo(wearer.getX() + 4, wearer.getY(), wearer.getZ());
        level.addFreshEntity(first);
        level.addFreshEntity(second);
        var shard = new ThrownGlassShard(level, wearer, 0);
        level.addFreshEntity(shard);
        for (int i = 0; i < 5 && !shard.isRemoved(); i++) shard.tick();
        var effect = first.getEffect(GuabaPotions.GUABA.get());
        check(shard.isRemoved() && first.getHealth() == first.getMaxHealth() - 6 && effect != null
            && effect.getDuration() == 100 && effect.getAmplifier() == 0, "first target damage and effect");
        check(second.getHealth() == second.getMaxHealth() && !second.hasEffect(GuabaPotions.GUABA.get()), "pierced second target");
        first.discard();
        second.discard();
        var wall = ORIGIN.east(2);
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        var blocked = new ThrownGlassShard(level, wearer, 0);
        level.addFreshEntity(blocked);
        blocked.tick();
        blocked.tick();
        check(blocked.isRemoved(), "wall collision");
        level.removeBlock(wall, false);
        System.out.println("ACCESSORY shattered rain: slot, four shards, range, cooldown, first target, 6 damage, Guaba I 100 ticks, wall PASS");
    }
}
