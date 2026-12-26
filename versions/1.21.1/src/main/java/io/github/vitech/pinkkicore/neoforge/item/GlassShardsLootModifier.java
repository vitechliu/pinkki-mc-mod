package io.github.vitech.pinkkicore.neoforge.item;

import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class GlassShardsLootModifier extends LootModifier {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final Supplier<MapCodec<GlassShardsLootModifier>> CODEC = TYPES.register("glass_shards",
        () -> RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, GlassShardsLootModifier::new)));

    private GlassShardsLootModifier(LootItemCondition[] conditions) { super(conditions); }

    public static void register(IEventBus bus) { TYPES.register(bus); }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state != null && (state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES))
                && state.getBlock().getLootTable().equals(context.getQueriedLootTableId())) {
            // Tinted glass normally returns itself, so replace that drop when the glass shatters.
            loot.removeIf(stack -> stack.is(state.getBlock().asItem()));
            loot.add(new ItemStack(ModItems.GLASS_SHARDS.get()));
        }
        return loot;
    }
}
