package io.github.vitech.pinkkicore.test;

import io.github.vitech.pinkkicore.forge.dream.DreamEquipment;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static io.github.vitech.pinkkicore.test.GalgameProbe.near;
import static io.github.vitech.pinkkicore.test.GalgameProbe.require;

final class GalgameGearChecks {
    private static final String SOUL = "pinkkicore:galgame_soul";
    private static final String ZONE = "pinkkicore:zone_soul";
    private static final String SUN = "pinkkicore:sunavalon_soul";
    private static final String DEMON = "pinkkicore:demon_soul";

    private GalgameGearChecks() {}

    static final class SilentGear {
        static void run(ServerLevel level) {
            var types = new net.silentchaos512.gear.api.item.GearType[]{
                net.silentchaos512.gear.api.item.GearType.SWORD, net.silentchaos512.gear.api.item.GearType.CHESTPLATE,
                net.silentchaos512.gear.api.item.GearType.BOW, net.silentchaos512.gear.api.item.GearType.CROSSBOW,
                net.silentchaos512.gear.api.item.GearType.SLINGSHOT, net.silentchaos512.gear.api.item.GearType.TRIDENT
            };
            var material = net.silentchaos512.gear.gear.material.MaterialManager.get(new ResourceLocation(SOUL));
            require(material != null && material.getIngredient().test(new ItemStack(ModItems.GALGAME_SOUL.get())),
                "Silent Gear material ingredient");
            ItemStack sword = gear(SOUL, "sword", types[0], true);
            ItemStack thunder = gear("pinkkicore:thunder_guaba", "sword", types[0], true);
            require(sword.getMaxDamage() > thunder.getMaxDamage(), "Silent Gear durability improvement");
            melee(level, "Silent Gear", sword);
            armor(level, "Silent Gear", gear(SOUL, "chestplate", types[1], false));
            shoot(level, "Silent Gear bow", gear(SOUL, "bow", types[2], false), false);
            shoot(level, "Silent Gear crossbow", gear(SOUL, "crossbow", types[3], false), true);
            shoot(level, "Silent Gear slingshot", gear(SOUL, "slingshot", types[4], false), false);
            shoot(level, "Silent Gear trident", gear(SOUL, "trident", types[5], true), false);
            SunseedChecks.equipment(level, gear(SUN, "sword", types[0], true), EquipmentSlot.OFFHAND);
            SunseedChecks.equipment(level, gear(SUN, "chestplate", types[1], false), EquipmentSlot.CHEST);
            var demonMaterial = net.silentchaos512.gear.gear.material.MaterialManager.get(new ResourceLocation(DEMON));
            require(demonMaterial != null && demonMaterial.getIngredient().test(new ItemStack(ModItems.DEMON_SOUL.get())),
                "Silent Gear Demon Soul ingredient");
            zoneEquipment(level, "Silent Gear", gear(ZONE, "sword", types[0], true), gear(ZONE, "chestplate", types[1], false));
            demonMelee(level, "Silent Gear", gear(DEMON, "sword", types[0], true));
            demonArmor(level, "Silent Gear", gear(DEMON, "chestplate", types[1], false));
            String[] ranged = {"bow", "crossbow", "slingshot", "trident"};
            for (int index = 0; index < ranged.length; index++) {
                String name = ranged[index];
                shoot(level, "Silent Gear " + name, gear(DEMON, name, types[index + 2], name.equals("trident")),
                    name.equals("crossbow"), true);
            }
            System.out.println("GALGAME_PROBE Silent Gear Galgame/Demon Soul sword, armor, bow, crossbow, slingshot and trident");
        }

        private static ItemStack gear(String material, String name, net.silentchaos512.gear.api.item.GearType type,
                                      boolean withRod) {
            var instance = net.silentchaos512.gear.gear.material.MaterialInstance.of(
                net.silentchaos512.gear.gear.material.MaterialManager.get(new ResourceLocation(material)));
            var main = net.silentchaos512.gear.api.part.PartType.MAIN.makeCompoundPart(type, List.of(instance)).orElseThrow();
            var gear = (net.silentchaos512.gear.api.item.ICoreItem) item("silentgear:" + name);
            if (withRod) {
                var rod = net.silentchaos512.gear.api.part.PartType.ROD.makeCompoundPart(type, List.of(instance)).orElseThrow();
                return gear.construct(List.of(main, rod));
            }
            return gear.construct(List.of(main));
        }
    }

