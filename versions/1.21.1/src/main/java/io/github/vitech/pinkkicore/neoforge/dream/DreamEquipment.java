package io.github.vitech.pinkkicore.neoforge.dream;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameEquipment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import java.util.UUID;

@EventBusSubscriber(modid = ModInfo.ID)
public final class DreamEquipment {
    static final int CLOUD = 1;
    static final int NETHER = 2;
    static final int GALGAME = 4;
    static final int DEMON = 8;
    static final int SUN = 16;
    static final int ZONE = 32;
    private static final net.minecraft.resources.ResourceLocation SUN_SPEED = net.minecraft.resources.ResourceLocation.parse("pinkkicore:sun_speed");
    private static final net.minecraft.resources.ResourceLocation GALGAME_SPEED = net.minecraft.resources.ResourceLocation.parse("pinkkicore:galgame_speed");
    private static final net.minecraft.resources.ResourceLocation GALGAME_HEALTH = net.minecraft.resources.ResourceLocation.parse("pinkkicore:galgame_health");
    private static final net.minecraft.resources.ResourceLocation LIGHTWEIGHT = net.minecraft.resources.ResourceLocation.parse("pinkkicore:lightweight");
    private static final net.minecraft.resources.ResourceLocation NETHER_ATTACK = net.minecraft.resources.ResourceLocation.parse("pinkkicore:nether_attack");
    private static final net.minecraft.resources.ResourceLocation NETHER_ARMOR = net.minecraft.resources.ResourceLocation.parse("pinkkicore:nether_armor");
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private DreamEquipment() {}

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refresh(player);
        }
    }

    @SubscribeEvent
    public static void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSlot() != EquipmentSlot.OFFHAND) {
            refresh(player);
        }
    }

    @SubscribeEvent
    public static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            refresh(player);
        }
    }

    private static void refresh(ServerPlayer player) {
        boolean active = player.isAlive() && !player.isSpectator();
        boolean inNether = active && player.level().dimension().equals(Level.NETHER);
        ItemStack mainHand = player.getMainHandItem();
        int held = active ? effects(mainHand) : 0;
        boolean sun = active && (heldSunavalon(player, mainHand, held) || heldSunavalon(player, player.getOffhandItem(), effects(player.getOffhandItem())));
        boolean lightweight = (held & CLOUD) != 0;
        double armorBonus = 0;
        boolean galgameArmor = false;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            int worn = active ? effects(armor) : 0;
            sun |= (worn & SUN) != 0 && contributes(armor, slot, Attributes.ARMOR);
            lightweight |= (worn & CLOUD) != 0;
            galgameArmor |= (worn & GALGAME) != 0 && contributes(armor, slot, Attributes.ARMOR);
            if (inNether && (worn & NETHER) != 0 && contributes(armor, slot, Attributes.ARMOR)) {
                armorBonus += 2;
            }
        }
        update(player.getAttribute(Attributes.MOVEMENT_SPEED), SUN_SPEED, "pinkkicore.sunavalon_speed",
            sun ? -0.05 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        var blessing = io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed.BLESSING;
        var current = player.getEffect(blessing);
        if (sun && (current == null || current.getDuration() <= 10)) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(blessing, 40, 0, true, false, true));
        } else if (!sun && current != null) player.removeEffect(blessing);
        boolean netherAttack = inNether && (held & NETHER) != 0
            && contributes(mainHand, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
        update(player.getAttribute(Attributes.MOVEMENT_SPEED), LIGHTWEIGHT, "pinkkicore.dream_lightweight",
            lightweight ? 0.08 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        update(player.getAttribute(Attributes.ATTACK_DAMAGE), NETHER_ATTACK, "pinkkicore.nether_dream_attack",
            netherAttack ? 2 : 0, AttributeModifier.Operation.ADD_VALUE);
        update(player.getAttribute(Attributes.ARMOR), NETHER_ARMOR, "pinkkicore.nether_dream_armor",
            armorBonus, AttributeModifier.Operation.ADD_VALUE);
        boolean galgameHeld = (held & GALGAME) != 0 && isWeapon(mainHand);
        update(player.getAttribute(Attributes.MOVEMENT_SPEED), GALGAME_SPEED, "pinkkicore.galgame_soul_speed",
            galgameArmor || galgameHeld ? 0.08 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        boolean removingHealth = !galgameArmor && health != null && health.getModifier(GALGAME_HEALTH) != null;
        update(health, GALGAME_HEALTH, "pinkkicore.galgame_soul_health",
            galgameArmor ? 2 : 0, AttributeModifier.Operation.ADD_VALUE);
        if (removingHealth && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        if (galgameArmor) {
            GalgameEquipment.refreshArmor(player);
        }
    }

    private static boolean heldSunavalon(ServerPlayer player, ItemStack stack, int materialFlags) {
        return (materialFlags & SUN) != 0 && player.getEquipmentSlotForItem(stack).getType() == EquipmentSlot.Type.HAND;
    }

    public static boolean hasSunavalon(ServerPlayer player) {
        if (heldSunavalon(player, player.getMainHandItem(), effects(player.getMainHandItem()))
                || heldSunavalon(player, player.getOffhandItem(), effects(player.getOffhandItem()))) return true;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            if ((effects(armor) & SUN) != 0 && contributes(armor, slot, Attributes.ARMOR)) return true;
        }
        return false;
    }

    public static boolean containsGalgameSoul(ItemStack stack) {
        return (effects(stack) & GALGAME) != 0;
    }

    public static boolean qualifiesAsGalgameWeapon(ItemStack stack) {
        return isWeapon(stack) && containsGalgameSoul(stack);
    }

    public static boolean containsDemonSoul(ItemStack stack) {
        return (effects(stack) & DEMON) != 0;
    }

    public static boolean qualifiesAsDemonWeapon(ItemStack stack) {
        return isWeapon(stack) && containsDemonSoul(stack);
    }

    public static boolean wearsDemonArmor(net.minecraft.world.entity.LivingEntity wearer) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = wearer.getItemBySlot(slot);
            if (contributes(armor, slot, Attributes.ARMOR) && containsDemonSoul(armor)) return true;
        }
        return false;
    }

    public static boolean zoneWeapon(ItemStack stack) {
        return isWeapon(stack) && (effects(stack) & ZONE) != 0;
    }

    public static boolean zoneArmor(net.minecraft.world.entity.LivingEntity wearer) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            var stack = wearer.getItemBySlot(slot);
            if (contributes(stack, slot, Attributes.ARMOR) && (effects(stack) & ZONE) != 0) return true;
        }
        return false;
    }

    private static boolean isWeapon(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem
            || contributes(stack, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
    }

    private static boolean contributes(ItemStack stack, EquipmentSlot slot, net.minecraft.core.Holder<Attribute> attribute) {
        boolean[] positive = {false};
        stack.forEachModifier(slot, (key, modifier) -> {
            if (key.equals(attribute) && modifier.amount() > 0) positive[0] = true;
        });
        return positive[0];
    }

    private static void update(AttributeInstance attribute, net.minecraft.resources.ResourceLocation id, String name, double amount,
                               AttributeModifier.Operation operation) {
        if (attribute == null) {
            return;
        }
        AttributeModifier existing = attribute.getModifier(id);
        if (existing != null) {
            if (existing.amount() == amount) {
                return;
            }
            attribute.removeModifier(id);
        }
        if (amount != 0) {
            attribute.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    private static int effects(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        int effects = 0;
        if (ModList.get().isLoaded("silentgear")) {
            effects |= DreamMaterials.silentGear(stack);
        }
        return effects;
    }

    static int forMaterial(ResourceLocation id) {
        if (!id.getNamespace().equals(ModInfo.ID)) {
            return 0;
        }
        return switch (id.getPath()) {
            case "cloud_dream", "guaba_cloud_dream" -> CLOUD;
            case "nether_dream", "guaba_nether_dream" -> NETHER;
            case "galgame_soul" -> GALGAME;
            case "demon_soul" -> DEMON;
            case "zone_soul" -> ZONE;
            case "sunavalon_soul" -> SUN;
            default -> 0;
        };
    }
}
