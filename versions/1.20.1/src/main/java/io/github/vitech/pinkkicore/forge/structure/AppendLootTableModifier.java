package io.github.vitech.pinkkicore.forge.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class AppendLootTableModifier extends LootModifier {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.ID);
    private static final RegistryObject<Codec<AppendLootTableModifier>> CODEC = TYPES.register("append_loot_table",
        () -> RecordCodecBuilder.create(instance -> codecStart(instance)
            .and(ResourceLocation.CODEC.fieldOf("table").forGetter(modifier -> modifier.table))
            .apply(instance, AppendLootTableModifier::new)));

    private final ResourceLocation table;

    private AppendLootTableModifier(LootItemCondition[] conditions, ResourceLocation table) {
        super(conditions);
        this.table = table;
    }

    public static void register(IEventBus bus) { TYPES.register(bus); }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        // Use the chest's RNG and avoid running all global modifiers again on the nested draw.
        context.getResolver().getLootTable(table).getRandomItemsRaw(context,
            LootTable.createStackSplitter(context.getLevel(), loot::add));
        return loot;
    }
}
