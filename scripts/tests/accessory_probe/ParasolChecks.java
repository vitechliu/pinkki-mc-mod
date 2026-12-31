package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.item.NiumatoItem;
import io.github.vitech.pinkkicore.forge.niumo.AlloySlash;
import io.github.vitech.pinkkicore.forge.niumo.NiumoEffect;
import io.github.vitech.pinkkicore.forge.parasol.Parasol;
import io.github.vitech.pinkkicore.forge.parasol.ParasolNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import static pinkkicore.test.AccessoryProbe.check;
import static pinkkicore.test.AccessoryProbe.player;

final class ParasolChecks {
    private static final Item ONE = ModItems.PARASOL.get(), TWO = ModItems.PARASOL_2.get(), THREE = ModItems.PARASOL_3.get();

    static void run(ServerLevel level) {
        var p = player(level);
        p.initInventoryMenu();
        for (var item : List.of(ONE, TWO, THREE)) {
            var stack = new ItemStack(item);
            check(!stack.isDamageableItem() && stack.getMaxStackSize() == 1, "parasol stack");
            p.getInventory().add(stack);
        }
        p.inventoryMenu.broadcastChanges();
        progress(p, 0);
        craft(p, THREE, ClickType.QUICK_MOVE, Items.LILAC, Items.SUNFLOWER, Items.PEONY, ONE, TWO, ONE,
            Items.TORCHFLOWER, Items.ROSE_BUSH, Items.PITCHER_PLANT);
        progress(p, 1);
        craft(p, TWO, ClickType.PICKUP, Items.ALLIUM, Items.AZURE_BLUET, Items.OXEYE_DAISY, Items.AIR,
            ONE, Items.AIR, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY, Items.WITHER_ROSE);
        progress(p, 2);
        for (int i = 0; i < 2; i++) {
            craft(p, ONE, ClickType.PICKUP, Items.ORANGE_TULIP, Items.POPPY, Items.WHITE_TULIP,
                Items.PINK_TULIP, Items.DANDELION, Items.RED_TULIP);
            progress(p, 3);
        }
        progress(player(level), 0);
        check(Parasol.tier(p) == 0 && !p.tryToStartFallFlying(), "carried / no Curios");
        System.out.println("ACCESSORY C3 three recipes, gifts, reverse-order crafting, independent progress PASS");
        if (ModList.get().isLoaded("curios")) Equipped.run(level);
    }

    private static void progress(ServerPlayer p, int expected) {
        var node = p.server.getAdvancements().getAdvancement(new ResourceLocation("pinkkicore", "special/rikka_parasol"));
        var progress = p.getAdvancements().getOrStartProgress(node);
        int count = 0;
        for (var ignored : progress.getCompletedCriteria()) count++;
        check(count == expected && progress.isDone() == (expected == 3), "craft criteria " + count + " expected " + expected);
    }

    private static void craft(ServerPlayer p, Item item, ClickType click, Item... ingredients) {
        var menu = new CraftingMenu(1, p.getInventory(), ContainerLevelAccess.create(p.level(), BlockPos.ZERO));
        for (int i = 0; i < ingredients.length; i++) menu.getSlot(i + 1).set(new ItemStack(ingredients[i]));
        var result = menu.getSlot(0).getItem();
        check(result.is(item) && result.getCount() == 1, "recipe " + item);
        menu.getSlot(1).set(new ItemStack(Items.DIRT));
        check(menu.getSlot(0).getItem().isEmpty(), "wrong flower accepted");
        menu.getSlot(1).set(new ItemStack(ingredients[0]));
        if (item == THREE) progress(p, 0);
        menu.clicked(0, 0, click, p);
    }

    private static final class Equipped {
        private static IDynamicStackHandler slot(ServerPlayer p, String id) {
            return CuriosApi.getCuriosInventory(p).resolve().orElseThrow().getStacksHandler(id).orElseThrow().getStacks();
        }

        private static IDynamicStackHandler slot(ServerPlayer p) { return slot(p, "rikka_parasol"); }
        private static void wear(ServerPlayer p, Item item) { slot(p).setStackInSlot(0, new ItemStack(item)); }

        static void run(ServerLevel level) {
            var p = player(level);
            var slot = slot(p);
            check(slot.getSlots() == 1 && !slot.isItemValid(0, new ItemStack(ModItems.WU_RING.get())), "dedicated slot");
            for (var item : List.of(ONE, TWO, THREE)) {
                var stack = new ItemStack(item);
                check(!slot(p, "pinkki").isItemValid(0, stack) && slot.insertItem(0, stack, false).isEmpty(), "slot " + item);
                check(!slot.insertItem(0, new ItemStack(ONE), false).isEmpty(), "two parasols");
                slot.extractItem(0, 1, false);
            }
            flight(level, p);
            damage(level, p);
            protection(level);
            if (NiumoCreate.enabled()) flurry(level);
            System.out.println("ACCESSORY C3 slot, jump, glide, rocket, durability, damage, immunity and cooldown PASS");
        }

