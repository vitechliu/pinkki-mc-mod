package io.github.vitech.pinkkicore.forge.entity;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class HammerSnake extends NamedPathfinderMob implements Enemy, GeoEntity {
    private static final RawAnimation SLITHER = RawAnimation.begin().thenLoop("animation.hammer_snake.slither");
    private static final RawAnimation REST = RawAnimation.begin().thenLoop("animation.hammer_snake.idle");
    private static final RawAnimation BITE = RawAnimation.begin().thenPlay("animation.hammer_snake.bite");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public HammerSnake(EntityType<? extends HammerSnake> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.34)
            .add(Attributes.FOLLOW_RANGE, 16).add(Attributes.ATTACK_DAMAGE, 2);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new BiteGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected boolean shouldDespawnInPeaceful() { return true; }
    @Override public SoundSource getSoundSource() { return SoundSource.HOSTILE; }

    @Override public boolean doHurtTarget(Entity target) {
        if (!(target instanceof LivingEntity living) || !canAttack(living) || !super.doHurtTarget(target)) return false;
        living.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 0), this);
        return true;
    }

    private static final class BiteGoal extends MeleeAttackGoal {
        private final HammerSnake snake;
        private LivingEntity victim;
        private int biteTick;

        BiteGoal(HammerSnake snake) {
            super(snake, 1.0, true);
            this.snake = snake;
        }

        @Override protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
            if (victim != null) {
                // Resolve the bite at the animation's 0.25-second contact frame.
                if (snake.tickCount >= biteTick) {
                    if (target == victim && snake.canAttack(target) && distanceSquared <= getAttackReachSqr(target)
                            && snake.getSensing().hasLineOfSight(target)) {
                        snake.doHurtTarget(target);
                    }
                    victim = null;
                }
            } else if (isTimeToAttack() && distanceSquared <= getAttackReachSqr(target)
                    && snake.getSensing().hasLineOfSight(target)) {
                resetAttackCooldown();
                victim = target;
                biteTick = snake.tickCount + 5;
                snake.triggerAnim("action", "bite");
            }
        }

        @Override public void stop() {
            victim = null;
            super.stop();
        }
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3,
            state -> state.setAndContinue(state.isMoving() ? SLITHER : REST)));
        controllers.add(new AnimationController<>(this, "action", 0,
            state -> PlayState.STOP).triggerableAnim("bite", BITE));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
