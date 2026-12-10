package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.juicer.InkJuicer;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayerFactory;

final class InkPastaChecks {
    private static final BlockPos SHORE = new BlockPos(208, 63, 96);
    private static final BlockPos MACHINE = new BlockPos(128, 101, 130);

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void run(ServerLevel level, ServerPlayer player) {
        checkLoot(level);
        checkGifts(level, player);
        checkMachine(level, player);
        checkCoast(level, player);
    }

    private static void checkLoot(ServerLevel level) {
        var mob = ModEntities.INK_PASTA.get().create(level);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, mob)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(SHORE))
            .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().genericKill()).create(LootContextParamSets.ENTITY);
        var table = level.getServer().getLootData().getLootTable(mob.getType().getDefaultLootTable());
        int[] counts = new int[4];
        for (int i = 1; i <= 4000; i++) {
            int mask = 0;
            for (ItemStack item : table.getRandomItems(params, i * 1009L)) {
                int bit = item.is(Items.INK_SAC) ? 1 : item.is(ModItems.GUABA.get()) ? 2 : 0;
                check(bit != 0 && (mask & bit) == 0 && item.getCount() == 1, "Unexpected loot " + item);
                mask |= bit;
            }
            counts[mask]++;
        }
        for (int count : counts) check(count > 850 && count < 1150, "biased loot " + Arrays.toString(counts));
        System.out.println("WILDLIFE ink pasta loot none/ink/guaba/both " + Arrays.toString(counts));
    }

    private static void checkGifts(ServerLevel level, ServerPlayer player) {
        var mob = ModEntities.INK_PASTA.get().create(level);
        var saved = mob.saveWithoutId(new CompoundTag());
        saved.remove("CustomName");
        saved.remove("CustomNameVisible");
        mob.load(saved);
        check(mob.hasCustomName() && mob.isCustomNameVisible(), "legacy name");
        mob.setCustomName(Component.literal("Beach friend"));
        mob.setCustomNameVisible(false);
        mob.load(mob.saveWithoutId(new CompoundTag()));
        check(mob.getCustomName().getString().equals("Beach friend") && !mob.isCustomNameVisible(), "custom name");
        player.setGameMode(GameType.SURVIVAL);
        mob.setPos(126, 101, 128);
        level.addFreshEntity(mob);
        mob.getRandom().setSeed(608720L);
        var zone = mob.getBoundingBox().inflate(3);
        int guabas = 0, delayTotal = 0;
        float health = player.getHealth();
        for (int i = 0; i < 256; i++) {
            var tag = mob.saveWithoutId(new CompoundTag());
            tag.putInt("GiftSeconds", 1);
            mob.load(tag);
            mob.tickCount = 20;
            mob.tick();
            var gifts = level.getEntitiesOfClass(ItemEntity.class, zone);
            check(gifts.size() == 1, "gift count " + gifts.size());
            var gift = gifts.get(0);
            check(gift.getItem().getCount() == 1 && gift.getDeltaMovement().x > 0, "throw toward player");
            if (gift.getItem().is(ModItems.GUABA.get())) guabas++;
            else check(gift.getItem().is(Items.INK_SAC), "non-gift");
            gift.setNoPickUpDelay();
            gift.playerTouch(player);
            check(!gift.isAlive() && player.getHealth() == health, "pickup/harm");
            player.getInventory().clearContent();
            int delay = mob.saveWithoutId(new CompoundTag()).getInt("GiftSeconds");
            check(delay >= 180 && delay <= 300, "gift cooldown");
            delayTotal += delay;
        }
        check(guabas > 95 && guabas < 161, "gift distribution " + guabas);
        int calmDelay = mob.saveWithoutId(new CompoundTag()).getInt("GiftSeconds");
        player.setLastHurtMob(mob);
        mob.tickCount = 20;
        mob.tick();
        check(mob.saveWithoutId(new CompoundTag()).getInt("GiftSeconds") == calmDelay, "gift timer with fighting player");
        player.setLastHurtMob(null);
        check(mob.hurt(level.damageSources().playerAttack(player), 1), "player hit rejected");
        // All samples run inside one server tick. Explicitly run the full target selector
        // because vanilla otherwise gates acquisition on server-tick parity.
        mob.targetSelector.tick();
        check(mob.getTarget() == player, "no retaliation");
        int before = mob.saveWithoutId(new CompoundTag()).getInt("GiftSeconds");
        mob.tickCount = 40;
        mob.tick();
        check(before == mob.saveWithoutId(new CompoundTag()).getInt("GiftSeconds"), "gift timer in combat");
        mob.discard();
        System.out.println("WILDLIFE ink pasta pickup, names, retaliation PASS; guaba " + guabas + "/256, mean seconds " + delayTotal / 256.0);
    }

    private static void checkMachine(ServerLevel level, ServerPlayer player) {
        var second = FakePlayerFactory.get(level, new GameProfile(UUID.fromString("d8a9c64a-ba89-4a26-96d3-000000000001"), "InkProbeTwo"));
        for (Direction face : Direction.Plane.HORIZONTAL) {
            var state = InkJuicer.BLOCK.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, face);
            level.setBlockAndUpdate(MACHINE, state);
            var machine = level.getBlockEntity(MACHINE, InkJuicer.CONTENTS.get()).orElseThrow();
            var hit = new BlockHitResult(Vec3.atCenterOf(MACHINE), face, MACHINE, false);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GUABA.get(), 64));
            for (int i = 0; i < 63; i++) state.use(level, player, InteractionHand.MAIN_HAND, hit);
            second.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GUABA.get(), 2));
            state.use(level, second, InteractionHand.MAIN_HAND, hit);
            state.use(level, player, InteractionHand.MAIN_HAND, hit);
            check(player.getMainHandItem().getCount() == 1 && second.getMainHandItem().getCount() == 1, "last slot race");
            var ticker = state.getTicker(level, InkJuicer.CONTENTS.get());
            var zone = new AABB(MACHINE).inflate(1);
            for (int t = 1; t <= 120; t++) {
                if (t == 45) {
                    var data = machine.saveWithFullMetadata();
                    level.removeBlockEntity(MACHINE);
                    machine = (io.github.vitech.pinkkicore.forge.juicer.JuicerContents) BlockEntity.loadStatic(MACHINE, state, data);
                    level.setBlockEntity(machine);
                }
                ticker.tick(level, MACHINE, state, machine);
                var ink = level.getEntitiesOfClass(ItemEntity.class, zone, e -> e.getItem().is(Items.INK_SAC));
                check(ink.size() == (t % 60 == 0 ? 1 : 0), "60 tick cycle " + t);
                for (ItemEntity e : ink) {
                    check(e.getDeltaMovement().dot(Vec3.atLowerCornerOf(face.getNormal())) > 0.1, "spout direction");
                    e.discard();
                }
            }
            check(machine.saveWithoutMetadata().getInt("Guaba") == 62, "stock after cycles");
            level.removeBlock(MACHINE, false);
            var drops = level.getEntitiesOfClass(ItemEntity.class, zone, e -> e.getItem().is(ModItems.GUABA.get()));
            check(drops.stream().mapToInt(e -> e.getItem().getCount()).sum() == 62, "broken machine lost inventory");
            drops.forEach(Entity::discard);
        }
        System.out.println("WILDLIFE juicer 4 directions, 2 players/last slot, 60/120 ticks, NBT reload, break drops PASS");
    }

    private static boolean allowed(ServerLevel level, BlockPos pos, RandomSource random) {
        return SpawnPlacements.checkSpawnRules(ModEntities.INK_PASTA.get(), level, MobSpawnType.NATURAL, pos, random);
    }

    private static void checkCoast(ServerLevel level, ServerPlayer observer) {
        var commands = level.getServer().getCommands();
        var source = level.getServer().createCommandSourceStack().withSuppressedOutput();
        var random = RandomSource.create(9317L);
        for (int x = 10; x <= 15; x++) for (int z = 3; z <= 8; z++) {
            level.setChunkForced(x, z, true);
            for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++)
                level.setBlockAndUpdate(new BlockPos(16*x+dx, 62, 16*z+dz), Blocks.SAND.defaultBlockState());
        }
        for (int i = 0; i < 50; i++) check(!allowed(level, SHORE, random), "plains accepted");
        for (String biome : new String[]{"deep_ocean", "ocean", "beach"}) {
            for (int x = 160; x < 256; x += 32) for (int z = 48; z < 144; z += 32) {
                commands.performPrefixedCommand(source, "fillbiome " + x + " 56 " + z + " " + (x+31) + " 71 " + (z+31) + " minecraft:" + biome);
            }
            int count = 0;
            for (int i = 0; i < 300; i++) if (allowed(level, SHORE, random)) count++;
            check(count > 70 && count < 140, "land in " + biome + " accepted " + count);
            level.setBlockAndUpdate(SHORE, Blocks.WATER.defaultBlockState());
            for (int i = 0; i < 50; i++) {
                check(!allowed(level, SHORE.above(), random), "open water accepted");
                check(!allowed(level, SHORE, random), "submerged ground accepted");
            }
            level.setBlockAndUpdate(SHORE, Blocks.AIR.defaultBlockState());
        }
        observer.setPos(245, 63, 96);
        int pasta = 0, turtles = 0, pastaSuccess = 0, turtleSuccess = 0;
        level.random.setSeed(87215);
        var zone = new AABB(SHORE).inflate(49, 6, 49);
        for (int i = 0; i < 500; i++) {
            NaturalSpawner.spawnCategoryForPosition(MobCategory.CREATURE, level, SHORE);
            var spawned = level.getEntitiesOfClass(Mob.class, zone);
            int p = 0, t = 0;
            for (Mob mob : spawned) {
                if (mob.getType() == ModEntities.INK_PASTA.get()) p++;
                if (mob.getType() == EntityType.TURTLE) t++;
                mob.discard();
            }
            if (p > 0) pastaSuccess++;
            if (t > 0) turtleSuccess++;
            pasta += p; turtles += t;
        }
        observer.setPos(128, 101, 128);
        System.out.println("WILDLIFE 500 beach spawn calls; ink pasta " + pastaSuccess + " successful, " + pasta
            + " individuals; turtles " + turtleSuccess + " successful, " + turtles + " individuals");
        check(pasta > 0 && pasta < turtles, "beach natural density");
    }
}
