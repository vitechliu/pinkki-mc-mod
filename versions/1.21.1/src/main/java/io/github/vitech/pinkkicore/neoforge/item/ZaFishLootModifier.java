package io.github.vitech.pinkkicore.neoforge.item;

import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ZaFishLootModifier extends LootModifier {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
        DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final Supplier<MapCodec<ZaFishLootModifier>> CODEC = MODIFIERS.register("za_fish",
        () -> RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, ZaFishLootModifier::new)));

    private ZaFishLootModifier(LootItemCondition[] conditions) { super(conditions); }

    public static void register(IEventBus bus) { MODIFIERS.register(bus); }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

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
