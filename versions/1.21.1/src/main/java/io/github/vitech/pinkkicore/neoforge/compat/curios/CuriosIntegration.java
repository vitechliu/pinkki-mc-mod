package io.github.vitech.pinkkicore.neoforge.compat.curios;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaEffectFamily;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameAccessories;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameEffect;
import io.github.vitech.pinkkicore.neoforge.entity.ThrownGlassShard;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import io.github.vitech.pinkkicore.neoforge.garrison.Covenant;
import io.github.vitech.pinkkicore.neoforge.garrison.GarrisonContent;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Only loaded after ModList confirms the optional Curios dependency. */
public final class CuriosIntegration {
    private CuriosIntegration() {}
    public static void register() {
        CuriosApi.registerCurio(ModItems.GUABA_HOOD.get(), new ICurioItem() {
            @Override public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) { clearGuaba(context.entity()); }
            @Override public void curioTick(SlotContext context, ItemStack stack) { clearGuaba(context.entity()); }
        });
        CuriosApi.registerCurio(ModItems.PINK_BLESSING.get(), new ICurioItem() {
            @Override public Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext context, net.minecraft.resources.ResourceLocation uuid, ItemStack stack) {
                Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
                modifiers.put(Attributes.ARMOR, new AttributeModifier(uuid, 2, AttributeModifier.Operation.ADD_VALUE));
                modifiers.put(Attributes.MAX_HEALTH, new AttributeModifier(uuid, 2, AttributeModifier.Operation.ADD_VALUE));
                return modifiers;
            }
        });
        CuriosApi.registerCurio(GarrisonContent.TERMINAL.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return GalgameAccessories.SLOT.equals(context.identifier()) && !context.cosmetic()
                    && equippedTerminal(context.entity()).isEmpty();
            }

            @Override public Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext context, net.minecraft.resources.ResourceLocation uuid, ItemStack stack) {
                Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
                if (GalgameAccessories.SLOT.equals(context.identifier()) && !context.cosmetic()) {
                    terminalModifier(modifiers, Attributes.MOVEMENT_SPEED, uuid, Covenant.SWIFTNESS, stack, 1000, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    terminalModifier(modifiers, Attributes.ATTACK_SPEED, uuid, Covenant.DEXTERITY, stack, 1000, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    terminalModifier(modifiers, Attributes.ARMOR, uuid, Covenant.FORTITUDE, stack, 30, AttributeModifier.Operation.ADD_VALUE);
                }
                return modifiers;
            }
        });
        FiveCursesRing.register();
        registerPinkki(io.github.vitech.pinkkicore.neoforge.zone.Zone.ADMIN.get());
        registerPinkki(io.github.vitech.pinkkicore.neoforge.zone.Zone.OWNER.get());
        registerPinkki(io.github.vitech.pinkkicore.neoforge.zone.Zone.VIP.get());
        registerPinkki(io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed.GREAVES.get());
        registerPinkki(ModItems.FAVORITE_PERSON.get());
        registerPinkki(ModItems.SHATTERED_RAIN.get());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CuriosIntegration::onShatteredRain);
        CuriosApi.registerCurio(ModItems.NIUMO_HELMET.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return "head".equals(context.identifier()) || GalgameAccessories.SLOT.equals(context.identifier());
            }
        });
        CuriosApi.registerCurio(ModItems.NIUMO_WHISKERS.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return "necklace".equals(context.identifier());
            }
        });
        CuriosApi.registerCurio(ModItems.COUNTER_BRACELET.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return "bracelet".equals(context.identifier()) || GalgameAccessories.SLOT.equals(context.identifier());
            }
        });
        CuriosApi.registerCurio(ModItems.CAT_LOVER.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return GalgameAccessories.SLOT.equals(context.identifier())
                    && !wearingPinkki(context.entity(), ModItems.CAT_LOVER.get());
            }
            @Override public Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext context, net.minecraft.resources.ResourceLocation uuid, ItemStack stack) {
                Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
                if (GalgameAccessories.SLOT.equals(context.identifier())) {
                    modifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(uuid, 0.10,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
                return modifiers;
            }
        });
        registerPinkki(ModItems.GALGAME_HEART.get());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CuriosIntegration::onApplicable);
        NeoForge.EVENT_BUS.addListener(CuriosIntegration::onCurioChange);
    }
    private static void onShatteredRain(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0) return;
        var charm = ModItems.SHATTERED_RAIN.get();
        if (player.getCooldowns().isOnCooldown(charm) || !wearingPinkki(player, charm)) return;
        player.getCooldowns().addCooldown(charm, 60);
        for (int i = 0; i < 4; i++) {
            double angle = player.getRandom().nextDouble() * 2 * Math.PI;
            player.serverLevel().addFreshEntity(new ThrownGlassShard(player.level(), player, angle));
        }
    }

    private static void terminalModifier(Multimap<net.minecraft.core.Holder<Attribute>, AttributeModifier> modifiers, net.minecraft.core.Holder<Attribute> attribute,
                                         net.minecraft.resources.ResourceLocation uuid, Covenant covenant, ItemStack stack, int divisor, AttributeModifier.Operation operation) {
        int layers = covenant.layers(stack);
        if (layers > 0) modifiers.put(attribute, new AttributeModifier(uuid, (double) layers / divisor, operation));
    }

    public static ItemStack equippedTerminal(LivingEntity entity) {
        var inventory = CuriosApi.getCuriosInventory(entity);
        var slot = inventory.flatMap(handler -> handler.getStacksHandler(GalgameAccessories.SLOT));
        if (slot.isEmpty()) return ItemStack.EMPTY;
        var stacks = slot.get().getStacks();
        for (int i = 0; i < stacks.getSlots(); i++) {
            var stack = stacks.getStackInSlot(i);
            if (stack.is(GarrisonContent.TERMINAL.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static boolean wearingPinkki(LivingEntity entity, Item item) {
        return wearingSlot(entity, item, GalgameAccessories.SLOT);
    }

    public static boolean wearingCounterBracelet(LivingEntity entity) {
        var bracelet = ModItems.COUNTER_BRACELET.get();
        return wearingPinkki(entity, bracelet) || wearingSlot(entity, bracelet, "bracelet");
    }

    public static boolean wearingNiumoHelmet(LivingEntity entity) {
        var helmet = ModItems.NIUMO_HELMET.get();
        return wearingSlot(entity, helmet, "head") || wearingPinkki(entity, helmet);
    }

    public static boolean wearingNiumoWhiskers(LivingEntity entity) {
        return wearingSlot(entity, ModItems.NIUMO_WHISKERS.get(), "necklace");
    }

    private static boolean wearingSlot(LivingEntity entity, Item item, String id) {
        var inventory = CuriosApi.getCuriosInventory(entity);
        var slot = inventory.flatMap(handler -> handler.getStacksHandler(id));
        if (slot.isEmpty()) {
            return false;
        }
        var equipped = slot.get().getStacks();
        for (int index = 0; index < equipped.getSlots(); index++) {
            if (equipped.getStackInSlot(index).is(item)) {
                return true;
            }
        }
        return false;
    }

    private static void onCurioChange(CurioChangeEvent event) {
        if (event.getEntity() instanceof Player player && GalgameAccessories.SLOT.equals(event.getIdentifier())
            && (event.getFrom().is(ModItems.GALGAME_HEART.get()) || event.getTo().is(ModItems.GALGAME_HEART.get()))) {
            GalgameEffect.syncHeart(player);
        }
    }

    private static void registerPinkki(Item item) {
        CuriosApi.registerCurio(item, new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return GalgameAccessories.SLOT.equals(context.identifier());
            }
        });
    }

    private static boolean wearingHood(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity).map(inv -> inv.findFirstCurio(stack -> stack.is(ModItems.GUABA_HOOD.get())).isPresent()).orElse(false);
    }
    private static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().value() instanceof io.github.vitech.pinkkicore.neoforge.niumo.NiumoEffect
            && wearingNiumoHelmet(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
        if (event.getEffectInstance().getEffect().value() instanceof GuabaEffectFamily && wearingHood(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
    private static void clearGuaba(LivingEntity entity) {
        if (entity.level().isClientSide) return;
        for (var effect : new ArrayList<>(entity.getActiveEffects())) {
            if (effect.getEffect().value() instanceof GuabaEffectFamily) entity.removeEffect(effect.getEffect());
        }
    }
}