        private static void flight(ServerLevel level, ServerPlayer p) {
            p.moveTo(520, 244, 16, 0, 0);
            wear(p, ONE);
            ParasolNetwork.input(p, true);
            p.setDeltaMovement(.2, .42, 0);
            var tick = new TickEvent.PlayerTickEvent(TickEvent.Phase.END, p);
            Parasol.tick(tick);
            check(p.getDeltaMovement().y == .42 && !p.tryToStartFallFlying(), "jump or tier 1 glide");
            p.setDeltaMovement(.2, -2, 0);
            p.fallDistance = 20;
            Parasol.tick(tick);
            check(p.getDeltaMovement().y == -.125 && p.fallDistance == 0 && !p.hasEffect(MobEffects.SLOW_FALLING), "slow fall");
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100));
            ParasolNetwork.input(p, false);
            p.setDeltaMovement(0, -1, 0);
            Parasol.tick(tick);
            check(p.getDeltaMovement().y == -1 && p.hasEffect(MobEffects.SLOW_FALLING), "released / external effect");
            p.removeAllEffects();
            var armor = new ItemStack(Items.DIAMOND_CHESTPLATE);
            p.setItemSlot(EquipmentSlot.CHEST, armor);
            wear(p, TWO);
            p.setOnGround(true);
            check(!p.tryToStartFallFlying(), "ground launch");
            p.setOnGround(false);
            p.getAbilities().flying = true;
            check(!p.tryToStartFallFlying(), "creative flight");
            p.getAbilities().flying = false;
            p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20));
            check(!p.tryToStartFallFlying(), "levitation launch");
            p.removeAllEffects();
            check(p.tryToStartFallFlying() && p.isFallFlying(), "chestplate launch");
            p.aiStep();
            check(p.isFallFlying() && p.getItemBySlot(EquipmentSlot.CHEST) == armor, "chest swap");
            var rocket = new ItemStack(Items.FIREWORK_ROCKET);
            p.setItemInHand(InteractionHand.MAIN_HAND, rocket);
            check(rocket.use(level, p, InteractionHand.MAIN_HAND).getResult().consumesAction() && rocket.isEmpty(), "boost");
            var wings = new ItemStack(Items.ELYTRA);
            p.setItemSlot(EquipmentSlot.CHEST, wings);
            for (int i = 0; i < 45; i++) p.doTick();
            check(p.isFallFlying() && wings.getDamageValue() == 0, "parasol priority");
            wear(p, Items.AIR);
            for (int i = 0; i < 21; i++) p.doTick();
            check(p.isFallFlying() && wings.getDamageValue() > 0, "vanilla continuation");
            wear(p, THREE);
            wings.setDamageValue(wings.getMaxDamage() - 1);
            p.aiStep();
            check(p.isFallFlying(), "broken wings prevented parasol");
            wear(p, Items.AIR);
            p.aiStep();
            check(!p.isFallFlying(), "invalid wings gliding after removal");
        }

        private static void damage(ServerLevel level, ServerPlayer p) {
            var sources = level.damageSources();
            var mob = EntityType.COW.create(level);
            var other = player(level);
            var pet = EntityType.WOLF.create(level);
            pet.tame(p);
            int tier = 0;
            for (var item : List.of(ONE, TWO, THREE)) {
                wear(p, item);
                float expected = new float[]{10.5f, 11f, 12f}[tier++];
                for (var hit : List.of(sources.playerAttack(p), sources.arrow(new Arrow(level, p), p),
                        sources.indirectMagic(null, p))) {
                    for (var target : List.of(mob, EntityType.BEE.create(level), EntityType.WITHER.create(level)))
                        check(ForgeHooks.onLivingDamage(target, hit, 10) == expected, "direct damage " + hit);
                    check(ForgeHooks.onLivingDamage(other, hit, 10) == 10, "PvP boost");
                }
                check(ForgeHooks.onLivingDamage(mob, sources.mobAttack(pet), 10) == 10, "pet damage");
                check(ForgeHooks.onLivingDamage(mob, sources.arrow(new Arrow(level, pet), p), 10) == 10, "pet shot");
                var registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
                for (var key : List.of(NiumatoItem.SLASH, AlloySlash.DAMAGE))
                    check(ForgeHooks.onLivingDamage(mob, new DamageSource(registry.getHolderOrThrow(key), p), 10) == 10,
                        "percentage damage");
            }
            mob.hurt(sources.playerAttack(p), 5);
            check(mob.getHealth() == 4, "real hit applied bonus more than once");
        }

        private static ServerPlayer ready(ServerLevel level) {
            var p = player(level);
            p.moveTo(8.5, 240, 4.5, 90, 0);
            for (int i = 0; i < 65; i++) p.tick();
            p.invulnerableTime = 0;
            wear(p, THREE);
            return p;
        }

        private static void protection(ServerLevel level) {
            var data = (ServerLevelData)level.getLevelData();
            long start = level.getGameTime();
            var p = ready(level);
            var sources = level.damageSources();
            var attacker = player(level);
            attacker.moveTo(5.5, 240, 4.5, -90, 0);
            var melee = sources.playerAttack(attacker);
            for (var item : List.of(TWO, THREE)) {
                wear(p, item);
                for (var hit : List.of(sources.fall(), sources.stalagmite(), sources.flyIntoWall()))
                    check(!p.hurt(hit, 5) && p.getHealth() == 20, "passive fall protection");
            }
            wear(p, Items.AIR);
            check(p.hurt(sources.fall(), 2) && p.getHealth() == 18, "unequipped immunity");
            wear(p, THREE);
            p.setHealth(20);
            p.invulnerableTime = 0;
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
            p.startUsingItem(InteractionHand.MAIN_HAND);
            for (int i = 0; i < 6; i++) p.doTick();
            p.setYRot(90);
            check(p.isBlocking(), "shield fixture");
            p.hurt(melee, 4);
            p.stopUsingItem();
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.setAbsorptionAmount(4);
            p.invulnerableTime = 0;
            p.hurt(sources.onFire(), 4);
            check(p.getHealth() == 20 && p.getAbsorptionAmount() == 0 && !p.hasEffect(MobEffects.REGENERATION), "blocked proc");
            p.invulnerableTime = 0;
            check(p.hurt(melee, 4) && p.getHealth() == 16, "trigger damage");
            var regen = p.getEffect(MobEffects.REGENERATION);
            var resistance = p.getEffect(MobEffects.DAMAGE_RESISTANCE);
            check(regen != null && regen.getDuration() == 100 && regen.getAmplifier() == 2
                && resistance != null && resistance.getDuration() == 200 && resistance.getAmplifier() == 2, "bloom effects");
            NiumoEffect.apply(p);
            check(!p.hasEffect(MobEffects.REGENERATION) && !p.hasEffect(MobEffects.DAMAGE_RESISTANCE), "cleanse");
            wear(p, Items.AIR);
            data.setGameTime(start + 19);
            var slash = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(AlloySlash.DAMAGE), attacker);
            for (var hit : List.of(slash, melee, sources.mobAttack(EntityType.ZOMBIE.create(level)),
                    sources.lava(), sources.explosion(null, attacker), sources.onFire(), sources.wither())) {
                p.invulnerableTime = 0;
                check(!p.hurt(hit, 3) && p.getHealth() == 16, "immunity " + hit);
            }
            check(p.hurt(sources.fellOutOfWorld(), 1) && p.getHealth() == 15, "void");
            p.invulnerableTime = 0;
            data.setGameTime(start + 20);
            wear(p, THREE);
            check(p.hurt(slash, 1) && p.getHealth() == 14 && !p.hasEffect(MobEffects.REGENERATION), "20 tick expiry");
            data.setGameTime(start + 399);
            p.invulnerableTime = 0;
            check(p.hurt(sources.onFire(), 1) && !p.hasEffect(MobEffects.REGENERATION), "re-equip cooldown");
            data.setGameTime(start + 400);
            p.invulnerableTime = 0;
            check(p.hurt(sources.wither(), 1) && p.hasEffect(MobEffects.REGENERATION), "DoT cooldown expiry");
            p.invulnerableTime = 0;
            check(p.hurt(sources.genericKill(), Float.MAX_VALUE) && !p.isAlive(), "kill through bloom");
            var poisoned = ready(level);
            poisoned.addEffect(new MobEffectInstance(MobEffects.POISON, 25));
            poisoned.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60));
            poisoned.doTick();
            check(poisoned.getHealth() == 19 && poisoned.hasEffect(MobEffects.REGENERATION)
                && poisoned.getEffect(MobEffects.MOVEMENT_SPEED).getDuration() == 59, "poison tick interrupted");
            var lethal = ready(level);
            lethal.hurt(sources.lava(), 50);
            check(!lethal.isAlive() && !lethal.hasEffect(MobEffects.REGENERATION), "lethal rescue");
            data.setGameTime(start);
        }

        private static void flurry(ServerLevel level) {
            var data = (ServerLevelData)level.getLevelData();
            long start = level.getGameTime();
            var p = ready(level);
            p.setNoGravity(true);
            level.getChunkAt(p.blockPosition());
            level.addNewPlayer(p);
            check(level.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(8)).contains(p), "flurry target missing");
            var attacker = player(level);
            attacker.moveTo(5.5, 240, 4.5, -90, 0);
            check(attacker.canHarmPlayer(p) && !p.isCreative() && attacker.hasLineOfSight(p), "flurry target invalid");
            var blade = new ItemStack(NiumoCreate.ALLOY_BLADE.get());
            attacker.setItemInHand(InteractionHand.MAIN_HAND, blade);
            AlloySlash.release(level, attacker, blade);
            for (int i = 1; i <= 40; i++) {
                data.setGameTime(start + i);
                AlloySlash.tick(new TickEvent.LevelTickEvent(LogicalSide.SERVER, TickEvent.Phase.END, level, () -> true));
                int hits = 1 + Math.max(0, (i - 20) / 2);
                if (i >= 2) check(Math.abs(p.getHealth() - (20 - .6 * hits)) < .001, "flurry tick " + i + " " + p.getHealth());
            }
            p.discard();
            data.setGameTime(start);
            System.out.println("ACCESSORY C3 real AlloySlash: 11 hits received, 9 blocked PASS");
        }
    }
}
