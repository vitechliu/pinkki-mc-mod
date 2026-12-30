package io.github.vitech.pinkkicore.forge.curses;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.entity.MobFactions;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.zone.ZoneCombat;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** Only acquire a target. Never add an attack or displace an existing retaliation/faction goal. */
@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class HatredGoal extends NearestAttackableTargetGoal<Player> {
    private static final Set<EntityType<?>> VANILLA = Set.of(EntityType.BEE, EntityType.DOLPHIN,
        EntityType.ENDERMAN, EntityType.IRON_GOLEM, EntityType.LLAMA, EntityType.TRADER_LLAMA,
        EntityType.PANDA, EntityType.POLAR_BEAR, EntityType.SPIDER, EntityType.CAVE_SPIDER,
        EntityType.WOLF, EntityType.ZOMBIFIED_PIGLIN, EntityType.PIGLIN);

    private HatredGoal(Mob mob) {
        super(mob, Player.class, 10, true, false, target -> eligible(mob, target));
    }

    public static boolean eligible(Mob mob, LivingEntity target) {
        if (!(target instanceof Player player) || player.isCreative() || player.isSpectator() || !player.isAlive()
            || mob.isBaby() || mob.isNoAi() || mob.isAlliedTo(player) || !mob.canAttack(player)
            || mob instanceof TamableAnimal pet && pet.isTame()
            || mob instanceof AbstractHorse horse && horse.isTamed()
            || mob instanceof IronGolem golem && golem.isPlayerCreated()
            || mob instanceof Bee bee && bee.hasStung()) return false;
        return supported(mob) && (!MobFactions.isPinkkiCoreMob(mob) || !ZoneCombat.protectedFromTargeting(player))
            && CurseProgress.cursed(player, Curse.HATRED);
    }

    private static boolean supported(Mob mob) {
        var type = mob.getType();
        return VANILLA.contains(type) || type == ModEntities.BINGWA.get() || type == ModEntities.PINKKI.get()
            || type == ModEntities.INK_PASTA.get() || type == ModEntities.LAO_CAI.get();
    }

    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !ModList.get().isLoaded("curios") || !(event.getEntity() instanceof Mob mob)
            || !supported(mob) || mob instanceof Piglin) return;
        if (mob.targetSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof HatredGoal))
            mob.targetSelector.addGoal(6, new HatredGoal(mob));
    }

    @Override public boolean canUse() {
        return mob.getTarget() == null && super.canUse();
    }

    @Override public boolean canContinueToUse() {
        return mob.getTarget() == target && eligible(mob, target) && super.canContinueToUse();
    }

    @Override public void stop() {
        if (mob.getTarget() == target && mob instanceof NeutralMob neutral && target != null
            && target.getUUID().equals(neutral.getPersistentAngerTarget()) && mob.getLastHurtByMob() != target) {
            neutral.stopBeingAngry();
        }
        if (mob.getTarget() == target) super.stop();
        else targetMob = null;
    }

    // Piglins use Brain instead of the target selector. Leave their own anger, fear and fights alone.
    @SubscribeEvent public static void piglin(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Piglin mob) || mob.level().isClientSide || mob.tickCount % 10 != 0
            || mob.getType() != EntityType.PIGLIN || mob.isBaby() || mob.isNoAi() || !ModList.get().isLoaded("curios")) return;
        var brain = mob.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.ANGRY_AT) || brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)
            || mob.getTarget() != null) return;
        var nearest = mob.level().getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 16,
            entity -> entity instanceof Player player && eligible(mob, player) && mob.hasLineOfSight(player));
        if (nearest != null) brain.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, nearest.getUUID(), 12);
    }
}
