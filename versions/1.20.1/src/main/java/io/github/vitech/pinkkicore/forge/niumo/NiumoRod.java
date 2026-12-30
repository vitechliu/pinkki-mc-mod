package io.github.vitech.pinkkicore.forge.niumo;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import java.util.List;

/** Vanilla's successful attack path handles knockback, including the PvP velocity packet. */
public final class NiumoRod extends Item {
    public NiumoRod() { super(new Properties().stacksTo(1)); }

    @Override public int getEnchantmentLevel(ItemStack stack, Enchantment enchantment) {
        return enchantment == Enchantments.KNOCKBACK ? 10 : super.getEnchantmentLevel(stack, enchantment);
    }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.level() instanceof ServerLevel level) NiumoSounds.play(level, target.position(), SoundSource.PLAYERS);
        return true;
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Enchantments.KNOCKBACK.getFullname(10));
    }
}
