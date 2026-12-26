package io.github.vitech.pinkkicore.neoforge.entity;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class MobNames {
    private MobNames() {}

    @SubscribeEvent
    public static void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && MobFactions.isPinkkiCoreMob(mob)) {
            mob.setCustomName(mob.getType().getDescription());
            mob.setCustomNameVisible(true);
        }
    }

    public static void restore(Mob mob, CompoundTag tag) {
        restore(mob, tag, mob.getType().getDescription());
    }

    public static void restore(Mob mob, CompoundTag tag, Component defaultName) {
        if (!tag.contains("CustomName", Tag.TAG_STRING)) {
            mob.setCustomName(defaultName);
            mob.setCustomNameVisible(true);
        } else if (!tag.contains("CustomNameVisible", Tag.TAG_BYTE)) {
            mob.setCustomNameVisible(true);
        }
    }

    public static void saveVisibility(Mob mob, CompoundTag tag) {
        // Vanilla omits false. Keep explicit hiding distinct from old saves with no setting.
        tag.putBoolean("CustomNameVisible", mob.isCustomNameVisible());
    }
}
