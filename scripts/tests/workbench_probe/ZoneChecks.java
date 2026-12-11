package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.zone.Zone;
import io.github.vitech.pinkkicore.forge.zone.ZoneBoss;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

final class ZoneChecks {
    private static void check(boolean ok, String message) {
        if (!ok)
            throw new AssertionError("Zone: " + message);
    }

    static void run(ServerLevel overworld) {
        var zone = overworld.getServer().getLevel(Zone.LEVEL);
        check(zone != null, "dimension loaded");
        var pos = new BlockPos(-17, 50, 11);
        for (int y = 0; y < 50; y++) check(zone.getBlockState(pos.atY(y)).is(Zone.FRAGMENT.get()), "flat layer " + y);
        check(zone.isEmptyBlock(pos) && zone.getDayTime() == 6000, "daylight and open sky");
        check(Zone.ART.get().getWidth() == 32 && Zone.ART.get().getHeight() == 32, "2x2 art");

        var player =
            new ServerPlayer(overworld.getServer(), overworld, new GameProfile(UUID.randomUUID(), "ZoneTester"));
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(overworld.getServer(), connection, player);
        overworld.setBlockAndUpdate(pos.atY(153), Blocks.STONE.defaultBlockState());
        player.moveTo(-16.5, 154, 11.5, 0, 0);
        overworld.addNewPlayer(player);
        player.initInventoryMenu();
        player.getInventory().setItem(1, new ItemStack(Zone.OWNER.get()));
        player.inventoryMenu.broadcastChanges();
        check(done(player, "owner_badge") && !done(player, "entered_zone") && !done(player, "zone_soul"),
            "badge can be acquired before visiting the dimension");
        player.getInventory().setItem(1, new ItemStack(Zone.SOUL.get()));
        player.inventoryMenu.broadcastChanges();
        check(done(player, "zone_soul") && !done(player, "summoned_zone_ouroboros"), "soul can be acquired independently");
        var hand = InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, new ItemStack(Zone.CALL.get()));
        Zone.CALL.get().use(overworld, player, hand);
        check(!done(player, "summoned_zone_ouroboros"), "unsuccessful call in overworld");
        var wall = player.blockPosition().north();
        for (int dx=-2; dx<=2; dx++)
            for (int dy=-1; dy<=2; dy++) overworld.setBlockAndUpdate(wall.offset(dx,dy,0),Blocks.STONE.defaultBlockState());
        player.setItemInHand(hand,new ItemStack(Zone.PICTURE.get()));
        var clickWall = new net.minecraft.world.phys.BlockHitResult(wall.getCenter(),net.minecraft.core.Direction.SOUTH,wall,false);
        check(Zone.PICTURE.get().useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,clickWall)).consumesAction(),"hang painting on wall");
        var picture = overworld.getEntitiesOfClass(io.github.vitech.pinkkicore.forge.zone.ZoneTravel.Picture.class,
            new AABB(wall).inflate(4)).stream().findFirst().orElseThrow();
        check(picture.getVariant().value()==Zone.ART.get(),"placed correct painting variant");
        check(!done(player, "entered_zone"), "hanging the painting does not grant entry");
        zone.setBlockAndUpdate(pos.above(4), Blocks.STONE.defaultBlockState());
        picture.interact(player, hand);
        check(player.level() == zone && player.blockPosition().equals(pos), "prefer ground beneath building");
        check(done(player, "entered_zone"), "dimension change grants entry");
        check(player.getItemInHand(hand).is(Zone.EXIT.get()), "entry gives exit picture");
        Zone.EXIT.get().use(zone, player, hand);
        check(player.level() == overworld && player.getBlockY() == 154 && player.getItemInHand(hand).isEmpty(),
            "entry height retained and card consumed");

        for (int y = 0; y <= 54; y++) zone.removeBlock(pos.atY(y), false);
        for (int slot = 0; slot < 36; slot++) player.getInventory().setItem(slot, new ItemStack(Blocks.STONE, 64));
        picture.interact(player, hand);
        check(player.level() == zone && player.blockPosition().equals(pos), "void landing");
        check(zone.getBlockState(pos.below()).is(Zone.FRAGMENT.get()), "fallback platform");
        check(zone.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2))
                  .stream()
                  .anyMatch(e -> e.getItem().is(Zone.EXIT.get())),
            "full inventory drop");
        player.setYRot(90);
        player.setItemInHand(hand, new ItemStack(Zone.CALL.get(), 2));
        var call = Zone.CALL.get().use(zone, player, hand);
        check(call.getResult().consumesAction(),
            "summon in clear terrain: " + player.blockPosition() + ", " + player.getYRot() + ", "
                + zone.getDifficulty());
        Zone.CALL.get().use(zone, player, hand);
        check(done(player, "summoned_zone_ouroboros"), "successful summoner receives advancement");
        check(player.getItemInHand(hand).getCount() == 1, "single challenge and no failed consumption");
        var box = new AABB(pos).inflate(32);
        var boss = zone.getEntitiesOfClass(ZoneBoss.class, box).get(0);
        check(!boss.addEffect(new MobEffectInstance(Zone.TRANCE.get(), 200)), "snake trance immunity");
        for (int phase = 1; phase <= 3; phase++) {
            check(boss.phase() == phase, "stage " + phase);
            for (int i = 0; i < 61; i++) boss.tick();
            if (phase == 2) {
                boss.invulnerableTime=0;
                boss.hurt(zone.damageSources().playerAttack(player),100);
                var state=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                check(Math.abs(state.getFloat("ZoneHealth")-1990)<0.01,"initial 90 percent damage reduction");
                boss.invulnerableTime=0;
                boss.hurt(zone.damageSources().playerAttack(player),100);
                state=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                check(Math.abs(state.getFloat("ZoneHealth")-1970)<0.01,"one unique attacker removes ten percentage points");
                state.putInt("Action",1);
                state.putInt("Elapsed",199);
                boss.readAdditionalSaveData(state);
                boss.tick();
                state=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                check(state.getList("Summons", net.minecraft.nbt.Tag.TAG_INT_ARRAY).size()==3,"three dragons for one attacker");
                state.putInt("Action",2);
                state.putInt("Elapsed",39);
                boss.readAdditionalSaveData(state);
                boss.tick();
                check(Math.abs(boss.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getFloat("ZoneHealth")-1973)<0.01,"heal 10 percent missing");
            }
            if (phase == 3) {
                var tick =
                    new net.minecraftforge.event.TickEvent.LevelTickEvent(net.minecraftforge.fml.LogicalSide.SERVER,
                        net.minecraftforge.event.TickEvent.Phase.END, zone, () -> true);
                io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(tick);
                check(zone.getDayTime() == 18000, "stage three night");
                var bed = player.blockPosition().offset(2, 0, 0);
                zone.setBlockAndUpdate(bed,
                    Blocks.WHITE_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.PART,
                        net.minecraft.world.level.block.state.properties.BedPart.HEAD));
                var click =
                    new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(player, hand, bed,
                        new net.minecraft.world.phys.BlockHitResult(
                            bed.getCenter(), net.minecraft.core.Direction.UP, bed, false));
                io.github.vitech.pinkkicore.forge.zone.ZoneFight.bed(click);
                check(bed.equals(player.getRespawnPosition()) && player.getRespawnDimension() == Zone.LEVEL
                        && zone.getDayTime() == 18000,
                    "bed binds without skipping night");
                var bolt = Zone.BOLT.get().create(zone);
                var tag = bolt.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                tag.putUUID("Shooter", boss.getUUID());
                tag.putUUID("Target", player.getUUID());
                bolt.load(tag);
                bolt.setPos(player.getEyePosition());
                bolt.setDeltaMovement(0, -1, 0);
                player.addEffect(
                    new MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 200, 4));
                float hp = player.getHealth();
                bolt.tick();
                check(Math.abs(hp - player.getHealth() - 10) < 0.01, "bolt removes ten real HP through Resistance V");
                player.setItemInHand(hand, new ItemStack(Zone.EXIT.get()));
                Zone.EXIT.get().use(zone, player, hand);
                io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(tick);
                check(zone.getDayTime() == 18000 && boss.isAlive(), "black sky during retreat");
                // Leave a real paused encounter on disk for the two-launch recovery check.
                if (Boolean.getBoolean("pinkkicore.test.saveZoneEncounter")) {
                    System.out.println("ZONE_RESTART_FIXTURE " + boss.getUUID() + " " + boss.blockPosition());
                    return;
                }
                var backup = new ServerPlayer(
                    overworld.getServer(), overworld, new GameProfile(UUID.randomUUID(), "ZoneRelief"));
                var link = new Connection(PacketFlow.SERVERBOUND);
                new EmbeddedChannel(link);
                new ServerGamePacketListenerImpl(overworld.getServer(), link, backup);
                backup.moveTo(player.position());
                overworld.addNewPlayer(backup);
                overworld.removePlayerImmediately(player, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                player = backup;
                picture.interact(player, hand);
                player.setItemInHand(hand, new ItemStack(Zone.CALL.get()));
                Zone.CALL.get().use(zone, player, hand);
                check(!done(player, "summoned_zone_ouroboros") && !done(player, "owner_badge"),
                    "joining or calling during an existing encounter does not award summon or loot advancements");
                io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(tick);
            }
            boss.invulnerableTime = 0;
            boss.hurt(zone.damageSources().playerAttack(player), 100000f);
        }
        for (int i = 0; i < 60; i++) boss.tick();
        var human =
            zone.getEntitiesOfClass(ZoneBoss.class, box).stream().filter(ZoneBoss::human).findFirst().orElseThrow();
        var endTick = new net.minecraftforge.event.TickEvent.LevelTickEvent(
            net.minecraftforge.fml.LogicalSide.SERVER, net.minecraftforge.event.TickEvent.Phase.END, zone, () -> true);
        io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(endTick);
        check(zone.getDayTime() == 6000, "daylight when Space Chan lands");
        for (int i = 0; i < 45; i++) human.tick();
        human.hurt(zone.damageSources().playerAttack(player), 100000f);
        int ingots = zone.getEntitiesOfClass(ItemEntity.class, box)
                         .stream()
                         .map(ItemEntity::getItem)
                         .filter(stack -> stack.is(Zone.INGOT.get()))
                         .mapToInt(ItemStack::getCount)
                         .sum();
        check(ingots == 64, "one shared reward for the whole fight");
        player.setYRot(90);
        player.setItemInHand(hand, new ItemStack(Zone.CALL.get()));
        check(Zone.CALL.get().use(zone, player, hand).getResult().consumesAction(), "next battle opens after victory");
        player.setItemInHand(hand, new ItemStack(Zone.EXIT.get()));
        Zone.EXIT.get().use(zone, player, hand);
        var abandoned =
            zone.getEntitiesOfClass(ZoneBoss.class, box).stream().filter(b -> !b.human()).findFirst().orElseThrow();
        var worldData = overworld.getServer().getWorldData().overworldData();
        long before = zone.getGameTime();
        io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(endTick);
        worldData.setGameTime(before + 3599);
        io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(endTick);
        check(!abandoned.isRemoved(), "progress retained through tick 3599");
        worldData.setGameTime(before + 3600);
        io.github.vitech.pinkkicore.forge.zone.ZoneFight.levelTick(endTick);
        check(abandoned.isRemoved(), "challenge expires at three minutes");
        worldData.setGameTime(before);
        picture.interact(player,hand);
        player.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).remove("pinkkicore.zone_entry_y");
        var remote=pos.offset(-2,0,-3);
        player.moveTo(remote.getCenter());
        overworld.setBlockAndUpdate(remote.atY(192),Blocks.STONE.defaultBlockState());
        player.setItemInHand(hand,new ItemStack(Zone.EXIT.get()));
        Zone.EXIT.get().use(zone,player,hand);
        check(player.blockPosition().equals(remote.atY(193)),"no history returns to surface of current column");
        picture.interact(player,hand);
        for(int y=overworld.getMinBuildHeight();y<overworld.getMaxBuildHeight();y++) overworld.removeBlock(remote.atY(y),false);
        player.setItemInHand(hand,new ItemStack(Zone.EXIT.get()));
        Zone.EXIT.get().use(zone,player,hand);
        check(player.blockPosition().equals(remote.atY(193)) && overworld.getBlockState(remote.atY(192)).is(Zone.FRAGMENT.get()),"empty overworld column gets platform at entry height");
        overworld.removePlayerImmediately(player, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        System.out.println(
            "ZONE_PROBE PASS flat terrain, painting travel, both inventory paths, void, unique encounter, four stages, "
            + "bed, true damage, night, takeover, shared loot and 3600-tick timeout");
    }

    private static boolean done(ServerPlayer player, String path) {
        var node = player.server.getAdvancements().getAdvancement(new ResourceLocation("pinkkicore", "adventure/" + path));
        check(node != null, "missing advancement " + path);
        return player.getAdvancements().getOrStartProgress(node).isDone();
    }
}
