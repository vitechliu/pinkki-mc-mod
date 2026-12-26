package io.github.vitech.pinkkicore.neoforge.zone;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.resources.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class Zone {
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModInfo.ID, path);
    }
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, id("zone"));
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    private static final DeferredRegister<MobEffect> EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, ModInfo.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, ModInfo.ID);
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS =
        DeferredRegister.create(Registries.SOUND_EVENT, ModInfo.ID);
    static final Supplier<net.minecraft.sounds.SoundEvent> COIL = sound("coil"), LUNGE = sound("lunge"),
        SHIFT = sound("shift"), SHATTER = sound("shatter"), WHIRL = sound("whirl"), CAST = sound("cast"),
        MEND = sound("mend"), HOWL = sound("howl"), BOLT_LAUNCH = sound("bolt"), BOLT_IMPACT = sound("impact");

    private static Supplier<net.minecraft.sounds.SoundEvent> sound(String name) {
        String path = "zone." + name;
        return SOUNDS.register(path, () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id(path)));
    }
    public static final Supplier<Block> FRAGMENT = block("forgotten_fragment", SoundType.GLASS, 1.5f);
    public static final Supplier<Block> METAL = block("zone_block", SoundType.METAL, 4f);
    public static final Supplier<Item> INGOT = item("zone_ingot"), NUGGET = item("zone_nugget"),
                                             SOUL = item("zone_soul");
    public static final Supplier<Item> PICTURE = ITEMS.register("ecole_de_zone", ZoneTravel.PictureItem::new);
    public static final Supplier<Item> EXIT = ITEMS.register("exit_picture", ZoneTravel.ExitItem::new);
    public static final Supplier<Item> CALL = ITEMS.register("mysterious_call", ZoneFight.CallItem::new);
    public static final Supplier<Item> ADMIN = badge("admin_badge"), OWNER = badge("owner_badge"),
                                             VIP = badge("annual_svip7");
    public static final DeferredHolder<MobEffect, MobEffect> TRANCE = EFFECTS.register("zone_trance", ZoneTrance::new);
    public static final DeferredHolder<EntityType<?>, EntityType<ZoneTravel.Picture>> FRAME = ENTITIES.register("zone_picture",
        ()
            -> EntityType.Builder.<ZoneTravel.Picture>of(ZoneTravel.Picture::new, MobCategory.MISC)
                .sized(0.5f, 0.5f)
                .clientTrackingRange(10)
                .updateInterval(Integer.MAX_VALUE)
                .build("pinkkicore:zone_picture"));
    public static final DeferredHolder<EntityType<?>, EntityType<ZoneBoss>> SNAKE = entity("zone_ouroboros", ZoneBoss::new, 8, 5.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<ZoneBoss>> SPACE = entity("space_chan", ZoneBoss::new, 0.6f, 1.8f);

    public static final DeferredHolder<EntityType<?>, EntityType<ZoneBolt>> BOLT = ENTITIES.register("zone_bolt",
        ()
            -> EntityType.Builder.<ZoneBolt>of(ZoneBolt::new, MobCategory.MISC)
                .sized(0.35f, 0.35f)
                .clientTrackingRange(8)
                .build("pinkkicore:zone_bolt"));

    private static DeferredHolder<EntityType<?>, EntityType<ZoneBoss>> entity(
        String name, EntityType.EntityFactory<ZoneBoss> factory, float w, float h) {
        return ENTITIES.register(name,
            ()
                -> EntityType.Builder.of(factory, MobCategory.MONSTER)
                    .sized(w, h)
                    .clientTrackingRange(14)
                    .build(id(name).toString()));
    }
    private static Supplier<Block> block(String name, SoundType sound, float hardness) {
        var block = BLOCKS.register(name,
            ()
                -> new Block(
                    BlockBehaviour.Properties.of().strength(hardness, 6).sound(sound).requiresCorrectToolForDrops()));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
    private static Supplier<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }
    private static Supplier<Item> badge(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext level,
                java.util.List<net.minecraft.network.chat.Component> lines, TooltipFlag flag) {
                lines.add(net.minecraft.network.chat.Component.translatable(getDescriptionId() + ".desc"));
            }
        });
    }
    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SNAKE.get(), ZoneBoss.attributes().build());
            e.put(SPACE.get(), ZoneBoss.attributes().build());
        });
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.INGREDIENTS)
                ITEMS.getEntries().forEach(entry -> e.accept(entry.get()));
        });
    }
    public static boolean plainSpawn(EntityType<? extends Mob> type, net.minecraft.world.level.ServerLevelAccessor level,
            MobSpawnType reason, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!Mob.checkMobSpawnRules(type, level, reason, pos, random)) return false;
        if (level.getLevel().dimension() != LEVEL || reason != MobSpawnType.NATURAL) return true;
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return false;
        var nearby = new net.minecraft.world.phys.AABB(pos).inflate(24, 8, 24);
        return level.getLevel().getEntitiesOfClass(Mob.class, nearby,
            mob -> mob instanceof io.github.vitech.pinkkicore.neoforge.entity.HammerSnake ||
                mob instanceof io.github.vitech.pinkkicore.neoforge.entity.GuabaDragonEntity ||
                mob.getType() == io.github.vitech.pinkkicore.neoforge.entity.ModEntities.BULLMAN.get()).size() < 5;
    }

    private Zone() {}
}
