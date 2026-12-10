package io.github.vitech.pinkkicore.forge.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.silence.SilenceField;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class SilentBladeItem extends SwordItem {
    private static final String RECOVERS_AT = "PinkkiSilenceRecoversAt";
    private static final int RANGE = 8;
    private static final int QUIET_TICKS = 200;
    private static final UUID ATTACK_CORRECTION = UUID.fromString("c16cb785-25f4-42c4-9fce-23670e33bc0c");
    private final Multimap<Attribute, AttributeModifier> weakened;

    public SilentBladeItem() {
        // Player base 1 + diamond tier 3 + blade 46 = 50 health points.
        super(Tiers.DIAMOND, 46, -2.4F, new Properties().durability(666));
        var modifiers = ImmutableMultimap.<Attribute, AttributeModifier>builder();
        modifiers.putAll(Attributes.ATTACK_SPEED, getDefaultAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_SPEED));
        modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
            1, AttributeModifier.Operation.ADDITION));
        weakened = modifiers.build();
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.pinkkicore.silent_blade.flavor")
            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND && stack.hasTag() && stack.getTag().contains(RECOVERS_AT)) return weakened;
        return super.getAttributeModifiers(slot, stack);
    }

    private static void recover(ItemStack blade, long now) {
        if (blade.hasTag() && blade.getTag().contains(RECOVERS_AT) && now >= blade.getTag().getLong(RECOVERS_AT)) {
            blade.removeTagKey(RECOVERS_AT);
        }
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide) recover(stack, level.getGameTime());
    }

    private static void weaken(ItemStack blade, ServerLevel level) {
        blade.getOrCreateTag().putLong(RECOVERS_AT, level.getGameTime() + QUIET_TICKS);
    }

    private static boolean hearsVibrations(LivingEntity holder) {
        return SilenceField.nearestSquared(holder, SilenceField.MUTED) > SilenceField.MUTED * SilenceField.MUTED;
    }

    @Override public boolean hurtEnemy(ItemStack blade, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel level) {
            if (hearsVibrations(attacker)) weaken(blade, level);
            if (attacker instanceof Player player) clearAttackCorrection(player);
        }
        return super.hurtEnemy(blade, target, attacker);
    }

    @Override public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        if (!player.level().isClientSide) {
            // A hotbar change and an attack can arrive before vanilla's next equipment tick.
            recover(stack, player.level().getGameTime());
            var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
            var equipped = attack.getModifier(BASE_ATTACK_DAMAGE_UUID);
            double cached = equipped == null ? 0 : equipped.getAmount();
            double desired = stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE).stream()
                .filter(modifier -> modifier.getId().equals(BASE_ATTACK_DAMAGE_UUID))
                .mapToDouble(AttributeModifier::getAmount).sum();
            if (desired != cached) {
                attack.addTransientModifier(new AttributeModifier(ATTACK_CORRECTION, "Silent blade swing",
                    desired - cached, AttributeModifier.Operation.ADDITION));
            }
        }
        return super.onLeftClickEntity(stack, player, target);
    }

    private static void clearAttackCorrection(Player player) {
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(ATTACK_CORRECTION);
    }

    // Blocked attacks can skip hurtEnemy. A one-swing adjustment must not carry into the next attack.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeAttack(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide) clearAttackCorrection(event.getEntity());
    }

    @SubscribeEvent
    public static void endTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) clearAttackCorrection(event.player);
    }

    private static boolean holdsBlade(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof SilentBladeItem || entity.getOffhandItem().getItem() instanceof SilentBladeItem;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGameEvent(VanillaGameEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getVanillaEvent().is(GameEventTags.VIBRATIONS)) return;
        Vec3 origin = event.getEventPosition();
        for (LivingEntity holder : level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(RANGE),
                entity -> entity.isAlive() && !entity.isSpectator() && holdsBlade(entity))) {
            if (holder.distanceToSqr(origin) > RANGE * RANGE || !hearsVibrations(holder)) continue;
            var sensor = new BladeSensor(holder);
            if (new VibrationSystem.Listener(sensor).handleGameEvent(level, event.getVanillaEvent(), event.getContext(), origin)) {
                for (ItemStack held : holder.getHandSlots()) {
                    if (held.getItem() instanceof SilentBladeItem) weaken(held, level);
                }
            }
        }
    }

    // Let vanilla filter sneaking, dampening entities and wool occlusion. The blade responds at detection time.
    private static final class BladeSensor implements VibrationSystem, VibrationSystem.User {
        private final Data data = new Data();
        private final PositionSource source;

        BladeSensor(Entity holder) { source = new EntityPositionSource(holder, 0); }
        @Override public Data getVibrationData() { return data; }
        @Override public User getVibrationUser() { return this; }
        @Override public int getListenerRadius() { return RANGE; }
        @Override public PositionSource getPositionSource() { return source; }
        @Override public boolean canReceiveVibration(ServerLevel level, BlockPos pos, GameEvent event, GameEvent.Context ctx) { return true; }
        @Override public void onReceiveVibration(ServerLevel level, BlockPos pos, GameEvent event, Entity entity,
                                                 Entity projectileOwner, float distance) {}
    }
}
