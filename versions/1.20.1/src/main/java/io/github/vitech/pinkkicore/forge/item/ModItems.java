package io.github.vitech.pinkkicore.forge.item;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.galgame.GalgameBlocks;
import io.github.vitech.pinkkicore.forge.dream.GuabaBedBlock;
import io.github.vitech.pinkkicore.forge.entity.GuabaDragonVariant;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.workbench.WorkbenchContent;
import io.github.vitech.pinkkicore.forge.parasol.ParasolItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    public static final RegistryObject<Item> CHARGED_CREEPER_EGG = ITEMS.register("charged_creeper_spawn_egg", ChargedCreeperEggItem::new);
    public static final RegistryObject<Item> GUIDE_BOOK = ITEMS.register("guide_book", io.github.vitech.pinkkicore.forge.guide.GuideItem::new);
    public static final RegistryObject<Item> GUABA_SOURCE = ITEMS.register("guaba_source", GuabaSourceItem::new);
    public static final RegistryObject<Item> PINK_SINGULARITY = ITEMS.register("pink_singularity", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUABA_SOUL = ITEMS.register("guaba_soul", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUABA_BOW = ITEMS.register("guaba_bow", GuabaBowItem::new);
    public static final RegistryObject<Item> NIUMATO = ITEMS.register("niumato", NiumatoItem::new);
    public static final RegistryObject<Item> GUABA_SWORD = ITEMS.register("guaba_sword", GuabaSwordItem::new);
    public static final RegistryObject<Item> GLASS_SHARDS = ITEMS.register("glass_shards", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAINWATER = ITEMS.register("rainwater", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SNAKE_SKIN = ITEMS.register("snake_skin", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHICKEN_CLAW = ITEMS.register("chicken_claw", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ZHAOBA = ITEMS.register("zhaoba", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHATTERED_RAIN = ITEMS.register("shattered_rain", () -> new AccessoryItem("shattered_rain"));
    public static final RegistryObject<Item> BINGWA_ORANGE = ITEMS.register("bingwa_orange", () ->
        new Item(new Item.Properties().food(net.minecraft.world.food.Foods.APPLE)));
    public static final RegistryObject<Item> ZA_FISH = ITEMS.register("za_fish", () ->
        new Item(new Item.Properties().food(net.minecraft.world.food.Foods.SALMON)));
    public static final RegistryObject<Item> COOKED_ZA_FISH = ITEMS.register("cooked_za_fish", () ->
        new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
            .nutrition(4).saturationMod(0.8F).build())));
    public static final RegistryObject<Item> NEW_EGG = ITEMS.register("new_egg", NewEggItem::new);
    public static final RegistryObject<Item> XINGKE_SAUCE = ITEMS.register("xingke_sauce", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> XINGKE_SAUCE_BREAD = ITEMS.register("xingke_sauce_bread", () ->
        new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
            .nutrition(4).saturationMod(1.0F).build())));
    public static final RegistryObject<Item> MALISS_TB_11 = ITEMS.register("maliss_tb_11", MalissTb11Item::new);
    public static final RegistryObject<Item> GUABA_ZA_FISH = ITEMS.register("guaba_za_fish", GuabaZaFishItem::new);
    public static final RegistryObject<Item> GUABA = ITEMS.register("guaba", GuabaItem::new);
    public static final RegistryObject<Item> THUNDER_GUABA = ITEMS.register("thunder_guaba",
        () -> new Item(new Item.Properties().stacksTo(64).fireResistant()));
    public static final RegistryObject<Item> CLOUD_DREAM = ITEMS.register("cloud_dream",
        () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUABA_CLOUD_DREAM = ITEMS.register("guaba_cloud_dream",
        () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NETHER_DREAM = ITEMS.register("nether_dream",
        () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUABA_NETHER_DREAM = ITEMS.register("guaba_nether_dream",
        () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUABA_BED = ITEMS.register("guaba_bed",
        () -> new BedItem(GuabaBedBlock.BLOCK.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BINGWA_SPAWN_EGG = spawnEgg(ModEntities.BINGWA, 0xEFE4BD, 0xE89328);

    public static final RegistryObject<Item> PINKKI_SPAWN_EGG = spawnEgg(ModEntities.PINKKI, 0xF4BFD0, 0xCFF4EB);

    public static final RegistryObject<Item> HAMMER_SNAKE_SPAWN_EGG = spawnEgg(ModEntities.HAMMER_SNAKE, 0xE7A5AE, 0xAD708E);
    public static final RegistryObject<Item> INK_PASTA_SPAWN_EGG = spawnEgg(ModEntities.INK_PASTA, 0x242027, 0xD69ED5);
    public static final RegistryObject<Item> GUABA_YINGRONG_SPAWN_EGG = spawnEgg(ModEntities.GUABA_YINGRONG, 0x302C21, 0xCBA45A);

    public static final RegistryObject<Item> GUABA_HOOD = ITEMS.register("guaba_hood", () -> new AccessoryItem("guaba_hood"));
    public static final RegistryObject<Item> SWORD_IN_STONE = ITEMS.register("sword_in_stone",
        () -> new BlockItem(GalgameBlocks.SWORD_IN_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GALGAME_ARCADE = ITEMS.register("galgame_arcade",
        () -> new BlockItem(GalgameBlocks.GALGAME_ARCADE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ZHANG_FAV = ITEMS.register("zhang_fav", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NIUMO = ITEMS.register("pinkki_nm", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DEMON_SOUL = ITEMS.register("demon_soul", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NIUMO_HELMET = ITEMS.register("niumo_helmet", () -> new AccessoryItem("niumo_helmet"));
    public static final RegistryObject<Item> NIUMO_WHISKERS = ITEMS.register("niumo_whiskers", () -> new AccessoryItem("niumo_whiskers"));
    public static final RegistryObject<Item> GALGAME_SOUL = ITEMS.register("galgame_soul", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PARASOL = ITEMS.register("rikka_parasol", () -> new ParasolItem(1));
    public static final RegistryObject<Item> PARASOL_2 = ITEMS.register("rikka_parasol_2", () -> new ParasolItem(2));
    public static final RegistryObject<Item> PARASOL_3 = ITEMS.register("rikka_parasol_3", () -> new ParasolItem(3));
    public static final RegistryObject<Item> WU_RING = ITEMS.register("wu_ring", () -> new AccessoryItem("wu_ring"));
    public static final RegistryObject<Item> RING_OF_FIVE_CURSES = ITEMS.register("ring_of_five_curses",
        () -> new AccessoryItem("ring_of_five_curses"));
    public static final RegistryObject<Item> FAVORITE_PERSON = ITEMS.register("favorite_person",
        () -> new AccessoryItem("favorite_person"));
    public static final RegistryObject<Item> SORROW_TEAR = ITEMS.register("sorrow_tear", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CHUAN_ZI = ITEMS.register("chuan_zi", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COUNTER_BRACELET = ITEMS.register("counter_bracelet", () -> new AccessoryItem("counter_bracelet"));
    public static final RegistryObject<Item> CAT_LOVER = ITEMS.register("cat_lover", () -> new AccessoryItem("cat_lover"));
    public static final RegistryObject<Item> GALGAME_HEART = ITEMS.register("galgame_heart",
        () -> new AccessoryItem("galgame_heart"));
    public static final RegistryObject<Item> PINK_BLESSING = ITEMS.register("pink_blessing", () -> new AccessoryItem("pink_blessing"));

    public static final RegistryObject<Item> GUABA_DRAGON_SPAWN_EGG = spawnEgg(ModEntities.GUABA_DRAGON, 0xB13022, 0x1E689A);

    public static final RegistryObject<Item> SILENCE_MO_GAN_SPAWN_EGG = spawnEgg(ModEntities.SILENCE_MO_GAN, 0x242529, 0x777578);
    public static final RegistryObject<Item> JIAOCHOU_CAT_SPAWN_EGG = spawnEgg(ModEntities.JIAOCHOU_CAT, 0xD98236, 0xFFF0CC);
    public static final RegistryObject<Item> YUE_TIAN_HAN_SPAWN_EGG = spawnEgg(ModEntities.YUE_TIAN_HAN, 0xAE252B, 0x441F25);
    public static final RegistryObject<Item> LITTLE_ZHANG_SPAWN_EGG = spawnEgg(ModEntities.LITTLE_ZHANG, 0x413833, 0xAD997F);
    public static final RegistryObject<Item> BIG_ZHANG_SPAWN_EGG = spawnEgg(ModEntities.BIG_ZHANG, 0x352D29, 0xDAC5A6);
    public static final RegistryObject<Item> BULLMAN_SPAWN_EGG = spawnEgg(ModEntities.BULLMAN, 0x58392C, 0xDCC7A1);
    public static final RegistryObject<Item> LAO_CAI_SPAWN_EGG = spawnEgg(ModEntities.LAO_CAI, 0x7595AB, 0xDDD1A8);
    public static final RegistryObject<Item> PET_GUABA_DRAGON_SPAWN_EGG = spawnEgg(ModEntities.PET_GUABA_DRAGON, 0xB13022, 0xE0B051);

    public static final RegistryObject<Item> GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.NORMAL);
    public static final RegistryObject<Item> PINK_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.PINK);
    public static final RegistryObject<Item> THUNDER_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.THUNDER);
    public static final RegistryObject<Item> CLOUD_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.CLOUD);
    public static final RegistryObject<Item> NETHER_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.NETHER);

    public static final RegistryObject<Item> SILENCE_GUABA_DRAGON_EGG = dragonEgg(GuabaDragonVariant.SILENCE);
    public static final RegistryObject<Item> SILENCE_CORE = ITEMS.register("silence_core", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SILENT_BLADE = ITEMS.register("silent_blade", SilentBladeItem::new);

    private static RegistryObject<Item> spawnEgg(RegistryObject<? extends EntityType<? extends Mob>> type, int base, int spots) {
        return ITEMS.register(type.getId().getPath() + "_spawn_egg",
            () -> new ForgeSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    private static RegistryObject<Item> dragonEgg(GuabaDragonVariant variant) {
        return ITEMS.register(variant.eggId(), () -> new GuabaDragonEggItem(variant));
    }

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(ModItems::addCreativeContents);
    }

    private static void addCreativeContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GUABA_SOURCE);
            event.accept(BINGWA_SPAWN_EGG);
            event.accept(GUABA_DRAGON_SPAWN_EGG);
            event.accept(GUABA_DRAGON_EGG);
            event.accept(PINK_GUABA_DRAGON_EGG);
            event.accept(THUNDER_GUABA_DRAGON_EGG);
            event.accept(CLOUD_GUABA_DRAGON_EGG);
            event.accept(NETHER_GUABA_DRAGON_EGG);
            event.accept(SILENCE_GUABA_DRAGON_EGG);
            event.accept(CHARGED_CREEPER_EGG);
            event.accept(PINKKI_SPAWN_EGG);
            event.accept(HAMMER_SNAKE_SPAWN_EGG);
            event.accept(INK_PASTA_SPAWN_EGG);
            event.accept(GUABA_YINGRONG_SPAWN_EGG);
            event.accept(SILENCE_MO_GAN_SPAWN_EGG);
            event.accept(JIAOCHOU_CAT_SPAWN_EGG);
            event.accept(YUE_TIAN_HAN_SPAWN_EGG);
            event.accept(LITTLE_ZHANG_SPAWN_EGG);
            event.accept(BIG_ZHANG_SPAWN_EGG);
            event.accept(BULLMAN_SPAWN_EGG);
            event.accept(LAO_CAI_SPAWN_EGG);
            event.accept(PET_GUABA_DRAGON_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(XINGKE_SAUCE_BREAD);
            event.accept(BINGWA_ORANGE);
            event.accept(ZA_FISH);
            event.accept(COOKED_ZA_FISH);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(GUIDE_BOOK);
        if (event.getTabKey() == CreativeModeTabs.COMBAT) { event.accept(GUABA_HOOD); event.accept(PINK_BLESSING); event.accept(GUABA_SWORD); event.accept(GUABA_BOW); }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(GUABA_SOUL);
            event.accept(PINK_SINGULARITY);
            event.accept(NEW_EGG);
            event.accept(XINGKE_SAUCE);
            event.accept(GLASS_SHARDS);
            event.accept(RAINWATER);
            event.accept(SNAKE_SKIN);
            event.accept(CHICKEN_CLAW);
            event.accept(ZHAOBA);
            event.accept(CHUAN_ZI);
            event.accept(SORROW_TEAR);
            event.accept(ZHANG_FAV);
            event.accept(NIUMO);
            event.accept(DEMON_SOUL);
            event.accept(SILENCE_CORE);
            event.accept(GALGAME_SOUL);
            event.accept(GUABA);
            event.accept(THUNDER_GUABA);
            event.accept(CLOUD_DREAM);
            event.accept(GUABA_CLOUD_DREAM);
            event.accept(NETHER_DREAM);
            event.accept(GUABA_NETHER_DREAM);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(SHATTERED_RAIN);
            event.accept(MALISS_TB_11);
            event.accept(GUABA_ZA_FISH);
            event.accept(RING_OF_FIVE_CURSES);
            event.accept(WU_RING);
            event.accept(PARASOL);
            event.accept(PARASOL_2);
            event.accept(PARASOL_3);
            event.accept(FAVORITE_PERSON);
            event.accept(NIUMATO);
            event.accept(SILENT_BLADE);
            event.accept(NIUMO_HELMET);
            event.accept(NIUMO_WHISKERS);
            event.accept(COUNTER_BRACELET);
            event.accept(CAT_LOVER);
            event.accept(GALGAME_HEART);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(io.github.vitech.pinkkicore.forge.lucky.GuabaLuckyBlock.ITEM);
            event.accept(io.github.vitech.pinkkicore.forge.compressor.CompressorContent.ITEM);
            event.accept(SWORD_IN_STONE);
            event.accept(io.github.vitech.pinkkicore.forge.niumo.NiumoTable.ITEM);
            event.accept(GALGAME_ARCADE);
            event.accept(io.github.vitech.pinkkicore.forge.juicer.InkJuicer.ITEM);
            event.accept(WorkbenchContent.ITEM);
            event.accept(GUABA_BED);
            event.accept(io.github.vitech.pinkkicore.forge.charging.ChargingContent.ITEM);
        }
    }
}
