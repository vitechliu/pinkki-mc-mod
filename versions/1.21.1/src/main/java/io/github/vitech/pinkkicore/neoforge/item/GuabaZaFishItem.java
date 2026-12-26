package io.github.vitech.pinkkicore.neoforge.item;

import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.neoforge.entity.ThrownGuabaZaFish;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class GuabaZaFishItem extends Item {
    public GuabaZaFishItem() {
        super(new Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer thrower) {
            var fish = new ThrownGuabaZaFish(level, thrower);
            fish.setItem(stack);
            fish.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0F, 1.5F, 1F);
            if (!level.addFreshEntity(fish)) return InteractionResultHolder.fail(stack);

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
            PinkkiTriggers.THREW_GUABA_ZA_FISH.trigger(thrower);
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
