package io.github.vitech.pinkkicore.neoforge.entity;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;



public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ModInfo.ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<BingwaEntity>> BINGWA = ENTITIES.register("bingwa", () ->
        EntityType.Builder.of(BingwaEntity::new, MobCategory.CREATURE)
            .sized(1.35F, 1.05F).clientTrackingRange(8).build(ModInfo.ID + ":bingwa"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<HammerSnake>> HAMMER_SNAKE = ENTITIES.register("hammer_snake", () ->
        EntityType.Builder.of(HammerSnake::new, MobCategory.MONSTER)
            .sized(0.75F, 0.5F).clientTrackingRange(8).build(ModInfo.ID + ":hammer_snake"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<InkPasta>> INK_PASTA = ENTITIES.register("ink_pasta", () ->
        EntityType.Builder.of(InkPasta::new, MobCategory.CREATURE)
            .sized(0.6F, 1.8F).clientTrackingRange(10).build(ModInfo.ID + ":ink_pasta"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<PinkkiEntity>> PINKKI = ENTITIES.register("pinkki", () ->
        EntityType.Builder.of(PinkkiEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.8F).clientTrackingRange(10).build(ModInfo.ID + ":pinkki"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<GuabaYingrongEntity>> GUABA_YINGRONG = ENTITIES.register("guaba_yingrong", () ->
        EntityType.Builder.of(GuabaYingrongEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.8F).clientTrackingRange(10).build(ModInfo.ID + ":guaba_yingrong"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<GuabaDragonEntity>> GUABA_DRAGON = ENTITIES.register("guaba_dragon", () ->
        EntityType.Builder.of(GuabaDragonEntity::new, MobCategory.MONSTER)
            .sized(1.3F, 2.9F).fireImmune().clientTrackingRange(10).build(ModInfo.ID + ":guaba_dragon"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<PetGuabaDragonEntity>> PET_GUABA_DRAGON = ENTITIES.register("pet_guaba_dragon", () ->
        EntityType.Builder.of(PetGuabaDragonEntity::new, MobCategory.CREATURE)
            .sized(1.3F, 2.9F).fireImmune().clientTrackingRange(10).build(ModInfo.ID + ":pet_guaba_dragon"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ZhangEntity>> LITTLE_ZHANG = ENTITIES.register("little_zhang", () ->
        EntityType.Builder.of(ZhangEntity::new, MobCategory.MONSTER)
            .sized(0.65F, 1.9F).clientTrackingRange(10).build(ModInfo.ID + ":little_zhang"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ZhangEntity>> BIG_ZHANG = ENTITIES.register("big_zhang", () ->
        EntityType.Builder.of(ZhangEntity::new, MobCategory.MONSTER)
            .sized(1.3F, 3.8F).clientTrackingRange(10).build(ModInfo.ID + ":big_zhang"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<NiumoMob>> BULLMAN = ENTITIES.register("bullman", () ->
        EntityType.Builder.<NiumoMob>of(NiumoMob.Bullman::new, MobCategory.MONSTER)
            .sized(0.7F, 2.05F).clientTrackingRange(8).build(ModInfo.ID + ":bullman"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<NiumoMob>> LAO_CAI = ENTITIES.register("lao_cai", () ->
        EntityType.Builder.<NiumoMob>of(NiumoMob.LaoCai::new, MobCategory.CREATURE)
            .sized(0.7F, 1.45F).clientTrackingRange(8).build(ModInfo.ID + ":lao_cai"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<YueTianHan>> YUE_TIAN_HAN = ENTITIES.register("yue_tian_han", () ->
        EntityType.Builder.of(YueTianHan::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F).clientTrackingRange(8).build(ModInfo.ID + ":yue_tian_han"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<JiaochouCat>> JIAOCHOU_CAT = ENTITIES.register("jiaochou_cat", () ->
        EntityType.Builder.of(JiaochouCat::new, MobCategory.MONSTER)
            .sized(0.6F, 0.7F).clientTrackingRange(8).build(ModInfo.ID + ":jiaochou_cat"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<SilenceMoGan>> SILENCE_MO_GAN = ENTITIES.register("silence_mo_gan", () ->
        EntityType.Builder.of(SilenceMoGan::new, MobCategory.CREATURE)
            .sized(0.6F, 1.8F).clientTrackingRange(8).build(ModInfo.ID + ":silence_mo_gan"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ThrownNewEgg>> NEW_EGG = ENTITIES.register("new_egg", () ->
        EntityType.Builder.<ThrownNewEgg>of(ThrownNewEgg::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(ModInfo.ID + ":new_egg"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ThrownMalissTb11>> MALISS_TB_11 = ENTITIES.register("maliss_tb_11", () ->
        EntityType.Builder.<ThrownMalissTb11>of(ThrownMalissTb11::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(ModInfo.ID + ":maliss_tb_11"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ThrownGuabaZaFish>> GUABA_ZA_FISH = ENTITIES.register("guaba_za_fish", () ->
        EntityType.Builder.<ThrownGuabaZaFish>of(ThrownGuabaZaFish::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(ModInfo.ID + ":guaba_za_fish"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<ThrownGlassShard>> GLASS_SHARD = ENTITIES.register("glass_shard", () ->
        EntityType.Builder.<ThrownGlassShard>of(ThrownGlassShard::new, MobCategory.MISC)
            .sized(0.15F, 0.15F).clientTrackingRange(4).updateInterval(1).build(ModInfo.ID + ":glass_shard"));

    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<LittleWhiteRat>> LITTLE_WHITE_RAT = ENTITIES.register("little_white_rat", () ->
        EntityType.Builder.<LittleWhiteRat>of(LittleWhiteRat::new, MobCategory.CREATURE)
            .sized(0.6F, 1.9F).clientTrackingRange(10).updateInterval(1).build(ModInfo.ID + ":little_white_rat"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<WhiteSaintEmperor>> WHITE_SAINT_EMPEROR = ENTITIES.register("white_saint_emperor", () ->
        EntityType.Builder.<WhiteSaintEmperor>of(WhiteSaintEmperor::new, MobCategory.MONSTER)
            .sized(3F, 3F).clientTrackingRange(10).updateInterval(1).build(ModInfo.ID + ":white_saint_emperor"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<WhiteCannonball>> WHITE_CANNONBALL = ENTITIES.register("white_cannonball", () ->
        EntityType.Builder.<WhiteCannonball>of(WhiteCannonball::new, MobCategory.MISC)
            .sized(0.45F, 0.45F).clientTrackingRange(10).updateInterval(1).build(ModInfo.ID + ":white_cannonball"));

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        WhiteSaintSounds.register(bus);
        bus.addListener(ModEntities::attributes);
        bus.addListener(NiumoSpawns::register);
        bus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) ->
            event.register(HAMMER_SNAKE.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                io.github.vitech.pinkkicore.neoforge.zone.Zone::plainSpawn,
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        bus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) ->
            event.register(YUE_TIAN_HAN.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules,
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        bus.addListener(WildlifeSpawns::register);
        bus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) ->
            event.register(GUABA_DRAGON.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GuabaDragonEntity::canSpawn, net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GUABA_YINGRONG.get(), GuabaYingrongEntity.createAttributes().build());
        event.put(YUE_TIAN_HAN.get(), YueTianHan.createAttributes().build());
        event.put(JIAOCHOU_CAT.get(), JiaochouCat.attributes().build());
        event.put(SILENCE_MO_GAN.get(), SilenceMoGan.attributes().build());
        event.put(LITTLE_WHITE_RAT.get(), LittleWhiteRat.attributes().build());
        event.put(WHITE_SAINT_EMPEROR.get(), WhiteSaintEmperor.attributes().build());
        event.put(HAMMER_SNAKE.get(), HammerSnake.attributes().build());
        event.put(INK_PASTA.get(), HumanoidNpcEntity.createAttributes().build());
        event.put(PINKKI.get(), PinkkiEntity.createAttributes().build());
        event.put(GUABA_DRAGON.get(), GuabaDragonEntity.createAttributes().build());
        event.put(PET_GUABA_DRAGON.get(), PetGuabaDragonEntity.createAttributes().build());
        event.put(BULLMAN.get(), NiumoMob.attributes(true).build());
        event.put(LAO_CAI.get(), NiumoMob.attributes(false).build());
        event.put(BINGWA.get(), BingwaEntity.createAttributes().build());
        event.put(LITTLE_ZHANG.get(), ZhangEntity.attributes(1).build());
        event.put(BIG_ZHANG.get(), ZhangEntity.attributes(4).build());
    }
}
