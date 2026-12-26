package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

public final class InkPasta extends NamedPathfinderMob {
    private static final TagKey<Biome> COAST = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "ink_pasta_coasts"));
    private int giftSeconds = nextGiftDelay();

    public InkPasta(EntityType<? extends InkPasta> type, Level level) {
        super(type, level);
    }

    public static boolean canSpawn(EntityType<InkPasta> type, ServerLevelAccessor level, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getLevel().dimension() == Level.OVERWORLD && level.getBiome(pos).is(COAST)
            && level.canSeeSky(pos) && level.getRawBrightness(pos, 0) > 8
            && level.getFluidState(pos).isEmpty() && level.getFluidState(pos.below()).isEmpty()
            && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
            && random.nextInt(3) == 0;
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(2, new ApproachPlayer());
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override public int getMaxSpawnClusterSize() { return 1; }

    private int nextGiftDelay() {
        return 180 + random.nextInt(121);
    }

    private Player nearbyPlayer(double range) {
        return level().getNearestPlayer(getX(), getY(), getZ(), range,
            entity -> entity instanceof Player player && player.isAlive() && !player.isSpectator()
                && player.getLastHurtByMob() == null
                && (player.getLastHurtMob() == null || player.tickCount - player.getLastHurtMobTimestamp() > 100)
                && getSensing().hasLineOfSight(player));
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (getTarget() != null || tickCount % 20 != 0) return;
        Player player = nearbyPlayer(8);
        if (player == null || --giftSeconds > 0) return;
        giftSeconds = nextGiftDelay();
        getLookControl().setLookAt(player);
        ItemStack gift = new ItemStack(random.nextBoolean() ? Items.INK_SAC : ModItems.GUABA.get());
        ItemEntity item = new ItemEntity(level(), getX(), getEyeY() - 0.25, getZ(), gift);
        Vec3 direction = new Vec3(player.getX() - getX(), 0, player.getZ() - getZ());
        double speed = Math.min(0.55, direction.length() * 0.075);
        item.setDeltaMovement(direction.normalize().scale(speed).add(0, 0.22, 0));
        item.setDefaultPickUpDelay();
        level().addFreshEntity(item);
        swing(InteractionHand.MAIN_HAND);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GiftSeconds", giftSeconds);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GiftSeconds")) giftSeconds = Mth.clamp(tag.getInt("GiftSeconds"), 1, 300);
    }

    private final class ApproachPlayer extends Goal {
        private Player player;
        private int nextAttempt;

        ApproachPlayer() { setFlags(EnumSet.of(Flag.MOVE)); }

        @Override public boolean canUse() {
            if (getTarget() != null || tickCount < nextAttempt) return false;
            nextAttempt = tickCount + 200;
            if (random.nextInt(36) != 0) return false;
            player = nearbyPlayer(12);
            return player != null && distanceToSqr(player) > 9;
        }

        @Override public void start() { getNavigation().moveTo(player, 0.85); }

        @Override public boolean canContinueToUse() {
            return getTarget() == null && player.isAlive() && !player.isSpectator()
                && distanceToSqr(player) > 9 && !getNavigation().isDone();
        }

        @Override public void stop() { getNavigation().stop(); player = null; }
    }
}