    static final class Tinkers {
        static void run(ServerLevel level) {
            var id = new slimeknights.tconstruct.library.materials.definition.MaterialId(SOUL);
            var registry = slimeknights.tconstruct.library.materials.MaterialRegistry.getInstance();
            require(registry.getMaterial(id).isCraftable(), "Tinkers material not craftable");
            var mapping = slimeknights.tconstruct.library.recipe.material.MaterialRecipeCache.findRecipe(
                new ItemStack(ModItems.GALGAME_SOUL.get()));
            require(mapping != null && mapping.getMaterial().getId().equals(id), "Tinkers ingredient mapping");
            plating(level, SOUL, ModItems.GALGAME_SOUL.get());
            var sword = gear(SOUL, "sword", 3);
            require(sword.getMaxDamage() > 1200, "Tinkers durability improvement");
            melee(level, "Tinkers", sword);
            armor(level, "Tinkers", gear(SOUL, "plate_chestplate", 2));
            shoot(level, "Tinkers longbow", gear(SOUL, "longbow", 3), false);
            plating(level, SUN, io.github.vitech.pinkkicore.forge.sunseed.Sunseed.SOUL.get());
            SunseedChecks.equipment(level, gear(SUN, "sword", 3), EquipmentSlot.MAINHAND);
            SunseedChecks.equipment(level, gear(SUN, "plate_chestplate", 2), EquipmentSlot.CHEST);
            var demonId = new slimeknights.tconstruct.library.materials.definition.MaterialId(DEMON);
            var demonRecipe = slimeknights.tconstruct.library.recipe.material.MaterialRecipeCache.findRecipe(
                new ItemStack(ModItems.DEMON_SOUL.get()));
            require(demonRecipe != null && demonRecipe.getMaterial().getId().equals(demonId), "Tinkers Demon Soul ingredient");
            plating(level, DEMON, ModItems.DEMON_SOUL.get());
            zoneEquipment(level, "Tinkers", gear(ZONE, "sword", 3), gear(ZONE, "plate_chestplate", 2));
            demonMelee(level, "Tinkers", gear(DEMON, "sword", 3));
            demonArmor(level, "Tinkers", gear(DEMON, "plate_chestplate", 2));
            shoot(level, "Tinkers longbow", gear(DEMON, "longbow", 3), false, true);
            System.out.println("GALGAME_PROBE Tinkers Galgame/Demon Soul sword, plating, chestplate and longbow");
        }

        private static void plating(ServerLevel level, String material, Item ingredient) {
            var pos = new BlockPos(9, GalgameProbe.CENTER.getY(), 11);
            var builder = Objects.requireNonNull(ForgeRegistries.BLOCKS.getValue(new ResourceLocation("tconstruct:part_builder")));
            level.setBlockAndUpdate(pos, builder.defaultBlockState());
            var bench = (slimeknights.tconstruct.tables.block.entity.table.PartBuilderBlockEntity) level.getBlockEntity(pos);
            require(bench != null, "Tinkers part builder");
            bench.setItem(1, new ItemStack(item("tconstruct:pattern")));
            bench.setItem(0, new ItemStack(ingredient, 6));
            bench.selectRecipe(new slimeknights.tconstruct.library.recipe.partbuilder.Pattern(new ResourceLocation("tconstruct:chestplate_plating")));
            var plate = bench.calcResult(null);
            require(plate.is(item("tconstruct:chestplate_plating"))
                && ((slimeknights.tconstruct.library.tools.part.IMaterialItem) plate.getItem()).getMaterial(plate).getId().toString().equals(material),
                "Tinkers armor plating recipe");
        }

        private static ItemStack gear(String id, String name, int parts) {
            var material = slimeknights.tconstruct.library.materials.MaterialRegistry.getMaterial(
                new slimeknights.tconstruct.library.materials.definition.MaterialId(id));
            var materials = new slimeknights.tconstruct.library.materials.definition.IMaterial[parts];
            Arrays.fill(materials, material);
            if (name.equals("longbow")) {
                materials[2] = slimeknights.tconstruct.library.materials.MaterialRegistry.getMaterial(
                    new slimeknights.tconstruct.library.materials.definition.MaterialId("tconstruct:string"));
            }
            return slimeknights.tconstruct.library.tools.helper.ToolBuildHandler.buildItemFromMaterials(
                (slimeknights.tconstruct.library.tools.item.IModifiable) item("tconstruct:" + name),
                slimeknights.tconstruct.library.tools.nbt.MaterialNBT.of(materials));
        }
    }

