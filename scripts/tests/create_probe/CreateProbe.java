package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.niumo.AlloySlash;
import io.github.vitech.pinkkicore.forge.niumo.NiumoSounds;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod("pinkkicore_create_probe")
public final class CreateProbe {
    private static int sounds;
    public CreateProbe() {
        MinecraftForge.EVENT_BUS.addListener(this::started);
        MinecraftForge.EVENT_BUS.addListener(this::sound);
    }
    private void sound(PlayLevelSoundEvent event) {
        if (event.getSound().value().getLocation().equals(NiumoSounds.RANDOM_ID)) sounds++;
    }
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    private static void near(double actual, double expected, String name) {
        check(Math.abs(actual - expected) < 0.001, name + ": " + actual + " != " + expected);
    }
    private void started(ServerStartedEvent event) {
        try {
            var level = event.getServer().overworld();
            boolean enabled = NiumoCreate.enabled();
            var manager = level.getRecipeManager();
            check(manager.byKey(new ResourceLocation("pinkkicore:niumato")).isPresent() != enabled, "old recipe gate");
            check(manager.getRecipes().stream().filter(r -> r.getId().toString().startsWith("pinkkicore:create/")).count()
                == (enabled ? 20 : 0), "create recipe count");
            var blade = new ItemStack(ModItems.NIUMATO.get());
            check(blade.getMaxDamage() == 1000 && blade.getUseDuration() == (enabled ? 80 : 100), "blade stats");
            var table = event.getServer().getLootData().getLootTable(new ResourceLocation("pinkki_core:rewards/pinkki_loot_1"));
            var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
            boolean found = false;
            for (int i = 1; i <= 3000; i++) {
                var rolls = table.getRandomItems(params, i);
                check(!rolls.isEmpty(), "empty reward");
                found |= rolls.stream().anyMatch(s -> s.is(ModItems.NIUMATO.get()));
            }
            check(found != enabled, "shared reward gate");
            System.out.println("CREATE_PROBE recipe and reward gates " + enabled);
            if (enabled) {
                var player = player(level);
                FanChecks.run(level, player);
                check(sounds == 0, "silent fan");
                combat(level, player, blade);
            }
            System.out.println("CREATE_PROBE PASS");
        } catch (Throwable t) {
            System.out.println("CREATE_PROBE FAIL " + t);
            t.printStackTrace();
        }
    }

