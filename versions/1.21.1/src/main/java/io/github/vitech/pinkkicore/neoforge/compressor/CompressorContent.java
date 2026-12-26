package io.github.vitech.pinkkicore.neoforge.compressor;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CompressorContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModInfo.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ModInfo.ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ModInfo.ID);
    private static final DeferredRegister<RecipeType<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_TYPE, ModInfo.ID);
    public static final Supplier<Block> BLOCK = BLOCKS.register("guaba_neutron_compressor", CompressorBlock::new);
    public static final Supplier<Item> ITEM = ITEMS.register("guaba_neutron_compressor", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<CompressorEntity>> ENTITY = ENTITIES.register("guaba_neutron_compressor",
        () -> BlockEntityType.Builder.of(CompressorEntity::new, BLOCK.get()).build(null));
    public static final Supplier<MenuType<CompressorMenu>> MENU = MENUS.register("guaba_neutron_compressor",
        () -> IMenuTypeExtension.create(CompressorMenu::new));
    public static final Supplier<RecipeType<CompressionRecipe>> RECIPE = RECIPES.register("guaba_compression",
        () -> new RecipeType<>() { @Override public String toString() { return "pinkkicore:guaba_compression"; } });
    public static final Supplier<RecipeSerializer<CompressionRecipe>> SERIALIZER = SERIALIZERS.register("guaba_compression", CompressionRecipe.Serializer::new);

    private CompressorContent() {}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); MENUS.register(bus);
        SERIALIZERS.register(bus); RECIPES.register(bus);
    }
}
