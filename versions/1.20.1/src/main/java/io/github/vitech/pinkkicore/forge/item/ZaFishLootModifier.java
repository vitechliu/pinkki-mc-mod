package io.github.vitech.pinkkicore.forge.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ZaFishLootModifier extends LootModifier {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final RegistryObject<Codec<ZaFishLootModifier>> CODEC = MODIFIERS.register("za_fish",
        () -> RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, ZaFishLootModifier::new)));

    private ZaFishLootModifier(LootItemCondition[] conditions) { super(conditions); }

    public static void register(IEventBus bus) { MODIFIERS.register(bus); }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        // Equivalent to adding weight 30 to the vanilla fish subpool's 100.
        for (int i = 0; i < loot.size(); i++) {
            ItemStack stack = loot.get(i);
            if ((stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.PUFFERFISH)
                    || stack.is(Items.TROPICAL_FISH)) && context.getRandom().nextInt(130) < 30) {
                loot.set(i, new ItemStack(ModItems.ZA_FISH.get(), stack.getCount()));
            }
        }
        return loot;
    }
}
