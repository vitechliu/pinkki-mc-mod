package io.github.vitech.pinkkicore.forge.compat.create;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.item.NiumatoItem;
import io.github.vitech.pinkkicore.forge.niumo.NiumoRod;
import io.github.vitech.pinkkicore.forge.niumo.NiumoTable;
import java.util.List;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** No Create classes here. Keep registry IDs stable when optional mods are removed. */
public final class NiumoCreate {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ModInfo.ID);
    public static final RegistryObject<SimpleParticleType> ARC = PARTICLES.register("niumo_arc",
        () -> new SimpleParticleType(false));
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ModInfo.ID);
    private static final DeferredRegister<LootItemConditionType> CONDITIONS =
        DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, ModInfo.ID);
    private static final RegistryObject<LootItemConditionType> WITHOUT_CREATE =
        CONDITIONS.register("without_create", () -> new LootItemConditionType(new WithoutCreate()));
    private static final ResourceLocation EMPTY = new ResourceLocation("create_connected", "empty_fan_catalyst");

    private static final List<RegistryObject<Item>> MATERIALS = List.of("crushed_raw_pink", "pink_sheet",
        "niumo_ingot", "niumo_nugget", "niumo_sheet", "niumo_component", "niumo_mechanism",
        "niumo_alloy", "niumo_upgrade_template").stream()
        .map(id -> ITEMS.register(id, () -> new Item(new Item.Properties()))).toList();
    public static final RegistryObject<Item> INCOMPLETE = ITEMS.register("incomplete_niumo_mechanism",
        () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROD = ITEMS.register("niumo_rod", NiumoRod::new);
    public static final RegistryObject<Item> ALLOY_BLADE = ITEMS.register("niumo_alloy_blade", () -> new NiumatoItem(true));
    public static final RegistryObject<Block> CATALYST = BLOCKS.register("niumo_fan_catalyst",
        () -> new Block(Block.Properties.copy(Blocks.IRON_BARS).noOcclusion()));
    public static final RegistryObject<Item> CATALYST_ITEM = ITEMS.register("niumo_fan_catalyst",
        () -> new BlockItem(CATALYST.get(), new Item.Properties()));

    private NiumoCreate() {}

    public static boolean enabled() { return ModList.get().isLoaded("create"); }
    public static boolean connected() { return enabled() && ModList.get().isLoaded("create_connected"); }

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
        CONDITIONS.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        if (enabled()) bus.addListener(NiumoCreate::creative);
        if (connected()) MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, NiumoCreate::fill);
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) MATERIALS.forEach(event::accept);
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(ROD);
        if (event.getTabKey() == CreativeModeTabs.COMBAT) event.accept(ALLOY_BLADE);
        if (connected() && event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(CATALYST_ITEM);
    }

    private static void fill(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var level = event.getLevel();
        var pos = event.getPos();
        if (event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY
            || !event.getItemStack().is(NiumoTable.ITEM.get()) || player.isSpectator()
            || !player.mayBuild() || !level.mayInteract(player, pos)
            || !EMPTY.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos).getBlock()))) return;
        if (!level.isClientSide && level.setBlockAndUpdate(pos, CATALYST.get().defaultBlockState())
            && !player.getAbilities().instabuild) event.getItemStack().shrink(1);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }

    private static final class WithoutCreate implements LootItemCondition, Serializer<WithoutCreate> {
        @Override public boolean test(LootContext context) { return !enabled(); }
        @Override public LootItemConditionType getType() { return WITHOUT_CREATE.get(); }
        @Override public void serialize(JsonObject json, WithoutCreate value, JsonSerializationContext context) {}
        @Override public WithoutCreate deserialize(JsonObject json, JsonDeserializationContext context) { return this; }
    }
}
