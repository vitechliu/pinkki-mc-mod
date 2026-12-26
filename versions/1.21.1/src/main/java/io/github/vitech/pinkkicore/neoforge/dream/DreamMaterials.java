package io.github.vitech.pinkkicore.neoforge.dream;

import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;

/** The outer bridge can load without the three optional mods. Each nested class has a single host. */
final class DreamMaterials {
    private DreamMaterials() {}

    static int silentGear(ItemStack stack) {
        return SilentGear.effects(stack);
    }

    private static final class SilentGear {
        static int effects(ItemStack stack) {
            if (!(stack.getItem() instanceof GearItem) || GearHelper.isBroken(stack)) {
                return 0;
            }
            int effects = 0;
            for (var part : GearData.getConstruction(stack).parts()) {
                for (var material : part.getMaterials()) {
                    effects |= DreamEquipment.forMaterial(material.getId());
                }
            }
            return effects;
        }
    }
}
