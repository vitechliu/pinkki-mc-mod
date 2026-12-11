package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.entity.*;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.lucky.GuabaLuckyBlock;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import io.github.vitech.pinkkicore.forge.lucky.LuckyHazards;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

final class LuckyBlockChecks {
    private static final ResourceLocation ID = new ResourceLocation("pinkkicore:guaba_lucky_block");
    private static final BlockPos POS = new BlockPos(8, 210, 8);
    private static final BlockPos BLAST = POS.below(12);
    private static final BlockPos BOLT = BLAST.south(5);

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError("lucky block: " + message);
    }

    static void start(ServerLevel level) throws Exception {
        var opener = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "LuckyOpener"));
        var other = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "LuckyBystander"));
        opener.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        var block = GuabaLuckyBlock.BLOCK.get();
        var grid = new TransientCraftingContainer(opener.inventoryMenu, 3, 3);
        for (int i = 0; i < 9; i++) grid.setItem(i, new ItemStack(ModItems.GUABA.get()));
        grid.setItem(4, new ItemStack(Items.DIAMOND));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var result = recipe.assemble(grid, level.registryAccess());
        check(result.is(block.asItem()) && result.getCount() == 1, "shaped recipe output");
        grid.setItem(4, new ItemStack(Items.COAL));
        check(!recipe.matches(grid, level), "wrong center");
        grid.setItem(4, new ItemStack(Items.DIAMOND));
        grid.setItem(0, ItemStack.EMPTY);
        check(!recipe.matches(grid, level), "missing guaba");

        var outcomes = Class.forName("io.github.vitech.pinkkicore.forge.lucky.LuckyOutcome");
        var draw = outcomes.getDeclaredMethod("draw", int.class);
        var open = outcomes.getDeclaredMethod("open", ServerLevel.class, BlockPos.class, net.minecraft.world.entity.player.Player.class);
        draw.setAccessible(true);
        open.setAccessible(true);
        var counts = new int[7];
        for (int i = 0; i < 100; i++) counts[((Enum<?>) draw.invoke(null, i)).ordinal()]++;
        check(Arrays.equals(counts, new int[]{50,16,12,10,8,3,1}), "ticket weights");

        var floor = POS.below();
        for (var p : BlockPos.betweenClosed(floor.offset(-4,0,-4), floor.offset(4,0,4))) {
            level.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
        }
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(ID);
        var generator = level.getChunkSource().getGenerator();
        check(feature != null && feature.place(level, generator, level.random, POS), "grounded overworld feature");
        level.removeBlock(POS, false);
        level.setBlockAndUpdate(floor, Blocks.WATER.defaultBlockState());
        check(!feature.place(level, generator, level.random, POS), "wet surface");
        level.setBlockAndUpdate(floor, Blocks.ICE.defaultBlockState());
        check(!feature.place(level, generator, level.random, POS), "frozen surface");
        level.removeBlock(floor, false);
        check(!feature.place(level, generator, level.random, POS), "unsupported surface");
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());

        var area = new AABB(POS).inflate(6);
        var tool = new ItemStack(Items.DIAMOND_AXE);
        tool.enchant(Enchantments.SILK_TOUCH, 1);
        tool.setDamageValue(tool.getMaxDamage() - 1);
        opener.setItemInHand(InteractionHand.MAIN_HAND, tool);
        level.setBlockAndUpdate(POS, block.defaultBlockState());
        level.setBlockAndUpdate(POS.north(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        check(level.getBlockState(POS).is(block), "redstone activation");
        Consumer<BlockEvent.BreakEvent> cancel = e -> { if (e.getPos().equals(POS)) e.setCanceled(true); };
        MinecraftForge.EVENT_BUS.addListener(cancel);
        try {
            check(!opener.gameMode.destroyBlock(POS) && level.getBlockState(POS).is(block), "cancelled break");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(cancel);
        }
        opener.gameMode.destroyBlock(POS);
        var silk = level.getEntitiesOfClass(ItemEntity.class, area);
        check(silk.size() == 1 && silk.get(0).getItem().is(block.asItem()) && tool.isEmpty(), "last-use silk touch drops one block");
        silk.forEach(Entity::discard);
        level.removeBlock(POS.north(), false);
        opener.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        boolean receivedReward = false;
        for (int attempt = 0; attempt < 64 && !receivedReward; attempt++) {
            level.setBlockAndUpdate(POS, block.defaultBlockState());
            opener.gameMode.destroyBlock(POS);
            other.gameMode.destroyBlock(POS);
            check(level.isEmptyBlock(POS), "ordinary mining");
            var drops = level.getEntitiesOfClass(ItemEntity.class, area);
            if (drops.isEmpty()) continue;
            check(drops.size() == 1 && drops.get(0).getItem().is(Items.EMERALD)
                && drops.get(0).getItem().getCount() == 1, "fixture reward duplicated or incorrect");
            drops.get(0).discard();
            receivedReward = true;
        }
        check(receivedReward, "real mining never dispatched fixture reward");
        open.invoke(draw.invoke(null, 0), level, POS, opener);
        var reward = level.getEntitiesOfClass(ItemEntity.class, area);
        check(reward.size() == 1 && reward.get(0).getItem().is(Items.EMERALD), "fixture not active");
        reward.get(0).discard();
        open.invoke(draw.invoke(null, 50), level, POS, opener);
        check(opener.getEffect(GuabaPotions.GUABA.get()).getDuration() == 300 && !other.hasEffect(GuabaPotions.GUABA.get()), "guaba target/duration");
        open.invoke(draw.invoke(null, 66), level, POS, opener);
        check(level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(), "fish firework materialized an item");
        open.invoke(draw.invoke(null, 88), level, POS, opener);
        check(opener.getDeltaMovement().y > 1 && opener.hasEffect(MobEffects.SLOW_FALLING)
            && !other.hasEffect(MobEffects.SLOW_FALLING), "flight target/motion");

        for (var old : level.getEntitiesOfClass(Mob.class, area)) old.discard();
        open.invoke(draw.invoke(null, 78), level, POS, opener);
        var frogs = level.getEntitiesOfClass(BingwaEntity.class, area);
        var rivals = level.getEntitiesOfClass(GuabaYingrongEntity.class, area);
        check(frogs.size() == 1 && rivals.size() == 1, "rivals spawn");
        for (int tick = 0; tick < 20 && frogs.get(0).getTarget() == null; tick++) frogs.get(0).tick();
        check(frogs.get(0).getTarget() == rivals.get(0), "frog did not acquire rival");
        rivals.get(0).hurt(level.damageSources().mobAttack(frogs.get(0)), 1);
        check(rivals.get(0).getLastHurtByMob() == frogs.get(0), "rival retaliation source");
        for (var mob : List.<Mob>of(frogs.get(0), rivals.get(0))) {
            mob.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
            check(!level.getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(ModItems.GUABA.get())
                || item.getItem().is(ModItems.THUNDER_GUABA.get()) || item.getItem().is(PinkOreContent.INGOT.get())).isEmpty(), "normal mob death loot");
            level.getEntitiesOfClass(ItemEntity.class, area).forEach(Entity::discard);
        }

        level.setBlockAndUpdate(BOLT.below(), Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(BLAST.below(), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(BLAST.east(), block.defaultBlockState());
        open.invoke(draw.invoke(null, 96), level, BLAST, opener);
        open.invoke(draw.invoke(null, 99), level, BOLT, opener);
        var data = level.getDataStorage();
        String key = "pinkkicore_guaba_lucky_hazards";
        data.save();
        var savedFile = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .resolve("data/" + key + ".dat").toFile();
        var load = LuckyHazards.class.getDeclaredMethod("load", CompoundTag.class);
        load.setAccessible(true);
        data.set(key, (LuckyHazards) load.invoke(null, NbtIo.readCompressed(savedFile).getCompound("data")));
        long start = level.getGameTime();
        int[] bolts = {0};
        boolean[] ignited = {false};
        Consumer<EntityJoinLevelEvent> joined = e -> {
            if (e.getEntity() instanceof LightningBolt bolt && bolt.blockPosition().equals(BOLT)) {
                check(level.getGameTime() - start == 40, "lightning timing");
                bolts[0]++;
            }
        };
        MinecraftForge.EVENT_BUS.addListener(joined);
        MinecraftForge.EVENT_BUS.addListener(new Consumer<TickEvent.ServerTickEvent>() {
            public void accept(TickEvent.ServerTickEvent event) {
                if (event.phase != TickEvent.Phase.END) return;
                long elapsed = level.getGameTime() - start;
                try {
                    ignited[0] |= level.getBlockState(BOLT).is(Blocks.FIRE);
                    if (elapsed < 60) check(level.getBlockState(BLAST.below()).is(Blocks.DIRT), "early blast");
                    if (elapsed == 60) check(level.isEmptyBlock(BLAST.below()), "missing blast at original spot");
                    if (elapsed != 80) return;
                    check(bolts[0] == 1 && ignited[0] && level.isEmptyBlock(BLAST.east()), "lightning ignition or explosion removal");
                    data.save();
                    var root = NbtIo.readCompressed(savedFile);
                    check(root.getCompound("data").getList("Pending", Tag.TAG_COMPOUND).isEmpty(), "events replay after save");
                    System.out.println("WORKBENCH Lucky block: 100 tickets, real mining, fixture loot, rivals, surface rules and saved 40/60-tick hazards PASS");
                    System.out.println("WORKBENCH_PROBE PASS");
                } catch (Throwable t) {
                    t.printStackTrace();
                    System.out.println("WORKBENCH_PROBE FAIL " + t);
                }
            }
        });
    }
}
