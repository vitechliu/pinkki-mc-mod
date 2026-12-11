package io.github.vitech.pinkkicore.forge.karaoke;

import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MusicBoxBlock extends Block implements EntityBlock {
    public static final String ID = "zone_music_box";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ModInfo.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ModInfo.ID);
    public static final RegistryObject<Block> BLOCK = BLOCKS.register(ID, MusicBoxBlock::new);
    public static final RegistryObject<Item> ITEM = ITEMS.register(ID, () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<MusicBoxEntity>> ENTITY = ENTITIES.register(ID,
        () -> BlockEntityType.Builder.of(MusicBoxEntity::new, BLOCK.get()).build(null));
    public static final RegistryObject<SoundEvent> SONG = SOUNDS.register("zone.huapai",
        () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ModInfo.ID, "zone.huapai")));

    private MusicBoxBlock() {
        super(Properties.copy(Blocks.NOTE_BLOCK));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(ITEM);
        });
    }

    @Override
    public MusicBoxEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MusicBoxEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MusicBoxEntity box) {
            box.toggle();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
