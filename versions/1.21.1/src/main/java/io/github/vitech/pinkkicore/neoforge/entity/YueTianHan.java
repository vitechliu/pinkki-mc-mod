package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameAccessories;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

public final class YueTianHan extends Zombie {
    private final Map<Integer, Integer> nextContact = new HashMap<>();
    private ItemStack stolen = ItemStack.EMPTY;

    public YueTianHan(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        setBaby(true);
    }

    @Override
    public void setBaby(boolean baby) {
        super.setBaby(true);
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        return false;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false) {
            @Override
            protected void checkAndPerformAttack(LivingEntity target) {
                // Player damage comes solely from body contact. Preserve normal faction combat.
                if (!(target instanceof Player)) super.checkAndPerformAttack(target);
            }
        });
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return super.canAttack(target) && !GalgameAccessories.isProtected(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || isNoAi()) return;

        nextContact.values().removeIf(expiry -> expiry <= tickCount);
        for (ServerPlayer player : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(0.01))) {
            if (player.isCreative() || player.isSpectator() || !canAttack(player)
                    || nextContact.containsKey(player.getId()) || !doHurtTarget(player)) continue;
            nextContact.put(player.getId(), tickCount + 20);
            if (!player.isAlive() || ModList.get().isLoaded("curios") && CuriosIntegration.wearingCounterBracelet(player)) continue;

            boolean theft = stolen.isEmpty() && random.nextInt(5) == 0 && steal(player.getInventory());
            boolean disarm = random.nextInt(5) == 0 && disarm(player);
            if (theft || disarm) PinkkiTriggers.YUE_TIAN_HAN.trigger(player);
        }
    }

    private boolean steal(Inventory inventory) {
        var candidates = new ArrayList<Integer>();
        for (int i = Inventory.getSelectionSize(); i < inventory.items.size(); i++) {
            if (!inventory.items.get(i).isEmpty()) candidates.add(i);
        }
        if (candidates.isEmpty()) return false;
        stolen = inventory.removeItem(candidates.get(random.nextInt(candidates.size())), 1);
        setPersistenceRequired();
        return true;
    }

    private boolean disarm(ServerPlayer player) {
        var stack = player.getMainHandItem();
        if (stack.isEmpty()) return false;
        var drop = new ItemEntity(level(), player.getX(), player.getY() + 0.5, player.getZ(), stack.copyWithCount(1));
        drop.setDefaultPickUpDelay();
        if (!level().addFreshEntity(drop)) return false;
        stack.shrink(1);
        player.getInventory().setChanged();
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        MobNames.saveVisibility(this, tag);
        if (!stolen.isEmpty()) tag.put("StolenItem", stolen.save(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        MobNames.restore(this, tag);
        stolen = ItemStack.parseOptional(registryAccess(), tag.getCompound("StolenItem"));
        if (!stolen.isEmpty()) setPersistenceRequired();
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (!stolen.isEmpty()) {
            spawnAtLocation(stolen);
            stolen = ItemStack.EMPTY;
        }
    }
}