    static final class Tetra {
        static void run(ServerLevel level) {
            var material = se.mickelus.tetra.data.DataManager.instance.materialData.getData(
                new ResourceLocation("tetra:metal/pinkkicore_galgame_soul"));
            require(material != null && material.material.getApplicableItemStacks()[0].is(ModItems.GALGAME_SOUL.get()),
                "Tetra material ingredient");
            var sword = new ItemStack(item("tetra:modular_sword"));
            apply(sword, "sword/basic_blade", "basic_blade/pinkkicore_galgame_soul");
            apply(sword, "sword/basic_hilt", "basic_hilt/pinkkicore_galgame_soul");
            assemble(sword, level);
            melee(level, "Tetra", sword);

            var bow = new ItemStack(item("tetra:modular_bow"));
            apply(bow, "bow/straight_stave", "straight_stave/pinkkicore_galgame_soul");
            apply(bow, "bow/basic_string", "basic_string/string");
            assemble(bow, level);
            shoot(level, "Tetra bow", bow, false);
            var knife = new ItemStack(item("tetra:modular_sword"));
            apply(knife, "sword/throwing_knife", "throwing_knife/pinkkicore_galgame_soul");
            apply(knife, "sword/basic_hilt", "basic_hilt/iron");
            assemble(knife, level);
            var user = GalgameProbe.player(level);
            require(level.addFreshEntity(user), "Tetra knife shooter fixture");
            var thrown = new se.mickelus.tetra.items.modular.ThrownModularItemEntity(level, user, knife);
            require(level.addFreshEntity(thrown), "Tetra knife projectile fixture");
            hit(level, "Tetra knife", user, thrown);
            var sunBlade = new ItemStack(item("tetra:modular_sword"));
            apply(sunBlade, "sword/basic_blade", "basic_blade/pinkkicore_sunavalon_soul");
            apply(sunBlade, "sword/basic_hilt", "basic_hilt/iron");
            assemble(sunBlade, level);
            SunseedChecks.equipment(level, sunBlade, EquipmentSlot.OFFHAND);
            var demon = se.mickelus.tetra.data.DataManager.instance.materialData.getData(
                new ResourceLocation("tetra:metal/pinkkicore_demon_soul"));
            require(demon != null && demon.material.getApplicableItemStacks()[0].is(ModItems.DEMON_SOUL.get()),
                "Tetra Demon Soul ingredient");
            sword = new ItemStack(item("tetra:modular_sword"));
            apply(sword, "sword/basic_blade", "basic_blade/pinkkicore_demon_soul");
            apply(sword, "sword/basic_hilt", "basic_hilt/pinkkicore_demon_soul");
            assemble(sword, level);
            var zoneSword = new ItemStack(item("tetra:modular_sword"));
            apply(zoneSword, "sword/basic_blade", "basic_blade/pinkkicore_zone_soul");
            apply(zoneSword, "sword/basic_hilt", "basic_hilt/iron");
            assemble(zoneSword, level);
            zoneEquipment(level, "Tetra", zoneSword, ItemStack.EMPTY);
            demonMelee(level, "Tetra", sword);
            bow = new ItemStack(item("tetra:modular_bow"));
            apply(bow, "bow/straight_stave", "straight_stave/pinkkicore_demon_soul");
            apply(bow, "bow/basic_string", "basic_string/string");
            assemble(bow, level);
            shoot(level, "Tetra bow", bow, false, true);
            knife = new ItemStack(item("tetra:modular_sword"));
            apply(knife, "sword/throwing_knife", "throwing_knife/pinkkicore_demon_soul");
            apply(knife, "sword/basic_hilt", "basic_hilt/iron");
            assemble(knife, level);
            user = GalgameProbe.player(level);
            require(level.addFreshEntity(user), "Tetra Demon Soul knife shooter fixture");
            thrown = new se.mickelus.tetra.items.modular.ThrownModularItemEntity(level, user, knife);
            require(level.addFreshEntity(thrown), "Tetra Demon Soul knife projectile fixture");
            hit(level, "Tetra knife", user, thrown, true);
            System.out.println("GALGAME_PROBE Tetra Galgame/Demon Soul sword, bow and knife");
        }

