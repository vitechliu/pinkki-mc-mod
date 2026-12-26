package io.github.vitech.pinkkicore.neoforge.item;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.niumo.NiumoEffect;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public final class NiumatoItem extends SwordItem {
    public static final ResourceKey<DamageType> SLASH = ResourceKey.create(Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "niumato_slash"));
    private static final int CHARGE_TICKS = 100;
    private static final double RANGE = 8;

    public NiumatoItem() {
        // The blade contributes 15 attack damage on top of the player's base 1.
        super(Tiers.NETHERITE, new Properties().attributes(createAttributes(Tiers.NETHERITE, 11, -2.4F)).durability(1000).fireResistant());
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return CHARGE_TICKS;
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server && user instanceof Player player && player.isAlive() && !player.isSpectator()) {
            slash(server, player, stack);
        }
        return stack;
    }

    private static void slash(ServerLevel level, Player player, ItemStack blade) {
        InteractionHand hand = player.getUsedItemHand();
        var start = player.getEyePosition();
        var end = start.add(player.getLookAngle().scale(RANGE));
        var block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() == HitResult.Type.BLOCK) end = block.getLocation();
        var bounds = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1);
        var hit = ProjectileUtil.getEntityHitResult(level, player, start, end, bounds,
            entity -> entity instanceof LivingEntity living && living.isAlive() && living.isPickable() && !living.isSpectator(), 0);
        level.playSound(null, player, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1, 0.85F);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) return;

        float damage = target.getMaxHealth() * 0.5F;
        float health = target.getHealth();
        float absorption = target.getAbsorptionAmount();
        var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SLASH);
        if (!target.hurt(new DamageSource(type, player), damage)) return;

        float dealt = Math.max(0, health - target.getHealth()) + Math.max(0, absorption - target.getAbsorptionAmount());
        if (dealt <= 0) return;
        NiumoEffect.apply(target);
        var impact = hit.getLocation();
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, impact.x, impact.y, impact.z, 1, 0, 0, 0, 0);
        spendDurability(blade, player, hand, dealt);
    }

    private static void spendDurability(ItemStack blade, Player player, InteractionHand hand, float damage) {
        if (player.getAbilities().instabuild || !blade.isDamageableItem()) return;
        int remaining = blade.getMaxDamage() - blade.getDamageValue();
        int cost = (int) Math.ceil(damage);
        if (cost < remaining) {
            blade.setDamageValue(blade.getDamageValue() + cost);
            return;
        }
        player.onEquippedItemBroken(blade.getItem(), net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        player.awardStat(Stats.ITEM_BROKEN.get(blade.getItem()));
        blade.shrink(1);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.pinkkicore.niumato").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.pinkkicore.niumato.flavor")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
