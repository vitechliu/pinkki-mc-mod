package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.GuabaDragonVariant;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.silence.SilenceField;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;

final class SilenceChecks {
    private static void check(boolean result, String reason) {
        if (!result) throw new AssertionError(reason);
    }

    private static double damage(ItemStack blade) {
        return 1 + blade.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)
            .iterator().next().getAmount();
    }

    private static void step(ServerLevel level, Vec3 from, ServerPlayer cause) {
        level.gameEvent(GameEvent.STEP, from, GameEvent.Context.of(cause));
    }

    private static boolean awarded(ServerPlayer player) {
        var node = player.server.getAdvancements().getAdvancement(new ResourceLocation("pinkkicore:special/entered_silence"));
        return player.getAdvancements().getOrStartProgress(node).isDone();
    }

    private static void tickField(ServerPlayer player) {
        SilenceField.onPlayerTick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
    }

    private static ServerPlayer player(ServerLevel level, String name, Vec3 position) {
        var profile = new GameProfile(UUID.randomUUID(), name);
        var player = new ServerPlayer(level.getServer(), level, profile);
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        player.moveTo(position);
        level.addNewPlayer(player);
        return player;
    }

    static void run(ServerLevel level, ServerPlayer fixtureOwner, ServerPlayer fixtureOther) {
        var owner = player(level, "SilenceTester", fixtureOwner.position().add(0, 0, 8));
        var other = player(level, "SilenceGuest", fixtureOther.position().add(0, 0, 8));
        var blade = new ItemStack(ModItems.SILENT_BLADE.get());
        var spare = blade.copy();
        owner.setItemInHand(InteractionHand.MAIN_HAND, blade);
        Vec3 at = owner.position();
        check(blade.is(ItemTags.SWORDS) && blade.getMaxDamage() == 666 && damage(blade) == 50, "initial silent blade stats");
        step(level, at.add(8.1, 0, 0), owner);
        owner.setShiftKeyDown(true);
        step(level, at.add(2, 0, 0), owner);
        owner.setShiftKeyDown(false);
        BlockPos wall = owner.blockPosition().east(3);
        level.setBlockAndUpdate(wall, Blocks.WHITE_WOOL.defaultBlockState());
        step(level, at.add(8, 0, 0), owner);
        check(damage(blade) == 50, "range, sneaking or wool filter");
        level.removeBlock(wall, false);
        step(level, at.add(8, 0, 0), owner);
        check(damage(blade) == 2 && damage(spare) == 50, "8-block detection or independent stack");
        owner.setItemInHand(InteractionHand.MAIN_HAND, spare);
        var npc = ModEntities.SILENCE_MO_GAN.get().create(level);
        npc.moveTo(at.add(15, 0, 0));
        level.addFreshEntity(npc);
        tickField(owner);
        check(npc.getMaxHealth() == 10 && SilenceField.volume(owner) == 1 && !awarded(owner), "15-block boundary");
        npc.moveTo(at.add(10, 0, 0));
        tickField(owner);
        check(SilenceField.volume(owner) == 0.5F && awarded(owner) && !awarded(other), "outer field: volume=" + SilenceField.volume(owner) + " owner=" + awarded(owner) + " other=" + awarded(other));
        step(level, at.add(8, 0, 0), owner);
        check(damage(spare) == 2, "full 8-block range in outer field");

        var full = new ItemStack(ModItems.SILENT_BLADE.get());
        owner.setItemInHand(InteractionHand.MAIN_HAND, full);
        npc.moveTo(at.add(5, 0, 0));
        step(level, at, owner);
        full.hurtEnemy(npc, owner);
        check(SilenceField.volume(owner) == 0 && damage(full) == 50, "5-block field suppresses hit and steps");
        var worldData = level.getServer().getWorldData().overworldData();
        long start = level.getGameTime();
        worldData.setGameTime(start + 100);
        npc.moveTo(at.add(5.1, 0, 0));
        owner.setItemInHand(InteractionHand.MAIN_HAND, spare);
        step(level, at, owner);
        owner.setItemInHand(InteractionHand.MAIN_HAND, full);
        worldData.setGameTime(start + 199);
        blade.inventoryTick(level, owner, 1, false);
        check(damage(blade) == 2, "recovered before ten seconds");
        worldData.setGameTime(start + 200);
        blade.inventoryTick(level, owner, 1, false);
        check(damage(blade) == 50, "stowed blade did not recover");
        spare.inventoryTick(level, owner, 2, false);
        check(damage(spare) == 2, "second vibration should reset only the held blade");
        worldData.setGameTime(start + 300);
        spare.inventoryTick(level, owner, 2, false);
        check(damage(spare) == 50, "second blade recovery");
        worldData.setGameTime(start);
        npc.moveTo(at.add(16, 0, 0));
        var target = EntityType.COW.create(level);
        target.setNoAi(true);
        target.moveTo(at.add(1, 0, 0));
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        target.setHealth(100);
        level.addFreshEntity(target);
        for (int tick = 0; tick < 20; tick++) owner.doTick();
        owner.attack(target);
        check(target.getHealth() == 50 && damage(full) == 2, "first hit did not deal 50 then weaken: " + target.getHealth());
        for (int tick = 0; tick < 20; tick++) owner.doTick();
        target.invulnerableTime = 0;
        owner.attack(target);
        check(target.getHealth() == 48, "weakened hit must deal two health points: " + target.getHealth());
        owner.setItemInHand(InteractionHand.MAIN_HAND, blade);
        for (int tick = 0; tick < 20; tick++) owner.doTick();
        target.invulnerableTime = 0;
        owner.attack(target);
        check(target.getHealth() == 0 && damage(blade) == 2, "fresh spare attack");
        target.discard();

        npc.hurt(level.damageSources().genericKill(), 100);
        var loot = level.getEntitiesOfClass(ItemEntity.class, npc.getBoundingBox().inflate(2),
            drop -> drop.getItem().is(ModItems.SILENCE_CORE.get()));
        check(loot.size() == 1 && loot.get(0).getItem().getCount() >= 1 && loot.get(0).getItem().getCount() <= 3, "core drop");
        var pet = ModEntities.PET_GUABA_DRAGON.get().create(level);
        pet.initializePet(owner, GuabaDragonVariant.SILENCE);
        pet.moveTo(other.position().add(1, 0, 0));
        level.addFreshEntity(pet);
        tickField(other);
        check(awarded(other) && SilenceField.volume(other) == 0, "pet field affects non-owner");
        var rival = ModEntities.GUABA_YINGRONG.get().create(level);
        check(!pet.wantsToAttack(rival, owner) && !pet.doHurtTarget(rival) && pet.getBreathTicks() == 0, "passive pet attacked");
        pet.discard();
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        SilenceSpawnChecks.run(level, owner);
        level.removePlayerImmediately(owner, Entity.RemovalReason.DISCARDED);
        level.removePlayerImmediately(other, Entity.RemovalReason.DISCARDED);
        System.out.println("GUABA_DRAGON silence: 8/5/15 boundaries, native vibration filters, independent hits, recovery, fields, loot and individual advancement PASS");
    }
}
