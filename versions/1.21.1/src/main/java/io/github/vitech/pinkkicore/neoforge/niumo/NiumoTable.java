package io.github.vitech.pinkkicore.neoforge.niumo;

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

public final class NiumoTable {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModInfo.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ModInfo.ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ModInfo.ID);
    private static final DeferredRegister<RecipeType<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_TYPE, ModInfo.ID);
    public static final Supplier<Block> BLOCK = BLOCKS.register("niumo_table", NiumoTableBlock::new);
    public static final Supplier<Item> ITEM = ITEMS.register("niumo_table", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<NiumoTableEntity>> ENTITY = ENTITIES.register("niumo_table",
        () -> BlockEntityType.Builder.of(NiumoTableEntity::new, BLOCK.get()).build(null));
    public static final Supplier<MenuType<NiumoTableMenu>> MENU = MENUS.register("niumo_table",
        () -> IMenuTypeExtension.create(NiumoTableMenu::new));
    public static final Supplier<RecipeType<NiumoRecipe>> RECIPE = RECIPES.register("niumo_table",
        () -> new RecipeType<>() { @Override public String toString() { return "pinkkicore:niumo_table"; } });
    public static final Supplier<RecipeSerializer<NiumoRecipe>> SERIALIZER = SERIALIZERS.register("niumo_table", NiumoRecipe.Serializer::new);

    private NiumoTable() {}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); MENUS.register(bus);
        SERIALIZERS.register(bus); RECIPES.register(bus);
    }
}
