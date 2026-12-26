package io.github.vitech.pinkkicore.neoforge.structure;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AppendLootTableModifier extends LootModifier {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final Supplier<MapCodec<AppendLootTableModifier>> CODEC = TYPES.register("append_loot_table",
        () -> RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(ResourceLocation.CODEC.fieldOf("table").forGetter(modifier -> modifier.table))
            .apply(instance, AppendLootTableModifier::new)));

    private final ResourceLocation table;

    private AppendLootTableModifier(LootItemCondition[] conditions, ResourceLocation table) {
        super(conditions);
        this.table = table;
    }

    public static void register(IEventBus bus) { TYPES.register(bus); }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        // Use the chest's RNG and avoid running all global modifiers again on the nested draw.
        context.getLevel().getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, table)).getRandomItemsRaw(context,
            LootTable.createStackSplitter(context.getLevel(), loot::add));
        return loot;
    }
}