        private static void apply(ItemStack item, String path, String variant) {
            var module = se.mickelus.tetra.module.ModuleRegistry.instance.getModule(new ResourceLocation("tetra:" + path));
            require(Arrays.stream(module.getVariantData()).anyMatch(entry -> entry.key.equals(variant)),
                "Tetra missing module variant " + variant);
            module.addModule(item, variant, null);
        }

        private static void assemble(ItemStack item, ServerLevel level) {
            ((se.mickelus.tetra.items.modular.IModularItem) item.getItem()).assemble(item, level, 0);
        }
    }

    private static Item item(String id) {
        return Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), id);
    }

    private static void melee(ServerLevel level, String host, ItemStack weapon) {
        require(DreamEquipment.containsGalgameSoul(weapon), host + " valid weapon material");
        var player = GalgameProbe.player(level);
        var effect = GuabaPotions.GALGAME.get();
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        player.attack(target(level));
        require(!player.hasEffect(effect), host + " unrelated weapon applied Galgame");
        player.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        GalgameProbe.tick(player);
        near(player.getAttributeValue(Attributes.MOVEMENT_SPEED), .108, host + " held material speed");
        player.attack(target(level));
        require(player.getEffect(effect) != null && player.getEffect(effect).getAmplifier() == 0
            && player.getEffect(effect).getDuration() == 200, host + " melee Galgame I");
    }

    private static void armor(ServerLevel level, String host, ItemStack armor) {
        require(DreamEquipment.containsGalgameSoul(armor), host + " valid armor material");
        var player = GalgameProbe.player(level);
        var effect = GuabaPotions.GALGAME.get();
        player.setItemSlot(EquipmentSlot.CHEST, armor);
        GalgameProbe.tick(player);
        require(player.hasEffect(effect), host + " armor did not grant Galgame");
        near(player.getMaxHealth(), 22, host + " armor health");
        near(player.getAttributeValue(Attributes.MOVEMENT_SPEED), .1188, host + " armor and Galgame speed");
        for (int i = 0; i < 220; i++) {
            player.doTick();
        }
        require(player.hasEffect(effect), host + " armor did not renew Galgame");
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        GalgameProbe.tick(player);
        near(player.getMaxHealth(), 20, host + " armor removed health");
        for (int i = 0; i < 200; i++) {
            player.doTick();
        }
        require(!player.hasEffect(effect), host + " removed armor renewed Galgame");
    }

    private static void zoneEquipment(ServerLevel level, String host, ItemStack weapon, ItemStack armor) {
        require(DreamEquipment.zoneWeapon(weapon), host + " native Zone Soul weapon");
        var player = GalgameProbe.player(level);
        var victim = target(level,true);
        var trance = io.github.vitech.pinkkicore.forge.zone.Zone.TRANCE.get();
        player.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        GalgameProbe.tick(player);
        player.attack(victim);
        require(victim.hasEffect(trance) && victim.getEffect(trance).getDuration() == 200, host + " Zone weapon hit");
        if (!armor.isEmpty()) {
            var zombie = EntityType.ZOMBIE.create(level);
            victim.setItemSlot(EquipmentSlot.CHEST, armor);
            victim.invulnerableTime = 0;
            require(victim.hurt(level.damageSources().mobAttack(zombie),3) && zombie.hasEffect(trance), host + " Zone armor retaliation");
        }
        System.out.println("ZONE_GEAR PASS " + host);
    }

    private static void demonMelee(ServerLevel level, String host, ItemStack weapon) {
        require(DreamEquipment.qualifiesAsDemonWeapon(weapon), host + " valid Demon Soul weapon");
        var player = GalgameProbe.player(level);
        var victim = target(level, true);
        NiumoChecks.buff(victim);
        player.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        GalgameProbe.tick(player);
        player.attack(victim);
        require(victim.getHealth() < 80 && !victim.hasEffect(MobEffects.MOVEMENT_SPEED)
            && !player.hasEffect(GuabaPotions.GALGAME.get()), host + " Demon Soul melee trait");
    }

    private static void demonArmor(ServerLevel level, String host, ItemStack armor) {
        require(DreamEquipment.containsDemonSoul(armor), host + " valid Demon Soul armor");
        var wearer = EntityType.ZOMBIE.create(level);
        wearer.setItemSlot(EquipmentSlot.CHEST, armor);
        var zombie = EntityType.ZOMBIE.create(level);
        NiumoChecks.buff(zombie);
        require(wearer.hurt(level.damageSources().mobAttack(zombie), 3)
            && !zombie.hasEffect(MobEffects.MOVEMENT_SPEED), host + " Demon Soul melee armor retaliation");
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, zombie);
        NiumoChecks.buff(zombie);
        wearer.invulnerableTime = 0;
        require(wearer.hurt(level.damageSources().arrow(arrow, zombie), 3)
            && !zombie.hasEffect(MobEffects.MOVEMENT_SPEED), host + " Demon Soul ranged armor retaliation");
        wearer.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        wearer.invulnerableTime = 0;
        NiumoChecks.buff(zombie);
        require(wearer.hurt(level.damageSources().mobAttack(zombie), 3)
            && zombie.hasEffect(MobEffects.MOVEMENT_SPEED), host + " armor trait persisted after unequip");
    }

    private static void shoot(ServerLevel level, String label, ItemStack weapon, boolean chargedCrossbow) {
        shoot(level, label, weapon, chargedCrossbow, false);
    }

    private static void shoot(ServerLevel level, String label, ItemStack weapon, boolean chargedCrossbow, boolean demon) {
        require(demon ? DreamEquipment.containsDemonSoul(weapon) : DreamEquipment.containsGalgameSoul(weapon),
            label + " valid ranged material");
        var user = GalgameProbe.player(level);
        user.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        user.setItemSlot(EquipmentSlot.OFFHAND,
            new ItemStack(label.endsWith("slingshot") ? item("silentgear:pebble") : Items.ARROW, 4));
        var origin = new AABB(user.position(), user.position()).inflate(12);
        require(level.addFreshEntity(user), label + " shooter fixture");
        if (chargedCrossbow) {
            ListTag ammo = new ListTag();
            ammo.add(new ItemStack(Items.ARROW).save(new CompoundTag()));
            weapon.getOrCreateTag().put("ChargedProjectiles", ammo);
            CrossbowItem.setCharged(weapon, true);
            weapon.use(level, user, InteractionHand.MAIN_HAND);
        } else {
            weapon.use(level, user, InteractionHand.MAIN_HAND);
            require(user.isUsingItem(), label + " could not start draw");
            for (int tick = 0; tick < 40; tick++) {
                user.doTick();
            }
            user.releaseUsingItem();
        }
        var arrows = level.getEntitiesOfClass(AbstractArrow.class, origin, arrow -> arrow.getOwner() == user);
        require(arrows.size() == 1, label + " post-launch arrow count: " + arrows.size());
        hit(level, label, user, arrows.get(0), demon);
    }

    private static void hit(ServerLevel level, String label, ServerPlayer user, AbstractArrow arrow) {
        hit(level, label, user, arrow, false);
    }

    private static void hit(ServerLevel level, String label, ServerPlayer user, AbstractArrow arrow, boolean demon) {
        var effect = GuabaPotions.GALGAME.get();
        require(!user.hasEffect(effect), label + " applied Galgame before hit");
        user.stopUsingItem();
        user.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
        var victim = target(level, demon);
        if (demon) NiumoChecks.buff(victim);
        victim.setPos(GalgameProbe.CENTER.getX() + .5, GalgameProbe.CENTER.getY(), GalgameProbe.CENTER.getZ() + .5);
        require(level.addFreshEntity(victim), label + " target fixture");
        arrow.setPos(victim.getX() - 1.1, victim.getY() + .6, victim.getZ());
        arrow.setDeltaMovement(new Vec3(1.6, 0, 0));
        arrow.tick();
        require(victim.getHealth() < victim.getMaxHealth(), label + " projectile did not hit");
        if (demon) {
            require(!victim.hasEffect(MobEffects.MOVEMENT_SPEED) && !user.hasEffect(effect),
                label + " did not apply Demon Soul after weapon swap");
        } else {
            require(user.hasEffect(effect) && user.getEffect(effect).getAmplifier() == 0 && !victim.hasEffect(effect),
                label + " hit did not buff shooter after weapon swap");
        }
        arrow.discard();
        victim.discard();
        level.removePlayerImmediately(user, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
    }

    private static LivingEntity target(ServerLevel level) {
        return target(level, false);
    }

    private static LivingEntity target(ServerLevel level, boolean demon) {
        var target = demon ? EntityType.SHEEP.create(level) : EntityType.COW.create(level);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        target.setHealth(80);
        target.setNoAi(true);
        target.moveTo(5, GalgameProbe.CENTER.getY(), 7.5, 0, 0);
        return target;
    }
}
