package io.github.vitech.pinkkicore.forge.client.jei;

import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import io.github.vitech.pinkkicore.forge.sunseed.Sunseed;
import java.util.List;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;

final class ItemSourceInfo {
    private ItemSourceInfo() {}

    static void register(IRecipeRegistration registration) {
        List<RegistryObject<? extends ItemLike>> items = List.of(
            ModItems.GLASS_SHARDS, ModItems.RAINWATER, ModItems.CLOUD_DREAM, ModItems.NETHER_DREAM,
            ModItems.SNAKE_SKIN, ModItems.CHICKEN_CLAW, ModItems.ZHANG_FAV, ModItems.SORROW_TEAR, ModItems.CHUAN_ZI,
            ModItems.GUABA_SOUL, ModItems.SILENCE_CORE, ModItems.GUABA_DRAGON_EGG, ModItems.NIUMO, ModItems.GUABA,
            ModItems.BINGWA_ORANGE, ModItems.THUNDER_GUABA, PinkOreContent.INGOT, Sunseed.LOCI, Sunseed.TWIN,
            Sunseed.GUABA.sapling(), Sunseed.SEEDS);
        for (var item : items) {
            registration.addItemStackInfo(new ItemStack(item.get()),
                Component.translatable("jei.pinkkicore.source." + item.getId().getPath()));
        }
        var potion = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), GuabaPotions.NIUMO_SPLASH.get());
        registration.addItemStackInfo(potion, Component.translatable("jei.pinkkicore.source.niumo_splash"));
    }
}
