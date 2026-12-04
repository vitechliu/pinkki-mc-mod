package io.github.vitech.pinkkicore.test;

import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;

import static io.github.vitech.pinkkicore.test.GalgameProbe.CENTER;
import static io.github.vitech.pinkkicore.test.GalgameProbe.near;
import static io.github.vitech.pinkkicore.test.GalgameProbe.require;

final class NiumatoChecks {
    private NiumatoChecks() {}

    static void run(ServerLevel level) {
        var sword = (SwordItem) ModItems.NIUMATO.get();
        var blade = new ItemStack(sword);
        require(blade.getMaxDamage() == 1000, "Niumato durability");
        near(sword.getDamage() + 1, 2 * (((SwordItem) Items.NETHERITE_SWORD).getDamage() + 1),
            "Niumato attack damage");
        GalgameProbe.recipe(level, sword, "niumato",
            null, null, ModItems.NIUMO.get(), null, Items.NETHERITE_INGOT, null, PinkOreContent.INGOT.get(), null, null);

        var player = GalgameProbe.player(level);
        player.moveTo(4.5, CENTER.getY(), 9.5, -90, 0);
        player.setNoGravity(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, blade);
        blade.enchant(Enchantments.UNBREAKING, 3);

        var target = zombie(level, 10.5, 101);
        var behind = zombie(level, 11.5, 20);
        target.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1000, 3));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1000));
        target.setAbsorptionAmount(4);

        use(player, 99);
        player.releaseUsingItem();
        near(target.getHealth(), 101, "short charge");
        require(blade.getDamageValue() == 0, "short charge cost");
        use(player, 99);
        require(player.isUsingItem(), "charge ended before tick 100");
        player.doTick();
        near(target.getHealth(), 54.5, "slash half max health with four absorption");
        near(target.getAbsorptionAmount(), 0, "slash absorption");
        near(behind.getHealth(), 20, "slash hit the rear target");
        require(!target.hasEffect(MobEffects.MOVEMENT_SPEED) && !target.hasEffect(MobEffects.DAMAGE_RESISTANCE)
            && blade.getDamageValue() == 51 && !player.isUsingItem(), "slash effect or rounded durability");

        BlockPos wall = new BlockPos(8, CENTER.getY()+1, 9);
        level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        target.invulnerableTime = 0;
        use(player, 100);
        near(target.getHealth(), 54.5, "wall obstruction");
        require(blade.getDamageValue() == 51, "blocked slash cost");
        level.removeBlock(wall, false);

        target.setPos(13.5, CENTER.getY(), 9.5);
        behind.discard();
        use(player, 100);
        near(target.getHealth(), 54.5, "out of range");
        require(blade.getDamageValue() == 51, "missed slash cost");

        target.setPos(10.5, CENTER.getY(), 9.5);
        target.setHealth(7);
        target.invulnerableTime = 0;
        use(player, 100);
        require(!target.isAlive() && blade.getDamageValue() == 58, "overkill counted as actual damage");
        target.discard();

        var last = zombie(level, 10.5, 20);
        blade.setDamageValue(999);
        use(player, 100);
        require(blade.isEmpty() && last.getHealth() == 10, "exhausted blade did not break");
        last.discard();
        System.out.println("GALGAME_PROBE Niumato recipe, 100-tick slash, absorption, effect, obstruction, range and durability");
    }

    private static void use(ServerPlayer player, int ticks) {
        player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
        for (int tick = 0; tick < ticks; tick++) player.doTick();
    }

    private static net.minecraft.world.entity.monster.Zombie zombie(ServerLevel level, double x, double health) {
        var zombie = EntityType.ZOMBIE.create(level);
        zombie.setNoAi(true);
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        zombie.setHealth((float) health);
        zombie.setPos(x, CENTER.getY(), 9.5);
        require(level.addFreshEntity(zombie), "Niumato target fixture");
        return zombie;
    }
}
