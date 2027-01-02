package io.github.vitech.pinkkicore.forge.compat.curios;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import io.github.vitech.pinkkicore.forge.effect.GuabaEffectFamily;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.galgame.GalgameAccessories;
import io.github.vitech.pinkkicore.forge.galgame.GalgameEffect;
import io.github.vitech.pinkkicore.forge.entity.ThrownGlassShard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import io.github.vitech.pinkkicore.forge.garrison.Covenant;
import io.github.vitech.pinkkicore.forge.garrison.GarrisonContent;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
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
            @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
                Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
                modifiers.put(Attributes.ARMOR, new AttributeModifier(uuid, "Pink blessing armor", 2, AttributeModifier.Operation.ADDITION));
                modifiers.put(Attributes.MAX_HEALTH, new AttributeModifier(uuid, "Pink blessing health", 2, AttributeModifier.Operation.ADDITION));
                return modifiers;
            }
        });
        CuriosApi.registerCurio(GarrisonContent.TERMINAL.get(), new ICurioItem() {
            @Override public boolean canEquip(SlotContext context, ItemStack stack) {
                return GalgameAccessories.SLOT.equals(context.identifier()) && !context.cosmetic()
                    && equippedTerminal(context.entity()).isEmpty();
            }

            @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
                Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
                if (GalgameAccessories.SLOT.equals(context.identifier()) && !context.cosmetic()) {
                    terminalModifier(modifiers, Attributes.MOVEMENT_SPEED, uuid, Covenant.SWIFTNESS, stack, 1000, AttributeModifier.Operation.MULTIPLY_TOTAL);
                    terminalModifier(modifiers, Attributes.ATTACK_SPEED, uuid, Covenant.DEXTERITY, stack, 1000, AttributeModifier.Operation.MULTIPLY_TOTAL);
                    int health = Covenant.health(Covenant.FORTITUDE.activeLayers(stack));
                    if (health > 0) modifiers.put(Attributes.MAX_HEALTH, new AttributeModifier(uuid,
                        "Garrison health", health, AttributeModifier.Operation.ADDITION));
                    terminalModifier(modifiers, Attributes.ARMOR, uuid, Covenant.SUPPORT, stack, 30, AttributeModifier.Operation.ADDITION);
                }
                return modifiers;
            }
        });
        FiveCursesRing.register();
        ParasolSlot.register();
        registerPinkki(io.github.vitech.pinkkicore.forge.zone.Zone.ADMIN.get());
        registerPinkki(io.github.vitech.pinkkicore.forge.zone.Zone.OWNER.get());
        registerPinkki(io.github.vitech.pinkkicore.forge.zone.Zone.VIP.get());
        registerPinkki(io.github.vitech.pinkkicore.forge.sunseed.Sunseed.GREAVES.get());
        registerPinkki(ModItems.FAVORITE_PERSON.get());
        registerPinkki(ModItems.SHATTERED_RAIN.get());
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CuriosIntegration::onShatteredRain);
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
            @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
                Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
                if (GalgameAccessories.SLOT.equals(context.identifier())) {
                    modifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(uuid, "Cat lover speed", 0.10,
                        AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
                return modifiers;
            }
        });
        registerPinkki(ModItems.GALGAME_HEART.get());
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CuriosIntegration::onApplicable);
        MinecraftForge.EVENT_BUS.addListener(CuriosIntegration::onCurioChange);
    }
    private static void onShatteredRain(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0) return;
        var charm = ModItems.SHATTERED_RAIN.get();
        if (player.getCooldowns().isOnCooldown(charm) || !wearingPinkki(player, charm)) return;
        player.getCooldowns().addCooldown(charm, 60);
        for (int i = 0; i < 4; i++) {
            double angle = player.getRandom().nextDouble() * 2 * Math.PI;
            player.serverLevel().addFreshEntity(new ThrownGlassShard(player.level(), player, angle));
        }
    }

    private static void terminalModifier(Multimap<Attribute, AttributeModifier> modifiers, Attribute attribute,
                                         UUID uuid, Covenant covenant, ItemStack stack, int divisor, AttributeModifier.Operation operation) {
        int layers = covenant.activeLayers(stack);
        double amount = divisor == 1000 ? Covenant.boost(layers, Covenant.MASTERY.layers(stack)) : (double) layers / divisor;
        if (layers > 0) modifiers.put(attribute, new AttributeModifier(uuid, "Garrison " + covenant.id, amount, operation));
    }

    public static ItemStack equippedTerminal(LivingEntity entity) {
        var inventory = CuriosApi.getCuriosInventory(entity).resolve();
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
        var inventory = CuriosApi.getCuriosInventory(entity).resolve();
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
        return CuriosApi.getCuriosInventory(entity).map(inv -> inv.findFirstCurio(ModItems.GUABA_HOOD.get()).isPresent()).orElse(false);
    }
    private static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() instanceof io.github.vitech.pinkkicore.forge.niumo.NiumoEffect
            && wearingNiumoHelmet(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
        if (event.getEffectInstance().getEffect() instanceof GuabaEffectFamily && wearingHood(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
    }
    private static void clearGuaba(LivingEntity entity) {
        if (entity.level().isClientSide) return;
        for (var effect : new ArrayList<>(entity.getActiveEffects())) {
            if (effect.getEffect() instanceof GuabaEffectFamily) entity.removeEffect(effect.getEffect());
        }
    }
}
