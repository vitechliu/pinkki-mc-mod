package io.github.vitech.pinkkicore.neoforge.item;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class RainAndClawEvents {
    private RainAndClawEvents() {}

    @SubscribeEvent
    public static void collectRain(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntity();
        var level = event.getLevel();
        var bottles = event.getItemStack();
        if (!bottles.is(Items.GLASS_BOTTLE) || !level.isRainingAt(player.blockPosition())) return;

        var eye = player.getEyePosition();
        var end = eye.add(player.getLookAngle().scale(player.blockInteractionRange()));
        if (level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player))
                .getType() != HitResult.Type.MISS) return;
        if (!level.isClientSide) {
            player.setItemInHand(event.getHand(),
                ItemUtils.createFilledResult(bottles, player, new ItemStack(ModItems.RAINWATER.get())));
            player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
            level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1, 1);
            player.gameEvent(GameEvent.FLUID_PICKUP);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void dropClaw(LivingDropsEvent event) {
        if (event.getEntity() instanceof Chicken chicken && chicken.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                && chicken.getRandom().nextBoolean()) {
            event.getDrops().add(new ItemEntity(chicken.level(), chicken.getX(), chicken.getY(), chicken.getZ(),
                new ItemStack(ModItems.CHICKEN_CLAW.get())));
        }
    }
}
