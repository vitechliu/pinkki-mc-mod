package io.github.vitech.pinkkicore.forge.entity;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class MobNames {
    private MobNames() {}

    @SubscribeEvent
    public static void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && MobFactions.isPinkkiCoreMob(mob)) {
            mob.setCustomName(mob.getType().getDescription());
            mob.setCustomNameVisible(true);
        }
    }

    static void restore(Mob mob, CompoundTag tag) {
        restore(mob, tag, mob.getType().getDescription());
    }

    static void restore(Mob mob, CompoundTag tag, Component defaultName) {
        if (!tag.contains("CustomName", Tag.TAG_STRING)) {
            mob.setCustomName(defaultName);
            mob.setCustomNameVisible(true);
        } else if (!tag.contains("CustomNameVisible", Tag.TAG_BYTE)) {
            mob.setCustomNameVisible(true);
        }
    }

    static void saveVisibility(Mob mob, CompoundTag tag) {
        // Vanilla omits false. Keep explicit hiding distinct from old saves with no setting.
        tag.putBoolean("CustomNameVisible", mob.isCustomNameVisible());
    }
}
