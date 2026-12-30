package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.JiaochouCat;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;

import static pinkkicore.test.AccessoryProbe.check;

final class CatPursuitChecks {
    private static final String COUNT = "pinkkicore:cat_kills";
    private static final BlockPos FLOOR = new BlockPos(16, 240, 16);
    private static final AABB AREA = new AABB(FLOOR).inflate(48);

    private static List<JiaochouCat> cats(ServerLevel level, LivingEntity quarry) {
        return level.getEntitiesOfClass(JiaochouCat.class, AREA, cat -> cat.isAlive() && quarry.getUUID().equals(cat.quarry()));
    }

    private static ServerPlayer player(ServerLevel level) {
        var p = AccessoryProbe.player(level);
        p.moveTo(16.5, 241, 16.5, 0, 0);
        level.addNewPlayer(p);
        return p;
    }

    private static CompoundTag data(LivingEntity entity) {
        return entity instanceof Player ? entity.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG) : entity.getPersistentData();
    }

    private static void killCat(ServerLevel level, LivingEntity actor, int roll) {
        var cat = EntityType.CAT.create(level);
        cat.moveTo(actor.position());
        level.addFreshEntity(cat);
        long seed = 0;
        while (RandomSource.create(seed).nextInt(20) != roll) seed++;
        level.random.setSeed(seed);
        cat.die(level.damageSources().mobAttack(actor));
        cat.discard();
    }

    private static void correctStats(JiaochouCat cat, int value) {
        check(Math.abs(cat.getMaxHealth() - (10 + 0.2 * value)) < 0.001, "max HP at " + value);
        check(Math.abs(cat.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) - (2 + 0.1 * value)) < 0.001, "damage at " + value);
        check(Math.abs(cat.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) - 0.3 * Math.min(3, 1 + value * 0.1)) < 0.001, "speed at " + value);
    }

    private static void checkSpawnEggs(ServerLevel level, ServerPlayer player) {
        var floor = FLOOR.offset(3, 0, 0);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(floor.above()), Direction.UP, floor, false);
        int checked = 0;
        for (var type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            var id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (!id.getNamespace().equals("pinkkicore") || type.getCategory() == MobCategory.MISC) continue;
            var egg = ForgeSpawnEggItem.fromEntityType(type);
            if (type == ModEntities.LITTLE_WHITE_RAT.get() || type == ModEntities.WHITE_SAINT_EMPEROR.get()
                || type == io.github.vitech.pinkkicore.forge.sunseed.Sunseed.SPECTER.get()
                || type == io.github.vitech.pinkkicore.forge.zone.Zone.SNAKE.get()
                || type == io.github.vitech.pinkkicore.forge.zone.Zone.SPACE.get()) {
                check(egg == null, "unexpected encounter egg for " + id);
                continue;
            }
            check(egg != null && ForgeRegistries.ITEMS.getKey(egg).equals(new ResourceLocation(id.getNamespace(), id.getPath() + "_spawn_egg")), "egg for " + id);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(egg));
            var result = egg.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            var mobs = level.getEntitiesOfClass(Mob.class, new AABB(floor.above()).inflate(1), mob -> mob.getType() == type);
            check(result.consumesAction() && mobs.size() == 1, "egg placement for " + id);
            var mob = mobs.get(0);
            if (mob instanceof JiaochouCat cat) {
                cat.hurt(level.damageSources().playerAttack(player), 1);
                cat.setTarget(player);
                cat.tick();
                check(cat.quarry() == null && cat.getTarget() == null && cat.getMaxHealth() == 10, "egg cat aggro");
                var saved = cat.saveWithoutId(new CompoundTag());
                cat.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
                var restored = ModEntities.JIAOCHOU_CAT.get().create(level);
                restored.load(saved);
                check(level.addFreshEntity(restored), "egg cat reload");
                restored.tick();
                check(restored.isAlive() && restored.quarry() == null && restored.getTarget() == null, "reloaded egg cat aggro");
                restored.discard();
            } else {
                mob.discard();
            }
            checked++;
        }
        System.out.println("ACCESSORY spawn egg placement for " + checked + " mobs and passive egg cat PASS");
    }

    static void run(ServerLevel level) {
        for (BlockPos pos : BlockPos.betweenClosed(FLOOR.offset(-5,0,-5), FLOOR.offset(5,0,5))) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }
        var actor = player(level);
        checkSpawnEggs(level, actor);
        var first = player(level);
        killCat(level, first, 1);
        check(cats(level, first).isEmpty() && data(first).getLong(COUNT) == 1, "5% rejection");
        killCat(level, actor, 0);
        var pursuer = cats(level, actor).get(0);
        correctStats(pursuer, 1);
        check(AdvancementChecks.done(actor, "special/jiaochou_cat") && !AdvancementChecks.done(first, "special/jiaochou_cat"), "spawn advancement");
        var bystander = ModEntities.GUABA_YINGRONG.get().create(level);
        bystander.moveTo(actor.position());
        level.addFreshEntity(bystander);
        pursuer.tick();
        check(pursuer.getTarget() == actor && pursuer.targetSelector.getAvailableGoals().isEmpty(), "quarry lock");
        bystander.discard();
        data(actor).putLong(COUNT, 9);
        killCat(level, actor, 10);
        check(cats(level, actor).size() == 1, "50% rejection");
        data(actor).putLong(COUNT, 9);
        killCat(level, actor, 9);
        check(cats(level, actor).size() == 2 && data(actor).getLong(COUNT) == 10, "50% success");
        correctStats(cats(level, actor).stream().filter(c -> c != pursuer).findFirst().orElseThrow(), 10);
        data(actor).putLong(COUNT, 19);
        killCat(level, actor, 19);
        killCat(level, actor, 19);
        check(cats(level, actor).size() == 4 && data(actor).getLong(COUNT) == 21, "guaranteed cats");
        for (int value : new int[]{20, 30}) {
            var cat = ModEntities.JIAOCHOU_CAT.get().create(level);
            cat.begin(actor, value);
            correctStats(cat, value);
        }
        var saved = pursuer.saveWithoutId(new CompoundTag());
        saved.putLong("NextDistanceCheck", level.getGameTime());
        pursuer.load(saved);
        pursuer.moveTo(27, 241, 16, 0, 0);
        pursuer.tick();
        check(pursuer.distanceToSqr(actor) <= 25, "20s teleport");
        var arrival = pursuer.position();
        pursuer.tick();
        check(pursuer.position().distanceToSqr(arrival) < 1, "unexpected second teleport");
        var zombie = EntityType.ZOMBIE.create(level);
        zombie.moveTo(actor.position());
        killCat(level, zombie, 0);
        check(data(zombie).getLong(COUNT) == 0, "vanilla mob counted");
        var frog = ModEntities.BINGWA.get().create(level);
        frog.moveTo(18, 241, 16, 0, 0);
        level.addFreshEntity(frog);
        killCat(level, frog, 0);
        check(data(frog).getLong(COUNT) == 1 && cats(level, frog).size() == 1, "mod mob missing pursuit");
        int[] blasts = {0};
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), first.connection.connection, first) {
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet) {
                if (packet instanceof net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket particles
                    && particles.getParticle() == net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER) blasts[0]++;
                super.send(packet);
            }
        };
        pursuer.hurt(level.damageSources().playerAttack(actor), 1000);
        for (int tick = 0; tick < 20; tick++) pursuer.tick();
        check(blasts[0] == 1 && pursuer.isRemoved(), "expected one visual explosion at end of death animation");
        var drops = level.getEntitiesOfClass(ItemEntity.class, AREA, item -> item.getItem().is(ModItems.SORROW_TEAR.get()));
        check(drops.size() == 1 && drops.get(0).getItem().getCount() == 1 && data(actor).getLong(COUNT) == 21, "fixed drop and no recursion");
        check(cats(level, actor).size() == 3 && frog.getHealth() == frog.getMaxHealth() && level.getBlockState(FLOOR).is(Blocks.STONE), "visual death affected world");
        drops.get(0).discard();

        var original = cats(level, actor).get(0);
        original.setHealth(4);
        CompoundTag catTag = original.saveWithoutId(new CompoundTag());
        CompoundTag playerTag = actor.saveWithoutId(new CompoundTag());
        level.removePlayerImmediately(actor, Entity.RemovalReason.UNLOADED_WITH_PLAYER);
        original.tick();
        check(original.getTarget() == null && original.getHealth() == 4, "logout pause");
        original.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        var restored = ModEntities.JIAOCHOU_CAT.get().create(level);
        restored.load(catTag);
        check(level.addFreshEntity(restored), "reload original cat");
        var nether = level.getServer().getLevel(Level.NETHER);
        var away = AccessoryProbe.player(nether, actor.getUUID());
        away.load(playerTag);
        nether.addNewPlayer(away);
        restored.tick();
        check(restored.getTarget() == null && restored.quarry().equals(away.getUUID()), "cross-dimension pause");
        nether.removePlayerImmediately(away, Entity.RemovalReason.CHANGED_DIMENSION);
        var returned = AccessoryProbe.player(level, actor.getUUID());
        returned.load(playerTag);
        level.addNewPlayer(returned);
        restored.tick();
        check(data(returned).getLong(COUNT) == 21 && restored.getTarget() == returned && restored.getHealth() == 4
            && restored.getUUID().equals(original.getUUID()) && cats(level, returned).size() == 3, "restore UUID/HP and original pursuit");

        restored.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        level.removePlayerImmediately(returned, Entity.RemovalReason.CHANGED_DIMENSION);
        away = AccessoryProbe.player(nether, actor.getUUID());
        away.load(playerTag);
        nether.addNewPlayer(away);
        away.die(nether.damageSources().generic());
        check(cats(level, actor).isEmpty() && cats(level, frog).size() == 1, "other-dimension death cleanup/isolation");
        var stale = ModEntities.JIAOCHOU_CAT.get().create(level);
        stale.load(catTag);
        level.addFreshEntity(stale);
        stale.tick();
        check(stale.isRemoved(), "unloaded cat revived after target death");
        var respawn = AccessoryProbe.player(level, actor.getUUID());
        respawn.restoreFrom(away, false);
        check(data(respawn).getLong(COUNT) == 21, "respawn lost score");
        frog.die(level.damageSources().generic());
        check(cats(level, frog).isEmpty() && level.getEntitiesOfClass(ItemEntity.class, AREA,
            item -> item.getItem().is(ModItems.SORROW_TEAR.get())).isEmpty(), "cleanup dropped tears");
        check(blasts[0] == 1, "cleanup emitted explosion");
        recipe(level);
        level.removePlayerImmediately(first, Entity.RemovalReason.DISCARDED);
        nether.removePlayerImmediately(away, Entity.RemovalReason.DISCARDED);
        System.out.println("ACCESSORY cat pursuit: thresholds, three actors, lock, teleport, fixed loot, UUID/HP restore, dimension and death cleanup PASS");
    }

    private static void recipe(ServerLevel level) {
        var recipe = (CraftingRecipe)level.getRecipeManager().byKey(new ResourceLocation("pinkkicore", "cat_lover")).orElseThrow();
        var menu = new AbstractContainerMenu(null, -1) {
            public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
            public boolean stillValid(Player p) { return true; }
        };
        var grid = new TransientCraftingContainer(menu, 3, 3);
        for (int slot : new int[]{1,3,5,7}) grid.setItem(slot, new ItemStack(ModItems.GUABA.get()));
        grid.setItem(4, new ItemStack(ModItems.SORROW_TEAR.get()));
        check(recipe.matches(grid, level) && recipe.assemble(grid, level.registryAccess()).is(ModItems.CAT_LOVER.get()), "cat lover crafting");
        grid.setItem(0, grid.removeItemNoUpdate(1));
        check(!recipe.matches(grid, level), "wrong layout accepted");
    }

    // The harness starts another JVM against the same isolated world after a normal stop.
    private static final java.io.File RESTART_IDS = new java.io.File("cat-probe-ids.dat");

    static void prepareRestart(ServerLevel level) throws java.io.IOException {
        var actor = player(level);
        killCat(level, actor, 0);
        var cat = cats(level, actor).get(0);
        BlockPos far = FLOOR.offset(2056, 0, 8);
        for (BlockPos pos : BlockPos.betweenClosed(far.offset(-4,0,-4), far.offset(4,0,4))) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }
        actor.moveTo(far.getX() + 0.5, far.getY() + 1, far.getZ() + 0.5, 0, 0);
        cat.moveTo(far.getX() + 2.5, far.getY() + 1, far.getZ() + 0.5, 0, 0);
        cat.tick();
        cat.setHealth(4);
        var ids = new CompoundTag();
        ids.putUUID("Player", actor.getUUID());
        ids.putUUID("Cat", cat.getUUID());
        net.minecraft.nbt.NbtIo.writeCompressed(ids, RESTART_IDS);
        level.getServer().getPlayerList().remove(actor);
        System.out.println("ACCESSORY saved player logout and wounded cat in remote chunk");
    }

    static void verifyRestart(ServerLevel level) throws java.io.IOException {
        var ids = net.minecraft.nbt.NbtIo.readCompressed(RESTART_IDS);
        var actor = AccessoryProbe.player(level, ids.getUUID("Player"));
        check(level.getServer().getPlayerList().load(actor) != null && data(actor).getLong(COUNT) == 1, "saved player count");
        actor.moveTo(16.5, 241, 16.5, 0, 0);
        level.addNewPlayer(actor);
        check(level.getEntity(ids.getUUID("Cat")) == null, "remote cat chunk already loaded");
        long started = level.getGameTime();
        boolean[] recalled = {false};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent event) -> {
            if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || actor.isRemoved()) return;
            try {
                if (level.getEntity(ids.getUUID("Cat")) instanceof JiaochouCat cat && cat.distanceToSqr(actor) <= 25) {
                    check(cat.getHealth() == 4 && cat.getTarget() == actor && cats(level, actor).size() == 1, "restored cat identity/health/target");
                    recalled[0] = true;
                }
                if (recalled[0] && actor.getHealth() < actor.getMaxHealth()) {
                    level.removePlayerImmediately(actor, Entity.RemovalReason.DISCARDED);
                    YueTianHanChecks.afterRestart(level);
                    System.out.println("ACCESSORY cold restart and remote chunk recall: same wounded cat, permanent count and resumed melee PASS");
                    System.out.println("ACCESSORY_PROBE PASS");
                } else {
                    check(level.getGameTime() - started < 900, "remote cat failed to resume after restart");
                }
            } catch (Throwable error) {
                level.removePlayerImmediately(actor, Entity.RemovalReason.DISCARDED);
                error.printStackTrace();
                System.out.println("ACCESSORY_PROBE FAIL " + error);
            }
        });
    }

    static void withCurios(ServerLevel level) {
        var actor = player(level);
        var equipped = CuriosApi.getCuriosInventory(actor).resolve().orElseThrow().getStacksHandler("pinkki").orElseThrow().getStacks();
        var stack = new ItemStack(ModItems.CAT_LOVER.get());
        actor.getInventory().add(stack.copy());
        killCat(level, actor, 0);
        check(cats(level, actor).size() == 1, "backpack prevented spawn");
        data(actor).putLong(COUNT, 20);
        double speed = actor.getAttributeValue(Attributes.MOVEMENT_SPEED);
        for (int cycle = 0; cycle < 2; cycle++) {
            equipped.setStackInSlot(0, stack.copy());
            AccessoryProbe.CuriosChecks.tick(actor);
            check(Math.abs(actor.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.1) < 0.00001, "speed while worn");
            killCat(level, actor, 0);
            check(cats(level, actor).size() == 1 && data(actor).getLong(COUNT) == 21 + cycle, "wearing immunity/count");
            equipped.setStackInSlot(0, ItemStack.EMPTY);
            AccessoryProbe.CuriosChecks.tick(actor);
            check(actor.getAttributeValue(Attributes.MOVEMENT_SPEED) == speed, "speed after removal");
        }
        killCat(level, actor, 19);
        check(cats(level, actor).size() == 2, "missing pursuit after removal");
        for (var cat : cats(level, actor)) cat.discard();
        level.removePlayerImmediately(actor, Entity.RemovalReason.DISCARDED);
        System.out.println("ACCESSORY cat lover: equipment, modifier, immunity, counting and unequip PASS");
    }
}
