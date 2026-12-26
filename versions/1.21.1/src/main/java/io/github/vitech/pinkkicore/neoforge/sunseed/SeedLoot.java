package io.github.vitech.pinkkicore.neoforge.sunseed;

import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.*;
import net.neoforged.neoforge.registries.*;

public final class SeedLoot extends LootModifier {
    static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final Supplier<MapCodec<SeedLoot>> CODEC = TYPES.register("guaba_seeds",
        () -> RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, SeedLoot::new)));
    private SeedLoot(LootItemCondition[] conditions) { super(conditions); }
    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.add(new ItemStack(Sunseed.SEEDS.get()));
        return loot;
    }
}
