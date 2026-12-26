package io.github.vitech.pinkkicore.neoforge.item;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameBlocks;
import io.github.vitech.pinkkicore.neoforge.dream.GuabaBedBlock;
import io.github.vitech.pinkkicore.neoforge.entity.GuabaDragonVariant;
import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import io.github.vitech.pinkkicore.neoforge.workbench.WorkbenchContent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    public static final Supplier<Item> CHARGED_CREEPER_EGG = ITEMS.register("charged_creeper_spawn_egg", ChargedCreeperEggItem::new);
    public static final Supplier<Item> GUIDE_BOOK = ITEMS.register("guide_book", io.github.vitech.pinkkicore.neoforge.guide.GuideItem::new);
    public static final Supplier<Item> GUABA_SOURCE = ITEMS.register("guaba_source", GuabaSourceItem::new);
    public static final Supplier<Item> PINK_SINGULARITY = ITEMS.register("pink_singularity", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> GUABA_SOUL = ITEMS.register("guaba_soul", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> GUABA_BOW = ITEMS.register("guaba_bow", GuabaBowItem::new);
    public static final Supplier<Item> NIUMATO = ITEMS.register("niumato", NiumatoItem::new);
    public static final Supplier<Item> GUABA_SWORD = ITEMS.register("guaba_sword", GuabaSwordItem::new);
    public static final Supplier<Item> GLASS_SHARDS = ITEMS.register("glass_shards", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> RAINWATER = ITEMS.register("rainwater", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> SNAKE_SKIN = ITEMS.register("snake_skin", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> CHICKEN_CLAW = ITEMS.register("chicken_claw", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ZHAOBA = ITEMS.register("zhaoba", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> SHATTERED_RAIN = ITEMS.register("shattered_rain", () -> new AccessoryItem("shattered_rain"));
    public static final Supplier<Item> ZA_FISH = ITEMS.register("za_fish", () ->
        new Item(new Item.Properties().food(net.minecraft.world.food.Foods.SALMON)));
    public static final Supplier<Item> COOKED_ZA_FISH = ITEMS.register("cooked_za_fish", () ->
        new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
            .nutrition(4).saturationModifier(0.8F).build())));
    public static final Supplier<Item> NEW_EGG = ITEMS.register("new_egg", NewEggItem::new);
    public static final Supplier<Item> XINGKE_SAUCE = ITEMS.register("xingke_sauce", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> XINGKE_SAUCE_BREAD = ITEMS.register("xingke_sauce_bread", () ->
        new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
            .nutrition(4).saturationModifier(1.0F).build())));
    public static final Supplier<Item> MALISS_TB_11 = ITEMS.register("maliss_tb_11", MalissTb11Item::new);
    public static final Supplier<Item> GUABA_ZA_FISH = ITEMS.register("guaba_za_fish", GuabaZaFishItem::new);
    public static final Supplier<Item> GUABA = ITEMS.register("guaba", GuabaItem::new);
    public static final Supplier<Item> THUNDER_GUABA = ITEMS.register("thunder_guaba",
        () -> new Item(new Item.Properties().stacksTo(64).fireResistant()));
    public static final Supplier<Item> CLOUD_DREAM = ITEMS.register("cloud_dream",
        () -> new Item(new Item.Properties()));
    public static final Supplier<Item> GUABA_CLOUD_DREAM = ITEMS.register("guaba_cloud_dream",
        () -> new Item(new Item.Properties()));
    public static final Supplier<Item> NETHER_DREAM = ITEMS.register("nether_dream",
        () -> new Item(new Item.Properties()));
    public static final Supplier<Item> GUABA_NETHER_DREAM = ITEMS.register("guaba_nether_dream",
        () -> new Item(new Item.Properties()));
    public static final Supplier<Item> GUABA_BED = ITEMS.register("guaba_bed",
        () -> new BedItem(GuabaBedBlock.BLOCK.get(), new Item.Properties().stacksTo(1)));

    public static final Supplier<Item> BINGWA_SPAWN_EGG = spawnEgg(ModEntities.BINGWA, 0xEFE4BD, 0xE89328);

    public static final Supplier<Item> PINKKI_SPAWN_EGG = spawnEgg(ModEntities.PINKKI, 0xF4BFD0, 0xCFF4EB);

    public static final Supplier<Item> HAMMER_SNAKE_SPAWN_EGG = spawnEgg(ModEntities.HAMMER_SNAKE, 0xE7A5AE, 0xAD708E);
    public static final Supplier<Item> INK_PASTA_SPAWN_EGG = spawnEgg(ModEntities.INK_PASTA, 0x242027, 0xD69ED5);
    public static final Supplier<Item> GUABA_YINGRONG_SPAWN_EGG = spawnEgg(ModEntities.GUABA_YINGRONG, 0x302C21, 0xCBA45A);

    public static final Supplier<Item> GUABA_HOOD = ITEMS.register("guaba_hood", () -> new AccessoryItem("guaba_hood"));
    public static final Supplier<Item> SWORD_IN_STONE = ITEMS.register("sword_in_stone",
        () -> new BlockItem(GalgameBlocks.SWORD_IN_STONE.get(), new Item.Properties()));
    public static final Supplier<Item> GALGAME_ARCADE = ITEMS.register("galgame_arcade",
        () -> new BlockItem(GalgameBlocks.GALGAME_ARCADE.get(), new Item.Properties()));
    public static final Supplier<Item> ZHANG_FAV = ITEMS.register("zhang_fav", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> NIUMO = ITEMS.register("pinkki_nm", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> DEMON_SOUL = ITEMS.register("demon_soul", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> NIUMO_HELMET = ITEMS.register("niumo_helmet", () -> new AccessoryItem("niumo_helmet"));
    public static final Supplier<Item> NIUMO_WHISKERS = ITEMS.register("niumo_whiskers", () -> new AccessoryItem("niumo_whiskers"));
    public static final Supplier<Item> GALGAME_SOUL = ITEMS.register("galgame_soul", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> RING_OF_FIVE_CURSES = ITEMS.register("ring_of_five_curses",
        () -> new AccessoryItem("ring_of_five_curses"));
    public static final Supplier<Item> FAVORITE_PERSON = ITEMS.register("favorite_person",
        () -> new AccessoryItem("favorite_person"));
    public static final Supplier<Item> SORROW_TEAR = ITEMS.register("sorrow_tear", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> CHUAN_ZI = ITEMS.register("chuan_zi", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> COUNTER_BRACELET = ITEMS.register("counter_bracelet", () -> new AccessoryItem("counter_bracelet"));
    public static final Supplier<Item> CAT_LOVER = ITEMS.register("cat_lover", () -> new AccessoryItem("cat_lover"));
    public static final Supplier<Item> GALGAME_HEART = ITEMS.register("galgame_heart",
        () -> new AccessoryItem("galgame_heart"));
    public static final Supplier<Item> PINK_BLESSING = ITEMS.register("pink_blessing", () -> new AccessoryItem("pink_blessing"));

    public static final Supplier<Item> GUABA_DRAGON_SPAWN_EGG = spawnEgg(ModEntities.GUABA_DRAGON, 0xB13022, 0x1E689A);

    public static final Supplier<Item> SILENCE_MO_GAN_SPAWN_EGG = spawnEgg(ModEntities.SILENCE_MO_GAN, 0x242529, 0x777578);
    public static final Supplier<Item> JIAOCHOU_CAT_SPAWN_EGG = spawnEgg(ModEntities.JIAOCHOU_CAT, 0xD98236, 0xFFF0CC);
    public static final Supplier<Item> YUE_TIAN_HAN_SPAWN_EGG = spawnEgg(ModEntities.YUE_TIAN_HAN, 0xAE252B, 0x441F25);
    public static final Supplier<Item> LITTLE_ZHANG_SPAWN_EGG = spawnEgg(ModEntities.LITTLE_ZHANG, 0x413833, 0xAD997F);
    public static final Supplier<Item> BIG_ZHANG_SPAWN_EGG = spawnEgg(ModEntities.BIG_ZHANG, 0x352D29, 0xDAC5A6);
    public static final Supplier<Item> BULLMAN_SPAWN_EGG = spawnEgg(ModEntities.BULLMAN, 0x58392C, 0xDCC7A1);
    public static final Supplier<Item> LAO_CAI_SPAWN_EGG = spawnEgg(ModEntities.LAO_CAI, 0x7595AB, 0xDDD1A8);
    public static final Supplier<Item> PET_GUABA_DRAGON_SPAWN_EGG = spawnEgg(ModEntities.PET_GUABA_DRAGON, 0xB13022, 0xE0B051);

    public static final Supplier<Item> GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.NORMAL);
    public static final Supplier<Item> PINK_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.PINK);
    public static final Supplier<Item> THUNDER_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.THUNDER);
    public static final Supplier<Item> CLOUD_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.CLOUD);
    public static final Supplier<Item> NETHER_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.NETHER);

    public static final Supplier<Item> SILENCE_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.SILENCE);
    public static final Supplier<Item> SILENCE_CORE = ITEMS.register("silence_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> SILENT_BLADE = ITEMS.register("silent_blade", SilentBladeItem::new);

    private static Supplier<Item> spawnEgg(DeferredHolder<EntityType<?>, ? extends EntityType<? extends Mob>> type, int base, int spots) {
        return ITEMS.register(type.getId().getPath() + "_spawn_egg",
            () -> new DeferredSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    private static Supplier<Item> dragonEgg(GuabaDragonVariant variant) {
        return ITEMS.register(variant.eggId(), () -> new GuabaDragonEggItem(variant));
    }

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(ModItems::addCreativeContents);
    }

    private static void addCreativeContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GUABA_SOURCE.get());
            event.accept(BINGWA_SPAWN_EGG.get());
            event.accept(GUABA_DRAGON_SPAWN_EGG.get());
            event.accept(GUABA_DRAGON_EGG.get());
            event.accept(PINK_GUABA_DRAGON_EGG.get());
            event.accept(THUNDER_GUABA_DRAGON_EGG.get());
            event.accept(CLOUD_GUABA_DRAGON_EGG.get());
            event.accept(NETHER_GUABA_DRAGON_EGG.get());
            event.accept(SILENCE_GUABA_DRAGON_EGG.get());
            event.accept(CHARGED_CREEPER_EGG.get());
            event.accept(PINKKI_SPAWN_EGG.get());
            event.accept(HAMMER_SNAKE_SPAWN_EGG.get());
            event.accept(INK_PASTA_SPAWN_EGG.get());
            event.accept(GUABA_YINGRONG_SPAWN_EGG.get());
            event.accept(SILENCE_MO_GAN_SPAWN_EGG.get());
            event.accept(JIAOCHOU_CAT_SPAWN_EGG.get());
            event.accept(YUE_TIAN_HAN_SPAWN_EGG.get());
            event.accept(LITTLE_ZHANG_SPAWN_EGG.get());
            event.accept(BIG_ZHANG_SPAWN_EGG.get());
            event.accept(BULLMAN_SPAWN_EGG.get());
            event.accept(LAO_CAI_SPAWN_EGG.get());
            event.accept(PET_GUABA_DRAGON_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(XINGKE_SAUCE_BREAD.get());
            event.accept(ZA_FISH.get());
            event.accept(COOKED_ZA_FISH.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(GUIDE_BOOK.get());
        if (event.getTabKey() == CreativeModeTabs.COMBAT) { event.accept(GUABA_HOOD.get()); event.accept(PINK_BLESSING.get()); event.accept(GUABA_SWORD.get()); event.accept(GUABA_BOW.get()); }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(GUABA_SOUL.get());
            event.accept(PINK_SINGULARITY.get());
            event.accept(NEW_EGG.get());
            event.accept(XINGKE_SAUCE.get());
            event.accept(GLASS_SHARDS.get());
            event.accept(RAINWATER.get());
            event.accept(SNAKE_SKIN.get());
            event.accept(CHICKEN_CLAW.get());
            event.accept(ZHAOBA.get());
            event.accept(CHUAN_ZI.get());
            event.accept(SORROW_TEAR.get());
            event.accept(ZHANG_FAV.get());
            event.accept(NIUMO.get());
            event.accept(DEMON_SOUL.get());
            event.accept(SILENCE_CORE.get());
            event.accept(GALGAME_SOUL.get());
            event.accept(GUABA.get());
            event.accept(THUNDER_GUABA.get());
            event.accept(CLOUD_DREAM.get());
            event.accept(GUABA_CLOUD_DREAM.get());
            event.accept(NETHER_DREAM.get());
            event.accept(GUABA_NETHER_DREAM.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(SHATTERED_RAIN.get());
            event.accept(MALISS_TB_11.get());
            event.accept(GUABA_ZA_FISH.get());
            event.accept(RING_OF_FIVE_CURSES.get());
            event.accept(FAVORITE_PERSON.get());
            event.accept(NIUMATO.get());
            event.accept(SILENT_BLADE.get());
            event.accept(NIUMO_HELMET.get());
            event.accept(NIUMO_WHISKERS.get());
            event.accept(COUNTER_BRACELET.get());
            event.accept(CAT_LOVER.get());
            event.accept(GALGAME_HEART.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(io.github.vitech.pinkkicore.neoforge.lucky.GuabaLuckyBlock.ITEM.get());
            event.accept(io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent.ITEM.get());
            event.accept(SWORD_IN_STONE.get());
            event.accept(io.github.vitech.pinkkicore.neoforge.niumo.NiumoTable.ITEM.get());
            event.accept(GALGAME_ARCADE.get());
            event.accept(io.github.vitech.pinkkicore.neoforge.juicer.InkJuicer.ITEM.get());
            event.accept(WorkbenchContent.ITEM.get());
            event.accept(GUABA_BED.get());
            event.accept(io.github.vitech.pinkkicore.neoforge.charging.ChargingContent.ITEM.get());
        }
    }
}
