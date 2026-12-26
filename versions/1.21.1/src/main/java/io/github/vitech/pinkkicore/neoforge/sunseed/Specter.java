package io.github.vitech.pinkkicore.neoforge.sunseed;

import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

public final class Specter extends WanderingTrader {
    public Specter(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new PanicGoal(this, 0.8));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.6));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.45));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
    }
    @Override public void aiStep() {
        if (!level().isClientSide && !hasRestriction()) restrictTo(blockPosition(), 12);
        super.aiStep();
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        io.github.vitech.pinkkicore.neoforge.entity.MobNames.saveVisibility(this, tag);
        if (hasRestriction()) tag.putLong("SunseedHome", getRestrictCenter().asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        io.github.vitech.pinkkicore.neoforge.entity.MobNames.restore(this, tag);
        if (tag.contains("SunseedHome")) restrictTo(BlockPos.of(tag.getLong("SunseedHome")), 12);
        setDespawnDelay(0);
    }
    @Override protected void updateTrades() {
        sell(Sunseed.GUABA.sapling().get().asItem(), 5);
        sell(Sunseed.SEEDS.get(), 1);
        sell(ModItems.THUNDER_GUABA.get(), 3);
        sell(ModItems.NIUMO.get(), 5);
        getOffers().add(new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Sunseed.TWIN.get()), new ItemStack(Items.AMETHYST_BLOCK, 2), Integer.MAX_VALUE, 0, 0));
    }
    private void sell(Item item, int price) {
        getOffers().add(new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(PinkOreContent.INGOT.get(), price), new ItemStack(item), Integer.MAX_VALUE, 0, 0));
    }
}
