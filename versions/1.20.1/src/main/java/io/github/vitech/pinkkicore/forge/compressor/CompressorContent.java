package io.github.vitech.pinkkicore.forge.compressor;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CompressorContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ModInfo.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ModInfo.ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ModInfo.ID);
    private static final DeferredRegister<RecipeType<?>> RECIPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ModInfo.ID);
    public static final RegistryObject<Block> BLOCK = BLOCKS.register("guaba_neutron_compressor", CompressorBlock::new);
    public static final RegistryObject<Item> ITEM = ITEMS.register("guaba_neutron_compressor", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<CompressorEntity>> ENTITY = ENTITIES.register("guaba_neutron_compressor",
        () -> BlockEntityType.Builder.of(CompressorEntity::new, BLOCK.get()).build(null));
    public static final RegistryObject<MenuType<CompressorMenu>> MENU = MENUS.register("guaba_neutron_compressor",
        () -> IForgeMenuType.create(CompressorMenu::new));
    public static final RegistryObject<RecipeType<CompressionRecipe>> RECIPE = RECIPES.register("guaba_compression",
        () -> new RecipeType<>() { @Override public String toString() { return "pinkkicore:guaba_compression"; } });
    public static final RegistryObject<RecipeSerializer<CompressionRecipe>> SERIALIZER = SERIALIZERS.register("guaba_compression", CompressionRecipe.Serializer::new);

    private CompressorContent() {}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); MENUS.register(bus);
        SERIALIZERS.register(bus); RECIPES.register(bus);
    }
}
