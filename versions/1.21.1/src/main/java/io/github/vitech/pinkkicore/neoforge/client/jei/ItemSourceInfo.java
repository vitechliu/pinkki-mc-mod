package io.github.vitech.pinkkicore.neoforge.client.jei;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent;
import io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed;
import java.util.List;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ItemLike;

final class ItemSourceInfo {
    private ItemSourceInfo() {}

    static void register(IRecipeRegistration registration) {
        List<Supplier<? extends ItemLike>> items = List.of(
            ModItems.GLASS_SHARDS, ModItems.RAINWATER, ModItems.CLOUD_DREAM, ModItems.NETHER_DREAM,
            ModItems.SNAKE_SKIN, ModItems.CHICKEN_CLAW, ModItems.ZHANG_FAV, ModItems.SORROW_TEAR, ModItems.CHUAN_ZI,
            ModItems.GUABA_SOUL, ModItems.SILENCE_CORE, ModItems.GUABA_DRAGON_EGG, ModItems.NIUMO, ModItems.GUABA,
            ModItems.THUNDER_GUABA, PinkOreContent.INGOT, Sunseed.LOCI, Sunseed.TWIN,
            Sunseed.GUABA.sapling(), Sunseed.SEEDS);
        for (var item : items) {
            registration.addItemStackInfo(new ItemStack(item.get()),
                Component.translatable("jei.pinkkicore.source." + BuiltInRegistries.ITEM.getKey(item.get().asItem()).getPath()));
        }
        var potion = PotionContents.createItemStack(Items.SPLASH_POTION, GuabaPotions.NIUMO_SPLASH);
        registration.addItemStackInfo(potion, Component.translatable("jei.pinkkicore.source.niumo_splash"));
    }
}
