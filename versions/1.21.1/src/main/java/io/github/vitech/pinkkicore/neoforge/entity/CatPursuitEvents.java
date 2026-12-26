package io.github.vitech.pinkkicore.neoforge.entity;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.minecraft.core.registries.Registries;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModInfo.ID)
public final class CatPursuitEvents {
    private static final String COUNT = "pinkkicore:cat_kills";
    private static final TagKey<EntityType<?>> CATS = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "cats"));
    private CatPursuitEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        if (eligible(victim)) {
            for (var dimension : level.getServer().getAllLevels()) CatPursuits.get(dimension).end(dimension, victim.getUUID());
        }
        if (victim instanceof JiaochouCat cat) {
            CatPursuits.get(level).forget(cat.getUUID());
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("message.pinkkicore.jiaochou_cat.death"), false);
            return;
        }
        if (!(victim instanceof Cat) && !victim.getType().is(CATS)) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity killer)
            || !killer.isAlive() || !eligible(killer)) return;
        CompoundTag data = killer.getPersistentData();
        if (killer instanceof Player) {
            if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
            data = data.getCompound(Player.PERSISTED_NBT_TAG);
        }
        long count = data.getLong(COUNT);
        if (count < Long.MAX_VALUE) count++;
        data.putLong(COUNT, count);
        if (ModList.get().isLoaded("curios") && CuriosIntegration.wearingPinkki(killer, ModItems.CAT_LOVER.get())) return;
        if (level.random.nextInt(20) >= count || !(killer.level() instanceof ServerLevel home)) return;
        var cat = ModEntities.JIAOCHOU_CAT.get().create(home);
        if (cat == null || !cat.moveNear(killer)) return;
        cat.begin(killer, count);
        if (home.addFreshEntity(cat)) {
            CatPursuits.get(home).track(cat);
            if (killer instanceof ServerPlayer player) PinkkiTriggers.JIAOCHOU_CAT.trigger(player);
        }
    }

    private static boolean eligible(LivingEntity entity) {
        return entity instanceof Player || EntityType.getKey(entity.getType()).getNamespace().equals(ModInfo.ID);
    }

    @SubscribeEvent
    public static void onLoad(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity() instanceof JiaochouCat cat && cat.quarry() != null
            && event.getLevel() instanceof ServerLevel level && !CatPursuits.get(level).active(cat.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof JiaochouCat cat && event.getLevel() instanceof ServerLevel level) {
            var reason = cat.getRemovalReason();
            if (reason != null && reason.shouldDestroy()) CatPursuits.get(level).forget(cat.getUUID());
            else CatPursuits.get(level).moved(cat);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % 400 == 0) {
            CatPursuits.get(level).wakeDistantCats(level);
        }
    }
}
