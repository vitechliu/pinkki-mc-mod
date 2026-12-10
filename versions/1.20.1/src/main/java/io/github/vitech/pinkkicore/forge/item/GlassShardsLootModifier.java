package io.github.vitech.pinkkicore.forge.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GlassShardsLootModifier extends LootModifier {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final RegistryObject<Codec<GlassShardsLootModifier>> CODEC = TYPES.register("glass_shards",
        () -> RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, GlassShardsLootModifier::new)));

    private GlassShardsLootModifier(LootItemCondition[] conditions) { super(conditions); }

    public static void register(IEventBus bus) { TYPES.register(bus); }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state != null && (state.is(Tags.Blocks.GLASS) || state.is(Tags.Blocks.GLASS_PANES))
                && state.getBlock().getLootTable().equals(context.getQueriedLootTableId())) {
            // Tinted glass normally returns itself, so replace that drop when the glass shatters.
            loot.removeIf(stack -> stack.is(state.getBlock().asItem()));
            loot.add(new ItemStack(ModItems.GLASS_SHARDS.get()));
        }
        return loot;
    }
}
