package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.curses.*;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.item.NiumatoItem;
import io.github.vitech.pinkkicore.forge.niumo.AlloySlash;
import io.github.vitech.pinkkicore.forge.zone.Zone;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.food.Foods;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import static pinkkicore.test.AccessoryProbe.check;
import static pinkkicore.test.AccessoryProbe.player;

final class FiveCursesChecks {
    private static final String RITUAL = "呜呜呜";
    private static final BlockPos POS = new BlockPos(32, 235, 32);

    static void run(ServerLevel level) {
        var first = player(level);
        login(first);
        var slots = slots(first);
        check(slots.getSlots() == 4 && empty(first), "fresh player received a ring");
        var stored = first.saveWithoutId(new CompoundTag());
        var existing = player(level);
        existing.load(stored);
        login(existing);
        check(empty(existing), "old save without grant marker received a ring");
        var other = player(level);
        var persisted = new CompoundTag();
        persisted.putBoolean("pinkkicore:five_curses_ring_granted", true);
        other.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        login(other);
        check(empty(other), "old grant marker reissued a ring");
        var original = new ItemStack(ModItems.RING_OF_FIVE_CURSES.get());
        original.setHoverName(Component.literal("纪念"));
        slots.setStackInSlot(3, original.copy());
        slots(other).setStackInSlot(0, original.copy());
        var loaded = player(level);
        loaded.load(first.saveWithoutId(new CompoundTag()));
        login(loaded);
        check(ItemStack.matches(slots(loaded).getStackInSlot(3), original), "old ring or name lost on load");
        equip(loaded);
        var gear = slots(loaded);
        check(!gear.insertItem(2, new ItemStack(ModItems.WU_RING.get()), false).isEmpty(), "duplicate new ring");
        for (var mode : new GameType[]{GameType.CREATIVE, GameType.SURVIVAL}) {
            loaded.setGameMode(mode);
            for (int index : new int[]{1,3}) {
                var menuSlot = new net.minecraftforge.items.SlotItemHandler(gear, index, 0, 0);
                check(!menuSlot.mayPickup(loaded) && gear.extractItem(index, 1, false).isEmpty(), "bound ring pickup " + mode);
            }
        }
        level.setBlockAndUpdate(POS, WuStatue.BLOCK.get().defaultBlockState());
        var menu = open(loaded);
        var otherMenu = open(other);
        give(other, Curse.TERROR, 5);
        check(!otherMenu.clickMenuButton(other, 1) && count(other, Curse.TERROR) == 5, "old ring submission");
        equip(other);
        check(!menu.clickMenuButton(other, 1) && !menu.clickMenuButton(loaded, -1)
            && !menu.clickMenuButton(loaded, 9) && !menu.clickMenuButton(loaded, WuStatueMenu.DISABLE_NIGHT), "invalid submit");
        give(loaded, Curse.TERROR, 4);
        check(!menu.clickMenuButton(loaded, 1) && count(loaded, Curse.TERROR) == 4, "partial debit");
        loaded.getInventory().setItem(15, new ItemStack(Items.SCULK, 6));
        loaded.setPos(0, 80, 0);
        check(!menu.clickMenuButton(loaded, 1) && count(loaded, Curse.TERROR) == 10, "distance bypass");
        near(loaded);
        level.removeBlock(POS, false);
        check(!menu.clickMenuButton(loaded, 1) && count(loaded, Curse.TERROR) == 10, "removed statue");
        level.setBlockAndUpdate(POS, WuStatue.BLOCK.get().defaultBlockState());
        menu.broadcastChanges();
        check(menu.count(Curse.TERROR) == 10 && menu.clickMenuButton(loaded, 1)
            && !menu.clickMenuButton(loaded, 1) && menu.count(Curse.TERROR) == 5 && count(loaded, Curse.TERROR) == 5
            && loaded.hasEffect(MobEffects.NIGHT_VISION), "split debit, duplicate or instant reward");
        check(!Curse.TERROR.lifted(CurseProgress.flags(other)) && count(other, Curse.TERROR) == 5
            && otherMenu.clickMenuButton(other, 1) && count(other, Curse.TERROR) == 0, "shared statue isolation");
        loaded.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 75));
        check(menu.clickMenuButton(loaded, WuStatueMenu.DISABLE_NIGHT) && !menu.clickMenuButton(loaded, WuStatueMenu.DISABLE_NIGHT)
            && loaded.getEffect(MobEffects.NIGHT_VISION).getDuration() == 75, "toggle removed outside vision");
        loaded.removeEffect(MobEffects.NIGHT_VISION);
        var drops = new ArrayList<ItemEntity>();
        MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(loaded, loaded.damageSources().generic(), drops, 0, false));
        check(drops.stream().noneMatch(d -> d.getItem().is(ModItems.RING_OF_FIVE_CURSES.get())
            || d.getItem().is(ModItems.WU_RING.get())), "ring dropped on death");
        var clone = player(level, loaded.getUUID());
        clone.restoreFrom(loaded, false);
        check(slots(clone).getStackInSlot(3).is(ModItems.RING_OF_FIVE_CURSES.get()) && CurseProgress.wearing(clone)
            && Curse.TERROR.lifted(CurseProgress.flags(clone)) && !CurseProgress.nightEnabled(CurseProgress.flags(clone)),
            "Curios death clone, personal progress or night toggle");
        var p = player(level, clone.getUUID());
        p.load(clone.saveWithoutId(new CompoundTag()));
        login(p);
        check(!p.hasEffect(MobEffects.NIGHT_VISION) && !CurseProgress.nightEnabled(CurseProgress.flags(p)), "night after reload");
        chat(p, other);
        tradeAndTarget(level, p);
        var current = open(p);
        check(current.clickMenuButton(p, WuStatueMenu.ENABLE_NIGHT) && p.hasEffect(MobEffects.NIGHT_VISION), "night on");
        lift(p, current, Curse.HATRED);
        check(!HatredGoal.eligible(ModEntities.PINKKI.get().create(level), p), "hatred persisted");
        p.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 1000));
        check(level.getRaids().createOrExtendRaid(p) == null && p.hasEffect(MobEffects.BAD_OMEN), "protected raid initiated");
        other.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 1000));
        var raid = level.getRaids().createOrExtendRaid(other);
        check(raid != null && level.getRaids().createOrExtendRaid(p) == null && raid.isActive(), "other raid lost");
        raid.stop();
        lift(p, current, Curse.ANGER);
        combat(level, p);
        lift(p, current, Curse.DESPAIR);
        var raw = PlayerChatMessage.unsigned(p.getUUID(), "normal");
        check(CurseProgress.publicChat(p, raw) == raw && slots(p).extractItem(1, 1, true).isEmpty(), "despair or early removal");
        p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 320, 4));
        lift(p, current, Curse.MALICE);
        check(CurseProgress.complete(p) && hero(p) == 4, "stronger external hero overwritten");
        new ItemStack(Items.MILK_BUCKET).finishUsingItem(level, p);
        check(hero(p) == -1 && !p.hasEffect(MobEffects.NIGHT_VISION), "milk did not clear effects");
        tick(p);
        check(hero(p) == 2 && p.hasEffect(MobEffects.NIGHT_VISION), "milk restoration");
        p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 120, 1));
        check(hero(p) == 2, "external weaker hero");
        rewards(level, p);
        trade(p, true);
        level.removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        level.removeBlock(POS, false);
        System.out.println("ACCESSORY B1 PASS no grants, legacy NBT, binding, clone/reload, chat, statue, trades, hatred, raids, combat, buffs, transfer");
    }

    private static void chat(ServerPlayer p, ServerPlayer other) {
        var decorated = PlayerChatMessage.unsigned(p.getUUID(), "private body").withUnsignedContent(Component.literal(RITUAL));
        var masked = CurseProgress.publicChat(p, decorated);
        check(masked.isSystem() && masked.signedContent().equals(RITUAL) && masked.decoratedContent().getString().equals(RITUAL)
            && !masked.toString().contains("private body"), "leaked signed body");
        var server = p.server;
        server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "say " + RITUAL);
        for (String raw : List.of(RITUAL + "！", " " + RITUAL, RITUAL + " ", "我说" + RITUAL))
            CurseProgress.publicChat(p, PlayerChatMessage.unsigned(p.getUUID(), raw));
        check(slots(p).getStackInSlot(3).is(ModItems.RING_OF_FIVE_CURSES.get())
            && !AdvancementChecks.done(p, "special/ring_destroyed"), "partial, substituted or command ritual");
        // Pass through the real 1.20.1 chat packet, asynchronous Forge decorator and server chat chain.
        for (String message : List.of("B1_UNMASKED_SENTINEL", RITUAL))
            p.connection.handleChat(new ServerboundChatPacket(message, Instant.now(), 0, null,
                new LastSeenMessages.Update(0, new BitSet())));
        long limit = System.nanoTime() + 3_000_000_000L;
        server.managedBlock(() -> slots(p).getStackInSlot(3).isEmpty() || System.nanoTime() > limit);
        check(AdvancementChecks.done(p, "special/ring_destroyed") && !AdvancementChecks.done(other, "special/ring_destroyed")
            && slots(p).getStackInSlot(3).isEmpty() && CurseProgress.wearing(p)
            && slots(other).getStackInSlot(0).is(ModItems.RING_OF_FIVE_CURSES.get()), "real chat ritual not isolated");
        login(p);
        check(slots(p).getStackInSlot(3).isEmpty(), "ritual reissue");
        p.getInventory().setItem(19, new ItemStack(ModItems.RING_OF_FIVE_CURSES.get()));
        CurseProgress.publicChat(p, PlayerChatMessage.unsigned(p.getUUID(), RITUAL));
        check(p.getInventory().getItem(19).is(ModItems.RING_OF_FIVE_CURSES.get()), "carried ring destroyed");
    }

    private static void tradeAndTarget(ServerLevel level, ServerPlayer p) {
        near(p);
        trade(p, false);
        var specter = io.github.vitech.pinkkicore.forge.sunseed.Sunseed.SPECTER.get().create(level);
        specter.interact(p, InteractionHand.MAIN_HAND);
        check(!HatredGoal.eligible(specter, p) && p.containerMenu instanceof MerchantMenu, "Specter trade or targeting");
        p.closeContainer();
        var pinkki = ModEntities.PINKKI.get().create(level);
        var wolf = EntityType.WOLF.create(level);
        // Run the actual targeting goal with just one reachable player.
        level.addNewPlayer(p);
        pinkki.setPos(34.5, 235, 34.5);
        check(level.addFreshEntity(pinkki), "spawn neutral mob");
        for (int i = 0; i < 100 && pinkki.getTarget() == null; i++) pinkki.targetSelector.tick();
        check(pinkki.getTarget() == p, "idle neutral did not acquire wearer");
        slots(p).setStackInSlot(2, new ItemStack(Zone.OWNER.get()));
        pinkki.targetSelector.tick();
        check(pinkki.getTarget() == null, "owner did not break lock");
        slots(p).setStackInSlot(2, ItemStack.EMPTY);
        pinkki.discard();
        check(HatredGoal.eligible(pinkki, p) && HatredGoal.eligible(wolf, p), "neutral targeting");
        wolf.setTame(true);
        check(!HatredGoal.eligible(wolf, p) && !HatredGoal.eligible(ModEntities.PET_GUABA_DRAGON.get().create(level), p)
            && !HatredGoal.eligible(ModEntities.SILENCE_MO_GAN.get().create(level), p)
            && !HatredGoal.eligible(ModEntities.LITTLE_WHITE_RAT.get().create(level), p)
            && !HatredGoal.eligible(ModEntities.GUABA_YINGRONG.get().create(level), p)
            && !HatredGoal.eligible(EntityType.COW.create(level), p), "pets, special faction or passive aggro");
        slots(p).setStackInSlot(2, new ItemStack(Zone.OWNER.get()));
        check(!HatredGoal.eligible(pinkki, p) && HatredGoal.eligible(EntityType.BEE.create(level), p), "owner priority");
        slots(p).setStackInSlot(2, ItemStack.EMPTY);
    }

    private static void trade(ServerPlayer p, boolean allowed) {
        p.closeContainer();
        for (var merchant : List.of(EntityType.VILLAGER.create(p.level()), EntityType.WANDERING_TRADER.create(p.level()))) {
            merchant.getOffers().add(new MerchantOffer(new ItemStack(Items.STICK), new ItemStack(Items.STONE), 1, 1, 0));
            merchant.interact(p, InteractionHand.MAIN_HAND);
            check((p.containerMenu instanceof MerchantMenu) == allowed && merchant.isTrading() == allowed, "trade " + merchant + allowed);
            p.closeContainer();
        }
    }

    private static void combat(ServerLevel level, ServerPlayer p) {
        var sources = level.damageSources();
        var monster = EntityType.ZOMBIE.create(level);
        var enemy = player(level);
        var incoming = sources.arrow(new Arrow(level, monster), monster);
        var data = (ServerLevelData) level.getLevelData();
        long start = level.getGameTime();
        var victim = EntityType.COW.create(level);
        var melee = sources.playerAttack(p);
        for (var source : List.of(sources.fall(), sources.onFire(), sources.lava(), sources.mobAttack(victim),
                sources.playerAttack(p), sources.arrow(new Arrow(level, 0, 230, 0), null)))
            ForgeHooks.onLivingDamage(p, source, 1);
        check(ForgeHooks.onLivingDamage(victim, melee, 10) == 10, "environment or self gave charge");
        ForgeHooks.onLivingDamage(p, sources.playerAttack(enemy), 1);
        data.setGameTime(start + 99);
        ForgeHooks.onLivingDamage(p, incoming, 1);
        data.setGameTime(start + 101);
        check(ForgeHooks.onLivingDamage(victim, melee, 0) == 0, "zero hit");
        check(ForgeHooks.onLivingDamage(victim, melee, 10) == 12, "player, arrow, refresh or zero spent");
        check(ForgeHooks.onLivingDamage(victim, melee, 10) == 10, "second hit duplicated bonus");
        for (int i = 0; i < 7; i++) ForgeHooks.onLivingDamage(p, sources.mobAttack(monster), 1);
        var registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        for (var key : List.of(NiumatoItem.SLASH, AlloySlash.DAMAGE)) {
            var slash = new DamageSource(registry.getHolderOrThrow(key), p);
            for (int i = 0; i < 20; i++)
                check(ForgeHooks.onLivingDamage(victim, slash, 3) == 3, "percentage hit boosted " + key);
        }
        var shot = new Arrow(level, p);
        var arrow = sources.arrow(shot, p);
        check(ForgeHooks.onLivingDamage(victim, arrow, 10) == 15
            && ForgeHooks.onLivingDamage(EntityType.COW.create(level), sources.arrow(shot, p), 10) == 15
            && ForgeHooks.onLivingDamage(victim, arrow, 10) == 10, "piercing or cap");
        check(ForgeHooks.onLivingDamage(victim, sources.arrow(new Arrow(level, p), p), 10) == 10, "unrelated arrow");
        ForgeHooks.onLivingDamage(p, incoming, 1);
        var blast = sources.explosion(p, p);
        check(ForgeHooks.onLivingDamage(victim, blast, 10) == 11
            && ForgeHooks.onLivingDamage(EntityType.PIG.create(level), blast, 10) == 11, "area damage");
        ForgeHooks.onLivingDamage(p, incoming, 1);
        data.setGameTime(start + 201);
        check(ForgeHooks.onLivingDamage(victim, sources.playerAttack(p), 10) == 10, "expired bonus");
        ForgeHooks.onLivingDamage(p, incoming, 1);
        var cow = EntityType.COW.create(level);
        check(cow.hurt(sources.playerAttack(p), 5) && Math.abs(cow.getHealth() - 4.5f) < .001f, "real health settlement");

        sweep(level, incoming);
        var cursed = player(level);
        equip(cursed);
        cursed.getRandom().setSeed(41L);
        int darkness = 0, burning = 0;
        for (int i = 0; i < 1000; i++) {
            cursed.clearFire();
            cursed.removeEffect(MobEffects.DARKNESS);
            ForgeHooks.onLivingDamage(cursed, sources.onFire(), 1);
            check(!cursed.isOnFire() && !cursed.hasEffect(MobEffects.DARKNESS), "recursive fire");
            ForgeHooks.onLivingDamage(cursed, incoming, 1);
            if (cursed.hasEffect(MobEffects.DARKNESS)) {
                darkness++;
                check(cursed.getEffect(MobEffects.DARKNESS).getDuration() == 100, "darkness duration");
            }
            if (cursed.isOnFire()) {
                burning++;
                check(cursed.getRemainingFireTicks() == 100, "burn duration");
            }
        }
        check(darkness > 65 && darkness < 135 && burning > 440 && burning < 560, "curse rates");
        cursed.removeEffect(MobEffects.DARKNESS);
        cursed.setRemainingFireTicks(35);
        cursed.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35));
        for (int i = 0; i < 200 && (cursed.getRemainingFireTicks() < 100
            || cursed.getEffect(MobEffects.DARKNESS).getDuration() < 100); i++)
            ForgeHooks.onLivingDamage(cursed, incoming, 1);
        check(cursed.getRemainingFireTicks() == 100 && cursed.getEffect(MobEffects.DARKNESS).getDuration() == 100,
            "penalties missing");
        var menu = open(cursed);
        lift(cursed, menu, Curse.TERROR);
        lift(cursed, menu, Curse.ANGER);
        check(cursed.getRemainingFireTicks() == 35 && cursed.getEffect(MobEffects.DARKNESS).getDuration() == 35,
            "unlock did not restore prior fire or darkness");
        System.out.println("ACCESSORY B1 darkness=" + darkness + " burning=" + burning + " /1000; A1, hits and AoE PASS");
    }

    private static void sweep(ServerLevel world, DamageSource incoming) {
        var fighter = new net.minecraftforge.common.util.FakePlayer(world,
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "WuSweep")) {
            @Override public float getAttackStrengthScale(float partial) { return 1; }
        };
        fighter.setPos(43, 235, 43);
        equip(fighter);
        CurseProgress.set(fighter, Curse.ALL);
        fighter.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        fighter.getAttributes().addTransientAttributeModifiers(fighter.getMainHandItem()
            .getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        fighter.setOnGround(true);
        var primary = EntityType.COW.create(world);
        primary.setPos(44, 235, 43);
        var secondary = EntityType.COW.create(world);
        secondary.setPos(44, 235, 43.8);
        check(world.addFreshEntity(primary) && world.addFreshEntity(secondary), "sweep targets");
        for (int i = 0; i < 5; i++) ForgeHooks.onLivingDamage(fighter, incoming, 1);
        primary.setInvulnerable(true);
        fighter.attack(primary);
        check(primary.getHealth() == 10 && secondary.getHealth() == 10, "invulnerable attack");
        primary.setInvulnerable(false);
        fighter.attack(primary);
        check(primary.getHealth() == 1 && secondary.getHealth() == 8.5f, "sweep missed target or applied twice "
            + primary.getHealth() + " / " + secondary.getHealth());
        check(ForgeHooks.onLivingDamage(primary, world.damageSources().playerAttack(fighter), 10) == 10, "sweep not spent");
        primary.discard();
        secondary.discard();
    }

    private static void rewards(ServerLevel level, ServerPlayer p) {
        var data = (ServerLevelData) level.getLevelData();
        long start = level.getGameTime();
        p.setHealth(p.getMaxHealth() / 2);
        tick(p);
        check(!p.hasEffect(MobEffects.ABSORPTION), "triggered at half");
        p.setHealth(4);
        tick(p);
        for (var pair : Foods.ENCHANTED_GOLDEN_APPLE.getEffects()) {
            var expected = pair.getFirst();
            var actual = p.getEffect(expected.getEffect());
            check(actual != null && actual.getDuration() == expected.getDuration()
                && actual.getAmplifier() == expected.getAmplifier(), "apple buff " + expected);
        }
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
        var transferred = slots(p).extractItem(1, 1, false);
        tick(p);
        check(transferred.is(ModItems.WU_RING.get()) && !p.hasEffect(MobEffects.NIGHT_VISION)
            && hero(p) == 1 && !p.hasEffect(MobEffects.ABSORPTION) && !p.hasEffect(MobEffects.DAMAGE_RESISTANCE)
            && !p.hasEffect(MobEffects.FIRE_RESISTANCE) && p.getEffect(MobEffects.REGENERATION).getDuration() == 60,
            "reward cleanup or outside potion lost");
        var receiver = player(level);
        check(slots(receiver).insertItem(1, transferred, false).isEmpty() && !CurseProgress.complete(receiver)
            && slots(receiver).extractItem(1, 1, false).isEmpty(), "transferred progress");
        equip(p);
        tick(p);
        check(CurseProgress.complete(p) && hero(p) == 2 && p.hasEffect(MobEffects.NIGHT_VISION)
            && !p.hasEffect(MobEffects.ABSORPTION), "swap reset or cooldown bypass");
        data.setGameTime(start + 399);
        tick(p);
        check(!p.hasEffect(MobEffects.ABSORPTION), "early apple");
        data.setGameTime(start + 400);
        tick(p);
        check(p.hasEffect(MobEffects.ABSORPTION), "repeat apple");
        p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 160, 4));
        check(hero(p) == 4, "late stronger hero");
        var reload = player(level, p.getUUID());
        reload.load(p.saveWithoutId(new CompoundTag()));
        login(reload);
        check(!slots(reload).extractItem(1, 1, false).isEmpty(), "reloaded progress");
        tick(reload);
        check(hero(reload) == 4 && !reload.hasEffect(MobEffects.NIGHT_VISION)
            && !reload.hasEffect(MobEffects.ABSORPTION), "saved layer ownership");
    }

    private static int hero(ServerPlayer p) {
        var effect = p.getEffect(MobEffects.HERO_OF_THE_VILLAGE);
        return effect == null ? -1 : effect.getAmplifier();
    }
    private static void near(ServerPlayer p) { p.setPos(32.5, 235, 34.5); }
    private static WuStatueMenu open(ServerPlayer p) {
        near(p);
        var level = p.serverLevel();
        level.getBlockState(POS).use(level, p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(
            net.minecraft.world.phys.Vec3.atCenterOf(POS), net.minecraft.core.Direction.NORTH, POS, false));
        return (WuStatueMenu)p.containerMenu;
    }
    private static void lift(ServerPlayer p, WuStatueMenu menu, Curse curse) {
        give(p, curse, 5);
        check(menu.clickMenuButton(p, curse.ordinal()) && curse.lifted(menu.flags()) && count(p, curse) == 0,
            "failed payment " + curse);
    }
    private static int count(ServerPlayer p, Curse curse) { return p.getInventory().countItem(curse.material()); }
    private static void give(ServerPlayer p, Curse curse, int n) {
        p.getInventory().setItem(10 + curse.ordinal(), new ItemStack(curse.material(), n));
    }
    private static void equip(ServerPlayer p) {
        check(slots(p).insertItem(1, new ItemStack(ModItems.WU_RING.get()), false).isEmpty(), "cannot equip");
        tick(p);
    }
    private static void login(ServerPlayer player) {
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
        player.tickCount = 20;
        tick(player);
    }
    private static boolean empty(ServerPlayer p) {
        for (int i = 0; i < 4; i++) if (!slots(p).getStackInSlot(i).isEmpty()) return false;
        return p.getInventory().countItem(ModItems.WU_RING.get()) == 0
            && p.getInventory().countItem(ModItems.RING_OF_FIVE_CURSES.get()) == 0;
    }
    private static void tick(ServerPlayer player) {
        MinecraftForge.EVENT_BUS.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
    }
    private static IDynamicStackHandler slots(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("pinkki").orElseThrow().getStacks();
    }
}
