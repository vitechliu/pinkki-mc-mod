package io.github.vitech.pinkkicore.forge.sunseed;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.item.AccessoryItem;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class Sunseed {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ModInfo.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ModInfo.ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ModInfo.ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ModInfo.ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ModInfo.ID);

    public record Tree(RegistryObject<Block> log, RegistryObject<Block> stripped, RegistryObject<Block> leaves, RegistryObject<Block> sapling) {}
    public static final Tree GUABA = tree("guaba_sunavalon");
    public static final Tree MOTHER = tree("sunavalon_mother");
    public static final RegistryObject<Block> CROP = BLOCKS.register("guaba_crop", () -> new CropBlock(Properties.copy(Blocks.WHEAT)) {
        @Override protected ItemLike getBaseSeedId() { return SEEDS.get(); }
    });
    public static final RegistryObject<Item> SEEDS = ITEMS.register("guaba_seeds", () -> new ItemNameBlockItem(CROP.get(), new Item.Properties()));
    public static final RegistryObject<Item> LOCI = item("sunseed_loci");
    public static final RegistryObject<Item> TWIN = item("sunseed_twin");
    public static final RegistryObject<Item> SOUL = item("sunavalon_soul");
    public static final RegistryObject<Item> GREAVES = ITEMS.register("sunavalon_greaves", () -> new AccessoryItem("sunavalon_greaves"));
    public static final RegistryObject<Block> POST = block("sunavalon_post", () -> new RitualBlock(false));
    public static final RegistryObject<Block> SHRINE = block("sunvine_shrine", () -> new RitualBlock(true));
    public static final RegistryObject<BlockEntityType<RitualStand>> STAND = TILES.register("sunavalon_stand", () ->
        BlockEntityType.Builder.of(RitualStand::new, POST.get(), SHRINE.get()).build(null));
    public static final RegistryObject<RecipeType<SunRecipe>> RITUAL = TYPES.register("sunavalon", () -> RecipeType.simple(id("sunavalon")));
    public static final RegistryObject<RecipeSerializer<SunRecipe>> SERIALIZER = SERIALIZERS.register("sunavalon", SunRecipe.Serializer::new);
    public static final RegistryObject<EntityType<Specter>> SPECTER = ENTITIES.register("specter", () ->
        EntityType.Builder.of(Specter::new, MobCategory.CREATURE).sized(0.6F, 1.95F).build("pinkkicore:specter"));
    public static final RegistryObject<MobEffect> BLESSING = EFFECTS.register("sunavalon_blessing", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xb4ce67) {});

    public static ResourceLocation id(String name) { return new ResourceLocation(ModInfo.ID, name); }

    private static Tree tree(String name) {
        var stripped = block("stripped_" + name + "_log", () -> new RotatedPillarBlock(Properties.copy(Blocks.STRIPPED_OAK_LOG)));
        var log = block(name + "_log", () -> new RotatedPillarBlock(Properties.copy(Blocks.OAK_LOG)));
        var leaves = block(name + "_leaves", () -> new LeavesBlock(Properties.copy(Blocks.OAK_LEAVES)));
        var sapling = block(name + "_sapling", () -> new SaplingBlock(new AbstractTreeGrower() {
            @Override protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean bees) {
                return ResourceKey.create(Registries.CONFIGURED_FEATURE, id(name));
            }
        }, Properties.copy(Blocks.OAK_SAPLING)));
        return new Tree(log, stripped, leaves, sapling);
    }
    private static RegistryObject<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }
    private static RegistryObject<Block> block(String name, Supplier<Block> factory) {
        var block = BLOCKS.register(name, factory);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
    public static void register(IEventBus bus) {
        SeedLoot.TYPES.register(bus);
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); EFFECTS.register(bus);
        TILES.register(bus); TYPES.register(bus); SERIALIZERS.register(bus);
        bus.addListener(Sunseed::attributes);
        bus.addListener(Sunseed::creative);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SPECTER.get(), Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.45).build());
    }
    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) ITEMS.getEntries().forEach(event::accept);
    }
}