    private static ServerPlayer player(ServerLevel level) {
        var p = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "AlloyProbe"));
        new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND), p);
        p.setNoGravity(true);
        p.moveTo(4.5, 240, 4.5, -90, 0);
        return p;
    }

    private static Zombie target(ServerLevel level, double x, double z) {
        var mob = EntityType.ZOMBIE.create(level);
        mob.setNoAi(true);
        // Keep manual daytime ticks from introducing random sun damage in shield/cleanse checks.
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        mob.setNoGravity(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        mob.setHealth(100);
        mob.setPos(x, 240, z);
        check(level.addFreshEntity(mob), "spawn");
        return mob;
    }

    private static void use(ServerPlayer p, ItemStack stack, int ticks) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(p.level(), p, InteractionHand.MAIN_HAND);
        for (int i = 0; i < ticks; i++) p.doTick();
    }

    private static void combat(ServerLevel level, ServerPlayer p, ItemStack blade) {
        var guard = target(level, 9.5, 4.5);
        guard.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
        guard.startUsingItem(InteractionHand.MAIN_HAND);
        for (int i = 0; i < 6; i++) guard.tick();
        guard.setYRot(90); guard.setYHeadRot(90);
        check(guard.isBlocking(), "shield raised");
        use(p, blade, 80);
        near(guard.getHealth(), 100, "shield single");
        check(blade.getDamageValue() == 0, "shield cost");
        guard.setPos(9.5, 240, 6);
        var a = target(level, 8.5, 4.5);
        var lingering = GuabaPotions.LINGERING_NIUMO.get();
        a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
        use(p, blade, 80);
        near(a.getHealth(), 50, "single slash");
        check(!a.hasEffect(MobEffects.MOVEMENT_SPEED) && a.hasEffect(lingering), "instant purge");
        a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
        for (int i = 0; i < 19; i++) a.tick();
        check(a.hasEffect(MobEffects.MOVEMENT_SPEED), "early purge");
        a.tick();
        check(!a.hasEffect(MobEffects.MOVEMENT_SPEED), "one second purge");
        for (int second = 2; second <= 3; second++) {
            a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
            for (int i = 0; i < 20; i++) a.tick();
            check(!a.hasEffect(MobEffects.MOVEMENT_SPEED), "purge at " + second);
        }
        check(!a.hasEffect(lingering), "debuff expired");
        a.discard();
        a = target(level, 8.5, 4.5);
        var b = target(level, 8.5, 7.5);
        var blocked = target(level, 8.5, 1.5);
        var outside = target(level, 3, 5);
        level.setBlockAndUpdate(new BlockPos(6, 241, 3), Blocks.STONE.defaultBlockState());
        var alloy = new ItemStack(NiumoCreate.ALLOY_BLADE.get());
        check(alloy.getMaxDamage() == 1500 && alloy.getUseDuration() == 44, "alloy stats");
        a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200));
        double speed = a.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double other = blocked.getAttributeValue(Attributes.MOVEMENT_SPEED);
        use(p, alloy, 43);
        check(p.isUsingItem(), "premature release");
        near(a.getAttributeValue(Attributes.MOVEMENT_SPEED), speed * 0.4, "slow");
        near(blocked.getAttributeValue(Attributes.MOVEMENT_SPEED), other, "wall slow");
        p.releaseUsingItem();
        near(a.getAttributeValue(Attributes.MOVEMENT_SPEED), speed, "cancel slow");
        use(p, alloy, 44);
        check(!p.isUsingItem(), "release");
        near(a.getAttributeValue(Attributes.MOVEMENT_SPEED), speed, "released slow");
        check(!p.getCooldowns().isOnCooldown(alloy.getItem()), "unwanted cooldown");
        var moved = alloy.split(1);
        p.getInventory().setItem(2, moved);
        alloy = moved;
        p.getInventory().selected = 1;
        p.setItemInHand(InteractionHand.MAIN_HAND, blade);
        p.moveTo(22, 240, 22, 90, 0);
        var chest = new ItemStack(Items.NETHERITE_CHESTPLATE);
        chest.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
        a.setItemSlot(EquipmentSlot.CHEST, chest);
        a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 3));
        a.setAbsorptionAmount(4);
        a.invulnerableTime = 17;
        a.lastHurt = 52;
        sounds = 0;
        for (int i = 1; i <= 40; i++) {
            if (i == 21) b.setPos(1, 240, 7);
            AlloySlash.tick(new TickEvent.LevelTickEvent(LogicalSide.SERVER, TickEvent.Phase.END, level, () -> true));
            near(a.getHealth() + a.getAbsorptionAmount(), 104 - 3 * (i / 2), "pulse " + i);
            if (i == 2) a.getEffect(lingering).tick(a, () -> {});
        }
        check(a.getEffect(lingering).getDuration() == 59, "refreshed debuff");
        near(b.getHealth(), 70, "leave sector");
        near(guard.getHealth(), 100, "shield flurry from locked direction");
        check(!guard.hasEffect(lingering), "blocked debuff");
        near(blocked.getHealth(), 100, "wall");
        near(outside.getHealth(), 100, "behind");
        check(a.invulnerableTime == 17 && a.lastHurt == 52, "unrelated cooldown");
        check(alloy.getDamageValue() == 90 && blade.getDamageValue() == 50, "swapped durability");
        check(sounds == 20, "sound count " + sounds);
        p.moveTo(4.5, 240, 4.5, -90, 0);
        var rod = new ItemStack(NiumoCreate.ROD.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, rod);
        a.invulnerableTime = 0;
        p.attack(a);
        check(a.getDeltaMovement().horizontalDistance() > 3 && sounds == 21 && !rod.isDamageableItem(), "rod");
        var melee = target(level, 6, 4.5);
        for (var weapon : new ItemStack[]{blade, alloy}) {
            melee.invulnerableTime = 0;
            melee.removeEffect(lingering);
            melee.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100));
            p.setItemInHand(InteractionHand.MAIN_HAND, weapon);
            p.attack(melee);
            check(!melee.hasEffect(MobEffects.MOVEMENT_SPEED) && melee.hasEffect(lingering), "melee cleanse");
        }
        var rival = player(level);
        rival.moveTo(6, 240, 4.5, 90, 0);
        rival.invulnerableTime = 0;
        for (int i = 0; i < 65; i++) rival.tick();
        p.setItemInHand(InteractionHand.MAIN_HAND, rod);
        float before = rival.getHealth();
        p.attack(rival);
        check(rival.getHealth() < before && sounds == 22, "PvP rod");
        System.out.println("CREATE_PROBE shield, copied stack, melee and PvP");
        System.out.println("CREATE_PROBE combat: charge, cleanse, wall, swap, cooldown, 20 pulses, 20 sounds, rod");
    }
}
