package io.github.vitech.pinkkicore.forge.item;

import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.entity.ThrownNewEgg;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public final class NewEggItem extends EggItem {
    public NewEggItem() {
        super(new Properties().stacksTo(16));
    }

    private static ThrownNewEgg projectile(Level level, ItemStack stack, double x, double y, double z) {
        var egg = new ThrownNewEgg(ModEntities.NEW_EGG.get(), level);
        egg.setPos(x, y, z);
        egg.setItem(stack);
        return egg;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var egg = projectile(level, stack, player.getX(), player.getEyeY() - 0.1, player.getZ());
            egg.setOwner(player);
            egg.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 1.5F, 1F);
            if (!level.addFreshEntity(egg)) return InteractionResultHolder.fail(stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EGG_THROW,
                SoundSource.PLAYERS, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void registerDispenser() {
        DispenserBlock.registerBehavior(ModItems.NEW_EGG.get(), new AbstractProjectileDispenseBehavior() {
            @Override
            protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
                return projectile(level, stack, pos.x(), pos.y(), pos.z());
            }
        });
    }
}
