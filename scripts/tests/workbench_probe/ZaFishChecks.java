package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.entity.ThrownGuabaZaFish;
import io.github.vitech.pinkkicore.forge.item.GuabaFishDrops;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class ZaFishChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void run(ServerLevel level) {
        Vec3 start = new Vec3(8.5, 160, 8.5);
        var player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "FishTester"));
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        player.moveTo(start);
        level.addNewPlayer(player);
        var raw = new ItemStack(ModItems.ZA_FISH.get());
        var cooked = new ItemStack(ModItems.COOKED_ZA_FISH.get());
        check(raw.getFoodProperties(player).getNutrition() == 2 && cooked.getFoodProperties(player).getNutrition() == 4,
            "fish food values");
        var ingredients = new SimpleContainer(raw);
        var recipes = level.getRecipeManager();
        for (var type : java.util.List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            check(recipes.getAllRecipesFor(type).stream().anyMatch(r -> r.matches(ingredients, level)
                && r.assemble(ingredients, level.registryAccess()).is(cooked.getItem())), "cooked fish missing: " + type);
        }
        var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
        grid.setItem(1, raw);
        grid.setItem(2, new ItemStack(ModItems.GUABA.get()));
        var result = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        check(result.is(ModItems.GUABA_ZA_FISH.get()) && result.getCount() == 16, "crafting fish batch");

        var table = level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING);
        var hook = new FishingHook(player, level, 0, 0);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, hook)
            .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
            .withParameter(LootContextParams.ORIGIN, start).create(LootContextParamSets.FISHING);
        int catches = 0;
        for (int i = 0; i < 5000; i++) {
            var loot = table.getRandomItems(params, 121L + i);
            check(loot.size() == 1, "unexpected bonus fishing drop");
            if (loot.get(0).is(raw.getItem())) catches++;
        }
        check(catches > 850 && catches < 1150, "unexpected fishing rate: " + catches);

        var node = level.getServer().getAdvancements().getAdvancement(new ResourceLocation("pinkkicore:adventure/za_fish_impact"));
        var advancement = player.getAdvancements();
        player.setItemInHand(InteractionHand.MAIN_HAND, result);
        check(!advancement.getOrStartProgress(node).isDone(), "fish advancement before use");
        var area = new AABB(BlockPos.containing(start)).inflate(6);
        check(result.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "use fish");
        var thrown = level.getEntitiesOfClass(ThrownGuabaZaFish.class, area);
        check(result.getCount() == 15 && thrown.size() == 1 && advancement.getOrStartProgress(node).isDone(), "first throw");
        level.setBlockAndUpdate(BlockPos.containing(start).south(2), Blocks.STONE.defaultBlockState());
        hit(level, thrown.get(0), start, area, null);
        level.removeBlock(BlockPos.containing(start).south(2), false);
        for (var type : java.util.List.of(EntityType.BLAZE, EntityType.COW)) {
            var target = type.create(level);
            target.moveTo(start.add(0, 0, 2));
            level.addFreshEntity(target);
            var fish = new ThrownGuabaZaFish(level, player);
            level.addFreshEntity(fish);
            hit(level, fish, start, area, target);
            target.discard();
        }
        level.removePlayerImmediately(player, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        System.out.println("WORKBENCH Za fish: " + catches + "/5000 catches; food, cooking, both recipes, first throw,"
            + " block/cow/blaze drops and damage PASS");
    }

    private static void hit(ServerLevel level, ThrownGuabaZaFish fish, Vec3 start, AABB area, LivingEntity target) {
        float health = target == null ? 0 : target.getHealth();
        fish.setPos(start.add(0, 0.5, 0));
        fish.setDeltaMovement(0, 0, 3);
        fish.tick();
        check(fish.isRemoved(), "fish missed " + target);
        if (target != null) check(target.getHealth() == health - (target.getType() == EntityType.BLAZE ? 3 : 0), "snowball damage");
        var drops = level.getEntitiesOfClass(ItemEntity.class, area);
        check(drops.size() >= 1 && drops.size() <= 3, "drop count " + drops.size());
        for (var drop : drops) {
            check(drop.position().z > start.z + 1 && drop.getItem().getCount() == 1
                && GuabaFishDrops.POOL.stream().anyMatch(e -> drop.getItem().is(e.item().get())), "drop position or item");
            drop.discard();
        }
    }
}
